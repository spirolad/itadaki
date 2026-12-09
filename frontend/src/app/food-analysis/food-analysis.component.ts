import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FoodAnalysisResponse, FoodEstimate, MealDetailsResponse, MealResponse } from '../models/food-analysis-response';
import { MealGoal, mealGoalLabel } from '../models/meal-goal';
import { FoodAnalysisService } from '../services/food-analysis.service';
import { MealHistoryComponent } from './meal-history/meal-history.component';
import { MealResultComponent } from './meal-result/meal-result.component';
import { MealUploadComponent } from './meal-upload/meal-upload.component';

@Component({
  selector: 'app-food-analysis',
  imports: [MealUploadComponent, MealResultComponent, MealHistoryComponent],
  templateUrl: './food-analysis.component.html',
  styleUrl: './food-analysis.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FoodAnalysisComponent implements OnInit {
  private readonly foodAnalysisService = inject(FoodAnalysisService);

  readonly result = signal<FoodAnalysisResponse | null>(null);
  readonly activeGoal = signal<MealGoal>('BALANCED_EATING');
  readonly isLoading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly historicalPreviewUrl = signal<string | null>(null);
  readonly history = signal<MealResponse[]>([]);
  readonly failedHistoryImages = signal<ReadonlySet<string>>(new Set());
  readonly historyError = signal<string | null>(null);
  readonly historyLoading = signal(false);
  readonly historyWeek = signal(this.getMondayDate(new Date()));
  readonly selectedMealId = signal<string | null>(null);
  readonly selectingHistory = signal(false);
  readonly savingCorrection = signal(false);
  readonly correctionError = signal<string | null>(null);

  ngOnInit(): void {
    this.loadHistory();
  }

  analyze(request: { image: File; goal: MealGoal }): void {
    if (this.isLoading()) {
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);
    this.result.set(null);
    this.activeGoal.set(request.goal);
    this.foodAnalysisService.analyze(request.image, request.goal).subscribe({
      next: (response) => {
        this.result.set(response.analysis);
        this.selectedMealId.set(response.id);
        this.activeGoal.set(response.goal);
        this.isLoading.set(false);
        this.loadHistory();
      },
      error: (error: unknown) => {
        this.errorMessage.set(this.getErrorMessage(error));
        this.isLoading.set(false);
      },
    });
  }

  clearSelectedAnalysis(): void {
    this.historicalPreviewUrl.set(null);
    this.result.set(null);
    this.selectedMealId.set(null);
    this.errorMessage.set(null);
    this.correctionError.set(null);
  }

  clearCorrectionError(): void {
    this.correctionError.set(null);
  }

  shiftWeek(direction: -1 | 1): void {
    const [year, month, day] = this.historyWeek().split('-').map(Number);
    this.historyWeek.set(this.formatDate(new Date(year, month - 1, day + direction * 7)));
    this.loadHistory();
  }

  isCurrentWeek(): boolean {
    return this.historyWeek() === this.getMondayDate(new Date());
  }

  weekLabel(): string {
    const [year, month, day] = this.historyWeek().split('-').map(Number);
    const start = new Date(year, month - 1, day);
    const end = new Date(year, month - 1, day + 6);
    const formatter = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'short' });
    return `${formatter.format(start)} – ${formatter.format(end)}`;
  }

  markHistoryImageFailed(mealId: string): void {
    this.failedHistoryImages.update((failed) => new Set(failed).add(mealId));
  }

  selectMeal(meal: MealResponse): void {
    this.selectingHistory.set(true);
    this.historyError.set(null);
    this.foodAnalysisService.getMeal(meal.id).subscribe({
      next: (details) => this.showMealDetails(details),
      error: (error: unknown) => {
        this.historyError.set(this.getErrorMessage(error));
        this.selectingHistory.set(false);
      },
    });
  }

  saveCorrection(foods: FoodEstimate[]): void {
    const mealId = this.selectedMealId();
    if (!mealId || this.savingCorrection()) {
      return;
    }

    this.savingCorrection.set(true);
    this.correctionError.set(null);
    this.foodAnalysisService.correctMeal(mealId, foods).subscribe({
      next: (updatedMeal) => {
        this.result.set(updatedMeal.analysis);
        this.savingCorrection.set(false);
        this.loadHistory();
      },
      error: (error: unknown) => {
        this.correctionError.set(this.getErrorMessage(error));
        this.savingCorrection.set(false);
      },
    });
  }

  goalLabel(goal: MealGoal): string {
    return mealGoalLabel(goal);
  }

  private showMealDetails(details: MealDetailsResponse): void {
    this.historicalPreviewUrl.set(
      `data:${details.imageContentType};base64,${details.imageBase64}`,
    );
    this.selectedMealId.set(details.id);
    this.activeGoal.set(details.goal);
    this.result.set(details.analysis);
    this.errorMessage.set(null);
    this.correctionError.set(null);
    this.selectingHistory.set(false);
  }

  private loadHistory(): void {
    this.historyLoading.set(true);
    this.historyError.set(null);
    this.foodAnalysisService.getWeek(this.historyWeek()).subscribe({
      next: (meals) => {
        this.history.set(meals);
        this.historyLoading.set(false);
      },
      error: (error: unknown) => {
        this.historyError.set(this.getErrorMessage(error));
        this.historyLoading.set(false);
      },
    });
  }

  private getMondayDate(date: Date): string {
    const monday = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const daysSinceMonday = (monday.getDay() + 6) % 7;
    monday.setDate(monday.getDate() - daysSinceMonday);
    return this.formatDate(monday);
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private getErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (typeof error.error?.message === 'string') {
        return error.error.message;
      }

      if (error.status === 0) {
        return 'Impossible de joindre le serveur. Vérifiez que l’API est démarrée.';
      }
    }

    return 'L’analyse n’a pas abouti. Réessayez dans un instant.';
  }
}

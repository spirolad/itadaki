import { CommonModule } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  signal,
} from '@angular/core';
import {
  FoodAnalysisResponse,
  FoodEstimate,
} from '../../models/food-analysis-response';

@Component({
  selector: 'app-meal-result',
  imports: [CommonModule],
  templateUrl: './meal-result.component.html',
  styleUrl: './meal-result.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MealResultComponent implements OnChanges {
  @Input() result: FoodAnalysisResponse | null = null;
  @Input() activeGoalLabel = '';
  @Input() mealId: string | null = null;
  @Input() isLoading = false;
  @Input() savingCorrection = false;
  @Input() correctionError: string | null = null;
  @Output() correctionRequested = new EventEmitter<FoodEstimate[]>();
  @Output() correctionEditingChanged = new EventEmitter<void>();

  readonly correctionFoods = signal<FoodEstimate[] | null>(null);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['result'] || changes['mealId']) {
      this.correctionFoods.set(null);
    }
  }

  startCorrection(): void {
    if (this.result) {
      this.correctionEditingChanged.emit();
      this.correctionFoods.set(this.result.foods.map((food) => ({ ...food })));
    }
  }

  cancelCorrection(): void {
    this.correctionFoods.set(null);
    this.correctionEditingChanged.emit();
  }

  isCorrectionValid(): boolean {
    return (
      this.correctionFoods()?.every(
        (food) =>
          food.name.trim().length > 0 &&
          food.name.length <= 200 &&
          Number.isInteger(food.estimatedCalories) &&
          food.estimatedCalories >= 0 &&
          Number.isInteger(food.estimatedFatGrams) &&
          food.estimatedFatGrams >= 0 &&
          Number.isInteger(food.estimatedCarbohydrateGrams) &&
          food.estimatedCarbohydrateGrams >= 0 &&
          Number.isInteger(food.estimatedProteinGrams) &&
          food.estimatedProteinGrams >= 0,
      ) ?? false
    );
  }

  updateFoodName(index: number, event: Event): void {
    const input = event.target as HTMLInputElement;
    this.updateFood(index, { name: input.value });
  }

  updateFoodNumber(
    index: number,
    field:
      | 'estimatedCalories'
      | 'estimatedFatGrams'
      | 'estimatedCarbohydrateGrams'
      | 'estimatedProteinGrams',
    event: Event,
  ): void {
    const input = event.target as HTMLInputElement;
    this.updateFood(index, { [field]: Number(input.value) || 0 });
  }

  addFood(): void {
    this.correctionFoods.update((foods) =>
      foods
        ? [
            ...foods,
            {
              name: '',
              estimatedCalories: 0,
              estimatedFatGrams: 0,
              estimatedCarbohydrateGrams: 0,
              estimatedProteinGrams: 0,
            },
          ]
        : foods,
    );
  }

  removeFood(index: number): void {
    this.correctionFoods.update((foods) =>
      foods ? foods.filter((_, foodIndex) => foodIndex !== index) : foods,
    );
  }

  requestCorrection(): void {
    const foods = this.correctionFoods();
    if (foods && this.mealId && !this.savingCorrection && this.isCorrectionValid()) {
      this.correctionRequested.emit(foods);
    }
  }

  private updateFood(index: number, update: Partial<FoodEstimate>): void {
    this.correctionFoods.update((foods) =>
      foods
        ? foods.map((food, foodIndex) =>
            foodIndex === index ? { ...food, ...update } : food,
          )
        : foods,
    );
  }
}

import { CommonModule } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  Output,
} from '@angular/core';
import { MealResponse } from '../../models/food-analysis-response';
import { MealGoal, mealGoalLabel } from '../../models/meal-goal';

@Component({
  selector: 'app-meal-history',
  imports: [CommonModule],
  templateUrl: './meal-history.component.html',
  styleUrl: './meal-history.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MealHistoryComponent {
  @Input() meals: MealResponse[] = [];
  @Input() error: string | null = null;
  @Input() loading = false;
  @Input() selectingMeal = false;
  @Input() weekLabel = '';
  @Input() isCurrentWeek = false;
  @Input() selectedMealId: string | null = null;
  @Input() failedImages: ReadonlySet<string> = new Set();
  @Output() weekShifted = new EventEmitter<-1 | 1>();
  @Output() mealSelected = new EventEmitter<MealResponse>();
  @Output() imageFailed = new EventEmitter<string>();

  goalLabel(goal: MealGoal): string {
    return mealGoalLabel(goal);
  }

  mealImageUrl(mealId: string): string {
    return `/api/v1/meals/${encodeURIComponent(mealId)}/image`;
  }
}

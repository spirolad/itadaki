import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  FoodAnalysisResponse,
  MealDetailsResponse,
  MealResponse,
} from '../models/food-analysis-response';
import { MealGoal } from '../models/meal-goal';

@Injectable({ providedIn: 'root' })
export class FoodAnalysisService {
  private readonly http = inject(HttpClient);

  analyze(image: File, goal: MealGoal): Observable<MealResponse> {
    const formData = new FormData();
    formData.append('image', image);
    formData.append('goal', goal);

    return this.http.post<MealResponse>('/api/v1/food-analysis', formData);
  }

  getWeek(week: string): Observable<MealResponse[]> {
    return this.http.get<MealResponse[]>('/api/v1/meals', {
      params: { week },
    });
  }

  getMeal(id: string): Observable<MealDetailsResponse> {
    return this.http.get<MealDetailsResponse>(`/api/v1/meals/${id}`);
  }

  correctMeal(
    id: string,
    foods: FoodAnalysisResponse['foods'],
  ): Observable<MealResponse> {
    return this.http.patch<MealResponse>(`/api/v1/meals/${id}`, { foods });
  }
}

import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { FoodAnalysisResponse } from '../models/food-analysis-response';

@Injectable({ providedIn: 'root' })
export class FoodAnalysisService {
  private readonly http = inject(HttpClient);

  analyze(image: File): Observable<FoodAnalysisResponse> {
    const formData = new FormData();
    formData.append('image', image);

    return this.http.post<FoodAnalysisResponse>(
      '/api/v1/food-analysis',
      formData,
    );
  }
}

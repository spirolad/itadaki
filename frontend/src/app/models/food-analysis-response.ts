import { MealGoal } from './meal-goal';

export interface FoodEstimate {
  name: string;
  estimatedCalories: number;
  estimatedFatGrams: number;
  estimatedCarbohydrateGrams: number;
  estimatedProteinGrams: number;
}

export interface FoodAnalysisResponse {
  foods: FoodEstimate[];
  totalEstimatedCalories: number;
  totalEstimatedFatGrams: number;
  totalEstimatedCarbohydrateGrams: number;
  totalEstimatedProteinGrams: number;
  caloriesAreEstimates: boolean;
  macrosAreEstimates: boolean;
  isMealBalanced: boolean | null;
  balanceAssessment: string;
  goalAssessment: string | null;
}

export interface MealResponse {
  id: string;
  createdAt: string;
  correctedAt: string | null;
  goal: MealGoal;
  analysis: FoodAnalysisResponse;
}

export interface MealDetailsResponse extends MealResponse {
  imageContentType: string;
  imageBase64: string;
}

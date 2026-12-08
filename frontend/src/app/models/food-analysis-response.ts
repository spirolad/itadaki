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
}

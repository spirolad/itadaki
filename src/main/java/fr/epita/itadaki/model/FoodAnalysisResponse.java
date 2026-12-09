package fr.epita.itadaki.model;

import java.util.List;

public record FoodAnalysisResponse(
		List<FoodEstimate> foods,
		int totalEstimatedCalories,
		int totalEstimatedFatGrams,
		int totalEstimatedCarbohydrateGrams,
		int totalEstimatedProteinGrams,
		boolean caloriesAreEstimates,
		boolean macrosAreEstimates,
		Boolean isMealBalanced,
		String balanceAssessment,
		String goalAssessment) {

	public record FoodEstimate(
			String name,
			int estimatedCalories,
			int estimatedFatGrams,
			int estimatedCarbohydrateGrams,
			int estimatedProteinGrams) {
	}
}

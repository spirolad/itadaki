package fr.epita.itadaki.model;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estimations nutritionnelles et évaluations d’un repas.")
public record FoodAnalysisResponse(
		@Schema(description = "Aliments identifiés et estimations nutritionnelles par aliment.")
		List<FoodEstimate> foods,
		@Schema(description = "Somme estimée des calories, en kcal.")
		int totalEstimatedCalories,
		@Schema(description = "Somme estimée des lipides, en grammes.")
		int totalEstimatedFatGrams,
		@Schema(description = "Somme estimée des glucides, en grammes.")
		int totalEstimatedCarbohydrateGrams,
		@Schema(description = "Somme estimée des protéines, en grammes.")
		int totalEstimatedProteinGrams,
		@Schema(description = "Indique que la valeur calorique est une estimation.")
		boolean caloriesAreEstimates,
		@Schema(description = "Indique que les valeurs des macronutriments sont des estimations.")
		boolean macrosAreEstimates,
		@Schema(description = "Évaluation de l’équilibre; null si la photo ne permet pas de conclure.", nullable = true)
		Boolean isMealBalanced,
		@Schema(description = "Explication générale de l’équilibre du repas.")
		String balanceAssessment,
		@Schema(description = "Conseil lié à l’objectif choisi.")
		String goalAssessment) {

	@Schema(description = "Estimations nutritionnelles pour un aliment identifié.")
	public record FoodEstimate(
			@Schema(description = "Nom de l’aliment.")
			String name,
			@Schema(description = "Calories estimées, en kcal.")
			int estimatedCalories,
			@Schema(description = "Lipides estimés, en grammes.")
			int estimatedFatGrams,
			@Schema(description = "Glucides estimés, en grammes.")
			int estimatedCarbohydrateGrams,
			@Schema(description = "Protéines estimées, en grammes.")
			int estimatedProteinGrams) {
	}
}

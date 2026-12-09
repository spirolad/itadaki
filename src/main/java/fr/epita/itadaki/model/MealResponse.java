package fr.epita.itadaki.model;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Résumé d’un repas enregistré.")
public record MealResponse(
		@Schema(description = "Identifiant du repas.")
		String id,
		@Schema(description = "Date de création.")
		LocalDateTime createdAt,
		@Schema(description = "Date de la dernière correction, ou null si le repas n’a pas été corrigé.", nullable = true)
		LocalDateTime correctedAt,
		@Schema(description = "Objectif utilisé pour l’analyse.")
		MealGoal goal,
		@Schema(description = "Analyse nutritionnelle du repas.")
		FoodAnalysisResponse analysis) {
}

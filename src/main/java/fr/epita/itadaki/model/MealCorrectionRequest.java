package fr.epita.itadaki.model;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Corrections nutritionnelles à appliquer à un repas.")
public record MealCorrectionRequest(
		@ArraySchema(
				maxItems = 100,
				schema = @Schema(
						implementation = FoodAnalysisResponse.FoodEstimate.class,
						description = "Aliment corrigé avec ses valeurs nutritionnelles."))
		List<FoodAnalysisResponse.FoodEstimate> foods) {
}

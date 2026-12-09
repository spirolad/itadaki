package fr.epita.itadaki.model;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Détails d’un repas, incluant l’image originale.")
public record MealDetailsResponse(
		@Schema(description = "Identifiant du repas.")
		String id,
		@Schema(description = "Date de création.")
		LocalDateTime createdAt,
		@Schema(description = "Date de la dernière correction, ou null si le repas n’a pas été corrigé.", nullable = true)
		LocalDateTime correctedAt,
		@Schema(description = "Type MIME de l’image originale.", example = "image/jpeg")
		String imageContentType,
		@Schema(description = "Contenu de l’image originale encodé en Base64.", format = "byte")
		String imageBase64,
		@Schema(description = "Analyse nutritionnelle du repas.")
		FoodAnalysisResponse analysis) {
}

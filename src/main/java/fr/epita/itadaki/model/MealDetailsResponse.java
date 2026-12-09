package fr.epita.itadaki.model;

import java.time.LocalDateTime;

public record MealDetailsResponse(
		String id,
		LocalDateTime createdAt,
		LocalDateTime correctedAt,
		String imageContentType,
		String imageBase64,
		FoodAnalysisResponse analysis) {
}

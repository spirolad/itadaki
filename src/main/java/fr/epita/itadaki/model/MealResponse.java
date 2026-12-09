package fr.epita.itadaki.model;

import java.time.LocalDateTime;

public record MealResponse(
		String id,
		LocalDateTime createdAt,
		LocalDateTime correctedAt,
		MealGoal goal,
		FoodAnalysisResponse analysis) {
}

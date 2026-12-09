package fr.epita.itadaki.model;

import java.util.List;

public record MealCorrectionRequest(List<FoodAnalysisResponse.FoodEstimate> foods) {
}

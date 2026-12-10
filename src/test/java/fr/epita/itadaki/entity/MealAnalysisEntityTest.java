package fr.epita.itadaki.entity;

import java.util.List;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MealAnalysisEntityTest {

	@Test
	void updateFrom_Success() {
		MealEntity meal = new MealEntity();
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(new FoodAnalysisResponse.FoodEstimate("Food1", 100, 10, 10, 10)),
				100, 10, 10, 10, true, true, true, "Balanced", "Good");

		MealAnalysisEntity entity = new MealAnalysisEntity(meal, response);

		assertEquals(100, entity.getTotalEstimatedCalories());
		assertEquals(10, entity.getTotalEstimatedFatGrams());
		assertEquals(10, entity.getTotalEstimatedCarbohydrateGrams());
		assertEquals(10, entity.getTotalEstimatedProteinGrams());
		assertTrue(entity.isCaloriesAreEstimates());
		assertTrue(entity.isMacrosAreEstimates());
		assertEquals(Boolean.TRUE, entity.getIsMealBalanced());
		assertEquals("Balanced", entity.getBalanceAssessment());
		assertEquals("Good", entity.getGoalAssessment());
		assertEquals(1, entity.getFoods().size());
	}

	@Test
	void toResponse_Success() {
		MealEntity meal = new MealEntity();
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(new FoodAnalysisResponse.FoodEstimate("Food1", 100, 10, 10, 10)),
				100, 10, 10, 10, true, true, true, "Balanced", "Good");

		MealAnalysisEntity entity = new MealAnalysisEntity(meal, response);
		FoodAnalysisResponse result = entity.toResponse();

		assertEquals(response, result);
	}
}

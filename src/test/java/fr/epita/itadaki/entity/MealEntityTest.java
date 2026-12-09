package fr.epita.itadaki.entity;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealGoal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MealEntityTest {

	@Test
	void correctAnalysis_Success() {
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealEntity meal = new MealEntity("image/jpeg", "base64", response, MealGoal.BALANCED_EATING);

		FoodAnalysisResponse corrected = new FoodAnalysisResponse(
				List.of(), 100, 10, 10, 10, true, true, false, "Unbalanced", "Bad");

		meal.correctAnalysis(corrected);

		assertEquals(100, meal.getAnalysis().getTotalEstimatedCalories());
		assertNotNull(meal.getCorrectedAt());
	}

	@Test
	void correctAnalysis_NoAnalysis_ThrowsException() {
		MealEntity meal = new MealEntity("image/jpeg", "base64", null, MealGoal.BALANCED_EATING);
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");

		assertThrows(IllegalStateException.class, () -> meal.correctAnalysis(response));
	}

	@Test
	void getGoal_Null_ReturnsBalancedEating() {
		MealEntity meal = new MealEntity("image/jpeg", "base64", null, null);
		assertEquals(MealGoal.BALANCED_EATING, meal.getGoal());
	}
}

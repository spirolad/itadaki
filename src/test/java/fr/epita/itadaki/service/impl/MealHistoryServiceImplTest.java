package fr.epita.itadaki.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.epita.itadaki.entity.MealEntity;
import fr.epita.itadaki.exception.InvalidMealCorrectionException;
import fr.epita.itadaki.exception.MealNotFoundException;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealCorrectionRequest;
import fr.epita.itadaki.model.MealDetailsResponse;
import fr.epita.itadaki.model.MealImage;
import fr.epita.itadaki.model.MealBalanceAssessment;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;
import fr.epita.itadaki.repository.MealRepository;
import fr.epita.itadaki.service.FoodImageAnalyzerService;
import fr.epita.itadaki.service.MealHistoryService;

@ExtendWith(MockitoExtension.class)
class MealHistoryServiceImplTest {

	@Mock
	private MealRepository mealRepository;

	@Mock
	private FoodImageAnalyzerService foodImageAnalyzerService;

	private MealHistoryServiceImpl mealHistoryService;

	@BeforeEach
	void setUp() {
		mealHistoryService = new MealHistoryServiceImpl(mealRepository, foodImageAnalyzerService);
	}

	@Test
	void save_Success() {
		FoodAnalysisResponse analysis = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealGoal goal = MealGoal.BALANCED_EATING;
		byte[] image = "test".getBytes();

		MealEntity meal = new MealEntity("image/jpeg", Base64.getEncoder().encodeToString(image), analysis, goal);
		when(mealRepository.save(any(MealEntity.class))).thenReturn(meal);

		MealResponse response = mealHistoryService.save("image/jpeg", image, analysis, goal);

		assertNotNull(response);
		assertEquals(goal, response.goal());
	}

	@Test
	void getWeek_Success() {
		LocalDate date = LocalDate.of(2023, 10, 27); // A Friday
		// Previous Monday is 2023-10-23
		// Next Monday is 2023-10-30

		List<MealEntity> meals = List.of(
				new MealEntity("image/jpeg", "base64", new FoodAnalysisResponse(List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good"), MealGoal.BALANCED_EATING)
		);
		when(mealRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(any(), any())).thenReturn(meals);

		List<MealResponse> responses = mealHistoryService.getWeek(date);

		assertEquals(1, responses.size());
	}

	@Test
	void getMeal_NotFound() {
		when(mealRepository.findById("nonexistent")).thenReturn(java.util.Optional.empty());
		assertThrows(MealNotFoundException.class, () -> mealHistoryService.getMeal("nonexistent"));
	}

	@Test
	void getMeal_Success() {
		MealEntity meal = new MealEntity("image/jpeg", "base64", new FoodAnalysisResponse(List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good"), MealGoal.BALANCED_EATING);
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(meal));

		MealDetailsResponse response = mealHistoryService.getMeal("1");

		assertNotNull(response);
		assertEquals(meal.getId(), response.id());
	}

	@Test
	void getMealImage_Success() {
		byte[] imageBytes = "test".getBytes();
		MealEntity meal = new MealEntity(
				"image/jpeg", Base64.getEncoder().encodeToString(imageBytes), emptyAnalysis(), MealGoal.BALANCED_EATING);
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(meal));

		MealImage result = mealHistoryService.getMealImage("1");

		assertArrayEquals(imageBytes, result.bytes());
	}

	@Test
	void getMealImage_InvalidBase64_ThrowsIllegalStateException() {
		MealEntity meal = new MealEntity("image/jpeg", "!!!NotBase64!!!", emptyAnalysis(), MealGoal.BALANCED_EATING);
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(meal));

		assertThrows(IllegalStateException.class, () -> mealHistoryService.getMealImage("1"));
	}

	@Test
	void correct_Success() {
		FoodAnalysisResponse original = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealEntity meal = new MealEntity("image/jpeg", "base64", original, MealGoal.BALANCED_EATING);
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(meal));

		MealCorrectionRequest correction = new MealCorrectionRequest(List.of(new FoodAnalysisResponse.FoodEstimate("Corrected", 100, 10, 10, 10)));
		MealBalanceAssessment assessment = new MealBalanceAssessment(true, "Balanced", "Good");

		when(foodImageAnalyzerService.assessBalance(any(), any())).thenReturn(assessment);

		MealResponse response = mealHistoryService.correct("1", correction);

		assertNotNull(response);
		assertEquals(100, response.analysis().totalEstimatedCalories());
	}

	@Test
	void correct_NullCorrection_ThrowsInvalidMealCorrectionException() {
		assertThrows(InvalidMealCorrectionException.class, () -> mealHistoryService.correct("1", null));
	}

	@Test
	void correct_TooManyFoods_ThrowsInvalidMealCorrectionException() {
		List<FoodAnalysisResponse.FoodEstimate> foods = new ArrayList<>();
		foods.add(new FoodAnalysisResponse.FoodEstimate("Food", 10, 10, 10, 10));
		for (int i = 0; i < 100; i++) {
			foods.add(new FoodAnalysisResponse.FoodEstimate("Food" + i, 10, 10, 10, 10));
		}
		MealCorrectionRequest correction = new MealCorrectionRequest(foods);

		assertThrows(InvalidMealCorrectionException.class, () -> mealHistoryService.correct("1", correction));
	}

	@Test
	void correct_InvalidFoodData_ThrowsInvalidMealCorrectionException() {
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(existingMeal()));
		MealCorrectionRequest correction = new MealCorrectionRequest(List.of(new FoodAnalysisResponse.FoodEstimate("Bad", -1, -1, -1, -1)));
		assertThrows(InvalidMealCorrectionException.class, () -> mealHistoryService.correct("1", correction));
	}

	@Test
	void correct_Overflow_ThrowsInvalidMealCorrectionException() {
		when(mealRepository.findById("1")).thenReturn(java.util.Optional.of(existingMeal()));
		MealCorrectionRequest correction = new MealCorrectionRequest(List.of(
				new FoodAnalysisResponse.FoodEstimate("Over", Integer.MAX_VALUE, 0, 0, 0),
				new FoodAnalysisResponse.FoodEstimate("Over", Integer.MAX_VALUE, 0, 0, 0)));
		assertThrows(InvalidMealCorrectionException.class, () -> mealHistoryService.correct("1", correction));
	}

	private MealEntity existingMeal() {
		return new MealEntity("image/jpeg", "base64", emptyAnalysis(), MealGoal.BALANCED_EATING);
	}

	private FoodAnalysisResponse emptyAnalysis() {
		return new FoodAnalysisResponse(List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
	}
}

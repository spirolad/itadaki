package fr.epita.itadaki.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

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
import fr.epita.itadaki.service.FoodImageAnalyzerService;
import fr.epita.itadaki.repository.MealRepository;
import fr.epita.itadaki.service.MealHistoryService;

@Service
@RequiredArgsConstructor
public class MealHistoryServiceImpl implements MealHistoryService {

	private static final int MAX_FOOD_ITEMS = 100;
	private static final int MAX_FOOD_NAME_LENGTH = 200;

	private final MealRepository mealRepository;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final FoodImageAnalyzerService foodImageAnalyzerService;

	@Override
	@Transactional
	public MealResponse save(
			String imageContentType,
			byte[] image,
			FoodAnalysisResponse analysis,
			MealGoal goal) {
		MealEntity meal = new MealEntity(
				imageContentType,
				Base64.getEncoder().encodeToString(image),
				writeAnalysis(analysis),
				goal);
		return toResponse(mealRepository.save(meal), analysis);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MealResponse> getWeek(LocalDate dateInWeek) {
		LocalDate monday = dateInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDateTime start = monday.atStartOfDay();
		LocalDateTime end = monday.plusWeeks(1).atStartOfDay();
		return mealRepository
				.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(start, end)
				.stream()
				.map(meal -> toResponse(meal, readAnalysis(meal.getAnalysisJson())))
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public MealDetailsResponse getMeal(String id) {
		MealEntity meal = findMeal(id);
		return new MealDetailsResponse(
				meal.getId(),
				meal.getCreatedAt(),
				meal.getCorrectedAt(),
				meal.getImageContentType(),
				meal.getImageBase64(),
				readAnalysis(meal.getAnalysisJson()));
	}

	@Override
	@Transactional(readOnly = true)
	public MealImage getMealImage(String id) {
		MealEntity meal = findMeal(id);
		try {
			return new MealImage(
					meal.getImageContentType(),
					Base64.getDecoder().decode(meal.getImageBase64()));
		}
		catch (IllegalArgumentException exception) {
			throw new IllegalStateException("Could not decode the stored meal image.", exception);
		}
	}

	@Override
	@Transactional
	public MealResponse correct(String id, MealCorrectionRequest correction) {
		if (correction == null || correction.foods() == null || correction.foods().size() > MAX_FOOD_ITEMS) {
			throw new InvalidMealCorrectionException("The corrected food list is invalid.");
		}

		MealEntity meal = findMeal(id);
		FoodAnalysisResponse corrected = normalizeCorrection(correction.foods());
		MealBalanceAssessment assessment = foodImageAnalyzerService.assessBalance(corrected, meal.getGoal());
		corrected = new FoodAnalysisResponse(
				corrected.foods(),
				corrected.totalEstimatedCalories(),
				corrected.totalEstimatedFatGrams(),
				corrected.totalEstimatedCarbohydrateGrams(),
				corrected.totalEstimatedProteinGrams(),
				corrected.caloriesAreEstimates(),
				corrected.macrosAreEstimates(),
				assessment.isMealBalanced(),
				assessment.balanceAssessment(),
				assessment.goalAssessment());
		meal.correctAnalysis(writeAnalysis(corrected));
		return toResponse(meal, corrected);
	}

	private FoodAnalysisResponse normalizeCorrection(List<FoodAnalysisResponse.FoodEstimate> foods) {
		int calories = 0;
		int fat = 0;
		int carbohydrates = 0;
		int protein = 0;
		for (FoodAnalysisResponse.FoodEstimate food : foods) {
			if (food == null || food.name() == null || food.name().isBlank()
					|| food.name().length() > MAX_FOOD_NAME_LENGTH
					|| food.estimatedCalories() < 0 || food.estimatedFatGrams() < 0
					|| food.estimatedCarbohydrateGrams() < 0 || food.estimatedProteinGrams() < 0) {
				throw new InvalidMealCorrectionException("Food names and nutrition values must be valid and non-negative.");
			}
			try {
				calories = Math.addExact(calories, food.estimatedCalories());
				fat = Math.addExact(fat, food.estimatedFatGrams());
				carbohydrates = Math.addExact(carbohydrates, food.estimatedCarbohydrateGrams());
				protein = Math.addExact(protein, food.estimatedProteinGrams());
			}
			catch (ArithmeticException exception) {
				throw new InvalidMealCorrectionException("The corrected nutrition totals are too large.");
			}
		}

		return new FoodAnalysisResponse(
				List.copyOf(foods),
				calories,
				fat,
				carbohydrates,
				protein,
				true,
				true,
				null,
				"",
				"");
	}

	private MealEntity findMeal(String id) {
		return mealRepository.findById(id).orElseThrow(() -> new MealNotFoundException(id));
	}

	private MealResponse toResponse(MealEntity meal, FoodAnalysisResponse analysis) {
		return new MealResponse(meal.getId(), meal.getCreatedAt(), meal.getCorrectedAt(), meal.getGoal(), analysis);
	}

	private String writeAnalysis(FoodAnalysisResponse analysis) {
		try {
			return objectMapper.writeValueAsString(analysis);
		}
		catch (JsonProcessingException exception) {
			throw new IllegalStateException("Could not store the meal analysis.", exception);
		}
	}

	private FoodAnalysisResponse readAnalysis(String json) {
		try {
			return objectMapper.readValue(json, FoodAnalysisResponse.class);
		}
		catch (JsonProcessingException exception) {
			throw new IllegalStateException("Could not read the stored meal analysis.", exception);
		}
	}

}

package fr.epita.itadaki.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.epita.itadaki.entity.MealEntity;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.repository.MealAnalysisRepository;
import fr.epita.itadaki.repository.MealRepository;

@DataJpaTest
class MealAnalysisPersistenceTests {

	@Autowired
	private MealRepository mealRepository;

	@Autowired
	private MealAnalysisRepository mealAnalysisRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EntityManager entityManager;

	@Test
	void persistsAnalysisAndReplacesFoodEntitiesWhenCorrected() {
		FoodAnalysisResponse initial = analysis(List.of(
				new FoodAnalysisResponse.FoodEstimate("Rice", 200, 2, 40, 5),
				new FoodAnalysisResponse.FoodEstimate("Beans", 100, 3, 10, 4)));
		MealEntity meal = new MealEntity("image/png", "aW1hZ2U=", initial, MealGoal.BALANCED_EATING);
		String mealId = mealRepository.saveAndFlush(meal).getId();

		entityManager.clear();
		MealEntity storedMeal = mealRepository.findById(mealId).orElseThrow();
		assertEquals(initial, storedMeal.getAnalysis().toResponse());
		assertEquals(2, jdbcTemplate.queryForObject("select count(*) from food_estimates", Integer.class));

		FoodAnalysisResponse corrected = analysis(List.of(
				new FoodAnalysisResponse.FoodEstimate("Brown rice", 180, 1, 38, 4)));
		storedMeal.correctAnalysis(corrected);
		mealRepository.flush();
		entityManager.clear();

		MealEntity correctedMeal = mealRepository.findById(mealId).orElseThrow();
		assertEquals(corrected, correctedMeal.getAnalysis().toResponse());
		assertNotNull(correctedMeal.getCorrectedAt());
		assertEquals(1, jdbcTemplate.queryForObject("select count(*) from food_estimates", Integer.class));
	}

	@Test
	void migratesLegacyJsonAnalysisIntoRelatedEntities() throws Exception {
		FoodAnalysisResponse legacyAnalysis = analysis(List.of(
				new FoodAnalysisResponse.FoodEstimate("Rice", 200, 2, 40, 5)));
		String legacyJson = new ObjectMapper().writeValueAsString(legacyAnalysis);
		String mealId = "legacy-meal";
		jdbcTemplate.update(
				"""
				insert into meals (id, created_at, image_content_type, image_base64, analysis_json, goal)
				values (?, ?, ?, ?, ?, ?)
				""",
				mealId,
				LocalDateTime.of(2026, 1, 2, 12, 0),
				"image/png",
				"aW1hZ2U=",
				legacyJson,
				MealGoal.BALANCED_EATING.name());

		new LegacyMealAnalysisMigrator(
				mealRepository,
				mealAnalysisRepository,
				new ObjectMapper())
				.run(new DefaultApplicationArguments(new String[0]));
		entityManager.clear();

		MealEntity migratedMeal = mealRepository.findById(mealId).orElseThrow();
		assertEquals(legacyAnalysis, migratedMeal.getAnalysis().toResponse());
		assertNull(migratedMeal.getLegacyAnalysisJson());
		assertEquals(1, mealAnalysisRepository.count());
		assertEquals(1, jdbcTemplate.queryForObject("select count(*) from food_estimates", Integer.class));
	}

	private FoodAnalysisResponse analysis(List<FoodAnalysisResponse.FoodEstimate> foods) {
		return new FoodAnalysisResponse(
				foods,
				foods.stream().mapToInt(FoodAnalysisResponse.FoodEstimate::estimatedCalories).sum(),
				foods.stream().mapToInt(FoodAnalysisResponse.FoodEstimate::estimatedFatGrams).sum(),
				foods.stream().mapToInt(FoodAnalysisResponse.FoodEstimate::estimatedCarbohydrateGrams).sum(),
				foods.stream().mapToInt(FoodAnalysisResponse.FoodEstimate::estimatedProteinGrams).sum(),
				true,
				true,
				true,
				"Assessment",
				"Goal assessment");
	}
}

package fr.epita.itadaki.service.impl;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

import fr.epita.itadaki.entity.MealAnalysisEntity;
import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.repository.MealAnalysisRepository;
import fr.epita.itadaki.repository.MealRepository;

@Component
@RequiredArgsConstructor
public class LegacyMealAnalysisMigrator implements ApplicationRunner {

	private final MealRepository mealRepository;
	private final MealAnalysisRepository mealAnalysisRepository;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		for (MealRepository.LegacyAnalysisRow row : mealRepository.findLegacyAnalyses()) {
			FoodAnalysisResponse analysis;
			try {
				analysis = objectMapper.readValue(row.getLegacyAnalysisJson(), FoodAnalysisResponse.class);
			}
			catch (JsonProcessingException exception) {
				throw new IllegalStateException(
						"Could not migrate the stored analysis for meal " + row.getId() + ".", exception);
			}
			if (analysis == null || analysis.foods() == null) {
				throw new IllegalStateException(
						"Could not migrate the stored analysis for meal " + row.getId() + ".");
			}

			MealAnalysisEntity mealAnalysis = new MealAnalysisEntity(
					mealRepository.getReferenceById(row.getId()),
					analysis);
			mealAnalysisRepository.save(mealAnalysis);
			mealRepository.clearLegacyAnalysisJson(row.getId());
		}
	}
}

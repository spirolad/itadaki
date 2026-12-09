package fr.epita.itadaki.service;

import org.springframework.http.MediaType;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealBalanceAssessment;

public interface FoodImageAnalyzerService {

	/**
	 * Produces structured food estimates and a meal assessment from image bytes.
	 *
	 * @param image image content
	 * @param mediaType MIME type of the image
	 * @param goal nutritional goal to guide the assessment
	 * @return the structured analysis
	 */
	FoodAnalysisResponse analyze(byte[] image, MediaType mediaType, MealGoal goal);

	/**
	 * Reassesses a meal after its food estimates have been corrected.
	 *
	 * @param analysis corrected foods and nutrition totals
	 * @param goal nutritional goal to use for the assessment
	 * @return updated balance and goal assessments
	 */
	MealBalanceAssessment assessBalance(FoodAnalysisResponse analysis, MealGoal goal);
}

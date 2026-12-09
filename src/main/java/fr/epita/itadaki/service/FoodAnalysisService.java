package fr.epita.itadaki.service;

import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;

public interface FoodAnalysisService {

	/**
	 * Analyzes an uploaded image and stores the resulting meal.
	 *
	 * @param image uploaded meal image
	 * @param goal nutritional goal used to guide the analysis; {@code null} uses the default goal
	 * @return the stored meal and its analysis
	 */
	MealResponse analyze(MultipartFile image, MealGoal goal);
}

package fr.epita.itadaki.service;

import java.time.LocalDate;
import java.util.List;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealCorrectionRequest;
import fr.epita.itadaki.model.MealDetailsResponse;
import fr.epita.itadaki.model.MealImage;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;

/**
 * Persists meals and provides access to their history, images, and corrections.
 */
public interface MealHistoryService {

	/**
	 * Stores an analyzed meal together with its source image and goal.
	 *
	 * @param imageContentType image MIME type
	 * @param image source image bytes
	 * @param analysis normalized food analysis
	 * @param goal goal used for the analysis
	 * @return the persisted meal
	 */
	MealResponse save(String imageContentType, byte[] image, FoodAnalysisResponse analysis, MealGoal goal);

	/**
	 * Returns meals created in the calendar week containing the supplied date, newest first.
	 *
	 * @param dateInWeek any date in the requested week
	 * @return meals in that week
	 */
	List<MealResponse> getWeek(LocalDate dateInWeek);

	/**
	 * Returns a meal with its full analysis and stored image.
	 *
	 * @param id meal identifier
	 * @return the requested meal details
	 * @throws fr.epita.itadaki.exception.MealNotFoundException if no meal has that identifier
	 */
	MealDetailsResponse getMeal(String id);

	/**
	 * Returns the decoded source image for a meal.
	 *
	 * @param id meal identifier
	 * @return image MIME type and bytes
	 * @throws fr.epita.itadaki.exception.MealNotFoundException if no meal has that identifier
	 */
	MealImage getMealImage(String id);

	/**
	 * Replaces the food estimates, recalculates totals, reassesses the meal, and stores the correction.
	 *
	 * @param id meal identifier
	 * @param correction corrected food estimates
	 * @return the updated meal
	 * @throws fr.epita.itadaki.exception.MealNotFoundException if no meal has that identifier
	 * @throws fr.epita.itadaki.exception.InvalidMealCorrectionException if the correction is invalid
	 */
	MealResponse correct(String id, MealCorrectionRequest correction);
}

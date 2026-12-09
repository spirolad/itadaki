package fr.epita.itadaki.service;

import java.time.LocalDate;
import java.util.List;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealCorrectionRequest;
import fr.epita.itadaki.model.MealDetailsResponse;
import fr.epita.itadaki.model.MealImage;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;

public interface MealHistoryService {

	MealResponse save(String imageContentType, byte[] image, FoodAnalysisResponse analysis, MealGoal goal);

	List<MealResponse> getWeek(LocalDate dateInWeek);

	MealDetailsResponse getMeal(String id);

	MealImage getMealImage(String id);

	MealResponse correct(String id, MealCorrectionRequest correction);
}

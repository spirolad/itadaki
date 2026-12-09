package fr.epita.itadaki.service;

import org.springframework.http.MediaType;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealBalanceAssessment;

public interface FoodImageAnalyzerService {

	FoodAnalysisResponse analyze(byte[] image, MediaType mediaType, MealGoal goal);

	MealBalanceAssessment assessBalance(FoodAnalysisResponse analysis, MealGoal goal);
}

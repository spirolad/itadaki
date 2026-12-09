package fr.epita.itadaki.service;

import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;

public interface FoodAnalysisService {

	MealResponse analyze(MultipartFile image, MealGoal goal);
}

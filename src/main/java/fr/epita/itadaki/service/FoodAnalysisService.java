package fr.epita.itadaki.service;

import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.model.FoodAnalysisResponse;

public interface FoodAnalysisService {

	FoodAnalysisResponse analyze(MultipartFile image);
}

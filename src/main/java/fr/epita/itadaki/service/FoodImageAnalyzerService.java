package fr.epita.itadaki.service;

import org.springframework.http.MediaType;

import fr.epita.itadaki.model.FoodAnalysisResponse;

@FunctionalInterface
public interface FoodImageAnalyzerService {

	FoodAnalysisResponse analyze(byte[] image, MediaType mediaType);
}

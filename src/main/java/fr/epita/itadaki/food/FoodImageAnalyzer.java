package fr.epita.itadaki.food;

import org.springframework.http.MediaType;

@FunctionalInterface
public interface FoodImageAnalyzer {

	FoodAnalysisResponse analyze(byte[] image, MediaType mediaType);
}

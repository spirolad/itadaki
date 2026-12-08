package fr.epita.itadaki.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.service.FoodAnalysisService;

@RestController
public class FoodAnalysisController {

	private final FoodAnalysisService foodAnalysisService;

	public FoodAnalysisController(FoodAnalysisService foodAnalysisService) {
		this.foodAnalysisService = foodAnalysisService;
	}

	@PostMapping(path = "/api/v1/food-analysis", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public FoodAnalysisResponse analyze(@RequestPart("image") MultipartFile image) {
		return foodAnalysisService.analyze(image);
	}
}

package fr.epita.itadaki.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.model.MealCorrectionRequest;
import fr.epita.itadaki.model.MealDetailsResponse;
import fr.epita.itadaki.model.MealImage;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;
import fr.epita.itadaki.service.FoodAnalysisService;
import fr.epita.itadaki.service.MealHistoryService;

@RestController
public class FoodAnalysisController {

	private final FoodAnalysisService foodAnalysisService;
	private final MealHistoryService mealHistoryService;

	public FoodAnalysisController(
			FoodAnalysisService foodAnalysisService,
			MealHistoryService mealHistoryService) {
		this.foodAnalysisService = foodAnalysisService;
		this.mealHistoryService = mealHistoryService;
	}

	@PostMapping(path = "/api/v1/food-analysis", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public MealResponse analyze(
			@RequestPart("image") MultipartFile image,
			@RequestParam(value = "goal", required = false) MealGoal goal) {
		return foodAnalysisService.analyze(image, goal);
	}

	@GetMapping("/api/v1/meals")
	public List<MealResponse> getWeek(
			@RequestParam(required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate week) {
		return mealHistoryService.getWeek(week == null ? LocalDate.now() : week);
	}

	@GetMapping("/api/v1/meals/{id}")
	public MealDetailsResponse getMeal(@PathVariable String id) {
		return mealHistoryService.getMeal(id);
	}

	@GetMapping("/api/v1/meals/{id}/image")
	public ResponseEntity<byte[]> getMealImage(@PathVariable String id) {
		MealImage image = mealHistoryService.getMealImage(id);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(image.contentType()))
				.header("X-Content-Type-Options", "nosniff")
				.body(image.bytes());
	}

	@PatchMapping("/api/v1/meals/{id}")
	public MealResponse correctMeal(@PathVariable String id, @RequestBody MealCorrectionRequest correction) {
		return mealHistoryService.correct(id, correction);
	}

}

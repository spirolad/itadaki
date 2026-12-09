package fr.epita.itadaki.controller;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Repas", description = "Analyse de photos de repas et gestion de l’historique.")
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
	@Operation(
			summary = "Analyser une photo de repas",
			description = "Analyse une image JPEG, PNG ou WebP, puis enregistre le repas et son analyse. "
					+ "La taille maximale de l’image est configurable (10 Mo par défaut).")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "Analyse créée",
				content = @Content(schema = @Schema(implementation = MealResponse.class))),
		@ApiResponse(
				responseCode = "400",
				description = "Image manquante, vide ou de format non pris en charge",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class))),
		@ApiResponse(
				responseCode = "413",
				description = "Image trop volumineuse",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class))),
		@ApiResponse(
				responseCode = "502",
				description = "Le fournisseur d’analyse n’a pas pu traiter l’image",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class)))
	})
	public MealResponse analyze(
			@Parameter(
					description = "Fichier image JPEG, PNG ou WebP (10 Mo maximum par défaut)",
					required = true)
			@RequestPart("image") MultipartFile image,
			@Parameter(
					description = "Objectif utilisé pour guider l’analyse; BALANCED_EATING par défaut. "
							+ "Valeurs : BALANCED_EATING, WEIGHT_LOSS, MUSCLE_GAIN, MAINTENANCE.",
					example = "BALANCED_EATING")
			@RequestParam(value = "goal", required = false) MealGoal goal) {
		return foodAnalysisService.analyze(image, goal);
	}

	@GetMapping("/api/v1/meals")
	@Operation(
			summary = "Lister les repas d’une semaine",
			description = "Retourne les repas de la semaine contenant la date fournie, du lundi au dimanche, "
					+ "du plus récent au plus ancien. Sans date, utilise la date du jour.")
	@ApiResponse(
			responseCode = "200",
			description = "Repas de la semaine",
			content = @Content(array = @ArraySchema(schema = @Schema(implementation = MealResponse.class))))
	public List<MealResponse> getWeek(
			@Parameter(
					description = "Date ISO (YYYY-MM-DD) appartenant à la semaine à consulter; aujourd’hui par défaut",
					example = "2026-12-07")
			@RequestParam(required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate week) {
		return mealHistoryService.getWeek(week == null ? LocalDate.now() : week);
	}

	@GetMapping("/api/v1/meals/{id}")
	@Operation(
			summary = "Obtenir un repas",
			description = "Retourne les détails du repas, son analyse et l’image originale encodée en Base64.")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "Détails du repas",
				content = @Content(schema = @Schema(implementation = MealDetailsResponse.class))),
		@ApiResponse(
				responseCode = "404",
				description = "Repas introuvable",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class)))
	})
	public MealDetailsResponse getMeal(
			@Parameter(description = "Identifiant du repas", required = true)
			@PathVariable String id) {
		return mealHistoryService.getMeal(id);
	}

	@GetMapping("/api/v1/meals/{id}/image")
	@Operation(
			summary = "Télécharger l’image d’un repas",
			description = "Retourne l’image originale avec son type MIME.")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "Image du repas",
				content = {
					@Content(mediaType = MediaType.IMAGE_JPEG_VALUE, schema = @Schema(type = "string", format = "binary")),
					@Content(mediaType = MediaType.IMAGE_PNG_VALUE, schema = @Schema(type = "string", format = "binary")),
					@Content(mediaType = "image/webp", schema = @Schema(type = "string", format = "binary"))
				}),
		@ApiResponse(
				responseCode = "404",
				description = "Repas introuvable",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class)))
	})
	public ResponseEntity<byte[]> getMealImage(
			@Parameter(description = "Identifiant du repas", required = true)
			@PathVariable String id) {
		MealImage image = mealHistoryService.getMealImage(id);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(image.contentType()))
				.header("X-Content-Type-Options", "nosniff")
				.body(image.bytes());
	}

	@PatchMapping("/api/v1/meals/{id}")
	@Operation(
			summary = "Corriger les aliments d’un repas",
			description = "Remplace la liste d’aliments, recalcule les totaux nutritionnels et réévalue "
					+ "l’équilibre du repas selon l’objectif d’origine. La liste accepte au plus 100 aliments; "
					+ "chaque nom fait au plus 200 caractères et les valeurs nutritionnelles sont des entiers non négatifs.")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "Repas corrigé",
				content = @Content(schema = @Schema(implementation = MealResponse.class))),
		@ApiResponse(
				responseCode = "400",
				description = "Liste ou valeurs d’aliments invalides",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class))),
		@ApiResponse(
				responseCode = "404",
				description = "Repas introuvable",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class))),
		@ApiResponse(
				responseCode = "502",
				description = "Le fournisseur d’analyse n’a pas pu réévaluer le repas",
				content = @Content(schema = @Schema(implementation = FoodAnalysisExceptionHandler.ErrorResponse.class)))
	})
	public MealResponse correctMeal(
			@Parameter(description = "Identifiant du repas", required = true)
			@PathVariable String id,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Liste corrigée des aliments; 100 éléments au maximum",
					required = true,
					content = @Content(schema = @Schema(implementation = MealCorrectionRequest.class)))
			@RequestBody MealCorrectionRequest correction) {
		return mealHistoryService.correct(id, correction);
	}

}

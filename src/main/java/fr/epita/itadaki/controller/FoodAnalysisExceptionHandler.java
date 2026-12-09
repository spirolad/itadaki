package fr.epita.itadaki.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.exception.FoodImageTooLargeException;
import fr.epita.itadaki.exception.InvalidMealCorrectionException;
import fr.epita.itadaki.exception.InvalidFoodImageException;
import fr.epita.itadaki.exception.MealNotFoundException;

@RestControllerAdvice
public class FoodAnalysisExceptionHandler {

	@ExceptionHandler(InvalidFoodImageException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleInvalidImage(InvalidFoodImageException exception) {
		return new ErrorResponse("INVALID_IMAGE", exception.getMessage());
	}

	@ExceptionHandler(MissingServletRequestPartException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleMissingImage() {
		return new ErrorResponse("INVALID_IMAGE", "An image file is required.");
	}

	@ExceptionHandler({FoodImageTooLargeException.class, MaxUploadSizeExceededException.class})
	@ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
	public ErrorResponse handleOversizedImage() {
		return new ErrorResponse("IMAGE_TOO_LARGE", "The image exceeds the maximum allowed size.");
	}

	@ExceptionHandler(FoodAnalysisProviderException.class)
	@ResponseStatus(HttpStatus.BAD_GATEWAY)
	public ErrorResponse handleProviderError(FoodAnalysisProviderException exception) {
		return new ErrorResponse("ANALYSIS_PROVIDER_ERROR", exception.getMessage());
	}

	@ExceptionHandler(InvalidMealCorrectionException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleInvalidCorrection(InvalidMealCorrectionException exception) {
		return new ErrorResponse("INVALID_MEAL_CORRECTION", exception.getMessage());
	}

	@ExceptionHandler(MealNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleMealNotFound() {
		return new ErrorResponse("MEAL_NOT_FOUND", "The requested meal was not found.");
	}

	@Schema(description = "Erreur retournée par l’API.")
	public record ErrorResponse(
			@Schema(description = "Code stable permettant d’identifier l’erreur.", example = "INVALID_IMAGE")
			String code,
			@Schema(description = "Détail de l’erreur.")
			String message) {
	}
}

package fr.epita.itadaki.food;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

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

	public record ErrorResponse(String code, String message) {
	}
}

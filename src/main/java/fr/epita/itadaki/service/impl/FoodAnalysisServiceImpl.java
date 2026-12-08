package fr.epita.itadaki.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.exception.FoodImageTooLargeException;
import fr.epita.itadaki.exception.InvalidFoodImageException;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.service.FoodAnalysisService;
import fr.epita.itadaki.service.FoodImageAnalyzerService;

@Service
public class FoodAnalysisServiceImpl implements FoodAnalysisService {

	private static final Logger LOGGER = LoggerFactory.getLogger(FoodAnalysisServiceImpl.class);
	private static final List<String> SUPPORTED_TYPES = List.of(
			MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "image/webp");

	private final FoodImageAnalyzerService analyzer;
	private final long maxImageSizeBytes;

	public FoodAnalysisServiceImpl(
			FoodImageAnalyzerService analyzer,
			@Value("${food-analysis.max-image-size:10MB}") DataSize maxImageSize) {
		this.analyzer = analyzer;
		this.maxImageSizeBytes = maxImageSize.toBytes();
	}

	@Override
	public FoodAnalysisResponse analyze(MultipartFile image) {
		if (image == null || image.isEmpty()) {
			throw new InvalidFoodImageException("An image file is required.");
		}
		if (image.getSize() > maxImageSizeBytes) {
			throw new FoodImageTooLargeException("The image exceeds the maximum allowed size.");
		}

		String contentType = image.getContentType();
		if (contentType == null || !SUPPORTED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
			throw new InvalidFoodImageException("Supported image types are JPEG, PNG, and WebP.");
		}

		byte[] imageBytes;
		try {
			imageBytes = image.getBytes();
		}
		catch (IOException exception) {
			throw new InvalidFoodImageException("The uploaded image could not be read.");
		}
		if (imageBytes.length == 0) {
			throw new InvalidFoodImageException("An image file is required.");
		}
		if (imageBytes.length > maxImageSizeBytes) {
			throw new FoodImageTooLargeException("The image exceeds the maximum allowed size.");
		}
		if (!matchesImageType(imageBytes, contentType.toLowerCase(Locale.ROOT))) {
			throw new InvalidFoodImageException("The uploaded file does not match its image type.");
		}

		FoodAnalysisResponse modelResponse;
		try {
			modelResponse = analyzer.analyze(imageBytes, MediaType.parseMediaType(contentType));
		}
		catch (RuntimeException exception) {
			LOGGER.error("Food image analysis provider request failed.", exception);
			throw new FoodAnalysisProviderException(
					"The food image analysis provider could not process the image.", exception);
		}

		return validateAndNormalize(modelResponse);
	}

	private FoodAnalysisResponse validateAndNormalize(FoodAnalysisResponse response) {
		if (response == null || response.foods() == null
				|| response.balanceAssessment() == null || response.balanceAssessment().isBlank()) {
			throw new FoodAnalysisProviderException("The food image analysis provider returned an invalid response.");
		}

		int totalCalories = 0;
		int totalFat = 0;
		int totalCarbohydrates = 0;
		int totalProtein = 0;
		for (FoodAnalysisResponse.FoodEstimate food : response.foods()) {
			if (food == null || food.name() == null || food.name().isBlank()
					|| food.estimatedCalories() < 0 || food.estimatedFatGrams() < 0
					|| food.estimatedCarbohydrateGrams() < 0 || food.estimatedProteinGrams() < 0) {
				throw new FoodAnalysisProviderException("The food image analysis provider returned an invalid response.");
			}
			try {
				totalCalories = Math.addExact(totalCalories, food.estimatedCalories());
				totalFat = Math.addExact(totalFat, food.estimatedFatGrams());
				totalCarbohydrates = Math.addExact(totalCarbohydrates, food.estimatedCarbohydrateGrams());
				totalProtein = Math.addExact(totalProtein, food.estimatedProteinGrams());
			}
			catch (ArithmeticException exception) {
				throw new FoodAnalysisProviderException("The food image analysis provider returned an invalid response.");
			}
		}
		return new FoodAnalysisResponse(
				List.copyOf(response.foods()),
				totalCalories,
				totalFat,
				totalCarbohydrates,
				totalProtein,
				true,
				true,
				response.isMealBalanced(),
				response.balanceAssessment());
	}

	private boolean matchesImageType(byte[] bytes, String contentType) {
		return switch (contentType) {
			case MediaType.IMAGE_JPEG_VALUE -> bytes.length >= 3
					&& (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
			case MediaType.IMAGE_PNG_VALUE -> bytes.length >= 8
					&& (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
					&& bytes[4] == 0x0d && bytes[5] == 0x0a && bytes[6] == 0x1a && bytes[7] == 0x0a;
			case "image/webp" -> bytes.length >= 12
					&& bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
					&& bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
			default -> false;
		};
	}
}

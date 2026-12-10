package fr.epita.itadaki.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.unit.DataSize;

import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.exception.FoodImageTooLargeException;
import fr.epita.itadaki.exception.InvalidFoodImageException;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealResponse;
import fr.epita.itadaki.service.FoodImageAnalyzerService;
import fr.epita.itadaki.service.MealHistoryService;

@ExtendWith(MockitoExtension.class)
class FoodAnalysisServiceImplTest {

	@Mock
	private FoodImageAnalyzerService analyzer;

	@Mock
	private MealHistoryService mealHistoryService;

	private FoodAnalysisServiceImpl foodAnalysisService;

	private final long maxImageSizeBytes = 10 * 1024 * 1024; // 10MB

	@BeforeEach
	void setUp() {
		foodAnalysisService = new FoodAnalysisServiceImpl(analyzer, mealHistoryService, DataSize.ofBytes(maxImageSizeBytes));
	}

	@Test
	void analyze_WithNullImage_ThrowsInvalidFoodImageException() {
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(null, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithEmptyImage_ThrowsInvalidFoodImageException() {
		MultipartFile emptyImage = mock(MultipartFile.class);
		when(emptyImage.isEmpty()).thenReturn(true);
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(emptyImage, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithLargeImage_ThrowsFoodImageTooLargeException() {
		MultipartFile largeImage = mock(MultipartFile.class);
		when(largeImage.isEmpty()).thenReturn(false);
		when(largeImage.getSize()).thenReturn(maxImageSizeBytes + 1);
		assertThrows(FoodImageTooLargeException.class, () -> foodAnalysisService.analyze(largeImage, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithUnsupportedContentType_ThrowsInvalidFoodImageException() {
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn(100L);
		when(image.getContentType()).thenReturn("text/plain");
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithInvalidBytes_ThrowsInvalidFoodImageException() throws Exception {
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn(100L);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenThrow(new IOException("Read error"));
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithEmptyBytes_ThrowsInvalidFoodImageException() throws Exception {
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn(0L);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(new byte[0]);
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithInvalidImageType_ThrowsInvalidFoodImageException() throws Exception {
		byte[] invalidBytes = new byte[]{0x00, 0x01, 0x02};
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn((long) invalidBytes.length);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(invalidBytes);
		assertThrows(InvalidFoodImageException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_WithProviderError_ThrowsFoodAnalysisProviderException() throws Exception {
		byte[] bytes = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff};
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn((long) bytes.length);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(bytes);

		when(analyzer.analyze(any(), any(), any())).thenThrow(new RuntimeException("Provider down"));

		assertThrows(FoodAnalysisProviderException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void analyze_Success() throws Exception {
		byte[] bytes = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff};
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn((long) bytes.length);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(bytes);

		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(new FoodAnalysisResponse.FoodEstimate("Apple", 50, 0, 10, 1)),
				50, 0, 10, 1, true, true, true, "Balanced", "Good");

		when(analyzer.analyze(any(), any(), any())).thenReturn(response);
		when(mealHistoryService.save(anyString(), any(), any(), any())).thenReturn(
				new MealResponse("meal-1", null, null, MealGoal.BALANCED_EATING, response));

		MealResponse result = foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING);
		assertNotNull(result);
		verify(mealHistoryService).save(eq("image/jpeg"), eq(bytes), any(), any());
	}

	@Test
	void validateAndNormalize_WithNullResponse_ThrowsFoodAnalysisProviderException() throws Exception {
		byte[] bytes = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn((long) bytes.length);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(bytes);
		when(analyzer.analyze(any(), any(), any())).thenReturn(null);

		assertThrows(FoodAnalysisProviderException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void validateAndNormalize_WithInvalidData_ThrowsFoodAnalysisProviderException() throws Exception {
		// We can test this by mocking the analyzer to return an invalid response
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(new FoodAnalysisResponse.FoodEstimate("", -1, -1, -1, -1)),
				-1, -1, -1, -1, true, true, true, "Balanced", "Good");

		when(analyzer.analyze(any(), any(), any())).thenReturn(response);

		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn(100L);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff});

		assertThrows(FoodAnalysisProviderException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}

	@Test
	void validateAndNormalize_WithOverflow_ThrowsFoodAnalysisProviderException() throws Exception {
		FoodAnalysisResponse.FoodEstimate food = new FoodAnalysisResponse.FoodEstimate("Overload", Integer.MAX_VALUE, 0, 0, 0);
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(food, food),
				Integer.MAX_VALUE, 0, 0, 0, true, true, true, "Balanced", "Good");

		when(analyzer.analyze(any(), any(), any())).thenReturn(response);

		MultipartFile image = mock(MultipartFile.class);
		when(image.isEmpty()).thenReturn(false);
		when(image.getSize()).thenReturn(100L);
		when(image.getContentType()).thenReturn(MediaType.IMAGE_JPEG_VALUE);
		when(image.getBytes()).thenReturn(new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff});

		assertThrows(FoodAnalysisProviderException.class, () -> foodAnalysisService.analyze(image, MealGoal.BALANCED_EATING));
	}
}

package fr.epita.itadaki.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.exception.FoodImageTooLargeException;
import fr.epita.itadaki.exception.InvalidFoodImageException;
import fr.epita.itadaki.exception.InvalidMealCorrectionException;
import fr.epita.itadaki.exception.MealNotFoundException;

@ExtendWith(MockitoExtension.class)
class FoodAnalysisExceptionHandlerTest {

	private MockMvc mockMvc;

	@Mock
	private FoodAnalysisExceptionHandler exceptionHandler;

	@BeforeEach
	void setUp() {
		// We don't actually need to mock the handler if we want to test the actual logic.
		// But since it's a ControllerAdvice, we can test it by calling its methods directly
		// or by using MockMvc with a controller that throws the exception.
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController(exceptionHandler)).build();
	}

	private static class TestController {
		private final FoodAnalysisExceptionHandler handler;
		public TestController(FoodAnalysisExceptionHandler handler) {
			this.handler = handler;
		}

		@org.springframework.web.bind.annotation.GetMapping("/error")
		public Object handle() {
			throw new InvalidFoodImageException("Test Error");
		}
	}

	// Testing the individual methods of the handler directly is often easier for unit tests
	@Test
	void handleInvalidImage_ReturnsBadRequest() {
		FoodAnalysisExceptionHandler handler = new FoodAnalysisExceptionHandler();
		FoodAnalysisExceptionHandler.ErrorResponse response = handler.handleInvalidImage(new InvalidFoodImageException("Test Error"));
		assertEquals("INVALID_IMAGE", response.code());
		assertEquals("Test Error", response.message());
	}

	@Test
	void handleOversizedImage_ReturnsPayloadTooLarge() {
		FoodAnalysisExceptionHandler handler = new FoodAnalysisExceptionHandler();
		FoodAnalysisExceptionHandler.ErrorResponse response = handler.handleOversizedImage();
		assertEquals("IMAGE_TOO_LARGE", response.code());
	}

	@Test
	void handleProviderError_ReturnsBadGateway() {
		FoodAnalysisExceptionHandler handler = new FoodAnalysisExceptionHandler();
		FoodAnalysisExceptionHandler.ErrorResponse response = handler.handleProviderError(new FoodAnalysisProviderException("Provider Error"));
		assertEquals("ANALYSIS_PROVIDER_ERROR", response.code());
	}

	@Test
	void handleMealNotFound_ReturnsNotFound() {
		FoodAnalysisExceptionHandler handler = new FoodAnalysisExceptionHandler();
		FoodAnalysisExceptionHandler.ErrorResponse response = handler.handleMealNotFound();
		assertEquals("MEAL_NOT_FOUND", response.code());
	}
}

package fr.epita.itadaki.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealCorrectionRequest;
import fr.epita.itadaki.model.MealDetailsResponse;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.model.MealImage;
import fr.epita.itadaki.model.MealResponse;
import fr.epita.itadaki.service.FoodAnalysisService;
import fr.epita.itadaki.service.MealHistoryService;

@ExtendWith(MockitoExtension.class)
class FoodAnalysisControllerTest {

	private MockMvc mockMvc;

	@Mock
	private FoodAnalysisService foodAnalysisService;

	@Mock
	private MealHistoryService mealHistoryService;

	@InjectMocks
	private FoodAnalysisController foodAnalysisController;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(foodAnalysisController).build();
	}

	@Test
	void analyze_Success() throws Exception {
		MealResponse response = mealResponse();
		when(foodAnalysisService.analyze(any(), any())).thenReturn(response);

		mockMvc.perform(multipart("/api/v1/food-analysis")
				.file(new org.springframework.mock.web.MockMultipartFile("image", "test.jpg", "image/jpeg", "content".getBytes()))
				.param("goal", "BALANCED_EATING"))
				.andExpect(status().isOk());
	}

	@Test
	void getWeek_Success() throws Exception {
		List<MealResponse> responses = List.of(mealResponse());
		when(mealHistoryService.getWeek(any(LocalDate.class))).thenReturn(responses);

		mockMvc.perform(get("/api/v1/meals")
				.param("week", "2023-10-27"))
				.andExpect(status().isOk());
	}

	@Test
	void getMeal_Success() throws Exception {
		MealDetailsResponse response = new MealDetailsResponse(
				"meal-1", LocalDateTime.now(), null, "image/jpeg", "Y29udGVudA==", analysis());
		when(mealHistoryService.getMeal(anyString())).thenReturn(response);

		mockMvc.perform(get("/api/v1/meals/1"))
				.andExpect(status().isOk());
	}

	@Test
	void getMealImage_Success() throws Exception {
		MealImage image = new MealImage("image/jpeg", "content".getBytes());
		when(mealHistoryService.getMealImage("1")).thenReturn(image);

		mockMvc.perform(get("/api/v1/meals/1/image"))
				.andExpect(status().isOk());
	}

	@Test
	void correctMeal_Success() throws Exception {
		MealResponse response = mealResponse();
		when(mealHistoryService.correct(anyString(), any())).thenReturn(response);

		mockMvc.perform(patch("/api/v1/meals/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"foods\": []}"))
				.andExpect(status().isOk());
	}

	private MealResponse mealResponse() {
		return new MealResponse("meal-1", LocalDateTime.now(), null, MealGoal.BALANCED_EATING, analysis());
	}

	private FoodAnalysisResponse analysis() {
		return new FoodAnalysisResponse(List.of(), 0, 0, 0, 0, true, true, null, "Balanced", "Good");
	}
}

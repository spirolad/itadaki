package fr.epita.itadaki.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.http.MediaType;

import fr.epita.itadaki.exception.FoodAnalysisProviderException;
import fr.epita.itadaki.model.FoodAnalysisResponse;
import fr.epita.itadaki.model.MealBalanceAssessment;
import fr.epita.itadaki.model.MealGoal;
import fr.epita.itadaki.service.FoodImageAnalyzerService;

@ExtendWith(MockitoExtension.class)
class SpringAiFoodImageAnalyzerServiceTest {

	@Mock
	private ChatClient.Builder chatClientBuilder;

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private ChatClient chatClient;

	private SpringAiFoodImageAnalyzerService analyzerService;

	@BeforeEach
	void setUp() {
		when(chatClientBuilder.build()).thenReturn(chatClient);
		analyzerService = new SpringAiFoodImageAnalyzerService(chatClientBuilder);
	}

	@Test
	void analyze_Success() {
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, null, "Unknown", "Unknown");
		when(chatClient.prompt()
				.user(any(Consumer.class))
				.call()
				.entity(eq(FoodAnalysisResponse.class)))
				.thenReturn(response);

		assertEquals(response, analyzerService.analyze(
				new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff},
				MediaType.IMAGE_JPEG,
				MealGoal.BALANCED_EATING));
	}

	@Test
	void assessBalance_Success() {
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealGoal goal = MealGoal.BALANCED_EATING;
		MealBalanceAssessment assessment = new MealBalanceAssessment(true, "Balanced", "Good");

		when(chatClient.prompt().messages(any(Message[].class)).call().entity(eq(MealBalanceAssessment.class)))
				.thenReturn(assessment);

		MealBalanceAssessment result = analyzerService.assessBalance(response, goal);

		assertNotNull(result);
		assertEquals(true, result.isMealBalanced());
	}

	@Test
	void assessBalance_ProviderError_ThrowsException() {
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealGoal goal = MealGoal.BALANCED_EATING;

		when(chatClient.prompt().messages(any(Message[].class)).call().entity(eq(MealBalanceAssessment.class)))
				.thenReturn(null);

		assertThrows(FoodAnalysisProviderException.class, () -> analyzerService.assessBalance(response, goal));
	}

	@Test
	void assessBalance_RuntimeException_ThrowsException() {
		FoodAnalysisResponse response = new FoodAnalysisResponse(
				List.of(), 0, 0, 0, 0, true, true, true, "Balanced", "Good");
		MealGoal goal = MealGoal.BALANCED_EATING;

		when(chatClient.prompt().messages(any(Message[].class)).call().entity(eq(MealBalanceAssessment.class)))
				.thenThrow(new RuntimeException("Chat error"));

		assertThrows(FoodAnalysisProviderException.class, () -> analyzerService.assessBalance(response, goal));
	}
}

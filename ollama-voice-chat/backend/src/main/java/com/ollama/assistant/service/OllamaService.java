package com.ollama.assistant.service;

import com.ollama.assistant.config.OllamaProperties;
import com.ollama.assistant.dto.ChatMessage;
import com.ollama.assistant.dto.ChatRequest;
import com.ollama.assistant.dto.ChatResponse;
import com.ollama.assistant.dto.HealthResponse;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OllamaService {

	private final OllamaProperties properties;
	private final RestClient restClient;

	public OllamaService(OllamaProperties properties) {
		this.properties = properties;

		HttpClient httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();

		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));

		this.restClient = RestClient.builder()
				.baseUrl(properties.baseUrl())
				.requestFactory(requestFactory)
				.build();
	}

	public HealthResponse getHealth() {
		try {
			OllamaTagsResponse tags = restClient.get()
					.uri("/api/tags")
					.accept(MediaType.APPLICATION_JSON)
					.retrieve()
					.body(OllamaTagsResponse.class);

			List<String> models = (tags == null || tags.models() == null)
					? List.of()
					: tags.models().stream()
						.map(OllamaTagModel::name)
						.filter(name -> name != null && !name.isBlank())
						.toList();

			return new HealthResponse(true, properties.baseUrl(), properties.defaultModel(), models, null);
		} catch (Exception ex) {
			return new HealthResponse(
					false,
					properties.baseUrl(),
					properties.defaultModel(),
					List.of(),
					"Could not connect to Ollama at " + properties.baseUrl() + ". Make sure Ollama is running."
			);
		}
	}

	public List<String> listModels() {
		return getHealth().models();
	}

	public ChatResponse chat(ChatRequest request) {
		if (request == null || request.messages() == null || request.messages().isEmpty()) {
			throw new IllegalArgumentException("At least one message is required.");
		}

		String model = (request.model() == null || request.model().isBlank())
				? properties.defaultModel()
				: request.model().trim();

		List<Map<String, String>> ollamaMessages = new ArrayList<>();

		if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
			ollamaMessages.add(Map.of("role", "system", "content", request.systemPrompt().trim()));
		}

		for (ChatMessage msg : request.messages()) {
			if (msg == null || msg.content() == null || msg.content().isBlank()) {
				continue;
			}
			String role = (msg.role() == null || msg.role().isBlank()) ? "user" : msg.role().trim().toLowerCase();
			if (!role.equals("user") && !role.equals("assistant") && !role.equals("system")) {
				role = "user";
			}
			ollamaMessages.add(Map.of("role", role, "content", msg.content()));
		}

		if (ollamaMessages.isEmpty()) {
			throw new IllegalArgumentException("Message content cannot be empty.");
		}

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("model", model);
		payload.put("messages", ollamaMessages);
		payload.put("stream", false);
		payload.put("keep_alive", properties.keepAlive());

		long startNanos = System.nanoTime();
		try {
			OllamaChatResponse response = restClient.post()
					.uri("/api/chat")
					.contentType(MediaType.APPLICATION_JSON)
					.accept(MediaType.APPLICATION_JSON)
					.body(payload)
					.retrieve()
					.body(OllamaChatResponse.class);

			long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;

			if (response == null || response.message() == null || response.message().content() == null) {
				throw new OllamaUnavailableException("Ollama returned an empty response.");
			}

			String usedModel = (response.model() == null || response.model().isBlank()) ? model : response.model();
			return new ChatResponse(usedModel, response.message().content(), durationMs);
		} catch (RestClientException ex) {
			throw new OllamaUnavailableException(
					"Failed to get a response from Ollama (" + properties.baseUrl() + "): " + ex.getMessage(),
					ex
			);
		}
	}

	public Map<String, Object> warmup(String model) {
		String targetModel = (model == null || model.isBlank()) ? properties.defaultModel() : model.trim();
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("model", targetModel);
		payload.put("prompt", "");
		payload.put("stream", false);
		payload.put("keep_alive", properties.keepAlive());

		try {
			restClient.post()
					.uri("/api/generate")
					.contentType(MediaType.APPLICATION_JSON)
					.body(payload)
					.retrieve()
					.toBodilessEntity();
			return Map.of("status", "ready", "model", targetModel);
		} catch (RestClientException ex) {
			throw new OllamaUnavailableException("Failed to warm up model " + targetModel + ": " + ex.getMessage(), ex);
		}
	}

	public record OllamaTagsResponse(List<OllamaTagModel> models) {
	}

	public record OllamaTagModel(String name) {
	}

	public record OllamaChatResponse(String model, ChatMessage message, boolean done) {
	}

	public static class OllamaUnavailableException extends RuntimeException {
		public OllamaUnavailableException(String message) {
			super(message);
		}

		public OllamaUnavailableException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}

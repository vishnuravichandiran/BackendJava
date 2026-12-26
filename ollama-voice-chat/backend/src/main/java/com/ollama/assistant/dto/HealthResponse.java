package com.ollama.assistant.dto;

import java.util.List;

public record HealthResponse(
		boolean connected,
		String baseUrl,
		String defaultModel,
		List<String> models,
		String error
) {
}

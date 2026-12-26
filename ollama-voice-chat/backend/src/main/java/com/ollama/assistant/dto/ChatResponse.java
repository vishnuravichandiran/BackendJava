package com.ollama.assistant.dto;

public record ChatResponse(
		String model,
		String reply,
		long durationMs
) {
}

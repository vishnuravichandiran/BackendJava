package com.ollama.assistant.dto;

import java.util.List;

public record ChatRequest(
		String model,
		List<ChatMessage> messages,
		String systemPrompt
) {
}

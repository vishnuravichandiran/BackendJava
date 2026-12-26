package com.ollama.assistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ollama")
public record OllamaProperties(
		String baseUrl,
		String defaultModel,
		String keepAlive,
		int timeoutSeconds
) {
	public OllamaProperties {
		if (baseUrl == null || baseUrl.isBlank()) {
			baseUrl = "http://127.0.0.1:11434";
		}
		if (defaultModel == null || defaultModel.isBlank()) {
			defaultModel = "llama3.2:latest";
		}
		if (keepAlive == null || keepAlive.isBlank()) {
			keepAlive = "15m";
		}
		if (timeoutSeconds <= 0) {
			timeoutSeconds = 180;
		}
	}
}

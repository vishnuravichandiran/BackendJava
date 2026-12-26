package com.ollama.assistant.controller;

import com.ollama.assistant.dto.ChatRequest;
import com.ollama.assistant.dto.ChatResponse;
import com.ollama.assistant.dto.HealthResponse;
import com.ollama.assistant.service.OllamaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

	private final OllamaService ollamaService;

	public ChatController(OllamaService ollamaService) {
		this.ollamaService = ollamaService;
	}

	@GetMapping("/health")
	public HealthResponse health() {
		return ollamaService.getHealth();
	}

	@GetMapping("/models")
	public Map<String, List<String>> models() {
		return Map.of("models", ollamaService.listModels());
	}

	@PostMapping("/chat")
	public ChatResponse chat(@RequestBody ChatRequest request) {
		return ollamaService.chat(request);
	}

	@PostMapping("/warmup")
	public Map<String, Object> warmup(@RequestParam(required = false) String model) {
		return ollamaService.warmup(model);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(Map.of("error", ex.getMessage()));
	}

	@ExceptionHandler(OllamaService.OllamaUnavailableException.class)
	public ResponseEntity<Map<String, String>> handleOllamaUnavailable(OllamaService.OllamaUnavailableException ex) {
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body(Map.of("error", ex.getMessage()));
	}
}

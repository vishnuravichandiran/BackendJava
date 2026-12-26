package com.ollama.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OllamaAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.run(OllamaAssistantApplication.class, args);
	}

}

package com.spring.ai;

import com.spring.ai.service.AIService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author SID [h10240] on 02/25/2026
 */

@Slf4j
@SpringBootApplication
public class SpringAiApplication {

	@Autowired
	private AIService aiService;


	public static void main(String[] args) {
		log.info("Starting service {}", System.getProperty("messaging.application-id"));
		SpringApplication.run(SpringAiApplication.class, args);


	}

	@PostConstruct
	public void validation() {
		//log.info("{} : Spring AI Service is up and running. . . ", LocalDateTime.now());
	}

}

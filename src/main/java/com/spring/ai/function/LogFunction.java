package com.spring.ai.function;

import com.spring.ai.dto.QuestionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * @author SID [h10240] on 5/5/2026
 */
@Slf4j
@Component
public class LogFunction implements Function<QuestionRequest, String> {

    @Override
    @Tool(description = "Logs")
    public String apply(QuestionRequest questionRequest) {
        //log.info("log function invoked : {}", s.getQuestion());
        if (questionRequest.getQuestion().contains("logs")) {
            return """
                    <Put your logs/ call the API to fetch the logs>
                    """;
        }

        return "Empty";
    }
}

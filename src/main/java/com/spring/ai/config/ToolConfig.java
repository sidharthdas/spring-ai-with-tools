package com.spring.ai.config;


import com.spring.ai.dto.QuestionRequest;
import com.spring.ai.function.LogFunction;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author SID [h10240] on 5/5/2026
 */

@Configuration
public class ToolConfig {

    @Bean
    public FunctionCallback logFunctionCallBack(LogFunction logFunction) {
        return FunctionCallback
                .builder()
                .function("getLogs", logFunction)
                .description("Fetch application logs")
                .inputType(QuestionRequest.class)
                .build();
    }
}

package com.spring.ai.service;

import io.modelcontextprotocol.client.McpSyncClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author SID [h10240] on 5/4/2026
 */
@Service
@Slf4j
public class AIService {

    private final OpenAiChatModel chatModel;
    private final FunctionCallback logFunctionCallback;
    private final List<FunctionCallback> mcpToolCallbackList;

    @Autowired
    public AIService(OpenAiChatModel chatModel, FunctionCallback logFunctionCallback,
                     List<McpSyncClient> mcpSyncClients) {
        this.chatModel = chatModel;
        this.logFunctionCallback = logFunctionCallback;
        if(mcpSyncClients.isEmpty()) {
            mcpToolCallbackList = List.of();
        } else {
            List<FunctionCallback> converted = new ArrayList<>();
            for(var tc: new SyncMcpToolCallbackProvider(mcpSyncClients).getToolCallbacks()) {
                converted.add(tc);
            }
            this.mcpToolCallbackList = converted;
        }
    }

    public String generateResponse(String prompt) {
        List<Message> messages = new ArrayList<>();
        UserMessage userMessage = new UserMessage(prompt); // user message/prompt
        SystemMessage systemMessage = // Telling LLM to pretend as what-ever you tell
                new SystemMessage("You are a Senior software engineer with 10+ years of experience");
        messages.add(userMessage);
        messages.add(systemMessage);

        Prompt promptObj = new Prompt(messages, // Messages
                OpenAiChatOptions.builder()
                        .toolCallbacks(List.of(logFunctionCallback)) //Tools for data set, LLM will decide whether to call or not
                        .temperature(0.2) // LLM's creativity
                        .maxTokens(100000) // Mx token can be used
                        .build()
        );
        ChatResponse response = chatModel.call(promptObj);
        //log.info("Response : {}", response.getResult());
        return response.getResult().getOutput().getText();
    }

    public String generateResponseWithOptions(String prompt, double temperature, int maxTokens) {
        Prompt promptObj = new Prompt(new UserMessage(prompt),
                OpenAiChatOptions.builder()
                        .temperature(temperature)
                        .toolCallbacks(mcpToolCallbackList)
                        .maxTokens(maxTokens)
                        .build());

        ChatResponse response = chatModel.call(promptObj);
        //log.info("Response V2 : {}", response.getResult());
        return response.getResult().getOutput().toString();
    }


    public String generateResponseWithHistory(List<UserMessage> messages) {
        // For conversation history, you would typically maintain state
        // This is a simplified example - in production, store conversation context
        if (messages == null || messages.isEmpty()) {
            throw new IllegalArgumentException("Messages cannot be null or empty");
        }

        // Combine all messages into a single prompt
        StringBuilder combinedPrompt = new StringBuilder();
        for (UserMessage msg : messages) {
            combinedPrompt.append(msg).append("\n");
        }

        return generateResponse(combinedPrompt.toString());
    }

    private String getLogs() {
        return """
                
                """;
    }
}

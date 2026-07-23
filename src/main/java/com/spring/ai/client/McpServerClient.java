package com.spring.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Generic MCP server HTTP client.
 * Mirrors the Python requests.post(mcp_url, headers=headers, data=json.dumps(payload)) logic.
 * Each instance is pre-configured with the auth headers for a specific tool (Confluence/Bitbucket).
 */
@Slf4j
@RequiredArgsConstructor
public class McpServerClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public String listTools() {
        Map<String, Object> payload = Map.of(
                "jsonrpc", "2.0",
                "id", 1,
                "method", "tools/list",
                "params", Map.of()
        );

        log.info("[MCP] Listing tools");

        String raw = restClient.post()
                .body(payload)
                .retrieve()
                .body(String.class);

        log.info("[MCP] tools/list raw response: {}", raw);
        return raw;
    }

    public String callTool(String toolName, Map<String, Object> arguments) {
        Map<String, Object> payload = Map.of(
                "jsonrpc", "2.0",
                "id", 1,
                "method", "tools/call",
                "params", Map.of(
                        "name", toolName,
                        "arguments", arguments
                )
        );

        log.info("[MCP] Calling tool={} args={}", toolName, arguments);
        log.debug("[MCP] Request payload: {}", payload);

        String raw = restClient.post()
                .body(payload)
                .retrieve()
                .body(String.class);

        log.info("[MCP] Raw response ({} chars): {}", raw == null ? 0 : raw.length(), raw);

        String parsed = parseSseResponse(raw);
        log.info("[MCP] Parsed content ({} chars): {}", parsed == null ? 0 : parsed.length(),
                parsed != null && parsed.length() > 500 ? parsed.substring(0, 500) + "..." : parsed);
        return parsed;
    }

    /**
     * Parses SSE response — reads lines starting with "data: " and extracts
     * result.content[0].text, mirroring Python's SSE parsing logic.
     */
    private String parseSseResponse(String sseResponse) {
        if (sseResponse == null) return "No response from MCP server";

        for (String line : sseResponse.split("\n")) {
            if (!line.startsWith("data: ")) continue;
            try {
                JsonNode data = objectMapper.readTree(line.substring(6));
                JsonNode content = data.path("result").path("content");
                if (content.isArray() && !content.isEmpty()) {
                    return content.get(0).path("text").asText("No content");
                }
            } catch (Exception e) {
                log.error("Failed to parse MCP SSE line: {}", e.getMessage());
            }
        }
        return "No content found";
    }
}

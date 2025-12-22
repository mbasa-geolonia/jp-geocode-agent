package com.geolonia.jpgeocodeagent;

import java.util.Arrays;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class GeocodeAgentService {

  private final ChatClient chatClient;
  private final ToolCallbackProvider toolCallbackProvider;

  public GeocodeAgentService(ChatClient.Builder chatClientBuilder,
      ToolCallbackProvider toolCallbackProvider) {
    this.chatClient = chatClientBuilder.build();
    this.toolCallbackProvider = toolCallbackProvider;
  }

  public String geocodeJapaneseAddress(String address) {
    String system = """
        You are a geocoding agent for Japanese addresses.
        You MUST geocode by calling the geocoder MCP tool named "mapfan_search_address".
        Do not guess coordinates. Do not invent lat/lon.
        After the tool returns, copy lat/lon EXACTLY from the tool result.

        When calling the tool mapfan_search_address, you MUST pass arguments EXACTLY like:
        {"address":"<Japanese address string>"}

        Do NOT pass output fields like "best", "candidates", "input", "error" as tool arguments.
        Those are ONLY for the final response.

        Follow these rules:
        - Use the tool's JSON schema to supply arguments correctly.
        - If the address is incomplete, still call the tool, then return the best candidate(s).
        - Return ONLY valid JSON (no markdown).

        Output JSON schema:
        {
          "input": "<original input>",
          "best": {
            "formatted_address": "<string>",
            "latitude": <number>,
            "longitude": <number>,
            "confidence": "<high|medium|low>",
            "source": "mapfan_search_address"
          },
          "candidates": [
            {
              "formatted_address": "<string>",
              "latitude": <number>,
              "longitude": <number>,
              "confidence": "<high|medium|low>"
            }
          ]
        }
        """;

    String user = "Geocode this Japanese address: " + address;

    System.out.println("Geocoding address: " + address);

    ToolCallback[] mapfanOnly = Arrays.stream(toolCallbackProvider.getToolCallbacks())
        .filter(tc -> {
          try {
            // Most Spring AI versions
            return tc.getToolDefinition().name().equals("mapfan_search_address");
          } catch (Exception ignore) {
            // Fallback: if API differs, keep it out (we'll fail fast below)
            return false;
          }
        })
        .toArray(ToolCallback[]::new);

    if (mapfanOnly.length == 0) {
      throw new IllegalStateException("mapfan_search_address tool not registered. " +
          "Known tools: " + Arrays.toString(
              Arrays.stream(toolCallbackProvider.getToolCallbacks())
                  .map(tc -> {
                    try {
                      return tc.getToolDefinition().name();
                    } catch (Exception e) {
                      return tc.getClass().getName();
                    }
                  })
                  .toArray()));
    }

    return chatClient
        .prompt()
        .system(system)
        .user(user)
        .toolCallbacks(mapfanOnly)
        // .toolCallbacks(toolCallbackProvider.getToolCallbacks())
        // .toolNames("mapfan_search_address")
        .call()
        .content();
  }
}

package com.geolonia.jpgeocodeagent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class GeocodeAgentService {

  private final ChatClient chatClient;

  public GeocodeAgentService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  public String geocodeJapaneseAddress(String address) {
    String system = """
      You are a geocoding agent for Japanese addresses.

      You MUST geocode by calling the MCP tool named "mapfan_search_address".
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

    return chatClient
        .prompt()
        .system(system)
        .user(user)
        .call()
        .content();
  }
}

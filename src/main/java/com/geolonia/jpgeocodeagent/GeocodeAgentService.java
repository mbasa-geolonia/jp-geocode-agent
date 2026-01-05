package com.geolonia.jpgeocodeagent;

import java.util.Arrays;
import java.util.List;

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
        You are a Japanese Location Services Agent that can provide
        geocoding services for Japanese addresses, reverse geocode coordinates,
        calculate routes, and search for points of interest (POI) and stations.
        Always use tools to perform Location Services tasks accurately.
        """;

    String user = "Perform this task: " + address;

    ToolCallback[] mapfanOnly = Arrays.stream(toolCallbackProvider.getToolCallbacks())
        .filter(tc -> {
          try {

            List<String> regTools = Arrays.asList(
                "mapfan_search_address",
                "mapfan_reverse_geocode",
                "mapfan_calc_route",
                "mapfan_search_poi",
                "mapfan_search_station");

            return regTools.contains(tc.getToolDefinition().name());
            // return tc.getToolDefinition().name().equals("mapfan_search_address");
          } catch (Exception ignore) {
            return false;
          }
        })
        .toArray(ToolCallback[]::new);
    /*
     * if (mapfanOnly.length == 0) {
     * throw new IllegalStateException("mapfan_search_address tool not registered. "
     * +
     * "Known tools: " + Arrays.toString(
     * Arrays.stream(toolCallbackProvider.getToolCallbacks())
     * .map(tc -> {
     * try {
     * return tc.getToolDefinition().name();
     * } catch (Exception e) {
     * return tc.getClass().getName();
     * }
     * })
     * .toArray()));
     * }
     */
    return chatClient
        .prompt()
        .system(system)
        .user(user)
        // .toolCallbacks(mapfanOnly)
        .toolCallbacks(toolCallbackProvider.getToolCallbacks())
        // .toolNames("mapfan_search_address")
        .call()
        .content();
  }
}

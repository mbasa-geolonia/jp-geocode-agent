package com.geolonia.jpgeocodeagent;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class ToolDebugConfig {

  @Bean
  ApplicationRunner printTools(ToolCallbackProvider provider) {
    return args -> {
      var tools = provider.getToolCallbacks(); // ToolCallback[]
      System.out.println("=== Registered tools (" + tools.length + ") ===");
      Arrays.stream(tools)
          .map(t -> t.getToolDefinition().name())
          .sorted()
          .forEach(System.out::println);
      System.out.println("================================");
    };
  }
}

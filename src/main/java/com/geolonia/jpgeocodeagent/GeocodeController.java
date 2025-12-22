package com.geolonia.jpgeocodeagent;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GeocodeController {

  private final GeocodeAgentService geocodeAgentService;

  public GeocodeController(GeocodeAgentService geocodeAgentService) {
    this.geocodeAgentService = geocodeAgentService;
  }

  public record GeocodeRequest(@NotBlank String address) {}

  @PostMapping(value = "/geocode", produces = MediaType.APPLICATION_JSON_VALUE)
  public String geocode(@Valid @RequestBody GeocodeRequest req) {
    return geocodeAgentService.geocodeJapaneseAddress(req.address());
  }
}

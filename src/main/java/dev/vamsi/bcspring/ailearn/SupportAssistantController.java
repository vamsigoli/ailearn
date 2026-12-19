package dev.vamsi.bcspring.ailearn;

import org.springframework.web.bind.annotation.GetMapping;
  import org.springframework.web.bind.annotation.RequestParam;
  import org.springframework.web.bind.annotation.RestController;

  @RestController
  class SupportAssistantController {

      private final SupportAssistantService service;

      SupportAssistantController(SupportAssistantService service) {
          this.service = service;
      }

      @GetMapping(path = "/api/v{version}/chat")
      String chat(@RequestParam String query) {
          return service.generateResponse(query);
      }
  }

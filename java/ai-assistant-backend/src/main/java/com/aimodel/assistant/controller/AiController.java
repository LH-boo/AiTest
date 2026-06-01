package com.aimodel.assistant.controller;

import com.aimodel.assistant.dto.AiDtos;
import com.aimodel.assistant.service.AiOrchestratorService;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AiController {

    private final AiOrchestratorService service;

    public AiController(AiOrchestratorService service) {
        this.service = service;
    }

    @PostMapping("/codegen")
    public ResponseEntity<AiDtos.AiResponse<AiDtos.CodegenData>> codegen(@Valid @RequestBody AiDtos.CodegenRequest req) {
        return ResponseEntity.ok(service.codegen(req));
    }

    @PostMapping("/bugfix")
    public ResponseEntity<AiDtos.AiResponse<AiDtos.BugfixData>> bugfix(@Valid @RequestBody AiDtos.BugfixRequest req) {
        return ResponseEntity.ok(service.bugfix(req));
    }

    @PostMapping("/docgen")
    public ResponseEntity<AiDtos.AiResponse<AiDtos.DocgenData>> docgen(@Valid @RequestBody AiDtos.DocgenRequest req) {
        return ResponseEntity.ok(service.docgen(req));
    }
}


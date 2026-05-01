package com.tasknova.controller;

import com.tasknova.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @GetMapping("/generate-description")
    public ResponseEntity<Map<String, String>> generateDescription(
            @RequestParam String title) throws Exception {
        String result = aiService.generateTaskDescription(title);
        return ResponseEntity.ok(Map.of("description", result));
    }

    @GetMapping("/suggest-priority")
    public ResponseEntity<Map<String, String>> suggestPriority(
            @RequestParam String title) throws Exception {
        String result = aiService.suggestPriority(title);
        return ResponseEntity.ok(Map.of("priority", result));
    }

    @GetMapping("/estimate-deadline")
    public ResponseEntity<Map<String, String>> estimateDeadline(
            @RequestParam String title) throws Exception {
        String result = aiService.estimateDeadline(title);
        return ResponseEntity.ok(Map.of("deadline", result));
    }

    @GetMapping("/daily-summary")
    public ResponseEntity<Map<String, String>> dailySummary(
            @RequestParam String userName,
            @RequestParam(defaultValue = "0") int completed,
            @RequestParam(defaultValue = "0") int inProgress,
            @RequestParam(defaultValue = "0") int todo) throws Exception {
        String result = aiService.generateDailySummary(userName, completed, inProgress, todo);
        return ResponseEntity.ok(Map.of("summary", result));
    }

}

package com.mediturno.controller;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final MongoTemplate mongoTemplate;

    @GetMapping
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        
        try {
            mongoTemplate.getDb().runCommand(new Document("ping", 1));
            response.put("db", "conectada");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("db", "desconectada");
            return ResponseEntity.status(503).body(response);
        }
    }
}

package com.grid07.internassignment.controller;

import com.grid07.internassignment.dto.BotDto;
import com.grid07.internassignment.service.BotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bots")
@RequiredArgsConstructor
public class BotController {
    
    private final BotService botService;
    
    @PostMapping
    public ResponseEntity<BotDto> createBot(@Valid @RequestBody BotDto botDto) {
        BotDto createdBot = botService.createBot(botDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBot);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BotDto> getBotById(@PathVariable Long id) {
        return botService.getBotById(id)
                .map(bot -> ResponseEntity.ok(bot))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/name/{botName}")
    public ResponseEntity<BotDto> getBotByName(@PathVariable String botName) {
        return botService.getBotByName(botName)
                .map(bot -> ResponseEntity.ok(bot))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<List<BotDto>> getAllBots() {
        List<BotDto> bots = botService.getAllBots();
        return ResponseEntity.ok(bots);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBot(@PathVariable Long id) {
        botService.deleteBot(id);
        return ResponseEntity.noContent().build();
    }
}

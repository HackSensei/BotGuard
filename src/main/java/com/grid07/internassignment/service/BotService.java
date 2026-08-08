package com.grid07.internassignment.service;

import com.grid07.internassignment.dto.BotDto;
import com.grid07.internassignment.entity.Bot;
import com.grid07.internassignment.repository.BotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BotService {
    
    private final BotRepository botRepository;
    
    public BotDto createBot(BotDto botDto) {
        if (botRepository.existsByBotName(botDto.getBotName())) {
            throw new RuntimeException("Bot name already exists: " + botDto.getBotName());
        }
        
        Bot bot = new Bot();
        bot.setBotName(botDto.getBotName());
        bot.setBotType(botDto.getBotType());
        bot.setIsActive(botDto.getIsActive() != null ? botDto.getIsActive() : true);
        
        Bot savedBot = botRepository.save(bot);
        return convertToDto(savedBot);
    }
    
    public Optional<BotDto> getBotById(Long id) {
        return botRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<BotDto> getBotByName(String botName) {
        return botRepository.findByBotName(botName)
                .map(this::convertToDto);
    }
    
    public List<BotDto> getAllBots() {
        return botRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public void deleteBot(Long id) {
        if (!botRepository.existsById(id)) {
            throw new RuntimeException("Bot not found with id: " + id);
        }
        botRepository.deleteById(id);
    }
    
    private BotDto convertToDto(Bot bot) {
        BotDto dto = new BotDto();
        dto.setId(bot.getId());
        dto.setBotName(bot.getBotName());
        dto.setBotType(bot.getBotType());
        dto.setIsActive(bot.getIsActive());
        return dto;
    }
}

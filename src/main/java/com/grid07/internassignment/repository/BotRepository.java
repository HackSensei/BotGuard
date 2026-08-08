package com.grid07.internassignment.repository;

import com.grid07.internassignment.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BotRepository extends JpaRepository<Bot, Long> {
    
    Optional<Bot> findByBotName(String botName);
    
    boolean existsByBotName(String botName);
}

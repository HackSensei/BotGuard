package com.grid07.internassignment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BotDto {
    
    private Long id;
    
    @NotBlank(message = "Bot name is required")
    @Size(min = 3, max = 50, message = "Bot name must be between 3 and 50 characters")
    private String botName;
    
    @NotBlank(message = "Bot type is required")
    private String botType;
    
    private Boolean isActive;
}

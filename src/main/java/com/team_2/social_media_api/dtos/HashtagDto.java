package com.team_2.social_media_api.dtos;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HashtagDto {
    private String label;
    private LocalDateTime firstUsed;
    private LocalDateTime lastUsed;
}

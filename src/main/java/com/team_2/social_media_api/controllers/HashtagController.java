package com.team_2.social_media_api.controllers;


import com.team_2.social_media_api.dtos.TweetResponseDto;
import com.team_2.social_media_api.dtos.HashtagDto;
import com.team_2.social_media_api.services.HashtagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tags")
public class HashtagController {

    private final HashtagService hashtagService;
    
    @GetMapping("/{label}")
    public List<TweetResponseDto> getTweetsByTag(@PathVariable String label) {
        return hashtagService.getTweetsByLabel(label);
    }

    // GET /validate/tag/exists/{label}
    @GetMapping("/exists/{label}")
    public boolean hashtagExists(@PathVariable String label) {
        return hashtagService.hashtagExists(label);
    }

    // GET /tags
    @GetMapping
    public List<HashtagDto> getAllTags() {
        return hashtagService.getAllHashtags();
    }

}

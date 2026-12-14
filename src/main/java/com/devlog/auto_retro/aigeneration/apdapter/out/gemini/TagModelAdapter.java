package com.devlog.auto_retro.aigeneration.apdapter.out.gemini;

import com.devlog.auto_retro.aigeneration.application.dto.RawTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TagModelAdapter {

    private final GeminiContentClient geminiContentClient;
    private final ObjectMapper objectMapper;
    private final String modelId;
    private final GenerateContentConfig config;

    public TagModelAdapter(GeminiContentClient geminiContentClient,
                           ObjectMapper objectMapper,
                           @Value("${gemini.model}") String modelId,
                           @Value("classpath:prompts/tagging/tagging-v1.txt") Resource promptFile) {

    }

    public List<RawTag> create(TagCreateCommand tagCreateCommand) {
        geminiContentClient.generateContentWithTextInput()
    }


}

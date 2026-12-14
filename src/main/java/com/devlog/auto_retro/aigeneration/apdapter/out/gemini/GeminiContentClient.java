package com.devlog.auto_retro.aigeneration.apdapter.out.gemini;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeminiContentClient {

    private final Client client;

    public GenerateContentResponse generateContentWithTextInput( String modelId,
                                                                 String prompt,
                                                                 GenerateContentConfig config){
        return client.models.generateContent(modelId, prompt, config);
    }
}

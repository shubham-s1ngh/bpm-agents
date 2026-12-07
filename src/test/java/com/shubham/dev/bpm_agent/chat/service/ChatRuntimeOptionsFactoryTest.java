package com.shubham.dev.bpm_agent.chat.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatRuntimeOptionsFactoryTest {

    @Test
    void buildsOllamaJsonAndTextOptions() {
        ChatRuntimeOptionsFactory factory = new ChatRuntimeOptionsFactory("ollama");

        OllamaChatOptions jsonOptions = assertInstanceOf(OllamaChatOptions.class, factory.jsonModeOptions().build());
        OllamaChatOptions textOptions = assertInstanceOf(OllamaChatOptions.class, factory.textModeOptions().orElseThrow().build());

        assertEquals("json", jsonOptions.getFormat());
        assertEquals(null, textOptions.getFormat());
    }

    @Test
    void buildsOpenAiJsonOptionsAndSkipsExplicitTextOptions() {
        ChatRuntimeOptionsFactory factory = new ChatRuntimeOptionsFactory("openai");

        OpenAiChatOptions jsonOptions = assertInstanceOf(OpenAiChatOptions.class, factory.jsonModeOptions().build());

        assertEquals(OpenAiChatModel.ResponseFormat.Type.JSON_OBJECT, jsonOptions.getResponseFormat().getType());
        assertTrue(factory.textModeOptions().isEmpty());
    }
}

package com.shubham.dev.bpm_agent.chat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class AiTokenUsageTracker {

    private static final Logger log = LoggerFactory.getLogger(AiTokenUsageTracker.class);

    private final ConcurrentMap<String, TokenUsage> usageByConversation = new ConcurrentHashMap<>();

    public void record(String conversationId, String phase, ChatResponse response) {
        Usage usage = response.getMetadata().getUsage();
        if (usage == null) {
            log.debug("[AI TOKEN USAGE] conversationId={}, phase={}, provider did not return token usage.", conversationId, phase);
            return;
        }

        TokenUsage requestUsage = new TokenUsage(
                valueOrZero(usage.getPromptTokens()),
                valueOrZero(usage.getCompletionTokens()),
                valueOrZero(usage.getTotalTokens())
        );
        usageByConversation.merge(conversationId, requestUsage, TokenUsage::add);
        log.info("[AI TOKEN USAGE] conversationId={}, phase={}, model={}, promptTokens={}, completionTokens={}, totalTokens={}",
                conversationId,
                phase,
                response.getMetadata().getModel(),
                requestUsage.promptTokens(),
                requestUsage.completionTokens(),
                requestUsage.totalTokens());
    }

    public void complete(String conversationId) {
        TokenUsage totalUsage = usageByConversation.remove(conversationId);
        if (totalUsage != null) {
            log.info("[AI TOKEN USAGE TOTAL] conversationId={}, promptTokens={}, completionTokens={}, totalTokens={}",
                    conversationId,
                    totalUsage.promptTokens(),
                    totalUsage.completionTokens(),
                    totalUsage.totalTokens());
        }
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    private record TokenUsage(int promptTokens, int completionTokens, int totalTokens) {

        private TokenUsage add(TokenUsage other) {
            return new TokenUsage(
                    promptTokens + other.promptTokens,
                    completionTokens + other.completionTokens,
                    totalTokens + other.totalTokens
            );
        }
    }
}

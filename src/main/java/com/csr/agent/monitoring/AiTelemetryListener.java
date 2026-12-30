package com.csr.agent.monitoring;

import com.microsoft.applicationinsights.TelemetryClient;
import dev.langchain4j.model.chat.listener.ChatLanguageModelRequest;
import dev.langchain4j.model.chat.listener.ChatLanguageModelResponse;
import dev.langchain4j.model.listener.ModelListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AiTelemetryListener implements ModelListener<ChatLanguageModelRequest, ChatLanguageModelResponse> {
    private static final Logger logger = LoggerFactory.getLogger(AiTelemetryListener.class);
    private final TelemetryClient telemetryClient = new TelemetryClient();
    private final ThreadLocal<Long> requestStartedAt = new ThreadLocal<>();

    @Override
    public void onRequest(ChatLanguageModelRequest request) {
        requestStartedAt.set(System.nanoTime());
        logger.info("LLM_REQUEST_INITIATED: Model={}, Messages Count={}",
                request.model(),
                request.messages().size());
    }

    @Override
    public void onResponse(ChatLanguageModelResponse response, ChatLanguageModelRequest request) {
        // Log Custom Token Consumption & Latency Metrics to Application Insights
        int inputTokens = response.tokenUsage().inputTokenCount();
        int outputTokens = response.tokenUsage().outputTokenCount();
        Long startedAt = requestStartedAt.get();
        long latencyMs = startedAt == null ? 0 : (System.nanoTime() - startedAt) / 1_000_000;
        requestStartedAt.remove();

        telemetryClient.trackMetric("LLM_InputTokens", inputTokens);
        telemetryClient.trackMetric("LLM_OutputTokens", outputTokens);
        telemetryClient.trackMetric("LLM_LatencyMs", latencyMs);

        logger.info("LLM_RESPONSE_RECEIVED: Tokens=[In:{}, Out:{}], Latency={}ms",
                inputTokens, outputTokens, latencyMs);
    }

    @Override
    public void onError(Throwable error, ChatLanguageModelResponse response, ChatLanguageModelRequest request) {
        requestStartedAt.remove();
        telemetryClient.trackException(error instanceof Exception
                ? (Exception) error
                : new Exception(error));
        logger.error("LLM_NETWORK_BOUNDARY_ERROR: Cause: {}", error.getMessage());
    }
}

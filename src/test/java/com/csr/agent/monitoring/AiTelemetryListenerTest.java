package com.csr.agent.monitoring;

import com.microsoft.applicationinsights.TelemetryClient;
import dev.langchain4j.model.chat.listener.ChatLanguageModelRequest;
import dev.langchain4j.model.chat.listener.ChatLanguageModelResponse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.List;

import static org.mockito.ArgumentMatchers.doubleThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiTelemetryListenerTest {
    @Test
    void recordsRequestAndResponseMetrics() {
        try (MockedConstruction<TelemetryClient> telemetry = mockConstruction(TelemetryClient.class)) {
            AiTelemetryListener listener = new AiTelemetryListener();
            ChatLanguageModelRequest request = mock(ChatLanguageModelRequest.class);
            ChatLanguageModelResponse response = mock(ChatLanguageModelResponse.class, RETURNS_DEEP_STUBS);
            when(request.model()).thenReturn("test-model");
            when(request.messages()).thenReturn(List.of());
            when(response.tokenUsage().inputTokenCount()).thenReturn(4);
            when(response.tokenUsage().outputTokenCount()).thenReturn(2);

            listener.onRequest(request);
            listener.onResponse(response, request);

            TelemetryClient client = telemetry.constructed().get(0);
            verify(client).trackMetric("LLM_InputTokens", 4);
            verify(client).trackMetric("LLM_OutputTokens", 2);
            verify(client).trackMetric(eq("LLM_LatencyMs"), doubleThat(latency -> latency >= 0));
        }
    }

    @Test
    void recordsZeroLatencyWhenResponseHasNoMatchingRequest() {
        try (MockedConstruction<TelemetryClient> telemetry = mockConstruction(TelemetryClient.class)) {
            AiTelemetryListener listener = new AiTelemetryListener();
            ChatLanguageModelResponse response = mock(ChatLanguageModelResponse.class, RETURNS_DEEP_STUBS);
            when(response.tokenUsage().inputTokenCount()).thenReturn(1);
            when(response.tokenUsage().outputTokenCount()).thenReturn(1);

            listener.onResponse(response, mock(ChatLanguageModelRequest.class));

            verify(telemetry.constructed().get(0)).trackMetric("LLM_LatencyMs", 0.0);
        }
    }

    @Test
    void recordsExceptionErrors() {
        try (MockedConstruction<TelemetryClient> telemetry = mockConstruction(TelemetryClient.class)) {
            AiTelemetryListener listener = new AiTelemetryListener();
            IllegalStateException error = new IllegalStateException("offline");

            listener.onError(error, null, null);

            verify(telemetry.constructed().get(0)).trackException(error);
        }
    }

    @Test
    void wrapsNonExceptionThrowablesForTelemetry() {
        try (MockedConstruction<TelemetryClient> telemetry = mockConstruction(TelemetryClient.class)) {
            AiTelemetryListener listener = new AiTelemetryListener();
            AssertionError error = new AssertionError("failed");

            listener.onError(error, null, null);

            verify(telemetry.constructed().get(0))
                    .trackException(org.mockito.ArgumentMatchers.<Exception>argThat(
                            wrapped -> wrapped.getCause() == error));
        }
    }
}

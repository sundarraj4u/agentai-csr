package com.csr.agent.service;

import com.csr.agent.agent.SupportAgent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatOrchestratorTest {
    private final SupportAgent supportAgent = mock(SupportAgent.class);
    private final ChatOrchestrator orchestrator = new ChatOrchestrator(supportAgent);

    @Test
    void processMessageDelegatesToSupportAgent() {
        when(supportAgent.chat("session-1", "Hello")).thenReturn("Hi!");

        assertEquals("Hi!", orchestrator.processMessage("session-1", "Hello"));
        verify(supportAgent).chat("session-1", "Hello");
    }

    @Test
    void processMessagePropagatesAgentFailures() {
        when(supportAgent.chat("session-1", "Hello"))
                .thenThrow(new IllegalStateException("offline"));

        assertThrows(
                IllegalStateException.class,
                () -> orchestrator.processMessage("session-1", "Hello"));
    }

    @Test
    void fallbackReturnsRecoveryMessage() {
        String response = orchestrator.fallbackResponse(
                new IllegalStateException("offline"), "session-1", "Hello");

        assertEquals(
                "I'm currently experiencing technical difficulties connecting to my systems. " +
                        "Please try again in a few moments or contact human support.",
                response);
    }
}

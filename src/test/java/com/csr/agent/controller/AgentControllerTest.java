package com.csr.agent.controller;

import com.csr.agent.service.ChatOrchestrator;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AgentControllerTest {
    private final ChatOrchestrator chatOrchestrator = mock(ChatOrchestrator.class);
    private final AgentController controller = new AgentController(chatOrchestrator);

    @Test
    void chatReturnsSessionAndReply() {
        when(chatOrchestrator.processMessage("session-1", "Hello")).thenReturn("Hi!");

        var response = controller.chat("session-1", Map.of("message", "Hello"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("sessionId", "session-1", "reply", "Hi!"), response.getBody());
        verify(chatOrchestrator).processMessage("session-1", "Hello");
    }

    @Test
    void chatPassesMissingMessageToOrchestrator() {
        when(chatOrchestrator.processMessage("session-2", null)).thenReturn("Please provide a message.");

        var response = controller.chat("session-2", Map.of());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Please provide a message.", response.getBody().get("reply"));
        verify(chatOrchestrator).processMessage("session-2", null);
    }
}

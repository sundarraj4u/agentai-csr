package com.csr.agent.config;

import com.csr.agent.agent.SupportAgent;
import com.csr.agent.monitoring.AiTelemetryListener;
import com.csr.agent.tools.CustomerTools;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.anyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiConfigTest {
    private final AiConfig config = new AiConfig();

    @Test
    void createsChatLanguageModelWithConfiguredCredentialsAndListener() {
        ReflectionTestUtils.setField(config, "apiKey", "test-key");
        ReflectionTestUtils.setField(config, "modelName", "test-model");

        ChatLanguageModel model = config.chatLanguageModel(new AiTelemetryListener());

        assertNotNull(model);
    }

    @Test
    void createsSupportAgentAndProvidesMemoryForChatSession() {
        ChatLanguageModel model = mock(ChatLanguageModel.class);
        when(model.generate(anyList(), anyList()))
                .thenReturn(Response.from(AiMessage.from("Hello!")));

        SupportAgent agent = config.supportAgent(model, new CustomerTools());

        assertNotNull(agent);
        assertEquals("Hello!", agent.chat("session-1", "Hi"));
    }
}

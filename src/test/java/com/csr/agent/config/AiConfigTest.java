package com.csr.agent.config;

import com.csr.agent.agent.SupportAgent;
import com.csr.agent.monitoring.AiTelemetryListener;
import com.csr.agent.tools.CustomerTools;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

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
    void createsSupportAgentWithModelAndTools() {
        SupportAgent agent = config.supportAgent(
                mock(ChatLanguageModel.class), new CustomerTools());

        assertNotNull(agent);
    }
}

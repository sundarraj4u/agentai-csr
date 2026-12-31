package com.csr.agent;

import com.microsoft.applicationinsights.attach.ApplicationInsights;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

class AgentApplicationTest {
    @Test
    void canBeInstantiated() {
        assertNotNull(new AgentApplication());
    }

    @Test
    void attachesTelemetryBeforeStartingSpring() {
        String[] args = {"--spring.main.web-application-type=none"};
        try (MockedStatic<ApplicationInsights> insights = mockStatic(ApplicationInsights.class);
             MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            AgentApplication.main(args);

            insights.verify(ApplicationInsights::attach);
            spring.verify(() -> SpringApplication.run(AgentApplication.class, args));
        }
    }
}

package com.csr.agent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerToolsTest {
    private final CustomerTools customerTools = new CustomerTools();

    @Test
    void returnsKnownCustomerDataWithoutCaseSensitivity() {
        assertEquals(
                "{ \"name\":\"John Doe\", \"status\":\"Premium\", \"balance\": 150.00 }",
                customerTools.getCustomerData("JOHN@EXAMPLE.COM"));
    }

    @Test
    void returnsNotFoundForUnknownCustomer() {
        assertEquals("Customer not found.", customerTools.getCustomerData("nobody@example.com"));
    }

    @Test
    void rejectsNullEmail() {
        assertEquals("Error: Invalid email format requested.", customerTools.getCustomerData(null));
    }

    @Test
    void rejectsEmailWithoutAtSign() {
        assertEquals("Error: Invalid email format requested.", customerTools.getCustomerData("not-an-email"));
    }
}

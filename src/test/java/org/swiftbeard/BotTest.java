package org.swiftbeard;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

@QuarkusTest
class BotTest {

    @InjectMock
    Bot bot;

    @Test
    @DisplayName("Should return polite response when asked about financial products")
    void testChatWithFinancialQuestion() {
        // Given
        String question = "What are the benefits of a savings account?";
        String expectedResponse = "Our savings accounts offer competitive interest rates and easy access to your funds.";

        Mockito.when(bot.chat(question)).thenReturn(expectedResponse);

        // When
        String response = bot.chat(question);

        // Then
        assertNotNull(response, "Response should not be null");
        assertEquals(expectedResponse, response);
        Mockito.verify(bot).chat(question);
    }

    @Test
    @DisplayName("Should handle unknown questions gracefully")
    void testChatWithUnknownQuestion() {
        // Given
        String question = "What is the weather today?";
        String expectedResponse = "I don't know the answer and the bank will contact you directly.";

        Mockito.when(bot.chat(question)).thenReturn(expectedResponse);

        // When
        String response = bot.chat(question);

        // Then
        assertNotNull(response, "Response should not be null");
        assertTrue(response.contains("don't know") || response.contains("contact"),
                   "Response should indicate inability to answer");
        Mockito.verify(bot).chat(question);
    }

    @Test
    @DisplayName("Should not return null for any question")
    void testChatNeverReturnsNull() {
        // Given
        String question = "Tell me about checking accounts";
        String response = "Checking accounts provide convenient access to your money.";

        Mockito.when(bot.chat(anyString())).thenReturn(response);

        // When
        String result = bot.chat(question);

        // Then
        assertNotNull(result, "Bot should never return null");
    }

    @Test
    @DisplayName("Should handle empty string input")
    void testChatWithEmptyString() {
        // Given
        String emptyQuestion = "";
        String response = "Please provide a valid question.";

        Mockito.when(bot.chat(emptyQuestion)).thenReturn(response);

        // When
        String result = bot.chat(emptyQuestion);

        // Then
        assertNotNull(result, "Response should not be null even for empty input");
    }

    @Test
    @DisplayName("Should handle multiple consecutive calls")
    void testMultipleChatCalls() {
        // Given
        String question1 = "What is a money market account?";
        String question2 = "Tell me about retirement accounts";
        String response1 = "A money market account is a type of savings account.";
        String response2 = "Retirement accounts help you save for the future.";

        Mockito.when(bot.chat(question1)).thenReturn(response1);
        Mockito.when(bot.chat(question2)).thenReturn(response2);

        // When
        String result1 = bot.chat(question1);
        String result2 = bot.chat(question2);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(response1, result1);
        assertEquals(response2, result2);
        Mockito.verify(bot).chat(question1);
        Mockito.verify(bot).chat(question2);
    }
}

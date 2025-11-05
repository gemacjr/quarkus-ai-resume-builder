package org.swiftbeard;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to verify the Bot interface structure and annotations
 */
class BotInterfaceTest {

    @Test
    @DisplayName("Bot should be an interface")
    void testBotIsInterface() {
        assertTrue(Bot.class.isInterface(), "Bot should be an interface");
    }

    @Test
    @DisplayName("Bot should have RegisterAiService annotation")
    void testBotHasRegisterAiServiceAnnotation() {
        assertTrue(Bot.class.isAnnotationPresent(RegisterAiService.class),
                   "Bot should be annotated with @RegisterAiService");
    }

    @Test
    @DisplayName("Bot should have chat method")
    void testBotHasChatMethod() throws NoSuchMethodException {
        Method chatMethod = Bot.class.getMethod("chat", String.class);
        assertNotNull(chatMethod, "Bot should have a chat method");
        assertEquals(String.class, chatMethod.getReturnType(),
                     "chat method should return String");
    }

    @Test
    @DisplayName("Chat method should have SystemMessage annotation")
    void testChatMethodHasSystemMessageAnnotation() throws NoSuchMethodException {
        Method chatMethod = Bot.class.getMethod("chat", String.class);
        assertTrue(chatMethod.isAnnotationPresent(SystemMessage.class),
                   "chat method should be annotated with @SystemMessage");
    }

    @Test
    @DisplayName("Chat method parameter should have UserMessage annotation")
    void testChatMethodParameterHasUserMessageAnnotation() throws NoSuchMethodException {
        Method chatMethod = Bot.class.getMethod("chat", String.class);
        assertTrue(chatMethod.getParameters()[0].isAnnotationPresent(UserMessage.class),
                   "chat method parameter should be annotated with @UserMessage");
    }

    @Test
    @DisplayName("SystemMessage should contain AI name and purpose")
    void testSystemMessageContent() throws NoSuchMethodException {
        Method chatMethod = Bot.class.getMethod("chat", String.class);
        SystemMessage systemMessage = chatMethod.getAnnotation(SystemMessage.class);

        assertNotNull(systemMessage, "SystemMessage annotation should be present");
        String messageContent = systemMessage.value();

        assertFalse(messageContent.isEmpty(), "SystemMessage should not be empty");
        assertTrue(messageContent.contains("Bob") || messageContent.toLowerCase().contains("ai"),
                   "SystemMessage should contain AI name");
        assertTrue(messageContent.toLowerCase().contains("financial"),
                   "SystemMessage should mention financial products");
        assertTrue(messageContent.toLowerCase().contains("polite"),
                   "SystemMessage should mention being polite");
    }

    @Test
    @DisplayName("Bot interface should have exactly one method")
    void testBotHasOneMethod() {
        Method[] methods = Bot.class.getDeclaredMethods();
        assertEquals(1, methods.length, "Bot should have exactly one method");
    }

    @Test
    @DisplayName("Bot should be in correct package")
    void testBotPackage() {
        assertEquals("org.swiftbeard", Bot.class.getPackageName(),
                     "Bot should be in org.swiftbeard package");
    }
}

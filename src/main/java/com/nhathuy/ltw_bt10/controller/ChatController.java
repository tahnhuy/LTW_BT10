package com.nhathuy.ltw_bt10.controller;

import com.nhathuy.ltw_bt10.model.ChatMessage;
import com.nhathuy.ltw_bt10.model.Message;
import com.nhathuy.ltw_bt10.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * WebSocket Controller for real-time chat messaging
 * Handles STOMP messages and broadcasts to subscribers
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Handle incoming chat messages via WebSocket
     * Message mapping: /app/chat.sendMessage
     * Broadcasts to: /topic/conversation/{conversationId}
     *
     * @param chatMessage The chat message DTO
     * @param headerAccessor STOMP header accessor
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("WebSocket: Received message for conversation: {} from: {}", 
                chatMessage.getConversationId(), 
                chatMessage.getSenderName());

        try {
            // Save message to database
            Message savedMessage = chatService.saveMessage(chatMessage);
            log.info("WebSocket: Message saved with ID: {}", savedMessage.getMessageId());

            // Broadcast to specific conversation topic
            String destination = "/topic/conversation/" + chatMessage.getConversationId();
            messagingTemplate.convertAndSend(destination, chatMessage);
            log.info("WebSocket: Message broadcast to {}", destination);
            
        } catch (Exception e) {
            log.error("WebSocket: Error processing message for conversation: {}", 
                    chatMessage.getConversationId(), e);
            
            // Send error message
            ChatMessage errorMessage = new ChatMessage();
            errorMessage.setConversationId(chatMessage.getConversationId());
            errorMessage.setSenderName("System");
            errorMessage.setSenderType("SYSTEM");
            errorMessage.setContent("Error: Message could not be delivered");
            
            String destination = "/topic/conversation/" + chatMessage.getConversationId();
            messagingTemplate.convertAndSend(destination, errorMessage);
        }
    }

    /**
     * Handle user join notifications
     * Message mapping: /app/chat.addUser
     * Broadcasts to: /topic/conversation/{conversationId}
     *
     * @param chatMessage The chat message containing user info
     * @param headerAccessor STOMP header accessor
     */
    @MessageMapping("/chat.addUser")
    public void addUser(
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("WebSocket: User joined conversation: {} - User: {}", 
                chatMessage.getConversationId(), 
                chatMessage.getSenderName());

        // Add username in web socket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSenderName());
        headerAccessor.getSessionAttributes().put("conversationId", chatMessage.getConversationId());

        // Create join notification message
        ChatMessage joinMessage = new ChatMessage();
        joinMessage.setConversationId(chatMessage.getConversationId());
        joinMessage.setSenderName(chatMessage.getSenderName());
        joinMessage.setSenderType("SYSTEM");
        joinMessage.setContent(chatMessage.getSenderName() + " đã tham gia cuộc trò chuyện");

        // Broadcast join notification
        String destination = "/topic/conversation/" + chatMessage.getConversationId();
        messagingTemplate.convertAndSend(destination, joinMessage);
        log.info("WebSocket: Join notification sent to {}", destination);
    }

    /**
     * Handle typing indicator
     * Message mapping: /app/chat.typing
     * Broadcasts to: /topic/conversation/{conversationId}/typing
     *
     * @param chatMessage The chat message containing typing info
     */
    @MessageMapping("/chat.typing")
    public void userTyping(@Payload ChatMessage chatMessage) {
        log.debug("WebSocket: User typing in conversation: {} - User: {}", 
                chatMessage.getConversationId(), 
                chatMessage.getSenderName());
        
        // Broadcast typing indicator
        String destination = "/topic/conversation/" + chatMessage.getConversationId() + "/typing";
        messagingTemplate.convertAndSend(destination, chatMessage);
    }
}

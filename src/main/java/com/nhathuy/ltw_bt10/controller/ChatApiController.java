package com.nhathuy.ltw_bt10.controller;

import com.nhathuy.ltw_bt10.model.Conversation;
import com.nhathuy.ltw_bt10.model.Message;
import com.nhathuy.ltw_bt10.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller for chat operations
 * Handles HTTP requests for starting conversations and retrieving chat history
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ChatApiController {

    private final ChatService chatService;

    /**
     * Start or get existing conversation for a customer
     * GET /api/chat/start/{customerId}
     *
     * @param customerId Customer ID
     * @return Conversation object with conversationId that client should subscribe to
     */
    @GetMapping("/start/{customerId}")
    public ResponseEntity<Conversation> startConversation(@PathVariable String customerId) {
        log.info("REST API: Starting conversation for customer: {}", customerId);

        try {
            Conversation conversation = chatService.getOrCreateConversation(customerId);
            return ResponseEntity.ok(conversation);
        } catch (Exception e) {
            log.error("Error starting conversation for customer: {}", customerId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get conversation by ID
     * GET /api/chat/conversation/{conversationId}
     *
     * @param conversationId Conversation ID
     * @return Conversation object
     */
    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<Conversation> getConversation(@PathVariable Integer conversationId) {
        log.info("REST API: Getting conversation: {}", conversationId);

        return chatService.getConversationById(conversationId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get message history for a conversation
     * GET /api/chat/messages/{conversationId}
     *
     * @param conversationId Conversation ID
     * @return List of messages
     */
    @GetMapping("/messages/{conversationId}")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Integer conversationId) {
        log.info("REST API: Getting messages for conversation: {}", conversationId);

        try {
            List<Message> messages = chatService.getMessagesByConversationId(conversationId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("Error getting messages for conversation: {}", conversationId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Update conversation status
     * PUT /api/chat/conversation/{conversationId}/status
     *
     * @param conversationId Conversation ID
     * @param statusUpdate Map containing new status
     * @return Updated conversation
     */
    @PutMapping("/conversation/{conversationId}/status")
    public ResponseEntity<Conversation> updateStatus(
            @PathVariable Integer conversationId,
            @RequestBody Map<String, String> statusUpdate) {
        log.info("REST API: Updating conversation {} status", conversationId);

        try {
            String newStatus = statusUpdate.get("status");
            if (newStatus == null || newStatus.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Conversation conversation = chatService.updateConversationStatus(conversationId, newStatus);
            return ResponseEntity.ok(conversation);
        } catch (Exception e) {
            log.error("Error updating conversation status: {}", conversationId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get all conversations (for admin dashboard)
     * GET /api/chat/conversations/all
     *
     * @return List of all conversations
     */
    @GetMapping("/conversations/all")
    public ResponseEntity<List<Conversation>> getAllConversations() {
        log.info("REST API: Getting all conversations");

        try {
            List<Conversation> conversations = chatService.getAllConversations();
            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            log.error("Error getting all conversations", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Health check endpoint
     * GET /api/chat/health
     *
     * @return Health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Chat API");
        return ResponseEntity.ok(response);
    }
}

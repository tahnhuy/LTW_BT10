package com.nhathuy.ltw_bt10.service;

import com.nhathuy.ltw_bt10.model.ChatMessage;
import com.nhathuy.ltw_bt10.model.Conversation;
import com.nhathuy.ltw_bt10.model.Message;
import com.nhathuy.ltw_bt10.repository.ConversationRepository;
import com.nhathuy.ltw_bt10.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    /**
     * Get or create a conversation for a customer
     * If there's an existing ACTIVE or PENDING conversation, return it
     * Otherwise, create a new PENDING conversation
     *
     * @param customerId Customer ID
     * @return Conversation object
     */
    @Transactional
    public Conversation getOrCreateConversation(String customerId) {
        log.info("Getting or creating conversation for customer: {}", customerId);

        // Try to find existing ACTIVE or PENDING conversation
        List<String> activeStatuses = Arrays.asList("ACTIVE", "PENDING");
        Optional<Conversation> existingConversation = conversationRepository
                .findMostRecentByCustomerIdAndStatusIn(customerId, activeStatuses);

        if (existingConversation.isPresent()) {
            log.info("Found existing conversation: {}", existingConversation.get().getConversationId());
            return existingConversation.get();
        }

        // Create new conversation with PENDING status
        Conversation newConversation = new Conversation();
        newConversation.setCustomerId(customerId);
        newConversation.setStatus("PENDING");

        Conversation savedConversation = conversationRepository.save(newConversation);
        log.info("Created new conversation: {}", savedConversation.getConversationId());

        return savedConversation;
    }

    /**
     * Save a chat message to the database
     * Converts ChatMessage DTO to Message entity and persists it
     *
     * @param chatMessage ChatMessage DTO
     * @return Saved Message entity
     */
    @Transactional
    public Message saveMessage(ChatMessage chatMessage) {
        log.info("Saving message for conversation: {}", chatMessage.getConversationId());

        // Parse conversation ID
        Integer conversationId = Integer.parseInt(chatMessage.getConversationId());

        // Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found: " + conversationId));

        // Create and save message
        Message message = new Message();
        message.setConversation(conversation);
        message.setSenderName(chatMessage.getSenderName());
        message.setSenderType(chatMessage.getSenderType());
        message.setContent(chatMessage.getContent());

        Message savedMessage = messageRepository.save(message);
        log.info("Message saved with ID: {}", savedMessage.getMessageId());

        // Update conversation status to ACTIVE if it was PENDING
        if ("PENDING".equals(conversation.getStatus())) {
            conversation.setStatus("ACTIVE");
            conversationRepository.save(conversation);
            log.info("Conversation status updated to ACTIVE");
        }

        return savedMessage;
    }

    /**
     * Get all messages for a specific conversation
     *
     * @param conversationId Conversation ID
     * @return List of messages ordered by sent time
     */
    @Transactional(readOnly = true)
    public List<Message> getMessagesByConversationId(Integer conversationId) {
        log.info("Fetching messages for conversation: {}", conversationId);
        return messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);
    }

    /**
     * Get conversation by ID
     *
     * @param conversationId Conversation ID
     * @return Conversation object
     */
    @Transactional(readOnly = true)
    public Optional<Conversation> getConversationById(Integer conversationId) {
        return conversationRepository.findById(conversationId);
    }

    /**
     * Update conversation status
     *
     * @param conversationId Conversation ID
     * @param status New status
     * @return Updated conversation
     */
    @Transactional
    public Conversation updateConversationStatus(Integer conversationId, String status) {
        log.info("Updating conversation {} status to {}", conversationId, status);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found: " + conversationId));

        conversation.setStatus(status);
        return conversationRepository.save(conversation);
    }

    /**
     * Get all conversations (for admin dashboard)
     *
     * @return List of all conversations ordered by updated time
     */
    @Transactional(readOnly = true)
    public List<Conversation> getAllConversations() {
        log.info("Fetching all conversations");
        return conversationRepository.findAll();
    }
}

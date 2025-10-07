package com.nhathuy.ltw_bt10.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO class for transferring chat messages via WebSocket
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    private String conversationId;
    private String senderName;
    private String content;
    private String senderType; // CUSTOMER, ADMIN
}

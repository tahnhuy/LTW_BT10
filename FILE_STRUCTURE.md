# Cấu Trúc File - Ứng Dụng Chat Hỗ Trợ Khách Hàng

## Tổng Quan Dự Án

Ứng dụng chat real-time sử dụng Spring Boot, WebSocket (STOMP), và SQL Server.

---

## 📁 Cấu Trúc Thư Mục

```
LTW_BT10/
│
├── pom.xml                                    # Maven dependencies
├── database_setup.sql                         # SQL script tạo database
├── README.md                                  # Tài liệu tổng hợp đầy đủ
├── FILE_STRUCTURE.md                          # File này
│
├── src/
│   ├── main/
│   │   ├── java/com/nhathuy/ltw_bt10/
│   │   │   │
│   │   │   ├── config/
│   │   │   │   └── WebSocketConfig.java       # Cấu hình WebSocket & STOMP
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── Conversation.java          # Entity - Bảng Conversations
│   │   │   │   ├── Message.java               # Entity - Bảng Messages
│   │   │   │   └── ChatMessage.java           # DTO - WebSocket message
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── ConversationRepository.java # JPA Repository
│   │   │   │   └── MessageRepository.java      # JPA Repository
│   │   │   │
│   │   │   ├── service/
│   │   │   │   └── ChatService.java           # Business logic
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── ChatApiController.java     # REST API endpoints
│   │   │   │   └── ChatController.java        # WebSocket handlers
│   │   │   │
│   │   │   ├── LtwBt10Application.java        # Main application
│   │   │   └── ServletInitializer.java        # WAR deployment
│   │   │
│   │   └── resources/
│   │       ├── application.properties          # Database & server config
│   │       └── static/
│   │           ├── index.html                 # Trang chủ
│   │           ├── customer-chat.html         # Customer chat UI
│   │           ├── admin-dashboard.html       # Admin dashboard UI
│   │           └── chat-client.html           # Old version
│   │
│   └── test/
│       └── java/com/nhathuy/ltw_bt10/
│           └── LtwBt10ApplicationTests.java
│
└── target/                                     # Build output (generated)
```

---

## 📄 Chi Tiết Các File

### 1. **pom.xml**
**Mục đích:** Maven configuration với các dependencies cần thiết

**Dependencies chính:**
- `spring-boot-starter-web` - REST API
- `spring-boot-starter-websocket` - WebSocket support
- `spring-boot-starter-data-jpa` - Database ORM
- `mssql-jdbc` - SQL Server driver
- `lombok` - Code generation

---

### 2. **application.properties**
**Đường dẫn:** `src/main/resources/application.properties`

**Mục đích:** Cấu hình database và server

**Nội dung chính:**
```properties
# Database
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=LTW_BT10
spring.datasource.username=sa
spring.datasource.password=nhathuy

# JPA
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

# Server
server.port=8080
```

---

### 3. **WebSocketConfig.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/config/WebSocketConfig.java`

**Mục đích:** Cấu hình WebSocket và STOMP protocol

**Chức năng:**
- Endpoint: `/ws-chat` (với SockJS fallback)
- App Prefix: `/app`
- Broker Prefix: `/topic`
- CORS enabled

---

### 4. **Model Classes**

#### 4.1 **Conversation.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/model/Conversation.java`

**Mục đích:** Entity ánh xạ bảng `Conversations`

**Fields:**
- `conversationId` (PK, auto-increment)
- `customerId` (String)
- `status` (PENDING/ACTIVE/CLOSED)
- `createdAt`, `updatedAt` (timestamps)

#### 4.2 **Message.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/model/Message.java`

**Mục đích:** Entity ánh xạ bảng `Messages`

**Fields:**
- `messageId` (PK, auto-increment)
- `conversation` (ManyToOne relationship)
- `senderName`, `senderType`, `content`
- `sentAt` (timestamp)

#### 4.3 **ChatMessage.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/model/ChatMessage.java`

**Mục đích:** DTO để truyền tin nhắn qua WebSocket

**Fields:**
- `conversationId` (String)
- `senderName`, `content`, `senderType`

---

### 5. **Repository Interfaces**

#### 5.1 **ConversationRepository.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/repository/ConversationRepository.java`

**Mục đích:** Data access cho Conversation

**Methods:**
- `findByCustomerIdAndStatusIn()` - Tìm conversation theo customer và status
- `findMostRecentByCustomerIdAndStatusIn()` - Lấy conversation gần nhất

#### 5.2 **MessageRepository.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/repository/MessageRepository.java`

**Mục đích:** Data access cho Message

**Methods:**
- `findByConversationIdOrderBySentAtAsc()` - Lấy messages theo conversation

---

### 6. **ChatService.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/service/ChatService.java`

**Mục đích:** Business logic layer

**Methods:**
- `getOrCreateConversation(customerId)` - Tìm/tạo conversation
- `saveMessage(chatMessage)` - Lưu tin nhắn vào DB
- `getMessagesByConversationId(conversationId)` - Lấy lịch sử
- `updateConversationStatus()` - Cập nhật trạng thái

**Features:**
- `@Transactional` support
- Tự động chuyển status PENDING → ACTIVE
- Logging với SLF4J

---

### 7. **Controllers**

#### 7.1 **ChatApiController.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/controller/ChatApiController.java`

**Mục đích:** REST API endpoints

**Endpoints:**
- `GET /api/chat/start/{customerId}` - Bắt đầu chat
- `GET /api/chat/conversation/{conversationId}` - Lấy conversation
- `GET /api/chat/messages/{conversationId}` - Lấy messages
- `PUT /api/chat/conversation/{conversationId}/status` - Update status
- `GET /api/chat/health` - Health check

#### 7.2 **ChatController.java**
**Đường dẫn:** `src/main/java/com/nhathuy/ltw_bt10/controller/ChatController.java`

**Mục đích:** WebSocket message handlers

**Message Mappings:**
- `/app/chat.sendMessage` → `/topic/conversation/{conversationId}`
- `/app/chat.addUser` → `/topic/conversation/{conversationId}`
- `/app/chat.typing` → `/topic/conversation/{conversationId}/typing`

---

### 8. **database_setup.sql**
**Đường dẫn:** `database_setup.sql` (root)

**Mục đích:** SQL script để tạo database

**Nội dung:**
- Tạo database `LTW_BT10`
- Tạo tables: `Conversations`, `Messages`
- Tạo indexes để tối ưu performance
- Tạo triggers cho auto-update timestamps
- Tạo views: `vw_ActiveConversations`, `vw_ConversationDetails`
- Tạo stored procedures
- Insert sample data

---

### 9. **chat-client.html**
**Đường dẫn:** `src/main/resources/static/chat-client.html`

**Mục đích:** HTML client để test ứng dụng

**Features:**
- Modern UI với CSS gradient
- SockJS + STOMP.js integration
- Real-time messaging
- Typing indicator
- Message history loading
- Responsive design

**Cách sử dụng:**
1. Start Spring Boot app
2. Mở browser: `http://localhost:8080/chat-client.html`
3. Nhập Customer ID và tên
4. Bắt đầu chat

---

### 10. **README_CHAT.md**
**Đường dẫn:** `README_CHAT.md` (root)

**Mục đích:** Tài liệu hướng dẫn đầy đủ

**Nội dung:**
- Tổng quan dự án
- Cấu trúc package
- SQL scripts
- API documentation
- WebSocket protocol
- Client examples (JavaScript)
- Testing instructions
- Troubleshooting guide

---

## 🚀 Cách Chạy Ứng Dụng

### Bước 1: Setup Database
```bash
# Chạy SQL script trong SQL Server Management Studio
# File: database_setup.sql
```

### Bước 2: Cấu hình Database
```properties
# Cập nhật application.properties nếu cần
spring.datasource.username=sa
spring.datasource.password=nhathuy
```

### Bước 3: Build và Run
```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

### Bước 4: Test
```
# REST API
http://localhost:8080/api/chat/health

# Web Client
http://localhost:8080/chat-client.html
```

---

## 📊 Database Schema

### Table: Conversations
| Column | Type | Description |
|--------|------|-------------|
| conversation_id | INT (PK) | Auto-increment |
| customer_id | NVARCHAR(50) | Customer identifier |
| status | NVARCHAR(20) | PENDING/ACTIVE/CLOSED |
| created_at | DATETIME2 | Creation timestamp |
| updated_at | DATETIME2 | Last update timestamp |

### Table: Messages
| Column | Type | Description |
|--------|------|-------------|
| message_id | INT (PK) | Auto-increment |
| conversation_id | INT (FK) | Reference to Conversations |
| sender_name | NVARCHAR(100) | Sender's name |
| sender_type | NVARCHAR(20) | CUSTOMER/ADMIN/SYSTEM |
| content | NVARCHAR(MAX) | Message content |
| sent_at | DATETIME2 | Send timestamp |

---

## 🔌 WebSocket Flow

```
1. Client → GET /api/chat/start/{customerId}
   Server → Return conversationId

2. Client → Connect to /ws-chat (SockJS)
   Client → Subscribe to /topic/conversation/{conversationId}

3. Client → Send to /app/chat.sendMessage
   Server → Save to database
   Server → Broadcast to /topic/conversation/{conversationId}
   All Clients → Receive message
```

---

## 📦 Dependencies Summary

| Dependency | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.5.6 | Framework |
| Spring Web | - | REST API |
| Spring WebSocket | - | WebSocket support |
| Spring Data JPA | - | Database ORM |
| SQL Server JDBC | - | Database driver |
| Lombok | - | Code generation |
| SockJS Client | 1.x | WebSocket fallback |
| STOMP.js | 2.3.3 | STOMP protocol |

---

## 🎯 Key Features

✅ Real-time bidirectional communication
✅ Automatic conversation management
✅ Message persistence in SQL Server
✅ Typing indicators
✅ Message history loading
✅ Connection status tracking
✅ CORS enabled for testing
✅ Transaction management
✅ Comprehensive logging
✅ Modern responsive UI

---

## 📝 Notes

- **Port:** Application chạy trên port 8080
- **Database:** SQL Server với database name `LTW_BT10`
- **WebSocket:** Sử dụng STOMP over SockJS
- **Security:** Chưa implement authentication (có thể thêm Spring Security)
- **Scalability:** Có thể scale với Redis message broker

---

## 🔧 Customization

### Thay đổi port
```properties
# application.properties
server.port=9090
```

### Thêm authentication
```java
// Implement Spring Security
// Add JWT token validation
```

### Thêm file upload
```java
// Add MultipartFile support
// Store files in database or file system
```

---

## 📞 Support

Nếu có vấn đề, kiểm tra:
1. SQL Server đang chạy
2. Database đã được tạo
3. Connection string đúng
4. Port 8080 không bị chiếm dụng
5. Browser console cho WebSocket errors

---

**Tác giả:** Nhật Huy  
**Dự án:** LTW_BT10 - Chat Application  
**Năm:** 2025

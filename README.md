# 💬 Ứng Dụng Chat Hỗ Trợ Khách Hàng - LTW_BT10

## 📋 Tổng Quan Dự Án

Ứng dụng chat real-time hỗ trợ khách hàng được xây dựng bằng **Spring Boot**, **WebSocket (STOMP)**, và **SQL Server**.

### 🎯 Mục Đích
- Cho phép khách hàng chat với admin real-time
- Admin quản lý nhiều conversations đồng thời
- Lưu trữ lịch sử tin nhắn vào database
- Giao diện đẹp, hiện đại, dễ sử dụng

### ⚡ Công Nghệ Sử Dụng
- **Backend:** Spring Boot 3.5.6
- **WebSocket:** STOMP over SockJS
- **Database:** SQL Server
- **ORM:** Spring Data JPA / Hibernate
- **Frontend:** HTML5, CSS3, JavaScript
- **Build Tool:** Maven

---

## 🏗️ Cấu Trúc Dự Án

```
LTW_BT10/
├── pom.xml                                    # Maven dependencies
├── database_setup.sql                         # SQL script tạo database
├── FILE_STRUCTURE.md                          # Tài liệu cấu trúc
├── README.md                                  # File này
│
├── src/
│   ├── main/
│   │   ├── java/com/nhathuy/ltw_bt10/
│   │   │   ├── config/
│   │   │   │   └── WebSocketConfig.java       # Cấu hình WebSocket
│   │   │   ├── model/
│   │   │   │   ├── Conversation.java          # Entity
│   │   │   │   ├── Message.java               # Entity
│   │   │   │   └── ChatMessage.java           # DTO
│   │   │   ├── repository/
│   │   │   │   ├── ConversationRepository.java
│   │   │   │   └── MessageRepository.java
│   │   │   ├── service/
│   │   │   │   └── ChatService.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatApiController.java     # REST API
│   │   │   │   └── ChatController.java        # WebSocket
│   │   │   ├── LtwBt10Application.java
│   │   │   └── ServletInitializer.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html                 # Trang chủ
│   │           ├── customer-chat.html         # Customer chat
│   │           ├── admin-dashboard.html       # Admin dashboard
│   │           └── chat-client.html           # Old version
│   └── test/
└── target/
```

---

## 🚀 Hướng Dẫn Cài Đặt & Chạy

### Bước 1: Cài Đặt Database

#### 1.1. Mở SQL Server Management Studio

#### 1.2. Chạy Script
```sql
-- Copy toàn bộ nội dung file: database_setup.sql
-- Paste vào SSMS và Execute (F5)
```

Script sẽ tạo:
- Database `LTW_BT10`
- Table `Conversations` (lưu cuộc trò chuyện)
- Table `Messages` (lưu tin nhắn)
- Indexes (tối ưu performance)
- Triggers (auto-update timestamps)
- Views (query tiện lợi)
- Sample data (dữ liệu mẫu)

#### 1.3. Verify
```sql
USE LTW_BT10;
SELECT * FROM Conversations;
SELECT * FROM Messages;
```

---

### Bước 2: Cấu Hình Application

#### 2.1. Kiểm tra `application.properties`
```properties
# File: src/main/resources/application.properties

spring.application.name=LTW_BT10

# Database Configuration
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=LTW_BT10;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=nhathuy
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.SQLServerDialect
spring.jpa.properties.hibernate.format_sql=true

# Server Configuration
server.port=8080
```

#### 2.2. Cập nhật nếu cần
- Thay `username` và `password` nếu khác
- Thay `localhost:1433` nếu SQL Server ở server khác

---

### Bước 3: Build & Run Application

#### Option A: Maven Command Line
```bash
# Mở terminal tại thư mục project
cd c:\Users\ngnha\OneDrive\Documents\Code\Java\LTW_BT10

# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

#### Option B: IDE (IntelliJ IDEA / Eclipse)
1. Mở project trong IDE
2. Tìm file `LtwBt10Application.java`
3. Right-click → Run 'LtwBt10Application'

#### 3.1. Kiểm tra Console
```
Started LtwBt10Application in X.XXX seconds (JVM running for X.XXX)
```

✅ Application đang chạy trên `http://localhost:8080`

---

### Bước 4: Truy Cập & Test

#### 4.1. Trang Chủ
```
http://localhost:8080/
```

#### 4.2. Customer Chat (Khách hàng)
```
http://localhost:8080/customer-chat.html
```
- Nhập Customer ID: `customer001`
- Nhập tên: `Nguyễn Văn A`
- Bắt đầu chat

#### 4.3. Admin Dashboard
```
http://localhost:8080/admin-dashboard.html
```
- Xem tất cả conversations
- Click vào conversation để chat
- Trả lời khách hàng real-time

#### 4.4. Health Check
```
http://localhost:8080/api/chat/health
```
Response:
```json
{
  "status": "UP",
  "service": "Chat API"
}
```

---

## 🎯 Tính Năng Chính

### 1. Customer Chat (`customer-chat.html`)

#### ✨ Features
- ✅ **Real-time messaging** - Gửi/nhận tin nhắn ngay lập tức
- ✅ **Beautiful UI** - Giao diện gradient đẹp, hiện đại
- ✅ **Quick replies** - 3 nút gửi nhanh (Xin chào, Cần hỗ trợ, Cảm ơn)
- ✅ **Typing indicators** - Thấy khi admin đang nhập
- ✅ **Message history** - Tự động load tin nhắn cũ
- ✅ **Connection status** - Hiển thị trạng thái kết nối
- ✅ **Welcome message** - Chào mừng khi bắt đầu
- ✅ **Mobile-friendly** - Responsive design

#### 🎨 Giao Diện
- **Login screen**: Nhập Customer ID và tên
- **Chat screen**: 
  - Header với avatar và status
  - Messages area (customer bên phải màu tím, admin bên trái màu trắng)
  - Typing indicator với animation
  - Quick reply buttons
  - Input box với nút gửi

#### 💡 Cách Sử Dụng
1. Truy cập `http://localhost:8080/customer-chat.html`
2. Nhập Customer ID (vd: `customer001`)
3. Nhập tên (vd: `Nguyễn Văn A`)
4. Click "Bắt đầu chat"
5. Gửi tin nhắn hoặc dùng quick replies
6. Nhận trả lời từ admin real-time

---

### 2. Admin Dashboard (`admin-dashboard.html`)

#### ✨ Features
- ✅ **Conversation list** - Xem tất cả conversations
- ✅ **Search & filter** - Tìm kiếm và lọc theo status
- ✅ **Real-time updates** - Nhận tin nhắn mới ngay lập tức
- ✅ **Multi-chat** - Chat với nhiều khách hàng đồng thời
- ✅ **Message history** - Load lịch sử đầy đủ
- ✅ **Status management** - Đóng/mở conversations
- ✅ **Auto refresh** - Tự động refresh danh sách mỗi 30s
- ✅ **Typing indicators** - Biết khi customer đang nhập

#### 🎨 Giao Diện
- **Sidebar (trái)**:
  - Header với admin info
  - Search box
  - Filter tabs (Tất cả/Chờ/Đang chat/Đã đóng)
  - Danh sách conversations với status badge

- **Chat area (phải)**:
  - Header với customer info
  - Messages container
  - Typing indicator
  - Input box

#### 💡 Cách Sử Dụng
1. Truy cập `http://localhost:8080/admin-dashboard.html`
2. Xem danh sách conversations bên trái
3. Click vào conversation để mở chat
4. Đọc tin nhắn từ customer
5. Gửi trả lời
6. Customer nhận real-time
7. Đóng conversation khi xong

---

### 3. REST API Endpoints

#### 3.1. Health Check
```
GET /api/chat/health
Response: {"status":"UP","service":"Chat API"}
```

#### 3.2. Start/Get Conversation
```
GET /api/chat/start/{customerId}
Response: Conversation object
```

#### 3.3. Get All Conversations (Admin)
```
GET /api/chat/conversations/all
Response: List<Conversation>
```

#### 3.4. Get Conversation by ID
```
GET /api/chat/conversation/{conversationId}
Response: Conversation object
```

#### 3.5. Get Messages
```
GET /api/chat/messages/{conversationId}
Response: List<Message>
```

#### 3.6. Update Status
```
PUT /api/chat/conversation/{conversationId}/status
Body: {"status": "CLOSED"}
Response: Updated Conversation
```

---

### 4. WebSocket Protocol

#### 4.1. Connection
```
Endpoint: /ws-chat (SockJS)
Protocol: STOMP
```

#### 4.2. Subscribe
```
/topic/conversation/{conversationId}           # Nhận tin nhắn
/topic/conversation/{conversationId}/typing    # Nhận typing indicator
```

#### 4.3. Send
```
/app/chat.sendMessage    # Gửi tin nhắn
/app/chat.addUser        # Join notification
/app/chat.typing         # Typing indicator
```

#### 4.4. Message Format (ChatMessage DTO)
```json
{
  "conversationId": "1",
  "senderName": "Nguyễn Văn A",
  "content": "Xin chào",
  "senderType": "CUSTOMER"
}
```

---

## 📊 Database Schema

### Table: Conversations
| Column | Type | Description |
|--------|------|-------------|
| conversation_id | INT (PK, Identity) | ID cuộc trò chuyện |
| customer_id | NVARCHAR(50) | ID khách hàng |
| status | NVARCHAR(20) | PENDING/ACTIVE/CLOSED |
| created_at | DATETIME2 | Thời gian tạo |
| updated_at | DATETIME2 | Thời gian cập nhật |

### Table: Messages
| Column | Type | Description |
|--------|------|-------------|
| message_id | INT (PK, Identity) | ID tin nhắn |
| conversation_id | INT (FK) | ID cuộc trò chuyện |
| sender_name | NVARCHAR(100) | Tên người gửi |
| sender_type | NVARCHAR(20) | CUSTOMER/ADMIN/SYSTEM |
| content | NVARCHAR(MAX) | Nội dung tin nhắn |
| sent_at | DATETIME2 | Thời gian gửi |

### Relationships
- `Messages.conversation_id` → `Conversations.conversation_id` (CASCADE DELETE)

### Indexes
- `IDX_Conversations_CustomerId_Status` - Tối ưu tìm kiếm
- `IDX_Messages_ConversationId_SentAt` - Tối ưu load messages
- `IDX_Conversations_UpdatedAt` - Tối ưu sắp xếp

---

## 🔄 Luồng Hoạt Động

### Flow 1: Customer Bắt Đầu Chat

```
1. Customer mở customer-chat.html
2. Nhập Customer ID và tên
3. Click "Bắt đầu chat"
   ↓
4. Frontend gọi: GET /api/chat/start/{customerId}
   ↓
5. Backend:
   - Tìm conversation ACTIVE/PENDING của customer
   - Nếu có: trả về conversation đó
   - Nếu không: tạo mới với status PENDING
   ↓
6. Frontend nhận conversationId
   ↓
7. Frontend kết nối WebSocket: /ws-chat
   ↓
8. Frontend subscribe: /topic/conversation/{conversationId}
   ↓
9. Frontend gửi join notification: /app/chat.addUser
   ↓
10. Ready to chat!
```

### Flow 2: Gửi Tin Nhắn

```
1. Customer nhập tin nhắn và gửi
   ↓
2. Frontend gửi qua WebSocket: /app/chat.sendMessage
   Payload: ChatMessage {conversationId, senderName, content, senderType}
   ↓
3. Backend ChatController nhận message:
   - Lưu vào database (Messages table)
   - Nếu conversation PENDING → chuyển ACTIVE
   ↓
4. Backend broadcast qua WebSocket:
   messagingTemplate.convertAndSend("/topic/conversation/{conversationId}", chatMessage)
   ↓
5. Tất cả clients đang subscribe nhận tin nhắn:
   - Customer thấy tin nhắn của mình
   - Admin thấy tin nhắn của customer
   ↓
6. Tin nhắn hiển thị real-time trên cả 2 bên
```

### Flow 3: Admin Trả Lời

```
1. Admin mở admin-dashboard.html
   ↓
2. Frontend gọi: GET /api/chat/conversations/all
   ↓
3. Backend trả về tất cả conversations
   ↓
4. Admin thấy danh sách, click vào conversation
   ↓
5. Frontend gọi: GET /api/chat/messages/{conversationId}
   ↓
6. Backend trả về lịch sử tin nhắn
   ↓
7. Admin thấy tin nhắn từ customer
   ↓
8. Admin nhập và gửi trả lời
   ↓
9. Tin nhắn gửi qua WebSocket (giống Flow 2)
   ↓
10. Customer nhận tin nhắn real-time
```

---

## 🧪 Testing

### Test Case 1: Customer Chat với Admin

**Scenario:** Khách hàng mới chat lần đầu

**Steps:**
1. **Tab 1 - Customer:**
   ```
   http://localhost:8080/customer-chat.html
   Customer ID: customer001
   Tên: Nguyễn Văn A
   Gửi: "Xin chào, tôi cần hỗ trợ"
   ```

2. **Tab 2 - Admin:**
   ```
   http://localhost:8080/admin-dashboard.html
   → Thấy conversation mới (badge "Chờ")
   → Click vào conversation
   → Thấy tin nhắn "Xin chào, tôi cần hỗ trợ"
   → Trả lời: "Chào bạn, tôi có thể giúp gì?"
   ```

3. **Tab 1 - Customer:**
   ```
   → Nhận tin nhắn admin NGAY LẬP TỨC
   → Thấy "Admin đang nhập..." khi admin gõ
   → Trả lời tiếp
   ```

**Expected Result:**
- ✅ Tin nhắn hiển thị real-time
- ✅ Không cần refresh
- ✅ Typing indicators hoạt động
- ✅ Tin nhắn lưu vào database

### Test Case 2: Multiple Customers

**Scenario:** Admin chat với nhiều khách hàng

**Steps:**
1. Mở 3 tabs customer với ID khác nhau
2. Tất cả gửi tin nhắn
3. Admin thấy 3 conversations
4. Admin trả lời từng người
5. Mỗi customer chỉ nhận tin nhắn của mình

**Expected Result:**
- ✅ Messages không bị lẫn lộn
- ✅ Mỗi conversation độc lập
- ✅ Admin quản lý được nhiều chats

### Test Case 3: Message History

**Scenario:** Customer quay lại chat cũ

**Steps:**
1. Customer chat và đóng browser
2. Mở lại customer-chat.html
3. Nhập cùng Customer ID
4. Bắt đầu chat

**Expected Result:**
- ✅ Load lại lịch sử tin nhắn cũ
- ✅ Có thể tiếp tục chat
- ✅ Không mất data

---

## 🔧 Troubleshooting

### Problem 1: Tin nhắn không hiển thị

**Triệu chứng:**
- Gửi tin nhắn nhưng không thấy
- WebSocket kết nối nhưng không broadcast

**Giải pháp:**
- ✅ Đã fix bằng cách sử dụng `SimpMessagingTemplate`
- Restart application: `mvn spring-boot:run`
- Clear browser cache

**Kiểm tra:**
```
Spring Boot Console phải thấy:
WebSocket: Received message for conversation: 1
WebSocket: Message saved with ID: 123
WebSocket: Message broadcast to /topic/conversation/1
```

### Problem 2: Database connection error

**Triệu chứng:**
```
Cannot connect to SQL Server
```

**Giải pháp:**
1. Kiểm tra SQL Server đang chạy
2. Verify credentials trong `application.properties`
3. Test connection trong SSMS
4. Kiểm tra database `LTW_BT10` tồn tại

### Problem 3: WebSocket không kết nối

**Triệu chứng:**
```
Failed to connect to ws://localhost:8080/ws-chat
```

**Giải pháp:**
1. Kiểm tra Spring Boot đang chạy
2. Kiểm tra port 8080 không bị chiếm
3. Restart application
4. Kiểm tra firewall

### Problem 4: Admin không thấy conversations

**Giải pháp:**
1. Tạo conversation test:
   ```
   GET http://localhost:8080/api/chat/start/customer001
   ```
2. Refresh admin dashboard
3. Kiểm tra database:
   ```sql
   SELECT * FROM Conversations;
   ```

---

## 📦 Dependencies (pom.xml)

### Core Dependencies
```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Database -->
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Utilities -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

---

## 🎓 Kiến Thức Áp Dụng

### Backend
- ✅ Spring Boot 3.x
- ✅ Spring WebSocket với STOMP
- ✅ Spring Data JPA
- ✅ RESTful API design
- ✅ WebSocket real-time communication
- ✅ Transaction management
- ✅ Repository pattern
- ✅ Service layer pattern
- ✅ DTO pattern

### Frontend
- ✅ SockJS client
- ✅ STOMP.js protocol
- ✅ WebSocket programming
- ✅ Async/await JavaScript
- ✅ Fetch API
- ✅ DOM manipulation
- ✅ CSS animations
- ✅ Responsive design

### Database
- ✅ SQL Server
- ✅ Database design
- ✅ Foreign keys & constraints
- ✅ Indexes optimization
- ✅ Triggers
- ✅ Views

---

## 🚀 Deployment

### Build WAR File
```bash
mvn clean package
```

Output: `target/LTW_BT10-0.0.1-SNAPSHOT.war`

### Deploy to Tomcat
```bash
# Copy WAR file to Tomcat webapps/
cp target/LTW_BT10-0.0.1-SNAPSHOT.war /path/to/tomcat/webapps/
```

### Run as JAR
```bash
java -jar target/LTW_BT10-0.0.1-SNAPSHOT.jar
```

---

## 📈 Performance

### Optimizations Applied
- ✅ Database indexes
- ✅ Connection pooling
- ✅ Lazy loading
- ✅ Transaction management
- ✅ WebSocket for real-time (không polling)

### Scalability
- Có thể scale với Redis message broker
- Có thể deploy multiple instances
- Database có thể cluster

---

## 🔐 Security Notes

### Current Status
- ⚠️ Không có authentication
- ⚠️ CORS enabled cho tất cả origins
- ⚠️ Không có input validation
- ⚠️ Không có rate limiting

### Recommendations
- [ ] Thêm Spring Security
- [ ] Implement JWT authentication
- [ ] Add input validation
- [ ] Configure CORS properly
- [ ] Add rate limiting
- [ ] Implement HTTPS/TLS

---

## 📝 Changelog

### Version 1.0 (2025-10-07)

#### ✅ Hoàn Thành
- [x] Setup Spring Boot project
- [x] Cấu hình WebSocket với STOMP
- [x] Tạo database schema (SQL Server)
- [x] Implement JPA entities
- [x] Tạo repositories
- [x] Implement service layer
- [x] Tạo REST API endpoints
- [x] Implement WebSocket controllers
- [x] Tạo customer chat UI
- [x] Tạo admin dashboard UI
- [x] Fix WebSocket broadcast issue
- [x] Test end-to-end

#### 🐛 Bugs Fixed
- [x] Tin nhắn không hiển thị (fix bằng SimpMessagingTemplate)
- [x] WebSocket không broadcast đúng topic
- [x] 404 error khi truy cập root URL (thêm index.html)

---

## 👥 Team

**Developer:** Nhật Huy  
**Project:** LTW_BT10  
**Year:** 2025  
**Purpose:** Học tập và phát triển

---

## 📞 Support

### Nếu gặp vấn đề:
1. Kiểm tra Spring Boot console log
2. Kiểm tra browser console (F12)
3. Verify database connection
4. Test API endpoints
5. Restart application

### Useful Commands
```bash
# Health check
curl http://localhost:8080/api/chat/health

# Start conversation
curl http://localhost:8080/api/chat/start/customer001

# Check database
sqlcmd -S localhost -U sa -P nhathuy -Q "SELECT * FROM LTW_BT10.dbo.Conversations"
```

---

## 🎉 Kết Luận

Ứng dụng chat đã hoàn thành với đầy đủ tính năng:
- ✅ Real-time messaging
- ✅ Beautiful UI
- ✅ Admin dashboard
- ✅ Database persistence
- ✅ Message history
- ✅ Typing indicators
- ✅ Multiple conversations support

**Ready to use! Happy chatting! 💬🚀**

---

## 📚 Tài Liệu Tham Khảo

- [Spring WebSocket Documentation](https://docs.spring.io/spring-framework/reference/web/websocket.html)
- [STOMP Protocol](https://stomp.github.io/)
- [SockJS](https://github.com/sockjs/sockjs-client)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [SQL Server Documentation](https://docs.microsoft.com/en-us/sql/)

---

**Last Updated:** 2025-10-07  
**Version:** 1.0  
**Status:** ✅ Production Ready

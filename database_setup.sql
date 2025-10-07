-- =============================================
-- Database Setup Script for Chat Application
-- LTW_BT10 - Customer Support Chat System
-- =============================================

-- Tạo database
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'LTW_BT10')
BEGIN
    CREATE DATABASE LTW_BT10;
    PRINT 'Database LTW_BT10 created successfully';
END
ELSE
BEGIN
    PRINT 'Database LTW_BT10 already exists';
END
GO

USE LTW_BT10;
GO

-- =============================================
-- Drop existing tables if they exist (for clean setup)
-- =============================================
IF OBJECT_ID('dbo.Messages', 'U') IS NOT NULL
    DROP TABLE dbo.Messages;
GO

IF OBJECT_ID('dbo.Conversations', 'U') IS NOT NULL
    DROP TABLE dbo.Conversations;
GO

-- =============================================
-- Bảng Conversations
-- Lưu trữ thông tin các cuộc trò chuyện
-- =============================================
CREATE TABLE Conversations (
    conversation_id INT IDENTITY(1,1) PRIMARY KEY,
    customer_id NVARCHAR(50) NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    -- Constraints
    CONSTRAINT CHK_Status CHECK (status IN ('PENDING', 'ACTIVE', 'CLOSED'))
);
GO

PRINT 'Table Conversations created successfully';
GO

-- =============================================
-- Bảng Messages
-- Lưu trữ tin nhắn trong các cuộc trò chuyện
-- =============================================
CREATE TABLE Messages (
    message_id INT IDENTITY(1,1) PRIMARY KEY,
    conversation_id INT NOT NULL,
    sender_name NVARCHAR(100) NOT NULL,
    sender_type NVARCHAR(20) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    sent_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    -- Foreign Key
    CONSTRAINT FK_Messages_Conversations 
        FOREIGN KEY (conversation_id) 
        REFERENCES Conversations(conversation_id) 
        ON DELETE CASCADE,
    
    -- Constraints
    CONSTRAINT CHK_SenderType 
        CHECK (sender_type IN ('CUSTOMER', 'ADMIN', 'SYSTEM'))
);
GO

PRINT 'Table Messages created successfully';
GO

-- =============================================
-- Indexes để tối ưu hiệu suất truy vấn
-- =============================================

-- Index cho việc tìm kiếm conversation theo customer_id và status
CREATE INDEX IDX_Conversations_CustomerId_Status 
    ON Conversations(customer_id, status);
GO

-- Index cho việc tìm kiếm messages theo conversation_id và thời gian
CREATE INDEX IDX_Messages_ConversationId_SentAt 
    ON Messages(conversation_id, sent_at);
GO

-- Index cho việc tìm kiếm conversation theo thời gian cập nhật
CREATE INDEX IDX_Conversations_UpdatedAt 
    ON Conversations(updated_at DESC);
GO

PRINT 'Indexes created successfully';
GO

-- =============================================
-- Trigger để tự động cập nhật updated_at
-- =============================================
CREATE TRIGGER TR_Conversations_UpdateTimestamp
ON Conversations
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    
    UPDATE Conversations
    SET updated_at = GETDATE()
    FROM Conversations c
    INNER JOIN inserted i ON c.conversation_id = i.conversation_id;
END
GO

PRINT 'Trigger created successfully';
GO

-- =============================================
-- Dữ liệu mẫu (Sample Data)
-- =============================================

-- Thêm một số conversations mẫu
INSERT INTO Conversations (customer_id, status, created_at, updated_at)
VALUES 
    ('customer001', 'ACTIVE', DATEADD(HOUR, -2, GETDATE()), DATEADD(MINUTE, -5, GETDATE())),
    ('customer002', 'PENDING', DATEADD(HOUR, -1, GETDATE()), DATEADD(HOUR, -1, GETDATE())),
    ('customer003', 'CLOSED', DATEADD(DAY, -1, GETDATE()), DATEADD(HOUR, -12, GETDATE()));
GO

PRINT 'Sample conversations inserted';
GO

-- Thêm một số messages mẫu
INSERT INTO Messages (conversation_id, sender_name, sender_type, content, sent_at)
VALUES 
    -- Conversation 1
    (1, N'Nguyễn Văn A', 'CUSTOMER', N'Xin chào, tôi cần hỗ trợ về sản phẩm', DATEADD(HOUR, -2, GETDATE())),
    (1, N'Admin Support', 'ADMIN', N'Chào bạn! Tôi có thể giúp gì cho bạn?', DATEADD(MINUTE, -115, GETDATE())),
    (1, N'Nguyễn Văn A', 'CUSTOMER', N'Tôi muốn biết thông tin về chính sách đổi trả', DATEADD(MINUTE, -110, GETDATE())),
    (1, N'Admin Support', 'ADMIN', N'Chính sách đổi trả của chúng tôi là 30 ngày kể từ ngày mua hàng', DATEADD(MINUTE, -105, GETDATE())),
    
    -- Conversation 2
    (2, N'Trần Thị B', 'CUSTOMER', N'Xin chào, tôi cần tư vấn', DATEADD(HOUR, -1, GETDATE())),
    
    -- Conversation 3
    (3, N'Lê Văn C', 'CUSTOMER', N'Sản phẩm của tôi bị lỗi', DATEADD(DAY, -1, GETDATE())),
    (3, N'Admin Support', 'ADMIN', N'Xin lỗi về sự bất tiện này. Bạn có thể gửi hình ảnh sản phẩm không?', DATEADD(HOUR, -23, GETDATE())),
    (3, N'Lê Văn C', 'CUSTOMER', N'Đã gửi hình ảnh qua email', DATEADD(HOUR, -22, GETDATE())),
    (3, N'Admin Support', 'ADMIN', N'Cảm ơn bạn. Chúng tôi sẽ xử lý và liên hệ lại trong 24h', DATEADD(HOUR, -22, GETDATE())),
    (3, N'System', 'SYSTEM', N'Cuộc trò chuyện đã được đóng', DATEADD(HOUR, -12, GETDATE()));
GO

PRINT 'Sample messages inserted';
GO

-- =============================================
-- Views để truy vấn dữ liệu dễ dàng hơn
-- =============================================

-- View: Active Conversations với số lượng tin nhắn
CREATE VIEW vw_ActiveConversations AS
SELECT 
    c.conversation_id,
    c.customer_id,
    c.status,
    c.created_at,
    c.updated_at,
    COUNT(m.message_id) as message_count,
    MAX(m.sent_at) as last_message_at
FROM Conversations c
LEFT JOIN Messages m ON c.conversation_id = m.conversation_id
WHERE c.status IN ('ACTIVE', 'PENDING')
GROUP BY c.conversation_id, c.customer_id, c.status, c.created_at, c.updated_at;
GO

PRINT 'View vw_ActiveConversations created';
GO

-- View: Conversation Details với tin nhắn gần nhất
CREATE VIEW vw_ConversationDetails AS
SELECT 
    c.conversation_id,
    c.customer_id,
    c.status,
    c.created_at,
    c.updated_at,
    (SELECT COUNT(*) FROM Messages WHERE conversation_id = c.conversation_id) as total_messages,
    (SELECT TOP 1 content FROM Messages WHERE conversation_id = c.conversation_id ORDER BY sent_at DESC) as last_message,
    (SELECT TOP 1 sender_name FROM Messages WHERE conversation_id = c.conversation_id ORDER BY sent_at DESC) as last_sender,
    (SELECT TOP 1 sent_at FROM Messages WHERE conversation_id = c.conversation_id ORDER BY sent_at DESC) as last_message_time
FROM Conversations c;
GO

PRINT 'View vw_ConversationDetails created';
GO

-- =============================================
-- Stored Procedures
-- =============================================

-- Procedure: Lấy hoặc tạo conversation cho customer
CREATE PROCEDURE sp_GetOrCreateConversation
    @customer_id NVARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;
    
    DECLARE @conversation_id INT;
    
    -- Tìm conversation ACTIVE hoặc PENDING hiện có
    SELECT TOP 1 @conversation_id = conversation_id
    FROM Conversations
    WHERE customer_id = @customer_id 
        AND status IN ('ACTIVE', 'PENDING')
    ORDER BY updated_at DESC;
    
    -- Nếu không tìm thấy, tạo mới
    IF @conversation_id IS NULL
    BEGIN
        INSERT INTO Conversations (customer_id, status)
        VALUES (@customer_id, 'PENDING');
        
        SET @conversation_id = SCOPE_IDENTITY();
    END
    
    -- Trả về conversation
    SELECT * FROM Conversations WHERE conversation_id = @conversation_id;
END
GO

PRINT 'Stored procedure sp_GetOrCreateConversation created';
GO

-- Procedure: Lấy tin nhắn của conversation
CREATE PROCEDURE sp_GetConversationMessages
    @conversation_id INT
AS
BEGIN
    SET NOCOUNT ON;
    
    SELECT 
        message_id,
        conversation_id,
        sender_name,
        sender_type,
        content,
        sent_at
    FROM Messages
    WHERE conversation_id = @conversation_id
    ORDER BY sent_at ASC;
END
GO

PRINT 'Stored procedure sp_GetConversationMessages created';
GO

-- =============================================
-- Statistics và Information
-- =============================================

-- Hiển thị thống kê
SELECT 
    'Total Conversations' as Metric,
    COUNT(*) as Value
FROM Conversations
UNION ALL
SELECT 
    'Active Conversations',
    COUNT(*)
FROM Conversations
WHERE status = 'ACTIVE'
UNION ALL
SELECT 
    'Pending Conversations',
    COUNT(*)
FROM Conversations
WHERE status = 'PENDING'
UNION ALL
SELECT 
    'Closed Conversations',
    COUNT(*)
FROM Conversations
WHERE status = 'CLOSED'
UNION ALL
SELECT 
    'Total Messages',
    COUNT(*)
FROM Messages;
GO

PRINT '';
PRINT '=============================================';
PRINT 'Database setup completed successfully!';
PRINT '=============================================';
PRINT 'Database: LTW_BT10';
PRINT 'Tables: Conversations, Messages';
PRINT 'Views: vw_ActiveConversations, vw_ConversationDetails';
PRINT 'Stored Procedures: sp_GetOrCreateConversation, sp_GetConversationMessages';
PRINT '=============================================';
GO

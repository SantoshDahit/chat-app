# Chat Application with Spring Boot and Thymeleaf

A real-time chat application built with Spring Boot, WebSocket (STOMP), Thymeleaf, and MySQL.

## Features

- ✅ Real-time messaging using WebSocket
- ✅ Direct and group conversations
- ✅ Typing indicators
- ✅ Online/Offline status
- ✅ Message read receipts
- ✅ User authentication and registration
- ✅ Responsive UI design
- ✅ Message history

## Technologies Used

- **Backend**: Spring Boot 3.2.0, Spring Security, Spring WebSocket
- **Frontend**: Thymeleaf, HTML5, CSS3, JavaScript
- **Database**: MySQL
- **WebSocket**: STOMP over SockJS
- **Build Tool**: Maven

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chat_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=yourpassword
```

## Installation & Running

1. Clone the repository:
```bash
cd /Users/dalluoo/Documents/chat-application
```

2. Build the project:
```bash
./gradlew clean build
```

3. Run the application:
```bash
./run.sh
```

Or run with Gradle directly (using Java 21):
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
./gradlew bootRun
```

4. Access the application:
```
http://localhost:8080
```

## Application Structure

```
src/main/
├── java/com/kayple/chat/
│   ├── ChatApplication.java          # Main application class
│   ├── config/                       # Configuration classes
│   │   ├── WebSocketConfig.java      # WebSocket configuration
│   │   ├── SecurityConfig.java       # Security configuration
│   │   └── WebSocketEventListener.java
│   ├── controller/                   # MVC Controllers
│   │   ├── AuthController.java       # Login/Register
│   │   ├── ChatController.java       # Chat UI
│   │   ├── WebSocketChatController.java  # WebSocket endpoints
│   │   └── ApiController.java        # REST API
│   ├── entity/                       # JPA Entities
│   │   ├── User.java
│   │   ├── Conversation.java
│   │   ├── ConversationParticipant.java
│   │   └── Message.java
│   ├── repository/                   # JPA Repositories
│   ├── service/                      # Business logic
│   ├── dto/                          # Data Transfer Objects
│   ├── enums/                        # Enums
│   └── security/                     # Security components
└── resources/
    ├── application.properties        # Application config
    ├── static/
    │   ├── css/
    │   │   └── chat.css              # Stylesheet
    │   └── js/
    │       └── chat.js               # JavaScript logic
    └── templates/                    # Thymeleaf templates
        ├── login.html
        ├── register.html
        └── chat.html
```

## Usage

### 1. Register a New Account
- Navigate to http://localhost:8080/register
- Fill in username, email, display name, and password
- Click "Register"

### 2. Login
- Navigate to http://localhost:8080/login
- Enter your credentials
- Click "Login"

### 3. Start a New Chat
- Click "+ New Chat" button
- Select a user from the list
- Start messaging!

### 4. Send Messages
- Type your message in the input field
- Press Enter or click "Send"
- Messages appear in real-time for all participants

## WebSocket Endpoints

### Client sends to:
- `/app/chat.send/{conversationId}` - Send message to conversation
- `/app/chat.private` - Send private message
- `/app/chat.typing/{conversationId}` - Send typing indicator
- `/app/chat.markRead` - Mark conversation as read
- `/app/user.status` - Update user status

### Client subscribes to:
- `/topic/conversation/{conversationId}` - Receive messages
- `/topic/typing/{conversationId}` - Receive typing indicators
- `/topic/user.status` - Receive user status updates

## API Endpoints

### REST API
- `GET /api/messages/{conversationId}` - Get conversation messages

### Web Pages
- `GET /login` - Login page
- `GET /register` - Registration page
- `GET /chat` - Main chat interface
- `GET /chat/{conversationId}` - Open specific conversation
- `POST /conversation/direct` - Create direct conversation
- `POST /conversation/group` - Create group conversation

## Default Users (For Testing)

You can manually insert test users into the database:

```sql
-- Password is 'password123' (BCrypt encoded)
INSERT INTO users (username, email, display_name, password, status, created_at, updated_at) VALUES
('john', 'john@example.com', 'John Doe', '$2a$10$xGjE7A8h.YhX.F8rq4nWZO7Xd8m3y5VqYo6jK8nB2uR0sT1vW2xYe', 'OFFLINE', NOW(), NOW()),
('jane', 'jane@example.com', 'Jane Smith', '$2a$10$xGjE7A8h.YhX.F8rq4nWZO7Xd8m3y5VqYo6jK8nB2uR0sT1vW2xYe', 'OFFLINE', NOW(), NOW()),
('bob', 'bob@example.com', 'Bob Wilson', '$2a$10$xGjE7A8h.YhX.F8rq4nWZO7Xd8m3y5VqYo6jK8nB2uR0sT1vW2xYe', 'OFFLINE', NOW(), NOW());
```

## Troubleshooting

### WebSocket Connection Issues
1. Check if port 8080 is available
2. Verify firewall settings
3. Check browser console for errors

### Database Connection Issues
1. Verify MySQL is running: `mysql -u root -p`
2. Check database credentials in application.properties
3. Ensure database exists

### Build Issues
1. Clean Maven cache: `mvn clean`
2. Update dependencies: `mvn clean install -U`
3. Check Java version: `java -version`

## Future Enhancements

- [ ] File upload and sharing
- [ ] Image/video messages
- [ ] Voice messages
- [ ] Message reactions
- [ ] Message search
- [ ] User blocking
- [ ] Group admin controls
- [ ] Message notifications
- [ ] Dark mode
- [ ] Mobile app

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is open source and available under the MIT License.

## Contact

For any queries or issues, please contact:
- Email: santosh@kayple.com
- GitHub: https://github.com/kayple

## Acknowledgments

- Spring Boot team for excellent framework
- SockJS and STOMP for WebSocket support
- Thymeleaf for server-side templating

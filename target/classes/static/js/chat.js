// Global variables
let stompClient = null;
let currentConversationId = null;
let currentUserId = null;
let currentUserName = null;
let typingTimeout = null;
let isTyping = false;

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    currentUserId = document.getElementById('currentUserId').value;
    currentUserName = document.getElementById('currentUserName').value;
    const activeConvId = document.getElementById('activeConversationId').value;
    
    if (activeConvId && activeConvId !== '') {
        currentConversationId = parseInt(activeConvId);
        openConversation(currentConversationId);
    }
    
    connectWebSocket();
});

// WebSocket Connection
function connectWebSocket() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame);
        
        // Subscribe to user status updates
        stompClient.subscribe('/topic/user.status', function(message) {
            handleUserStatusUpdate(JSON.parse(message.body));
        });
        
        // If there's an active conversation, subscribe to it
        if (currentConversationId) {
            subscribeToConversation(currentConversationId);
        }
        
        console.log('WebSocket connected successfully');
    }, function(error) {
        console.error('WebSocket error: ', error);
        // Retry connection after 5 seconds
        setTimeout(connectWebSocket, 5000);
    });
}

// Subscribe to a conversation
function subscribeToConversation(conversationId) {
    if (stompClient && stompClient.connected) {
        // Subscribe to messages
        stompClient.subscribe('/topic/conversation/' + conversationId, function(message) {
            const chatMessage = JSON.parse(message.body);
            displayMessage(chatMessage);
        });
        
        // Subscribe to typing indicators
        stompClient.subscribe('/topic/typing/' + conversationId, function(message) {
            const indicator = JSON.parse(message.body);
            handleTypingIndicator(indicator);
        });
        
        console.log('Subscribed to conversation: ' + conversationId);
    }
}

// Open conversation
function openConversation(conversationId) {
    currentConversationId = conversationId;
    
    // Update UI
    document.getElementById('noChatSelected').style.display = 'none';
    document.getElementById('activeChat').style.display = 'flex';
    
    // Update active conversation in sidebar
    document.querySelectorAll('.conversation-item').forEach(item => {
        item.classList.remove('active');
    });
    event.currentTarget.classList.add('active');
    
    // Load messages
    loadMessages(conversationId);
    
    // Subscribe to this conversation
    subscribeToConversation(conversationId);
    
    // Mark as read
    markConversationAsRead(conversationId);
}

// Load messages for a conversation
function loadMessages(conversationId) {
    fetch(`/api/messages/${conversationId}`)
        .then(response => response.json())
        .then(messages => {
            const messagesContainer = document.getElementById('messagesContainer');
            messagesContainer.innerHTML = '';
            
            messages.forEach(message => {
                displayMessage(message);
            });
            
            scrollToBottom();
        })
        .catch(error => {
            console.error('Error loading messages:', error);
        });
}

// Display a message
function displayMessage(message) {
    const messagesContainer = document.getElementById('messagesContainer');
    
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message ' + (message.senderId == currentUserId ? 'sent' : 'received');
    
    const messageContent = document.createElement('div');
    messageContent.className = 'message-content';
    
    if (message.senderId != currentUserId) {
        const senderName = document.createElement('div');
        senderName.className = 'message-sender';
        senderName.textContent = message.senderName;
        messageContent.appendChild(senderName);
    }
    
    const messageText = document.createElement('div');
    messageText.className = 'message-text';
    messageText.textContent = message.content;
    messageContent.appendChild(messageText);
    
    const messageTime = document.createElement('div');
    messageTime.className = 'message-time';
    messageTime.textContent = formatTime(message.timestamp);
    messageContent.appendChild(messageTime);
    
    messageDiv.appendChild(messageContent);
    messagesContainer.appendChild(messageDiv);
    
    scrollToBottom();
}

// Send message
function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    const content = messageInput.value.trim();
    
    if (content && currentConversationId && stompClient) {
        const chatMessage = {
            conversationId: currentConversationId,
            senderId: currentUserId,
            senderName: currentUserName,
            content: content,
            messageType: 'TEXT',
            timestamp: new Date().toISOString()
        };
        
        stompClient.send('/app/chat.send/' + currentConversationId, {}, JSON.stringify(chatMessage));
        
        messageInput.value = '';
        stopTyping();
    }
}

// Handle message input (for typing indicator and Enter key)
function handleMessageInput(event) {
    if (event.key === 'Enter') {
        sendMessage();
        return;
    }
    
    // Send typing indicator
    if (!isTyping) {
        startTyping();
    }
    
    // Reset typing timeout
    clearTimeout(typingTimeout);
    typingTimeout = setTimeout(() => {
        stopTyping();
    }, 2000);
}

// Start typing indicator
function startTyping() {
    if (currentConversationId && stompClient && stompClient.connected) {
        isTyping = true;
        const indicator = {
            conversationId: currentConversationId,
            userId: currentUserId,
            username: currentUserName,
            isTyping: true
        };
        stompClient.send('/app/chat.typing/' + currentConversationId, {}, JSON.stringify(indicator));
    }
}

// Stop typing indicator
function stopTyping() {
    if (currentConversationId && stompClient && stompClient.connected && isTyping) {
        isTyping = false;
        const indicator = {
            conversationId: currentConversationId,
            userId: currentUserId,
            username: currentUserName,
            isTyping: false
        };
        stompClient.send('/app/chat.typing/' + currentConversationId, {}, JSON.stringify(indicator));
    }
}

// Handle typing indicator from others
function handleTypingIndicator(indicator) {
    if (indicator.userId != currentUserId) {
        const typingIndicatorElement = document.getElementById('typingIndicator');
        if (indicator.isTyping) {
            typingIndicatorElement.style.display = 'flex';
        } else {
            typingIndicatorElement.style.display = 'none';
        }
    }
}

// Mark conversation as read
function markConversationAsRead(conversationId) {
    if (stompClient && stompClient.connected) {
        const message = {
            conversationId: conversationId,
            senderId: currentUserId
        };
        stompClient.send('/app/chat.markRead', {}, JSON.stringify(message));
    }
}

// Handle user status updates
function handleUserStatusUpdate(statusUpdate) {
    console.log('User status update:', statusUpdate);
    // Update UI to show online/offline status
    // This can be implemented based on your UI requirements
}

// Show new chat modal
function showNewChatModal() {
    document.getElementById('newChatModal').style.display = 'block';
}

// Close new chat modal
function closeNewChatModal() {
    document.getElementById('newChatModal').style.display = 'none';
}

// Start direct chat
function startDirectChat(recipientId) {
    const csrfToken = document.getElementById('csrfToken').value;
    const csrfHeader = document.getElementById('csrfHeader').value;
    
    fetch('/conversation/direct', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            [csrfHeader]: csrfToken
        },
        body: 'recipientId=' + recipientId
    })
    .then(response => response.json())
    .then(conversation => {
        closeNewChatModal();
        window.location.href = '/chat/' + conversation.id;
    })
    .catch(error => {
        console.error('Error creating conversation:', error);
        alert('Failed to start chat');
    });
}

// Filter users in new chat modal
function filterUsers() {
    const searchInput = document.getElementById('searchUsers').value.toLowerCase();
    const userItems = document.querySelectorAll('.user-item');
    
    userItems.forEach(item => {
        const userName = item.querySelector('h4').textContent.toLowerCase();
        const userEmail = item.querySelector('p').textContent.toLowerCase();
        
        if (userName.includes(searchInput) || userEmail.includes(searchInput)) {
            item.style.display = 'flex';
        } else {
            item.style.display = 'none';
        }
    });
}

// Logout function
function logout() {
    if (stompClient) {
        stompClient.disconnect();
    }
    window.location.href = '/logout';
}

// Utility function to format time
function formatTime(timestamp) {
    if (!timestamp) return '';
    
    const date = new Date(timestamp);
    const now = new Date();
    const diff = now - date;
    
    // If today
    if (date.toDateString() === now.toDateString()) {
        return date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
    }
    
    // If yesterday
    const yesterday = new Date(now);
    yesterday.setDate(yesterday.getDate() - 1);
    if (date.toDateString() === yesterday.toDateString()) {
        return 'Yesterday';
    }
    
    // If within a week
    if (diff < 7 * 24 * 60 * 60 * 1000) {
        return date.toLocaleDateString('en-US', { weekday: 'short' });
    }
    
    // Otherwise show date
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
}

// Scroll to bottom of messages
function scrollToBottom() {
    const messagesContainer = document.getElementById('messagesContainer');
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

// Close modal when clicking outside
window.onclick = function(event) {
    const modal = document.getElementById('newChatModal');
    if (event.target === modal) {
        closeNewChatModal();
    }
}

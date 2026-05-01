var isSending = false;

function sendMessage() {
    var input = document.getElementById('chatInput');
    var message = input.value.trim();
    
    if (message === '' || isSending) {
        return;
    }
    
    isSending = true;
    input.value = '';
    
    addUserMessage(message);
    
    var sendBtn = document.querySelector('.chat-send-btn');
    sendBtn.disabled = true;
    
    showTypingIndicator();
    
    $.ajax({
        url: '/api/chat',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ message: message }),
        success: function(response) {
            hideTypingIndicator();
            if (response.success) {
                addAssistantMessage(response.message);
            } else {
                addAssistantMessage('抱歉，处理您的请求时出现了错误：' + response.message);
            }
        },
        error: function(xhr, status, error) {
            hideTypingIndicator();
            var errorMessage = '抱歉，连接服务器时出现错误。';
            if (xhr.responseJSON && xhr.responseJSON.message) {
                errorMessage = xhr.responseJSON.message;
            }
            addAssistantMessage(errorMessage);
        },
        complete: function() {
            isSending = false;
            sendBtn.disabled = false;
            input.focus();
        }
    });
}

function handleKeyPress(event) {
    if (event.keyCode === 13 && !event.shiftKey) {
        event.preventDefault();
        sendMessage();
    }
}

function addUserMessage(message) {
    var chatMessages = document.getElementById('chatMessages');
    var messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message user-message';
    messageDiv.innerHTML = `
        <div class="message-avatar">👤</div>
        <div class="message-content">${escapeHtml(message)}</div>
    `;
    chatMessages.appendChild(messageDiv);
    scrollToBottom();
}

function addAssistantMessage(message) {
    var chatMessages = document.getElementById('chatMessages');
    var messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message assistant-message';
    messageDiv.innerHTML = `
        <div class="message-avatar">🤖</div>
        <div class="message-content">${formatMessage(message)}</div>
    `;
    chatMessages.appendChild(messageDiv);
    scrollToBottom();
}

function showTypingIndicator() {
    var chatMessages = document.getElementById('chatMessages');
    var indicatorDiv = document.createElement('div');
    indicatorDiv.id = 'typingIndicator';
    indicatorDiv.className = 'chat-message assistant-message';
    indicatorDiv.innerHTML = `
        <div class="message-avatar">🤖</div>
        <div class="message-content typing-indicator">
            <span></span>
            <span></span>
            <span></span>
        </div>
    `;
    chatMessages.appendChild(indicatorDiv);
    scrollToBottom();
}

function hideTypingIndicator() {
    var indicator = document.getElementById('typingIndicator');
    if (indicator) {
        indicator.remove();
    }
}

function scrollToBottom() {
    var chatMessages = document.getElementById('chatMessages');
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

function escapeHtml(text) {
    var div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatMessage(message) {
    message = escapeHtml(message);
    message = message.replace(/\n/g, '<br>');
    message = message.replace(/`([^`]+)`/g, '<code>$1</code>');
    return message;
}

function clearChatHistory() {
    if (confirm('确定要清除当前会话吗？历史对话记录将被保留。')) {
        $.ajax({
            url: '/api/chat/clear-session',
            type: 'POST',
            success: function(response) {
                var chatMessages = document.getElementById('chatMessages');
                chatMessages.innerHTML = `
                    <div class="chat-message assistant-message">
                        <div class="message-avatar">🤖</div>
                        <div class="message-content">
                            当前会话已清除。您好！我是 Spring Boot 智能助手。我可以帮助您解答关于 Spring Boot 的各种问题，包括配置、开发、部署等方面。请问有什么可以帮助您的吗？
                        </div>
                    </div>
                `;
            },
            error: function() {
                alert('清除当前会话时出现错误');
            }
        });
    }
}

function fillExample(text) {
    var input = document.getElementById('chatInput');
    input.value = text;
    input.focus();
}

$(document).ready(function() {
    loadCurrentSession();
    document.getElementById('chatInput').focus();
});

function loadCurrentSession() {
    $.ajax({
        url: '/api/chat/current-session',
        type: 'GET',
        success: function(response) {
            if (response.success && response.hasActiveSession && response.messages && response.messages.length > 0) {
                var chatMessages = document.getElementById('chatMessages');
                chatMessages.innerHTML = '';
                
                for (var i = 0; i < response.messages.length; i++) {
                    var msg = response.messages[i];
                    if (msg.role === 'user') {
                        addUserMessage(msg.content);
                    } else if (msg.role === 'assistant') {
                        addAssistantMessage(msg.content);
                    }
                }
            }
        },
        error: function(xhr, status, error) {
            console.error('Failed to load current session:', error);
        }
    });
}

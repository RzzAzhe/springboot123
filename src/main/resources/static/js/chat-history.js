$(document).ready(function() {
    loadHistory();
});

function loadHistory() {
    $.ajax({
        url: '/api/chat/history',
        type: 'GET',
        success: function(response) {
            var historyMessages = document.getElementById('historyMessages');
            historyMessages.innerHTML = '';
            
            if (response.success && response.history && response.history.length > 0) {
                for (var i = 0; i < response.history.length; i++) {
                    var item = response.history[i];
                    if (item.role === 'user') {
                        addUserMessage(item.content);
                    } else if (item.role === 'assistant') {
                        addAssistantMessage(item.content);
                    }
                }
            } else {
                var messageDiv = document.createElement('div');
                messageDiv.className = 'chat-message assistant-message';
                messageDiv.innerHTML = `
                    <div class="message-avatar">📭</div>
                    <div class="message-content">
                        暂无历史对话记录。
                    </div>
                `;
                historyMessages.appendChild(messageDiv);
            }
            
            scrollToBottom();
        },
        error: function(xhr, status, error) {
            var historyMessages = document.getElementById('historyMessages');
            historyMessages.innerHTML = '';
            var messageDiv = document.createElement('div');
            messageDiv.className = 'chat-message assistant-message';
            messageDiv.innerHTML = `
                <div class="message-avatar">❌</div>
                <div class="message-content">
                    加载历史对话记录时出现错误。
                </div>
            `;
            historyMessages.appendChild(messageDiv);
        }
    });
}

function addUserMessage(message) {
    var chatMessages = document.getElementById('historyMessages');
    var messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message user-message';
    messageDiv.innerHTML = `
        <div class="message-avatar">👤</div>
        <div class="message-content">${escapeHtml(message)}</div>
    `;
    chatMessages.appendChild(messageDiv);
}

function addAssistantMessage(message) {
    var chatMessages = document.getElementById('historyMessages');
    var messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message assistant-message';
    messageDiv.innerHTML = `
        <div class="message-avatar">🤖</div>
        <div class="message-content">${formatMessage(message)}</div>
    `;
    chatMessages.appendChild(messageDiv);
}

function scrollToBottom() {
    var chatMessages = document.getElementById('historyMessages');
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

function clearHistory() {
    if (confirm('确定要清除所有历史对话记录吗？此操作不可恢复。')) {
        $.ajax({
            url: '/api/chat/clear-all',
            type: 'POST',
            success: function(response) {
                loadHistory();
            },
            error: function() {
                alert('清除历史对话记录时出现错误');
            }
        });
    }
}
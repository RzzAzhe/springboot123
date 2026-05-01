$(document).ready(function() {
    loadSessions();
});

function loadSessions() {
    $.ajax({
        url: '/api/chat/sessions',
        type: 'GET',
        success: function(response) {
            var sessionsContainer = document.getElementById('sessionsContainer');
            sessionsContainer.innerHTML = '';
            
            if (response.success && response.sessions && response.sessions.length > 0) {
                for (var i = response.sessions.length - 1; i >= 0; i--) {
                    var session = response.sessions[i];
                    addSessionCard(session, sessionsContainer);
                }
            } else {
                var emptyDiv = document.createElement('div');
                emptyDiv.className = 'empty-history';
                emptyDiv.innerHTML = `
                    <div class="empty-icon">📭</div>
                    <div class="empty-text">暂无历史对话记录</div>
                    <div class="empty-hint">返回首页，开始与智能助手对话吧！</div>
                `;
                sessionsContainer.appendChild(emptyDiv);
            }
        },
        error: function(xhr, status, error) {
            var sessionsContainer = document.getElementById('sessionsContainer');
            sessionsContainer.innerHTML = '';
            var errorDiv = document.createElement('div');
            errorDiv.className = 'error-history';
            errorDiv.innerHTML = `
                <div class="error-icon">❌</div>
                <div class="error-text">加载历史会话时出现错误</div>
            `;
            sessionsContainer.appendChild(errorDiv);
        }
    });
}

function addSessionCard(session, container) {
    var sessionCard = document.createElement('div');
    sessionCard.className = 'session-card';
    sessionCard.setAttribute('data-session-id', session.sessionId);
    
    var isLatest = session.index === container.children.length + 1;
    var cardClass = isLatest ? 'session-card current-session' : 'session-card';
    sessionCard.className = cardClass;
    
    var headerHtml = `
        <div class="session-card-header" onclick="toggleSession('${session.sessionId}')">
            <div class="session-info">
                <span class="session-icon">${isLatest ? '🟢' : '📜'}</span>
                <span class="session-title">${escapeHtml(session.title)}</span>
            </div>
            <div class="session-meta">
                <span class="session-time">${formatDateTime(session.createdAt)}</span>
                <span class="session-count">${session.messageCount} 条消息</span>
                <span class="toggle-icon" id="toggle-${session.sessionId}">▼</span>
            </div>
        </div>
        <div class="session-card-content" id="content-${session.sessionId}" style="display: none;">
            <div class="session-loading" id="loading-${session.sessionId}">
                <span class="glyphicon glyphicon-time"></span> 加载对话内容...
            </div>
            <div class="session-messages" id="messages-${session.sessionId}">
            </div>
        </div>
    `;
    
    sessionCard.innerHTML = headerHtml;
    container.appendChild(sessionCard);
}

function toggleSession(sessionId) {
    var contentDiv = document.getElementById('content-' + sessionId);
    var toggleIcon = document.getElementById('toggle-' + sessionId);
    var messagesDiv = document.getElementById('messages-' + sessionId);
    
    if (contentDiv.style.display === 'none') {
        contentDiv.style.display = 'block';
        toggleIcon.textContent = '▲';
        
        if (messagesDiv.children.length === 0) {
            loadSessionHistory(sessionId);
        }
    } else {
        contentDiv.style.display = 'none';
        toggleIcon.textContent = '▼';
    }
}

function loadSessionHistory(sessionId) {
    var loadingDiv = document.getElementById('loading-' + sessionId);
    var messagesDiv = document.getElementById('messages-' + sessionId);
    
    loadingDiv.style.display = 'block';
    messagesDiv.innerHTML = '';
    
    $.ajax({
        url: '/api/chat/session/' + sessionId,
        type: 'GET',
        success: function(response) {
            loadingDiv.style.display = 'none';
            
            if (response.success && response.history && response.history.length > 0) {
                for (var i = 0; i < response.history.length; i++) {
                    var msg = response.history[i];
                    addMessageToSession(msg, messagesDiv);
                }
            } else {
                var emptyMsg = document.createElement('div');
                emptyMsg.className = 'empty-session-messages';
                emptyMsg.textContent = '该会话暂无消息';
                messagesDiv.appendChild(emptyMsg);
            }
        },
        error: function(xhr, status, error) {
            loadingDiv.style.display = 'none';
            var errorMsg = document.createElement('div');
            errorMsg.className = 'error-session-messages';
            errorMsg.textContent = '加载对话内容时出错';
            messagesDiv.appendChild(errorMsg);
        }
    });
}

function addMessageToSession(msg, container) {
    var messageDiv = document.createElement('div');
    
    if (msg.role === 'user') {
        messageDiv.className = 'chat-message user-message';
        messageDiv.innerHTML = `
            <div class="message-avatar">👤</div>
            <div class="message-content">${escapeHtml(msg.content)}</div>
        `;
    } else {
        messageDiv.className = 'chat-message assistant-message';
        messageDiv.innerHTML = `
            <div class="message-avatar">🤖</div>
            <div class="message-content">${formatMessage(msg.content)}</div>
        `;
    }
    
    container.appendChild(messageDiv);
}

function formatDateTime(timestamp) {
    if (!timestamp) return '';
    
    try {
        var date = new Date(timestamp);
        var year = date.getFullYear();
        var month = String(date.getMonth() + 1).padStart(2, '0');
        var day = String(date.getDate()).padStart(2, '0');
        var hours = String(date.getHours()).padStart(2, '0');
        var minutes = String(date.getMinutes()).padStart(2, '0');
        
        return `${year}-${month}-${day} ${hours}:${minutes}`;
    } catch (e) {
        return timestamp;
    }
}

function escapeHtml(text) {
    if (!text) return '';
    var div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatMessage(message) {
    if (!message) return '';
    message = escapeHtml(message);
    message = message.replace(/\n/g, '<br>');
    message = message.replace(/`([^`]+)`/g, '<code>$1</code>');
    return message;
}

function clearAllHistory() {
    if (confirm('确定要清除所有历史对话记录吗？此操作不可恢复。')) {
        $.ajax({
            url: '/api/chat/clear-all',
            type: 'POST',
            success: function(response) {
                loadSessions();
            },
            error: function() {
                alert('清除历史对话记录时出现错误');
            }
        });
    }
}

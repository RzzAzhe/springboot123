$(document).ready(function() {
});

function showCreatePostModal() {
    document.getElementById('postTitle').value = '';
    document.getElementById('postContent').value = '';
    document.getElementById('sourceSessionId').value = '';
    $('#createPostModal').modal('show');
}

function submitPost() {
    var title = document.getElementById('postTitle').value.trim();
    var content = document.getElementById('postContent').value.trim();
    var sourceSessionId = document.getElementById('sourceSessionId').value;
    
    if (!title) {
        alert('请输入帖子标题');
        return;
    }
    
    if (!content) {
        alert('请输入帖子内容');
        return;
    }
    
    $.ajax({
        url: '/community/api/create',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            title: title,
            content: content,
            sourceSessionId: sourceSessionId || null
        }),
        success: function(response) {
            if (response.success) {
                $('#createPostModal').modal('hide');
                if (confirm('帖子创建成功！是否前往查看？')) {
                    window.location.href = '/community/post/' + response.postId;
                } else {
                    location.reload();
                }
            } else {
                alert('创建失败: ' + (response.message || '未知错误'));
            }
        },
        error: function(xhr) {
            var errorMsg = '创建失败';
            try {
                var response = JSON.parse(xhr.responseText);
                if (response.message) {
                    errorMsg = response.message;
                }
            } catch (e) {
            }
            alert(errorMsg);
        }
    });
}

function submitComment() {
    var postId = document.getElementById('currentPostId').value;
    var content = document.getElementById('commentContent').value.trim();
    
    if (!content) {
        alert('请输入评论内容');
        return;
    }
    
    $.ajax({
        url: '/community/api/comment',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            postId: postId,
            content: content
        }),
        success: function(response) {
            if (response.success) {
                document.getElementById('commentContent').value = '';
                alert('评论发表成功！');
                location.reload();
            } else {
                alert('评论失败: ' + (response.message || '未知错误'));
            }
        },
        error: function(xhr) {
            var errorMsg = '评论失败';
            try {
                var response = JSON.parse(xhr.responseText);
                if (response.message) {
                    errorMsg = response.message;
                }
            } catch (e) {
            }
            alert(errorMsg);
        }
    });
}

function handleKeyPress(event) {
    if (event.keyCode === 13 && event.ctrlKey) {
        if (document.getElementById('commentContent')) {
            submitComment();
        }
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

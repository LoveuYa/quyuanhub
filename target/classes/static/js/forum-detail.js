/**
 * 曲苑Hub - 论坛详情页脚本
 */

(function() {
    'use strict';

    // 发表回复
    const submitReplyBtn = document.querySelector('.submit-reply-btn');
    if (submitReplyBtn) {
        submitReplyBtn.addEventListener('click', function() {
            const postId = this.getAttribute('data-id');
            const content = document.getElementById('replyContent').value.trim();

            if (!content) {
                alert('请输入回复内容');
                return;
            }

            const btn = this;
            const originalText = btn.innerHTML;
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 发表中...';

            fetch('/api/reply/create', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ postId: postId, content: content })
            })
                .then(res => res.json())
                .then(data => {
                    if (data.code === 200) {
                        alert('回复成功');
                        location.reload();
                    } else if (data.code === 401) {
                        alert('请先登录');
                        window.location.href = '/user/login';
                    } else {
                        alert(data.message || '回复失败');
                    }
                })
                .catch(error => {
                    console.error('回复失败:', error);
                    alert('网络错误，请稍后重试');
                })
                .finally(() => {
                    btn.disabled = false;
                    btn.innerHTML = originalText;
                });
        });
    }
})();
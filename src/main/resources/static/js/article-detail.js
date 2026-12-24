/**
 * 曲苑Hub - 资讯详情页脚本
 */

(function() {
    'use strict';

    // 相关文章点击跳转
    document.querySelectorAll('.related-item').forEach(item => {
        item.addEventListener('click', function() {
            const articleId = this.getAttribute('data-id');
            if (articleId) window.location.href = '/article/detail/' + articleId;
        });
    });

    // 标签点击跳转
    document.querySelectorAll('.tag').forEach(tag => {
        tag.addEventListener('click', function() {
            const tagName = this.textContent;
            window.location.href = '/article/list?tag=' + encodeURIComponent(tagName);
        });
    });
})();
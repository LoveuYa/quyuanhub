/**
 * 曲苑Hub - 视频详情页脚本（简化版）
 */

(function() {
    'use strict';

    // 相关视频点击跳转
    document.querySelectorAll('.related-item').forEach(item => {
        item.addEventListener('click', function() {
            const videoId = this.getAttribute('data-id');
            if (videoId) window.location.href = '/video/detail/' + videoId;
        });
    });

})();
/**
 * 曲苑Hub - 全局公共脚本
 * 功能：导航栏滚动效果、页面交互等
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // 1. 导航栏滚动效果
        const navbar = document.querySelector('.navbar');

        function handleNavbarScroll() {
            if (navbar) {
                if (window.scrollY > 50) {
                    navbar.classList.add('scrolled');
                } else {
                    navbar.classList.remove('scrolled');
                }
            }
        }

        handleNavbarScroll();
        window.addEventListener('scroll', handleNavbarScroll);

        // 2. 视频卡片点击事件
        const videoCards = document.querySelectorAll('.video-card');
        videoCards.forEach(function(card) {
            card.addEventListener('click', function() {
                console.log('点击视频卡片，跳转到视频详情页');
            });
        });

        // 3. 帖子卡片点击事件
        const postCards = document.querySelectorAll('.post-card');
        postCards.forEach(function(card) {
            card.addEventListener('click', function() {
                console.log('点击帖子卡片，跳转到帖子详情页');
            });
        });

        console.log('曲苑Hub页面加载完成');
    });

})();
/**
 * 曲苑Hub - 论坛列表页专用脚本
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 板块切换 ==========
        const boardItems = document.querySelectorAll('.board-item');
        boardItems.forEach(function(item) {
            item.addEventListener('click', function() {
                boardItems.forEach(function(b) {
                    b.classList.remove('active');
                });
                this.classList.add('active');
                const boardName = this.querySelector('.board-name span').textContent;
                console.log('切换到板块：', boardName);
                // 实际项目中这里会重新加载帖子列表
                // loadPostsByBoard(boardId);
            });
        });

        // ========== 排序切换 ==========
        const sortBtns = document.querySelectorAll('.sort-btn');
        sortBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                sortBtns.forEach(function(s) {
                    s.classList.remove('active');
                });
                this.classList.add('active');
                const sortType = this.textContent.trim();
                console.log('排序方式：', sortType);
                // 实际项目中这里会重新排序
                // sortPosts(sortType);
            });
        });

        // ========== 帖子卡片点击 ==========
        const postCards = document.querySelectorAll('.post-card');
        postCards.forEach(function(card) {
            card.addEventListener('click', function(e) {
                // 如果点击的是链接或按钮，不触发卡片跳转
                if (e.target.tagName === 'A' || e.target.tagName === 'BUTTON') {
                    return;
                }
                const postId = this.getAttribute('data-id');
                console.log('跳转到帖子详情页，ID：', postId);
                // window.location.href = '/post/detail/' + postId;
            });
        });

        // ========== 发帖按钮 ==========
        const postBtn = document.querySelector('.post-btn');
        const modalOverlay = document.getElementById('postModal');
        const modalClose = document.querySelector('.modal-close');
        const cancelBtn = document.querySelector('.btn-cancel');

        function openModal() {
            if (modalOverlay) {
                modalOverlay.classList.add('show');
            }
        }

        function closeModal() {
            if (modalOverlay) {
                modalOverlay.classList.remove('show');
                // 重置表单
                const form = document.getElementById('postForm');
                if (form) form.reset();
            }
        }

        if (postBtn) {
            postBtn.addEventListener('click', function() {
                // 检查是否登录
                const isLogin = false; // 实际项目中根据session判断
                if (!isLogin) {
                    return;
                }
                openModal();
            });
        }

        if (modalClose) {
            modalClose.addEventListener('click', closeModal);
        }

        if (cancelBtn) {
            cancelBtn.addEventListener('click', closeModal);
        }

        // 点击模态框背景关闭
        if (modalOverlay) {
            modalOverlay.addEventListener('click', function(e) {
                if (e.target === modalOverlay) {
                    closeModal();
                }
            });
        }

        // ========== 发帖表单提交 ==========
        const postForm = document.getElementById('postForm');
        if (postForm) {
            postForm.addEventListener('submit', function(e) {
                e.preventDefault();
                const title = document.getElementById('postTitle').value;
                const content = document.getElementById('postContent').value;
                const board = document.getElementById('postBoard').value;

                if (!title || !content) {
                    alert('请填写标题和内容');
                    return;
                }

                console.log('发布帖子：', { title, content, board });

                // 模拟发布成功
                alert('发布成功！');
                closeModal();
                // 实际项目中这里会发送AJAX请求
                // $.ajax({...});
            });
        }

        // ========== 登录链接 ==========
        const loginLink = document.querySelector('.login-link');
        if (loginLink) {
            loginLink.addEventListener('click', function() {
                window.location.href = '/user/login';
            });
        }

        // ========== 热门帖子点击 ==========
        const hotPostItems = document.querySelectorAll('.hot-post-item');
        hotPostItems.forEach(function(item) {
            item.addEventListener('click', function() {
                console.log('跳转到热门帖子');
                // window.location.href = '/post/detail/' + id;
            });
        });

        // ========== 活跃用户点击 ==========
        const userItems = document.querySelectorAll('.user-item');
        userItems.forEach(function(item) {
            item.addEventListener('click', function() {
                const userName = this.querySelector('.user-item-name').textContent;
                console.log('查看用户主页：', userName);
                // window.location.href = '/user/profile/' + userId;
            });
        });

        // ========== 分页功能 ==========
        const pageBtns = document.querySelectorAll('.page-btn');
        pageBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                if (this.classList.contains('disabled')) return;

                pageBtns.forEach(function(b) {
                    b.classList.remove('active');
                });
                this.classList.add('active');

                const page = this.textContent;
                console.log('跳转到第', page, '页');
                // 实际项目中这里会加载对应页的数据
                // loadPage(page);
            });
        });

        // ========== 回到顶部 ==========
        const backToTop = document.querySelector('.back-to-top');

        if (backToTop) {
            window.addEventListener('scroll', function() {
                if (window.scrollY > 300) {
                    backToTop.classList.add('show');
                } else {
                    backToTop.classList.remove('show');
                }
            });

            backToTop.addEventListener('click', function() {
                window.scrollTo({ top: 0, behavior: 'smooth' });
            });
        }

        console.log('论坛页面加载完成');
    });

})();
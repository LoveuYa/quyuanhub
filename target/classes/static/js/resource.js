/**
 * 曲苑Hub - 资源下载页专用脚本
 */

(function() {
    'use strict';

    // 全局变量存储登录状态
    let isLogin = false;

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 检查登录状态 ==========
        function checkLoginStatus() {
            fetch('/api/currentUser')
                .then(response => response.json())
                .then(data => {
                    isLogin = (data.code === 200 && data.data != null);
                    console.log('登录状态:', isLogin);
                })
                .catch(error => {
                    console.error('检查登录状态失败:', error);
                    isLogin = false;
                });
        }

        // 调用检查登录状态
        checkLoginStatus();

        // ========== 分类切换 ==========
        const categoryBtns = document.querySelectorAll('.category-btn');
        categoryBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                const category = this.getAttribute('data-category');
                var url = new URL(window.location.href);
                if (category) {
                    url.searchParams.set('category', category);
                } else {
                    url.searchParams.delete('category');
                }
                url.searchParams.set('page', 1);
                window.location.href = url.toString();
            });
        });

        // ========== 排序切换 ==========
        const sortSelect = document.getElementById('sortSelect');
        if (sortSelect) {
            sortSelect.addEventListener('change', function() {
                var url = new URL(window.location.href);
                url.searchParams.set('sort', this.value);
                url.searchParams.set('page', 1);
                window.location.href = url.toString();
            });
        }

        // ========== 格式筛选 ==========
        const formatSelect = document.getElementById('formatSelect');
        if (formatSelect) {
            formatSelect.addEventListener('change', function() {
                var url = new URL(window.location.href);
                url.searchParams.set('format', this.value);
                url.searchParams.set('page', 1);
                window.location.href = url.toString();
            });
        }

        // ========== 搜索功能 ==========
        const searchBtn = document.getElementById('searchBtn');
        const searchInput = document.getElementById('searchKeyword');

        function performSearch() {
            if (searchInput) {
                var keyword = searchInput.value.trim();
                var url = new URL(window.location.href);
                if (keyword) {
                    url.searchParams.set('keyword', keyword);
                } else {
                    url.searchParams.delete('keyword');
                }
                url.searchParams.set('page', 1);
                window.location.href = url.toString();
            }
        }

        if (searchBtn) {
            searchBtn.addEventListener('click', performSearch);
        }

        if (searchInput) {
            searchInput.addEventListener('keypress', function(e) {
                if (e.key === 'Enter') {
                    performSearch();
                }
            });
        }

        // ========== 下载按钮点击 ==========
        const downloadBtns = document.querySelectorAll('.download-btn');
        downloadBtns.forEach(function(btn) {
            btn.addEventListener('click', function(e) {
                e.stopPropagation();
                e.preventDefault();

                const resourceId = this.closest('.resource-card')?.getAttribute('data-id');
                if (!resourceId) {
                    alert('资源信息错误');
                    return;
                }

                // 使用 window.open 打开下载链接
                window.open('/resource/download/' + resourceId, '_blank');
            });
        });

        // ========== 资源卡片点击 ==========
        const resourceCards = document.querySelectorAll('.resource-card');
        resourceCards.forEach(function(card) {
            card.addEventListener('click', function() {
                const resourceId = this.getAttribute('data-id');
                console.log('查看资源详情：', resourceId);
                // window.location.href = '/resource/detail/' + resourceId;
            });
        });

        // ========== 热门资源点击 ==========
        const hotItems = document.querySelectorAll('.hot-item');
        hotItems.forEach(function(item) {
            item.addEventListener('click', function() {
                const resourceId = this.closest('.hot-item')?.getAttribute('data-id');
                if (resourceId) {
                    window.location.href = '/resource/detail/' + resourceId;
                }
            });
        });

        // ========== 分类标签点击 ==========
        const tags = document.querySelectorAll('.tag');
        tags.forEach(function(tag) {
            tag.addEventListener('click', function() {
                const tagName = this.textContent;
                console.log('筛选标签：', tagName);
            });
        });

        // ========== 加载更多 ==========
        const loadMoreBtn = document.getElementById('loadMoreBtn');
        if (loadMoreBtn) {
            loadMoreBtn.addEventListener('click', function() {
                var url = new URL(window.location.href);
                var currentPage = parseInt(url.searchParams.get('page')) || 1;
                url.searchParams.set('page', currentPage + 1);
                window.location.href = url.toString();
            });
        }

        // ========== 分页功能 ==========
        // 分页已在 HTML 中使用 onclick 处理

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

        console.log('资源页面加载完成');
    });

})();
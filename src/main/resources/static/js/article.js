/**
 * 曲苑Hub - 资讯列表页专用脚本（贴吧风格）
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 列表切换（最新/热门/精华） ==========
        const listTabs = document.querySelectorAll('.list-header-tab');
        listTabs.forEach(function(tab) {
            tab.addEventListener('click', function() {
                listTabs.forEach(function(t) {
                    t.classList.remove('active');
                });
                this.classList.add('active');
                const type = this.textContent;
                console.log('切换到：', type);
                // 实际项目中这里会重新加载列表
                // loadArticles(type);
            });
        });

        // ========== 资讯卡片点击 ==========
        const articleCards = document.querySelectorAll('.article-card');
        articleCards.forEach(function(card) {
            card.addEventListener('click', function() {
                const articleId = this.getAttribute('data-id');
                console.log('跳转到资讯详情页，ID：', articleId);
                // window.location.href = '/article/detail/' + articleId;
            });
        });

        // ========== 分类标签点击 ==========
        const categoryTags = document.querySelectorAll('.category-tag');
        categoryTags.forEach(function(tag) {
            tag.addEventListener('click', function() {
                const category = this.textContent;
                console.log('筛选分类：', category);
                // 实际项目中这里会按分类筛选
                // filterByCategory(category);
            });
        });

        // ========== 热门资讯点击 ==========
        const hotItems = document.querySelectorAll('.hot-item');
        hotItems.forEach(function(item) {
            item.addEventListener('click', function() {
                const title = this.querySelector('.hot-title').textContent;
                console.log('跳转到热门资讯：', title);
                // window.location.href = '/article/detail/' + id;
            });
        });

        // ========== 搜索功能 ==========
        const searchBtn = document.querySelector('.search-btn');
        const searchInput = document.querySelector('.search-input-group input');

        function performSearch() {
            if (searchInput) {
                const keyword = searchInput.value.trim();
                if (keyword) {
                    console.log('搜索关键词：', keyword);
                    alert('搜索功能：' + keyword);
                    // window.location.href = '/article/search?keyword=' + encodeURIComponent(keyword);
                } else {
                    alert('请输入搜索关键词');
                }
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

        // ========== 加载更多（如果有） ==========
        const loadMoreBtn = document.querySelector('.load-more-btn');
        if (loadMoreBtn) {
            loadMoreBtn.addEventListener('click', function() {
                console.log('加载更多资讯');
                this.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 加载中...';
                setTimeout(function() {
                    loadMoreBtn.innerHTML = '加载更多';
                    alert('演示模式：实际项目中会加载更多资讯');
                }, 1000);
            });
        }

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

        // ========== 侧边栏滚动固定效果 ==========
        const sidebar = document.querySelector('.sidebar');
        if (sidebar) {
            const sidebarTop = sidebar.offsetTop;
            window.addEventListener('scroll', function() {
                if (window.scrollY > sidebarTop - 100) {
                    // sidebar.style.position = 'fixed';
                    // sidebar.style.top = '100px';
                    // sidebar.style.width = '280px';
                } else {
                    // sidebar.style.position = 'static';
                }
            });
        }

        console.log('资讯页面加载完成');
    });

})();
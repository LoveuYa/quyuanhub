/**
 * 曲苑Hub - 视频列表页专用脚本
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 分类切换 ==========
        const categoryItems = document.querySelectorAll('.category-item');
        categoryItems.forEach(function(item) {
            item.addEventListener('click', function() {
                categoryItems.forEach(function(cat) {
                    cat.classList.remove('active');
                });
                this.classList.add('active');
                // 实际项目中这里会重新加载视频列表
                console.log('切换到分类：', this.textContent);
            });
        });

        // ========== 排序切换 ==========
        const sortBtns = document.querySelectorAll('.sort-btn');
        sortBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                sortBtns.forEach(function(sort) {
                    sort.classList.remove('active');
                });
                this.classList.add('active');
                console.log('排序方式：', this.textContent);
            });
        });

        // ========== 筛选切换 ==========
        const filterBtns = document.querySelectorAll('.filter-btn');
        filterBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                filterBtns.forEach(function(filter) {
                    filter.classList.remove('active');
                });
                this.classList.add('active');
                console.log('筛选条件：', this.textContent);
            });
        });

        // ========== 视频卡片点击 ==========
        const videoCards = document.querySelectorAll('.video-card-bili');
        videoCards.forEach(function(card) {
            card.addEventListener('click', function() {
                const videoId = this.getAttribute('data-id');
                console.log('跳转到视频详情页，ID：', videoId);
                // window.location.href = '/video/detail/' + videoId;
            });
        });

        // ========== UP主名称点击 ==========
        const upNames = document.querySelectorAll('.up-name');
        upNames.forEach(function(up) {
            up.addEventListener('click', function(e) {
                e.stopPropagation();
                console.log('查看UP主主页：', this.textContent);
            });
        });

        // ========== 加载更多 ==========
        const loadMoreBtn = document.querySelector('.load-more-btn');
        if (loadMoreBtn) {
            loadMoreBtn.addEventListener('click', function() {
                console.log('加载更多视频');
                this.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 加载中...';
                setTimeout(function() {
                    loadMoreBtn.innerHTML = '加载更多';
                    alert('演示模式：实际项目中会加载更多视频');
                }, 1000);
            });
        }

        // ========== 回到顶部 ==========
        const backToTop = document.querySelector('.back-to-top');

        window.addEventListener('scroll', function() {
            if (window.scrollY > 300) {
                backToTop.classList.add('show');
            } else {
                backToTop.classList.remove('show');
            }
        });

        if (backToTop) {
            backToTop.addEventListener('click', function() {
                window.scrollTo({ top: 0, behavior: 'smooth' });
            });
        }

        // ========== 搜索功能（演示） ==========
        const searchInput = document.querySelector('.search-input');
        if (searchInput) {
            searchInput.addEventListener('keypress', function(e) {
                if (e.key === 'Enter') {
                    console.log('搜索关键词：', this.value);
                    alert('搜索功能：' + this.value);
                }
            });
        }

        // ========== 无限滚动（可选） ==========
        let isLoading = false;
        let page = 1;

        function checkScroll() {
            const scrollHeight = document.documentElement.scrollHeight;
            const scrollTop = document.documentElement.scrollTop;
            const clientHeight = document.documentElement.clientHeight;

            if (scrollTop + clientHeight >= scrollHeight - 500 && !isLoading) {
                isLoading = true;
                console.log('触发无限滚动，加载第', page + 1, '页');
                setTimeout(function() {
                    isLoading = false;
                    page++;
                }, 1000);
            }
        }

        // window.addEventListener('scroll', checkScroll);

        console.log('视频页面加载完成');
    });

})();
/**
 * 曲苑Hub - 个人中心专用脚本
 */

(function() {
    'use strict';

    let currentUser = null;
    let userPostsPage = 1;
    let userPostsTotalPages = 1;

    // ========== 获取当前用户信息 ==========
    function loadUserData() {
        fetch('/api/currentUser')
            .then(response => response.json())
            .then(data => {
                if (data.code === 200) {
                    currentUser = data.data;
                    displayUserInfo(currentUser);
                    sessionStorage.setItem('userId', currentUser.id);
                    sessionStorage.setItem('username', currentUser.username);
                } else {
                    window.location.href = '/user/login';
                }
            })
            .catch(error => {
                console.error('获取用户信息失败:', error);
                window.location.href = '/user/login';
            });
    }

    function displayUserInfo(user) {
        // 显示昵称
        const profileName = document.querySelector('.profile-name');
        if (profileName) profileName.textContent = user.nickname || user.username;

        // 显示用户名
        const profileUsername = document.querySelector('.profile-username');
        if (profileUsername) profileUsername.textContent = '@' + user.username;

        // 显示个性签名
        const profileSignature = document.querySelector('.profile-signature span');
        if (profileSignature) profileSignature.textContent = user.signature || '这个人很懒，还没有个性签名~';

        // 显示头像
        const userAvatar = document.getElementById('userAvatar');
        if (userAvatar) {
            if (user.avatar) {
                userAvatar.innerHTML = `<img src="${user.avatar}" style="width:100%;height:100%;object-fit:cover;border-radius:50%">`;
            } else {
                userAvatar.innerHTML = '<i class="fas fa-user-circle"></i>';
            }
        }

        // 填充编辑表单
        const nicknameInput = document.getElementById('nickname');
        if (nicknameInput) nicknameInput.value = user.nickname || user.username;

        const emailInput = document.getElementById('email');
        if (emailInput) emailInput.value = user.email || '';

        const phoneInput = document.getElementById('phone');
        if (phoneInput) phoneInput.value = user.phone || '';

        const signatureInput = document.getElementById('signature');
        if (signatureInput) signatureInput.value = user.signature || '';

        const profileUsernameInput = document.getElementById('profileUsername');
        if (profileUsernameInput) profileUsernameInput.value = user.username;

        const currentUserId = document.getElementById('currentUserId');
        if (currentUserId) currentUserId.value = user.id;
    }

    // ========== 加载用户帖子 ==========
    function loadUserPosts(page) {
        const userId = document.getElementById('currentUserId')?.value;
        if (!userId) return;

        fetch(`/api/user/posts?userId=${userId}&page=${page}&size=10`)
            .then(response => response.json())
            .then(data => {
                if (data.code === 200) {
                    displayUserPosts(data.data);
                    userPostsPage = data.currentPage;
                    userPostsTotalPages = data.totalPages;
                    updatePagination();
                }
            })
            .catch(error => console.error('加载帖子失败:', error));
    }

    function displayUserPosts(posts) {
        const postsList = document.getElementById('userPostsList');
        const emptyDiv = document.getElementById('userPostsEmpty');
        const postCountSpan = document.getElementById('userPostCount');

        if (!posts || posts.length === 0) {
            postsList.style.display = 'none';
            emptyDiv.style.display = 'block';
            if (postCountSpan) postCountSpan.textContent = '0';
            return;
        }

        postsList.style.display = 'block';
        emptyDiv.style.display = 'none';
        if (postCountSpan) postCountSpan.textContent = posts.length;

        // 清空并重新渲染帖子列表
        postsList.innerHTML = '';

        posts.forEach(post => {
            const postItem = document.createElement('div');
            postItem.className = 'post-item';
            postItem.setAttribute('data-id', post.id);
            postItem.style.cursor = 'pointer';

            postItem.innerHTML = `
                <div class="post-title">
                    <a href="/forum/detail/${post.id}" style="text-decoration: none; color: inherit;">${escapeHtml(post.title)}</a>
                </div>
                <div class="post-meta">
                    <span><i class="fas fa-calendar"></i> ${formatDate(post.createTime)}</span>
                    <span><i class="fas fa-tag"></i> 论坛讨论</span>
                </div>
                <div class="post-stats">
                    <span><i class="fas fa-eye"></i> ${post.viewCount || 0}阅读</span>
                    <span><i class="fas fa-comment"></i> ${post.replyCount || 0}回复</span>
                    <span><i class="fas fa-thumbs-up"></i> ${post.likeCount || 0}点赞</span>
                </div>
            `;

            // 点击跳转到帖子详情
            postItem.addEventListener('click', function(e) {
                if (e.target.tagName !== 'A') {
                    window.location.href = `/forum/detail/${post.id}`;
                }
            });

            postsList.appendChild(postItem);
        });
    }

    function updatePagination() {
        const paginationDiv = document.getElementById('userPostsPagination');
        const pageInfoSpan = document.getElementById('pageInfo');
        const prevBtn = document.getElementById('prevPageBtn');
        const nextBtn = document.getElementById('nextPageBtn');

        if (userPostsTotalPages <= 1) {
            paginationDiv.style.display = 'none';
            return;
        }

        paginationDiv.style.display = 'flex';
        pageInfoSpan.textContent = `第 ${userPostsPage} / ${userPostsTotalPages} 页`;

        prevBtn.disabled = userPostsPage <= 1;
        nextBtn.disabled = userPostsPage >= userPostsTotalPages;

        // 重新绑定事件
        const newPrevBtn = document.getElementById('prevPageBtn');
        const newNextBtn = document.getElementById('nextPageBtn');

        newPrevBtn.onclick = () => {
            if (userPostsPage > 1) {
                loadUserPosts(userPostsPage - 1);
            }
        };

        newNextBtn.onclick = () => {
            if (userPostsPage < userPostsTotalPages) {
                loadUserPosts(userPostsPage + 1);
            }
        };
    }

    // 辅助函数
    function escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function formatDate(dateString) {
        if (!dateString) return '';
        const date = new Date(dateString);
        return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    }

    // ========== 退出登录 ==========
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', function(e) {
            e.preventDefault();
            if (confirm('确定要退出登录吗？')) {
                fetch('/api/logout', { method: 'POST' })
                    .then(() => {
                        sessionStorage.clear();
                        window.location.href = '/user/login';
                    })
                    .catch(() => {
                        window.location.href = '/user/login';
                    });
            }
        });
    }

    // ========== 标签页切换 ==========
    const navItems = document.querySelectorAll('.profile-nav .nav-item');
    const panels = document.querySelectorAll('.content-panel');

    function switchTab(tabId) {
        panels.forEach(panel => panel.style.display = 'none');
        const activePanel = document.getElementById(tabId + 'Panel');
        if (activePanel) activePanel.style.display = 'block';
        navItems.forEach(item => {
            item.classList.remove('active');
            if (item.getAttribute('data-tab') === tabId) item.classList.add('active');
        });

        // 如果切换到帖子面板，加载用户帖子
        if (tabId === 'posts') {
            loadUserPosts(1);
        }
    }

    navItems.forEach(item => {
        item.addEventListener('click', function() {
            const tabId = this.getAttribute('data-tab');
            switchTab(tabId);
            sessionStorage.setItem('activeProfileTab', tabId);
        });
    });

    const savedTab = sessionStorage.getItem('activeProfileTab');
    if (savedTab) {
        switchTab(savedTab);
    } else {
        switchTab('profile');
    }

    // ========== 编辑资料表单 ==========
    const editForm = document.getElementById('editProfileForm');
    if (editForm) {
        editForm.addEventListener('submit', function(e) {
            e.preventDefault();

            let userId = document.getElementById('currentUserId')?.value;
            if (!userId) {
                userId = sessionStorage.getItem('userId');
            }
            if (!userId) {
                alert('请先登录');
                window.location.href = '/user/login';
                return;
            }

            const nickname = document.getElementById('nickname').value.trim();
            const email = document.getElementById('email').value.trim();
            const phone = document.getElementById('phone').value.trim();
            const signature = document.getElementById('signature').value.trim();

            if (!nickname) {
                alert('请输入昵称');
                return;
            }

            const submitBtn = editForm.querySelector('button[type="submit"]');
            const originalText = submitBtn.innerHTML;
            submitBtn.disabled = true;
            submitBtn.innerHTML = '保存中...';

            fetch('/api/updateProfile', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    userId: parseInt(userId),
                    nickname: nickname,
                    email: email,
                    phone: phone,
                    signature: signature
                })
            })
                .then(response => response.json())
                .then(data => {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;
                    if (data.code === 200) {
                        alert('资料修改成功！');
                        loadUserData();
                    } else {
                        alert(data.message || '修改失败');
                    }
                })
                .catch(error => {
                    console.error('保存资料错误:', error);
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;
                    alert('网络错误，请稍后重试');
                });
        });
    }

    // ========== 修改密码表单 ==========
    const passwordForm = document.getElementById('passwordForm');
    if (passwordForm) {
        passwordForm.addEventListener('submit', function(e) {
            e.preventDefault();

            let userId = document.getElementById('currentUserId')?.value;
            if (!userId) {
                userId = sessionStorage.getItem('userId');
            }
            if (!userId) {
                alert('请先登录');
                window.location.href = '/user/login';
                return;
            }

            const oldPassword = document.getElementById('oldPassword').value;
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;

            if (!oldPassword || !newPassword || !confirmPassword) {
                alert('请填写完整信息');
                return;
            }

            if (newPassword !== confirmPassword) {
                alert('两次输入的新密码不一致');
                return;
            }

            if (newPassword.length < 6) {
                alert('新密码长度不能少于6位');
                return;
            }

            const submitBtn = passwordForm.querySelector('button[type="submit"]');
            const originalText = submitBtn.innerHTML;
            submitBtn.disabled = true;
            submitBtn.innerHTML = '修改中...';

            fetch('/api/changePassword', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    userId: parseInt(userId),
                    oldPassword: oldPassword,
                    newPassword: newPassword
                })
            })
                .then(response => response.json())
                .then(data => {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;
                    if (data.code === 200) {
                        alert('密码修改成功，请重新登录');
                        sessionStorage.clear();
                        window.location.href = '/user/login';
                    } else {
                        alert(data.message || '密码修改失败');
                    }
                })
                .catch(error => {
                    console.error('修改密码错误:', error);
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;
                    alert('网络错误，请稍后重试');
                });
        });
    }

    // ========== 头像上传 ==========
    const avatarWrapper = document.querySelector('.avatar-wrapper');
    const avatarInput = document.getElementById('avatarInput');
    const userAvatar = document.getElementById('userAvatar');

    if (avatarWrapper && avatarInput) {
        avatarWrapper.addEventListener('click', () => avatarInput.click());
        avatarInput.addEventListener('change', function(e) {
            const file = e.target.files[0];
            if (!file) return;

            if (!file.type.startsWith('image/')) {
                alert('请选择图片文件');
                return;
            }
            if (file.size > 2 * 1024 * 1024) {
                alert('图片大小不能超过2MB');
                return;
            }

            let userId = document.getElementById('currentUserId')?.value;
            if (!userId) {
                userId = sessionStorage.getItem('userId');
            }
            if (!userId) {
                alert('请先登录');
                return;
            }

            const formData = new FormData();
            formData.append('avatar', file);
            formData.append('userId', userId);

            const originalContent = userAvatar.innerHTML;
            userAvatar.innerHTML = '<i class="fas fa-spinner fa-spin" style="font-size: 48px;"></i>';

            fetch('/api/uploadAvatar', {
                method: 'POST',
                body: formData
            })
                .then(response => response.json())
                .then(data => {
                    if (data.code === 200) {
                        alert('头像上传成功！');
                        loadUserData();
                    } else {
                        userAvatar.innerHTML = originalContent;
                        alert(data.message || '上传失败');
                    }
                })
                .catch(error => {
                    console.error('上传错误:', error);
                    userAvatar.innerHTML = originalContent;
                    alert('网络错误，请稍后重试');
                });
        });
    }

    // ========== 初始化加载用户数据 ==========
    loadUserData();

})();
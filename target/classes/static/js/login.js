/**
 * 曲苑Hub - 登录页脚本
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // 密码显示/隐藏切换
        const togglePassword = document.getElementById('togglePassword');
        const passwordInput = document.getElementById('password');

        if (togglePassword && passwordInput) {
            togglePassword.addEventListener('click', function() {
                const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
                passwordInput.setAttribute('type', type);
                const icon = togglePassword.querySelector('i');
                if (type === 'password') {
                    icon.classList.remove('fa-eye');
                    icon.classList.add('fa-eye-slash');
                } else {
                    icon.classList.remove('fa-eye-slash');
                    icon.classList.add('fa-eye');
                }
            });
        }

        // 显示错误信息
        function showError(message) {
            const errorDiv = document.getElementById('errorMessage');
            const errorText = document.getElementById('errorText');
            if (errorDiv && errorText) {
                errorText.textContent = message;
                errorDiv.classList.add('show');
                setTimeout(function() {
                    errorDiv.classList.remove('show');
                }, 3000);
            } else {
                alert(message);
            }
        }

        // 登录表单提交
        const loginForm = document.getElementById('loginForm');
        if (loginForm) {
            loginForm.addEventListener('submit', function(e) {
                e.preventDefault();

                const username = document.getElementById('username').value.trim();
                const password = document.getElementById('password').value;

                if (!username || !password) {
                    showError('请输入用户名和密码');
                    return;
                }

                const submitBtn = loginForm.querySelector('button[type="submit"]');
                const originalText = submitBtn.innerHTML;
                submitBtn.disabled = true;
                submitBtn.innerHTML = '<i class="fa fa-spinner fa-spin"></i> 登录中...';

                fetch('/api/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username: username, password: password })
                })
                    .then(response => response.json())
                    .then(result => {
                        submitBtn.disabled = false;
                        submitBtn.innerHTML = originalText;

                        if (result.code === 200) {
                            window.location.href = '/user/profile';
                        } else {
                            showError(result.message || '用户名或密码错误');
                        }
                    })
                    .catch(error => {
                        console.error('登录请求失败:', error);
                        submitBtn.disabled = false;
                        submitBtn.innerHTML = originalText;
                        showError('网络错误，请稍后重试');
                    });
            });
        }

        // 检查是否已登录
        fetch('/api/currentUser')
            .then(response => response.json())
            .then(data => {
                if (data.code === 200 && data.data) {
                    window.location.href = '/user/profile';
                }
            })
            .catch(err => console.log('未登录'));
    });
})();
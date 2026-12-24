/**
 * 曲苑Hub - 注册页脚本
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 密码显示/隐藏切换 ==========
        const togglePassword = document.getElementById('togglePassword');
        const toggleConfirm = document.getElementById('toggleConfirmPassword');
        const passwordInput = document.getElementById('password');
        const confirmInput = document.getElementById('confirmPassword');

        function togglePasswordVisibility(button, input) {
            const type = input.getAttribute('type') === 'password' ? 'text' : 'password';
            input.setAttribute('type', type);
            const icon = button.querySelector('i');
            if (type === 'password') {
                icon.classList.remove('fa-eye');
                icon.classList.add('fa-eye-slash');
            } else {
                icon.classList.remove('fa-eye-slash');
                icon.classList.add('fa-eye');
            }
        }

        if (togglePassword && passwordInput) {
            togglePassword.addEventListener('click', () => togglePasswordVisibility(togglePassword, passwordInput));
        }
        if (toggleConfirm && confirmInput) {
            toggleConfirm.addEventListener('click', () => togglePasswordVisibility(toggleConfirm, confirmInput));
        }

        // ========== 密码强度检测 ==========
        function checkPasswordStrength(password) {
            if (!password || password.length === 0) {
                return { text: '', color: '#e5e7eb', width: '0%' };
            }
            let strength = 0;
            if (password.length >= 6) strength++;
            if (password.length >= 10) strength++;
            if (/[0-9]/.test(password)) strength++;
            if (/[A-Za-z]/.test(password)) strength++;
            if (/[^A-Za-z0-9]/.test(password)) strength++;

            if (strength <= 2) return { text: '弱', color: '#dc2626', width: '33%' };
            if (strength <= 4) return { text: '中', color: '#f59e0b', width: '66%' };
            return { text: '强', color: '#10b981', width: '100%' };
        }

        if (passwordInput) {
            passwordInput.addEventListener('input', function() {
                const result = checkPasswordStrength(this.value);
                const bar = document.getElementById('strengthBar');
                const text = document.getElementById('strengthText');
                if (bar && text) {
                    bar.style.width = result.width;
                    bar.style.backgroundColor = result.color;
                    text.textContent = result.text ? '密码强度：' + result.text : '';
                    text.style.color = result.color;
                }
            });
        }

        // ========== 确认密码验证 ==========
        if (confirmInput && passwordInput) {
            confirmInput.addEventListener('input', function() {
                const errorDiv = document.getElementById('confirmError');
                if (errorDiv) {
                    if (this.value && passwordInput.value !== this.value) {
                        errorDiv.textContent = '两次输入的密码不一致';
                        errorDiv.classList.add('show');
                    } else {
                        errorDiv.classList.remove('show');
                    }
                }
            });
        }

        // ========== 表单验证 ==========
        function validateForm() {
            const username = document.getElementById('username')?.value || '';
            const email = document.getElementById('email')?.value || '';
            const phone = document.getElementById('phone')?.value || '';
            const password = document.getElementById('password')?.value || '';
            const confirm = document.getElementById('confirmPassword')?.value || '';
            const agree = document.getElementById('agreeTerms')?.checked || false;

            const usernameRegex = /^[a-zA-Z0-9_]{4,20}$/;
            const emailRegex = /^[^\s@]+@([^\s@]+\.)+[^\s@]+$/;
            const phoneRegex = /^1[3-9]\d{9}$/;

            if (!username || !usernameRegex.test(username)) {
                alert('用户名格式不正确（4-20位，只能包含字母、数字、下划线）');
                return false;
            }
            if (!email || !emailRegex.test(email)) {
                alert('请输入正确的邮箱格式');
                return false;
            }
            if (phone && !phoneRegex.test(phone)) {
                alert('请输入正确的手机号码');
                return false;
            }
            if (!password || password.length < 6) {
                alert('密码长度不能少于6位');
                return false;
            }
            if (password !== confirm) {
                alert('两次输入的密码不一致');
                return false;
            }
            if (!agree) {
                alert('请阅读并同意用户协议');
                return false;
            }
            return true;
        }

        // ========== 表单提交 ==========
        const registerForm = document.getElementById('registerForm');
        const registerBtn = document.getElementById('registerBtn');

        if (registerForm) {
            registerForm.addEventListener('submit', function(e) {
                e.preventDefault();
                if (!validateForm()) return;

                const registerData = {
                    username: document.getElementById('username')?.value,
                    email: document.getElementById('email')?.value,
                    phone: document.getElementById('phone')?.value || null,
                    nickname: document.getElementById('nickname')?.value || document.getElementById('username')?.value,
                    password: document.getElementById('password')?.value
                };

                registerBtn.disabled = true;
                registerBtn.innerHTML = '<i class="fa fa-spinner fa-spin mr-2"></i> 注册中...';

                fetch('/api/register', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(registerData)
                })
                    .then(response => response.json())
                    .then(result => {
                        if (result.code === 200) {
                            alert('注册成功！请登录');
                            window.location.href = '/user/login';
                        } else {
                            alert(result.message || '注册失败');
                            registerBtn.disabled = false;
                            registerBtn.innerHTML = '<i class="fa fa-user-plus mr-2"></i> 立即注册';
                        }
                    })
                    .catch(error => {
                        console.error('注册请求失败:', error);
                        alert('网络错误，请稍后重试');
                        registerBtn.disabled = false;
                        registerBtn.innerHTML = '<i class="fa fa-user-plus mr-2"></i> 立即注册';
                    });
            });
        }
    });
})();
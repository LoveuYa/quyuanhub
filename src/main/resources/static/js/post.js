/**
 * 曲苑Hub - 发布帖子页面专用脚本
 */

(function() {
    'use strict';

    document.addEventListener('DOMContentLoaded', function() {

        // ========== 字数统计 ==========
        const titleInput = document.getElementById('postTitle');
        const charCount = document.getElementById('titleCount');

        if (titleInput && charCount) {
            function updateCharCount() {
                const length = titleInput.value.length;
                charCount.textContent = length;
                if (length >= 70) {
                    charCount.classList.add('warning');
                    if (length >= 80) {
                        charCount.classList.add('danger');
                    }
                } else {
                    charCount.classList.remove('warning', 'danger');
                }
            }

            titleInput.addEventListener('input', updateCharCount);
            updateCharCount();
        }

        // ========== 富文本编辑器（简化版） ==========
        const editor = document.getElementById('postContent');
        if (editor) {
            // 加粗
            const boldBtn = document.getElementById('btnBold');
            if (boldBtn) {
                boldBtn.addEventListener('click', function() {
                    document.execCommand('bold', false, null);
                    editor.focus();
                });
            }

            // 斜体
            const italicBtn = document.getElementById('btnItalic');
            if (italicBtn) {
                italicBtn.addEventListener('click', function() {
                    document.execCommand('italic', false, null);
                    editor.focus();
                });
            }

            // 下划线
            const underlineBtn = document.getElementById('btnUnderline');
            if (underlineBtn) {
                underlineBtn.addEventListener('click', function() {
                    document.execCommand('underline', false, null);
                    editor.focus();
                });
            }

            // 无序列表
            const listBtn = document.getElementById('btnList');
            if (listBtn) {
                listBtn.addEventListener('click', function() {
                    document.execCommand('insertUnorderedList', false, null);
                    editor.focus();
                });
            }

            // 引用
            const quoteBtn = document.getElementById('btnQuote');
            if (quoteBtn) {
                quoteBtn.addEventListener('click', function() {
                    document.execCommand('formatBlock', false, 'blockquote');
                    editor.focus();
                });
            }

            // 插入链接
            const linkBtn = document.getElementById('btnLink');
            if (linkBtn) {
                linkBtn.addEventListener('click', function() {
                    const url = prompt('请输入链接地址:', 'https://');
                    if (url) {
                        document.execCommand('createLink', false, url);
                    }
                    editor.focus();
                });
            }
        }

        // ========== 标签输入 ==========
        const tagInput = document.getElementById('tagInput');
        const tagContainer = document.getElementById('tagContainer');
        let tags = [];

        function addTag(tagName) {
            if (!tagName.trim()) return;
            if (tags.length >= 5) {
                alert('最多添加5个标签');
                return;
            }
            if (tags.includes(tagName)) {
                alert('标签已存在');
                return;
            }
            tags.push(tagName);
            renderTags();
        }

        function removeTag(index) {
            tags.splice(index, 1);
            renderTags();
        }

        function renderTags() {
            if (tagContainer) {
                tagContainer.innerHTML = '';
                tags.forEach(function(tag, index) {
                    const tagEl = document.createElement('span');
                    tagEl.className = 'tag';
                    tagEl.innerHTML = tag + '<span class="tag-remove" data-index="' + index + '"><i class="fas fa-times"></i></span>';
                    tagContainer.appendChild(tagEl);
                });
                // 添加输入框
                const input = document.createElement('input');
                input.type = 'text';
                input.className = 'tag-input';
                input.placeholder = tags.length >= 5 ? '标签已达上限' : '输入标签后按回车';
                input.id = 'tagInput';
                if (tags.length >= 5) {
                    input.disabled = true;
                }
                tagContainer.appendChild(input);

                // 重新绑定输入框事件
                const newInput = document.getElementById('tagInput');
                if (newInput) {
                    newInput.addEventListener('keypress', function(e) {
                        if (e.key === 'Enter') {
                            e.preventDefault();
                            addTag(this.value);
                            this.value = '';
                        }
                    });
                }

                // 绑定删除按钮事件
                document.querySelectorAll('.tag-remove').forEach(function(btn) {
                    btn.addEventListener('click', function(e) {
                        e.stopPropagation();
                        const index = parseInt(this.getAttribute('data-index'));
                        removeTag(index);
                    });
                });
            }
        }

        if (tagContainer) {
            renderTags();
        }

        // ========== 预览功能 ==========
        const previewBtn = document.getElementById('previewBtn');
        const modalOverlay = document.getElementById('previewModal');
        const modalClose = document.querySelector('.preview-close');
        const previewTitle = document.getElementById('previewTitle');
        const previewContent = document.getElementById('previewContent');

        function showPreview() {
            const title = titleInput ? titleInput.value : '';
            const content = editor ? editor.innerHTML : '';

            if (previewTitle) previewTitle.textContent = title || '未填写标题';
            if (previewContent) previewContent.innerHTML = content || '暂无内容';

            if (modalOverlay) modalOverlay.classList.add('show');
        }

        function closePreview() {
            if (modalOverlay) modalOverlay.classList.remove('show');
        }

        if (previewBtn) {
            previewBtn.addEventListener('click', showPreview);
        }

        if (modalClose) {
            modalClose.addEventListener('click', closePreview);
        }

        if (modalOverlay) {
            modalOverlay.addEventListener('click', function(e) {
                if (e.target === modalOverlay) {
                    closePreview();
                }
            });
        }

        // ========== 表单验证 ==========
        function validateForm() {
            const board = document.getElementById('postBoard');
            const title = titleInput ? titleInput.value.trim() : '';
            const content = editor ? editor.innerText.trim() : '';

            if (!board || board.value === '') {
                alert('请选择帖子板块');
                board.focus();
                return false;
            }

            if (!title) {
                alert('请填写帖子标题');
                titleInput.focus();
                return false;
            }

            if (title.length < 5) {
                alert('标题长度不能少于5个字符');
                titleInput.focus();
                return false;
            }

            if (title.length > 80) {
                alert('标题长度不能超过80个字符');
                titleInput.focus();
                return false;
            }

            if (!content) {
                alert('请填写帖子内容');
                editor.focus();
                return false;
            }

            if (content.length < 10) {
                alert('内容长度不能少于10个字符');
                editor.focus();
                return false;
            }

            return true;
        }

        // ========== 表单提交 ==========
        const postForm = document.getElementById('postForm');
        const submitBtn = document.getElementById('submitBtn');

        if (postForm) {
            postForm.addEventListener('submit', function(e) {
                e.preventDefault();

                if (!validateForm()) return;

                const formData = {
                    board: document.getElementById('postBoard').value,
                    title: titleInput.value,
                    content: editor ? editor.innerHTML : document.getElementById('plainContent').value,
                    tags: tags
                };

                if (submitBtn) {
                    submitBtn.disabled = true;
                    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 发布中...';
                }

                console.log('发布帖子：', formData);

                // 模拟发布成功
                setTimeout(function() {
                    alert('帖子发布成功！');
                    window.location.href = '/post/list';
                }, 1000);

                // 实际项目中的AJAX请求
                /*
                $.ajax({
                    url: '/post/create',
                    type: 'POST',
                    data: formData,
                    success: function(result) {
                        if (result.code === 200) {
                            alert('发布成功');
                            window.location.href = '/post/list';
                        } else {
                            alert(result.message);
                            if (submitBtn) {
                                submitBtn.disabled = false;
                                submitBtn.innerHTML = '<i class="fas fa-paper-plane"></i> 发布帖子';
                            }
                        }
                    },
                    error: function() {
                        alert('网络错误，请稍后重试');
                        if (submitBtn) {
                            submitBtn.disabled = false;
                            submitBtn.innerHTML = '<i class="fas fa-paper-plane"></i> 发布帖子';
                        }
                    }
                });
                */
            });
        }

        // ========== 保存草稿 ==========
        const draftBtn = document.getElementById('draftBtn');
        if (draftBtn) {
            draftBtn.addEventListener('click', function() {
                const formData = {
                    board: document.getElementById('postBoard').value,
                    title: titleInput ? titleInput.value : '',
                    content: editor ? editor.innerHTML : '',
                    tags: tags
                };
                localStorage.setItem('postDraft', JSON.stringify(formData));
                alert('草稿已保存');
            });

            // 加载草稿
            const draft = localStorage.getItem('postDraft');
            if (draft) {
                if (confirm('检测到未发布的草稿，是否恢复？')) {
                    const draftData = JSON.parse(draft);
                    if (document.getElementById('postBoard')) {
                        document.getElementById('postBoard').value = draftData.board || '';
                    }
                    if (titleInput) titleInput.value = draftData.title || '';
                    if (editor) editor.innerHTML = draftData.content || '';
                    if (draftData.tags) {
                        tags = draftData.tags;
                        renderTags();
                    }
                }
            }
        }

        console.log('发布帖子页面加载完成');
    });

})();
// API 基础配置
const API_BASE = '/api';
let authToken = localStorage.getItem('authToken');

// API 请求封装
async function apiRequest(url, options = {}) {
    const config = {
        headers: {
            'Content-Type': 'application/json',
            ...options.headers
        },
        ...options
    };

    if (authToken) {
        config.headers['Authorization'] = `Bearer ${authToken}`;
    }

    try {
        const response = await fetch(API_BASE + url, config);
        const data = await response.json();
        
        if (data.code === 401) {
            // Token过期，清除本地存储
            localStorage.removeItem('authToken');
            authToken = null;
            showLogin();
            return;
        }
        
        return data;
    } catch (error) {
        console.error('API请求失败:', error);
        alert('网络请求失败，请稍后重试');
    }
}

// 显示登录模态框
function showLogin() {
    const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
    loginModal.show();
}

// 显示注册模态框
function showRegister() {
    const registerModal = new bootstrap.Modal(document.getElementById('registerModal'));
    registerModal.show();
}

// 登录表单处理
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const loginData = {
        username: formData.get('username'),
        password: formData.get('password')
    };
    
    const response = await apiRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify(loginData)
    });
    
    if (response && response.code === 200) {
        authToken = response.data.token;
        localStorage.setItem('authToken', authToken);
        
        // 关闭模态框
        const loginModal = bootstrap.Modal.getInstance(document.getElementById('loginModal'));
        loginModal.hide();
        
        // 跳转到工作台
        window.location.href = '/api/dashboard.html';
    } else {
        alert(response.message || '登录失败');
    }
});

// 注册表单处理
document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const registerData = {
        username: formData.get('username'),
        email: formData.get('email'),
        password: formData.get('password'),
        phone: formData.get('phone'),
        referralCode: formData.get('referralCode')
    };
    
    const response = await apiRequest('/auth/register', {
        method: 'POST',
        body: JSON.stringify(registerData)
    });
    
    if (response && response.code === 200) {
        alert('注册成功！请登录');
        
        // 关闭注册模态框，显示登录模态框
        const registerModal = bootstrap.Modal.getInstance(document.getElementById('registerModal'));
        registerModal.hide();
        showLogin();
    } else {
        alert(response.message || '注册失败');
    }
});

// 文案提取功能
async function extractText() {
    const urlInput = document.querySelector('input[placeholder*="链接"]');
    const url = urlInput.value.trim();
    
    if (!url) {
        alert('请输入视频链接');
        return;
    }
    
    if (!authToken) {
        alert('请先登录');
        showLogin();
        return;
    }
    
    const response = await apiRequest('/video-scripts/extract', {
        method: 'POST',
        body: JSON.stringify({
            url: url,
            title: '提取的文案'
        })
    });
    
    if (response && response.code === 200) {
        alert('文案提取成功！');
        // 跳转到工作台查看结果
        window.location.href = '/api/dashboard.html';
    } else {
        alert(response.message || '提取失败');
    }
}

// 绑定提取按钮事件
document.addEventListener('DOMContentLoaded', function() {
    const extractBtn = document.querySelector('.btn-warning');
    if (extractBtn) {
        extractBtn.addEventListener('click', extractText);
    }
    
    // 检查是否已登录
    if (authToken) {
        // 可以在这里更新导航栏显示用户信息
        updateNavBar();
    }
});

// 更新导航栏
async function updateNavBar() {
    const response = await apiRequest('/user/profile');
    if (response && response.code === 200) {
        const user = response.data;
        // 更新导航栏显示用户信息
        const navButtons = document.querySelector('.d-flex');
        navButtons.innerHTML = `
            <span class="me-3">欢迎，${user.username}</span>
            <a href="/api/dashboard.html" class="btn btn-primary">工作台</a>
        `;
    }
}
// Dashboard JavaScript
const API_BASE = '/api';
let authToken = localStorage.getItem('authToken');

// 检查登录状态
if (!authToken) {
    window.location.href = '/index.html';
}

// API 请求封装
async function apiRequest(url, options = {}) {
    const config = {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
            ...options.headers
        },
        ...options
    };

    try {
        const response = await fetch(API_BASE + url, config);
        const data = await response.json();
        
        if (data.code === 401) {
            localStorage.removeItem('authToken');
            window.location.href = '/index.html';
            return;
        }
        
        return data;
    } catch (error) {
        console.error('API请求失败:', error);
        alert('网络请求失败，请稍后重试');
    }
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    loadUserProfile();
    loadDashboardStats();
    
    // 绑定表单事件
    bindFormEvents();
});

// 加载用户资料
async function loadUserProfile() {
    const response = await apiRequest('/user/profile');
    if (response && response.code === 200) {
        const user = response.data;
        document.getElementById('userInfo').innerHTML = `
            <span>欢迎，${user.username} | 算力：${user.credits}</span>
        `;
        
        // 更新统计数据
        document.getElementById('creditsCount').textContent = user.credits;
        document.getElementById('earnings').textContent = `¥${user.totalEarnings || 0}`;
    }
}

// 加载仪表板统计
async function loadDashboardStats() {
    // 加载文案统计
    const scriptsResponse = await apiRequest('/video-scripts?page=0&size=1');
    if (scriptsResponse && scriptsResponse.code === 200) {
        document.getElementById('scriptsCount').textContent = scriptsResponse.data.totalElements || 0;
    }
    
    // 加载推荐统计
    const referralResponse = await apiRequest('/referral/stats');
    if (referralResponse && referralResponse.code === 200) {
        document.getElementById('earnings').textContent = `¥${referralResponse.data.totalEarnings || 0}`;
    }
}

// 绑定表单事件
function bindFormEvents() {
    // 提现表单
    document.getElementById('withdrawForm')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const formData = new FormData(e.target);
        const withdrawData = {
            amount: parseFloat(formData.get('amount')),
            method: formData.get('method'),
            accountInfo: formData.get('accountInfo')
        };
        
        const response = await apiRequest('/referral/withdraw', {
            method: 'POST',
            body: JSON.stringify(withdrawData)
        });
        
        if (response && response.code === 200) {
            alert('提现申请提交成功！');
            e.target.reset();
            loadReferralStats();
        } else {
            alert(response.message || '提交失败');
        }
    });
}

// Tab切换事件处理
document.addEventListener('shown.bs.tab', function (event) {
    const tabId = event.target.getAttribute('href').substring(1);
    
    switch(tabId) {
        case 'scripts':
            loadScripts();
            break;
        case 'videos':
            loadVideoTasks();
            break;
        case 'referral':
            loadReferralStats();
            break;
        case 'profile':
            loadProfileSettings();
            break;
    }
});

// 加载文案列表
async function loadScripts() {
    const response = await apiRequest('/video-scripts?page=0&size=10');
    const container = document.getElementById('scriptsList');
    
    if (response && response.code === 200) {
        const scripts = response.data.content;
        
        if (scripts.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-file-alt fa-3x text-muted mb-3"></i>
                    <p class="text-muted">暂无文案，<a href="#" onclick="showExtractModal()">立即创建</a></p>
                </div>
            `;
        } else {
            const scriptsHtml = scripts.map(script => `
                <div class="card mb-3">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <h6 class="card-title">${script.title}</h6>
                                <p class="text-muted small">${script.type} | ${script.createdAt}</p>
                                <p class="card-text">${script.originalContent ? script.originalContent.substring(0, 100) + '...' : '暂无内容'}</p>
                            </div>
                            <div class="btn-group">
                                <button class="btn btn-sm btn-outline-primary" onclick="viewScript(${script.id})">查看</button>
                                <button class="btn btn-sm btn-outline-success" onclick="rewriteScript(${script.id})">改写</button>
                            </div>
                        </div>
                    </div>
                </div>
            `).join('');
            container.innerHTML = scriptsHtml;
        }
    }
}

// 加载视频任务
async function loadVideoTasks() {
    // TODO: 实现视频任务列表加载
    const container = document.getElementById('videosList');
    container.innerHTML = `
        <div class="text-center py-5">
            <i class="fas fa-video fa-3x text-muted mb-3"></i>
            <p class="text-muted">暂无视频任务，<a href="#" onclick="showVideoModal()">立即创建</a></p>
        </div>
    `;
}

// 加载推荐统计
async function loadReferralStats() {
    const response = await apiRequest('/referral/stats');
    const container = document.getElementById('referralStats');
    
    if (response && response.code === 200) {
        const stats = response.data;
        container.innerHTML = `
            <div class="row g-3">
                <div class="col-md-6">
                    <div class="card bg-light">
                        <div class="card-body text-center">
                            <h4 class="text-primary">${stats.referralCode}</h4>
                            <p class="mb-0">我的推荐码</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card bg-light">
                        <div class="card-body text-center">
                            <h4 class="text-success">${stats.referralCount}</h4>
                            <p class="mb-0">推荐人数</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card bg-light">
                        <div class="card-body text-center">
                            <h4 class="text-warning">¥${stats.totalEarnings || 0}</h4>
                            <p class="mb-0">累计收益</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card bg-light">
                        <div class="card-body text-center">
                            <h4 class="text-info">¥${stats.currentBalance || 0}</h4>
                            <p class="mb-0">可提现余额</p>
                        </div>
                    </div>
                </div>
            </div>
            <div class="mt-4">
                <h6>推荐链接</h6>
                <div class="input-group">
                    <input type="text" class="form-control" id="referralLink" 
                           value="${window.location.origin}?ref=${stats.referralCode}" readonly>
                    <button class="btn btn-outline-secondary" onclick="copyReferralLink()">复制</button>
                </div>
            </div>
        `;
    }
}

// 加载个人设置
async function loadProfileSettings() {
    const response = await apiRequest('/user/profile');
    const container = document.getElementById('profileInfo');
    
    if (response && response.code === 200) {
        const user = response.data;
        container.innerHTML = `
            <div class="row">
                <div class="col-md-6">
                    <h6>基本信息</h6>
                    <table class="table">
                        <tr>
                            <td>用户名</td>
                            <td>${user.username}</td>
                        </tr>
                        <tr>
                            <td>邮箱</td>
                            <td>${user.email}</td>
                        </tr>
                        <tr>
                            <td>手机号</td>
                            <td>${user.phone || '未设置'}</td>
                        </tr>
                        <tr>
                            <td>注册时间</td>
                            <td>${user.createdAt || '-'}</td>
                        </tr>
                    </table>
                </div>
                <div class="col-md-6">
                    <h6>账户状态</h6>
                    <table class="table">
                        <tr>
                            <td>账户状态</td>
                            <td><span class="badge bg-success">${user.status}</span></td>
                        </tr>
                        <tr>
                            <td>用户级别</td>
                            <td><span class="badge bg-primary">${user.role}</span></td>
                        </tr>
                        <tr>
                            <td>算力余额</td>
                            <td>${user.credits}</td>
                        </tr>
                        <tr>
                            <td>现金余额</td>
                            <td>¥${user.balance || 0}</td>
                        </tr>
                    </table>
                </div>
            </div>
        `;
    }
}

// 工具函数
function showExtractModal() {
    alert('文案提取功能开发中...');
}

function showRewriteModal() {
    alert('AI改写功能开发中...');
}

function showVideoModal() {
    alert('视频生成功能开发中...');
}

function viewScript(id) {
    alert(`查看文案 ${id}`);
}

function rewriteScript(id) {
    alert(`改写文案 ${id}`);
}

function copyReferralLink() {
    const linkInput = document.getElementById('referralLink');
    linkInput.select();
    document.execCommand('copy');
    alert('推荐链接已复制到剪贴板！');
}

// 创建订单
async function createOrder(amount, credits) {
    const orderData = {
        amount: amount,
        creditsAmount: credits,
        paymentMethod: 'ALIPAY'
    };
    
    const response = await apiRequest('/payment/create-order', {
        method: 'POST',
        body: JSON.stringify(orderData)
    });
    
    if (response && response.code === 200) {
        alert('订单创建成功！');
        // 这里可以跳转到支付页面
        window.open(response.data.paymentUrl, '_blank');
    } else {
        alert(response.message || '订单创建失败');
    }
}

// 退出登录
function logout() {
    localStorage.removeItem('authToken');
    window.location.href = '/index.html';
}
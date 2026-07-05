const state = { user: null, view: 'store', products: [], sessionId: null };
const view = document.querySelector('#view');
const message = document.querySelector('#message');
const authCard = document.querySelector('#authCard');
const pageTitle = document.querySelector('#pageTitle');
const pageHint = document.querySelector('#pageHint');
const accountText = document.querySelector('#accountText');
const titles = {
    store: ['商城', '商品、推荐和前端埋点都由独立前端调用 REST API 完成。'],
    cart: ['购物车', '购物车读取、数量修改、结算全部走 JSON 接口。'],
    orders: ['我的订单', '订单列表和取消操作由前端调用后端 API。'],
    merchant: ['商家中心', '商家商品、订单发货通过前端管理台操作。'],
    admin: ['管理员', '账号、商家审核、商品打回集中管理。'],
    analytics: ['运营看板', '用户画像、转化漏斗、推荐结果和销售数据由 API 返回。'],
    ai: ['AI 客服配置', 'API Key、模型、知识库和客服会话持久化展示。']
};

async function api(url, options = {}) {
    const response = await fetch(url, {
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    });
    const text = await response.text();
    const data = text ? JSON.parse(text) : {};
    if (!response.ok) throw new Error(data.message || '请求失败');
    return data;
}
function toast(text, ok = false) {
    message.textContent = text;
    message.className = ok ? 'message ok' : 'message';
    message.hidden = false;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => message.hidden = true, 3600);
}
function money(value) { return '￥' + Number(value || 0).toFixed(2); }
function image(url) { return url || '/images/pet-default.svg'; }
function roleName(role) { return { CUSTOMER: '普通用户', MERCHANT: '商家', ADMIN: '管理员' }[role] || role; }
function escapeHtml(text) {
    return String(text ?? '').replace(/[<>&"]/g, s => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[s]));
}
async function refreshMe() {
    const data = await api('/api/auth/me');
    state.user = data.user;
    authCard.hidden = !!state.user;
    document.querySelector('#logoutBtn').hidden = !state.user;
    accountText.textContent = state.user ? `${state.user.displayName} / ${roleName(state.user.role)}` : '未登录';
}
async function switchView(name) {
    state.view = name;
    document.querySelectorAll('.nav button').forEach(btn => btn.classList.toggle('active', btn.dataset.view === name));
    pageTitle.textContent = titles[name][0];
    pageHint.textContent = titles[name][1];
    await render();
}
async function render() {
    try {
        if (state.view === 'store') return renderStore();
        if (state.view === 'cart') return renderCart();
        if (state.view === 'orders') return renderOrders();
        if (state.view === 'merchant') return renderMerchant();
        if (state.view === 'admin') return renderAdmin();
        if (state.view === 'analytics') return renderAnalytics();
        if (state.view === 'ai') return renderAi();
    } catch (error) {
        view.innerHTML = `<section class="panel"><p class="muted">${escapeHtml(error.message)}</p></section>`;
    }
}
async function renderStore() {
    const data = await api('/api/mall/products');
    state.products = data.products || [];
    view.innerHTML = `
        <section class="panel">
            <div class="toolbar">
                <input id="keyword" placeholder="搜索商品、分类，例如 猫粮 / 智能">
                <select id="category"><option value="">全部分类</option><option>宠物食品</option><option>清洁用品</option><option>智能用品</option><option>户外用品</option><option>衣饰用品</option></select>
                <button id="searchBtn">搜索</button>
            </div>
            <div id="productGrid" class="grid"></div>
        </section>
        <section class="panel"><h2>智能推荐</h2><div class="grid">${(data.recommendations || []).map(productCard).join('') || '<p class="muted">暂无推荐</p>'}</div></section>`;
    document.querySelector('#productGrid').innerHTML = state.products.map(productCard).join('');
    document.querySelector('#searchBtn').onclick = async () => {
        const keyword = document.querySelector('#keyword').value.trim();
        const category = document.querySelector('#category').value;
        const next = await api(`/api/mall/products?keyword=${encodeURIComponent(keyword)}&category=${encodeURIComponent(category)}`);
        state.products = next.products || [];
        document.querySelector('#productGrid').innerHTML = state.products.map(productCard).join('');
        await track('SEARCH', category, 'frontend-search');
    };
    bindProductActions();
    await track('PAGE_VIEW', '', 'frontend-store');
}
function productCard(product) {
    return `<article class="card">
        <img src="${escapeHtml(image(product.imageUrl))}" alt="">
        <div class="card-body">
            <span class="badge">${escapeHtml(product.category)}</span>
            <h3>${escapeHtml(product.name)}</h3>
            <p class="muted">${escapeHtml(product.description || '')}</p>
            <div class="price">${money(product.price)}</div>
            <p class="muted">库存 ${product.stock} · ${escapeHtml(product.merchantName || '平台商家')}</p>
            <div class="toolbar"><button data-detail="${product.id}">详情</button><button class="secondary" data-add-cart="${product.id}">加入购物车</button></div>
        </div>
    </article>`;
}
function bindProductActions() {
    document.querySelectorAll('[data-add-cart]').forEach(btn => btn.onclick = async () => {
        await api('/api/mall/cart/add', { method: 'POST', body: JSON.stringify({ productId: btn.dataset.addCart, quantity: 1 }) });
        toast('已加入购物车。', true);
    });
    document.querySelectorAll('[data-detail]').forEach(btn => btn.onclick = async () => {
        const data = await api(`/api/mall/products/${btn.dataset.detail}`);
        const product = data.product;
        view.innerHTML = `<section class="panel split">
            <img class="card" src="${escapeHtml(image(product.imageUrl))}" alt="" style="width:100%;height:360px;object-fit:cover">
            <div><span class="badge">${escapeHtml(product.category)}</span><h2>${escapeHtml(product.name)}</h2><p class="price">${money(product.price)}</p><p>${escapeHtml(product.description || '')}</p><p class="muted">库存 ${product.stock} · 商家 ${escapeHtml(product.merchantName || product.merchantId)}</p><div class="toolbar"><button data-add-cart="${product.id}">加入购物车</button><button class="secondary" id="backStore">返回商城</button></div></div>
        </section>`;
        document.querySelector('#backStore').onclick = () => switchView('store');
        bindProductActions();
    });
}
async function renderCart() {
    const data = await api('/api/mall/cart');
    const items = data.items || [];
    view.innerHTML = `<section class="panel"><h2>购物车</h2><div class="scroll-table"><table><thead><tr><th>选择</th><th>商品</th><th>单价</th><th>数量</th><th>小计</th><th>操作</th></tr></thead><tbody>${items.map(item => `<tr><td><input type="checkbox" class="cart-check" value="${item.cartId}" checked></td><td>${escapeHtml(item.productName)}</td><td>${money(item.price)}</td><td><input data-cart-qty="${item.productId}" type="number" min="0" value="${item.quantity}"></td><td>${money(item.subtotal)}</td><td><button class="danger" data-remove-cart="${item.productId}">移除</button></td></tr>`).join('')}</tbody></table></div><h3>合计：${money(data.total)}</h3></section>
    <section class="panel form-grid"><h2>结算地址</h2><label>省<input id="province" value="上海市"></label><label>市<input id="city" value="上海市"></label><label>区县<input id="county" value="浦东新区"></label><label>详细地址<input id="detailAddress" value="世纪大道 1 号"></label><button id="checkoutBtn" class="wide">提交订单</button></section>`;
    document.querySelectorAll('[data-cart-qty]').forEach(input => input.onchange = async () => {
        await api('/api/mall/cart/update', { method: 'POST', body: JSON.stringify({ productId: input.dataset.cartQty, quantity: input.value }) });
        await renderCart();
    });
    document.querySelectorAll('[data-remove-cart]').forEach(btn => btn.onclick = async () => {
        await api('/api/mall/cart/remove', { method: 'POST', body: JSON.stringify({ productId: btn.dataset.removeCart }) });
        await renderCart();
    });
    document.querySelector('#checkoutBtn').onclick = async () => {
        const selectedCartIds = [...document.querySelectorAll('.cart-check:checked')].map(item => Number(item.value));
        const payload = {
            selectedCartIds,
            province: document.querySelector('#province').value,
            city: document.querySelector('#city').value,
            county: document.querySelector('#county').value,
            detailAddress: document.querySelector('#detailAddress').value
        };
        const result = await api('/api/mall/checkout', { method: 'POST', body: JSON.stringify(payload) });
        toast(result.message, true);
        await switchView('orders');
    };
}
async function renderOrders() {
    const data = await api('/api/mall/orders');
    view.innerHTML = tablePanel('我的订单', ['订单', '商品', '数量', '金额', '地址', '状态', '操作'], (data.orders || []).map(order => `<tr><td>${order.id}</td><td>${escapeHtml(order.productName)}</td><td>${order.quantity}</td><td>${money(order.totalAmount)}</td><td>${escapeHtml(order.deliveryAddress)}</td><td>${order.status}</td><td>${order.status === 'CREATED' ? `<button data-cancel-order="${order.id}">取消</button>` : ''}</td></tr>`).join(''));
    document.querySelectorAll('[data-cancel-order]').forEach(btn => btn.onclick = async () => {
        const result = await api('/api/mall/orders/cancel', { method: 'POST', body: JSON.stringify({ id: btn.dataset.cancelOrder }) });
        toast(result.message, true);
        await renderOrders();
    });
}
async function renderMerchant() {
    const data = await api('/api/merchant/dashboard');
    view.innerHTML = `<section class="panel"><h2>商家状态：${escapeHtml(data.reviewStatus)}</h2><form id="productForm" class="form-grid"><h2>商品上架 / 编辑</h2><input name="id" type="hidden"><label>名称<input name="name" required></label><label>分类<input name="category" value="宠物食品" required></label><label>价格<input name="price" type="number" step="0.01" value="99"></label><label>库存<input name="stock" type="number" value="20"></label><label class="wide">图片地址<input name="imageUrl" value="/images/pet-default.svg"></label><label class="wide">描述<textarea name="description">适合宠物日常使用的优选商品。</textarea></label><button class="wide" type="submit">保存商品</button></form></section>
    ${tablePanel('我的商品', ['ID', '名称', '分类', '价格', '库存', '状态', '操作'], (data.products || []).map(product => `<tr><td>${product.id}</td><td>${escapeHtml(product.name)}</td><td>${escapeHtml(product.category)}</td><td>${money(product.price)}</td><td>${product.stock}</td><td>${product.status}</td><td><button data-edit-product="${product.id}">编辑</button> <button data-product-status="${product.id}:${product.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'}">${product.status === 'ON_SALE' ? '下架' : '上架'}</button></td></tr>`).join(''))}
    ${tablePanel('商家订单', ['订单', '客户', '商品', '金额', '状态', '操作'], (data.orders || []).map(order => `<tr><td>${order.id}</td><td>${escapeHtml(order.customerName)}</td><td>${escapeHtml(order.productName)}</td><td>${money(order.totalAmount)}</td><td>${order.status}</td><td>${order.status === 'CREATED' ? `<button data-ship-order="${order.id}">发货</button>` : ''}</td></tr>`).join(''))}`;
    document.querySelector('#productForm').onsubmit = async event => {
        event.preventDefault();
        const payload = Object.fromEntries(new FormData(event.target).entries());
        if (!payload.id) delete payload.id;
        const result = await api('/api/merchant/products', { method: 'POST', body: JSON.stringify(payload) });
        toast(result.message, true);
        await renderMerchant();
    };
    document.querySelectorAll('[data-edit-product]').forEach(btn => btn.onclick = () => {
        const product = data.products.find(item => String(item.id) === btn.dataset.editProduct);
        const form = document.querySelector('#productForm');
        Object.keys(product).forEach(key => form.elements[key] && (form.elements[key].value = product[key] || ''));
        window.scrollTo({ top: 0, behavior: 'smooth' });
    });
    document.querySelectorAll('[data-product-status]').forEach(btn => btn.onclick = async () => {
        const [id, status] = btn.dataset.productStatus.split(':');
        const result = await api('/api/merchant/products/status', { method: 'POST', body: JSON.stringify({ id, status }) });
        toast(result.message, true);
        await renderMerchant();
    });
    document.querySelectorAll('[data-ship-order]').forEach(btn => btn.onclick = async () => {
        const result = await api('/api/merchant/orders/ship', { method: 'POST', body: JSON.stringify({ id: btn.dataset.shipOrder }) });
        toast(result.message, true);
        await renderMerchant();
    });
}
async function renderAdmin() {
    const data = await api('/api/admin/overview');
    view.innerHTML = `${tablePanel('商家申请', ['ID', '商家', '店铺', '说明', '状态', '操作'], (data.applications || []).map(item => `<tr><td>${item.id}</td><td>${escapeHtml(item.username || item.userId)}</td><td>${escapeHtml(item.shopName)}</td><td>${escapeHtml(item.reason)}</td><td>${item.status}</td><td><button data-review="${item.id}:APPROVED">通过</button> <button class="danger" data-review="${item.id}:REJECTED">拒绝</button></td></tr>`).join(''))}
    ${tablePanel('账号管理', ['ID', '用户名', '角色', '显示名', '状态', '操作'], (data.accounts || []).map(user => `<tr><td>${user.id}</td><td>${escapeHtml(user.username)}</td><td>${user.role}</td><td>${escapeHtml(user.displayName)}</td><td>${user.status}</td><td><button data-account="${user.id}:${user.role}:${user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'}">${user.status === 'ACTIVE' ? '禁用' : '启用'}</button></td></tr>`).join(''))}
    ${tablePanel('商品监管', ['ID', '商品', '商家', '状态', '操作'], (data.products || []).map(product => `<tr><td>${product.id}</td><td>${escapeHtml(product.name)}</td><td>${escapeHtml(product.merchantName || product.merchantId)}</td><td>${product.status}</td><td><button class="danger" data-return-product="${product.id}">打回</button></td></tr>`).join(''))}`;
    document.querySelectorAll('[data-review]').forEach(btn => btn.onclick = async () => {
        const [id, status] = btn.dataset.review.split(':');
        const result = await api('/api/admin/applications/review', { method: 'POST', body: JSON.stringify({ id, status, comment: '前端分离管理台处理' }) });
        toast(result.message, true);
        await renderAdmin();
    });
    document.querySelectorAll('[data-account]').forEach(btn => btn.onclick = async () => {
        const [id, role, status] = btn.dataset.account.split(':');
        const result = await api('/api/admin/accounts/status', { method: 'POST', body: JSON.stringify({ id, role, status }) });
        toast(result.message, true);
        await renderAdmin();
    });
    document.querySelectorAll('[data-return-product]').forEach(btn => btn.onclick = async () => {
        const result = await api('/api/admin/products/return', { method: 'POST', body: JSON.stringify({ id: btn.dataset.returnProduct, reason: '前端分离管理台打回商品，请修改信息。' }) });
        toast(result.message, true);
        await renderAdmin();
    });
}
async function renderAnalytics() {
    const data = await api('/api/admin/analytics');
    view.innerHTML = `<section class="panel metrics"><div class="metric"><span>今日事件</span><strong>${data.todayEvents || 0}</strong></div><div class="metric"><span>画像用户</span><strong>${(data.profiles || []).length}</strong></div><div class="metric"><span>推荐商品</span><strong>${(data.recommendations || []).length}</strong></div></section>
    <section class="split">${metricList('事件类型', data.eventMetrics)}${metricList('分类热度', data.categoryMetrics)}${metricList('转化漏斗', data.conversionFunnel)}${metricList('销售趋势', data.salesTrend)}</section>
    ${tablePanel('用户画像', ['用户', '偏好分类', '浏览', '加购', '订单', '活跃分'], (data.profiles || []).map(item => `<tr><td>${escapeHtml(item.customerName || item.customerId)}</td><td>${escapeHtml(item.favoriteCategory)}</td><td>${item.browseCount}</td><td>${item.cartCount}</td><td>${item.orderCount}</td><td>${item.activityScore}</td></tr>`).join(''))}`;
}
async function renderAi() {
    const data = await api('/api/admin/ai');
    const config = data.config || {};
    view.innerHTML = `<section class="panel form-grid"><h2>AI API 配置</h2><label class="wide">API Key<input id="apiKey" type="password" value="${escapeHtml(config.api_key || '')}"></label><label>Base URL<input id="baseUrl" value="${escapeHtml(config.base_url || '')}" placeholder="https://api.example.com/v1"></label><label>Chat Model<input id="chatModel" value="${escapeHtml(config.chat_model || '')}" placeholder="gpt-4o-mini"></label><label>Temperature<input id="temperature" type="number" step="0.1" value="${escapeHtml(config.temperature || '0.7')}"></label><label>Max Tokens<input id="maxTokens" type="number" value="${escapeHtml(config.max_tokens || '800')}"></label><label class="wide">系统提示词<textarea id="systemPrompt">${escapeHtml(config.system_prompt || '')}</textarea></label><button id="saveAi" type="button">保存配置</button><button id="testAi" type="button" class="secondary">测试 API</button></section>
    <section class="panel metrics"><div class="metric"><span>会话数</span><strong>${data.sessionCount}</strong></div><div class="metric"><span>消息数</span><strong>${data.messageCount}</strong></div></section>
    ${tablePanel('客服知识库', ['标题', '分类', '内容'], (data.knowledgeList || []).map(item => `<tr><td>${escapeHtml(item.title)}</td><td>${escapeHtml(item.category)}</td><td>${escapeHtml(item.content)}</td></tr>`).join(''))}
    ${tablePanel('最近客服会话', ['ID', '角色', '用户', '标题', '消息数'], (data.chatSessions || []).map(item => `<tr><td>${item.id}</td><td>${item.userRole}</td><td>${escapeHtml(item.userName || item.userId)}</td><td>${escapeHtml(item.title)}</td><td>${item.messageCount}</td></tr>`).join(''))}`;
    document.querySelector('#saveAi').onclick = async () => {
        const payload = {
            apiKey: document.querySelector('#apiKey').value,
            baseUrl: document.querySelector('#baseUrl').value,
            chatModel: document.querySelector('#chatModel').value,
            temperature: document.querySelector('#temperature').value,
            maxTokens: document.querySelector('#maxTokens').value,
            systemPrompt: document.querySelector('#systemPrompt').value
        };
        const result = await api('/api/admin/ai/config', { method: 'POST', body: JSON.stringify(payload) });
        toast(result.message, true);
    };
    document.querySelector('#testAi').onclick = async () => {
        const result = await api('/api/admin/ai/test', { method: 'POST', body: '{}' });
        toast(`${result.status || '测试结果'}：${result.message || result.response || ''}`, result.status === 'success');
    };
}
function metricList(title, rows = []) {
    return `<section class="panel"><h2>${title}</h2>${(rows || []).map(row => `<p><strong>${escapeHtml(row.label)}</strong> <span class="muted">${escapeHtml(row.value)}</span></p>`).join('') || '<p class="muted">暂无数据</p>'}</section>`;
}
function tablePanel(title, heads, rows) {
    return `<section class="panel"><h2>${title}</h2><div class="scroll-table"><table><thead><tr>${heads.map(head => `<th>${head}</th>`).join('')}</tr></thead><tbody>${rows || `<tr><td colspan="${heads.length}" class="muted">暂无数据</td></tr>`}</tbody></table></div></section>`;
}
async function track(eventType, category, source) {
    try {
        await api('/api/mall/events', { method: 'POST', body: JSON.stringify({ eventType, category, source, quantity: 1 }) });
    } catch (error) {}
}
async function chatSend(text) {
    addChat('user', text);
    addChat('assistant', '正在思考，请稍候...');
    try {
        const data = await api('/api/chat/send', { method: 'POST', body: JSON.stringify({ sessionId: state.sessionId, message: text }) });
        state.sessionId = data.sessionId || state.sessionId;
        document.querySelector('#chatMessages').lastElementChild.remove();
        addChat('assistant', data.reply || '暂时没有回复。', data.source);
    } catch (error) {
        document.querySelector('#chatMessages').lastElementChild.remove();
        addChat('assistant', error.message);
    }
}
function addChat(role, text, source) {
    const item = document.createElement('div');
    item.className = `chat-msg ${role}`;
    item.innerHTML = `${escapeHtml(text)}${source ? `<small>来源：${escapeHtml(source)}</small>` : ''}`;
    document.querySelector('#chatMessages').appendChild(item);
    document.querySelector('#chatMessages').scrollTop = 999999;
}
async function loadChat() {
    const data = await api('/api/chat/latest');
    document.querySelector('#chatMessages').innerHTML = '';
    if (data.session) state.sessionId = data.session.id;
    (data.messages || []).forEach(item => addChat(item.role === 'assistant' ? 'assistant' : 'user', item.content));
    if (!data.messages || data.messages.length === 0) addChat('assistant', '您好，我可以帮您解答商品、订单、商家上架和平台规则问题。');
}
document.querySelectorAll('.nav button').forEach(btn => btn.onclick = () => switchView(btn.dataset.view));
document.querySelector('#loginForm').onsubmit = async event => {
    event.preventDefault();
    const result = await api('/api/auth/login', { method: 'POST', body: JSON.stringify(Object.fromEntries(new FormData(event.target).entries())) });
    toast('登录成功。', true);
    await refreshMe();
    await switchView(result.user.role === 'ADMIN' ? 'admin' : result.user.role === 'MERCHANT' ? 'merchant' : 'store');
};
document.querySelector('#registerForm').onsubmit = async event => {
    event.preventDefault();
    const result = await api('/api/auth/register', { method: 'POST', body: JSON.stringify(Object.fromEntries(new FormData(event.target).entries())) });
    toast(result.message, true);
};
document.querySelectorAll('[data-login]').forEach(btn => btn.onclick = async () => {
    const [username, password] = btn.dataset.login.split(':');
    const result = await api('/api/auth/login', { method: 'POST', body: JSON.stringify({ username, password }) });
    toast(`${result.user.displayName} 登录成功。`, true);
    await refreshMe();
    await switchView(result.user.role === 'ADMIN' ? 'admin' : result.user.role === 'MERCHANT' ? 'merchant' : 'store');
});
document.querySelector('#logoutBtn').onclick = async () => {
    await api('/api/auth/logout', { method: 'POST', body: '{}' });
    state.user = null;
    toast('已退出登录。', true);
    await refreshMe();
    await switchView('store');
};
document.querySelector('#chatToggle').onclick = async () => {
    const panel = document.querySelector('#chatPanel');
    panel.hidden = !panel.hidden;
    if (!panel.hidden) await loadChat();
};
document.querySelector('#chatClose').onclick = () => document.querySelector('#chatPanel').hidden = true;
document.querySelector('#chatForm').onsubmit = async event => {
    event.preventDefault();
    const input = event.target.elements.message;
    const text = input.value.trim();
    if (!text) return;
    input.value = '';
    await chatSend(text);
};
document.querySelectorAll('.chat-suggestions button').forEach(btn => btn.onclick = () => chatSend(btn.textContent));
(async function init() {
    await refreshMe();
    await switchView('store');
})();

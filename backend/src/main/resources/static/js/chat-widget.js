(function () {
    var scriptPath = document.currentScript && document.currentScript.src
        ? new URL(document.currentScript.src).pathname
        : '/js/chat-widget.js';
    var contextPath = scriptPath.replace(/\/js\/chat-widget\.js$/, '');
    var sessionId = null;
    var opened = false;

    function endpoint(path) {
        return contextPath + path;
    }

    function createWidget() {
        var root = document.createElement('div');
        root.className = 'chat-widget';
        root.innerHTML = [
            '<button class="chat-toggle" type="button">智能客服</button>',
            '<section class="chat-panel" hidden>',
            '  <header><strong>宠物商城智能客服</strong><button type="button" class="chat-close">×</button></header>',
            '  <div class="chat-messages"></div>',
            '  <div class="chat-suggestions">',
            '    <button type="button">怎么选择宠物食品？</button>',
            '    <button type="button">订单可以取消吗？</button>',
            '    <button type="button">商家怎么上架商品？</button>',
            '  </div>',
            '  <form class="chat-input">',
            '    <input name="message" autocomplete="off" placeholder="输入问题，例如：猫砂怎么选？">',
            '    <button type="submit">发送</button>',
            '  </form>',
            '</section>'
        ].join('');
        document.body.appendChild(root);
        return root;
    }

    function addMessage(root, role, content, source) {
        var list = root.querySelector('.chat-messages');
        var item = document.createElement('div');
        item.className = 'chat-message ' + role;
        item.innerHTML = '<div></div>' + (source ? '<small>' + source + '</small>' : '');
        item.querySelector('div').textContent = content;
        list.appendChild(item);
        list.scrollTop = list.scrollHeight;
    }

    async function loadLatest(root) {
        try {
            var response = await fetch(endpoint('/api/chat/latest'));
            if (!response.ok) return;
            var data = await response.json();
            if (data.session) {
                sessionId = data.session.id;
            }
            if (Array.isArray(data.messages) && data.messages.length) {
                root.querySelector('.chat-messages').innerHTML = '';
                data.messages.forEach(function (msg) {
                    addMessage(root, msg.role === 'assistant' ? 'assistant' : 'user', msg.content);
                });
            }
        } catch (e) {
            // Keep the widget usable even when history loading fails.
        }
    }

    async function send(root, message) {
        addMessage(root, 'user', message);
        var input = root.querySelector('.chat-input input');
        input.disabled = true;
        addMessage(root, 'assistant', '正在思考，请稍候...');
        try {
            var response = await fetch(endpoint('/api/chat/send'), {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ sessionId: sessionId, message: message })
            });
            var data = await response.json();
            sessionId = data.sessionId || sessionId;
            var list = root.querySelector('.chat-messages');
            list.lastElementChild.remove();
            addMessage(root, 'assistant', data.reply || '暂时没有回复。', data.source ? '来源：' + data.source : '');
        } catch (e) {
            var messages = root.querySelector('.chat-messages');
            messages.lastElementChild.remove();
            addMessage(root, 'assistant', '客服接口暂时不可用，请稍后再试。');
        } finally {
            input.disabled = false;
            input.focus();
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        var root = createWidget();
        var panel = root.querySelector('.chat-panel');
        root.querySelector('.chat-toggle').addEventListener('click', function () {
            opened = !opened;
            panel.hidden = !opened;
            if (opened) {
                loadLatest(root);
                root.querySelector('.chat-input input').focus();
            }
        });
        root.querySelector('.chat-close').addEventListener('click', function () {
            opened = false;
            panel.hidden = true;
        });
        root.querySelector('.chat-input').addEventListener('submit', function (event) {
            event.preventDefault();
            var input = root.querySelector('.chat-input input');
            var value = input.value.trim();
            if (!value) return;
            input.value = '';
            send(root, value);
        });
        root.querySelectorAll('.chat-suggestions button').forEach(function (button) {
            button.addEventListener('click', function () {
                send(root, button.textContent);
            });
        });
        addMessage(root, 'assistant', '您好，我可以帮您解答宠物商品、订单售后、商家上架和平台规则问题。');
    });
})();

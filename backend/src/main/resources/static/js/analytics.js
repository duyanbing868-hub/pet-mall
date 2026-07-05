(function () {
    var contextPath = '';
    if (document.currentScript && document.currentScript.src) {
        var scriptPath = new URL(document.currentScript.src).pathname;
        contextPath = scriptPath.replace(/\/js\/analytics\.js$/, '');
    }

    function endpoint() {
        return contextPath + '/api/analytics/events';
    }

    function send(event) {
        var payload = JSON.stringify(event);
        if (navigator.sendBeacon) {
            navigator.sendBeacon(endpoint(), new Blob([payload], { type: 'application/json' }));
            return;
        }
        fetch(endpoint(), {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: payload,
            keepalive: true
        }).catch(function () {});
    }

    document.addEventListener('DOMContentLoaded', function () {
        send({
            eventType: 'PAGE_VIEW',
            source: window.location.pathname
        });

        document.querySelectorAll('form.search').forEach(function (form) {
            form.addEventListener('submit', function () {
                var input = form.querySelector('input[name="keyword"]');
                send({
                    eventType: 'SEARCH',
                    source: input && input.value ? input.value.trim() : 'empty'
                });
            });
        });
    });
})();

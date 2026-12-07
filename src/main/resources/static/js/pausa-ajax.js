window.pausaAjaxHeaders = function (extraHeaders) {
    const headers = Object.assign({ "X-Requested-With": "XMLHttpRequest" }, extraHeaders || {});
    const tokenMeta = document.querySelector('meta[name="_csrf"]');
    const headerMeta = document.querySelector('meta[name="_csrf_header"]');
    if (tokenMeta && headerMeta && tokenMeta.content && headerMeta.content) {
        headers[headerMeta.content] = tokenMeta.content;
    }
    return headers;
};

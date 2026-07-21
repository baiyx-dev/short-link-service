const form = document.querySelector('#shortLinkForm');
const submitButton = document.querySelector('#submitButton');
const resultPanel = document.querySelector('#resultPanel');
const resultLink = document.querySelector('#resultLink');
const copyResult = document.querySelector('#copyResult');
const linksList = document.querySelector('#linksList');
const refreshButton = document.querySelector('#refreshButton');
const serviceState = document.querySelector('#serviceState');
const toast = document.querySelector('#toast');

let toastTimer;

function showToast(message, isError = false) {
    window.clearTimeout(toastTimer);
    toast.textContent = message;
    toast.classList.toggle('error', isError);
    toast.classList.add('show');
    toastTimer = window.setTimeout(() => toast.classList.remove('show'), 2600);
}

async function getErrorMessage(response) {
    try {
        const data = await response.json();
        return data.message || data.error || `请求失败（${response.status}）`;
    } catch (_) {
        return `请求失败（${response.status}）`;
    }
}

async function copyText(value) {
    try {
        await navigator.clipboard.writeText(value);
    } catch (_) {
        const input = document.createElement('textarea');
        input.value = value;
        input.style.position = 'fixed';
        input.style.opacity = '0';
        document.body.appendChild(input);
        input.select();
        document.execCommand('copy');
        input.remove();
    }
    showToast('链接已复制');
}

function formatDate(value) {
    if (!value) return '永久有效';
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return `有效期至 ${date.toLocaleString('zh-CN', { hour12: false })}`;
}

function createLinkItem(link) {
    const item = document.createElement('article');
    item.className = 'link-item';

    const main = document.createElement('div');
    main.className = 'link-main';
    const title = document.createElement('strong');
    title.textContent = link.title || '未命名链接';
    const shortAddress = document.createElement('a');
    shortAddress.className = 'short-address';
    shortAddress.href = `/${encodeURIComponent(link.code)}`;
    shortAddress.target = '_blank';
    shortAddress.rel = 'noopener';
    shortAddress.textContent = `${window.location.host}/${link.code}`;
    main.append(title, shortAddress);

    const details = document.createElement('div');
    const original = document.createElement('div');
    original.className = 'original-address';
    original.title = link.originalUrl;
    original.textContent = link.originalUrl;
    const meta = document.createElement('div');
    meta.className = 'link-meta';
    meta.textContent = `${formatDate(link.expireTime)} · ${link.clickCount || 0} 次访问`;
    details.append(original, meta);

    const actions = document.createElement('div');
    actions.className = 'link-actions';
    const copy = document.createElement('button');
    copy.className = 'icon-button';
    copy.type = 'button';
    copy.textContent = '复制';
    copy.addEventListener('click', () => copyText(`${window.location.origin}/${link.code}`));
    const visit = document.createElement('button');
    visit.className = 'icon-button';
    visit.type = 'button';
    visit.textContent = '访问 ↗';
    visit.addEventListener('click', () => window.open(`/${encodeURIComponent(link.code)}`, '_blank', 'noopener'));
    actions.append(copy, visit);

    item.append(main, details, actions);
    return item;
}

async function loadLinks() {
    refreshButton.disabled = true;
    linksList.replaceChildren(Object.assign(document.createElement('div'), {
        className: 'empty-state',
        textContent: '正在加载短链…'
    }));

    try {
        const response = await fetch('/api/short-links');
        if (!response.ok) throw new Error(await getErrorMessage(response));
        const links = await response.json();
        linksList.replaceChildren();

        if (!links.length) {
            linksList.append(Object.assign(document.createElement('div'), {
                className: 'empty-state',
                textContent: '还没有短链，在上方创建第一条吧。'
            }));
            return;
        }

        links.forEach(link => linksList.append(createLinkItem(link)));
    } catch (error) {
        linksList.replaceChildren(Object.assign(document.createElement('div'), {
            className: 'empty-state',
            textContent: `列表加载失败：${error.message}`
        }));
    } finally {
        refreshButton.disabled = false;
    }
}

async function checkService() {
    try {
        const response = await fetch('/test');
        if (!response.ok) throw new Error();
        serviceState.className = 'service-state online';
        serviceState.lastElementChild.textContent = '服务运行正常';
    } catch (_) {
        serviceState.className = 'service-state offline';
        serviceState.lastElementChild.textContent = '服务暂不可用';
    }
}

form.addEventListener('submit', async event => {
    event.preventDefault();
    const originalUrl = document.querySelector('#originalUrl').value.trim();
    const title = document.querySelector('#title').value.trim();
    const expireTime = document.querySelector('#expireTime').value;

    try {
        const parsed = new URL(originalUrl);
        if (!['http:', 'https:'].includes(parsed.protocol)) {
            throw new Error('请输入以 http:// 或 https:// 开头的链接');
        }
    } catch (error) {
        showToast(error.message === 'Invalid URL' ? '请输入完整、有效的网址' : error.message, true);
        return;
    }

    submitButton.disabled = true;
    submitButton.firstElementChild.textContent = '正在生成…';

    try {
        const response = await fetch('/api/short-link', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                originalUrl,
                title: title || null,
                expireTime: expireTime || null
            })
        });
        if (!response.ok) throw new Error(await getErrorMessage(response));

        const result = await response.json();
        resultLink.href = result.shortUrl;
        resultLink.textContent = result.shortUrl;
        resultPanel.hidden = false;
        resultPanel.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        showToast('短链创建成功');
        await loadLinks();
    } catch (error) {
        showToast(error.message, true);
    } finally {
        submitButton.disabled = false;
        submitButton.firstElementChild.textContent = '生成短链';
    }
});

copyResult.addEventListener('click', () => copyText(resultLink.href));
refreshButton.addEventListener('click', loadLinks);

checkService();
loadLinks();

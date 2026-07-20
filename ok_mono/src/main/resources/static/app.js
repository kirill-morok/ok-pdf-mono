const dropzone = document.getElementById('dropzone');
const fileInput = document.getElementById('file-input');
const percentInput = document.getElementById('percent-input');
const percentLabel = document.getElementById('percent-label');

const loadingEl = document.getElementById('loading');
const errorEl = document.getElementById('error');
const resultEl = document.getElementById('result');

const fullNameEl = document.getElementById('full-name');
const yearsBody = document.getElementById('years-body');
const totalSumEl = document.getElementById('total-sum');
const totalMinusEl = document.getElementById('total-minus');
const summaryTextEl = document.getElementById('summary-text');
const copyBtn = document.getElementById('copy-btn');

const moneyFormat = new Intl.NumberFormat('uk-UA', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
});

let lastParsed = null;

fileInput.addEventListener('change', (e) => {
    if (e.target.files && e.target.files[0]) uploadFile(e.target.files[0]);
});

['dragenter', 'dragover'].forEach(evt =>
    dropzone.addEventListener(evt, (e) => {
        e.preventDefault();
        dropzone.classList.add('dragover');
    })
);

['dragleave', 'drop'].forEach(evt =>
    dropzone.addEventListener(evt, (e) => {
        e.preventDefault();
        dropzone.classList.remove('dragover');
    })
);

dropzone.addEventListener('drop', (e) => {
    const file = e.dataTransfer.files && e.dataTransfer.files[0];
    if (file) uploadFile(file);
});

percentInput.addEventListener('input', () => {
    if (lastParsed) renderTotals();
});

async function uploadFile(file) {
    if (file.type !== 'application/pdf' && !file.name.toLowerCase().endsWith('.pdf')) {
        showError('Файл повинен бути у форматі PDF');
        return;
    }

    hide(errorEl);
    hide(resultEl);
    show(loadingEl);

    const form = new FormData();
    form.append('file', file);

    try {
        const res = await fetch('/api/parse', { method: 'POST', body: form });
        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || 'Не вдалося обробити файл');
        }
        lastParsed = data;
        renderResult();
    } catch (err) {
        showError(err.message);
    } finally {
        hide(loadingEl);
    }
}

function renderResult() {
    fullNameEl.textContent = lastParsed.fullName;

    yearsBody.innerHTML = '';
    lastParsed.yearTotals.forEach(({ year, amount }) => {
        const tr = document.createElement('tr');
        tr.innerHTML = `<td>${year}</td><td>${moneyFormat.format(amount)}</td>`;
        yearsBody.appendChild(tr);
    });

    renderTotals();
    show(resultEl);
}

function renderTotals() {
    const percent = clampPercent(parseFloat(percentInput.value));
    percentLabel.textContent = formatPercentLabel(percent);
    const total = Number(lastParsed.totalSum);
    const minus = total * (1 - percent / 100);
    totalSumEl.textContent = moneyFormat.format(total) + ' ₴';
    totalMinusEl.textContent = moneyFormat.format(minus) + ' ₴';
    summaryTextEl.textContent = buildSummary(percent, total, minus);
}

function buildSummary(percent, total, minus) {
    const years = lastParsed.yearTotals.map(y => y.year);
    const minYear = Math.min(...years);
    const maxYear = Math.max(...years);
    return `${lastParsed.formType} ${lastParsed.fullName} за період ${minYear}-${maxYear}, `
        + `загальна сума ${moneyFormat.format(total)} грн, `
        + `з урахуванням ${formatPercentLabel(percent)}% ${moneyFormat.format(minus)} грн`;
}

function clampPercent(v) {
    if (isNaN(v)) return 0;
    if (v < 0) return 0;
    if (v > 100) return 100;
    return v;
}

function formatPercentLabel(v) {
    return Number.isInteger(v) ? String(v) : String(v);
}

function showError(msg) {
    errorEl.textContent = msg;
    show(errorEl);
    hide(resultEl);
}

function show(el) { el.classList.remove('hidden'); }
function hide(el) { el.classList.add('hidden'); }

copyBtn.addEventListener('click', async () => {
    try {
        await navigator.clipboard.writeText(summaryTextEl.textContent);
        const orig = copyBtn.textContent;
        copyBtn.textContent = 'Скопійовано';
        copyBtn.classList.add('copied');
        setTimeout(() => {
            copyBtn.textContent = orig;
            copyBtn.classList.remove('copied');
        }, 1500);
    } catch (e) {
        showError('Не вдалося скопіювати: ' + e.message);
    }
});
"use strict";

const state = {
    locale: navigator.language.toLowerCase().startsWith("pt") ? "pt-BR" : "en",
    messages: {},
    authorization: null,
    username: "",
    page: 0,
    size: 10,
    filters: {},
    editingRecord: null
};

const elements = {
    language: document.querySelector("#language"),
    loginPanel: document.querySelector("#login-panel"),
    loginForm: document.querySelector("#login-form"),
    dashboard: document.querySelector("#dashboard"),
    notice: document.querySelector("#notice"),
    filterForm: document.querySelector("#filter-form"),
    recordForm: document.querySelector("#record-form"),
    recordFormTitle: document.querySelector("#record-form-title"),
    cancelEdit: document.querySelector("#cancel-edit"),
    recordsBody: document.querySelector("#records-body"),
    statisticsBody: document.querySelector("#statistics-body"),
    pageSummary: document.querySelector("#page-summary"),
    previous: document.querySelector("#previous-page"),
    next: document.querySelector("#next-page"),
    logout: document.querySelector("#logout-button"),
    signedInAs: document.querySelector("#signed-in-as"),
    reportButton: document.querySelector("#report-button")
};

function text(key) {
    return state.messages[key] || key;
}

function showNotice(message, kind = "info") {
    elements.notice.textContent = message;
    elements.notice.dataset.kind = kind;
    elements.notice.hidden = false;
}

function clearNotice() {
    elements.notice.textContent = "";
    elements.notice.hidden = true;
}

async function loadMessages() {
    const response = await fetch("/api/i18n/messages", {
        headers: { "Accept-Language": state.locale }
    });
    if (!response.ok) throw new Error("Could not load translations.");
    state.messages = await response.json();
    document.documentElement.lang = state.locale;
    document.querySelectorAll("[data-i18n]").forEach((element) => {
        const message = state.messages[element.dataset.i18n];
        if (message) element.textContent = message;
    });
    renderRecordFormTitle();
}

function renderRecordFormTitle() {
    if (!elements.recordFormTitle) return;
    elements.recordFormTitle.textContent = text(
        state.editingRecord ? "web.editRecordTitle" : "web.createRecordTitle"
    );
}

async function request(path, options = {}) {
    const headers = new Headers(options.headers || {});
    headers.set("Accept-Language", state.locale);
    if (state.authorization) headers.set("Authorization", state.authorization);
    if (options.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    const response = await fetch(path, { ...options, headers });
    if (!response.ok) {
        const body = await response.json().catch(() => null);
        throw new Error(body?.message || text("web.requestFailed"));
    }
    return response;
}

function encodeBasicCredentials(username, password) {
    const bytes = new TextEncoder().encode(`${username}:${password}`);
    const binary = Array.from(bytes, (byte) => String.fromCharCode(byte)).join("");
    return `Basic ${btoa(binary)}`;
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value == null ? "" : String(value);
    row.append(cell);
}

function formatTimestamp(value) {
    if (!value) return "";
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString(state.locale);
}

function currentQuery() {
    const params = new URLSearchParams({
        page: String(state.page),
        size: String(state.size),
        sort: "id,asc"
    });
    for (const [key, value] of Object.entries(state.filters)) {
        if (value.trim()) params.set(key, value.trim());
    }
    return params;
}

async function loadRecords() {
    const response = await request(`/api/ataques/busca?${currentQuery()}`);
    const page = await response.json();
    elements.recordsBody.replaceChildren();

    if (page.content.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 9;
        cell.textContent = text("web.noRecords");
        row.append(cell);
        elements.recordsBody.append(row);
    } else {
        for (const record of page.content) {
            const row = document.createElement("tr");
            addCell(row, record.id);
            addCell(row, formatTimestamp(record.timestamp));
            addCell(row, record.sourceIpAddress);
            addCell(row, record.destinationIpAddress);
            addCell(row, record.protocol);
            addCell(row, record.attackType);
            addCell(row, record.severityLevel);
            addCell(row, record.actionTaken);
            const actions = document.createElement("td");
            for (const [action, key] of [["edit", "web.editRecord"], ["delete", "web.deleteRecord"]]) {
                const button = document.createElement("button");
                button.type = "button";
                button.className = action === "delete" ? "button button-danger button-small" : "button button-quiet button-small";
                button.dataset.recordAction = action;
                button.dataset.recordId = String(record.id);
                button.textContent = text(key);
                actions.append(button);
            }
            row.append(actions);
            elements.recordsBody.append(row);
        }
    }

    const metadata = page.page;
    state.page = metadata.number;
    const pageNumber = metadata.totalPages === 0 ? 0 : metadata.number + 1;
    elements.pageSummary.textContent = text("web.pageSummary")
        .replace("{0}", String(pageNumber))
        .replace("{1}", String(metadata.totalPages))
        .replace("{2}", String(metadata.totalElements));
    elements.previous.disabled = metadata.number <= 0;
    elements.next.disabled = metadata.number + 1 >= metadata.totalPages;
}

async function loadStatistics() {
    const response = await request("/api/ataques/estatisticas/por-tipo");
    const statistics = await response.json();
    elements.statisticsBody.replaceChildren();
    if (statistics.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 2;
        cell.textContent = text("web.noStatistics");
        row.append(cell);
        elements.statisticsBody.append(row);
        return;
    }
    for (const item of statistics) {
        const row = document.createElement("tr");
        addCell(row, item.attackType);
        addCell(row, new Intl.NumberFormat(state.locale).format(item.total));
        elements.statisticsBody.append(row);
    }
}

async function refreshDashboard() {
    clearNotice();
    await Promise.all([loadRecords(), loadStatistics()]);
}

function readFilters() {
    const form = new FormData(elements.filterForm);
    return Object.fromEntries([
        "attackType", "protocol", "severityLevel", "fromTimestamp", "toTimestamp"
    ].map((key) => [key, String(form.get(key) || "")]));
}

function clearRecordForm() {
    state.editingRecord = null;
    elements.recordForm.reset();
    elements.cancelEdit.hidden = true;
    renderRecordFormTitle();
}

function recordPayload() {
    const form = new FormData(elements.recordForm);
    const payload = Object.fromEntries(form.entries());
    payload.sourcePort = Number(payload.sourcePort);
    payload.destinationPort = Number(payload.destinationPort);
    payload.packetLength = Number(payload.packetLength);
    if (!state.editingRecord) return payload;
    const existingFields = { ...state.editingRecord };
    delete existingFields.id;
    return { ...existingFields, ...payload };
}

async function handleRecordSubmit(event) {
    event.preventDefault();
    const editing = state.editingRecord;
    const id = editing?.id;
    try {
        await request(editing ? `/api/ataques/${id}` : "/api/ataques", {
            method: editing ? "PUT" : "POST",
            body: JSON.stringify(recordPayload())
        });
        clearRecordForm();
        showNotice(text(editing ? "web.recordUpdated" : "web.recordCreated"), "success");
        await Promise.all([loadRecords(), loadStatistics()]);
    } catch (error) {
        showNotice(error.message, "error");
    }
}

async function handleRecordAction(event) {
    const button = event.target.closest("button[data-record-action]");
    if (!button) return;
    const { recordAction, recordId } = button.dataset;
    try {
        if (recordAction === "edit") {
            const response = await request(`/api/ataques/${recordId}`);
            const record = await response.json();
            state.editingRecord = record;
            for (const [key, value] of Object.entries(record)) {
                const field = elements.recordForm.elements.namedItem(key);
                if (field && value != null) {
                    field.value = key === "timestamp" ? String(value).slice(0, 16) : String(value);
                }
            }
            elements.cancelEdit.hidden = false;
            renderRecordFormTitle();
            elements.recordForm.scrollIntoView({ behavior: "smooth", block: "center" });
            return;
        }

        if (recordAction === "delete") {
            const confirmation = text("web.confirmDelete").replace("{0}", recordId);
            if (!window.confirm(confirmation)) return;
            await request(`/api/ataques/${recordId}`, { method: "DELETE" });
            if (state.editingRecord?.id === Number(recordId)) clearRecordForm();
            showNotice(text("web.recordDeleted"), "success");
            await Promise.all([loadRecords(), loadStatistics()]);
        }
    } catch (error) {
        showNotice(error.message, "error");
    }
}

async function handleLogin(event) {
    event.preventDefault();
    const form = new FormData(elements.loginForm);
    const username = String(form.get("username") || "").trim();
    const password = String(form.get("password") || "");
    if (!username || !password) {
        showNotice(text("web.loginRequired"), "error");
        return;
    }

    state.authorization = encodeBasicCredentials(username, password);
    state.username = username;
    try {
        await refreshDashboard();
        elements.signedInAs.textContent = `${text("web.welcome")} ${username}`;
        elements.loginPanel.hidden = true;
        elements.dashboard.hidden = false;
        showNotice(text("web.loginSuccess"), "success");
    } catch (error) {
        state.authorization = null;
        state.username = "";
        showNotice(error.message, "error");
    }
}

function handleLogout() {
    state.authorization = null;
    state.username = "";
    elements.dashboard.hidden = true;
    elements.loginPanel.hidden = false;
    elements.loginForm.elements.password.value = "";
    clearRecordForm();
    clearNotice();
}

async function handleReport() {
    elements.reportButton.disabled = true;
    showNotice(text("web.reportStarting"));
    try {
        const created = await request("/api/relatorios/ataques", { method: "POST" });
        let job = await created.json();
        const deadline = Date.now() + 120_000;
        while (job.status === "PROCESSANDO" && Date.now() < deadline) {
            showNotice(job.mensagem || text("web.reportProcessing"));
            await new Promise((resolve) => setTimeout(resolve, 700));
            const statusResponse = await request(`/api/relatorios/${job.id}`);
            job = await statusResponse.json();
        }
        if (job.status === "PROCESSANDO") throw new Error(text("web.reportTimeout"));
        if (job.status !== "CONCLUIDO") throw new Error(job.mensagem || text("web.reportFailed"));

        const downloadResponse = await request(job.downloadUrl);
        const blob = await downloadResponse.blob();
        const objectUrl = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = objectUrl;
        link.download = `ataques-${job.id}.csv`;
        document.body.append(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(objectUrl);
        showNotice(text("web.reportReady"), "success");
    } catch (error) {
        showNotice(error.message || text("web.reportFailed"), "error");
    } finally {
        elements.reportButton.disabled = false;
    }
}

elements.loginForm.addEventListener("submit", handleLogin);
elements.logout.addEventListener("click", handleLogout);
elements.recordForm.addEventListener("submit", handleRecordSubmit);
elements.cancelEdit.addEventListener("click", clearRecordForm);
elements.recordsBody.addEventListener("click", handleRecordAction);
elements.filterForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    state.filters = readFilters();
    state.page = 0;
    try { await loadRecords(); } catch (error) { showNotice(error.message, "error"); }
});
document.querySelector("#clear-filters").addEventListener("click", async () => {
    elements.filterForm.reset();
    state.filters = {};
    state.page = 0;
    try { await loadRecords(); } catch (error) { showNotice(error.message, "error"); }
});
elements.previous.addEventListener("click", async () => {
    state.page = Math.max(0, state.page - 1);
    try { await loadRecords(); } catch (error) { showNotice(error.message, "error"); }
});
elements.next.addEventListener("click", async () => {
    state.page += 1;
    try { await loadRecords(); } catch (error) { showNotice(error.message, "error"); }
});
elements.reportButton.addEventListener("click", handleReport);
elements.language.value = state.locale;
elements.language.addEventListener("change", async () => {
    state.locale = elements.language.value;
    try {
        await loadMessages();
        if (state.authorization) await refreshDashboard();
    } catch (error) {
        showNotice(error.message, "error");
    }
});

loadMessages().catch((error) => showNotice(error.message, "error"));

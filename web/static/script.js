"use strict";

const form = document.getElementById("form");
const xInput = document.getElementById("x");
const yInput = document.getElementById("y");
const yButtons = document.querySelectorAll(".y-button");
const rBoxes = document.querySelectorAll('input[name="r"]');
const canvas = document.getElementById("plot");
const ctx = canvas.getContext("2d");

const LIMIT = 6;                              // оси от -6 до 6
const SCALE = canvas.width / (2 * LIMIT);     // пикселей в единице
const CENTER = canvas.width / 2;

// ---------- Форма ----------

function getR() {
    const checked = document.querySelector('input[name="r"]:checked');
    return checked ? Number(checked.value) : null;
}

function showError(id, text) {
    document.getElementById(id).textContent = text;
    return text === "";
}

function validateX() {
    const text = xInput.value.trim();
    if (text === "") return showError("x-error", "Введите X");
    if (!/^[+-]?\d{1,2}([.,]\d{1,10})?$/.test(text)) {
        return showError("x-error", "X должен быть числом (не более 10 знаков после запятой)");
    }
    const x = Number(text.replace(",", "."));
    return showError("x-error", x < -3 || x > 5 ? "X должен быть от -3 до 5" : "");
}

function validateY() {
    return showError("y-error", yInput.value === "" ? "Выберите Y" : "");
}

function validateR() {
    return showError("r-error", getR() === null ? "Выберите R" : "");
}

yButtons.forEach(button => button.addEventListener("click", () => {
    yInput.value = button.dataset.y;
    yButtons.forEach(other => other.classList.toggle("selected", other === button));
    validateY();
}));

// Радиус у области один: новый флажок снимает старый
rBoxes.forEach(box => box.addEventListener("change", () => {
    rBoxes.forEach(other => { if (other !== box) other.checked = false; });
    showError("r-error", "");
    showError("plot-message", "");
    draw();
}));

xInput.addEventListener("input", validateX);

form.addEventListener("submit", event => {
    const results = [validateX(), validateY(), validateR()];   // показать все ошибки сразу
    if (results.includes(false)) event.preventDefault();
});

// ---------- Клик по графику ----------

canvas.addEventListener("click", async event => {
    const r = getR();
    if (r === null) {
        showError("plot-message", "Невозможно определить координаты: выберите R");
        return;
    }
    // canvas может быть сжат через CSS, поэтому берём реальный размер
    const box = canvas.getBoundingClientRect();
    const x = ((event.clientX - box.left) / box.width * 2 - 1) * LIMIT;
    const y = (1 - (event.clientY - box.top) / box.height * 2) * LIMIT;

    const params = new URLSearchParams({x: x.toFixed(3), y: y.toFixed(3), r: r, click: 1});
    try {
        const response = await fetch(form.action + "?" + params);
        if (!response.ok) throw new Error("HTTP " + response.status);
        location.href = form.action;          // новая точка придёт из bean
    } catch (error) {
        showError("plot-message", "Не удалось проверить точку: " + error.message);
    }
});

// ---------- Рисование ----------

const px = x => CENTER + x * SCALE;
const py = y => CENTER - y * SCALE;

function line(x1, y1, x2, y2) {
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.stroke();
}

function drawArea(r) {
    ctx.fillStyle = "#5096f8";
    ctx.beginPath();
    ctx.moveTo(px(-r / 2), py(0));
    ctx.lineTo(px(-r / 2), py(r));                                  // прямоугольник
    ctx.lineTo(px(0), py(r));
    ctx.arc(px(0), py(0), r * SCALE, -Math.PI / 2, 0);              // четверть круга
    ctx.lineTo(px(r / 2), py(0));
    ctx.lineTo(px(0), py(-r));                                      // треугольник
    ctx.lineTo(px(0), py(0));
    ctx.closePath();
    ctx.fill();
}

function drawAxes(r) {
    const size = canvas.width;
    ctx.strokeStyle = "rgba(0, 0, 0, 0.1)";
    ctx.lineWidth = 1;
    for (let i = -LIMIT + 1; i < LIMIT; i++) {
        line(px(i), 0, px(i), size);
        line(0, py(i), size, py(i));
    }
    ctx.strokeStyle = "#111";
    ctx.fillStyle = "#111";
    ctx.lineWidth = 1.5;
    line(0, CENTER, size, CENTER);
    line(CENTER, size, CENTER, 0);
    line(size - 9, CENTER - 5, size, CENTER);
    line(size - 9, CENTER + 5, size, CENTER);
    line(CENTER - 5, 9, CENTER, 0);
    line(CENTER + 5, 9, CENTER, 0);

    ctx.font = "14px sans-serif";
    ctx.fillText("x", size - 14, CENTER - 10);
    ctx.fillText("y", CENTER + 10, 14);

    const marks = [["-R", -r], ["R", r]];
    if (r > 1) marks.push(["-R/2", -r / 2], ["R/2", r / 2]);        // при R = 1 подписи не помещаются
    for (const [text, value] of marks) {
        line(px(value), CENTER - 4, px(value), CENTER + 4);
        line(CENTER - 4, py(value), CENTER + 4, py(value));
        ctx.textAlign = "center";
        ctx.fillText(text, px(value), CENTER - 8);
        ctx.textAlign = "left";
        ctx.fillText(text, CENTER + 8, py(value) + 5);
    }
}

/** Точки берём из таблицы, которую сервер построил по bean. Показываем точки для выбранного R. */
function drawPoints(r) {
    document.querySelectorAll("#results tr[data-x]").forEach(row => {
        if (Number(row.dataset.r) !== r) return;
        ctx.fillStyle = row.dataset.hit === "true" ? "#0a7a2f" : "#c81e1e";
        ctx.strokeStyle = "#fff";
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.arc(px(Number(row.dataset.x)), py(Number(row.dataset.y)), 5, 0, 2 * Math.PI);
        ctx.fill();
        ctx.stroke();
    });
}

function draw() {
    const r = getR();
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    drawArea(r || 4);          // R не выбран: общий вид области
    drawAxes(r || 4);
    if (r !== null) drawPoints(r);
}

draw();

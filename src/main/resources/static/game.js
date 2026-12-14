
const ROWS = 6, COLS = 5;
const KEYS = ["QWERTZUIOPÜẞ", "ASDFGHJKLÖÄ", "ENTER|YXCVBNM|⌫"];
const RANK = { ABSENT: 1, PRESENT: 2, CORRECT: 3 };

const board = document.getElementById("board");
const keyboard = document.getElementById("keyboard");
const message = document.getElementById("message");
const daySelect = document.getElementById("day");

let date = todayIso();
let row = 0;
let current = "";
let finished = false;
let submitting = false;
const keyStates = {};

function todayIso() {
    const d = new Date();
    const p = n => String(n).padStart(2, "0");
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

function buildBoard() {
    board.innerHTML = "";
    for (let r = 0; r < ROWS; r++) {
        const rowEl = document.createElement("div");
        rowEl.className = "row";

        for (let c = 0; c < COLS; c++) {
            const t = document.createElement("div");
            t.className = "tile";
            rowEl.appendChild(t);
        }

        board.appendChild(rowEl);
    }
}

function buildKeyboard() {
    keyboard.innerHTML = "";

    KEYS.forEach(line => {
        const rowEl = document.createElement("div");
        rowEl.className = "krow";

        const keys = line.includes("|") ? line.split("|") : [...line];

        keys.flatMap(k => (k === "ENTER" || k === "⌫" ? [k] : [...k])).forEach(k => {
            const b = document.createElement("button");
            b.type = "button";
            b.className = "key" + (k.length > 1 || k === "⌫" ? " wide" : "");
            b.textContent = k === "ENTER" ? "Enter" : k;
            b.dataset.key = k;
            b.addEventListener("click", () => handleKey(k));
            rowEl.appendChild(b);
        });

        keyboard.appendChild(rowEl);
    });
}

function render() {
    const tiles = board.children[row]?.children;
    if (!tiles) return;

    for (let c = 0; c < COLS; c++) {
        tiles[c].textContent = current[c] || "";
        tiles[c].classList.toggle("filled", !!current[c]);
    }
}

function handleKey(k) {
    if (finished || submitting) return;

    if (k === "ENTER") return submit();

    if (k === "⌫" || k === "BACKSPACE") {
        current = current.slice(0, -1);
        return render();
    }

    if (/^[A-ZÄÖÜẞ]$/.test(k) && current.length < COLS) {
        current += k;
        render();
    }
}

document.addEventListener("keydown", e => {
    if (e.ctrlKey || e.metaKey || e.altKey) return;

    const k = (e.key === "ß") ? "ẞ": e.key.toUpperCase();

    if (k === "ENTER" || k === "BACKSPACE" || /^[A-ZÄÖÜẞ]$/.test(k)) {
        e.preventDefault();
        handleKey(k);
    }
});

async function submit() {
    if (finished || submitting) return;

    message.textContent = "";

    if (current.length < COLS) {
        message.textContent = "Zu wenige Buchstaben";
        return;
    }

    submitting = true;

    try {
        const res = await fetch(`/api/games/${date}/guess`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ word: current })
        });

        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            message.textContent = err.message || "Das Wort wird nicht akzeptiert";
            return;
        }

        const data = await res.json();

        colorRow(data.letters);

        const solved = data.letters.every(state => state === "CORRECT");

        if (solved || data.solved) {
            message.textContent = `Geschafft in ${row + 1} Versuchen 🎉`;
            finished = true;
            return;
        }

        row++;
        current = "";

        if (row === ROWS) {
            message.textContent = "Leider verloren";
            finished = true;
        }

    } catch (e) {
        message.textContent = "Server nicht erreichbar";
    } finally {
        submitting = false;
        render();
    }
}

function colorRow(states) {
    const tiles = board.children[row].children;

    states.forEach((s, i) => {
        tiles[i].classList.add(s);

        const letter = current[i];

        if (!keyStates[letter] || RANK[s] > RANK[keyStates[letter]]) {
            keyStates[letter] = s;
        }
    });

    document.querySelectorAll("#keyboard .key").forEach(button => {
        const letter = button.dataset.key;
        const state = keyStates[letter];

        button.classList.remove("CORRECT", "PRESENT", "ABSENT");

        if (state) {
            button.classList.add(state);
        }
    });
}

async function loadArchive() {
    daySelect.innerHTML = "";

    let dates = [];

    try {
        const res = await fetch("/api/archive");

        if (res.ok) dates = await res.json();
    } catch (e) { }

    if (!dates.includes(todayIso())) dates.unshift(todayIso());

    dates.forEach(d => {
        const o = document.createElement("option");
        o.value = d;
        o.textContent = d === todayIso() ? "Heute" : d.split("-").reverse().join(".");
        daySelect.appendChild(o);
    });

    daySelect.value = date;
}

const button = document.getElementById("theme-toggle");
const savedTheme = localStorage.getItem("theme");

if (savedTheme === "dark") {
    document.body.classList.add("dark-mode");
    button.textContent = "Light Mode";
}

button.addEventListener("click", () => {
    const isDark = document.body.classList.toggle("dark-mode");
    localStorage.setItem("theme", isDark ? "dark" : "light");
    button.textContent = isDark ? "Light Mode" : "Dark Mode";
});

daySelect.addEventListener("change", () => {
    date = daySelect.value;
    row = 0;
    current = "";
    finished = false;
    submitting = false;

    Object.keys(keyStates).forEach(k => delete keyStates[k]);

    message.textContent = "";

    buildBoard();
    buildKeyboard();
    render();
});

buildBoard();
buildKeyboard();
render();
loadArchive();

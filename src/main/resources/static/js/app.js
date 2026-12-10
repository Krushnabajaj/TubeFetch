// TubeFetch front end: no framework, a few small behaviours.
const reducedMotion = matchMedia("(prefers-reduced-motion: reduce)").matches;
const RECENT_KEY = "tubefetch:recent";

// Same rules as VideoIdParser.java, for instant feedback while typing.
function videoId(text) {
	const t = (text || "").trim();
	if (/^[A-Za-z0-9_-]{11}$/.test(t)) return t;
	let url;
	try {
		url = new URL(/^[a-z][a-z0-9+.-]*:\/\//i.test(t) ? t : `https://${t}`);
	} catch {
		return null;
	}
	const host = url.hostname.toLowerCase().replace(/^(www|m|music)\./, "");
	const parts = url.pathname.replace(/^\//, "").split("/");
	let id = null;
	if (host === "youtu.be") id = parts[0];
	else if (host === "youtube.com" || host === "youtube-nocookie.com") {
		if (parts[0] === "watch") id = url.searchParams.get("v");
		else if (["shorts", "embed", "live", "v", "e"].includes(parts[0])) id = parts[1];
	}
	return id && /^[A-Za-z0-9_-]{11}$/.test(id) ? id : null;
}

async function copy(text, button, doneLabel) {
	try {
		await navigator.clipboard.writeText(text);
	} catch {
		return; // Clipboard blocked (for example over plain http): change nothing.
	}
	const label = button.textContent;
	button.classList.add("copied");
	if (button.classList.contains("btn")) button.textContent = doneLabel || "Copied";
	setTimeout(() => {
		button.classList.remove("copied");
		button.textContent = label;
	}, 1400);
}

// Clicks: copy buttons, the description toggle, the in-page player, copying the report link.
document.addEventListener("click", (event) => {
	const copyBtn = event.target.closest("[data-copy]");
	if (copyBtn) return copy(copyBtn.dataset.copy, copyBtn);

	const urlBtn = event.target.closest("[data-copy-url]");
	if (urlBtn) return copy(location.href, urlBtn, "Link copied");

	const expand = event.target.closest("[data-expand]");
	if (expand) {
		const box = document.querySelector("[data-clamp]");
		const open = box.classList.toggle("open");
		expand.textContent = open ? "Show less" : "Show full description";
		return;
	}

	const play = event.target.closest("[data-play]");
	if (play) {
		const player = play.closest("[data-player]");
		const frame = document.createElement("iframe");
		frame.src = player.dataset.embed;
		frame.title = "YouTube video player";
		frame.allow = "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture";
		frame.allowFullscreen = true;
		player.replaceChildren(frame);
	}
});

// Home: live check of the pasted link, and a Paste button where the browser allows reading the clipboard.
const input = document.querySelector("[data-link-input]");
const hint = document.querySelector("[data-link-hint]");
if (input && hint) {
	const original = hint.textContent;
	input.addEventListener("input", () => {
		const value = input.value.trim();
		const id = videoId(value);
		hint.classList.toggle("ok", !!id);
		hint.classList.toggle("bad", !id && value.length > 6);
		hint.textContent = !value ? original : id ? `Found video ${id}. Press Enter to inspect it.` : "That doesn't look like a YouTube video link yet.";
	});
	const paste = document.querySelector("[data-paste]");
	if (paste && navigator.clipboard?.readText) {
		paste.hidden = false;
		paste.addEventListener("click", async () => {
			try {
				input.value = (await navigator.clipboard.readText()).trim();
				input.dispatchEvent(new Event("input"));
				input.focus();
			} catch {
				input.focus();
			}
		});
	}
}

// Home: the country picker reloads the trending list.
document.querySelectorAll("[data-autosubmit] select").forEach((select) =>
	select.addEventListener("change", () => select.form.requestSubmit()),
);

// Home: the 3D report leans toward the pointer.
const stage = document.querySelector("[data-tilt]");
if (stage && !reducedMotion && matchMedia("(pointer: fine)").matches) {
	const inner = stage.querySelector(".stage-inner");
	let frame = 0;
	window.addEventListener("pointermove", (e) => {
		cancelAnimationFrame(frame);
		frame = requestAnimationFrame(() => {
			const x = e.clientX / innerWidth - 0.5;
			const y = e.clientY / innerHeight - 0.5;
			inner.style.setProperty("--ry", `${-20 + x * 16}deg`);
			inner.style.setProperty("--rx", `${12 - y * 12}deg`);
		});
	});
}

// Recent lookups: kept only in this browser's local storage.
function readRecent() {
	try {
		return JSON.parse(localStorage.getItem(RECENT_KEY)) || [];
	} catch {
		return [];
	}
}

const report = document.querySelector("[data-video-id]");
if (report) {
	const { videoId: id, videoTitle: title, videoThumb: thumb, videoChannel: channel } = report.dataset;
	const list = [{ id, title, thumb, channel }, ...readRecent().filter((v) => v.id !== id)].slice(0, 8);
	try {
		localStorage.setItem(RECENT_KEY, JSON.stringify(list));
	} catch {
		// Storage full or blocked: recent lookups are a nicety.
	}
}

const recent = document.querySelector("[data-recent]");
if (recent) {
	const items = readRecent();
	if (items.length) {
		const ul = recent.querySelector("[data-recent-list]");
		for (const v of items) {
			const li = document.createElement("li");
			const a = document.createElement("a");
			a.href = `/video?link=${encodeURIComponent(v.id)}`;
			const img = document.createElement("img");
			img.src = v.thumb || "";
			img.alt = "";
			img.loading = "lazy";
			const text = document.createElement("div");
			const b = document.createElement("b");
			b.textContent = v.title;
			const span = document.createElement("span");
			span.textContent = v.channel || "";
			text.append(b, span);
			a.append(img, text);
			li.append(a);
			ul.append(li);
		}
		recent.hidden = false;
		recent.querySelector("[data-recent-clear]").addEventListener("click", () => {
			localStorage.removeItem(RECENT_KEY);
			recent.hidden = true;
		});
	}
}

// Copy buttons (data-copy="text") and the "Show full description" toggle.
document.addEventListener("click", async (event) => {
	const copy = event.target.closest("[data-copy]");
	if (copy) {
		try {
			await navigator.clipboard.writeText(copy.dataset.copy);
			const label = copy.textContent;
			copy.classList.add("copied");
			if (copy.classList.contains("btn")) copy.textContent = "Copied";
			setTimeout(() => {
				copy.classList.remove("copied");
				copy.textContent = label;
			}, 1400);
		} catch {
			// Clipboard blocked (for example over plain http): select nothing, change nothing.
		}
		return;
	}

	const expand = event.target.closest("[data-expand]");
	if (expand) {
		const box = document.querySelector("[data-clamp]");
		const open = box.classList.toggle("open");
		expand.textContent = open ? "Show less" : "Show full description";
	}
});

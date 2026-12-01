// Contrôleur client du stepper interactif pour les 6 étapes du pipeline
document.addEventListener("DOMContentLoaded", () => {
    const steps = Array.from(document.querySelectorAll(".pipeline-step"));
    const indicator = document.getElementById("step-indicator");
    const replayBtn = document.getElementById("btn-replay");
    if (steps.length === 0) return;

    let currentIndex = 0;
    let replayTimer = null;

    const stopReplay = () => {
        if (replayTimer !== null) {
            clearInterval(replayTimer);
            replayTimer = null;
            if (replayBtn) replayBtn.textContent = "▶ Rejouer";
        }
    };

    const renderStep = () => {
        steps.forEach((el, idx) => el.classList.toggle("active", idx === currentIndex));
        if (indicator) {
            indicator.textContent = `Étape ${currentIndex + 1} / ${steps.length}`;
        }
    };

    steps.forEach((el, idx) => {
        el.addEventListener("click", () => {
            stopReplay();
            currentIndex = idx;
            renderStep();
        });
    });

    document.getElementById("btn-prev")?.addEventListener("click", () => {
        stopReplay();
        currentIndex = Math.max(0, currentIndex - 1);
        renderStep();
    });

    document.getElementById("btn-next")?.addEventListener("click", () => {
        stopReplay();
        currentIndex = Math.min(steps.length - 1, currentIndex + 1);
        renderStep();
    });

    replayBtn?.addEventListener("click", () => {
        if (replayTimer !== null) {
            stopReplay();
            return;
        }
        currentIndex = 0;
        renderStep();
        replayBtn.textContent = "⏸ Pause";
        replayTimer = setInterval(() => {
            if (currentIndex < steps.length - 1) {
                currentIndex += 1;
                renderStep();
            } else {
                stopReplay();
            }
        }, 700);
    });

    renderStep();
});

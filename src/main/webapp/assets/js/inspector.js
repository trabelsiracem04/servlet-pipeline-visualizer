// Contrôleur client du stepper interactif pour l'inspecteur en 6 étapes
document.addEventListener("DOMContentLoaded", () => {
    const steps = Array.from(document.querySelectorAll(".pipeline-step"));
    const indicator = document.getElementById("step-indicator");
    if (steps.length === 0) return;

    let currentIndex = 0;

    const renderStep = () => {
        steps.forEach((el, idx) => el.classList.toggle("active", idx === currentIndex));
        if (indicator) {
            indicator.textContent = `Étape ${currentIndex + 1} / ${steps.length}`;
        }
    };

    steps.forEach((el, idx) => {
        el.addEventListener("click", () => {
            currentIndex = idx;
            renderStep();
        });
    });

    document.getElementById("btn-prev")?.addEventListener("click", () => {
        currentIndex = Math.max(0, currentIndex - 1);
        renderStep();
    });

    document.getElementById("btn-next")?.addEventListener("click", () => {
        currentIndex = Math.min(steps.length - 1, currentIndex + 1);
        renderStep();
    });

    document.getElementById("btn-replay")?.addEventListener("click", () => {
        currentIndex = 0;
        renderStep();
    });

    renderStep();
});

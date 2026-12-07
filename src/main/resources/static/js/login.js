document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".pausa-auth-form");
    if (!form) return;

    try {
        if (new URL(form.action, window.location.origin).pathname !== "/login") return;
    } catch {
        if (!form.action.includes("/login")) return;
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const pulsante = form.querySelector('button[type="submit"]');
        const messaggio = form.querySelector(".pausa-auth-alert") || document.createElement("div");

        messaggio.className = "pausa-auth-alert";
        messaggio.setAttribute("role", "alert");
        if (!messaggio.isConnected) {
            form.prepend(messaggio);
        }

        messaggio.textContent = "";
        if (pulsante) pulsante.disabled = true;

        try {
            const risposta = await fetch(form.action, {
                method: "POST",
                body: new FormData(form),
                headers: window.pausaAjaxHeaders ? window.pausaAjaxHeaders() : { "X-Requested-With": "XMLHttpRequest" },
                credentials: "same-origin"
            });

            const risultato = await risposta.json();

            if (risposta.ok && risultato.success) {
                window.location.assign(risultato.redirect || "/home");
                return;
            }

            messaggio.textContent = risultato.message || "Impossibile effettuare l'accesso.";
        } catch {
            messaggio.textContent = "Errore di comunicazione. Riprova.";
        } finally {
            if (pulsante) pulsante.disabled = false;
        }
    });
});

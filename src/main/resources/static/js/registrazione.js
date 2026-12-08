document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".pausa-auth-form");
    if (!form || !form.action.includes("/registrazione")) return;

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const pulsante = form.querySelector('button[type="submit"]');
        if (pulsante) pulsante.disabled = true;

        form.querySelectorAll(".pausa-auth-error").forEach(elemento => {
            elemento.textContent = "";
        });

        let messaggio = form.querySelector(".pausa-auth-alert");
        if (!messaggio) {
            messaggio = document.createElement("div");
            messaggio.className = "pausa-auth-alert";
            messaggio.setAttribute("role", "alert");
            form.prepend(messaggio);
        }
        messaggio.textContent = "";
        messaggio.hidden = true;

        try {
            const risposta = await fetch(form.action, {
                method: "POST",
                body: new FormData(form),
                headers: window.pausaAjaxHeaders ? window.pausaAjaxHeaders() : { "X-Requested-With": "XMLHttpRequest" },
                credentials: "same-origin"
            });

            const risultato = await risposta.json();

            if (risposta.ok && risultato.success) {
                form.innerHTML = `
                    <div class="pausa-auth-success">
                        <p>${risultato.message}</p>
                        <a href="/login">Vai al login</a>
                    </div>
                `;
                return;
            }

            const dettagli = [];
            if (risultato.errors) {
                Object.entries(risultato.errors).forEach(([campo, errore]) => {
                    const elemento = form.querySelector(`#${campo}`);
                    const erroreCampo = elemento?.closest(".pausa-auth-field")?.querySelector(".pausa-auth-error");
                    if (erroreCampo) {
                        erroreCampo.textContent = errore;
                    }
                    if (errore) {
                        dettagli.push(errore);
                    }
                });
            }

            const testoAlert = dettagli.length > 0
                ? dettagli.join(" — ")
                : (risultato.message || "Controlla i dati inseriti.");
            messaggio.textContent = testoAlert;
            messaggio.hidden = false;
        } catch {
            messaggio.textContent = "Errore di comunicazione. Riprova.";
            messaggio.hidden = false;
        } finally {
            if (pulsante) pulsante.disabled = false;
        }
    });
});

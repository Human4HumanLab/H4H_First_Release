document.addEventListener("DOMContentLoaded", () => {
    const moduli = document.querySelectorAll('[data-cy="form-segui"], [data-cy="form-unfollow"]');

    moduli.forEach(form => {
        form.addEventListener("submit", async event => {
            event.preventDefault();

            const pulsante = form.querySelector('button[type="submit"]');
            if (!pulsante) return;

            pulsante.disabled = true;

            try {
                const risposta = await fetch(form.action, {
                    method: "POST",
                    body: new FormData(form),
                    headers: window.pausaAjaxHeaders ? window.pausaAjaxHeaders() : { "X-Requested-With": "XMLHttpRequest" },
                    credentials: "same-origin"
                });

                const dati = await risposta.json();
                if (!risposta.ok || !dati.success) {
                    throw new Error(dati.message || "Operazione non riuscita.");
                }

                const id = form.action.match(/\/profilo\/(\d+)/)?.[1];
                if (!id) throw new Error("Profilo non riconosciuto.");

                form.action = dati.following
                    ? `/profilo/${id}/smetti-di-seguire`
                    : `/profilo/${id}/segui`;
                form.dataset.cy = dati.following ? "form-unfollow" : "form-segui";
                pulsante.textContent = dati.following ? "Segui già" : "Segui";

                mostraMessaggio(dati.message, false);
            } catch (errore) {
                mostraMessaggio(errore.message || "Operazione non riuscita.", true);
            } finally {
                pulsante.disabled = false;
            }
        });
    });

    function mostraMessaggio(testo, errore) {
        let avviso = document.querySelector('[data-cy="esito-profilo"]');
        if (!avviso) {
            avviso = document.createElement("p");
            avviso.dataset.cy = "esito-profilo";
            document.querySelector("main")?.prepend(avviso);
        }
        avviso.textContent = testo || "";
        avviso.className = errore ? "pausa-auth-alert" : "pausa-status-banner";
        avviso.setAttribute("role", errore ? "alert" : "status");
    }
});

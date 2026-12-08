document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector('[data-cy="form-ricerca"]');
    const campo = document.querySelector('[data-cy="campo-ricerca"]');
    if (!form || !campo) return;

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const testo = campo.value.trim();
        const parametri = new URLSearchParams({ q: testo });
        nascondiErrore();

        try {
            const risposta = await fetch(`${form.action}?${parametri.toString()}`, {
                headers: window.pausaAjaxHeaders ? window.pausaAjaxHeaders() : { "X-Requested-With": "XMLHttpRequest" },
                credentials: "same-origin"
            });

            const dati = await risposta.json();
            if (!risposta.ok || !dati.success) {
                throw new Error(dati.message || "Ricerca non riuscita.");
            }

            let lista = document.querySelector('[data-cy="lista-risultati"]');
            if (!lista) {
                lista = document.createElement("ul");
                lista.dataset.cy = "lista-risultati";
                form.insertAdjacentElement("afterend", lista);
            }

            lista.replaceChildren();
            (dati.risultati || []).forEach(utente => {
                const elemento = document.createElement("li");
                const link = document.createElement("a");
                link.href = utente.url || `/profilo/${utente.id}`;
                link.textContent = utente.nickname;
                link.dataset.cy = "risultato-ricerca";
                elemento.appendChild(link);
                lista.appendChild(elemento);
            });

            let avviso = document.querySelector('[data-cy="nessun-risultato"]');
            if (!avviso) {
                avviso = document.createElement("p");
                avviso.dataset.cy = "nessun-risultato";
                avviso.setAttribute("role", "status");
                lista.insertAdjacentElement("afterend", avviso);
            }

            const nessunRisultato = (dati.risultati || []).length === 0 && testo !== "";
            avviso.textContent = nessunRisultato ? "Non esiste alcun account con questo nome utente." : "";
            avviso.hidden = !nessunRisultato;
            lista.hidden = (dati.risultati || []).length === 0;
        } catch (errore) {
            mostraErrore(errore.message || "Ricerca non riuscita.");
        }
    });

    function mostraErrore(testo) {
        let avviso = document.querySelector('[data-cy="errore-ricerca"]');
        if (!avviso) {
            avviso = document.createElement("p");
            avviso.dataset.cy = "errore-ricerca";
            avviso.setAttribute("role", "alert");
            form.insertAdjacentElement("afterend", avviso);
        }
        avviso.hidden = false;
        avviso.textContent = testo;
    }

    function nascondiErrore() {
        const avviso = document.querySelector('[data-cy="errore-ricerca"]');
        if (avviso) {
            avviso.textContent = "";
            avviso.hidden = true;
        }
    }
});

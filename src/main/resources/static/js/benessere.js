document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector('[data-cy="form-impostazioni"]');
    const campoMinuti = document.querySelector('[data-cy="campo-minuti"]');
    const limiteAttuale = document.querySelector('[data-cy="limite-attuale"]');
    const statoLimite = document.querySelector('[data-cy="stato-limite"]');
    const banner = document.querySelector('[data-cy="avviso-limite"]');
    const messaggio = document.querySelector('[data-cy="messaggio-esito"]');

    function aggiornaInterfaccia(limite, testo, isErrore = false) {
        const haLimite = limite !== null && limite !== undefined && limite !== "";

        if (limiteAttuale) {
            limiteAttuale.textContent = haLimite ? `${limite} minuti al giorno` : "Nessun limite impostato";
        }
        if (statoLimite) {
            statoLimite.textContent = haLimite ? "Attivo" : "Non impostato";
        }
        if (campoMinuti && haLimite) {
            campoMinuti.value = limite;
        }
        if (messaggio) {
            messaggio.textContent = testo || "";
            messaggio.hidden = !testo;
            if (testo) {
                messaggio.className = isErrore ? "pausa-auth-alert" : "pausa-status-banner";
            }
        }
    }

    async function inviaAzione(azione, minuti = null) {
        if (!form) return null;
        const dati = new FormData(form);
        dati.set("azione", azione);
        if (minuti !== null && minuti !== undefined) {
            dati.set("minuti", minuti);
        }

        const risposta = await fetch(form.action, {
            method: "POST",
            body: dati,
            headers: window.pausaAjaxHeaders ? window.pausaAjaxHeaders() : { "X-Requested-With": "XMLHttpRequest" },
            credentials: "same-origin"
        });

        const risultato = await risposta.json();
        if (!risposta.ok || !risultato.success) {
            throw new Error(risultato.message || "Operazione non riuscita.");
        }

        aggiornaInterfaccia(risultato.limite, risultato.message, false);
        return risultato;
    }

    if (form) {
        form.addEventListener("submit", async (event) => {
            const pulsante = event.submitter || form.querySelector('button[type="submit"][value="IMPOSTA"]');
            if (!pulsante || pulsante.value !== "IMPOSTA") {
                return;
            }

            event.preventDefault();
            pulsante.disabled = true;

            try {
                await inviaAzione("IMPOSTA", campoMinuti ? campoMinuti.value : null);
            } catch (errore) {
                aggiornaInterfaccia(campoMinuti ? campoMinuti.value : null, errore.message, true);
            } finally {
                pulsante.disabled = false;
            }
        });
    }

    const linkRimozione = document.querySelector('[data-cy="bottone-rimuovi-limite"]');
    if (linkRimozione && form) {
        linkRimozione.addEventListener("click", async (event) => {
            event.preventDefault();
            if (!window.confirm("Vuoi davvero rimuovere il limite giornaliero?")) {
                return;
            }

            linkRimozione.style.pointerEvents = "none";
            try {
                await inviaAzione("RIMUOVI");
                linkRimozione.remove();
                document.querySelector('[data-cy="conferma-rimozione"]')?.remove();
            } catch (errore) {
                aggiornaInterfaccia(campoMinuti ? campoMinuti.value : null, errore.message, true);
            } finally {
                linkRimozione.style.pointerEvents = "";
            }
        });
    }

    if (banner && !window.__pausaTimerBenessereAttivo) {
        window.__pausaTimerBenessereAttivo = true;
        const headers = window.pausaAjaxHeaders
            ? window.pausaAjaxHeaders({ "X-Requested-With": "" })
            : {};
        delete headers["X-Requested-With"];

        const timer = setInterval(async () => {
            if (document.visibilityState !== "visible") {
                return;
            }

            try {
                const risposta = await fetch("/benessere/minuto", {
                    method: "POST",
                    headers,
                    credentials: "same-origin"
                });

                if (risposta.status === 401) {
                    clearInterval(timer);
                    return;
                }

                if (!risposta.ok) return;
                const dati = await risposta.json();
                if (dati && dati.limiteRaggiunto) {
                    banner.hidden = false;
                }
            } catch {
                // Il conteggio riproverà al ciclo successivo.
            }
        }, 60000);
    }
});

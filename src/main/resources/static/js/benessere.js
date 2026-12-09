document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector('[data-cy="form-impostazioni"]');
    const campoMinuti = document.querySelector('[data-cy="campo-minuti"]');
    const limiteAttuale = document.querySelector('[data-cy="limite-attuale"]');
    const statoLimite = document.querySelector('[data-cy="stato-limite"]');
    const banner = document.querySelector('[data-cy="avviso-limite"]');
    const messaggio = document.querySelector('[data-cy="messaggio-esito"]');
    const mainPrincipale = document.querySelector('main');

    let secondiRimasti = null;
    let badgeCountdown = null;
    let fineTempoMostrata = false;

    const headers = window.pausaAjaxHeaders
        ? window.pausaAjaxHeaders({ "X-Requested-With": "" })
        : {};
    delete headers["X-Requested-With"];

    function assicuraPopupFineTempo() {
        let popup = document.querySelector('[data-cy="popup-fine-tempo"]');
        if (popup) return popup;
        popup = document.createElement("div");
        popup.className = "pausa-modal-backdrop";
        popup.setAttribute("role", "dialog");
        popup.setAttribute("aria-modal", "true");
        popup.setAttribute("aria-labelledby", "titolo-fine-tempo");
        popup.dataset.cy = "popup-fine-tempo";
        popup.hidden = true;
        popup.innerHTML = `
            <div class="pausa-modal-card">
                <h2 id="titolo-fine-tempo" class="pausa-modal-title">Hai dedicato il tempo giusto per oggi: ora goditi il resto della giornata, ci rivediamo domani!</h2>
                <div class="pausa-modal-actions">
                    <a href="/home" class="pausa-btn-secondary" data-cy="vai-home-fine-tempo">Torna alla Home — se proprio devi</a>
                </div>
            </div>
        `;
        popup.addEventListener("click", (event) => {
            event.stopPropagation();
        });
        document.body.appendChild(popup);
        return popup;
    }

    const popupFineTempo = assicuraPopupFineTempo();

    function assicuraBadgeCountdown() {
        if (badgeCountdown) return badgeCountdown;
        const header = document.querySelector(".pausa-header");
        if (!header) return null;
        badgeCountdown = document.createElement("span");
        badgeCountdown.className = "pausa-countdown-pill";
        badgeCountdown.dataset.cy = "countdown-benessere";
        badgeCountdown.hidden = true;
        header.appendChild(badgeCountdown);
        return badgeCountdown;
    }

    function formattaTempo(sec) {
        const totale = Math.max(0, sec);
        const min = Math.floor(totale / 60);
        const rem = totale % 60;
        return `${String(min).padStart(2, "0")}:${String(rem).padStart(2, "0")}`;
    }

    function aggiornaBadgeCountdown() {
        const badge = assicuraBadgeCountdown();
        if (!badge) return;
        if (secondiRimasti === null) {
            badge.hidden = true;
            return;
        }
        badge.hidden = false;
        badge.textContent = `Tempo residuo: ${formattaTempo(secondiRimasti)}`;
    }

    async function notificaMinutoScaduto() {
        try {
            await fetch("/benessere/minuto", {
                method: "POST",
                headers,
                credentials: "same-origin"
            });
        } catch {
            // Ignora errori di rete transitori.
        }
    }

    function mostraFineTempo() {
        secondiRimasti = 0;
        aggiornaBadgeCountdown();
        if (banner) {
            banner.hidden = false;
        }
        if (mainPrincipale) {
            mainPrincipale.setAttribute("aria-hidden", "true");
            mainPrincipale.inert = true;
        }
        const popup = assicuraPopupFineTempo();
        popup.hidden = false;
        if (!fineTempoMostrata) {
            fineTempoMostrata = true;
            notificaMinutoScaduto();
        }
    }

    if (popupFineTempo) {
        popupFineTempo.addEventListener("click", (event) => {
            event.stopPropagation();
        });
        document.addEventListener("keydown", (event) => {
            if (!popupFineTempo.hidden && event.key === "Escape") {
                event.preventDefault();
            }
        });
    }

    function aggiornaInterfaccia(limite, testo, isErrore = false, minutiRimanenti = null) {
        const haLimite = limite !== null && limite !== undefined && limite !== "";

        if (limiteAttuale) {
            limiteAttuale.textContent = haLimite ? `${limite} minuti al giorno` : "Nessun limite impostato";
            let linkRimuovi = document.querySelector('[data-cy="bottone-rimuovi-limite"]');
            if (haLimite && !linkRimuovi && limiteAttuale.parentElement) {
                linkRimuovi = document.createElement("a");
                linkRimuovi.href = "/impostazioni?conferma=rimozione";
                linkRimuovi.className = "pausa-btn-ghost";
                linkRimuovi.dataset.cy = "bottone-rimuovi-limite";
                linkRimuovi.textContent = "Rimuovi limite";
                collegaRimozione(linkRimuovi);
                limiteAttuale.parentElement.appendChild(linkRimuovi);
            } else if (!haLimite && linkRimuovi) {
                linkRimuovi.remove();
            }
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
        if (!haLimite) {
            secondiRimasti = null;
            fineTempoMostrata = false;
            aggiornaBadgeCountdown();
        } else if (!isErrore) {
            fineTempoMostrata = false;
            if (mainPrincipale) {
                mainPrincipale.removeAttribute("aria-hidden");
                mainPrincipale.inert = false;
            }
            const popup = assicuraPopupFineTempo();
            popup.hidden = true;
            const minBase = (typeof minutiRimanenti === "number" && minutiRimanenti > 0)
                ? minutiRimanenti
                : Number(limite);
            secondiRimasti = minBase * 60;
            aggiornaBadgeCountdown();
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

        aggiornaInterfaccia(risultato.limite, risultato.message, false, risultato.minutiRimanenti);
        return risultato;
    }

    if (form) {
        form.addEventListener("submit", async (event) => {
            const pulsante = event.submitter || form.querySelector('button[type="submit"][value="IMPOSTA"]');
            if (!pulsante || (pulsante.value !== "IMPOSTA" && pulsante.value !== "SIMULA_1_MINUTO")) {
                return;
            }

            event.preventDefault();
            pulsante.disabled = true;

            try {
                await inviaAzione(
                    pulsante.value,
                    pulsante.value === "SIMULA_1_MINUTO" ? 1 : (campoMinuti ? campoMinuti.value : null)
                );
            } catch (errore) {
                aggiornaInterfaccia(campoMinuti ? campoMinuti.value : null, errore.message, true);
            } finally {
                pulsante.disabled = false;
            }
        });
    }

    function collegaRimozione(linkRimozione) {
        if (!linkRimozione || !form || linkRimozione.dataset.pausaBound === "true") return;
        linkRimozione.dataset.pausaBound = "true";
        linkRimozione.addEventListener("click", async (event) => {
            event.preventDefault();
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

    collegaRimozione(document.querySelector('[data-cy="bottone-rimuovi-limite"]'));

    if (!window.__pausaTimerBenessereAttivo) {
        window.__pausaTimerBenessereAttivo = true;

        function applicaStatoServer(dati) {
            if (!dati) return;
            if (dati.limiteRaggiunto) {
                mostraFineTempo();
                return;
            }
            if (typeof dati.minutiRimanenti === "number" && dati.minutiRimanenti > 0) {
                secondiRimasti = dati.minutiRimanenti * 60;
                aggiornaBadgeCountdown();
            } else {
                secondiRimasti = null;
                aggiornaBadgeCountdown();
            }
        }

        async function controllaStatoIniziale() {
            try {
                const risposta = await fetch("/benessere/stato", {
                    method: "GET",
                    headers,
                    credentials: "same-origin"
                });
                if (!risposta.ok) return;
                const dati = await risposta.json();
                applicaStatoServer(dati);
            } catch {
                // Ignora errori di rete transitori all'avvio.
            }
        }

        controllaStatoIniziale();

        setInterval(() => {
            if (document.visibilityState !== "visible") {
                return;
            }
            if (typeof secondiRimasti === "number" && secondiRimasti > 0) {
                secondiRimasti -= 1;
                aggiornaBadgeCountdown();
                if (secondiRimasti <= 0) {
                    mostraFineTempo();
                }
            }
        }, 1000);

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
                applicaStatoServer(dati);
            } catch {
                // Il conteggio riprovera al ciclo successivo.
            }
        }, 60000);
    }
});
# Chess Companion - stato del progetto

Ultimo aggiornamento: Fase 1 (prototipo), prima consegna.

## Cosa e' stato scritto (NON ancora compilato ne' provato)

| Funzione | File | Stato |
|---|---|---|
| Schermata principale con controllo permessi | `MainActivity.kt` | Scritta, non verificata |
| Finestra flottante: trascinabile, 3 dimensioni, riduci/apri, chiudi | `overlay/OverlayService.kt`, `overlay/OverlayPanel.kt` | Scritta, non verificata |
| Richiesta consenso cattura schermo | `capture/CaptureRequestActivity.kt` | Scritta, non verificata |
| Test di cattura (1 fotogramma, solo in memoria) | `capture/CaptureService.kt` | Scritta, non verificata |
| Compilazione APK su GitHub Actions | `.github/workflows/build-apk.yml` | Scritta, mai eseguita |

"Verificata" significa compilata e provata sul telefono. Nulla lo e' ancora.

## Cosa manca (fasi successive)

Stockfish (Fase 2), riconoscimento scacchiera (Fase 3), tutor didattico (Fase 4),
statistiche e cronologia (Fase 5), ottimizzazione (Fase 6).
La finestra flottante mostra per ora solo un segnaposto.

## Decisioni tecniche

- Android 14 e 15: `minSdk = 34`, `targetSdk = 35`, `compileSdk = 35`.
- Versioni fissate: Android Gradle Plugin 8.7.3, Gradle 8.9, Kotlin 2.0.21, Compose BOM 2024.10.01.
  Le versioni piu' recenti di Compose richiedono compileSdk 37 e AGP 9: aggiornamento rimandato alla Fase 6.
- Overlay: servizio in primo piano di tipo `specialUse` (nessuna cattura necessaria per mostrarlo).
- Cattura: servizio in primo piano di tipo `mediaProjection`, avviato solo dopo il consenso dell'utente.
- Nessuna immagine viene salvata o inviata: il fotogramma di test e' analizzato in memoria e scartato.
- Gradle Wrapper: il file `gradle-wrapper.jar` e' binario e non e' stato possibile crearlo nell'ambiente
  di sviluppo (nessuna rete). Il workflow lo genera e lo aggiunge al repository al primo avvio.
- Licenza: il progetto sara' GPL-3.0 quando verra' integrato Stockfish (Fase 2).

## Punti da verificare sul telefono

1. L'overlay resta sopra Chess.com e si trascina dalla barra scura in alto.
2. Il pulsante "Test cattura" dentro l'overlay apre la richiesta di consenso
   (se non succede nulla, usare il pulsante nell'app principale e segnalarlo).
3. Il test di cattura con Chess.com visibile non restituisce un fotogramma nero.

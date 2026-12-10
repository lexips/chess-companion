# Chess Companion - Fase 1 (prototipo)

Assistente scacchistico per Android che si apre in una finestra flottante sopra Chess.com
e serve solo per allenarsi contro il computer. Questa e' la **Fase 1**: permessi, finestra
flottante e un test di cattura dello schermo. L'analisi delle posizioni arrivera' nelle fasi successive.

> **Stato onesto:** questo codice non e' ancora stato compilato ne' provato su un telefono.
> Il primo scopo della compilazione su GitHub e' proprio scoprire se ci sono errori.
> Se la compilazione fallisce, e' normale: mi mandi il messaggio di errore e lo correggiamo.

Funziona su Android 14 e 15.

## Cosa serve

- Un computer con connessione Internet.
- Un account GitHub gratuito.
- Il telefono Samsung Galaxy A35.

Non serve installare Android Studio: la compilazione avviene sui server di GitHub.

## Parte 1 - Mettere il progetto su GitHub

1. Vai su https://github.com/signup e crea un account (gratuito).
2. In alto a destra clicca **+** poi **New repository**.
   - Repository name: `chess-companion`
   - Scegli **Public** (cosi' la compilazione e' gratuita e illimitata).
   - **Non** spuntare "Add a README", ".gitignore" o "license": il progetto li ha gia'.
   - Clicca **Create repository**.
3. Sul computer estrai lo ZIP. Apri la cartella `ChessCompanion`: dentro vedrai `app`, `docs`,
   `gradle`, `README.md`, `build.gradle.kts` e altri file.
   - Cartelle che iniziano con il punto (`.github`) possono essere nascoste. Su Windows:
     Esplora file > Visualizza > Mostra > Elementi nascosti. Su Mac: premi Cmd + Maiusc + punto.
4. Nella pagina del repository appena creato clicca il link **uploading an existing file**.
5. Seleziona **tutto il contenuto** della cartella `ChessCompanion` (non la cartella stessa)
   e trascinalo nella pagina. Aspetta che finisca il caricamento.
6. In fondo clicca **Commit changes**.
7. Controlla che nel repository compaia la cartella `.github`. Se non c'e':
   clicca **Add file > Create new file**, scrivi come nome `.github/workflows/build-apk.yml`
   (le barre creano le cartelle), incolla il contenuto del file `docs/build-apk.yml.copia.txt`
   e clicca **Commit changes**.

## Parte 2 - Compilare l'APK

1. Nel repository clicca la scheda **Actions**. Se compare un avviso, clicca il pulsante verde
   per abilitare i workflow.
2. La compilazione parte da sola dopo il caricamento. Se non parte: clicca **Build APK** nella
   colonna a sinistra, poi **Run workflow**.
3. Clicca sull'esecuzione in corso (cerchio giallo). La prima volta puo' richiedere diversi minuti.
4. Cerchio verde = riuscita. In fondo alla pagina, sotto **Artifacts**, clicca
   `ChessCompanion-debug-apk` per scaricare uno ZIP con dentro il file `app-debug.apk`.
5. Cerchio rosso = errore. Clicca sul passo contrassegnato in rosso (di solito
   "Compila l'APK di debug"), copia le ultime righe di errore e incollale nella chat con me.

Dopo la prima compilazione il workflow aggiunge da solo al repository il Gradle Wrapper
(`gradlew`, `gradlew.bat`, cartella `gradle/wrapper`). Se vedi un nuovo commit fatto
da `github-actions[bot]`, e' normale.

## Parte 3 - Installare l'APK sul telefono

1. Estrai lo ZIP scaricato e porta `app-debug.apk` sul telefono (cavo USB, Google Drive, email).
2. Sul telefono apri il file. Android chiedera' di consentire l'installazione da questa fonte
   per l'app che stai usando (Files, Drive, ecc.): consenti.
3. Se Google Play Protect mostra un avviso perche' l'app non e' sul Play Store, e' atteso:
   scegli di installare comunque.

## Parte 4 - Cosa provare

1. Apri Chess Companion e concedi il permesso "Mostra sopra altre app" (Passo 1)
   e le notifiche (Passo 2).
2. Premi **Avvia overlay**: compare una finestra scura.
   - Trascinala dalla barra chiara in alto.
   - **Dim** cambia la larghezza (S, M, L). **Riduci** la rimpicciolisce e **Apri** la riespande.
   - **X** la chiude.
3. Apri Chess.com e verifica che la finestra resti visibile sopra.
4. Premi **Test cattura** nell'overlay (oppure "Esegui test di cattura" nell'app) con Chess.com visibile.
   Android mostra la richiesta di consenso: accetta. Dopo circa due secondi l'esito compare nell'overlay.
   - Se il pulsante dell'overlay non fa nulla, usa quello dell'app e dimmelo.
5. Scrivimi: cosa ha funzionato, cosa no e il testo dell'esito della cattura
   (in particolare se dice che il fotogramma e' nero).

## Privacy

L'app non salva screenshot, non invia dati in rete e non interagisce con Chess.com.
Il test di cattura analizza un fotogramma in memoria e lo scarta.

## Compilare con Android Studio (facoltativo)

Se in futuro vuoi compilare dal computer: installa Android Studio (gratuito), scegli
**Open** e seleziona la cartella `ChessCompanion`, attendi la sincronizzazione di Gradle e poi
**Build > Build APK(s)**. Android Studio scarica da solo Gradle e l'SDK Android.

## Struttura

```
app/src/main/AndroidManifest.xml
app/src/main/java/com/chesscompanion/app/   MainActivity, AppState, Notifications
app/src/main/java/com/chesscompanion/app/overlay/   finestra flottante
app/src/main/java/com/chesscompanion/app/capture/   test di cattura schermo
app/src/main/res/values/themes.xml
.github/workflows/build-apk.yml             compilazione automatica
docs/STATO_PROGETTO.md                      cosa e' fatto, cosa manca, decisioni
```

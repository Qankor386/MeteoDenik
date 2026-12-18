# Lekce 05 – Tabulka životního cyklu Activity

## Předpokládané chování a skutečné výsledky

| Scénář | Můj předpoklad | Skutečnost z Logcatu | Proč se to liší |
|---|---|---|---|
| 1. Start aplikace z ikony | `onCreate()` → `onStart()` → `onResume()` | `onCreate()` → `onStart()` → `onResume()` | Předpoklad se potvrdil. Activity byla vytvořena, zobrazena a přešla do popředí. |
| 2. Rotace displeje | `onPause()` → `onStop()` → `onDestroy()` → `onCreate()` → `onStart()` → `onResume()` | `onPause()` → `onStop()` → `onDestroy()` → `onCreate()` → `onStart()` → `onResume()` | Předpoklad se potvrdil. Původní Activity byla zničena kvůli změně konfigurace a vytvořila se nová. `isChangingConfigurations=true` a `savedInstanceState == null: false` potvrzují, že šlo o změnu konfigurace a stav byl obnoven. |
| 3. Stisk Home | `onPause()` → `onStop()` | `onPause()` → `onStop()` | Předpoklad se potvrdil. Aplikace přešla na pozadí, ale Activity nebyla zničena. |
| 4. Návrat do aplikace | `onRestart()` → `onStart()` → `onResume()` | `onRestart()` → `onStart()` → `onResume()` | Předpoklad se potvrdil. Android znovu aktivoval existující Activity, která předtím přešla do stavu Stopped. |
| 5. Stisk Zpět na MainActivity | `onPause()` → `onStop()` → `onDestroy()` | `onPause()` → `onStop()` | `onDestroy()` nebylo zaznamenáno. Android na použité verzi systému přesunul kořenovou Activity na pozadí místo jejího okamžitého zničení. |
| 6. `adb shell am kill` na pozadí + návrat přes Recent Apps | Proces bude ukončen bez zavolání `onDestroy()`. Při návratu vznikne nový proces a obnoví se Activity. | `PROCESS ENDED (13235)` → `PROCESS STARTED (13275)` → `onCreate(savedInstanceState == null: false)` → `onStart()` → `onResume()` | Původní proces byl ukončen systémem bez zavolání `onDestroy()`. Při návratu Android vytvořil nový proces a novou instanci `MainActivity`. Zároveň obnovil uložený stav Activity, proto `savedInstanceState` nebyl `null`. |

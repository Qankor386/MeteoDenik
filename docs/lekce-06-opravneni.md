# Lekce 6 – Oprávnění k poloze

## Cvičení 6.2 – Žádost o polohu se správným UX

### Cíl
Cílem cvičení bylo implementovat žádost o oprávnění k přibližné poloze uživatele a správně ošetřit všechny čtyři stavy oprávnění.

### Použité oprávnění
Aplikace používá oprávnění `ACCESS_COARSE_LOCATION`, které umožňuje získat přibližnou polohu zařízení. Není požadováno přesné oprávnění `ACCESS_FINE_LOCATION`, protože aplikace pro demonstrační účely nepotřebuje přesné souřadnice.

### Implementace
Žádost o oprávnění je implementována v komponentě `PolohaKarta.kt` pomocí `rememberLauncherForActivityResult` a `ActivityResultContracts.RequestPermission()`.

Aplikace rozlišuje čtyři stavy:

- `NEZNAMY` – oprávnění zatím nebylo uděleno ani zamítnuto.
- `ODMITNUTO` – uživatel oprávnění zamítl, aplikace může nejprve zobrazit vysvětlení.
- `ODMITNUTO_NATRVALO` – uživatel již žádost opakovaně zamítl; aplikace nabídne otevření nastavení.
- `UDELENO` – oprávnění bylo uděleno.

Před opakovanou žádostí aplikace zobrazí vysvětlení, k čemu bude poloha použita. Při trvalém zamítnutí již aplikace nevyvolává systémový dialog a nabídne uživateli otevření nastavení aplikace.

### Získání polohy
Po udělení oprávnění aplikace kontroluje oprávnění a následně používá `LocationManager` a metodu `getLastKnownLocation()` s poskytovatelem `NETWORK_PROVIDER`.

Volání je ošetřeno pomocí `try/catch` pro případ `SecurityException`. Pokud poslední známá poloha není dostupná (`null`), aplikace zobrazí odpovídající text místo souřadnic.

### Testování
Byly ověřeny následující stavy:

1. Neznámý stav – první žádost o oprávnění.
2. Zamítnutí – uživatel poprvé zamítne oprávnění.
3. Trvalé zamítnutí – uživatel žádost opakovaně zamítne a aplikace nabídne otevření nastavení.
4. Udělení oprávnění – uživatel povolí přístup k poloze a aplikace zobrazí stav oprávnění, případně dostupné souřadnice.

### Závěr
Aplikace správně rozlišuje jednotlivé stavy oprávnění, zobrazuje vysvětlení před opakovanou žádostí, umožňuje přejít do nastavení při trvalém zamítnutí a ošetřuje nedostupnost poslední známé polohy.
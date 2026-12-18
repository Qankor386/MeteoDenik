# Dekompilační protokol – Lekce 04

## 1. Dekompilace Kotlin konstrukcí

| Konstrukce | Co jsem napsal v Kotlinu | Co vytvořil kompilátor (přesný podpis) | Kolik řádků bych psal v Javě |
|---|---|---|---|
| data class Zapis | Třídu se třemi vlastnostmi a výchozí hodnotou poznámky. | `getMesto()`, `getTeplota()`, `getPoznamka()`, `component1()`, `component2()`, `component3()`, `copy()`, `copy$default()`, `equals()`, `hashCode()`, `toString()`. | Přibližně 40–60 řádků. |
| object Prevody | Objekt s konstantou a funkcí pro převod teploty. | `INSTANCE`, privátní konstruktor, `naFahrenheita(double)` a statický inicializátor. | Přibližně 10–15 řádků. |
| Extension funkce | `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double)` | Přibližně 3–5 řádků. |
| Lambda v prumer | Funkci `prumer` s parametrem `(Zapis) -> Double`. | `public static final double prumer(List<Zapis>, Function1<? super Zapis, Double>)` | Přibližně 10–15 řádků. |
| suspend funkce | Funkci `nactiPoZdrzeni` s návratovým typem `List<Zapis>`. | `public static final Object nactiPoZdrzeni(List<Zapis>, Continuation<? super List<Zapis>>)` | Přibližně 20–40 řádků. |

## 2. Odpovědi na otázky

### 1. Kolik metod má dekompilovaná třída Zapis a které z nich nemají ve zdrojovém Kotlinu ani náznak?

Třída Zapis obsahuje 11 metod: getMesto(), getTeplota(), getPoznamka(), component1(), component2(), component3(), copy(), copy$default(), toString(), hashCode() a equals(). Metody component1(), component2(), component3(), copy(), copy$default(), toString(), hashCode() a equals() jsou automaticky generované na základě použití data class. Ve zdrojovém Kotlinu jsem je nemusel explicitně implementovat.

### 2. Proč má Zapis v dekompilované podobě konstruktor navíc s parametry int a DefaultConstructorMarker?

Tento konstruktor je synteticky vytvořený kompilátorem kvůli podpoře výchozích hodnot parametrů. Parametr int obsahuje bitovou masku, která určuje, které argumenty mají použít výchozí hodnotu. DefaultConstructorMarker slouží jako pomocný parametr, který odlišuje tento konstruktor od běžného konstruktoru.

Umožňuje vytvořit objekt bez zadání parametru poznamka, protože má výchozí hodnotu prázdného řetězce.

### 3. Jaký je první parametr metody zaokrouhlenoNaDesetiny a co z toho plyne pro polymorfismus?

Prvním parametrem je hodnota typu double, která v dekompilovaném výstupu odpovídá názvu $this$zaokrouhlenoNaDesetiny. Extension funkce se na JVM převede na statickou metodu, jejíž prvním parametrem je objekt, nad kterým byla funkce původně volána. Nejde tedy o skutečné rozšíření třídy Double a nedochází k přepisování metod ani k polymorfismu prostřednictvím dědičnosti.

### 4. Jaký typ má druhý parametr funkce prumer a co to prozrazuje o reprezentaci funkce na JVM?

Druhý parametr má typ kotlin.jvm.functions.Function1, konkrétně Function1<? super Zapis, java.lang.Double>. To znamená, že lambda funkce se na JVM reprezentuje jako objekt implementující funkční rozhraní. Funkce prumer následně volá její metodu invoke(), která vrací výsledek typu Double.

### 5. Co se stalo s návratovým typem funkce nactiPoZdrzeni a proč se v ní objevil switch?

Původní návratový typ List<Zapis> se na JVM změnil na Object. Do metody byl přidán také parametr Continuation, který slouží k řízení pozastavení a obnovení vykonávání coroutine. Instrukce TABLESWITCH představuje stavový automat vytvořený kompilátorem. Rozlišuje jednotlivé stavy funkce před pozastavením a po obnovení jejího vykonávání. V našem případě má dva hlavní stavy – před voláním delay(50) a po jeho dokončení.
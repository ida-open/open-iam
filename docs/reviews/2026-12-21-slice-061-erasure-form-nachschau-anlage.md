# Nachschau: slice-061, Basiskomposition nach Anlagebindung — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `99dae004c` · **Diff:** `345700159..99dae004c` · **Prüfgegenstand:**
gezielter Formabgleich des tatsächlichen Hauptkonstruktors der Referenzkomposition mit der vorher unabhängig
nachgeprüften 061-Form. Normen SPEC-402 Nr. 7 g), SPEC-309 Nr. 3, SPEC-441 Nr. 4 g), SPEC-005 Nr. 7, SPEC-082,
SPEC-460 Nr. 12, Accepted [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
[ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) und
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), slice-061 §2/3.
Eingänge: ausschließlich der feste Commit und die
unveränderlichen tatsächlichen Formberichte `/tmp/061-form-insert-r6/jdk21` und `/tmp/061-form-insert-r6/jdk25`
sowie die vorherige unabhängig nachgeprüfte tatsächliche Form unter `/tmp/061-form-r6`. Die früheren
Erasure- und Formreview-Berichte bleiben maßgeblich. Keine Änderungen oder eigene schwere Läufe vorgenommen.

## Konkrete fachliche Zusatzbindung

Die Zuweisungsschranke ist der nach SPEC-309 Nr. 3 geschuldete zentrale Schreiber für die Zuweisungslage.
Die tatsächliche `AssignmentGate`-Konstruktion verlangt den `StandCauseStore` als zusätzliches Pflichtargument.
Der produktive Hauptkonstruktor von `Basiskomposition` verwendet hierfür die bereits gebundene gemeinsame Instanz,
die mit dem tatsächlich ausgewählten Objektport angelegt wird. Der Quellendiff an `Basiskomposition.kt` enthält
allein dieses neue Konstruktorargument (`standCauses = standCauses`).

Der unabhängige Vergleich der vollständigen tatsächlichen JVM-Körper und ihrer symbolischen Aufrufe bestätigt,
dass der Konstruktor genau dieses vorhandene Instanzfeld liest. Der gebaute `AssignmentGate`-Aufruf erhält den
Standport an der zugehörigen typisierten Position im tatsächlichen Konstruktordeskriptor. Das übrige vorherige
Konstruktionsverhalten ist erhalten, insbesondere:

- die tatsächlichen Objekt-, Relations-, Modul-/Satzspeicher, Ereignis-, Audit- und Sollzustandsbindungen;
- die Directory-, Revision- und Personenbindung, der Rechteprüfer und die tatsächliche Entscheidung, ob der
  Kontotyp registriert ist;
- die bestehende übrige Verdrahtung der Standträger in Objektkomponente, Ruheeintragsschreiber und Provisionierung;
- die vorher bestätigten Modulressourcen-, Registry-, Prozess-, Katalog-, Audit-, Berechtigungs- und
  Installationsbindungen. Die vollständige gemeinsame Formprüfung hält diese weiterhin.

Der vollständige symbolische Vergleich der vorherigen und neuen Hauptkonstruktorform ergibt allein die genannte
zusätzliche Feldlesung, den erwarteten typisierten Parameter und den aktualisierten Konstruktordeskriptor. Die
geänderten lokalen Slots und JVM-Instruktionsadressen folgen dieser konkreten zusätzlichen Argumentbindung. Die
anderen tatsächlichen Konstruktions- und Aufrufformen bleiben erhalten.

## Tatsächlich beobachteter Formvergleich

Der lesende Mengendiff gegen den am Prüfcommit geltenden gemeinsamen und jeweiligen JDK-Sollstand ergibt:

| Vergleichsgröße | JDK 21 | JDK 25 |
|---|---:|---:|
| Bisherige Sollformen | 3531 | 3531 |
| Identische bisherige Formen | 3530 | 3530 |
| Konkret geänderter Hauptkonstruktorkörper | 1 | 1 |
| Tatsächliche Formen insgesamt | 3531 | 3531 |
| Wirkungsort-/Autoritätsbefunde | 0 | 0 |
| Neutrale Ergebnisse | 12 | 12 |
| Ausdrucks-Neutralergebnisse | 4 | 4 |

Die einzige konkret geänderte Memberform gehört in beiden JDKs dem Hauptkonstruktor von `Basiskomposition`.
Die vorherige und die neue tatsächliche Form enthalten sämtliche übrigen 3530 Formen in identischem Inhalt.
Die beiden neutralen Ergebnisdateien sind je JDK gegenüber dem vorherigen unabhängig geprüften Lauf vollständig
identisch. Die neue einzelne Memberform ist ebenfalls JDK-übergreifend gleich. `findings.txt` meldet allein die
abweichende bisher erwartete Hauptkonstruktorform. Die Sensorquellen sind im geprüften Diff unverändert.

**Verdikt:** Die konkret zusätzliche Standport-Bindung der regulären Zuweisungsschranke im vorhandenen tatsächlichen
Hauptkonstruktor ist fachlich und technisch bestätigt. Die bestehende geschlossene Formpflicht aus
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) bleibt maßgeblich.
Ausschließlich diese eine nachgeprüfte Memberform ist als begründete Fortschreibung
freigabefähig. Die übrigen 3530 bestätigten Formen, die Ortsprüfung und alle anderen bisherigen Prüfpflichten bleiben
vollständig erhalten. Die erneute vollständige reale Prüfung beider JDKs am tatsächlich integrierten und
fortgeschriebenen Stand bleibt verpflichtend. Dies ist ein gezieltes Formreview, der fachliche Gesamtvertrag der
Zuweisungsschranke und die endgültige Abnahme sind Gegenstand der vorgesehenen separaten Rollenarbeit.

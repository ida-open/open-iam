# Review-Report: slice-863 (Planreview) — 2027-01-02

**Review-Art:** Plan, gegen Spec und ADR. **Gegenstand:** Plan slice-863 auf `main`, `099d2ad9e`. **Skill:**
`.harness/skills/reviewer.md`. **Modell:** claude-opus-5-6. **Eingang:**
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
ADR-0249, ADR-0252, ADR-0254; SPEC-542 Anm. 10 Nr. 1, 6, 7, 12, 13 <!-- d-check:ignore (beim Review nicht auf main) -->
(Zweig `adr-0254`); Plan und Code von slice-844 (`a3a1aea91`, dazu offene Änderungen an `Stand.java` und
`aufzeichnung-probe.sh`); Messbericht von slice-845; Messbericht zu
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md). Nur gelesen, kein Lauf.

## Verdikt

**Nicht startbereit, blockierend: 2 HIGH, 4 MEDIUM.** Ziel und Schnitt tragen. Der Plan misst aber nach dem alten
Zuschnitt, verschweigt die Neumessung, die seine eigenen Änderungen auslösen, und nennt keine Laufzeit. Alles ist im
Plantext behebbar. **Eilig ist F-2:** Was gemeinsame Dateien ändert, gehört in slice-844, bevor dort die Freigabemessung
beginnt.

## Findings

### F-1 · HIGH · Freigabemessung für Keycloak nach abgelöstem Zuschnitt
- **Quelle:** ADR-0254; SPEC-542 Anm. 10 Nr. 13 l) (1), (2), (4), <!-- d-check:ignore (beim Review nicht auf main) -->
  (7). **Verifizierbar:** ja, Textvergleich. **Klasse:** Plan älter als die ADR.
- **Pfad:** Plan §3, B3: „je eingebautem Fehler dieselben roten Klassen mit und ohne Auswahl“.
- **Befund:** Das verlangt je Fehler zwei Läufe. Nach l) (1) belegt Keycloak nur Schema, Bibliotheken, Dienste,
  Argumente und Umgebung der Test-JVM. Diese fünf treffen jede Klasse, also genügt eine Berechnung ohne Testlauf (2);
  Läufe für Wirkung und übersprungene Klassen und die Breite entfallen. Die nötige geltende Freigabe der Persistenz
  nennt der Plan nicht.
- **Satzvorschlag (B3):** „Freigabemessung nach Nr. 13 l): je Aufruf ein Lauf in gewöhnlicher und einer in umgekehrter
  Folge mit denselben Methoden je Testklasse, ein unveränderter Lauf mit Auswahl und eine gemeinsame Berechnung für
  Schema, Bibliothek, Dienst, Argument und Umgebung der Test-JVM, in der jede Klasse jeden Grund mit Gegenstand nennt.
  Voraussetzung ist die geltende Freigabe der Persistenz mit denselben Prüfsummen der gemeinsamen Dateien. Unbestimmte
  Eingänge höchstens 2 % der Klassenzeit.“

### F-2 · HIGH · Geänderte Dateien heben geltende Freigaben auf, der Plan nennt keine Neumessung
- **Quelle:** SPEC-542 Anm. 10 Nr. 13 l) (9), (10). **Verifizierbar:** ja, Prüfsummen in `freigabe.tsv`. **Klasse:**
  Folge einer Änderung an Freigabedateien fehlt.
- **Pfad:** Plan §3: „`Freigabe`, `Eintrag` und `Eintraege` in `openiam.aufzeichnung`“,
  „`openiam.aufzeichnung.gradle.kts`“, „`wechselnd-e2e.tsv`, `erzeugt-e2e.tsv` und `ausnahmen-e2e.tsv`“.
- **Befund:** Die ersten beiden Gruppen sind gemeinsame Dateien. Ändern sie sich, erlischt jede Freigabe, auch die der
  Integration, und jedes Ziel misst neu, die Persistenz zuerst: rund 4 bis 6 h. Die Listen, `durchstich.sh` und
  `embedded.py` sind Dateien der E2E; sie verlangen die Erneuerung von Embedded, 1,1 bis 1,2 h. Ohne Erneuerung fährt
  nach dem Merge wieder alles voll.
- **Dazu im Code von 844:** `Freigabe.java:119` und `Klassenauswahl.java:170` verlangen von jedem Ziel der Stufe `E2e`
  Archiv-Einrichtung, Diensteintrag, Methodenfehler und Breite. Für Keycloak verlangt die Spezifikation das nicht. B
  muss also gemeinsamen Code ändern, den der Plan dafür nicht nennt.
- **Widerspruch im Plan:** §1 sagt „Keine Änderung an Auswahl, Gründen und Listen für `make e2e-embedded`“, §3 ändert
  genau diese Listen.
- **Satzvorschlag (§4, Start):** „slice-844 enthält vor seiner Freigabemessung: den Vermerk der Übernahme und die
  bestätigten Klassen in `Eintrag`, `Eintraege` und `Freigabe`, das Lesen einer Freigabe für zwei Gruppen und die
  Fehlerarten je Ziel statt je Stufe.“
- **Satzvorschlag (§3):** „Keycloak hat einen eigenen Regelsatz und eigene Listen; die Listen von Embedded bleiben
  unverändert. Ändert der Slice dennoch eine gemeinsame Datei, misst jedes Ziel neu, die Persistenz zuerst; ändert er
  eine Datei der E2E, erneuert er die Freigabe von Embedded nach Nr. 13 l) (10).“
- **Offen für den Architect:** l) (9) kennt nur Dateien einer *Stufe*. Dass eine Datei allein von Keycloak nicht für
  Embedded zählt, steht dort nicht; der Code rechnet je Regelsatz. Ein klärender Satz genügt.

### F-3 · MEDIUM · Keine Laufzeit im Plan
- **Quelle:** Vorgabe des Nutzers laut Auftrag. **Verifizierbar:** ja. **Klasse:** Laufzeit fehlt vor der Zustimmung.
- **Pfad:** Plan §2 „Pflichtläufe und Abschluss“.
- **Befund:** Der Nutzer stimmte einem Umfang zu, dessen Messaufwand je nach F-2 zwischen rund 2¼ und über 8 h liegt,
  ohne es zu sehen.
- **Satzvorschlag:** Tabelle „Laufzeiten“ unten nach §2 übernehmen.

### F-4 · MEDIUM · Volle Läufe ohne benannten Grund
- **Quelle:** SPEC-542 Anm. 10 Nr. 1 a), Nr. 13 k) (7), l) (12). **Verifizierbar:** ja, Textvergleich; C1 in der Probe.
  **Klasse:** voller Lauf ohne Grund.
- **a)** Plan §2: „einmal zusätzlich und voll“. Der Lauf in gewöhnlicher Folge der Messung erfüllt ihn bereits (l)
  (12)). Kosten: 50 bis 65 min. **Satz:** „Den Lauf vor dem Review erfüllt der serielle Lauf der Freigabemessung (Nr. 13
  l) (12)); ein eigener läuft nur, wenn sich danach eine Datei außerhalb der Ausnahme ändert.“
- **b)** Plan §2: Freigabelauf „nach dem letzten Merge von `main`“. Die Freigabe für zwei Gruppen erlischt nur, wenn
  sich eine Datei oder ein Rechnerwert nach Nr. 1 a) ändert, nicht durch jeden Merge. Kosten je Wiederholung: 52 bis 95
  min. **Satz:** „Er läuft nach einem Merge von `main` nur erneut, wenn der Runner eine Abweichung nach Nr. 1 a) nennt.“
- **c)** C1: „Widerspruch, neue Freigabe oder fehlende Ablage: voller Lauf verlangt“. Eine neue Freigabe *leert* nach k)
  (7) nur die Liste der bestätigten Klassen. Voll ist der Lauf erst, wenn ein passender Eintrag einer unbestätigten
  Klasse den Vermerk trägt. Kosten: 50 bis 65 min. **Satz:** „Widerspruch oder fehlende Ablage: voller Lauf verlangt.
  Eine neue Freigabe leert die Liste der bestätigten Klassen; verlangt ist er danach nur bei einem passenden Eintrag mit
  Vermerk.“
- **d)** C1: „Eintrag von `slice-844` ohne Angabe zum Vermerk: voller Lauf verlangt“. Der Grund steht nicht in k) (7).
  Schreibt 844 den Vermerk gleich mit (F-2), entfällt der Fall; sonst braucht er einen Satz in der Spezifikation.

### F-5 · MEDIUM · Zwei serielle Läufe über Embedded, wo einer genügen kann
- **Quelle:** SPEC-542 Anm. 10 Nr. 1, Nr. 13 k) (1), (8), l) (12). **Verifizierbar:** ja, Laufnachweise. **Klasse:**
  doppelter Pflichtlauf.
- **Pfad:** Plan §2 (Lauf vor dem Review und Freigabelauf), A4.
- **Befund:** Der Freigabelauf enthält eine serielle Kontrolle mit Aufzeichnung über alle Klassen. Das ist inhaltlich
  auch der serielle Lauf der Messung und der Vergleichslauf aus A4. Der Plan fährt sie getrennt, 50 bis 65 min mehr.
  Heute schließt `embedded.py` Aufzeichnung und `qualify` gegenseitig aus; A4 ändert das ohnehin.
- **Satzvorschlag:** „Die serielle Kontrolle des Freigabelaufs ist zugleich der Lauf in gewöhnlicher Folge der
  Freigabemessung und der Vergleichslauf für A4; sie legt ihre Einträge in der Ablage der Messung ab.“

### F-6 · MEDIUM · Freigabelage und Bezug veraltet, zwei Pläne widersprechen sich
- **Quelle:** ADR-0252 und ADR-0254 (`Accepted`, 2027-01-02). <!-- d-check:ignore (beim Review nicht auf main) -->
  **Verifizierbar:** ja. **Klasse:** Zustandsangabe veraltet.
- **Pfad:** Plan §4: „Die Zustimmung des Nutzers zum Schnitt und zur Folge-ADR zu E2E steht aus.“; Bezug ohne
  ADR-0249, 0252, 0254. <!-- d-check:ignore (beim Review nicht auf main) -->
- **Befund:** Die ADR ist angenommen, der Satz ist zur Hälfte falsch. Der Plan von 844 im Zweig schreibt in §4 zugleich,
  ADR-0252 sei „samt dem Schnitt mit“ slice-863 angenommen. Laut <!-- d-check:ignore (beim Review nicht auf main) -->
  Auftrag ist das nicht eindeutig. Welche Fassung stimmt, kann nur der Nutzer sagen. Beide ADRs und Nr. 12 und 13 liegen
  noch nicht auf `main`; diese Startbedingung bleibt richtig.
- **Satzvorschlag:** „ADR-0252 und ADR-0254 hat der Nutzer am <!-- d-check:ignore (beim Review nicht auf main) -->
  2027-01-02 angenommen. Seine Zustimmung zum Schnitt und zu den Laufzeiten in §2 steht aus.“ Dazu in Bezug,
  Spec-Stellen, §3 und §4 „Folge-ADR zu E2E“ durch die Kennungen ersetzen und §4 von 844 angleichen.

### F-7 · LOW · Keycloak-Dateien außerhalb der Listenmuster
- **Quelle:** SPEC-542 Anm. 10 Nr. 13 k) (3). **Verifizierbar:** ja, unveränderter Lauf. **Klasse:** Eingang nicht
  zugeordnet.
- **Pfad:** Plan §3, Wertetabelle; `erzeugt-e2e.tsv` mit `<lauf><gruppe>/tmp/<junit>/schema.sql`.
- **Befund:** Keycloak legt `@TempDir` unter `java.io.tmpdir` ab, dort greifen die Muster nicht.
  `durchstich-keycloak.sh` übergibt außerdem `tools/repo/integration/compose-generator.yaml` nicht als Dienst. Beides
  führt zu `UNGUELTIG`, also zu viel Fahren, nicht zu falschem Überspringen. Weil jeder Aufruf genau eine Testklasse
  hat, verfehlt schon eine betroffene Klasse die 2 %.
- **Satzvorschlag:** zwei Zeilen in der Wertetabelle: „Dateien des Schemagenerators unter `java.io.tmpdir` | Image,
  Aufruf und Schema; eigene Zeile in der Liste erzeugter Dateien“ und „`compose-generator.yaml` | zählt als Dienst des
  Targets“.

### F-8 · LOW · Umgekehrte Folge ohne Aussage bei Keycloak
- **Quelle:** SPEC-542 Anm. 10 Nr. 13 a). **Verifizierbar:** ja. **Klasse:** Pflichtlauf ohne erkennbaren Fehler.
- **Pfad:** Plan §3, B3: „Serieller und umgekehrter Lauf“.
- **Befund:** `keycloakTest` und `ganzerWegTest` haben je eine Testklasse. Die Folge lässt sich nicht umkehren; der Lauf
  zeigt höchstens schwankende Methoden. Die Spezifikation verlangt ihn trotzdem. Weglassen entscheidet der Architect,
  nicht der Plan. Kosten: 3 bis 7 min.
- **Satzvorschlag:** „Der zweite Lauf zeigt bei einer Testklasse je Aufruf allein schwankende Methoden; er läuft, weil
  Nr. 13 a) ihn verlangt.“

## Antworten auf die sechs Fragen

1. **ADR-Stand:** Nein, siehe F-1, F-2, F-4, F-6. Keycloak braucht zwei Läufe je Aufruf, einen unveränderten und eine
   Berechnung, rund 20 bis 35 min. Zwei Gruppen brauchen den Freigabelauf mit Aufzeichnung und die Erneuerung von
   Embedded, zusammengelegt rund 1½ bis 1¾ h.
2. **B allein vorziehen:** möglich, **nicht empfohlen**. B spart nur, wenn eine Änderung die Komposition nicht berührt,
   höchstens rund 7 min je Lauf abzüglich der Auswahl (geschätzt 2 bis 4 min). B ändert zudem
   `referenzanwendung/build.gradle.kts` und damit die Freigabe für zwei Gruppen. Günstiger ist: B zuerst bauen, dann A
   und B an einem Stand messen.
3. **Vor Abschluss von 844 baubar:** eigener Regelsatz, Listen und Fehlerliste für Keycloak; ihre Wertepaare; die
   Auswahl in `durchstich-keycloak.sh` mit Stellvertretern für Docker und Gradle; eine eigene Gradle-Datei für die
   Auswahl beider Tasks. Basis ist der Zweig `slice-844`; Merge und Messung erst nach dessen `done/`. **Warten müssen**
   A ganz (`embedded.py`, `durchstich.sh`, `durchstich-auswahl.sh`, `Embedded*.kt`), `aufzeichnung-freigabe.sh`,
   `e2e-report.sh` und `maxHeapSize` in `build.gradle.kts` samt Sollkopie. Die gemeinsamen Teile aus F-2 gehören nach
   844, nicht auf diesen Zweig.
4. **Fehlender Eingang:** Keiner gefunden, der zu falschem Überspringen führt. `java.io.tmpdir` und `maxHeapSize` sind
   richtig behandelt. Die Realm-Dateien zählen, weil `Stand.java` jede in der Compose-Datei genannte Datei aufnimmt;
   Image-Digest und Laufskript samt Zertifikatsaufruf zählen ebenfalls. Zu viel Fahren droht nach F-7. Das ist am Code
   gelesen, nicht gemessen.
5. **Voller Lauf ohne Grund:** vier Stellen, F-4 a) bis d); dazu F-5 und F-8. Die Abschlussläufe haben einen Grund
   (Auslöser nach Nr. 7).
6. **Freigabelage:** nicht richtig, siehe F-6.

## Laufzeiten

Reine Laufzeit am Rechner, ohne Warten auf Plätze und ohne Wiederholung nach Review-Korrekturen.

| Lauf | Dauer | Art | Herkunft |
|---|---|---|---|
| Embedded seriell | 31,5 min (478 Fälle, 2026-12-31); 48,5 min ohne, 51,7 min mit Aufzeichnung (518 Fälle); 56 min mit Aufzeichnung (100 Klassen) | gemessen, Fremdlast verschieden | Messberichte zu [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) und slice-845; ADR-0254 <!-- d-check:ignore (beim Review nicht auf main) --> |
| Embedded, zwei Gruppen | 17,0 min ohne Aufzeichnung | gemessen | Messbericht zu [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) |
| Embedded, zwei Gruppen mit Aufzeichnung | 18 bis 30 min | geschätzt: 17,0 min plus 7 % bis Lastfaktor 1,8 (56 zu 31,5 min) | nie gemessen |
| Freigabelauf für zwei Gruppen | 51,5 min (Abbruch 3,0, zwei Gruppen 17,0, seriell 31,5) | gemessen ohne Aufzeichnung | Messbericht zu [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) |
| derselbe mit Aufzeichnung | 52 bis 95 min | geschätzt, gleiche Faktoren | wie oben |
| Erneuerung Embedded, nur Dateien der E2E | 1,1 bis 1,2 h; mit Regelsatz bis 1,3 h; mit Liste einmaliger Arbeit 2,1 bis 2,2 h | geschätzt aus Vorläufen | ADR-0254 <!-- d-check:ignore (beim Review nicht auf main) --> |
| Neumessung Persistenz und Embedded, gemeinsame Dateien | 4 bis 6 h, höchstens erwartet 6 bis 8 h; übrige Integrationseinheiten nicht eingerechnet | geschätzt | ADR-0254 <!-- d-check:ignore (beim Review nicht auf main) --> |
| Keycloak, beide Aufrufe | 6,6 und 7,2 min mit Aufzeichnung; 3,1 und 3,4 min in früheren Abschlussläufen | gemessen | Messbericht slice-845; Closure-Notizen in `done/` |
| Freigabemessung Keycloak | 20 bis 35 min: zwei Läufe 7 bis 15, unverändert 2 bis 4, Berechnung 4 bis 8, Rest Vorbereitung | geschätzt | aus den Werten darüber und 1 bis 2 min je Auswahl (ADR-0254) <!-- d-check:ignore (beim Review nicht auf main) --> |
| Integration | rund 9 min, nur bei ungültigem Stempel | Angabe | Auftrag |
| Closure: Embedded und Keycloak | 21 bis 37 min mit zwei Gruppen, 54 bis 72 min seriell | geschätzt | aus den Werten darüber |

**Summe für den Slice, geschätzt:**

| Fall | Dauer |
|---|---|
| Gemeinsame Teile in 844, serielle Läufe zusammengelegt (F-2, F-5) | rund 2¼ bis 3½ h |
| Gemeinsame Teile in 844, serielle Läufe getrennt | rund 3 bis 4¾ h |
| Gemeinsame Dateien erst in 863 geändert | rund 5 bis 8½ h, im ungünstigen Fall über 10 h |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| A1 bis A3 gegen Nr. 13 k) (5) | geprüft, ohne Befund |
| B1 und B2 gegen Nr. 13 k) (3) und (4) | geprüft, ohne Befund |
| Geheimnisse, Zertifikat, Adresse, Compose-Projekt in der Wertetabelle | geprüft, ohne Befund |
| Reihenfolge 844, 863, 841 und Ausschluss paralleler Änderungen am Runner | geprüft, ohne Befund |
| Umfang: drei Liefer-Punkte | geprüft, ohne Befund |

## Summary

HIGH 2 · MEDIUM 4 · LOW 2 · INFO 0. **Blockierend:** ja, F-1 bis F-6. **Übergabe:** an den Planner; F-2 (Inhalt von 844)
zugleich an dessen Implementer, F-2 (l) (9)) und F-8 an den Architect, F-6 an den Nutzer.

## Nachschau — 2027-01-02

**Gegenstand:** Plan am Commit `4f581333e`. **Herkunft:** Ergebnis, wie es der Koordinator dem Planner mitteilte; den
Wortlaut des Reviewers gibt dieser Abschnitt nicht wieder.

**Verdikt:** bestanden. Der Plan ist startbereit, sobald `slice-844` abgeschlossen ist.

| Stelle | Hinweis | Ausgang |
|---|---|---|
| §3, Zeile A | `tools/repo/durchstich-auswahl.sh` fehlt; es liest bisher nur die Ereignisse der ersten Gruppe | Zeile ergänzt |
| B3 | Den Keycloak-Tasks fehlt eine feste Folge der Testklassen im Build, die das Messskript umkehrt | Folge in `keycloak-auswahl.gradle.kts`; beim Vergleich der Werte ein erwarteter Unterschied |

# Slice slice-271: Explizite Audit-Persistenzports auf ihre Rollen begrenzen

**Lifecycle:** Der Zustand folgt dem Verzeichnis und wechselt durch `git mv`
(Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md)

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Berührte Spec-Stellen:** SPEC-082 · SPEC-123 · SPEC-222 · SPEC-440 Nr. 6 · SPEC-441 Nr. 7 · SPEC-480 Nr. 6 f) ·
SPEC-481 · SPEC-482

**Verantwortlich:** Codex (Zweig slice-271).

**Autor:** Codex (Architect/Planner). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Das Architektur-Gate weist explizite Bezüge auf die beiden getriebenen Audit-Persistenzports und ihre
PostgreSQL-Implementierungen außerhalb ihrer zulässigen Rollen ab. Gewöhnliche Anwendungsfälle schreiben wie bisher
über `AuditWriter`. Der zentrale `ChainedAuditWriter` benutzt den Append-Port `AuditLog`.

- Die Umsetzung von Prüfpunkt, Verify, Restore, Audit-Abfrage und Retention bleibt bei den dafür geplanten
  Laufzeitfällen. Die Zonen folgen deren SPEC-Bindung. Dieser Slice testet die Grenze für ihre Quellreferenzen.
- Der veröffentlichte Portvertrag und das Verhalten der vorhandenen Audit-Lese- und Schreibwege bleiben bestehen.
  Die zusätzliche statische Prüfung behandelt explizite Typreferenzen. Der Aufrufer eines mutierenden
  AuditChainStore-Verfahrens und aus erlaubtem Code weitergereichte Typen bleiben Gegenstand des Rollenreviews.

## 2. Definition of Done

- [x] Zwei zonengebundene `constructs`-Zeilen prüfen die expliziten Namen `AuditChainStore` und `AuditLog`
  einschließlich ihrer konkreten PostgreSQL-Typen. Die bestehenden Architekturregeln bleiben aktiv.
  `AuditWriter`, `AuditQueryPort` und die vorgesehenen Rollen können weiterhin kompiliert und genutzt werden.
- [x] SPEC-082 nennt beide Befundfälle mit genauer Sensorgrenze. Der vorhandene Fixture-Satz weist verbotene
  explizite Verwendungen, zulässige Rollen und die Randfälle in §3 nach. Je eine Rotprobe entfernt nur die
  zugehörige neue Zeile und verliert den erwarteten Befund. Eine weitere Rotprobe macht die Kompositionsausnahme
  wieder global und verliert die zwei erwarteten Befunde der nicht verdrahtenden Kompositionsdatei.
- [x] Sensors, Sensorbeschreibung und zugehörige Review-Regel nennen die neu geprüfte Typgrenze sowie die
  verbleibende Methoden-/Rollenprüfung. Die W003-Notiz verlinkt den Nachweis zum Architekturtrigger aus
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) .
- [x] `make gates` ist grün.
- [x] Unabhängiger Review und Verifikation sind auf dem festen Kandidaten belegt.
- [x] Betroffene Dokumentation und Ergebnisse sind verlinkt.
- [x] Closure-Notiz mit Steering-Loop-Eintrag, Registersichtung und Risikoausgängen liegt vor.
- [x] Die Wellen-Closure prüft Anker-, Folge-Slice- und Register-Paarung.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.a-check.yml` | ergänzen | Zwei beidseits begrenzte RE2-Namensmuster für Port und zugehörigen konkreten Typ unter `constructs`. |
| `blf-security` und Referenzanwendung | bei Bedarf reine Ortswechsel | Fachlich benannte Verzeichnisse für Audit-Rollen und Verdrahtung machen die Zonen prüfbar. Klassenpakete und JVM-Signaturen bleiben erhalten. |
| `tools/repo/architecture/beispiele/{baum,erwartet.txt}` und `tools/repo/architecture-fixtures.sh` | ergänzen | SPEC-082, je Zeile rote Fälle und grüne Gegenfälle in derselben überprüften Ergebnismenge. |
| `spec/specification.md`, `harness/README.md`, `harness/sensors/architecture-check.md`, `.harness/skills/reviewer.md` | nachziehen | Beobachtbare Sensorgrenze, verbliebene Rollenpflicht und Bindung an den Satz. |
| W003-Plan und Ergebnisnotiz | verknüpfen | Die Welle führt diesen Trigger-Nachtrag und seine Verifikation. |

**Zonen und berechtigte Aufrufe.** Die Namen für die Zeilen sind
`\b(AuditChainStore|PostgresAuditChainStore)\b` und `\b(AuditLog|PostgresAuditLog)\b`, je mit
`match: regex`, `strings: ignore` und `composition_root: forbid`. `adapter` führt eng benannte
Verzeichnisfragmente mit Segmentenden. `AuditLog` ist im appendenden Audit-Teil von
`blf-security` erlaubt. `AuditChainStore` ist im Audit-Lese-/Verfahrensteil von `blf-security` erlaubt. In diesen
Zonen wachen separate Rollenreview-Punkte über die Operationen. Die gemeinsame Liste enthält die
BLF-Portdeklaration,
den PostgreSQL-Persistenzadapter, das BLF-Vertragskit und den Referenz-Durchstich. Beide Regeln gestatten
ausschließlich dem Verdrahtungsverzeichnis der Referenz den Bezug zur Komposition. Die bestehenden Scan-Ausschlüsse
für
`**/src/test/**` und `**/src/testFixtures/**` gelten weiter. Der separat gescannte Referenz-Durchstich
benötigt seine ausdrückliche Rollen-Zone.

Die bisherigen legitimen Consumer sind der `ChainedAuditWriter` (Append), der `AuditIssuerKeyRecord`
(`records`), der `PostgresAuditLog` und `PostgresAuditChainStore` (Implementierungen), deren Vertragsharness und
`Basiskomposition`/`BlfModelComposition` (Instanziierung und Verdrahtung). Es gibt im Prüfstand keinen
produktiven AuditRetention- oder AuditVerifier-Implementierer. SPEC-222/482 verorten die Prüfpunkte, Verifikation,
Aufbewahrung und Restore in `blf-security`; die Audit-Abfrage nach SPEC-481 und der Issuer-Leser sind berechtigt.
Die künftige Gliederung dieser Audit-Verbraucher unter einer funktionalen Audit-Zone schützt auch die legitimen
Zugriffe. Aufbewahrung allein ruft `archive`/`remove`, und allein ihr Lauf für die gesamte Kette eines gelöschten
Mandanten ruft `removeCheckpoints`. Prüfpunkt und Restore dürfen im jeweiligen SPEC-Ablauf `saveCheckpoint`
nutzen. Die Zuordnung künftiger Consumer gehört in deren Slice.

Je ein reiner Ortswechsel bringt `ChainedAuditWriter.kt` zu `security/audit/append/` und
`AuditIssuerKeyRecord.kt` zu `security/audit/chain/`. `Basiskomposition.kt` und `BlfModelComposition.kt`
gehen zu `referenzanwendung/komposition/`. Alle vier Dateien bleiben in ihrem Source Set und Kotlin-Paket.
Verdrahtung und Implementierung sind eigenständige Rollenpfade. Keine Ausnahmeliste nach Datei oder Klasse
hinzufügen. Zonen bleiben in der zugehörigen Modul-/Source-Set-Wurzel und der Sensor bleibt für übrige
Kompositionsdateien aktiv. Vor Umsetzung die Fundstellen der Ortswechsel auf pfadgebundene Skripte und Links prüfen.

**Fixtures.** Vorläufige Fortsetzung nach B32 sowie SPEC-082 nach ARCH-NEG-28. Die endgültigen Kennungen folgen dem
Bestand beim Claim. Je Beispielgruppe bekommen positive Begleitdateien denselben B-Präfix wie ihre negative
Gegenprobe. In `erwartet.txt` stehen nur tatsächlich geforderte Befunde. Die grüne Originalprobe ist auch der
unveränderte Produktionsbaum im normalen `architecture-check`.

| Fixture-Gruppe | Rot | Grün in derselben Multimenge |
|---|---|---|
| B33, explizite Kettenfähigkeit | Ein Kern- oder IAM-Schreibfall referenziert den voll qualifizierten `AuditChainStore` und ruft `archive`. Zweite Datei importiert den Port als Alias und ruft `remove`. Befund jeweils auf der Typreferenz. | Ein legitimer Issuer-Leser nutzt `records`, ein Prüfpfad `checkpoints`, ein Aufbewahrungspfad `archive`/`remove` in der Kettenzone. Gewöhnliches `MutableList.remove` im Anwendungsfall bleibt grün. |
| B34, explizite Low-Level-Append-Fähigkeit | Ein normaler Anwendungsfall referenziert `AuditLog` per Alias und ruft `append`. Befund am Import. | Der Append-Schreiber nutzt `AuditLog` in seiner Zone, ein gewöhnlicher Anwendungsfall nutzt `AuditWriter`. |
| B35, Verdrahtung und konkrete Typen | Eine nicht verdrahtende Produktionsdatei in der Referenzanwendung referenziert beide PostgreSQL-Klassen. Je konkretem Typ genau ein prüfbares Vorkommen und ein `construct-leak`. | Die Verdrahtungszone instanziiert beide Typen. Implementierer und Contract-Fälle bleiben erlaubt. |

**Quellgrenze des Werkzeugs.** Die tatsächlich gepinnte Version ist v0.26.0. In v0.25.0 wie in v0.26.0
berichtet `internal/hexagon/core/rules.go` in `constructFindings` Treffer pro Quellzeile. `Construct.Find` matcht
Text, `constructLeaks` prüft die Dateizone. `kotlin_names.go` erkennt qualifizierte Namen und
`kotlin_types.go` Supertypen. Keines löst den Empfängertyp eines Methodenaufrufs im Kontrollfluss auf.
`store.remove(tx, scope, id)` und `list.remove(id)` haben denselben Methodennamen. Außerdem kann in der
Referenz `app.auditChain` ohne erneut ausgeschriebenen Port- oder Adaptertyp inferiert werden. Tatsächlich
nutzen die Durchstiche den inferierten Zugriff beim Lesen. Synonyme Konstrukte sind ein Methoden- oder
Funktionsverweis, `with`-Empfänger und eine in erlaubtem Code deklarierte Alias-Fassade. Einen dieser Pfade
durch ein Regex auf Variablennamen zu erraten würde eine andere Zusage belegen als der fachliche Vertrag.
Die Architekturbeispiele belegen explizite Typzugriffe.
`strings: ignore` maskiert Zeichenketten in Kotlin und Go. Kotlin-Interpolation bleibt Code.
In Java bleibt das Textmuster auch in Zeichenketten sichtbar.
Die Zonenauswahl sucht Teilstrings im relativen Quellpfad. Eine Spiegelprobe außerhalb des vorgesehenen
Rollenordners zeigt, dass derselbe Pfadteil dort ebenfalls als Zone wirkt. Der Sensortext und der Review
benennen genau diese Pfadgrenze.
Für das Aufrufmonopol bleiben Architekturreviews maßgeblich. Eine darüber hinausgehende Durchsetzung verlangt
eine statisch engere Vergabe der Fähigkeiten oder eine typauflösende Analyse. Das betrifft auch konkretes
Archivieren/Entfernen durch an sich berechtigte Leser und die zulässige Nutzung durch Verdrahtung.

## 4. Trigger

**Start** (`next` → `in-progress` ): Der mit v0.25.0 mögliche zonierte Architekturtrigger von
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ist
eingetreten. Die Spezifikations- und Zonenform wurde unabhängig gelesen und die W003-Zuordnung bestätigt.

- `in-progress` → `next`: Die vermeintliche Typgrenze braucht breitere Portänderungen oder andere Sprachwerkzeuge.
- `in-progress` → `open`: Eine legitime Rolle lässt sich ohne unerlaubte Ausnahme nicht abbilden.
  Dann den konkreten Fall für die Neubewertung gemäß
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) belegen.

## 5. Closure-Trigger

Der gemeinsame Git-Stand trägt den Sensor, seine vollständige Fixture-Menge, unabhängigen Review und die grünen
Gates. Die Closure-Notiz nennt den sichtbaren Umfang des Sensors, den Review-Träger für die Restprüfung und
den Anker für das Trigger-Audit. Die Welle nutzt die dokumentierte Schließung ohne PR.

## 6. Risiken und offene Punkte

- Ein Rollenpfad fängt legitimen Audit-Lese-/Implementierungscode. Gegenprobe sind die realen Consumer,
  der saubere Produktionsbaum und die positiven Begleitdateien. Ein bestätigter Fall gehört zur ausdrücklichen
  Neubewertung von [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) , bevor ein Scope
  erweitert wird. **Ausgang:** entfallen, der geprüfte Produktionsbaum meldet keine Befunde.
- Namens- und Pfadprüfung belegt keine Empfängerherkunft aus inferierten Werten oder Code in erlaubter Zone.
  **Ausgang:** weiter offen als dokumentierte Sensorgrenze. Der Rollenreview prüft diese Aufrufe.
  Eine stärkere Durchsetzung braucht einen konkreten Fall und eine typauflösende Prüfung.

## 7. Closure-Notiz

- **Was hat funktioniert.** Zwei Regeln weisen explizite Verweise auf die Audit-Persistenztypen außerhalb
  der vorgesehenen Rollen ab. Die vier reinen Dateiverschiebungen erhalten Pakete und Schnittstellen. Der
  Produktionsbaum und die positiven Architekturbeispiele bleiben grün. Die Gegenproben halten beide
  Typregeln und die Verdrahtungsgrenze. [Verifikation](../../../reviews/2026-12-08-slice-271-verifikation.md).
- **Was ging anders als geplant.** Die erlaubten Beispieldateien haben eine eigene Anwesenheitsprüfung.
  a-check verwendet Pfadfragmente. Die Spiegelprobe hält diese Grenze fest und zeigt, wo der Rollenreview prüft.
- **Steering-Loop-Eintrag.** Eine positive Probe ohne erwarteten Befund braucht ein eigenes Anwesenheitsorakel.
  Die Spiegelprobe scheitert bei Entfernung der Datei auch bei unveränderter Befundmenge.
- **Beobachtungs-Register.** `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` erhält den Beleg für die
  Reichweite der Pfadzonen.
- **Folge-Slices.** Die Umsetzung der Audit-Prüfung und das Aufbewahrungsverfahren folgen ihren
  produktiven Auslösern. Der Architektur-Nachweis bindet den Trigger aus
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) .

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Arbeiten berühren den Architektur-Sensor mit eigener Prüfform und
lieferfähigem Nachweis. Die vorhandenen Laufzeitmodule behalten Vertrag, Versionierung und Fachverhalten.
Die vorhandene Greenfield-Deklaration `ALL` trägt die Bindung.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-vor-dem-bestand` (2) fordert den Abgleich
gegen bestehende legitime Pfade. `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (12, verkörpert) motiviert die
Kompositions- und Alias-Gegenproben samt Angabe der Typgrenze.

Alle berührten Sub-Areas sind GF.

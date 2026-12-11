# Verifikation zu slice-383 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done und Entscheidungen (Modul 11). Die Frage ist „Bauen wir es
richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-383`, Zweig `slice-383`, Startstand auf `main` `907164c25`; verifizierter Stand `81a69e7c5`.
Der Diff seit dem Startstand berührt allein `docs/` und `.claude/`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

**Eingangs-Kontext**

- slice-383 §1, §2 (DoD), §3 (Zuordnung, Summen, Kanten, R-5/R-6, Schnitt), §6.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1, Nr. 7, §Übergang, Folgepflicht (Planner).
- Review `2026-12-11-slice-383-review.md` (F-1 bis F-3 behoben); es wird nicht wiederholt.
- Entscheidung des Menschen vom 2026-12-11: Die Regel beim Start ersetzt die Angleichung der offenen Pläne.

---

## Eigene Läufe

| Lauf | Stand | Exit | Anmerkung |
|---|---|---|---|
| `make gates` | `81a69e7c5` | 0 | im Arbeitsbaum des Slice, ohne Änderung außer diesem Bericht |
| `make docs-check` | `81a69e7c5` + dieser Bericht | 0 | |
| Zählung im Quellsatz `referenzanwendung/src/durchstich/` | `81a69e7c5` | — | 90 Kotlin-Dateien, 71 Klassen mit `@Test`, 442 `@Test`, eine `@TestFactory`, 11 Ressourcen; gleich dem Startstand (Diff ohne `referenzanwendung/`) |
| Abgleich Tabelle gegen Quelle | `81a69e7c5` | — | `@Test` je Klasse der Zuordnungstabelle gleich der Zahl in der Quelldatei, für alle 71 Klassen; Spaltensummen U 151, I P 131, I A 6, I K 1, E 153, zusammen 442, gleich der Summentabelle |

Durchstiche: nicht gefahren und nicht verlangt; der Diff ändert keine Datei, die sie lesen
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Der Messlauf des
Implementers (Protokoll mit Exit 0 und 839 s, 65 s, 61 s für die drei Targets) stimmt mit den Zahlen in §3 überein; er
ist Messung, kein Closure-Beleg, wie die DoD selbst sagt.

## DoD-Konformität

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Zuordnung je Datei, Teilung je Methode, Summen mit Dauer | §3 Tabelle (71 Klassen), Teilung je Methode (30 Klassen), Hilfsklassen (19) mit nutzenden Klassen, Summentabelle, Messlauf | erfüllt; Zahlen gegen Quelle nachgezählt |
| Kanten und weitere Adapter | §3 Kanten 1–8; „Weitere Adapter: keine“ mit Begründung (Brokereingang im Speicher, Upgrade-Werkzeuge in `src/main/` der Referenzanwendung) | erfüllt |
| Regel nach Nr. 7 in `implement-slice.md` Schritt 12 | `.claude/commands/implement-slice.md` Schritt 12, Zusatz „In diesem Repo“ mit Herkunft, Durchsetzung und Auflösungs-Trigger | erfüllt; Wortlaut deckt Nr. 7 (E2E oder unumgestellter Adapterfall, als „Integration“ markiert) |
| R-5 `POL-E2E-019` | §3 R-5 (Unit nach Nr. 1 d)); slice-390 §3 und Start-Bedingung | erfüllt |
| R-6 Zuordnung und Meldung an den Architect | §3 R-6 a) bis c); Start-Bedingung von slice-395 | erfüllt |
| `make gates` grün | eigener Lauf oben | erfüllt |
| Review | `2026-12-11-slice-383-review.md` | erfüllt |
| Closure-Pflichten (Notiz, Register, Risiken, Paarungen) | — | offen, Sache der Closure (Auflagen unten) |

## Entscheidungs-Konformität

- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 und Nr. 7:**
  Zuordnung nach dem, was die Zusicherung bindet; die Regel gibt Nr. 7 wieder. Kein Widerspruch.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Folgepflicht (Planner):**
  Die ADR verlangt, dass offene Slices mit neuen Durchstich-Fällen §1 und §3 an Nr. 7 angleichen. Der Slice verlegt
  das auf den Start des jeweiligen Slice (Schritt 12, Plan vor Code); die Pläne bleiben bis dahin unverändert. Das ist
  die dokumentierte Entscheidung des Menschen und hält Nr. 7 vor dem ersten Code ein; kein Widerspruch zur
  Entscheidung, allein eine andere Zeit der Angleichung.
- **Folge-Slice-Schnitt:** slice-385 (`blf-policy`, 79 Fälle) und slice-392 bis slice-395 tragen je einen Liefer-Punkt
  „Unit-Fälle der Module“, „Kein Verlust beim Umzug“ und `make gates`; ihre Start-Bedingungen sind beobachtbar
  (slice-383 in `done/`, kein konkurrierender Slice im Modul, für slice-395 die Antwort auf R-6). Die Summe der fünf
  Schnitte (79 + 24 + 22 + 17 + 9 = 151) deckt die Unit-Fälle. Umsetzbar.

## Befunde

Keine blockierenden Befunde.

- LOW, ohne Auflage: Die Regel in Schritt 12 nennt §3, die Folgepflicht der ADR §1 und §3. Ein Slice, der neue Fälle
  plant, schreibt sie ohnehin in §3; die Abgrenzung in §1 folgt beim Start.

## Auflagen an die Closure

1. §6 Risiko 3 („Ein offener Plan … startet vor seiner Angleichung“) bekommt den Ausgang *entfallen*: Die Regel greift
   beim Start, vor dem ersten Code.
2. Die Closure-Notiz nennt die Summen je Stufe und die Regel beim Start (§5) und gibt den Fragen an den Architect
   (R-5 vor slice-390, R-6 vor slice-395) ihren Träger.

## Verdikt

**Bestanden.** Alle Liefer-Punkte der DoD sind belegt, `make gates` ist grün, kein Widerspruch zu
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
der Schnitt der Folge-Slices ist umsetzbar. Die Closure arbeitet die zwei Auflagen oben ab.

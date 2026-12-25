# Verifikations-Report: slice-805 — Weitere Beispiele und Schaubilder zur Komposition — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-805`, Zweig `slice-805`, Stand `9a6b17c44`, Diff gegen `main` ab `05a0aa6de`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-805` §1 bis §8, Code-Review vom 2026-12-25, Nacharbeit `55be8c0b6`
- Protokolle der Läufe des Implementers, Gate-Nachweis, vier gerenderte Bilder
- [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 c) und e),
  [SPEC-428](../../spec/specification.md#spec-428--initialisierung-und-abschalten),
  [SPEC-455](../../spec/specification.md#spec-455--observability-port),
  [SPEC-480](../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext),
  [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 5 bis 7
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Mandant und Access Tokens (C3, C4): sicherheitskritisch.** Die Beispiele laden zum Abschreiben ein. Lässt eines
  einen Mandanten zu, für den Principal oder Aussteller nicht gelten, übernimmt der Leser die Lücke.
- **Initialisieren und Behälter (C1, C2): korrektheitskritisch.** Nimmt die Anwendung vor `READY` Anfragen an oder
  schließt sie nicht, scheitern Aufrufe, oder Arbeit läuft weiter.
- **Telemetrie (C5): unkritisch.** Der Port verändert kein fachliches Ergebnis; ein Fehler kostet Signale.
- **Schaubilder und Text: unkritisch**, außer dem Hinweis, dass das Beispiel kein Token prüft. Er steht hervorgehoben
  vor dem Ausschnitt.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Beispiele | erfüllt | fünf Dateien, zehn Fälle grün, C1 bis C5 rot unter Mutation; kein Diff an Gradle-Dateien und an `src/main` |
| Schaubilder | erfüllt | beide mit heller Box; Bilder in heller und dunkler Umgebung liegen vor, die dunklen habe ich angesehen, sie zeigen den Text des Endstands. Das Werkzeug nennt erst §7 |
| Anleitung | erfüllt | Ausschnitte wörtlich, Link direkt davor; beide Stellen sprechen zuerst von der Komposition des Lesers; Überschriften unverändert, sieben gestrichene Zeilen ohne Verlust ersetzt |
| Satztabelle; jede Zelle in ihrer Stufe, rot unter ihrer Mutation | erfüllt | siehe „Mutationen“ |
| `@spec` und Matrix ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) | erfüllt auf `9a6b17c44` | 0 Befunde; nach dem Einmischen von `main` neu zu erzeugen |
| Gültige Stempel der Integrations- und Generator-Einheiten | erfüllt | `make stempel-check` im Gate-Lauf nennt keine |
| E2E an der Closure ([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)) | offen | der Diff ändert `referenzanwendung/`, beide Targets sind fällig |
| `make gates` | erfüllt auf `9a6b17c44` | der Nachweis nennt den Commit, sein Baum ist der des Commits; auf `main` offen |
| Review | erfüllt | frei; F-1 bis F-9 sind auf dem Stand umgesetzt |
| Closure-Notiz, Register, Ausgang der drei Risiken | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der nächsten Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | §3 sagt „20 von 20 rot“ ohne Stand. 18 davon liefen vor `55be8c0b6`. Die davon berührten habe ich auf dem Endstand wiederholt, alle rot; die Aussage stimmt | Plan §3, „Mutationen“ | Plan | ja, Tabelle unten | Beleg ohne Stand |

Einen Fehler in Code oder Anleitung habe ich nicht gefunden.

**Vorschlag zu V-1**, erster Satz des Absatzes: „gelaufen am 2026-12-25 in Wegwerfkopien, JDK 21; die 18 ersten vor der
Nacharbeit zum Review, die davon berührten in der Verifikation erneut.“

## Mutationen

**Berührt durch `55be8c0b6`** sind die drei übrigen Mutationen zu C4, weil sich `kontext` geändert hat, und zu C2
„`shutdown` fehlt“, weil ein Fall hinzukam. `Initialisierung.kt`, `Behaelter.kt`, `Mandantenbindung.kt` und
`Telemetrie.kt` sind unverändert; an den Fällen dazu kam nur etwas hinzu. Die übrigen 14 gelten deshalb weiter.

**Eigene Läufe** in einer Wegwerfkopie von `9a6b17c44`, JDK 21, `KompositionsbeispieleTest`; unverändert sind zehn Fälle
grün.

| Datei | Mutation | Rot |
|---|---|---|
| `Anmeldung.kt` | Bindung vor den Berechtigungen geprüft | 1, zwei fremde Einträge erfasst |
| `Anmeldung.kt` | Berechtigungsclaim falschen Typs gilt als leer | 1 |
| `Anmeldung.kt` | Element falschen Typs fällt weg | 1 |
| `Anmeldung.kt` | Bindung des Mandanten aus dem Token entfällt | 1 |
| `Anmeldung.kt` | erster von mehreren Mandanten (Plan) | 1 |
| `Anmeldung.kt` | `scope` still übernommen (Plan) | 1 |
| `Anmeldung.kt` | `iat` vor `auth_time` (Plan) | 1 |
| `Behaelter.kt` | `shutdown` nur bei `READY` (Plan) | 1, allein der neue Fall |
| `Behaelter.kt` | `shutdown` fehlt (Plan) | 2 |
| `Mandantenbindung.kt` | Bindung an die Anmeldung fehlt (Plan) | 1 |
| `Mandantenbindung.kt` | Aussteller ohne Angabe gilt (Plan) | 1 |
| `Mandantenbindung.kt` | Abweisung am Aussteller erfasst, aber nicht geworfen | 3 |
| `Telemetrie.kt` | Puffer ohne Grenze | 1 |
| `Telemetrie.kt` | ältestes Signal weicht statt des neuen | 1 |
| `Telemetrie.kt` | Signal verlässt den Puffer vor dem Senden | 1 |
| `Initialisierung.kt` | Annahme vor `initialize` (Plan) | 2 |

Alle 16 sind rot, jede mit einer Meldung, die zu ihr passt.

## Anleitung

- **Ausschnitte:** Alle 13 Ausschnitte der Seite, die aus einer Beispieldatei stammen, stehen wörtlich und
  zusammenhängend in der direkt davor verlinkten Datei; verglichen per Skript nach Abzug der gemeinsamen Einrückung. Die
  fünf neuen haben 15 bis 19 Zeilen.
- **Inhalt:** Im Text des Diffs steht kein Baustand, keine Planung, keine Chronik und keine Kennung aus Spezifikation,
  Lastenheft, ADR oder Slice; die ganze Seite nennt keine solche Kennung.
- **Beispiel zu Access Tokens:** Der Mandant kommt allein aus dem benannten Claim. Die Prüfung des Berechtigungsclaims
  steht vor der Bindung, wie
  [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 e) es verlangt. Die Abweichung
  im Code (`ACCESS_DENIED` statt `TOKEN_REJECTED`) nennt der Text.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make process-proof-check`, `make test`, `make contract-test`, `make spec-abdeckung` (Implementer) | `1ec8346e6` | Protokolle gelesen, bestanden; gefahren sind die zwei Einheiten der Referenzanwendung, ihre Hashes stehen in den Stempeln. Danach kommen allein Matrix und Stempel |
| `make gates` (Implementer) | `9a6b17c44` | Protokoll und Nachweis gelesen, bestanden |
| `KompositionsbeispieleTest` unverändert und mit 16 Mutationen | `9a6b17c44` | wie oben |
| `make gates`, Integration, E2E | — | von mir nicht gefahren |

## Verdikt

**Frei: ja.** Das Urteil gilt ohne E2E; beide Targets gehören zur Closure.

## Ausstehend für die Closure

- `main` einmischen: Dort liegt inzwischen `slice-762`. Allein die Matrix steht im Konflikt; Matrix und Stempel neu
  erzeugen, `make stempel-check` ansehen, `make gates` fahren.
- Danach `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für `main`; §7 nennt je Target
  Exit und Commit.
- §6: Ausgang der drei Risiken. §7: Lerneintrag und Werkzeug der Schaubilder. Register fortschreiben.
- V-1 im Plan.

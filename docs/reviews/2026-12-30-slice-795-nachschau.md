# Review-Report: slice-795 — Nachschau 2026-12-30

**Review-Art:** Unabhängige Nachschau der Korrekturen zu F-1 bis F-3 des Code-Reviews.

**Gegenstand:** slice-795 auf Basis von main `99eba2592`, vom Erstbericht bis einschließlich
„Stempel der Referenzanwendung nach Signalaufzeichnung übernehmen“. Der geprüfte Lieferbaum
`0947dc97ade32779daf124d3388a2e8b4d66d454` liegt als eigener Archivabzug vor.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Erstbericht zu slice-795 mit F-1 bis F-3, Plan §3 L2 und L6, N-3 aus der Plannachschau zu slice-168
  und F-3 des Code-Reviews zu slice-636 zur Kapazität des Signalpuffers.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), ARC-061 und ARC-062,
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
  AGENTS.md §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 18 bis 22.
- Suche in der Spezifikation nach `PSEUDO-E2E-001`, `PSEUDO-E2E-009`, `PSEUDO-E2E-020`, `destroyedAt`,
  `REKEY_VAULT`, `PSEUDONYM_QUERY`, `Payload-Scanner`, `ObservabilityPort`, `SpanStart` und `gauge`.
  Gelesen wurden insbesondere SPEC-235 Nr. 5 und 7, SPEC-236 Nr. 7, SPEC-239 Nr. 7 b), SPEC-241 Nr. 3,
  SPEC-242 Einleitung und Szenarien, SPEC-253 Nr. 6 und SPEC-455.

## Ausgang je Befund

| ID | Ausgang | Abgleich |
|---|---|---|
| F-1 | geschlossen | Mit der Instanz, deren Schlüsselsicht die Vernichtung meldet, prüft die Schleife für jedes der 501 Objekte die eine erwartete Kennung aus der Gleichheitsabfrage und den Klartext aus der Rückführung. |
| F-2 | geschlossen | Der stabile Wechsel nutzt ab der ersten Anlage einen vorgegebenen Tokenstrom. Der Scanner prüft die Formen beider Stände, Klartexte und Bytefolgen in den jeweiligen Ausgaben, darunter das Suchereignis, sowie die Ausnahmeausgaben bei den Konflikten. |
| F-3 | geschlossen | Am geänderten Wechselfall steht allein die Szenariokennung PSEUDO-E2E-009 mit dem Zusatz „stabil“. Die Einzelzeilen der Matrix trennen sie vom eigenen Fall mit PSEUDO-E2E-001. Beide Summen für PSEUDO-E2E-001 sind von zwei auf einen E2E-Fall gesunken. |

## Unabhängige Abgleiche

**Lesepunkte und Scanner.** Auf dem Baum `dce8c92d131c50345b0372109c08d7537f773ff0` war der Patch der
ersten Gegenprobe anwendbar. Die vier XML-Berichte weisen 26 bestandene Kontrollen und ausschließlich die 13
erwarteten Fehlschläge aus. `F1destroy` liefert erst nach der Vernichtungsmeldung eine leere Treffermenge.
`F2audit` und `F2clear` werden im Suchereignis in `public.blf_audit` erkannt, `F2log` in den Ausgaben.
Der Abgleich für F-3 erfasst den KDoc der geänderten Methode und die zugeordneten Matrixzeilen.

**Puffergrenze.** Der in der Nachschau geprüfte Quellbaum `051b5e51c2463bf7b1d28bdc9eae2c4b1848908e`
enthält `PseudonymSignals.kt`. Die Erfassung sieht Logeinträge, Zähler, Verteilungen, den Spanbeginn und
das Ergebnis vor Übergabe an den Adapter. Sie erfasst die Namen der Momentwerte bei der Anmeldung und die
einzelnen Messwerte bei jedem Abruf. Die bestehende Prüffrage zum ausgelieferten Zähler der Rückführung
verwendet weiter den Empfänger. Für die Suche nach Klartext und Formen lesen beide Wechselvarianten die
vollständige Eingabe am Port. Die Puffergrenze des gebundenen Adapters bleibt gemäß SPEC-455 Nr. 4 bestehen.

**Gegenprobe auf dem Lieferstand.** Der Patch mit SHA-256
`005c11a5b9fa4691a6720fb5c7118d0d067829a59518e24571b1bacbda6d2e15` ist auf Quell- und Lieferbaum
anwendbar. Während derselben Gleichheitsabfrage enden zwanzig harmlose Spans, dann gibt jeder der sieben
Fälle die tatsächliche D1-Form unter `mac-2` auf genau einem Weg preis. `LateSpan` trifft das Spanattribut,
`LateEnd` das Ergebnis, `LateCount` den Zähler, `LateDistribution` die Verteilung und `LateLog` den Logeintrag.
`LateGauge` trifft die Attribute des 21. Messwerts eines Abrufs, `LateGaugeName` den Namen einer Anmeldung
ohne Messwerte. Die Prüfung nach dem Export findet die Form beim Empfänger jeweils nicht. Die XML-Berichte
weisen in allen sieben Fällen „Geschützter Wert in Ausgaben“ in `checkPayload` über `checkRotation` aus.

Die vier Berichte aus `red6` wurden unabhängig mit der Methodenmenge des Patches abgeglichen. Von 46 Fällen
bestanden alle 26 Kontrollen. Genau die 20 Varianten schlugen fehl, darunter erneut die 13 der ersten Probe.
Keine Fehler und keine übersprungenen Tests. Der gefilterte Lauf von `make e2e-embedded` endete wie erwartet
mit Exit 2. Der frühere Aufbau mit mehrfach erzeugter Testmethode liefert keinen Nachweis.

**Gates.** Das vorgelegte Protokoll von `make gates` endet mit Exit 0. Die Hashes der beiden frisch
gelaufenen Testeinheiten der Referenzanwendung auf JDK 21 und 25 stimmen mit dem Lieferbaum überein,
ebenso die separat nachgerechnete Prüfsumme der Messdatei. Nur diese drei Stempeldateien unterscheiden
den Lieferbaum vom geprüften Quellbaum. `git diff --check` blieb ohne Befund.

## Findings

Keine offenen oder neuen Befunde im Umfang der Nachschau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich/` · Wechselfälle, Scanner, Signalaufzeichnung und Fixture | geprüft, ohne Befund |
| `blf/ports/` und `blf/testing/` · Portsignaturen und gebundener Adapter als Kontext | geprüft, ohne Befund |
| `docs/plan/planning/` · Dateitabelle und L6 | geprüft, ohne Befund |
| `docs/developer/` · Szenariozuordnung und Summen | geprüft, ohne Befund |
| `harness/` · Zeile von `make e2e-embedded` | geprüft, ohne Befund |
| `harness/sensors/` · Beschreibung von Wechsel und Signalen | geprüft, ohne Befund |
| `stempel/` · Abgleich mit den übergebenen Laufbelegen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die Klassen des Erstberichts bleiben für die Closure erhalten.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** An den Verifier im getrennten Kontext. Die gefilterten E2E-Gegenproben belegen die
Empfindlichkeit der Fälle. Die vollständigen Läufe auf dem Integrationsstand folgen nach SPEC-542
Anm. 10 Nr. 6 und 7 an der Closure.

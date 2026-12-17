# Verifikation zu Slice 492 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-492`, Basis `d7d9c0759`, Prüfstand `94f3f3852` (Diff `d7d9c0759..94f3f3852`, Zweig
`slice-492`).

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan slice-492 §1 bis §8 (DoD, Datei-Tabelle und Zuordnungstabelle in §3, Grenze in §4, Risiko in §6,
  Mengenvergleich und Gesamtabgleich in §7).
- [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 (sechs Klassen, Trägerform);
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Die eingecheckte Matrix `docs/developer/spec-abdeckung.md` (Block „Ohne Nachweis“), `spec/specification.md`,
  `harness/README.md` §Sensors, `.d-check.yml`, Roadmap „Nächste Wellen“.
- Die Zuordnungstabellen von slice-490 und slice-491 (beide in `done/`).
- Die 22 angepassten Träger (slice-078, slice-168, slice-279, slice-280, slice-303, slice-317, slice-350, slice-462,
  slice-501 bis slice-503, slice-505 bis slice-514, slice-516) und die zwei neuen (slice-521, slice-522).
- Produktcode unter `src/main` für die zwei Stellen der Klasse Test und Stichproben der Klasse Produkt.
- `AGENTS.md` §3.3, §4 und §6.

**Selbst gefahrene Sensoren:**

- Prüfskript `v492-check.py` im Scratchpad des Laufs (nicht eingecheckt): liest „Ohne Nachweis“ selbst aus der
  Matrix, vergleicht die Stellen ab `SPEC-200` mit der ersten Spalte der Tabelle in beide Richtungen, sucht Dubletten
  und Stellen unter `SPEC-200`, vergleicht die ganze Liste mit der Vereinigung der Tabellen von slice-490, slice-491
  und slice-492 und prüft je Zeile Klasse und Trägerform: Slice-Link auflösbar, Kennung in Bezug oder Berührten
  Spec-Stellen und in der DoD (wörtlich oder über eine DoD-Zeile, die „jede Stelle aus **Berührte Spec-Stellen**“
  bzw. „jede Position aus **Bezug**“ annimmt); Gate-Target in der Tabelle von §Sensors; Zurückgezogen als Überschrift
  der Spezifikation. Ergebnis: 155 Stellen ab `SPEC-200` in der Matrix, 155 Zeilen, Differenz in beide Richtungen
  leer, keine Dublette, keine Stelle unter `SPEC-200`, Reihenfolge wie die Matrix; Produkt 148, Test 2, Verfahren 2,
  Gate 1, Spec-Lücke 1, Zurückgezogen 1; 24 Träger-Slices; 0 Befunde der Trägerform. Gesamtabgleich: 488 Positionen
  unter „Ohne Nachweis“, 185 + 148 + 155 = 488 Tabellenzeilen, beide Differenzen leer, keine Dublette über die drei
  Tabellen.
- Gegenprobe des Skripts an Kopien des Prüfstands mit Mutationen (Zeile gelöscht, Dublette, Gate-Target verfälscht,
  Kennung aus der DoD von slice-350 entfernt, Kennung aus dem Kopf von slice-078 entfernt): jede Mutation ergab ihren
  Befund.
- Die Befehle aus §7 (Mengenvergleich und Gesamtabgleich) nachgefahren: `comm -3` 0 und `uniq -d` 0 in beiden.
- `git diff --name-status d7d9c0759..94f3f3852`: 25 Dateien (23 geändert, 2 neu), alle unter `docs/plan/planning/`;
  `git diff --quiet` über `docs/developer/spec-abdeckung.md` und `spec/` ohne Änderung.
- `make stempel-check` ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel genannt.
- `git merge-tree` zwischen `slice-350` und `slice-492` (zu F-1).

Nicht selbst gefahren: `make test && make spec-abdeckung` (die Startmessung in §7). Der Prüfstand ändert die Matrix
nicht, und der Mengenvergleich hier läuft gegen die eingecheckte Matrix; ob sie auf `d7d9c0759` aktuell ist, belegt
die Startmessung des Implementers und an der Closure `make gates`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der Diff ändert Kopf und DoD von slice-350, das parallel in eigenem Zweig und Arbeitsbaum in Arbeit ist. Beide Zweige ändern dieselbe Datei; ein Merge ergibt einen Inhaltskonflikt. Inhaltlich führt slice-350 `SPEC-538` auf seinem Zweig schon in Berührten Spec-Stellen. | `AGENTS.md` §6 (ein Slice gehört einem Implementer-Lauf) | slice-350 · „`SPEC-537` (bedingt) · `SPEC-538` (Ziel je Modul) · `SPEC-539` (Untergrenzen).“ | ja — `git merge-tree --write-tree slice-350 slice-492` meldet KONFLIKT in der Plan-Datei von slice-350 | Annahme in einem Plan, den ein paralleler Lauf hält |
| F-2 | INFO | Der Grund zu `SPEC-500` sagt, jede genannte Kennung stehe im Testkit `blf-testing`. `SRC-CT-01` bis `SRC-CT-05` stehen in `iam/testing/open-iam-testing` (`IdentitySourceContract`); slice-521 §3 nennt dieses Modul nicht. Die Klasse Test trägt trotzdem: Alle Fälle sind in `src/main` gebaut. | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 a) | slice-492 §3 · „jede genannte Kennung steht im Testkit unter `src/main` (`blf-testing`)“ | ja — `grep -rl '"SRC-CT-01"' --include=*.kt` trifft allein `open-iam-testing` | Ort des gebauten Pfads im Grund ungenau |
| F-3 | INFO | `SPEC-204` (Usability) mischt Handlung und Bau: Nr. 1 und Nr. 3 sind Protokolle externer Entwickler im Release-Nachweis, Nr. 2 ist das ungebaute Target `make usability-check`. Die Zeile führt die Stelle als Produkt an slice-513, dessen DoD einen Fall mit Tag verlangt, der „ihren Wortlaut prüft“. Ein Fall kann nur Nr. 2 prüfen; dasselbe gilt für die Freigabe-Rollen in `SPEC-202`. | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 b) und e) | slice-492 §3 · „Eine Usability-Prüfung gibt es nicht.“ | nein — Urteil am Wortlaut; die Matrix liest keine Klasse | Stelle aus Handlung und Bau in einer Klasse |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Liefer-Punkt 1: Mengenvergleich Matrix ↔ Tabelle ab `SPEC-200`, beide Richtungen, Dubletten, keine Stelle unter `SPEC-200` | geprüft (Skript, alle 155), ohne Befund |
| Liefer-Punkt 1: Form der Zeile (Stelle, Klasse, Träger, Grund) | geprüft, ohne Befund — jede Zeile hat vier Zellen und eine der sechs Klassen |
| Liefer-Punkt 2: Annahme durch die 24 Träger-Slices | geprüft (Skript, keine Stichprobe), ohne Befund. slice-078, slice-168, slice-279, slice-280, slice-303, slice-317, slice-350, slice-462 und slice-516 nennen die Kennung in der DoD; slice-501 bis slice-503, slice-505 bis slice-514 nehmen über „jede Stelle aus **Berührte Spec-Stellen**“, slice-521 und slice-522 über „jede Position aus **Bezug**“ an |
| Liefer-Punkt 2: Gate (`SPEC-539`) | geprüft, ohne Befund — `make coverage-check` steht in der Gate-Tabelle von §Sensors |
| Liefer-Punkt 2: Verfahren (`SPEC-250`, `SPEC-251`) | geprüft, ohne Befund — `SPEC-250` trägt den Absatz „**Bestätigung der Einordnung:**“; `SPEC-202` Nr. 10 schreibt vor: „Der Security Owner prüft im Release-Nachweis den Abgleich (SPEC-251)“ |
| Liefer-Punkt 2: Spec-Lücke (`SPEC-280`) | geprüft, ohne Befund — slice-516 §1 nennt den fehlenden Satz („Es fehlt der Satz, wer das hält“) und nimmt die Stelle in Berührten Spec-Stellen und DoD an; `.d-check.yml` führt kein Modul, das die Vollständigkeit der Tabelle prüft |
| Liefer-Punkt 2: Zurückgezogen (`SPEC-297`) | geprüft, ohne Befund — die Spezifikation trägt die Überschrift „SPEC-297 — zurückgezogen“; die Zeile nennt den Status mit Link, keinen Träger, und kein Träger sagt das Verlassen der Matrix zu |
| Klasse Test inhaltlich: `SPEC-214` | geprüft, gebaut in `src/main`: `ProcessKernel.MAX_ATTEMPTS = 8` (`MAX_RECALC_ATTEMPTS`), `STEP_TIMEOUT` 300 s (`ORDER_LEASE_DURATION`) als Lease ohne `timeoutPolicy`, Backoff nach `PROVISIONING_BACKOFF` bis 300 s, Übergang nach `FAILED` bei erschöpften Versuchen; `RulePackage` liest `retryPolicy` und `timeoutPolicy`; `ProcessWaitingSteps` nimmt die Frist aus `WaitForEvent.timeoutSeconds` bzw. `WaitForTimer.durationSeconds`, Fristablauf beim Warten auf ein Ereignis führt nach `FAILED` |
| Klasse Test inhaltlich: `SPEC-500` | geprüft, gebaut in `src/main`: alle 29 Fallkennungen (`SPV-CT`, `LKP-CT`, `CKP-CT`, `SRP-CT`, `VLT-CT`, `SRC-CT`, `DLA-CT`, `DMA-CT`, `CLK-CT`) stehen in Testkit-Klassen unter `src/main`, jede Vertragsklasse hat einen Aufrufer unter `src/test`; `Clock` ist in `blf-api` deklariert. Zum Ort siehe F-2 |
| Klasse Produkt: Stichprobe slice-522 | geprüft, ohne Befund — `AuditQueryPort`, `RecalculationJobPort` und `FrameworkLifecycle` haben in `src/main` nur Deklaration und Testkit, keine Umsetzung; `ARCHIVE_PAGE_SIZE` und `FRAMEWORK_SHUTDOWN_TIMEOUT` kommen im Hauptcode nicht vor |
| Liefer-Punkt 3: Gesamtabgleich | geprüft (Skript und Befehle aus §7), ohne Befund — 488 Positionen, 185 + 148 + 155 Zeilen, beide Differenzen leer, keine Dublette |
| Neue Träger slice-521 und slice-522 | geprüft, ohne Befund — per Vorlage angelegt, `Welle:` `wave-014-nachtraege-am-kern`, die unter „Nächste Wellen“ steht; zwei neue Dateien bei der Grenze 15 aus §4; kein Platzhalter |
| Ausschlüsse §1 | geprüft, ohne Befund — kein Code, keine Fälle, kein `spec/`, keine Matrix, keine neue Welle, Roadmap unverändert |
| Plan gegen Diff: Datei-Tabelle §3 | 1 Plan + 22 bestehende + 2 neue = 25 Dateien, deckungsgleich mit dem Diff |
| §7: Befehl und Ergebnis | geprüft, ohne Befund — Startmessung, Mengenvergleich und Gesamtabgleich mit Befehl und Ergebnis; die Klassenzahlen stimmen mit den nachgezählten |
| §6: Ausgang je Risiko | geprüft, ohne Befund — das eine Risiko trägt „entfallen“ mit Grund |
| DoD-Zeilen gegen „Ausdrücklich NICHT“ und Grenzen der Vorgänger | geprüft, ohne Befund — keine Zeile sagt zu, was §1 ausschließt; die Zusage, die in der Verifikation von slice-491 nicht einlösbar war (zurückgezogene Stelle verlässt die Matrix), kehrt in keinem geänderten oder neuen Träger wieder |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Annahme in einem Plan, den ein paralleler Lauf hält · Ort des gebauten Pfads im
Grund ungenau · Stelle aus Handlung und Bau in einer Klasse

## Verdikt je DoD-Punkt

| DoD-Punkt | Verdikt |
|---|---|
| Liefer-Punkt 1 (Tabelle je Stelle, Klasse, Träger, Grund; Zurückgezogen nennt den Status) | bestätigt; Mengenvergleich selbst nachgemessen |
| Liefer-Punkt 2 (Annahme durch die Träger, neue Träger, Welle, Spec-Lücke, Gate, Verfahren) | bestätigt für alle 155 Zeilen; F-1 betrifft den Merge, nicht die Annahme |
| Liefer-Punkt 3 (Gesamtabgleich in beide Richtungen leer, §7 nennt Befehl und Ergebnis) | bestätigt; 488 Positionen selbst abgeglichen |
| `make stempel-check` ohne ungültigen Integrationsstempel | auf dem Prüfstand bestätigt; an der Closure erneut |
| E2E nach `SPEC-542` Anm. 10 Nr. 7 | entfällt — der Diff ändert allein Planungsdokumente, keinen Auslöser |
| `make gates` grün | Closure |
| Review-Report | Closure (Reviewer-Lauf parallel) |
| Closure-Notiz, Register, Risiko-Ausgang, drei Paarungen | Closure; der Risiko-Ausgang aus §6 liegt schon vor |

## Verdikt

**Merge-blockierend:** nein. F-1 ist ein Merge-Konflikt mit einem parallelen Lauf, kein Fehler der Zuordnung; wer
als Zweiter nach `main` geht, löst ihn so, dass `SPEC-538` in Kopf und DoD von slice-350 stehen bleibt. F-2 und F-3
ändern keine Klasse und keinen Träger.

**Übergabe:** an den Planner. Plan-vs-Code-Diff: keine Abweichung; die Datei-Tabelle deckt den Diff, die Ausschlüsse
halten.

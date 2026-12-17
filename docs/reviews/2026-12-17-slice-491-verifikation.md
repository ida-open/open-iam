# Verifikation zu Slice 491 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-491`, Basis `e1bb8d1f4`, Prüfstand `44f9d95d6` (Diff `e1bb8d1f4..44f9d95d6`, Zweig
`slice-491`).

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

- Plan slice-491 §1 bis §8 (DoD, Datei-Tabelle und Zuordnungstabelle in §3, Grenze in §4, Risiko in §6,
  Mengenvergleich in §7).
- [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 (sechs Klassen, Trägerform);
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Die eingecheckte Matrix `docs/developer/spec-abdeckung.md` (Block „Ohne Nachweis“), `spec/specification.md`,
  `tools/repo/spec-abdeckung.sh` (Kopf), `harness/README.md` §Sensors, Roadmap „Nächste Wellen“.
- Die zwölf angepassten Träger (slice-247, slice-290, slice-303, slice-501 bis slice-504, slice-510 bis slice-514) und
  die vier neuen (slice-515 bis slice-518).
- Produktcode unter `src/main` für die zehn Stellen der Klasse Test.
- `AGENTS.md` §3.3, §4 und §6.

**Selbst gefahrene Sensoren:**

- Prüfskript `v491-check.py` im Scratchpad des Laufs (nicht eingecheckt): liest die Stellen `SPEC-001` bis `SPEC-199`
  unter „Ohne Nachweis“ selbst aus der Matrix, vergleicht sie mit der ersten Spalte der Tabelle in beide Richtungen,
  sucht Dubletten und Stellen ab `SPEC-200`, prüft je Zeile Klasse und Trägerform: Slice-Link auflösbar, Kennung in
  Bezug oder Berührten Spec-Stellen und in der DoD (wörtlich oder über eine DoD-Zeile, die „jede Stelle aus
  **Berührte Spec-Stellen**“ bzw. „jede Position aus **Bezug**“ annimmt); Gate-Target in der Tabelle von §Sensors;
  Verfahren-Datei vorhanden. Ergebnis: 148 Stellen in der Matrix, 148 Zeilen, Differenz in beide Richtungen leer,
  keine Dublette, keine Stelle ab `SPEC-200`, Reihenfolge wie die Matrix; Test 10, Produkt 126, Gate 7, Verfahren 2,
  Spec-Lücke 2, Zurückgezogen 1; 0 Befunde der Trägerform.
- Gegenprobe des Skripts an einer Kopie des Prüfstands mit fünf Mutationen (Zeile gelöscht, Dublette, Gate-Target
  verfälscht, Kennung aus der DoD eines Trägers entfernt, Kennung aus Berührten Spec-Stellen entfernt): jede
  Mutation ergab ihren Befund.
- `git diff --stat e1bb8d1f4..44f9d95d6`: 17 Dateien, alle unter `docs/plan/planning/`; Code, Fälle, `spec/` und
  Matrix ohne Änderung.
- `make stempel-check` ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel genannt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der neue Träger slice-516 sagt in der DoD zu, dass eine zurückgezogene Stelle die Matrix unter „Ohne Nachweis“ verlässt. Der Erzeuger führt dort jede `SPEC-<NNN>` außer den Festlegungen eines Werkzeugs, und die Matrix liest keine Klasse; `SPEC-046`, in §3 als Zurückgezogen geführt, steht unter „Ohne Nachweis“ (Matrix Zeile 928). | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 („Die Matrix führt keine dieser Klassen und liest keine Zuordnung“) | slice-516 §2 · „Eine zurückgezogene Stelle steht in der mit `make spec-abdeckung` neu erzeugten Matrix nicht mehr unter ‚Ohne Nachweis‘.“ | ja — `grep -n 'SPEC-046\]' docs/developer/spec-abdeckung.md`; Kopf von `tools/repo/spec-abdeckung.sh` („Ohne Nachweis fuehrt jede SPEC-<NNN> ausser denen der Tabelle in §7“) | DoD-Zusage, die kein Werkzeug einlösen kann |
| F-2 | INFO | `SPEC-013` nennt den Code `CONNECTOR_RETRYABLE`. Der Produktpfad führt die Klasse `ErrorClass.RETRYABLE`, den Zustand `RETRYABLE` und nach erschöpften Wiederholungen `QUARANTINED` mit `RETRIES_EXHAUSTED`; als gespeicherten Code gibt es allein `CONNECTOR_PERMANENT_FAILURE`. Die Wirkungsspalte ist gebaut, die Klasse Test trägt. Der Grund in §3 nennt die Abweichung nicht; slice-515 §6 führt sie als Risiko mit Weg zum Architect. | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 a) | `OrderStateMachine.kt` · `ErrorClass.RETRYABLE ->` / `quarantine(order, RETRIES_EXHAUSTED, null)` | ja — `grep -rn CONNECTOR_RETRYABLE --include=*.kt` trifft keinen Hauptcode | Code-Name der Spezifikation ohne Entsprechung im Produktpfad |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Liefer-Punkt 1: Mengenvergleich Matrix ↔ Tabelle, beide Richtungen, Dubletten, keine Stelle ab `SPEC-200` | geprüft (Skript, alle 148), ohne Befund |
| Liefer-Punkt 1: §7 nennt Befehl und Ergebnis | geprüft, ohne Befund — Befehl mit `comm -3` und `uniq -d`, Ergebnis 0 und 0, Klassenzahlen gleich den nachgezählten |
| Liefer-Punkt 2: Annahme durch die 16 Träger-Slices | geprüft (Skript, keine Stichprobe), ohne Befund. slice-247, slice-290, slice-303, slice-516 und slice-517 nennen die Kennung in der DoD; die übrigen nehmen über „jede Stelle aus **Berührte Spec-Stellen**“ bzw. „jede Position aus **Bezug**“ an |
| Liefer-Punkt 2: `Welle:` der vier neuen Slices | geprüft, ohne Befund — `wave-014-nachtraege-am-kern` (slice-515, slice-516), `wave-005-iam` (slice-517) und `wave-007-kompositionen` (slice-518) stehen unter „Nächste Wellen“ |
| Liefer-Punkt 2: Grenze in §4 | geprüft, ohne Befund — vier neue Träger-Dateien bei der Grenze 15 |
| Liefer-Punkt 2: Gate (`SPEC-061`, `SPEC-076`, `SPEC-077`, `SPEC-080`, `SPEC-178` bis `SPEC-180`) | geprüft, ohne Befund — `make architecture-check` und `make solid-check` stehen in der Gate-Tabelle von §Sensors; `tools/repo/solid/detekt.yml` führt `allowedComplexity: 15`, `allowedLines: 60` und `600`. Der Teil d) von `SPEC-076` hat mit slice-075 einen Träger, der ihn in Berührten Spec-Stellen und DoD annimmt |
| Liefer-Punkt 2: Verfahren (`SPEC-035`, `SPEC-136`) | geprüft, ohne Befund — `.harness/skills/reviewer.md` §Klassifikation führt „Regel, die kein Gate hält“; `AGENTS.md` §4 führt „Kein Target nennen, das im Makefile nicht existiert“ |
| Liefer-Punkt 3: Spec-Lücke (`SPEC-021`, `SPEC-075`) | geprüft, ohne Befund — `SPEC-021` ist eine Tabellenzeile „Interner Command“ ohne weiteren Satz, `SPEC-075` nennt keine Ablage der Records; beide Zeilen nennen den fehlenden Satz, slice-516 §1 ebenso |
| Liefer-Punkt 3: Zurückgezogen (`SPEC-046`) | geprüft, ohne Befund — die Zeile der Spezifikation trägt „Keine eigene Festlegung; maßgeblich ist SPEC-012“; die Tabelle zitiert diesen Status mit Link und nennt keinen Träger. Das Wort „zurückgezogen“ steht dort nicht; der Status sagt dasselbe wie Nr. 4 f) |
| Klasse Test inhaltlich (zehn Stellen) | geprüft, gebaut in `src/main`: `SPEC-003` `EventDraft` (`blf-api`) und `OutboxEventWriter` mit `tenantId`; `SPEC-007` `MAX_RECALC_ATTEMPTS = 8` und `recoverExhausted` in `RecalculationRunner`; `SPEC-010` `checkObjectWriteValues` wirft `SCHEMA_VALIDATION_FAILED` mit Pfad und Befund ohne Wert; `SPEC-013` siehe F-2; `SPEC-020` `OBJECT_CHANGED = "ObjectChanged.v2"`, Schlüssel ist die Objektkennung; `SPEC-032` `RulePackageCatalog` und `ModelViolations`; `SPEC-044` und `SPEC-045` `PackageApprovals` (`blf-catalog`), `RuleStands`; `SPEC-133` `KeycloakTarget`, verdrahtet in `Basiskomposition`. `SPEC-078` legt die Form der Vertragsfälle selbst fest; ihr Ort ist das Testkit (`ContractCases`, `ArchiveContracts`), also ist hier das Testkit der gebaute Gegenstand und Test die richtige Klasse |
| Klasse Produkt: Stichprobe „kein Hauptcode“ | geprüft, ohne Befund — `blf-observability-otel`, `blf-security-oidc`, `open-iam-connector-scim`, `-ldap`, `-jdbc`, `open-iam-governance`, `blf-bom` und `open-iam-bom` haben keine Kotlin-Datei unter `src/main`; `AuditRetention` ist ein Interface ohne Umsetzung; `KeycloakTarget.PAGE_SIZE = 100` mit `first=0` |
| Ausschlüsse §1 | geprüft, ohne Befund — kein Code, keine Fälle, kein `spec/`, keine Matrix von Hand, keine neue Welle, keine Roadmap-Änderung |
| Plan gegen Diff: Datei-Tabelle §3 | 1 Plan + 12 bestehende + 4 neue = 17 Dateien, deckungsgleich mit dem Diff |
| §6: Ausgang je Risiko | geprüft, ohne Befund — das eine Risiko trägt „entfallen“ mit Grund |
| DoD-Zeilen gegen „Ausdrücklich NICHT“ und Grenzen der Vorgänger | ohne Befund an der DoD von slice-491; an der DoD eines neuen Trägers siehe F-1 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** DoD-Zusage, die kein Werkzeug einlösen kann · Code-Name der Spezifikation ohne
Entsprechung im Produktpfad

## Verdikt je DoD-Punkt

| DoD-Punkt | Verdikt |
|---|---|
| Liefer-Punkt 1 (Tabelle, Mengenvergleich, §7) | bestätigt; Mengenvergleich selbst nachgemessen |
| Liefer-Punkt 2 (Annahme durch die Träger, Welle, Gate, Verfahren) | bestätigt für alle 148 Zeilen; die DoD des neuen Trägers slice-516 enthält eine nicht einlösbare Zusage (F-1) |
| Liefer-Punkt 3 (Spec-Lücke nennt den Satz, Zurückgezogen nennt den Status) | bestätigt |
| `make stempel-check` ohne ungültigen Integrationsstempel | auf dem Prüfstand bestätigt; an der Closure erneut |
| E2E nach `SPEC-542` Anm. 10 Nr. 7 | entfällt — der Diff ändert allein Planungsdokumente, keinen Auslöser |
| `make gates` grün | Closure |
| Review-Report | Closure (Reviewer-Lauf parallel) |
| Closure-Notiz, Register, Risiko-Ausgang, drei Paarungen | Closure; der Risiko-Ausgang aus §6 liegt schon vor |

## Verdikt

**Merge-blockierend:** ja — F-1 betrifft eine Datei aus diesem Diff. slice-516 könnte im Fall „zurückziehen“ nicht
schließen, ohne die Matrix von Hand oder den Erzeuger außerhalb seines Umfangs zu ändern; das widerspricht
[ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4. Die Korrektur betrifft nur
diesen einen Satz. F-2 blockiert nicht.

**Übergabe:** an den Planner. Plan-vs-Code-Diff: keine Abweichung; die Datei-Tabelle deckt den Diff, die Ausschlüsse
halten.

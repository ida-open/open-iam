# Review-Report: slice-799 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und laufende Arbeiten der Welle 4.

**Gegenstand:** slice-799, wave-004-kern und Drift-Log vor dem Anspruch. Eigene Kopie von `main`
bei `b58b3b6fe` mit dem eingefrorenen Entwurf und der Korrektur aus der Nachschau.
Die drei geprüften Dateien stimmen byteweise mit dem Gesamtdiff überein.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) a) und b),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  ARC-002 und ARC-071 bis ARC-073, THR-012 und THR-032.
- SPEC-300 Nr. 3, SPEC-302, SPEC-304 Nr. 1, SPEC-386 Nr. 6, SPEC-440 Nr. 5, SPEC-441 Nr. 2
  und 3, SPEC-085 und SPEC-542 Anm. 10. Gesucht wurden `Sperrart`, `Rechtezähler`, `Mandantenkontext`,
  `TenantRegistry`, `ISO-07`, `E2E-020`, `TENANT_UNKNOWN` und `TENANT_SUSPENDED`.
- [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
  Abgrenzung gegen [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) und
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/commands/implement-slice.md` Nr. 12 und 13,
  `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.
  Planreview zu slice-799 bis slice-803, Reviews zu slice-434 und slice-798 vom 25.12.2026.
- §§3 und 4 von slice-562, slice-699 und slice-572 auf dem Hauptzweig und in ihren Arbeitsbäumen.
  Abgleich per `git diff --name-only main...<zweig>` und `git status --short --untracked-files=all`
  einschließlich des Prüfbaums von slice-699 und beider Prüfbäume von slice-304.

---

## Findings

Keine offenen Befunde. Die Nachschau hat den LOW-Hinweis zur Zuordnung von `E2E-020` in §3
„Benannt statt gebaut“ erledigt. Verschiedene Mandanten in Kontext und Eingabe prüft slice-796 A2.
Der Objektport erhält den Mandanten allein im Kontext. Für fehlenden Kontext und Anweisungsprotokoll
stimmt die Zuordnung mit slice-798 M1 und M7 überein.

| Geprüfter Diff | Ergebnis von `git hash-object` |
|---|---|
| Entwurf | `7571d4f510222f94da9bb5f56cd9309030c8c1b2` |
| Korrektur an §3 | `d70968d37c856ea87e5ff8b07b04b971a58ca40b` |
| Gesamtstand nach der Nachschau | `6bdd440cec6080d703899fc9f7ac4bc961e32911` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. slice-434 und slice-304 liegen in `done/`. Plan, Welle und Roadmap ziehen allein A vor. slice-572 kann die Basiskomposition in B übernehmen, da slice-799 in A keinen Anspruch darauf erhebt. Die Mandantenverwaltung bleibt bei slice-510. slice-798 wartet auf den Abschluss von slice-799. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. Vorprüfung, erneute Prüfung und beide Anlagewege haben Lieferpunkte und Fälle. V5 deckt die zwischenzeitliche Sperre samt Rollback ab, V6 den Konflikt mit neuer Vorprüfung. V7 und die beiden bestehenden Verträge zu ISO-07 halten die geteilte Sperre und ihre Dauer fest. |
| `blf/ports/blf-api/` und `blf/core/blf-engine/` | geprüft, ohne Befund. Die Kotlin-Pfade von A sind frei. Die Funktion in `ObjectTransactions.kt` benötigt nur vorhandene Porttypen und die Lesefunktion. `executePrepared` ruft `prepare` je Versuch auf. Alle fünf Objektbefehle nutzen `plannedMutation` und `commandAccess`. Der Anschluss und die gemeinsamen Testaufbauten warten auf B. |
| `blf/testing/blf-testing/` | geprüft, ohne Befund. Der Testquellsatz bindet die Engine ein. Zwei Zugänge zu derselben `MemoryDatabase` erlauben A1 bis A3, Transaktionsende, Raum und Sperrart zu beobachten. Die Bestätigungssperren von slice-562 verändern diesen Weg nicht. Der Speicher des Rechtezählers schreibt in der Transaktion und erlaubt die Rollback-Probe von V5. |
| `blf/core/blf-security/`, `iam/application/open-iam-identity/` und `referenzanwendung/` | geprüft, ohne Befund. `rightsReads` kann den Zähler beim Beginn sperren. V10 trennt diesen Einstieg von der Vorprüfung. `resolve` und `beginMutation` erlauben die zweite Prüfung vor `verify`. V8 und V9 erreichen die Engine über die beiden gebundenen Anlagewege. |
| `blf/adapters/driven/blf-persistence-postgresql/` | geprüft, ohne Befund. Der technische Modulschutz von slice-572 steht vor der Facharbeit. A ändert weder den Adapter noch die Bindung der Lesetransaktion. |
| `harness/`, `tools/repo/` und `stempel/` | geprüft, ohne Befund. Die Zeile zu `make test` und die Sensorbeschreibung sind gemeinsame Dateien. A beschränkt die Änderung im Fall-Commit auf die eigenen Angaben. In B folgen Zusammenführung, Prüfung der Konstruktorformen auf beiden JDKs, Matrix und Stempel. Integration, `make gates`, `make e2e-embedded` vor dem Review und die E2E-Folge an der Closure bleiben geschuldet. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine offenen.

## Verdikt

**Merge-blockierend:** nein. Nach erneutem Pfadabgleich und Anspruch auf dem Hauptzweig darf ausschließlich
§3 A im eigenen Zweig und Arbeitsbaum starten. Der Implementer wiederholt den Abgleich vor dem ersten Code.

**Übergabe:** B bleibt gesperrt, bis slice-562, slice-699 und slice-572 in dieser Folge auf dem Hauptzweig
abgeschlossen sind und die Koordination den integrierten Stand mit Commit und Pfaden ausdrücklich übergeben hat.
Bei Überschneidung oder Vertragsänderung ruht die betroffene Arbeit nach §4. A und B gehen gemeinsam auf `main`.

**Grenze:** Der Bericht beurteilt den Plan, die vorhandenen Verträge und die Pfadbelegung.
Bau, Mutationsproben, Gates und unabhängige Verifikation der Lieferung stehen aus.

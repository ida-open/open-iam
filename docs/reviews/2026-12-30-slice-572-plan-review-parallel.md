# Review-Report: slice-572 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und laufende Arbeiten der Welle 4.

**Gegenstand:** Entwurf auf `main` bei `2b630e52b` vor dem Anspruch. Eigene Kopie der Änderungen an
slice-572 §§1 bis 4, 6 und 8, wave-004-kern und dem Drift-Log. Der geprüfte Stand unterscheidet den
Schutz innerhalb der laufenden Transaktion in A von der Bindung und den Nachweisen nach der Übergabe in B.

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

- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  ARC-008, ARC-009 und ARC-103, insbesondere „Mehrere Prozesse und Instanzen“.
- SPEC-256 Nr. 1, SPEC-386 Nr. 6, SPEC-428 Nr. 3 und 7 bis 8, SPEC-441 Nr. 2 und 9, SPEC-514,
  SPEC-203 Nr. 2 und SPEC-542 Anm. 10. Gesucht wurden `ModuleUse`, `tryExclude`, `provenEmpty`,
  `DEREGISTERED`, `Modulbindung`, `PERS-CT-30` und `SPEC-514`.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Trigger je Lifecycle-Übergang und WIP-Limit. Planreview und Nachschau zu slice-572 vom 25.12.2026,
  Übergaben aus slice-560, slice-564, slice-771 und slice-772 sowie Reviews zu slice-771 und slice-772.
- §§3 und 4 von slice-304, slice-562 und slice-699 auf dem Hauptzweig und in den Arbeitsbäumen.
  Abgleich ab gemeinsamem Vorgänger mit `git diff --name-only` und `git status --short --untracked-files=all`
  einschließlich der beiden Prüfbäume von slice-304.

---

## Findings

Keine offenen Befunde. Die geprüfte Fassung hat den Diff-SHA256
`ad9982497d248ae9c444672b7a9fb42a3e868aea6e1f3427c9f74aace40e5143`.
Die beiden Hinweise aus der Entwurfsprüfung sind erledigt. §4 nennt §3 und §4 für den Pfadabgleich.
§8 führt die offene Beobachtung `BEO-ALL/aufwand-der-modulschreibbindung-ungemessen` mit den Belegen
von slice-560 und slice-772 sowie dem Messauftrag und seinem Ausgang bei der Closure.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. slice-564, slice-560, slice-771, slice-772 und slice-316 liegen in `done/`. Wellenplan und Roadmap ziehen allein A vor. Der bisherige Ausschluss an der Basiskomposition gilt für B. Die drei Integrationsfolgen sind miteinander vereinbar. |
| `docs/plan/planning/open/` | geprüft, ohne Befund. Bindung, Austragen und Messung aus §§1 und 2 haben Fälle bzw. einen Messauftrag in §3. Die Lebenszyklusgrenzen bleiben bei L-1 bis L-3 von slice-522, der Löschlauf bei slice-510. Die Umzüge von slice-606 und slice-607 unterliegen dem erneuten Pfadabgleich. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. K1 bis K3 trennen leere Menge, Startfehler, bestätigten Commit und Verlust der Instanzbindung. K4 bis K8 sowie K10 und K11 erhalten den Ausschluss, die aktive Prüfung und den Nachweis der früheren Layouts. K9 sichert den Sonderweg für die Rechtesicht. |
| `blf/ports/blf-api/` und `blf/core/blf-engine/` | geprüft, ohne Befund. A setzt die Reihenfolge von `protect(tx)` und `work(tx)` im Kern um. Die Bindung kommt vom Aufrufer. Die Ports stehen fest. Weder die neue Klasse noch ihre Testklasse sind in den parallelen Arbeiten beansprucht. |
| `blf/testing/blf-testing/` | geprüft, ohne Befund. Das Testprojekt bindet die Engine ein. `MemoryModuleUseStore` trennt Bindung und Transaktionssperren, `MemoryUnitOfWork` gibt die Sperren nach Commit und bei Ausnahme frei. A1 bis A3 können denselben Transaktionswert, die alte Bindung nach Neubindung und den Ausschluss bis zum Ende in beiden Räumen beobachten. Die Bestätigungssperren von slice-562 ändern diesen Weg nicht. |
| `blf/adapters/driven/blf-persistence-postgresql/` und `referenzanwendung/` | geprüft, ohne Befund. Beide Kompositionen und ihre Deskriptoren aus slice-304, die Änderungen an Transaktion und Upgrade aus slice-562 und die Prozessfälle aus slice-699 bleiben bis B gesperrt. Der erneute Lauf der Sitzungsfälle aus slice-772 umfasst U7 mit einer Arbeitsverbindung. K3, K5 bis K8 und K11 verlangen die produktiven Einstiege. |
| `harness/`, `tools/repo/` und `stempel/` | geprüft, ohne Befund. Die Zeile zu `make test` und die Sensorbeschreibung sind gemeinsame Dateien. A beschränkt die Änderung im Fall-Commit auf A1 bis A3. B führt die Angaben nach Übergabe zusammen und prüft Signaturen, beide JDKs, DDL, Vertragsberichte, Matrix und Stempel. Die Vorläufe für Integration, `make gates`, `make e2e-embedded` vor dem Review und die E2E-Folge an der Closure bleiben geschuldet. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine offenen.

## Verdikt

**Merge-blockierend:** nein. A darf nach erneutem Pfadabgleich und Anspruch auf dem Hauptzweig im
eigenen Zweig und Arbeitsbaum starten. Der Start gilt ausschließlich für §3 A. Der Implementer wiederholt
vor dem ersten Code den Abgleich nach §4 und prüft den Bestand nach `.claude/commands/implement-slice.md`
Nr. 12 und 13.

**Übergabe:** B setzt die Integration von slice-304, slice-562 und slice-699 in dieser Reihenfolge,
ihre ausdrückliche Übergabe mit Pfaden und Hauptzweig-Commit sowie die freie Basiskomposition voraus.
Bei Überschneidung oder Vertragsänderung ruht die betroffene Arbeit nach §4. Beide Teile von slice-572
gehen erst zusammen nach `main`.

**Grenze:** Geprüft sind Plan, vorhandene Verträge und Pfadbelegung. Die Bau-, Mutations-, Mess- und
Gate-Läufe sowie die unabhängige Verifikation der Lieferung stehen aus.

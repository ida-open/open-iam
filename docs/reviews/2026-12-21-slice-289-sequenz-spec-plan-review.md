# Review-Report: slice-289 — Sequenzzuordnung und Ladefehler — 2026-12-21

**Review-Art:** Design- und Plan-Review gegen Lastenheft, Spezifikation, Architektur, ADR und Träger.

**Gegenstand:** R1 `spec-sicht.patch`, `plan.patch` und `entscheidung-und-abnahme.md` im Entwurf
`slice-289-sequenz-entwurf`, Basis `3a38f85a1`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- slice-289 §§1–5, accepted Normstand e0d019b6c und Review des Produktstands 3a38f85a1, F-2.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- SPEC-005 Nr. 3 und 4, SPEC-027, SPEC-041 d), f), g), i), SPEC-124, SPEC-386 Nr. 6,
  SPEC-440 Nr. 6, SPEC-441 Nr. 2 g) und Nr. 3 b), SPEC-442, SPEC-454, SPEC-462 Nr. 7 und SPEC-486 Nr. 1.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Finding-Kategorien.
- Produktstand `ProcessActivation.abortFor`, `ProcessClaimPlanner`, `ProcessKernel` und deren reguläre
  Fehlerträger, insbesondere `ProcessKernelLoadRejectionTest`.

---

## Findings

**F-1 · MEDIUM · SPEC-005 Nr. 3, SPEC-041 d), i) · Unklare Fehlerbehandlung am Rand des Spec-Bereichs.**

Fundstelle: R1-Spec „Die Folge eines Ladefehlers nach Nr. 3 (Retry bzw. `FAILED` samt geschuldetem Audit)“
und R1-Plan „Im normalen Ausführungspfad wird allein der dokumentierte Ladefehler festgehalten“.
Die bestehende Abweisung der Übernahme (Fall C1) hält die Instanz unverändert und erfasst bei abgewiesener
Integritätsprüfung das Lade-Audit. Die Buchung eines bereits begonnenen Versuchs oder der erschöpften Lease hat
jeweils andere Folgen. Der neu eingeführte Fall ladbaren Inhalts bei weiterhin unklarer Zuordnung ist von den
vorhandenen Fehlerarten und ihren konkreten beobachtbaren Folgen noch nicht ausdrücklich abgegrenzt.
Verifizierbar: ja, normale Vorgänge über die vorhandenen Träger für Übernahme, Versuch und abgelaufene Lease,
mit unterscheidbarer Beobachtung von Nichtverfügbarkeit und tatsächlicher Ladeabweisung. Bei ladbarem Inhalt
ist `RULE_SNAPSHOT_UNAVAILABLE` ohne fiktives `LOADED`-Audit zu prüfen.

**F-2 · MEDIUM · SPEC-440 Nr. 6 im Entwurf · Tragende Stelle ohne Fall.**

Fundstelle: R1-Plan „belegt die Werte bei gültiger Entgegennahme, Aktivierung und Ablösung“.
Für den vollständigen Schlüssel und die Mandantenbindung des neuen Metadatenports fehlen in §3 die
beobachtbaren Nichtzuordnungen und der Geltungsraumfehler. Der bisher genannte positive Lebenszyklus
belegt weder die exakte Identität noch die zugesagte Scope-Prüfung.
Verifizierbar: ja, reguläre Katalogfälle zur exakten Zuordnung, ohne Änderungen an der Inhaltsprüfung.

**F-3 · MEDIUM · SPEC-486 Nr. 1 · Tragende Stelle ohne Fall.**

Fundstelle: R1-Plan „bleibt der Gruppenauftrag offen, solange eine laufende Instanz möglicherweise betroffen ist“.
Bei ungeklärter Zuordnung ist das Offenhalten allein kein Beleg dafür, dass eindeutig betroffene weitere
Instanzen bearbeitet werden und `more` die tatsächlich bearbeitbaren Einheiten abbildet. Der Fall der
wieder verfügbaren Zuordnung deckt keine ruhende Gruppe während der Unverfügbarkeit ab.
Verifizierbar: ja, Fälle am regulären Gruppenworker mit gleichzeitig unklarer und eindeutig bestimmter Arbeit
sowie einem späteren Aufruf nach wieder verfügbarer Zuordnung.

## Negativbefunde

- Die Zuordnung des gebundenen Stands zur Aktivierungssequenz liegt in den bestehenden Entgegennahme- und
  Lebenszyklusdaten. Der separate lesende interne Vertrag hat seine Grundlage in SPEC-041 f) und g).
- Der Entwurf erhält die vollständige Paket- und Integritätsprüfung für die reguläre Schrittausführung.
  Die fachlich bereits festgelegte Abbruchwirkung ist nach SPEC-005 Nr. 4 von der Inhaltsladung unterscheidbar.
- Der interne Metadatenvertrag passt zu den Modulgrenzen der Architektur und den beiden aktiven ADRs.
  Er erfordert weder eine neue Speicherung noch einen öffentlichen Driving Port. Die tenantgebundene
  Signatur und der beabsichtigte Scope-Fehler sind mit SPEC-441 Nr. 2 g) vereinbar.
- Die bestehende Sperre und die Herkunft der ersten wirksamen Abbruchfestlegung gelten weiter.
- Die vorhandenen Katalog-, Prozesskern- und Speicherkompositionsträger sind auf dem Prüfstand vorhanden.
  Ihre Erreichbarkeit mit regulären Aktivierungen und kontrollierter Nichtverfügbarkeit ist plausibel.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unklare Fehlerbehandlung am Rand des Spec-Bereichs · Tragende Stelle ohne Fall

## Verdikt

**Merge-blockierend:** ja. Die Trennung von historischer Sequenzsicht und Inhaltsladevertrag ist sachlich
tragfähig. Die Beobachtbarkeit der Fehlerfolgen und der zusätzlichen Port- und Workerregeln bedarf der
Präzisierung im vorhandenen Plan. Eine Verengung der ursprünglichen Integritäts- und Abbruchpflichten ist im
Entwurf nicht festgestellt.

**Übergabe:** Architect und Planner beheben die drei Befunde in der Entwurfsfassung zur gezielten Nachschau.
Die spätere Verifikation der tatsächlichen Umsetzung bleibt fällig. Reines Dokumentenreview am committeten
Stand. Keine Produktänderungen und keine Testläufe.

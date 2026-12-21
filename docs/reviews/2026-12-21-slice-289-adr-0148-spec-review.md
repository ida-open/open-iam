# Review-Report: slice-289 — gemeinsame Prüfung der technischen Teilentscheidung 2026-12-21

**Review-Art:** Design- und Spec-Diff-Review. Präzise technische Kausalbelegform und ihre Geltungsgrenzen.

**Gegenstand:** Fester Stand `ef31cfc06`, Entwurf R3, Patch SHA-256
`cabf6ddc97e3de782cfdee9bdd957fd79dcd1a2123f023ff623decf006dc7671`.
Prüfkopie `/tmp/open-iam-289-adr0148.OhOff3/draft-r3`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3 konstruktiver Nachweis, [frühere Verifikation](2026-12-21-slice-289-verifikation.md),
  [konstruktiver Gesamtbericht](2026-12-21-slice-289-adr-0145-konstruktive-verifikation-gesamt.md).
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- AGENTS.md §§3–6, Harness-Konventionen §Kritikalität von DoD-Punkten,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen,
  `v7.0.0` · `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Festlegung wird im Satz auch zum Träger des späteren Auditzeitpunkts. Bei dieser Lesart könnte ein Implementer die Zeit aus dem Publikationsvorgang übernehmen; der wirkliche Abbruchzeitwert folgt jedoch aus dem Clock-Wert des späteren Abbruchs. | SPEC-005 Nr. 7 b), c), e); [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Entscheidung und Konsequenzen | `spec/specification.md`, Nr. 7 i) (4): „Die tatsächliche neue Festlegung bindet … den tatsächlichen Abbruch-Actor und Auditzeitpunkt aus e)“ | nein; semantischer Quellenabgleich | Zwei Stellen derselben Festlegung ohne Abgleich |

Der Ausdruck „bis zur jeweiligen Wirkung gebunden“ in Nr. 7 i) (2) kann die Dauer des Sperrbelegs verkürzen,
während f) und die Entscheidungstabelle ausdrücklich das Transaktionsende fordern. Der Querverweis auf f) hält
bereits dessen Geltung. Der Architect erhielt diese Präzisierungsstelle zusammen mit F-1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| V-1 | geprüft, ohne Befund: vollständiger Standbestand, tatsächliche Teilnehmerbindung, historische Zeugen, gebundene Disposition und alle geschlossenen Wirkungseingänge entsprechen den Kausal- und Produktzusagen. |
| V-2 | geprüft, ohne weiteren Befund: konkrete Rights-/Paketsperre, identische Transaktion und Schlüssel pro Bindung, erhaltene Exklusivität, normale Nachrichtenprüfung und wirkliche PG-Commitfolge erhalten. |
| V-3 | geprüft, ohne Befund: gemeinsame Publikation/Audit und vollständige Vor-/Nachzustände, gebundene Create-only-Erweiterung, gesperrter vollständiger Altbestand, JDBC-/PG-/Restore-Belege. |
| V-4 | Herkunfts- und Auditbelegkette in der Entscheidung geprüft, ohne weiteren Befund; die Spec-Leitformulierung hat F-1. |
| Übrige Geltungsbereiche | geprüft, ohne Befund: Produktregeln, reguläre PG-/Broker-Durchstiche, sonstige Sicherheits-, Datenschutz-, E2E-, Restore-, Adapter-, Audit- und Release-Nachweise bleiben verpflichtend. |
| Struktur-Fitness und Prüfbelege | geprüft, ohne Befund: vollständige konkrete Strukturprüfung und richtige trennende neutrale Befunde je JDK, lokale unabhängige Wertorakel und tatsächliche Adapterbindung zusammen mit regulären Fachfällen. |
| Architektur und Dokumentgrenzen | geprüft, ohne Befund: keine Änderung von ARC-004/025, keine neue Fachzusage, keine Schichtungsausnahme, keine Änderung an Lastenheft oder Architektur. |
| ADR-Form, Provenienz und Index | geprüft, ohne Befund: Status Proposed, Supersedes begrenzt, bestehende Accepted-ADRs unverändert, verknüpfter Gesamtbericht bytegleich, Re-Evaluierungs-Trigger und Index vorhanden. |

**Quellenabgleich.** Suchausdrücke im gesamten Spezifikationsdokument: `SPEC-005 Nr. 7`,
`RegularPublication`, `PackageHold`, `activatedSequence`, `ProcessAbort`, `Wirkbeginn`,
`PROCESS-STRUCTURE-0[1-5]`, `Auditzeitpunkt|Abbruchzeitpunkt`, `Altbestandslesung`, `konstruktiv|Kausalbeleg`.
Gelesen SPEC-005 Nr. 1–7, SPEC-440 Nr. 6 g), SPEC-441 Nr. 2/3, SPEC-446 Nr. 3,
SPEC-401 Nr. 4 j), SPEC-082 Prozess- und neutrale Strukturprüfung, SPEC-282 Nr. 4,
SPEC-054–057 sowie die Zuordnung SPEC-542. ARC-004 und ARC-025 tragen weiterhin die Ablauf- und
Transaktionszusagen. Die besondere Teilablösung der vier technischen Belegketten unterliegt der weitergeltenden
allgemeinen Rotbelegpflicht. Die früheren Fitness-Zeilen der Workflow- und Port-Entscheidungen bleiben erhalten.

**Nachweisstand.** Die Zahlen des Entwurfs stimmen mit dem unabhängigen Gesamtbericht überein. Das Review stützt
sich auf die dort bestätigte tatsächliche Strukturprüfung, reguläre Unit-/Vertrags- und Integrationsbefunde.
Die vollständigen regulären Durchstichbelege werden weiterhin an der tatsächlichen Closure beobachtet. Weder
fehlende Resultate noch die allgemeine Rotbelegregel werden durch die besondere technische Kette aufgehoben.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich.

## Verdikt

**Merge-blockierend:** ja, bis zum gezielten normativen Abgleich F-1. Die übrigen Teile der Entscheidung und der
Spezifikation entsprechen ihrem bestätigten konkreten Nachweisumfang. Die fachliche Abnahme bleibt Sache der
Verifikation und sämtlicher regulärer Closure-Prüfungen.

**Übergabe:** Architect und Operator-Agent erhalten den Befund. Keine Änderungen am laufenden Worktree,
keine eigene Ausführung der Prüfungen, kein neuer Sicherheits- oder Risikoausgang.

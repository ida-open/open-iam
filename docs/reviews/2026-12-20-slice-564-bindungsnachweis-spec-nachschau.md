# Review-Report: slice-564 — gezielte Nachschau — 2026-12-20

**Review-Art:** Design, statische Nachschau der Befunde F-1 bis F-4.
**Gegenstand:** R2 auf Basis `a55198f92`; SHA-256 des Patches und des Diffs der Prüffassung stimmen überein:
`1afe05abc920a19aa302190568936a504477853b578f1c7078076cd3c81a3e7c`.
**Skill:** Reviewer v12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20.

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

- [Erstbericht][r1], [Proposed-ADR][adr], [Spezifikation R2][spec], AGENTS.md §§3–6.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 4 und 7 b),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3.
- Suchausdrücke: `typeOf`, `MutationParticipant.lock`, `lockReplaySubject`, `replaySubjectCatalog`,
  `Installationsinventar`, `PERS-CT-22`, `Lesekomposition`. SPEC-120/125/256/341/386/441.

## Findings

| ID aus R1 | Kategorie in R1 | Ausgang | Nachprüfung am Entwurf |
|---|---|---|---|
| F-1 | HIGH | geschlossen | SPEC-125 g) (7) bestimmt den gespeicherten Typ vorab in einer eigenen Mandantentransaktion. In der Anwendungstransaktion erhält der Teilnehmer das typisierte Löschziel vor der Objektzeilensperre. Nur der anschließend gesperrte Bestand entscheidet über den Replay. Ein verschwundenes Objekt hinterlässt keine Revisionsänderung. Ein unerwarteter Typ erzwingt Rollback und begrenzte Neuplanung. Die ADR unterscheidet den Sperraufruf vom späteren `replayDeletion` und benennt die Konkurrenzfälle. |
| F-2 | MEDIUM | geschlossen | SPEC-441 Nr. 4 a) (5) ordnet eine fehlende oder unlesbare Tabelle der technischen Fehlerklassifikation zu. Der in SPEC-120 nachgeführte Einrichtungsfehler setzt erfolgreiche technische Lesung voraus. Der ADR-Fall „Katalogfehler“ unterscheidet beide Beobachtungen einschließlich Code und ausbleibendem Replay. |
| F-3 | MEDIUM | geschlossen | SPEC-256 Nr. 1 b) verlangt ein unabhängig dem Sicherungsstand zugeordnetes Inventar. Der ADR-Fall „Negativfall der Übernahme“ lässt eine belegte ältere Typtabelle in formal gültigen aktuellen Unterlagen fehlen. Die Übernahme scheitert vor der Freigabe. Mit vollständigen Unterlagen wird der ältere Typ gefunden. |
| F-4 | MEDIUM | geschlossen | SPEC-441 Nr. 9 verlangt im öffentlichen Testkit zwei Lesekompositionen auf denselben zuvor festgeschriebenen Daten. In einer fehlt der Objekttyp, in der anderen nur die beteiligte Relationsart. Der Fall prüft die tatsächlich wirksame Registrierung jeder Komposition. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| docs/plan/adr, Sperren, Fehler- und Übernahmefälle | Geprüft, ohne weiteren Befund im Nachschauumfang. |
| spec, Replay-Ablauf, Fehlerkatalog, Portvertrag und Testaufbau | Geprüft, ohne weiteren Befund im Nachschauumfang. |

## Summary

| Offene Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend aus F-1 bis F-4:** nein. Alle vier Entwurfsbefunde sind geschlossen.
**Übergabe:** Der R2-Entwurf kann aus Sicht dieser Nachschau dem Operator vorgelegt werden.
Implementierung und Laufzeitverifikation liegen außerhalb der statischen Nachschau.

[r1]: 2026-12-20-slice-564-bindungsnachweis-spec-review.md
[adr]: ../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md
[spec]: ../../spec/specification.md

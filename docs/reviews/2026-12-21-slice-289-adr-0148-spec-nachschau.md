# Review-Report: slice-289 — gezielte Nachschau der technischen Teilentscheidung 2026-12-21

**Review-Art:** Design- und Spec-Diff-Nachschau, F-1.

**Gegenstand:** Fester Stand `ef31cfc06`, Entwurf R4, Patch SHA-256
`275c75d4346c00404db218b46b509cf0c32b4c255e19d5838b0daeb869d84106`.
Prüfkopie `/tmp/open-iam-289-adr0148.OhOff3/draft-r4`.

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

- [Gemeinsamer R3-Review](2026-12-21-slice-289-adr-0148-spec-review.md) einschließlich vollständigem Normabgleich.
- [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) im vorgeschlagenen Stand R4,
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).
- SPEC-005 Nr. 7 b), c), e), f) und i),
  [konstruktiver Gesamtbericht](2026-12-21-slice-289-adr-0145-konstruktive-verifikation-gesamt.md).
- AGENTS.md §§3–6, `.harness/skills/reviewer.md`, das Regelwerk und die Konventionen wie im ersten Review.

## Findings

F-1 ist geschlossen. Die Nachschau der R4-Korrektur bestätigt die zwei präzisen normativen Stellen.

| Stelle | Ergebnis |
|---|---|
| SPEC-005 Nr. 7 i) (2) | Die tatsächliche Sperrbindung bleibt ausdrücklich bis zum Transaktionsende erhalten. Erfüllt f) und die Entscheidungstabelle. |
| SPEC-005 Nr. 7 i) (4) | Die Publikation bindet die Herkunft nach b), die Abbruchentscheidung bestimmt die erste maßgebliche Festlegung nach c), der spätere Abbruch übernimmt Actor und eigenen tatsächlichen Abbruchzeitpunkt nach e). |

Die zweite Aussage stellt die zwei Zeitwerte und die jeweils maßgeblichen Vorgänge eindeutig dar. Der ursprüngliche
Actor-/Herkunftsbeleg und die spätere Clock-Beobachtung des wirklichen Audit-Ereignisses bleiben erforderlich.
Die Patchdifferenz zu R3 enthält genau die beiden oben genannten Abschnitte in SPEC-005. SHA-256 der R4-Datei
stimmt mit dem Prüfgegenstand überein. Der beigefügte unabhängige konstruktive Gesamtbericht ist bytegleich mit
der tatsächlichen Verifier-Datei. Der ADR-Index führt die neue Entscheidung als Proposed.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-005 Nr. 7 i) | geprüft, ohne Befund: beide zuvor beanstandeten Lesarten sind durch eindeutige Quell- und Dauerbindung geschlossen. |
| ADR und Index | geprüft, unverändert gegenüber dem gemeinsam geprüften R3. |
| Geltungsumfang und bestehende Belegpflichten | geprüft, ohne Befund: vollständige vier technische Kausalbelegketten, alle bisherigen regulären Wirkungs-, PG-, Restore-, Audit-, Sicherheits-, E2E- und Release-Pflichten und allgemeinen Rotbelegregeln gelten. |
| Provenienz | geprüft, Verifierbericht unverändert und bytegleich. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 offen, 1 geschlossen |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich, geschlossen.

## Verdikt

**Merge-blockierend aus dem gemeinsamen ADR-/Spec-Review:** nein. R4 ist zur ausdrücklichen Operatorentscheidung
freigabefähig. Die normative Teilentscheidung erhält die bestehenden Produkt- und Sicherheitszusagen und alle
regulären End-to-End-Abnahmen. Die vorliegende konstruktive Gesamtbeurteilung bestätigt die vier technischen
Aussagegruppen. Die vollständigen regulären Durchstichbelege, die finale integrierte Abnahme und Lifecycle-Closure
sind gesondert durchzuführen und zu verifizieren. Kein DoD-Häkchen oder Gate-Ergebnis wird durch dieses Review gesetzt.

**Übergabe:** Operator-Agent erhält beide Reviewberichte und die Nachschau. Keine Produktänderung und kein eigener
schwerer Lauf.

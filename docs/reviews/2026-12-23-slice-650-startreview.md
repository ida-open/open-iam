# Review-Report: Startreview slice-650 — 2026-12-23

**Review-Art:** Plan — geprüft gegen Spezifikation, Entscheidungen und den vorhandenen Code; dazu die Klarstellungen
`46e82e1a3` in der Spezifikation.

**Gegenstand:** Plan von slice-650 am Stand `55f1785e3` und `46e82e1a3`, beide auf `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- SPEC-123 e), SPEC-124, SPEC-236, SPEC-237 Nr. 4, SPEC-239 Nr. 4 b), SPEC-356 Nr. 7, SPEC-366 Nr. 1 a), SPEC-388,
  SPEC-401, `PSEUDO-E2E-024`
- Pläne von slice-302, slice-617 und slice-633; Review zu slice-317 (F-7, F-8)
- Code: `ProcessKernel.kt`, `ProcessCommandStep.kt`, `ProcessStepSource.kt`, `ObjectProcessObjectCommands.kt`,
  `EngineObjectWriter.kt`, `ObjectMutationHooks.kt`, `IdentityMutationGuard.kt`

Alle Abläufe sind an Text und Code hergeleitet, keiner ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert den Start nicht; vor Abschnitt 3 zu ändern | P9, P14 und P17 erwarten am Schritt einen bestimmten Code. Der Prozesskern gibt ihn nicht aus: `finishStepFailure` nutzt ihn allein für die Wahl „zählt“ oder „endgültig“, und beide Codes zählen bis slice-633 gleich. Die Mutation „Code `PSEUDONYMIZATION_UNAVAILABLE`“ in P17 bleibt deshalb grün. Dazu liest `finishStepFailure` den Code nur aus `StepSourceFailure`. Wirft `retrying` nach dem zweiten Konflikt eine bloße `BlfException`, zählt der Durchlauf auch nach slice-633 als Versuch, und ein Entzug kann mit `FAILED` ausbleiben. D1 in slice-633 deckt diesen Weg nicht. | SPEC-237 Nr. 4; SPEC-124; SPEC-401 Nr. 3 e) (3) | `ProcessKernel.kt` · `finishStepFailure`, `retrying`, `Conflicts` | ja, durch die Fälle in K-1 | Erwartung am gewählten Ort nicht beobachtbar |
| F-2 | LOW | P8 sagt „dieselben zwei Ausfälle“, P7 nennt drei. Der dritte, der Vergleich am geführten D, findet allein in `prepare` statt. | SPEC-401 Nr. 3 b) | Plan §3, P7 und P8 | ja, am Text | Zahl nach Ergänzung nicht nachgezogen |
| F-3 | LOW | P7 sagt nichts zum Ereignis, und die drei Ausfälle unterscheiden sich darin. Weist der Wächter ab, weil das Attribut nicht als verglichen genannt ist, verlangt SPEC-123 e) ein Ereignis `REJECTED`; beim Ausfall von Siegelschlüssel oder Tresor in der Formbildung entsteht keines. Der Code hält das heute so. | SPEC-123 e); SPEC-401 Nr. 3 e) | `ObjectProcessObjectCommands.kt` · `plan`, `WITHOUT_EVENT` | ja, durch P7 | Ereignis je Ursache nicht genannt |
| F-4 | LOW | P18 sagt zu, dass die Prüfung eigener Vorteile und `applied` die vorgesehene Form erhalten. Die beiden Mutationen treffen allein den Wächter und `record`. | SPEC-366 Nr. 1 a); SPEC-388 Nr. 1 b) | Plan §3, P18 | ja, durch die Mutationen in K-4 | Zusage ohne Mutation |
| F-5 | LOW | P19 sagt „kein Rückgriff auf O“ zu, keine seiner Mutationen trifft das. Ein eigener Fang von `TransactionFailed` läge neben dem, den P7 prüft. Für E fehlt außerdem, dass der SQL-Fehler kein Konflikt sein darf, sonst gilt P15. | SPEC-236 Nr. 8; SPEC-401 Nr. 4 d) | Plan §3, P19 | ja, durch die Mutation in K-5 | Zusage ohne Mutation |
| F-6 | LOW | Die Rückführung nennt allein P9. P6, P14, P15 und P17 hängen an derselben Änderung von `Conflicts` und sind ohne sie nicht vollständig belegbar. | SPEC-237 Nr. 4 | Plan §4, Rückführungen | ja, am Text | Abtrennung unvollständig |

### Korrekturen im Wortlaut

**K-1 zu F-1.** Neuer Absatz unter der Matrix:

> „Den Code nach einem Konflikt (P9, P14, P17) prüft ein Fall an der Klasse, die im Prozesskern über die Wiederholung
> entscheidet: Der zweite Konflikt endet mit `StepSourceFailure` um `PSEUDONYMIZATION_UNAVAILABLE`, der erste im
> letzten erlaubten Durchlauf mit dem unveränderten `TransactionFailed`. Am Schritt und in E prüfen diese Zellen die
> Zahl der Durchläufe, die neue Wahl und den fehlenden Teilzustand.“

Rote Mutation in P9 zusätzlich: „der Code verlässt die Wiederholung ohne `StepSourceFailure`“. In slice-633 wird die
Klasse von D1:

> „`PSEUDONYMIZATION_UNAVAILABLE` aus der Auswertung, aus `prepare`, aus dem Befehl und aus dem zweiten Konflikt der
> Pseudonymisierung, je mehr Durchläufe als `maxAttempts`; Gegenfall: Der erste Konflikt im letzten erlaubten
> Durchlauf zählt als Versuch“

**K-2 zu F-2.** P8, Klasse: „Siegelschlüssel und Tresor aus P7 fallen erst in `apply` aus“.

**K-3 zu F-3.** P7, Erwartung, Zusatz: „; ein Ereignis `REJECTED` allein, wenn der Wächter abweist“.

**K-4 zu F-4.** P18, rote Mutation, Zusatz: „; die Prüfung eigener Vorteile oder `applied` erhält die gespeicherte
Form“.

**K-5 zu F-5.** P19, rote Mutation, Zusatz: „; `TransactionFailed` löst den Rückgriff auf O aus“. Teststufe: „E mit
einem SQL-Fehler der Tresorfunktion, dessen SQLSTATE kein Konflikt ist (nicht `40001`, nicht `40P01`)“.

**K-6 zu F-6.** Rückführung: „P6, P9, P14, P15 und P17 gehen mit `ProcessKernel.kt` und dessen Zeilen in `soll.tsv` in
einen eigenen Slice vor slice-633.“

## Antworten auf die Fragen

**F-7 und F-8 aus dem Review zu slice-317:** beide richtig erledigt. SPEC-366 Nr. 1 a) begrenzt das Nachher mit der
gespeicherten Form auf die Prüfung der Wächter. SPEC-239 Nr. 4 b) verweist für `TransactionFailed` auf SPEC-236 Nr. 8.
Der gleiche Zusatz in SPEC-356 Nr. 7 passt dazu. Kein Widerspruch zu ADR oder Lastenheft, keine Verletzung der
Decken-Regel, keine neue Zusage ohne Prüfform.

**P7, P8, P18, P19:**

| Zelle | Erwartung | Mutationen | Teststufe |
|---|---|---|---|
| P7 | stimmt; Ereignis ergänzen (F-3) | treffend | U passt; als Szenario slice-636 |
| P8 | stimmt; Zahl der Ausfälle ändern (F-2) | treffend | U passt |
| P18 | stimmt | ergänzen (F-4) | U und E passen |
| P19 | stimmt: keine Abweisung, gescheiterter Versuch, am Ende `FAILED` | ergänzen (F-5) | E mit echtem SQL-Fehler ist richtig: Erst er zeigt die Abbildung im Adapter und den Rollback |

Der heutige Kern zählt den Ausfall in P19 nach dem Code bereits: `stepSource` fängt `TransactionFailed` nicht, und
`finishStepFailure` zählt eine Ausnahme ohne Code. P19 sichert das ab.

**Drei Abschnitte:** Die Aufteilung trägt. slice-617 ändert weder `blf-security` noch `EngineObjectWriter.kt`,
`ObjectProcessObjectCommands.kt` oder `Basiskomposition.kt`. Von den Quelldateien der Abschnitte 1 und 2 teilt er damit
keine, gemeinsam ist `soll.tsv`. slice-302 fasst `ObjectProcessObjectCommands.kt` nach seinem Plan erst nach slice-650
an. In `EngineObjectWriter.kt`, `Basiskomposition.kt` und `soll.tsv` liest der spätere der beiden das Delta des
früheren neu. Die Aussage „kein Rückgriff auf O“ in P7, P8 und P19 und „es wirkt O“ in P3, P5 und P12 lassen sich erst
am Schritt belegen, also in Abschnitt 3; der Plan sagt das.

**Größe:** 19 Zellen passen in ein Review. P9 wird jetzt kein eigener Slice. Allein lässt es sich nicht abtrennen
(F-6), und ohne diese Änderung wiederholt der Prozesskern Konflikte der Pseudonymisierung bis zur allgemeinen
Höchstzahl, entgegen SPEC-237 Nr. 4. Wird Abschnitt 3 zu groß, gilt die Rückführung nach K-6.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zuordnung `PSEUDO-E2E-024` (a) bis (h) zu Zellen und Folge-Slices | vollständig |
| Rückgriff auf O im vorhandenen Code | allein bei `OWN_ADVANTAGE_REJECTED` aus `prepare`; in `apply` keiner |
| DoD gegen „Ausdrücklich NICHT“ | kein Widerspruch |
| Liefer-Punkte | drei, innerhalb der Grenze |
| Sicherheit und Vertrauensgrenzen | keine neue Grenze, keine Bedrohung ohne Ausgang |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 5 |
| INFO | 0 |

**Finding-Klassen:** Erwartung am gewählten Ort nicht beobachtbar (F-1) · Zusage ohne Mutation (F-4, F-5) · Zahl nach
Ergänzung nicht nachgezogen (F-2) · Ereignis je Ursache nicht genannt (F-3) · Abtrennung unvollständig (F-6)

## Verdikt

**Startreif.** Kein Befund blockiert den Beginn von Abschnitt 1 und 2. K-1 gehört vor Abschnitt 3 in die Pläne von
slice-650 und slice-633, die übrigen Korrekturen vor den Bau der genannten Zellen.

**Läufe:** `make docs-check-host` mit diesem Bericht; keine Tests, keine Mutationen.

**Übergabe:** an den Planner für die Korrekturen, danach an den Implementer.

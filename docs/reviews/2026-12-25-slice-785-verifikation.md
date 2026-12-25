# Verifikations-Report: slice-785 — Provisionierungsaufträge in der festgelegten Sperrfolge — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-785`, Zweig `slice-785`, Stand `5a8a8b1d6`, Diff gegen den eingemischten Stand `09e5533b9`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-785` §1 bis §8, Code-Review vom 2026-12-25, Nacharbeit `f9c26e8d8`
- Protokolle der Läufe und Mutationen des Implementers, Gate-Nachweis
- [SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
  [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2 und 3,
  [SPEC-301](../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 6 a),
  [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 l), `SPEC-119` Nr. 3,
  [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 7
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Übernahme im gesperrten Mandanten (P10): sicherheitskritisch.** Bricht es, schreibt der Worker für einen
  gesperrten Mandanten Rechte ins Ziel.
- **Erhöhung am Rechtezähler (P1 bis P3): sicherheitskritisch.** Bricht es, gilt eine Prüfung gegen einen veralteten
  Stand der Rechte.
- **Lease nach der Wartezeit (P14): korrektheitskritisch.** Bricht es, schreiben zwei Worker denselben Auftrag.
- **Folge der Zeilen, Zielaufruf, Wiederholung (P4 bis P8): nicht kritisch im engen Sinn.** Bricht es, wartet oder
  wiederholt eine Transaktion; ein Entzug kommt später an. Ein falscher Stand entsteht nicht.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Rechtezähler (P1 bis P3, P8, P14) | erfüllt | Code gelesen, Fälle grün, jede Mutation der Zellen im Protokoll des Implementers rot |
| Folge der Zeilen (P4 bis P6) | erfüllt | im Modul eigene Mutationen rot, an PostgreSQL drei des Implementers; eine Lücke in V-1 |
| Zielaufruf und Übernahme (P7, P10) | erfüllt | P7 und P10 im Modul selbst rot gesehen, P10 auch an PostgreSQL; siehe „P7“ |
| Messwerte zu P9 | offen | Messung folgt, Vergleichsstand `09e5533b9` |
| Jede Zelle mit Fall in ihrer Stufe, rot unter ihrer Mutation; Satztabelle stimmt | erfüllt | P9 hat keine Mutation; bei P7 liegt der rote Beleg des einzelnen Falls im Modul |
| `@spec` und Matrix ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) | erfüllt | gelesene neue Fälle tragen ein Tag; `make spec-abdeckung` mit 0 Befunden |
| Gültige Stempel der Integrations- und Generator-Einheiten | erfüllt | Hash der fünf Einheiten selbst berechnet, alle gleich dem Stempel; `make stempel-check` nennt keine |
| E2E an der Closure ([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)) | offen, fällig | der Diff ändert `referenzanwendung/` |
| `make e2e-embedded` vor dem Review | erfüllt | Protokoll endet um 16:53 mit `BUILD SUCCESSFUL`; Commit siehe V-2 |
| `make gates` | erfüllt auf `5a8a8b1d6` | Protokoll endet mit gültigen Stempeln; der Nachweis nennt Commit und Baum dieses Stands |
| Review | erfüllt | frei; F-2 bis F-5 sind umgesetzt, F-1 und F-6 stehen in §6 |
| Closure-Notiz, Register, Ausgang des Risikos zum Durchsatz | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der nächsten Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW, blockiert nicht | Überholt eine Meldung Aufträge mehrerer Identitäten, steht das Audit laut Plan einmal am Ende. Kein Modulfall hält das: Mit einem Audit je Identität bleiben alle 64 gefahrenen Fälle grün. Der Fall mit zwei Identitäten legt nur Aufträge an und erzeugt kein Ereignis. Der Code ist richtig | Plan §3, Zeile „mehrere Identitäten, Kettenkopf“; SPEC-386 Nr. 6 | `SperrfolgeTest.kt` | ja, Mutation M3 | tragende Stelle ohne Fall |
| V-2 | INFO | Das Protokoll des Laufs von `make e2e-embedded` vor dem Review nennt keinen Commit. Nach der Uhrzeit war es `7b5052b0b` | DoD, Zeile zum zusätzlichen Lauf | Closure-Notiz | ja, Lesen | Beleg ohne Commit |

## Vorschläge

**V-1**, in `SperrfolgeTest.kt` an das Ende des Falls „eine Meldung mehrerer Identitäten sperrt die Paare aufsteigend
nach der Bytefolge der Kennung“:

```kotlin
        listOf(high, identity).forEach { directory.set(it, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD) }
        val superseding = command { tx -> loggedRecorder.changed(tx, tenant, listOf(high, identity), causes, "corr-2") }

        assertEquals(locks("pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "order kc@1#2 EXCLUSIVE",
            "pair kc@f EXCLUSIVE", "order kc@f#1 EXCLUSIVE", "order kc@f#2 EXCLUSIVE", "audit"), superseding.locks)
        assertEquals(2, superseding.writes.count { it == "audit PROVISIONING_DECISION" })
```

Selbst gefahren: ohne Mutation 64 Fälle grün, unter M3 wird genau dieser Fall rot. Das KDoc des Falls erhält am Ende
„, zuletzt einmal der Kettenkopf“. Danach fahren die Test-Einheiten des Moduls neu und schreiben ihre Stempel.

**V-2**, in §7 zur Zeile des Laufs: „`make e2e-embedded` vor dem Review: Exit 0 auf `7b5052b0b`.“ Der Implementer
bestätigt den Commit vorher.

## P7

**Die Begründung im Plan trägt; P7 ist belegt.** Drei Teile greifen ineinander:

1. **Positiv an PostgreSQL:** Zuweisung, Aktivierung und Überholen schreiben fest, während das Ziel an drei
   Haltepunkten steht.
2. **Rot im Modul:** Das Double lässt eine zweite Transaktion im selben Faden zu. Unter jeder der beiden Mutationen wird
   genau der Fall rot, der das Überholen während des Aufrufs festschreibt. Beide selbst gefahren.
3. **Baulich in der Komposition:** `BetreibergebundenesZiel` liest vor jedem Aufruf die Bindung in eigener Transaktion.
   `PostgresUnitOfWork` weist sie ab, wenn der Faden schon eine offene hat. Der verbotene Zustand kann dort nicht
   unbemerkt entstehen; deshalb fallen alle 13 Fälle.

Grenze, im Plan offen genannt: Der Vergleich der offenen Transaktionen im E2E-Fall ist für sich nie rot gesehen. Die 13
roten Fälle belegen die Abweisung, nicht diesen Vergleich.

## Zusammenführung mit `slice-784`

- **Beide Zusagen bleiben erhalten.** `Basiskomposition` übergibt `counters` an `OrderProcessor` und legt
  `admittedWhen(initialized)` darum. Die Abweisung mit `NOT_INITIALIZED` kommt vor `runDue`, also vor der ersten Sperre.
  Der Code der Sperrfolge ist durch die Zusammenführung unverändert.
- **Die geänderte Zeile in `soll.tsv` folgt allein aus dem Code.** Es ist genau eine, der Konstruktor von
  `Basiskomposition`. Schlüssel und Signatur sind gleich, nur die Prüfsumme ist neu, passend zum einen zusätzlichen
  Argument. `make process-proof-check` meldet auf dem zusammengeführten Stand 0 Befunde.

## Eigene Mutationen

Wegwerfkopie von `5a8a8b1d6`, JDK 21, vier Testklassen von `:open-iam-provisioning`. Grundlauf: 64 Fälle grün.

| Mutation | Rot | Woran |
|---|---|---|
| M1 Übernahme weist allein `SUSPENDED` ab | 1 | Übernahme im zu löschenden Mandanten |
| M2 `VERIFIED`: Paar vor Konto | 2 | Folge der Sperren |
| M3 Audit je Identität statt einmal am Ende | **0** | V-1; mit dem Vorschlag 1 |
| M4 gelieferte Kennung: Auftrag vor Paar | 2 | Folge der Sperren |
| M5 Löschen: Aufträge vor Paar | 1 | Folge der Sperren |
| M6 Identitäten in gelieferter Folge | 1 | Folge der Paare |
| M7 Übernahme liest das Paar ohne Sperre | 4 | Folge der Sperren |
| P7 `readState` in der Transaktion | 1 | offene Transaktion während des Lesens |
| P7 `apply` unter gehaltener Sperre | 1 | offene Transaktion während `apply` |

`SperrfolgeAmPortTest` lief dabei nicht mit. Es führt nur eine Identität und kann M3 deshalb nicht sehen.

## Mutationen des Implementers

- **Modul:** Jede im Plan genannte Mutation zu P1 bis P4, P7, P8, P10 und P14 ist im Protokoll rot. Drei übersetzten
  zuerst nicht und sind berichtigt wiederholt. Das Protokoll ist von 15:15 Uhr, also vor den Zusammenführungen; die
  eigenen Mutationen oben liefen auf dem Endstand.
- **PostgreSQL, `7b5052b0b`:** Alle sieben sind rot, der Lauf ohne Mutation ist grün, die Zahlen stimmen mit dem Plan
  überein. Seitdem änderten sich an der Sperrfolge nur Kommentarzeilen; dazu kam die Zusammenführung.

## Plan gegen Code

- Die Dateitabelle deckt den Diff. §3 nennt nach dem Review Messung, Mutationen und Grenzen am gebauten Stand.
- P6 läuft gegen den ausschließlichen Halter des Rechtezählers, weil `slice-297` offen ist; so sieht der Plan es vor.
- „Jede Transaktion liest die Uhr, nachdem sie den Rechtezähler hält“: `VERIFIED` bildet seinen Übergang vor der Sperre,
  verwendet den Zeitpunkt darin aber nicht. Ohne Wirkung.

## Läufe

- Selbst: der Grundlauf und die Mutationen oben, 18:01 bis 18:08 Uhr; Hash der fünf Einheiten. Von 18:04 bis 18:05 Uhr
  liefen durch einen Fehler in meiner Steuerung zwei Läufe zugleich in derselben Kopie. Alles aus dieser Zeit ist
  verworfen und danach einzeln wiederholt.
- Gelesen: `make gates`, `make spec-abdeckung`, `make process-proof-check`, `make e2e-embedded`, beide Mutationsreihen.
- Nicht gefahren: E2E, Messung und die Prüfung dieses Berichts mit d-check.

## Verdikt

**DoD, soweit vor der Closure prüfbar: erfüllt. Kein Befund blockiert.** V-1 gehört in diesen Slice, der Fall liegt
fertig vor.

## Ausstehend für die Closure

1. **P9:** Messung gegen `09e5533b9`. Fällt der Durchsatz mit unveränderten Konten um mehr als ein Zehntel, geht der
   Befund vor der Closure an den Architect.
2. **Beide E2E-Targets** nacheinander auf dem Stand, der nach `main` geht; §7 nennt je Target Exit und Commit.
3. V-1 und V-2.
4. Closure-Notiz, Register, Ausgang des Risikos zum Durchsatz.

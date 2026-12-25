# ADR-0235: Ein Feld einer Ressource trägt eine Menge einzelner Werte

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0190](0190-form-eines-entziehenden-bedarfs.md) teilweise, allein im Typ von `fields` und
`absentEntries` in `DesiredState`; [ADR-0205](0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) teilweise,
allein im Typ von `sets` und von `fields` in `ContentState`; [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md)
teilweise, allein in der Form des Felds nach `partField`

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e),
„Boundary (Schutzmaßnahme)“, [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) — bleiben

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1,
Nr. 2, Nr. 5 und Nr. 7 b), `SPEC-677` Nr. 1 f), `SPEC-678` Nr. 1, `SPEC-682` (`PRV-CT-225`, `PTC-CT-01`), `SPEC-001`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Klasse kann ein Feld mit `UNION` deklarieren. Die Regeln der Bibliothek sprechen dort durchgehend von Einträgen:
Sie werden vereinigt, je Eintrag verglichen und einzeln entzogen. Die Verträge tragen aber `Map<Text, TypedValue>`, und
`TypedValue` hat keine Listenform. Ein Bedarf mit zwei Einträgen, ein zusammengeführter Sollzustand und ein gelesener
Istzustand lassen sich so nicht ausdrücken. Auch ein geleertes Feld hat in `WriteOperation` keine Form, obwohl die
Bibliothek eine Ressource vor dem Löschen leert.

Eine Fachdomäne hat das an `absentEntries` bemerkt und entzieht bis zur Klärung die ganze Ressource, wenn mehr als ein
Eintrag fehlen soll.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) verlangt schon, dass eine
Ressource mehreren Bedarfen dient und der Wegfall eines Bedarfs die übrigen nicht beeinträchtigt. Das gilt auch für
Felder mit mehreren Einträgen. Neu zugesagt wird nichts.

## Entscheidung

Wir wählen: **Ein Feld trägt an jeder Stelle eine Menge einzelner Werte, `Map<Text, Set<TypedValue>>`.**

1. Das gilt für `DesiredState.fields` und `absentEntries`, `ContentState`, `IdentityFinding.sets`, `ReadResult`,
   `InventoryItem` und `WriteOperation`. `TypedValue` und `ObjectValue` bleiben unverändert.
2. Ein Bedarf nennt je Feld mit `EXCLUSIVE` genau einen Eintrag, mit `UNION` mindestens einen, nie eine leere Menge.
3. Reihenfolge und Häufigkeit sagen nichts. Für Ablage und Auswahl gilt eine feste Ordnung. Einen Digest über Feldwerte
   bildet die Bibliothek nicht.
4. Eine Schutzmaßnahme nennt in `absentEntries` je Feld einen oder mehrere Einträge. Einer, den das Ziel nicht führt,
   ist schon entzogen.
5. In einer `WriteOperation` leert die leere Menge das Feld; ein nicht genanntes bleibt. Im Istzustand sagen beide
   dasselbe: kein Wert. Ausgenommen sind das Feld nach `partField`, dessen Fehlen die Teile unbestimmbar macht, und
   geheime Felder, die `ContentState` nie nennt.
6. `valueType` nennt den Typ eines Eintrags. Das Feld nach `partField` ist ein Feld wie jedes andere.
7. Eine eigene Grenze für Zahl und Größe gibt es nicht, wie bei Mitgliedern.
8. Gilt ein leeres Feld im Ziel als unbeschränkt, sagt das die Beschreibung des Connectors. Kann das einen Zugang
   erweitern, führt die Klasse das Feld mit `LAST` oder `ALWAYS`. Ein Test am Ziel hält die Angabe gegen das Verhalten.
9. Eine Ablösung, die aus `UNION` `EXCLUSIVE` macht, wird abgewiesen, solange ein lebender Bedarf dort mehrere Einträge
   verlangt.

**Ohne Änderung:** `FieldDrift` nennt keine Werte. `narrowToWide` ordnet einzelne Werte. Die Commands der Fachdomäne
`iam` behalten ihre Form; ihr Adapter gibt einen Wert als Menge mit einem Eintrag weiter. Mehrere gelesene Werte, die er
durch den Platzhalter ersetzt, fallen in der Menge zusammen; über Abweichung und Verifikation entscheidet dort weiter
der Vergleich des Connectors.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `Map<Text, ObjectValue>` mit den vorhandenen Listenformen | Keine neue Form | Listen dort sind geordnet und zählen Wiederholungen, das Gegenteil einer Vereinigung; es gibt sie nur für Text und Zahlen; `ObjectValue` ließe Dezimalwerte und Zeitpunkte zu, die kein Connector kennt |
| B — `Map<Text, List<TypedValue>>` wie die Differenz von `iam` | Bekannte Form | Jede Stelle müsste Doppel und Reihenfolge einzeln regeln; zwei gleiche Bedarfe sähen verschieden aus |
| C — Eigener Typ `FieldValue` mit einer Form für einen und einer für mehrere Werte | Ein Feld mit einem Wert bleibt schlicht | Ein Wert hätte zwei Schreibweisen, die jeder Vergleich gleichsetzen muss |
| D — Formen lassen, je Eintrag ein eigener Bedarf | Keine Änderung am Vertrag | Zwei Schutzmaßnahmen zugleich sind nie beide vorrangig; Istzustand und Schreibaufruf blieben ohne Form |
| **E — `Map<Text, Set<TypedValue>>` (gewählt)** | Eine Form überall, gleich gebaut wie die Mitglieder; leere Menge für das Leeren | Auch ein einzelner Wert steht in einer Menge |

## Konsequenzen

- Positiv: Ein Entzug trifft genau die genannten Einträge; die übrigen bleiben im Ziel.
- Negativ, akzeptiert: Kommt es im Ziel auf die Reihenfolge an, führt die Fachdomäne die Folge als einen Text. Sie
  verliert dort die Vereinigung und den einzelnen Entzug.
- Grenze: Ob und wann ein Feld geleert werden darf, dessen Leere „alle“ heißt, regelt diese ADR nicht. Es gilt
  [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md). Die Angabe in der Beschreibung des Connectors macht ein
  solches Feld für die freigebende Person sichtbar.
- Aufwand: Kein Umbau. Die Bibliothek ist noch nicht gebaut; der Signaturstand entsteht mit ihr in dieser Form.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Leere Menge oder zweiter Eintrag bei `EXCLUSIVE` wird angenommen (je eine) | `PRV-CT-225` | `make contract-test` |
| Zusammenführung nimmt den Wert eines Bedarfs statt der Vereinigung | `PRV-CT-225` | `make contract-test` |
| Andere Reihenfolge gilt als Änderung | `PRV-CT-225` | `make contract-test` |
| Schutzmaßnahme entzieht allein den ersten Eintrag oder scheitert an einem fehlenden (je eine) | `PRV-CT-225` | `make contract-test` |
| Leeren lässt das Feld in der `WriteOperation` weg oder nennt auch andere Felder (je eine) | `PRV-CT-225` | `make contract-test` |
| Stehen bleibender Eintrag nach Zeichenfolge statt nach Wert, 10 statt 9 | `PRV-CT-225` | `make contract-test` |
| Ablage kürzt oder rundet | `PRV-CT-225` | `make contract-test` |
| Fehlendes Feld nach `partField` gilt als leere Menge | `PRV-CT-107` | `make contract-test` |
| Ablösung mit `EXCLUSIVE` trotz mehrerer verlangter Einträge gelingt | `PRV-CT-225` | `make contract-test` |
| Beschreibung des Connectors nennt ein leer unbeschränktes Feld nicht | `PTC-CT-01` | `make contract-test` |
| Lesen lässt den eingesetzten Wert für „alle“ weg | `PTC-CT-01` | `make contract-test` |
| Connector entfernt von einem doppelten Eintrag nur ein Vorkommen | `PTC-CT-01` | `make contract-test` |

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie einzelne Einträge einer geordneten Folge entziehen muss.
- Ein Connector meldet, dass sein Ziel eine Höchstzahl an Einträgen hat, die Sollzustände im Betrieb überschreiten.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-25: Vorgelegt als `Proposed`, Anlass ist eine Rückfrage zu `absentEntries`. Review gemeinsam mit dem Entwurf
  der Spezifikation: sieben Befunde, mit dieser Fassung eingearbeitet; Nachschau frei.
- 2026-12-25: Accepted durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

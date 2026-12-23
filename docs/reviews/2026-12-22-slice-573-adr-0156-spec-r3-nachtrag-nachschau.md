# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005 (ADR mit Spec-Entwurf), gezielte unabhängige Nachschau zum
Nachtrag an R3: Ausgang von P-1 und P-2 des [R3-Berichts](2026-12-22-slice-573-adr-0156-spec-r3-nachschau.md) und die
neuen Festlegungen des Nachtrags.

**Gegenstand:** `0efb6167c`, Differenz zu `a1fd6420e` (Patch SHA-256
`f38505b6fe87e30e9afea3f2885b411e6ba624b085096a103ed467d32e7e4f04`).

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Plan `slice-573` (Codeabgleich), Bauanschluss in `slice-541`, R3-Bericht.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)
  (Proposed, im Nachtrag nicht geändert).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs).
- Spezifikation: SPEC-675 Nr. 2, SPEC-676, SPEC-677 Nr. 1 und 2, SPEC-679 Nr. 2, SPEC-680 Nr. 2, SPEC-681,
  SPEC-682 (`PRV-CT-04`, `-09`, `-12`, `-13`, `-19`, `-42` bis `-50`).
- `AGENTS.md` (Hard Rules), MR-005.

---

## Findings

Ausgang der R3-Befunde:

| R3 | Ausgang | Beleg |
|---|---|---|
| P-1 MEDIUM | **behoben** | Löschen ohne Vollständigkeitsbeleg ist an allen Stellen `REMOVAL_NOT_AUTHORIZED`, ein mehrdeutiger Befund geht mit `WRITE_LOCKED` vor: SPEC-675 Nr. 2 b), SPEC-676 Nr. 1 e) (3), SPEC-677 Nr. 2 e), SPEC-681, `PRV-CT-48`, Bau-Zelle in `slice-541`. |
| P-2 INFO | **behoben** | SPEC-676 Nr. 1 g) Zeilen 3 und 4 trennen Aufbau (ganze Menge) und Nachermittlung (je Ressource) wie a) (1) bis (3). |
| P-3 INFO | unverändert | Nicht Gegenstand des Nachtrags. |

Neue Befunde der Nachschau:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Q-1 | HIGH | Eine Schutzmaßnahme ohne Beleg bleibt jetzt „wie nach (1) ohne Auftrag“, und nach (1) bleibt der Inhalt im Sollzustand. Keine Stelle sagt eindeutig, dass bis zum Beleg kein erweiternder Auftrag derselben Ressource schreibt. Die Sperre über den einschränkenden Auftrag entfällt mit diesem Auftrag; ob eine Konfliktsperre besteht, beantworten SPEC-676 Nr. 2 und Nr. 3 verschieden. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | `spec/specification.md` · SPEC-676 Nr. 1 e) (4) „wie nach (1) ohne Auftrag zurückgehalten“, Nr. 2 „`ABSENT` ohne Schutzmaßnahme sind ein Konflikt“, Nr. 3 „trotz Konfliktsperre ausgeführt“, SPEC-677 Nr. 1 „solange der einschränkende nicht `VERIFIED`“ | ja, nach dem Bau; heute prüft es kein Fall: `PRV-CT-19` und `PRV-CT-48` nennen den erweiternden Auftrag nicht | Regel übernommen, Schutzfolge der abgelösten nicht |
| Q-2 | INFO | `PRV-CT-46` nennt `REMOVAL_NOT_AUTHORIZED` nach „unabhängig von RETAIN/DISABLE/REMOVE“. Nach SPEC-675 Nr. 2 b) entsteht der Code allein bei `REMOVE`; bei `RETAIN` und `DISABLE` ist das Erhalten der Ressource kein Fehler. | Maintainability | `spec/specification.md` · `PRV-CT-46`, wortgleich in `slice-541` | ja, `PRV-CT-46` nach dem Bau | Tabelle und Fließtext verschieden genau |

**Failure-Szenario Q-1:** Nicht-IAM-Fachdomäne, Ressource ohne Vollständigkeitsbeleg. Ein lebender Bedarf verlangt
Mitglied X; der Auftrag `ADD_MEMBER` steht aus. Die Fachdomäne erfasst eine autorisierte Schutzmaßnahme mit höchster
`priority`, die X entzieht.

- Umsetzung A liest SPEC-676 Nr. 3 („trotz Konfliktsperre“): Die Ressource ist gesperrt, X wird nicht hinzugefügt.
- Umsetzung B liest SPEC-676 Nr. 2 wörtlich („ohne Schutzmaßnahme“): Es besteht kein Konflikt und keine Sperre. X bleibt
  im Sollzustand, der Auftrag besteht die Prüfungen nach SPEC-677 Nr. 2, und das Ziel gewährt den Zugriff, nachdem der
  Entzug autorisiert erfasst war.

B bricht [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
e): Nicht aufgelöste Konflikte „sperren betroffene Änderungen“, ausgenommen allein die Schutzmaßnahme, „deren sichere
Ausführung nachgewiesen ist“. `PROTECTIVE_MEASURE_BLOCKED` wird dabei gemeldet; der Ausfall ist also nicht still. HIGH
folgt aus dem ersten MR-005-Anker (zwei Umsetzungen, eine bricht eine Zusage).

**Abgrenzung Q-1:** Der unscharfe Wortlaut in Nr. 2 und Nr. 3 ist Bestand. Vor dem Nachtrag war das Verhalten ohne Beleg
offen; bestand der einschränkende Auftrag, hielt SPEC-677 Nr. 1 den erweiternden derselben `desiredVersion` zurück. Der
Nachtrag schließt diesen Weg aus. `iam` ist nicht betroffen, weil dort jede Ableitung den Beleg trägt. Eine Fachdomäne
kann den Auftrag über `ReleaseCheck` selbst zurückziehen; verlangt ist das an keiner gelesenen Stelle.

### Antworten zu den Prüffragen

1. **`REMOVAL_NOT_AUTHORIZED` und `WRITE_LOCKED`: eindeutig und gleich.** Mit lebendem Bedarf ist die Ressource
   bestätigt, und das Löschen endet mit `REMOVAL_NOT_AUTHORIZED`; ohne lebenden Bedarf ist sie mehrdeutig, und jeder
   Auftrag endet mit `WRITE_LOCKED`. Beide enden in `QUARANTINED`. Rest: Q-2.
2. **Zurückhalten ohne Auftrag: mit den Melde- und Auditpflichten vereinbar, in der Schutzfolge nicht (Q-1).**
   - [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
     g) verlangt die atomare Erfassung der Absicht, nicht eines Auftrags. Der Bedarf wird festgeschrieben, und
     SPEC-676 Nr. 1 a) (3) stellt mit dem Beleg den Auftrag.
   - Die Meldepflicht nach e) erfüllt `PROTECTIVE_MEASURE_BLOCKED`. SPEC-679 Nr. 2 trägt sie ohne Auftrag: `orderId` ist
     optional, „Schutzmaßnahmen“ stehen in der Aufzählung.
   - [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
     e) verlangt keine Entfernung bei unvollständigem Bedarf; das ist eingehalten.
   - SPEC-676 Nr. 3 und SPEC-677 Nr. 2 e) („soweit ein Auftrag besteht“) passen zur Meldung ohne Auftrag.
3. **`OPERATION_NOT_RELEASED` und `OWNERSHIP_MISSING`: widerspruchsfrei.** SPEC-675 Nr. 2 b) regelt die Ableitung (kein
   Löschauftrag, `REMOVAL_NOT_AUTHORIZED`), SPEC-677 Nr. 2 e) den bestehenden Auftrag. SPEC-681 nennt beide Zeitpunkte.
   SPEC-680 Nr. 2, `PRV-CT-09` und `PRV-CT-13` lesen sich als Fälle am Auftrag.
4. **P-2: behoben.**

### Inhalt der Entscheidung gegenüber R3

Der Text der ADR ist unverändert, und der Nachtrag widerspricht ihr nicht: Nr. 2 nennt für das Löschen keinen Code,
Nr. 4 verlangt die Sicherheitsmeldung auch bei „nicht belegten Bedarfslage“. **Der Inhalt der Entscheidung hat sich
nicht geändert.** Neu ist auf Ebene der Spezifikation, dass die Schutzmaßnahme ohne Beleg keinen Auftrag erhält;
die ADR sagt dazu nichts. Eine Vorlage an den Operator sollte diese Folge nennen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md`, SPEC-675 Nr. 2 b), SPEC-677 Nr. 2 d) und e), SPEC-681 | geprüft, ohne Befund |
| SPEC-681, neuer Vorrang der `iam`-Ausgänge nach SPEC-677 Nr. 2 e) (1) bis (3) | geprüft, ohne Befund |
| SPEC-676 Nr. 1 g), Zeilen 3 und 4 | geprüft, ohne Befund |
| Text von `PRV-CT-42` bis `-50` in Spezifikation und `slice-541` | gleich (eigener Hash-Vergleich) |
| Decken-Regel in den neuen Spec-Zeilen | geprüft, keine ADR-, Slice- oder Wellen-Nennung |
| `docs/plan/adr/`, `spec/lastenheft.md`, `spec/architecture.md` | seit R3 `372fdb473` unverändert |
| `docs/plan/planning/` (Nachtragszeilen in `slice-573` und `slice-541`) | geprüft, ohne Befund |

**Suchausdrücke:** `REMOVAL_NOT_AUTHORIZED`, `PROTECTIVE_MEASURE_BLOCKED`, `WRITE_LOCKED`, `OWNERSHIP_MISSING`,
`Konfliktsperre`, `desiredVersion` (SPEC-674 bis 682).

**Nicht geprüft:** unveränderte R3-Teile, Gates, Doku-Lauf und Produktläufe.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Regel übernommen, Schutzfolge der abgelösten nicht · Tabelle und Fließtext verschieden
genau.

## Verdikt

**Merge-blockierend:** ja — allein Q-1. P-1 und P-2 sind behoben, der Inhalt der Entscheidung ist gegenüber R3
unverändert. Q-1 betrifft die Spezifikation, nicht den Text der ADR.

**Übergabe:** Die Findings gehen an den Verfasser des Entwurfs (Architect), die Finding-Klassen zusätzlich in die
Closure von `slice-573`. Der Report ersetzt keine Verifikation.

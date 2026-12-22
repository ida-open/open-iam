# Review-Report: slice-315 — Folgepläne — 2026-12-22

**Review-Art:** Plan — gezielte Prüfung der neuen und geänderten Träger zu fünf Fragen des Auftrags.

**Gegenstand:** `traeger.patch` und `plan-traeger.patch` auf `b51e9506b` (Zweig `slice-315`). Neu: slice-578, slice-579,
slice-580. Geändert: slice-460, slice-510, slice-512, slice-513, slice-514, slice-522, slice-534, slice-535, slice-538,
slice-540, slice-541, Wellenplan 016, Roadmap, §1 und §2 von slice-315.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore).
- SPEC-203 Nr. 4, SPEC-222 Nr. 2, 3 und 5, SPEC-346 Nr. 2, SPEC-362 Nr. 6, SPEC-428 Nr. 3 bis 6, SPEC-446 Nr. 3 c),
  SPEC-470, SPEC-482 Nr. 5, SPEC-488.
- Verifikation von slice-315 (V-2), Ablaufnotiz zur Closure, `AGENTS.md`.

**Stand der Patches:** Auf `ca06922a5` lässt sich `plan-traeger.patch` nicht anwenden, weil slice-315 seine Tabelle der
Träger erst mit `fce49bb31` bekam. Auf `b51e9506b` passen beide nacheinander; das Doku-Werkzeug meldet dort 0 Befunde.
Gate-, Integrations- und E2E-Läufe gehörten nicht zum Auftrag.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `QUE-E2E-055` ist im zugewiesenen Teil nicht erfüllbar. slice-510 gibt den Fall dem Teil mit dem Quellenlauf. Der Fall löscht und entknüpft Identitäten im Betrieb; beides bindet erst slice-460, und slice-460 startet erst nach diesem Quellenlauf. Der Teil könnte nicht schließen. Für `BES-E2E-055` ist dieselbe Lage geregelt, hier nicht. | SPEC-367 `QUE-E2E-055`, SPEC-362 Nr. 4 | slice-510 §3 und §4; slice-460 §4 | ja — Lesen beider Trigger | Unerfüllbare Reihenfolge |
| F-2 | MEDIUM | Der Restore-Test nach SPEC-203 Nr. 4 d) (e) ist doppelt zugesagt: slice-534 nennt ihn als Lieferung, slice-580 auch. In slice-534 ist er zudem nicht erfüllbar, denn er verlangt `HELD` und die Freigabe. Die baut slice-535, und slice-534 wartet nicht auf ihn. | SPEC-203 Nr. 4 d) (e) | slice-534 §2; slice-580 §3 | ja — Lesen | Doppelte Zusage |
| F-3 | MEDIUM | §1 von slice-315 führt slice-535 und slice-540 als „zugesagt“, und die DoD-Zeile verlangt dort Lieferung mit eigenem Fall und Tag. Beide Pläne nennen die Position nirgends. Die Tag-Pflicht folgt den geprüften Kennungen; niemand wäre verpflichtet, die Position zu taggen. Die Zeile in slice-315 wäre bei der Closure falsch abgehakt. | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) Messmethode | slice-535 und slice-540, Bezug und §2 | ja — `grep` nach der Kennung | Verweis ohne Annahme beim Träger |
| F-4 | MEDIUM | slice-578 verweist Prüfpunkte nach Zeit an slice-514. Der sagt allein einen Prüfpunkt je Aufbewahrungslauf zu. Prüfpunkte im Abstand nach SPEC-222 Nr. 3 und die Wiederholung nach Signaturausfall trägt kein offener Plan. Auch Metrik und Logeintrag je Prüfpunkt nach Nr. 2 e) trägt keiner, obwohl slice-578 die Erzeugung baut. Folge: Der Betreiber hat keine Quelle für `lastKnownSequence`, und eine Kürzung des jüngsten Prüfpunkts bleibt unbemerkt. | SPEC-222 Nr. 2 e) und Nr. 3, SEC-97 | slice-578 §1; slice-514 §2 | ja — `grep` nach SPEC-193 und SEC-97 in `open/` ohne Treffer | Verweis ohne Annahme beim Träger |
| F-5 | MEDIUM | Zwei Bedingungen fehlen beim wartenden Slice. slice-510 fährt L-3 und den zweiten Lauf von `BES-E2E-055` mit `RestoreNotice`, wartet aber nicht auf slice-578. slice-513 kann schließen, ohne dass slice-580 fertig ist; die Bindung steht allein in slice-580 und in der Roadmap. Ein Release ginge dann ohne gemessenes RPO und RTO hinaus. | SPEC-203 Nr. 4, BES-E2E-055 | slice-510 §4; slice-513 §5 | ja — Lesen | Bindung nur auf einer Seite |
| F-6 | MEDIUM | slice-579 behandelt die Textform als offen und lässt Hexadezimaltext zu. SPEC-446 Nr. 3 c) legt sie fest: Bytefolgen hält ein Modul als `TEXT` in Base64url; SPEC-470 ergänzt „ohne Auffüllzeichen“. `principalKey` ist das Ergebnis eines HMAC, also eine Bytefolge. Der Code weicht ab. Offen ist allein der Umgang mit dem Bestand. So geschrieben, kann der Plan die Abweichung des Codes zur Norm machen. Dieselbe Aussage steht in slice-315 §1. | SPEC-446 Nr. 3 c), SPEC-470, SPEC-346 Nr. 2 | slice-579 §1, §3 K-3, §4, §6; slice-315 §1 | ja — Lesen; `PrincipalRecords.kt` · `HexFormat` | Festlegung aus dem Code statt aus der Spezifikation |
| F-7 | MEDIUM | R-5 in slice-578 entscheidet eine offene Norm. Der Start soll scheitern, wenn der Signierer nach dem Restore ausfällt. SPEC-222 Nr. 3 zählt den Prüfpunkt nach einem Restore zu den Zeitpunkten, bei deren Signaturausfall die Appends weiterlaufen und das Framework wiederholt. SPEC-222 Nr. 5 d) („sofort“) und SPEC-428 Nr. 3 sprechen für das Scheitern. | SPEC-222 Nr. 3 und Nr. 5 d), SPEC-428 Nr. 3 und Nr. 4 | slice-578 §3 R-5, §4 | nein — zwei Lesarten | Plan greift der Spezifikation vor |
| F-8 | MEDIUM | slice-510 trägt SPEC-362 Nr. 6 f) bis auf einen Zweig: Bei der Art `create` gilt dieselbe Angabe über Quelle, `keyId` und Suchwert, nicht über Objekt und Name. Q-7 bis Q-9 und `QUE-E2E-055` prüfen allein Objekt und Name. Fehlt der Zweig im Code, bleiben alle Fälle grün, und nach dem Restore bestehen zwei Zurückhaltungen, oder der Start scheitert. | SPEC-362 Nr. 6 f) | slice-510 §3 | ja — Zelle unten unter `make test` | Tragende Stelle ohne Fall |
| F-9 | LOW | Die Frage an den Architect in slice-578 nennt nur L unter r. Schon bei L gleich r reicht die Lücke nach SPEC-222 Nr. 5 b) von r + 1 bis r, ist also leer. Das ist der Normalfall ohne verlorenen Prüfpunkt. | SPEC-222 Nr. 5 b) | slice-578 §4 und §6 | nein | Plan greift der Spezifikation vor |
| F-10 | LOW | slice-514 führt F58 weiter unter „Berührte Spec-Stellen“. Seine DoD verlangt zu jeder solchen Stelle einen Fall; den liefert jetzt slice-578. | SPEC-222 Nr. 2 c) | slice-514, Kopf | ja — Lesen | Doppelte Zusage |

## Fertiger Wortlaut

**F-1.** In slice-510 §4 den Satz „Q-7 bis Q-9 und `QUE-E2E-055` übernimmt der Teil …“ ersetzen:

> Q-7 bis Q-10 übernimmt der Teil, der als erster eine Zurückhaltung schreibt; das ist der Quellenlauf. `QUE-E2E-055`
> braucht das produktive Löschen und Entknüpfen und läuft deshalb in slice-460.

Die Zeile `QUE-E2E-055` in slice-510 §3 entfällt. In slice-460 §3 kommt hinzu:

> | `SPEC-362` Nr. 6 e) und f) | `QUE-E2E-055` mit allen drei Fällen über Restore und Initialisierung, auf dem
> Zusammenführen aus slice-510. Rot unter den Mutationen von Q-7 bis Q-9 (E2E). |

**F-2.** In slice-534 §2 „der Restore-Test nach `SPEC-203` Nr. 4 d) (e) und `SEC-528`“ ersetzen:

> und `SEC-528` (a) und (b). Den Restore-Test nach `SPEC-203` Nr. 4 d) (e) fährt slice-580; `SEC-528` (c) und (d) trägt
> slice-535.

`SPEC-203` Nr. 4 d) (e) entfällt im Kopf von slice-534. In slice-580 §3 lautet der Satz nach der Tabelle:

> T-11 schreibt dieser Slice. Er stützt sich auf die Fälle `LC-E2E-015` aus slice-534 und `LC-E2E-017` aus slice-535.

In slice-315 §1 nennt die Zeile zu den vier Einschränkungen zusätzlich slice-580 als Träger des Restore-Tests.

**F-3.** Je ein Satz im zugehörigen Liefer-Punkt, dazu die Position im Bezug.
Links beim Einsetzen an die Tiefe anpassen.

slice-535, „Zurückhalten“:

> `LC-E2E-017` trägt zusätzlich den Tag zu
> [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a):
> Ein erlaubender Auftrag wartet nach dem Restore bis zur Freigabe,
> ein Entzug läuft sofort, beides im Ziel gelesen.

slice-540, „Restore-Sperre und Schutzoperation“:

> Ein Fall mit dem Tag zu
> [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a)
> stellt eine Sicherung mit einer alten externen Entscheidung wieder her: Sie wird nicht
> reaktiviert, und bis zur Freigabe der Sperre entsteht keine neue Erlaubnis.

slice-534, slice-538 und slice-541 nennen die Position im Bezug; dort genügt die vorhandene Tag-Pflicht.

**F-4.** In slice-578 die berührten Stellen auf „`SPEC-222` Nr. 2 c) bis e) und Nr. 5 …“ erweitern und in §3 ergänzen:

> | R-14 | Restore eines Mandanten und der Installation, je mit und ohne Observability-Adapter | je Prüfpunkt die Metrik
> `blf.audit.checkpoint` und ein Logeintrag `INFO` mit `sequence` und `tenant_id` bzw. `scope`, ohne Inhalte | Meldung
> ausgelassen bzw. ohne `sequence` | Unit |

Der Audit-Liefer-Punkt nennt dann R-1 bis R-6 und R-14. In slice-514 §2 den ersten Liefer-Punkt ergänzen:

> Derselbe Worker erzeugt je Mandant und für die Installation Prüfpunkte im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` und
> wiederholt nach einem Signaturausfall nach `SPEC-222` Nr. 3; `SEC-97` belegt es.

**F-5.** In slice-510 §4, „Einplanung“, einen Punkt ergänzen:

> - slice-578 liegt in `done/`: L-3 und der zweite Lauf von `BES-E2E-055` initialisieren auch mit `RestoreNotice`.

In slice-513 §5 ergänzen:

> slice-580 liegt in `done/`, und der Release-Nachweis nennt seinen Lauf mit RPO und RTO.

**F-6.** In slice-579 §1, „Herkunft“, die Aussage zur fehlenden Textform ersetzen:

> `principalKey` ist eine Bytefolge und steht nach `SPEC-446` Nr. 3 c) als `TEXT` in Base64url, ohne Auffüllzeichen
> (`SPEC-470`), also mit 43 Zeichen. `PrincipalKeys.key` in `PrincipalRecords.kt` speichert dagegen 64
> Hexadezimalzeichen. Der Code weicht ab.

In slice-579 §4 die ersten drei Sätze der „Einplanung“ ersetzen:

> Der Nachtrag des Architects gilt auf `main`. `SPEC-346` Nr. 2 nennt die Form aus `SPEC-446` Nr. 3 c) ausdrücklich, und
> der Umgang mit Zeilen und Ruheeinträgen in Hexadezimalform ist festgelegt, auch nach dem Restore einer älteren
> Sicherung. K-4 und K-5 bekommen Erwartung, Mutation und Stufe. K-3 bleibt nur, wenn der Nachtrag das Abweisen nennt.

Der Satz „Legt er Hexadezimaltext fest …“ entfällt; §6 nennt allein den Umgang mit dem Bestand als offen.
In slice-315 §1:

> Die Textform von `principalKey` gleicht dieser Slice nicht an: Der Code speichert Hexadezimaltext, `SPEC-446` Nr. 3 c)
> verlangt Base64url.

**F-7 und F-9.** In slice-578 §4 die „Einplanung“ ersetzen, §6 entsprechend:

> Der Architect hat festgelegt oder bestätigt: was für eine Kette ohne Ereignis und ohne Prüfpunkt gilt; welche Grenzen
> `gap` bei L gleich und unter r trägt; ob der Start scheitert oder der Prüfpunkt nachgeholt wird, wenn der Signierer
> beim Prüfpunkt nach dem Restore ausfällt (`SPEC-222` Nr. 3 gegen Nr. 5 d)). R-1 und R-5 bekommen danach ihre
> Erwartung.

**F-8.** In slice-510 §3 ergänzen; die DoD nennt die Zelle über den Abschnitt schon mit:

> | Q-10 | wie Q-7 und Q-8 für die Art `create`: H0 und H1 mit gleicher Quelle, `keyId` und gleichem Suchwert; dazu je
> ein H1 mit anderer Quelle und mit anderem Suchwert | bei Gleichheit wie Q-7 bzw. Q-8; sonst bestehen beide | Vergleich
> für `create` ausgelassen bzw. ohne Quelle | Unit, Integration |

**F-10.** Im Kopf von slice-514 entfällt die Zeile „Festlegung aus slice-558 §3 (F58) …“.

## Antworten auf die fünf Fragen

| Frage | Antwort |
|---|---|
| Rest von [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) lückenlos und ohne Doppelung? | Jeder Teil hat einen Träger. Nicht verbindlich angenommen ist er in slice-535 und slice-540 (F-3), doppelt ist der Restore-Test (F-2), und die Meldung der Prüfpunkte fehlt (F-4). |
| Trägt slice-510 SPEC-362 Nr. 6 f)? | Ja, bis auf den Zweig `create` (F-8). Der E2E-Fall gehört nach slice-460 (F-1). |
| Reihenfolge und Trigger? | Ein Kreis: `QUE-E2E-055` (F-1). Zwei Bedingungen fehlen (F-5). slice-315 wartet auf keinen der neuen Slices; laufende Arbeit hält nichts auf. slice-578 vor slice-541 ist sachlich nötig. |
| F58 von slice-514 nach slice-578? | Richtig: slice-578 baut die erste Erzeugung eines Prüfpunkts. Ein Rest bleibt im Kopf von slice-514 (F-10). |
| Vorgriff auf die Spezifikation? | R-5 (F-7) und die offen gelassene Hexadezimalform (F-6). |

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| slice-512, `RCV-E2E-001` bis `RCV-E2E-007` und Gegenproben gegen SPEC-488 | ohne Befund |
| slice-580, T-1 bis T-12 gegen SPEC-203 Nr. 4 a) bis d) | außer F-2 ohne Befund |
| slice-578, R-7 bis R-13 gegen SPEC-428 Nr. 3 d) bis g), SPEC-482 Nr. 5 | ohne Befund |
| slice-522, Abgrenzung zu slice-578 | ohne Befund |
| slice-460, Zeile zu SPEC-125 e) | ohne Befund |
| Q-7 bis Q-9 gegen SPEC-362 Nr. 6 b) und f) | richtig abgeleitet |
| Start-Trigger in slice-514, 522, 534, 535, 538, 540, 541 | Bedingung zu slice-578 steht in jedem; kein Kreis |

Ein Hinweis ohne Befund: slice-579 soll vor dem ersten Schreiber einer Zuordnung liegen. Welcher Slice das ist, nennt
heute kein offener Plan; slice-532 schließt die schreibenden Operationen aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 8 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** „Verweis ohne Annahme beim Träger“ (F-3, F-4) und „Bindung nur auf einer Seite“ (F-5) sind
verwandt mit V-2 der Verifikation. Sie wurden deshalb für alle geänderten Pläne geprüft; weitere Stellen fand ich dort
nicht.

## Verdikt

**Blockierend:** ja, für das Einsetzen der Patches. Der Code von slice-315 und seine Abschlussläufe sind nicht
betroffen.
Vor der Closure von slice-315 nötig sind F-2, F-3 und die Berichtigung in §1 zu F-6, weil seine DoD-Zeile auf die
Zusagen der Träger baut. Die übrigen Korrekturen gehören in denselben Commit, da der Wortlaut vorliegt.

**Übergabe:** an den Planner. F-7 und F-9 sowie der Bestand zu F-6 gehen vor `next/` an den Architect.

# Review-Report: Spezifikationsentwurf zu den Läufen der Pseudonymisierung — 2026-12-24

**Review-Art:** Spezifikation — Entwurf gegen Lastenheft, geltende Spezifikation, ADRs und den gebauten Speicher.

**Gegenstand:** Entwurf `s280-spec.md` mit `s280-spec.patch` (Spezifikation und Sicht), angewendet auf `main`,
Commit `f1f59b81a`. Er folgt aus F-4 des Planreviews zu `slice-280`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- SPEC-004, SPEC-123, SPEC-236, SPEC-240, SPEC-241, SPEC-242, SPEC-248, SPEC-252, SPEC-441 Nr. 4 d), SPEC-484, SPEC-486
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)
- Code: `RecordPseudonymKeyStore.kt`, `PostgresRegisteredObjectStore.kt` · `removeForms`, `Reidentification.kt`

**Maßstab.** Es blockieren allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen die Decken-Regel und eine
Zusage ohne Prüfform.

**Gefahren** ist allein d-check auf dem Stand mit dem Patch: 0 Befunde. Alles andere ist gelesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **Die neuen Punkte (2) und (3) widersprechen sich bei einem Schlüssel, den `activeKeyId` nennt, der aber nicht aktiv sein kann.** Bei zu kurzer Länge trägt er keine Marke: Nach (2) entsteht sein Datensatz mit `activatedAt`, nach (3) mit Nr. 5 ohne. Für den `MAC`-Zweck deckt Nr. 5 außerdem nicht ab, dass `keys` den genannten Schlüssel nicht oder mit anderem Zweck führt. **Fehlerszenario:** Der Provider nennt kurz einen Schlüssel von 64 Bit, wie in `PSEUDO-E2E-015`. Nach (2) wird er der erfasste aktive. Weil sein `validFrom` später ist, löst ihn kein früherer mehr ab; `REKEY_VAULT` wartet, bis der Betreiber einen neuen Schlüssel einführt. | SPEC-236 Nr. 3 und Nr. 5 | Patch, SPEC-236 Nr. 4 b) (2) und (3) | ja — `make test`, Zelle A11 | Regeln mit Überschneidung |
| F-2 | MEDIUM | **Offen ist, ob der erfasste aktive Schlüssel „wechselt“, wenn vorher keiner erfasst war.** Mit (3) ist das ein gewöhnlicher Fall: Beim ersten Abgleich ist `activeKeyId` nicht bestimmbar, beim zweiten nennt sie S2. **Fehlerszenario:** Liest der Bau das nicht als Wechsel, erhalten Tresoreinträge aus der Zeit unter S1 nie einen Suchschlüssel unter S2. Nach der Vernichtung von S1 findet eine Anlage den Eintrag nicht mehr und vergibt zum selben Klartext ein zweites Token. | SPEC-241 Nr. 2 a) und Nr. 3 | Patch, SPEC-241 Nr. 2 a) | ja — `make test`, neue Zelle A13 | Übergang ohne Ausgangszustand |
| F-3 | LOW | SPEC-241 Nr. 2 c) sagt weiter für jeden Lauf „sein Fortschritt (`processed`, `total`) ist abfragbar“. Das passt nicht zu `total` allein bei `REKEY_VAULT`. | Patch, SPEC-241 Nr. 2 d) | SPEC-241 Nr. 2 c) | ja — Lesung | Nachbarstelle nicht nachgezogen |
| F-4 | LOW | Die Sicht wendet nach der Änderung die Sätze zum fehlenden und zum nicht genannten Schlüssel auf beide Laufarten an. `PURGE_KEY_FORMS` ruft den Provider aber nicht auf. | Patch, SPEC-241 Nr. 2 d) | Patch, `spec/architecture.md`, erster Abschnitt | ja — Lesung | Nachbarstelle nicht nachgezogen |
| F-5 | LOW | Teil B nennt SPEC-240 Nr. 2 nicht und hat keine Zelle für die Neuanlage nach einem Restore und für zwei Läufe zum selben Schlüssel. Der Entwurf sagt zu beidem etwas zu. | SPEC-240 Nr. 2 | Entwurf, Abschnitte 3 und 4 | ja — Zählung | Zusage ohne Zelle |
| F-6 | LOW | Die Grenze in d) sagt nicht, wie lange die zurückgebliebenen Formen bestehen. Dem Nutzer wird sie nicht genannt, obwohl der Entwurf sie als „akzeptiert“ führt. | SPEC-240 Nr. 1 | Patch, SPEC-241 Nr. 2 d); Entwurf, Abschnitt 6 | nein — Lesart | Hinnahme ohne Vorlage |

## Fertiger Wortlaut

**F-1, SPEC-236 Nr. 4 b) (2), letzter Satz:** „Sonst trägt der Datensatz `activatedAt` genau dann, wenn die Sicht den
Schlüssel als aktiven nennt und `activeKeyId` nach (3) bestimmbar ist.“

**F-1, (3), erster Satz, Anfang:** „Ist `activeKeyId` für einen Zweck nicht bestimmbar (Nr. 5) oder führt `keys` den
genannten Schlüssel nicht oder mit anderem Zweck, erfasst der Abgleich …“

**F-2, SPEC-241 Nr. 2 a), nach „wechselt (SPEC-236 Nr. 4 b)“:** „, auch von keinem auf einen“. Die Ausnahme für die
erste Erfassung eines Mandanten bleibt. Der zusätzliche Lauf schadet nicht, er ist idempotent.

**F-3, SPEC-241 Nr. 2 c):** „sein Fortschritt (`processed`, bei `REKEY_VAULT` auch `total`) ist abfragbar“.

**F-4, Sicht:** „Bei `REKEY_VAULT` gilt: Fehlt kein als gebraucht erfasster Schlüssel und nennt eine Instanz den
erfassten aktiven Schlüssel nicht, zählt der Versuch nicht …“

**F-6, SPEC-241 Nr. 2 d), am Ende:** „Sie bestehen, bis das Objekt gelöscht wird oder ein späterer Lauf für denselben
Schlüssel sie entfernt; die des geltenden Stands auch nur, bis eine Mutation den Wert setzt oder entfernt.“

**F-6, Entwurf, Abschnitt 6, zur Kenntnis:** „Läuft eine Änderung gerade, während ein Schlüssel vernichtet und danach
aufgeräumt wird, können einzelne alte Suchwerte stehen bleiben. Niemand kann sie mehr einem Klartext zuordnen, und das
System benutzt sie nicht. Mit dem Objekt werden sie gelöscht.“

## Zellen

A10, A11, A12, B1, B2 und B3 stehen auf der richtigen Stufe; ihre Mutationen treffen. Zu ergänzen:

| Zelle | Klasse | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| A11, dazu | `activeKeyId` nennt einen Schlüssel von 64 Bit; einen, den `keys` nicht führt; einen mit anderem Zweck | kein `activatedAt`, kein Lauf; der erfasste aktive bleibt | Unit | `activatedAt` allein nach `activeKeyId` |
| A13 | erster Abgleich ohne bestimmbaren aktiven `MAC`-Schlüssel, zweiter nennt S2 | `REKEY_VAULT` je `TOKENIZED`-Attribut nach dem zweiten; keiner nach dem ersten, außer die Zeile wechselt | Unit | Wechsel verlangt einen früheren erfassten aktiven |
| B4 | Restore auf einen Stand vor der Vernichtung, Formen beider Ablagen unter dem Schlüssel; danach erfasst der Abgleich `DESTROYED` erneut | der Lauf entsteht im Schritt des Restore; beide Läufe enden mit `COMPLETED`, keine Form bleibt, die Summe von `processed` ist die Zahl der Formen | E2E | Restore legt keinen Lauf an; ein Lauf zählt Formen des anderen |

In Abschnitt 3 des Entwurfs kommt `SPEC-240` Nr. 2 zu Teil B. Dass M2 (b) zu Teil C gehört, ist richtig; der Planreview
hatte sie Teil B zugeordnet.

## Antworten

| Frage | Ergebnis |
|---|---|
| `total` entfällt | Richtig und besser als der Vorschlag im Planreview. Das Lastenheft verlangt nachvollziehbaren Fortschritt allein für den Migrationsauftrag; `total` = `processed` läse sich an einem stehenden Lauf als fertig |
| `destroyedKeyId` | Nötig: `removeForms` verlangt die `keyId`, und der Lauf trug sie bisher nirgends. Sie ist eine Kennung, kein Schlüsselmaterial |
| Abgleich ohne aktiven Schlüssel | Richtig: Das Lastenheft vernichtet den Schlüssel ohne Nachfolger. Ohne (3) entstünde der Lauf nie. Zu schärfen nach F-1 und F-2 |
| `activatedAt` = `validFrom` | Richtig: gleich auf jeder Instanz und nach einem Restore; eine alte Sicht macht den früheren Schlüssel nicht wieder zum aktiven |
| Kein Weg zurück zu einem früher eingeführten Schlüssel | Hinnehmbar: Mutationen und Gleichheit gehen weiter, allein `REKEY_VAULT` wartet. Der Ausweg gehört in `docs/user/pseudonymisierung.md` |
| Grenze im letzten Satz von d) | Vereinbar mit „Löschen und Vernichten“: Verlangt ist, dass das Pseudonym nicht mehr bestätigbar ist, nicht dass keine Form bleibt. Neue Formen unter dem Schlüssel entstehen nicht, `@Unique` trifft sie daher nicht. Das Löschen des Objekts nimmt sie mit |
| ADR nötig? | Nein. [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) legen weder Fortschritt noch Wert der Aktivierung fest. [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md), im Entwurf nicht genannt, lässt dem Lauf ausdrücklich seine eigenen Regeln zum Fortschritt. [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) verlangt nur, dass `PURGE_KEY_FORMS` keinen `sealKeyId` trägt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Geschlossene Listen | geprüft, ohne Befund: Laufarten, Zustände, Ereignisse und Gründe bleiben; die Felder in SPEC-123, SPEC-252 und SPEC-484 sind angeglichen |
| Instanzen mit verschieden alter Sicht | geprüft, ohne Befund: Der Stand wächst allein, und das spätere `validFrom` entscheidet |
| Zwei Läufe zum selben Schlüssel | geprüft, ohne Befund: Jede Form löscht und zählt genau eine Transaktion. `removeForms` sperrt vor dem Löschen und liest hinter einer gleichzeitig gelöschten Zeile weiter; 0 heißt deshalb nicht bloß „von einem anderen gelöscht“ |
| Wiederaufnahme | geprüft, ohne Befund: Zählen und Löschen stehen in einer Transaktion |
| Gebauter Speicher | geprüft, ohne Befund: `RecordPseudonymKeyStore.kt` nimmt einen ersten Datensatz mit Marken ohne `activatedAt` an |
| Decken-Regel | geprüft, ohne Befund: Der Patch nennt weder ADR noch Slice |
| Aufteilung A und B | geprüft, ohne Befund außer F-5: Die Lauftabelle braucht `destroyedKeyId` und die nullbaren Felder schon in Teil A |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Regeln mit Überschneidung · Übergang ohne Ausgangszustand · Nachbarstelle nicht
nachgezogen · Zusage ohne Zelle · Hinnahme ohne Vorlage

## Verdikt

**Vorlage blockiert:** nein. Kein Widerspruch zum Lastenheft oder zu einer ADR. F-1 bis F-4 und F-6 sind Einfügungen mit
fertigem Wortlaut und gehören vor der Vorlage in den Entwurf, F-5 in den Plan. Eine Nachschau ist nicht nötig, wenn der
Wortlaut übernommen wird.

**Übergabe:** F-1 bis F-4 und F-6 gehen an den Verfasser des Entwurfs, F-5 an den Planner. Der Report ersetzt keine
Verifikation.

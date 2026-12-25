# Review-Report: Spezifikation zu den Läufen der Pseudonymisierung, drei offene Fragen — 2026-12-24

**Review-Art:** Spezifikation — Entwurf gegen Lastenheft, ADRs, die übrige Spezifikation und den Code, der ihr folgt.

**Gegenstand:** Drei Änderungen an `main`, Commit `05424ecad`, nacheinander angewendet: Zusatz für `slice-280` (`total`
und `cursor` fehlen vor der ersten Gruppe), Teil 739 (Restore und vernichteter Schlüssel), Teil 740 (`total`,
`unreadable`). Dazu die Herleitung des Architects mit den Zellen B13a bis B13d und C12 bis C20.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-004, SPEC-123, SPEC-164, SPEC-213, SPEC-222 Nr. 5, SPEC-235 bis SPEC-242, SPEC-252, SPEC-386 Nr. 6, SPEC-441,
  SPEC-484
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)
- Code: `ReadableEqualityForms.kt`, `RecordPseudonymKeyStore.kt`, `PseudonymVault.kt`,
  `PostgresRegisteredObjectStore.kt` · `page`

**Gefahren** ist allein d-check mit allen drei Änderungen: 0 Befunde. Kein Test, kein Build, keine Messung.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **Teil 740: Die Zählung in der Transaktion der ersten Gruppe hält Sperren, die andere Schreiber aufhalten.** Diese Transaktion nimmt den Rechtezähler als erste Anweisung geteilt, dazu den Mandantensatz. Eine wartende Erhöhung hat Vorrang vor späteren geteilten Sperren. **Fehlerszenario:** Während der Lauf eine Million Objekte in Seiten zählt, will eine Mutation den Rechtezähler erhöhen. Sie wartet bis zum Ende der Zählung, und hinter ihr jede weitere ändernde Transaktion des Mandanten. Führt außerdem eine Instanz noch den früheren Schlüssel, gibt sie die Gruppe alle 60 s zurück; prüft sie die Schlüssel erst nach dem Zählen, zählt sie jedes Mal neu. | SPEC-386 Nr. 6, SPEC-241 Nr. 2 b) | SPEC-241 Nr. 2 e) | ja — E2E mit zweiter Verbindung während der Zählung | Lange Arbeit unter Sperre |
| F-2 | MEDIUM | **Teil 740: Zusage ohne Prüfform.** Die Spezifikation sagt `total`, seinen Endwert und `unreadable` samt `COMPLETED` zu; kein Szenario in SPEC-242 nennt sie. Die Zellen C12 bis C20 stehen allein in der Herleitung, und C19 ist ein E2E-Fall ohne Szenario. **Fehlerszenario:** Die Abdeckungsmatrix zeigt die Zusage nicht, und ein Lauf, der unlesbare Einträge still übergeht, besteht jedes Szenario. | Skill, Spec-Review; SPEC-242 | `PSEUDO-E2E-009`, `PSEUDO-E2E-012` | ja — Suche nach `unreadable` in SPEC-242 | Zusage ohne Prüfform |
| F-3 | LOW | **Teil 739: Der Verweis auf SPEC-236 Nr. 3 a) trägt den Satz nicht.** Dass `keys` einen vernichteten Schlüssel weiter nennt, sagt SPEC-236 Nr. 1 a), geprüft durch `PKP-CT-01`. Was gilt, wenn ein Provider das verletzt, sagt der Entwurf nicht. Es ist sicher, siehe unten. | SPEC-236 Nr. 1 a), Nr. 5 | SPEC-240 Nr. 2 | nein — Lesart | Verweis trifft die Regel nicht |
| F-4 | LOW | Teil 740, e), letzter Satz: SPEC-236 Nr. 7 deckt die Siegelung, nicht die Suchschlüssel. Für sie gelten SPEC-237 Nr. 4 und SPEC-236 Nr. 5. | SPEC-237 Nr. 4 | SPEC-241 Nr. 2 e) | nein — Lesart | Verweis trifft die Regel nicht |
| F-5 | LOW | Der neue Teil von `PSEUDO-E2E-012` hat zwei mögliche Träger: B13a in `slice-739` und P4 in `slice-707`, der nicht auf `slice-739` wartet. | SPEC-242 | Pläne von `slice-739`, `slice-707` | nein — Lesart am Plan | Träger nicht genannt |

## Wortlaut

**Zu F-1**, SPEC-241 Nr. 2 e), statt „`total` ist die Zahl der Objekte des Typs, gezählt in der Transaktion der ersten
Gruppe. Danach zählt der Lauf nicht neu, auch nicht nach einer Übernahme oder Wiederaufnahme.“:

> `total` ist die Zahl der Objekte des Typs. Der Lauf zählt sie nach der Übernahme in einer eigenen Lesetransaktion ohne
> Sperre, wenn die Voraussetzungen nach b) erfüllt sind, und schreibt sie mit der ersten Gruppe fest. Danach zählt er
> nicht neu, auch nicht nach einer Übernahme oder Wiederaufnahme. Scheitert der Versuch vor der ersten Gruppe, zählt der
> nächste erneut.

In der Historie „zählt die Objekte des Typs vor der ersten Gruppe“ statt „in der Transaktion der ersten Gruppe“. Der
Zusatz für `slice-280` bleibt unverändert richtig. Zelle C12, rote Mutation, anfügen: „; Zählung in der Transaktion der
Gruppe“, geprüft an der Zahl der Transaktionen.

**Zu F-2:**

- `PSEUDO-E2E-009`, Erwartung, nach „nach dem Commit der ersten Gruppe `RUNNING`“ einfügen:

  > ; nach dem Anlegen fehlen `total` und `unreadable`, nach der ersten Gruppe sind `processed` 500 und `total` 501, mit
  > `COMPLETED` beide 501, `unreadable` ist 0

- `PSEUDO-E2E-012`, Erwartung, anfügen:

  > ; ist der vernichtete der `VAULT`-Schlüssel der wiederhergestellten Zeile und nennt der Provider einen späteren als
  > aktiven, wechselt der erste Abgleich die Zeile, und die Läufe `REKEY_VAULT` enden `COMPLETED` mit `unreadable`
  > gleich der Zahl der Objekte mit einem Eintrag unter ihm; deren Rückführung ist `REIDENTIFICATION_NOT_POSSIBLE`,
  > die der übrigen gelingt (SPEC-241 Nr. 2 f))

**Zu F-3**, SPEC-240 Nr. 2, „(SPEC-236 Nr. 3 a))“ ersetzen durch „(SPEC-236 Nr. 1 a))“, „Der erste Abgleich nach der
Initialisierung (SPEC-236 Nr. 4)“ durch „Der erste Abgleich nach der Initialisierung, der `keys` lesen kann (SPEC-236
Nr. 4),“, und nach „gilt für zurückgekehrte Formen Nr. 3“ einfügen:

> . Fehlt der Schlüssel entgegen SPEC-236 Nr. 1 a) in `keys`, erfasst der Abgleich nichts und es entsteht kein Lauf;
> auch dann ist der Schlüssel nicht lesbar, seine Formen zählen nicht, und war er als gebraucht erfasst, gilt
> SPEC-236 Nr. 5

**Zu F-4**, letzter Satz von e): „(SPEC-236 Nr. 5 und Nr. 7, SPEC-237 Nr. 4)“.

**Zu F-5**, Plan von `slice-739`: B13a trägt den Teil „vernichteter `MAC`-Schlüssel“ aus `PSEUDO-E2E-012`, C19 in
`slice-740` den Teil „`VAULT`-Schlüssel“; `slice-707` nennt beide als Ausnahme.

## Antworten auf die Schwerpunkte

| Frage | Ergebnis |
|---|---|
| Erkennt der Abgleich die Vernichtung nach jedem Restore? | Ja. Formen, Läufe und erfasster Stand liegen in einer Datenhaltung und kommen aus einem Stand zurück. War die Vernichtung erfasst, kommt der Lauf mit; war sie es nicht, unterscheidet sich `keys` vom Stand |
| Und wenn der Provider den Schlüssel nicht mehr nennt? | Das verletzt SPEC-236 Nr. 1 a). Es entsteht kein Lauf, und die Formen bleiben liegen, bis der Betreiber den Schlüssel wieder als vernichtet nennt. Genutzt werden sie nicht; war er als gebraucht erfasst, scheitern Mutationen mit `PSEUDONYMIZATION_UNAVAILABLE` |
| Arbeitet vorher jemand unter dem zurückgekehrten Stand? | Nein. Policy und Regeln filtern an `keys` des Providers, nicht am erfassten Stand (`ReadableEqualityForms`); ein vernichteter wie ein fehlender Schlüssel fällt weg. Neue Formen und das Öffnen brauchen den Provider ebenso |
| Verlangt das Lastenheft das Entfernen vor der Annahme von Anfragen? | Nein. Die Boundary „Restore“ gilt dem gelöschten Objekt und seinem Zusatzwissen; das leistet weiter das Löschprotokoll |
| `total` nie kleiner als `processed`? | Ja. Die Gruppe hebt `total` in derselben Transaktion an; Löschungen senken nur `processed` gegenüber `total`, und mit `COMPLETED` sind beide gleich |
| Dauer der Zählung | `page` liest Kennung und Version über den Primärschlüssel; eine Million Objekte sind 1000 Seiten. Die Lease von 300 s ist nach dieser Größe kein Engpass, gemessen ist es nicht. Das Risiko in §6 von `slice-740` bleibt richtig. Schwerer wiegt die Sperre, F-1 |
| `COMPLETED` trotz unlesbarer Einträge gegen das Lastenheft | Vereinbar. a) macht die Vernichtung unumkehrbar. „Nach dem Abschluss scheitert keine Rückführung“ gilt für die Vernichtung nach dem Abschluss. Die Quarantäne nennt das Lastenheft für einen Fehler, nach dem der Auftrag auf eine Wiederaufnahme wartet; hier hilft keine. Der Nutzer entscheidet das trotzdem ausdrücklich, weil der Wortlaut „Fehler, den die Wiederholung nicht behebt“ auch anders gelesen werden kann |
| Vernichtungssperre für den alten Schlüssel | Hält. Übergangen wird ein Eintrag allein, wenn sein eigener Schlüssel schon vernichtet ist. Für jeden noch bestehenden Schlüssel V gilt nach `COMPLETED` weiter: Kein Eintrag trägt ihn |
| Port und Signaturstand | Kein Driven Port ändert sich: `reseal` nimmt dieselbe Siegelung mit weniger Suchschlüsseln an. `PseudonymizationRunView` und das Laufereignis bekommen `unreadable`; der Signaturstand ändert sich, und der Plan von `slice-740` muss das nennen |
| ADR nötig? | Nein. Weg, Port und Vertrauensgrenze bleiben. [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 3 („nach einem Restore erneut“) ist erfüllt |

## Folge für slice-280

- Der Zusatz beantwortet N-2 der Nachschau: `REKEY_VAULT` entsteht ohne `total` und ohne `cursor`, A3 prüft das, beide
  Spalten dürfen leer sein. Der Bau hängt an keiner offenen Frage mehr, sobald der Zusatz auf `main` steht.
- **Spalte `unreadable`:** `slice-280` legt sie an, wenn der Nutzer Frage 1 bis zum Bau der Tabelle mit „fertig werden
  und anzeigen“ beantwortet hat, als leere Zahl und ohne Schreiber. Sonst ergänzt `slice-740` sie mit eigenem
  Migrationspaar. Warten muss `slice-280` darauf nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel | geprüft, ohne Befund: kein Verweis auf ADR oder Slice in den drei Änderungen |
| Leerer Lauf nach Restore | geprüft, ohne Befund: folgt SPEC-241 Nr. 2 d) |
| `restoreId`, wiederholte Initialisierung | geprüft, ohne Befund: Der Abgleich hängt nicht an der Restore-Angabe |
| Abgrenzung unlesbar und fehlend | geprüft, ohne Befund: Ohne erfasste oder genannte Vernichtung zählt der Versuch weiter |
| Auffindbarkeit nach übergangenem Eintrag | geprüft, ohne Befund: Der Text in Nr. 3 warnt vor der Vernichtung des früheren `MAC`-Schlüssels |
| Zellen B13b bis B13d, C13 bis C18, C20 | geprüft, ohne Befund: Erwartung und Mutation passen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lange Arbeit unter Sperre · Zusage ohne Prüfform · Verweis trifft die Regel nicht ·
Träger nicht genannt

## Verdikt

| Änderung | Blockiert | Bedingung |
|---|---|---|
| Zusatz für `slice-280` | nein | keine; kann sofort vorgelegt und übernommen werden |
| Teil 739 | nein | F-3 mitnehmen |
| Teil 740 | ja, durch F-2 | Wortlaut zu F-2 übernehmen, F-1 zugleich. Danach vorlegbar, ohne weitere Nachschau |

Die Vorlage der beiden Fragen an den Nutzer hängt nicht an F-1 und F-2: Beide ändern die Fragen nicht.

**Übergabe:** F-1 bis F-4 gehen an den Architect, F-5 an den Planner. Der Report ersetzt keine Verifikation.

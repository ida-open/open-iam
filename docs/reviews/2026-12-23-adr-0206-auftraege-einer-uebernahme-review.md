# Review-Report: ADR-0206, Aufträge einer Übernahme — 2026-12-23

**Review-Art:** Design-Review einer vorgelegten ADR mit Spezifikationsentwurf — gegen Lastenheft, Spezifikation und
angenommene ADRs.

**Gegenstand:** [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) (`Proposed`) am Commit
`e476ec1f78605522b2bd6fc71003ef5905bf8447` auf `plan-start`, seither unverändert.
Spezifikation und Lastenheft: gelesen an `03726ab3b`; die Änderungen bis `cef9bee51` sind auf Übernahme und
überholte Aufträge durchgesehen, die Ankerstellen des Entwurfs dort nachgeschlagen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis d), j)
- SPEC-119 Nr. 3, SPEC-675 Nr. 2, 4, 5 und 7, SPEC-676 Nr. 1 und 3, SPEC-677 Nr. 1 bis 5, 7 und 9, SPEC-679, SPEC-680
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
  [ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) (`Accepted`); SPEC-677 Nr. 2 a) 6. und
  `PRV-CT-182` zur Zulassung des Connectors

**Vorgehen:** gelesen und Abläufe am Text durchgespielt. Ausgeführt ist kein Fall; „rot“ und „grün“ folgen aus dem Text.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Endet die Übernahme, nachdem der Marker geschrieben ist, gilt das Objekt beim nächsten Vorab-Abgleich als eigen: Ein eigenes Merkmal trägt auch ohne lokalen Eintrag. Die nach (6) sofort neu abgeleiteten Aufträge schreiben dann an dem Objekt, dessen Übernahme abgebrochen ist, statt mit `OWNERSHIP_MISSING` zu enden. Das trifft den Weg mit erweiternder Entfernung, einen Marker-Aufruf mit unbekanntem Ausgang und einen weiteren Auftrag nach dem Marker. Die genannte Grenze spricht allein vom Löschen. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), SPEC-675 Nr. 4 (Einleitung, a)) | Entwurf zu SPEC-675 Nr. 5 d) (6), Konsequenzen | ja, `PRV-CT-177` | Merkmal belegt Eigentum ohne Übernahme |
| F-2 | MEDIUM, blockiert | Eine dritte Stelle bleibt stehen: Bei nicht lesbarer Zulassungsquelle läuft „jeder Aufruf eines einschränkenden Auftrags“, und allein vom gemischten heißt es, „der einer Übernahme sendet nichts“. Mit einem Auftrag je Art geht der Entzug am fremden Objekt damit allein hinaus. `PRV-CT-182` sagt, eine Übernahme sendet nichts. Bezug und Leseliste nennen diese Entscheidung nicht. | SPEC-677 Nr. 2 a) 6. (3), `PRV-CT-182` | Entwurf, fehlt | ja, `PRV-CT-182` | „Der Auftrag einer Übernahme“ an einer Stelle nicht nachgezogen |
| F-3 | MEDIUM, blockiert | Unter der Erweiterungssperre endet die Übernahme mit `ADOPTED`, ohne den unterstützten und freigegebenen Marker zu setzen. Das Lastenheft verlangt ihn in derselben Übernahmeoperation. Der Marker stellt nichts her, was die Schutzmaßnahme einschränkt. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) | Entwurf zu SPEC-675 Nr. 5 d) (1), SPEC-676 Nr. 3 b) | ja, `PRV-CT-178` | Übernahme ohne Marker |
| F-4 | MEDIUM, blockiert nicht | An einer schon eigenen Ressource kann die Übernahme eine Schutzmaßnahme aufhalten. `adopt` überholt ihren ausführbaren Entzug. Ist dann eine Erweiterung ohne Nachweis, sendet auch der einschränkende Auftrag nichts, und der Entzug wartet auf ein `DISCARD`. Der Grund der Regel, ein fremdes Objekt bleibt unverändert, gilt hier nicht. | SPEC-675 Nr. 7 c), SPEC-677 Nr. 2 e), SPEC-680 Nr. 2 | Entwurf zu SPEC-677 Nr. 2 e) | ja, `PRV-CT-178` | Entzug wartet auf Erweiterung |
| F-5 | MEDIUM, blockiert nicht | Eine neue Sollversion beendet die Übernahme nicht, wenn alle offenen Aufträge in `QUARANTINED` oder `HELD` stehen: Überholt wird erst beim nächsten Versuch, und den gibt es dort nicht. `adopt`, `RELEASE`, `releaseOwnership` und `confirmRemoval` bleiben gesperrt, bis jemand entscheidet, in `HELD` bis zur Freigabe des Restore. (6) setzt das Ende durch eine neue Sollversion aber voraus. | SPEC-677 Nr. 2 b), SPEC-119 Nr. 3 | Entwurf zu SPEC-675 Nr. 5 d) (6) | ja, `PRV-CT-177` | Ende hängt an einem Versuch |
| F-6 | LOW | (4) und (5) haben keine Grenze. Setzt jemand im Ziel denselben Inhalt immer wieder zurück, entsteht je Lesen ein weiterer Auftrag mit frischen Versuchen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) | (4) | ja, `PRV-CT-177` | Wiederholung ohne Ende |
| F-7 | LOW | Trägt der erweiternde Auftrag neben der erweiternden Entfernung auch ein Hinzufügen, geht der Marker auch diesem voraus. Die Konsequenz nennt allein die Entfernung. | SPEC-677 Nr. 1 h) | Konsequenzen | nein, Review | Grenze zu eng beschrieben |
| F-8 | LOW | Der Fall verwirft Aufträge in Zuständen, in denen eine Entscheidung nicht vorgesehen ist: `DISCARD` gilt aus `QUARANTINED`. „`DISCARD` des Entzugs vor dem Senden“ und der Lauf mit `HELD` sind so nicht herstellbar. | SPEC-119 Nr. 3 | `PRV-CT-177` | ja, `PRV-CT-177` | Fall nicht herstellbar |
| F-9 | LOW | Kein Ablauf beendet eine Übernahme mit unbekanntem Ausgang. Die Zusagen „bleibt in `calls`“ und `ADOPTION_INCOMPLETE` bei `UNKNOWN` haben deshalb keinen Fall. | (6), Entwurf zu SPEC-679 Nr. 2 | `PRV-CT-177` | ja, `PRV-CT-177` | Zweig ohne Fall |

## Wortlaut zu den Befunden

**F-1,** SPEC-675 Nr. 5 d) (6), nach „und ein ungeklärter Aufruf bleibt in `calls`.“ Die Form gleicht SPEC-675 Nr. 4 e)
(2), die dieselbe Lesart zum Lastenheft schon trägt:

> Trug die Ressource vor der Aufnahme keinen Eigentumsnachweis, gilt ein eindeutig bestimmtes Objekt unter ihrer
> `ResourceRef` danach weiter als fremd (Nr. 6 Rang 4), auch mit eigenem Merkmal; Rang 1 bis 3 gehen vor, und Nr. 4 d)
> gilt nicht. Das endet mit `ADOPTED`, mit einer eigenen Anlage in `APPLIED` oder mit nach SPEC-677 Nr. 3 belegter
> Wirkung und mit der Ressource.

`PRV-CT-177`, nach „Der Marker geht ihr voraus, `ADOPTED`.“:

> Scheitert sie und wird verworfen: Das Objekt trägt den Marker und gilt als fremd, kein weiterer Aufruf, auch nicht aus
> der neuen Ableitung; eine neue Übernahme gelingt.

Mutation: „Nach dem Abbruch gilt das Objekt am geschriebenen Marker als eigen“, rot in `PRV-CT-177`.

**F-1 und F-7,** Konsequenzen, statt des Punkts zur erweiternden Entfernung:

> - Negativ, akzeptiert: Trägt der erweiternde Auftrag eine erweiternde Entfernung, steht der Marker vor ihm. Scheitert
>   er, trägt ein fremdes Objekt das Merkmal. Es gilt bis zu einer neuen Übernahme trotzdem als fremd.

**F-2,** SPEC-677 Nr. 2 a) 6. (3), statt „, der einer Übernahme sendet nichts“:

> ; kein Auftrag einer Übernahme sendet etwas, auch kein einschränkender, außer an einer Ressource, die schon vor ihr
> einen Eigentumsnachweis trug

`PRV-CT-182`, statt „eine Übernahme sendet nichts“: „eine Übernahme eines fremden Objekts sendet nichts, auch ihr
einschränkender Auftrag nicht“. SPEC-677 Nr. 2 a) unter `Schärft:` und die ADR zur Zulassung unter `Bezug:` ergänzen.

**F-3,** SPEC-675 Nr. 5 d) (1), statt „umfasst die Übernahme allein die Entzüge; ist nichts zu entziehen, entsteht auch
dort der Auftrag ohne Operation.“:

> umfasst die Übernahme allein die Entzüge und einen neutralen Marker; ist beides nicht zu schreiben, entsteht auch dort
> der Auftrag ohne Operation.

SPEC-676 Nr. 3 b), statt des vorgesehenen Satzes:

> Ausgenommen ist der neutrale Auftrag einer Übernahme, der allein ihren Marker oder nichts schreibt (SPEC-675 Nr. 5 d)
> (1)).

`PRV-CT-178`, Erweiterungssperre: „Übernahme entfernt x und setzt danach den Marker, sonst nichts, `ADOPTED`“.
Mutation: „Unter der Erweiterungssperre fehlt der Marker“. Entscheidung Nr. 6: „allein die Entzüge und den Marker“.

**F-4,** SPEC-677 Nr. 2 e), nach den beiden ersetzten Sätzen:

> An einer Ressource, die schon vor der Übernahme einen Eigentumsnachweis trug, läuft ihr einschränkender Auftrag
> trotzdem unter allen übrigen Prüfungen.

`PRV-CT-178`, nach „das Eigentum besteht“: „; ist dort `ADD_MEMBER` ohne Nachweis, wird x trotzdem entfernt“.
Mutation: „Die Übernahme hält auch an einer eigenen Ressource den Entzug zurück“.

**F-5,** SPEC-675 Nr. 5 d) (6), nach dem Satz, der mit „nach SPEC-677 Nr. 1 e) verlassen darf.“ endet:

> Eine neue `desiredVersion` beendet die Übernahme ebenso: In ihrer Transaktion ist jeder offene Auftrag `DISCARDED` mit
> `ORDER_SUPERSEDED`, auch in `HELD` und `QUARANTINED`, einer in `IN_PROGRESS` oder `RECONCILING` mit seinem Ende.

`PRV-CT-177`: „b in `QUARANTINED` und in eigenem Lauf `HELD`, neue Sollversion: Absicht beendet, ein
`ADOPTION_INCOMPLETE`, neues `adopt` gelingt.“ Mutation: „Eine neue Sollversion lässt die Absicht offen“.

**F-6,** (4), am Ende:

> Verlangt ein Lesen denselben Inhalt in einer Übernahme zum dritten Mal, entsteht keiner mehr, und der lesende geht mit
> `DRIFT_DETECTED` nach `QUARANTINED`.

**F-8,** `PRV-CT-177`: „`DISCARD` von b“ wird „`DISCARD` von b in `QUARANTINED`“; statt „`DISCARD` des Entzugs vor dem
Senden“: „Der Entzug steht ohne gesendeten Aufruf in `QUARANTINED`, `DISCARD`“.

**F-9,** `PRV-CT-177`, nach dem Ablauf „Teilweise“:

> Hinzufügen von b mit unbekanntem Ausgang, danach entzogene Freigabe: kein weiterer Aufruf, `ADOPTION_INCOMPLETE`, die
> Schreibsperre besteht bis zum Nachweis.

## Antworten auf die Schwerpunkte

1. **Grundlage:** Trägt. SPEC-677 Nr. 7 a) bezieht die Erstübernahme ein, Nr. 7 b) gibt je Art einen Auftrag, Nr. 1 d)
   verbietet ohne `RestoreHold` den gemischten. Die Lesart von „dieselbe Übernahmeoperation“ passt zu
   [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md), und `PRV-CT-167` bleibt
   mit dem neuen Satz grün. Eine Stelle gleicher Art fehlt (F-2). Gesucht nach „der einer Übernahme“, „Auftrag einer
   Übernahme“ und „Auftrag einer schon offenen Übernahme“ in SPEC-674 bis SPEC-682: Es sind drei, zwei zieht der Entwurf
   nach.
2. **Abläufe:** Teilerfolg, Verwerfen in jeder Reihenfolge, Absturz zwischen den Aufträgen, wieder auftauchendes
   Mitglied, Ersatz des Objekts, erreichtes Soll, `STOPPED` und Restore-Sperre sind bestimmt. Lücken: F-1, F-3, F-5,
   F-6. Ein Restore bringt Absicht und Aufträge gemeinsam zurück.
3. **Schutzmaßnahme:** Verloren geht kein Entzug. Deckt die Freigabe ihn nicht, bleibt der alte Auftrag; nach einem
   Abbruch entsteht er neu. Verzögern kann ihn eine Übernahme an einer eigenen Ressource (F-4). Wiederholtes Scheitern
   ohne diesen Fall verzögert ihn nicht über den laufenden Aufruf hinaus.
4. **Marker zuletzt:** Begründet und ohne Zyklus. Die Grenze trägt so nicht (F-1, F-7).
5. **[ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md):** Passt. Die Freigabe endet mit der
   Aufnahme, `RELEASE` ist bis zum Ende der Absicht gesperrt, und (2) ist für andere Aufträge nicht schwächer als der
   Absatz zur Löschfreigabe, der daneben gilt. Mit F-5 endet diese Sperre auch bei einer neuen Sollversion.
6. **Fälle und Mutationen:** Die genannten Mutationen werden rot. Offen sind F-8 und F-9 und die Mutationen zu F-1 bis
   F-5. Das Lastenheft ist unberührt, `iam` ausgenommen.
7. **Operatorfrage:** Verständlich, vollständig und in beiden Zweigen richtig. „Das Konto gilt weiter als fremd“ stimmt
   mit F-1 in jedem Fall.

## Negativbefunde

- Kein Spec-Text des Entwurfs nennt eine ADR oder einen Slice.
- Alle Ankerstellen des Entwurfs bestehen am Commit `cef9bee51` noch; die Zeile zu `TARGET_OCCUPIED` in SPEC-679 Nr. 2
  ist in der Aufzählung des Audits eindeutig.
- Mit dem Entzug bei verlorener Kennung nach
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) kein Widerspruch.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5, davon 3 blockierend |
| LOW | 4 |
| INFO | 0 |

## Verdikt

**Nicht vorlagereif, bis F-1, F-2 und F-3 eingearbeitet sind.** Mit den Wortlauten oben ist sie es, ohne zweite Runde.
F-4 und F-5 gehören aus Sicht des Reviews in denselben Durchgang; der Architect entscheidet. Die Entscheidung selbst,
eine Absicht mit einem Auftrag je Art und gemeinsamem Ende, trägt.

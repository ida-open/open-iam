# ADR-0206: Eine Übernahme hat eine Absicht, je Art einen Auftrag und ein gemeinsames Ende

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d),
[ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0195](0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0199](0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
[ADR-0200](0200-uebernahme-beendet-die-loeschfreigabe.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 c) und d),
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 3 b),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a)
und e),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2
und 3,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Open PAM fragt: Entstehen ein oder zwei Aufträge, wenn eine Übernahme ein Mitglied entfernt und ein anderes hinzufügt?
`SPEC-675` Nr. 5 d) spricht von „dem Auftrag“, `SPEC-677` Nr. 7 b) gibt einer Sollversion einen je Art.

**Schon entschieden** ist die Zahl: Nr. 7 a) bezieht die Erstübernahme ein, und Nr. 1 d) verbietet einer Fachdomäne ohne
`RestoreHold` den gemischten Auftrag. Es sind zwei. „Dieselbe Übernahmeoperation“ in ADR-0156 meint den ganzen Vorgang.

**Offen** ist, was daraus folgt:

| Frage | Heute |
|---|---|
| Wann ist das Objekt übernommen, wann endet die Absicht, wenn ein Auftrag scheitert? | Nicht gesagt |
| Einer wird verworfen | Der andere dürfte laufen: Ein erweiternder wartet nur, bis der einschränkende `VERIFIED` oder `DISCARDED` ist |
| Eine Operation ohne Nachweis | Die Regel spricht vom Auftrag, der sie enthält. Der Entzug ginge allein hinaus, obwohl ADR-0195 sagt, das fremde Objekt bleibe unverändert |
| Ein anderer Auftrag der Ressource ist noch offen | Er belegt den einen Platz seiner Art. ADR-0200 löst das allein für Löschaufträge |
| Unter der Erweiterungssperre | Weder ein erweiternder noch ein neutraler Auftrag entsteht; die Übernahme käme nicht zum Abschluss, die Schutzmaßnahme nicht an das fremde Objekt |
| Die Übernahme bricht nach einem Entzug ab | Audit und Aufträge zeigen jeden einzelnen Übergang, aber keine Stelle sagt, dass sie unvollständig endete. Der verifizierte Entzug steht nicht mehr in `openOrders` |
| Das eigene Merkmal ist geschrieben, dann scheitert der Rest | Ein fremdes Objekt trägt das eigene Merkmal, und ein Bestandslauf kann daraus einen Merkmalsbefund bilden (`SPEC-675` Nr. 4 d)) |

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) verlangt für den Erfolg die
vollständige Verifikation, lässt eine Kompensation nur mit eigener fachlicher Autorisierung zu und sagt keine Atomarität
zu.

## Entscheidung

Wir führen eine Übernahme als eine Absicht mit einem Auftrag je Art und einem gemeinsamen Ende.

1. **Aufnahme:** Absicht und Aufträge entstehen zusammen oder gar nicht. Die Fachdomäne prüft jeden einzeln.
2. **Übernommen** ist das Objekt, wenn alle Aufträge verifiziert sind. Ein wartender oder gescheiterter hält die
   Übernahme offen.
3. **Abbruch:** Wird einer verworfen, senden die anderen nichts mehr, und die Übernahme endet. Ausgeführtes bleibt. Ein
   unvollständiges Ende wird eigens gemeldet, und die Vorschau sagt es vorher.
4. **Andere offene Aufträge** sind mit der Aufnahme überholt; läuft einer, ist die Übernahme gesperrt.
5. **Kein Entzug geht dabei verloren,** auch nicht der einer Schutzmaßnahme: Der einschränkende Auftrag der Übernahme
   trägt ihn. Deckt die Freigabe ihn nicht, scheitert die Aufnahme, und der alte Auftrag bleibt. Endet die Übernahme
   ohne Erfolg, entstehen Auftrag und Meldung neu.
6. **Erweiterungssperre:** Die Übernahme umfasst dann allein die Entzüge und den Marker. So erreicht eine
   Schutzmaßnahme das Objekt.
7. **Marker zuletzt,** soweit eine erweiternde Entfernung nicht auf ihn warten muss.

`iam` bleibt unverändert.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Eine Fachdomäne übernimmt ein fremdes Konto. Dabei soll ein Recht wegfallen und ein anderes hinzukommen.
Das Wegfallen gelingt, das Hinzufügen nicht, und jemand bricht ab. Soll das weggefallene Recht dann weg bleiben?

- **Ja (Empfehlung):** Das Konto gilt weiter als fremd, das Recht bleibt entfernt. Die Vorschau sagt das vorher, und der
  Abbruch wird als unvollständig gemeldet. Soll es doch wieder gelten, muss es ein Mensch im Zielsystem
  zurückgeben. Eine neu freigegebene Übernahme holt allein das Fehlende nach.
- **Nein:** Dann müsste die Bibliothek ein entzogenes Recht an einem fremden Konto wieder erteilen. Das braucht eine
  eigene fachliche Freigabe je Fall und einen neuen Entwurf. Bis dahin bleiben die offenen Punkte ungeregelt, und Open
  PAM lässt weiter höchstens einen Auftrag je Art zu.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun | Kein Aufwand | Nach einem Verwerfen kann ein Auftrag allein am fremden Objekt weiterlaufen; der Abschluss bleibt ungeregelt |
| B — Ein gemischter Auftrag für jede Übernahme | Ein Zustand, ein Ende | Widerspricht der Trennung nach Art; der Entzug hinge an der Erweiterung; teilweise Wirkung gäbe es weiter |
| C — Übernommen schon nach dem ersten verifizierten Auftrag | Kurze offene Zeit | Widerspricht der vollständigen Verifikation nach ADR-0156 |
| D — Abbruch stellt das Entfernte wieder her | Fremdes Objekt wie vorher | Erteilt ein Recht ohne eigene Freigabe; kann selbst scheitern |
| E — Erst hinzufügen, dann entziehen | Kein Verlust bei Abbruch | Kurz mehr Rechte als vorher und nachher; widerspricht „Entzug zuerst“ |
| **F — Eine Absicht, Aufträge je Art, gemeinsames Ende (gewählt)** | Bestehende Regeln je Auftrag gelten; ein Ende für alle | Ein Entzug kann nach einem Abbruch stehen bleiben |

**Zum Marker:** Schreibt ihn der erste neutrale Auftrag ohne feste Stelle, kann eine gescheiterte Übernahme ein fremdes
Objekt als eigen kennzeichnen. Zuletzt geschrieben kostet er keinen zusätzlichen Aufruf.

## Konsequenzen

- Positiv: Kein Auftrag schreibt an einem fremden Objekt, dessen Übernahme schon abgebrochen ist.
- Positiv: Ein Auftrag aus der Zeit vor der Übernahme muss nicht mehr von Hand verworfen werden.
- Negativ, akzeptiert: Nach einem Abbruch bleibt ein Entzug am fremden Objekt bestehen.
- Negativ, akzeptiert: Trägt der erweiternde Auftrag eine erweiternde Entfernung, steht der Marker vor ihm. Scheitert
  er, trägt ein fremdes Objekt das Merkmal. Es gilt bis zu einer neuen Übernahme trotzdem als fremd.
- Aufwand: Zuordnung der Aufträge zur Absicht, gemeinsames Ende, zwei Werte für `transition`. Der öffentliche Vertrag
  erhält kein Feld und keinen Fehlercode.
- Folge für die Fachdomäne: Sie lässt nacheinander mehrere Aufträge je Art und einen ohne Operation zu.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Zahl, Reihenfolge, Abschluss, Abbruch, Wiederholung, Meldung | `PRV-CT-177` in `make contract-test` |
| Andere offene Aufträge, Schutzmaßnahme, Erweiterungssperre | `PRV-CT-178` in `make contract-test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Eigene Ergänzung: `SPEC-677` Nr. 1 wiederholt an zwei Stellen, dass unter der Erweiterungssperre kein neutraler
  Auftrag entsteht (Absatz nach c) und Buchstabe f)). Beide verweisen jetzt auf die Ausnahme in `SPEC-676` Nr. 3 b);
  sonst widersprächen sie ihr.

Der Entwurf setzt den Text nach Annahme von ADR-0200 und ADR-0205 voraus. `PRV-CT-179` bleibt frei.

**SPEC-675 Nr. 5 c),** nach „einschließlich der dadurch entfallenden und hinzukommenden Mitglieder.“:

> Außer für `iam` sagt die Vorschau auch, dass Entzüge zuerst wirken und nach einem Abbruch bestehen bleiben, und nennt
> jeden noch geschuldeten Entzug, auch den einer Schutzmaßnahme.

**SPEC-675 Nr. 5 d),** neuer Absatz am Ende:

> **Aufträge der Übernahme,** außer für `iam`: Eine Übernahme hat eine Absicht und je Art, für die etwas zu ändern ist,
> einen Auftrag (SPEC-677 Nr. 1 und Nr. 7 b)); eine Fachdomäne mit `RestoreHold` darf einen gemischten bilden. „Der
> Auftrag“ meint in c) und d) jeden davon, „dieselbe Übernahmeoperation“ alle zusammen.
> - (1) **Aufnahme:** Absicht und Aufträge entstehen in einer Transaktion. Die Fachdomäne prüft jedes `create` einzeln
>   nach c) (2). Weist sie eines ab, bleibt alles unverändert, und `adopt` ist `ACCESS_DENIED`. Ist nichts zu ändern,
>   entsteht ein neutraler Auftrag ohne Operation; er liest und verifiziert. Unter der Erweiterungssperre (SPEC-676 Nr.
>   3) umfasst die Übernahme allein die Entzüge und einen neutralen Marker; ist beides nicht zu schreiben, entsteht auch
>   dort der Auftrag ohne Operation. Das Übrige folgt nach dem Ende der Sperre auf dem gewöhnlichen Weg.
> - (2) **Andere offene Aufträge:** Steht ein anderer Auftrag der Ressource in `IN_PROGRESS` oder `RECONCILING`, ist ein
>   neues `adopt` `WRITE_LOCKED`, ohne Auftrag und ohne Übernahmeabsicht. Jeder andere offene ist mit der Aufnahme
>   `DISCARDED` mit `ORDER_SUPERSEDED`; das gibt keinen Entzug auf. Der einschränkende Auftrag der Übernahme trägt jeden
>   geschuldeten Entzug, auch den einer Schutzmaßnahme, außer einem Löschen oder Deaktivieren, das eine Löschfreigabe
>   verlangt, und außer einem nach SPEC-676 Nr. 1 e) zurückgehaltenen. Für Löschaufträge gilt außerdem der Absatz zur
>   Löschfreigabe.
> - (3) **Reihenfolge:** Es gilt SPEC-677 Nr. 1. Ein Marker steht im Auftrag der Art seines Felds. Der neutrale Auftrag
>   mit Marker beginnt keinen Schreibaufruf, bevor der erweiternde `VERIFIED` ist, außer dieser trägt eine erweiternde
>   Entfernung (SPEC-677 Nr. 1 h)). In einem gemischten steht der Marker hinter allen anderen Operationen außer einer
>   erweiternden Entfernung.
> - (4) **Weitere Aufträge:** Je Art ist höchstens einer offen. Bis `ADOPTED` bleibt zu entfernen und hinzuzufügen, was
>   die Freigabe ausweist und die Übernahme umfasst. Verlangt ein Lesen dafür eine Operation einer Art ohne offenen
>   Auftrag, entsteht ein weiterer, geprüft wie nach (1). Weist die Fachdomäne ihn ab, sendet kein Auftrag der Übernahme
>   mehr, und der lesende geht mit `ACCESS_DENIED` nach `QUARANTINED`. Verlangt ein Lesen so denselben Inhalt in einer
>   Übernahme zum dritten Mal, entsteht keiner mehr, und der lesende geht mit `DRIFT_DETECTED` nach `QUARANTINED`; die
>   Aufträge nach (1) zählen dabei nicht.
> - (5) **Abschluss:** `ADOPTED` speichert die Transaktion, die den letzten Auftrag auf `VERIFIED` setzt, wenn sein
>   Lesen alle Wirkungen der Freigabe zeigt, die die Übernahme umfasst; sonst gilt (4). Solange einer in einem anderen
>   Zustand als `VERIFIED` oder `DISCARDED` steht, auch in `HELD` oder `QUARANTINED`, ist die Absicht offen und `adopt`
>   `WRITE_LOCKED`.
> - (6) **Ende ohne Übernahme:** Ist einer `DISCARDED`, gleich aus welchem Grund, sendet kein anderer mehr. Jeder andere
>   offene ist in derselben Transaktion `DISCARDED` mit `ORDER_SUPERSEDED`, einer in `IN_PROGRESS` oder `RECONCILING`,
>   sobald er diese Zustände nach SPEC-677 Nr. 1 e) verlassen darf. Eine neue `desiredVersion` beendet die Übernahme
>   ebenso: In ihrer Transaktion ist jeder offene Auftrag `DISCARDED` mit `ORDER_SUPERSEDED`, auch in `HELD` und
>   `QUARANTINED`, einer in `IN_PROGRESS` oder `RECONCILING` mit seinem Ende. Mit dem letzten endet die Absicht ohne
>   `ADOPTED`, auditiert und gemeldet (SPEC-679 Nr. 2). Ausgeführtes bleibt und wird nicht zurückgenommen, das Eigentum
>   bleibt, wie es vor dem Aufruf war, und ein ungeklärter Aufruf bleibt in `calls`. Trug die Ressource vor der Aufnahme
>   keinen Eigentumsnachweis, gilt ein eindeutig bestimmtes Objekt unter ihrer `ResourceRef` danach weiter als fremd
>   (Nr. 6 Rang 4), auch mit eigenem Merkmal; Rang 1 bis 3 gehen vor, und Nr. 4 d) gilt nicht. Das endet mit `ADOPTED`,
>   mit einer eigenen Anlage in `APPLIED` oder mit nach SPEC-677 Nr. 3 belegter Wirkung und mit der Ressource. Was
>   allein die Freigabe entfallen ließ, ist nicht mehr zu entfernen. War nicht schon eine neue Sollversion der Grund,
>   leitet die Bibliothek in dieser Transaktion mit neuer `desiredVersion` neu ab: Für das übrige Geschuldete entstehen
>   Aufträge ohne die Übernahme. Ist das Objekt fremd, enden sie ohne Aufruf mit `OWNERSHIP_MISSING`, und eine
>   Schutzmaßnahme ist `PROTECTIVE_MEASURE_BLOCKED`. Eine neue Übernahme verlangt neue Vorschau, Freigabe und `adopt`.
> - (7) **Wiederholung:** Ein gleicher Aufruf trifft die offene Absicht mit allen ihren Aufträgen und erzeugt keinen.
>   Jeder Auftrag vergleicht `targetIdentity` vor jedem Schreibaufruf und bei der Verifikation. Weicht sie bei einem ab,
>   sendet keiner mehr.

**SPEC-676 Nr. 3 b),** nach „auch nicht aus einer Abweichung (SPEC-679 Nr. 1).“:

> Ausgenommen ist der neutrale Auftrag einer Übernahme, der allein ihren Marker oder nichts schreibt (SPEC-675 Nr. 5 d)
> (1)).

**SPEC-677 Nr. 2 a) 6. (3),** statt „, der einer Übernahme sendet nichts“:

> ; kein Auftrag einer Übernahme sendet etwas, auch kein einschränkender, außer an einer Ressource, die schon vor ihr
> einen Eigentumsnachweis trug

**SPEC-677 Nr. 2 e),** statt „Der Auftrag einer schon offenen Übernahme sendet nichts, auch nichts Einschränkendes, und
geht mit diesem Code nach `QUARANTINED`.“:

> Kein Auftrag einer schon offenen Übernahme sendet etwas, auch nichts Einschränkendes; jeder, der an der Reihe ist,
> geht mit diesem Code nach `QUARANTINED`.

und statt „Enthält der Auftrag einer Übernahme eine Operation, …“ bis zum Ende dieses Satzes:

> Enthält einer der Aufträge einer Übernahme eine Operation, die danach oder mangels Nachweis `CAPABILITY_MISSING` ist,
> sendet keiner von ihnen etwas, auch nichts Einschränkendes; jeder, der an der Reihe ist, geht mit diesem Code nach
> `QUARANTINED`.

und danach:

> An einer Ressource, die schon vor der Übernahme einen Eigentumsnachweis trug, läuft ihr einschränkender Auftrag
> trotzdem unter allen übrigen Prüfungen.

**SPEC-679 Nr. 2,** in der Aufzählung nach dem Warten auf ein belegtes Ziel:

> das Ende einer Übernahme ohne `ADOPTED` mit `transition = ADOPTION_INCOMPLETE`, wenn einer ihrer Aufrufe `APPLIED`
> oder `UNKNOWN` ist, sonst `ADOPTION_ABANDONED`, mit der `resourceId`, der `orderId` des Auftrags, der sie beendet hat,
> und dessen `code`,

**SPEC-679 Nr. 3,** nach dem Satz zu SPEC-675 Nr. 4 g):

> Er führt außerdem, dass eine Übernahme ohne `ADOPTED` endete und das Objekt deshalb als fremd gilt (SPEC-675 Nr. 5 d)
> (6)). Die Angabe entsteht in der Transaktion, die die Übernahmeabsicht beendet. Sie wird leer mit `ADOPTED` einer
> neuen Übernahme, mit einer eigenen Anlage nach SPEC-675 Nr. 5 d) (6) und mit dem Ende der Ressource im Bestand. Am
> Stand je Inhalt (SPEC-677 Nr. 7) führt er, solange die Übernahmeabsicht offen ist, wie oft ein Lesen den Inhalt nach
> SPEC-675 Nr. 5 d) (4) verlangt hat.

**SPEC-681:** `ORDER_SUPERSEDED` nennt zusätzlich „oder durch Aufnahme oder Ende einer Übernahme ersetzt (SPEC-675 Nr. 5
d))“, `WRITE_LOCKED` zusätzlich „`adopt` bei einem laufenden anderen Auftrag (SPEC-675 Nr. 5 d) (2))“.

### Vertragsfälle

**SPEC-682:** In `PRV-CT-58` steht statt „in derselben Übernahmeoperation“: „in den Aufträgen derselben Übernahme“.
In `PRV-CT-182` steht statt „eine Übernahme sendet nichts“: „eine Übernahme eines fremden Objekts sendet nichts, auch
ihr einschränkender Auftrag nicht“.

| Fall | Kriterium | Ablauf und Erwartung |
|---|---|---|
| `PRV-CT-177` | e), f), h), i) | Fachdomäne außer `iam` ohne `RestoreHold`, fremdes Objekt mit Mitglied a, verlangt b, dazu ein neutraler Marker. **Erfolg:** nach `adopt` eine Absicht und drei Aufträge; gesendet in der Reihenfolge Entzug von a, b, Marker; `ADOPTED` erst mit dem letzten `VERIFIED`; vorher ist die Wiederholung `WRITE_LOCKED` ohne neuen Auftrag, danach liefert sie den Beleg. **Abgewiesen:** Die Freigabe deckt b nicht: `ACCESS_DENIED`, keine Absicht, kein Auftrag, kein Aufruf. **Teilweise:** Entzug `VERIFIED`, b `QUARANTINED` und in eigenem Lauf `HELD`: kein `ADOPTED`, Absicht offen, kein Marker. `DISCARD` von b in `QUARANTINED`: Marker-Auftrag `DISCARDED` mit `ORDER_SUPERSEDED`, Absicht beendet, ein Audit-Ereignis `ADOPTION_INCOMPLETE`, Objekt fremd, a bleibt entfernt; neue Freigabe und `adopt` gelingen ohne weiteres Verwerfen. Der Entzug steht ohne gesendeten Aufruf in `QUARANTINED`, `DISCARD`: `ADOPTION_ABANDONED`, b wird nicht gesendet. Hinzufügen von b mit unbekanntem Ausgang, danach entzogene Freigabe: kein weiterer Aufruf, `ADOPTION_INCOMPLETE`, die Schreibsperre besteht bis zum Nachweis. b in `QUARANTINED` und in eigenem Lauf `HELD`, neue Sollversion: Absicht beendet, ein `ADOPTION_INCOMPLETE`, neues `adopt` gelingt. **Erneut:** Der Test fügt a nach dem Entzug wieder hinzu: ein zweiter einschränkender Auftrag, `ADOPTED` erst danach. **Grenze:** Der Test fügt a nach jedem Entzug wieder hinzu, bevor der noch offene Auftrag liest. Beim ersten und zweiten Mal entsteht je ein weiterer einschränkender Auftrag und entzieht a; beim dritten Mal entsteht keiner, der lesende geht mit `DRIFT_DETECTED` nach `QUARANTINED`, a bleibt, kein `ADOPTED`, Absicht offen. Mit dem ersten sind es drei Entzüge. In eigenem Lauf Neustart nach dem zweiten Mal: gleich. **Ersatz** des Objekts zwischen beiden Aufträgen: kein weiterer Aufruf, `OWNERSHIP_MISSING`. **Ohne Nachweis** für `ADD_MEMBER`: auch kein Entzug. **Soll erreicht:** ein neutraler Auftrag, kein Schreibaufruf, `ADOPTED`. **Erweiternde Entfernung** im erweiternden Auftrag: Der Marker geht ihr voraus, `ADOPTED`. Scheitert sie und wird verworfen: Das Objekt trägt den Marker und gilt als fremd, kein weiterer Aufruf, auch nicht aus der neuen Ableitung; eine neue Übernahme gelingt, danach gilt es als eigen. In eigenem Lauf Neustart zwischen Abbruch und nächstem Abgleich: Das Objekt gilt weiter als fremd, kein Aufruf. **Mit `RestoreHold`:** ein gemischter Auftrag, sonst gleich. Fachdomäne `iam`: unverändert |
| `PRV-CT-178` | e), i), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) | Fremdes Objekt mit Mitglied x, Schutzmaßnahme gegen x, ihr Auftrag in `QUARANTINED` mit `OWNERSHIP_MISSING`; dazu ein offener erweiternder. **Deckt die Freigabe x nicht:** `ACCESS_DENIED`, beide alten Aufträge unverändert. **Deckt sie x:** beide `DISCARDED` mit `ORDER_SUPERSEDED`, x wird entfernt, `ADOPTED`, die Meldung zur Schutzmaßnahme endet. **Abbruch vor dem Entzug:** neue `desiredVersion`, ein Auftrag für x ohne Aufruf in `QUARANTINED` mit `OWNERSHIP_MISSING`, erneut `PROTECTIVE_MEASURE_BLOCKED`. Dasselbe an einer eigenen Ressource, die nach einer Ablösung erneut übernommen wird: Nach dem Abbruch wird x entfernt, das Eigentum besteht; ist dort `ADD_MEMBER` ohne Nachweis, wird x trotzdem entfernt. Ein anderer Auftrag in `IN_PROGRESS` bzw. `RECONCILING`: `WRITE_LOCKED`, nichts geändert. **Erweiterungssperre:** Übernahme entfernt x und setzt danach den Marker, sonst nichts, `ADOPTED`; nach ihrem Ende folgt das Übrige auf dem gewöhnlichen Weg. Ist beides nicht zu schreiben: ein Auftrag ohne Operation, `ADOPTED` |

**Rückverfolgbarkeit:**
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) nennt zusätzlich `PRV-CT-177`
und `PRV-CT-178`, [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
`PRV-CT-178`.

**Historie:** Die Zeile kommt mit der Annahme.

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| `ADOPTED` schon nach dem einschränkenden Auftrag | `PRV-CT-177` |
| Aufträge in getrennten Transaktionen; nur das erste `create` geprüft (je eine) | `PRV-CT-177`, Abgewiesen |
| Nach `DISCARD` des einen läuft der andere weiter | `PRV-CT-177` |
| `HELD` beendet die Absicht; `QUARANTINED` beendet sie (je eine) | `PRV-CT-177`, Teilweise |
| Das unvollständige Ende wird nicht gemeldet; es trägt immer `ADOPTION_ABANDONED` (je eine) | `PRV-CT-177` |
| Marker vor dem erweiternden Auftrag | `PRV-CT-177`, Teilweise |
| Marker wartet auch auf eine erweiternde Entfernung | `PRV-CT-177`, kein Abschluss |
| Zur selben Art entsteht kein weiterer Auftrag | `PRV-CT-177`, Erneut |
| Fähigkeit allein am eigenen Auftrag geprüft | `PRV-CT-177`, Ohne Nachweis |
| `targetIdentity` allein beim ersten Auftrag verglichen | `PRV-CT-177`, Ersatz |
| Ohne Änderung entsteht kein Auftrag | `PRV-CT-177`, Soll erreicht |
| Nach dem Abbruch gilt das Objekt am geschriebenen Marker als eigen | `PRV-CT-177` |
| Die Angabe zum Ende ohne `ADOPTED` wird nicht gespeichert | `PRV-CT-177`, Neustart |
| Die Angabe bleibt nach `ADOPTED` stehen | `PRV-CT-177` |
| Derselbe Inhalt erzeugt ohne Grenze weitere Aufträge | `PRV-CT-177`, Grenze |
| Der Zähler beginnt nach einem Neustart von vorn | `PRV-CT-177`, Grenze |
| Eine neue Sollversion lässt die Absicht offen | `PRV-CT-177` |
| Bei nicht lesbarer Zulassungsquelle sendet der einschränkende Auftrag einer Übernahme am fremden Objekt | `PRV-CT-182` |
| Der Entzug der Schutzmaßnahme fehlt im Auftrag der Übernahme und bleibt unbemerkt | `PRV-CT-178` |
| Ein abgewiesenes `adopt` überholt die alten Aufträge | `PRV-CT-178` |
| Nach dem Abbruch keine neue Ableitung | `PRV-CT-178` |
| `adopt` gelingt neben einem laufenden Auftrag | `PRV-CT-178` |
| Unter der Erweiterungssperre kein Auftrag ohne Operation; Erweiterung wird gesendet (je eine) | `PRV-CT-178` |
| Unter der Erweiterungssperre fehlt der Marker | `PRV-CT-178` |
| Die Übernahme hält auch an einer eigenen Ressource den Entzug zurück | `PRV-CT-178` |

## Sicht

Die Sicht ändert sich nicht: keine neue Komponente, Schnittstelle oder Vertrauensgrenze.

## Gesucht nach

„Übernahmeabsicht“, „Übernahmeauftrag“, „Übernahmeoperation“, „Erstübernahme“, `adopt`, `ADOPTED`, `ORDER_SUPERSEDED`,
„Erweiterungssperre“, `openOrders`, `transition`, „Marker“ in Lastenheft, Spezifikation und ADRs.
Gelesen: `SPEC-119` Nr. 3, `SPEC-675` Nr. 2, 4, 5 und 7, `SPEC-676` Nr. 1 und 3, `SPEC-677` Nr. 1 bis 5 und 7,
`SPEC-679` Nr. 1 bis 4, `SPEC-680`, ADR-0156, ADR-0173, ADR-0186, ADR-0195, ADR-0199, ADR-0200 und
ADR-0205.

Ergänzte Listen: Auslöser der Fehlercodes (`SPEC-681`), Ereignisse des Audits (`SPEC-679` Nr. 2).

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet eine unvollständig beendete Übernahme, nach der sie ein entferntes Recht im Ziel von Hand
  wiederherstellen musste.
- Ein Connector weist für eine Klasse nach, dass er Entzug, Erweiterung und Marker in einem unteilbaren Zielaufruf
  schreibt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass ist eine Frage von Open PAM zur Zahl der Aufträge.
- 2026-12-23: Befunde des Reviews gemeinsam mit dem Entwurf der Spezifikation eingearbeitet.
- 2026-12-23: Speicherort der Angabe nach einem Abbruch, Zähler und Fall zur Grenze der Wiederholung ergänzt.

*Nach `Accepted` ist diese ADR immutable; Änderungen entstehen als neue ADR mit `Supersedes ADR-0206`.*
- 2026-12-23: `Accepted` durch den Operator.

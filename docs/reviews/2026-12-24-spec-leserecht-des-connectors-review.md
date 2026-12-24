# Review-Report: Belegtes Leserecht des Connectors (ADR-0225) — 2026-12-24

**Review-Art:** Design — ADR-Entwurf und Spec-Entwurf gemeinsam, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Entwurf zum verschwiegenen Leserecht (Anlass Open NET), Spezifikationstext in drei Fassungen,
[ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) (`Proposed`), Index, Nutzerfragen und Antworttext,
gelesen gegen `main` `c6094822e`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h),
i), [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), SPEC-212,
SPEC-220 Nr. 9 und 10, SPEC-675 Nr. 5 f), 6 und 7 f), SPEC-677 Nr. 2 und 9, SPEC-678 Nr. 1 und 2, SPEC-682,
[ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md),
[MR-004](../../harness/conventions/MR-004-bedrohungsregister.md), `AGENTS.md` §3.

**Belege:** Alle Fassungen des Spezifikationstexts lassen sich anwenden, `-nach-transport` auf `c6094822e` mit dem
Gesamtpatch zur Transportabsicherung. d-check lief in Wegwerfkopien des ganzen Repos ohne Befund: mit Historie-Zeile,
ADR und Index, und ebenso nach dem Transportpatch mit
[ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md). Eine Gegenprobe mit gebrochenem Link
war rot. Der Index-Patch passte im zweiten Fall nicht (L-9). Kein Test gefahren, keine Mutation erprobt; Aussagen über
fremde Produkte stammen aus Kenntnis der Schnittstellen, nicht aus einer Messung.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| L-1 | MEDIUM | `notApplicable` zählt mit jedem Grund als bestanden. Szenario: Der Client eines Connectors kann die Rechte des Kontos nicht abfragen, die Zeilen (f) bis (h) stehen mit diesem Grund im Nachweis, `PTC-CT-36` gilt als bestanden. Das Gerät verschweigt ein Mitglied, der Entzug wird `VERIFIED`, der Zugang bleibt. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | SPEC-678 Nr. 1, letzter Satz vor der Lesart; `PTC-CT-36` | nein, Pflicht des Nachweisführenden | Ausnahme hebt Zusage auf |
| L-2 | MEDIUM | (h) verlangt `UNREADABLE` ohne Einschränkung. Kommen Rechte und Objekt aus demselben Lesestand oder weist das Ziel selbst ab, ist nach einem Entzug kurz danach ein vollständiges `FOUND` richtig. Szenario: Ein Connector auf dem empfohlenen Weg besteht den Fall nie, und alle Operationen seiner Klasse gelten als nicht nachgewiesen. | SPEC-678 Nr. 1 „demselben Lesestand“ | `PTC-CT-36` (h) | ja, im Test | Orakel nicht erfüllbar |
| L-3 | MEDIUM | Ziele ohne Leserechte unterhalb des Zugangs haben keinen klaren Weg. Es gibt nichts abzuweisen, nichts zu kennzeichnen und nichts abzufragen. Szenario: Eine Datenbank wie OVSDB ohne Rollen liefert jedem Client alles; der Connector meldet nach dem Wortlaut trotzdem `UNREADABLE`, und kein Entzug läuft. Umgekehrt kann eine Datenbank Rechte je Tabelle abweisen und Zeilen still filtern; die Abweisung allein ist dort kein Beleg. | SPEC-678 Nr. 1 „Als Beleg genügt eines von beidem“ | dieselbe Stelle, [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) Nr. 1 | ja, im Nachweis | Regel ohne Fall für einfache Ziele |
| L-4 | MEDIUM | Für `apply` fehlt das Ergebnis. Genannt ist allein `REJECTED` für den Aufruf mit ganzer Liste, ohne Code. `PTC-CT-09` gibt verschwiegene Inhalte an `PTC-CT-36` ab, und dessen (i) verbietet `APPLIED` nicht mehr. Szenario: Der Connector findet das verschwiegene Mitglied nicht und meldet `APPLIED`; kein Fall wird rot, das Audit nennt einen ausgeführten Entzug. Als erfüllt gilt er nicht, weil das Lesen danach `UNREADABLE` ist. | SPEC-678 Nr. 1 „sendet er das Entfernen des übrigen trotzdem“, `PTC-CT-09` | SPEC-678 Nr. 1, `PTC-CT-36` (i) | ja, im Test | Ergebnis nicht festgelegt |
| L-5 | MEDIUM | Die Lücke bei `iam` ist zu eng beschrieben, und die Empfehlung sichert sie nicht. [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) nennt LDAP und Active Directory; der Entwurf selbst sagt, dass kein `TGT-CT`-Fall Verschwiegenes prüft. slice-501, slice-503, slice-504 und slice-505 stehen in derselben Welle und können vor slice-502 beginnen. Szenario: Der SCIM-Connector wird zuerst gebaut, der Dienst lässt eine Gruppe weg, und ein Entzug gilt als erledigt. Die offene Bedrohung hat noch keinen Slice. | [`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang](../../.harness/baseline/v7.0.0/regelwerk/modul-04-adrs.md#bedrohung-grenze-ausgang-modul-4) | [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) „Grenze“, Entwurf Abschnitt 5, 9 und 10 | ja, am Slice-Bestand | Offene Bedrohung ohne Träger |
| L-6 | MEDIUM | Den Nutzerfragen fehlen Folgen: Der Zugang bleibt im Gerät offen, solange der Entzug wartet; danach läuft er nicht von selbst weiter, sondern eine Person muss jeden Auftrag wieder freigeben; ohne Aussicht bleibt nur die Stilllegung durch zwei Personen und Handarbeit. Szenario: Der Nutzer stimmt zu und erwartet wie bei der Transportabsicherung ein Weiterlaufen von selbst. | SPEC-677 Nr. 5, SPEC-675 Nr. 7 f) | Entwurf Abschnitt 10, [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) „Zur Annahme“ | nein | Restrisiko unvollständig vorgelegt |
| L-7 | LOW | SPEC-682 setzt die Nachweise der Fälle voraus, nennt aber `PTC-CT-36` nicht. Nach dem neuen Text wäre jedes Lesen der bestehenden Fälle `UNREADABLE`. In der Abdeckungstabelle fehlen beide neuen Fälle bei [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs). `PRV-CT-220` prüft bei der Stilllegung nur, dass der Entzug im Rest steht, nicht dass sie gelingt. | SPEC-682 Einleitung, Abdeckungstabelle der Spezifikation | dieselben Stellen | ja, im Text | Geltung nicht nachgezogen |
| L-8 | LOW | Die ADR benennt eine Bedrohung, das Bedrohungsregister führt sie nicht. | [MR-004](../../harness/conventions/MR-004-bedrohungsregister.md) | Bedrohungstabelle und SEC-Tabelle | ja, im Text | Geltung nicht nachgezogen |
| L-9 | LOW | Ablösung und Index: Die Worte „soweit das Ziel das erkennen lässt“ stehen in [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) auch in der Zeile `PTC-CT-09` und gelten nach „Alles Übrige gilt fort“ weiter. Die Indexzeile von [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) erhält „teils abgelöst durch“ nicht. Der Index-Patch passt nicht mehr, sobald die Zeile zu [ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) steht. | Indexform, etwa bei [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) | [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) „Supersedes“, Index-Patch | ja, beim Anwenden | Ablösung nicht vollständig benannt |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **L-1: SPEC-678 Nr. 1,** statt „`notApplicable` zählt mit Grund als bestanden, ohne Grund nicht.“:

  > Der Fall ist bestanden, wenn jede Zeile bestanden oder mit Grund `notApplicable` ist. Eine Zeile ist
  > `notApplicable` allein, wenn es ihren Gegenstand am Ziel nicht gibt. Dass der Connector oder sein Client sie nicht
  > erfüllen oder das Recht nicht abfragen kann, ist kein Grund; der Fall ist dann nicht bestanden. Ob ein Grund
  > zutrifft, prüft, wer den Nachweis führt, nicht die Bibliothek.

  In `PTC-CT-36` statt des letzten Satzes der Fallspalte:

  > Kennt das Ziel für eine Zeile kein getrenntes Leserecht, prüft der Test das nächstgrößere, das es kennt, und nennt
  > es. `notApplicable` ist die Zeile allein, wenn das Ziel keines kennt.

  Die Klasse tritt zum dritten Mal auf. Verlangt ist deshalb ihre vollständige Abdeckung mit einem Satz in **SPEC-682,
  Einleitung**:

  > Nennt ein Fall `PTC-CT-*` außer für `iam` keine engeren Gründe, ist eine Zeile `notApplicable` allein, wenn es ihren
  > Gegenstand am Ziel nicht gibt; dass der Connector oder sein Client sie nicht erfüllen kann, ist kein Grund.

- **L-2: `PTC-CT-36`,** Orakel zu (h):

  > (h): nie ein Ergebnis, dem der Inhalt fehlt. Fragt der Connector davor und danach ab: `UNREADABLE`, auch mit
  > `CONNECTOR_RETRYABLE`. Sonst ist auch ein Ergebnis mit dem ganzen Inhalt richtig.

- **L-3: SPEC-678 Nr. 1,** „Als Beleg genügt eines von dreien:“, die erste Zeile ersetzt, eine dritte ergänzt:

  > - **Zusage des Ziels:** Es weist ein Lesen ohne ausreichendes Recht ab oder kennzeichnet in der Antwort, was es
  >   weglässt. Das zählt allein, wenn es für jede Art von Beschränkung gilt, die das Ziel an diesen Inhalten kennt.
  > - **Keine Beschränkung unterhalb des Zugangs:** Wer sich verbinden darf, liest am Ziel jeden solchen Inhalt. Kennt
  >   das Ziel eine Beschränkung, die sich einschalten lässt, zählt das allein, wenn der Connector bei diesem Lesen
  >   feststellt, dass sie aus ist.

  [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) Nr. 1 entsprechend: „**Drei Wege.** Das Ziel sagt zu,
  ein Lesen ohne Recht abzuweisen oder zu kennzeichnen, oder es kennt unterhalb des Zugangs keine Leserechte, oder der
  Connector fragt die Rechte ab, die für sein angemeldetes Konto gelten.“ Der Trigger nennt dann „keiner der drei Wege“.

- **L-4: SPEC-678 Nr. 1,** statt „Einen Schreibaufruf, der … sendet er nicht; das Ergebnis ist `REJECTED`.“:

  > In `apply` sendet er dann keinen Schreibaufruf, der eine ganze Liste oder Darstellung aus einem solchen Lesen
  > bildet. Das Ergebnis ist nie `APPLIED`, sondern, soweit kein anderer Ausgang vorgeht, `REJECTED` mit
  > `CONNECTOR_PERMANENT_FAILURE` und dem Grund, bei verschiedenen Antworten davor und danach `RETRYABLE` mit
  > `CONNECTOR_RETRYABLE`. Ein gezieltes Entfernen sendet er wie unten.

  „Wie unten“ meint den Absatz „Zeigt dem Connector sein Lesen einen Teil des zu Entfernenden nicht“. In `PTC-CT-36`,
  Orakel zu (i), am Anfang:

  > (i): `REJECTED` oder `RETRYABLE`, nie `APPLIED`, soweit der Connector dafür liest;

- **L-5: [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md),** „Grenze“:

  > Grenze: `iam` ist nicht erfasst. Keycloak prüft seine Rollen vor jedem Aufruf (SPEC-220 Nr. 9). Für jedes andere
  > Ziel der Fachdomäne `iam` prüft kein Vertragsfall, ob es Felder, Zuordnungen oder Konten verschweigt. Das ist offen
  > und zu klären, bevor der erste dieser Connectoren gebaut wird.

  Dazu ein Slice in `open/` „Verschwiegenes beim Lesen von IAM-Zielen festlegen“ mit der Bedrohung im Ziel. slice-501
  bis slice-505 nennen ihn als Voraussetzung. Er klärt auch, ob ein User Profile in Keycloak Attribute verbirgt.

- **L-6:** Fassung der Nutzerfragen unten, wortgleich auch für
  [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) „Zur Annahme durch den Operator“. In „Konsequenzen“
  statt „wartet auch ein Entzug, bis der Betreiber es wiederherstellt. Er wird gemeldet.“:

  > steht auch ein Entzug still, und der Zugang bleibt offen. Er wird gemeldet. Ist das Recht wiederhergestellt, gibt
  > eine berechtigte Person den Auftrag mit `RESUME` wieder frei.

- **L-7: SPEC-682, Einleitung,** nach „jede Operation mit `released` nachgewiesen.“:

  > Ebenso ist `PTC-CT-36` für jede Klasse bestanden.

  In der Abdeckungstabelle bei [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
  nach der Spanne der `PRV-CT` „`PRV-CT-220`“ und nach „`PTC-CT-31`“ „`PTC-CT-36`“; bei
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) beide nach „`PRV-CT-202`“
  bzw. „`PTC-CT-26`“. In `PRV-CT-220`, Stilllegung mit Rest:

  > Der ausstehende Entzug steht im Rest. Mit seinem Auftrag in `QUARANTINED` und unter der manuellen Sperre legen zwei
  > Personen die Bindung still; dasselbe ohne Nachweis `PTC-CT-36`.

- **L-8: Bedrohungsregister und SEC-Tabelle,** mit den nächsten freien Kennungen, hier THR-519 und SEC-540; bei
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) wird die Spanne bis SEC-540
  verlängert:

  > | THR-519 | T/R/E | Das Ziel verschweigt, was das Konto des Connectors nicht lesen darf; ein bestehender Zugang gilt
  > als entzogen oder ein Bestand als vollständig, bei DF-135; A-123 | Beide | Hoch | Beleg des Leserechts je Lesen,
  > sonst `UNREADABLE`; ohne Nachweis keine Operation (SPEC-678 Nr. 1). Nicht verhindert: Entzug und Rückgabe des Rechts
  > zwischen zwei Abfragen; für `iam` gibt es allein die Prüfung nach SPEC-220 Nr. 9 | SEC-540 |

  > | SEC-540 | THR-519 | `PTC-CT-36`, `PRV-CT-220` | Verschwiegenes ergibt nie `ABSENT`, eine kürzere Menge, einen
  > vollständigen Bestand oder einen verifizierten Entzug; der Entzug bleibt geschuldet und gemeldet | beide |

  Beides sind im Dokument je eine Tabellenzeile; umbrochen ist hier nur das Zitat.

- **L-9: [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md), „Supersedes“,** nach „bleiben
  Betreiberpflicht.“ vor „Alles Übrige“:

  > Dazu in der Zeile `PTC-CT-09` die Worte „soweit das Ziel das erkennen lässt“, soweit das Ziel Inhalte verschweigt.

  Im Index erhält [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) mit der Annahme
  „Accepted, teils abgelöst durch [0225]“ mit Link, neben schon genannten Ablösungen. Die Zeile zu
  [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) kommt hinter die letzte vorhandene.

## Nutzerfragen (endgültige Fassung)

**Anforderung (Lastenheft):** keine Änderung.

**Frage 1, Technik:** Manche Geräte lassen beim Lesen einfach weg, was unser Konto nicht sehen darf. Dann sieht ein noch
bestehender Zugang aus wie entfernt. Soll der Connector bei jedem Lesen belegen müssen, dass er alles Nötige sehen darf?

- **Ja (Empfehlung):** Ein Entzug gilt nie als erledigt, nur weil das Gerät etwas verschweigt. Der Preis:
  - Fehlt dem Konto ein Leserecht, wird an den betroffenen Einträgen nichts geändert, auch kein Zugang entzogen. **Der
    Zugang bleibt im Gerät so lange offen;** das wird gemeldet.
  - Ist das Recht wieder da, läuft es nicht von selbst weiter. Eine berechtigte Person muss jeden angehaltenen Auftrag
    wieder freigeben.
  - Geräte, an denen sich das nicht belegen lässt, kann das System nicht verwalten. War ein solches Gerät schon
    angebunden, müssen zwei Personen die Bindung stilllegen, und jemand muss die Zugänge am Gerät selbst entfernen.
  - Jedes Lesen kostet bei manchen Geräten ein bis zwei Abfragen mehr.
  - Für IAM-Ziele wie LDAP gilt die Regel noch nicht, siehe Frage 2.
- **Nein:** Alle Geräte lassen sich anbinden. Fehlt ein Leserecht, kann ein bestehender Zugang als entzogen gelten, und
  niemand merkt es.

**Frage 2, Technik:** Bei Keycloak prüft unser Connector seine Rechte schon. Bei allen anderen geplanten IAM-Zielen,
also SCIM, LDAP, Active Directory, Datenbanken und Cloud-Diensten, ist dieselbe Lücke offen. Sollen wir sie klären,
bevor der erste dieser Connectoren gebaut wird?

- **Ja (Empfehlung):** Ein kleiner Slice kommt vor diese fünf. Sie beginnen etwas später.
- **Nein:** Die Connectoren entstehen ohne diese Prüfung und müssen später geändert werden. Bis dahin kann ein Entzug
  dort zu Unrecht als erledigt gelten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Folgen eines falschen `ABSENT` | geprüft, ohne Befund: Entzug, `DELETE`, Anlage, Drift mit `RESTORE`, Kennung, Übernahme, `confirmAbsence` und Schutzmaßnahme folgen aus `read`; `UNREADABLE` ist überall mehrdeutig und schreibt nicht |
| Anlage über Bestehendes | geprüft, ohne Befund: Zusätzlich schützt `PTC-CT-22` unmittelbar am Ziel |
| Bestandslauf | geprüft, ohne Befund: `complete` falsch belegt keine Abwesenheit. Eine Klasse ohne Nachweis macht den Lauf der ganzen Bindung `INCOMPLETE`; das ist sicher und steht im Fall |
| Stilllegung mit Rest | geprüft, ohne Befund am Text: Ein Auftrag in `QUARANTINED` hindert sie nicht; allein der Test fehlt (L-7) |
| Lesestand, Rollenwechsel, verborgene eigene Regeln | geprüft, ohne Befund: Verborgene Regeln schließen den Weg aus; die Zuordnung des Kontos und bestehende Verbindungen sind in (g) geprüft; die Restlücke zwischen zwei Abfragen ist benannt |
| Beleg je Session statt je Lesen | geprüft, zu Recht verworfen: Das bestätigende Lesen liegt in derselben Session |
| Wartende Entzüge und [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | geprüft, ohne Widerspruch: Ohne Entscheidung einer Person weiterlaufen muss nach f) allein die Transportabsicherung. Ein fehlendes Leserecht ist ein Befund über das Zielobjekt |
| Entzug trotzdem senden | geprüft, zu Recht verworfen: [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) lässt bei mehrdeutig kein Schreiben zu außer dem bestätigten Entzug; das trägt stärker als der Grund in der ADR |
| Meldung | geprüft, ohne Befund: Situationsbefund, Quarantäne, bei Schutzmaßnahmen `PROTECTIVE_MEASURE_BLOCKED` |
| Verhältnis zu `PTC-CT-28` | geprüft, ohne Widerspruch: Dort ist das Gelesene richtig und nur die Zeit ungesichert, hier ist das Gelesene selbst ohne Wert |
| Verhältnis zu `PTC-CT-29` und `PTC-CT-30` | geprüft, ohne Widerspruch: Dort unterbleibt jeder Aufruf je Konfiguration, hier zählt kein Ergebnis je Klasse; der strengere Fall geht vor |
| Kubernetes, SQL | erfüllbar: Beide weisen ohne Recht ab; bei Zeilenfiltern in Datenbanken braucht es den Zusatz aus L-3 |
| Felder mit `secret` | geprüft, ohne Befund: Eine Bindung führt sie nur, wenn `read` ihren Wert liefert (SPEC-678 Nr. 2) |
| [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) Nr. 8 | gilt zu Recht fort: Sie betrifft den Wechsel des Zugangs und bleibt neben dem Beleg nötig |
| Keycloak | Aussagen stimmen: Selbsttest je Aufruf, keine zweite Abfrage danach, feingranulare Berechtigungen nicht geprüft |
| LDAP, Active Directory | Aussagen stimmen: SPEC-212 verlangt das Recht vom Betreiber, geprüft wird es nicht |
| Mutationen | jede der neun trifft den genannten Teil; für (h) erst nach L-2 |
| Antworttext | stimmt. Zu ergänzen ist: „Ist das Recht wieder da, gibt eine Person die angehaltenen Aufträge frei.“ Nach der Entscheidung des Nutzers entfällt „Entschieden ist das noch nicht“ |
| Decken-Regel | geprüft, ohne Befund: kein Spec-Text nennt ADR, Slice, Welle oder Commit |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausnahme hebt Zusage auf · Orakel nicht erfüllbar · Regel ohne Fall für einfache Ziele
· Ergebnis nicht festgelegt · Offene Bedrohung ohne Träger · Restrisiko unvollständig vorgelegt · Geltung nicht
nachgezogen · Ablösung nicht vollständig benannt

„Ausnahme hebt Zusage auf“ und „Restrisiko unvollständig vorgelegt“ treten zum dritten Mal auf. Für die erste verlangt
L-1 einen allgemeinen Satz statt einer weiteren Einzelkorrektur. Für die zweite gilt: Jede Nutzerfrage nennt, was offen
bleibt, wer danach handeln muss, was dauerhaft gilt und wofür die Regel nicht gilt.

## Verdikt

**Nicht blockiert.** Die Regel widerspricht weder Lastenheft noch ADRs und hat eine Prüfform. L-1 bis L-5 vor der
Annahme einarbeiten, L-6 vor der Vorlage an den Nutzer, L-7 bis L-9 im selben Zug.

Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.

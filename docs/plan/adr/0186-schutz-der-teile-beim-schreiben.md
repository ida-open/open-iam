# ADR-0186: Schutz der Teile zwischen Lesen und Schreiben als Angabe des Connectors

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i),
[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) — ergänzt, siehe `Supersedes`;
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleiben

**Supersedes:** [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) teilweise, allein in drei Aussagen: dass für die
Prüfung des Connectors keine Angabe im Deskriptor hinzukommt; dass das Fenster zwischen Lesen und Schreiben für jede
Änderung hingenommen ist (jetzt allein für Entzüge); dass ein Connector ohne `PTC-CT-14` Bestehendes „sonst ändern“
kann (jetzt allein entziehen).

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und
Nr. 5 a), b), [SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre)
Nr. 2 e), Nr. 4 und Nr. 7 a), [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek)
Nr. 1 und Nr. 2,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Ressource kann mehrere Teile eines Ziels betreffen, etwa eine Regel an einer Gruppe von Ports. Geschrieben wird
nur, wenn jeder Teil zur Bindung gehört. Kommt zwischen dem Lesen und dem Schreiben ein fremder Teil hinzu, trifft der
Aufruf ihn mit, auch ein Entzug. [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) nimmt dieses Fenster hin, aber
niemand sieht, bei welchem Connector es besteht. Die externe Fachdomäne Open NET bittet, dass der Connector es angeben
muss.

**Was sie von ihren Zielen berichtet** (Angaben der Fachdomäne, hier nicht geprüft):

| Ziel | Teil der Ressource | Fenster |
|---|---|---|
| Kubernetes, nftables | steht in der Adresse | keins |
| OVN | Mitglieder der Port-Gruppe, vor dem Schreiben gelesen | soll mit der OVSDB-Operation `wait` in derselben Transaktion geschlossen werden, noch nicht getestet |
| SR Linux | Schnittstellen, an denen der Filter hängt | noch kein Ergebnis |
| Open vSwitch | nicht untersucht | unbekannt |

**Was der angenommene Stand abdeckt:**

- `PTC-CT-14` prüft, ob der Connector die Teile richtig bestimmt, nicht, was bei einer Änderung danach geschieht.
- `PTC-CT-12` prüft eine Änderung zwischen Lesen und Schreiben allein für Mitglieder der Ressource.
- `VERSION_TAG` sagt etwas über die Ressource. Ändert sich die Gruppe, an der sie hängt, muss sich ihr Versionsstand
  nicht ändern. Die Angabe sagt also nicht, ob das Fenster geschlossen ist.

**Reicht das Lastenheft?** Nein, es braucht einen Satz.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
i) verlangt, dass „nicht sicher ausführbare Operationen“ vor dem Schreiben abgewiesen werden, und das Kriterium
„Negative (Capability)“ sagt dasselbe für eine nicht nachgewiesene Zielfähigkeit. Weiß man vor dem Aufruf, dass die
Grenze nicht sicher gehalten werden kann, ist danach jeder Aufruf abzuweisen, auch ein Entzug. Eine Freigabe durch eine
zweite Person ersetzt den Satz nicht. Er ist Voraussetzung dieser ADR; sein Wortlaut steht unten.

## Entscheidung

1. **Angabe.** Der Connector nennt je Klasse, ob das Fenster geschlossen ist (`partsGuarded`). Wahr heißt: Kein
   Schreibaufruf wirkt, während die Ressource einen Teil außerhalb der Bindung betrifft, auch wenn sich die Zuordnung
   nach dem Lesen ändert. Falsch heißt: offen oder unbekannt. Zwischen beiden wird nicht unterschieden, weil daraus
   dasselbe folgt.
2. **Nachweis.** Wahr zählt nur mit den bestandenen Fällen `PTC-CT-14` und `PTC-CT-16` für Umsetzung, Version und
   Konfiguration, wie jede Garantie. Fehlt einer, gilt falsch.
3. **Ohne Nachweis allein Entzüge.** Anlegen, Erweitern und jede andere Änderung weist die Bibliothek ab. Ein Entzug,
   ein Deaktivieren und ein Löschen laufen, soweit sie keinen Zugang erweitern.
4. **Freigabe.** Beim Vorlegen trägt die Bibliothek die Klassen ohne geschlossenes Fenster in die Bindung ein
   (`unguardedClasses`). Die zweite Person gibt genau diese Vorlage frei, auch dass Entzüge dort einen fremden Bereich
   treffen können. Will sie das nicht, lehnt sie ab.
5. **Kleines Fenster.** Für diese Klassen liest der Connector die Teile unmittelbar vor jedem Schreibaufruf noch einmal
   selbst. Findet er einen fremden Teil, schreibt er nicht; der Entzug bleibt geschuldet und wird gemeldet.
6. **Danach.** Zeigt das Lesen nach dem Schreiben einen fremden Teil, wird das gemeldet, und es folgt kein weiterer
   Aufruf. Zurückgenommen wird nichts; das wäre ein weiterer Eingriff in den fremden Bereich.

**Warum allein Entzüge?** Die beiden Fehler sind verschieden schwer:

- **Eine Anlage oder Erweiterung** kann in einem fremden Bereich Zugang öffnen. Die Bibliothek nimmt das nicht zurück,
  und auch der spätere Entzug wird abgewiesen, weil die Ressource dann einen fremden Teil betrifft. Der Zugang bleibt
  offen, bis jemand im Ziel eingreift. Dass eine Anlage bis zum Nachweis wartet, öffnet dagegen nichts.
- **Ein Entzug** kann in einem fremden Bereich höchstens Zugang wegnehmen; was beim Entfernen Zugang erweitert, zählt
  nicht als Entzug. Das kann dort stören. Ein Verbot ließe aber jeden Zugang bestehen, der entzogen werden soll.
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
  e) und j) geben dem Entzug auch sonst den Vorrang.

Es ist dieselbe Richtung, die [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) für einen Connector ohne `PTC-CT-14`
gewählt hat. Open NET geht ebenfalls davon aus, dass ohne Nachweis nichts angelegt oder umgehängt wird. Es rechnet aber
damit, Bestehendes noch ändern zu können; das entfällt, denn auch eine Erweiterung einer bestehenden Regel öffnet Zugang
im fremden Bereich.

**Beide offenen Ergebnisse passen ohne spätere Änderung des Ports:** Besteht OVN mit `wait` den Fall, wird die Angabe
wahr, und mit der nächsten Fassung ist die Klasse voll nutzbar. Bleibt SR Linux offen, laufen dort allein Entzüge.

**Zeitpunkt:** `partsGuarded` und `unguardedClasses` gehören in den ersten Signaturstand von `blf-provisioning-api`.
Das Modul gibt es noch nicht, deshalb bricht nichts. Später wäre `partsGuarded` eine neue Pflichtangabe für jeden
Connector.

## Fragen an den Operator

**Frage 1, Anforderung.** Manche Connectoren können nicht ausschließen, dass zwischen Prüfung und Schreiben ein fremder
Bereich hinzukommt. Was dürfen sie, wenn die Vorlage das nennt und eine zweite Person sie so freigibt?

- **Alles:** Solche Ziele sind voll nutzbar. Eine neue Regel kann aber auch in einem fremden Bereich Zugang öffnen. Das
  wird gemeldet, und die Bibliothek nimmt es nicht zurück: Auch der spätere Entzug wartet, bis jemand den fremden
  Bereich im Ziel löst. Ein Entzug oder ein Löschen kann einen fremden Bereich mit treffen; nach einem Löschen fällt das
  nicht auf.
- **Allein Entzüge (Empfehlung):** Zugang in einem fremden Bereich wird so nicht geöffnet. Ein Entzug oder ein Löschen
  kann ihn weiter treffen und dort Zugang wegnehmen; nach einem Löschen fällt das nicht auf. Neues lässt sich auf diesen
  Zielen erst mit dem Nachweis anlegen oder übernehmen, und Bestehendes erst dann erweitern oder sonst ändern. Soll ein
  Wert durch einen anderen ersetzt werden, bleibt bis dahin der alte bestehen, auch wenn er Zugang gibt. Beenden lässt
  er sich nur durch einen eigenen Entzug.
- **Nichts:** Solche Ziele sind bis zum Nachweis nur lesbar. Dann laufen dort auch keine Entzüge.

Wie oft ein fremder Bereich gerade in diesem Zeitraum hinzukommt, ist nicht bekannt.

**Frage 2, Lastenheft,** nur bei „Alles“ oder „Allein Entzüge“: Darf der Satz dazu ins Lastenheft, mit
der passenden Ausnahme in einem bestehenden Kriterium? Heute verlangt es, dass auch Entzüge abgewiesen werden. Der
Wortlaut steht im nächsten Abschnitt.

**Frage 3, Technik,** setzt „Allein Entzüge“ und ein Ja zu Frage 2 voraus: Darf ADR-0186 angenommen und in die
Spezifikation übernommen werden?

Bei „Alles“ entfallen Nr. 3 der Entscheidung und der Zusatz zu `SPEC-677` Nr. 2 e), und `PRV-CT-141` lässt jede Änderung
zu. Bei „Nichts“ entfällt der Satz im Lastenheft, und die Bibliothek weist an diesen Klassen jeden Schreibaufruf ab.
Beides ist vor der Annahme einzuarbeiten.

## Wortlaut für das Lastenheft

[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
i), nach „werden vor dem Schreiben abgewiesen.“:

> Kann ein Connector nicht ausschließen, dass eine Ressource zwischen der Prüfung und dem Schreibaufruf einen Bereich
> außerhalb der Zielbindung betrifft, gibt er das an. Dann werden allein Entzüge ausgeführt, auch als Deaktivieren oder
> Löschen, soweit sie keinen Zugang erweitern, und nur, wenn die Zielbindung diese Art von Ressourcen nennt und so
> freigegeben ist; jede andere Änderung wird abgewiesen. Der Umfang wird in diesem Fall unmittelbar vor jedem
> Schreibaufruf erneut geprüft; betrifft die Ressource einen fremden Bereich, unterbleibt der Aufruf, auch ein Entzug.
> Ein Aufruf kann einen fremden Bereich dennoch treffen, der erst danach hinzukommt. Zeigt das folgende Lesen ihn, wird
> das gemeldet; nach einem Löschen ist es nicht feststellbar.

Neues Kriterium:

> - **Boundary (Umfang ändert sich vor dem Schreiben):** Gegeben: Ein Connector, der eine Änderung des Umfangs zwischen
>   Prüfung und Schreibaufruf nicht ausschließen kann. Wenn: Eine Zielbindung vorgelegt wird. Dann: Nennt sie die
>   betroffenen Arten von Ressourcen, und ohne Freigabe erfolgt kein Schreibaufruf. Nach der Freigabe wird ein Entzug
>   ausgeführt, eine Anlage wird abgewiesen. Kommt ein fremder Bereich nach dem ersten Abgleich und vor der erneuten
>   Prüfung hinzu, erfolgt kein Schreibaufruf, und die Abweisung wird gemeldet.

Bestehendes Kriterium „Negative (Capability)“, letzter Satz:

> Dann: Erfolgt kein Schreibaufruf, außer einem Entzug nach i).

Für „Alles“ heißt es dort „außer nach i) bei so freigegebener Zielbindung“, und in i) lautet der zweite Satz:
„Geschrieben wird dann nur, wenn die Zielbindung diese Art von Ressourcen nennt und
so freigegeben ist.“ Im Kriterium entfällt „eine Anlage wird abgewiesen“.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Unverändert | Nichts zu bauen | Das Fenster bleibt unsichtbar; die Garantie zur Konkurrenz ist für die Teile nicht dokumentiert |
| B — Allein in der Dokumentation des Connectors | Kein Feld | Die freigebende Person sieht es nicht in der Vorlage; kein Vertragsfall hält die Aussage |
| C — Ohne Nachweis kein Schreiben („Nichts“) | Kein fremder Bereich wird getroffen; das Lastenheft bleibt | Jeder Zugang, der entzogen werden soll, bleibt bis zum Nachweis offen |
| D — Ohne Nachweis alles nach Freigabe („Alles“) | Ziele voll nutzbar | Eine Anlage kann im fremden Bereich Zugang öffnen, den danach auch kein Entzug schließt |
| E — Angabe je Operation statt je Klasse | Genauer, falls ein Ziel nur einzelne Operationen absichert | Mehr Angaben und Fälle ohne bekannten Bedarf |
| **F — Ohne Nachweis allein Entzüge nach Freigabe („Allein Entzüge“), Angabe je Klasse, Lesen vor und nach dem Schreiben (gewählt)** | Öffnet keinen Zugang im fremden Bereich; Entzüge laufen; trägt beide Ergebnisse der offenen Prüfungen | Auf solchen Zielen entsteht bis zum Nachweis nichts Neues; ein Entzug kann einen fremden Bereich treffen; ein Satz im Lastenheft, zwei Felder, ein Vertragsfall je Connector |

## Konsequenzen

- Negativ, akzeptiert: Ein Entzug, ein Deaktivieren oder ein Löschen kann in einem fremden Bereich Zugang wegnehmen.
- Negativ, akzeptiert: Das Ersetzen eines Werts, der Zugang gibt, zählt als Erweiterung, außer wenn der neue Wert als
  enger deklariert ist. Es wird abgewiesen, und der bisherige Wert bleibt. Wer ihn beenden will, entzieht ihn.
- Negativ, akzeptiert: Abgewiesene Aufträge stehen in `QUARANTINED`. Liegt der Nachweis später vor und ist die neue
  Fassung freigegeben, brauchen sie eine Wiederaufnahme oder einen neuen Sollzustand.
- Negativ, akzeptiert: Nach einem `DELETE` gibt es nichts mehr zu lesen. Kam vorher ein fremder Teil hinzu, bleibt das
  unbemerkt.
- Negativ, akzeptiert: Zieht die Komposition einen Nachweis nach der Freigabe zurück, ändert sich die Liste der
  geltenden Fassung nicht. Nachweise gelten für genau eine Version und Konfiguration; ein zurückgezogener war falsch,
  und wer ihn zurückzieht, legt die Bindung neu vor oder sperrt sie.
- Grenze: Die Angabe betrifft den Zeitpunkt des Schreibens. Kommt ein fremder Teil später hinzu, gilt weiter die Regel
  aus [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) Nr. 5.
- Grenze: Für eine Klasse ohne `partField` prüft niemand die Teile; sie steht nicht in der Liste. Für `iam` ist die
  Liste deshalb leer.

## Fitness Function

| Aussage | Prüfung |
|---|---|
| Ein als geschlossen angegebenes Fenster ist es; sonst liest der Connector unmittelbar vor jedem Schreiben | `PTC-CT-16` je Connector |
| Die Vorlage nennt offene Fenster, dort laufen allein Entzüge, und ein danach gelesener fremder Teil wird gemeldet | `PRV-CT-141` in `make test` |
| Form der öffentlichen Typen | `make port-signaturen-check` |

## Entwurf der Spezifikation

Bezugsstand ist die Spezifikation in `243b386e6`. Ein neuer Fehlercode oder ein neues Audit-Ereignis entsteht
nicht.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `configurationDigest` das Feld `unguardedClasses: List<Text>`, dazu:

> `unguardedClasses` nennt aufsteigend jede Klasse der Bindung mit `partField`, für die `partsGuarded` nicht
> nachgewiesen ist (SPEC-678 Nr. 2). Bei der Art `target` ist die Liste leer, ebenso für `iam`. Die Bibliothek trägt sie
> beim Vorlegen ein; eine Angabe des Aufrufers bleibt ohne Wirkung.

**SPEC-675 Nr. 5 a),** im Absatz „Neue Fassung“, nach der Liste der Angaben, die eine Fassung ändern darf:

> `unguardedClasses` bestimmt die Bibliothek je Vorlage neu; eine andere Liste ist ein anderer Inhalt als der der
> geltenden Fassung.

**SPEC-675 Nr. 5 b),** im Absatz zum Nachweis bei der Freigabe:

> Fehlt der Nachweis für `partsGuarded` bei einer Klasse mit `partField`, die `unguardedClasses` nicht nennt, ist die
> Freigabe `CAPABILITY_MISSING`, außer bei der Art `target`. Sie verlangt dann eine neue Vorlage. Eine genannte Klasse,
> deren Nachweis inzwischen vorliegt, hindert die Freigabe nicht.

**SPEC-677 Nr. 2 e),** nach den Sätzen zu den Teilen:

> Nennt `unguardedClasses` die Klasse, ist jeder erweiternde und jeder neutrale Auftrag `CAPABILITY_MISSING`, ebenso
> jede Anlage; ein einschränkender läuft. Bei einem gemischten Auftrag (Nr. 1 d)) gilt das je Operation: Er sendet und
> verifiziert allein die einschränkenden und geht danach mit `CAPABILITY_MISSING` nach `QUARANTINED`. `adopt` zu einer
> Ressource dieser Klasse ist `CAPABILITY_MISSING`, ohne Auftrag und ohne Übernahmeabsicht. Der Auftrag einer schon
> offenen Übernahme sendet nichts, auch nichts Einschränkendes, und geht mit diesem Code nach `QUARANTINED`.

**SPEC-677 Nr. 4,** am Ende:

> Zeigt das Lesen nach einem Schreibaufruf einen Teil außerhalb der Bindung, folgt der Ausgang des Auftrags weiter
> dieser Nummer. Die Bibliothek meldet die Situation außerhalb-der-Verwaltung mit `FIELD_NOT_MANAGED`, ohne den Teil zu
> nennen, `ResourceView.inSync` ist falsch, und es beginnt kein weiterer Schreibaufruf (Nr. 2 e)). Sie nimmt nichts
> zurück.

**SPEC-677 Nr. 7 a),** im Satz zu Feldern mit `secret`, `UNION` und `grants`, statt „Hält eine Sperre für Erweiterungen
(Nr. 6, SPEC-676 Nr. 3, SPEC-680) sie zurück“:

> Hält eine Sperre für Erweiterungen (Nr. 6, SPEC-676 Nr. 3, SPEC-680) sie zurück oder weist Nr. 2 e) sie wegen
> `unguardedClasses` ab

**SPEC-678 Nr. 1,** nach dem Satz „jede andere Operation weist der Connector nur dann mit `WRITE_LOCKED` ab, wenn sie
die Teile ändert“:

> Nennt `session.binding.unguardedClasses` die Klasse, liest der Connector, gleich was sein Deskriptor zu `partsGuarded`
> angibt, die betroffenen Teile in jedem `apply` unmittelbar vor dem ersten schreibenden Zielaufruf, auch vor einem
> Entzug und einem `DELETE`. Betrifft die Ressource einen Teil außerhalb der Bindung, ist das Ergebnis `REJECTED` mit
> `FIELD_NOT_MANAGED`; misslingt das Lesen, ist es `RETRYABLE` mit `CONNECTOR_RETRYABLE`, je ohne schreibenden
> Zielaufruf. Für eine Operation, die ändert, welche Teile die Ressource betrifft, gilt daneben die Regel oben: Nicht
> bestimmbare Teile sind `REJECTED` mit `WRITE_LOCKED`. `RETRYABLE` ist auch dort allein ein vorübergehend gescheitertes
> Lesen.

**SPEC-678 Nr. 2,** `ConnectorClass` erhält `partsGuarded: Boolean`, dazu:

> `partsGuarded` sagt zu, dass kein Schreibaufruf dieser Klasse wirkt, während die Ressource einen Teil außerhalb von
> `session.binding.scope.parts` betrifft, auch wenn sich das nach dem Lesen ändert. Das gilt für jede Operation der
> Klasse samt Anlage. Tragen kann es, dass der Teil unveränderlich in der Adresse der Ressource steht oder dass das Ziel
> Prüfung und Schreiben in einer Transaktion ausführt. Die Zusage gilt nur, wenn `PTC-CT-14` und `PTC-CT-16` bestanden
> sind; sonst gilt falsch. Auch ein Connector, der es nicht weiß, nennt falsch. `VERSION_TAG` allein trägt sie nicht:
> Der Versionsstand einer Ressource muss sich nicht ändern, wenn sich ihre Teile ändern.

**SPEC-681,** `CAPABILITY_MISSING`, Auslöser ergänzt um: „erweiternder oder neutraler Auftrag oder Anlage an einer
Klasse in `unguardedClasses` (SPEC-677 Nr. 2 e)); Freigabe einer Vorlage, die eine Klasse ohne Nachweis für
`partsGuarded` nicht nennt (SPEC-675 Nr. 5 b))“.

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PTC-CT-16` | e), i) | Klasse mit `partField`, je Operation der Beschreibung samt Anlage und `DELETE`. **Angabe wahr:** Der Test ordnet der Ressource bzw. ihrer Gruppe einen fremden Teil zu, nachdem der Connector die Teile gelesen hat und bevor der Schreibaufruf wirkt: Das Ziel bleibt unverändert, das Ergebnis ist `REJECTED` oder `RETRYABLE`, nie `APPLIED` oder `UNKNOWN`. Steht der Teil in der Adresse, versucht der Test, ihn zu ändern: Das Ziel lässt es nicht zu, oder es entsteht eine andere Ressource, und die geschriebene liegt in der Bindung. **Klasse in `session.binding.unguardedClasses`,** bei jeder Angabe: Der fremde Teil kommt nach dem `read` der Bibliothek und vor `apply` hinzu: `REJECTED` mit `FIELD_NOT_MANAGED`; Lesen in `apply` vorübergehend gestört: `RETRYABLE`; je kein schreibender Zielaufruf |
| `PRV-CT-141` | e), i) | Fake-Connector mit einer Klasse mit und einer ohne Nachweis für `partsGuarded`. Vorlage: `unguardedClasses` nennt allein die zweite, auch wenn der Aufrufer anderes angibt; nach der Freigabe laufen an der ersten alle Operationen, an der zweiten allein der Entzug und das einschränkende `DELETE`; Anlage, Erweiterung, neutrale Änderung und ein `DELETE` mit `absenceGrants` sind dort `CAPABILITY_MISSING` ohne Aufruf. Gemischter Auftrag einer Fachdomäne mit `RestoreHold`: Der Entzug ist gesendet und verifiziert, danach `QUARANTINED` mit `CAPABILITY_MISSING`. `adopt` an der zweiten: `CAPABILITY_MISSING`, kein Auftrag. Offene Übernahme mit einem zu entfernenden und einem hinzuzufügenden Mitglied, neue Fassung nennt die Klasse: kein Aufruf. Behauptet der Deskriptor wahr ohne `PTC-CT-16`: genannt. Ebenso mit `PTC-CT-16` und ohne `PTC-CT-14`. Nachweis entfällt zwischen Vorlage und Freigabe: `CAPABILITY_MISSING`, geltende Fassung unverändert. Nachweis kommt nach der Freigabe hinzu: Eine sonst gleiche Vorlage ist eine neue Fassung mit leerer Liste, nach deren Freigabe die Anlage läuft. Bindung mit der Art `target`: leer. Fremder Teil erscheint während eines `REMOVE_MEMBER` an der zweiten: Das Lesen danach bestätigt den Auftrag, Meldung mit `FIELD_NOT_MANAGED` ohne Namen, `inSync` falsch, der nächste Auftrag ohne Aufruf |

**Sicht:** Keine Änderung.

## Rote Mutationen

| Mutation | Fall |
|---|---|
| Connector sichert allein den Versionsstand der Ressource, nicht die Gruppe | `PTC-CT-16` |
| Anlage oder `DELETE` ohne Absicherung bei Angabe wahr (je eine) | `PTC-CT-16` |
| Connector liest bei Angabe falsch vor Entzug oder `DELETE` nicht (je eine) | `PTC-CT-16` |
| Connector mit Angabe wahr liest trotz Eintrag in `unguardedClasses` nicht | `PTC-CT-16` |
| Greifende Absicherung meldet `UNKNOWN` | `PTC-CT-16` |
| Gestörtes Lesen in `apply` wird übergangen | `PTC-CT-16` |
| Anlage, Erweiterung, neutrale Änderung oder erweiterndes `DELETE` läuft an einer genannten Klasse (je eine) | `PRV-CT-141` |
| Auch der Entzug wird abgewiesen, als eigener oder im gemischten Auftrag (je eine) | `PRV-CT-141` |
| Das Entfernen der Übernahme wird gesendet | `PRV-CT-141` |
| Behauptung des Deskriptors zählt ohne `PTC-CT-14` oder ohne `PTC-CT-16` (je eine) | `PRV-CT-141` |
| Liste des Aufrufers wird übernommen | `PRV-CT-141` |
| Freigabe prüft den Nachweis nicht erneut | `PRV-CT-141` |
| Geänderte Liste gilt als gleicher Inhalt | `PRV-CT-141` |
| Bindung an das ganze Ziel nennt Klassen | `PRV-CT-141` |
| Danach gelesener fremder Teil wird nicht gemeldet; `inSync` bleibt wahr (je eine) | `PRV-CT-141` |

## Gesucht nach

`partField`, `scope.parts`, `VERSION_TAG`, `concurrency`, `ConnectorClass`, `ConnectorDescriptor`, `TargetBinding`,
`BindingView`, `findings`, `PTC-CT-12`, `PTC-CT-14`, „Restfenster“, „zwischen Lesen und Schreiben“ in Spezifikation,
Plänen und ADRs. Gelesen: `SPEC-428` Nr. 1, `SPEC-675` Nr. 3 bis 6, `SPEC-677` Nr. 1 bis 7, `SPEC-678`, `SPEC-679` Nr. 1
bis 3, `SPEC-681`, `SPEC-682`, ADR-0175 und die Pläne zum Bau der Bibliothek. `BindingView`
braucht kein Feld: `binding` und `proposed` tragen die Liste.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass eine Änderung trotz des Lesens davor einen fremden Teil getroffen hat.
- Eine Fachdomäne meldet, dass ein Ziel den Nachweis dauerhaft nicht erbringen kann und Anlagen dort gebraucht werden.
- Ein Ziel sichert nachweislich nur einzelne Operationen einer Klasse ab (Option E).

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist ein Wunsch der externen Fachdomäne Open NET. Das Review gemeinsam mit
  dem Entwurf der Spezifikation steht aus.
- 2026-12-23: F-1 bis F-5 des Reviews eingearbeitet: Satz im Lastenheft als eigene Frage, ohne Nachweis allein Entzüge,
  erneutes Lesen nach der Liste der Bindung.
- 2026-12-23: N-1 bis N-5 der Nachschau übernommen.
- 2026-12-23: `Accepted` durch den Operator, mit „Allein Entzüge“ und dem Satz im Lastenheft.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

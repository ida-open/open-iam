# ADR-0191: Einen Entzug aufgeben, wenn niemand die Ressource mehr verlangt

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), h),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang“),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) — teilweise abgelöst, siehe `Supersedes`;
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md),
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleiben, werden ergänzt

**Supersedes:** [ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) teilweise, allein in einer Aussage:
dass ein mit `DISCARD` verworfener Entzug immer geschuldet bleibt und das Stilllegen verhindert. Er bleibt es jetzt,
solange ein Bedarf ohne `protective` lebt oder eine lebende Schutzmaßnahme ihn verlangt.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 f)
und Nr. 7,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 5 und Nr.
7 a), [SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr.
2, Nr. 3 und Nr. 4 f),
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein entfallener Inhalt ist „zu entfernen“, bis ein Auftrag ihn verifiziert entfernt hat. Lässt sich die Ressource im
Ziel nie mehr eindeutig lesen oder weist das Ziel den Entzug dauerhaft ab, tritt das nicht ein. Eine berechtigte Person
kann den Auftrag verwerfen; der Entzug bleibt trotzdem geschuldet, und `retireBinding` ist dauerhaft `BINDING_IN_USE`.
Einen Ausweg gibt es heute allein, wenn auch das Quellobjekt gelöscht ist (`SPEC-679` Nr. 4 f)). Eine Fachdomäne müsste
also ein Objekt löschen, das sie noch braucht, um eine Anbindung zu beenden. Die Vorgänger-ADR nennt den geschuldeten
Entzug als gewollt, behandelt den Dauerzustand aber nicht.

**Was eine Bindung sonst offen hält und wie es endet:**

| Grund | Ende | Ändert diese ADR das? |
|---|---|---|
| Sperre aus einem mehrdeutigen Befund | hält nicht offen: `SPEC-677` Nr. 2 d) weist deshalb keinen Auftrag ab | nein, Klarstellung |
| Auftrag in `QUARANTINED` | `RESUME` oder `DISCARD` | nein |
| Behandlung nach `REMOVE` oder `DISABLE` | ausgeführt oder `KEEP` | nein |
| **zu entfernender Inhalt** | allein `VERIFIED` | **ja** |
| zurückgehaltene Entfernung, Konflikt- oder Erweiterungssperre | nach `SPEC-676` | nein |
| ungeklärter Schreibaufruf | allein Nachweis nach `SPEC-677` Nr. 3 | nein, bewusst |

### Trägt das Lastenheft das Aufgeben?

Ja, als **Lesart, die der Operator bestätigt** (Frage 1), und allein für einen Entzug, den kein lebender Notfallentzug
verlangt. Das Lastenheft sagt es für ein bestehendes Quellobjekt nicht ausdrücklich; kein Satz verbietet es, und eine
Änderung des Lastenhefts ist nicht nötig:

- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) sieht für dauerhafte
  Fehler manuelle Entscheidungen vor. Sie sind „autorisiert und auditiert und umgehen keine Schutzgrenzen“.
- [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) nennt für die Ressource eines
  gelöschten Objekts ausdrücklich, dass ein Entzug aussteht, „bis er verifiziert oder durch eine berechtigte
  Entscheidung verworfen“ ist. Für ein bestehendes Quellobjekt schweigt es. Nichts dort macht das Bestehen des
  Quellobjekts zum Schutz: Maßgeblich ist, dass niemand die Ressource mehr verlangt, und die Entscheidung ist dieselbe.
- [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nimmt einen verworfenen Auftrag von der Zusage
  aus, dass Entzüge ausgeführt werden. Der Satz gilt der IAM-Provisionierung. Er stützt die Lesart, trägt sie aber nicht
  allein.

**Grenzen aus dem Lastenheft:**

- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e): Bei unbekanntem Ausgang
  bleibt die Ressource gesperrt, bis eine sichere Fortsetzung nachgewiesen ist. Das ist eine Schutzgrenze; `DISCARD`
  umgeht sie nicht.
- Derselbe Buchstabe verlangt, dass eine nicht ausführbare Schutzmaßnahme gemeldet wird. Solange sie lebt, verlangt die
  Fachdomäne den Entzug. Eine Entscheidung über den Auftrag nimmt ihn nicht zurück; das kann allein die Fachdomäne,
  indem sie die Maßnahme entfallen lässt.
- Ein verworfener Entzug ist kein Erfolg (Buchstabe f)). Audit und Lesesicht dürfen ihn nicht so aussehen lassen.

## Entscheidung

Wir wählen: **`DISCARD` gibt den Entzug auf, den der Auftrag trägt, sobald kein Bedarf ohne `protective` mehr lebt. Was
eine lebende Schutzmaßnahme entzieht, bleibt immer geschuldet.**

1. **Bedingung.** Es zählt der Stand bei der Entscheidung, unter der Sperre der Ressource. Ein früher verworfener Entzug
   bleibt geschuldet; entfällt danach der letzte Bedarf, entsteht für ihn ein neuer Auftrag, und erst dessen Verwerfen
   gibt ihn auf. So kann niemand vorab aufgeben.
2. **Umfang.** Aufgegeben sind Mitglieder, Einträge und Feldwerte. Das Löschen oder Deaktivieren einer verwaisten
   Ressource beendet weiter `KEEP`.
3. **Ungeklärter Aufruf.** Er bleibt samt Sperre, bis er geklärt ist. Bis dahin ist die Bindung nicht stilllegbar.
4. **Audit.** Das Ereignis der Entscheidung nennt Person, Auftrag und Ressource und sagt mit `REMOVAL_ABANDONED`, dass
   ein Entzug unbestätigt aufgegeben ist. Namen und Werte nennt es nicht.
5. **Lesesicht.** `inSync` bleibt falsch, bis ein späteres Lesen die Ressource vollständig und ohne Abweichung zeigt.
   Ein Lesen unter einem anderen Zugang als dem, aus dem der Inhalt stammt, genügt dafür nicht: Er kann dort unsichtbar
   sein. Die Ressource bleibt in der Liste mit `openOnly`, hindert das Stilllegen aber nicht.
6. **Taucht der Inhalt wieder auf,** solange die Bindung besteht, ist er eine Abweichung, und die Fachdomäne
   entscheidet. Ein neuer Bedarf erbt ihn nicht: Hat bis dahin kein Lesen nach Punkt 5 die Ressource ohne Rest gezeigt,
   wird entfernt, was er nicht verlangt. Danach gilt wieder die gewöhnliche Vorlage von Abweichungen.
7. **Der Name wird nicht aufbewahrt.** Er kann eine Person nennen, deren Löschen sonst unvollständig bliebe. Die
   Bibliothek hält nur fest, dass etwas aufgegeben ist und aus welchen Zugangskennungen es stammt.
8. **`iam`:** Die Sätze zum Aufgeben gelten dort nicht. Der Bedarf eines Paars lebt, solange das Paar besteht, und
   `retireBinding` gibt es nicht. `decide` mit `RESUME` und `DISCARD`, die Berechtigung und das Audit bleiben.
9. **Meldung.** Wird der Entzug einer lebenden Schutzmaßnahme verworfen und bleibt er ohne offenen Auftrag, ist die
   Maßnahme `PROTECTIVE_MEASURE_BLOCKED`. So bleibt er nicht unbemerkt liegen.

**Geprüfte Abläufe.** `e` ist ein Bedarf ohne `protective`, `m` eine Schutzmaßnahme:

| Ablauf | Ergebnis |
|---|---|
| `e` lebt, Entzug von a verworfen | geschuldet, `BINDING_IN_USE`, wie bisher |
| danach entfällt `e` | neuer Auftrag für a; nach dessen `DISCARD` ist die Bindung stilllegbar |
| `e` entfallen, `m` gegen x lebt, Auftrag trägt a und x, `DISCARD` | a aufgegeben, x geschuldet und einmal gemeldet; eine Bestandsaufnahme, die x zeigt, erzeugt den Entzug neu; Stilllegen erst nach dem Entfall von `m` und, wenn x dann noch geschuldet ist, nach dessen Auftrag oder Verwerfen |
| `m` verlangt `ABSENT`, `DISCARD` | nichts aufgegeben: Alles an der Ressource soll weg |
| Das Quellobjekt von `e` ist gelöscht, `m` eines anderen lebt, `DISCARD` | a aufgegeben, x bleibt geschuldet |
| `RETAIN`; ein Bedarf `ABSENT` entfällt, das Leeren blieb unbestätigt | der Rest ist mit `DISCARD` aufgebbar; bisher blieb er für immer offen |
| `REMOVE`, Entzug von a verworfen | das Löschen steht weiter aus, bis zur Freigabe oder `KEEP` |
| Hinzufügen von a mit ungeklärtem Ausgang, Entzug verworfen | Schreibsperre und `BINDING_IN_USE`, bis der Aufruf geklärt ist |
| a unter Zugang 1 bestätigt, unter Zugang 2 unsichtbar, Entzug abgewiesen, `DISCARD` | ein Lesen unter Zugang 2 beendet das Kennzeichen nicht, `inSync` bleibt falsch; eine neue Schutzmaßnahme gegen a wird gesendet |
| a aufgegeben, ein Lesen zeigt die Ressource ohne Rest, danach c von Hand eingefügt, neuer Bedarf mit b | c ist eine Abweichung und wird der Fachdomäne vorgelegt |
| Neuer Bedarf entsteht gleichzeitig mit `DISCARD` | einer wartet auf den anderen; danach ist a in beiden Reihenfolgen zu entfernen, wenn es im Ziel steht und nicht verlangt ist |
| Restore auf den Stand vor `DISCARD` | der Auftrag steht wieder in `QUARANTINED`, der Entzug ist wieder geschuldet; die Person entscheidet erneut |

**Verträglichkeit mit [ADR-0190](0190-form-eines-entziehenden-bedarfs.md)** (vorgelegt): Nach ihr gilt der letzte Bedarf
als entfallen, wenn allein noch Schutzmaßnahmen leben; für das Stilllegen zählt eine lebende Maßnahme weiter als Bedarf.
Diese Entscheidung stellt deshalb auf Bedarfe ohne `protective` ab und schützt den Entzug der Maßnahme eigens. Beide
gelten unabhängig voneinander und in jeder Reihenfolge der Annahme. ADR-0190 enthält den Schutz des Entzugs ebenfalls,
in `SPEC-679` Nr. 4 f) und im letzten Satz von `SPEC-677` Nr. 5. Er wird nur einmal übernommen: In `SPEC-679` Nr. 4 f)
entfällt der zweite, wortgleiche Einschub; in `SPEC-677` Nr. 5 gilt die Fassung dieser Entscheidung anstelle des ganzen
Satzes, auch wenn ADR-0190 zuerst oder danach übernommen wird.

**Akzeptierte Grenzen:**

- Im Ziel kann ein Zugang stehen bleiben, den niemand mehr verfolgt, sobald die Bindung stillgelegt ist. Das ist der
  Inhalt der Entscheidung, die eine berechtigte Person trifft.
- Bei einem neuen Bedarf wird auch ein von Hand eingefügter Inhalt ohne Vorlage entfernt, solange kein Lesen nach Punkt
  5 die Ressource ohne Rest gezeigt hat; bis dahin ist er vom aufgegebenen nicht zu unterscheiden. Dasselbe gilt schon
  nach [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md).
- Kehrt nach einem Wechsel des Zugangs der frühere nicht zurück, bleibt `inSync` falsch, auch wenn der Inhalt im Ziel
  längst fehlt. Die Bibliothek kann das unter dem neuen Zugang nicht belegen; stillgelegt werden kann die Bindung.
- Bleibt ein Aufruf für immer ungeklärt, bleibt auch die Bindung offen. Auswege sind ein Nachweis des Connectors oder
  bei `CONVERGENT_SET` die nachgetragene Höchstdauer `lateEffectBound`, je mit einem Lesen danach.

## Fragen an den Operator

1. **Darf eine berechtigte Person einen ausstehenden Entzug auch dann verwerfen, wenn das zugehörige Objekt im System
   noch besteht, aber niemand den Zugang mehr verlangt?** Empfehlung: ja. Das Lastenheft sagt das ausdrücklich nur für
   gelöschte Objekte. Für bestehende sagt es nichts dazu; mit einem Ja bestätigst du, dass es dort ebenso gilt. Die
   Folgen:
   - Der entzogene Zugang kann im Zielsystem stehen bleiben, und nach dem Stilllegen der Anbindung prüft das System ihn
     nicht mehr.
   - Die Entscheidung wird mit Person protokolliert und in der Übersicht nicht als erledigter Entzug gezeigt.
   - Einen Notfallentzug, der noch gilt, kann niemand so aufgeben.
   - Braucht später doch wieder jemand den Zugang, entfernt das System darin alles, was dann nicht verlangt ist, ohne
     Rückfrage auch von Hand Eingetragenes. Das gilt nicht mehr, sobald eine Prüfung den Zugang ohne Rest gezeigt hat.

   Bei Nein lässt sich eine solche Anbindung erst stilllegen, wenn das Zielsystem den Entzug doch noch bestätigt oder
   das zugehörige Objekt im System gelöscht und der Auftrag danach verworfen wird.
2. **Darf ADR-0191 angenommen und in die Spezifikation übernommen werden?** Empfehlung: ja. Das setzt ein Ja zu Frage 1
   voraus. Bei Nein bleibt es beim heutigen Verhalten wie bei einem Nein zu Frage 1.

## Verglichene Alternativen

| Alternative | Vorteil | Nachteil |
|---|---|---|
| `DISCARD` gibt auf, sobald kein Bedarf ohne `protective` lebt (gewählt) | vorhandene Entscheidung, Berechtigung und Signatur; gleiche Regel mit und ohne Löschen des Quellobjekts | ein Kennzeichen je Ressource; Bedeutung von `DISCARD` hängt am Bedarf |
| Nichts ändern | kein Zugang bleibt durch Entscheidung stehen | Bindung kann dauerhaft offen bleiben; der einzige Ausweg verlangt, ein gebrauchtes Objekt zu löschen |
| `DISCARD` gibt immer auf, auch bei lebendem Bedarf | einfachste Regel | der nächste Auftrag trüge den Entzug nicht mehr, obwohl die Ressource weiter genutzt wird; der Zugang bliebe unbemerkt |
| `retireBinding` übergeht geschuldete Entzüge auf ausdrückliche Angabe | Aufgeben erst beim Stilllegen | eine Angabe gäbe alle Entzüge der Bindung auf einmal auf, ohne Entscheidung je Ressource; Signatur ändert sich |
| `KEEP` auch für Inhalte und bei `RETAIN` | eigener Begriff für „bleibt stehen“ | `KEEP` entscheidet über die ganze Ressource; [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) lässt dabei offene Entzüge bewusst weiterlaufen |
| Aufgeben nach Zeitablauf | niemand muss handeln | ein Entzug entfiele ohne Entscheidung einer Person |

## Konsequenzen

- Keine Signatur ändert sich, und kein Fehlercode kommt hinzu. `PROTECTIVE_MEASURE_BLOCKED` bekommt einen weiteren Fall;
  die Liste in `SPEC-681` nennt ihn. `REMOVAL_ABANDONED` ist ein Wert des freien Felds `transition` in
  `domainProvisioning`; keine abschließende Liste der Spezifikation zählt dessen Werte auf (`SPEC-123`, `SPEC-679` Nr.
  2). Eine Audit-Aktion oder ein Ergebnis kommt nicht hinzu.
- Der Bestand der Ressource führt ein Kennzeichen mehr, mit Zugangskennungen, ohne Namen und Werte. Die Kennungen
  führt er für den bestätigten Stand und den Aufrufkontext schon.
- Wer eine Bindung stilllegen will, lässt die Bedarfe entfallen, verwirft danach die offenen Aufträge und entscheidet
  bei `REMOVE` oder `DISABLE` `KEEP` oder die Freigabe.

## Fitness Function

| Prüfung | Make-Target |
|---|---|
| `PRV-CT-158`, geänderter Teilfall in `PRV-CT-102` | `make contract-test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Im Wortlaut weicht er nicht ab; der
Zusatz in `SPEC-679` Nr. 4 f) stand dort schon.

**SPEC-677 Nr. 5,** statt des letzten Satzes („`DISCARD` an einem Auftrag einer Ressource nach SPEC-679 Nr. 4 e) gibt
auf, …“):

> `DISCARD` gibt die Mitglieder, Einträge und Feldwerte auf, die dieser Auftrag zu entfernen trägt, wenn die Ressource
> bei der Entscheidung keinen lebenden Bedarf ohne `protective` hat; geprüft wird das unter der Sperre der Ressource.
> Lebt ein solcher Bedarf, bleiben sie geschuldet (Nr. 7 a)). Was eine lebende Schutzmaßnahme entzieht, gibt `DISCARD`
> nie auf, bei `ABSENT` also nichts. Bleibt ein solcher Entzug nach der Entscheidung ohne offenen Auftrag, ist die
> Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED`, je `desiredVersion` einmal gemeldet. Bei einer Ressource nach SPEC-679
> Nr. 4 e) gibt es außerdem die Behandlung auf, die der Auftrag ausführt; sonst endet diese allein nach SPEC-675 Nr. 2
> b) und c). Einen unbekannten Ausgang klärt `DISCARD` nie: Schreibsperre und Aufrufkontext bleiben bis zum Nachweis
> nach Nr. 3. Für `iam` gelten die Sätze dieser Nummer zum Aufgeben nicht; `decide` und der Satz zum unbekannten Ausgang
> gelten auch dort. Lesart zu
> [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und
> [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): Das Verwerfen beendet einen
> ausstehenden Entzug auch bei bestehendem Quellobjekt, wenn kein Bedarf die Ressource mehr verlangt.

(In der Spezifikation lauten die Linkziele `lastenheft.md#…`.)

**SPEC-677 Nr. 7 a),** nach „bis ein Auftrag, der ihn trägt, `VERIFIED` ist“:

> oder eine Entscheidung ihn aufgibt (Nr. 5)

und vor dem Satz „Der Stand bleibt über Sollversionen, …“:

> Einen aufgegebenen Inhalt führt die Bibliothek nicht mehr, auch nicht als verlangt. Sie kennzeichnet die Ressource und
> hält dabei ohne Namen und Werte die Zugangskennungen fest, aus denen der letzte bestätigte Stand und jeder seither
> gesendete Aufruf zu einem solchen Inhalt stammen. Zeigt ein Lesen ihn, ist er eine Abweichung nach c). Ein Lesen
> **zählt** für das Kennzeichen, wenn es nach der Entscheidung begann, eindeutig ist, kein Aufruf ungeklärt ist und
> keine andere als seine eigene Zugangskennung festgehalten ist; eine unbekannte gilt als andere. Das Kennzeichen endet
> mit dem ersten zählenden Lesen, das den Sollzustand vollständig und ohne Abweichung zeigt. Entsteht vorher ein Bedarf
> ohne `protective`, ist jeder Inhalt des verwalteten Umfangs zu entfernen, den ein eindeutiger Vorab-Abgleich zeigt und
> der neue Sollzustand nicht verlangt; mit dem ersten zählenden endet das Kennzeichen. Solange eine andere
> Zugangskennung festgehalten ist, gilt für den Entzug einer Schutzmaßnahme, deren Inhalt das Lesen nicht zeigt, die
> Regel in Nr. 4 zum Wechsel des Zugangs.

**SPEC-675 Nr. 5 f),** nach „obwohl kein Bedarf sie verlangt; das zeigt `orphaned`.“:

> Es ist falsch, solange die Ressource das Kennzeichen eines aufgegebenen Entzugs trägt (SPEC-677 Nr. 7 a)).

**SPEC-675 Nr. 7,** in „**Offen** ist eine Ressource mit“ statt „Schreib-, Konflikt- oder Erweiterungssperre“:

> Schreibsperre nach SPEC-677 Nr. 3, Konflikt- oder Erweiterungssperre

und am Ende des Absatzes:

> Eine Situationssperre aus einem mehrdeutigen Befund (SPEC-677 Nr. 2 d)) macht eine Ressource allein nicht offen,
> ebenso wenig ein aufgegebener Entzug (SPEC-677 Nr. 5).

**SPEC-679 Nr. 2,** nach dem Satz zu `cause`:

> Gibt eine Entscheidung einen Entzug auf (SPEC-677 Nr. 5), trägt ihr Ereignis `transition = REMOVAL_ABANDONED` und die
> `resourceId`.

**SPEC-679 Nr. 3,** nach „ein verlangter Inhalt ohne solchen Eintrag ist bestätigt.“:

> Er führt außerdem je Ressource das Kennzeichen eines aufgegebenen Entzugs (SPEC-677 Nr. 7 a)) mit den dort genannten
> Zugangskennungen, ohne Namen und Werte.

**SPEC-679 Nr. 4 f),** nach „ist aufgegeben, was dieser Auftrag trägt“, soweit der Zusatz dort nicht schon steht
([ADR-0190](0190-form-eines-entziehenden-bedarfs.md) enthält ihn wortgleich):

> , außer dem Entzug einer lebenden Schutzmaßnahme

**SPEC-681,** Zeile `PROTECTIVE_MEASURE_BLOCKED`, am Ende der Bedeutung:

> ; verworfener Entzug einer lebenden Schutzmaßnahme ohne offenen Auftrag (SPEC-677 Nr. 5)

**SPEC-682,** `PRV-CT-102`, statt „Entzug mit `DISCARD` verworfen: `retireBinding` `BINDING_IN_USE`.“:

> Entzug mit `DISCARD` verworfen, solange ein Bedarf ohne `protective` lebt: Er bleibt geschuldet; entfällt danach der
> letzte Bedarf, ist `retireBinding` `BINDING_IN_USE`, und ein neuer Auftrag trägt ihn.

Neu:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-158` | c), e), f), h) | `RETAIN`, Bedarf e entfallen, Entzug von a in `QUARANTINED`, je weil das Ziel ihn abweist und weil die Ressource nicht eindeutig lesbar ist. **Aufgeben:** `DISCARD` durch einen Berechtigten: kein Schreibaufruf, ein Audit-Ereignis mit Person, `resourceId`, `REMOVAL_ABANDONED` und ohne Namen; `inSync` falsch, die Ressource steht mit `openOnly` in der Liste; der Name a steht nirgends mehr; `retireBinding` gelingt. Ohne Berechtigung: abgewiesen, auditiert, geschuldet. **Vorab:** `DISCARD`, während e lebt: ohne `REMOVAL_ABANDONED`; nach dem Entfall von e trägt ein neuer Auftrag a, `BINDING_IN_USE`, erst nach dessen `DISCARD` gelingt es. **Schutzmaßnahme:** m gegen x lebt, der Auftrag trägt a und x: a aufgegeben, x geschuldet, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `BINDING_IN_USE`; eine Bestandsaufnahme zeigt x: ein neuer Entzug von x. Dasselbe, wenn das Quellobjekt von e gelöscht ist. m mit `ABSENT`: nichts aufgegeben. **Wieder sichtbar:** Bestandsaufnahme zeigt a: `DriftHandler` gefragt, ohne Antwort kein Aufruf. Zeigt sie den Sollzustand ohne Abweichung: `inSync` wahr. **Neuer Bedarf** mit b, a steht im Ziel: a entfernt, b hinzugefügt, `DriftHandler` dazu nicht gefragt; gleichzeitig mit `DISCARD` in beiden Reihenfolgen dasselbe Ergebnis. **Ungeklärter Aufruf** `ADD_MEMBER` a: nach `DISCARD` bleibt die Schreibsperre, `BINDING_IN_USE`; nach der Klärung gelingt es. **`REMOVE`** ohne Freigabe: Nach `DISCARD` des Entzugs von a steht das Löschen aus, nach `KEEP` gelingt `retireBinding`. **`RETAIN` nach `ABSENT`:** Das Leeren blieb unbestätigt, der Bedarf mit `ABSENT` entfällt: nach `DISCARD` gelingt `retireBinding`. **Mehrdeutig ohne Offenes:** kein Auftrag, nichts zu entfernen, Bestandslauf mehrdeutig: `retireBinding` gelingt. **Zugangswechsel:** a unter Zugang 1 bestätigt, Zugang 2 sieht a nicht, Entzug abgewiesen, `DISCARD`; Bestandslauf unter Zugang 2 ohne a: `inSync` bleibt falsch. Neue Schutzmaßnahme gegen a: ein Aufruf, erst nach `APPLIED` und Lesen `VERIFIED`. Bestandslauf unter Zugang 1 ohne a: `inSync` wahr. **Danach von Hand:** a aufgegeben, ein zählendes Lesen ohne Abweichung, c von Hand eingefügt, neuer Bedarf mit b: c bleibt und wird dem `DriftHandler` vorgelegt |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| `DISCARD` gibt auch bei lebendem Bedarf auf | `PRV-CT-102`, `PRV-CT-158` |
| `DISCARD` gibt erst nach dem Löschen des Quellobjekts auf | `PRV-CT-158` |
| Entzug einer lebenden Schutzmaßnahme wird mit aufgegeben, je mit und ohne gelöschtes Quellobjekt | `PRV-CT-158` |
| lebende Schutzmaßnahme verhindert, dass a aufgegeben wird | `PRV-CT-158` |
| `DISCARD` hebt die Schreibsperre auf | `PRV-CT-158` |
| `DISCARD` beendet auch die Behandlung nach `REMOVE` | `PRV-CT-158` |
| Ereignis ohne `REMOVAL_ABANDONED`, oder mit ihm bei lebendem Bedarf (je eine) | `PRV-CT-158` |
| `inSync` wird mit `DISCARD` wahr | `PRV-CT-158` |
| Name des aufgegebenen Inhalts bleibt gespeichert | `PRV-CT-158` |
| neuer Bedarf lässt a als Abweichung stehen | `PRV-CT-158` |
| Bedarf wird ohne Sperre der Ressource geprüft | `PRV-CT-158` |
| Situationssperre zählt als offen | `PRV-CT-158` |
| ein Lesen unter anderem Zugang beendet das Kennzeichen | `PRV-CT-158` |
| das Kennzeichen führt keine Zugangskennung | `PRV-CT-158` |
| das Kennzeichen endet allein mit einem neuen Bedarf | `PRV-CT-158` |
| Verwerfen neben lebender Schutzmaßnahme ohne Meldung | `PRV-CT-158` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`DISCARD`, „aufgegeben“, „gibt auf“, „geschuldet“, „zu entfernen“, „Offen“, `BINDING_IN_USE`, `retireBinding`,
`Schreibsperre`, `Situationssperre`, `inSync`, `openOnly`, `accessId`,
„Zugangskennung“, `PROTECTIVE_MEASURE_BLOCKED`, `transition`, `ORDER_DECISION`, „verworfen“. Gelesen:
SPEC-119 Nr. 3, SPEC-123, SPEC-357 Nr. 3, SPEC-675 bis SPEC-681, `PRV-CT-102`, `-115`, `-120`, `-121` in SPEC-682 sowie
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) c), d), p),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f). `PRV-CT-115`, `-120`
und `-121` bleiben unverändert: Sie prüfen die Behandlung nach `KEEP` und den Fall des gelöschten Quellobjekts.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet eine Bindung, die allein wegen eines ungeklärten Aufrufs nicht stillzulegen ist, festgehalten
  im Beobachtungs-Register `docs/plan/planning/observations/`.
- Das Lastenheft ändert, wann ein Entzug verworfen werden darf
  ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f)).

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`; das Review gemeinsam mit dem Entwurf der Spezifikation steht aus |
| 2026-12-23 | Review gemeinsam mit dem Entwurf der Spezifikation: sechs Befunde, alle eingearbeitet |
| 2026-12-23 | `Accepted` durch den Operator |

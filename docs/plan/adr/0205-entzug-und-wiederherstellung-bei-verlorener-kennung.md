# ADR-0205: Verlorene Kennung: erwarteten Wert anzeigen, Entzug für den gelesenen Stand bestätigen

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i), j),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), d), h),
[ADR-0193](0193-anfangsgeheimnis-bei-der-anlage.md), [ADR-0194](0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)
(für Klassen mit einem Wert der Anlage als Kennung eingeschränkt),
[ADR-0197](0197-abwesenheit-einer-ressource-bestaetigen.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 4, Nr. 5 und Nr. 6,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 e),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 bis
4, [SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

Die ADR hat drei Teile, die einzeln angenommen werden können; A und B setzen den gemeinsamen voraus. Der **gemeinsame
Teil** und **Teil A** sind reine Technik. **Teil B** setzt eine Änderung des Lastenhefts voraus; ohne sie entfällt er.

## Kontext

Manche Ziele vergeben keine eigene Kennung. Dort trägt ein eindeutiger Wert, den die Anlage in ein lesbares Feld
schreibt, die stabile Kennung (ADR-0193). Bei SR Linux ist es das Feld `description`, und derselbe Wert ist zugleich das
Eigentumsmerkmal. Ändert oder leert ihn jemand, ist die Ressource mehrdeutig. Die Bibliothek schreibt nicht mehr, auch
keinen Entzug: Der Zugang bleibt offen, bis jemand am Ziel eingreift. Für Kennungen, die das Ziel vergibt, stellt sich
die Frage nicht; sie lassen sich nicht ändern.

**Die heutigen Wege, am Text geprüft:**

| Weg | Ergebnis |
|---|---|
| Den ursprünglichen Wert am Ziel wieder eintragen | **Trägt.** Der nächste Vorab-Abgleich liest Kennung und Merkmal als eigen, die Situationssperre endet (`SPEC-677` Nr. 2 d)). Ein Auftrag in `QUARANTINED` braucht danach `RESUME`. Der Wert muss zeichengleich sein, und die Bibliothek zeigt ihn niemandem: Ohne Sicherung der Zielkonfiguration ist er verloren |
| `adopt` | Bei einem Wert der Anlage immer `CAPABILITY_MISSING` (`SPEC-678` Nr. 1) |
| `releaseOwnership` (ADR-0194) | Bei geleertem Wert abgewiesen. **Bei geändertem kann es gelingen und ist eine Falle:** Das Objekt gilt danach bis zur Übernahme als fremd, auch mit eigenem Merkmal; übernehmen lässt es sich nie. Dann hilft auch der richtige Wert nicht mehr |
| `RESUME`, `DISCARD` | Umgehen die Situation nicht bzw. geben den Entzug auf |
| Objekt am Ziel von Hand löschen | Trägt; das nächste Lesen zeigt `ABSENT` |

**Jetzt entscheiden:** `DomainProvisioningPort`, `ResourceView` und `WriteOperation` sind öffentlich. Eine Operation
oder ein Feld gehört vor den ersten Signaturstand von `blf-provisioning-api`.

**Bedrohung:** Jemand gibt mit dem angezeigten Wert ein fremdes Objekt als eigenes aus, oder er bestätigt einen Entzug
an einem fremden Objekt.

## Entscheidung

### Gemeinsamer Teil: Verlorene Kennung anzeigen, Falle schließen

`ResourceView.identityUnproven` zeigt, dass einem Objekt die Kennung aus der Anlage fehlt oder dass sie abweicht.
`releaseOwnership` ist an solchen Klassen `CAPABILITY_MISSING`; damit ist die Falle zu. Das gilt auch ohne Teil A und B.
Wurde das Objekt wirklich ersetzt, geht kein brauchbarer Weg verloren: Übernehmen ließe sich das neue nie, und es hilft
wie bisher das Löschen am Ziel.

### Teil A: Erwarteten Wert anzeigen

Wir wählen: **Eine eigens berechtigte Person kann sich den erwarteten Wert anzeigen lassen und trägt ihn am Ziel ein.**

1. `expectedIdentity` mit eigener Berechtigung `IDENTITY_DISCLOSE` und Begründungscode, allein solange
   `identityUnproven` wahr ist und kein Bestandslauf das Objekt unter anderem Namen gezeigt hat. War das Objekt
   seither nachweislich abwesend, ist sie ebenso abgewiesen: Was jetzt dort steht, ist ein anderes. Jede Anzeige wird
   vorher auditiert, ohne den Wert.
2. Die Bibliothek schreibt nichts. Ob das Objekt wieder eigen ist, entscheidet allein das nächste Lesen.
3. **Erlaubt der Wert, ein fremdes Objekt als eigenes auszugeben?** Ja, aber nur unter derselben Adresse, wenn der Wert
   sie als Prüfwert enthält, und nur mit Schreibrecht am Ziel. Wer es hat, konnte den Wert vorher am Objekt oder in
   einer Sicherung lesen; er ist kein Geheimnis. Die Folge ist trotzdem ernst: Danach laufen auch Erweiterungen und ein
   Löschen. Deshalb eigene Berechtigung, Audit und die Pflicht, vorher zu prüfen, dass es noch dasselbe Objekt ist.

Eine zweite Person verlangt die Anzeige nicht: Sie ändert nichts, und die Wirkung hängt am Schreibrecht im Ziel.

### Teil B: Entzug nach Bestätigung

Wir wählen: **Eine berechtigte Person bestätigt für genau den gelesenen Stand, dass ein schon freigegebener Entzug trotz
fehlender Kennung läuft. Das Objekt wird dadurch nicht wieder eigen.**

1. **Gegenüberstellung.** `identityFinding` zeigt gelesenen Istzustand, letzten bekannten Stand und was der Entzug
   entfernt oder verengt. Von geheimen Feldern steht dort allein, ob sie abweichen und ob der Entzug sie ändert.
2. **Nur dieser Stand.** `confirmRemoval` nennt den Befund. Ändert sich das Objekt vor dem Schreiben, wird nichts
   gesendet; es braucht ein neues Lesen und eine neue Bestätigung. Welche Angabe wie geprüft ist, sagt die Tabelle
   unten.
3. **Ohne Lücke.** Der Connector erhält den bestätigten Stand und prüft ihn so, dass bis zur Wirkung niemand dazwischen
   schreiben kann, etwa als Bedingung derselben Transaktion oder unter einer Sperre des Ziels. Ohne Nachweis dafür ist
   die Bestätigung abgewiesen. Eine deklarierte Lücke gibt es nicht: Kein bekanntes Ziel braucht sie, und ein in der
   Lücke ersetztes fremdes Objekt wäre nach einem Löschen verloren, ohne dass ein Lesen es zeigt.
4. **Nur einschränkende Aufträge** (`SPEC-677` Nr. 1 a)). Öffnet das Löschen einen Zugang (`absenceGrants`), ist allein
   das Leeren davor einschränkend (`SPEC-677` Nr. 1 g)); das Löschen bleibt gesperrt. Ein neuer Begriff ist nicht nötig.
   Sperrt das Objekt jetzt, statt zu erlauben, gibt es keine Bestätigung: Sein Entfernen könnte einen Zugang öffnen.
5. **Personen.** Für einen Entzug genügt eine Person mit der Berechtigung `REMOVAL_CONFIRM`. Beim Löschen darf es nicht
   die sein, die die Löschfreigabe erteilt hat.
6. **Danach.** Zeigt das Lesen das Entzogene nicht mehr, ist der Auftrag `VERIFIED`, und die Meldung einer
   Schutzmaßnahme endet. Nach dem Leeren bleibt die Ressource mehrdeutig, `inSync` falsch und jede Erweiterung gesperrt.
   Nach dem Löschen ist sie nachweislich abwesend. Kehrt ein entzogener Inhalt zurück, beginnt der Weg neu.
7. **Grenzen.** Abgewiesen ist die Bestätigung bei fremdem Merkmal, mehreren Treffern, unlesbarem Ziel, offenem Aufruf,
   nach einem Restore bis zu dessen Freigabe, wenn ein Bestandslauf das Objekt mit der bisherigen Kennung unter anderem
   Namen gezeigt hat und wenn es seither nachweislich abwesend war. Keinen Befund gibt es außerdem bei einer Bindung mit
   `coordinationRef` und in einer Fachdomäne mit `AttemptValues`: Dort kann die Bibliothek den gelesenen Stand nicht
   zuordnen bzw. nicht vergleichen.

**Jede Angabe des gelesenen Stands und ihre Prüfung:**

| Angabe | Geprüft bis zur Wirkung des Schreibaufrufs |
|---|---|
| Felder der Klasse, auch das nach `partField` und ein leeres | Ja, durch den Connector |
| Mitglieder | Ja, genau diese |
| Aktivsein | Ja; ohne `DISABLE` kennt die Klasse keines |
| Wert unter `identityField`, auch ein leerer | Ja |
| `ownershipMarker` | Ja |
| Weitere Angaben, die Eigentum oder Teile belegen | Ja, wie Felder |
| Dass es unter dem Schlüssel nur dieses eine Objekt gibt | Ja |
| Versionsmerkmal | Ja, bis zum ersten eigenen Aufruf; danach ändert es sich durch ihn |
| Geheime Felder | Nur, ob sie abweichen, und nur beim Lesen der Bibliothek. Grenze |
| Was der Connector nicht zeigt | Nein; auch die Person sieht es nicht. Grenze |

**Warum eine Person und nicht zwei wie in ADR-0197:** Dort lässt eine falsche Aussage einen offenen Zugang als erledigt
gelten. Hier schließt sie einen; der Schaden ist ein Ausfall, der auffällt und sich beheben lässt. Dass sie einen
öffnet, schließt Nr. 4 aus. Der Entzug selbst ist
schon fachlich freigegeben, und jede Wartezeit lässt den Zugang offen. Das Löschen lässt sich nicht zurücknehmen; dort
sind es mit der Löschfreigabe zwei Personen. Form der Berechtigung, Begründungscode, Ablehnungen und Audit folgen
ADR-0197.

**`iam`** bleibt in allen Teilen unverändert; die Operationen sind dort abgewiesen.

## Lastenheft

Den **gemeinsamen Teil** und **Teil A** trägt das Lastenheft: Die Sicht und das Abweisen schreiben nichts. Die Anzeige
auch nicht, und die Einstufung folgt weiter allein dem Lesen.

**Teil B trägt es nicht.** Eine Lesart genügt nicht, weil der Wortlaut entgegensteht:

- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c): Bei mehrdeutigen
  Objekten „wird der Auftrag gesperrt und gemeldet, es findet kein Schreiben statt“; h): „mehrdeutig (Sperre und
  Meldung, kein Schreiben)“.
- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
  „Negative (mehrdeutig)“, „Negative (aktuelle Schutzfakten)“ und „Negative (nicht lesbar und nicht klassifizierbar)“:
  kein Schreibzugriff; „Out-of-Scope“: neue Port-Methoden.
- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f): Manuelle Entscheidungen
  „umgehen keine Schutzgrenzen“; i): Der Eigentumsnachweis wird erzwungen, und „nicht sicher bestimmbare Änderungen
  werden abgewiesen“; „Negative (Verwaltungsgrenze)“: Bei fehlendem Eigentumsnachweis „erfolgt kein
  Zielschreibzugriff“.

[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) bleibt unverändert: Das
Objekt ist mehrdeutig, nicht fremd.

Vorgeschlagener Text:

[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), neuer Buchstabe j):

> j) Trägt allein ein bei der Anlage geschriebener Wert die stabile Kennung und fehlt er an dem einzigen Treffer zu
> einer Ressource mit lokalem Eigentumsbeleg oder weicht er ab, bleibt das Objekt mehrdeutig. Eine berechtigte Person
> kann dann einen fachlich freigegebenen Entzug für genau den gelesenen Stand bestätigen, nachdem sie ihn und den
> letzten bekannten Stand gesehen hat; von geheimen Feldern sieht sie nie einen Wert, sondern allein, ob sie abweichen
> und ob der Entzug sie ändert, und nur an die Abweichung ist die Bestätigung insoweit gebunden. Ausgeführt wird er
> allein, soweit er keinen Zugang herstellt oder erweitert, und nur, wenn nachgewiesen ist, dass der bestätigte Stand
> bis zur Wirkung des Schreibaufrufs unverändert gilt. Ein Löschen verlangt außerdem die Löschfreigabe durch eine andere
> Person. Abgewiesen wird die Bestätigung, wenn dem Framework bekannt ist, dass das bisherige Objekt unter anderem Namen
> besteht oder inzwischen fehlte, wenn der Bereich mit einer anderen Zielbindung koordiniert genutzt wird oder wenn sich
> der gelesene Stand nicht vergleichen lässt. Trägt das Objekt ein fremdes Eigentumsmerkmal oder ist nach einem Restore
> die Sperre nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) nicht
> aufgelöst, erfolgt kein Schreibzugriff. Die Bestätigung wird auditiert, ist kein Eigentumsnachweis und gibt keine
> andere Änderung frei. Für die IAM-Provisionierung gilt dieser Buchstabe nicht.

Anpassungen, damit j) nirgends widersprochen wird:

- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) nach „es findet kein
  Schreiben statt“ und h) nach „mehrdeutig (Sperre und Meldung, kein Schreiben“: „außer einem bestätigten Entzug nach
  j)“
- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) „Negative
  (mehrdeutig)“, „Negative (aktuelle Schutzfakten)“ und „Negative (nicht lesbar und nicht klassifizierbar)“, je nach
  „Schreibzugriff“ zu mehrdeutig: „außer einem bestätigten Entzug nach j)“
- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) „Negative
  (unbestimmbare Markersemantik)“, nach „noch ein sonstiger Schreibzugriff“: „außer einem bestätigten Entzug nach j)“
- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) „Out-of-Scope“, nach
  „Connector-Verträge“: „außer für den bestätigten Entzug nach j)“
- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), nach „umgehen keine
  Schutzgrenzen“: „; der bestätigte Entzug nach
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) ist keine Umgehung“
- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), nach „Unzulässige oder
  nicht sicher bestimmbare Änderungen werden abgewiesen“: „, außer einem bestätigten Entzug nach
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j)“
- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) „Negative
  (Verwaltungsgrenze)“, nach „Zielschreibzugriff“: „außer einem bestätigten Entzug nach
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j)“

[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), neues
Akzeptanzkriterium:

> **Boundary (bestätigter Entzug bei verlorener Kennung):** Gegeben: Eine verwaltete Ressource, deren bei der Anlage
> geschriebene Kennung im Ziel geleert wurde, und ein freigegebener Entzug. Wenn: der Abgleich läuft, danach eine
> unberechtigte und dann eine berechtigte Person den gelesenen Stand bestätigt. Dann: wird die erste abgewiesen,
> und es erfolgt kein Schreibzugriff; nach der zweiten wird allein der Entzug ausgeführt und durch Lesen verifiziert;
> das Objekt bleibt mehrdeutig. Ändert sich das Objekt nach der Bestätigung, erfolgt kein Schreibzugriff.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Wert geleert, richtiger Wert wieder eingetragen | Eigen; `RESUME`, danach läuft alles wieder |
| Wert geleert, kein Entzug fällig | Nur `identityUnproven` und gesperrte Erweiterungen; Teil B hat nichts zu tun |
| Schutzmaßnahme blockiert, bestätigt | Entzogen, `VERIFIED`, Meldung endet |
| Objekt am selben Platz durch ein fremdes ohne Merkmal ersetzt | Bibliothek kann es nicht unterscheiden; die Person sieht beide Stände |
| Regel samt Beschreibung auf einen anderen Platz verschoben, am alten entsteht eine fremde | Nach einem Bestandslauf sind Anzeige und Bestätigung abgewiesen; vorher sieht es allein die Person |
| Erlaubende Regel durch eine sperrende ersetzt | Kein Befund, der Entzug bleibt gemeldet |
| Objekt gelöscht und als abwesend gelesen oder nach ADR-0197 bestätigt, danach steht dort eines ohne Kennung | `identityUnproven`, aber weder Anzeige noch Bestätigung; Weg ist das Löschen am Ziel |
| Neue Version des Connectors zeigt ein Mitglied nicht (ADR-0196) | Es steht unter „entfernt“, nicht unter „gelesen“; der Entzug wird trotzdem gesendet |
| Bereich mit einer anderen Bindung koordiniert, auch einer ohne Klassen (ADR-0198) | Keine Bestätigung; Teil A hilft |
| Alle Beschreibungen geleert | Jede Ressource steht einzeln in `bindingResources`; bestehende Zugänge bleiben, Erweiterungen warten. Weg: Zielkonfiguration wiederherstellen; dringende Entzüge einzeln bestätigen. Eine Sammelbestätigung gibt es nicht, weil jeder Stand gesehen werden muss |
| Bestätigter Aufruf endet mit unbekanntem Ausgang | `SPEC-677` Nr. 3 wie sonst; die Wiederholung desselben Auftrags braucht keine neue Bestätigung, auch wenn der erste Aufruf schon ein Feld verengt oder das Versionsmerkmal geändert hat |
| Restore auf einen Stand vor oder nach der Bestätigung | Befund und Bestätigung entfallen; nach der Freigabe neu lesen und neu bestätigen |
| Nur ein getrenntes Merkmal fehlt, die Kennung ist da | Nicht dieser Fall; das Merkmal wird nachgezogen (`SPEC-675` Nr. 4 b)) |

## Fragen an den Operator

**1. Technik, gemeinsamer Teil:** Manche Geräte haben keine eigene Kennung je Objekt. Die Bibliothek erkennt ihr Objekt
dort an einem Wert, den sie hineingeschrieben hat. Ändert ihn jemand, kann man der Bibliothek heute sagen, das alte
Objekt gebe es nicht mehr. Danach kann sie das Objekt nie wieder verwalten, auch nicht mit dem richtigen Wert. Soll
dieser Schritt bei solchen Geräten gesperrt sein, und soll die Bibliothek den fehlenden oder falschen Wert anzeigen?

- **Ja (Empfehlung):** Niemand verliert die Verwaltung aus Versehen. Wurde das Objekt wirklich ersetzt, hilft wie bisher
  das Löschen am Gerät.
- **Nein:** Die Falle bleibt und muss in der Anleitung stehen. Teil A und B entfallen.

„Anzeigen“ heißt hier: Die Bibliothek zeigt, dass der Wert fehlt oder nicht stimmt. Den richtigen nennt erst Teil A.

**2. Technik, Teil A:** Soll eine berechtigte Person den richtigen Wert angezeigt bekommen, um ihn am Gerät wieder
einzutragen?

- **Ja (Empfehlung):** Die Verwaltung lässt sich auch ohne Sicherung des Geräts wiederherstellen. Jede Anzeige steht im
  Audit. Nachteil: Wer am Gerät schreiben darf, könnte den Wert auf ein fremdes Objekt am selben Platz setzen; die
  Bibliothek verwaltet dann dieses, auch mit neuen Rechten und Löschen.
- **Nein:** Es hilft nur eine Sicherung des Geräts oder das Löschen von Hand.

**3. Teil B, zuerst die Anforderung:** Das Lastenheft verbietet heute jede Änderung an einem Objekt, das nicht sicher
zuzuordnen ist, auch den Entzug eines Zugangs. Soll es eine Ausnahme geben: Eine berechtigte Person sieht, was am Gerät
steht und was zuletzt bekannt war, und bestätigt den Entzug für genau diesen Stand? Der volle Wortlaut des Satzes, des
Akzeptanzkriteriums und der Anpassungen steht im Abschnitt „Lastenheft“.

- **Ja (Empfehlung):** Ein offener Zugang lässt sich schließen, ohne dass jemand am Gerät arbeitet. Neue Rechte bleiben
  gesperrt. Zum Löschen gehören zwei Personen. Nachteil: Irrt sich die Person, trifft der Entzug ein fremdes Objekt.
- **Ja, aber immer mit zwei Personen:** Sicherer gegen Irrtum, der Zugang bleibt länger offen. Dafür braucht es einen
  eigenen Entwurf; der vorliegende gilt dann nicht.
- **Nein:** Der Zugang bleibt offen und gemeldet, bis jemand am Gerät eingreift. Später nachzurüsten bräche die
  Schnittstelle.

**Teil B, danach die Technik,** nur bei Ja zur Anforderung: Soll die Umsetzung so in die Spezifikation, wie der Entwurf
sie beschreibt, mit zwei neuen Operationen und einem Nachweis, den jeder Connector dafür erbringen muss?

- **Ja (Empfehlung):** Der Connector prüft den bestätigten Stand ohne Lücke bis zur Wirkung. Kann er das nicht belegen,
  gibt es dort keine Bestätigung.
- **Nein:** Die Anforderung steht im Lastenheft, und die Umsetzung braucht einen neuen Entwurf.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| 1 — Nur dokumentieren: Wert aus der Sicherung des Ziels eintragen | Nichts zu bauen; trägt heute | Braucht eine Sicherung und Zugang zum Ziel; der Zugang bleibt so lange offen |
| **2 — Erwarteten Wert auditiert anzeigen (Teil A)** | Trägt auch ohne Sicherung; kein Schreiben, kein neues Lastenheft | Braucht weiter Zugang zum Ziel; der Wert lässt sich missbrauchen |
| 3 — Bibliothek schreibt den Wert nach zwei Bestätigungen neu | Niemand muss ans Ziel | Schreibt auf ein Objekt unklarer Herkunft und macht es eigen: Danach laufen auch Erweiterungen. Größere Änderung des Lastenhefts als Teil B, und Open NET braucht es am wenigsten |
| **4 — Entzug nach Bestätigung (Teil B)** | Schließt den offenen Zugang ohne Zugang zum Ziel; macht nichts eigen | Braucht das Lastenheft, zwei Operationen und einen Nachweis des Connectors |
| 5 — Wie 4, mit gezeigter Lücke zwischen Prüfung und Schreiben | Auch für Ziele ohne Bedingung und Sperre | Derzeit braucht sie kein bekanntes Ziel. Später möglich, dann allein für das Leeren |

## Konsequenzen

- Negativ, akzeptiert: Die Bibliothek prüft nicht, ob es dasselbe Objekt ist. Sie zeigt und vergleicht nur, was die
  Klasse führt und der Connector zeigt; ändert sich anderes, bemerkt es niemand. Das Feld, an dem sich eine erlaubende
  von einer sperrenden Regel unterscheidet, muss die Klasse deshalb mit `narrowToWide` führen (`SPEC-675` Nr. 4 g)),
  und `PTC-CT-26` prüft, dass der Connector es zeigt.
- Negativ, akzeptiert: Ein Ersatz mit gleichem Inhalt und ebenfalls ohne Wert ist nicht zu erkennen; der Entzug trifft
  dann dieses Objekt.
- Negativ, akzeptiert: Ändert sich ein geheimes Feld, das schon abwich, oder eines nach dem Lesen der Bibliothek,
  bemerkt es niemand. Entfernt wird dadurch nichts anderes.
- Negativ, akzeptiert: Der Befund zeigt den gelesenen, falschen Wert der Kennung. Den richtigen nennt er nie; dafür
  braucht es die Berechtigung aus Teil A.
- Negativ, akzeptiert: Eine Fachdomäne mit `AttemptValues` hat Teil B nicht. Ihren Sollwert kennt die Bibliothek nur in
  gespeicherter Form. Das lässt sich später ohne Bruch der Schnittstelle lockern.
- Negativ, akzeptiert: Der gelesene Stand steht bis zum Ende des Auftrags in der Datenhaltung, auch wenn das Objekt
  fremd ist. Ohne ihn gäbe es keine Bindung an das Gesehene.
- Negativ, akzeptiert: Teil A zeigt allein die Kennung. Führt ein Connector das Merkmal in einem eigenen Feld, gehört
  dessen Wiederherstellung in seine Dokumentation.
- Aufwand gemeinsamer Teil: ein Feld in `ResourceView` und zwei Vertragsfälle, die auch Teil A tragen. Teil A: eine
  Operation und ein Wert in `AuthorityOperation`. Teil B: zwei Operationen, ein Wert, drei Typen, ein Feld in
  `WriteOperation`, drei Vertragsfälle und einer für Connectoren.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Verlorene Kennung, Falle geschlossen, Anzeige, Abweisungen, Wiederherstellung | `PRV-CT-190`, `PRV-CT-191` in `make contract-test` |
| Bestätigter Entzug, Bindung an den Stand, Abweisungen | `PRV-CT-192` bis `PRV-CT-194` in `make contract-test` |
| Prüfung des bestätigten Stands ohne Lücke | `PTC-CT-26` in den Vertragstests des Connectors |
| Signatur vor dem ersten Stand | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Das Lastenheft führt die Änderung seit Version 0.126.0.
- Vergeben: Der Sicherheitstest zu `THR-514` ist `SEC-536`, der zu `THR-515` `SEC-537`.
- Eigene Ergänzung, wie in ADR-0200 unter „Verhältnis zu ADR-0205“ vorgesehen: Die Regeln zu derselben Person nennen
  auch die Löschfreigabe (`SPEC-675` Nr. 5, `SPEC-679` Nr. 3, `SPEC-348` Nr. 8), ebenso `SPEC-348` Nr. 13 und die Zeile
  `FOUR_EYES_VIOLATION`.
- Eigene Ergänzung: Im Absatz „Stabile Kennung“ von `SPEC-678` Nr. 1 ist `targetIdentity` auch bei gesetztem
  `confirmedState` leer; sonst widerspräche er dem Absatz „Bestätigter Stand“.
- Rückverfolgbarkeit: `PRV-CT-192` bis `PRV-CT-194` und `PTC-CT-26` stehen auch bei der Anforderung zur
  Situationsklassifikation.

Der Entwurf setzt auf dem Text auf, der mit ADR-0194 und ADR-0196 bis ADR-0198 gilt.

### Gemeinsamer Teil

**SPEC-675 Nr. 4,** neuer Buchstabe f):

> **Verlorene Kennung,** außer für `iam` und allein für eine Klasse, deren Kennung nach dem Nachweis ein Wert der Anlage
> ist (SPEC-678 Nr. 1): Zeigt ein Vorab-Abgleich oder ein Bestandslauf unter der `ResourceRef` einer Ressource mit
> Eigentumsnachweis genau ein Objekt ohne belegte oder mit einer anderen Kennung, ist die Ressource mehrdeutig (Nr. 6),
> und die Bibliothek hält das an ihr fest. Es endet, sobald ein späteres Lesen etwas anderes zeigt, und mit der
> Ressource; ein nicht lesbares Ergebnis ändert es nicht. Es entsteht nicht im Fall nach a), in dem ein Objekt nach
> einem eigenen `DELETE` erschienen ist. Ergab seit dem letzten Lesen mit der Kennung ein Lesen die Abwesenheit
> eindeutig oder ist sie nach Nr. 6 bestätigt, gilt das Objekt als ein anderes. Ein Ersatzbefund nach e) entsteht für
> eine solche Klasse nicht. `releaseOwnership` ist für sie `CAPABILITY_MISSING`.

**SPEC-675 Nr. 5,** `ResourceView` erhält nach `absenceStatedBy` das Feld `identityUnproven: Boolean`. **Nr. 5 f)**
dazu:

> `identityUnproven` ist wahr, solange die verlorene Kennung nach Nr. 4 f) festgehalten ist; `inSync` ist dann falsch.

**SPEC-679 Nr. 3:** „Er führt außerdem die verlorene Kennung nach SPEC-675 Nr. 4 f) und ob das Objekt
seit dem letzten Lesen mit der Kennung eindeutig abwesend war.“ **SPEC-681,** Auslöser von
`CAPABILITY_MISSING` ergänzt um „`releaseOwnership` bei einer Kennung aus der Anlage (SPEC-675 Nr. 4 f))“.

**SPEC-682,** `PRV-CT-164` bis `PRV-CT-166` und der Satz zur anderen Kennung in `PRV-CT-173` gelten für eine Klasse,
deren Kennung das Ziel vergibt.

### Teil A

**SPEC-674 Nr. 3,** `AuthorityOperation` erhält `IDENTITY_DISCLOSE`; **Nr. 4** nennt es neben `OWNERSHIP_RELEASE` und
`ABSENCE_CONFIRM`.

**SPEC-675 Nr. 5,** `DomainProvisioningPort`:

```text
expectedIdentity(context, resourceId: UUID, causeCode: Text): Text
```

**SPEC-675 Nr. 4 f),** weiter:

> `expectedIdentity` fragt `IDENTITY_DISCLOSE` und liefert die Kennung des Eigentumsnachweises. `causeCode` hat die Form
> nach SPEC-677 Nr. 6 a). Ohne festgehaltene verlorene Kennung und solange ein Umbenennungsbefund besteht (e)), ist es
> `OBJECT_VERSION_CONFLICT`; ebenso, wenn das Objekt danach als ein anderes gilt. Eine unbekannte `resourceId` und eine
> eines anderen Mandanten sind `ACCESS_DENIED`. Die Anzeige ist auditiert, bevor der Wert die
> Bibliothek verlässt; scheitert das Audit, liefert sie ihn nicht. Der Wert steht in keinem Audit-Ereignis, Fehler, Log,
> Trace und keiner Metrik. Es gibt keine `commandId`, damit keine Aufzeichnung ihn enthält. Der Aufruf ändert nichts und
> greift nicht auf das Ziel zu. Die Anwenderdokumentation beschreibt den Weg: am Ziel prüfen, dass es dasselbe Objekt
> ist, den Wert zeichengleich eintragen, wartende Aufträge mit `RESUME` fortsetzen (SPEC-677 Nr. 5).

**SPEC-679 Nr. 2,** in der Aufzählung: „die Anzeige einer Kennung mit `transition = IDENTITY_DISCLOSED` und dem
`causeCode` als `cause`, ohne die Kennung,“.

### Teil B

**SPEC-674 Nr. 3,** `AuthorityOperation` erhält `REMOVAL_CONFIRM`; **Nr. 4** nennt es neben `OWNERSHIP_RELEASE` und
`ABSENCE_CONFIRM`.

**SPEC-675 Nr. 5,** `DomainProvisioningPort`:

```text
identityFinding(context, resourceId: UUID): IdentityFinding?
confirmRemoval(context, commandId, resourceId: UUID, findingId: UUID, causeCode: Text): OrderSummary
IdentityFinding { findingId: UUID, orderId: UUID, readAt: Instant, read: ContentState, known: ContentState,
                  readIdentity: Text?, secretsDiffer: Set<Text>, operations: Set<Operation>, removes: ContentState,
                  sets: Map<Text, TypedValue>, removesSecrets: Set<Text> }
ContentState { fields: Map<Text, TypedValue>, members: Set<Text>, active: Boolean? }
```

**SPEC-675 Nr. 4,** neuer Buchstabe g):

> **Entzug bestätigen:** Endet ein einschränkender Auftrag allein wegen einer verlorenen Kennung nach f) mehrdeutig in
> `QUARANTINED`, speichert die Bibliothek den dabei gelesenen Stand als **Befund** mit eigener `findingId`: die Felder
> der Klasse, Mitglieder, Aktivsein, der gelesene Wert unter `identityField`, `ownershipMarker` und Versionsmerkmal.
> Eine leere Angabe `ownershipMarker` ist dabei kein weiterer Grund. Weitere Angaben des Ergebnisses, die Eigentum oder
> Teile belegen (SPEC-678 Nr. 1), stehen in `read` wie Felder. Von einem Feld mit `secret` hält er allein fest, ob es
> vom Sollwert abweicht. Liest der Auftrag nach `RESUME` denselben Stand, bleibt der Befund, sonst ersetzt ihn ein
> neuer. Er entfällt mit f), mit dem Ende des Auftrags, einer neuen `desiredVersion`, der Freigabe einer Fassung, einer
> Ablösung, einem Wechsel des Zugangs und mit `RestoreNotice` in `applyRestore`; eine Bestätigung entfällt mit ihm.
> Allein die Bestätigung entfällt mit einem Umbenennungsbefund und mit einer neuen Löschfreigabe.
>
> Es entsteht kein Befund, wenn `ownershipMarker` falsch ist, ein Teil außerhalb der Bindung liegt, die Bindung eine
> `coordinationRef` trägt, die Fachdomäne `AttemptValues` umsetzt oder das Objekt nach f) wegen einer zwischenzeitlichen
> Abwesenheit als ein anderes gilt. Es entsteht auch keiner, wenn ein Feld mit `narrowToWide` im gelesenen Stand einen
> anderen Wert zeigt als im zuletzt bestätigten, außer einem, der dort danach steht; ein leeres zählt als anderer Wert,
> ein geheimes, sobald es abweicht. Das Objekt kann dann sperren statt erlauben, und sein Entfernen könnte einen Zugang
> öffnen. Eine Klasse, deren Objekte im Ziel erlauben oder sperren können, führt das Feld, das darüber entscheidet, mit
> `narrowToWide`; die Beschreibung des Connectors nennt es.
>
> `identityFinding` fragt `REMOVAL_CONFIRM` und liefert den Befund, den zuletzt bestätigten Stand (`known`), was der
> Auftrag entfernt (`removes`, geheime Felder allein mit Namen in `removesSecrets`), auch wenn das Lesen es nicht zeigt,
> und die Werte, die ein verengendes `UPDATE` schreibt (`sets`), ohne Befund nichts. Die Kennung des Eigentumsnachweises
> nennt er nicht. `read`, `known`, `removes` und `sets` nennen nie den Wert eines Felds mit `secret`; eines, das der
> Auftrag entfernt oder verengt, steht allein mit Namen in `removesSecrets`. Beide Operationen greifen nicht auf das
> Ziel zu. `confirmRemoval` fragt dieselbe Berechtigung; `causeCode` hat die Form nach SPEC-677 Nr. 6 a). Nach der
> Autorisierung ist der Aufruf, auditiert und ohne Wirkung,
> - `BINDING_NOT_ACTIVE`, wenn die Bindung nicht `ACTIVE` ist,
> - `CAPABILITY_MISSING`, wenn `PTC-CT-26` für eine der Operationen nicht bestanden ist oder die Bindung nach einem
>   Restore wartet (Nr. 3 b)),
> - `WRITE_LOCKED`, solange `calls` nicht leer ist, die Restore-Sperre nicht freigegeben ist (SPEC-680), ein anderer
>   Auftrag der Ressource in `IN_PROGRESS` oder `RECONCILING` steht oder eine Übernahmeabsicht offen ist,
> - `OBJECT_VERSION_CONFLICT` ohne Befund, bei anderer `findingId` oder solange ein Umbenennungsbefund besteht (e)),
> - `FOUR_EYES_VIOLATION`, wenn der Auftrag löscht und dieselbe Person die Löschfreigabe erteilt hat.
>
> Eine unbekannte `resourceId` und eine eines anderen Mandanten sind `ACCESS_DENIED`. Sonst hält er die Bestätigung mit
> der Person am Befund fest und setzt den Auftrag wie `RESUME` fort. Sie gilt allein für diesen Auftrag, ist kein
> Eigentumsnachweis und ändert an der Situation nichts.

**SPEC-675 Nr. 6,** Rang 1, Mindestaktion: „Sperre und Meldung, kein Schreibzugriff außer nach Nr. 4 g)“.

**SPEC-677 Nr. 2 e),** nach dem Satz zu mehrdeutig mit `WRITE_LOCKED`:

> Ausgenommen ist ein nach SPEC-675 Nr. 4 g) bestätigter Auftrag, wenn sein Lesen den Stand des Befunds zeigt; was er
> selbst seither entfernt hat, darf fehlen, und ein Feld, das er verengt hat, den geschriebenen Wert zeigen. Nach einem
> eigenen `DISABLE` darf die Ressource inaktiv sein, und nach jedem eigenen Aufruf zählt das Versionsmerkmal nicht. Alle
> übrigen Prüfungen gelten. Er sendet jede Operation mit diesem Stand als `confirmedState`. Weicht das Lesen ab oder ist
> die Antwort `OWNERSHIP_MISSING`, sendet er nichts mehr, die Bestätigung endet, und nach dem nächsten Lesen gilt wieder
> der vorige Satz. Nach `VERIFIED` ist eine Schutzmaßnahme, deren Entzug er trug, nicht mehr
> `PROTECTIVE_MEASURE_BLOCKED`; besteht die Ressource weiter, bleibt sie mehrdeutig. Zeigt ein späteres Lesen einen
> entzogenen Inhalt wieder, ist er erneut zu entfernen und neu zu bestätigen.

**SPEC-678 Nr. 1,** `WriteOperation` erhält nach `targetIdentity` das Feld `confirmedState: ConfirmedState?`:

```text
ConfirmedState { content: ContentState, identity: Text?, ownershipMarker: Boolean?, versionTag: Text? }
```

Dazu:

> **Bestätigter Stand:** Ist `confirmedState` gesetzt, ist `targetIdentity` leer. Der Connector führt die Operation
> allein aus, wenn das Objekt bis zur Wirkung des Schreibaufrufs jedes genannte Feld, genau die genannten Mitglieder,
> das genannte Aktivsein, unter `identityField` genau `identity` und dieselbe Angabe `ownershipMarker` zeigt und, wenn
> genannt, das Versionsmerkmal trägt. Ein Feld der Klasse ohne `secret`, das `content` nicht nennt, muss leer sein, eine
> leere `identity` ebenso. Für weitere Angaben, die Eigentum oder Teile belegen, gilt dasselbe wie für ein Feld. Unter
> dem Schlüssel besteht bis dahin kein zweites Objekt. Er prüft das als Bedingung derselben Transaktion oder liest es
> unter einer Sperre, die jedes andere Schreiben am Objekt bis zur Wirkung ausschließt; ein Lesen ohne beides genügt
> nicht. Weicht der Stand ab, ist das Ergebnis `REJECTED` mit `OWNERSHIP_MISSING` ohne schreibenden Zielaufruf oder mit
> einem, den das Ziel ganz ablehnt. Bei mehreren Operationen eines Auftrags nennt die Bibliothek je Operation den Stand
> ohne das schon Entfernte, mit dem schon Verengten und dann ohne Versionsmerkmal. Ohne bestandenen Fall `PTC-CT-26`
> gilt eine Operation mit `confirmedState` als nicht nachgewiesen. Ein Feld mit `secret` nennt `confirmedState` nie;
> zeigt das Lesen darin eine Abweichung, die der Befund nicht kennt, sendet die Bibliothek nichts.

**SPEC-679 Nr. 2,** in der Aufzählung: „die Bestätigung eines Entzugs mit `transition = REMOVAL_CONFIRMED`, dem
`causeCode` als `cause` und der `orderId`, ohne Inhalte,“. **Nr. 1,** im Satz zu den Namen von Mitgliedern, nach „keiner
Lesesicht“: „außer `identityFinding` (SPEC-675 Nr. 4 g))“. **Nr. 3:** „Er führt außerdem den Befund und die Bestätigung
nach SPEC-675 Nr. 4 g).“ **Nr. 4 a):** Angaben stehen auch im Befund nach SPEC-675
Nr. 4 g); sie entfallen mit ihm, spätestens mit dem Auftrag. `subjects` der `commandId` wie bei `releaseOwnership`.

**SPEC-681,** Auslöser ergänzt: `CAPABILITY_MISSING` um „`confirmRemoval` (SPEC-675 Nr. 4 g))“; `WRITE_LOCKED` um
„`confirmRemoval`“; `OWNERSHIP_MISSING` um „abweichender `confirmedState` (SPEC-678 Nr. 1)“.

### Fälle

**SPEC-682 Nr. 1:** `PRV-CT-190` und `PRV-CT-191` gehören zu Teil A und den gemeinsamen Regeln, die übrigen zu Teil B.
Ohne Teil A entfallen in `PRV-CT-190` und `PRV-CT-191` die Aufrufe von `expectedIdentity`.

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-190` | f), i), Negative (Redaction) | Klasse mit einem Wert der Anlage als Kennung und Merkmal, eigenes Objekt, offener Entzug, Schutzmaßnahme. Der Test leert den Wert, in einem zweiten Lauf setzt er einen anderen. Abgleich: mehrdeutig, `identityUnproven` wahr, `identityChanged` falsch, `inSync` falsch, `PROTECTIVE_MEASURE_BLOCKED`, kein Aufruf. `expectedIdentity`: der ursprüngliche Wert, ein Ereignis `IDENTITY_DISCLOSED` mit Code; der Wert steht in keinem Audit, Log, Fehler, Trace und keiner Metrik. Der Test trägt ihn ein: Nach `RESUME` läuft der Entzug, `identityUnproven` falsch, eine Erweiterung läuft. Mit einem Zeichen Unterschied: weiter mehrdeutig |
| `PRV-CT-191` | f), i) | Je einzeln: ohne Berechtigung; Kennung unverändert; Objekt abwesend; Bestandslauf zeigt die bisherige Kennung unter anderem Namen; Objekt als abwesend gelesen und in eigenem Lauf nach SPEC-675 Nr. 6 bestätigt, danach eines ohne Kennung am selben Platz; Kennung vom Ziel vergeben und geändert; anderer Mandant; Fachdomäne `iam`; gestörtes Audit: kein Wert, Code nach SPEC-675 Nr. 4 f). `releaseOwnership` bei geändertem Wert: `CAPABILITY_MISSING`, Beleg unverändert, und der wieder eingetragene Wert trägt weiter |
| `PRV-CT-192` | e), f), i), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) | Wert geleert, `ownershipMarker` danach leer, in einem zweiten Lauf weiter wahr, Entzug eines Mitglieds und eine Erweiterung offen. `identityFinding` nennt gelesenen und bekannten Stand, das zu entfernende Mitglied, auch wenn das Lesen es nach einem Wechsel der `connectorVersion` nicht zeigt, den gelesenen Wert unter `identityField`, nicht den erwarteten, und ein abweichendes geheimes Feld allein mit Namen. `confirmRemoval`: genau ein Aufruf mit `confirmedState` und leerer `targetIdentity`, nach dem Lesen `VERIFIED`, Meldung der Schutzmaßnahme endet; Eigentumsnachweis unverändert, `identityUnproven` wahr, `inSync` falsch, die Erweiterung ohne Aufruf. Audit `REMOVAL_CONFIRMED` ohne Inhalte. **Löschen** mit Freigabe durch P: P ist `FOUR_EYES_VIOLATION`, Q löscht, danach abwesend und `VERIFIED`. **Klasse mit `absenceGrants`:** Das Leeren läuft, kein `DELETE`. Der Test setzt das Mitglied erneut: neuer Entzug, ohne neue Bestätigung kein Aufruf |
| `PRV-CT-193` | e), i), j) | Je einzeln: ohne Berechtigung; andere `findingId`; Merkmal falsch; zwei Treffer; nicht lesbar; `coordinationRef`; Fachdomäne mit `AttemptValues`; Feld mit `narrowToWide` `[DENY, ALLOW]`, zuletzt `ALLOW`, gelesen `DENY`, in eigenen Läufen leer und mit nicht genanntem Wert; Objekt zwischendurch als abwesend gelesen; ohne `PTC-CT-26`; Aufruf mit unbekanntem Ausgang; anderer Auftrag in `IN_PROGRESS`; offene Übernahmeabsicht; Bindung in `BLOCKED`; Restore-Sperre; wartende Bindung; Bestandslauf zeigt die bisherige Kennung unter anderem Namen; anderer Mandant; `iam`. Jeweils der Code nach SPEC-675 Nr. 4 g), kein Aufruf |
| `PRV-CT-194` | e), f), j) | Der Test ändert nach dem Befund ein Mitglied, in einem zweiten Lauf ein Feld, das der Entzug nicht berührt, oder ein bisher leeres, in einem eigenen den Wert unter `identityField`, in weiteren `ownershipMarker` und eine weitere Angabe zum Eigentum, in einem dritten ein geheimes Feld, das bisher nicht abwich, vor dem Lesen der Bibliothek: vor der Bestätigung und zwischen Bestätigung und Lesen je kein Aufruf, neue `findingId`, erst eine neue Bestätigung wirkt. Antwortet der Connector `OWNERSHIP_MISSING`: kein weiterer Aufruf, Bestätigung beendet. Zwei Operationen, Abbruch nach der ersten, je einmal ein Entfernen, ein verengendes `UPDATE` und ein `DISABLE`, das Versionsmerkmal ist danach ein anderes: Der Auftrag setzt ohne neue Bestätigung fort. Umbenennungsbefund und in eigenem Lauf neue Löschfreigabe nach der Bestätigung: Bestätigung wirkungslos, kein Aufruf; die Person der neuen Freigabe ist `FOUR_EYES_VIOLATION`. Neue `desiredVersion`, neue Fassung, anderer Zugang, Restore: Bestätigung wirkungslos, Befund entfallen |

**SPEC-682 Nr. 2:**

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-26` | Außer für `iam`, je Klasse mit einem Wert der Anlage als Kennung und je einschränkender Operation, für die der Nachweis gelten soll: Kennung geleert, `apply` mit `confirmedState`. In eigenen Durchgängen ändert der Test das Objekt nach dem Lesen der Bibliothek, unmittelbar vor dem schreibenden Zielaufruf und ersetzt es dort durch eines mit anderem Inhalt und in einem weiteren durch eines mit gleichem Inhalt und einem anderen Wert unter `identityField`; dazu füllt er ein leeres Feld, setzt ein fremdes Merkmal und legt, wo das Ziel es zulässt, ein zweites Objekt unter demselben Schlüssel an, je über jeden Schreibweg des Ziels. Schließt eine Sperre das aus, belegt der Nachweis, dass jeder dieser Versuche scheitert oder erst danach wirkt. Kann ein Objekt der Klasse erlauben oder sperren, ändert ein Durchgang genau das; `FOUND` zeigt es vorher und nachher in einem Feld. Dazu der Abbruch der Verbindung unter der Sperre | Unverändertes Objekt: `APPLIED`, allein das Genannte entfernt. Geändertes oder ersetztes: `REJECTED` mit `OWNERSHIP_MISSING`, die Änderung des Tests steht unverändert. Nach dem Abbruch gelingt ein weiterer `apply`; wirksam ist nichts, was dieser oder ein anderer Aufruf nicht nennt |

**Bedrohungsregister,** neue Zeilen; `THR-514` zu Teil A, `THR-515` zu Teil B, Kennungen der Sicherheitstests bei der
Übernahme:

| Kennung | Klasse | Bedrohung | Maßnahme |
|---|---|---|---|
| `THR-514` | S/E | Jemand setzt den angezeigten Wert auf ein fremdes Objekt, damit die Bibliothek es verwaltet, bei DF-135; A-123 | Anzeige allein bei verlorener Kennung, nicht nach einer Umbenennung oder zwischenzeitlicher Abwesenheit, eigene Berechtigung, Audit mit Grund; das Merkmal gilt nur an seiner Adresse (SPEC-675 Nr. 4 f), SPEC-678 Nr. 1) |
| `THR-515` | T/D | Jemand bestätigt einen Entzug an einem fremden Objekt, um dessen Zugang zu stören, bei DF-135; A-123 | Eigene Berechtigung, Gegenüberstellung, Bindung an den Stand ohne Lücke, nur Einschränkendes und nie an einem jetzt sperrenden Objekt, zweite Person beim Löschen, Audit (SPEC-675 Nr. 4 g)) |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Audit der Anzeige fehlt, folgt erst nach dem Wert oder nennt ihn (je eine) | `PRV-CT-190`, `PRV-CT-191` |
| Anzeige gelingt ohne verlorene Kennung; mit `READ` allein (je eine) | `PRV-CT-191` |
| Die Anzeige gelingt trotz Umbenennungsbefund; nach zwischenzeitlicher Abwesenheit (je eine) | `PRV-CT-191` |
| `releaseOwnership` gelingt bei geändertem Wert der Anlage | `PRV-CT-191` |
| `identityChanged` ist bei geändertem Wert der Anlage wahr | `PRV-CT-190` |
| Bestätigung macht das Objekt eigen; gibt auch die Erweiterung frei (je eine) | `PRV-CT-192` |
| Dieselbe Person gibt das Löschen frei und bestätigt es | `PRV-CT-192` |
| Öffnendes Löschen läuft mit der Bestätigung des Leerens | `PRV-CT-192` |
| Geheimer Wert steht in der Gegenüberstellung | `PRV-CT-192` |
| Eine leere Angabe `ownershipMarker` verhindert den Befund | `PRV-CT-192` |
| Wirkt bei fremdem Merkmal, ohne Nachweis, nach Restore, bei Umbenennung (je eine) | `PRV-CT-193` |
| Bestätigt wird auch ein Objekt, das jetzt sperrt | `PRV-CT-193` |
| Befund entsteht mit `AttemptValues`; nach zwischenzeitlicher Abwesenheit (je eine) | `PRV-CT-193` |
| `identityFinding` nennt den erwarteten Wert; lässt ein nicht gezeigtes, zu entfernendes Mitglied weg (je eine) | `PRV-CT-192` |
| Verglichen wird allein, was der Entzug berührt | `PRV-CT-194` |
| `identity` wird nicht verglichen; ein nicht genanntes Feld wird nicht verglichen (je eine) | `PRV-CT-194`, `PTC-CT-26` |
| Eine neue Abweichung eines geheimen Felds beim Lesen der Bibliothek hält nicht auf | `PRV-CT-194` |
| `ownershipMarker` wird nicht verglichen | `PRV-CT-194`, `PTC-CT-26` |
| Eine weitere Angabe zum Eigentum wird nicht verglichen | `PRV-CT-194` |
| Nach dem eigenen Aufruf endet die Bestätigung am verengten Feld; am Aktivsein; am Versionsmerkmal (je eine) | `PRV-CT-194` |
| Bestätigung überdauert einen Umbenennungsbefund; eine neue Löschfreigabe (je eine) | `PRV-CT-194` |
| Ein zweites Objekt unter demselben Schlüssel hält den Aufruf nicht auf | `PTC-CT-26` |
| Bestätigung überdauert einen neuen Stand; eine neue `desiredVersion` (je eine) | `PRV-CT-194` |
| Connector liest vor dem Aufruf ohne Bedingung und ohne Sperre | `PTC-CT-26` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

„stabile Kennung“, „Wert der Anlage“, `identityField`, `targetIdentity`, `identityChanged`, „mehrdeutig“, „kein
Schreiben“, „Eigentumsnachweis“, `releaseOwnership`, `ownershipMarker`, `absenceGrants`, `VERSION_TAG`, `partsGuarded`,
`beforeWrite`, `AuthorityOperation`, `ResourceView`, `transition`, `PRV-CT-19`, `PTC-CT-2`, `THR-51` in Lastenheft,
Spezifikation und ADRs. Gelesen:
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), `SPEC-674` Nr. 3 und 4,
`SPEC-675` Nr. 2 bis 7, `SPEC-676` Nr. 3, `SPEC-677`, `SPEC-678`, `SPEC-679`, `SPEC-680`, `SPEC-681`, `SPEC-682`,
ADR-0193 bis ADR-0201.

Nach dem Review zusätzlich: „Schreibzugriff“ und „Eigentumsnachweis“ im ganzen Lastenheft, `narrowToWide`,
`AttemptValues`, `versionTag`, `identityChanged`, `confirmAbsence`, `connectorVersion`, `coordinationRef` in der
Spezifikation.

**Verhältnis zu noch nicht angenommenen Entscheidungen:** ADR-0200 legt fest, wer dieselbe Person ist; das gilt dann
auch für `confirmRemoval`. ADR-0201 lässt einen bestätigten Entzug an einem belegten Ziel warten; ob der Stand noch
gilt, prüft das Lesen unter der Sperre. ADR-0199 fragt vor jedem Aufruf des Connectors; `identityFinding`,
`confirmRemoval` und `expectedIdentity` rufen ihn nicht.

Vorhandenes trägt die Bindung an den Stand nicht: `VERSION_TAG` bietet nicht jedes Ziel, `partsGuarded` gilt allein den
Teilen, und `targetIdentity` fehlt hier gerade.

Ergänzte Listen: `AuthorityOperation`, Vorgänge des Audits, Orte der Angaben (`SPEC-679` Nr. 4 a)), Auslöser der
Fehlercodes, Bedrohungsregister. Neue Fehlercodes gibt es nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet ein Ziel, an dem ein Entzug nach Teil B nötig ist und das weder Bedingung noch Sperre bietet.
- Eine Fachdomäne meldet eine Bestätigung oder Anzeige, die ein fremdes Objekt getroffen hat.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Bitte von Open NET. Der Entwurf setzt den Text aus ADR-0194
  voraus. Befunde des Reviews gemeinsam mit dem Entwurf der Spezifikation und des Lastenhefts eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

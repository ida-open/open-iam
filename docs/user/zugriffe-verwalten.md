# Zugriffe verwalten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Rollen pflegt, Zugriffe genehmigt und prüft, und für den
Entwickler/Integrator, der die Anwendungsfälle in seine Komposition einbindet
([Eine Anwendung zusammensetzen](komposition.md)). Alles gilt **je Mandant**; Datensätze eines anderen Mandanten
verhalten sich wie nicht vorhandene.

## Berechtigungen für die Governance vergeben

**Wann:** vor allem anderen. Jeder Anwendungsfall ist berechtigt: Ohne ausdrückliche Zuteilung durch die Policy des
Mandanten darf ihn niemand (Deny-by-default, [Autorisierung](autorisierung-einrichten.md)).

1. Teilen Sie **Benennung und Berechtigung beides** ein. Wer für eine Rolle oder ein Zielobjekt verantwortlich ist, als
   Genehmigender oder Prüfender benannt ist, jemanden vertritt oder Security Officer ist, darf erst handeln oder lesen,
   wenn die Policy es ihm ausdrücklich erlaubt. Eine Regel, die das Handeln aus der Beziehung ableitet, ist eine solche
   Erlaubnis.
2. Stellen Sie sicher, dass jede handelnde Person eine
   [zugeordnete, aktive Identität](autorisierung-einrichten.md#principals-identitäten-zuordnen) der Art `PERSON` hat;
   sonst wird die Entscheidung abgewiesen.
3. Benennen Sie den **Security Officer** über `SystemRoleProvider` und teilen Sie ihm die Rechte in der Policy zu. Er
   genehmigt Ausnahmen der Funktionstrennung, entscheidet überfällige Rezertifizierungen, hebt eine Sicherheitssperre
   auf und ändert ein fälliges Austrittsdatum.

**Ohne weitere Berechtigung** liest und zieht nur der Antragsteller seine eigene Zugriffsanfrage zurück.

**Zur selben Person** gehören alle ihre Principals und die Dienstidentitäten, die sie verantwortet. Viele Regeln
verlangen **zwei verschiedene Personen** (Vier-Augen-Regel).

## Eine Rolle anlegen oder ändern

**Wann:** für neue oder geänderte Rollen.

**Voraussetzungen:** Eine Rolle anzulegen braucht **mindestens drei Personen** mit zugeordneter Identität: die
vorlegende, die freigebende und eine dritte als verantwortliche. Weder Vorlegende noch Freigebende dürfen die eigene
Person neu als verantwortlich benennen (`SELF_APPOINTMENT_REJECTED`). Mit der ausgelieferten Policy wird außerdem eine
Änderung abgewiesen, die einem von beiden etwas bringt.

**Schritte:**

1. Legen Sie die [Angaben der Rolle](#nachschlagen-angaben-einer-rolle-und-ihre-stufen) fest.
2. Legen Sie je Stufe fest, [wer zustimmt und wie oft](#nachschlagen-angaben-einer-rolle-und-ihre-stufen).
3. Legen Sie die Änderung vor.
4. [Lassen Sie sie freigeben](#eine-rollenänderung-freigeben).

**Wenn es scheitert:** `ROLE_DEFINITION_INVALID` (zu wenige Verantwortliche oder benannte Genehmigende, keine, mehr als
drei oder ungültige Stufen, ungültige Identitätsarten, Höchstdauer unter 1, ungültiger oder doppelter
Berechtigungsname), `ROLE_CHANGE_PENDING` (je Rolle ist höchstens eine Änderung offen), `SELF_APPOINTMENT_REJECTED`.

**Erste Rollen eines Mandanten:** Auch sie brauchen die Freigabe; wie die ersten Identitäten und Berechtigungen
entstehen, steht in [Mandanten in Betrieb nehmen](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen).

**Folgen und Grenzen:** Eine Berechtigung enthält keinen ausführbaren Code und erweitert nicht, was die Abbildung eines
Ziels zulässt. Niemand benennt sich selbst. Ob genug verschiedene Personen für alle Stufen bestehen, prüft die
Definition nicht; eine Anfrage ohne sie verfällt. Rollenhierarchien, verschachtelte Rollen, das Ableiten von Rollen aus
Beständen und das Anlegen von Rollen oder Gruppen in Zielsystemen gibt es nicht.

## Eine Rollenänderung freigeben

**Wann:** Jede Änderung der Rollendefinition (Anlegen, Name, Beschreibung, Berechtigungen, Verantwortliche,
Genehmigungskennzeichen, Stufen samt benannten Genehmigenden, Identitätsarten, Höchstdauer, Felder einer
Typerweiterung, Löschen) wirkt **erst, wenn ein anderer Principal als der Ändernde sie freigibt**. Bis dahin gilt die
bisherige Definition; eine neu angelegte Rolle kann weder beantragt noch zugewiesen werden. Es gibt keinen Weg an der
Freigabe vorbei, auch nicht über die Objektverwaltung.

**Wer:** ein zweiter Principal mit der Freigabeberechtigung, nicht dieselbe Person wie der Ändernde.
**Niemand gibt eine Änderung an der eigenen Rolle frei:** Abgewiesen wird, wenn eine Identität seiner Person die Rolle
trägt (nicht beendete Zuweisung, auch noch nicht begonnene) oder Begünstigter einer offenen Anfrage auf sie ist. Sorgen
Sie je Rolle für einen Freigebenden, der sie nicht trägt; bei einer Rolle, die fast alle tragen, ist das ein eigener
Personenkreis.

1. Geben Sie **genau den vorgelegten Inhalt** frei. Statt dessen kann der Freigebende ablehnen oder der Ändernde
   zurückziehen; dann bleibt die Definition.

**Erfolg:** Die neue Definition gilt; Audit `ROLE_CHANGE`. Das Audit nennt nur Kennungen, Berechtigungsnamen und
Kennzeichen, **nicht** Name, Beschreibung oder Typerweiterungen: Diese stehen in der Versionshistorie und gehen mit dem
Löschen der Rolle verloren. Brauchen Sie sie für Prüfungen, bewahren Sie sie selbst auf.

**Wenn es scheitert:** Passt die Änderung nicht mehr (etwa Zuweisung zu einer zu löschenden Rolle), wird die Freigabe
abgewiesen, und die Änderung bleibt offen.

**Wirkung der Freigabe:**

- **Berechtigungen:** Der Sollzustand aller Identitäten mit wirksamer Zuweisung folgt; entfernte Berechtigungen können
  Provisionierungsaufträge erzeugen, die eine Mitgliedschaft entziehen, sofern keine andere Zuweisung sie verlangt.
- **Genehmigungskennzeichen und Höchstdauer:** Bestehende Zuweisungen bleiben.
- **Offene Anfragen:** Sie werden nach der freigegebenen Definition entschieden, die zum Zeitpunkt der Entscheidung
  gilt. Lässt sich eine genehmigte Anfrage nicht mehr ausführen, endet sie als gescheitert.

## Eine Rolle löschen

1. Räumen Sie Zuweisungen, offene Anfragen und Funktionstrennungsregeln ab, die sie nennen.
2. Legen Sie das Löschen vor und lassen Sie es freigeben.

**Wenn es scheitert:** `ROLE_IN_USE`.

## Zugriff beantragen

**Wer:** wen die Policy dafür berechtigt, für sich (`access.request.self`) oder für andere (`access.request.other`).
Auch ein freigegebener Prozess kann eine Anfrage anlegen.

1. Sehen Sie nach, [was beantragbar ist](#anzeigen-was-beantragbar-ist).
2. Nennen Sie Antragsteller, Begünstigten, Rolle **oder** Zugriffsangebot mit Zielobjekt, Art (Zuweisung oder Entzug)
   und eine **Begründung** (Pflicht); bei Zuweisung wahlweise Beginn und Ende
   ([Befristen](#einen-zugriff-befristen-und-verlängern)).
3. Reichen Sie die Anfrage ein (`AccessRequestPort`).

Schreiben Sie in die Begründung nur, was für die Entscheidung nötig ist: Sie steht bei der Anfrage, nicht im Audit, und
wird mit dem Löschen der begünstigten Identität entfernt.

**Erfolg:** Die Anfrage ist `beantragt`. Je Identität, Rolle bzw. Zugriff und Art ist höchstens eine offen (beantragt
oder genehmigt).

**Wenn es scheitert:** `MANAGER_MISSING` (Stufe der Vorgesetzten ohne wirksame), `TARGET_RESPONSIBLE_MISSING`,
`ACCESS_REQUEST_DUPLICATE`, `ACCESS_REQUEST_INVALID` (Begründung fehlt, Gültigkeit bei Entzug),
`IDENTITY_NOT_ASSIGNABLE`, `IDENTITY_KIND_NOT_ALLOWED`, `SOD_CONFLICT`.

**Frist:** Die Antragsfrist stellen Sie je Installation ein (ganze Tage, mindestens einer, Voreinstellung 14); sie
beginnt mit dem Antrag. Während der Mandant gesperrt ist, ruht der Verfall; ein während eines Ausfalls fälliger wird
nachgeholt.

## Mehrere Zugriffe auf einmal beantragen

**Wann:** wenn eine Person mehrere Rollen oder Zugriffe auf einzelne Objekte braucht, etwa beim Eintritt in ein Team.

**Wer:** wer jeden Posten auch einzeln beantragen dürfte.

1. Stellen Sie die Posten zusammen, etwa aus dem [Katalog](#anzeigen-was-beantragbar-ist): je Posten eine Rolle **oder**
   ein Zugriffsangebot mit Zielobjekt, wahlweise Beginn und Ende. Dazu **eine** Identität und **eine** Begründung.
2. Prüfen Sie vorab (`previewBundle`). Das Ergebnis nennt je Posten, was ihn unzulässig macht, auch Konflikte der
   Posten untereinander, etwa der Funktionstrennung. Es entsteht nichts.
3. Beheben Sie die Fehler und reichen Sie ein (`submitBundle`).

**Erfolg:** Je Posten entsteht eine gewöhnliche Anfrage, alle mit derselben Sammelkennung. Jede wird für sich genehmigt,
ausgeführt oder abgelehnt; **ein Teil kann gelingen und ein anderer nicht**. Genehmigende sehen nur ihre Anfragen.

**Wenn es scheitert:** `ACCESS_BUNDLE_REJECTED`: Mindestens ein Posten ist unzulässig, und **es entsteht keine
Anfrage**; die Antwort nennt je Posten die Fehler. `ACCESS_REQUEST_INVALID`: Begründung fehlt, kein oder zu viele
Posten.

**Alle zurückziehen:** Als Antragsteller ziehen Sie mit `withdrawBundle` alle noch beantragten Anfragen der
Sammelanfrage zurück; genehmigte und abgeschlossene bleiben. Einzeln geht das wie bei jeder Anfrage.

**Grenzen:**

- Eine Sammelanfrage gilt für eine Identität und nur für Zuweisungen, nicht für Entzüge.
- Höchstzahl der Posten je Installation: `ACCESS_BUNDLE_MAX_ITEMS`, Voreinstellung 20.
- Konflikte mit **früher** gestellten offenen Anfragen zeigen sich erst bei Genehmigung oder Ausführung.

## Eine Anfrage genehmigen oder ablehnen

**Wer:** Nur wer **beides** erfüllt: für die **offene Stufe** bestimmt (verantwortlich, benannt, wirksame Vorgesetzte
des Begünstigten oder [Vertretung](#eine-vertretung-festlegen-und-beenden) einer solchen Person) **und** von der Policy
ausdrücklich berechtigt (`access.request.approve`). Wenn Sie jemanden eintragen, teilen Sie auch die Berechtigung zu.
Ein Leserecht brauchen Sie dafür nicht: Solange Sie eine Anfrage entscheiden dürfen, sehen Sie sie samt Begründung und
finden sie in Ihrer Liste.

**Ausschlüsse:** weder die Person des Antragstellers noch die des Begünstigten; nicht wer die Vorgesetzte des
Begünstigten zuletzt gesetzt hat; bei einer Anfrage eines Prozesses nicht, wessen Handlung ihn ausgelöst hat; nicht wer
eine nötige Ausnahme der Funktionstrennung genehmigt hat.

1. Lesen Sie die Anfrage ([wer darf](#anfragen-lesen-und-verfolgen)). Das Framework benachrichtigt niemanden: Sollen
   Genehmigende von offenen Anfragen erfahren, lösen Sie das in Ihrer Anwendung.
2. Genehmigen Sie, oder lehnen Sie mit Begründung ab.

Die Stufen werden **nacheinander** entschieden; offen ist die erste, der Zustimmungen fehlen. Alle Zustimmenden sind,
über alle Stufen, verschiedene Personen: Wer zwei Stufen erfüllt, zählt in einer; Vertretene, Vertretung und Festlegende
zählen zusammen höchstens einmal. Die Antragsfrist gilt für die ganze Anfrage; eine Eskalation gibt es nicht. Diese
Regeln gelten für Zuweisung und Entzug, auch bei Rollen ohne Genehmigungskennzeichen.

**Erfolg:** Nach der letzten Zustimmung folgen Zuweisung bzw. Entzug und Provisionierung ohne weiteren Aufruf; eine
Ablehnung in der offenen Stufe beendet die Anfrage. Audit `ACCESS_REQUEST_CHANGE`.

**Wenn es scheitert:** `ACCESS_DENIED` (nicht für die offene Stufe bestimmt oder Policy erlaubt nicht),
`FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `SOD_CONFLICT`; ein abgewiesener Versuch ändert nichts und steht im
Audit. Steht ein Hindernis schon fest, bleibt die Anfrage beantragt.

## Anfragen lesen und verfolgen

**Zustände:** [Zustände einer Zugriffsanfrage](#nachschlagen-zustände-einer-zugriffsanfrage).

**Wer darf lesen:** der Antragsteller seine eigene ohne weitere Berechtigung; Verantwortliche der Rolle bzw. des
Zielobjekts und die wirksame Vorgesetzte, wenn die Policy ihnen das Entscheiden erlaubt; **wer die Anfrage gerade
entscheiden darf**, auch als benannte Genehmigende oder in Vertretung, solange das gilt; sonst nur mit
`access.request.read`. Nach der eigenen Entscheidung, während einer anderen Stufe und nach dem Ende der Anfrage sehen
benannte Genehmigende und Vertretungen sie also nur mit `access.request.read`. Begründungen sieht nur, wer lesen darf;
Listen enthalten nur lesbare Anfragen.

Ob die Provisionierung im Ziel gelungen ist, zeigt nicht „ausgeführt“, sondern der Provisionierungsauftrag.

**Eine gescheiterte Anfrage beheben:** Lesen Sie den Grund, beheben Sie die Ursache und beantragen Sie neu (ohne
Teilwirkung). Die [Gründe des Scheiterns](#nachschlagen-gründe-des-scheiterns) sind eine feste Menge.

**Austritt und Löschen:** Wird der Begünstigte mit Grund Austritt deaktiviert oder gelöscht, scheitert jede offene
Anfrage zu ihm sofort mit „nicht zuweisbar“ (ohne Unterscheidung und ohne Grund der Deaktivierung). Beurlaubung und
Sicherheitssperre lassen offene Anfragen bestehen.
Wird das **Zielobjekt** eines Zugriffs gelöscht, scheitert jede offene Anfrage dazu, auch eine nur beantragte. Ein
vorübergehender technischer Fehler oder die Sperre des Mandanten lässt eine Anfrage nicht scheitern; die Ausführung wird
nachgeholt.

**Entfallende Zustimmungen:** Eine Zustimmung entfällt endgültig, wenn der Zustimmende in die Sicherheitssperre wechselt
oder danach die Vorgesetzte des Begünstigten setzt bzw. die Verantwortliche seiner Dienstidentität benennt, bei
Vertretung auch mit der Sicherheitssperre der vertretenen oder festlegenden Person. Mit ihr entfallen die
Zustimmungen aller späteren Stufen. Eine genehmigte Anfrage ist dann wieder beantragt; ihre Frist läuft weiter.

## Anzeigen, was beantragbar ist

**Wann:** für ein Bestellformular oder eine Suche Ihrer Anwendung.

1. Rufen Sie `catalog` und für ein Angebot `catalogTargets` des `AccessRequestPort` für eine Identität auf
   (seitenweise).
2. Suchen Sie nach Name und Beschreibung, Zielobjekte nach der Anzeigeangabe, und filtern Sie nach Feldern der
   Typerweiterung.

**Erfolg:** Ein Eintrag steht genau dann darin, wenn ein Antrag bei gleichem Stand angenommen würde oder der Zugriff
schon besteht bzw. beantragt ist; vorhandene und offene sind ausgewiesen. Er braucht keine Leserechte auf
Rollenkatalog, Angebote oder Zielobjekte und nennt nur Kennung, Art, Name, Beschreibung, Typerweiterungsfelder,
Höchstdauer, die Stufen ohne Personen und je Zielobjekt die Anzeigeangabe.

**Wenn es scheitert:** Ändert sich der Stand beim Blättern oder fällt die Policy aus, kann der Abruf scheitern; ein
Teilergebnis gibt es nicht. Für eine andere Person zeigt er „vorhanden“ oder „offen“ nur mit Leseerlaubnis, sonst fehlt
der Eintrag.

**Warnung:** Schreiben Sie in Name, Beschreibung, Typerweiterung und Anzeigeangabe **nichts Vertrauliches**: Wer
beantragen darf, sieht sie. Aus dem Fehlen eines Eintrags folgt, dass ein Antrag abgewiesen würde.

## Eine Vertretung festlegen und beenden

**Wann:** wenn eine genehmigende oder prüfende Person abwesend ist. Vertretung gibt es nur für das Genehmigen von
Anfragen und das Rezertifizieren.

**Wer:** die vertretene Person (Identität der Art `PERSON`) oder ihre wirksame Vorgesetzte, mit `deputy.appoint`.
Niemand legt sich selbst fest.

1. Legen Sie mit `DeputyPort.appoint` die Vertretung, wahlweise den Beginn und das **Ende** (Pflicht) fest; die
   Vertretung ist eine andere Identität der Art `PERSON`.
2. Teilen Sie der Vertretung neben dem Entscheiden das Entscheiden in Vertretung zu
   (`access.request.approve.delegated` bzw. `recertification.decide.delegated`), zusätzlich `access.request.approve`
   bzw. `recertification.decide`. Anfragen, die sie entscheiden darf, sieht die Vertretung damit. **Für Kampagnen und
   Berichte gibt die Vertretung kein Leserecht:** Teilen Sie ihr dafür `recertification.read` zu, sonst entscheidet sie
   in der Rezertifizierung ohne Sicht.
3. Zum Entscheiden nennt die Vertretung die vertretene Identität und handelt **im eigenen Namen**.
4. Zum Beenden: `end`, durch die beiden Beteiligten selbst oder die Vorgesetzte (`deputy.end`).

**Erfolg:** Audit `DEPUTYSHIP_CHANGE`; Entscheidungen nennen im Audit beide.

**Wenn es scheitert:** `DEPUTYSHIP_INVALID` (u. a. Dauer über `DEPUTYSHIP_MAX_DURATION`, ganze Tage, mindestens 1,
Voreinstellung 90), `DEPUTYSHIP_CONFLICT` (Überschneidung), `DEPUTYSHIP_STATE_INVALID` (nicht mehr aktiv),
`SELF_APPOINTMENT_REJECTED`.

**Grenzen:** Die Vertretung darf nur, was die vertretene Person dort selbst dürfte. Ausschlüsse gegen Vertretung oder
Vertretene gelten; wer festgelegt hat, ist weder Antragsteller noch Begünstigter noch dieselbe Person. Sie ist nicht
weitergebbar; die Eskalation an den Security Officer und andere entscheidende Handlungen vertritt niemand. Während einer
Beurlaubung der vertretenen Person wirkt sie, unter deren Sicherheitssperre nicht. Sie endet mit Frist, Beenden,
Austritt oder Löschen eines Beteiligten und, wenn die Vorgesetzte sie festlegte, mit deren Wechsel.
**Restrisiko:** Eine Vorgesetzte kann eine Vertretung festlegen, die mit ihr zusammenwirkt; anschließende Vertretungen
lassen sich im Voraus festlegen.

## Eine direkte Zuweisung oder einen Entzug vornehmen

- **Niemand weist sich selbst eine Rolle direkt zu**, auch keiner verantworteten Dienstidentität und auch nicht ohne
  Genehmigungskennzeichen (`FOUR_EYES_VIOLATION`). Beantragen Sie die Rolle.
- Braucht eine Rolle eine Genehmigung, weist das Framework jede **direkte Zuweisung** ab, auch aus dem Regelkatalog
  (`ROLE_APPROVAL_REQUIRED`), auch wenn Ihre Anwendung die Anfragen nicht einbindet. Soll eine Regel zuweisen, heben Sie
  das Kennzeichen auf (Rollenänderung mit Freigabe).
- Ohne Anfrage möglich bleiben der direkte Entzug (soweit erlaubt), Entzüge durch Lebenszyklus, Fristende und
  Rezertifizierung und das Beenden durch einen Prozess für Zuweisungen, die ein Prozess desselben Regelpakets angelegt
  hat. Einer gelöschten oder ausgetretenen Identität wird keine Rolle zugewiesen; Entzüge bleiben möglich.

## Ein Zugriffsangebot anlegen

**Wann:** wenn nicht eine Rolle, sondern eine Beziehung zu einem Objekt beantragbar sein soll, etwa die Mitgliedschaft
in einem Projekt. Der Zugriff **ist** diese Beziehung: Rechte, Konten und Zuordnungen folgen aus ihr wie aus jeder.

**Voraussetzungen:** Die Beziehungsart ist im Code deklariert, mit Identitäten an genau einem Ende, und das Framework
führt sie nicht selbst. Prüfen Sie vorher
[Ihr Berechtigungsmodell](autorisierung-einrichten.md#ein-modell-für-zustimmende-zu-zugriffen-entwerfen).

1. Legen Sie die [Angaben des Angebots](#nachschlagen-angaben-eines-zugriffsangebots) fest.
2. Schlagen Sie vor (`AccessOfferPort.propose`, `access.offer.change.propose`).
3. Eine zweite Person gibt frei (`decide`, `access.offer.change.approve`). Ändern und Löschen gehen genauso.

**Erfolg:** Das Angebot ist wirksam und im Katalog; Audit `ACCESS_OFFER_CHANGE`.

**Wenn es scheitert:** `ACCESS_OFFER_INVALID`, `ACCESS_OFFER_CHANGE_PENDING`, `ACCESS_OFFER_IN_USE` (Löschen mit offener
Anfrage), `FOUR_EYES_VIOLATION`: Niemand gibt eine Änderung frei, solange eine eigene Identität einen Zugriff aus dem
Angebot hat oder beantragt.

**Folgen:** Bestehende Beziehungen bleiben von Änderungen unberührt. Funktionstrennung gilt für Angebote nicht.
Zugriff auf alle Objekte eines Teilbaums mit einem Antrag, Beziehungen ohne Identität und Gegenstände außerhalb des
Objektmodells gibt es nicht.

**Den Zugriff beantragen und genehmigen** Sie wie oben, mit Angebot und Zielobjekt. Ohne wirksame Verantwortliche wird
der Antrag abgewiesen (`TARGET_RESPONSIBLE_MISSING`). Niemand legt die eigene Person als verantwortlich fest, und wer
eine Verantwortliche zuletzt gesetzt hat, entscheidet über keine Anfrage zu diesem Zielobjekt. Braucht das Angebot eine
Genehmigung, wird das direkte Anlegen der Beziehung auf **jedem** Weg abgewiesen (Objektverwaltung, Regelkatalog,
Prozess; `ACCESS_APPROVAL_REQUIRED`); Entfernen bleibt nach der Policy zulässig, Beziehungen von vor dem Angebot
bleiben. Beginn, Ende und Verlängerung wie bei Zuweisungen; bis zum Lauf der Zeitsteuerung wirkt die Beziehung noch.
Beim Austritt oder Löschen entfernt das Framework die über Anfragen entstandenen Beziehungen, offene Anfragen scheitern,
auch beim Löschen des Zielobjekts. **Restrisiko:** Für Verantwortliche, die vor dem Angebot festgelegt wurden, kennt das
System die festlegende Person nicht.

## Eine Funktionstrennungsregel festlegen

**Wann:** wenn eine Identität bestimmte Rollen nicht zugleich tragen soll.

1. Nennen Sie mindestens zwei Rollen des Mandanten und eine Begründung. Die Regel gehört zum Regelkatalog und wird
   [wie ein Regelpaket](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren) freigegeben.
2. Bereinigen Sie die gemeldeten bestehenden Konflikte durch Entzug oder Ausnahme.

**Erfolg:** Neue Verstöße werden abgewiesen. Eine neue oder geänderte Regel **meldet** bestehende Konflikte (abrufbar
und im Audit), **entzieht aber nichts**. Ein Konflikt besteht, wenn sich die Gültigkeit zweier Rollen bei einer
Identität überschneidet. Sie gilt für Rollen, nicht für Zugriffsangebote.

**Wann geprüft wird:** beim Antrag (keine Anfrage), bei der Genehmigung (abgewiesen, bleibt beantragt), bei der
Ausführung (Anfrage scheitert), bei der direkten Zuweisung (keine Zuweisung), in der Rezertifizierung (Bestätigung
abgewiesen). Gleichzeitige Zuweisungen umgehen die Prüfung nicht. Die Abweisung (`SOD_CONFLICT`) nennt die Regel.

**Grenzen:** Regeln auf einzelnen Berechtigungen, Konflikte aus nicht verwalteten Zuordnungen im Ziel und eine
Risikobewertung gibt es nicht.

## Eine Ausnahme von der Funktionstrennung genehmigen

**Wann:** Der Antrag auf die zweite Rolle wurde wegen des Konflikts abgewiesen. Eine Ausnahme gilt für **genau eine
Identität und eine Regel**, trägt Begründung und Ende, höchstens 90 Tage nach der Genehmigung (ein späteres Ende wird
abgewiesen, nicht gekürzt).

1. Der Security Officer genehmigt die Ausnahme (Policy muss erlauben). Er darf nicht der Begünstigte sein.
2. Stellen Sie die Anfrage erneut.
3. Ein verantwortlicher Principal der Rolle mit Erlaubnis genehmigt die Anfrage. Er ist **weder derselbe Principal noch
   dieselbe Identität** wie bei der Ausnahme, in beiden Reihenfolgen.

**Wenn es scheitert:** `SOD_EXCEPTION_INVALID`, `FOUR_EYES_VIOLATION`.

**Folge:** Eine Ausnahme läuft automatisch ab. Der Ablauf **meldet** den offenen Konflikt, entzieht aber keine
Zuweisung; neue Zuweisungen werden dann wieder abgewiesen. Prüfen Sie die Meldungen und entziehen Sie, was nicht
bleiben soll.

## Einen Zugriff befristen und verlängern

1. Geben Sie im Antrag Beginn und Ende an; das Ende liegt nach dem Beginn und in der Zukunft. Ohne Beginn wirkt der
   Zugriff ab Ausführung.
2. Hat die Rolle eine **Höchstdauer**, braucht jede Zuweisung ein Ende darin. Ein längerer Wunsch wird abgewiesen,
   nicht gekürzt (`ASSIGNMENT_DURATION_EXCEEDED`).
3. Zum **Verlängern** stellen Sie früh genug eine neue Anfrage, auch bei Rollen ohne Genehmigungskennzeichen; ein Ende
   lässt sich nicht direkt hinausschieben. Wird sie vor dem bisherigen Ende ausgeführt, gilt das neue Ende ohne
   Unterbrechung; bei Höchstdauer darf es höchstens so weit nach der Ausführung liegen.

**Wirkung:** Vor dem Beginn wirkt nichts und wird nicht provisioniert; mit dem Beginn automatisch. Mit dem Ende
entzieht das Framework, provisioniert den Entzug und nennt im Audit „System“; verlangt eine andere Zuweisung dieselbe
Mitgliedschaft, bleibt sie. Ist das Ende bei der Genehmigung vergangen, wird sie abgewiesen, zwischen Genehmigung und
Ausführung scheitert die Anfrage. Während eines Ausfalls fällige Übergänge werden genau einmal nachgeholt; im
gesperrten Mandanten ruhen sie. Das Framework erinnert nicht und verlängert nicht automatisch.

**Wenn es scheitert:** `ASSIGNMENT_VALIDITY_INVALID`, `ASSIGNMENT_ALREADY_EXISTS`.

## Eine Rezertifizierungskampagne anlegen

**Wann:** wenn bestehende Zuweisungen und Zugriffe bis zu einer Frist bestätigt oder entzogen werden sollen.

**Voraussetzungen:** Ihre Policy erlaubt jedem Prüfenden **schon beim Anlegen** `recertification.decide`. Es zählen die
Festlegungen für diese Person, nicht Angaben des Anlegenden und keine Erlaubnis, die erst von einem Aufruf des Prüfenden
abhängt. Leitet das Modell das Entscheiden aus der Benennung ab, zählt die vorgesehene Benennung mit.

1. Legen Sie fest:
   - **Umfang**: Rollen, Zugriffsangebote **oder** Identitäten, genau eines. Gegenstand sind Zuweisungen und Zugriffe,
     die beim Start der Kampagne bestehen oder vorgemerkt sind; spätere gehören nicht dazu.
   - **Prüfende**: benannte Principals mit zugeordneter Identität `PERSON`, nicht der Anlegende
     (`SELF_APPOINTMENT_REJECTED`).
   - **Frist**: ein Zeitpunkt in der Zukunft.
   - Ob am Fristende nicht Entschiedene **automatisch entzogen** werden (Voreinstellung: nein).
2. Legen Sie an und starten Sie (`recertification.manage`).

**Erfolg:** Die Kampagne läuft. Audit `RECERTIFICATION_CHANGE`.

**Wenn es scheitert:** `CAMPAIGN_INVALID` (Umfang, keine Prüfenden, Prüfender ohne Erlaubnis, Frist nicht in der
Zukunft), `CAMPAIGN_STATE_INVALID`.

**Grenzen:** Keine wiederkehrenden Kampagnen, keine Erinnerungen, keine Rezertifizierung von Rollendefinitionen oder
nicht verwalteten Konten. Wiederholen Sie eine Prüfung mit einer neuen Kampagne.

## In einer Kampagne entscheiden

**Wer:** ein benannter Prüfender mit Erlaubnis oder seine Vertretung (bis zur Frist). Die Vertretung liest Kampagne und
Bericht nur mit eigener Berechtigung (`recertification.read`).

1. Bestätigen oder entziehen Sie jede Zuweisung bzw. jeden Zugriff.

**Erfolg:** Der Entzug wirkt sofort, ohne Anfrage, und wird provisioniert (bei einem Zugriff wird die Beziehung
entfernt). Eine Bestätigung ändert Beginn und Ende nicht. Die erste Entscheidung gilt.

**Wenn es scheitert:** `ACCESS_DENIED` (ohne Erlaubnis; Sie sehen dann auch Kampagne und Bericht nicht),
`FOUR_EYES_VIOLATION` (niemand bewertet die eigene Zuweisung oder die einer verantworteten Dienstidentität),
`SOD_CONFLICT` (Bestätigung bei Konflikt: entziehen oder Ausnahme einholen), `RECERTIFICATION_ITEM_DECIDED`,
`CAMPAIGN_STATE_INVALID`.

**Am Fristende:** Nicht Entschiedene werden **überfällig** ausgewiesen und an den Security Officer **eskaliert**
(Ereignis und Bericht, keine Nachricht an Personen). Er entscheidet, soweit erlaubt, außer über eigene. Ohne Erlaubnis
bleiben sie überfällig. Bei automatischem Entzug wird stattdessen entzogen („System“).

**Ergebnis lesen:** Der Bericht nennt je Zuweisung bestätigt, entzogen, überfällig oder **entfallen** (endete
anderweitig), mit Principal oder „System“ und Zeitpunkt. Es lesen Prüfende und Security Officer mit ihrer
Entscheidungsberechtigung, andere mit `recertification.read`.

## Berechtigungsberichte abrufen

**Wann:** für „wer hat welche Rolle und welchen Zugriff, seit wann, bis wann, warum“.

**Voraussetzungen:** Abruf und Export brauchen eine Berechtigung (`access.report.read`) und enthalten nur Daten des
Mandanten des Aufrufs.

1. Rufen Sie **nach Identität**, **nach Rolle** oder **nach Zugriffsangebot** ab.
2. Exportieren Sie maschinenlesbar.

**Inhalt je Zuweisung:** Identität und Art (bei Dienstidentität die Verantwortliche), Rolle, Beginn und Ende (noch
nicht begonnene ausgewiesen), Herkunft (Anfrage mit Genehmigung oder direkte Zuweisung mit Principal bzw. Version des
Regelkatalogs), Ausnahme der Funktionstrennung, letzte Rezertifizierung. Zugriffe aus Angeboten nennt er mit Angebot,
Zielobjekt, Beginn, Ende und Herkunft. Ohne Zuweisung ist er leer, kein Fehler.

**Grenzen:** Rechte aus Beziehungen oder Bedingungen des Modells stehen nicht darin und unterliegen weder
Funktionstrennung noch Rezertifizierung; fragen Sie sie mit den
[Berechtigungsabfragen](autorisierung-einrichten.md#berechtigungen-prüfen-und-erklären) ab. Pseudonymisierte Attribute
erscheinen als Pseudonym, auch für Prüfende; Klartext liefert nur die Rückführung. Der Bericht zeigt den Stand beim
Abruf; für einen Stichtag bewahren Sie den Export selbst auf (er enthält Personendaten: schützen Sie ihn). Berichte zu
zurückliegenden Stichtagen, Kennzahlen, Abgleich mit dem Zielbestand und zeitgesteuerten Versand gibt es nicht.

## Organisation und Vorgesetzte pflegen

**Wer:** mit `organisation.manage` über den `OrganisationPort`.

1. Pflegen Sie Einheiten als Bäume, Zugehörigkeit und Vorgesetzte.
2. Führt eine Rolle oder ein Angebot eine Stufe der Vorgesetzten, prüfen Sie vorab, wer keine wirksame hat
   (`identitiesWithoutManager`).

**Grenzen:** Zyklen werden abgewiesen; niemand setzt die Vorgesetzte der eigenen Person; Einheiten mit Identitäten oder
Untereinheiten lassen sich nicht löschen. Fällt die Vorgesetzte bei offener Anfrage weg, bleibt diese offen und kann
verfallen.

## Eintritt, Austritt und Wiedereintritt datieren

1. Eine neue Identität mit künftigem Eintrittsdatum wartet (`PLANNED`): ohne Konten; Zuweisungen und Anfragen sind
   möglich und wirken ab dem Eintritt.
2. Setzen Sie das Austrittsdatum als letzten Tag. Unter Sicherheitssperre wird der Austritt nur als fällig ausgewiesen.
3. Ausgetretene können ein Wiedereintrittsdatum erhalten; entzogene Zuweisungen kehren nicht zurück.
4. Soll ein Übergang nicht stattfinden, entfernen Sie das Datum: Beim Eintreten wird keine Erlaubnis mehr geprüft.

Alle Daten gelten in der Zeitzone der Installation. Niemand setzt Daten der eigenen Person.

## Eine Dienstidentität führen

1. Legen Sie die Dienstidentität (`SERVICE`) mit einer aktiven verantwortlichen Person an.
2. Weisen Sie nur Rollen zu, die `SERVICE` zulassen.
3. Beobachten Sie Wegfälle der Verantwortlichen (Austritt, Sperre) und benennen Sie neu: Ohne wirksame Verantwortliche
   erhält sie keine neuen Zuweisungen, wird aber nicht selbsttätig deaktiviert.

Eine Dienstidentität trifft keine entscheidende Handlung und gilt als dieselbe Person wie ihre Verantwortliche.

**Restrisiko beim Wechsel:** Wer die Verantwortung abgibt, kann die Zugangsdaten der Dienstidentität behalten (sie sind
nicht Gegenstand des Frameworks) und mit ihr handeln, gilt für spätere Handlungen aber nicht mehr als dieselbe Person
wie sie. Wechseln Sie die Zugangsdaten beim Wechsel der Verantwortlichen in Ihrem Betrieb.

## Ruhende Beziehungen nach einem Austritt bestätigen

**Wann:** Mit dem Austritt enden Zuweisungen, und Beziehungen wie Vorgesetztenverhältnis, Einheit oder Verantwortung
für eine Rolle **ruhen**: Aus ihnen folgt nichts Gewährendes, Verbote wirken weiter, auch nach Rückkehr und erneutem
Anlegen.

1. Eine unbeteiligte Person bestätigt sie (`identity.dormancy.confirm`).
2. Eine Verantwortung für eine Dienstidentität bestätigen Sie durch erneutes Benennen.

## Fehler beheben

Jede Abweisung trägt eine Fehlerkennung und ändert nichts. Suchen Sie sie in
[Fehlerbilder](#nachschlagen-fehlerbilder) und folgen Sie der Abhilfe.

## Nachschlagen: Angaben einer Rolle und ihre Stufen

| Angabe | Bedeutung | Voreinstellung |
|---|---|---|
| Name, Beschreibung | Wozu die Rolle dient | keine |
| Berechtigungen | Benannte Rechte; ihre Wirkung legen Policy, Regelkatalog und Abbildung fest | keine |
| Verantwortliche Principals | Wer Anfragen lesen und entscheiden kann, wenn die Policy es erlaubt | keine; mindestens einer und mindestens so viele, wie eine Stufe von ihnen verlangt |
| Genehmigungskennzeichen | Ob eine Zuweisung eine genehmigte Anfrage braucht | gesetzt |
| Genehmigungsstufen | Eine bis drei Stufen in fester Reihenfolge (unten) | eine Stufe der Verantwortlichen mit einer Zustimmung |
| Zulässige Identitätsarten | `PERSON`, `SERVICE` oder beide | `PERSON` |
| Höchstdauer | Längste Dauer einer Zuweisung in ganzen Tagen, mindestens ein Tag | keine |

| Art der Stufe | Zustimmende | Zustimmungen |
|---|---|---|
| Vorgesetzte | die wirksame Vorgesetzte des Begünstigten; höchstens eine solche Stufe | eine |
| Verantwortliche | die verantwortlichen Principals | eine oder zwei |
| benannte Genehmigende | je Stufe eine eigene Liste, mindestens so viele wie Zustimmungen | eine oder zwei |

## Nachschlagen: Zustände einer Zugriffsanfrage

| Zustand | Bedeutung | Weiter möglich |
|---|---|---|
| beantragt | Wartet auf die Entscheidung | genehmigt, abgelehnt, zurückgezogen, verfallen, gescheitert (nur bei Austritt, Löschen des Begünstigten oder Löschen des Zielobjekts) |
| genehmigt | Alle Zustimmungen liegen vor | ausgeführt, gescheitert, zurück zu beantragt |
| ausgeführt | Zuweisung bzw. Entzug gespeichert, Provisionierungsaufträge erzeugt | Endzustand |
| abgelehnt | Ein Genehmigender hat mit Begründung abgelehnt | Endzustand |
| zurückgezogen | Nur der Antragsteller kann das | Endzustand |
| verfallen | Antragsfrist ohne Entscheidung abgelaufen | Endzustand |
| gescheitert | Nicht ausführbar, Begünstigter ausgetreten bzw. gelöscht oder Zielobjekt gelöscht; trägt einen codierten Grund | Endzustand |

## Nachschlagen: Gründe des Scheiterns

**Anfragen zu Rollen** (feste Menge ohne Freitext):

- der Begünstigte ist nicht zuweisbar,
- eine von der Verarbeitung angelegte Anfrage für eine auslösende Person, während die Rolle keine Genehmigung mehr
  braucht,
- Funktionstrennungskonflikt ohne gültige Ausnahme,
- die Rolle wurde geändert (die Zustimmungen erfüllen ihre Stufen nicht mehr, sie lässt die Identitätsart nicht zu,
  oder die Gültigkeit verletzt ihre Höchstdauer),
- das beantragte Ende ist vergangen,
- der Zuweisungsstand hat sich geändert (die zu entziehende Zuweisung besteht nicht mehr, oder die Rolle ist bereits
  ohne Ende zugewiesen).

**Anfragen zu Zugriffen aus Angeboten:**

| `failureReason` | Auslöser |
|---|---|
| `IDENTITY_NOT_ASSIGNABLE` | Austritt oder Löschen des Begünstigten; beim Zuweisen nicht zuweisbare Identität |
| `TARGET_UNAVAILABLE` | Das Zielobjekt ist gelöscht |
| `OFFER_CHANGED` | Angebot besteht nicht mehr, Zustimmungen erfüllen seine Stufen nicht mehr, Identitätsart nicht mehr zulässig, Höchstdauer verletzt, oder die Beziehungsart begründet inzwischen eine Zielverantwortung und der Antrag gilt der eigenen Person |
| `VALIDITY_EXPIRED` | Das beantragte Ende ist vergangen |
| `ASSIGNMENT_STATE_CHANGED` | Zu entfernender Zugriff besteht nicht mehr, besteht schon ohne Ende, ist nicht verlängerbar, oder die Kardinalität ist verletzt |
| `OWN_ADVANTAGE_REJECTED` | Die Prüfung auf eigene Vorteile weist bei der Ausführung ab |

## Nachschlagen: Angaben eines Zugriffsangebots

| Angabe | Bedeutung | Voreinstellung |
|---|---|---|
| Name, Beschreibung | Wozu der Zugriff dient | Pflicht |
| Beziehungsart | je Mandant und Art höchstens ein Angebot | Pflicht |
| Genehmigungskennzeichen | ob der Zugriff eine genehmigte Anfrage braucht | gesetzt |
| Genehmigungsstufen | wie bei Rollen; „Verantwortliche“ meint die des Zielobjekts | eine Stufe der Verantwortlichen |
| Beziehung der Verantwortlichen | welche Beziehungsart Identitäten zu Verantwortlichen eines Zielobjekts macht, etwa „Eigentümer“; mit dieser Stufe Pflicht | keine |
| Identitätsarten, Höchstdauer | wie bei Rollen | `PERSON`, keine |
| Anzeigeangabe | Textattribut der Zielobjekte für den Katalog | keine |

## Nachschlagen: Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| Rollenänderung wirkt nicht | Freigabe fehlt | [Freigabe](#eine-rollenänderung-freigeben) einholen |
| Zweite Änderung derselben Rolle abgewiesen | Eine ist offen | Freigeben, ablehnen oder zurückziehen |
| Freigabe abgewiesen | Dieselbe Person, Freigebender trägt oder beantragt die Rolle, Änderung bringt einem etwas, Berechtigung fehlt, Änderung passt nicht mehr | Andere Person; Hindernis beseitigen |
| Direkte Zuweisung abgewiesen | Genehmigung nötig oder eigene Person | Zugriff beantragen |
| `ACCESS_BUNDLE_REJECTED` | Ein Posten der Sammelanfrage ist unzulässig | Fehler je Posten beheben, [erneut einreichen](#mehrere-zugriffe-auf-einmal-beantragen) |
| `MANAGER_MISSING` | Keine wirksame Vorgesetzte | Vorgesetzte setzen bzw. bestätigen |
| `TARGET_RESPONSIBLE_MISSING` | Zielobjekt ohne wirksame Verantwortliche | Verantwortliche setzen oder bestätigen |
| `ACCESS_APPROVAL_REQUIRED` | Angebot mit Genehmigung nennt die Beziehungsart | Zugriff beantragen |
| Zustimmung zu Zugriff `OWN_ADVANTAGE_REJECTED` | Rechtsgewinn über die Ausnahme hinaus | [Modell prüfen](autorisierung-einrichten.md#ein-modell-für-zustimmende-zu-zugriffen-entwerfen) oder andere Person |
| Zweite Zustimmung `FOUR_EYES_VIOLATION` | Zählt nur einmal, auch über Vertretungen | Andere Person |
| Verantwortlicher kann Anfrage nicht lesen | Policy erlaubt das Entscheiden nicht | Policy ergänzen |
| Kampagne beim Anlegen abgewiesen | Unter anderem: ein Prüfender ohne Erlaubnis | Policy ergänzen, erneut anlegen |
| Prüfender oder Security Officer kann nicht entscheiden oder Bericht nicht lesen | Berechtigung fehlt trotz Benennung oder Rolle | Policy ergänzen |
| Genehmigung abgewiesen | Eigene Person, nicht für die offene Stufe bestimmt, Policy erlaubt nicht oder keine Identität | Andere Person; Policy; [zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen) |
| Antrag oder Genehmigung nennt eine Regel | Funktionstrennungskonflikt | Rolle entziehen oder [Ausnahme](#eine-ausnahme-von-der-funktionstrennung-genehmigen) |
| Zuweisung ohne oder mit zu spätem Ende abgewiesen | Höchstdauer | Ende innerhalb angeben |
| Anfrage gescheitert | Hindernis nach der Genehmigung, Austritt oder Löschen | Grund lesen, beheben, neu beantragen |
| Rolle lässt sich nicht löschen | Zuweisungen, offene Anfragen oder Funktionstrennungsregel | Zuerst abräumen |

## Hintergrund

Das Framework meldet niemanden an: Anmeldung, Mehr-Faktor-Anmeldung, Single Sign-on und Föderation liefert ein externer
Identity Provider; seine Access Tokens nimmt das Framework über OIDC entgegen. Eine Benutzeroberfläche bringt es nicht
mit; Sie rufen die Anwendungsfälle über Ihre Driving Adapter auf. Jede Änderung erzeugt ein Audit-Ereignis.

**Security Officer:** Er ist eine feste Systemrolle außerhalb des Rollenkatalogs, wird dort nicht gepflegt und nicht
beantragt, und keine Katalogrolle verleiht sie. Er verantwortet im Mandanten außerdem die
[Liste der Freigabeschlüssel](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben) und die Policy der
Keycloak-Anbindung; Weg und Zugriffsprüfung zu deren Änderung bauen Sie selbst. Nicht gemeint ist der „Security Owner“,
eine Rolle im Projekt des Frameworks.

**Gibt es nicht:** mehr als drei Stufen oder zwei Zustimmungen je Stufe, mehrere Rollen in einer Anfrage, Eskalation bei
ausbleibender Entscheidung, Benachrichtigungen, Anbindung externer Ticket- oder Workflow-Systeme als Genehmigungsort.

Active Directory als Ziel steht bei [Ziele und Quellen](ziele-und-quellen.md#active-directory-anbinden). Weiterlesen:
[Mandanten](mandanten-verwalten.md), [TLS-Verbindungen](betrieb-transportabsicherung.md),
[Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md).

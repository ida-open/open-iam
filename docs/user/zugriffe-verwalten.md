# Zugriffe verwalten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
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
   genehmigt Ausnahmen der Funktionstrennung, entscheidet überfällige Rezertifizierungen, hebt eine
   [Sicherheitssperre](identitaeten-verwalten.md#eine-sicherheitssperre-aufheben) auf und ändert ein fälliges
   Austrittsdatum.

Welche Aktion welche Berechtigung braucht, steht in
[Berechtigungen und Ports der Governance](#nachschlagen-berechtigungen-und-ports-der-governance).

**Erfolg:** Eine Abfrage mit [`check`](autorisierung-einrichten.md#berechtigungen-prüfen-und-erklären) nennt für die
benannten Personen `ALLOW` bzw. `POSSIBLE`, und eine Probeentscheidung gelingt.

**Wenn es scheitert:** `ACCESS_DENIED` trotz Benennung: Die Regel der Policy fehlt oder greift nicht.
`IDENTITY_CONTEXT_MISSING`: Die Identität ist nicht zugeordnet.

**Ohne weitere Berechtigung** ist allein zulässig: Der Antragsteller liest seine eigene Zugriffsanfrage und zieht sie
zurück, und vertretene und vertretende Person lesen und beenden ihre Vertretung.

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

**Erfolg:** Die Änderung ist offen und wartet auf die Freigabe.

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

**Wer:** ein zweiter Principal mit der Freigabeberechtigung, nicht dieselbe Person wie der Ändernde. Nicht
freigegeben wird, solange die vorlegende Person unter Sicherheitssperre steht oder ausgetreten ist (auch mit fälligem
Austritt): `ACCESS_DENIED`; die Änderung bleibt offen, Ablehnen und Zurückziehen gehen.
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
abgewiesen, und die Änderung bleibt offen. `ROLE_APPROVAL_REQUIRED`: Die geänderte Rolle gäbe [Rechte an Gruppen,
Rollen oder Dienstkonten](ziele-und-quellen.md#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben) oder an
den [Service-Account eines Programms](ziele-und-quellen.md#einem-programm-rechte-in-keycloak-geben) und hat Zuweisungen
ohne genehmigte Anfrage; entziehen Sie diese zuerst. Weitere Gründe: `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`,
`ACCESS_DENIED`, `SELF_APPOINTMENT_REJECTED`, `OWN_ADVANTAGE_REJECTED`, `ROLE_CHANGE_STATE_INVALID` (nicht mehr offen).

**Wirkung der Freigabe:**

- **Berechtigungen:** Der Sollzustand aller Identitäten mit wirksamer Zuweisung folgt; entfernte Berechtigungen können
  Provisionierungsaufträge erzeugen, die eine Mitgliedschaft entziehen, sofern keine andere Zuweisung sie verlangt.
- **Genehmigungskennzeichen und Höchstdauer:** Bestehende Zuweisungen bleiben.
- **Offene Anfragen:** Sie werden nach der freigegebenen Definition entschieden, die zum Zeitpunkt der Entscheidung
  gilt. Lässt sich eine genehmigte Anfrage nicht mehr ausführen, endet sie als gescheitert.

## Eine Rolle löschen

1. Räumen Sie Zuweisungen, offene Anfragen und Funktionstrennungsregeln ab, die sie nennen.
2. Legen Sie das Löschen vor und lassen Sie es freigeben.

**Erfolg:** Nach der Freigabe ist die Rolle nicht mehr vorhanden.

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

**Frist:** Die Antragsfrist stellen Sie je Installation mit `ACCESS_REQUEST_PERIOD` ein (ganze Tage, mindestens
einer, Voreinstellung 14; ungültig ist `GOVERNANCE_CONFIGURATION_INVALID`); sie beginnt mit dem Antrag. Während der
Mandant gesperrt ist, ruht der Verfall; ein während eines Ausfalls fälliger wird nachgeholt. Nach Ablauf der Frist
genehmigt und lehnt niemand mehr ab (`ACCESS_REQUEST_STATE_INVALID`), auch wenn die Anfrage noch als beantragt
geführt wird.

## Mehrere Zugriffe auf einmal beantragen

**Wann:** wenn eine Person mehrere Rollen oder Zugriffe auf einzelne Objekte braucht, etwa beim Eintritt in ein Team.

**Wer:** wer jeden Posten auch einzeln beantragen dürfte.

1. Stellen Sie die Posten zusammen, etwa aus dem [Katalog](#anzeigen-was-beantragbar-ist): je Posten eine Rolle **oder**
   ein Zugriffsangebot mit Zielobjekt, wahlweise Beginn und Ende. Dazu **eine** Identität und **eine** Begründung.
2. Prüfen Sie vorab (`previewBundle`). Das Ergebnis nennt je Posten **alle** Gründe, die ihn unzulässig machen, auch
   Konflikte der Posten untereinander, etwa der Funktionstrennung. Es entsteht nichts. Allein eine fehlende
   Berechtigung oder eine nicht vorhandene Identität, Rolle, ein Angebot oder Zielobjekt beendet die Prüfung eines
   Postens; eine Prüfung, deren Eingabe wegen eines früheren Fehlers fehlt, entfällt. Prüfen Sie nach dem Beheben
   erneut.
3. Beheben Sie die Fehler und reichen Sie ein (`submitBundle`).

**Erfolg:** Je Posten entsteht eine gewöhnliche Anfrage, alle mit derselben Sammelkennung. Jede wird für sich genehmigt,
ausgeführt oder abgelehnt; **ein Teil kann gelingen und ein anderer nicht**. Genehmigende sehen nur ihre Anfragen.

**Wenn es scheitert:** `ACCESS_BUNDLE_REJECTED`: Mindestens ein Posten ist unzulässig, und **es entsteht keine
Anfrage**; die Antwort nennt je Posten dieselben Gründe wie die Vorschau. `ACCESS_REQUEST_INVALID`: Begründung fehlt,
kein oder zu viele Posten.

**Alle zurückziehen:** Als Antragsteller ziehen Sie mit `withdrawBundle` alle noch beantragten Anfragen der
Sammelanfrage zurück; genehmigte und abgeschlossene bleiben. Einzeln geht das wie bei jeder Anfrage.

**Grenzen:**

- Eine Sammelanfrage gilt für eine Identität und nur für Zuweisungen, nicht für Entzüge.
- Höchstzahl der Posten je Installation: `ACCESS_BUNDLE_MAX_ITEMS`, Voreinstellung 20.
- Konflikte mit **früher** gestellten offenen Anfragen zeigen sich erst bei Genehmigung oder Ausführung.
- Wirkungen, die erst aus mehreren Posten zusammen folgen, prüft erst die jeweilige Zustimmung.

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
Audit. Steht ein Hindernis schon fest, bleibt die Anfrage beantragt. Ist die Anfrage nicht mehr beantragt oder ihre
Antragsfrist abgelaufen, erhalten Sie `ACCESS_REQUEST_STATE_INVALID`.

## Anfragen lesen und verfolgen

**Zustände:** [Zustände einer Zugriffsanfrage](#nachschlagen-zustände-einer-zugriffsanfrage).

**Wer darf lesen:** der Antragsteller seine eigene ohne weitere Berechtigung; Verantwortliche der Rolle bzw. des
Zielobjekts und die wirksame Vorgesetzte, wenn die Policy ihnen das Entscheiden erlaubt, **auch nach dem Ende der
Anfrage und samt Begründung**; **wer die Anfrage gerade
entscheiden darf**, auch als benannte Genehmigende oder in Vertretung, solange das gilt; sonst nur mit
`access.request.read`. Nach der eigenen Entscheidung, während einer anderen Stufe und nach dem Ende der Anfrage sehen
benannte Genehmigende und Vertretungen sie also nur mit `access.request.read`. Begründungen sieht nur, wer lesen darf;
Listen enthalten nur lesbare Anfragen.

**Erfolg:** Sie sehen die Anfrage mit Zustand und, wer lesen darf, Begründung.

**Wenn es scheitert:** `ACCESS_DENIED`; eine Liste enthält nur, was Sie lesen dürfen.

Ob die Provisionierung im Ziel gelungen ist, zeigt nicht „ausgeführt“, sondern der
[Provisionierungsauftrag](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Eine gescheiterte Anfrage beheben:** Lesen Sie den Grund, beheben Sie die Ursache und beantragen Sie neu (ohne
Teilwirkung). Die [Gründe des Scheiterns](#nachschlagen-gründe-des-scheiterns) sind eine feste Menge.

**Austritt und Löschen:** Wird der Begünstigte mit Grund Austritt deaktiviert oder gelöscht, scheitert jede offene
Anfrage zu ihm sofort mit „nicht zuweisbar“ (ohne Unterscheidung und ohne Grund der Deaktivierung). Beurlaubung und
Sicherheitssperre lassen offene Anfragen bestehen.
Wird das **Zielobjekt** eines Zugriffs gelöscht, scheitert jede offene Anfrage dazu, auch eine nur beantragte. Ein
vorübergehender technischer Fehler oder die Sperre des Mandanten lässt eine Anfrage nicht scheitern; die Ausführung wird
nachgeholt.

**Entfallende Zustimmungen:** Eine Zustimmung entfällt endgültig, wenn der Zustimmende in die Sicherheitssperre wechselt
oder danach die Vorgesetzte des Begünstigten setzt, die Verantwortliche seiner Dienstidentität benennt bzw. eine
Verantwortliche des Zielobjekts festlegt, bei Vertretung auch mit der Sicherheitssperre der vertretenen oder
festlegenden Person selbst, nicht einer von ihr verantworteten Dienstidentität. Mit ihr entfallen die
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

**Wann sie wirkt:** innerhalb ihrer Gültigkeit, solange die vertretene Person aktiv oder beurlaubt und die
Vertretung selbst aktiv ist. Steht eine der beiden Personen unter Sicherheitssperre, wartet sie auf den Eintritt oder
ist sie ausgetreten (auch mit fälligem Austritt), wirkt sie nicht.

**Wann sie endet:** mit der Frist, durch Beenden, mit Austritt oder Löschen eines Beteiligten und, wenn die Vorgesetzte
sie festlegte, mit deren Wechsel. **Die Sicherheitssperre einer Person beendet jede Vertretung, die sie festgelegt
hat,** die eigene wie die als Vorgesetzte festgelegte; mit dem Aufheben lebt sie nicht auf, legen Sie sie neu fest. Die
Sperre allein einer verantworteten Dienstidentität beendet keine. Eine andere Vertretung eines gesperrten Beteiligten
ruht und wirkt nach dem Aufheben wieder.

**Grenzen:** Die Vertretung darf nur, was die vertretene Person dort selbst dürfte. Ausschlüsse gegen Vertretung oder
Vertretene gelten; wer festgelegt hat, ist weder Antragsteller noch Begünstigter noch dieselbe Person. Sie ist nicht
weitergebbar; die Eskalation an den Security Officer und andere entscheidende Handlungen vertritt niemand.
**Das System verhindert nicht,** dass eine Vorgesetzte eine Vertretung festlegt, die mit ihr zusammenwirkt;
anschließende Vertretungen lassen sich im Voraus festlegen.

## Eine direkte Zuweisung oder einen Entzug vornehmen

**Wann:** wenn eine Rolle ohne Genehmigung zugewiesen oder eine Zuweisung ohne Anfrage beendet werden soll.

**Voraussetzungen:** `role.assign` bzw. `role.revoke`. Zum Zuweisen braucht die Rolle keine Genehmigung (kein
Genehmigungskennzeichen, keine [Rechte in einer
Mehrnutzerklasse](ziele-und-quellen.md#nachschlagen-mehrnutzerklassen-je-zielsystem) und keine an einen
[Service-Account der Identität](ziele-und-quellen.md#einem-programm-rechte-in-keycloak-geben)), die Identität ist nicht
ausgetreten oder gelöscht (eine Dienstidentität hat eine wirksame Verantwortliche), und sie gehört nicht zu Ihrer
Person.

**Schritte (`RoleAssignmentPort`):**

1. Zum Zuweisen nennen Sie Identität, Rolle und wahlweise Beginn und Ende
   ([Befristen](#einen-zugriff-befristen-und-verlängern)).
2. Zum Entziehen nennen Sie die Zuweisung.

**Erfolg:** Die Zuweisung ist `ACTIVE`, bei künftigem Beginn oder vor dem Eintritt der Identität `SCHEDULED`; nach dem
Entzug beendet. Audit
`ROLE_ASSIGNMENT_CHANGE`; der [Bericht](#berechtigungsberichte-abrufen) der Identität zeigt den Stand, die
[Provisionierungsaufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden) das Ergebnis in den
Zielen.

**Wenn es scheitert:** `FOUR_EYES_VIOLATION` (eigene Person: Beantragen Sie die Rolle), `ROLE_APPROVAL_REQUIRED`
(Genehmigung nötig), `IDENTITY_NOT_ASSIGNABLE`, `IDENTITY_KIND_NOT_ALLOWED`, `ASSIGNMENT_ALREADY_EXISTS`,
`ASSIGNMENT_VALIDITY_INVALID`, `ASSIGNMENT_DURATION_EXCEEDED`, `SOD_CONFLICT`, `ROLE_NOT_ASSIGNED` (nichts zu
entziehen), `OWN_ADVANTAGE_REJECTED`, `ACCESS_DENIED`.

**Grenzen:**

- Braucht eine Rolle eine Genehmigung, weist das Framework jede direkte Zuweisung ab, auch aus dem Regelkatalog und
  auch, wenn Ihre Anwendung die Anfragen nicht einbindet. Soll eine Regel zuweisen, heben Sie das Kennzeichen auf
  (Rollenänderung mit Freigabe); bei Rechten in einer Mehrnutzerklasse oder an einen Service-Account hilft das nicht.
- Niemand weist sich selbst eine Rolle direkt zu, auch keiner verantworteten Dienstidentität und auch nicht ohne
  Genehmigungskennzeichen.
- Ohne Anfrage möglich bleiben der direkte Entzug (soweit erlaubt), Entzüge durch Lebenszyklus, Fristende und
  Rezertifizierung und das Beenden durch einen Prozess für Zuweisungen, die ein Prozess desselben Regelpakets angelegt
  hat. Entzüge bleiben auch für ausgetretene Identitäten möglich.
- Eine später entzogene Berechtigung oder ein später aktiviertes Verbot hält Beginn und Ende einer Zuweisung nicht
  auf; soll sie nicht wirken, beenden Sie die Zuweisung.

## Ein Zugriffsangebot anlegen

**Wann:** wenn nicht eine Rolle, sondern eine Beziehung zu einem Objekt beantragbar sein soll, etwa die Mitgliedschaft
in einem Projekt. Der Zugriff **ist** diese Beziehung: Rechte, Konten und Zuordnungen folgen aus ihr wie aus jeder.

**Voraussetzungen:** Die Beziehungsart ist im Code deklariert, mit Identitäten an genau einem Ende und der
Mindestanzahl 0 (`min` 0, damit der Zugriff entfernbar ist), und das Framework führt sie nicht selbst. Prüfen Sie
vorher
[Ihr Berechtigungsmodell](autorisierung-einrichten.md#ein-modell-für-zustimmende-zu-zugriffen-entwerfen).

1. Legen Sie die [Angaben des Angebots](#nachschlagen-angaben-eines-zugriffsangebots) fest.
2. Schlagen Sie vor (`AccessOfferPort.propose`, `access.offer.change.propose`).
3. Eine zweite Person gibt frei (`decide`, `access.offer.change.approve`). Ändern und Löschen gehen genauso.

**Erfolg:** Das Angebot ist wirksam und im Katalog; Audit `ACCESS_OFFER_CHANGE`.

**Wenn es scheitert:** `ACCESS_OFFER_INVALID`, `ACCESS_OFFER_CHANGE_PENDING`, `ACCESS_OFFER_IN_USE` (Löschen mit offener
Anfrage), `FOUR_EYES_VIOLATION`: Niemand gibt eine Änderung frei, solange eine eigene Identität einen Zugriff aus dem
Angebot hat oder beantragt. `ACCESS_DENIED` auch, solange die vorlegende Person unter Sicherheitssperre steht oder
ausgetreten ist; die Änderung bleibt offen.

**Folgen:** Bestehende Beziehungen bleiben von Änderungen unberührt. Funktionstrennung gilt für Angebote nicht.
Zugriff auf alle Objekte eines Teilbaums mit einem Antrag, Beziehungen ohne Identität und Gegenstände außerhalb des
Objektmodells gibt es nicht.

**Den Zugriff beantragen und genehmigen** Sie wie oben, mit Angebot und Zielobjekt. Jede Anfrage braucht die
Zustimmungen aller Stufen, auch bei einem Angebot ohne Genehmigungskennzeichen; ohne sie verfällt sie. Wer den Entzug
eines eigenen Zugriffs beantragt, wird mit `OWN_ADVANTAGE_REJECTED` abgewiesen, wenn dadurch ein Verbot gegen ihn
entfiele, wie beim direkten Entfernen. Eine Änderung eines Angebots, durch die Vorschlagende oder Freigebende gewännen,
wird ebenso abgewiesen. Ohne wirksame Verantwortliche wird
der Antrag abgewiesen (`TARGET_RESPONSIBLE_MISSING`). Niemand legt die eigene Person als verantwortlich fest, und wer
eine Verantwortliche zuletzt gesetzt hat, entscheidet über keine Anfrage zu diesem Zielobjekt. Braucht das Angebot eine
Genehmigung, wird das direkte Anlegen der Beziehung auf **jedem** Weg abgewiesen (Objektverwaltung, Regelkatalog,
Prozess; `ACCESS_APPROVAL_REQUIRED`); Entfernen bleibt nach der Policy zulässig, Beziehungen von vor dem Angebot
bleiben. Beginn, Ende und Verlängerung wie bei Zuweisungen; bis zum Lauf der Zeitsteuerung wirkt die Beziehung noch.
Beim Austritt oder Löschen entfernt das Framework die über Anfragen entstandenen Beziehungen, offene Anfragen scheitern,
auch beim Löschen des Zielobjekts. [Validierungen eines Regelpakets](regelpakete.md#nachschlagen-regeln) halten das
Entfernen durch Austritt, Fristende, Widerruf und Rezertifizierung nicht auf; ein Entfernen von Hand prüfen sie.
**Grenzen:** Für Verantwortliche, die vor dem Angebot festgelegt wurden, kennt das System die festlegende Person
nicht; verlassen Sie sich bei ihnen nicht darauf, dass diese vom Entscheiden ausgeschlossen ist.

## Eine Funktionstrennungsregel festlegen

**Wann:** wenn eine Person bestimmte Rollen nicht zugleich tragen soll.

**Die Regel gilt je Person:** Eine Identität und die Dienstidentitäten, die sie verantwortet (auch während die
Verantwortung nicht wirksam ist), zählen zusammen, gleich an welcher die Rollen hängen.

**Schritte:**

1. Nennen Sie mindestens zwei Rollen des Mandanten und eine Begründung. Die Regel gehört zum Regelkatalog und wird
   [wie ein Regelpaket](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren) freigegeben
   ([Paket schreiben](regelpakete.md)).
2. Bereinigen Sie die gemeldeten bestehenden Konflikte durch Entzug oder Ausnahme; abrufbar mit `sod.conflict.read`.

**Erfolg:** Neue Verstöße werden abgewiesen. Eine neue oder geänderte Regel **meldet** bestehende Konflikte (abrufbar
und im Audit), **entzieht aber nichts**. Ein Konflikt besteht, wenn sich die Gültigkeit zweier Rollen einer Person
überschneidet. Sie gilt für Rollen, nicht für Zugriffsangebote.

**Wann geprüft wird:**

| Prüfpunkt | Wirkung der Abweisung |
|---|---|
| Antrag | keine Anfrage |
| Genehmigung | abgewiesen, die Anfrage bleibt beantragt |
| Ausführung | die Anfrage scheitert |
| direkte Zuweisung | keine Zuweisung |
| Bestätigung in der Rezertifizierung | die Position bleibt offen |
| [Benennen einer Verantwortlichen](identitaeten-verwalten.md#eine-dienstidentität-führen) einer Dienstidentität | keine Benennung |

Gleichzeitige Zuweisungen, auch an verschiedene Identitäten einer Person, umgehen die Prüfung nicht. Entzüge und der
Wegfall einer Verantwortlichen werden nie abgewiesen. Die Abweisung (`SOD_CONFLICT`) nennt die Regel.

**Wenn die Freigabe der Regel scheitert:** `RULE_PACKAGE_REJECTED` (weniger als zwei Rollen, Begründung fehlt) und die
[Fehlerkennungen der Freigabe](autorisierung-einrichten.md#nachschlagen-fehlerkennungen-der-freigabe).

**Grenzen:** Regeln auf einzelnen Berechtigungen, Konflikte aus nicht verwalteten Zuordnungen im Ziel und eine
Risikobewertung gibt es nicht. Mit dem Wegfall oder Wechsel der Verantwortung sind es verschiedene Personen, auch wenn
die frühere Verantwortliche Zugangsdaten der Dienstidentität behält.

## Eine Ausnahme von der Funktionstrennung genehmigen

**Wann:** Ein Antrag, eine Zuweisung oder eine Benennung wurde wegen eines Konflikts abgewiesen. Eine Ausnahme nennt
**eine Identität und eine Regel** und gilt für die Identitäten, die **bei der Genehmigung** zur Person dieser Identität
gehören.

**Voraussetzungen:** Nur der Security Officer mit `sod.exception.approve`, **an jeder Identität dieser Person**, mit
zugeordneter, aktiver Identität; die begünstigte Identität gehört nicht zu seiner Person. Die Regel ist aktiv.

**Schritte:**

1. Genehmigen Sie die Ausnahme (`SodExceptionPort`) mit Identität, Regel, Begründung und Ende. Das Ende liegt höchstens
   `SOD_EXCEPTION_MAX_DURATION` nach der Genehmigung (Voreinstellung 90 Tage, je Installation nur verkleinerbar, ab
   1 Tag); ein späteres Ende wird abgewiesen, nicht gekürzt.
2. Stellen Sie die Anfrage erneut.
3. Die Anfrage genehmigt, wer für ihre offene Stufe bestimmt ist (Verantwortliche, benannte Genehmigende, wirksame
   Vorgesetzte oder eine Vertretung) und dazu berechtigt ist. Er ist **nicht dieselbe Person** wie die, die die
   Ausnahme genehmigt hat; das gilt in beiden Reihenfolgen, auch über eine vertretene Person.

**Erfolg:** Audit `SOD_EXCEPTION_CHANGE`; die Anfrage wird angenommen und ausgeführt.

**Wenn es scheitert:** `SOD_EXCEPTION_INVALID` (Begründung oder Ende fehlt oder unzulässig, Regel nicht aktiv, Person
ausgetreten oder gelöscht), `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`.

**Folgen:**

- Eine Dienstidentität, die erst später zur Person kommt, deckt die Ausnahme nicht: Ein Konflikt mit ihr wird
  abgewiesen, auch an der Benennung. Benennen Sie sie zuerst ohne die unverträgliche Rolle und genehmigen Sie dann eine
  neue Ausnahme.
- Wer die Ausnahme genehmigt hat (auch über einen anderen Principal), weist die nur durch sie zulässige Rolle nicht
  direkt zu, genehmigt nicht ihre Verlängerung und benennt keine Verantwortliche, wenn die Benennung nur durch sie
  zulässig ist; die Verarbeitung weist sie nicht zu, wenn diese Person sie ausgelöst hat.
- Die Ausnahme läuft automatisch ab; Widerruf und Verlängerung gibt es nicht. Sie endet auch, wenn die genannte
  Identität oder ihre Person austritt oder gelöscht wird oder die Identität zu einer anderen Person gehört, und lebt
  nicht wieder auf.
- Der Ablauf **meldet** den offenen Konflikt, entzieht aber keine Zuweisung; neue Zuweisungen werden wieder
  abgewiesen. Prüfen Sie die Meldungen und entziehen Sie, was nicht bleiben soll.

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

**Erfolg:** Bericht und Zuweisung tragen das (neue) Ende.

**Wenn es scheitert:** `ASSIGNMENT_VALIDITY_INVALID`, `ASSIGNMENT_ALREADY_EXISTS`.

## Eine Rezertifizierungskampagne anlegen

**Wann:** wenn bestehende Zuweisungen und Zugriffe bis zu einer Frist bestätigt oder entzogen werden sollen.

**Voraussetzungen:** Ihre Policy erlaubt jedem Prüfenden **schon beim Anlegen** `recertification.decide`. Es zählen die
Festlegungen für diese Person, nicht Angaben des Anlegenden und keine Erlaubnis, die erst von einem Aufruf des Prüfenden
abhängt. Leitet das Modell das Entscheiden aus der Benennung ab, zählt die vorgesehene Benennung mit.

**Mit automatischem Entzug zusätzlich:**

- Legen Sie an und starten Sie mit einem Principal, dem eine Identität zugeordnet ist, etwa nicht allein über eine
  Automatisierung ohne Zuordnung. Ohne sie gelingen beide Schritte, aber die Zustimmung scheitert.
- Halten Sie den Umfang überschaubar und teilen Sie sehr große auf mehrere Kampagnen auf: Eine Obergrenze gibt es nicht,
  aber Vorschau und Zustimmung arbeiten über den ganzen Umfang, ein Sperren des Mandanten wartet auf eine laufende
  Zustimmung, und sie kann an einer Zeitgrenze scheitern.
- Klären Sie vorab Konflikte der Funktionstrennung: Eine Zuweisung mit Konflikt ohne gültige Ausnahme kann niemand
  bestätigen, und sie wird **am Fristende entzogen, auch wenn ein Prüfender sie behalten will**. Behalten lässt sie sich
  nur mit einer vorher [genehmigten Ausnahme](#eine-ausnahme-von-der-funktionstrennung-genehmigen).
- Benennen Sie die Prüfenden so, dass über jede Zuweisung und jeden Zugriff mindestens einer entscheiden darf: Niemand
  entscheidet über eigene oder über die einer verantworteten Dienstidentität. Benennen Sie mehrere, damit nicht der
  Ausfall eines Einzelnen die Zustimmung verhindert; die Kampagne lässt sich nicht ändern.

1. Legen Sie fest:
   - **Umfang**: Rollen, Zugriffsangebote **oder** Identitäten, genau eines. Gegenstand sind Zuweisungen und Zugriffe,
     die beim Start der Kampagne bestehen oder vorgemerkt sind (mit automatischem Entzug: bei der Zustimmung); spätere
     gehören nicht dazu.
   - **Prüfende**: benannte Principals mit zugeordneter Identität `PERSON`, nicht der Anlegende
     (`SELF_APPOINTMENT_REJECTED`).
   - **Frist**: ein Zeitpunkt in der Zukunft.
   - Ob am Fristende nicht Entschiedene **automatisch entzogen** werden (Voreinstellung: nein).
2. Legen Sie an und starten Sie (`recertification.manage`). Mit automatischem Entzug legt das Starten den Start nur vor;
   er braucht die [Zustimmung einer zweiten Person](#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen), die
   alles im Umfang lesen darf. Eine angelegte Kampagne lässt sich nicht ändern.

**Erfolg:** Die Kampagne läuft, mit automatischem Entzug wartet sie auf die Zustimmung (`PENDING`). Audit
`RECERTIFICATION_CHANGE`.

**Wenn es scheitert:** `CAMPAIGN_INVALID` (Umfang, keine Prüfenden, Prüfender ohne Erlaubnis, Frist nicht in der
Zukunft), `CAMPAIGN_STATE_INVALID`; `ACCESS_DENIED`, wenn ein Prüfender eine Dienstidentität ist,
`SELF_APPOINTMENT_REJECTED`, wenn es eine ist, für die Sie verantwortlich sind.

**Grenzen:** Keine wiederkehrenden Kampagnen, keine Erinnerungen, keine Rezertifizierung von Rollendefinitionen oder
nicht verwalteten Konten. Wiederholen Sie eine Prüfung mit einer neuen Kampagne. Der automatische Entzug kann
[dauerhaft entfallen](#wenn-der-automatische-entzug-entfällt).

## Dem Start einer Kampagne mit automatischem Entzug zustimmen

**Wer:** eine zweite Person. Sie hat die Kampagne weder angelegt noch ihren Start vorgelegt, auch nicht über einen
anderen Principal oder eine verantwortete Dienstidentität, und sie ist nicht als Prüfende benannt.

**Voraussetzungen:** `recertification.approve` und eine zugeordnete, aktive Identität der Art `PERSON`. Für die
Zustimmung muss die Policy Ihnen außerdem alles im Umfang zu lesen erlauben: jede Identität (`object.read`), bei
Zuweisungen die Rolle (`role.read`), bei Zugriffen das Angebot (`access.offer.read`) und das Zielobjekt
(`object.read`). Außerdem muss über jede Zuweisung und jeden Zugriff des Umfangs mindestens ein benannter Prüfender
entscheiden dürfen: aktiv, mit nicht ruhender Benennung, mit Erlaubnis der Policy und nicht über eigene oder über die
einer verantworteten Dienstidentität. Vertretungen zählen dabei nicht.

1. Lesen Sie die Kampagne: Umfang, Prüfende und Frist. Prüfen Sie, ob den Prüfenden bis zur Frist genug Zeit bleibt;
   eine Mindestdauer gibt es nicht. Zeigt die Kampagne, dass der automatische Entzug
   [entfallen](#wenn-der-automatische-entzug-entfällt) ist, startet Ihre Zustimmung sie ohne ihn.
2. Rufen Sie die Vorschau ab (`previewStart`), alle Seiten. Sie nennt, welche Zuweisungen und Zugriffe die Kampagne bei
   einer Zustimmung jetzt erfassen würde, und die Prüfsumme dieses Umfangs (`previewDigest`). Weicht die Prüfsumme
   zwischen zwei Seiten ab, beginnen Sie von vorn. Meldet die Vorschau, dass etwas fehlt (`restrictedToReadable`),
   können Sie nicht zustimmen: Lassen Sie die Leserechte ergänzen oder jemand anderen zustimmen. Meldet sie, dass für
   den Umfang ein Prüfender fehlt (`reviewerMissing`), wird Ihre Zustimmung abgewiesen
   ([Abhilfe](#wenn-für-den-umfang-ein-prüfender-fehlt)). Welche Position betroffen ist, sagt die Vorschau nicht.
3. Stimmen Sie mit dieser Prüfsumme zu (`decideStart` mit `APPROVE`) oder lehnen Sie ab (`REJECT`, ohne Prüfsumme). Wer
   vorgelegt hat, kann stattdessen zurückziehen (`withdrawStart`).

**Erfolg:** Nach der Zustimmung läuft die Kampagne; ohne Zuweisung und Zugriff im Umfang ist sie abgeschlossen. Nach
Ablehnung oder Rücknahme ist sie nicht gestartet und lässt sich erneut vorlegen, solange die Frist in der Zukunft liegt.
**Stimmt bis zur Frist niemand zu, verfällt die Vorlage:** Die Kampagne prüft nichts und lässt sich nicht mehr starten,
eine Eskalation oder Nachricht gibt es nicht. Überwachen Sie vorgelegte Kampagnen und
[legen Sie nach dem Verfall eine neue an](#eine-rezertifizierungskampagne-anlegen). Audit `RECERTIFICATION_CHANGE`,
Ereignis `RecertificationCampaignChanged.v1`.

**Wenn es scheitert:** `CAMPAIGN_SCOPE_CHANGED` (keine Prüfsumme, oder der Umfang hat sich seit der Vorschau geändert:
neue Vorschau), `FOUR_EYES_VIOLATION` (angelegt oder vorgelegt von Ihrer Person), `SELF_APPOINTMENT_REJECTED` (Sie sind
als Prüfende benannt), `ACCESS_DENIED` (Berechtigung oder Leserecht auf einen Teil des Umfangs fehlt, Ihre Identität ist
nicht aktiv, oder die anlegende bzw. vorlegende Person ist gesperrt oder ausgetreten;
[Abhilfe](#nachschlagen-fehlerbilder)), `CAMPAIGN_REVIEWER_MISSING` ([Prüfender
fehlt](#wenn-für-den-umfang-ein-prüfender-fehlt)), `IDENTITY_CONTEXT_MISSING` (Ihnen, der anlegenden oder der
vorlegenden Person ist keine Identität zugeordnet; siehe darunter), `OWN_ADVANTAGE_REJECTED` (der Entzug brächte einer
der drei Personen etwas), `CAMPAIGN_STATE_INVALID` (nicht vorgelegt oder Frist erreicht), `OBJECT_VERSION_CONFLICT`.

**Ändert sich der Umfang laufend:** Jede Änderung zwischen Vorschau und Zustimmung verlangt eine neue Vorschau. Stimmen
Sie unmittelbar nach dem Abruf zu, in einer Zeit mit wenig Bewegung (etwa außerhalb von Läufen führender Quellen und
Fristenden), oder lehnen Sie ab und legen eine Kampagne mit engerem Umfang an.

**Anlegende oder vorlegende Person gesperrt oder ausgetreten:** Ist es die vorlegende, lehnen Sie ab und lassen eine
andere Person erneut vorlegen. Ist es die anlegende, hilft auch erneutes Vorlegen nicht:
[Legen Sie eine neue Kampagne an](#eine-rezertifizierungskampagne-anlegen). Nach dem Aufheben einer Sperre gelingt die
Zustimmung wieder.

**Fehlt eine Identität:** Fehlte sie beim Vorlegen, ziehen Sie zurück oder lehnen ab und lassen mit Identität erneut
vorlegen. Fehlte sie beim Anlegen, [legen Sie eine neue Kampagne an](#eine-rezertifizierungskampagne-anlegen). Wurde
eine Zuordnung erst danach gelöst, ordnen Sie den Principal [wieder
zu](autorisierung-einrichten.md#principals-identitäten-zuordnen).

**Zurückziehen** kann nur der Principal, der vorgelegt hat, sonst `ACCESS_DENIED`; außerhalb von `PENDING` ist es wie
das Ablehnen `CAMPAIGN_STATE_INVALID`. Auch abgewiesene Versuche stehen im Audit.

**Grenzen:** Eine Vertretung gibt es für die Zustimmung nicht. Die Prüfsumme erfasst, welche Zuweisungen und Zugriffe
zum Umfang gehören, nicht ihre Gültigkeit oder Attributwerte. Der Abruf der Vorschau wird nicht auditiert. Ob jemand
entscheiden darf, wird nur bei der Zustimmung geprüft: Fällt ein Prüfender danach aus, wird am Fristende trotzdem
entzogen. Überwachen Sie deshalb die Prüfenden laufender Kampagnen.

## Wenn für den Umfang ein Prüfender fehlt

**Anlass:** Die Vorschau meldet `reviewerMissing`, oder die Zustimmung scheitert mit `CAMPAIGN_REVIEWER_MISSING`.

1. Prüfen Sie je benanntem Prüfenden: Ist seine Identität aktiv und seine Benennung nicht ruhend? Erlaubt die Policy ihm
   `recertification.decide`?
2. Prüfen Sie, ob Zuweisungen oder Zugriffe des Umfangs allein Prüfenden selbst oder von ihnen verantworteten
   Dienstidentitäten gehören.
3. Lässt sich die Ursache beheben (Erlaubnis ergänzen, [ruhende Benennung
   bestätigen](identitaeten-verwalten.md#ruhende-beziehungen-nach-einem-austritt-bestätigen)), tun Sie das und rufen Sie
   die Vorschau erneut ab.
4. Sonst lehnen Sie ab und [legen eine neue Kampagne an](#eine-rezertifizierungskampagne-anlegen), mit weiteren
   Prüfenden.

**Erfolg:** Die Vorschau meldet keinen fehlenden Prüfenden, und die Zustimmung gelingt.

**Wenn es scheitert:** Ist die Policy nicht auswertbar, scheitern Vorschau und Zustimmung mit ihrer Fehlerkennung.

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
bleiben sie überfällig. Bei automatischem Entzug wird stattdessen entzogen („System“), außer er ist
[entfallen](#wenn-der-automatische-entzug-entfällt).

**Ergebnis lesen:** Der Bericht nennt je Zuweisung bestätigt, entzogen, überfällig oder **entfallen** (endete
anderweitig), mit Principal oder „System“ und Zeitpunkt. Es lesen Prüfende und Security Officer mit ihrer
Entscheidungsberechtigung, andere mit `recertification.read`.

## Wenn der automatische Entzug entfällt

**Anlass:** Eine Kampagne mit automatischem Entzug weist aus, dass er entfällt (`autoRevokeBlocked`), und im Audit steht
`RECERTIFICATION_CHANGE` mit `AUTO_REVOKE_BLOCKED`.

**Ursachen:** Die Frist lief ab, während der Mandant gesperrt oder zur Löschung vorgemerkt war (`TENANT_LOCK`), oder die
Kampagne bestand im Stand eines Restore mit Restore-Angabe (`RESTORE`). Nach einem Restore trifft das jede nicht
abgeschlossene Kampagne mit automatischem Entzug, auch eine noch nicht gestartete.

> **Das gilt dauerhaft für diese Kampagne.** Über jede überfällige Position entscheidet jemand von Hand; bis dahin
> bestehen die Zugriffe fort.

1. Suchen Sie die betroffenen Kampagnen: nach einem Restore sofort, nach einer Sperre, sobald die Frist verarbeitet ist.
2. Ist die Frist erreicht, entscheidet der Security Officer über jede überfällige Position
   (`recertification.escalation.decide`).
3. Läuft die Kampagne noch, entscheiden die Prüfenden wie gewohnt bis zur Frist.
4. Wollen Sie für den Umfang wieder einen automatischen Entzug,
   [legen Sie eine neue Kampagne an](#eine-rezertifizierungskampagne-anlegen).

**Eigene Zuweisungen des Security Officers:** Er entscheidet nicht über eigene Zuweisungen und Zugriffe und nicht über
die einer von ihm verantworteten Dienstidentität (`FOUR_EYES_VIOLATION`). Darüber entscheidet ein zweiter Security
Officer. Gibt es keinen, bleiben diese Positionen überfällig, bis die Zuweisung anderweitig endet, etwa durch einen
[direkten Entzug](#eine-direkte-zuweisung-oder-einen-entzug-vornehmen) durch eine dazu berechtigte Person; die Position
gilt dann als entfallen.

**Erfolg:** Keine Position ist mehr offen oder überfällig; die Kampagne ist abgeschlossen.

**Wenn es scheitert:** wie beim [Entscheiden](#in-einer-kampagne-entscheiden). Erlaubt die Policy dem Security Officer
das Entscheiden nicht, bleiben die Positionen überfällig.

**Grenzen:** Nach einem Restore ohne Restore-Angabe, nach anderen Ausfällen und nach einer Sperre, die vor der Frist
endet oder erst nach ihr beginnt, wirkt der automatische Entzug ohne weitere Prüfung, auch wenn die Prüfenden bis dahin
nicht entscheiden konnten. Ob eine Sperre die Frist erfasst, setzt gleichlaufende Uhren aller Instanzen voraus:
Synchronisieren Sie sie, sonst kann eine Sperre um den Fristzeitpunkt falsch eingeordnet werden, und es wird ganz oder
teilweise doch entzogen.

## Berechtigungsberichte abrufen

**Wann:** für „wer hat welche Rolle und welchen Zugriff, seit wann, bis wann, warum“.

**Voraussetzungen:** Abruf und Export brauchen eine Berechtigung (`access.report.read`) und enthalten nur Daten des
Mandanten des Aufrufs.

1. Rufen Sie **nach Identität**, **nach Rolle** oder **nach Zugriffsangebot** ab.
2. Exportieren Sie maschinenlesbar.

**Erfolg:** Die Einträge zum Zeitpunkt des Abrufs; der Export ist JSON.

**Wenn es scheitert:** `ACCESS_DENIED`; `OBJECT_NOT_FOUND` (Identität, Rolle oder Angebot nicht vorhanden).

**Inhalt je Zuweisung:** Identität und Art (bei Dienstidentität die Verantwortliche), Rolle, Beginn und Ende (noch
nicht begonnene ausgewiesen), Herkunft (Anfrage mit Genehmigung oder direkte Zuweisung mit Principal bzw. Version des
Regelkatalogs), Ausnahme der Funktionstrennung, letzte Rezertifizierung. Zugriffe aus Angeboten nennt er mit Angebot,
Zielobjekt, Beginn, Ende und Herkunft. Ohne Zuweisung ist er leer, kein Fehler.

**Grenzen:** Rechte aus Beziehungen oder Bedingungen des Modells stehen nicht darin und unterliegen weder
Funktionstrennung noch Rezertifizierung; fragen Sie sie mit den
[Berechtigungsabfragen](autorisierung-einrichten.md#berechtigungen-prüfen-und-erklären) ab. Pseudonymisierte Attribute
erscheinen als Pseudonym, auch für Prüfende; Klartext liefert nur die Rückführung. Der Bericht zeigt den Stand beim
Abruf; für einen Stichtag bewahren Sie den Export selbst auf (er enthält Personendaten: schützen Sie ihn). Was ein
berechtigter Abrufer nach dem Abruf mit Bericht oder Export tut, prüft das Framework nicht; vergeben Sie
`access.report.read` sparsam. Berichte zu
zurückliegenden Stichtagen, Kennzahlen, Abgleich mit dem Zielbestand und zeitgesteuerten Versand gibt es nicht.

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

| `failureReason` | Auslöser |
|---|---|
| `IDENTITY_NOT_ASSIGNABLE` | Austritt oder Löschen des Begünstigten; beim Zuweisen nicht zuweisbare Identität |
| `SOD_CONFLICT` | Funktionstrennungskonflikt ohne gültige Ausnahme |
| `ROLE_CHANGED` | Die Zustimmungen erfüllen die Stufen der Rolle nicht mehr, sie lässt die Identitätsart nicht mehr zu, die Gültigkeit verletzt ihre Höchstdauer, oder die Rolle wurde beim erneuten Anwenden ihrer Löschung nach einem Restore entfernt |
| `VALIDITY_EXPIRED` | Das beantragte Ende ist vergangen |
| `ASSIGNMENT_STATE_CHANGED` | Zu entziehende Zuweisung besteht nicht mehr, Rolle schon ohne Ende zugewiesen oder Verlängerung nicht mehr möglich |
| `OWN_ADVANTAGE_REJECTED` | Anfrage der Verarbeitung für eine auslösende Person, während die Rolle keine Genehmigung mehr braucht oder die Zuweisung eine von einer auslösenden Person genehmigte Ausnahme braucht |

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
| Direkte Zuweisung abgewiesen | Genehmigung nötig (Kennzeichen, Rechte in einer Mehrnutzerklasse oder an einen Service-Account) oder eigene Person | Zugriff beantragen |
| Freigabe einer Rolle oder Abbildung `ROLE_APPROVAL_REQUIRED` | Zuweisungen ohne genehmigte Anfrage bei Rechten in einer Mehrnutzerklasse oder an einen Service-Account | [Zuvor entziehen](ziele-und-quellen.md#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben) |
| `ACCESS_BUNDLE_REJECTED` | Ein Posten der Sammelanfrage ist unzulässig | Fehler je Posten beheben, [erneut einreichen](#mehrere-zugriffe-auf-einmal-beantragen) |
| `MANAGER_MISSING` | Keine wirksame Vorgesetzte | Vorgesetzte setzen bzw. bestätigen |
| `TARGET_RESPONSIBLE_MISSING` | Zielobjekt ohne wirksame Verantwortliche | Verantwortliche setzen oder bestätigen |
| `ACCESS_APPROVAL_REQUIRED` | Angebot mit Genehmigung nennt die Beziehungsart | Zugriff beantragen |
| Zustimmung zu Zugriff `OWN_ADVANTAGE_REJECTED` | Rechtsgewinn über die Ausnahme hinaus | [Modell prüfen](autorisierung-einrichten.md#ein-modell-für-zustimmende-zu-zugriffen-entwerfen) oder andere Person |
| Zweite Zustimmung `FOUR_EYES_VIOLATION` | Zählt nur einmal, auch über Vertretungen | Andere Person |
| Verantwortlicher kann Anfrage nicht lesen | Policy erlaubt das Entscheiden nicht | Policy ergänzen |
| Kampagne beim Anlegen abgewiesen | Unter anderem: ein Prüfender ohne Erlaubnis | Policy ergänzen, erneut anlegen |
| Kampagne mit automatischem Entzug läuft nicht | Zustimmung der zweiten Person fehlt | [Zustimmen lassen](#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen) |
| `CAMPAIGN_SCOPE_CHANGED` bei der Zustimmung | Keine Prüfsumme, oder der Umfang hat sich geändert | [Neue Vorschau](#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen) |
| Zustimmung zum Start `ACCESS_DENIED`, obwohl berechtigt | Leserecht auf einen Teil des Umfangs fehlt oder Ihre Identität ist nicht aktiv | Leserechte ergänzen oder andere Person |
| Zustimmung zum Start `ACCESS_DENIED` für jede Person | Vorlegende oder anlegende Person gesperrt oder ausgetreten | Vorlegende: ablehnen und neu vorlegen lassen; anlegende: [neue Kampagne](#eine-rezertifizierungskampagne-anlegen) |
| Vorgelegte Kampagne ist wieder nicht gestartet | Frist ohne Zustimmung abgelaufen oder Restore | Nach der Frist [neu anlegen](#eine-rezertifizierungskampagne-anlegen) |
| `CAMPAIGN_REVIEWER_MISSING` bei der Zustimmung | Über eine Position darf kein benannter Prüfender entscheiden | [Prüfende prüfen](#wenn-für-den-umfang-ein-prüfender-fehlt) |
| Nach der Frist wurde nicht automatisch entzogen | Frist in einer Mandantensperre oder Restore | [Von Hand entscheiden](#wenn-der-automatische-entzug-entfällt) |
| Prüfender oder Security Officer kann nicht entscheiden oder Bericht nicht lesen | Berechtigung fehlt trotz Benennung oder Rolle | Policy ergänzen |
| Genehmigung abgewiesen | Eigene Person, nicht für die offene Stufe bestimmt, Policy erlaubt nicht, keine Identität oder Sie haben die nötige Ausnahme genehmigt | Andere Person; Policy; [zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen) |
| Freigabe einer Rollen- oder Angebotsänderung `ACCESS_DENIED`, obwohl berechtigt | Vorlegende Person gesperrt oder ausgetreten | Ablehnen und neu vorlegen lassen |
| Antrag oder Genehmigung nennt eine Regel | Funktionstrennungskonflikt, auch weil eine Ausnahme eine später hinzugekommene Dienstidentität nicht deckt | Rolle entziehen oder [Ausnahme](#eine-ausnahme-von-der-funktionstrennung-genehmigen) |
| Zuweisung ohne oder mit zu spätem Ende abgewiesen | Höchstdauer | Ende innerhalb angeben |
| Anfrage gescheitert | Hindernis nach der Genehmigung, Austritt oder Löschen | Grund lesen, beheben, neu beantragen |
| Rolle lässt sich nicht löschen | Zuweisungen, offene Anfragen oder Funktionstrennungsregel | Zuerst abräumen |

## Nachschlagen: Berechtigungen und Ports der Governance

Jede Berechtigung braucht die ausdrückliche Erlaubnis der Policy; Benennung, Verantwortung, Vertretung oder
Systemrolle allein genügen nicht.

| Berechtigung | Wofür | Port |
|---|---|---|
| `role.read` | Rollendefinitionen lesen | `RoleCatalogPort` |
| `role.change.propose`, `role.change.approve` | Rollenänderung vorlegen und zurückziehen bzw. freigeben und ablehnen | `RoleCatalogPort` |
| `role.assign`, `role.revoke` | direkt zuweisen bzw. entziehen | `RoleAssignmentPort` |
| `access.offer.read` | Zugriffsangebote lesen | `AccessOfferPort` |
| `access.offer.change.propose`, `access.offer.change.approve` | Angebotsänderung vorlegen bzw. freigeben und ablehnen | `AccessOfferPort` |
| `relation.delete` (am Quellobjekt) | Zugriff ohne Anfrage beenden | `AccessGrantPort` |
| `access.request.self`, `access.request.other` | für die eigene bzw. eine andere Identität beantragen | `AccessRequestPort` |
| `access.request.approve`, `access.request.approve.delegated` | entscheiden bzw. in Vertretung entscheiden | `AccessRequestPort` |
| `access.request.read` | fremde Anfragen lesen | `AccessRequestPort` |
| `sod.exception.approve` (nur Security Officer, an jeder Identität der Person) | Ausnahme genehmigen | `SodExceptionPort` |
| `sod.conflict.read` | Konflikte abrufen | — |
| `recertification.manage`, `recertification.read` | Kampagnen anlegen, starten oder den Start vorlegen und zurückziehen bzw. lesen | `RecertificationPort` |
| `recertification.approve` | die Vorschau des Starts einer Kampagne mit automatischem Entzug abrufen, zustimmen oder ablehnen und die Kampagne lesen | `RecertificationPort` |
| `recertification.decide`, `recertification.decide.delegated` | als Prüfender bzw. in Vertretung entscheiden | `RecertificationPort` |
| `recertification.escalation.decide` (nur Security Officer) | überfällige Positionen entscheiden | `RecertificationPort` |
| `deputy.appoint`, `deputy.end`, `deputy.read` | Vertretung festlegen, als Vorgesetzte beenden, fremde lesen | `DeputyPort` |
| `access.report.read` | Berichte abrufen und exportieren | `AccessReportPort` |

Berechtigungen zu Identitäten und Organisation stehen in
[Identitäten verwalten](identitaeten-verwalten.md#nachschlagen-berechtigungen-und-ports), zu Quellen und Zielen in
[Ziele und Quellen](ziele-und-quellen.md#nachschlagen-berechtigungen-und-ports). Die Namen der Berechtigungen **einer
Rolle** sind davon unabhängig: Keine Katalogrolle verleiht eine der oben genannten.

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

Identitäten, Organisation und Lebenszyklus stehen in [Identitäten verwalten](identitaeten-verwalten.md). Active
Directory als Ziel steht bei [Ziele und Quellen](ziele-und-quellen.md#active-directory-anbinden). Weiterlesen:
[Mandanten](mandanten-verwalten.md), [TLS-Verbindungen](betrieb-transportabsicherung.md),
[Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md).

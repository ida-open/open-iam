# Zugriffe verwalten: Rollen, Anfragen, Funktionstrennung, Rezertifizierung, Berichte, Active Directory und Organisation

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Rollen pflegt, Zugriffe genehmigt und prüft, und für den
Entwickler/Integrator, der die Anwendungsfälle in seine Komposition einbindet
([Eine Anwendung aus dem Framework zusammensetzen](komposition.md)).

## 1. Was das Framework abdeckt und was nicht

Das Framework bringt die Steuerung der Berechtigungen als Anwendungsfälle der IAM-Module mit: einen Rollenkatalog,
Zugriffsanfragen mit Genehmigung, die Funktionstrennung, befristete Zuweisungen, die Rezertifizierung,
Berechtigungsberichte sowie Organisation, datierte Übergänge und Dienstidentitäten (Abschnitt 9). Alles gilt **je
Mandant** ([Mandanten verwalten](mandanten-verwalten.md)): Rollen, Anfragen, Ausnahmen, Kampagnen und Berichte eines
anderen Mandanten verhalten sich wie nicht vorhandene.

Jeder dieser Anwendungsfälle ist berechtigt: Ohne ausdrückliche Zuteilung durch die Policy des Mandanten darf ihn
niemand (Deny-by-default, [Autorisierung einrichten](autorisierung-einrichten.md)). Jede Änderung erzeugt ein
Audit-Ereignis. Eine Benutzeroberfläche bringt das Framework nicht mit; Sie rufen die Anwendungsfälle über Ihre Driving
Adapter auf.

**Benennung, Verantwortung und Rolle allein reichen nicht.** Wer für eine Rolle verantwortlich ist, in einer Kampagne
als Prüfender benannt ist oder die Rolle Security Officer trägt, darf erst handeln oder lesen, wenn die Policy es ihm
ausdrücklich erlaubt. Eine Regel des Berechtigungsmodells, die das Handeln aus der Beziehung ableitet, ist eine solche
Erlaubnis. Teilen Sie deshalb beides ein: die Benennung und die Berechtigung. Ohne weitere Berechtigung liest und
zieht nur der Antragsteller seine eigene Zugriffsanfrage zurück.

**Keine Anmeldung.** Das Framework meldet niemanden an: Anmeldung, Mehr-Faktor-Anmeldung, Single Sign-on und Föderation
liefert ein externer Identity Provider Ihrer Wahl. Das Framework nimmt seine Access Tokens über OIDC entgegen.

### 1.1 Wer als dieselbe Person gilt

Viele Regeln dieser Anleitung beruhen darauf, dass **zwei verschiedene Personen** handeln (Vier-Augen-Regel). Welche
Identität ein Principal ist, führt das Framework selbst ([Autorisierung
einrichten](autorisierung-einrichten.md#2-einem-principal-eine-identität-zuordnen)); Ihr Driving Adapter legt das nicht
fest. Zur selben Person gehören alle ihre Principals und die Dienstidentitäten, die sie verantwortet. Wer entscheidet,
braucht eine zugeordnete, aktive Identität der Art `PERSON`, sonst wird die Entscheidung abgewiesen.

### 1.2 Die Rolle Security Officer

Der Security Officer (`security-officer`) genehmigt Ausnahmen der Funktionstrennung, entscheidet überfällige
Rezertifizierungen (Abschnitte 4 und 6), hebt eine Sicherheitssperre einer Identität auf und ändert ein fälliges
Austrittsdatum. Er ist eine feste Systemrolle außerhalb des Rollenkatalogs: Sie wird dort nicht gepflegt und nicht
beantragt, und keine Rolle des Katalogs verleiht sie. Wer sie hält, nennen Sie über den Port `SystemRoleProvider`;
ihre Berechtigungen teilt die Policy des Mandanten ausdrücklich zu. Er verantwortet im Mandanten außerdem, wer
Regelpakete erstellen und freigeben darf ([die Liste der
Freigabeschlüssel](autorisierung-einrichten.md#8-regelpakete-freigeben-und-aktivieren)), und die Policy der
Keycloak-Anbindung. Zum Ändern beider bringt das Framework keinen Anwendungsfall mit: Den Weg dafür und seine
Zugriffsprüfung bauen Sie selbst. Nicht gemeint ist der „Security Owner“: Das ist eine Rolle im Projekt des Frameworks
(Threat Model, Releases) und keine Rolle in Ihrem System.

## 2. Rollenkatalog pflegen

### 2.1 Was eine Rolle trägt

| Angabe | Bedeutung | Voreinstellung |
|---|---|---|
| Name, Beschreibung | Wozu die Rolle dient | keine |
| Berechtigungen | Benannte Rechte, die die Rolle bündelt; ihre Wirkung legen Policy, Regelkatalog und die Abbildung eines Ziels fest | keine |
| Verantwortliche Principals | Wer Anfragen zu dieser Rolle lesen und entscheiden kann, wenn die Policy es erlaubt (Abschnitte 3.3 und 3.4) | keine, mindestens einer |
| Genehmigungskennzeichen | Ob eine Zuweisung eine genehmigte Anfrage braucht | gesetzt |
| Wer genehmigt | Die Verantwortlichen, die Vorgesetzte des Begünstigten oder beide | Verantwortliche |
| Zahl der Genehmigenden | Bei Verantwortlichen einer oder zwei, bei der Vorgesetzten einer, bei beiden zwei | einer |
| Zulässige Identitätsarten | `PERSON`, `SERVICE` oder beide | `PERSON` |
| Höchstdauer | Längste Dauer einer Zuweisung in ganzen Tagen, mindestens ein Tag | keine |

Eine Berechtigung enthält keinen ausführbaren Code und erweitert nicht, was die Abbildung eines Ziels zulässt.

### 2.2 Änderungen brauchen eine Freigabe

Jede Änderung der Rollendefinition wird **erst wirksam, wenn ein anderer Principal als der Ändernde sie freigibt**.
Das gilt für das Anlegen, jede Änderung (Name, Beschreibung, Berechtigungen, verantwortliche Principals,
Genehmigungskennzeichen, wer genehmigt, Zahl der Genehmigenden, Identitätsarten, Höchstdauer, Felder einer
Typerweiterung) und das Löschen. Einen Weg an der Freigabe vorbei gibt es nicht, auch nicht über die
Objektverwaltung.

1. Ein berechtigter Principal legt die Änderung vor.
2. Bis zur Freigabe ist die Änderung offen: Es gilt die bisherige Definition, und eine neu angelegte Rolle kann weder
   beantragt noch zugewiesen werden. Je Rolle ist höchstens eine Änderung offen.
3. Ein zweiter Principal mit der eigenen Berechtigung zur Freigabe gibt genau den vorgelegten Inhalt frei. Beide sind
   nicht dieselbe Person und haben eine zugeordnete Identität (Abschnitt 1.1).

**Niemand gibt eine Änderung an der eigenen Rolle frei.** Die Freigabe wird abgewiesen, wenn eine Identität der Person
des Freigebenden zu diesem Zeitpunkt die Rolle trägt (eine nicht beendete Zuweisung, auch eine noch nicht begonnene)
oder Begünstigter einer offenen Zugriffsanfrage auf sie ist. Sorgen Sie für jede Rolle dafür, dass mindestens ein zur
Freigabe Berechtigter sie nicht trägt; bei einer Rolle, die fast alle tragen, ist das ein eigener Personenkreis.

Statt freizugeben kann der zur Freigabe Berechtigte die Änderung ablehnen, und der Ändernde kann sie zurückziehen; die
Definition bleibt dann unverändert. Passt die Änderung bei der Freigabe nicht mehr, etwa weil für eine zu löschende
Rolle inzwischen eine Zuweisung besteht, wird die Freigabe abgewiesen, und die Änderung bleibt offen. Vorlegen,
Freigeben, Ablehnen und Zurückziehen stehen im Audit; die Rolle ist versioniert, mit dem Stand vorher und nachher.

Das Audit nennt nur Kennungen, Berechtigungsnamen und Kennzeichen, **nicht** Name, Beschreibung oder Felder einer
Typerweiterung. Diese stehen in der Versionshistorie der Rolle und gehen mit dem Löschen der Rolle verloren. Brauchen
Sie die Namen später für Prüfungen, bewahren Sie sie selbst auf.

**Eine Rolle anzulegen braucht mindestens drei Personen** mit zugeordneter Identität: die vorlegende, die freigebende
und eine dritte als verantwortliche. Weder Vorlegende noch Freigebende dürfen die eigene Person neu als verantwortlich
benennen (`SELF_APPOINTMENT_REJECTED`). Mit der ausgelieferten Policy wird außerdem eine Rollenänderung abgewiesen, die
einem von beiden etwas bringt ([eigene Vorteile](autorisierung-einrichten.md#4-niemand-ändert-zu-eigenen-gunsten)).

Wie die ersten Identitäten eines Mandanten und ihre Berechtigungen entstehen, steht in [Autorisierung
einrichten](autorisierung-einrichten.md#21-start-eines-mandanten). Das Framework nimmt die ersten Änderungen nicht von
der Freigabe aus.

### 2.3 Wirkung einer freigegebenen Änderung

- **Berechtigungen:** Der Sollzustand aller Identitäten mit einer wirksamen Zuweisung der Rolle folgt. Entfernen Sie
  etwa eine Berechtigung, die eine Gruppenmitgliedschaft in einem Ziel bedeutet, entsteht ein Provisionierungsauftrag,
  der die Mitgliedschaft entzieht, sofern keine andere Zuweisung der Identität sie verlangt.
- **Genehmigungskennzeichen und Höchstdauer:** Bestehende Zuweisungen bleiben unverändert, auch wenn Sie das
  Kennzeichen setzen oder die Höchstdauer verkürzen.
- **Offene Anfragen:** Eine beantragte Anfrage wird nach der freigegebenen Definition entschieden, die zum Zeitpunkt
  der Entscheidung gilt. Lässt sich eine genehmigte, noch nicht ausgeführte Anfrage deshalb nicht mehr ausführen, endet
  sie als gescheitert (Abschnitt 3.2).
- **Löschen:** Eine Rolle mit Zuweisungen, mit offenen Anfragen oder mit einer Funktionstrennungsregel, die sie nennt,
  wird nicht gelöscht. Räumen Sie diese zuerst ab.

Rollenhierarchien, verschachtelte Rollen, das Ableiten von Rollen aus Beständen und das Anlegen von Rollen oder Gruppen
in Zielsystemen gibt es nicht.

## 3. Zugriff beantragen und genehmigen

### 3.1 Die Anfrage stellen

Eine Zugriffsanfrage nennt den Antragsteller (Principal), den Begünstigten (Identität), die Rolle, die Art (Zuweisung
oder Entzug), eine Begründung (Pflicht) und bei einer Zuweisung optional Beginn und Ende (Abschnitt 5). Für sich selbst
und für andere beantragt, wem die Policy das erlaubt. Je Identität, Rolle und Art ist höchstens eine Anfrage offen,
das heißt beantragt oder genehmigt. Verlangt die Rolle die Vorgesetzte und hat der Begünstigte keine wirksame, entsteht
keine Anfrage (`MANAGER_MISSING`). Auch ein freigegebener Prozess kann eine Zugriffsanfrage anlegen.

Die Begründungen stehen bei der Anfrage, nicht im Audit, und werden mit dem Löschen der begünstigten Identität entfernt.
Schreiben Sie in die Begründung trotzdem nur, was für die Entscheidung nötig ist.

### 3.2 Die Zustände

| Zustand | Bedeutung | Weiter möglich |
|---|---|---|
| beantragt | Wartet auf die Entscheidung | genehmigt, abgelehnt, zurückgezogen, verfallen, gescheitert (nur bei Austritt oder Löschen) |
| genehmigt | Alle verlangten Zustimmungen liegen vor | ausgeführt, gescheitert, zurück zu beantragt |
| ausgeführt | Zuweisung bzw. Entzug ist gespeichert, die Provisionierungsaufträge sind erzeugt | Endzustand |
| abgelehnt | Ein Verantwortlicher hat mit Begründung abgelehnt | Endzustand |
| zurückgezogen | Der Antragsteller hat die Anfrage zurückgezogen; nur er kann das | Endzustand |
| verfallen | Die Antragsfrist ist ohne Entscheidung abgelaufen | Endzustand |
| gescheitert | Die Anfrage ließ sich nicht ausführen oder ihr Begünstigter ist ausgetreten oder gelöscht; sie trägt einen codierten Grund | Endzustand |

Der codierte Grund des Scheiterns stammt aus einer festen Menge ohne Freitext:

- der Begünstigte ist nicht zuweisbar,
- die Verarbeitung hat die Anfrage für eine auslösende Person angelegt, und die Rolle braucht keine Genehmigung mehr,
- es besteht ein Funktionstrennungskonflikt ohne gültige Ausnahme,
- die Rolle wurde geändert (die Zustimmungen genügen ihr nicht, sie lässt die Identitätsart nicht zu, oder die
  Gültigkeit verletzt ihre Höchstdauer),
- das beantragte Ende ist vergangen,
- der Zuweisungsstand hat sich geändert (die zu entziehende Zuweisung besteht nicht mehr, oder die Rolle ist bereits
  ohne Ende zugewiesen).

**Austritt und Löschen:** Wird die begünstigte Identität mit dem Grund Austritt deaktiviert oder gelöscht, scheitert
jede offene Anfrage zu ihr sofort, ob beantragt oder genehmigt, Zuweisung oder Entzug, mit dem Grund „nicht zuweisbar“.
Er unterscheidet Austritt und Löschen nicht und nennt keinen Grund der Deaktivierung. Beurlaubung und Sicherheitssperre
lassen offene Anfragen bestehen.

**Entfallende Zustimmungen:** Eine schon gegebene Zustimmung entfällt endgültig, wenn die zustimmende Identität in die
Sicherheitssperre wechselt oder wenn die zustimmende Person danach die Vorgesetzte des Begünstigten setzt bzw. die
Verantwortliche seiner Dienstidentität benennt. Eine genehmigte Anfrage wird dann wieder beantragt; ihre Frist läuft
weiter.

Eine gescheiterte Anfrage hat keine Teilwirkung; nach Behebung der Ursache stellen Sie eine neue. Ein vorübergehender
technischer Fehler oder die Sperre des Mandanten lassen eine Anfrage nicht scheitern: Die Ausführung wird nachgeholt.
Steht das Hindernis schon bei der Entscheidung fest, wird die Genehmigung abgewiesen, und die Anfrage bleibt beantragt.

Ob die Provisionierung im Ziel gelungen ist, zeigt nicht der Zustand „ausgeführt“, sondern der Provisionierungsauftrag.

Die **Antragsfrist** stellen Sie je Installation ein: ganze Tage, mindestens einer, in der Voreinstellung 14 Tage. Sie
beginnt mit dem Antrag. Solange der Mandant gesperrt ist, ruht der Verfall; ein während eines Ausfalls fälliger Verfall
wird nachgeholt.

### 3.3 Genehmigen oder ablehnen

- Entscheiden darf nur, wer **beides** erfüllt: Er ist nach der Rolle bestimmt (verantwortlicher Principal oder
  wirksame Vorgesetzte des Begünstigten) **und** die Policy des Mandanten erlaubt ihm das Entscheiden ausdrücklich
  (Berechtigung `access.request.approve`). Ohne Festlegung ist die Entscheidung verweigert. Wenn Sie einen
  Verantwortlichen oder eine Vorgesetzte eintragen, teilen Sie auch die Berechtigung zu.
- Er ist **weder die Person des Antragstellers noch die des Begünstigten** und hat die Vorgesetzte des Begünstigten
  nicht zuletzt gesetzt.
- Über eine Anfrage, die ein Prozess angelegt hat, entscheidet niemand, dessen Handlung ihn ausgelöst hat.
- Verlangt die Rolle zwei Genehmigende, braucht es zwei verschiedene Personen. Bis zur zweiten Zustimmung bleibt die
  Anfrage beantragt.
- Eine Ablehnung braucht eine Begründung. Eine Ablehnung genügt und beendet die Anfrage.
- Ist die Anfrage nur wegen einer Ausnahme der Funktionstrennung zulässig, entscheidet nicht, wer die Ausnahme
  genehmigt hat (Abschnitt 4.3).

Diese Regeln gelten für Zuweisung und Entzug, auch bei Rollen ohne Genehmigungskennzeichen. Ein abgewiesener Versuch,
etwa die Genehmigung der eigenen Anfrage, ändert nichts und steht im Audit. Nach der Genehmigung folgen Zuweisung bzw.
Entzug und Provisionierung ohne weiteren Aufruf.

### 3.4 Wer eine Anfrage lesen darf

- Der Antragsteller liest seine eigene Anfrage ohne weitere Berechtigung.
- Ein Verantwortlicher der Rolle und die wirksame Vorgesetzte des Begünstigten lesen die Anfrage, wenn die Policy ihnen
  das Entscheiden erlaubt (`access.request.approve`). Verantwortung oder Vorgesetztenverhältnis allein genügen nicht.
- Jeder andere braucht die Berechtigung zum Lesen fremder Anfragen (`access.request.read`).

Die Begründungen sieht nur, wer die Anfrage lesen darf. Eine Liste der Anfragen enthält nur die, die der Aufrufer lesen
darf.

### 3.5 Was ohne Anfrage geht und was nicht

**Niemand weist sich selbst eine Rolle direkt zu**, auch nicht einer verantworteten Dienstidentität und auch nicht
ohne Genehmigungskennzeichen (`FOUR_EYES_VIOLATION`). Beantragen Sie die Rolle; eine andere Person genehmigt.

Braucht eine Rolle eine Genehmigung, weist das Framework jede **direkte Zuweisung** ab, auch eine aus dem Regelkatalog.
Wollen Sie eine Rolle durch Regeln zuweisen lassen, heben Sie ihr Genehmigungskennzeichen auf; das ist eine
Rollenänderung mit Freigabe (Abschnitt 2.2). Die Abweisung gilt auch, wenn Ihre Anwendung die Zugriffsanfragen nicht
einbindet.

Ohne Anfrage möglich bleiben der direkte Entzug (soweit die Policy ihn erlaubt), die Entzüge durch den Lebenszyklus
der Identität, durch das Ende einer befristeten Zuweisung und durch die Rezertifizierung sowie das Beenden durch einen
Prozess für Zuweisungen, die ein Prozess desselben Regelpakets angelegt hat. Einer gelöschten oder
ausgetretenen Identität wird keine Rolle zugewiesen; Entzüge bleiben möglich.

Genehmigungsketten über mehrere Stufen, Vertretung und Delegation, Benachrichtigungen sowie die Anbindung externer
Ticket- oder Workflow-Systeme als Genehmigungsort gibt es nicht. Müssen Genehmigende von offenen Anfragen erfahren,
lösen Sie das in Ihrer Anwendung.

## 4. Funktionstrennung mit Ausnahme

### 4.1 Eine Regel festlegen

Eine Funktionstrennungsregel nennt mindestens zwei Rollen des Mandanten, die eine Identität nicht gleichzeitig tragen
soll, und eine Begründung. Ein Konflikt besteht, wenn sich die Gültigkeit zweier genannter Rollen bei einer Identität
überschneidet. Die Regeln gehören zum Regelkatalog: Sie werden wie Regelpakete versioniert, geprüft und freigegeben.

Eine neue oder geänderte Regel **meldet** bestehende Konflikte (abrufbar und im Audit), **entzieht aber nichts**.
Bereinigen Sie die gemeldeten Konflikte selbst: durch Entzug oder durch eine Ausnahme.

### 4.2 Wann geprüft wird

| Zeitpunkt | Bei einem Konflikt ohne gültige Ausnahme |
|---|---|
| Antrag | Die Anfrage entsteht nicht |
| Genehmigung | Die Genehmigung wird abgewiesen, die Anfrage bleibt beantragt |
| Ausführung einer genehmigten Anfrage | Die Anfrage scheitert (Abschnitt 3.2) |
| Direkte Zuweisung | Die Zuweisung entsteht nicht |
| Rezertifizierung | Die Bestätigung wird abgewiesen |

Auch gleichzeitige Zuweisungen unverträglicher Rollen umgehen die Prüfung nicht. Die Abweisung nennt die Regel.

### 4.3 Eine Ausnahme genehmigen

Eine Ausnahme gilt für **genau eine Identität und eine Regel**. Sie trägt eine Begründung und ein Ende, das höchstens
90 Tage nach ihrer Genehmigung liegt; ein späteres Ende wird abgewiesen, nicht gekürzt.

1. Der Antrag auf die zweite Rolle wird wegen des Konflikts abgewiesen.
2. Der Security Officer des Mandanten genehmigt die Ausnahme; die Policy muss es ihm erlauben. Er darf nicht selbst der
   Begünstigte sein.
3. Stellen Sie die Anfrage erneut.
4. Ein verantwortlicher Principal der Rolle mit der Erlaubnis der Policy genehmigt die Anfrage. Er ist **weder derselbe
   Principal noch dieselbe Identität** wie bei der Genehmigung der Ausnahme; das gilt in beiden Reihenfolgen.

Eine Ausnahme läuft mit ihrem Ende automatisch ab. Der Ablauf **meldet** den wieder offenen Konflikt, entzieht aber
keine Zuweisung; eine neue Zuweisung gegen die Regel wird dann wieder abgewiesen. Prüfen Sie deshalb die Meldungen und
entziehen Sie, was nicht bleiben soll.

Regeln auf einzelnen Berechtigungen, Konflikte aus nicht verwalteten Zuordnungen im Ziel und eine Risikobewertung gibt
es nicht.

## 5. Befristete Zuweisungen

Eine Zuweisung kann Beginn und Ende tragen. Sie wirkt ab dem Beginn bis vor das Ende; ohne Beginn wirkt sie ab ihrer
Ausführung. Das Ende liegt nach dem Beginn und in der Zukunft.

- Vor dem Beginn wirkt die Zuweisung nicht und wird nicht provisioniert. Mit dem Beginn wird sie automatisch wirksam.
- Mit dem Ende entzieht das Framework die Zuweisung, provisioniert den Entzug und nennt im Audit den Auslöser „System“.
  Verlangt eine andere wirksame Zuweisung dieselbe Mitgliedschaft im Ziel, bleibt diese bestehen.
- Hat die Rolle eine **Höchstdauer**, braucht jede Zuweisung ein Ende innerhalb dieser Dauer ab ihrem Beginn. Ein
  längerer Wunsch wird abgewiesen, nicht gekürzt.
- Ist das beantragte Ende bei der Genehmigung schon vergangen, wird die Genehmigung abgewiesen; vergeht es zwischen
  Genehmigung und Ausführung, scheitert die Anfrage.

**Verlängern** Sie mit einer neuen Zugriffsanfrage, auch bei Rollen ohne Genehmigungskennzeichen; ein Ende lässt sich
nicht direkt hinausschieben. Wird die Verlängerung vor dem bisherigen Ende ausgeführt, gilt das neue Ende ohne
Unterbrechung; bei einer Höchstdauer darf es höchstens so weit nach der Ausführung liegen. Stellen Sie die Anfrage früh
genug: Das Framework erinnert nicht an den Ablauf und verlängert nicht automatisch.

Fällige Übergänge während eines Ausfalls werden nach dem Wiederanlauf genau einmal nachgeholt. Während der Mandant
gesperrt ist, ruhen sie.

## 6. Rezertifizierung

Mit einer Kampagne lassen Sie bestehende Zuweisungen bis zu einer Frist bestätigen oder entziehen.

### 6.1 Kampagne anlegen und starten

Legen Sie fest:

- den **Umfang**: Rollen oder Identitäten. Gegenstand sind die Zuweisungen dieses Umfangs, die beim Start bestehen;
  später entstehende gehören nicht dazu.
- die **Prüfenden**: benannte Principals, jeder mit zugeordneter Identität der Art `PERSON`, nicht der Anlegende selbst
  (`SELF_APPOINTMENT_REJECTED`). Teilen Sie ihnen **vor dem Anlegen** die Berechtigung `recertification.decide` zu,
  sonst wird die Kampagne abgewiesen. Es zählt die Festlegung Ihrer Policy für diese Person; eine Berechtigung, die
  Ihre Policy erst aus dem Token eines Aufrufs ableitet, genügt hier nicht,
- die **Frist**: ein Zeitpunkt in der Zukunft,
- ob am Fristende nicht entschiedene Zuweisungen **automatisch entzogen** werden. Voreinstellung: nein.

### 6.2 Entscheiden

Ein Prüfender bestätigt oder entzieht jede Zuweisung, wenn er benannt ist und die Policy ihm das erlaubt. Ohne diese
Erlaubnis wird die Entscheidung abgewiesen, und er sieht weder die Kampagne noch ihren Bericht. Die erste Entscheidung
gilt, und niemand bewertet die eigene Zuweisung oder die einer Dienstidentität, die er verantwortet. Der Entzug wirkt
sofort, ohne Zugriffsanfrage, und wird provisioniert. Eine Bestätigung ändert Beginn und Ende der Zuweisung nicht. Steht
ihr ein Funktionstrennungskonflikt ohne gültige Ausnahme entgegen, wird sie abgewiesen: Entziehen Sie, oder holen Sie
zuerst eine Ausnahme ein.

### 6.3 Fristende und Ergebnis

Nicht entschiedene Zuweisungen werden am Fristende als **überfällig** ausgewiesen und an den Security Officer
**eskaliert**: Die Entscheidung liegt dann bei ihm, soweit die Policy es ihm erlaubt, und außer für seine eigenen
Zuweisungen. Ist die Erlaubnis nicht zugeteilt, bleiben die Zuweisungen überfällig. Die Eskalation ist ein Ereignis
und im Bericht abrufbar; eine Nachricht an Personen versendet das Framework nicht. Haben Sie den automatischen Entzug
festgelegt, wird stattdessen entzogen, mit dem Auslöser „System“.

Der Bericht der Kampagne nennt je Zuweisung: bestätigt, entzogen, überfällig oder **entfallen** (die Zuweisung endete
während der Kampagne anderweitig), jeweils mit Principal oder „System“ und Zeitpunkt. Kampagne und Bericht lesen
Prüfende und der Security Officer mit ihrer Berechtigung zum Entscheiden, andere mit der Berechtigung zum Lesen
(`recertification.read`).

Wiederkehrende Kampagnen, Erinnerungen, Vertretung der Prüfenden und die Rezertifizierung von Rollendefinitionen oder
nicht verwalteten Konten gibt es nicht. Wiederholen Sie eine Prüfung, indem Sie eine neue Kampagne anlegen.

## 7. Berechtigungsberichte

Der Berechtigungsbericht beantwortet, wer welche Rolle hat, seit wann, bis wann und warum. Rufen Sie ihn **nach
Identität** oder **nach Rolle** ab und exportieren Sie ihn maschinenlesbar. Je Zuweisung nennt er:

- Identität und ihre Art (bei einer Dienstidentität die Verantwortliche), Rolle, Beginn und, soweit festgelegt, Ende;
  noch nicht begonnene Zuweisungen sind als solche ausgewiesen,
- die Herkunft: Zugriffsanfrage mit Genehmigung oder direkte Zuweisung (mit dem Principal bzw. der Version des
  Regelkatalogs),
- eine Ausnahme der Funktionstrennung, soweit vorhanden,
- die letzte Rezertifizierung, soweit vorhanden.

Gut zu wissen:

- Rechte, die das Berechtigungsmodell aus Beziehungen oder Bedingungen ableitet, stehen nicht im Bericht und
  unterliegen weder Funktionstrennung noch Rezertifizierung. Fragen Sie sie mit den
  [Berechtigungsabfragen](autorisierung-einrichten.md#6-berechtigungen-prüfen-und-erklären) ab.
- Abruf und Export brauchen eine Berechtigung und enthalten nur Daten des Mandanten des Aufrufs.
- Eine Identität oder Rolle ohne Zuweisung ergibt einen leeren Bericht, keinen Fehler.
- Pseudonymisierte Attribute erscheinen als Pseudonym, auch für Prüfende einer Kampagne. Klartext liefert nur die
  Rückführung mit ihren eigenen Regeln.
- Der Bericht zeigt den Stand zum Zeitpunkt des Abrufs. Brauchen Sie den Stand eines Stichtags, bewahren Sie den
  Export dieses Tages selbst auf. Er enthält personenbezogene Daten; schützen Sie ihn entsprechend.
- Berichte zu zurückliegenden Stichtagen, Kennzahlen, den Abgleich mit dem Zielbestand und zeitgesteuerten Versand gibt
  es nicht.

## 8. Active Directory als Ziel

Active Directory ist ein Provisionierungsziel mit eigenem Connector (`open-iam-connector-active-directory`), getrennt
vom Ziel für ein LDAP-Verzeichnis. Wie alle Adapter ist seine Nutzung optional.

**Wogegen der Connector geprüft wird:** Die Release-Läufe prüfen ihn gegen Samba 4 als
Active-Directory-Domänencontroller, nicht gegen Microsoft Active Directory. Prüfen Sie ihn vor dem Einsatz gegen Ihr
Active Directory, besonders das Anlegen deaktivierter Konten, die Reaktivierung und die Gruppenmitgliedschaften.

### 8.1 Was der Connector verwaltet

- **Benutzer:** anlegen, ändern, deaktivieren, reaktivieren und löschen. Gelöscht wird nur, wenn der Sollzustand es
  verlangt und die Abbildung des Ziels es zulässt; beim Austritt einer Identität wird zunächst deaktiviert.
- **Gruppenmitgliedschaften:** verwaltete Benutzer in **vorhandenen** Gruppen zuordnen und daraus entfernen. Gruppen
  legt, ändert und löscht der Connector nicht.

### 8.2 Neue Konten sind deaktiviert

**Das Framework setzt kein Passwort.** Ein neues Konto legt es **deaktiviert** an. Passwort und erstes Aktivieren
übernimmt der Betrieb Ihres Active Directory. Richten Sie dafür vor der ersten Zuweisung einen Ablauf ein, sonst kann
sich der neue Benutzer nicht anmelden, auch wenn der Provisionierungsauftrag erfolgreich war.

Solange das Framework ein neu angelegtes Konto nicht selbst deaktiviert hat, verlangt sein Sollzustand weder aktiv noch
deaktiviert. Ihr erstes Aktivieren gilt deshalb nicht als Abweichung (Drift), und kein Auftrag nimmt es zurück.

Späteres Deaktivieren und Reaktivieren nach dem Lebenszyklus der Identität (Austritt, Beurlaubung,
Sicherheitssperre, Rückkehr) führt wieder das Framework aus. Lehnt das Verzeichnis eine Reaktivierung ab, etwa weil das
Konto nie ein Passwort erhalten hat, endet der Auftrag im dauerhaften Fehler. Setzen Sie dann im Verzeichnis ein
Passwort und entscheiden Sie über den Auftrag von Hand (Wiederaufnahme oder Verwerfen).

### 8.3 Das Ziel einrichten

1. Binden Sie den Connector ein. Adressen und Verweise auf Zugangsdaten übergibt der Betreiber als
   [Betreiberbindung](ziele-und-quellen.md#2-betreiberbindungen-und-übrige-connector-konfiguration). Konfiguration,
   Abbildung, Geltungsbereich und Positivliste gehören genau einem Mandanten.
2. Legen Sie in der Abbildung den **Geltungsbereich** fest: einen Teilbaum einer Domäne (die Suchbasis).
3. Tragen Sie in die **Positivliste** nur die Gruppen ein, denen das Framework Benutzer zuordnen darf, nie
   Administratorengruppen. Die Abbildung wirkt erst mit der [Freigabe durch eine zweite
   Person](ziele-und-quellen.md#3-ein-ziel-einrichten-und-ändern).
4. Richten Sie die **Transportabsicherung** der LDAP-Verbindung ein. Ohne sie wird keine Verbindung aufgebaut und werden
   keine Zugangsdaten übertragen ([TLS-Verbindungen betreiben](betrieb-transportabsicherung.md)).
5. Begrenzen Sie im Verzeichnis die Rechte der technischen Identität des Connectors auf diesen Teilbaum und diese
   Gruppen. Die Prüfung im Framework ersetzt diese Begrenzung nicht.
6. Stellen Sie die Zugangsdaten über Ihren `SecretProvider` bereit; den Verweis darauf trägt die Betreiberbindung.

Aufträge, die über den Geltungsbereich oder die Positivliste hinausgehen oder ein nicht verwaltetes Objekt ändern
würden, enden ohne Wirkung im dauerhaften Fehler. Nicht verwaltete Benutzer und Zuordnungen bleiben unverändert.
Fehlerstatus, Quarantäne und manuelle Entscheidung verhalten sich wie bei jedem Ziel.

Die Überwachung von Änderungen im Verzeichnis, die Härtung gegen Angriffe, Passwortvergabe und -synchronisation sowie
die Verwaltung von Domänen, Vertrauensstellungen und Richtlinien bleiben beim Betrieb Ihres Active Directory. Entra ID
ist ein anderes Ziel.

## 9. Organisation, datierte Übergänge und Dienstidentitäten

### 9.1 Organisation und Vorgesetzte

Mit dem `OrganisationPort` pflegen Sie Einheiten als Bäume, die Zugehörigkeit und die Vorgesetzte einer Identität
(`organisation.manage`). Zyklen werden abgewiesen. Niemand setzt die Vorgesetzte der eigenen Person. Eine Einheit mit
Identitäten oder Untereinheiten lässt sich nicht löschen. Verlangt eine Rolle die Vorgesetzte, prüfen Sie vorab, welche
Identitäten keine wirksame haben (`identitiesWithoutManager`).

### 9.2 Eintritt, Austritt und Wiedereintritt datieren

- Eine neue Identität mit künftigem Eintrittsdatum wartet (`PLANNED`): ohne Konten; Zuweisungen und Anfragen sind
  möglich und wirken ab dem Eintritt.
- Das Austrittsdatum ist der letzte Tag. Unter einer Sicherheitssperre wird der Austritt nur als fällig ausgewiesen.
- Ausgetretene können ein Wiedereintrittsdatum erhalten; entzogene Zuweisungen kehren nicht zurück.
- Alle Daten gelten in der Zeitzone der Installation. Niemand setzt Daten der eigenen Person.

Ein zeitgesteuerter Übergang braucht beim Eintreten keine Erlaubnis mehr; geprüft wurde beim Setzen. Soll er nicht
stattfinden, entfernen Sie das Datum.

### 9.3 Dienstidentitäten

Eine Dienstidentität (`SERVICE`) braucht bei der Anlage eine aktive verantwortliche Person. Fällt diese weg, etwa durch
Austritt oder Sperre, erhält die Dienstidentität keine neuen Zuweisungen; sie wird nicht selbsttätig deaktiviert.
Beobachten Sie die Wegfälle und benennen Sie neu. Eine Dienstidentität trifft keine entscheidende Handlung und gilt als
dieselbe Person wie ihre Verantwortliche. Nur Rollen, die `SERVICE` zulassen, sind für sie zuweisbar.

### 9.4 Beziehungen nach einem Austritt

Mit dem Austritt enden die Zuweisungen, und Beziehungen der Identität, etwa Vorgesetztenverhältnis, Einheit oder
Verantwortung für eine Rolle, **ruhen**: Aus ihnen folgt nichts Gewährendes, Verbote wirken weiter. Sie ruhen auch nach
einer Rückkehr und nach erneutem Anlegen, bis eine unbeteiligte Person sie bestätigt (`identity.dormancy.confirm`).
Eine Verantwortung für eine Dienstidentität bestätigen Sie durch erneutes Benennen.

## 10. Fehlerbilder

Die Tabelle nennt das Verhalten. Jede Abweisung trägt eine eindeutige Fehlerkennung und ändert nichts.

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| Eine Rollenänderung wirkt nicht | Die Freigabe durch einen zweiten Principal fehlt | Freigabe einholen (Abschnitt 2.2) |
| Eine zweite Änderung derselben Rolle wird abgewiesen | Eine Änderung ist noch offen | Die offene Änderung freigeben, ablehnen oder zurückziehen |
| Eine Freigabe wird abgewiesen | Ändernder und Freigebender sind dieselbe Person, der Freigebende trägt die Rolle oder hat sie angefragt, die Änderung bringt einem der beiden etwas, die Berechtigung fehlt oder die Änderung passt nicht mehr zum Bestand | Andere Person wählen; Hindernis beseitigen (Abschnitt 2.2) |
| Eine direkte Zuweisung wird abgewiesen | Die Rolle braucht eine Genehmigung, oder die Identität gehört zur eigenen Person | Zugriffsanfrage stellen (Abschnitt 3) |
| Eine Anfrage wird mit `MANAGER_MISSING` abgewiesen | Der Begünstigte hat keine wirksame Vorgesetzte | Vorgesetzte setzen bzw. bestätigen (Abschnitt 9) |
| Ein Verantwortlicher kann eine Anfrage nicht lesen | Die Policy erlaubt ihm das Entscheiden nicht | Policy ergänzen (Abschnitt 3.4) |
| Eine Kampagne wird beim Anlegen abgewiesen | Unter anderem: Einem benannten Prüfenden erlaubt die Policy das Entscheiden nicht | Policy ergänzen, dann erneut anlegen (Abschnitt 6.1) |
| Ein Prüfender oder der Security Officer kann nicht entscheiden oder den Bericht nicht lesen | Die Berechtigung fehlt, auch wenn er benannt ist oder die Rolle trägt | Policy ergänzen (Abschnitt 6) |
| Eine Genehmigung wird abgewiesen | Der Principal gehört zur Person des Antragstellers oder Begünstigten, ist nicht bestimmt, die Policy erlaubt ihm das Entscheiden nicht, oder ihm ist keine Identität zugeordnet | Andere Person wählen; Policy ergänzen; [Principal zuordnen](autorisierung-einrichten.md#2-einem-principal-eine-identität-zuordnen) |
| Antrag oder Genehmigung wird mit Nennung einer Regel abgewiesen | Funktionstrennungskonflikt | Eine der Rollen entziehen oder eine Ausnahme genehmigen lassen (Abschnitt 4.3) |
| Eine Zuweisung ohne oder mit zu spätem Ende wird abgewiesen | Die Rolle hat eine Höchstdauer | Ende innerhalb der Höchstdauer angeben (Abschnitt 5) |
| Eine Anfrage ist gescheitert | Nach der Genehmigung ist ein Hindernis entstanden, oder der Begünstigte ist ausgetreten oder gelöscht (Abschnitt 3.2) | Grund an der Anfrage lesen, Ursache beheben, neu beantragen |
| Eine Rolle lässt sich nicht löschen | Zuweisungen, offene Anfragen oder eine Funktionstrennungsregel nennen sie | Diese zuerst abräumen |
| Ein neuer Benutzer kann sich im Active Directory nicht anmelden | Das Konto ist deaktiviert angelegt | Passwort setzen und aktivieren (Abschnitt 8.2) |
| Der Auftrag zur Reaktivierung endet im dauerhaften Fehler | Das Verzeichnis lehnt ab, etwa ohne Passwort | Passwort setzen, dann den Auftrag wieder aufnehmen |

## 11. Weiterlesen

- [Autorisierung einrichten](autorisierung-einrichten.md): Principals, Berechtigungsmodell und eigene Vorteile.
- [Ziele und Quellen](ziele-und-quellen.md): Zielkonfiguration, vorhandene Konten und führende Quellen.
- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md): Ports, Driving Adapter und Mandantenkontext.
- [Mandanten verwalten](mandanten-verwalten.md): was beim Sperren eines Mandanten ruht.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zu den Zielsystemen und Secrets.

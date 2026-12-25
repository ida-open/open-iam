# Zielsysteme und führende Quellen einrichten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Zielsysteme und Quellen pflegt, und für den Betreiber, der
Adressen und Zugangsdaten festlegt. Siehe [Wer was festlegt](#nachschlagen-wer-was-festlegt).

## Betreiberbindungen übergeben

**Wann:** nach jeder Initialisierung, bei jeder Änderung und nach einem Restore. **Wer:** der Betreiber.

Eine Bindung legt für ein Ziel fest, wohin und womit ein Connector arbeitet, für eine Quelle, was gelesen wird: eine
Datei oder ein System.
Die Konfiguration eines Mandanten nennt nur ihre Kennung, nie ein Secret.

**Voraussetzungen:** Der [Auslöser ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern).

1. Stellen Sie je Mandant die vollständige Liste zusammen. Binden Sie jeden Verweis auf ein Secret, jede
   Workload-Identität und jeden Dateipfad in höchstens einem Mandanten.
2. Übergeben Sie sie mit `OperatorBindingPort.apply`.
3. Eine Bindung, die entfallen soll, nennen Sie ausdrücklich als entfernt; nur weglassen macht die Übergabe ungültig.
   Bei einer Zielbindung ist das [das Entfernen des Ziels](#ein-ziel-entfernen).
4. Nennen Sie in `changedBy`, wer handelt: Aussteller (`issuer`) und Kennung der Person (`principalId`). Pflicht ist
   die Angabe, wenn die Übergabe ein Ziel entfernt.

**Wen das Audit nennt:** die Person aus `changedBy`, auch bei einer abgewiesenen Übergabe. Fehlt die Angabe, steht dort
das System (`system`, `operator-binding`). Dasselbe gilt für eine Angabe, die niemanden nennt: Aussteller oder Person
ist leer, besteht nur aus Leerraum oder enthält unzulässige Zeichen, oder der Aussteller ist `system`. Eine solche
Angabe meldet das Framework je Übergabe mit einem Logeintrag `WARN`, der `changedBy` und den Mandanten nennt,
nicht aber den übergebenen Wert. Korrigieren Sie sie in Ihrem Auslöser.

**Erfolg:** Die Übergabe wird angenommen; geänderte Stände erfasst das Audit (`OPERATOR_BINDING_CHANGE`). Eine
Zielbindung kann außerdem die [Erklärung zur Eindeutigkeit](#eindeutige-benutzer-und-entities-erklären) tragen.

**Für das Entfernen von Verweisen (LDAP, optional):** Nennen Sie in der Zielbindung zusätzlich beides:

- `referenceSecretRefs`, die Verweise auf die Zugangsdaten eines eigenen Kontos. Keiner davon darf auch unter
  `secretRefs` stehen.
- in `settings` die Einträge `referenceSearchBaseDns` und `referenceAccountBaseDns` (zusammen `referenceScope`), je
  wenigstens ein DN und kein leerer Eintrag: wo dieser Mandant an diesem Ziel Verweise suchen und entfernen darf und wo
  seine Konten liegen. Jeder DN gilt mit allem darunter. Ohne vollständige Angabe wirken die Funktionen nicht; die
  Übergabe selbst prüft sie nicht, erst der Aufruf (`CONNECTOR_CONFIGURATION_INVALID`).

Nennen Sie in `referenceSearchBaseDns` die Teilbäume des Mandanten und eine Gruppe außerhalb allein dann, wenn er dort
aufräumen soll, möglichst als einzelnen DN der Gruppe. In `referenceAccountBaseDns` gehören allein Teilbäume mit Konten
dieses Mandanten.

**Überschneidungen zwischen Mandanten:** In einer Gruppe, die Sie für mehrere nennen oder in der Konten mehrerer stehen,
kann jeder von ihnen Verweise nach Namen entfernen, auch die der anderen. Verweise nach DN entfernt er allein auf DN
unter seinen eigenen Konto-Basen; überschneiden sich auch diese, schützt nichts. Das Framework weist Sie bei der
Übergabe darauf hin, verhindert es aber nicht: Zwei Zielbindungen verschiedener Mandanten, die denselben Namen der
Gegenstelle in `endpoints` führen (Groß- und Kleinschreibung gilt gleich, Schema und Port zählen nicht), überschneiden
sich, wenn eine Such-Basis der einen mit einer Such-Basis der anderen oder eine Konto-Basis mit einer Konto-Basis
überlappt, also gleich ist oder die eine unter der anderen liegt. Die Übergabe wird angenommen; sobald sie
übernommen ist, schreibt das Framework für jede betroffene Zielbindung, auch die des anderen Mandanten, einen
Logeintrag `WARN` mit `bindingId`, `targetId` und `kind` (`SEARCH` oder `ACCOUNT`), ohne Basen und ohne den anderen
Mandanten; eine abgewiesene Übergabe schreibt keinen. Sie lesen ihn im Log der Installation.
`find` und `remove` arbeiten unverändert: Sie weisen wegen einer Überschneidung nichts ab, und der Hinweis erreicht
keinen Principal. Wollen Sie die Überschneidung nicht, ändern Sie die Basen mit einer Übergabe. Nicht erkannt wird
dasselbe Verzeichnis unter verschiedenen Namen der Gegenstelle (Alias, Lastverteiler, Replikat); nennen zwei Bindungen
denselben Namen für verschiedene Verzeichnisse, melden sie eine Überschneidung, die keine ist.

**Wenn es scheitert:** `OPERATOR_BINDING_INVALID` oder, wenn die Übergabe ein Ziel ohne Handelnden entfernt,
`OPERATOR_BINDING_ACTOR_MISSING` (nichts wird übernommen). Ohne übernommene Bindung scheitern Quellenläufe
(`SOURCE_UNAVAILABLE`), und Aufträge warten. Eine Verbindung zu einer Adresse außerhalb der Bindung wird
nicht aufgebaut (`BINDING_VIOLATION`).

**Keine zweite Person prüft Bindungen und die übrige Connector-Konfiguration:** Wer sie festlegt, kann **allein**
ändern, wo und womit ein Auftrag wirkt, etwa die Adressen eines Ziels oder einen Kubernetes-Connector von
Namespace-Bindungen auf clusterweit stellen. Regeln Sie diese Änderungen in Ihrem Betrieb und
[begrenzen Sie die Rechte im Ziel](betrieb-rechte-im-ziel.md) (Pflicht).

## Eindeutige Benutzer und Entities erklären

**Wann:** wenn in einem Kubernetes-Ziel jeder Benutzername bzw. in einem Vault-Ziel jede Entity genau einer Person oder
einem Programm gehört und Rollen mit Rechten dort deshalb ohne Genehmigung zugewiesen werden sollen. **Wer:** der
Betreiber; ein Mandant kann die Erklärung weder abgeben noch ändern.

> **Das Framework prüft die Erklärung nicht.** Ohne sie braucht jede Rolle mit Rechten in einem solchen Ziel eine
> [Genehmigung](#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben). Trifft die Erklärung nicht zu, kann,
> wer zuweisen darf und einen Namen oder eine Entity mitnutzt, sich allein Rechte geben.

**Voraussetzungen:** Sie haben die Anmeldung des Clusters bzw. die Aliasse der Entities geprüft, auch Zertifikate,
Tokens und weitere Anmeldeverfahren; der
[Auslöser ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern).

1. Ergänzen Sie in der Zielbindung `singleHolder` mit `objectClass` `User` (`adapterType` `kubernetes`) bzw. `entity`
   (`adapterType` `vault`) und `justification`: einem Verweis auf Ihre Entscheidung aus 1 bis 128 Buchstaben, Ziffern
   und den Zeichen `. _ : / -`, kein Freitext. Für Gruppen, Rollen und Dienstkonten gibt es keine Erklärung.
2. [Übergeben Sie die Bindungen](#betreiberbindungen-übergeben), auch nach jeder Initialisierung und einem Restore.
3. **Zurücknehmen:** Übergeben Sie die Bindung ohne `singleHolder`.

**Erfolg:** Das Audit führt die Erklärung bzw. ihre Rücknahme (`OPERATOR_BINDING_CHANGE`), jede Übergabe mit Erklärung
schreibt eine Warnung ins Log, und Rollen ohne Genehmigungskennzeichen mit Rechten allein dort lassen sich direkt, aus
Regeln und aus Prozessen zuweisen.

**Wenn es scheitert:** `OPERATOR_BINDING_INVALID` (andere Klasse, anderer Adaptertyp oder Verweis fehlt bzw. ist
ungültig). `ROLE_APPROVAL_REQUIRED` trotz Erklärung: Die Rolle trägt ein Genehmigungskennzeichen, gibt auch in einem
anderen Ziel Rechte, die eine Genehmigung verlangen, oder nach einem Restore fehlt noch die Übergabe.

**Grenzen:** Nach der Rücknahme braucht jede neue Zuweisung eine Genehmigung; **bestehende Zuweisungen bleiben und
wirken weiter.** Entziehen Sie sie und lassen Sie sie beantragen: Solange sie bestehen, scheitern die Freigabe der
Abbildung dieses Ziels und Rollenänderungen, die sie erfassen (`ROLE_APPROVAL_REQUIRED`).

## Ein Ziel einrichten und ändern

**Wann:** vor dem ersten Auftrag und bei jeder Änderung. Ohne freigegebene Abbildung entstehen keine Aufträge und keine
Drift-Prüfung, und eine Bestandsaufnahme wird abgewiesen. **Mit der Freigabe entstehen sofort Aufträge:** Alles, was
sie brauchen, steht deshalb vorher.

1. Entwerfen Sie die vollständige Abbildung ([Schema](#nachschlagen-schema-der-abbildung)) mit Geltungsbereich,
   Positivliste und [Eigentumsnachweis](#den-eigentumsnachweis-wählen), noch ohne sie vorzulegen.
2. Binden Sie den Connector ein, nehmen Sie das Ziel in die
   [Zielkonfiguration der Komposition](komposition.md#zielsysteme-in-die-komposition-aufnehmen) auf, stellen Sie die
   Zugangsdaten über den `SecretProvider` bereit und lassen Sie den Betreiber die
   [Betreiberbindung übergeben](#betreiberbindungen-übergeben).
3. Klären Sie die [Transportabsicherung](betrieb-transportabsicherung.md), auch eine nötige Abweichung.
4. Der Betreiber [begrenzt die Rechte im Ziel](betrieb-rechte-im-ziel.md) passend zur entworfenen Positivliste.
5. Eine Person legt die Abbildung vor (`proposeMapping`, `provisioning.mapping.change`).
6. Eine andere Person prüft den Inhalt und gibt genau ihn frei (`approve`, `provisioning.mapping.approve`) oder lehnt
   ab (`reject`). Der Vorlegende kann zurückziehen (`withdraw`). Freigeschaltete Felder nennt die offene Änderung unter
   `releasedFields`: Prüfen Sie jedes.

**Erfolg:** Die Änderung ist `APPLIED`, der Stand wirksam.
**Wirkung:** Der Sollzustand aller betroffenen Identitäten folgt dem neuen Stand: Es entstehen Aufträge, die Konten
anlegen, ändern, Zuordnungen setzen oder entziehen. Bereits vorhandene Aufträge behalten ihre Abbildung.

**Wenn es scheitert:** `CONNECTOR_CONFIGURATION_INVALID` (etwa fehlender Eigentumsnachweis, unbekanntes Feld, ein
[gesperrtes Feld](#nachschlagen-gesperrte-felder-je-ziel), bei Vault eine Gruppe ohne das Namenspräfix, bei
SCIM, LDAP und Active Directory Identitäten auf einer Gruppenklasse oder ein
[Wechsel der Objektklasse](#die-objektklasse-der-identitäten-wechseln) bei vorhandenen Konten),
`TARGET_CHANGE_PENDING` (je Ziel ist höchstens
eine Änderung offen, über Abbildung und Erstübernahme), `TARGET_CHANGE_STATE_INVALID` (nicht offen, oder der zugrunde
liegende Stand ist überholt), `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `OBJECT_VERSION_CONFLICT`,
`ACCESS_DENIED`, `ROLE_APPROVAL_REQUIRED` bei der Freigabe ([Rechte an Gruppen, Rollen und
Dienstkonten](#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben), [Rechte für
Programme](#einem-programm-rechte-in-keycloak-geben)). **Freigabesperre:** `ACCESS_DENIED` auch,
solange die vorlegende Person unter Sicherheitssperre steht oder ausgetreten ist; ablehnen und zurückziehen geht.

**Grenzen:** Das Framework weist allein die [gesperrten Felder](#nachschlagen-gesperrte-felder-je-ziel) ab.
Weitere Felder, aus denen ein Zielsystem oder ein nachgelagerter Dienst Rechte ableitet, etwa eigene Attribute oder
Spalten Ihrer Anwendungstabellen, erkennt es nicht. Prüfen Sie vor der Freigabe, welche Attribute die Abbildung
schreibt. Prüfen Sie auch,
[was das Ziel beim Ersetzen mit nicht gesendeten Feldern tut](#nachschlagen-nicht-gesendete-felder-beim-entzug).

**Hinweis:** Vorlegende und freigebende Person werden nicht auf eigene Vorteile geprüft; sie stehen gemeinsam dafür ein.
Ohne Identitätsverwaltung vergleicht das Framework nur Principals: Eine Person mit zwei Principals ändert dann allein.
Mit Identitätsverwaltung erkennt es dieselbe Person nur über die
[Zuordnung der Principals](autorisierung-einrichten.md#principals-identitäten-zuordnen): Zwei Identitäten
oder nicht zugeordnete Principals eines Menschen legen vor und geben frei.

**Betreiberpflicht (neues Abgleichsmerkmal):** Ein Attribut ist erst mit der freigegebenen Abbildung als
Abgleichsmerkmal geschützt. Ein Wert, den jemand vorher an der eigenen Identität gesetzt hat, gilt weiter und trifft
danach jedes Konto des Ziels, das ihm gleicht. Macht eine Abbildung ein Attribut erstmals zum Abgleichsmerkmal, prüfen
Sie vor der Freigabe, wer es bisher setzen durfte, und geben Sie es
[nicht zur Selbstpflege frei](autorisierung-einrichten.md#festlegen-welche-attribute-niemand-selbst-pflegt); lesen
Sie die vorhandenen Werte durch, besonders bei eingeschalteter
[Erstübernahme](#die-automatische-erstübernahme-ein--oder-ausschalten).

## Ein gesperrtes Feld freischalten

**Wann:** wenn Sie ein [freischaltbares Feld](#nachschlagen-gesperrte-felder-je-ziel) aus Stammdaten pflegen wollen,
etwa `emailVerified` oder `orgUnitPath`.

> **Ein solches Feld kann Rechte oder eine Anmeldung außerhalb der Positivliste geben.** Wer das Quellattribut ändern
> darf, ändert dann auch diese Wirkung im Ziel. Klären Sie das vor der Freigabe und beschränken Sie das Ändern des
> Quellattributs.

**Voraussetzungen:** wie beim [Ändern eines Ziels](#ein-ziel-einrichten-und-ändern); die technische Identität darf das
Feld im Ziel schreiben.

1. Nennen Sie in der `ObjectMapping` das Feld unter `releasedFields` und unter `attributes`.
2. Legen Sie die Abbildung vor. Die offene Änderung führt unter `releasedFields` jedes freigeschaltete Feld und mit
   `added`, ob es neu ist.
3. Eine andere Person prüft jedes davon und gibt frei oder lehnt ab.

**Erfolg:** Die Änderung ist `APPLIED`; das Audit der Änderung (`MAPPING_CHANGE`) nennt die freigeschalteten Felder, und
die folgenden Aufträge schreiben das Feld.

**Wenn es scheitert:** `CONNECTOR_CONFIGURATION_INVALID`, wenn das Feld fest gesperrt oder nicht freischaltbar ist.

**Einen Wert zurücknehmen:** Ändern oder leeren Sie das Quellattribut. Der Auftrag entfernt den bisherigen Wert wie
einen Entzug, auch wenn ein anderer Teil des Auftrags abgewiesen wird oder die Rückführung eines anderen Attributs
verweigert ist. Den neuen Wert schreibt er erst, wenn alle Entzüge gelungen sind; weist das Framework einen Teil des
Auftrags schon vor dem Aufruf ab, schreibt er ihn nicht. Führt das Feld mehrere Werte, gilt das je Wert, und er entfernt
auch Werte, die ein anderer im Ziel ergänzt hat. Abgleichsmerkmal und Kennzeichen entfernt er nie. Bei AWS IAM braucht
die technische Identität zum Entfernen von Tags `iam:UntagUser`.

- **Pflichtattribute** (etwa `uidNumber` an Einträgen der Klasse `posixAccount`) lassen sich nicht allein entfernen. Der
  Connector ersetzt sie in einem Schritt nach den übrigen Entzügen. Gelingt ein anderer Entzug nicht oder weist das
  Framework einen Teil vor dem Aufruf ab, **bleibt der bisherige Wert**; im zweiten Fall steht der Auftrag mit dem Code
  dieser Abweisung.
- **Einschränkende Felder** (`sambaUserWorkstations`, `userWorkstations`, `msDS-SupportedEncryptionTypes`,
  `orgUnitPath`, `path`) ändert und leert er erst, wenn alle Entzüge gelungen sind, und nicht, wenn das Framework einen
  Teil vor dem Aufruf abweist: Ohne ihren Wert wäre mehr erlaubt.
- Bei anderen Feldern prüfen Sie vor der Freigabe, ob Ihr Ziel gerade ohne den Wert mehr erlaubt, etwa durch eine
  Regel, die auf das Fehlen eines Tags abstellt.
- Kann das Framework den neuen Inhalt nicht bestimmen (unbestimmter berechneter Wert, nicht rückführbares oder gerade
  nicht auflösbares Pseudonym), bleibt das Feld unverändert. Eine verweigerte Rückführung hält das Entfernen nicht auf.

**Die Freischaltung zurücknehmen:** Legen Sie eine Abbildung ohne den Eintrag und ohne das Attribut vor. Den Wert im
Ziel ändert das nicht; berichtigen Sie ihn dort.

## Neuen LDAP-Einträgen Hilfsklassen mitgeben

**Wann:** wenn Einträge, die das Framework in einem LDAP-Ziel anlegt, Felder einer zusätzlichen Klasse tragen sollen,
etwa `uidNumber` und `gidNumber` (`posixAccount`) oder `sshPublicKey` (`ldapPublicKey`).

> **Eine Hilfsklasse und ihre Felder können Anmeldung und Rechte in Diensten geben, die das Verzeichnis lesen.** Wer
> das Quellattribut ändern darf, bestimmt den Wert, etwa `uidNumber` 0; das Framework prüft den Wert nicht. Klären Sie
> das vor der Freigabe und beschränken Sie das Ändern des Quellattributs.

**Voraussetzungen:** wie beim [Ändern eines Ziels](#ein-ziel-einrichten-und-ändern); das Verzeichnis führt die Klassen
und ihre Felder (Schema), und die technische Identität darf `objectClass` im Teilbaum der Benutzer schreiben
([Rechte im Ziel](betrieb-rechte-im-ziel.md)).

1. Nennen Sie in der `ObjectMapping` der Identitäten (Klasse `inetOrgPerson`) unter `auxiliaryClasses` die Klassen
   der Tabelle unten.
2. Nennen Sie unter `releasedFields` jede Klasse als `objectClass:<Name>` und jedes Feld der Klasse, das die
   [Tabelle der freischaltbaren Felder](#nachschlagen-gesperrte-felder-je-ziel) führt. Nennen Sie unter `attributes`
   (oder als `namingAttribute` bzw. Abgleichsmerkmal) die Felder der Tabelle.
3. Legen Sie die Abbildung vor. Die offene Änderung führt `objectClass:<Name>` unter `releasedFields`, wie ein
   freigeschaltetes Feld. Eine andere Person prüft jedes davon und gibt frei oder lehnt ab.

| Hilfsklasse | Felder, die die Abbildung nennt |
|---|---|
| `posixAccount` | `uid`, `uidNumber`, `gidNumber`, `homeDirectory` (`loginShell` darf dazukommen) |
| `ldapPublicKey` | `uid`, `sshPublicKey` |

Andere Klassen gibt es nicht, auch nicht mit Freischaltung: `shadowAccount`, `sambaSamAccount`, `krbPrincipalAux`,
`simpleSecurityObject` und `extensibleObject` sind ebenso gesperrt wie jede Klasse, die Zustand, Anmeldung oder
Mitgliedschaft steuert. Einen Namen als OID nimmt das Framework nicht an. Wer eine weitere Klasse braucht, braucht eine
Erweiterung des Frameworks.

**Erfolg:** Die Änderung ist `APPLIED`. Einträge, die danach entstehen, tragen `inetOrgPerson` und die genannten Klassen
sowie die Werte der Felder.

**Vorhandene Einträge:** Die Hilfsklassen gelten nur für Einträge, die das Framework neu anlegt. Einem Eintrag, der vor
dem Ziel bestand, übernommen wurde oder früher unter einer anderen Abbildung entstand, fügt das Framework keine Klasse
hinzu, es entfernt keine, und es vergleicht `objectClass` nie. Schreibt ein Auftrag ein Feld der Klasse an einen
solchen Eintrag, lehnt das Verzeichnis es ab: Der Auftrag endet `QUARANTINED` mit `OPERATION_REJECTED`, die Klassen
bleiben. Die Klasse fügen Sie im Verzeichnis selbst hinzu.

**Wenn es scheitert:**

- `CONNECTOR_CONFIGURATION_INVALID` beim Vorlegen und Freigeben, mit dem Feldpfad: eine Klasse außerhalb der Tabelle,
  eine doppelte oder als OID genannte Klasse, eine Klasse ohne `objectClass:<Name>` in `releasedFields` oder ein solcher
  Eintrag ohne die Klasse, ein Feld der Tabelle fehlt, `auxiliaryClasses` an `groupOfNames` oder an einem anderen Ziel,
  `objectClass` als Attribut, Abgleichsmerkmal oder Kennzeichen.
- `OPERATION_REJECTED`: Das Verzeichnis kennt eine Klasse nicht oder verlangt ein Feld, das die Abbildung nicht liefert.
  Es entsteht kein Eintrag.
- `MAPPING_VIOLATION`: Eine wirksame Abbildung nennt eine Klasse, die ein neueres Release nicht mehr zulässt. Aufträge
  zum Anlegen enden ohne Eintrag, Änderungen laufen, bis eine neue Abbildung freigegeben ist.

**Die Hilfsklasse zurücknehmen:** Legen Sie eine Abbildung ohne die Klasse, ohne den Eintrag in `releasedFields` und
ohne ihre Felder vor. Bestehende Einträge behalten Klasse und Werte; berichtigen Sie sie im Verzeichnis.

## Die Objektklasse der Identitäten wechseln

**Wann:** wenn Identitäten in einem Ziel auf eine andere Klasse abgebildet werden sollen als bisher, etwa Benutzer
statt Gruppen.

Das geht **nicht am selben Ziel**, solange es für Identitäten verwaltete Konten, offene Zuordnungen oder nicht
abgeschlossene Aufträge führt, auch nicht nach dem Entfernen und erneuten Binden: Vorlegen und Freigeben werden mit
`CONNECTOR_CONFIGURATION_INVALID` abgewiesen.

1. [Richten Sie ein weiteres Ziel ein](#ein-ziel-einrichten-und-ändern), mit der neuen Klasse.
2. Entziehen Sie, was im bisherigen Ziel nicht bestehen bleiben darf, bevor Sie es entfernen.

**Erfolg:** Die Abbildung des neuen Ziels ist `APPLIED`.

## Ein Ziel entfernen

**Anlass:** Ein Zielsystem soll nicht mehr versorgt werden, etwa vor dem Streichen aus der Zielkonfiguration. **Wer:**
allein der Betreiber; eine Freigabe durch den Mandanten braucht es nicht.

> **Solange ein Ziel entfernt ist, wirken Austritt, Sperre und Entzug dort nicht.** Das Framework ändert im Ziel
> nichts, und offene Aufträge werden verworfen, auch Deaktivierungen. Entziehen und deaktivieren Sie, was nicht
> bestehen bleiben darf, vorher, oder mit den Mitteln des Ziels.

**Voraussetzungen:** Der [Auslöser der Bindungen ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern).

**Schritte:**

1. Übergeben Sie mit `OperatorBindingPort.apply` die Bindungen des Mandanten und nennen Sie die Bindung des Ziels in
   `removedBindingIds`. Weglassen allein entfernt nichts. Nennt dieselbe Übergabe eine andere Bindung mit derselben
   `targetId`, ist das ein Ersatz und kein Entfernen.
2. Nennen Sie in derselben Übergabe mit `changedBy`, wer das Ziel entfernt. Empfohlen ist der Principal, dem im
   Mandanten die Identität der handelnden Person zugeordnet ist; das Framework prüft die Zuordnung nicht. Ohne sie
   schließen spätere Prüfungen auf eigene Vorteile allein diesen Principal aus, nicht die Person mit ihren anderen
   Konten. Eine Kennung des Systems (Aussteller `system`) genügt nicht.
3. Streichen Sie das Ziel **danach** aus der
   [Zielkonfiguration der Komposition](komposition.md#zielsysteme-in-die-komposition-aufnehmen), auf allen Instanzen
   gleich. In der umgekehrten Reihenfolge scheitert die Initialisierung (`CONNECTOR_CONFIGURATION_INVALID`).

**Erfolg und Wirkung:**

- Das Entfernen läuft nicht an einer gleichzeitigen Änderung vorbei: Ein Auftrag, den sie vorher für das Ziel angelegt
  hat, wird verworfen; danach sieht sie keine wirksame Abbildung und legt keinen an.
- Die wirksame Abbildung entfällt; das Audit führt `MAPPING_CHANGE` mit `TARGET_REMOVED`.
- Die automatische Erstübernahme ist aus, eine offene Änderung verfällt, eine laufende Neuableitung wird abgelöst.
- Jeder nicht abgeschlossene Auftrag des Ziels, auch einer in der Quarantäne, wird verworfen (`PROVISIONING_DECISION`
  mit `DISCARDED` und `TARGET_REMOVED`); ein laufender sendet keinen schreibenden Aufruf mehr.
- Der Bericht der Bestandsaufnahme und offene Zuordnungen entfallen; eine laufende Bestandsaufnahme endet mit
  `INVENTORY_FAILED` und schreibt keinen Bericht mehr.
- Das Framework ruft das Ziel nicht auf. Die Aufzeichnungen über verwaltete Konten und die Eigentumsnachweise bleiben.
- Für das Ziel entstehen keine Aufträge und keine Drift-Prüfung mehr, auch nicht aus dem Lebenszyklus.

**Nach einem Restore wiederholen:** Haben Sie ein Ziel nach dem Stand der Sicherung entfernt, hat der
wiederhergestellte Stand wieder seine Abbildung. Wiederholen Sie das Entfernen direkt:

1. Führen Sie das Ziel schon bei der Initialisierung wieder in der Zielkonfiguration, sonst scheitert die
   Initialisierung. Geben Sie dort die **zuletzt gültige** Kennung seiner Bindung an; mit einer anderen kann das
   Entfernen ohne Wirkung bleiben.
2. Übergeben Sie die Bindungen des Mandanten, nennen Sie dieselbe Kennung in `removedBindingIds` und in `changedBy`
   wieder, wer handelt. Eine Bindung für das Ziel und Zugangsdaten übergeben Sie dafür nicht.
3. Streichen Sie das Ziel danach wieder aus der Zielkonfiguration.

Das Entfernen wirkt, wenn das Ziel noch eine wirksame Abbildung oder einen nicht abgeschlossenen Auftrag hat und
Zielkonfiguration, Abbildung oder Auftrag diese Kennung nennen, auch wenn Sie die Bindung früher ersetzt hatten;
wiederhergestellte Aufträge werden verworfen, ohne das Ziel aufzurufen. Trifft das nicht zu, bleibt die Angabe ohne
Wirkung. Halten Sie die Kennungen entfernter Bindungen deshalb in Ihrem Betrieb fest.

**Wenn es scheitert:** Nichts wird übernommen, auch nicht die übrigen Änderungen der Liste. Der bisherige Stand gilt
weiter, und das Audit führt die Abweisung.

| Code | Was tun |
|---|---|
| `OPERATOR_BINDING_ACTOR_MISSING` | Dieselbe Übergabe wiederholen und in `changedBy` nennen, wer handelt; der Aussteller `system` und leere oder unzulässige Angaben genügen nicht |
| `OPERATOR_BINDING_INVALID` | Die Liste korrigieren: Form der Angaben, Vollständigkeit, Werte eines anderen Mandanten |

**Grenzen:** Ein verworfener Auftrag mit unbekanntem Ausgang wird nicht geklärt. Richten Sie das Ziel erneut ein,
braucht die Abbildung eine neue Freigabe; danach erhält jedes betroffene Konto einen Auftrag nach dem Sollzustand.
Ein Konto eines entfernten Ziels, dessen Deaktivierung nicht bestätigt ist, hindert das
[Löschen einer Identität](identitaeten-verwalten.md#eine-identität-löschen), bis jemand
[das Löschen freigibt](identitaeten-verwalten.md#das-löschen-ohne-bestätigtes-konto-freigeben).

## Die Neuableitung nach einer Freigabe verfolgen

**Wann:** nach jeder Freigabe; sie läuft im Hintergrund.

1. Lesen Sie den Stand mit `readDerivation`:
   - **abgeschlossen:** alle Betroffenen verarbeitet,
   - **unvollständig:** für einzelne sind die Versuche erschöpft (`TARGET_DERIVATION_FAILED`),
   - **abgelöst:** durch eine spätere Freigabe derselben Art, das Entfernen des Ziels oder, bei der Neuableitung der
     Erstübernahme, das Ausschalten; eine Neuableitung nach der Freigabe einer Abbildung löst das Ausschalten nicht ab.
2. Bei „unvollständig“ beheben Sie die Ursache und rufen `resumeDerivation` (Freigabeberechtigung).

**Erfolg:** Der Stand ist „abgeschlossen“.

**Wenn es scheitert:** `TARGET_CHANGE_STATE_INVALID` (nichts wiederaufzunehmen oder abgelöst). **Für Identitäten Ihrer
eigenen Person nehmen Sie nicht wieder auf** (`FOUR_EYES_VIOLATION`, auditiert); die übrigen werden wiederaufgenommen,
den Rest nimmt eine andere Person auf. `ACCESS_DENIED`.

## Eine Gruppe, Rolle oder Policy aus dem Ziel entfernen

> **Achtung: Eine Gruppe, Rolle oder Policy aus der Positivliste zu streichen entzieht nichts.** Die Zuordnungen im
> Ziel bleiben; das Framework verwaltet sie dann nicht, meldet sie nur als Abweichung und entzieht sie nicht. Ebenso
> bleibt unberührt, was nach einer Änderung außerhalb des Geltungsbereichs liegt.

**Entziehen Sie mit zwei Änderungen nacheinander:**

1. Geben Sie eine Änderung frei, die das Entitlement nicht mehr auf die Gruppe, Rolle oder Policy abbildet und **diese
   in der Positivliste belässt**.
2. Warten Sie, bis die Neuableitung abgeschlossen und die Aufträge erfolgreich sind.
3. Geben Sie erst dann eine zweite Änderung frei, die sie aus der Positivliste nimmt. Entziehen Sie der technischen
   Identität die Rechte daran erst danach.

**Erfolg:** Im Ziel bestehen die Zuordnungen nicht mehr, und die Positivliste nennt die Gruppe, Rolle oder Policy
nicht mehr.

**Wenn es scheitert:** wie beim [Ändern eines Ziels](#ein-ziel-einrichten-und-ändern).

**Wenn sie schon gestrichen ist:** Prüfen Sie die gemeldeten Abweichungen und entfernen Sie die Zuordnungen mit den
Mitteln des Ziels.

> **Bei Keycloak weist das Framework die Freigabe ab,** die eine Client-Rolle aus der Positivliste nimmt, solange es
> Zuordnungen dieser Rolle führt oder ein Entzug offen ist (`CONNECTOR_CONFIGURATION_INVALID`), auch beim Streichen
> eines ganzen Clients. Ziehen Sie die abgewiesene Änderung zurück, schließen Sie die Entzüge ab und legen Sie sie neu
> vor. Zuordnungen, die jemand anders gesetzt hat, kennt es nicht unbedingt: Prüfen Sie vor dem Streichen eines Clients
> [am Ziel](betrieb-rechte-im-ziel.md#keycloak-keycloak), dass keine mehr besteht.

**Wenn der Client in Keycloak gelöscht oder umbenannt wurde:** Die Aufträge enden mit `TARGET_DEFINITION_MISSING`, und
die Freigabe bleibt abgewiesen. Einen Schalter, sie trotzdem durchzusetzen, gibt es nicht.

1. Legen Sie den Client mit derselben Client-ID und den Rollen der Positivliste wieder an, bei einer Umbenennung
   benennen Sie ihn zurück, und tragen Sie Client und Rollen wieder in die
   [Berechtigungen](betrieb-rechte-im-ziel.md#keycloak-keycloak) ein.
2. [Nehmen Sie die Aufträge wieder auf](#provisionierungsaufträge-überwachen-und-entscheiden); stellen Sie verworfene
   neu. Aufträge mit `PRIVILEGE_EXCEEDED` oder `SCOPE_VIOLATION` verwerfen Sie nach Behebung der Ursache und stellen
   sie neu.
3. Entziehen Sie dann mit den zwei Änderungen oben.

**Wenn einzelne Aufträge nicht erfolgreich werden,** etwa bei einem Mitglied der geschützten Gruppe: Erledigen Sie das
Verlangte mit den Mitteln von Keycloak und nehmen Sie den Auftrag wieder auf. Solange für ein Konto, das die Rolle
hatte, kein Auftrag ihr Fehlen bestätigt hat, bleibt die Freigabe abgewiesen.

## Rechte an Gruppen, Rollen und Dienstkonten eines Ziels vergeben

**Wann:** wenn Identitäten auf eine Klasse abgebildet werden, deren Rechte mehrere nutzen können (Mehrnutzerklasse),
etwa damit eine Gruppe, eine IAM-Rolle oder ein Dienstkonto selbst Rechte erhält, und bei jedem Kubernetes- und
Vault-Ziel für Identitäten, soweit der Betreiber nicht
[eindeutige Benutzer bzw. Entities erklärt](#eindeutige-benutzer-und-entities-erklären) hat. Für Programme in Keycloak
folgen Sie [Einem Programm Rechte in Keycloak geben](#einem-programm-rechte-in-keycloak-geben).

> **Jede Rolle mit Rechten in einem solchen Ziel braucht eine Genehmigung,** auch ohne Genehmigungskennzeichen: jede
> Rolle, von der mindestens eine Berechtigung dort eine Zuordnung gibt, für jede Identität. Direkte Zuweisungen, auch
> aus Regeln und Prozessen, weist das Framework mit `ROLE_APPROVAL_REQUIRED` ab.

Welche Klassen dazu zählen, steht unter
[Mehrnutzerklassen je Zielsystem](#nachschlagen-mehrnutzerklassen-je-zielsystem).

1. Bilden Sie Identitäten auf die Klasse ab. Weil ein Quelltyp je Ziel nur eine Klasse hat, brauchen Benutzer und
   andere Klassen getrennte Ziele. Steht eine Identität für eine Gruppe, eine Rolle oder ein Dienstkonto, begrenzen Sie
   mit `accountRule` `ENTITLED`, für welche Identitäten das Ziel verlangt wird.
2. Prüfen Sie über die [Berechtigungsberichte](zugriffe-verwalten.md#berechtigungsberichte-abrufen), ob Rollen mit
   Berechtigungen der neuen Abbildung direkte Zuweisungen oder solche aus Regeln und Prozessen haben.
3. Ändern Sie zuerst die Regeln und Prozesse, die solche Rollen zuweisen, und
   [entziehen Sie dann die Zuweisungen](zugriffe-verwalten.md#eine-direkte-zuweisung-oder-einen-entzug-vornehmen).
4. [Geben Sie die Abbildung frei](#ein-ziel-einrichten-und-ändern).
5. Lassen Sie die entzogenen und die neuen Zuweisungen [beantragen](zugriffe-verwalten.md#zugriff-beantragen) und von
   einer anderen Person genehmigen.

**Erfolg:** Das Zielobjekt trägt die Zuordnungen.

**Wenn es scheitert:** `ROLE_APPROVAL_REQUIRED` bei der Freigabe der Abbildung oder einer Rollenänderung: Eine
betroffene Rolle hat noch eine Zuweisung ohne genehmigte Anfrage, auch eine noch nicht begonnene. Die Änderung bleibt
offen; entziehen Sie die Zuweisung und geben Sie erneut frei.

**Grenzen:** Das Framework weiß nicht, wer ein solches Zielobjekt nutzt, etwa wer Mitglied einer Gruppe ist. **Zwei
Personen gemeinsam können ihm weiterhin Rechte geben, auch wenn eine von beiden es mitnutzt:** durch Antrag und
Genehmigung, auch eine Bestätigung in der Rezertifizierung sieht die Nutzung nicht. Wählen Sie Genehmigende und Prüfende
solcher Rollen selbst so, dass sie das Objekt nicht nutzen. Zuweisungen, die vor den Rechten dort genehmigt wurden,
zählen als genehmigt. Ein Konto einer anderen Klasse, das mehrere verwenden, etwa ein technisches Benutzerkonto,
erfasst die Regel nicht. Tritt die Identität einer Gruppe aus oder wird sie beurlaubt oder gesperrt, werden die
Zuordnungen der Gruppe entzogen, und **alle Mitglieder der Gruppe verlieren die Rechte daraus**. Die Gruppe selbst wird
nie gelöscht.

## Leere Gruppen im Ziel aufräumen

**Anlass:** Eine Gruppe, die das Framework verwaltet, hat nach Entzügen keine Mitglieder mehr, oder Sie brauchen sie
nicht mehr.

> **Das Framework löscht in keinem Ziel eine Gruppe,** auch wenn die Abbildung das Löschen zulässt. Leere Gruppen
> bleiben, bis Sie sie im Ziel entfernen.

1. Entsteht die Gruppe aus einem [Quellobjekt](#quellobjekte-versorgen-die-keine-identitäten-sind), löschen Sie zuerst
   dieses Objekt. Steht bei einem Cloud- oder Infrastruktur-Ziel eine Identität für die Gruppe, lassen Sie zuerst diese
   Identität austreten. Sonst legt ein folgender Auftrag oder die Behandlung der Abweichung die Gruppe wieder an.
2. Sind ihr noch Konten zugeordnet, [entziehen Sie die Zuordnungen und nehmen Sie die Gruppe aus der
   Positivliste](#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen).
3. Prüfen Sie im Ziel, ob die Gruppe noch Mitglieder hat, die das Framework nicht verwaltet.
4. Löschen Sie die Gruppe mit den Mitteln des Ziels.

**Erfolg:** Die Gruppe besteht im Ziel nicht mehr, und es entsteht kein Auftrag, der sie neu anlegt.

**Wenn es scheitert:** Erscheint die Gruppe wieder, besteht ihr Quellobjekt noch (Schritt 1).

**Grenzen:** In einem LDAP-Verzeichnis trägt eine Gruppe ohne Mitglieder den Platzhalter aus `placeholderMemberDn`.
Steht bei einem Cloud- oder Infrastruktur-Ziel eine Identität für eine Gruppe, entsteht auch nach Ablauf der Löschfrist
kein Löschauftrag; das Audit des Übergangs nennt das Ziel als nicht gelöscht.

## Die automatische Erstübernahme ein- oder ausschalten

**Wann:** nur wenn das Abgleichsmerkmal ein Konto sicher einer Identität zuweist (Voreinstellung aus). Eingeschaltet
werden Konten mit passendem Abgleichsmerkmal übernommen.

**Voraussetzungen:** Das Ziel hat eine freigegebene Abbildung; `provisioning.adoption.configure` bzw.
`provisioning.adoption.approve`.

**Schritte (`TargetAdoptionPort`):**

1. **Einschalten:** vorlegen (`proposeAutomaticAdoption`), eine andere Person gibt frei (`approve`).
2. **Ausschalten:** `disableAutomaticAdoption`; eine Person genügt ohne Freigabe, und es wirkt sofort. Eine offene
   Änderung zum Einschalten verfällt.

**Erfolg:** `read` nennt den Zustand `enabled`; Audit `TARGET_SETTING_CHANGE`. Nach der Freigabe folgt eine
[Neuableitung](#die-neuableitung-nach-einer-freigabe-verfolgen).

**Nicht bei AWS IAM Identity Center:** Dort lässt sich die Erstübernahme nicht einschalten
(`CONNECTOR_CONFIGURATION_INVALID`). Als Abgleichsmerkmal nennt die Abbildung für Benutzer `UserName`, für Gruppen
`DisplayName`, zeichengenau. Vorhandene Benutzer [ordnen Sie über die Bestandsaufnahme
zu](#vorhandene-konten-übernehmen). Eine vorhandene Gruppe übernimmt das Framework nicht; Aufträge, die sie finden,
enden mit `SCOPE_VIOLATION`. Benennen Sie sie um oder löschen Sie sie, wenn das Framework eine Gruppe dieses Namens
anlegen soll.

**Wenn es scheitert:** `TARGET_CHANGE_PENDING`, `TARGET_CHANGE_STATE_INVALID`, `FOUR_EYES_VIOLATION`,
`IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED` (auch bei gesperrter oder ausgetretener vorlegender Person).

**Grenzen:** Nach einem Restore und nach dem Entfernen des Ziels ist die Erstübernahme aus. Wird sie ausgeschaltet,
übernimmt auch ein schon wartender Auftrag nichts mehr (`SCOPE_VIOLATION`). Ein Konto, das an die Stelle eines
[im Ziel gelöschten verwalteten](#ein-im-ziel-gelöschtes-konto-ersetzen) getreten ist, übernimmt sie nie.

## Den Eigentumsnachweis wählen

**Wann:** beim Einrichten der Abbildung. Verwaltet ist ein Objekt im Ziel nur, wenn der Connector es nachweislich
angelegt hat oder wenn es übernommen wurde; gleiches Abgleichsmerkmal oder gleiche Attribute sind **kein** Nachweis.

1. Richten Sie je Objektart das Mittel Ihres Ziels ein ([Eigentumsnachweis je
   Ziel](#nachschlagen-eigentumsnachweis-je-ziel)).
2. Benennen Sie das Kennzeichen als `ownershipMarker` in der Abbildung.

**Erfolg:** Die Abbildung wird beim Vorlegen angenommen und
[freigegeben](#ein-ziel-einrichten-und-ändern).

**Wenn es scheitert:** `CONNECTOR_CONFIGURATION_INVALID` beim Vorlegen: Das Ziel schreibt einen Nachweis vor, und die
Abbildung nennt keinen oder einen unzulässigen. Vergleichen Sie mit der Tabelle und legen Sie neu vor.

**Folge:** Eine Abbildung ohne vorgeschriebenen Nachweis wird abgewiesen (`CONNECTOR_CONFIGURATION_INVALID`). Wo nach
verlorener Antwort kein Nachweis möglich ist, gilt das Objekt als nicht verwaltet; der Connector legt kein zweites an,
und Sie ordnen es über die Bestandsaufnahme zu.

## Vorhandene Konten übernehmen

**Wann:** wenn ein Auftrag ein vorhandenes, nicht verwaltetes Konto findet (ohne Übernahme schreibt er nichts und endet
mit `SCOPE_VIOLATION`). Übernommen wird nur durch die automatische Erstübernahme oder eine bestätigte Zuordnung aus der
Bestandsaufnahme. **Service-Accounts von Keycloak** werden allein so zugeordnet, nie automatisch:
[Einem Programm Rechte in Keycloak geben](#einem-programm-rechte-in-keycloak-geben); die Bestandsaufnahme führt der
Keycloak-Connector noch nicht.

**Voraussetzungen:** die Identitätsverwaltung; eine freigegebene Abbildung; `inventory.run`, `inventory.read` und zum
Entscheiden `inventory.assign` bzw. `inventory.exempt` mit zugeordneter, aktiver Identität.

**Schritte (`InventoryPort`):**

1. Fordern Sie je Ziel eine Bestandsaufnahme an (`request`). Sie liest nur. Es gibt nur den jüngsten Bericht.
2. Lesen Sie den Bericht (`report`):
   `MANAGED` (verwaltet), `TECHNICAL`, `EXEMPT` (ausgenommen), `ASSIGNABLE` (zuordenbar), `ORPHANED` (verwaist),
   `AMBIGUOUS` (mehrdeutig), `NOT_ASSIGNABLE` (Identität noch nicht eingetreten oder gelöscht, oder Service-Account mit
   Verwaltungsrechten). Jeder Eintrag nennt, ob er ein Service-Account ist und Verwaltungsrechte trägt.
3. **Zuordnen:** Lassen Sie sich die Änderungen als Vorschau zeigen (`previewAssignment`) und bestätigen Sie genau diese
   (`assign`). Nichts wird selbsttätig zugeordnet.
4. **Ausnehmen:** `exempt` mit Begründung, wahlweise befristet. `liftExemption` (`inventory.exemption.lift`) hebt auf;
   das Ende ordnet nichts zu.

**Erfolg:** Beim Zuordnen entsteht je Konto ein
[Auftrag](#provisionierungsaufträge-überwachen-und-entscheiden). **Vollzogen ist die Übernahme erst, wenn er die
Abbildung am Konto geschrieben und durch Lesen bestätigt hat;** die nächste Bestandsaufnahme führt das Konto dann als
`MANAGED`. Beim Ausnehmen nennt `exemptions` das Konto.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| `ADOPTION_STATE_CHANGED` | Der Stand hat sich seit der Vorschau geändert: neue Vorschau |
| `ADOPTION_NOT_ALLOWED` | Konto nicht zuordenbar, technisches Konto, ausgenommen, Identität noch nicht eingetreten bzw. gelöscht, oder Service-Account an eine Person bzw. mit Verwaltungsrechten |
| `ROLE_APPROVAL_REQUIRED` | Service-Account, dessen Dienstidentität Rollen mit Rechten dort ohne genehmigte Anfrage hat: [entziehen und beantragen](#einem-programm-rechte-in-keycloak-geben) |
| `FOUR_EYES_VIOLATION` | Konto der eigenen Person: eine andere Person |
| `EXEMPTION_INVALID`, `EXEMPTION_STATE_INVALID` | Begründung fehlt, Frist nicht künftig, Konto verwaltet oder schon ausgenommen bzw. schon beendet |
| `INVENTORY_RUN_ACTIVE`, `INVENTORY_FAILED` | `INVENTORY_RUN_ACTIVE`: Lauf läuft bereits, auch einer, dessen Worker abbrach: Der nächste Aufruf beginnt ihn von vorn, er ist danach wieder in Arbeit und die Meldung bleibt, bis er abschließt oder scheitert; ein Lauf, der den Worker jedes Mal abstürzen lässt, endet erst mit Entfernen des Ziels oder Restore. `INVENTORY_FAILED`: Bestand nicht vollständig lesbar; der frühere Bericht bleibt |
| `CONNECTOR_CONFIGURATION_INVALID` | Ziel ohne freigegebene Abbildung |
| Auftrag in `QUARANTINED`, Zuordnung entfallen | Ursache beheben, neue Vorschau; die Wiederaufnahme wird abgewiesen (`PROVISIONING_RESUME_REJECTED`) |
| `ACCESS_DENIED`, `IDENTITY_CONTEXT_MISSING` | Berechtigung bzw. Identität fehlt, auch Leserecht auf ein gezeigtes Attribut |

**Grenzen:** Ändert sich der Sollzustand vor der Bestätigung, etwa durch einen Austritt, entfällt die Zuordnung. Der
Bericht kann Personendaten verwaister Konten enthalten; vergeben Sie `inventory.read` sparsam. Der Keycloak-Connector
führt die Bestandsaufnahme noch nicht; führt er sie, fehlen den Mitgliedschaften im Bericht die Standard-Rolle des
Realms und die
[Rollen von Clients, die die Positivliste nicht nennt](betrieb-rechte-im-ziel.md#keycloak-keycloak).

**Abgleichsmerkmale** sind geschützt: Ihr Ändern braucht eine Erlaubnis, die das Attribut ausdrücklich nennt, und
niemand ändert das der eigenen Person.

## Einem Programm Rechte in Keycloak geben

**Wann:** wenn ein Programm mit eigenem Client in Keycloak dort Rollen oder Gruppen erhalten soll, die wie die von
Personen beantragt, rezertifiziert, gesperrt und entzogen werden.

> **Das Framework legt keine Clients, Geheimnisse oder Schlüssel an und ändert keinen Client.** Es meldet auch niemanden
> an. Rechte erhält das Programm über den **Service-Account** seines Clients, den Ihr Betrieb in Keycloak anlegt. Als
> Service-Account gilt jeder Benutzer, dessen Name mit `service-account-` beginnt.

> **Jede Rolle mit Rechten in diesem Ziel braucht für die Dienstidentität eine Genehmigung,** auch ohne
> Genehmigungskennzeichen. Direkte Zuweisungen, auch aus Regeln und Prozessen, weist das Framework mit
> `ROLE_APPROVAL_REQUIRED` ab.

> **Grenze des Keycloak-Connectors:** Die Bestandsaufnahme liest er noch nicht, Verwaltungsrechte eines
> Service-Accounts erkennt er nicht, und eine Rolle aus `realm-management` in der Positivliste weist er nicht ab.
> Schritt 3 bis 5 lassen sich mit ihm deshalb noch nicht ausführen, und was dieser Abschnitt über `ASSIGNABLE`,
> `MANAGED`, Verwaltungsrechte und den Bericht sagt, gilt erst mit ihnen. Heute hält er: Er legt keinen Service-Account
> an (`MAPPING_VIOLATION`) und weist einen Auftrag auf seinen eigenen ab (`PRIVILEGE_EXCEEDED`).

**Voraussetzungen:**

- ein Client mit eingeschaltetem Service-Account im Realm des Ziels (den Realm `master` nimmt das Framework nicht als
  Ziel an); sein Benutzer heißt `service-account-` und die Client-ID **in Kleinschreibung** (Client `Robot.App`:
  `service-account-robot.app`),
- der Service-Account trägt keine Rolle des Clients `realm-management`, auch nicht über eine Gruppe oder eine
  zusammengesetzte Rolle, und keine Verwaltungsrechte auf anderem Weg: Rechte aus feingranularen
  Administrationsberechtigungen erkennt das Framework nicht,
- das Quellattribut des Abgleichsmerkmals ist nicht pseudonymisiert (eine Abbildung mit pseudonymisiertem
  Abgleichsmerkmal wird nicht freigegeben),
- ein [Keycloak-Ziel mit freigegebener Abbildung](#ein-ziel-einrichten-und-ändern), deren Positivliste die Rollen und
  Gruppen nennt, und [begrenzte Rechte im Ziel](betrieb-rechte-im-ziel.md#keycloak-keycloak),
- eine verantwortliche Person für das Programm und eine zweite, die zuordnet,
- `inventory.run`, `inventory.read` und `inventory.assign`.

**Schritte:**

1. [Legen Sie die Dienstidentität an](identitaeten-verwalten.md#eine-dienstidentität-führen). Das Attribut, aus dem die
   Abbildung das Abgleichsmerkmal bildet, trägt den Benutzernamen des Service-Accounts. Entsteht dabei schon ein
   Auftrag, endet er mit `SCOPE_VIOLATION`: Das Konto ist vorhanden und noch nicht zugeordnet.
2. [Beantragen Sie die Rollen](zugriffe-verwalten.md#zugriff-beantragen) für die Dienstidentität und lassen Sie sie von
   einer anderen Person genehmigen. Jede Rolle muss die Art `SERVICE` zulassen. Hat die Dienstidentität schon direkte
   Zuweisungen mit Rechten in diesem Ziel, auch aus Regeln oder Prozessen: Ändern Sie die Regeln und Prozesse,
   entziehen Sie die Zuweisungen und beantragen Sie sie neu.
3. Fordern Sie eine Bestandsaufnahme des Ziels an (`InventoryPort.request`). Der Service-Account steht als
   `ASSIGNABLE` darin.
4. Prüfen Sie die Vorschau (`previewAssignment`). **Rollen und Gruppen der Positivliste, die der Service-Account trägt,
   aber der Dienstidentität nicht zustehen, werden entzogen.** Attribute ändert die Zuordnung nicht.
5. Bestätigen Sie die Zuordnung (`assign`). Die verantwortliche Person kann das nicht selbst.

**Erfolg:** Der Auftrag ist erfolgreich, und die nächste Bestandsaufnahme führt den Service-Account als `MANAGED`.
Prüfen Sie an einem neu abgerufenen Token des Clients, dass es die Realm-Rollen, die Client-Rollen und die Rollen aus
den Gruppen trägt, besonders wenn die Einstellungen des Clients die Rollen im Token einschränken (etwa abgeschaltetes
„Full scope allowed“). Fehlen Rollen, prüfen Sie diese Einstellungen; das Framework ändert den Client nicht. Verlassen
Sie sich erst auf die Rechte, wenn ein neues Token die Rollen trägt.

**Sperren und beenden** geschieht an der Dienstidentität:

| Handlung | Wirkung in Keycloak |
|---|---|
| [Sicherheitssperre](identitaeten-verwalten.md#eine-identität-sofort-sperren) | Service-Account deaktiviert, Rollen und Gruppen bleiben; der Client bleibt aktiviert, erhält aber keine neuen Tokens |
| [Sperre aufheben](identitaeten-verwalten.md#eine-sicherheitssperre-aufheben), [reaktivieren](identitaeten-verwalten.md#eine-ausgetretene-identität-reaktivieren) | derselbe Service-Account wieder aktiviert |
| [Austritt](identitaeten-verwalten.md#eine-person-sofort-austreten-lassen) | Rollen und Gruppen entzogen, Service-Account deaktiviert |
| Ablauf der Löschfrist | nichts wird gelöscht; das Audit nennt das Ziel als nicht gelöscht |

Beurlaubt wird eine Dienstidentität nicht. Fällt die verantwortliche Person weg, wirkt das Programm weiter:
[Sichern Sie die Dienstidentität
ab](identitaeten-verwalten.md#verantwortete-dienstidentitäten-nach-sperre-oder-austritt-absichern). Soll das Programm
auch das Framework aufrufen, [ordnen Sie seinen
Principal](autorisierung-einrichten.md#principals-identitäten-zuordnen) der Dienstidentität zu; sein Token wird wie das
einer Person geprüft.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| Service-Account fehlt im Bericht | Keine Dienstidentität trägt seinen Namen, oder ein Release hat das Attribut dafür nachträglich pseudonymisiert: Dann lässt er sich nicht zuordnen. Zugeordnete erscheinen unabhängig vom Namen |
| `ADOPTION_NOT_ALLOWED` | Identität ist keine Dienstidentität, es ist der Service-Account des Connectors selbst, er ist ausgenommen, er trägt Verwaltungsrechte (`NOT_ASSIGNABLE`), oder ein Release hat ein Attribut, aus dem die Abbildung das Abgleichsmerkmal oder die Kennung bildet, nachträglich pseudonymisiert |
| `FOUR_EYES_VIOLATION` | Die verantwortliche Person ordnet zu: eine andere Person |
| `ROLE_APPROVAL_REQUIRED` | Direkte Zuweisung, oder beim Zuordnen bestehen welche: entziehen, beantragen, neue Vorschau |
| Auftrag mit `MAPPING_VIOLATION` | Es gibt keinen Benutzer dieses Namens: Client bzw. Service-Account anlegen lassen. Das Framework legt ihn nie an |
| Auftrag mit `SCOPE_VIOLATION` | Der Benutzer ist nicht zugeordnet, auch ein nach dem Löschen neu entstandener: zuordnen |
| Auftrag mit `PRIVILEGE_EXCEEDED` | Der Auftrag betrifft den Service-Account des Connectors selbst: verwerfen. Verwaltungsrechte und eine Rolle aus `realm-management` erkennt der Keycloak-Connector noch nicht (Grenze oben); erkennt er sie: Rechte in Keycloak entfernen bzw. Rolle ändern, den Auftrag verwerfen und [neu stellen](#einen-verworfenen-auftrag-neu-stellen) |
| Auftrag mit `CREDENTIALS_INVALID` | Auch: dem Client der technischen Identität fehlt der Client-Scope `kc-admin-api` |
| Auftrag mit `INSUFFICIENT_RIGHTS` | [Rollen und Berechtigungen der technischen Identität](betrieb-rechte-im-ziel.md#keycloak-keycloak) prüfen: Keycloak verweigert einen Aufruf, weil eine Berechtigung fehlt, oder der Selbsttest der eigenen Rollen scheitert; solange er scheitert, enden die Aufträge dieses Ziels so, ohne Deaktivieren und Entzug |
| Auftrag mit `TARGET_DEFINITION_MISSING` | Die Rolle oder Gruppe fehlt oder weicht in der Schreibweise ab, oder sie bzw. der Client der Rolle steht in keiner [Berechtigung](betrieb-rechte-im-ziel.md#keycloak-keycloak) |

**Grenzen:**

- **Bereits ausgestellte Tokens** gelten für Empfänger, die sie ohne Introspektion prüfen, bis zum Ablauf, auch nach
  einer Sperre. Ein entzogenes Recht steht in ihnen weiter.
- **Wer das Client-Geheimnis kennt, nutzt die genehmigten Rechte mit.** Zwei Personen gemeinsam, auch mit einer, die es
  kennt, können dem Programm weitere geben. Wählen Sie Genehmigende und Prüfende entsprechend.
- **Erhält ein zugeordneter Service-Account in Keycloak Verwaltungsrechte,** gilt das Folgende erst, wenn der
  Keycloak-Connector sie erkennt (Grenze oben): Das Framework ordnet ihm nichts mehr zu und
  aktiviert ihn nicht; Entzug, Sicherheitssperre und Austritt wirken weiter. Eine Prüfung auf Abweichungen meldet ihn
  und führt ihn, soweit sie zurückführt (`RECONCILE_MANAGED`), allein durch Entzug und Deaktivieren auf den Sollzustand
  zurück, etwa wenn jemand einen gesperrten in Keycloak wieder aktiviert. Das Framework entzieht die Verwaltungsrechte
  nicht und bemerkt sie erst beim nächsten Auftrag, Prüflauf oder bei der nächsten Bestandsaufnahme
  ([Abweichungen behandeln](#abweichungen-im-ziel-drift-behandeln)). Erkannt werden allein die Rollen des Clients
  `realm-management`, auch aus einer zusammengesetzten Rolle. Prüfen Sie, bevor Sie eine Gruppe oder Rolle in die
  Positivliste aufnehmen, ob sie solche Rechte vermittelt, und nehmen Sie sie dann nicht auf: Wer sie so erhält, ist ein
  [Verwalterkonto](betrieb-rechte-im-ziel.md#keycloak-verwalterkonten-schützen). Verlassen Sie sich nicht darauf, dass
  Keycloak das Zuweisen abweist. Steht der Service-Account als Verwalterkonto in der [geschützten
  Gruppe](betrieb-rechte-im-ziel.md#keycloak-verwalterkonten-schützen), kann das
  Framework ihn nicht deaktivieren: **Eine Sperre wirkt dann nicht, und ein Austritt entzieht allein die Rollen.**
- Rechte außerhalb der Positivliste entzieht das Framework nie. Sie ruhen mit dem Deaktivieren und wirken nach dem
  Aktivieren wieder. Rollen von Clients, die die Positivliste nicht nennt,
  [sieht es nicht](betrieb-rechte-im-ziel.md#keycloak-keycloak), auch nicht in Prüfung und Bestandsaufnahme.
- Löschen Sie den Service-Account nicht in Keycloak: Der Tokenabruf des Clients scheitert dann. Entsteht danach ein
  neuer Service-Account, ist er aktiv und nicht verwaltet.
  **Sperre und Austritt gelten dann als ausgeführt, wirken auf den neuen aber erst nach erneuter Zuordnung,** und die
  Identität lässt sich löschen, während er aktiv ist
  ([Ein im Ziel gelöschtes Konto ersetzen](#ein-im-ziel-gelöschtes-konto-ersetzen)).
- Die Bestandsaufnahme zeigt allein Service-Accounts, deren Name zu einer Dienstidentität passt. Verwaiste, auch solche
  mit Verwaltungsrechten, suchen Sie mit den Mitteln von Keycloak.

## Ein im Ziel gelöschtes Konto ersetzen

**Wann:** wenn ein verwaltetes Konto im Ziel nicht mehr besteht, etwa weil jemand es dort gelöscht hat, bei Keycloak
auch der Service-Account mit seinem Client. Eine Prüfung auf Abweichungen meldet das. Es gilt für alle Ziele mit eigenen
Konten; Kubernetes und Azure RBAC führen keine.

> **Sperre und Austritt gelten dann als ausgeführt,** auch wenn im Ziel inzwischen ein neues Konto mit demselben
> Abgleichsmerkmal aktiv ist. Dieses wirkt erst mit, wenn Sie es zugeordnet haben.

- **Besteht kein neues:** Aufträge, die deaktivieren, entziehen oder löschen sollen, sind ohne Schreiben im Ziel
  erfolgreich, und die Identität lässt sich löschen. Verlangt der Sollzustand ein aktives Konto, legt das Framework
  eines an, soweit das Ziel das Anlegen kennt; einen Service-Account legt es nie an.
- **Besteht ein neues mit demselben Abgleichsmerkmal:** Es ist nicht verwaltet und bleibt unverändert. Aufträge, die ein
  aktives Konto verlangen, enden mit `SCOPE_VIOLATION`, auch bei eingeschalteter automatischer Erstübernahme. Bei
  Datenbankkonten gilt das auch für ein Konto, das unter dem gleichen Namen neu angelegt wurde, auch nach einem
  [Neuaufbau der Datenbank](betrieb-rechte-im-ziel.md#datenbank-über-jdbc-jdbcpostgresql).

**Voraussetzungen:** `inventory.run`, `inventory.read`, `inventory.assign`; die zuordnende Person ist nicht die
betroffene.

**Schritte (neues Konto zuordnen):**

1. Prüfen Sie im Ziel, dass das neue Konto derselben Person bzw. demselben Programm gehört; das Abgleichsmerkmal allein
   belegt das nicht.
2. Fordern Sie eine Bestandsaufnahme an. Es steht als `ASSIGNABLE` darin, sofern es dasselbe Abgleichsmerkmal trägt wie
   das zuvor verwaltete.
3. Prüfen Sie die Vorschau und bestätigen Sie sie (`previewAssignment`, `assign`), wie beim
   [Übernehmen vorhandener Konten](#vorhandene-konten-übernehmen).

**Erfolg:** Der Auftrag ist erfolgreich, die Aufzeichnung nennt das neue Konto, und das Audit führt die Ablösung. Steht
die Identität unter Sperre oder ist sie ausgetreten, ist das neue Konto danach deaktiviert bzw. ohne Zuordnungen.

**Wenn es scheitert:**

- Es fehlt im Bericht: Das Abgleichsmerkmal nennt es nicht, oder bei einem Service-Account wurde das Attribut
  nachträglich pseudonymisiert.
- `AMBIGUOUS`: Es trägt ein anderes Abgleichsmerkmal als das zuvor verwaltete, oder mehrere Konten treffen die
  Identität.
- `NOT_ASSIGNABLE` bzw. `ADOPTION_NOT_ALLOWED`: Die Identität ist bereits `DELETED`, oder ein neuer Service-Account
  trägt Verwaltungsrechte.

Dann bleibt es nicht verwaltet; deaktivieren Sie es mit den Mitteln des Ziels.

**Grenzen:**

- Das Framework erkennt das Fehlen allein durch Lesen in seinem Geltungsbereich. **Ein aus dem Geltungsbereich
  verschobenes Konto** (etwa aus der Suchbasis eines Verzeichnisses), ein der technischen Identität verborgenes oder
  verzögert sichtbares gilt ebenso als gelöscht und kann aktiv sein. Prüfen Sie jede Meldung.
- **Zuordnungen außerhalb des Kontos** (etwa Gruppenmitglieder, die ein Verzeichnis nach Namen führt, oder Rollenzeilen
  einer Datenbank) entzieht ein solcher Auftrag nicht. Ein neues Konto an derselben Stelle kann sie erben; räumen Sie
  sie im Ziel auf.
- **Dieselbe Kennung:** Trägt das neue Konto dieselbe Kennung wie das gelöschte (etwa eine Datenbankzeile mit denselben
  Schlüsselwerten), erkennt das Framework den Wechsel nicht: Es behandelt das neue als das verwaltete und ändert es.
- Steht die Identität für eine Gruppe oder ein anderes Objekt, das mehrere nutzen, erhalten mit der Zuordnung alle, die
  das neue Objekt nutzen, die Rechte.

## Eine führende Quelle anbinden

**Wann:** wenn Identitäten aus einem Quellsystem kommen sollen. Ein Lauf legt an, ändert und lässt austreten; in die
Quelle schreibt er nichts. Ausgeliefert sind `open-iam-source-csv` und `open-iam-source-successfactors`
([SAP SuccessFactors anbinden](#sap-successfactors-als-führende-quelle-anbinden)); andere Quellen bindet ein
[eigener Adapter](eigenen-adapter-schreiben.md) an.

**Voraussetzungen:** die Identitätsverwaltung und `source.configure` bzw. `source.approve` mit zugeordneter, aktiver
Identität.

**Schritte:**

1. Der Betreiber [bindet die Quelle](#betreiberbindungen-übergeben) und schützt bei CSV
   [die Datei](#quelldatei-schützen).
2. Eine Person schlägt die Konfiguration vor (`source.configure`): Spalten und Attribute, geführte Attribute,
   Korrelationsmerkmal, Verhalten beim Verschwinden (nur melden, Voreinstellung, oder Austritt), Schutzschwellen,
   wahlweise Zeitplan.
3. Eine andere Person gibt sie frei (`source.approve`). Erst dann sind Läufe und Probeläufe möglich.

**Erfolg:** Die Konfiguration ist freigegeben.

**Wenn es scheitert:** `SOURCE_CONFIGURATION_INVALID`, `SOURCE_CHANGE_PENDING`, `SOURCE_CHANGE_STATE_INVALID`,
`FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED` (auch solange die vorschlagende Person unter
Sicherheitssperre steht oder ausgetreten ist).

**Folge:** Ein geführtes Attribut einer verknüpften Identität ändert nur der Lauf (`ATTRIBUTE_SOURCE_MANAGED`;
Ausnahme: zurückgehaltene Angaben).

## Einen Lauf der Quelle ausführen und freigeben

**Wann:** nach der Freigabe der Konfiguration, und immer, wenn ein Lauf angehalten ist.

**Voraussetzungen:** `source.probe`, `source.run`, `source.report.read`; zum Freigeben `source.release` und eine
zugeordnete, aktive Identität.

**Schritte (`SourcePort`):**

1. Prüfen Sie mit einem **Probelauf** (`probe`); er ändert nichts und endet in `PROBED`. Sein Ergebnis steht im
   **Bericht**. Er zählt nicht als Lauf: Er hindert weder einen angeforderten Lauf noch die Freigabe, den Zeitplan oder
   das Entfernen der Quelle.
2. Lesen Sie den Bericht (`report`; die Läufe nennt `runs`): je Datensatz `CREATED`, `CHANGED`, `UNCHANGED` oder
   `REJECTED` mit Grund, Identitäten ohne Datensatz (`MISSING`, `EXITED`, `EXIT_PENDING`) und die Gründe des Anhaltens
   mit Anzahl, Bezugsmenge und Anteil. [Gründe abgewiesener Datensätze](#nachschlagen-abgewiesene-datensätze).
3. Fordern Sie den Lauf an (`requestRun`).
4. Ist er **angehalten** (`HELD`; erster Lauf, leere Quelle oder Schwellen überschritten, Voreinstellung 5 % Verluste
   oder 20 % Änderungen bei einer Mindestzahl von 5 über 24 Stunden), ist noch nichts angewandt. **Geben Sie nicht
   blind frei:**
   - Lesen Sie den Bericht des angehaltenen Laufs und prüfen Sie, warum er angehalten ist.
   - Lesen Sie die gehaltenen Werte (`heldValues`, Berechtigung `source.release`): je Eintrag alt und neu, nur für
     Attribute, die Sie lesen dürfen, pseudonymisierte nur als Pseudonym. Der Abruf wird auditiert.
   - Die Freigabe wendet genau den berichteten Stand an, auch den Austritt vieler Personen. Klären Sie eine
     unerwartete Menge von Verlusten oder eine leere Quelle vorher mit dem Quellsystem.
5. Erst dann gibt innerhalb der Haltefrist (Voreinstellung 24 Stunden) eine Person ihn frei (`release`), die weder ihn
   noch einen seit dem letzten angewandten Lauf angehaltenen angefordert und die Konfiguration nicht zuletzt geändert
   hat.

**Erfolg:** Der Lauf ist `APPLIED`, und der Bericht weist je Datensatz das Ergebnis aus. Prüfen Sie dort auch die
abgewiesenen Datensätze (`REJECTED`) und die als `CONFLICT` nicht angewandten: Ein angewandter Lauf kann sie enthalten.

**Austritt trotz Validierung:** Setzt ein Datensatz einer bestehenden Identität ein Austrittsdatum erstmals oder zieht
er es vor und weist eine Validierung seine übrigen Änderungen ab, auch weil ihr Ergebnis fehlt oder die Auswertung
scheitert, wendet der Lauf **allein das Austrittsdatum** mit seinen Folgen an. Eine noch unverknüpfte Identität wird
dabei verknüpft. Der Datensatz steht als `REJECTED` mit Grund `INVALID` und Kennzeichen `EXIT_APPLIED`, bei neuer
Verknüpfung auch `LINKED`; die übrigen Änderungen unterbleiben, und der Austritt zählt für die Schutzschwellen wie jeder
andere. Dasselbe gilt für einen Datensatz, den `open-iam-source-successfactors` als nicht eindeutig meldet (etwa mehrere
laufende Beschäftigungsverhältnisse ohne vorrangiges), auch bei laufenden Verhältnissen; ein eigener Adapter hat diese
Ausnahme nicht, und ist das Korrelationsmerkmal selbst nicht eindeutig, wird kein Austritt angewandt. Berichtigen Sie
die übrigen Werte im Quellsystem. **Beobachten Sie** das Ereignis `SourceRunHeld.v1`; das Framework benachrichtigt
niemanden.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| `SOURCE_NOT_APPROVED` | Keine freigegebene Konfiguration: freigeben lassen |
| `SOURCE_RUN_ACTIVE` | Ein Lauf läuft schon (ein Probelauf zählt nicht): abwarten |
| `SOURCE_RUN_STALE` | Quelle, Konfiguration, Bindung oder Identitäten seit dem Anhalten geändert oder erneut gelaufen: neu anfordern und neu prüfen |
| `SOURCE_RUN_STATE_INVALID` | Lauf nicht angehalten oder Haltefrist abgelaufen |
| `FOUR_EYES_VIOLATION` | Eine unbeteiligte Person gibt frei |
| `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`, `SOURCE_LIMIT_EXCEEDED`, `SOURCE_COLUMN_MISSING` | Datei, Format oder Spalten prüfen; es wurde nichts geändert |
| `SOURCE_BLOCK_UNVERIFIABLE` | Schlüssel für Sperren nicht verfügbar |
| `ACCESS_DENIED`, `IDENTITY_CONTEXT_MISSING` | Berechtigung bzw. Identität fehlt |

**Grenzen:** Solange die Gründe des Anhaltens bestehen, werden auch Austritte aus der Quelle nicht wirksam; ein
verfallener Lauf ändert das nicht. Ein angeforderter Lauf ersetzt den angehaltenen.

Läufe wirken kraft der freigegebenen Konfiguration; die Policy entscheidet, wer sie anfordert und freigibt.
**Beteiligte** (Vorschlagende, Freigebende, Anfordernde) erhalten durch den Lauf nichts zu ihren Gunsten: Solche Angaben
bleiben zurück, bis die Quelle wieder den bestehenden Wert liefert oder eine berechtigte, nicht begünstigte Person sie
selbst setzt; der Bericht weist sie aus. Entknüpfte Identitäten verknüpft ein Lauf nicht erneut, gelöschte legt er nicht
neu an, bis jemand die Sperre aufhebt (`source.block.lift`).

## Quelldatei schützen

**Anlass:** vor dem Anbinden einer CSV-Quelle. **Pflichtkonfiguration des Betreibers.**

**Voraussetzungen:** Der Betreiber verwaltet die Rechte an der Datei auf dem Server.

**Schritte:**

1. **Schreibbar** ist die Datei nur für das liefernde System und den Betreiber.
   **Lesbar** ist sie nur für den Prozess der Anwendung: Kein anderes Konto des Servers liest sie.
2. Sie gehört mit ihrer Bindung genau einem Mandanten; der Pfad ist absolut.
3. Ersetzen Sie sie durch **Umbenennen**, nie durch Überschreiben.
4. Liefern Sie CSV nach RFC 4180 in UTF-8 mit Kopfzeile.

**Erfolg:** Ein [Probelauf](#einen-lauf-der-quelle-ausführen-und-freigeben) liest die Datei. Ob die Rechte eng genug
sind, prüft das System nicht; prüfen Sie sie selbst.

**Wenn es scheitert:** Der Probelauf endet mit `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`, `SOURCE_LIMIT_EXCEEDED`
oder `SOURCE_COLUMN_MISSING`; prüfen Sie Pfad, Rechte, Format und Spalten.

**Grenzen:** Wer die Datei bearbeitet, wirkt wie die Quelle; begrenzt wird er allein durch Schutzschwellen und den
Ausschluss der Beteiligten.

## SAP SuccessFactors als führende Quelle anbinden

**Wann:** wenn Identitäten aus SAP SuccessFactors kommen sollen. Die Quelle liest nur.

**Voraussetzungen:**

- Ihr Mandant führt Personen und Beschäftigungsverhältnisse in Employee Central. Das gilt auch für das
  Zurückschreiben.
- Die [Rechte im Quellsystem sind begrenzt](betrieb-rechte-im-ziel.md#rechte-im-quellsystem-begrenzen) (Pflicht).
- Der [OAuth-Client ist an die technische Identität
  gebunden](betrieb-rechte-im-ziel.md#oauth-client-an-die-technische-identität-binden) (Pflicht).
- Ein Schlüsselpaar, dessen Zertifikat in SAP SuccessFactors für Ihre Anwendung registriert ist; der private Schlüssel
  liegt in Ihrer Secret-Verwaltung. Eine etwaige IP-Beschränkung lässt Ihre Server zu.
- Die Anwendung bindet `open-iam-source-successfactors` ein.

**Schritte:**

1. Der Betreiber [übergibt die Quellbindung](#betreiberbindungen-übergeben): `adapterType` `successfactors`,
   `location` `https://<Host der Schnittstelle>/<companyId>`, `endpoints` (auch für das Token), den Verweis auf den
   privaten Schlüssel in `secretRefs` und in `settings` `companyId`, `clientId` und `technicalUserId`.
2. Ermitteln Sie in Ihrem Mandanten, welche Objekte und Felder die gewünschten Angaben tragen, auch eigene Felder, und
   welcher Auswahlwert welche Art einer E-Mail-Adresse ist. Raten Sie nicht; Werte aus Beispielen anderer Mandanten
   gelten bei Ihnen nicht.
3. Schlagen Sie die Konfiguration vor und lassen Sie sie freigeben, wie bei
   [jeder Quelle](#eine-führende-quelle-anbinden). Jede Spalte ist eine
   [Feldadresse](#nachschlagen-feldadressen-in-sap-successfactors), das Korrelationsmerkmal üblicherweise
   `EmpEmployment.personIdExternal`.
4. Wählen Sie das Feld für das Austrittsdatum. Es zählt als **letzter Tag**. Es muss je Beschäftigungsverhältnis als
   Datum geführt sein; auch ein eigenes Feld geht. `EmpEmployment.lastDateWorked` ist der letzte Arbeitstag, kann aber
   leer sein; `EmpEmployment.endDate` ist das Beendigungsdatum und gilt hier als letzter Tag. Prüfen Sie, was bei Ihnen
   darin steht: Steht dort der erste Tag danach, gilt ein Verhältnis einen Tag zu lange als laufend, und ein
   Austrittsdatum, das aus `endDate` folgt, liegt einen Tag zu spät.

   Ob ein Verhältnis **beendet** ist, richtet sich immer nach `EmpEmployment.endDate` (vor dem Tag des Laufs in der
   Zeitzone der Installation), nicht nach Ihrem Feld:

   - Gibt es noch ein laufendes oder künftiges, entsteht ein Austrittsdatum nur, wenn jedes davon in Ihrem Feld eines
     trägt; es gilt das späteste.
   - Sind alle beendet, entsteht immer eines: das späteste, wobei ein Verhältnis ohne Wert in Ihrem Feld mit seinem
     `endDate` zählt. Es wirkt auch, wenn der Datensatz sonst nicht eindeutig ist (`INVALID`): Dann wird allein der
     Austritt angewandt, wenn er neu ist oder früher liegt als bisher.
5. Prüfen Sie mit einem [Probelauf](#einen-lauf-der-quelle-ausführen-und-freigeben).

**Bewerber:** Beschäftigungsverhältnisse aus dem Onboarding, deren Einstellung nicht abgeschlossen ist
(`hiringNotCompleted`), liest die Quelle nicht. Prüfen Sie das mit einem Bewerber im Test-Mandanten.

**Vor dem produktiven Einsatz an einem Test-Mandanten prüfen:** Das Framework ist allein gegen eine Nachbildung der
Schnittstelle geprüft. Legen Sie eine künftig eintretende Person, eine ausgetretene, einen künftigen Austritt, eine
Person mit zwei Beschäftigungsverhältnissen und eine inaktive an und prüfen Sie, dass der Probelauf jede so zeigt, wie
Sie es erwarten.

**Erfolg:** Der Probelauf nennt je Person einen Datensatz mit den erwarteten Werten.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| `SOURCE_UNAVAILABLE` | Bindung, Schlüssel, Rechte, IP-Beschränkung oder Ratengrenze prüfen; auch eine Entität, die sich nicht vollständig seitenweise lesen lässt, ein nicht lesbares oder leeres `hiringNotCompleted`, kein einziges Beschäftigungsverhältnis, ein Mandant ohne Employee Central oder eine fehlende Eigenschaft `endDate`, `isECRecord` oder `assignmentClass` |
| `SOURCE_COLUMN_MISSING` | Objekt oder Feld gibt es im Mandanten nicht; nach Änderungen am Datenmodell die Metadaten der Schnittstelle auffrischen (`refreshMetadata`) |
| `SOURCE_LIMIT_EXCEEDED` | Zu große Menge, auch eine Abfrage mit 300 000 Sätzen oder mehr; es wurde nichts geändert, und jeder Lauf endet so |
| Datensatz `INVALID` | Die Angabe ist nicht eindeutig: mehrere passende Sätze, mehrere laufende Beschäftigungsverhältnisse ohne vorrangiges oder mehrere verschiedene Werte eines Verhältnisses |
| Felder unerwartet leer | Der technischen Identität fehlt ein Ansichtsrecht; geben Sie einen angehaltenen Lauf nicht frei, bevor das geklärt ist |

**Weicht Ihr Betrieb ab:** `assignmentClasses` in `settings` bestimmt, welche Beschäftigungsarten zählen
(Voreinstellung `ST` und `GA`). Kommt das Zugriffstoken von einem Identity Provider oder über OpenID Connect, übergeben
Sie dem Adapter bei der Konstruktion eine eigene `SuccessFactorsTokenSource`.

**Grenzen:** Jeder Lauf liest den Vollbestand; eine Änderungs-Übernahme gibt es nicht. Die gelesenen Objekte stammen
nicht aus demselben Augenblick. Generische Objekte ohne gleichbleibende Seitenfolge liest die Quelle nicht.

## Angaben nach SAP SuccessFactors zurückschreiben

**Wann:** wenn etwa die dienstliche E-Mail-Adresse oder der Benutzername im Personalsystem stehen soll. Geändert werden
allein Angaben **vorhandener** Personen und Benutzer. Es wird nie jemand angelegt, deaktiviert oder gelöscht und nie ein
Wert entfernt; Sperre und Austritt bewirken dort nichts. Bewerber mit nicht abgeschlossener
Einstellung und inaktive Benutzer werden nicht beschrieben. Findet ein Auftrag, der schreiben soll, keine
Beschäftigungsverhältnisse (etwa ohne Employee Central), scheitert er, ebenso die Bestandsaufnahme.

**Voraussetzungen:**

- Die [Rechte im Ziel sind begrenzt](betrieb-rechte-im-ziel.md#sap-successfactors-successfactors) (Pflicht).
- Ein eigener, nicht der Quelle gehörender
  [OAuth-Client ist an diese Identität
  gebunden](betrieb-rechte-im-ziel.md#oauth-client-an-die-technische-identität-binden) (Pflicht).
- Kein anderer Abgleich in SAP SuccessFactors (etwa ein HRIS-Sync) überschreibt die Felder, die Sie schreiben.
- Die Anwendung bindet `open-iam-connector-successfactors` ein.

**Schritte:**

1. Der Betreiber nimmt das Ziel in die Zielkonfiguration (`targetType` `successfactors`, `settings` `companyId`,
   `clientId`, `technicalUserId`) und [übergibt die Zielbindung](#betreiberbindungen-übergeben).
2. [Legen Sie die Abbildung vor](#ein-ziel-einrichten-und-ändern): `scope.companyId`, Objektklasse `person`, als
   Abgleichsmerkmal eine Feldadresse, die genau eine Person bestimmt (Voreinstellung `PerPerson.personIdExternal`), und
   je
   Attribut eine [Feldadresse](#nachschlagen-feldadressen-in-sap-successfactors), etwa
   `PerEmail[emailType=<Ihr Wert>].emailAddress`. Positivliste, Zuordnungen und Löschen gibt es hier nicht.
3. Soll der Benutzername geschrieben werden (`User.username`), [schalten Sie das Feld
   frei](#ein-gesperrtes-feld-freischalten). Mit ihm melden sich Menschen an; klären Sie die Folgen vorher.
4. Eine zweite Person gibt frei.
5. Ordnen Sie [die vorhandenen Personen zu](#vorhandene-konten-übernehmen) oder schalten Sie die automatische
   Erstübernahme ein. Ohne Zuordnung schreibt kein Auftrag; er endet dauerhaft fehlgeschlagen. Beschränken Sie mit der
   Kontoregel der Abbildung die Aufträge auf Identitäten, die es in SAP SuccessFactors gibt.
6. Prüfen Sie an wenigen Personen eines Test-Mandanten, dass allein die abgebildeten Felder geändert sind.

**Kein Kreislauf:** Was eine führende Quelle desselben Mandanten aus SAP SuccessFactors bei jedem Lauf liest, schreibt
das Ziel nicht; die zweite der beiden Konfigurationen wird abgewiesen. Zwei Arten einer E-Mail-Adresse
(`emailType`) gelten als verschieden. Die Haupt-Adresse (`isPrimary`) und eine Art gelten nicht als verschieden.
Überträgt SAP SuccessFactors selbst ein Feld in ein anderes, erkennt das Framework das nicht.

**Erfolg:** Der Auftrag ist `VERIFIED`; die Werte stehen in SAP SuccessFactors.

**Wenn es scheitert:**

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| `CONNECTOR_CONFIGURATION_INVALID` | Gesperrtes oder nicht freigeschaltetes Feld, nicht schreibbares Objekt oder Kreislauf mit einer Quelle |
| `TARGET_DEFINITION_MISSING` | Keine Person bzw. kein Benutzer zum Abgleichsmerkmal, oder Objekt oder Feld fehlt im Mandanten |
| `MAPPING_VIOLATION` | Objekt nicht schreibbar, Auswahl nennt nicht alle Schlüssel, oder beim Anlegen eines Satzes fehlt ein Pflichtfeld |
| `OPERATION_UNSUPPORTED` | Das Feld ist im Mandanten nicht änderbar, oder der Benutzer ist inaktiv |
| `OPERATION_REJECTED` | SAP SuccessFactors lehnt den Wert ab; andere Sätze desselben Auftrags können geschrieben sein |
| `MATCH_AMBIGUOUS` | Mehrere Personen oder mehrere Beschäftigungsverhältnisse ohne vorrangiges |
| `INSUFFICIENT_RIGHTS` | Der technischen Identität fehlt das Recht am Feld |

**Grenzen:** Zeitlich gestaffelte Angaben (etwa Namen oder Job-Daten) schreibt der Connector nicht. Für eine Identität,
die noch nicht eingetreten ist, entsteht kein Auftrag. Hat die Identität keinen Wert, bleibt das Feld, wie es ist; die
anderen Felder desselben Auftrags werden geschrieben, und der Auftrag ist `VERIFIED`. Bei Sperre und Austritt ist der
Auftrag `VERIFIED`, ohne dass etwas geschrieben oder gelesen wurde; die Sperre wirkt im Ziel nicht. Beim Löschen einer
Identität bleiben die geschriebenen Angaben in SAP SuccessFactors.

## Nachschlagen: Feldadressen in SAP SuccessFactors

`Entität.Eigenschaft`, wahlweise mit Auswahl der Sätze: `Entität[Eigenschaft=Wert,…].Eigenschaft`. Die Namen sind die
der Schnittstelle Ihres Mandanten, auch eigene Felder.

| Beispiel | Bedeutung |
|---|---|
| `EmpEmployment.personIdExternal` | Personenkennung |
| `EmpEmployment.startDate`, `.endDate`, `.lastDateWorked` | Eintritt und mögliche Austrittsfelder; als Austrittsfeld über die Beschäftigungsverhältnisse zusammengefasst |
| `PerPersonal.firstName` | heute geltender, sonst nächster künftiger Stand |
| `EmpJob.managerId` | Benutzerkennung der Vorgesetzten |
| `PerEmail[emailType=<Wert>].emailAddress` | Adresse einer Art; den Wert liefert die Auswahlliste Ihres Mandanten |
| `PerEmail[isPrimary=true].emailAddress` | Haupt-Adresse (nur lesend sinnvoll) |
| `User.username` | Benutzername |

Beim Schreiben nennt die Auswahl genau die Schlüssel des Objekts neben der Person (bei `PerEmail` `emailType`).

## Provisionierungsaufträge überwachen und entscheiden

**Anlass:** laufend; sofort, wenn ein Auftrag in der Quarantäne steht, etwa ein Entzug beim Austritt: Bis zur
Entscheidung behält das Konto den Zugriff.

**Voraussetzungen:** Der Port `ProvisioningOrderPort` (auch ohne Identitätsverwaltung nutzbar). Zum Lesen
`provisioning.order.read` **und** `object.read`, beide am Quellobjekt; zum Entscheiden `provisioning.order.decide` je
Auftrag. Mit Identitätsverwaltung braucht das Entscheiden eine zugeordnete, aktive Identität der Art `PERSON`, und
**niemand entscheidet über einen Auftrag zu einer Identität der eigenen Person.** Bei gelöschtem Quellobjekt
entscheidet die Policy auf Typebene.

**Überwachen:**

1. Werten Sie die Audit-Ereignisse `PROVISIONING_RESULT` aus: `VERIFIED` (erfolgreich), `PERMANENT_FAILURE`,
   `QUARANTINED`. Sie nennen den Auftrag und den Ursachencode.
2. Alarmieren Sie zusätzlich anhand der Metrik `iam.connector.operation` (`connector_type`, `outcome`).
3. Listen Sie die Aufträge mit `list`, wahlweise gefiltert nach `targetId`, `state` und `subjectId` (alle Angaben
   gelten zugleich), oder lesen Sie einen mit `read`.
   [Was ein Auftrag zeigt](#nachschlagen-was-ein-auftrag-zeigt).

**Entscheiden:**

1. Lesen Sie den Auftrag, suchen Sie den [Ursachencode](#nachschlagen-ursachencodes-eines-auftrags) und beheben Sie die
   Ursache.
2. Rufen Sie `decide` mit der `orderId`, `RESUME` oder `DISCARD`, der gelesenen `version` als erwarteter Version und
   einer [`commandId`](komposition.md#wiederholungen-sicher-machen) auf. **Wiederaufnehmen:** Der Auftrag liest zuerst
   den Zustand im Ziel und schreibt nur, was fehlt; die Versuche beginnen neu. **Verwerfen:** Er ruft das Ziel nicht
   mehr auf.

   > **Verwerfen ändert im Ziel nichts.** Sollte der Auftrag deaktivieren, löschen, entziehen oder einen Wert
   > zurücknehmen, bleiben Konto, Zuordnung bzw. Wert bestehen, und eine austretende oder gesperrte Person behält den
   > Zugriff. Erledigen Sie die Aufgabe erst mit [dem neu gestellten Auftrag](#einen-verworfenen-auftrag-neu-stellen);
   > entziehen Sie bis dahin im Ziel selbst, was nicht bestehen bleiben darf.
3. Nach einem Ausfall des Ziels oder einer [gescheiterten
   Transportabsicherung](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben), etwa durch ein
   abgelaufenes Zertifikat, beheben Sie zuerst die Ursache. Danach nehmen Sie alle Aufträge des Ziels in der Quarantäne
   mit `RETRIES_EXHAUSTED` oder `TRANSPORT_NOT_SECURED` gemeinsam wieder auf: `resumeTarget` mit `targetId` und
   `commandId`. Dafür brauchen Sie `provisioning.order.decide` für wenigstens einen Quelltyp einer Abbildung des Ziels,
   **auch wenn gerade kein Auftrag wartet**; je Auftrag wird die Berechtigung erneut geprüft. Das Ergebnis nennt je
   Auftrag, den Sie lesen dürfen, `RESUMED` oder `REJECTED`, bei `REJECTED` mit dem Code `ACCESS_DENIED`,
   `FOUR_EYES_VIOLATION` (eigene Person) oder `PROVISIONING_RESUME_REJECTED`. Fehlen Aufträge, die Sie nicht lesen
   dürfen, ist `restrictedToReadable` wahr. Ohne wartende Aufträge ist die Liste leer.

**Erfolg:** Audit `PROVISIONING_DECISION` (`RESUMED` bzw. `DISCARDED`); ein wiederaufgenommener Auftrag endet
`VERIFIED`. Ein verworfener ist damit nicht erledigt, siehe oben.

**Teilweise ausgeführt:** Deaktivieren, Löschen, Entziehen und das
[Zurücknehmen eines Werts aus einem freigeschalteten Feld](#ein-gesperrtes-feld-freischalten) führt ein Auftrag auch
dann aus, wenn ein anderer Teil scheitert, etwa eine Zuordnung außerhalb der Positivliste, eine fehlende Rolle oder ein
abgewiesener Wert. Er endet trotzdem nie `VERIFIED`. Neue Zuordnungen, das Aktivieren und neue Werte freigeschalteter
Felder führt er erst aus, wenn alle Entzüge gelungen sind; scheitert einer, vergibt der Auftrag in diesem Ziel keine
neuen Rechte. Das gilt bei jeder Zielart.
Prüfen Sie im Ziel, was ausgeführt ist, und beheben Sie die Ursache des Rests. Entzüge unterbleiben nur,
wenn der Entzug selbst nicht möglich ist, etwa ohne Verbindung, an einem nicht verwalteten Objekt, bei gescheitertem
Selbsttest eines Connectors, der ihn führt (der Keycloak-Connector), oder wenn das Zielsystem ihn abweist.

**Tresor oder Schlüssel der Pseudonyme nicht verfügbar:** Ein Auftrag führt die Entzüge aus, die keinen Klartext
brauchen, und schreibt sonst nichts; auch einschränkende Felder ändert und leert er nicht, denn das ist kein Entzug. Ein
Entzug unterbleibt, wenn er den Klartext braucht: um das Objekt zu adressieren, um zurückzunehmende Werte zu bestimmen
oder um bei einem Ziel, das nur als Ganzes ersetzt, ein Feld mitzusenden, das das Ziel beim Lesen nicht liefert. Führt
der Auftrag zu einem rückführbaren Attribut der Abbildung einen Wert, den verlangten oder den zuletzt bestätigten, endet
er solange nie `VERIFIED`, auch wenn alle Entzüge gelungen sind und er den Wert nicht ins Ziel schreibt. Er wird
wiederholt und geht nach erschöpften Wiederholungen in die Quarantäne, meist mit `RETRIES_EXHAUSTED`. Ausgenommen ist
ein verwaltetes Konto, das im Ziel nicht mehr besteht: Deaktivieren, Löschen und das Entziehen beim Austritt, bei
Beurlaubung oder Sicherheitssperre enden dann ohne Schreiben `VERIFIED`, auch nachdem der Auftrag das Konto selbst
gelöscht hat. Stellen Sie den Tresor wieder her, nehmen Sie die Aufträge wieder auf und prüfen Sie bis dahin im Ziel, ob
ein Entzug aussteht.

**Policy nicht auswertbar:** Ein Auftrag führt seine Entzüge aus, auch wenn die Policy für eine Änderung oder das
Anlegen nicht auswertbar ist, und wiederholt diesen Teil später. Der Fehler zählt nicht als Versuch; der Entzug, den
derselbe Versuch ausgeführt hat, zählt als einer. Weitere Wiederholungen, die nur an der Policy scheitern,
zählen weder als Versuch noch als lesende Wiederholung.

**Rückführung verweigert oder nicht möglich:** Verweigert die Policy die Rückführung für das Ziel, oder fehlt für ein
Attribut der Tresoreintrag oder ist sein Schlüssel vernichtet, führt der Auftrag seine Entzüge aus, auch wenn er nur
entzieht und das Attribut unverändert ist. Danach endet er dauerhaft mit `MAPPING_VIOLATION`, nie `VERIFIED`, ohne
Wiederholung; eine Wiederaufnahme endet so wieder, bis Eintrag oder Schlüssel wiederhergestellt sind. Fehlt bei
mehreren Attributen nur vorübergehend ein Schlüssel, wiederholt er wie beim Tresorausfall; ist ein anderes dauerhaft
nicht rückführbar, gilt das Dauerhafte.

**Wenn es scheitert:**

Geprüft wird in der Reihenfolge Berechtigung, Version, Zustand, dann die übrigen Bedingungen.

| Fehlerbild | Ursache und Abhilfe |
|---|---|
| `ACCESS_DENIED` | Keine Berechtigung (auch beim Lesen eines unbekannten Auftrags oder eines anderen Mandanten); der Auftrag bleibt unverändert. Bei `resumeTarget`: keine Berechtigung für das Ziel, auch ohne Abbildung, oder für keinen wartenden Auftrag |
| `OBJECT_VERSION_CONFLICT` | Der Auftrag hat sich geändert: neu lesen und erneut entscheiden |
| `PROVISIONING_ORDER_STATE_INVALID` | Der Auftrag ist nicht in der Quarantäne |
| `FOUR_EYES_VIOLATION` | Auftrag zur eigenen Person: eine andere Person entscheidet; eine Sammel-Wiederaufnahme wirkt auf die übrigen und scheitert so, ohne etwas zu ändern, wenn alle wartenden die eigene Person betreffen |
| `IDENTITY_CONTEXT_MISSING` | Principal [zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen) |
| `PROVISIONING_RESUME_REJECTED` | `PRIVILEGE_EXCEEDED`, `SCOPE_VIOLATION`, überholt oder Zuordnung entfallen: nur verwerfen; sollte er etwas [entziehen oder zurücknehmen](#ein-gesperrtes-feld-freischalten), danach Ursache beheben und [neu stellen](#einen-verworfenen-auftrag-neu-stellen) (ein überholter hat schon einen Nachfolger) |
| `COMMAND_ID_CONFLICT` | `commandId` mit anderen Eingaben verwendet |
| `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE` | Policy bzw. Datenhaltung prüfen |

**Zustände:** `PENDING`, `IN_PROGRESS`, `RETRYABLE` und `RECONCILING` laufen selbsttätig weiter; `QUARANTINED` wartet
auf eine Entscheidung; `VERIFIED` und `DISCARDED` sind abgeschlossen (ein verworfener lässt sich neu stellen).
`HELD` heißt: nach einem Restore zurückgehalten. Der Auftrag würde ein Konto anlegen oder aktivieren oder ein Recht
geben. Er wartet, bis ein Security Officer die zurückgehaltenen Aufträge freigibt; Aufträge zur eigenen Person gibt
eine andere Person frei. Entzüge führt das Framework trotzdem aus, und das Warten zählt nicht als Versuch.
Wiederholt wird höchstens `PROVISIONING_MAX_ATTEMPTS` (8) mal mit wachsendem Abstand. Aufträge desselben Kontos laufen
nacheinander, ebenso Änderungen an einem Zielobjekt, das mehrere Konten betreffen, etwa an der Mitgliederliste einer
Gruppe. Das gilt nicht für Änderungen, die Sie oder andere Systeme im Ziel vornehmen.

**Grenzen:** In einem gesperrten Mandanten ruht alles. Ein jüngerer Sollzustand verwirft ältere Aufträge. Der Erfolg
einer Zuweisung oder Anfrage sagt nichts über das Ziel; das zeigt allein der Auftrag.

## Einen verworfenen Auftrag neu stellen

**Anlass:** Ein verworfener Auftrag sollte deaktivieren, löschen, entziehen oder einen Wert zurücknehmen, oder er
hindert das
[Löschen einer Identität](identitaeten-verwalten.md#eine-identität-löschen).

**Voraussetzungen:** Der Auftrag ist `DISCARDED` und der jüngste für Ziel und Objekt (`superseded` ist falsch), das
Quellobjekt besteht, und das Ziel ist nicht entfernt. Berechtigung `provisioning.order.decide`; mit
Identitätsverwaltung eine zugeordnete, aktive Identität, und nicht für die eigene Person.

**Schritte:**

1. Beheben Sie die Ursache, deretwegen Sie verworfen haben.
2. Rufen Sie `decide` mit der `orderId`, `RENEW`, der gelesenen `version` und einer `commandId` auf.
3. Verfolgen Sie den neuen Auftrag mit `list` (Filter `subjectId`, `targetId`).

**Erfolg:** Audit `PROVISIONING_DECISION` (`RESUMED`, Ursache `RENEWED`); der neue Auftrag endet `VERIFIED`. Er liest
zuerst den Zustand im Ziel und schreibt nur, was fehlt, auch nach einer Korrektur von Hand. Er trägt den heute
geltenden Sollzustand, nicht den des verworfenen.

**Wenn es scheitert:** `PROVISIONING_ORDER_STATE_INVALID` (nicht verworfen, nicht der jüngste, Quellobjekt gelöscht oder
Ziel entfernt), `FOUR_EYES_VIOLATION`, `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`. Endet der neue Auftrag in der
Quarantäne, entscheiden Sie über ihn wie oben.

## Abweichungen im Ziel (Drift) behandeln

**Anlass:** Jemand ändert verwaltete Konten oder Zuordnungen direkt im Ziel, etwa bei einem Vorfall.

> **In der Voreinstellung setzt das Framework solche Änderungen zurück.** `DRIFT_POLICY` = `RECONCILE_MANAGED`: Bei
> verwalteten Zielobjekten entsteht ein neuer Auftrag, der den Sollzustand wiederherstellt. **Wer im Ziel einen Zugriff
> entfernt, den das Framework noch verlangt, bekommt ihn zurück.** Entziehen Sie deshalb immer im Framework (Zuweisung
> beenden, [Identität sperren](identitaeten-verwalten.md#eine-identität-sofort-sperren)).

**Schritte:**

1. Legen Sie je Installation fest: `RECONCILE_MANAGED` (zurückführen) oder `REPORT_ONLY` (nur erkennen und als
   `DRIFT_DETECTED` auditieren, ohne Auftrag). Der Abstand der Prüfung ist `DRIFT_CHECK_INTERVAL` (24 h je Ziel und
   Abbildung). Scheitert das Lesen des Ziels, entsteht weder Auftrag noch Ereignis, und der Aufruf endet ohne
   Fehlercode; ob und wann die Prüfung erneut liest, legt die Spezifikation nicht fest. Fremde Gruppen als Objekte liest
   und meldet die Prüfung nicht.
2. Werten Sie die Audit-Ereignisse aus: `DRIFT_DETECTED` (je Abweichung eines verwalteten Objekts, ohne Angabe
   `drift`) und `DRIFT_REPORTED`. Dessen Angabe `drift` nennt das Ziel und unter `finding`, worum es geht:

   | `finding` | Bedeutung | Weitere Angaben |
   |---|---|---|
   | `OUTSIDE_MAPPING` | Konten oder Zuordnungen außerhalb der Abbildung, die die Prüfung liest | `count` |
   | `ACCOUNT_MISSING` | Ein verwaltetes Konto ist [im Ziel gelöscht](#ein-im-ziel-gelöschtes-konto-ersetzen) | `identityId`, `accountRef`; `found` sagt, ob ein anderes an seiner Stelle steht, dann auch `foundAccountRef` |
   | `ADMINISTRATIVE_RIGHTS` | Ein Konto eines Programms trägt Verwaltungsrechte | `identityId`, `accountRef` |
   | `ACCOUNT_REPLACED` | Ein Konto, das nicht das bisherige war, hat das Framework neu geschrieben | `identityId`, `accountRef` |

3. Welches Konto im Ziel gemeint ist, sehen Sie in der [Bestandsaufnahme](#vorhandene-konten-übernehmen) des Ziels bei
   der genannten Identität. `accountRef` und `foundAccountRef` sind Suchwerte ohne Namen und Zielkennung; gleiche Werte
   meinen dasselbe Konto. Sie fehlen, wenn die Schlüsselverwaltung dafür nicht erreichbar war.
4. Gewollte Änderungen vollziehen Sie im Framework nach (Zuweisung, Abbildung), sonst werden sie überschrieben.

**Erfolg:** Bei `RECONCILE_MANAGED` endet der neue Auftrag `VERIFIED`.

**Wenn es scheitert:** Der neue Auftrag folgt denselben
[Zuständen und Ursachencodes](#provisionierungsaufträge-überwachen-und-entscheiden) wie jeder.

**Grenzen:**

- Bis zur nächsten Prüfung bleibt die Änderung im Ziel bestehen.
- Verglichen wird nur, was die Abbildung nennt. Objekte außerhalb der Abbildung und Zuordnungen außerhalb der
  Positivliste werden höchstens gemeldet, nie geändert. Bei Keycloak werden Rollen von Clients, die die Positivliste
  nicht nennt, und die Standard-Rolle des Realms nicht gemeldet.
- Zielobjekte, die weder ein Konto sind noch ein Auftrag führt, etwa fremde Gruppen, meldet die Prüfung nicht.
- Unbestimmte berechnete Werte vergleicht und korrigiert sie nicht.
- Ein selbst aktiviertes neues Active-Directory-Konto gilt nicht als Drift, solange das Framework es nicht selbst
  deaktiviert hat.

## Verweise auf gelöschte LDAP-Konten entfernen

**Anlass:** Nach dem Löschen oder Umbenennen eines Kontos in einem LDAP-Ziel, vor allem für Verweise nach Namen wie
`memberUid`, die das Verzeichnis nicht nachzieht. Das Framework sucht und entfernt nie selbsttätig.

**Voraussetzungen:**

- ein eigenes Konto im Verzeichnis, in der Zielbindung unter
  [`referenceSecretRefs`](#betreiberbindungen-übergeben) ([Rechte](betrieb-rechte-im-ziel.md#ldap-ldap)),
- die vom Betreiber festgelegten Basen in der Zielbindung ([`referenceScope`](#betreiberbindungen-übergeben)),
- zum Entfernen eine angebundene und erreichbare Schlüsselverwaltung (`LookupKeyProvider`),
- die Berechtigungen `provisioning.reference.read` zum Suchen und `provisioning.reference.remove` zum Entfernen,
- der frühere DN bzw. Name. Halten Sie ihn vor dem Löschen oder Umbenennen fest; das Framework nennt ihn danach nicht.

**Schritte:**

1. Rufen Sie `find` des Ports `TargetReferencePort` auf, mit `targetId` und:
   - `formerDn` und den Attributen für DN-Verweise (`dnAttributes`, etwa `member`, `uniqueMember`),
   - `formerNames`, den Attributen für Namen (`nameAttributes`, etwa `memberUid`) und, um eine Neuvergabe zu erkennen,
     `accountBaseDns` und `accountNameAttribute` (etwa `uid`),
   - `searchBaseDns`: jede Basis, in der Sie suchen.

   Jede genannte Basis muss gleich einer festgelegten sein oder darunter liegen: `searchBaseDns` unter den Suchbasen,
   `accountBaseDns` und `formerDn` unter den Konto-Basen. Ein DN gehört allein in `formerDn`: Ein Eintrag in
   `formerNames` mit `=` wird abgewiesen, auch wenn er ein gewöhnlicher Name ist. `dnAttributes`, `nameAttributes` und
   `accountNameAttribute` sind Attributbezeichnungen, und `remove` nimmt höchstens 1000 Verweise je Aufruf.
2. Prüfen Sie `references` und `holders`. **Steht unter `holders` ein Eintrag, trägt inzwischen ein anderes Konto den
   Namen oder DN.** Ein Verweis kann dann zu ihm gehören; klären Sie das je Verweis.
3. Rufen Sie `remove` mit derselben Anfrage, den ausgewählten Verweisen und `findingsDigest` auf. Verweise mit einem
   Wert aus `holders` entfernt das Framework nur mit `includeHeld`.

**Erfolg:** Jeder Verweis ist `REMOVED` oder war es schon (`NOT_FOUND`); das Audit führt `REFERENCE_REMOVAL`.

**Was das Audit nennt:** je Verweis den Eintrag (`entryRef`), den entfernten Wert (`valueRef`) und das Attribut, dazu
das frühere Konto (`accountRef`, nur wenn der Aufruf den früheren DN nennt; beim Entfernen allein nach Namen nennt
`valueRef`, auf wessen Verweise es sich bezieht), nie Namen, DN oder anderen eingegebenen Text im Klartext. Auch ein
abgewiesenes Entfernen nennt sie; das Attribut nur, wenn der Verweis im Verzeichnis gefunden war. Ein unbekanntes
Ziel erscheint als `-`. Die drei
Angaben sind Suchwerte: HMAC-SHA-256 unter dem Schlüssel `keyId` Ihrer Schlüsselverwaltung (Zweck `ACCOUNT_EXEMPTION`)
über das kanonische JSON-Array `["account-exemption", Mandant, targetId, "ID", DN]` für einen DN und
`["account-exemption", Mandant, targetId, "NAME", Name]` für einen Namen (nach NFC). Um zu klären, wessen Verweise
entfernt wurden, bilden Sie den Suchwert des fraglichen Namens oder DN und vergleichen. Er gleicht nur in genau der
Schreibweise des Aufrufs: `formerDn` so, wie er übergeben wurde, Einträge und Werte so, wie `find` sie geliefert hat.
Andere Groß- und Kleinschreibung, Leerzeichen oder Maskierung ergeben einen anderen Suchwert. Das
geht nur, solange der Schlüssel besteht; vernichten Sie ihn nicht, bevor Sie solche Einträge nicht mehr brauchen.

**Wenn es scheitert:**

| Fehlerbild | Abhilfe |
|---|---|
| `REFERENCE_STATE_CHANGED` | Der Stand hat sich geändert: erneut suchen und prüfen |
| `REFERENCE_NAME_IN_USE` | Ein anderes Konto trägt den Wert: Verweise prüfen, dann bewusst mit `includeHeld` |
| `KEPT` | Das Verzeichnis lässt den Wert nicht entfernen, etwa den einzigen `member` einer Gruppe: von Hand ersetzen |
| `ACCESS_DENIED` | Berechtigung fehlt, oder eine Basis bzw. `formerDn` liegt außerhalb der festgelegten Basen |
| `SCHEMA_VALIDATION_FAILED` | Anfrage unvollständig, Name mit `=`, keine Attributbezeichnung, mehr als 1000 Verweise oder ein Verweis, den `find` nicht so geliefert hat |
| `CONNECTOR_CONFIGURATION_INVALID` | Die Zielbindung nennt keine `referenceSecretRefs` oder kein vollständiges `referenceScope` |
| `PORT_NOT_CONFIGURED` | Für das Ziel ist keine Umsetzung von `TargetReferences` eingebunden, oder beim Entfernen fehlt `LookupKeyProvider` |
| `PRINCIPAL_KEY_UNAVAILABLE` | Schlüsselverwaltung nicht erreichbar: Es wurde nichts entfernt; später wiederholen |

**Nicht gefunden werden** Verweise in Basen und Attributen, die Sie nicht nennen, auch in anderen Datenbanken, Verweise,
die das Konto nicht lesen darf, und Verweise außerhalb des Verzeichnisses, etwa in `sudoers`-Dateien. Ein Konto mit dem
Namen erkennt die Funktion allein unter `accountBaseDns`, und nicht, wenn es erst während des Entfernens entsteht.

## Quellobjekte versorgen, die keine Identitäten sind

**Anlass:** Objekte eines eigenen Typs sollen im Ziel ein Konto erhalten.

**Schritte:** Nennen Sie in der Abbildung eine `ObjectMapping` mit `sourceTypeId` und der Kontoregel `ALL`; `ENTITLED`
ist nur für Identitäten zulässig (`CONNECTOR_CONFIGURATION_INVALID`). Ohne Identitätsverwaltung gilt das für jedes
Quellobjekt.

**Erfolg:** Solange das Objekt besteht und die Kontoregel ein Konto verlangt, ist es im Ziel aktiv, mit den Attributen
der Abbildung.

**Wenn es scheitert:** `CONNECTOR_CONFIGURATION_INVALID` beim Vorlegen; sonst wie bei jedem
[Auftrag](#provisionierungsaufträge-überwachen-und-entscheiden).

**Grenzen:** Solche Objekte haben **keinen Lebenszyklus und keine Zuordnungen**. Das Framework deaktiviert oder löscht
ihr Zielobjekt nie. **Löschen Sie das Quellobjekt, bleibt das Zielobjekt unverändert und ist nicht mehr verwaltet;**
entfernen Sie es im Ziel selbst. Auch Zielobjekte ohne Identität deaktiviert oder löscht das Framework nicht; [Gruppen
räumen Sie selbst auf](#leere-gruppen-im-ziel-aufräumen).

## Active Directory anbinden

**Wann:** Active Directory ist ein eigenes Ziel (`open-iam-connector-active-directory`), getrennt von LDAP; optional.
Der Connector verwaltet **Benutzer** (anlegen, ändern, deaktivieren, reaktivieren, löschen; gelöscht nur, wenn
Sollzustand und Abbildung es verlangen, beim Austritt zuerst deaktivieren) und **Gruppenmitgliedschaften** in
**vorhandenen** Gruppen. Gruppen legt, ändert und löscht er nicht.

**Voraussetzungen:** Der Nachweis des Release gilt für eine AD-kompatible Testinstanz, **nicht für Microsoft Active
Directory**. Prüfen Sie den Connector vor dem Einsatz gegen Ihres, besonders das Anlegen deaktivierter Konten, die
Reaktivierung und die Mitgliedschaften.

1. Binden Sie den Connector ein und stellen Sie die Zugangsdaten über Ihren `SecretProvider` bereit. Adressen und
   Verweise auf Zugangsdaten übergibt der Betreiber als [Betreiberbindung](#betreiberbindungen-übergeben).
   Konfiguration, Abbildung, Geltungsbereich und Positivliste gehören genau einem Mandanten.
2. Entwerfen Sie die Abbildung: als **Geltungsbereich** einen Teilbaum einer Domäne (Suchbasis), in der
   **Positivliste** nur Gruppen, denen Benutzer zugeordnet werden dürfen, nie Administratorengruppen.
3. Richten Sie die [Transportabsicherung](betrieb-transportabsicherung.md) der LDAP-Verbindung ein; ohne sie wird keine
   Verbindung aufgebaut und werden keine Zugangsdaten übertragen.
4. [Begrenzen Sie die Rechte](betrieb-rechte-im-ziel.md#active-directory-active-directory) der technischen Identität;
   die Prüfung im Framework ersetzt das nicht.
5. Richten Sie den Ablauf für das [erste Aktivieren neuer Konten](#neue-active-directory-konten-nutzbar-machen) ein.
6. Erst jetzt [legen Sie die Abbildung vor und geben sie frei](#ein-ziel-einrichten-und-ändern).

**Wenn es scheitert:** Aufträge über Geltungsbereich oder Positivliste hinaus oder an nicht verwalteten Objekten enden
ohne Wirkung im dauerhaften Fehler; nicht verwaltete Benutzer und Zuordnungen bleiben. Zum weiteren Vorgehen siehe
[Provisionierungsaufträge](#provisionierungsaufträge-überwachen-und-entscheiden).

**Grenzen:** Überwachung von Änderungen, Härtung, Passwortvergabe und -synchronisation, Domänen, Vertrauensstellungen
und Richtlinien bleiben beim Betrieb Ihres Active Directory. Entra ID ist ein anderes Ziel.

## Neue Active-Directory-Konten nutzbar machen

**Anlass:** **Das Framework setzt kein Passwort** und legt neue Konten **deaktiviert** an.

**Voraussetzungen:** ein [angebundenes Active Directory](#active-directory-anbinden).

**Schritte:**

1. Richten Sie vor der ersten Zuweisung einen Ablauf ein, mit dem der Betrieb Ihres AD Passwort und erstes Aktivieren
   übernimmt. Sonst kann sich der Benutzer nicht anmelden, auch bei erfolgreichem Auftrag.
2. Aktivieren Sie das Konto. Solange das Framework es nicht selbst deaktiviert hat, verlangt sein Sollzustand weder
   aktiv noch deaktiviert; Ihr Aktivieren gilt nicht als Drift und wird nicht zurückgenommen.

**Erfolg:** Der Benutzer kann sich anmelden.

**Das Framework aktiviert kein Konto, für das das Verzeichnis keinen Zeitpunkt des letzten Setzens eines Passworts
führt** (`pwdLastSet` ist 0). Prüfen Sie diesen Wert auch, wenn das Passwort bei der nächsten Anmeldung geändert werden
soll. Ein Zeitpunkt belegt nicht, dass ein Passwort gesetzt ist; setzen Sie `pwdLastSet` nicht von Hand.

**Wenn die Reaktivierung scheitert:** Fehlt der Zeitpunkt des Passworts oder lehnt das Verzeichnis sie ab, endet der
Auftrag im dauerhaften Fehler (`OPERATION_REJECTED`). Setzen Sie ein Passwort und [entscheiden Sie über den
Auftrag](#provisionierungsaufträge-überwachen-und-entscheiden) (Wiederaufnahme oder Verwerfen). Späteres Deaktivieren
und Reaktivieren nach dem Lebenszyklus führt wieder das Framework aus.

**Grenzen:** Passwortvergabe, Zustellung und erstes Aktivieren bleiben beim Betrieb Ihres Active Directory.

## Nachschlagen: Nicht gesendete Felder beim Entzug

Kennt ein Ziel nur das Ersetzen, sendet der Connector beim Entzug die gelesene Darstellung ohne das Entzogene, auch
ohne zurückgenommene Werte freigeschalteter Felder; behält das Ziel ein fehlendes Feld, sendet er es leer. Ein
Feld, das er nie geschrieben hat und das das Ziel beim Lesen nicht liefert, fehlt dann in der Ersetzung.

| Ziel | Wird ein fehlendes Feld geleert? |
|---|---|
| LDAP, Active Directory | Es stellt sich nicht: Änderungen sind Teiländerungen (Modify) |
| Kubernetes RBAC, Azure RBAC | Der Connector verwaltet allein Zuordnungen, keine Benutzerfelder |
| SCIM mit PATCH | Teiländerung; Mitgliedschaften per PATCH |
| SCIM ohne PATCH | Hängt am Dienst: **prüfen**; Mitgliederlisten werden vollständig zurückgeschrieben |
| Keycloak, AWS IAM, AWS IAM Identity Center, Google, HashiCorp Vault, JDBC | **Prüfen** |
| SAP SuccessFactors | Nein: Der Connector entfernt nie einen Wert und sendet allein die genannten Felder |

Wo „prüfen“ steht, prüfen Sie vor dem Einsatz an Ihrem Ziel, ob es ein fehlendes Feld leert; verlassen Sie sich nicht
darauf, dass das Feld erhalten bleibt.

## Nachschlagen: Wer was festlegt

| Gegenstand | Wer | Weg |
|---|---|---|
| Abbildung eines Ziels mit Geltungsbereich und Positivliste | zwei Personen des Mandanten | `TargetMappingPort` |
| Erstübernahme einschalten | zwei Personen des Mandanten | `TargetAdoptionPort` |
| Erstübernahme ausschalten | eine Person, wirkt sofort | `TargetAdoptionPort` |
| Konfiguration einer führenden Quelle | zwei Personen des Mandanten | `SourcePort` |
| Adressen, Verweise auf Zugangsdaten, Workload-Identität, technische Konten, Pfad der Quelldatei bzw. Mandant der Schnittstelle | **allein der Betreiber** | Betreiberbindung |
| [Erklärung, dass Benutzer bzw. Entities eindeutig sind](#eindeutige-benutzer-und-entities-erklären) | **allein der Betreiber** | Betreiberbindung |
| Übrige Connector-Konfiguration | **allein der Betreiber** | Ihre Konfiguration; kein Port nimmt sie von Principals an |

## Nachschlagen: Eigentumsnachweis je Ziel

| Ziel | Nachweis nach verlorener Antwort | Ausnahme |
|---|---|---|
| Keycloak (Benutzer) | Benutzerattribut, das das User Profile des Realms zulässt (richten Sie es ein) | keine |
| SCIM (`User`, `Group`) | freies einwertiges Kernattribut (`externalId`, wenn ein anderes das Abgleichsmerkmal ist) | Dienst ohne freies Attribut: `ownershipMarker = NONE` |
| LDAP (Benutzer, Gruppen) | freies Attribut, etwa `description` | keine |
| Active Directory (Benutzer) | freies Attribut, etwa `adminDescription` | keine |
| AWS IAM | Tag am Benutzer | Gruppen tragen keine Tags: kein Nachweis |
| AWS IAM Identity Center | freies Attribut (`NickName` bzw. `Description`) | keine |
| Google Workspace / Cloud Identity | eigener Eintrag in `externalIds` bzw. `description` | keine |
| HashiCorp Vault | Eintrag in `metadata` | keine |
| Kubernetes RBAC | vom Connector gewählter Name der Bindung | keine |
| Azure RBAC | vom Connector gewählte Kennung der Rollenzuweisung | keine |
| JDBC `APPLICATION_TABLES` | Zufallsschlüssel oder Kennzeichenspalte | Tabelle ohne beides: `ownershipMarker = NONE` |
| JDBC `ACCOUNTS_AND_ROLES` | Kommentar der Rolle | keine |
| SAP SuccessFactors | entfällt: Der Connector legt keine Personen an | `ownershipMarker = NONE` |

## Nachschlagen: Schema der Abbildung

```text
TargetMapping {
  schemaVersion: 1, scope: { Name: [Text, …] }, objects[] ObjectMapping,
  entitlements[] { entitlement, grants[] }, positiveList[], allowDelete (Voreinstellung false)
}
ObjectMapping {
  sourceTypeId, objectClass, accountRule: { mode: ALL | ENTITLED, conditionAttributeId? },
  correlation: { target, sourceAttributeId, additionalTarget? }, ownershipMarker?, container?, namingAttribute?,
  attributes[] { target, sourceAttributeId },
  disableConvention? { attribute, enabledValue, disabledValue },
  statusColumn?      { column, enabledValue, disabledValue },
  placeholderMemberDn?, namePatterns[]?, releasedFields[]?, auxiliaryClasses[]?,
  table?: { name, keyColumns[], preselectedKeyColumn?,
            assignments?: { name, subjectKeyColumns[], roleColumn } }
}
grant { kind, name, qualifier? }
```

- `scope` ist ein Objekt, in dem jeder Name der Tabelle unten eine Liste von Texten trägt, etwa
  `{ "realm": ["example"] }`.
- `disableConvention` (LDAP) nennt das Attribut, mit dem deaktiviert und aktiviert wird, und seine beiden Werte. Ohne
  sie ist das Verlassen der Entzug der Zuordnungen.
- `auxiliaryClasses` (LDAP, nur bei `inetOrgPerson`) nennt zusätzliche Klassen für neue Einträge; siehe
  [Neuen LDAP-Einträgen Hilfsklassen mitgeben](#neuen-ldap-einträgen-hilfsklassen-mitgeben).
- `statusColumn` (JDBC `APPLICATION_TABLES`) nennt die Spalte und ihre beiden Werte; ohne sie deaktiviert das Ziel
  nicht.
- `table` (JDBC `APPLICATION_TABLES`): `name` ist die Kontentabelle, `keyColumns` ihre Schlüsselspalten,
  `preselectedKeyColumn` die Spalte für einen vorab gewählten Zufallsschlüssel
  ([Eigentumsnachweis](#nachschlagen-eigentumsnachweis-je-ziel)). `assignments` beschreibt die Tabelle der
  Rollenzuordnungen: `name`, die Spalten `subjectKeyColumns`, die auf das Konto verweisen, und `roleColumn` mit der
  Rolle.
- `namePatterns` (JDBC `ACCOUNTS_AND_ROLES`) nennt zulässige Kontonamen, exakt oder als Präfix mit `*` am Ende.
  Bei PostgreSQL sind Namen von Schemas, Tabellen und Spalten und im Modus `ACCOUNTS_AND_ROLES` auch von Konten und
  Rollen höchstens 63 Byte lang, sonst weist das Framework sie ab.
- Ein unbekanntes Feld oder eine andere `schemaVersion` ist `CONNECTOR_CONFIGURATION_INVALID`.
- **Identitäten auf Gruppenklassen:** Bei SCIM (`Group`), LDAP (`groupOfNames`) und Active Directory dürfen Sie
  Identitäten nicht auf eine Gruppenklasse abbilden: Vorlegen und Freigeben scheitern mit
  `CONNECTOR_CONFIGURATION_INVALID`. Überall dürfen Sie Quellobjekte anderer Typen auf die Gruppenklassen des Ziels
  abbilden und Identitäten in Gruppen aufnehmen (`GROUP`).
- Wie Sie Gruppen, Rollen und Dienstkonten Rechte geben, steht unter
  [Rechte an Gruppen, Rollen und Dienstkonten
  vergeben](#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben).


- Ein **Entitlement** ist ein Berechtigungsname einer Rolle. Ein Konto erhält die Vereinigung der `grants` seiner
  Berechtigungen; eine Berechtigung ohne Eintrag wirkt in diesem Ziel nicht.
- Je `sourceTypeId` höchstens eine `ObjectMapping`. Ausdrücke, Konstanten und Umformungen gibt es nicht;
  zusammengesetzte Werte sind berechnete Attribute. Ein Passwort-Attribut ist nie abgebildet.
- Ein `grant` außerhalb der `positiveList` wird beim Vorlegen nicht abgewiesen, sondern erst am Auftrag
  (`PRIVILEGE_EXCEEDED`).
- `correlation` ist das Abgleichsmerkmal; wo das Ziel das Feld festlegt (Keycloak: `username`), gilt allein dieses.
- Bei Keycloak nennt `scope.realm` genau einen Realm, genau so geschrieben, wie Keycloak ihn führt: mit Groß- und
  Kleinschreibung, ohne Unicode-Normalisierung. Zeichen außerhalb von ASCII sind zulässig (`Müller`, `İzmir`). Nicht
  angenommen sind ein leerer Name, ein Name, der mit Leerraum (nach Java, etwa Leerzeichen, Tabulator,
  Zeilenumbruch) beginnt oder endet, auch einer allein aus Leerraum, ein Name mit einem einzelnen Surrogat (einer
  Hälfte eines UTF-16-Paares ohne die andere), ein Name mit einem der Zeichen `:` `/` `?` `#` `@` `!` `$` `&` `(`
  `)` `*` `+` `,` `;` `=` `[` `]` `\`, die Namen `.` und `..`, ein Name über 255 Zeichen (Unicode-Codepunkte), jeder
  Name, der als `master` gilt, und kein oder mehr als ein Name. Als `master` gilt ein Name, wenn er nach Zerlegung
  (NFKD), ohne jedes Zeichen außer `A`–`Z`, `a`–`z`, `0`–`9` und den übrigen lateinischen Buchstaben und mit `A`–`Z`
  kleingeschrieben genau sechs Zeichen hat, und jedes ist der Buchstabe von `master` an seiner Stelle oder ein
  lateinischer Buchstabe außerhalb von ASCII: `Master`, `maſter` (langes `ſ`), `mästér`, `ｍａｓｔｅｒ` (Vollbreite),
  `maßter`, `mæster`, `mas-ter`, auch wenn Keycloak einen Realm `mas-ter` oder `mæster` führt. Angenommen sind etwa
  `Мастер` (kyrillisch), `masters` und `maßer`. Eine solche Abbildung weist das Framework beim Vorlegen und
  Freigeben mit `CONNECTOR_CONFIGURATION_INVALID` ab; erreicht sie dennoch einen Auftrag, endet er dauerhaft mit
  `MAPPING_VIOLATION`, ohne Verbindung zu Keycloak. Führt Keycloak einen angenommenen Namen nicht, endet der erste
  Auftrag mit `TARGET_DEFINITION_MISSING`. Einen Realm, dessen Name mit Leerraum beginnt oder endet, ein einzelnes
  Surrogat enthält oder `.` bzw. `..` ist, erreicht das Framework nicht, auch wenn Keycloak ihn führt.
  Keycloak sucht den Realm nach der Kollation seiner Datenbank; sie kann Groß- und Kleinschreibung, Akzente, Breite,
  ignorierbare Zeichen und Leerzeichen am Ende übergehen und Buchstaben gleichsetzen (`ß` = `s`). Diese Fälle fängt
  die Regel oben ab. Liest die Kollation `master` aus einem Namen, den die Regel nicht als `master` erkennt (etwa
  einen Buchstaben einer anderen Schrift als lateinisch oder einen Buchstaben als zwei), erkennt das Framework das
  nicht: Die Abbildung wird angenommen. Ein Auftrag erhält dann ein Token nur, wenn die Zugangsdaten des Connectors
  im Verwaltungs-Realm gelten, sonst endet er mit `CREDENTIALS_INVALID`. Erhält er eines, findet der
  [Selbsttest](betrieb-rechte-im-ziel.md#keycloak-keycloak) dort den Client `realm-management` nicht, und der Auftrag
  endet mit `INSUFFICIENT_RIGHTS` ohne weiteren Aufruf und ohne Schreiben. Geben Sie dem Client des Connectors
  trotzdem keine Zugangsdaten im Realm `master`.
- Bei Keycloak setzt und vergleicht der Connector `attributes` noch nicht; bei der Anlage sendet er allein den
  Benutzernamen, `enabled` und das Kennzeichen. Einen Benutzer löscht er auch mit `allowDelete` nicht: Für eine
  gelöschte Person deaktiviert der Auftrag das Konto und entzieht die Zuordnungen der Positivliste, das Konto bleibt
  bestehen; ein ausdrücklicher Auftrag zum Löschen an den Connector löscht nicht, er entzieht allein die Zuordnungen
  ([Rechte im Ziel](betrieb-rechte-im-ziel.md#keycloak-keycloak)).
- Bei Keycloak gelten Rollennamen, die `clientId` einer Client-Rolle und Gruppenpfade in genauer Schreibweise, mit
  Groß- und Kleinschreibung. Ein Eintrag der `positiveList`, der sich von der Rolle, dem Client oder der Gruppe in
  Keycloak allein in der Schreibweise unterscheidet, wird nicht zugeordnet: Der Auftrag endet mit
  `TARGET_DEFINITION_MISSING`. Eine gehaltene Zuordnung in anderer Schreibweise liegt außerhalb der Positivliste und
  wird nicht entzogen. Den Benutzernamen vergleicht das Framework ohne Groß- und Kleinschreibung.
- Bei Keycloak nennen Sie die Standard-Rolle des Realms unter keinem ihrer Namen in der `positiveList`
  (`CONNECTOR_CONFIGURATION_INVALID`): `default-roles-` mit dem Realm-Namen in Kleinschreibung ohne Sprache, nach
  Türkisch bzw. Aserbaidschanisch oder nach Litauisch ([Rechte im Ziel](betrieb-rechte-im-ziel.md#keycloak-keycloak)).
  Ein Auftrag, der einen dieser Namen verlangt, endet nach den Entzügen dauerhaft mit `MAPPING_VIOLATION`, wenn die
  Positivliste ihn nennt, sonst mit `PRIVILEGE_EXCEEDED`; zugeordnet wird er nie.
- `attributes`, Abgleichsmerkmal und Kennzeichen nennen kein
  [gesperrtes Feld](#nachschlagen-gesperrte-felder-je-ziel), ein freischaltbares ausgenommen mit Eintrag in
  `releasedFields`.
- Abgleichsmerkmal, `namingAttribute`, JDBC-Schlüsselspalten und jedes Feld, aus dem das Ziel Kennung oder Namen bildet,
  nehmen kein [pseudonymisiertes Attribut](pseudonymisierung.md#die-pseudonymisierung-einrichten)
  (`CONNECTOR_CONFIGURATION_INVALID`). Macht ein Release ein solches Attribut nachträglich pseudonymisiert, enden
  Aufträge zum Anlegen und Ändern mit `MAPPING_VIOLATION`, bis eine neue Abbildung freigegeben ist; Entzüge wirken.

| Ziel | `scope` | `objectClass` | `kind` der Zuordnung | Weitere Felder |
|---|---|---|---|---|
| `keycloak` | `realm` | `user` | `REALM_ROLE`, `CLIENT_ROLE`, `GROUP` | |
| `scim` | | `User`, `Group` | `GROUP` | |
| `ldap` | `baseDn` | `inetOrgPerson`, `groupOfNames` | `GROUP` (DN) | `container`, `namingAttribute`, `disableConvention`, `placeholderMemberDn`, `auxiliaryClasses` (nur `inetOrgPerson`) |
| `active-directory` | `searchBase` | `user` | `GROUP` (DN) | `container`, `namingAttribute` |
| `aws-iam` | `accountId` | `user`, `group`, `role` (nur vorhandene) | `GROUP`, `MANAGED_POLICY` | |
| `aws-identity-center` | `instanceArn`, `identityStoreId`, `accountIds` | `user`, `group` | `GROUP`, `PERMISSION_SET` | |
| `google` | `domain` | `user`, `group` | `GROUP` | |
| `azure` | `scope` | `User`, `Group`, `ServicePrincipal` (nur vorhandene) | `ROLE` | |
| `kubernetes` | `cluster`, `namespaces` | `User`, `Group`, `ServiceAccount` (nur Subjekte) | `ROLE`, `CLUSTER_ROLE` | `container` |
| `vault` | `namespace` bzw. `mount`; `groupNamePrefix` (Voreinstellung `iam-`, [Gruppen nur mit diesem Präfix](betrieb-rechte-im-ziel.md#hashicorp-vault-vault)) | `entity`, `group` | `GROUP`, `POLICY` | |
| `jdbc:postgresql`, `APPLICATION_TABLES` | `mode`, `schema` | `row` | `ROLE` | `table`, `statusColumn` |
| `jdbc:postgresql`, `ACCOUNTS_AND_ROLES` | `mode` | `login` | `ROLE` | `namePatterns` |
| `successfactors` | `companyId` | `person` | keine Zuordnungen | [Feldadressen](#nachschlagen-feldadressen-in-sap-successfactors) |

## Nachschlagen: Gesperrte Felder je Ziel

Die Abbildung nennt diese Felder weder als Attribut noch als Abgleichsmerkmal oder Kennzeichen
(`CONNECTOR_CONFIGURATION_INVALID`). Groß- und Kleinschreibung zählt nicht.

- **Fest gesperrt** sind Felder für Zustand, Passwort oder Anmeldegeheimnis, Mitgliedschaften und Rollen sowie
  Strukturfelder, außerdem das Feld aus `disableConvention` bzw. `statusColumn`. Eine Ausnahme gibt es nicht; wer ein
  solches Feld pflegen muss, braucht einen eigenen Connector.
- **Die Tabelle ist nicht vollständig.** Felder weiterer Schemata, eigene Attribute und Spalten, die Zustand, Anmeldung
  oder Rechte steuern, erkennt das Framework nicht.
- **Freischaltbar** sind die übrigen: Vorgabe ist gesperrt, und Sie
  [schalten sie je Abbildung frei](#ein-gesperrtes-feld-freischalten).

| Ziel | Fest gesperrt | Freischaltbar |
|---|---|---|
| `keycloak` | `enabled`, `notBefore`, `credentials`, `disableableCredentialTypes`, `totp`, `requiredActions`, `realmRoles`, `clientRoles`, `groups`, `federationLink`, `federatedIdentities`, `clientConsents`, `serviceAccountClientId`, `access` | `emailVerified` |
| `scim` (auch mit Schema-URN, Unterattribut oder Filter) | `active`, `password`, `groups`, `members`, `roles`, `entitlements` | `x509Certificates` |
| `ldap` (Angaben als OID sind nie zulässig) | `pwdAccountLockedTime`, `pwdStartTime`, `pwdEndTime`, `shadowExpire`, `shadowMax`, `shadowInactive`, `shadowLastChange`, `sambaAcctFlags`, `sambaKickoffTime`, `sambaLogoffTime`, `sambaLogonHours`, `krbPrincipalExpiration`, `krbTicketFlags`, `userPassword`, `authPassword`, `userPKCS12`, `pwdPolicySubentry`, `pwdReset`, `shadowMin`, `shadowWarning`, `sambaNTPassword`, `sambaLMPassword`, `sambaPasswordHistory`, `sambaClearTextPassword`, `sambaPreviousClearTextPassword`, `sambaPwdLastSet`, `sambaPwdCanChange`, `sambaPwdMustChange`, `krbPrincipalKey`, `krbPasswordExpiration`, `krbPwdPolicyReference`, `krbLastPwdChange`, `krbPwdHistory`, `krbTicketPolicyReference`, `krbMaxTicketLife`, `krbMaxRenewableAge`, `member`, `uniqueMember`, `memberUid`, `memberOf`, `sambaSID`, `sambaPrimaryGroupSID`, `sambaSIDList`, `objectClass`, `pwdChangedTime`, `pwdFailureTime`, `pwdGraceUseTime`, `pwdHistory`, `pwdLastSuccess`, `pwdAccountTmpLockoutEnd`, `sambaBadPasswordCount`, `sambaBadPasswordTime`, `sambaGroupType`, `krbExtraData`, `krbLoginFailedCount`, `krbLastFailedAuth`, `krbLastSuccessfulAuth` | `userCertificate`, `authzTo`, `authzFrom`, `uidNumber`, `gidNumber`, `sshPublicKey`, `homeDirectory`, `loginShell`, `sambaLogonScript`, `sambaUserWorkstations`, `krbPrincipalName`, `krbCanonicalName`, `krbPrincipalAliases`, `krbAllowedToDelegateTo` |
| `active-directory` (Angaben als OID sind nie zulässig) | `userAccountControl`, `accountExpires`, `lockoutTime`, `logonHours`, `shadowExpire`, `shadowMax`, `shadowInactive`, `shadowLastChange`, `shadowMin`, `shadowWarning`, `unicodePwd`, `userPassword`, `unixUserPassword`, `msSFU30Password`, `userPKCS12`, `dBCSPwd`, `lmPwdHistory`, `ntPwdHistory`, `supplementalCredentials`, `pwdLastSet`, `msDS-AssignedAuthNPolicy`, `msDS-AssignedAuthNPolicySilo`, `primaryGroupID`, `member`, `memberOf`, `sIDHistory`, `objectClass`, `nTSecurityDescriptor` | `adminCount`, `servicePrincipalName`, `userCertificate`, `altSecurityIdentities`, `msDS-AllowedToDelegateTo`, `msDS-AllowedToActOnBehalfOfOtherIdentity`, `msDS-KeyCredentialLink`, `msDS-SupportedEncryptionTypes`, `scriptPath`, `userWorkstations`, `uidNumber`, `gidNumber`, `msSFU30UidNumber`, `msSFU30GidNumber`, `sshPublicKey` |
| `aws-iam` | `permissionsBoundary` | `tags`, `path` |
| `aws-identity-center` | `roles` | — |
| `google` | `suspended`, `suspensionReason`, `archived`, `password`, `hashFunction`, `changePasswordAtNextLogin`, `isEnforcedIn2Sv`, `isEnrolledIn2Sv`, `isAdmin`, `isDelegatedAdmin` | `ipWhitelisted`, `orgUnitPath`, `recoveryEmail`, `recoveryPhone`, `customSchemas`, `sshPublicKeys`, `posixAccounts` |
| `vault` | `disabled`, `policies`, `member_entity_ids`, `member_group_ids`, `type` | — |
| `azure`, `kubernetes` | jedes Attribut; diese Ziele führen keine Benutzer | — |
| `jdbc:postgresql`, `APPLICATION_TABLES` | die Spalte aus `statusColumn`; ist die Kontentabelle auch die der Zuordnungen, deren `roleColumn` | — |
| `jdbc:postgresql`, `ACCOUNTS_AND_ROLES` | `LOGIN`, `VALID UNTIL`, `CONNECTION LIMIT`, `PASSWORD`, `SUPERUSER`, `CREATEDB`, `CREATEROLE`, `INHERIT`, `REPLICATION`, `BYPASSRLS` | — |
| `successfactors` | `status`, `endDate`, `operation`, `password`, `loginMethod`; als Attributziel außerdem alle Schlüssel (auch `userId`, `personIdExternal`), `PerPerson`, Objekte der Beschäftigung (`Emp…`) und zeitlich gestaffelte Objekte | `User.username`, `User.department`, `User.division`, `User.location`, `User.jobCode`, `isPrimary` |

Bei `ldap` legt das Framework Benutzer als `inetOrgPerson` an, `objectClass` bleibt fest gesperrt. Felder anderer
Objektklassen, etwa `uidNumber`, `gidNumber` und `sshPublicKey`, trägt ein neuer Eintrag nur, wenn die Abbildung die
Klasse als [Hilfsklasse](#neuen-ldap-einträgen-hilfsklassen-mitgeben) nennt; an einem vorhandenen Eintrag, der die
Klasse nicht trägt, lehnt das Verzeichnis den Wert ab.

## Nachschlagen: Mehrnutzerklassen je Zielsystem

Bildet ein Ziel Identitäten auf eine Mehrnutzerklasse ab, braucht jede Rolle mit Rechten dort eine
[Genehmigung](#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben). Es zählt die Klasse, nicht das einzelne
Zielobjekt.

| Ziel | Mehrnutzerklassen | Keine Mehrnutzerklasse |
|---|---|---|
| Keycloak | keine; für [Service-Accounts](#einem-programm-rechte-in-keycloak-geben) braucht jede Rolle dennoch eine Genehmigung | `user` |
| SCIM | `Group` (Identitäten darauf werden abgewiesen) | `User` |
| LDAP | `groupOfNames` (Identitäten darauf werden abgewiesen) | `inetOrgPerson` |
| Active Directory | keine, die Identitäten aufnimmt | `user` |
| AWS IAM | `group`, `role` | `user` |
| AWS IAM Identity Center | `group` | `user` |
| Google Workspace / Cloud Identity | `group` | `user` |
| Azure RBAC | `Group`, `ServicePrincipal` | `User` |
| Kubernetes RBAC | `User`, `Group`, `ServiceAccount` | — |
| Vault | `entity`, `group` | — |
| JDBC | keine | `row`, `login` |
| SAP SuccessFactors | keine | `person` |

**Namen mit `system:`:** Bei Kubernetes ordnet das Framework einem Benutzer oder einer Gruppe, deren Name mit `system:`
beginnt (gleich in welcher Schreibweise), nie etwas zu und übernimmt sie nicht, auch nicht mit erklärter Eindeutigkeit.
Verlangt die Abbildung eine solche Zuordnung, endet der Auftrag mit `MAPPING_VIOLATION`; die Bestandsaufnahme führt
ihn, wenn er zu einer Identität passt, als `NOT_ASSIGNABLE`.

Kubernetes führt keine Benutzerkonten: Wer unter einem Namen handelt, bestimmt die Anmeldung des Clusters. Wer eine
Vault-Entity nutzt, bestimmen Aliasse, die das Framework nicht führt. Deshalb zählen `User` und `entity` mit, und weder
Regeln noch Prozesse können in diesen Zielen Rechte zuweisen, solange der Betreiber nicht
[die Eindeutigkeit erklärt](#eindeutige-benutzer-und-entities-erklären); das geht allein für diese zwei Klassen. Bei
eigenen Connectoren sagt der Connector, welche Klassen dazu zählen; das Framework prüft das nicht.

## Nachschlagen: Ursachencodes eines Auftrags

| Code | Bedeutung |
|---|---|
| `CREDENTIALS_INVALID` | Zugangsdaten ungültig oder abgelaufen |
| `INSUFFICIENT_RIGHTS` | der technischen Identität fehlen Rechte; bei PostgreSQL auch eine Mitgliedschaft, die ein anderer vergeben hat und die deshalb bestehen bleibt; bei Kubernetes und Vault auch ein Versuch, den der Eskalationsschutz des Ziels verweigert, denn die Antwort unterscheidet beide nicht; wiederaufnehmbar, nachdem Sie die Rechte der technischen Identität behoben haben |
| `OPERATION_REJECTED`, `OPERATION_UNSUPPORTED` | Ziel lehnt Operation oder Wert ab bzw. kann es nicht; bei Active Directory auch ein Konto ohne Zeitpunkt des Passworts, das aktiviert werden soll; bei PostgreSQL auch ein Konto oder eine Mitgliedschaft mit abhängigen Objekten oder Vergaben; bei AWS IAM Identity Center vorläufig jeder 403 mit nicht zugeordnetem Code |
| `TARGET_DEFINITION_MISSING` | Rolle, Policy, Tabelle, Spalte oder Eltern-Eintrag fehlt im Ziel; bei Keycloak auch: Die Rolle ist vorhanden, aber für die technische Identität nicht zuweisbar oder ihr Client nicht sichtbar, oder Rolle, `clientId` oder Gruppenpfad der Positivliste weicht in der Schreibweise ab; bei SCIM eine Gruppe der Positivliste, die der Dienst nicht führt |
| `PRIVILEGE_EXCEEDED` | Zuordnung außerhalb der Positivliste oder über den Rechten der technischen Identität, vom Connector vor dem Aufruf festgestellt, auch bei einem Service-Account mit Verwaltungsrechten (nur verwerfen, keine Wiederaufnahme); verweigert erst das Ziel, ist es `INSUFFICIENT_RIGHTS` |
| `SCOPE_VIOLATION` | außerhalb des Geltungsbereichs, nicht verwaltetes oder ausgenommenes Objekt, fremder Server (nur verwerfen) |
| `MAPPING_VIOLATION` | Wert oder Operation verletzt die Abbildung, Rückführung nicht zugelassen, unbestimmter Wert |
| `BINDING_VIOLATION` | Gegenstelle nicht durch die Betreiberbindung gedeckt |
| `TRANSPORT_NOT_SECURED` | [Verbindung nicht absicherbar](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben) |
| `MATCH_AMBIGUOUS` | mehr als ein Objekt zum Abgleichsmerkmal |
| `MATCH_VALUE_UNDETERMINED` | Am Ziel gibt es ausgenommene Konten, und der Abgleichswert des gelesenen Kontos ist nicht bestimmbar; Entzüge an einem verwalteten Konto wirken, alles andere unterbleibt |
| `VERIFICATION_MISMATCH` | Zustand im Ziel weicht nach allen Versuchen ab |
| `RETRIES_EXHAUSTED` | Versuche erschöpft |

## Nachschlagen: Was ein Auftrag zeigt

`orderId`, `targetId`, `subjectTypeId`, `subjectId`, `state`, `attempts`, `readRetries`, `nextRunAt`, `lastErrorCode`,
`lastReasonCode`, `outcomeUnknown`, `superseded` (überholt), `createdAt` und `version`. Zielvorgabe, Nachweis,
Kennungen im Ziel, Zuordnungen, Personen, Attributwerte und Pseudonyme zeigt der Port nicht.

`list` liefert aufsteigend nach `orderId`, höchstens `limit` Aufträge (Voreinstellung 100, höchstens 1000), mit
`nextCursor`, solange ein weiterer erlaubter folgt. Nicht erlaubte fehlen; dann ist `restrictedToReadable` wahr.

## Nachschlagen: Abgewiesene Datensätze

| Grund | Bedeutung |
|---|---|
| `INVALID` | Wert, Pflichtattribut, Eindeutigkeit, Datum oder Regel verletzt |
| `CORRELATION_MISSING`, `DUPLICATE` | Korrelationsmerkmal leer bzw. mehrfach geliefert |
| `AMBIGUOUS` | mehr als eine passende Identität bzw. nicht sicher bestimmbar |
| `BLOCKED` | Sperre oder Sperrvermerk |
| `IDENTITY_KIND`, `OTHER_SOURCE` | Dienstidentität bzw. mit anderer Quelle verknüpft |
| `UNIT_REFERENCE`, `MANAGER_REFERENCE` | Einheit bzw. Vorgesetzte nicht eindeutig auflösbar oder Zyklus |
| `CONFLICT` | Stand änderte sich beim Anwenden; der nächste Lauf holt nach |

Kennzeichen wie `DATE_NOT_APPLIED` (Datum nicht übernommen) und `HELD_BACK` (zurückgehalten) betreffen Datensätze, deren
übrige Werte gelten. `EXIT_APPLIED` steht an einem abgewiesenen Datensatz, von dem allein das Austrittsdatum angewandt
wurde.

## Nachschlagen: Berechtigungen und Ports

| Berechtigung | Wofür | Port |
|---|---|---|
| `provisioning.mapping.change`, `provisioning.mapping.approve` | Abbildung vorlegen bzw. freigeben | `TargetMappingPort` |
| `provisioning.adoption.configure`, `provisioning.adoption.approve` | Erstübernahme | `TargetAdoptionPort` |
| `provisioning.order.read` (mit `object.read`) | Aufträge lesen und auflisten | `ProvisioningOrderPort` |
| `provisioning.order.decide` | Aufträge in der Quarantäne entscheiden, verworfene neu stellen | `ProvisioningOrderPort` |
| `provisioning.reference.read`, `provisioning.reference.remove` | Verweise auf gelöschte Konten finden bzw. entfernen | `TargetReferencePort` |
| `inventory.run`, `inventory.read`, `inventory.assign`, `inventory.exempt`, `inventory.exemption.lift` | Bestandsaufnahme | `InventoryPort` |
| `source.configure`, `source.approve`, `source.remove`, `source.unlink` | Quelle pflegen | `SourcePort` |
| `source.probe`, `source.run`, `source.release`, `source.report.read` | Läufe | `SourcePort` |
| `source.block.read`, `source.block.lift` | Sperren und Sperrvermerke | `SourcePort` |

## Hintergrund

Ein Ziel gehört genau einem Mandanten. Das Ausschalten der Erstübernahme ist die einzige Zieländerung ohne zweite
Person. Weiterlesen: [Autorisierung](autorisierung-einrichten.md), [TLS-Verbindungen](betrieb-transportabsicherung.md),
[Betreiber-Eingaben und Restore](betrieb-restore.md).

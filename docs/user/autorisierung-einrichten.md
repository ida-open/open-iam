# Autorisierung einrichten und betreiben

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Berechtigungen und Identitäten verantwortet, und für den
Entwickler/Integrator, der die Policy in seine Komposition einbindet
([Eine Anwendung zusammensetzen](komposition.md)). Wie das Framework entscheidet, zeigt ein
Schaubild im [Hintergrund](#hintergrund).

## Die ausgelieferte Policy anbinden

**Anlass:** Ihre Komposition soll mit der ausgelieferten Policy entscheiden.

**Wer:** der Entwickler/Integrator.

**Voraussetzungen:** eine [Komposition](komposition.md#ports-verdrahten) mit Persistenzadapter.

**Schritte:**

1. Binden Sie `blf-policy` als Umsetzung des `PolicyPort`. Sie läuft in Ihrem Prozess, ohne eigenen Dienst und zweiten
   Datenbestand.
2. Binden Sie `CursorKeyProvider` an (Schlüssel der Cursor der Berechtigungsabfragen).
3. Soll es einen Security Officer geben, binden Sie `SystemRoleProvider`. Er nennt, welcher Principal die Systemrolle
   `security-officer` hält; ohne ihn hält sie niemand. Kein Modell und keine Rolle verleiht sie.
4. Die übrigen Verträge der Autorisierung kommen aus den Modulen des Frameworks und dem Persistenzadapter.

**Erfolg:** Die Initialisierung gelingt.

**Wenn es scheitert:** Ohne Umsetzung des `PolicyPort` scheitert die Initialisierung mit `PORT_NOT_CONFIGURED`.

**Grenzen:** Bis ein Berechtigungsmodell aktiv ist, ist jede Entscheidung eine Verweigerung.

## Einen neuen Mandanten in Betrieb nehmen

**Wann:** nach dem [Anlegen](mandanten-verwalten.md#einen-mandanten-anlegen). Er ist im **Startzustand**. Das Bild
zeigt, wann eine Person allein Principals zuordnen darf und wann es zwei braucht:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    direction LR
    NEU["Mandant<br/>angelegt"] --> START["Startzustand:<br/>eine Person genügt"]
    START -->|"zwei Personen<br/>sind zugeordnet"| NORMAL["Betrieb:<br/>eine fordert an,<br/>eine andere stimmt zu"]
    NORMAL -->|"Betreiber öffnet<br/>für höchstens 24 Stunden"| OFFEN["Wieder geöffnet:<br/>eine Person genügt"]
    OFFEN -->|"geschlossen oder<br/>Zeit abgelaufen"| NORMAL
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Auch wo eine Person genügt, braucht sie die Berechtigung zum Zuordnen und ordnet nicht sich selbst zu. Nicht gezeigt:
Ein Restore auf einen Stand vor dem Ende des Startzustands stellt ihn wieder her. Das Öffnen ist ein Notweg, siehe
[Den Startzustand wieder öffnen](#den-startzustand-wieder-öffnen).

1. [Erstellen und aktivieren Sie das erste Modell](#das-erste-berechtigungsmodell-erstellen).
2. [Legen Sie die ersten Identitäten an](identitaeten-verwalten.md#eine-identität-anlegen).
3. Ordnen Sie ihnen [Principals zu](#principals-identitäten-zuordnen). Im Startzustand ändert ein Principal mit
   `principal.link.manage` direkt, auch ohne eigene Identität (mit der ausgelieferten Policy über eine Berechtigung
   seines Sicherheitskontexts). Den eigenen Principal ordnet niemand zu.
4. Geben Sie den ersten beiden Personen die Berechtigungen zum Anfordern und Zustimmen, sonst lässt sich keine dritte
   zuordnen.

**Erfolg:** Zwei Personen haben eine Zuordnung und können anfordern und zustimmen.

**Folge:** Der Startzustand **endet, sobald zwei verschiedene Personen** eine Zuordnung haben oder hatten, auch
nacheinander, und kehrt nicht von selbst zurück. Auch ein technischer Principal an einer Dienstidentität, deren
Verantwortliche keinen Principal hat, zählt als zweite Person.

**Wenn es scheitert:** Entscheidende Handlungen sind erst mit einer Zuordnung möglich (`IDENTITY_CONTEXT_MISSING`).

## Das erste Berechtigungsmodell erstellen

Registriert die Basiskomposition den Typ `role`, verwendet sie die Policy des Mandanten. Die
[Beispieldatei](../../referenzanwendung/src/main/resources/regelpakete/zugang.json) erhalten Sie über
`Basiskomposition.zugangsmodell()`. Prüfen Sie die
Regeln und passen Sie sie vor der Freigabe an Ihren Mandanten an. Die Datei wird erst durch Übergabe und
Aktivierung wirksam. Bis dahin verweigert die Policy Fachaktionen auch bei `iam-admin`. Mit der Beispieldatei legt
`iam-admin` Identitäten an und liest und ändert sie; das Ändern braucht auch das Leserecht am Objekt und an den
genannten Attributen.

**Anlass:** Ein neuer Mandant oder eine neue Installation hat noch kein aktives Modell.

**Wer:** zwei Personen mit je einem Freigabeschlüssel. Erstellen und Prüfen brauchen keine Erlaubnis; einen Startweg,
der Rechte zuteilt, gibt es nicht.

**Voraussetzungen:** `blf-policy` ist angebunden, die
[Liste der Freigabeschlüssel](#die-liste-der-freigabeschlüssel-übergeben) übergeben und `INSTALLATION_ID` gesetzt.

**Schritte:**

1. Knüpfen Sie die ersten Rechte des Mandanten an Berechtigungen des Sicherheitskontexts, etwa das Anlegen von
   Identitäten, das Zuordnen von Principals und das Vorlegen und Freigeben von Rollen.
2. Nehmen Sie, wenn Ziele pseudonymisierte Attribute brauchen, eine Regel auf, die dem Provisionierungs-Worker
   (`issuer` = `system`, `principalId` = `provisioning-worker`) die Rückführung `pseudonym.reidentify.target` erlaubt.
   Ohne sie scheitern Anlagen und Änderungen in diesen Zielen.
3. Für die **Installation**: Ein eigenes Modell entscheidet die Mandantenverwaltung. Seine Regeln stützen sich allein
   auf Sicherheitskontext und Aufruf, und es erlaubt nur `tenant.manage`, `rulepackage.submit` und
   `policy.model.simulate`.
4. Bauen Sie das Modell aus:
   - **Regeln:** Erlaubnis oder Verbot für Aktionen auf einer Ressource, wahlweise an eine Berechtigung einer Rolle,
     einen Weg über Beziehungen zur handelnden Identität und eine Bedingung über Attribute, Principal und Aufruf. Keine
     Skripte. Die `ruleId` beginnt mit einem Kleinbuchstaben, gefolgt von Kleinbuchstaben, Ziffern und `_`, höchstens
     64 Zeichen; dieselbe Form hat `definitionId` im `process` einer Regel. Eine Regel nennt mindestens eine Aktion und
     keine zweimal, und ihr Weg (`path`) hat mindestens einen Schritt; ein leerer Weg im Ziel zählt wie ein fehlender.
   - **Ressource einer Regel:** ein Typ (`{ typeId }`), eine Art von Datensätzen (`{ recordKind }` mit `ASSIGNMENT`,
     `ACCESS_REQUEST` oder `CAMPAIGN` und keinem weiteren Feld) oder der Mandant (`TENANT`). Jede Aktion der Regel
     passt zu ihr, sonst wird der Stand abgewiesen (`RULE_PACKAGE_REJECTED`): Eine Aktion an einem Objekt, auch an
     seinen Attributen oder Beziehungen, passt zu jedem Typ, eine Aktion an Datensätzen allein zu der Art, für die sie
     gilt, eine mandantenweite allein zu `TENANT`. `organisation.read` passt zu einem Typ und zu `TENANT` (Liste der
     Identitäten ohne wirksame Vorgesetzte), `organisation.manage` allein zu einem Typ. Eine Regel über Datensätze
     trifft allein Datensätze ihrer Art.
   - **Felder eines Datensatzes:** Eine Bedingung liest sie als `resource.<field>`, allein die Felder der Art der
     Ressource ([Form eines Prüffalls](#nachschlagen-form-eines-prüffalls)), mit ihrem Typ: `offerId` `UUID`,
     `relationTypeId` `TEXT`, `kind` und `state` `ENUM`. Ein Feld, das die Art nicht führt, weist den Stand ab. Liest
     eine Regel in `fields` einer Anfrage einen Wert außerhalb der Textform seines Typs, scheitert die Entscheidung mit
     `POLICY_UNAVAILABLE`, auch wenn schon eine Erlaubnis zutraf. Ein fehlendes Feld hat keinen Wert, wie ein
     fehlendes Attribut.
     **Grenzen:** Einen Weg (`path`) an einer Regel über Datensätze weist das Modell an seinem ersten Schritt ab;
     `links` eines Datensatzes entscheiden daher nichts.
   - **Ziel einer Beziehung:** Eine Erlaubnis für `relation.*` nennt das Ziel, notfalls ausdrücklich „jedes“ (`ANY`);
     sonst wird der Stand nicht aktiviert. Als Typ des Ziels (`typeId`) kommt nur das Ziel einer der genannten
     Beziehungsarten (`relationTypes`) in Frage, ohne `relationTypes` das Ziel einer Beziehungsart des Typs der
     Ressource. Ohne `typeId` beginnt der Weg des Ziels an einem dieser Typen, und eine Bedingung über Attribute des
     Ziels (`target.*`) geht nur, wenn es genau einen gibt.
   - **Bedingung:** `eq` und `ne` vergleichen Werte desselben Typs oder zwei Zahlen, `lt` bis `ge` ordnen Text, Zahlen,
     `DATE` und `DATETIME`. Dazu kommen `and`, `or`, `not`, `exists`, `isNull`, `coalesce` mit Argumenten desselben
     Typs, `if` mit zwei Zweigen desselben Typs sowie die Rechen- und Textfunktionen. Für Listen gibt es `in`,
     `containsItem`, `size`, `isEmpty` und `distinct`, für `DATE` und `DATETIME` `dateAdd` und `dateDiff`. `INTEGER` und
     `DECIMAL` mischen sich in `if` und `coalesce`; das Ergebnis ist dann `DECIMAL`, auch wenn ein `INTEGER` gewählt
     wird. Ein `ENUM` vergleicht sich mit demselben Attribut oder mit einer Konstante seiner Werteliste. Literale gibt
     es für jeden Typ, auch für `DATE`, `ENUM` und Listen. Ein pseudonymisiertes Attribut steht nur unter `exists` und
     `isNull` und in `eq` bzw. `ne` mit demselben Attribut. Gleich sind zwei gespeicherte Werte mit demselben Klartext,
     auch nach einem Wechsel des Schlüssels; unbekannt ist der Vergleich bei einem vorgeschlagenen Wert, nach der
     Vernichtung des gemeinsamen Schlüssels und bei Werten verschiedener Art. Bei einem unbekannten Vergleich trifft
     ein Verbot zu, eine Erlaubnis nicht.
   - **Handelnder und Aufruf in einer Bedingung:** Über den Handelnden liest sie `principal.issuer`,
     `principal.principalId`, `principal.principalType` und `principal.systemRoles`, über den Aufruf `call.time` und
     `call.permissions`. Eine `principalId` ist nur zusammen mit ihrem `issuer` eindeutig: Vergleichen Sie beide.
     `principal.systemRoles` nennt allein, was Ihr `SystemRoleProvider` zuteilt; ein gleicher Name in
     `call.permissions` oder in einer Rolle zählt nicht. Fragt ein Prozess, gibt es keinen Handelnden: Ein Verbot,
     dessen Bedingung `principal.*` liest, trifft dann zu. Nennt es außerdem eine Berechtigung (`permission`) oder einen
     Weg (`path`), trifft es bei einem Prozess nie zu.
   - **Geschützte Attribute:** je Attribut einmal und mit Pflichtangabe `onDenied`, ob es beim Lesen ausgeblendet
     (`HIDE`) oder der Abruf verweigert wird (`DENY`). Ein Attribut, das das Framework schützt und das Modell nicht
     führt, wird beim Lesen ausgeblendet, wenn keine zutreffende Erlaubnis es nennt oder ein Verbot zutrifft.
   - **Ändern braucht Lesen:** Wer ein Objekt ändert oder löscht oder eine Beziehung anlegt oder entfernt, braucht auch
     `object.read` am Objekt bzw. an der Quelle, `attribute.read` für jedes Attribut, das er setzt oder entfernt, und
     `object.read` am Ziel jeder Beziehung, die er entfernt. Das gilt auch für technische Dienste. Fehlt eines, endet
     der Aufruf mit `ACCESS_DENIED`, ohne Existenz, Version oder Wert zu verraten. Ein Dienst, der bisher ohne Leserecht
     änderte, braucht es jetzt zusätzlich. Das Anlegen eines Objekts und die Befehle eines Prozesses brauchen keines.
   - **Attribute in jeder Frage:** Das Framework fragt jedes gelesene und jedes geschriebene Attribut einzeln, auch ein
     ungeschütztes. Ohne Regel dazu folgt es dem Recht am Objekt; ein Verbot wirkt an jedem Attribut.
   - **Suche nach pseudonymisierten Werten:** Leserechte genügen nicht. Wer nach einem pseudonymisierten Attribut
     [suchen soll](pseudonymisierung.md#nach-einem-pseudonymisierten-wert-suchen), braucht eine Regel für
     `pseudonym.query`, wahlweise auf die Attribute eingeschränkt.
   - **Betrieb:** Audit lesen, Provisionierungsaufträge lesen und Läufe der Pseudonymisierung wiederaufnehmen brauchen
     [eigene Aktionen](#nachschlagen-aktionen-für-audit-aufträge-und-pseudonymisierung).
   - **Prüffälle:** erwartete Entscheidungen mit eigener Ausgangslage
     ([Form](#nachschlagen-form-eines-prüffalls)). Ohne Prüffall oder mit einem scheiternden wird der Stand nicht
     aktiviert (`POLICY_MODEL_TESTS_FAILED`).
5. [Geben Sie das Modell frei und aktivieren Sie es](#ein-regelpaket-oder-modell-freigeben-und-aktivieren).

**Erfolg:** Der Stand ist aktiv. Solange kein Modell aktiv ist, ist jede Entscheidung eine Verweigerung.

**Wenn es scheitert:** [Fehlerkennungen der Freigabe](#nachschlagen-fehlerkennungen-der-freigabe).

**Grenzen:** Das Modell entscheidet allein im eigenen Geltungsbereich. Vier-Augen-Regeln, Mandantentrennung und die
Rechtegrenze der Ziele gelten zusätzlich; keine Erlaubnis hebt sie auf.

## Principals Identitäten zuordnen

**Wann:** für jeden Principal, der handeln soll. Ein Principal ist durch Aussteller und Kennung bestimmt; **welche
Identität er ist, führt allein das Framework** (je Mandant höchstens eine, eine Identität kann mehrere Principals
haben). Weder ein Claim noch Ihr Driving Adapter legt das fest.

**Voraussetzungen:** `LookupKeyProvider` ist angebunden. Nach dem Startzustand braucht jedes Zuordnen, Ändern und Lösen
eine zweite Person. **Planen Sie genug Personen ein:** Eine Änderung braucht zwei handlungsfähige Personen neben der
betroffenen Identität; teilen Sie die Berechtigungen mindestens drei Personen zu.

**Schritte (`PrincipalLinkPort`):**

1. Eine Person fordert an (`requestChange`, `principal.link.manage`), einzeln oder als Liste von höchstens
   100 Zuordnungen (mehr ist `PRINCIPAL_LINK_INVALID`).
2. Eine andere Person stimmt zu (`approveChange`, `principal.link.approve`). Die Zustimmung gilt der ganzen Liste; ist
   ein Eintrag unzulässig, ändert sich nichts.
3. Keiner von beiden ist die Person einer betroffenen Identität, und keiner ordnet den eigenen Principal zu.

Statt zuzustimmen kann ein Berechtigter ablehnen (`rejectChange`), der Anfordernde zurückziehen (`withdrawChange`).
Eine Anforderung verfällt nach der Antragsfrist und entfällt, wenn der Anfordernde in die Sicherheitssperre wechselt.

**Erfolg:** Audit `PRINCIPAL_LINK_CHANGE`; lesbar mit `principal.link.read`.

**Betreiberpflicht:** Als dieselbe Person erkennt das Framework nur, was Sie zugeordnet haben. Ordnen Sie jedem Menschen
genau eine Identität der Art `PERSON` und alle seine Principals dieser zu. Zwei Identitäten oder Principals eines
Menschen ohne diese Zuordnung bestehen jede Vier-Augen-Regel wie zwei Personen: Sicherheitssperre auslösen und
aufheben, Rückführung anfordern und freigeben, Quellenkonfiguration und Abbildung vorlegen und freigeben.

**Wenn es scheitert:** `PRINCIPAL_APPROVAL_REQUIRED` (direkte Änderung außerhalb von Startzustand und Öffnung),
`PRINCIPAL_LINK_CONFLICT` (schon zugeordnet), `FOUR_EYES_VIOLATION`, `PRINCIPAL_KEY_UNAVAILABLE` (Schlüssel fehlt).

**Folge:** Nennt der Sicherheitskontext eine Identität, die von der Zuordnung abweicht, auch bei einem Principal ohne
Zuordnung, wird der Aufruf mit `IDENTITY_CONTEXT_MISMATCH` abgewiesen. Ist die zugeordnete Identität nicht aktiv, ihr
Austritt fällig oder sie gelöscht, darf der Principal weder lesen noch ändern. Entscheidende Handlungen (etwa
Genehmigen, Freigeben, Rezertifizieren) verlangen eine zugeordnete, aktive Identität der Art `PERSON`.

## Den Startzustand wieder öffnen

**Wann:** nur wenn die Personen für Anfordern und Zustimmen fehlen, etwa nach einem Austritt oder dem Wegfall eines
Ausstellers. **Wer:** allein der Betreiber.

**Voraussetzungen:** Der Auslöser ist
[abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern). Es gibt noch einen Principal, dem die Policy das
Zuordnen erlaubt; notfalls aktivieren Sie dafür [einen neuen Stand des Modells](#eine-aussperrung-beheben).

1. Rufen Sie `PrincipalBootstrapPort.open` mit Mandant, einer Kennung der Öffnung und ihrem Ende auf (höchstens
   24 Stunden später).
2. Ordnen Sie zu.
3. Schließen Sie vorzeitig mit `close`.
4. Prüfen Sie danach die entstandenen Zuordnungen.

**Erfolg:** Beides wirkt im laufenden Betrieb in allen Instanzen und steht im Audit (`PRINCIPAL_BOOTSTRAP_OPENING`).

**Wenn es scheitert:** `PRINCIPAL_OPENING_INVALID` (Ende in der Vergangenheit oder mehr als 24 Stunden entfernt, oder
dieselbe Kennung der Öffnung mit anderen Werten).

**Grenzen:** Das Framework prüft weder Anlass noch Aufrufer. Ein Restore, den Sie mit der
[Restore-Angabe](betrieb-restore.md#datenhaltung-wiederherstellen) melden, schließt offene Öffnungen; ohne die Angabe
wirkt eine im wiederhergestellten Stand offene Öffnung bis zu ihrem Ende, auch eine inzwischen geschlossene.
Wiederholen Sie Aufrufe nie selbsttätig:
Nach einem Restore kann eine Wiederholung eine neue Öffnung sein. Im Startzustand, auch im wieder geöffneten, kann
eine berechtigte Person allein jeder Identität außer denen der eigenen Person Principals zuordnen, in deren Namen
handeln und so eine scheinbar zweite Person schaffen. Diese Zuordnungen bleiben.

## Ein Regelpaket oder Modell freigeben und aktivieren

**Wann:** für jede Änderung eines Regelpakets, auch eines Berechtigungsmodells, einer Prozessdefinition oder einer
Funktionstrennungsregel. Paketdatei, Digest und Unterschriften beschreibt
[Regelpakete schreiben und unterschreiben](regelpakete.md). **Wer:** Ersteller und Freigebender, zwei verschiedene
Principals und, soweit zugeordnet, nicht dieselbe Person.

**Voraussetzungen:** Beide Schlüssel stehen in der
[Liste der Freigabeschlüssel](#die-liste-der-freigabeschlüssel-übergeben), die ihnen einen Principal zuordnet; wer
erstellt und freigegeben hat, folgt allein aus den Schlüsseln. `INSTALLATION_ID` ist gesetzt.

So wirken die beiden Personen zusammen:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    direction TB
    A["Ersteller unterschreibt"] --> B["Stand übergeben:<br/>Er erhält seine Position<br/>in der Reihenfolge"]
    B --> C["Freigebender unterschreibt,<br/>eine andere Person"]
    C --> D["Stand erneut übergeben"]
    D --> E["Aktivieren"]
    E --> F{"Unterschriften gültig,<br/>zwei Personen, Position<br/>nach den aktivierten Ständen,<br/>Inhalt in Ordnung?"}
    F -->|"ja"| G["Der Stand ist aktiv,<br/>der bisherige abgelöst"]
    F -->|"nein"| H["Abgewiesen,<br/>der bisherige bleibt aktiv"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Das Bild ist vereinfacht: Liegen beide Unterschriften schon vor, genügt eine Übergabe. Auch jede Übergabe wird geprüft
und kann abgewiesen werden. Beim Berechtigungsmodell gehören seine Prüffälle zum Inhalt.
Für die Position zählen bei einem Regelpaket die aktivierten Stände desselben Pakets, beim Berechtigungsmodell alle
aktivierten Modelle. Die erneute Übergabe ändert sie nicht.

**Schritte (`RuleCatalogPort`):**

1. Der Ersteller unterschreibt; die Unterschrift nennt **die Installation und den Mandanten** (beim Modell der
   Installation: dass es ihr gehört). Übergeben Sie den Stand (`submit`); dabei vergibt das Framework seine Position in
   der Reihenfolge.
2. Der Freigebende unterschreibt; übergeben Sie erneut.
3. Aktivieren Sie (`activate`).

**Berechtigungen:** Bei Regelpaketen `rulepackage.submit` bzw. `rulepackage.activate`. Beim Berechtigungsmodell braucht
nur die Übergabe mit allein der Unterschrift des Erstellers `rulepackage.submit`, solange ein Modell aktiv ist.

**Erfolg:** Der Stand ist aktiv. Ein aktiver Stand endet allein durch einen späteren.

**Grenzen:** Aktiviert wird nur ein Stand, der nach jedem bisher aktivierten steht. Zu einem früheren Inhalt kehren Sie
zurück, indem Sie ihn unter neuer Version mit neuen Unterschriften übergeben. Anderswo als für die genannte Installation
und den Mandanten wird ein Stand nicht angenommen, auch bei demselben Schlüssel.

**Wenn es scheitert:** siehe [Fehlerkennungen der Freigabe](#nachschlagen-fehlerkennungen-der-freigabe).

## Die Liste der Freigabeschlüssel übergeben

**Wann:** nach jeder Initialisierung und nach jeder Änderung, je Mandant und für die Installation.

**Voraussetzungen:** Das Framework ist initialisiert, `INSTALLATION_ID` ist gesetzt, und der Auslöser ist
[abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern): Der Port nimmt keinen Sicherheitskontext, und das
Framework prüft nicht, wer übergibt.

**Schritte:**

1. Rufen Sie `AllowlistPort.apply` mit dem Geltungsbereich (`TENANT` mit Mandant oder `INSTALLATION`) und der
   vollständigen Liste auf, am besten mit der ändernden Person (`changedBy`). Jeder Eintrag führt `keyId`, `algorithm`
   (`ED25519` oder `ECDSA_P256`), `publicKey`, `validFrom`, `validUntil`, wahlweise `principal` und `revokedAt`.
   `publicKey` ist ein Ed25519- oder P-256-Schlüssel als DER `SubjectPublicKeyInfo`, in kanonischem Base64 mit
   Auffüllzeichen. Angenommen wird ein Ed25519-Schlüssel nur, wenn sein Punkt nach RFC 8032 gültig ist, wie ihn jede
   übliche Schlüsselerzeugung liefert; ein Punkt kleiner oder gemischter Ordnung und der neutrale Punkt werden
   abgewiesen. Eine andere Form führt bei der Übergabe zu `ALLOWLIST_INVALID`, ebenso ein einzelnes Surrogat oder ein
   Unicode-Nichtzeichen in `keyId` oder `principal` und U+0000 im Aussteller von `principal`.
   Aktiviert wird nur, solange der Schlüssel jeder Unterschrift gültig und nicht widerrufen ist; ein früheres
   `signedAt` ersetzt das nicht.
2. Geben Sie allen Instanzen dieselbe Liste.

**Erfolg:** Die Antwort nennt die Version des übernommenen Stands und, ob sich etwas geändert hat. Eine geänderte Liste
steht als `ALLOWLIST_CHANGE` im Audit des Mandanten oder der Installation; eine unveränderte bewirkt nichts. Jeder
Mandant und die Installation führen ihren eigenen Stand mit eigener Version. Aktivierungen verwenden den zuletzt
übernommenen Stand ihres Geltungsbereichs. Beim Laden bereits aktivierter Pakete wird jede Unterschrift gegen ihren
historischen Schlüssel geprüft, auch nach Entfernung, Ablauf oder Widerruf.

**Wen das Audit nennt:** die Person aus `changedBy`, auch bei einer abgewiesenen Liste. Fehlt die Angabe, steht dort das
System (`system`, `allowlist`). Dasselbe gilt für eine Angabe, die niemanden nennt: Aussteller oder Person ist leer,
besteht nur aus Leerraum oder enthält unzulässige Zeichen, oder der Aussteller ist `system`. Eine solche Angabe macht
die Liste nicht ungültig. Das Framework meldet sie je Übergabe mit einem Logeintrag `WARN`, der `changedBy` und den
Mandanten (`tenant_id`) oder die Installation (`scope=installation`) nennt,
nicht aber den übergebenen Wert. Korrigieren Sie sie in Ihrem Auslöser.

**Mit der Vorlage `Basiskomposition`:** siehe
[Freigabeschlüssel der Referenzkomposition](../referenzanwendung/identity-provider-und-active-directory.md#freigabeschlüssel-der-referenzkomposition).

**Wenn es scheitert:** `ALLOWLIST_INVALID` (doppelte Schlüsselkennung, ein Schlüssel mit verschiedenen Principals, eine
andere Schlüsselform oder ein unzulässiges Zeichen in `keyId` oder `principal`;
die Liste wird nicht übernommen, der bisherige Stand gilt weiter), `NOT_INITIALIZED`, `TENANT_UNKNOWN`,
`TENANT_SUSPENDED`, `INSTALLATION_CONFIGURATION_INVALID` (Übergabe für die Installation ohne gültige
`INSTALLATION_ID`), `PERSISTENCE_UNAVAILABLE`. Scheitert das Speichern, aktiviert diese Instanz in diesem Mandanten oder
in der Installation nichts, bis dort eine Übergabe gelingt; alle anderen bleiben unberührt.
Ausgenommen ist eine ungültige Liste, deren Abweisung sich nicht
erfassen lässt: Sie meldet `PERSISTENCE_UNAVAILABLE` und sperrt nichts, der bisherige Stand gilt weiter.

**Grenze:** Wie Sie die Liste ändern und den Zugriff darauf prüfen, bauen Sie selbst; im Mandanten verantwortet sie der
Security Officer. Wer die Liste ändert, bestimmt, wer Stände erzeugen kann.

## Eine Aussperrung beheben

**Wann:** wenn unter dem aktiven Modell niemand mehr etwas darf. Welcher Weg bei welcher Störung hilft:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    direction TB
    S{"Was beobachten Sie?"}
    S -->|"Aufrufe scheitern mit<br/>POLICY_UNAVAILABLE"| D{"Datenhaltung und Quelle<br/>der Systemrollen in Ordnung?"}
    S -->|"Niemand darf<br/>mehr etwas"| M["Neuen Stand des<br/>Modells aktivieren"]
    S -->|"Zum Zuordnen fehlt<br/>die zweite Person"| Z{"Gibt es außer der<br/>betroffenen Person zwei<br/>aktive mit Zuordnung,<br/>denen nur die<br/>Berechtigung fehlt?"}
    D -->|"nein"| B["Störung beheben"]
    D -->|"ja, es liegt<br/>am Modell"| M
    Z -->|"ja"| R["Ihnen die Berechtigung<br/>geben, nichts öffnen"]
    Z -->|"nein"| P{"Darf noch jemand<br/>zuordnen?"}
    P -->|"nein"| N["Neuen Stand aktivieren,<br/>der es erlaubt"]
    P -->|"ja"| O["Betreiber öffnet den<br/>Startzustand für kurze Zeit"]
    N --> O
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Den neuen Stand beschreiben die Schritte hier, die übrigen Wege [Wenn die Policy ausfällt](#wenn-die-policy-ausfällt)
und [Den Startzustand wieder öffnen](#den-startzustand-wieder-öffnen). Die Quelle der Systemrollen ist Ihr
`SystemRoleProvider`, falls Sie einen angebunden haben. Die Berechtigung geben Sie über eine Rolle, die das Modell schon
dafür vorsieht, sonst über einen neuen Stand.

1. Erstellen Sie außerhalb einen neuen Stand.
2. Lassen Sie ihn von zwei Personen unterschreiben.
3. Übergeben und aktivieren Sie ihn. Das Aktivieren braucht nie eine Erlaubnis der Policy, ebenso wenig die Übergabe
   eines Stands mit beiden Unterschriften. Der Principal darf aber keiner nicht aktiven Identität zugeordnet sein
   (gesperrt, ausgetreten, beurlaubt, noch nicht eingetreten, gelöscht): Nehmen Sie dann einen Principal ohne
   Zuordnung.

**Wenn es scheitert:** [Fehlerkennungen der Freigabe](#nachschlagen-fehlerkennungen-der-freigabe).

**Erfolg:** Die Rechte des neuen Stands gelten. **Folge:** Wer die Liste der Freigabeschlüssel ändert, bestimmt, wer
solche Stände erzeugt.

## Berechtigungen prüfen und erklären

**Wann:** zum Entwickeln, Prüfen und Beantworten von „wer darf was“. Verfügbar mit der ausgelieferten Policy über
`PolicyQueryPort`.

1. Wählen Sie die [Operation](#nachschlagen-operationen-der-berechtigungsabfragen).
2. Rufen Sie sie über `PolicyQueryPort` auf.

**Voraussetzungen:** Abfragen über andere brauchen `policy.query`; was Sie nicht lesen dürfen, erscheint nicht.

**Erfolg:** Die Antwort nennt je Anfrage die Entscheidung; eine Liste ist vollständig, wenn sie keinen `nextCursor` mehr
trägt, auch eine leere Seite mit `nextCursor` ist noch nicht das Ende.

**Wenn es scheitert:** `ACCESS_DENIED` (`policy.query` fehlt, oder Sie dürfen den Gegenstand nicht lesen),
`OBJECT_NOT_FOUND`, `SCHEMA_VALIDATION_FAILED` (Angabe fehlt, zu viele Einträge, ungültiger `cursor`),
`POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PORT_NOT_CONFIGURED` (eigene Policy).

**Grenzen:** Für abwesende Identitäten bleiben Regeln über Principal und Aufruf unberücksichtigt; `POSSIBLE` ist dann
keine Erlaubnis. Erlaubt ist allein `ALLOW`; ein Aufrufer, der `complete` übergeht, hält `POSSIBLE`
fälschlich für eine Erlaubnis.
`POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` unterscheiden ein vorhandenes von einem nicht vorhandenen Objekt, auch
eines, das Sie nicht lesen dürfen; geben Sie diese Fehlerkennungen nicht ungeprüft an Dritte weiter. Rechte aus
Beziehungen oder Bedingungen erfassen **weder Funktionstrennung noch Rezertifizierung noch Berechtigungsbericht**;
fragen Sie sie hier ab. Davon zu unterscheiden sind die [Zugriffe aus
Zugriffsangeboten](zugriffe-verwalten.md#ein-zugriffsangebot-anlegen): Sie selbst werden rezertifiziert und stehen im
Bericht, nicht aber die Rechte, die aus ihnen folgen.

## Ändern, ohne an eigenen Vorteilen zu scheitern

**Wann:** wenn Sie mit `OWN_ADVANTAGE_REJECTED` abgewiesen werden, oder um das zu vermeiden. Zur **eigenen Person**
gehören Ihre Identität, die Dienstidentitäten, die Sie verantworten, und alle Principals dieser Identitäten. Mit der
ausgelieferten Policy wird abgewiesen, was dieser Person ein Recht gibt, ein Verbot gegen sie beendet oder für sie neu
ein Konto oder eine Zuordnung in einem Ziel verlangt.

1. Lassen Sie Abteilung, Gruppenmitgliedschaft oder andere Attribute, aus denen Rechte oder Konten folgen, **von einer
   anderen Person** pflegen, nicht von Ihnen über einen zweiten Principal.
2. Legen Sie weder eine Gruppe an, die ein bestehendes Objekt besitzt und Sie als Mitglied führt, noch eine eigene
   Dienstidentität mit einem solchen Attribut. Rechte am neu angelegten Objekt selbst bleiben möglich.
3. Rollenänderungen, die Ihnen etwas bringen, legen weder Sie vor noch geben Sie sie frei.
4. Eine eigene Zuweisung entziehen oder verkürzen Sie nicht, wenn damit ein Verbot gegen Sie endet.
5. Eine Beziehung, die ein [Zugriffsangebot](zugriffe-verwalten.md#ein-zugriffsangebot-anlegen) nennt, legen Sie nicht
   direkt für sich an.
6. Planen Sie für jede Pflegeaufgabe mindestens zwei Personen mit zugeordneter Identität ein.

**Erfolg:** Die Änderung durch die andere Person gelingt.

**Wenn es scheitert:** Weist das Framework auch sie ab, gehört sie zum Kreis, dem die Änderung etwas bringt, auch als
auslösende Person eines Prozesses oder Laufs (`OWN_ADVANTAGE_REJECTED`), oder sie handelt über sich selbst
(`FOUR_EYES_VIOLATION`, `SELF_APPOINTMENT_REJECTED`). Klären Sie mit
[Berechtigungen prüfen und erklären](#berechtigungen-prüfen-und-erklären), welches Recht folgt, und wählen Sie eine
unbeteiligte Person.

Unabhängig davon: Niemand weist sich eine Rolle direkt zu, und niemand benennt sich selbst als verantwortlich,
genehmigend, prüfend oder als Vertretung, auch nicht als Verantwortliche eines Zielobjekts. Ein Principal ohne
Identität hat keine eigene Person; das Framework erkennt ihn nur als Principal. Wer einen Prozess auslöst, gewinnt über
ihn nichts: Die Änderung wird abgewiesen, und über eine so entstandene Anfrage entscheidet die auslösende Person nicht.

**Ausnahmen, bei denen andere mit dafür einstehen:**

- Änderungen der Abbildung und der Erstübernahme eines Ziels werden nicht auf eigene Vorteile geprüft; dort braucht es
  zwei Personen ([Ziel einrichten](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern)). Für das, was allein wegen
  der Freigabe folgt, gelten beide nicht als auslösend.
- Dasselbe gilt für das, was allein wegen des Aktivierens eines Regelpakets folgt, das zwei verschiedene Personen mit
  Identität unterschrieben haben.
- Wer für sich selbst eine Rolle oder einen Zugriff beantragt und von anderen genehmigt bekommt, gilt für deren Folgen
  nicht als auslösend; die Genehmigenden schon.
- Zustimmende zu einem Zugriff auf ein Objekt dürfen bestimmte Rechte gewinnen
  ([unten](#ein-modell-für-zustimmende-zu-zugriffen-entwerfen)).

## Ein Modell für Zustimmende zu Zugriffen entwerfen

**Wann:** bevor Sie ein [Zugriffsangebot](zugriffe-verwalten.md#ein-zugriffsangebot-anlegen) freigeben. Wer einen
Zugriff genehmigt, etwa die Eigentümerin eines Projekts, gewinnt damit oft selbst Rechte. Für Zustimmende und von ihnen
Vertretene lässt das Framework das zu, soweit sie **allein die begünstigte Identität oder genau diese Beziehung**
betreffen.

1. Formulieren Sie die Rechte der Verantwortlichen und halten Sie sie gegen die
   [Beispiele](#nachschlagen-welche-rechte-zustimmende-gewinnen-dürfen). **Wer zustimmt, kann an der begünstigten
   Identität auch ändernde Rechte gewinnen;** geben Sie solche Rechte nur, wenn Sie das wollen.
2. Prüfen Sie weiter: Abgewiesen wird auch, wenn mit der Aufnahme ein **Verbot** gegen Zustimmende entfällt (auch eines
   an der begünstigten Identität) oder ihr Sollzustand ein Konto oder eine Zuordnung in einem Ziel neu verlangt.
   Antragsteller und wer eine Vertretung festgelegt hat sind nicht ausgenommen.
3. Prüfen Sie das Modell mit `simulate`, bevor Sie es aktivieren.

**Erfolg:** Die Genehmigung einer Probeanfrage gelingt. **Wenn es scheitert:** `OWN_ADVANTAGE_REJECTED`; geprüft wird
beim Antrag, bei jeder Zustimmung und bei der Ausführung.

## Festlegen, welche Attribute niemand selbst pflegt

**Anlass:** Sie erstellen oder ändern Berechtigungsmodell, Regeln oder Abbildungen.

**Geben Sie Attribute, aus denen Regeln Rechte, Konten oder Zuordnungen in Zielen ableiten, nicht zur Selbstpflege
frei.**

**Voraussetzungen:** der Entwurf des Modells, der Regelpakete und der Abbildungen. Für die Probe mit `simulate`: Im
Mandanten ist schon ein Modell aktiv, es erlaubt Ihnen die Simulation (`policy.model.simulate`) und die Abfrage über
andere (`policy.query`), und Sie dürfen die betroffenen Daten lesen.

**Schritte:**

1. Ermitteln Sie sie aus Modell, Regeln und Abbildungen; für das Modell nennt `checkModel` sie.
2. Erlauben Sie ihre Änderung nur anderen Personen.
3. **Beim ersten Modell:** `simulate` ist ohne aktives Modell `ACCESS_DENIED`. Legen Sie statt dessen in den Prüffällen
   des Modells fest, dass die Änderung an der eigenen Identität verweigert wird, und prüfen Sie sie mit `checkModel`.

**Erfolg:** Mit aktivem Modell zeigt `simulate` für eine Person, die eines dieser Attribute an der eigenen Identität
ändern will, eine Verweigerung; beim ersten Modell besteht der Prüffall.

**Wenn es scheitert:** Erlaubt ein Stand die Änderung noch, passen Sie ihn an und
[geben ihn erneut frei](#ein-regelpaket-oder-modell-freigeben-und-aktivieren).

**Grund:** Folgt ein Recht, Konto oder eine Zuordnung erst aus einem selbst gepflegten Attribut zusammen mit einer
genehmigten Rolle, **sieht die genehmigende Person das nicht**. Wer eine Rolle genehmigt, lässt alles zu, was die
freigegebenen Regeln aus ihr und den vorhandenen Angaben folgen lassen.

**Grenzen:** Rechte, die ein Zielsystem selbst aus dorthin geschriebenen Attributen ableitet, erkennt das Framework
nicht; auch die Prüfung auf eigene Vorteile erfasst sie nicht. Prüfen Sie je Ziel, welche geschriebenen Attribute dort
Rechte begründen, und geben Sie auch diese nicht zur Selbstpflege frei.

## Einen unbestimmten Wert bestätigen

**Wann:** Wirkt erst die Neuberechnung eines Attributs zu Gunsten einer auslösenden Person, gilt der Wert als
unbestimmt: Aus ihm folgt weder Recht noch Konto, und ein Verbot, das ihn liest, trifft zu, auch für Unbeteiligte.

**Voraussetzungen:** eine unbeteiligte Person mit zugeordneter, aktiver Identität, `calculated.value.read` und
`calculated.value.confirm` am Objekt und Attribut sowie Leserecht auf beides.

**Schritte (`UndeterminedValuePort`):**

1. Listen Sie offene Werte (`list`). Die Liste führt nur, was Sie lesen dürfen, aufsteigend nach Objekt und Attribut,
   mit `limit` und `nextCursor`.
2. Sehen Sie den Wert in der Vorschau an (`preview`).
3. Bestätigen Sie genau diese Vorschau (`confirm`, eine entscheidende Handlung).

**Erfolg:** Der Wert ist geschrieben und erscheint nicht mehr in `list`; Audit `CALCULATION_CONFIRMATION`. Abhängige
berechnete Werte rechnet die Neuberechnung nach.

**Wenn es scheitert:** `UNDETERMINED_VALUE_CHANGED` (Eingaben oder Regelstand geändert: neue Vorschau),
`SCHEMA_VALIDATION_FAILED` (`previewDigest` oder `commandId` fehlt), `UNDETERMINED_CONFIRMATION_INVALID` (kein offener
Wert, auch in der Vorschau), `FOUR_EYES_VIOLATION` (Sie haben ihn mit ausgelöst, oder die Auslösenden sind unbekannt),
`OWN_ADVANTAGE_REJECTED`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`.

**Grenzen:** Werte, die aus ruhenden Beziehungen unbestimmt sind, bestätigen Sie nicht hier, sondern indem Sie die
[Beziehung bestätigen](identitaeten-verwalten.md#ruhende-beziehungen-nach-einem-austritt-bestätigen). Ohne
Identitätsverwaltung bestätigt niemand. Nach einem Restore ist eine verlorene Bestätigung zu wiederholen. Die
Schnittstelle einer weiteren Komposition bietet dieselben Schritte (`GET /v1/undetermined-values`, `GET` mit Objekt und
Attribut als Vorschau, `POST …/confirm`); jede Antwort des REST-Adapters, jeder Route, trägt
`Cache-Control: no-store`; legen Sie den Wert der Vorschau nicht ab.

## Eine eigene Policy einsetzen

**Anlass:** Die ausgelieferte Policy passt nicht zu Ihrer Anwendung.

**Wer:** der Entwickler/Integrator ([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)).

**Voraussetzungen:** Testkit und eine Testinstanz Ihrer Festlegungen.

**Schritte:**

1. Setzen Sie `PolicyPort` um. Ihre Umsetzung verweigert ohne zutreffende Erlaubnis und bei nicht auswertbarer Policy,
   verzögert keinen Entzug durch Zwischenspeicher, trennt Mandanten und verweigert nicht aktive Identitäten. Beim
   Anlegen erhält sie für pseudonymisierte Attribute keinen Wert, allein ihre Kennung in `proposedProtected`; behandeln
   Sie ihn als vorhanden und unbekannt.

   Wenn Sie eine `Resource` selbst bilden, geben Sie bei `OBJECT` sowohl `typeId` als auch `objectId` an.
   Bei `NEW` ist `typeId` erforderlich und `objectId` optional. `ALL_OF_TYPE` und `ANY_OF_TYPE` führen von diesen
   Feldern nur `typeId`, `TENANT` und `RECORD` keines. Andere Kombinationen weist der Konstruktor mit
   `IllegalArgumentException` ab, bevor die Policy entscheidet.
2. Beantworten Sie die Fragen zu Attributen. Das Framework stellt `attribute.read` und `attribute.write` für jedes
   gelesene und jedes geschriebene Attribut, auch für ungeschützte, je Attribut eine Frage:
   - Hat Ihre Policy zu dem Attribut keine Festlegung, antwortet sie auf `attribute.read` mit `ALLOW`, wenn das Recht am
     Objekt genügt, sonst mit `HIDE`. Mit `HIDE` fehlt das Attribut in der Antwort; ändern lässt es sich nicht.
   - `DENY` auf `attribute.read` weist den ganzen Abruf ab. Eine Policy, die unbekannte Aktionen mit `DENY` beantwortet,
     sperrt so jedes Lesen von Objekten mit Attributen.
   - Trägt die Frage `explicit`, zählt allein eine Festlegung, die das Attribut nennt; ohne sie ist die Antwort beim
     Lesen `HIDE`.
   - Das Ändern fragt zuerst die Leserechte am Objekt, an den genannten Attributen und am Ziel entfernter Beziehungen,
     erst danach die Rechte zum Ändern.

   Ein Muster zeigt
   [`BeispielPolicy.kt`](../../blf/testing/blf-testing/verbraucher/src/test/kotlin/beispiel/BeispielPolicy.kt).
3. Antworten Sie schnell und lesen Sie je Entscheidung wenig. Ein lesender Aufruf hält bis zu seinem Ende eine geteilte
   Sperre des Mandanten; was das für Änderungen an Rechten heißt, steht unter
   [Lange lesende Aufrufe](komposition.md#lange-lesende-aufrufe-begrenzen).
4. Weisen Sie das mit den Vertragsfällen nach. `POL-CT-26` prüft die Antwort ohne Festlegung.
5. Bestimmen Sie selbst, wie ihre Festlegungen entstehen.

**Erfolg:** Die Vertragsfälle bestehen, die Initialisierung gelingt, und ein Aufruf ohne Erlaubnis wird mit
`ACCESS_DENIED` abgewiesen.

**Wenn es scheitert:** Der Bericht der Vertragsfälle nennt je Fall das Ergebnis. Ohne angebundenen Port scheitert die
Initialisierung (`PORT_NOT_CONFIGURED`); antwortet Ihre Umsetzung nicht, unvollständig oder mit einer Ausnahme, wird
jeder betroffene Aufruf verweigert (`POLICY_UNAVAILABLE`).

**Was dann fehlt:** Berechtigungsmodell, Prüffälle, `checkModel` und Simulation; die Berechtigungsabfragen
(`PolicyQueryPort` ist nicht angebunden); die Prüfung auf eigene Vorteile bei den Änderungen eines Principals, für
Rechte wie für Konten und Zuordnungen. **Diesen Schutz stellt das Framework dann nicht her.** Für Rechte heißt das:
Die Verarbeitung nach freigegebenen Regeln (Prozesse und Neuberechnung) kann Werte und Beziehungen ändern, aus denen
Ihre Policy Rechte ableiten kann, auch für die Person, die sie ausgelöst hat. Ändert sie ein geschütztes Merkmal
(Abgleichsmerkmal eines Ziels) einer Identität dieser Person, weist das Framework das bei jeder Policy ab
(`FOUR_EYES_VIOLATION`). Ob Ihre Policy aus anderen Werten und Beziehungen Rechte macht und ob die Person sich damit
etwas verschafft, prüft das Framework nicht. Prüfen Sie vor jeder Freigabe eines Regelpakets, welche Werte und
Beziehungen es ändert und ob Ihre Policy daraus Rechte macht, und geben Sie keines frei, das auslösenden Personen so
Rechte verschaffen kann.

**Was weiter gilt:** die Vier-Augen-Regeln, die Bedingung entscheidender Handlungen, das Verbot der Selbstbenennung und
der direkten Selbstzuweisung. Bei jeder Policy weist die Verarbeitung auslösenden Personen außerdem keine Rolle zu und
verschafft ihnen kein Konto und keine Zuordnung. Läufe führender Quellen halten für Beteiligte vorsichtshalber mehr
zurück.

## Wenn die Policy ausfällt

**Anlass:** Aufrufe scheitern mit `POLICY_UNAVAILABLE`.

**Voraussetzungen:** Zugriff auf Log, Datenhaltung und die Stände der Modelle.

**Schritte:**

1. Erkennen Sie `POLICY_UNAVAILABLE`: Aufrufe werden verweigert; asynchrone Verarbeitung versucht es erneut.
2. Prüfen Sie Modell, Datenhaltung und, falls angebunden, Ihren `SystemRoleProvider`: Auch sein Ausfall führt zu diesem
   Code.

**Erfolg:** Aufrufe werden wieder entschieden.

**Wenn es scheitert:** Liegt es am aktiven Modell, aktivieren Sie
[einen neuen Stand](#eine-aussperrung-beheben).

**Ohne eigene Erlaubnis und auch bei Ausfall wirken** zeitgesteuerte Übergänge samt Provisionierung (Eintritt, Austritt
zum Datum, Beginn und Ende einer Zuweisung), angeforderte, zeitgesteuerte und freigegebene Läufe führender Quellen und
der Entzug in Zielen. Eine später entzogene Berechtigung hält also keinen vorgesehenen Übergang auf. Ändern Sie dafür
das Datum, den Zustand oder die Zuweisung
([Einen datierten Übergang absagen](identitaeten-verwalten.md#einen-datierten-übergang-absagen-oder-verschieben)).
**Entfernen Sie dazu nie das Eintrittsdatum:** Das aktiviert die Identität sofort.

Auch das Zurückschreiben berechneter Attribute und die Befehle von Prozessen brauchen keine eigene Erlaubnis. Muss
dabei auf eigene Vorteile geprüft werden und ist das Modell nicht auswertbar, wird später wiederholt.

**Prozesse** wirken auf der Grundlage ihres freigegebenen Regelpakets. Ausnahme: Ein Abgleichs- oder
Korrelationsmerkmal ändert ein Prozess nur, wenn das Modell es diesem Prozess ausdrücklich erlaubt; die Erlaubnis gilt
auch für spätere freigegebene Stände.

**Rufen Sie aus einer Activity keine ändernden Driving Ports auf.** Das Framework weist einen solchen Aufruf mit
`ACCESS_DENIED` ab, gleich welche Rechte der Principal hat, und schreibt Operation und Mandant als Warnung ins Log; ein
Audit-Ereignis entsteht nicht. Die Sperre gilt auch für Threads, die die Activity startet und die den Kontext ihres
Erzeugers übernehmen; das tun Java-Threads ohne andere Angabe. Sie endet, wenn `execute` zurückkehrt oder eine Ausnahme
wirft. Lesende Aufrufe bleiben möglich, mit einer Ausnahme: `ReidentificationPort.read`
ist gesperrt, weil das Lesen einer Freigabe zur Rückführung deren Ablauf festschreibt.

**Grenze:** Arbeit, die eine Activity an bestehende Thread-Pools, an einen anderen Prozess oder über REST weitergibt,
erkennt das Framework nicht. Dasselbe gilt für einen Thread, der den Kontext seines Erzeugers nicht übernimmt, etwa nach
`inheritInheritableThreadLocals(false)`. Solche Arbeit läuft mit ihrem Principal ohne auslösende Personen.

## Fehler beheben

Suchen Sie den Code in [Fehlerkennungen der Autorisierung](#nachschlagen-fehlerkennungen-der-autorisierung).

## Nachschlagen: Form eines Prüffalls

Ein Prüffall steht in `testCases` des Modells und läuft allein auf seiner eigenen Ausgangslage, ohne Datenhaltung.

| Feld | Inhalt |
|---|---|
| `caseId` | Kennung des Falls |
| `state` | Ausgangslage (unten) |
| `call` | wahlweise `time` und `permissions` des Aufrufs |
| `request` | genau eines von `principal` und `process`; `action`; `resource { kind, typeId?, objectId?, recordKind?, recordId?, proposed?, proposedRelations? }`; wahlweise `attributeId`, `relationTypeId`, `targetRef` |
| `expected` | `ALLOW`, `DENY` oder `HIDE` |

| Teil von `state` | Felder |
|---|---|
| `identities` | `identityId`, `kind` (`PERSON`, `SERVICE`), `active`, `attributes` |
| `principals` | `issuer`, `principalId`, `systemRoles`, wahlweise `principalType`, `identityId` |
| `objects` | `typeId`, `objectId`, `attributes`, `undetermined` |
| `relations` | `relationTypeId`, `sourceId`, `targetId`, wahlweise `dormant` |
| `roles` | `roleId`, `permissions`, `owners`, `assignedTo` |
| `records` | `recordKind` (`ASSIGNMENT`, `ACCESS_REQUEST`, `CAMPAIGN`), `recordId`, wahlweise `fields`, `links` (unten) |

| Art (`recordKind`) | `fields` | `links` |
|---|---|---|
| `ASSIGNMENT` | — | `beneficiary`, `requestedRole` |
| `ACCESS_REQUEST` | `kind` (`ASSIGN`, `REVOKE`), `state` (`REQUESTED`, `APPROVED`, `REJECTED`, `WITHDRAWN`, `EXPIRED`, `EXECUTED`, `FAILED`); bei einem Zugriff außerdem `offerId` (`UUID`), `relationTypeId` (`TEXT`) | `beneficiary` und `requestedRole`, bei einem Zugriff statt `requestedRole` `requestedTarget` |
| `CAMPAIGN` | `state` (`DRAFT`, `PENDING`, `RUNNING`, `ESCALATED`, `CLOSED`) | `reviewers` mit `identityId`, wahlweise `dormant` |

Ein Wert in `fields` steht in der Textform seines Typs, wie ein Attribut; ein Feld, das die Art führt und der Eintrag
nicht nennt, hat keinen Wert. `beneficiary` und `identityId` in `reviewers` verweisen auf eine Identität,
`requestedRole` auf eine Rolle, `requestedTarget` auf ein Objekt der Ausgangslage.

Jeder der sechs Teile von `state` steht im Fall, auch als leere Liste.
Kennungen sind UUIDs; Werte stehen in der Textform ihres Typs
([Regelpakete](regelpakete.md#nachschlagen-typen-und-textform-der-werte)).
Ein Principal, den `principals` nicht führt, hat weder Identität noch Systemrolle. Ein Fall besteht nur bei genau dem
erwarteten Ergebnis. Unbekannte Kennungen und Werte falschen Typs weisen den Stand ab (`RULE_PACKAGE_REJECTED`).

Ebenso weisen ab: eine leere `caseId`, eine allein aus Leerraum oder eine gleich der eines früheren Falls; in `resource`
ein `typeId` bei `TENANT` oder ein fehlendes bei `OBJECT`, `NEW`, `ALL_OF_TYPE` und `ANY_OF_TYPE`, ein fehlendes
`objectId` bei `OBJECT` oder eines bei `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE` und `TENANT`, `proposed` oder
`proposedRelations` bei `OBJECT`, `ALL_OF_TYPE`, `ANY_OF_TYPE`, `TENANT` und `RECORD`; bei `RECORD` außerdem ein
`typeId` oder `objectId`, ein fehlendes `recordKind` oder `recordId` und in der Anfrage `attributeId`,
`relationTypeId` oder `targetRef`, bei jeder anderen Art ein `recordKind` oder `recordId`; ein `recordId`, zu dem
`records` keinen Eintrag derselben Art führt; eine unbekannte `action` und eine, die nicht zur Anfrage passt. Bei
`TENANT` passt keine, die nicht mandantenweit gilt, bei `RECORD` allein eine für Datensätze der Art `recordKind`. Bei
den übrigen Arten passt mit `attributeId` keine, die kein Attribut nennt, und `pseudonym.query` allein bei
`ALL_OF_TYPE`; ohne `attributeId` mit `relationTypeId` allein `relation.create` und `relation.delete`; ohne beide
keine, die allein mandantenweit, für einen Datensatz, für die Installation, für ein Attribut oder für eine Relation
gilt. Eine Aktion an einem Objekt passt bei jedem Typ. In `records` weisen ab: ein Feld in `fields` oder `links`, das
die Art nicht führt, bei `ACCESS_REQUEST` `requestedRole` neben `requestedTarget`, `offerId` oder `relationTypeId`, und
ein Verweis in `links` auf eine Identität, Rolle oder ein Objekt, das die Ausgangslage nicht führt. Weiter weisen ab:
ein Wert außerhalb von `@Range` oder `@Decimal` seines Attributs, bei einer Liste von Dezimalzahlen auch ein Element
außerhalb von `@Decimal`, und bei einer Liste eine Zahl der Elemente außerhalb von `@Size` (die Länge eines Textes
bleibt ungeprüft); eine Identität oder Rolle mit der Kennung einer früheren, ein Principal mit `issuer` und
`principalId` eines früheren, ein Objekt mit `typeId` und `objectId` eines früheren, ein Objekt des Typs `identity` mit
der Kennung einer Identität, eine Beziehung mit Art, Quelle und Ziel einer früheren, ein Datensatz mit Art und
Kennung eines früheren; ein Eintrag in `undetermined` für ein Attribut, das `attributes` führt oder ein früherer
Eintrag schon nennt.

Innerhalb eines Eintrags sind diese Listen Mengen: `assignedTo`, `permissions` und `owners` (gleich nach `issuer` und
`principalId`) einer Rolle, `systemRoles` eines Principals, `reviewers` eines Datensatzes (gleich nach `identityId`),
`permissions` von `call` und `proposedRelations` der Ressource (gleich nach `relationTypeId` und `targetId`). Ein
zweites gleiches Element weist den Stand ab, der Feldpfad nennt das spätere. Der Wert eines Listenattributs in
`attributes` oder `proposed` ist keine dieser Listen; gleiche Elemente sind dort zulässig.

## Nachschlagen: Fehlerkennungen der Freigabe

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `RULE_PACKAGE_NOT_APPROVED` | Unterschrift oder Principal fehlt, dieselbe Person, Übernahme der Liste gescheitert | Unterschriften und Liste prüfen |
| `RULE_PACKAGE_INTEGRITY_FAILED` | Digest, Unterschrift oder Schlüssel ungültig, auch bei der Aktivierung abgelaufen | Neu erstellen und mit gültigen Schlüsseln unterschreiben; nennt das Audit `LOADED`, [lädt ein aktiver Stand nicht](regelpakete.md#ein-paket-ersetzen-dessen-aktiver-stand-nicht-lädt) |
| `RULE_PACKAGE_SCOPE_MISMATCH` | Stand für andere Installation oder anderen Mandanten | Für das richtige Ziel unterschreiben |
| `RULE_PACKAGE_SUPERSEDED` | Stand steht vor einem schon aktivierten | Unter neuer Version erstellen |
| `RULE_PACKAGE_REJECTED` | Unzulässiger Inhalt, mit Regel bzw. Feldpfad | [Paket korrigieren](regelpakete.md) |
| `POLICY_RELATION_TARGET_MISSING` | Erlaubnis für `relation.*` ohne Ziel | Ziel nennen, notfalls `ANY` |
| `POLICY_MODEL_TESTS_FAILED` | Prüffall fehlt oder scheitert | Modell bzw. Prüffälle korrigieren |

Ein Verstoß im Bericht von `checkModel` nennt den Feldpfad ab der Wurzel der Datei, etwa
`$.policyModel.rules[1].resource.typeId` (Index ab 0). Er nennt das verletzte Feld: ein fehlendes Feld sich selbst,
eine doppelte Kennung ihr späteres Vorkommen. Eine Bedingung über mehrere Felder, etwa genau eines von `principal` und
`process`, nennt das Objekt, ein Typfehler im Ausdruck den Knoten, an dem die Prüfung scheitert, bei einer
Rechenfunktion das Argument. Liegt der Verstoß in einer Regel, deren `ruleId` eine Zeichenkette ist, nennt er diese
`ruleId`, sonst keine.

Der Bericht nennt jeden Verstoß, geordnet nach `ruleId` (ohne `ruleId` zuerst), Feldpfad und Fehlerkennung, aber keinen
Folgeverstoß: Unter einem Feld, das fehlt, unbekannt ist, an seiner Stelle nicht stehen darf oder nicht die verlangte
Art hat, prüft er nichts, ebenso unter einem Knoten eines Ausdrucks mit unbekannter oder unzulässiger Funktion. Ein
Feld, an dem oder unter dem ein Verstoß liegt, hat keinen Wert; eine Prüfung, die den Wert eines solchen Felds liest,
entfällt, und das Feld, an dem sie steht, hat dann ebenfalls keinen Wert. Jede andere Prüfung läuft weiter, auch an
demselben Objekt und an jedem Eintrag derselben Liste: Ist etwa der Typ der Ressource einer Regel unbekannt, entfallen
die Prüfung ihrer Attribute und die des Anschlusses von `path` an den Typ, nicht aber die eines unbekannten Typs oder
Schritts unter `target` und einer unzulässigen Funktion in dessen Bedingung. Liegt in einem Ausdruck ein Verstoß an
einem Knoten, prüft der Bericht die Typen der Teile daneben weiter. Verletzt die Datei ihre Form, ist sie also kein
lesbares JSON, trägt sie einen doppelten Schlüssel, eine JSON-Zahl oder `null`, steht allein dieser Verstoß im Bericht;
ist der Kopf verletzt, stehen allein dessen Verstöße darin.

Nennt der Bericht Verstöße, weisen Übergabe und Aktivierung mit der Fehlerkennung des ersten in dieser Ordnung ab; die
Meldung nennt seine `ruleId` und seinen Feldpfad, soweit er sie hat.

## Nachschlagen: Operationen der Berechtigungsabfragen

| Sie wollen | Operation |
|---|---|
| eine Entscheidung abfragen bzw. mit den zutreffenden Regeln erklären | `check`, `explain` |
| Objekte einer Identität bzw. Identitäten zu einem Objekt auflisten | `objects`, `identities` |
| einen Entwurf prüfen und gegen den aktiven Stand vergleichen | `checkModel`, `simulate` |

## Nachschlagen: Welche Rechte Zustimmende gewinnen dürfen

Beispiel: Angebot „Mitglied eines Projekts“, Verantwortliche sind die Eigentümer.

| Regel Ihres Modells: Eigentümer eines Projekts dürfen … | Zustimmung |
|---|---|
| … dessen Mitglieder lesen | angenommen |
| … dessen Mitglieder anlegen und entfernen (Regel nennt allein diese Beziehungsart und nur das eigene Projekt) | angenommen |
| … die Identität eines Mitglieds ändern oder deaktivieren | angenommen: nur geben, wenn Sie das wollen |
| … zusätzlich andere Beziehungen eines Mitglieds anlegen oder entfernen, etwa es in fremde Gruppen aufnehmen | abgewiesen |
| … Mitgliedschaften mit einer Regel pflegen, die weitere Beziehungsarten nennt oder nicht auf das Projekt eingrenzt | abgewiesen |
| … durch die Aufnahme ein anderes Objekt ändern, auch das Projekt selbst oder ein Dokument des Mitglieds | abgewiesen |
| … ein Recht an Anfragen, Berichten oder mandantenweit gewinnen | abgewiesen |

## Nachschlagen: Aktionen für Audit, Aufträge und Pseudonymisierung

Ohne Regel des Modells darf sie niemand.

| Aktion | Wofür | Ressource | Aufgabe |
|---|---|---|---|
| `audit.read` | Audit-Ereignisse des Mandanten lesen | mandantenweit | [Audit lesen](betrieb-audit.md#das-audit-eines-mandanten-lesen) |
| `provisioning.order.read` | Provisionierungsaufträge lesen und auflisten, zusätzlich zu `object.read` | Quellobjekt | [Aufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden) |
| `pseudonymization.run.resume` | Lauf der Pseudonymisierung aus der Quarantäne wiederaufnehmen | mandantenweit | [Läufe](pseudonymisierung.md#die-läufe-verfolgen-und-wiederaufnehmen) |
| `process.read` | Status der Prozessinstanzen lesen und auflisten | mandantenweit | [Prozesse](komposition.md#prozesse-ausführen) |
| `recalculation.resume` | Neuberechnungsaufträge auflisten, aus der Quarantäne wiederaufnehmen und verwerfen, zusätzlich zu `object.read` | Objekt des Auftrags | [Neuberechnungen](komposition.md#gescheiterte-neuberechnungen-wiederaufnehmen-oder-verwerfen) |

Keine der fünf ist eine entscheidende Handlung. Über Aufträge entscheidet `provisioning.order.decide` am Quellobjekt,
zum Lesen der Läufe dient `pseudonymization.run.read` (mandantenweit).

## Nachschlagen: Fehlerkennungen der Autorisierung

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `IDENTITY_CONTEXT_MISMATCH` | Die genannte Identität weicht von der Zuordnung ab | Zuordnung prüfen oder Angabe weglassen |
| `IDENTITY_CONTEXT_MISSING` | Entscheidende Handlung ohne zugeordnete Identität | Principal zuordnen |
| `PRINCIPAL_APPROVAL_REQUIRED` | Direkte Änderung außerhalb von Startzustand und Öffnung | Anfordern und zustimmen lassen |
| `PRINCIPAL_LINK_CONFLICT` | Der Principal ist schon zugeordnet | Bestehende Zuordnung ändern |
| `ALLOWLIST_INVALID` | Doppelte Schlüsselkennung, ein Schlüssel mit verschiedenen Principals, eine andere Schlüsselform oder ein unzulässiges Zeichen in `keyId` oder `principal` | Liste korrigieren und erneut übergeben |
| `OWN_ADVANTAGE_REJECTED` | Änderung zu Gunsten der eigenen Person | Eine andere Person ändern lassen |
| `FOUR_EYES_VIOLATION` | Dieselbe oder die betroffene Person handelt | Andere Person wählen |
| `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` | Policy nicht auswertbar bzw. Grenze überschritten | Modell, Datenhaltung und, falls angebunden, `SystemRoleProvider` prüfen, Beziehungswege kürzen |

## Hintergrund

Das Framework entscheidet selbst, wer was darf, und fragt dafür den `PolicyPort`. Ausgeliefert ist `blf-policy`; sie
entscheidet aus dem **Berechtigungsmodell** des Mandanten. So entscheidet das Framework mit ihr über einen Aufruf:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    direction TB
    A["Aufruf eines Principals"] --> I{"Ist er einer Identität<br/>zugeordnet, die nicht<br/>aktiv ist?"}
    I -->|"ja"| N["Abgewiesen,<br/>nichts geändert"]
    I -->|"nein"| M{"Lässt sich das<br/>Modell auswerten?"}
    M -->|"nein"| N
    M -->|"ja"| V{"Trifft ein<br/>Verbot zu?"}
    V -->|"ja"| N
    V -->|"nein"| E{"Trifft eine<br/>Erlaubnis zu?"}
    E -->|"nein"| N
    E -->|"ja"| Z{"Zusätzliche Regeln erfüllt,<br/>etwa Vier-Augen?"}
    Z -->|"nein"| N
    Z -->|"ja"| J["Ausgeführt"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Das Bild ist vereinfacht: Der Mandant muss aktiv sein. Einige Aktionen sind dem Security Officer vorbehalten. Beim Lesen
kann ein Attribut ausgeblendet werden, ohne dass der Aufruf scheitert. Wenige Wege brauchen keine Erlaubnis,
etwa das Aktivieren eines Modells.

- Ohne zutreffende Erlaubnis ist alles verweigert. Ein Verbot geht jeder Erlaubnis vor.
- Berechtigungen aus dem Sicherheitskontext sind nur Eingabe. Eine Berechtigung einer Rolle erlaubt nur, was eine
  Regel des Modells an sie knüpft.
- Vier-Augen-Regeln, Mandantentrennung und Rechtegrenze der Ziele gelten zusätzlich. Keine Erlaubnis hebt sie auf.
- Fehlt ein Wert, den eine Bedingung braucht, trifft ein Verbot zu und eine Erlaubnis nicht. Tiefe und Aufwand sind
  begrenzt; darüber wird mit `POLICY_LIMIT_EXCEEDED` verweigert.

Weiterlesen: [Zugriffe verwalten](zugriffe-verwalten.md), [Ziele und Quellen](ziele-und-quellen.md),
[Betreiber-Eingaben und Restore](betrieb-restore.md).

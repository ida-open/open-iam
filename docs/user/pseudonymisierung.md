# Attribute pseudonymisieren

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, den Betreiber (Schlüssel und Tresor) und den Verantwortlichen eines
Mandanten (Berechtigungen, Rückführung).

## Die Pseudonymisierung einrichten

**Anlass:** Ein Attribut soll weder im Objektzustand noch in Aufträgen als Klartext stehen.

**Voraussetzungen:** das Attribut hat den Datentyp Text und ist nicht berechnet.

**Schritte:**

1. **Deklarieren** Sie es im Typmodul: `@Pseudonymized(DETERMINISTIC)` (stabiles Pseudonym: gleicher Klartext, gleiche
   Form; nicht rückführbar) oder `@Pseudonymized(TOKENIZED)` (rückführbar; den Klartext hält allein der Tresor,
   gesiegelt).
2. **Binden Sie an:** `blf-security` (Verfahren, Rückführung, Läufe), `PseudonymKeyProvider` (Ihre
   Schlüsselverwaltung) und `PseudonymVault`. Den Tresor-Adapter liefert `blf-persistence-postgresql`.
   Beide Ports braucht jede Installation, in der irgendein registrierter Typ ein Attribut mit `@Pseudonymized` führt.
   Führt ein registrierter Typ ein Attribut mit `DETERMINISTIC`, binden Sie auch `PolicyDataSource` an, mit und ohne
   `blf-policy`; die Umsetzung liefert derselbe Adapter. `EngineInitializationPorts` aus `blf-engine` nennt den Bedarf
   zu Ihren Typen.
3. **Richten Sie den Tresor ein.** Für den mitgelieferten Adapter folgt der Betreiber der
   [PostgreSQL-Anleitung](#den-postgresql-tresor-einrichten).
4. **Der Betreiber legt je Mandant einen eigenen Schlüsselsatz an:** einen Schlüssel für das Pseudonym (`MAC`) und einen
   für den Tresor (`VAULT`), verschieden voneinander und von den Signaturschlüsseln, mit 256 Bit (mindestens 128 Bit).
5. [Initialisieren](komposition.md#das-framework-initialisieren) Sie.

**Erfolg:** Eine Anlage speichert die Form statt des Klartexts: `D1.<keyId>.…` bzw. `T1.…`. Das Lesen liefert die Form.

**Wenn es scheitert:** `TYPE_REGISTRATION_INVALID` (anderer Datentyp, berechnetes Attribut), `PORT_NOT_CONFIGURED`
(ein Port fehlt; der Fehler nennt ihn), `PSEUDONYMIZATION_UNAVAILABLE`
(kein aktiver Schlüssel oder Schlüsselverwaltung nicht erreichbar),
`PERSISTENCE_UNAVAILABLE` (Datenbank mit Objekten und Tresor antwortet nicht oder verweigert den Zugriff). Die Mutation
scheitert dann ganz; einen Rückfall auf Klartext gibt es nicht.

**Beim Schreiben über den Objektport:**

- Geben Sie bei Anlage und Änderung stets den Klartext an, auch wenn er wie eine gespeicherte Form aussieht. Nennen Sie
  das Attribut nicht, bleibt der Wert; `null` entfernt ihn. Ein genanntes Attribut ergibt eine neue Version, auch bei
  gleichem Klartext; ein stabiles Pseudonym entsteht dabei unter dem aktiven Schlüssel neu.
- Die Eindeutigkeit gilt über alle lesbaren Schlüssel. `UNIQUENESS_VIOLATED` nennt das Attribut, nicht den Wert.
- `PSEUDONYMIZATION_UNAVAILABLE` und `PERSISTENCE_UNAVAILABLE` hinterlassen weder Objekt noch Tresoreintrag noch
  Ereignis. Wiederholen Sie denselben Befehl mit derselben `commandId`, sobald die Schlüsselverwaltung bzw. die
  Datenbank wieder antwortet.

**In einem eigenen Wächter (`MutationGuard`):**

- Ihr Wächter erhält für jedes pseudonymisierte Attribut eine gespeicherte Form, nie den Klartext, am Objektport und bei
  einem Prozessbefehl. Setzt der Aufruf denselben Klartext, ist es die bisherige Form, sonst die neue.
- `comparedPseudonymAttributes` nennt die Attribute, deren Klartext mit der gespeicherten Form verglichen wurde. Fehlt
  ein geändertes Attribut dort, schließen Sie aus einer anderen Form nicht auf einen anderen Klartext.
- Lässt sich eine Form nicht bilden, endet der Befehl mit `PSEUDONYMIZATION_UNAVAILABLE`, bevor ein Wächter läuft. Weist
  Ihr Wächter ab, bleiben weder Form noch Tresoreintrag zurück, und ein bereits vergebener Wert wird nicht gemeldet.

**Beim Schreiben über einen Prozessbefehl:**

- `CREATE_OBJECT` und `UPDATE_OBJECT` setzen neue Werte nach denselben Regeln. Die Prüfung auf eigene Vorteile sieht die
  Form, die danach gespeichert wird. Weist sie den Befehl ab, bleibt kein Tresoreintrag zurück.
- Antwortet die Schlüsselverwaltung nicht, endet der Befehl mit `PSEUDONYMIZATION_UNAVAILABLE`; antwortet die Datenbank
  nicht, mit `PERSISTENCE_UNAVAILABLE`. Beides schreibt nichts, und der Prozess weicht dabei nicht auf den Stand des
  Ereignisses aus.

**Grenzen:**

- In Regeln sind nur `exists`, `isNull` und Gleich/Ungleich mit demselben Attribut zulässig.
- Bereichs-, Teiltext-, Muster- und Sortierabfragen sind `PSEUDONYM_QUERY_UNSUPPORTED`.
- Aus einem pseudonymisierten Attribut entsteht weder ein Abgleichsmerkmal noch eine externe Kennung noch der Name
  eines Zielobjekts. Eine [Abbildung](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern), die das täte, wird mit
  `CONNECTOR_CONFIGURATION_INVALID` abgewiesen; eine Einstellung dagegen gibt es nicht. Wählen Sie als Anmeldenamen im
  Ziel ein nicht pseudonymisiertes Attribut.
- Beim Anlegen erfährt die Policy nicht, welchen Wert ein pseudonymisiertes Attribut erhalten soll: Ein Verbot, das den
  Wert braucht, greift, eine Erlaubnis, die ihn braucht, greift nicht.
- Ändert ein Release die Deklaration, stellt das Framework den Bestand nicht um; die Eigenschaft gilt für Werte, die ab
  dann gebildet werden.

## Den PostgreSQL-Tresor einrichten

**Voraussetzungen.** Die Schema-Ableitung und das gewählte Migrationswerkzeug haben die Tabellen
`blf_vault_entry` und `blf_vault_lookup` in der Datenbank des Objektspeichers angelegt. Der Betreiber hat
eine dedizierte `NOLOGIN`-Eigentümerrolle für den Tresor und einen gewöhnlichen Anwendungslogin. Der
Anwendungslogin darf kein Mitglied der Tresorrolle sein und braucht für seine übrigen Aufgaben die üblichen
Rechte am Objektschema. Verwenden Sie für die Tresorrolle keine Standardprivilegien an Dritte.

1. Erzeugen Sie aus dem bereitgestellten PostgreSQL-Adapter mit
   `PostgresVaultSetup.sql("vault_owner", "openiam_app", "public")` die SQL-Datei. Geben Sie die tatsächlichen
   Rollen und das Quellschema an. Die Namen bestehen aus Kleinbuchstaben, Ziffern und Unterstrichen und beginnen
   mit einem Buchstaben. Der Adapter verwendet als Ziel das feste Schema `blf_vault`.
2. Führen Sie die gesamte Datei einmalig mit dem Betreiberlogin aus, der die Tabellen umziehen und die
   Eigentümerrolle annehmen darf. Die Datei enthält eine Transaktion. Sie zieht die beiden Tabellen samt
   Daten und Fremdschlüssel um, richtet die Funktionen ein und prüft die für den Anwendungslogin wirksamen
   Tabellen- und Schemarechte. Bei einem Fehler rollen Sie die Einrichtung zurück.
3. Binden Sie `PostgresPseudonymVault` als `PseudonymVault` ein. Die Anwendung ruft den Port mit derselben
   `PostgresUnitOfWork`-Transaktion wie den Objektspeicher auf. Der Anwendungslogin erreicht die dafür
   freigegebenen Funktionen. Der Betreiber prüft die Freigabe mit einem normalen Login; dessen direkte
   Tabellenabfragen und Rollenwechsel auf die Tresorrolle müssen scheitern.
4. Bei späteren Migrationen verwaltet das Migrationswerkzeug die beiden Tresortabellen im Schema
   `blf_vault`. Der Operator verwaltet Rollen und Funktionen mit der PostgreSQL-Einrichtung.
   Halten Sie das Protokollieren von JDBC-Parametern und SQL-Parameterwerten für diese Aufrufe ausgeschaltet.
   Lassen Sie den Logger `org.postgresql` über der Stufe `FINEST`: Dort schreibt der JDBC-Treiber gebundene Werte und
   damit die gespeicherten Formen ins Log.

Die Funktionen schreiben in der PostgreSQL-Transaktion des Aufrufers. Commit und Rollback gelten gemeinsam
für Objekte und Tresoreinträge. Die Rollen trennen den direkten SQL-Zugriff. Innerhalb des erlaubten
Funktionszugriffs prüft der Adapter den Mandanten und den Attributkontext des Port-Aufrufs.

**Nachtrag an einem bestehenden Tresor.** Fehlt einem früher eingerichteten Tresor die Funktion
`blf_vault.get_entry_for_update`, scheitert jede Änderung, die einen vorhandenen Eintrag wiederverwendet, mit
`PERSISTENCE_UNAVAILABLE`. Erzeugen Sie mit `PostgresVaultSetup.boundReadSql("vault_owner", "openiam_app")` und
denselben Rollen wie bei der Einrichtung die SQL-Datei, halten Sie die Anwendung an und führen Sie die Datei mit dem
Betreiberlogin aus. Sie ist eine Transaktion und wiederholbar; Einträge, Tabellenrechte und die übrigen Funktionen
bleiben unverändert. Ein neu eingerichteter Tresor braucht den Nachtrag nicht.

## Ein Ziel mit pseudonymisierten Attributen versorgen

**Anlass:** Ein Zielsystem braucht den Klartext.

**Voraussetzungen:** Das Attribut ist `TOKENIZED`; ein `DETERMINISTIC`-Attribut ist nie rückführbar.

**Schritte:**

1. Nennen Sie das Attribut in der [Abbildung des Ziels](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern).
2. Erlauben Sie im Berechtigungsmodell dem Provisionierungs-Worker (`issuer` = `system`, `principalId` =
   `provisioning-worker`) `pseudonym.reidentify.target`.

**Erfolg:** Aufträge werden `VERIFIED`; Audit `REIDENTIFICATION`. Der Klartext steht in keinem Auftrag und keinem Log.

**Wenn es scheitert:** Der Auftrag endet dauerhaft mit `MAPPING_VIOLATION` (Attribut nicht genannt, nicht rückführbar
oder Rückführung verweigert). Ein Entzug im Ziel braucht diese Erlaubnis nicht und läuft trotzdem: Deaktivieren,
Löschen, Entziehen einer Zuordnung und das
[Zurücknehmen eines Werts](ziele-und-quellen.md#ein-gesperrtes-feld-freischalten).

## Nach einem pseudonymisierten Wert suchen

**Anlass:** Sie kennen den Klartext und suchen das Objekt dazu.

**Voraussetzungen:** Leserecht auf Typ und Attribut bei jedem Objekt, das Sie lesen dürfen, **und** ausdrücklich
`pseudonym.query` am Attribut.

**Lokaler Einstieg in der Referenzanwendung:** Verwenden Sie `selection.findByAttribute(context, query)` an der
Basiskomposition. Geben Sie in `AttributeQuery` den Klartext als `TypedValue.Text`, die Snapshot-Version des Typs und
dieselbe Korrelation wie im Kontext an. Für Datum, Zeitpunkt und Dezimalzahlen nutzt der Port
`ObjectValue`. Ein Attribut ohne Pseudonymisierung braucht einen Index oder die Zusage der Eindeutigkeit. Die Rollen
müssen die Auswahl am Attribut bei jedem für sie lesbaren Objekt erlauben. Eine Folgeseite verwendet `nextCursor`
als `cursor` der nächsten Anfrage. Der Kern prüft die Rechte erneut. Der Anwendungsfall liefert bis zu 100 sichtbare
Ergebnisse ohne Angabe und akzeptiert Grenzen von 1 bis 1000.

**Schritte:** Rufen Sie `findByAttribute` des `BusinessLogicRuntime` mit dem Klartext und `addressUse = NONE` auf, über
REST `POST /v1/objects/search` mit dem Wert im Anfragerumpf. Nur Gleichheit. Setzen Sie den Wert nie in die Adresse:
`GET /v1/objects` weist ein pseudonymisiertes Attribut mit `PSEUDONYM_QUERY_UNSUPPORTED` ab, und der Wert steht dann
womöglich schon in Protokollen vorgelagerter Komponenten. Ein eigener Driving Adapter hält es ebenso.

**Erfolg:** Kennung und Version der Treffer, seitenweise; weder Klartext noch Form in der Antwort. **Jeder Aufruf, auch
jede Folgeseite und jeder abgewiesene, steht im Audit** (`PSEUDONYM_QUERY`), ohne den gesuchten Wert. Ausgenommen sind
allein Aufrufe, die ohne Wirkung vor jedem Datenzugriff abgewiesen werden (Framework nicht initialisiert,
`correlationId` in falscher Form, Mandantenkontext fehlt oder ist mehrdeutig, Mandant unbekannt, gelöscht oder
gesperrt), und der Ausfall der Datenhaltung.

**Wenn es scheitert:** `ACCESS_DENIED`, `PSEUDONYM_QUERY_UNSUPPORTED`, `PERSISTENCE_UNAVAILABLE` (das Audit ließ sich
nicht schreiben; dann gibt es keine Treffer).

Dieselbe Berechtigung und dasselbe Audit gelten, wenn Sie
[beim Prüfen von Regeln](regelpakete.md#prüfen-was-regeln-zu-einer-änderung-sagen) einen Wert eines pseudonymisierten
Attributs vorgeben, den eine Regel vergleicht.

**Vergeben Sie `pseudonym.query` sparsam:** Wer die Berechtigung hat, kann Kandidatenwerte ohne Begrenzung ihrer Zahl
bestätigen, und das Audit nennt sie nicht. Auch ohne sie bestätigt `UNIQUENESS_VIOLATED` an einem eindeutigen Attribut,
dass ein Wert vorhanden ist.

## Einen Klartext zurückführen

**Anlass:** Auskunft an eine betroffene Person, Sicherheitsvorfall, rechtliche Pflicht oder Betriebsunterstützung.
Berichte zeigen auch Prüfenden nur das Pseudonym.

**Voraussetzungen:** ein `TOKENIZED`-Attribut; **zwei verschiedene Principals** (mit Identitätsverwaltung zwei
Personen): einer mit `pseudonym.reidentify.request` und Leserecht auf das Attribut, einer mit
`pseudonym.reidentify.approve`. Teilen Sie beides nicht derselben Person für dieselben Objekte zu. Das Framework
erkennt dieselbe Person nur über Ihre
[Zuordnung der Principals](autorisierung-einrichten.md#principals-identitäten-zuordnen); ohne Identitätsverwaltung
unterscheidet es allein Principals.

**Leserecht bei festen Zuteilungen:** Vergeben Sie Rechte über `grants` in der
[Komposition](komposition.md), folgt das Leserecht auf jedes Attribut dem Leserecht am Objekt. Für die Anforderung
genügt dann `object.read` zusammen mit `pseudonym.reidentify.request`. Eine eigene Zuteilung von `attribute.read` wirkt
nicht: Sie öffnet kein Attribut, und ihr Fehlen sperrt keines. Wollen Sie das Lesen eines Attributs und damit seine
Rückführung sperren, setzen Sie das
[Berechtigungsmodell](autorisierung-einrichten.md#das-erste-berechtigungsmodell-erstellen) oder eine
[eigene Policy](autorisierung-einrichten.md#eine-eigene-policy-einsetzen) ein. Die Freigabe durch einen zweiten
Principal ist in jedem Fall nötig.

In der Basiskomposition erreichen Sie den Port mit `reidentification`. Die Zeitspanne ist am Konstruktor mit
`reidentificationGrantTtl` einstellbar. Bei der Freigabe beginnt sie von vorn. Die Frist endet genau an `expiresAt`.

**Schritte** (`ReidentificationPort`, auch ohne Identitätsverwaltung nutzbar):

1. Der Erste fordert an (`request`): **ein** Objekt (Typ und Kennung), die Attribute, den Zweck
   (`DATA_SUBJECT_REQUEST`, `SECURITY_INCIDENT`, `LEGAL_OBLIGATION` oder `OPERATIONAL_SUPPORT`; kein Freitext) und eine
   `commandId`. Er erhält die `grantId`.
2. Der Zweite liest die Anforderung (`read`) und gibt frei oder lehnt ab (`decide` mit `APPROVE` oder `REJECT` und
   `commandId`). Ablehnen geht, solange die Anforderung offen und nicht abgelaufen ist.
3. Der **Anfordernde** führt innerhalb der Gültigkeit aus (`execute`, ohne `commandId`).

**Erfolg:** Die Antwort liefert den Klartext **genau einmal**; protokollieren und speichern Sie sie nicht. Jede Phase
steht als `REIDENTIFICATION` im Audit. Der Klartext wird nie aufgezeichnet: Ging die Antwort verloren, fordern Sie neu
an.

**Wenn es scheitert:** `REIDENTIFICATION_DENIED` (Freigabe durch den Anfordernden oder dieselbe Person),
`REIDENTIFICATION_GRANT_INVALID` (nicht freigegeben, abgelaufen, schon verwendet),
`REIDENTIFICATION_NOT_POSSIBLE` (stabiles Pseudonym, Schlüssel vernichtet, Tresoreintrag fehlt),
`PSEUDONYMIZATION_UNAVAILABLE`, `ACCESS_DENIED` (auch bei unbekannter `grantId`), `IDENTITY_CONTEXT_MISSING`,
`COMMAND_ID_CONFLICT`.

**Grenzen:** Die Gültigkeit ist `REIDENTIFICATION_GRANT_TTL` (Voreinstellung 1 h, 1 Minute bis 24 Stunden; sonst
`PSEUDONYMIZATION_CONFIGURATION_INVALID`). Viele Objekte brauchen je eine Freigabe. Überwachen Sie
`blf.reidentification.count` auf ungewöhnlichen Anstieg.

## Einen Schlüssel wechseln oder vernichten

**Anlass:** Rotation, Widerruf, Kompromittierung. **Wer:** der Betreiber hinter `PseudonymKeyProvider`.

**Vernichten Sie einen Schlüssel erst nach Schritt 5**, weder einen Pseudonym- noch einen Tresorschlüssel vorher. Ein
Lauf in `PENDING` erlaubt es nicht, gleich wie lange er dort steht. Ausgenommen ist das Löschen eines Mandanten
([Schlüssel nach dem Löschen vernichten](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten)). Ein Wechsel
nach Schritt 1 und 2 ohne Vernichtung ist jederzeit möglich: Der alte Schlüssel bleibt lesbar, neue Werte entstehen
unter dem neuen. Einträge unter einem widerrufenen oder kompromittierten Tresorschlüssel lassen sich erst wieder
zurückführen, wenn der Lauf `REKEY_VAULT` sie umgestellt hat.

**Schritte:**

1. **Zuerst nur lesbar:** Führen Sie den neuen Schlüssel auf **allen** Instanzen ein, ohne ihn zu aktivieren: Jede
   nennt ihn in `keys`, mit einem späteren `validFrom` als jeder frühere desselben Zwecks. Das ist Voraussetzung, nicht
   Empfehlung.
2. **Dann aktivieren:** Erst danach nennen Sie ihn als aktiven und stellen den alten ruhend (er bleibt lesbar). Das
   Framework erkennt die Änderungen am Bestand im Abstand `PSEUDONYM_KEY_CHECK_INTERVAL` (60 s, 1 bis 300 s).
   - Pseudonym-Schlüssel: Instanzen dürfen verschiedene als aktive führen; derselbe Klartext erhält dennoch kein zweites
     Pseudonym.
   - **Tresorschlüssel:** Einen Klartext legt nur eine Instanz ab, die den vom Framework erfassten Schlüssel als aktiven
     führt. Bis zur Erfassung gelingt das allein auf Instanzen mit dem alten, danach allein auf umgestellten; die
     anderen melden `PSEUDONYMIZATION_UNAVAILABLE` ohne Teilzustand. Stellen Sie deshalb alle zügig um.
   - Fehlt der neue Schlüssel einer Instanz trotzdem, scheitern dort Anlagen und Änderungen pseudonymisierter Attribute,
     sobald das Framework ihn als aktiv erfasst hat. Während der Einführung (Schritt 1) hält ein noch fehlender
     Schlüssel keine Instanz an.
   - Einen Wechsel zurück auf einen abgelösten Schlüssel erkennt das Framework nicht, ebenso wenig beim Tresor einen
     auf einen Schlüssel mit früherem `validFrom`; beim Tresorschlüssel scheitert dann jedes Ablegen. Führen Sie dafür
     einen neuen ein.
3. Für **rückführbare** Pseudonyme ist `REKEY_VAULT` für Siegelung und Suchschlüssel des Tresors zuständig.
   Der Worker stellt den Tresor auf Instanzen um, die die neuen Schlüssel als aktive führen.
   Warten Sie auf `COMPLETED`. Die Formen am
   Objekt ändern sich nicht. Übernimmt eine Instanz, die den erfassten Schlüssel nicht als aktiven nennt (sie führt
   noch den früheren, auch nach dem Wechsel der Zeile des Tresors), eine Gruppe, meldet sie
   `PSEUDONYMIZATION_UNAVAILABLE`, zählt das aber nicht als Fehlversuch: Sie gibt die Gruppe frei, der Lauf geht aus
   `RUNNING` zurück auf `PENDING` und kommt nicht in `QUARANTINED`, bis eine umgestellte Instanz ihn fortsetzt. Steht
   `processed` eines Laufs still, stellen Sie die übrigen Instanzen um: Nennt nie eine Instanz den neuen Schlüssel als
   aktiven, bleibt der Lauf unbegrenzt `PENDING`; das Framework quarantäniert ihn nicht und meldet es nicht, das
   stehende `processed` ist das einzige Signal. Fehlt ein gebrauchter Schlüssel einer Instanz in `keys` (auch wenn sie
   den neuen nicht als aktiven nennt), oder fällt der Tresor aus, zählt jeder Versuch, und nach `MAX_RECALC_ATTEMPTS`
   (8) steht der Lauf in `QUARANTINED`.
4. **Stabile** Pseudonyme unter einem neuen Schlüssel entstehen nur in Mutationen, die den Wert setzen; bestehende
   bleiben unter dem alten Schlüssel gültig, solange er lesbar ist.
5. **Vernichten:** **Den alten Tresorschlüssel V behalten Sie**, bis der Wechsel nachweisbar ist. Vernichten dürfen
   Sie ihn erst, wenn für jedes rückführbare Attribut gilt:
   - Ein Lauf `REKEY_VAULT` nennt als `sealKeyId` einen Schlüssel, der nach V gültig wurde (`validFrom` in `keys`): Das
     Framework hat die Zeile von V weg umgestellt.
   - Jeder Lauf mit `sealKeyId` V oder einem früheren Schlüssel ist `COMPLETED`.
   - Jeder Lauf mit dem frühesten dieser späteren `sealKeyId` ist `COMPLETED`, keiner offen oder in `QUARANTINED`; zu
     ihnen gehört der Lauf, der die Zeile umgestellt hat.

   Den Wechsel lesen Sie am Lauf ab: `sealKeyId` nennt den Tresorschlüssel, den das Framework beim Anlegen des Laufs
   als erfassten führte. Ein Lauf mit V oder einem früheren Schlüssel, auch ein abgeschlossener, entstand vor dem
   Wechsel weg von V und belegt ihn nicht. Beispiel mit drei Schlüsseln: Das Framework führte V0, die Läufe aus dieser
   Zeit sind `COMPLETED`, und es führt jetzt V1. V1 vernichten Sie nicht, denn kein Lauf nennt einen späteren Schlüssel;
   V0 erst, wenn die Läufe mit V1 `COMPLETED` sind. Der Zeitpunkt Ihrer Aktivierung und `startedAt` belegen den Wechsel
   ebenfalls nicht. Fehlt für ein rückführbares Attribut ein Lauf mit späterem `sealKeyId`, ist der Wechsel für
   dieses Attribut nicht erfasst, und Sie vernichten nichts. Das Framework verhindert die Vernichtung nicht: Sie
   geschieht in Ihrer Schlüsselverwahrung. **Vernichten Sie ihn früher, können noch Einträge unter ihm liegen, deren
   Klartext Sie dann unwiederbringlich verlieren.** Einen kompromittierten Schlüssel melden Sie als kompromittiert
   (`compromisedFrom`) und behalten ihn: Sobald das Framework das erfasst hat, legt es nichts mehr unter ihm ab, und er
   öffnet nur noch im Lauf `REKEY_VAULT`. Führt das geltende Release ein Attribut nicht mehr als rückführbar, stellt
   kein Lauf dessen Einträge um: Mit dem Schlüssel verlieren Sie ihre Rückführung.

   Für den **abgelösten Pseudonym-Schlüssel (MAC)** prüfen Sie, welche Attribute der Mandant hat.

   - Gibt es **kein rückführbares Attribut**, dürfen Sie den Schlüssel nach dem Wechsel vernichten.
     Sie brauchen auf keinen Tresorlauf zu warten.
   - Gibt es **mindestens ein rückführbares Attribut**, behalten Sie den Schlüssel, bis die Läufe `REKEY_VAULT`
     für diesen Wechsel je rückführbarem Attribut `COMPLETED` melden.
     **Prüfen Sie vor der Vernichtung auch `unreadable`.** Ist die Zahl größer als null, konnte der Worker für die
     betroffenen Einträge keinen neuen Suchschlüssel bilden. Findet allein der alte MAC-Schlüssel den Wert noch,
     setzen Sie ihn bei Bedarf erneut, solange dieser Schlüssel lesbar ist. Das erhält das Token und siegelt den
     Wert neu. Vernichten Sie vorher auch diesen Schlüssel, entsteht für denselben Klartext ein neues Token.
     Gegenüber dem alten Token gilt die Eindeutigkeit dann nicht mehr.

   Erst wenn das Framework die Vernichtung des MAC-Schlüssels erfasst, legt es für jedes stabil pseudonymisierte
   Attribut einen Lauf `PURGE_KEY_FORMS` an. Dessen `COMPLETED` bedeutet, dass die letzte Gruppe keine Suchformen
   mehr fand. Über die Umstellung des Tresors sagt es nichts aus.

   Führen Sie jeden vernichteten Schlüssel im Bestand weiter
   als vernichtet. Fehlt ein bekannter Schlüssel ganz, scheitern Änderungen pseudonymisierter Attribute mit
   `PSEUDONYMIZATION_UNAVAILABLE`.

   > **Aufbewahrte Sicherungen brauchen den Tresorschlüssel weiter.** Sicherungen von vor dem Abschluss der Läufe führen
   > Einträge unter dem alten Schlüssel; nach einem Restore bleiben sie ohne ihn dauerhaft unlesbar, und der Klartext
   > lässt sich nicht zurückführen. Auch wenn der Wechsel nachgewiesen ist, vernichten Sie ihn erst, wenn keine solche
   > Sicherung mehr aufbewahrt wird oder Sie diesen Verlust wollen, etwa aus einer Löschpflicht.

Beim [Löschen eines Mandanten](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten) lässt das Framework dessen
Schlüssel über den Port vernichten.

**Erfolg:** Jede Änderung steht als `PSEUDONYM_KEY_CHANGE` im Audit; den Fortschritt lesen Sie je Laufart
([Läufe verfolgen](#die-läufe-verfolgen-und-wiederaufnehmen)).

**Wenn es scheitert:** Ein Lauf in `QUARANTINED` hat seine Versuche erschöpft; beheben Sie die Ursache und
[nehmen Sie ihn wieder auf](#die-läufe-verfolgen-und-wiederaufnehmen). Bis er abgeschlossen ist, vernichten Sie nichts;
für den Tresorschlüssel gilt auch danach Schritt 5.

**Folgen des Vernichtens:** Es wirkt auf alle Pseudonyme des Schlüssels, nicht auf eine Person. Mit einem vernichteten
Tresorschlüssel sind Einträge unter ihm nicht mehr rückführbar. Mit einem vernichteten Pseudonym-Schlüssel entfallen
Gleichheit und Eindeutigkeit gegenüber seinen Formen: Ein weiteres Objekt mit demselben Klartext kann angenommen
werden. Eine Person löschen Sie, indem Sie [ihr Objekt löschen](identitaeten-verwalten.md#eine-identität-löschen).

## Die Läufe verfolgen und wiederaufnehmen

Bei einem bestehenden Schema [rüsten Sie den Zähler der geöffneten
Objekte nach](../referenzanwendung/registry-text-upgrade.md#zähler-der-geöffneten-objekte-nachrüsten), bevor Sie den
Worker starten.

**Anlass:** nach einem Schlüsselwechsel oder einer Vernichtung, und immer, wenn ein Lauf in `QUARANTINED` steht.
Für rückführbare Attribute entsteht `REKEY_VAULT` unter anderem beim Wechsel des Tresorschlüssels oder des
aktiven MAC-Schlüssels.
Für stabile Attribute entfernt `PURGE_KEY_FORMS` die Suchformen eines vernichteten MAC-Schlüssels.

**Voraussetzungen:** zum Lesen `pseudonymization.run.read`, zum Wiederaufnehmen `pseudonymization.run.resume`, beide
mandantenweit. Der Port `PseudonymizationRunPort` ist auch ohne Identitätsverwaltung nutzbar.

**Schritte:**

1. Listen Sie die Läufe (`list`, aufsteigend nach `runId`, seitenweise mit `cursor` und `limit`) oder lesen Sie einen
   (`read`). Je Lauf stehen `runId`, `kind`, `typeId`, `attributeId`, `status`, `processed`, `total` und `startedAt`,
   bei `REKEY_VAULT` außerdem `sealKeyId`, der Tresorschlüssel, den die Erfassung beim Anlegen des Laufs führte
   ([Vernichten](#einen-schlüssel-wechseln-oder-vernichten), Schritt 5).
   Bei `PURGE_KEY_FORMS` nennt `destroyedKeyId` den vernichteten Schlüssel. `processed` zählt die entfernten Formen
   der geltenden und früheren Werte. `total` ist hier unbekannt. Erst eine leere Gruppe schließt den Lauf ab.
   Ein Lauf nach der Wiederherstellung zählt ab 0. Sind alle Suchformen des Schlüssels bereits entfernt, schließt
   er mit `processed = 0` ab. Schreibt eine noch offene Änderung nach Abschluss weitere Formen des vernichteten
   Schlüssels, bleiben sie bis zum Löschen des Objekts oder einem späteren Lauf für denselben Schlüssel bestehen.
   Die Suche nutzt diese Formen nicht. Bei `REKEY_VAULT` zählt `processed` alle erreichten Objekte des Typs,
   auch solche ohne Wert. Mit der ersten festgeschriebenen Gruppe erscheinen `total` und `unreadable`. Die vorab
   gezählte Gesamtzahl `total` ist ein Richtwert, weil Objekte hinzukommen oder wegfallen können. Sie steigt
   mindestens auf `processed` und stimmt bei `COMPLETED` mit ihm überein. `unreadable` zählt jedes Objekt mit
   mindestens einem Eintrag unter einem vernichteten Tresorschlüssel einmal. Solche Einträge verhindern den
   Abschluss nicht. Für die Folgen beim Vernichten des MAC-Schlüssels beachten Sie Schritt 5 oben.
   Bei Abschluss oder Quarantäne nennt das Audit in `REIDENTIFICATION` mit Phase `MIGRATION` die Zahl der seit
   Start oder Wiederaufnahme geöffneten Objekte. Hat ein Objekt sowohl lesbare als auch verlorene Werte,
   zählt es hier und in `unreadable`.
2. Beheben Sie die Ursache der Quarantäne. Fehlt bei `PERSISTENCE_UNAVAILABLE` eine Formtabelle der Werte
   (`pfv_`), halten Sie die Worker an und übernehmen Sie den Bestand über `value-form-upgrade-plan`
   und `value-form-upgrade` mit dem je Tabellenpaar abgeleiteten DDL.
   Prüfen Sie vor der Übernahme, dass alle Ereignisse `ObjectChanged.v2` verarbeitet sind und keine Prozessinstanz
   in `RUNNING` steht. Starten Sie danach die Worker wieder.
3. Rufen Sie `resume(runId, commandId)` auf. Der Lauf geht auf `PENDING`, die Versuche beginnen neu, und er setzt dort
   fort, wo er stand.

**Erfolg:** Der Lauf erreicht `COMPLETED`. Das Audit führt `PSEUDONYMIZATION_RUN` mit `RESUMED`.

**Wenn es scheitert:** `ACCESS_DENIED` (auditiert mit `REJECTED`), `OBJECT_NOT_FOUND` (kein Lauf dieser Kennung im
Mandanten), `PSEUDONYMIZATION_RUN_STATE_INVALID` (nicht in `QUARANTINED`).

**Grenzen:** Die Ports wirken allein im Mandanten des Sicherheitskontexts.

Weiterlesen: [Betreiber-Eingaben und Restore](betrieb-restore.md#schlüssel-verwahren),
[Mandanten verwalten](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten).

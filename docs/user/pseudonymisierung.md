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
3. **Geben Sie dem Tresor eine eigene Datenbankrolle** und ein eigenes Schema: Die Rolle, mit der der Objektspeicher
   arbeitet, besitzt es nicht. Verantwortlich ist der Betreiber.
4. **Der Betreiber legt je Mandant einen eigenen Schlüsselsatz an:** einen Schlüssel für das Pseudonym (`MAC`) und einen
   für den Tresor (`VAULT`), verschieden voneinander und von den Signaturschlüsseln, mit 256 Bit (mindestens 128 Bit).
5. [Initialisieren](komposition.md#das-framework-initialisieren) Sie.

**Erfolg:** Eine Anlage speichert die Form statt des Klartexts: `D1.<keyId>.…` bzw. `T1.…`. Das Lesen liefert die Form.

**Wenn es scheitert:** `TYPE_REGISTRATION_INVALID` (anderer Datentyp, berechnetes Attribut), `PORT_NOT_CONFIGURED`
(Ports fehlen), `PSEUDONYMIZATION_UNAVAILABLE` (kein aktiver Schlüssel, Schlüsselverwaltung oder Tresor nicht
erreichbar). Die Mutation scheitert dann ganz; einen Rückfall auf Klartext gibt es nicht.

**Grenzen:**

- In Regeln sind nur `exists`, `isNull` und Gleich/Ungleich mit demselben Attribut zulässig.
- Bereichs-, Teiltext-, Muster- und Sortierabfragen sind `PSEUDONYM_QUERY_UNSUPPORTED`.
- Ändert ein Release die Deklaration, stellt das Framework den Bestand nicht um; die Eigenschaft gilt für Werte, die ab
  dann gebildet werden.

## Ein Ziel mit pseudonymisierten Attributen versorgen

**Anlass:** Ein Zielsystem braucht den Klartext.

**Voraussetzungen:** Das Attribut ist `TOKENIZED`; ein `DETERMINISTIC`-Attribut ist nie rückführbar.

**Schritte:**

1. Nennen Sie das Attribut in der [Abbildung des Ziels](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern).
2. Erlauben Sie im Berechtigungsmodell dem Provisionierungs-Worker (`issuer` = `system`, `principalId` =
   `provisioning-worker`) `pseudonym.reidentify.target`.

**Erfolg:** Aufträge werden `VERIFIED`; Audit `REIDENTIFICATION`. Der Klartext steht in keinem Auftrag und keinem Log.

**Wenn es scheitert:** Der Auftrag endet dauerhaft mit `MAPPING_VIOLATION` (Attribut nicht genannt, nicht rückführbar
oder Rückführung verweigert). Ein Entzug im Ziel braucht diese Erlaubnis nicht.

## Nach einem pseudonymisierten Wert suchen

**Anlass:** Sie kennen den Klartext und suchen das Objekt dazu.

**Voraussetzungen:** Leserecht auf Typ und Attribut bei jedem Objekt, das Sie lesen dürfen, **und** ausdrücklich
`pseudonym.query` am Attribut.

**Schritte:** Rufen Sie `findByAttribute` des `BusinessLogicRuntime` mit dem Klartext auf. Nur Gleichheit.

**Erfolg:** Kennung und Version der Treffer, seitenweise; weder Klartext noch Form in der Antwort. **Jeder Aufruf, auch
jede Folgeseite und jeder abgewiesene, steht im Audit** (`PSEUDONYM_QUERY`), ohne den gesuchten Wert.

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
`pseudonym.reidentify.approve`. Teilen Sie beides nicht derselben Person für dieselben Objekte zu.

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

**Wenn es scheitert:** `REIDENTIFICATION_DENIED` (Freigabe durch den Anfordernden, anderes Objekt oder Attribut),
`REIDENTIFICATION_GRANT_INVALID` (nicht freigegeben, abgelaufen, schon verwendet),
`REIDENTIFICATION_NOT_POSSIBLE` (stabiles Pseudonym, Schlüssel vernichtet, Tresoreintrag fehlt),
`PSEUDONYMIZATION_UNAVAILABLE`, `ACCESS_DENIED` (auch bei unbekannter `grantId`), `IDENTITY_CONTEXT_MISSING`,
`COMMAND_ID_CONFLICT`.

**Grenzen:** Die Gültigkeit ist `REIDENTIFICATION_GRANT_TTL` (Voreinstellung 1 h, 1 Minute bis 24 Stunden; sonst
`PSEUDONYMIZATION_CONFIGURATION_INVALID`). Viele Objekte brauchen je eine Freigabe. Überwachen Sie
`blf.reidentification.count` auf ungewöhnlichen Anstieg.

## Einen Schlüssel wechseln oder vernichten

**Anlass:** Rotation, Widerruf, Kompromittierung. **Wer:** der Betreiber hinter `PseudonymKeyProvider`.

**Schritte:**

1. Führen Sie den neuen Schlüssel als aktiven ein; den alten stellen Sie ruhend (er bleibt lesbar).
2. Für **rückführbare** Pseudonyme stellt der Lauf `REKEY_VAULT` Siegelung und Suchschlüssel des Tresors um. Warten Sie
   auf `COMPLETED`; die Formen am Objekt ändern sich nicht.
3. **Stabile** Pseudonyme unter einem neuen Schlüssel entstehen nur in Mutationen, die den Wert setzen; bestehende
   bleiben unter dem alten Schlüssel gültig, solange er lesbar ist.
4. Vernichten Sie den alten Schlüssel erst nach `COMPLETED` und wenn Sie ihn nicht mehr brauchen.

   > **Aufbewahrte Sicherungen brauchen ihn weiter.** Sicherungen von vor dem Abschluss führen Tresoreinträge unter dem
   > alten Schlüssel; nach einem Restore bleiben sie ohne ihn dauerhaft unlesbar, und der Klartext lässt sich nicht
   > zurückführen. Vernichten Sie ihn erst, wenn keine solche Sicherung mehr aufbewahrt wird oder Sie diesen Verlust
   > wollen. Soll die Vernichtung das Rückführen auch aus Sicherungen verhindern (etwa nach einer Kompromittierung oder
   > einer Löschpflicht), ist genau das die Wirkung.

**Erfolg:** Jede Änderung steht als `PSEUDONYM_KEY_CHANGE` im Audit; der Lauf nennt `processed` und `total`
([Läufe verfolgen](#die-läufe-verfolgen-und-wiederaufnehmen)).

**Wenn es scheitert:** Ein Lauf in `QUARANTINED` hat seine Versuche erschöpft; beheben Sie die Ursache und
[nehmen Sie ihn wieder auf](#die-läufe-verfolgen-und-wiederaufnehmen). Bis er abgeschlossen ist, vernichten Sie nichts.

**Folgen des Vernichtens:** Es wirkt auf alle Pseudonyme des Schlüssels, nicht auf eine Person. Mit einem vernichteten
Tresorschlüssel sind Einträge unter ihm nicht mehr rückführbar. Mit einem vernichteten Pseudonym-Schlüssel entfallen
Gleichheit und Eindeutigkeit gegenüber seinen Formen: Ein weiteres Objekt mit demselben Klartext kann angenommen
werden. Eine Person löschen Sie, indem Sie [ihr Objekt löschen](identitaeten-verwalten.md#eine-identität-löschen).

## Die Läufe verfolgen und wiederaufnehmen

**Anlass:** nach einem Schlüsselwechsel oder einer Vernichtung, und immer, wenn ein Lauf in `QUARANTINED` steht. Der
Lauf `REKEY_VAULT` folgt auf den Wechsel des Tresorschlüssels, `PURGE_KEY_FORMS` entfernt die Suchformen eines
vernichteten Pseudonym-Schlüssels.

**Voraussetzungen:** zum Lesen `pseudonymization.run.read`, zum Wiederaufnehmen `pseudonymization.run.resume`, beide
mandantenweit. Der Port `PseudonymizationRunPort` ist auch ohne Identitätsverwaltung nutzbar.

**Schritte:**

1. Listen Sie die Läufe (`list`, aufsteigend nach `runId`, seitenweise mit `cursor` und `limit`) oder lesen Sie einen
   (`read`). Je Lauf stehen `runId`, `kind`, `typeId`, `attributeId`, `status`, `processed`, `total` und `startedAt`.
2. Beheben Sie die Ursache der Quarantäne.
3. Rufen Sie `resume(runId, commandId)` auf. Der Lauf geht auf `PENDING`, die Versuche beginnen neu, und er setzt dort
   fort, wo er stand.

**Erfolg:** Der Lauf erreicht `COMPLETED`. Das Audit führt `PSEUDONYMIZATION_RUN` mit `RESUMED`.

**Wenn es scheitert:** `ACCESS_DENIED` (auditiert mit `REJECTED`), `OBJECT_NOT_FOUND` (kein Lauf dieser Kennung im
Mandanten), `PSEUDONYMIZATION_RUN_STATE_INVALID` (nicht in `QUARANTINED`).

**Grenzen:** Die Ports wirken allein im Mandanten des Sicherheitskontexts.

Weiterlesen: [Betreiber-Eingaben und Restore](betrieb-restore.md#schlüssel-verwahren),
[Mandanten verwalten](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten).

# Identitäten verwalten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Identitäten, Organisation und Dienstidentitäten pflegt, und
für den Entwickler/Integrator, der die Anwendungsfälle einbindet
([Eine Anwendung zusammensetzen](komposition.md)). Alles gilt **je Mandant**. Die Berechtigungen stehen in
[Berechtigungen und Ports](#nachschlagen-berechtigungen-und-ports); ohne Zuteilung durch die Policy darf sie niemand.

## Eine Identität anlegen

**Anlass:** eine neue Person oder eine Dienstidentität. Identitäten aus einem Quellsystem legt der
[Lauf der Quelle](ziele-und-quellen.md#eine-führende-quelle-anbinden) an.

**Voraussetzungen:** Berechtigung zum Anlegen eines Objekts `identity` (`object.create`); für ein Datum, eine
Verantwortliche, eine Einheit oder eine Vorgesetzte zusätzlich die jeweilige Berechtigung und je Beziehung
`relation.create`.

**Schritte:**

1. Legen Sie mit `IdentityPort.create` an: Attribute, Art (`PERSON`, Voreinstellung, oder `SERVICE`), wahlweise
   Eintritts- und Austrittsdatum, Einheit, Vorgesetzte; bei `SERVICE` die verantwortliche Person (Pflicht).
2. Soll die Person handeln,
   [ordnen Sie ihren Principal zu](autorisierung-einrichten.md#principals-identitäten-zuordnen).

**Erfolg:** Die Identität ist `ACTIVE`, mit künftigem Eintrittsdatum `PLANNED`. Das Anlegen über die Objektports ist
auch zulässig; es ergibt eine Person, `ACTIVE`, ohne Datum, Einheit und Vorgesetzte.

**Wenn es scheitert:** `RESPONSIBLE_INVALID` (Dienstidentität ohne zulässige Verantwortliche oder Person mit
Verantwortlicher), `MANAGER_INVALID`, `SELF_APPOINTMENT_REJECTED` (die eigene Person als verantwortlich),
`LIFECYCLE_DATE_INVALID`, `ACCESS_DENIED`. Ein Fehler legt nichts an.

**Grenzen:** Die Art ändert keine spätere Operation.

## Eine Identität sofort sperren

**Anlass:** Sicherheitsvorfall. **Nicht** ein Austrittsdatum setzen: Es wirkt erst nach dem letzten Tag. Und nicht
statt dessen austreten lassen: Der Austritt entzieht die Zuweisungen, und die Konten werden nach der
[Löschfrist](#nachschlagen-wirkung-je-zustand) gelöscht.

**Voraussetzungen:** `identity.lifecycle.deactivate`. Der Mandant ist aktiv; in einem gesperrten Mandanten wird
nichts in den Zielen ausgeführt.

**Schritte (`IdentityLifecyclePort`):**

1. Führen Sie `DEACTIVATE` mit dem Grund `SECURITY_HOLD` aus. Ist die Identität beurlaubt, wechseln Sie den Grund mit
   `CHANGE_REASON`.
2. Das Deaktivieren im Ziel läuft im Hintergrund. Verfolgen Sie die
   [Provisionierungsaufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Erfolg:** Zustand `DISABLED`; Audit `LIFECYCLE_CHANGE`; die Aufträge sind `VERIFIED`. Die Principals der Identität
können ab sofort weder lesen noch ändern.

> **Dienstidentitäten, für die die Person verantwortlich ist, wirken weiter,** mit ihren Principals, Zuweisungen und
> Konten. Kennt die Person ihre Zugangsdaten, behandeln Sie sie als Teil des Vorfalls:
> [Verantwortete Dienstidentitäten absichern](#verantwortete-dienstidentitäten-nach-sperre-oder-austritt-absichern).

**Folgen:** Zuweisungen bleiben im System erhalten, das Konto ist deaktiviert und wird nicht gelöscht. Offene Anfragen
zur Identität bleiben. Ihre Zustimmungen an offenen Anfragen entfallen, ebenso ihre offenen Anforderungen der
Principal-Zuordnung. **Jede Vertretung, die diese Person festgelegt hat, endet**, die eigene wie die als Vorgesetzte
festgelegte, und lebt nicht wieder auf. Das gilt allein für die Sperre der Identität der Person selbst; sperren Sie nur
eine von ihr verantwortete Dienstidentität, bleiben Vertretungen und darin gegebene Zustimmungen bestehen. Offene
Änderungen, die sie vorgelegt hat (Rolle, Zugriffsangebot, Ziel, Quellenkonfiguration), werden währenddessen nicht
freigegeben (`ACCESS_DENIED`); ablehnen und zurückziehen geht.

**Wenn es scheitert:** `LIFECYCLE_TRANSITION_INVALID` (aus `LEFT` führt der Weg nur über `REACTIVATE`),
`LIFECYCLE_REASON_INVALID`, `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`.

**Grenzen:** Ein Zielsystem ohne Deaktivieren erhält statt dessen den Entzug aller Zuordnungen. Nach einem Restore ist
eine im Verlustfenster gesetzte Sperre [erneut zu setzen](betrieb-restore.md#nach-der-wiederherstellung-nacharbeiten).
Bei Keycloak wirkt die Sperre nicht auf Konten in der
[geschützten Gruppe](betrieb-rechte-im-ziel.md#keycloak-verwalterkonten-schützen) und solange der
[Selbsttest](betrieb-rechte-im-ziel.md#keycloak-keycloak) scheitert; sperren Sie dann mit den Mitteln von Keycloak. Ein
Austritt entzieht einem geschützten Konto allein die Rollen, nicht die Gruppen.

## Verantwortete Dienstidentitäten nach Sperre oder Austritt absichern

**Anlass:** Eine Person ist gesperrt oder ausgetreten und verantwortete Dienstidentitäten.

**Voraussetzungen:** `identity.responsibility.read`, `identity.lifecycle.deactivate`, zum Benennen
`identity.responsible.assign`.

**Schritte:**

1. Lesen Sie, welche Dienstidentitäten betroffen sind: `IdentityPort.serviceIdentities` nennt je Dienstidentität die
   Verantwortliche und `effective`; `responsibilityLosses` und das Ereignis `ServiceIdentityResponsibilityLost.v1`
   nennen die Wegfälle.
2. Wechseln Sie in Ihrem Betrieb die Zugangsdaten jeder betroffenen Dienstidentität; sie sind nicht Gegenstand des
   Frameworks.
3. Soll eine nicht weiterlaufen, sperren Sie sie wie eine Person (`DEACTIVATE` mit `SECURITY_HOLD`) oder lassen Sie sie
   austreten (`DEACTIVATE` mit `LEFT`).
4. Soll sie weiterlaufen, [benennen Sie eine neue Verantwortliche](#eine-dienstidentität-führen).

**Erfolg:** Jede betroffene Dienstidentität ist entweder `DISABLED` mit erfolgreichen Aufträgen oder hat eine wirksame
Verantwortliche und neue Zugangsdaten.

**Wenn es scheitert:** wie beim [Sperren](#eine-identität-sofort-sperren) bzw.
[Führen einer Dienstidentität](#eine-dienstidentität-führen). Aufheben kann eine Sperre allein der Security Officer.

**Grenzen:** Zugangsdaten der Dienstidentitäten wechselt das Framework nicht. Die Sperre einer Dienstidentität beendet
keine Vertretung ihrer Verantwortlichen. Ist auch deren Zugang betroffen,
[sperren Sie die Person selbst](#eine-identität-sofort-sperren).

## Eine Sicherheitssperre aufheben

**Anlass:** Der Vorfall ist geklärt.

**Voraussetzungen:** `identity.lifecycle.release-hold`, die die Policy allein dem Security Officer und seiner
benannten Vertretung zuteilt. Wer die Sperre ausgelöst hat, auch über einen zweiten Principal, und die gesperrte
Person selbst heben sie nicht auf. Der Aufhebende hat eine zugeordnete, aktive Identität der Art `PERSON`. Das gilt
für Identitäten und Principals, die Sie
[derselben Identität zugeordnet](autorisierung-einrichten.md#principals-identitäten-zuordnen) haben; zwei
Identitäten oder nicht zugeordnete Principals eines Menschen unterscheidet das Framework nicht.

**Schritte:**

1. `REACTIVATE` bzw., wenn die Person gehen soll, `CHANGE_REASON` nach `LEFT`.
2. Prüfen Sie offene Änderungen, die die Person vorgelegt hat, bevor jemand sie freigibt: Eine während einer
   Kompromittierung vorgelegte Änderung ist nach dem Aufheben wieder freigebbar.

**Erfolg:** Zustand `ACTIVE` (bei künftigem Eintrittsdatum `PLANNED`); war inzwischen der Austritt fällig, ist das
Ergebnis `DISABLED` mit `LEFT`. Audit `LIFECYCLE_CHANGE`.

**Wenn es scheitert:** `LIFECYCLE_HOLD_RELEASE_REJECTED`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`.

## Eine Beurlaubung eintragen oder beenden

**Anlass:** längere Abwesenheit einer Person. Für Dienstidentitäten gibt es keine Beurlaubung.

**Voraussetzungen:** `identity.lifecycle.deactivate`; mit Rückkehrdatum und zum Beenden `identity.lifecycle.reactivate`.

**Schritte:**

1. `DEACTIVATE` mit dem Grund `TEMPORARY_ABSENCE`, wahlweise mit `returnDate` (später als der heutige Tag).
2. Zum Ändern oder Entfernen des Datums: `SET_RETURN_DATE`. Ohne Datum kehrt niemand selbsttätig zurück.
3. Zum vorzeitigen Beenden: `REACTIVATE`.

**Erfolg:** `DISABLED`; zum Datum bzw. mit `REACTIVATE` wieder `ACTIVE` mit denselben Konten.

**Folgen:** Zuweisungen und offene Anfragen bleiben; die Konten sind deaktiviert. Eine Vertretung der beurlaubten
Person wirkt weiter.

**Wenn es scheitert:** `LIFECYCLE_RETURN_DATE_INVALID`, `LIFECYCLE_TRANSITION_INVALID`, `ACCESS_DENIED`.

## Eine Person sofort austreten lassen

**Anlass:** Das Arbeitsverhältnis endet jetzt. Für ein künftiges Ende
[datieren Sie](#eintritt-austritt-und-wiedereintritt-datieren).

**Voraussetzungen:** `identity.lifecycle.deactivate`.

**Schritte:**

1. `DEACTIVATE` mit dem Grund `LEFT`; aus einer Beurlaubung `CHANGE_REASON` nach `LEFT`.
2. Verfolgen Sie die [Aufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

**Erfolg:** `DISABLED` mit `LEFT`; Zuweisungen sind beendet, Aufträge `VERIFIED`.

> **Dienstidentitäten, für die die Person verantwortlich war, wirken weiter,** mit ihren Principals, Zuweisungen und
> Konten. Der Austritt deaktiviert sie nicht:
> [Verantwortete Dienstidentitäten absichern](#verantwortete-dienstidentitäten-nach-sperre-oder-austritt-absichern).

**Folgen:** Alle Zuweisungen enden, auch noch nicht begonnene; offene Zugriffsanfragen zur Person scheitern; ihre
Ausnahmen der Funktionstrennung und Vertretungen enden; Beziehungen und Stellungen
[ruhen](#ruhende-beziehungen-nach-einem-austritt-bestätigen). Die Konten werden deaktiviert und nach der Löschfrist
`LIFECYCLE_DELETION_PERIOD` (Voreinstellung **90 Tage**) **gelöscht**, wo das Ziel das Löschen kennt und die Abbildung
es zulässt; sonst bleiben sie deaktiviert.

**Wenn es scheitert:** `LIFECYCLE_TRANSITION_INVALID`, `OWN_ADVANTAGE_REJECTED` (der Entzug beendete ein Verbot gegen
Sie), `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`.

**Grenzen:** Während einer Sperre des Mandanten bleiben die Konten in den Zielen aktiv.

**Betreiberpflicht:** Wer `identity.lifecycle.deactivate` für eine Identität hat, löst mit `LEFT` allein die Löschung
ihrer Konten aus; das Framework verlangt dafür keine zweite Person. Teilen Sie die Berechtigung nur der
Personalverwaltung zu. Lesen Sie im Audit die Ereignisse `LIFECYCLE_CHANGE` mit dem Grund `LEFT` (`toReason`) und dem
Auslöser (`actor`) auf Austritte, die niemand erwartet; `IdentityLifecycleChanged.v1`
([Ereignisse](betrieb-messaging.md)) trägt weder Grund noch Principal. Wählen Sie `LIFECYCLE_DELETION_PERIOD` so, dass
Sie einen solchen Austritt vor Fristablauf bemerken. `REACTIVATE` bis dahin stellt dieselben Konten wieder her
([reaktivieren](#eine-ausgetretene-identität-reaktivieren)), danach entstehen neue.

## Eine ausgetretene Identität reaktivieren

**Anlass:** Wiedereintritt jetzt. Für später setzen Sie ein Wiedereintrittsdatum.

**Voraussetzungen:** `identity.lifecycle.reactivate`; unter Sicherheitssperre gilt
[Aufheben](#eine-sicherheitssperre-aufheben).

**Schritte:** `REACTIVATE`.

**Erfolg:** `ACTIVE`. Vor der Löschfrist aktiviert der Connector dasselbe Konto; nach dem Löschen entsteht ein neues,
sobald der Sollzustand eines verlangt.

**Folgen:** Entzogene Zuweisungen kehren nicht zurück; weisen Sie neu zu oder beantragen Sie neu.

**Wenn es scheitert:** `LIFECYCLE_TRANSITION_INVALID` (etwa solange ein Austritt fällig ist), `ACCESS_DENIED`.

## Eine Identität löschen

**Anlass:** Die Daten der Identität sollen entfernt werden. Das ist etwas anderes als der Zustand `DELETED`: Er ist ein
Zustand des Lebenszyklus nach Austritt und Löschfrist, die Identität bleibt.

**Voraussetzungen:** `object.delete`. Keine Zuweisung ist wirksam, und kein anderes Objekt verweist mehr auf die
Identität (ausgenommen die Verweise als Vorgesetzte und Verantwortliche und ihre Zugriffe aus Anfragen).

**Hat die Identität verwaltete Konten in Zielen**, gilt außerdem: Ihr Lebenszyklus ist `DELETED`, und **je Ziel** ist
der jüngste Auftrag, soweit es einen gibt, `VERIFIED` und das Konto deaktiviert (in einem Ziel ohne Deaktivieren sind
seine Zuordnungen entzogen) oder gelöscht. Ein offener, in Quarantäne stehender oder verworfener Auftrag hindert, auch
wenn noch kein Konto erfasst ist. Ein
[im Ziel gelöschtes Konto](ziele-und-quellen.md#ein-im-ziel-gelöschtes-konto-ersetzen) gilt mit dem erfolgreichen
Auftrag, der es deaktivieren, entziehen oder löschen sollte, als erledigt. Ohne diesen Nachweis genügt in zwei Fällen
eine
[Freigabe](#das-löschen-ohne-bestätigtes-konto-freigeben): an einem entfernten Ziel und an einem Ziel, in dem belegt
nie ein verwaltetes Konto der Identität bestand, etwa weil das Abgleichsmerkmal ein fremdes Konto trifft.

**Schritte:**

1. Lassen Sie die Person austreten.
2. Mit verwalteten Konten: Warten Sie die Löschfrist ab, bis die Identität `DELETED` ist, und prüfen Sie die
   [Aufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden) zu ihr (Filter `subjectId`).
   Entscheiden Sie die offenen, und
   [stellen Sie verworfene neu](ziele-und-quellen.md#einen-verworfenen-auftrag-neu-stellen).
3. Löschen Sie das Objekt (`ObjectCommandPort`, `typeId` `identity`, erwartete Version, `commandId`).

**Erfolg:** Die Identität ist nicht mehr lesbar. Entfernt sind das Objekt mit Versionshistorie, Werte in wartenden
Aufträgen, Tresoreinträge, Begründungen ihrer Anfragen und Ausnahmen, Vertretungen und Organisationsdaten. Eine
Verknüpfung mit einer führenden Quelle wird zum Sperrvermerk. Die Aufzeichnungen ihrer Konten entfallen mit ihr,
auditiert, offene Aufträge zu freigegebenen Zielen werden verworfen. Audit-Ereignisse bleiben und tragen nur Kennungen.

**Wenn es scheitert:** `OBJECT_REFERENCED` (auch wenn nur ein Ziel die Bedingung nicht erfüllt; dann bleiben alle
Konten), `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`.

**Grenzen:**

- Das Löschen ändert in den Zielen nichts und erzeugt keinen Auftrag. Die Konten dort sind nicht mehr verwaltet und
  erscheinen in der [Bestandsaufnahme](ziele-und-quellen.md#vorhandene-konten-übernehmen).
- **Das Löschen stellt nicht sicher, dass kein Konto der Person mehr aktiv ist.** In einem freigegebenen Ziel kann eines
  aktiv bleiben: an einem entfernten Ziel ein verwaltetes, in einem Ziel ohne je verwaltetes Konto ein nicht
  verwaltetes, auch eines, dessen Zuordnung bestätigt, aber vor dem Austritt nicht ausgeführt wurde. Nach einem Restore
  kann zudem ein vom System im Verlustfenster angelegtes Konto als nie verwaltet freigegeben werden und beim Löschen
  aktiv bleiben. Ein deaktiviertes Konto, das jemand im Ziel wieder aktiviert, erkennt das Löschen nicht, solange keine
  [Drift-Prüfung](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln) einen Auftrag erzeugt hat (mit
  `REPORT_ONLY` nie). Ebenso kann ein Konto aktiv sein, das anstelle eines im Ziel gelöschten neu entstanden ist oder
  das das Framework dort nicht mehr findet. Prüfen Sie die Meldungen vor dem Löschen.
- Sicherungen und bereits zugestellte Ereignisse ändert das Löschen nicht. Die
  [Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) wendet die Löschung nach einem Restore
  erneut an, und dabei [gewinnt die Löschung](betrieb-restore.md#datenhaltung-wiederherstellen): Die Aufzeichnungen
  der Konten entfallen ohne die genannten Bedingungen, die Konten in den Zielen bleiben unverändert.

## Das Löschen ohne bestätigtes Konto freigeben

**Anlass:** Eine Identität soll gelöscht werden, aber für ein Ziel ist nicht bestätigt, dass ihr Konto deaktiviert ist,
und das lässt sich nicht nachholen: Das Ziel ist [entfernt](ziele-und-quellen.md#ein-ziel-entfernen), oder dort
bestand belegt nie ein verwaltetes Konto der Identität, etwa weil jeder Auftrag ein fremdes Konto mit dem
Abgleichsmerkmal traf.

> **Sie übernehmen die Verantwortung für das Konto im Ziel.** Es kann dort aktiv sein, und nach dem Löschen kennt das
> Framework es nicht mehr. Prüfen, deaktivieren oder löschen Sie es vorher mit den Mitteln des Ziels.

**Voraussetzungen:** `provisioning.account.release` an der Identität; eine zugeordnete, aktive Identität der Art
`PERSON`; die Identität ist `DELETED`. Sie gehört nicht zu Ihrer eigenen Person, und Sie waren auch beim Entstehen der
Aufträge zu den genannten Zielen nicht ihre Verantwortliche oder aus anderem Grund dieselbe Person.

**Schritte (`ProvisioningOrderPort`):**

1. Fragen Sie mit `releasableTargets` und der Identität, welche Ziele zu bestätigen sind. Je Ziel nennt die Antwort den
   Grund: `REMOVED` (entfernt) oder `NEVER_MANAGED` (belegt nie verwaltet). Für eine Identität, die nicht `DELETED`
   ist, ist die Liste leer. Die Abfrage ändert nichts und ist nicht auditiert.
2. Prüfen Sie in jedem genannten Ziel, welche Konten der Person dort bestehen.
3. Rufen Sie `confirmAccountRelease` mit der Identität, **genau diesen** Zielen und einer `commandId` auf.
4. [Löschen Sie die Identität](#eine-identität-löschen).

**Erfolg:** Audit `ACCOUNT_RELEASE` mit den Zielen; das Löschen gelingt, ohne die Ziele aufzurufen.

**Wenn es scheitert:** `ACCOUNT_RELEASE_INVALID` (Identität nicht `DELETED`, die Ziele sind nicht genau die genannten,
oder es gibt keines), `FOUR_EYES_VIOLATION` (eigene Person, auch frühere Verantwortliche: eine andere Person gibt
frei), `IDENTITY_CONTEXT_MISSING`, `OBJECT_NOT_FOUND`, `ACCESS_DENIED`. Jede Abweisung der Freigabe ist auditiert.

**Nennt die Abfrage ein Ziel nicht, obwohl es hindert,** ist dort nicht belegt, dass nie ein verwaltetes Konto bestand:
Es besteht oder bestand eines, die Anlage ist nachgewiesen, oder ein anlegender Auftrag ist offen oder sein Ausgang
ungeklärt. Entscheiden bzw. [stellen Sie dessen Auftrag neu](ziele-und-quellen.md#einen-verworfenen-auftrag-neu-stellen)
und warten Sie, bis er `VERIFIED` ist.

**Grenzen:** Die Freigabe ändert nichts in den Zielen. Sie gilt für ein entferntes Ziel nur, solange es ununterbrochen
entfernt ist, für ein Ziel ohne je verwaltetes Konto nur, solange das belegt ist, und entfällt, sobald die Identität
den Zustand `DELETED` verlässt. Nach einem Restore zählt der Stand der Sicherung: Ein vom System im Verlustfenster
angelegtes Konto gilt als fremd, kann als nie verwaltet freigegeben werden und beim Löschen aktiv bleiben. Prüfen Sie
nach einem Restore deshalb vor jeder Freigabe im Ziel, welche Konten der Person dort bestehen.

## Eintritt, Austritt und Wiedereintritt datieren

**Anlass:** Ein Ein- oder Austritt steht für einen künftigen Tag fest.

**Voraussetzungen:** je Datum die [Berechtigung](#nachschlagen-berechtigungen-und-ports). Niemand setzt, ändert oder
entfernt Daten der eigenen Person. Alle Daten sind Kalendertage in der Zeitzone der Installation
(`LIFECYCLE_TIME_ZONE`, Voreinstellung UTC).

**Schritte (`IdentityLifecyclePort`):**

1. **Eintritt** (`SET_ENTRY_DATE`): Eine Identität mit künftigem Eintrittsdatum wartet (`PLANNED`), ohne Konten;
   Zuweisungen und Anfragen sind möglich und wirken ab dem Eintritt.
2. **Austritt** (`SET_EXIT_DATE`): das Datum ist der letzte Tag.
3. **Wiedereintritt** (`SET_REJOIN_DATE`): nur nach einem Austritt; entzogene Zuweisungen kehren nicht zurück.

**Erfolg:** Die Identität trägt das Datum; Audit `LIFECYCLE_CHANGE`. Der Übergang geschieht ab Tagesbeginn mit dem
nächsten Lauf der Zeitsteuerung (`LIFECYCLE_DUE_CHECK_INTERVAL`, Voreinstellung 1 h). Grund und Daten sind geschützt:
Wer sie lesen soll, braucht dafür eine ausdrückliche Festlegung der Policy.

**Ein sofort fälliges Datum wirkt sofort,** im selben Aufruf: ein vergangenes Eintritts- oder Austrittsdatum, und
**das Entfernen des Eintrittsdatums einer `PLANNED`-Identität macht sie sofort `ACTIVE`** (außer ein Austritt ist
fällig). Dabei beginnen die vorgemerkten Zuweisungen und Zugriffe, und in den Zielen entstehen Konten; eine Erlaubnis
wird dafür nicht mehr geprüft.

**Wenn es scheitert:** `LIFECYCLE_DATE_INVALID` (falscher Zustand, Austritt vor Eintritt, künftiger Eintritt an einer
Identität, die schon aktiv war, nicht künftiger Wiedereintritt), `FOUR_EYES_VIOLATION` (eigene Person),
`ACCESS_DENIED`, `OBJECT_VERSION_CONFLICT`, bei einem fälligen Austritt `IDENTITY_CONTEXT_MISSING`.

**Grenzen:** Unter Sicherheitssperre wird ein fälliger Austritt nur ausgewiesen. Ein fälliges Austrittsdatum ändert
oder entfernt allein der Security Officer. Listen der fälligen, nicht vollzogenen Austritte liefert
`IdentityPort.exitDue`.

## Einen datierten Übergang absagen oder verschieben

**Anlass:** Eine Einstellung wird abgesagt, ein Austritt zurückgenommen, eine Rückkehr offen gelassen.

| Sie wollen | Schritt | Nicht |
|---|---|---|
| einen Eintritt **absagen** | `DEACTIVATE` mit `LEFT` auf der `PLANNED`-Identität | das Eintrittsdatum entfernen: Das aktiviert sie sofort |
| einen Eintritt **verschieben** | `SET_ENTRY_DATE` mit einem späteren Datum | das Datum entfernen |
| einen Austritt absagen | `SET_EXIT_DATE` ohne Datum, bevor er fällig ist | |
| eine Rückkehr oder einen Wiedereintritt offen lassen | `SET_RETURN_DATE` bzw. `SET_REJOIN_DATE` ohne Datum | |

**Voraussetzungen:** wie beim Datieren; zum Absagen eines Eintritts `identity.lifecycle.deactivate`.

**Erfolg:** Beim abgesagten Eintritt ist die Identität `DISABLED` mit `LEFT`; es entsteht kein Konto, ihre Zuweisungen
sind beendet, offene Anfragen gescheitert. Sonst bleibt der Zustand, und das Datum ist geändert bzw. entfernt.

**Wenn es scheitert:** wie beim Datieren; `LIFECYCLE_TRANSITION_INVALID`.

**Grenzen:** Eine spätere Entscheidung der Policy hält einen schon datierten Übergang nicht auf; ändern Sie Datum oder
Zustand.

## Organisation und Vorgesetzte pflegen

**Anlass:** Aufbau der Einheiten; Stufen der Genehmigung durch Vorgesetzte.

**Voraussetzungen:** `organisation.manage` (Lesen: `organisation.read`), je Beziehung `relation.create` bzw.
`relation.delete`.

**Schritte (`OrganisationPort`):**

1. Pflegen Sie Einheiten als Bäume (`createUnit`, `renameUnit`, `moveUnit`, `deleteUnit`).
2. Setzen Sie je Identität die Einheit (`setUnit`) und die Vorgesetzte (`setManager`).
3. Führt eine Rolle oder ein Angebot eine Stufe der Vorgesetzten, prüfen Sie vorab, wer keine wirksame hat
   (`identitiesWithoutManager`).

**Erfolg:** `get` nennt je Identität Einheit, Vorgesetzte und `managerEffective`.

**Folgen:** Ein Setzen, Ändern oder Entfernen der Vorgesetzten beendet die Vertretungen, die die bisherige festgelegt
hat. Wer die Vorgesetzte zuletzt gesetzt hat, entscheidet über keine Anfrage zu dieser Identität, und seine schon
gegebenen Zustimmungen an offenen Anfragen entfallen.

**Wenn es scheitert:** `ORGANISATION_CYCLE`, `MANAGER_INVALID`, `RELATION_INVALID` (Ziel nicht vorhanden),
`OBJECT_REFERENCED` (Einheit mit Identitäten oder Untereinheiten), `FOUR_EYES_VIOLATION` (Vorgesetzte der eigenen
Person), `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`.

**Grenzen:** Fällt die Vorgesetzte bei offener Anfrage weg, bleibt diese offen und kann verfallen.

## Eine Dienstidentität führen

**Anlass:** ein technisches Konto, für das eine Person einsteht.

**Voraussetzungen:** wie beim Anlegen; zum Benennen `identity.responsible.assign`.

**Schritte:**

1. [Legen Sie die Dienstidentität an](#eine-identität-anlegen) mit einer aktiven verantwortlichen Person.
2. Weisen Sie nur Rollen zu, die `SERVICE` zulassen. Soll das Programm Rechte in Keycloak erhalten, folgen Sie
   [Einem Programm Rechte in Keycloak geben](ziele-und-quellen.md#einem-programm-rechte-in-keycloak-geben): Dort
   weisen Sie nicht direkt zu, sondern beantragen.
3. Beobachten Sie Wegfälle der Verantwortlichen (`IdentityPort.serviceIdentities`, `responsibilityLosses`, Ereignis
   `ServiceIdentityResponsibilityLost.v1`) und benennen Sie neu (`IdentityPort.assignResponsible`).
4. **Wechseln Sie beim Wechsel der Verantwortlichen in Ihrem Betrieb die Zugangsdaten** der Dienstidentität: Wer die
   Verantwortung abgibt, kann sonst die Zugangsdaten behalten und mit der Dienstidentität handeln; das Framework
   wechselt Zugangsdaten nicht.

**Erfolg:** Die Dienstidentität hat eine wirksame Verantwortliche. Ohne sie erhält sie keine neuen Zuweisungen
(`IDENTITY_NOT_ASSIGNABLE`), wird aber nicht selbsttätig deaktiviert.

**Wenn das Benennen scheitert:** `RESPONSIBLE_INVALID`, `SELF_APPOINTMENT_REJECTED`, `SOD_CONFLICT` (die Rollen der
Dienstidentität sind mit denen der benannten Person unverträglich; eine bestehende
[Ausnahme](zugriffe-verwalten.md#eine-ausnahme-von-der-funktionstrennung-genehmigen) deckt eine neu hinzukommende
Dienstidentität nicht), `FOUR_EYES_VIOLATION` (Sie haben die dafür nötige
Ausnahme genehmigt), `OBJECT_VERSION_CONFLICT`, `ACCESS_DENIED`.

**Grenzen:** Eine Dienstidentität trifft keine entscheidende Handlung und gilt als dieselbe Person wie ihre
Verantwortliche.

## Ruhende Beziehungen nach einem Austritt bestätigen

**Anlass:** Mit dem Austritt **ruhen** Beziehungen wie Vorgesetztenverhältnis, Einheit oder Verantwortung für eine
Rolle, ebenso die Benennung als Genehmigende einer Rolle oder eines Zugriffsangebots: Aus ihnen folgt nichts
Gewährendes, Verbote wirken weiter, auch nach Rückkehr und erneutem Anlegen.

**Voraussetzungen:** `identity.dormancy.confirm` (Lesen: `identity.dormancy.read`); eine zugeordnete, aktive Identität.
Sie gehören weder zur Person der zurückgekehrten Identität noch zu der der anderen beteiligten.

**Schritte:**

1. Lesen Sie die Ruheeinträge der Identität.
2. Bestätigen Sie sie (`DormancyPort.confirm`). Eine Verantwortung für eine Dienstidentität bestätigen Sie durch
   erneutes Benennen.

**Erfolg:** Der Eintrag ist entfernt; Audit `DORMANT_LINK_CHANGE`; betroffene Werte und Aufträge werden neu bestimmt.
Wer ein Vorgesetztenverhältnis bestätigt, gilt als jemand, der die Vorgesetzte gesetzt hat.

**Wenn es scheitert:** `DORMANCY_STATE_INVALID`, `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`.

## Nachschlagen: Wirkung je Zustand

| Zustand und Grund | Zuweisungen im System | Konto im Ziel | Ziel ohne Deaktivieren |
|---|---|---|---|
| `PLANNED` | vorgemerkt | keines | keine Zuordnung |
| `ACTIVE` | wirksam | aktiv | Zuordnungen gesetzt |
| `DISABLED` mit `TEMPORARY_ABSENCE` oder `SECURITY_HOLD` | erhalten | deaktiviert | keine Zuordnung, solange deaktiviert |
| `DISABLED` mit `LEFT` | beendet | deaktiviert, nach der Löschfrist `DELETED` | keine Zuordnung |
| `DELETED` | keine | gelöscht, wo Ziel und Abbildung es zulassen, sonst deaktiviert | keine Zuordnung |

Ziele ohne Deaktivieren sind LDAP ohne Deaktivierungskonvention, JDBC `APPLICATION_TABLES` ohne Statusspalte und die
Cloud- und Infrastruktur-Ziele.

## Nachschlagen: Berechtigungen und Ports

| Berechtigung | Wofür | Port |
|---|---|---|
| `object.create`, `object.delete` | Identität anlegen bzw. löschen | `IdentityPort`, `ObjectCommandPort` |
| `identity.lifecycle.activate` | Eintrittsdatum | `IdentityLifecyclePort` |
| `identity.lifecycle.deactivate` | sperren, beurlauben, austreten, Austrittsdatum | `IdentityLifecyclePort` |
| `identity.lifecycle.reactivate` | reaktivieren, Rückkehr- und Wiedereintrittsdatum | `IdentityLifecyclePort` |
| `identity.lifecycle.release-hold` | Sicherheitssperre beenden (nur Security Officer) | `IdentityLifecyclePort` |
| `identity.lifecycle.amend-due-exit` | fälliges Austrittsdatum (nur Security Officer) | `IdentityLifecyclePort` |
| `identity.exit-due.read` | fällige, nicht vollzogene Austritte | `IdentityPort` |
| `identity.responsible.assign`, `identity.responsibility.read` | Verantwortliche benennen bzw. Wegfälle lesen | `IdentityPort` |
| `organisation.read`, `organisation.manage` | Einheiten, Zugehörigkeit, Vorgesetzte | `OrganisationPort` |
| `identity.dormancy.read`, `identity.dormancy.confirm` | ruhende Beziehungen | `DormancyPort` |
| `provisioning.account.release` | zu bestätigende Ziele abfragen und das Löschen freigeben | `ProvisioningOrderPort` |

Weiterlesen: [Zugriffe verwalten](zugriffe-verwalten.md), [Ziele und Quellen](ziele-und-quellen.md),
[Autorisierung einrichten](autorisierung-einrichten.md).

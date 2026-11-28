# Zielsysteme und führende Quellen einrichten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Zielsysteme und Quellen pflegt, und für den Betreiber, der
Adressen und Zugangsdaten festlegt. Siehe [Wer was festlegt](#nachschlagen-wer-was-festlegt).

## Betreiberbindungen übergeben

**Wann:** nach jeder Initialisierung, bei jeder Änderung und nach einem Restore. **Wer:** der Betreiber.

Eine Bindung legt für ein Ziel fest, wohin und womit ein Connector arbeitet, für eine Quelle, welche Datei gelesen wird.
Die Konfiguration eines Mandanten nennt nur ihre Kennung, nie ein Secret.

**Voraussetzungen:** Der [Auslöser ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern).

1. Stellen Sie je Mandant die vollständige Liste zusammen. Binden Sie jeden Verweis auf ein Secret, jede
   Workload-Identität und jeden Dateipfad in höchstens einem Mandanten.
2. Übergeben Sie sie mit `OperatorBindingPort.apply`.
3. Zum **Entfernen eines Ziels** nennen Sie die Bindung ausdrücklich als entfernt; nur weglassen macht die Übergabe
   ungültig.

**Erfolg:** Die Übergabe wird angenommen; geänderte Stände erfasst das Audit (`OPERATOR_BINDING_CHANGE`). Entfernen
eines Ziels schaltet die automatische Erstübernahme aus, verwirft offene Zuordnungen und den Bericht der
Bestandsaufnahme und lässt eine offene Zieländerung verfallen.

**Wenn es scheitert:** `OPERATOR_BINDING_INVALID` (nichts wird übernommen). Ohne übernommene Bindung scheitern
Quellenläufe (`SOURCE_UNAVAILABLE`), und Aufträge warten. Eine Verbindung zu einer Adresse außerhalb der Bindung wird
nicht aufgebaut (`BINDING_VIOLATION`).

**Restrisiko:** Wer eine Bindung oder die übrige Connector-Konfiguration festlegt, kann **allein** ändern, wo und womit
ein Auftrag wirkt, etwa die Adressen eines Ziels oder einen Kubernetes-Connector von Namespace-Bindungen auf
clusterweit stellen. Keine zweite Person prüft das. Regeln Sie diese Änderungen in Ihrem Betrieb und
[begrenzen Sie die Rechte im Ziel](betrieb-rechte-im-ziel.md) (Pflicht).

## Ein Ziel einrichten und ändern

**Wann:** vor dem ersten Auftrag und bei jeder Änderung. Ohne freigegebene Abbildung entstehen keine Aufträge und keine
Drift-Prüfung, und eine Bestandsaufnahme wird abgewiesen. **Mit der Freigabe entstehen sofort Aufträge:** Alles, was
sie brauchen, steht deshalb vorher.

1. Entwerfen Sie die vollständige Abbildung mit Geltungsbereich, Positivliste und
   [Eigentumsnachweis](#den-eigentumsnachweis-wählen), noch ohne sie vorzulegen.
2. Binden Sie den Connector ein, stellen Sie die Zugangsdaten über den `SecretProvider` bereit und lassen Sie den
   Betreiber die [Betreiberbindung übergeben](#betreiberbindungen-übergeben).
3. Klären Sie die [Transportabsicherung](betrieb-transportabsicherung.md), auch eine nötige Abweichung.
4. Der Betreiber [begrenzt die Rechte im Ziel](betrieb-rechte-im-ziel.md) passend zur entworfenen Positivliste.
5. Eine Person legt die Abbildung vor (`proposeMapping`, `provisioning.mapping.change`).
6. Eine andere Person prüft den Inhalt und gibt genau ihn frei (`approve`, `provisioning.mapping.approve`) oder lehnt
   ab (`reject`). Der Vorlegende kann zurückziehen (`withdraw`).

**Erfolg:** Die Änderung ist `APPLIED`, der Stand wirksam.
**Wirkung:** Der Sollzustand aller betroffenen Identitäten folgt dem neuen Stand: Es entstehen Aufträge, die Konten
anlegen, ändern, Zuordnungen setzen oder entziehen. Bereits vorhandene Aufträge behalten ihre Abbildung.

**Wenn es scheitert:** `CONNECTOR_CONFIGURATION_INVALID` (etwa fehlender Eigentumsnachweis). Je Ziel ist höchstens eine
Änderung offen.

**Restrisiko:** Rechte, die ein Zielsystem selbst aus dorthin geschriebenen Attributen ableitet, erkennt das Framework
nicht. Prüfen Sie vor der Freigabe, welche Attribute die Abbildung schreibt. Prüfen Sie auch,
[was das Ziel beim Ersetzen mit nicht gesendeten Feldern tut](#nachschlagen-nicht-gesendete-felder-beim-entzug).

**Hinweis:** Vorlegende und freigebende Person werden nicht auf eigene Vorteile geprüft; sie stehen gemeinsam dafür ein.
Ohne Identitätsverwaltung vergleicht das Framework nur Principals: Eine Person mit zwei Principals ändert dann allein.

## Die Neuableitung nach einer Freigabe verfolgen

**Wann:** nach jeder Freigabe; sie läuft im Hintergrund.

1. Lesen Sie den Stand mit `readDerivation`:
   - **abgeschlossen:** alle Betroffenen verarbeitet,
   - **unvollständig:** für einzelne sind die Versuche erschöpft (`TARGET_DERIVATION_FAILED`),
   - **abgelöst:** durch eine spätere Freigabe, das Entfernen des Ziels oder das Ausschalten.
2. Bei „unvollständig“ beheben Sie die Ursache und rufen `resumeDerivation` (Freigabeberechtigung).

## Eine Gruppe, Rolle oder Policy aus dem Ziel entfernen

> **Achtung: Eine Gruppe, Rolle oder Policy aus der Positivliste zu streichen entzieht nichts.** Die Zuordnungen im
> Ziel bleiben; das Framework verwaltet sie dann nicht, meldet sie nur als Abweichung und entzieht sie nicht. Ebenso
> bleibt unberührt, was nach einer Änderung außerhalb des Geltungsbereichs liegt.

**Entziehen Sie in zwei Schritten:**

1. Geben Sie eine Änderung frei, die das Entitlement nicht mehr auf die Gruppe, Rolle oder Policy abbildet und **diese
   in der Positivliste belässt**.
2. Warten Sie, bis die Neuableitung abgeschlossen und die Aufträge erfolgreich sind.
3. Geben Sie erst dann eine zweite Änderung frei, die sie aus der Positivliste nimmt. Entziehen Sie der technischen
   Identität die Rechte daran erst danach.

**Wenn sie schon gestrichen ist:** Prüfen Sie die gemeldeten Abweichungen und entfernen Sie die Zuordnungen mit den
Mitteln des Ziels.

## Die automatische Erstübernahme ein- oder ausschalten

**Wann:** nur wenn das Abgleichsmerkmal ein Konto sicher einer Identität zuweist (Voreinstellung aus). Eingeschaltet
werden Konten mit passendem Abgleichsmerkmal übernommen.

1. **Einschalten:** vorlegen (`proposeAutomaticAdoption`, `provisioning.adoption.configure`), eine andere Person gibt
   frei (`provisioning.adoption.approve`).
2. **Ausschalten:** `disableAutomaticAdoption` mit `provisioning.adoption.configure`; eine Person genügt ohne Freigabe,
   und es wirkt sofort.

## Den Eigentumsnachweis wählen

**Wann:** beim Einrichten der Abbildung. Verwaltet ist ein Objekt im Ziel nur, wenn der Connector es nachweislich
angelegt hat oder wenn es übernommen wurde; gleiches Abgleichsmerkmal oder gleiche Attribute sind **kein** Nachweis.

1. Richten Sie je Objektart das Mittel Ihres Ziels ein ([Eigentumsnachweis je
   Ziel](#nachschlagen-eigentumsnachweis-je-ziel)).
2. Benennen Sie das Kennzeichen als `ownershipMarker` in der Abbildung.

**Folge:** Eine Abbildung ohne vorgeschriebenen Nachweis wird abgewiesen (`CONNECTOR_CONFIGURATION_INVALID`). Wo nach
verlorener Antwort kein Nachweis möglich ist, gilt das Objekt als nicht verwaltet; der Connector legt kein zweites an,
und Sie ordnen es über die Bestandsaufnahme zu.

## Vorhandene Konten übernehmen

**Wann:** wenn ein Auftrag ein vorhandenes, nicht verwaltetes Konto findet (ohne Übernahme schreibt er nichts und endet
mit `SCOPE_VIOLATION`). Übernommen wird nur durch die automatische Erstübernahme oder eine bestätigte Zuordnung aus der
Bestandsaufnahme (setzt die Identitätsverwaltung voraus).

**Schritte:**

1. Fordern Sie je Ziel eine Bestandsaufnahme an (`inventory.run`). Sie liest nur. Es gibt nur den jüngsten Bericht.
2. Lesen Sie den Bericht (`inventory.read`): verwaltete, technische, ausgenommene, zuordenbare, verwaiste, mehrdeutige
   Konten und solche mit nicht zuordenbarer Identität.
3. **Zuordnen:** Lassen Sie sich die Änderungen als Vorschau zeigen (`previewAssignment`) und bestätigen Sie genau diese
   (`assign`, `inventory.assign`). Hat sich der Stand geändert, braucht es eine neue Vorschau. Nichts wird selbsttätig
   zugeordnet.
4. **Ausnehmen:** `exempt` (`inventory.exempt`) mit Begründung, wahlweise befristet. Das Ende ordnet nichts zu.

**Grenzen:** Zuordnen und Ausnehmen sind entscheidende Handlungen; niemand tut das für ein Konto der eigenen Person. Der
Bericht kann Personendaten verwaister Konten enthalten; vergeben Sie `inventory.read` sparsam.

**Abgleichsmerkmale** sind geschützt: Ihr Ändern braucht eine Erlaubnis, die das Attribut ausdrücklich nennt, und
niemand ändert das der eigenen Person.

## Eine führende Quelle anbinden

**Wann:** wenn Identitäten aus einem Quellsystem kommen sollen. Ein Lauf legt an, ändert und lässt austreten;
zurückgeschrieben wird nichts. Ausgeliefert ist `open-iam-source-csv`; andere Quellen bindet ein
[eigener Adapter](eigenen-adapter-schreiben.md) an.

1. Der Betreiber [bindet die Quelle](#betreiberbindungen-übergeben) und [schützt die Datei](#quelldatei-schützen).
2. Eine Person schlägt die Konfiguration vor (`source.configure`): Spalten und Attribute, geführte Attribute,
   Korrelationsmerkmal, Verhalten beim Verschwinden (nur melden, Voreinstellung, oder Austritt), Schutzschwellen,
   wahlweise Zeitplan.
3. Eine andere Person gibt sie frei (`source.approve`). Erst dann sind Läufe und Probeläufe möglich.

**Folge:** Ein geführtes Attribut einer verknüpften Identität ändert nur der Lauf (`ATTRIBUTE_SOURCE_MANAGED`;
Ausnahme: zurückgehaltene Angaben).

## Einen Lauf der Quelle ausführen und freigeben

1. Prüfen Sie mit einem **Probelauf**; er ändert nichts.
2. Fordern Sie den Lauf an.
3. Ist er **angehalten** (`HELD`; erster Lauf, leere Quelle, Schwellen überschritten, Voreinstellung 5 % Verluste oder
   20 % Änderungen bei einer Mindestzahl von 5 über 24 Stunden; dann ist nichts angewandt), gibt innerhalb der
   Haltefrist (Voreinstellung 24 Stunden) eine Person ihn frei (`source.release`), die weder ihn noch einen seit dem
   letzten angewandten Lauf angehaltenen angefordert und die Konfiguration nicht zuletzt geändert hat. Nach der Frist
   verfällt er.

**Erfolg:** Der Lauf ist `APPLIED`. **Beobachten Sie** das Ereignis `SourceRunHeld.v1`; das Framework benachrichtigt
niemanden. Solange die Gründe bestehen, werden auch Austritte aus der Quelle nicht wirksam.

**Wenn es scheitert:** `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`, `SOURCE_LIMIT_EXCEEDED`, `SOURCE_COLUMN_MISSING`;
Freigabe eines nicht angehaltenen oder verfallenen Laufs `SOURCE_RUN_STATE_INVALID`; unzulässige Person
`FOUR_EYES_VIOLATION`.

Läufe wirken kraft der freigegebenen Konfiguration; die Policy entscheidet, wer sie anfordert und freigibt.
**Beteiligte** (Vorschlagende, Freigebende, Anfordernde) erhalten durch den Lauf nichts zu ihren Gunsten: Solche Angaben
bleiben zurück, bis die Quelle wieder den bestehenden Wert liefert oder eine berechtigte, nicht begünstigte Person sie
selbst setzt; der Bericht weist sie aus. Entknüpfte Identitäten verknüpft ein Lauf nicht erneut, gelöschte legt er nicht
neu an, bis jemand die Sperre aufhebt (`source.block.lift`).

## Quelldatei schützen

**Pflichtkonfiguration des Betreibers.**

1. Die Datei ist nur für das liefernde System und den Betreiber schreibbar, für Ihren Prozess nur lesbar.
2. Sie gehört mit ihrer Bindung genau einem Mandanten; der Pfad ist absolut.
3. Ersetzen Sie sie durch **Umbenennen**, nie durch Überschreiben.
4. Liefern Sie CSV nach RFC 4180 in UTF-8 mit Kopfzeile.

**Restrisiko:** Wer die Datei bearbeitet, wirkt wie die Quelle; begrenzt allein durch Schutzschwellen und den Ausschluss
der Beteiligten.

## Active Directory anbinden

**Wann:** Active Directory ist ein eigenes Ziel (`open-iam-connector-active-directory`), getrennt von LDAP; optional.
Der Connector verwaltet **Benutzer** (anlegen, ändern, deaktivieren, reaktivieren, löschen; gelöscht nur, wenn
Sollzustand und Abbildung es verlangen, beim Austritt zuerst deaktivieren) und **Gruppenmitgliedschaften** in
**vorhandenen** Gruppen. Gruppen legt, ändert und löscht er nicht.

**Voraussetzungen:** Die Release-Läufe prüfen ihn gegen Samba 4 als AD-Domänencontroller, **nicht gegen Microsoft
Active Directory**. Prüfen Sie ihn vorher gegen Ihres, besonders das Anlegen deaktivierter Konten, die Reaktivierung und
die Mitgliedschaften.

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
ohne Wirkung im dauerhaften Fehler; nicht verwaltete Benutzer und Zuordnungen bleiben. Fehlerstatus, Quarantäne und
manuelle Entscheidung wie bei jedem Ziel.

**Grenzen:** Überwachung von Änderungen, Härtung, Passwortvergabe und -synchronisation, Domänen, Vertrauensstellungen
und Richtlinien bleiben beim Betrieb Ihres Active Directory. Entra ID ist ein anderes Ziel.

## Neue Active-Directory-Konten nutzbar machen

**Das Framework setzt kein Passwort** und legt neue Konten **deaktiviert** an.

1. Richten Sie vor der ersten Zuweisung einen Ablauf ein, mit dem der Betrieb Ihres AD Passwort und erstes Aktivieren
   übernimmt. Sonst kann sich der Benutzer nicht anmelden, auch bei erfolgreichem Auftrag.
2. Aktivieren Sie das Konto. Solange das Framework es nicht selbst deaktiviert hat, verlangt sein Sollzustand weder
   aktiv noch deaktiviert; Ihr Aktivieren gilt nicht als Drift und wird nicht zurückgenommen.

**Wenn die Reaktivierung scheitert:** Lehnt das Verzeichnis sie ab, etwa ohne Passwort, endet der Auftrag im dauerhaften
Fehler. Setzen Sie ein Passwort und entscheiden Sie über den Auftrag von Hand (Wiederaufnahme oder Verwerfen). Späteres
Deaktivieren und Reaktivieren nach dem Lebenszyklus führt wieder das Framework aus.

## Nachschlagen: Nicht gesendete Felder beim Entzug

Kennt ein Ziel nur das Ersetzen, sendet der Connector beim Entzug die gelesene Darstellung ohne das Entzogene. Ein
Feld, das er nie geschrieben hat und das das Ziel beim Lesen nicht liefert, fehlt dann in der Ersetzung.

| Ziel | Wird ein fehlendes Feld geleert? |
|---|---|
| LDAP, Active Directory | Es stellt sich nicht: Änderungen sind Teiländerungen (Modify) |
| Kubernetes RBAC, Azure RBAC | Der Connector verwaltet allein Zuordnungen, keine Benutzerfelder |
| SCIM mit PATCH | Teiländerung; Mitgliedschaften per PATCH |
| SCIM ohne PATCH | **Nicht belegt**, hängt am Dienst; Mitgliederlisten werden vollständig zurückgeschrieben |
| Keycloak, AWS IAM, AWS IAM Identity Center, Google, HashiCorp Vault, JDBC | **Nicht belegt** |

Wo „nicht belegt“ steht, prüfen Sie es vor dem Einsatz an Ihrem Ziel.

## Nachschlagen: Wer was festlegt

| Gegenstand | Wer | Weg |
|---|---|---|
| Abbildung eines Ziels mit Geltungsbereich und Positivliste | zwei Personen des Mandanten | `TargetMappingPort` |
| Erstübernahme einschalten | zwei Personen des Mandanten | `TargetAdoptionPort` |
| Erstübernahme ausschalten | eine Person, wirkt sofort | `TargetAdoptionPort` |
| Konfiguration einer führenden Quelle | zwei Personen des Mandanten | `SourcePort` |
| Adressen, Verweise auf Zugangsdaten, Workload-Identität, technische Konten, Pfad der Quelldatei | **allein der Betreiber** | Betreiberbindung |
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

## Hintergrund

Ein Ziel gehört genau einem Mandanten. Das Ausschalten der Erstübernahme ist die einzige Zieländerung ohne zweite
Person. Weiterlesen: [Autorisierung](autorisierung-einrichten.md), [TLS-Verbindungen](betrieb-transportabsicherung.md),
[Betreiber-Eingaben und Restore](betrieb-restore.md).

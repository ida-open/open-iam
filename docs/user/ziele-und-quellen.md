# Ziele und Quellen einrichten: Zielkonfiguration, vorhandene Konten und führende Quellen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Zielsysteme und Quellen pflegt, und für den Betreiber, der
Adressen und Zugangsdaten festlegt.

## 1. Wer was festlegt

| Gegenstand | Wer | Weg |
|---|---|---|
| Abbildung eines Ziels mit Geltungsbereich und Positivliste | zwei Personen des Mandanten | `TargetMappingPort` |
| Automatische Erstübernahme einschalten | zwei Personen des Mandanten | `TargetAdoptionPort` |
| Automatische Erstübernahme ausschalten | eine Person, wirkt sofort | `TargetAdoptionPort` |
| Konfiguration einer führenden Quelle | zwei Personen des Mandanten | `SourcePort` |
| Adressen, Verweise auf Zugangsdaten, Workload-Identität, technische Konten, Pfad der Quelldatei | **allein der Betreiber** | Betreiberbindung (Abschnitt 2) |
| Übrige Connector-Konfiguration | **allein der Betreiber** | Ihre Konfiguration; kein Port des Frameworks nimmt sie von Principals an |

## 2. Betreiberbindungen und übrige Connector-Konfiguration

Eine **Betreiberbindung** legt für ein Ziel fest, wohin und womit ein Connector arbeitet, und für eine Quelle, welche
Datei gelesen wird. Die Konfiguration eines Mandanten nennt nur die Kennung der Bindung, nie ein Secret.

1. Übergeben Sie über `OperatorBindingPort` je Mandant die vollständige Liste, beim Start, bei jeder Änderung und nach
   einem Restore.
2. Zum Entfernen eines Ziels nennen Sie die Bindung ausdrücklich als entfernt. Eine nur weggelassene Bindung macht die
   Übergabe ungültig (`OPERATOR_BINDING_INVALID`).
3. Binden Sie jeden Verweis auf ein Secret, jede Workload-Identität und jeden Dateipfad in höchstens einem Mandanten.

Ohne übernommene Bindung scheitern Quellenläufe (`SOURCE_UNAVAILABLE`), und Aufträge warten. Eine Verbindung zu einer
Adresse außerhalb der Bindung wird nicht aufgebaut (`BINDING_VIOLATION`).

**Pflicht:** Der Port nimmt keinen Sicherheitskontext. Sichern Sie den Auslöser so ab, dass nur der Betreiber ihn
erreicht.

**Restrisiko:** Wer eine Bindung oder die übrige Connector-Konfiguration festlegt, kann **allein** ändern, wo und womit
ein Auftrag wirkt, etwa die Adressen eines Ziels, oder einen Kubernetes-Connector von Bindungen je Namespace auf
clusterweit stellen. Keine zweite Person prüft das. Regeln Sie diese Änderungen in Ihrem Betrieb und begrenzen Sie die
Rechte der technischen Identität im Ziel selbst.

## 3. Ein Ziel einrichten und ändern

Ohne freigegebene Abbildung entstehen für ein Ziel keine Aufträge und keine Drift-Prüfung, und eine Bestandsaufnahme
wird abgewiesen.

1. Eine Person legt die vollständige Abbildung vor (`provisioning.mapping.change`).
2. Eine andere Person gibt genau diesen Inhalt frei (`provisioning.mapping.approve`) oder lehnt ab. Der Vorlegende kann
   zurückziehen.
3. Zum Einschalten der Erstübernahme gehen Sie ebenso vor (`provisioning.adoption.configure` und
   `provisioning.adoption.approve`).

Je Ziel ist höchstens eine Änderung offen. Das **Ausschalten** der Erstübernahme braucht nur
`provisioning.adoption.configure` und keine zweite Person.

Vorlegende und freigebende Person werden nicht auf eigene Vorteile geprüft; sie stehen gemeinsam dafür ein. Ohne
Identitätsverwaltung vergleicht das Framework nur Principals: Eine Person mit zwei Principals ändert dann allein.

### 3.1 Wirkung: sofort auf alle Betroffenen

Mit der Freigabe folgt der Sollzustand **aller** betroffenen Identitäten dem neuen Stand: Es entstehen Aufträge, die
Konten anlegen, ändern und Zuordnungen setzen oder entziehen können. Prüfen Sie den Inhalt vor der Freigabe.

Die Neuableitung läuft im Hintergrund. Lesen Sie ihren Stand mit `readDerivation`:

- **abgeschlossen:** alle Betroffenen sind verarbeitet,
- **unvollständig:** Für einzelne sind die Versuche erschöpft (`TARGET_DERIVATION_FAILED`). Beheben Sie die Ursache und
  nehmen Sie die Neuableitung mit `resumeDerivation` wieder auf (Berechtigung zur Freigabe),
- **abgelöst:** Eine spätere Freigabe, das Entfernen des Ziels oder das Ausschalten hat sie ersetzt.

Bereits vorhandene Aufträge behalten ihre Abbildung.

### 3.2 Eine Gruppe aus der Positivliste zu streichen entzieht nichts

> **Achtung:** Streichen Sie eine Gruppe, Rolle oder Policy aus der Positivliste, bleiben die Mitgliedschaften im Ziel
> bestehen. Das Framework verwaltet sie dann nicht, meldet sie nur als Abweichung und entzieht sie nicht. Ebenso
> bleibt unberührt, was nach einer Änderung außerhalb des Geltungsbereichs liegt.

Entziehen Sie deshalb in **zwei Schritten**:

1. Geben Sie eine Änderung frei, die das Entitlement nicht mehr auf die Gruppe abbildet und die **Gruppe in der
   Positivliste belässt**. Warten Sie, bis die Neuableitung abgeschlossen und die daraus entstandenen Aufträge
   erfolgreich sind.
2. Geben Sie erst danach eine zweite Änderung frei, die die Gruppe aus der Positivliste nimmt.

Ist die Gruppe schon gestrichen, prüfen Sie die gemeldeten Abweichungen und entfernen die Mitgliedschaften mit den
Mitteln des Ziels.

## 4. Eigentumsnachweis je Ziel

Verwaltet ist ein Objekt im Ziel, wenn der Connector es nachweislich angelegt hat oder wenn es übernommen wurde.
Gleiches Abgleichsmerkmal oder gleiche Attribute sind **kein** Nachweis. Damit eine Anlage auch nach verlorener Antwort
nachweisbar bleibt, braucht das Ziel je Objektart das folgende Mittel. Das Kennzeichen benennen Sie in der Abbildung
als `ownershipMarker`.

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

Eine Abbildung ohne den vorgeschriebenen Nachweis wird abgewiesen (`CONNECTOR_CONFIGURATION_INVALID`). Wo nach
verlorener Antwort kein Nachweis möglich ist, gilt das Objekt als nicht verwaltet. Der Connector legt kein zweites an;
ordnen Sie es über die Bestandsaufnahme zu (Abschnitt 5).

## 5. Vorhandene Konten übernehmen

Findet ein Auftrag ein vorhandenes, nicht verwaltetes Konto, schreibt er ohne einen der folgenden Wege nichts und endet
mit `SCOPE_VIOLATION`. Übernommen wird nur auf diesen Wegen:

- **Automatische Erstübernahme** (Voreinstellung aus, Abschnitt 3): Konten mit passendem Abgleichsmerkmal werden
  übernommen. Schalten Sie sie nur ein, wenn das Merkmal ein Konto sicher einer Identität zuweist.
- **Bestandsaufnahme mit bestätigter Zuordnung** (setzt die Identitätsverwaltung voraus).

### 5.1 Bestandsaufnahme

1. Fordern Sie sie je Ziel an (`inventory.run`). Sie liest nur und ändert nichts. Es gibt nur den jüngsten Bericht.
2. Lesen Sie den Bericht (`inventory.read`). Er unterscheidet verwaltete, technische und ausgenommene Konten,
   zuordenbare, verwaiste und mehrdeutige sowie solche, deren Identität nicht zuordenbar ist.
3. **Zuordnen** (`inventory.assign`): Lassen Sie sich die Vorschau der Änderungen zeigen und bestätigen Sie genau
   diese. Hat sich der Stand geändert, braucht es eine neue Vorschau. Nichts wird selbsttätig zugeordnet.
4. **Ausnehmen** (`inventory.exempt`): mit Begründung, wahlweise befristet. Das Ende einer Ausnehmung ordnet nichts zu.

Zuordnen und Ausnehmen sind entscheidende Handlungen, und niemand tut das für ein Konto der eigenen Person. Der Bericht
kann Personendaten verwaister Konten enthalten; geben Sie `inventory.read` entsprechend sparsam.

**Abgleichsmerkmale** sind geschützt: Ihr Ändern braucht eine Erlaubnis der Policy, die das Attribut ausdrücklich
nennt, und niemand ändert das der eigenen Person.

## 6. Führende Quellen

Eine führende Quelle liefert Identitäten, die ein Lauf anlegt, ändert und austreten lässt. Ausgeliefert ist der Adapter
`open-iam-source-csv`; andere Quellen binden Sie mit einem eigenen Adapter an. Zurückgeschrieben wird nichts.

### 6.1 Konfiguration freigeben

1. Der Betreiber bindet die Quelle (Abschnitt 2).
2. Eine Person schlägt die Konfiguration vor (`source.configure`): Spalten und Attribute, geführte Attribute,
   Korrelationsmerkmal, Verhalten beim Verschwinden (nur melden, Voreinstellung, oder Austritt), Schutzschwellen und
   wahlweise einen Zeitplan.
3. Eine andere Person gibt sie frei (`source.approve`). Erst dann sind Läufe und Probeläufe möglich.

Ein geführtes Attribut einer verknüpften Identität ändert nur der Lauf (`ATTRIBUTE_SOURCE_MANAGED`; Ausnahme:
zurückgehaltene Angaben, Abschnitt 6.2).

### 6.2 Läufe, Schutzschwellen und Freigabe

- Prüfen Sie eine Konfiguration zuerst mit einem **Probelauf**; er ändert nichts.
- Der erste Lauf, eine leere Quelle und ein Überschreiten der Schwellen (Voreinstellung: 5 % Verluste oder 20 %
  Änderungen bei einer Mindestzahl von 5, über 24 Stunden) **halten den Lauf an**. Dann wird nichts angewandt.
- Den Lauf gibt innerhalb der Haltefrist (Voreinstellung 24 Stunden) eine Person frei (`source.release`), die weder ihn
  noch einen seit dem letzten angewandten Lauf angehaltenen angefordert und die Konfiguration nicht zuletzt geändert
  hat. Nach der Frist verfällt er. Das Framework benachrichtigt
  niemanden; beobachten Sie das Ereignis `SourceRunHeld.v1`. Solange die Gründe bestehen, werden auch Austritte aus der
  Quelle nicht wirksam.
- Läufe wirken kraft der freigegebenen Konfiguration; die Policy entscheidet, wer sie anfordert und freigibt.

**Beteiligte** eines Laufs (Vorschlagende, Freigebende, Anfordernde) erhalten durch ihn nichts zu ihren Gunsten: Solche
Angaben bleiben auch in späteren Läufen zurück, bis die Quelle wieder den bestehenden Wert liefert oder eine
berechtigte, nicht begünstigte Person die Angabe selbst setzt. Der Bericht weist sie aus.

Entknüpfte Identitäten verknüpft ein Lauf nicht erneut, und gelöschte legt er nicht neu an, bis jemand die Sperre
aufhebt (`source.block.lift`).

### 6.3 Quelldatei schützen

**Pflichtkonfiguration des Betreibers:** Die Datei ist nur für das liefernde System und den Betreiber schreibbar, für
Ihren Prozess nur lesbar und gehört zu genau einem Mandanten. Ersetzen Sie sie durch Umbenennen, nie durch
Überschreiben. Das Format ist CSV nach RFC 4180 in UTF-8 mit Kopfzeile.

**Restrisiko:** Wer die Datei bearbeitet, wirkt wie die Quelle; begrenzt allein durch Schutzschwellen und den Ausschluss
der Beteiligten.

## 7. Weiterlesen

- [Autorisierung einrichten](autorisierung-einrichten.md): Identität eines Principals und eigene Vorteile.
- [Zugriffe verwalten](zugriffe-verwalten.md#8-active-directory-als-ziel): Active Directory als Ziel.
- [TLS-Verbindungen betreiben](betrieb-transportabsicherung.md): Verbindungen zu den Zielen.
- [Betreiber-Eingaben und Restore](betrieb-restore.md): was nach einer Wiederherstellung erneut nötig ist.

# Betrieb auf Kubernetes mit Helm: Vorschlag für Chart und Migrationsschritt

**Art dieses Dokuments:** Beispiel der Referenzanwendung. Es enthält keine Anforderungen und keine Festlegungen; die
verbindlichen Aussagen stehen in der Spezifikation des Frameworks. Das Framework führt keinen Migrationsschritt und
führt nie DDL aus; dieses Dokument zeigt, wie die Referenzanwendung ihren eigenen Migrationsschritt mit Kubernetes und
Helm betreibt.

**Was dieses Dokument ist, und was nicht:** Es ist ein **Vorschlag zum Kopieren und Anpassen**. Fertige Images
veröffentlicht das Projekt nicht: Sie bauen sie selbst ([Lizenz der Bestandteile](schema-werkzeuge.md#6-lizenz)). Ein
Helm-Chart gehört **nicht zur Lieferung** des Projekts. Die Beispiele tragen keine Zusage, keine Versionsgarantie und
keine Prüfung durch die Gates des Projekts; wer sie übernimmt, prüft sie gegen seine Umgebung, seine Helm-Version und
seine Kubernetes-Version. Alle YAML-Blöcke sind Beispiele und enthalten keine Zugangsdaten; Image-Referenzen und Namen
sind Platzhalter. Die Anleitung beschreibt den Betrieb der Referenzanwendung des Projekts und ihres Migrationsschritts.
Welche Werkzeuge dort verwendet werden (Generator der Skripte, Runner, Treiber, Basis-Image), steht in den [Werkzeugen
der Referenzanwendung](schema-werkzeuge.md) und ist für das Framework nicht verbindlich: Es setzt kein Werkzeug und kein
Datenbankprodukt voraus.

## 1. Ziel und Reihenfolge

Die Referenzanwendung bildet in jedem Release beide Kompositionen: die Basiskomposition (alles in einem JVM-Prozess,
ohne Broker und Workflow-Server) und die weitere Komposition (mit Broker, Workflow-Engine und mehreren Services). Zur
weiteren Komposition gehört in jedem Release eine Kubernetes-Testbereitstellung; deren Aufbau beschreibt dieses Dokument
nicht. Eine Integration für ein Anwendungsframework bindet die Referenzanwendung nicht ein: Sie ruft die Initialisierung
selbst auf.

Je Release gilt diese Reihenfolge: Der Build leitet die Schemadatei ab, erzeugt die Skripte und baut das Image des
Migrationsschritts; danach läuft der Migrationsschritt mit der neuen Version der Skripte, und erst danach wird die
Anwendung bzw. jeder Service der Komposition in der neuen Version gestartet. Der Job ist der einzige Migrationsschritt:
Sein Image enthält den Runner (in der Referenzbestückung Flyway) und die Skripte des Release. Ein Init-Container, ein
zweiter Job oder ein anderer Container für die Migration ist nicht nötig. Der Job schreibt kein Versionszeichen und
veröffentlicht nichts; die Anwendung prüft bei der Initialisierung nicht, ob das Schema zu den Typen passt.

Mit Helm lässt sich das als Hook umsetzen: Der Migrationsschritt läuft als Kubernetes-Job und wird als `pre-install`-
und `pre-upgrade`-Hook **vor** dem Anlegen bzw. Aktualisieren der Ressourcen der Anwendung ausgeführt. Ohne Helm genügt
ein Schritt der Pipeline, der das Image des Migrationsschritts vor dem Deployment der Anwendung ausführt; die Hinweise
gelten dann sinngemäß.

Die Referenzanwendung betreibt **zwei Mandanten in einer Installation**, für den Nachweis der Mandantentrennung
(Abschnitt 6). Die Installation bleibt die Einheit des Betriebs: ein Chart, ein Release, eine Datenhaltung mit einem
Schema und ein Migrationsschritt für beide Mandanten; dazu kommt die Datenbank der Ablage (Abschnitt 1.1). Es gibt
keinen Chart und keinen Migrationsschritt je Mandant.

### 1.1 Ablage in eigener Datenbank

Die Referenzanwendung nutzt in beiden Kompositionen `blf-archive-postgresql` in einer **eigenen PostgreSQL-Instanz mit
eigenem Volume**. Ihr Schema legt der Migrationsschritt aus der Schemadatei des Adapters an, ebenso die schreibende und
die löschende Rolle; der Job braucht dafür einen DDL-Zugang auch zu dieser Instanz (im Beispiel unten nicht
ausgearbeitet). Die Zugangsdaten beider Rollen liefert ihr `SecretProvider`. Sie wird getrennt gesichert und nie
zusammen mit der Datenhaltung zurückgesetzt ([Ablage](../user/betrieb-restore.md#ablage-außerhalb-der-datenhaltung)).

### 1.2 Messaging der weiteren Komposition

Die weitere Komposition nutzt Apache Kafka über `blf-messaging-kafka`; NATS bindet die Referenzanwendung nicht ein. Die
Topics legt ihr Deployment an: 3 Kopien, `min.insync.replicas` 2, keine unsaubere Führungswahl, dazu die Rechte je
Dienstidentität; auch das Topic der Offsets hat 3 Kopien
([Messaging-Broker betreiben](../user/betrieb-messaging.md)). Das Chart dieses Beispiels stellt keinen Broker bereit.

- **Jeder Lauf, der Release-Gate ist** (E2E, Deployment-Smoke, Security-Fälle, Messungen), läuft mit **drei Brokern und
  ohne Abweichung**. Ein Lauf mit `brokerDurability = DEVIATION` ist kein Nachweis.
- Ein **Entwicklungsaufbau mit einem Broker** erklärt die Abweichung mit `messaging.durabilityDeviation` und
  `messaging.durabilityDeviationJustification`
  ([Abweichung](../user/betrieb-messaging.md#mit-weniger-als-drei-knoten-arbeiten-abweichung)).

### 1.3 Messungen laufen ohne diese Bereitstellung

Die Leistungs- und Skalierungsmessung läuft **ohne Kubernetes**. Auf dem Messrechner (4 vCPU, 16 GB) erhält der
Lastgenerator 1 vCPU; Anwendung bzw. alle ihre Services und die Datenbankinstanz teilen die übrigen 3 vCPU. Zusätzlich,
außerhalb dieser Anteile und je Container mit fester Obergrenze:

| Container | Zuteilung |
|---|---|
| je Broker (drei) | 1 vCPU, 2 GB |
| Workflow-Engine | 2 vCPU, 4 GB |
| Datenhaltung der Workflow-Engine | 1 vCPU, 2 GB |
| Datenbank der Ablage (in jedem Lauf, der sie führt, auch in der Basiskomposition) | 1 vCPU, 2 GB |
| Aussteller, Test-Empfänger der Telemetrie, Fake-Zielsystem | je 1 vCPU, 2 GB |

Das Protokoll nennt jede Zuteilung und die Rechner, auf denen sie liegt. Maßgeblich ist
[`PERF_TEST_ENVIRONMENT`](../../spec/spezifikation.md#3-defaults-und-konstanten). Der Messbestand entsteht allein über
die öffentlichen Driving Ports der gemessenen Komposition, nicht durch Schreiben in die Datenhaltung. Die
Ressourcenangaben eines eigenen Betriebs leiten sich daraus nicht ab.

## 2. Gerüst des Charts

```text
open-iam-app/
  Chart.yaml
  values.yaml
  templates/
    app-serviceaccount.yaml      # ServiceAccount der Anwendung
    app-deployment.yaml          # Deployment der Anwendung bzw. eines Services der Komposition
    app-service.yaml             # optional
    migration-serviceaccount.yaml # Hook-Ressource: ServiceAccount des Migrationsschritts
    migration-job.yaml            # Job des Migrationsschritts als Hook
```

## 3. Chart.yaml und values.yaml (Beispiel)

```yaml
# Beispiel: Chart.yaml
apiVersion: v2
name: open-iam-app
description: Beispiel für den Betrieb einer Anwendung mit Migrationsschritt
type: application
version: 0.1.0          # Version des Charts, vom Betreiber vergeben
appVersion: "0.0.0"     # Release der Anwendung, vom Betreiber vergeben
```

```yaml
# Beispiel: values.yaml (Platzhalter, keine Zugangsdaten)
app:
  # Image der Anwendung, per Digest festgelegt
  image: "registry.example.org/team/app@sha256:<DIGEST-DER-ANWENDUNG>"
  replicas: 2
  serviceAccountName: open-iam-app          # Betriebsrolle der Anwendung: nur Datenrechte
  databaseSecret: open-iam-app-db           # Secret mit den Zugangsdaten der Betriebsrolle
  oidcIssuer: "https://<AUSSTELLER>"        # Platzhalter: oidc.issuers, Schlüssel issuer
  oidcAudience: "<AUDIENCE>"                # Platzhalter: oidc.issuers, Schlüssel audience
  tenantClaim: "tenant"                     # Platzhalter: Name des Claims, der den Mandanten trägt
  oidcTenants: ["tenant-a", "tenant-b"]     # Beispielwert: oidc.issuers, Schlüssel tenants
  permissionsClaim: "permissions"           # Platzhalter: Name des Claims, der die Berechtigungen trägt
  installationId: "<KENNUNG-DER-UMGEBUNG>"  # Platzhalter: INSTALLATION_ID, je Umgebung verschieden

migration:
  # Image des Migrationsschritts (mit dem Runner und den Skripten), per Digest festgelegt; gebaut im Build
  image: "registry.example.org/team/migration@sha256:<DIGEST-DES-MIGRATIONSSCHRITTS>"
  serviceAccountName: open-iam-migration     # getrennt von der Anwendung
  databaseSecret: open-iam-ddl-db            # Secret mit den Zugangsdaten der DDL-Rolle, getrennt von der Anwendung
  backoffLimit: 2
  activeDeadlineSeconds: 1800
```

Die Secrets `open-iam-app-db` und `open-iam-ddl-db` legt der Betreiber außerhalb des Charts an (etwa mit seiner
Secret-Verwaltung); sie stehen nicht im Repository. Die ServiceAccounts legt das Chart an (Abschnitt 4): den des
Migrationsschritts als Hook-Ressource, den der Anwendung als gewöhnliche Ressource. Die Rolle des Migrationsschritts in
der Datenbank hat DDL-Rechte, die Betriebsrolle der Anwendung nicht.

Die Namen unter `app` sind Namen dieses Beispiel-Charts, keine Schlüssel des Frameworks. Sie entsprechen:

| Wert in `values.yaml` | Konfigurationsschlüssel des Frameworks |
|---|---|
| `app.oidcIssuer` | `issuer` im Eintrag der Liste `oidc.issuers` |
| `app.oidcAudience` | `audience` im selben Eintrag |
| `app.tenantClaim` | `tenantClaim` im selben Eintrag |
| `app.oidcTenants` | `tenants` im selben Eintrag |
| `app.permissionsClaim` | `permissionsClaim` im selben Eintrag |
| `app.installationId` | `INSTALLATION_ID` |

Jeder Eintrag in `oidc.issuers` nennt genau eines von `tenants` oder `allTenants`; ohne die Angabe startet nichts
(`OIDC_CONFIGURATION_INVALID`). Das Beispiel nennt die beiden Mandanten. Wer Mandanten im Betrieb ohne Änderung der
Werte anlegen will, setzt stattdessen `allTenants: true` mit `allTenantsJustification` (Verweis auf die Entscheidung)
und nimmt in Kauf, dass der Aussteller jeden Mandanten der Installation erreicht.

Wie die Werte in die Konfiguration der Anwendung gelangen, ist Sache der Anwendung; die Auszüge unten zeigen es nicht.
Weitere Schlüssel des OIDC-Adapters stehen in
[Keycloak als Identity Provider](identity-provider-und-active-directory.md#31-konfiguration-des-oidc-adapters).

## 4. Templates (Beispiel)

Der Job des Migrationsschritts als Hook. Die Annotation `helm.sh/hook` macht ihn zum Hook; `helm.sh/hook-weight` ordnet
ihn hinter die Hook-Ressourcen mit kleinerem Gewicht (Gewichte sind Zeichenketten).

```yaml
# Beispiel: templates/migration-job.yaml
apiVersion: batch/v1
kind: Job
metadata:
  name: {{ .Release.Name }}-migration
  annotations:
    "helm.sh/hook": pre-install,pre-upgrade
    "helm.sh/hook-weight": "0"
    "helm.sh/hook-delete-policy": before-hook-creation,hook-succeeded
spec:
  backoffLimit: {{ .Values.migration.backoffLimit }}
  activeDeadlineSeconds: {{ .Values.migration.activeDeadlineSeconds }}
  template:
    spec:
      restartPolicy: Never
      serviceAccountName: {{ .Values.migration.serviceAccountName }}
      containers:
        - name: migration
          image: {{ .Values.migration.image | quote }}
          envFrom:
            - secretRef:
                name: {{ .Values.migration.databaseSecret }}          # Zugang der DDL-Rolle
          # Die Namen der Umgebungsvariablen sind Platzhalter dieses Beispiels; maßgeblich ist die
          # Konfiguration des Migrationsschritts.
```

Die Hook-Ressource, die der Job braucht und die in einer ersten Installation noch nicht existiert, mit kleinerem
Gewicht (Beispiel):

```yaml
# Beispiel: templates/migration-serviceaccount.yaml
apiVersion: v1
kind: ServiceAccount
metadata:
  name: {{ .Values.migration.serviceAccountName }}
  annotations:
    "helm.sh/hook": pre-install,pre-upgrade
    "helm.sh/hook-weight": "-10"
    "helm.sh/hook-delete-policy": before-hook-creation
```

Die Anwendung als gewöhnliches Deployment, ohne Hook-Annotation, mit eigenem ServiceAccount und eigenem Secret:

```yaml
# Beispiel: templates/app-serviceaccount.yaml
apiVersion: v1
kind: ServiceAccount
metadata:
  name: {{ .Values.app.serviceAccountName }}
```

```yaml
# Beispiel: templates/app-deployment.yaml (Auszug)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: {{ .Release.Name }}-app
spec:
  replicas: {{ .Values.app.replicas }}
  selector:
    matchLabels:
      app.kubernetes.io/name: open-iam-app
      app.kubernetes.io/instance: {{ .Release.Name }}
  template:
    metadata:
      labels:
        app.kubernetes.io/name: open-iam-app
        app.kubernetes.io/instance: {{ .Release.Name }}
    spec:
      serviceAccountName: {{ .Values.app.serviceAccountName }}
      containers:
        - name: app
          image: {{ .Values.app.image | quote }}
          envFrom:
            - secretRef:
                name: {{ .Values.app.databaseSecret }}     # Betriebsrolle, ohne DDL-Rechte
```

## 5. Hinweise zum Betrieb

1. **Hook-Ressourcen.** Der Job läuft als `pre-install`- und `pre-upgrade`-Hook, also nach dem Rendern der Templates
   und vor dem Anlegen der übrigen Ressourcen. ServiceAccount und Secret, die er braucht, sind deshalb vorab
   bereitgestellt (das Secret mit Zugangsdaten gehört dem Betreiber und steht außerhalb des Charts) oder als
   Hook-Ressource mit kleinerem `helm.sh/hook-weight` im Chart angelegt (Beispiel oben, Gewicht `"-10"` gegen `"0"`).
   Hook-Ressourcen gehören nicht zum Release; ihr Aufräumen steuert `helm.sh/hook-delete-policy` (Voreinstellung
   `before-hook-creation`).
2. **Der Hook blockiert.** Helm wartet, bis der Job erfolgreich abgeschlossen ist; schlägt er fehl, schlägt das
   Release fehl, und die Anwendung wird nicht ausgetauscht. `backoffLimit` und `activeDeadlineSeconds` begrenzen die
   Wiederholungen und die Laufzeit.
3. **Wiederholbarkeit.** Ein wiederholtes `helm upgrade` nach einem Fehlschlag wendet nur die Skripte an, die der
   Verlauf von Flyway noch nicht kennt. Der Betreiber startet nie zwei Läufe des Migrationsschritts gleichzeitig. Ein
   Release ohne neues Skript ändert nichts; der Job läuft trotzdem.
4. **Änderungen der Typen.** Ob der Build für eine Änderung ein Skript erzeugt, hängt am Generator. Der Generator der
   Referenzanwendung (d-migrate, [Werkzeuge der Referenzanwendung](schema-werkzeuge.md), Nr. 2 c)) erzeugt Skripte für
   die Erweiterung von `@Decimal`, eine größere Höchstlänge und den Wegfall von `@Size(max)`. Jede Verengung von
   `@Decimal`, jede andere Änderung von `precision` oder `scale` und jede kleinere oder neue Höchstlänge eines nicht
   pseudonymisierten Texts erzeugt er nicht; der Build endet dann ohne Skript.
5. **Keine Rücknahme.** Der Migrationsschritt kennt keine Rücknahme: Der Runner der Referenzbestückung, Flyway Open
   Source Edition, kennt kein `undo`. Den Fehler eines Schemas korrigiert ein neues Release mit einem neuen Skript
   (Vorwärtskorrektur). Der Job dieses Beispiels ist nur als Hook `pre-install` und `pre-upgrade` annotiert;
   `helm rollback` startet ihn nicht, und das Schema bleibt auf dem Stand, den der letzte erfolgreiche Lauf erreicht
   hat. Wer die Anwendung auf ein älteres Release zurücknimmt, erprobt in der eigenen Umgebung, ob es mit diesem Schema
   läuft.
6. **Rollen und Secrets getrennt.** Der Migrationsschritt hat einen eigenen ServiceAccount und ein eigenes Secret mit
   den Zugangsdaten der DDL-Rolle; ServiceAccount und Secret der Anwendung tragen keine DDL-Rechte. Wer `kubectl` oder
   Helm benutzen darf, um den Job zu starten, trägt damit faktisch die Berechtigung, das Schema zu ändern.
7. **Beobachtung.** Den Verlauf zeigen die Logs des Jobs (`kubectl logs job/<release>-migration`). Die
   Löschrichtlinie `hook-succeeded` entfernt den Job samt Logs; wer sie braucht, sichert sie vorher oder wählt eine
   andere Richtlinie.
8. **Werkzeuge und Lieferkette.** Das Image des Migrationsschritts enthält den Runner und den Treiber des
   Persistenzprodukts als gepinnte Artefakte und die Skripte des Release. Der Generator erzeugt die Skripte nur im
   Build. In der Referenzbestückung sind der Generator d-migrate, der Runner Flyway Open Source Edition und der Treiber
   der PostgreSQL-JDBC-Treiber, und der Dialekt der Persistenz ist PostgreSQL; Version, Hash bzw. Digest, Lizenz und die
   Vertrauensgrenze des Erstbezugs stehen in [Werkzeuge der Referenzanwendung](schema-werkzeuge.md). Das Image selbst
   wird wie jedes andere per Digest festgelegt.
9. **TLS zur Datenhaltung.** Die Verbindung des Migrationsschritts zur Datenhaltung richtet die Referenzanwendung nach
   demselben TLS-Profil aus wie die der Anwendung: mit Rückrufprüfung in der Voreinstellung. Stellt der Aussteller des
   Datenbankzertifikats weder OCSP noch eine Sperrliste bereit (etwa eine interne CA ohne Verteilpunkt), schlägt der
   Job fehl, und die Initialisierung der Anwendung scheitert ebenso. Fehlerbild und Abhilfe für die Anwendung stehen in
   [TLS-Verbindungen,
   Rückrufprüfung](../user/betrieb-transportabsicherung.md#rückrufprüfung-die-gegenstelle-liefert-keinen-rückrufstatus).

## 6. Zwei Mandanten in einer Installation

Die Referenzanwendung legt nach der Initialisierung zwei Mandanten an und verwendet beide für die Fälle der
Mandantentrennung ([ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md)). Die Mandanten tragen die
Platzhalter `tenant-a` und `tenant-b`; das Anlegen ist ein Aufruf des Anwendungsfalls der Mandantenverwaltung
([Mandanten verwalten](../user/mandanten-verwalten.md)), kein Schritt des Charts und kein Skript des Migrationsschritts.
Der Aufruf nennt je Mandant nur die Kennung; ob er erlaubt ist, entscheidet das Berechtigungsmodell der Installation,
und der Aussteller des aufrufenden Principals gilt für die Kennung.
Berechtigungsmodell des Mandanten, Identitäten und Zuordnungen der Principals sind Daten, nicht Chart-Konfiguration
([Policy und Rollen im Beispiel](identity-provider-und-active-directory.md#5-policy-und-rollen-im-beispiel)).

1. **Ein Schema, ein Migrationsschritt.** Beide Mandanten teilen die Tabellen; jede mandantengebundene Tabelle trägt
   `tenant_id`. Ein neuer Mandant ändert das Schema nicht und löst keinen Lauf des Migrationsschritts aus.
2. **Der Mandant im Aufruf.** Die Referenzanwendung nimmt den Mandanten aus einem Claim des Tokens; der Name des Claims
   steht in der Konfiguration der Anwendung (`tenantClaim` in `oidc.issuers`; im Beispiel-Chart `app.tenantClaim`).
   Daneben nennt derselbe Eintrag die Mandanten, für die der Aussteller gilt (`tenants`, im Beispiel-Chart
   `app.oidcTenants`); welche Mandanten es gibt, steht in der Datenhaltung. Das Token stellt Keycloak als Identity
   Provider der Referenzanwendung aus ([Keycloak als Identity Provider](identity-provider-und-active-directory.md)); das
   Chart dieses Beispiels stellt Keycloak nicht bereit.
3. **Konfiguration je Mandant.** Regelpakete, Berechtigungsmodelle, Abbildungen der Ziele und Quellenkonfigurationen der
   beiden Mandanten sind Daten der Installation und kein Teil des Charts. Adressen, Verweise auf Zugangsdaten und Pfade
   der Quelldateien kommen als Betreiberbindungen aus der Betriebskonfiguration, die kein Principal der
   Referenzanwendung ändert. Die Zugangsdaten selbst bezieht sie über den `SecretProvider`; das Chart enthält sie
   nicht.
4. **Eine Betriebsrolle.** Die Anwendung verwendet für beide Mandanten dieselbe Betriebsrolle der Datenbank. Die
   Trennung der Mandanten setzt der Persistenzadapter durch, nicht die Datenbank mit Rollen oder Schemata je Mandant.
5. **Sicherung und Wiederherstellung.** Die Datenhaltung sichert die Referenzanwendung als Ganzes (Basis-Backup und
   WAL-Archivierung, [Werkzeuge der Referenzanwendung](schema-werkzeuge.md), Abschnitt 8 e)). Einen einzelnen Mandanten
   stellt sie damit nicht getrennt wieder her; eine Wiederherstellung betrifft die Installation und damit beide
   Mandanten. Das Löschprotokoll und die dauerhaften Vermerke gehören nicht in diese Sicherung, sondern in die Instanz
   der Ablage (Abschnitt 1.1). Reihenfolge und Aufgaben danach, auch die erneute Übergabe der Betreiberbindungen, stehen
   in [Betreiber-Eingaben und Restore](../user/betrieb-restore.md#datenhaltung-wiederherstellen).

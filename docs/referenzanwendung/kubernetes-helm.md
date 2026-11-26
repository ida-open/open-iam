# Betrieb auf Kubernetes mit Helm: Vorschlag für Chart und Migrationsschritt

**Art dieses Dokuments:** Beispiel der Referenzanwendung. Es enthält keine Anforderungen und keine Festlegungen; die
verbindlichen Aussagen stehen in der Spezifikation des Frameworks. Das Framework führt keinen Migrationsschritt und
führt nie DDL aus; dieses Dokument zeigt, wie die Referenzanwendung ihren eigenen Migrationsschritt mit Kubernetes und
Helm betreibt.

**Was dieses Dokument ist, und was nicht:** Es ist ein **Vorschlag zum Kopieren und Anpassen**. Ein Helm-Chart gehört
**nicht zur Lieferung** des Projekts. Die Beispiele tragen keine Zusage, keine Versionsgarantie und keine Prüfung
durch die Gates des Projekts; wer sie übernimmt, prüft sie gegen seine Umgebung, seine Helm-Version und seine
Kubernetes-Version. Alle YAML-Blöcke sind Beispiele und enthalten keine Zugangsdaten; Image-Referenzen und Namen sind
Platzhalter. Die Anleitung beschreibt den Betrieb der Referenzanwendung, der Beispielimplementierung des Projekts, und
ihres Migrationsschritts. Welche Werkzeuge dort verwendet werden (Generator der Skripte, Runner, Treiber, Basis-Image),
steht in den [Werkzeugen der Referenzanwendung](schema-werkzeuge.md) und ist für das Framework nicht verbindlich: Es
setzt kein Werkzeug und kein Datenbankprodukt voraus.

## 1. Ziel und Reihenfolge

Je Release gilt diese Reihenfolge: Der Build leitet die Schemadatei ab, erzeugt die Skripte und baut das Image des
Migrationsschritts; danach läuft der Migrationsschritt mit der neuen Version der Skripte, und erst danach wird die
Anwendung bzw. jeder Service der Komposition in der neuen Version gestartet. Der Job ist der einzige Migrationsschritt:
Sein Image enthält den Runner (in der Referenzbestückung Flyway) und die Skripte des Release. Ein Init-Container, ein
zweiter Job oder ein anderer Container für die Migration ist nicht nötig. Der Job schreibt kein Versionszeichen und
veröffentlicht nichts; die Anwendung prüft beim Start nicht, ob das Schema zu den Typen passt.

Mit Helm lässt sich das als Hook umsetzen: Der Migrationsschritt läuft als Kubernetes-Job und wird als `pre-install`-
und `pre-upgrade`-Hook **vor** dem Anlegen bzw. Aktualisieren der Ressourcen der Anwendung ausgeführt. Ohne Helm genügt
ein Schritt der Pipeline, der das Image des Migrationsschritts vor dem Deployment der Anwendung ausführt; die Hinweise
gelten dann sinngemäß.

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
   Job fehl, und das Framework in der Anwendung startet ebenso nicht. Fehlerbild und Abhilfe für die Anwendung stehen in
   [Betrieb der Transportabsicherung](../user/betrieb-transportabsicherung.md), Abschnitt 2.1.

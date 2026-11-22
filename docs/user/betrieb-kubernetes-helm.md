# Betrieb auf Kubernetes mit Helm: Vorschlag für Chart und Schema-App

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; die verbindlichen
Aussagen stehen in der Spezifikation (Verweise im letzten Abschnitt).

**Was dieses Dokument ist, und was nicht:** Es ist ein **Vorschlag zum Kopieren und Anpassen**. Ein Helm-Chart gehört
**nicht zur Lieferung** des Projekts. Die Beispiele tragen keine Zusage, keine Versionsgarantie und keine Prüfung durch
die Gates des Projekts; wer sie übernimmt, prüft sie gegen seine Umgebung, seine Helm-Version und seine
Kubernetes-Version. Alle YAML-Blöcke sind Beispiele und enthalten keine Zugangsdaten; Image-Referenzen und Namen sind
Platzhalter. Die Anleitung beschreibt den Betrieb der Referenzanwendung und ihrer Schema-App; welche Werkzeuge deren
Schema-App verwendet (Runner, Treiber, Basis-Image), steht in der Referenzbestückung
([SPEC-282](../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) und ist für das
Framework nicht verbindlich. Mit einem anderen Runner gilt die Anleitung sinngemäß.

## 1. Ziel und Reihenfolge

Je Release gilt die Reihenfolge der Betriebsregel
([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
Nr. 1): zuerst die Schema-App mit der neuen Version der Typmodule, danach der Host bzw. der Betriebsadapter in der neuen
Version. Ein Host, dessen abgeleiteter Digest vom Versionszeichen der Datenhaltung abweicht, startet nicht; ein bereits
laufender alter Host bleibt unberührt und lädt den neuen Stand nach
([SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart)).

Die Betriebsregel zählt fünf Stufen ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
Nr. 2), und diese Zählung gilt auch hier: Die Stufen 1 bis 3 sind der Build (Schemadatei und Snapshots ableiten, Skripte
erzeugen, Image der Schema-App bauen), Stufe 4 ist der Job der Schema-App, Stufe 5 das Deployment des Hosts. Der Job ist
der einzige Migrationsschritt: Die Schema-App migriert selbst, denn ihr Image enthält einen Runner (in der
Referenzbestückung Flyway) und die Skripte des Release. Ein Init-Container, ein zweiter Job oder ein anderer Container
für die Migration ist nicht nötig. Die einzige Vorgabe an den Betrieb ist, dass Stufe 4 vor Stufe 5 abgeschlossen ist.

Mit Helm lässt sich das als Hook umsetzen: Die Schema-App läuft als Kubernetes-Job und wird als `pre-install`- und
`pre-upgrade`-Hook **vor** dem Anlegen bzw. Aktualisieren der Ressourcen des Hosts ausgeführt. Ein Hook `post-upgrade`
ist dafür falsch (Abschnitt 5, Stolperstein 2). Ohne Helm genügt ein Schritt der Pipeline, der das Image der Schema-App
vor dem Deployment des Hosts ausführt; die Anleitung gilt dann sinngemäß.

## 2. Gerüst des Charts

```text
open-iam-host/
  Chart.yaml
  values.yaml
  templates/
    host-deployment.yaml          # Deployment des Hosts bzw. des Betriebsadapters
    host-service.yaml             # optional
    schema-app-rbac.yaml          # Hook-Ressourcen: ServiceAccount und Konfiguration der Schema-App
    schema-app-job.yaml           # Job der Schema-App als Hook
```

## 3. Chart.yaml und values.yaml (Beispiel)

```yaml
# Beispiel: Chart.yaml
apiVersion: v2
name: open-iam-host
description: Beispiel für den Betrieb eines Hosts mit Schema-App
type: application
version: 0.1.0          # Version des Charts, vom Betreiber vergeben
appVersion: "0.0.0"     # Release des Hosts, vom Betreiber vergeben
```

```yaml
# Beispiel: values.yaml (Platzhalter, keine Zugangsdaten)
host:
  # Image des Hosts, per Digest festgelegt
  image: "registry.example.org/team/host@sha256:<DIGEST-DES-HOSTS>"
  replicas: 2
  serviceAccountName: open-iam-host          # Betriebsrolle der Anwendung: nur Datenrechte
  databaseSecret: open-iam-host-db           # Secret mit den Zugangsdaten der Betriebsrolle

schemaApp:
  # Image der Schema-App (mit dem Runner und den Skripten), per Digest festgelegt (Bau mit dem Soll-Target
  # `make schema-app-image`, ob es existiert, sagt `make help`)
  image: "registry.example.org/team/schema-app@sha256:<DIGEST-DER-SCHEMA-APP>"
  serviceAccountName: open-iam-schema-app    # getrennt vom Host
  databaseSecret: open-iam-ddl-db            # Secret mit den Zugangsdaten der DDL-Rolle, getrennt vom Host
  principalTokenSecret: open-iam-schema-publisher   # Zugang des startenden Principals (Berechtigung schema.publish)
  phase: expand                              # expand oder contract, siehe Abschnitt 5
  backoffLimit: 2
  activeDeadlineSeconds: 1800
```

Die Secrets `open-iam-host-db`, `open-iam-ddl-db` und `open-iam-schema-publisher` legt der Betreiber außerhalb des
Charts an (etwa mit seiner Secret-Verwaltung); sie stehen nicht im Repository. Die Rolle der Schema-App in der Datenbank
hat DDL-Rechte und die Schreibrechte auf Versionszeichen, Snapshots, Audit und Outbox, die Betriebsrolle des Hosts nicht
([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 4;
[SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 3; Rollen:
[SPEC-202](../../spec/spezifikation.md#spec-202--rollen-und-freigaben), Nr. 10).

## 4. Templates (Beispiel)

Der Job der Schema-App als Hook. Die Annotation `helm.sh/hook` macht ihn zum Hook; `helm.sh/hook-weight` ordnet ihn
hinter die Hook-Ressourcen mit kleinerem Gewicht (Gewichte sind Zeichenketten).

```yaml
# Beispiel: templates/schema-app-job.yaml
apiVersion: batch/v1
kind: Job
metadata:
  name: {{ .Release.Name }}-schema-app
  annotations:
    "helm.sh/hook": pre-install,pre-upgrade
    "helm.sh/hook-weight": "0"
    "helm.sh/hook-delete-policy": before-hook-creation,hook-succeeded
spec:
  backoffLimit: {{ .Values.schemaApp.backoffLimit }}
  activeDeadlineSeconds: {{ .Values.schemaApp.activeDeadlineSeconds }}
  template:
    spec:
      restartPolicy: Never
      serviceAccountName: {{ .Values.schemaApp.serviceAccountName }}
      containers:
        - name: schema-app
          image: {{ .Values.schemaApp.image | quote }}
          args: ["migrate", "--phase", {{ .Values.schemaApp.phase | quote }}]
          envFrom:
            - secretRef:
                name: {{ .Values.schemaApp.databaseSecret }}          # Zugang der DDL-Rolle
            - secretRef:
                name: {{ .Values.schemaApp.principalTokenSecret }}    # Principal mit schema.publish
          # Die Namen der Umgebungsvariablen und der Pfad des Berichts sind Platzhalter dieses Beispiels;
          # maßgeblich ist die Konfiguration der Schema-App (SchemaMigrationReport, Kommandos).
```

Die Hook-Ressourcen, die der Job braucht und die in einer ersten Installation noch nicht existieren, mit kleinerem
Gewicht (Beispiel):

```yaml
# Beispiel: templates/schema-app-rbac.yaml
apiVersion: v1
kind: ServiceAccount
metadata:
  name: {{ .Values.schemaApp.serviceAccountName }}
  annotations:
    "helm.sh/hook": pre-install,pre-upgrade
    "helm.sh/hook-weight": "-10"
    "helm.sh/hook-delete-policy": before-hook-creation
---
apiVersion: v1
kind: ConfigMap
metadata:
  name: {{ .Release.Name }}-schema-app-config
  annotations:
    "helm.sh/hook": pre-install,pre-upgrade
    "helm.sh/hook-weight": "-10"
    "helm.sh/hook-delete-policy": before-hook-creation
data:
  # Beispiel: Policy der Installation und Verbindung (ohne Zugangsdaten, nur Verweise auf Secrets)
  policy.yaml: |
    # Berechtigung schema.publish für die Identität der Pipeline (Platzhalter)
```

Der Host als gewöhnliches Deployment, ohne Hook-Annotation, mit eigenem ServiceAccount und eigenem Secret:

```yaml
# Beispiel: templates/host-deployment.yaml (Auszug)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: {{ .Release.Name }}-host
spec:
  replicas: {{ .Values.host.replicas }}
  selector:
    matchLabels:
      app.kubernetes.io/name: open-iam-host
      app.kubernetes.io/instance: {{ .Release.Name }}
  template:
    metadata:
      labels:
        app.kubernetes.io/name: open-iam-host
        app.kubernetes.io/instance: {{ .Release.Name }}
    spec:
      serviceAccountName: {{ .Values.host.serviceAccountName }}
      containers:
        - name: host
          image: {{ .Values.host.image | quote }}
          envFrom:
            - secretRef:
                name: {{ .Values.host.databaseSecret }}     # Betriebsrolle, ohne DDL-Rechte
```

## 5. Stolpersteine

1. **Ein `pre-install`-Hook läuft, bevor die übrigen Ressourcen des Charts existieren.** Die Helm-Dokumentation
   (Abschnitt „Available Hooks“, helm.sh) beschreibt `pre-install` als ausgeführt nach dem Rendern der Templates, aber
   vor dem Anlegen jeder Ressource in Kubernetes. ServiceAccount, ConfigMap und Secret, die der Job braucht, müssen
   deshalb schon vorhanden sein: entweder vorab bereitgestellt (die Secrets mit Zugangsdaten gehören dem Betreiber und
   stehen ohnehin außerhalb des Charts) oder als Hook-Ressourcen mit kleinerem `helm.sh/hook-weight` im Chart angelegt
   (Beispiel oben, Gewicht `"-10"` gegen `"0"`). Hook-Ressourcen gehören nicht zum Release: Die Dokumentation weist
   darauf hin, dass Helm sie nach dem Erreichen des Zustands „Ready“ nicht weiter verwaltet; ihr Aufräumen steuert
   `helm.sh/hook-delete-policy` (Voreinstellung `before-hook-creation`).

2. **`post-upgrade` ist falsch.** Die Helm-Dokumentation (Abschnitt „Hooks and the Release Lifecycle“) hält fest, dass
   bei gesetztem `--wait` die Bibliothek wartet, bis alle Ressourcen bereit sind, und den `post-install`-Hook nicht
   vorher ausführt: „Note that if the `--wait` flag is set, the library will wait until all resources are in a ready
   state and will not run the `post-install` hook until they are ready.“ Ein neuer Host ohne passendes Versionszeichen
   startet nie und wird nie bereit; ein Hook, der erst danach liefe, würde nie ausgeführt, und `helm upgrade --wait`
   liefe in die Zeitüberschreitung. Dass die Dokumentation dieselbe Aussage ausdrücklich für `post-upgrade` trifft, ist
   **gegen die Helm-Dokumentation zu prüfen**; sie beschreibt `post-upgrade` als ausgeführt nach dem Aktualisieren aller
   Ressourcen. Für die Reihenfolge je Release
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 1) ist ohnehin `pre-upgrade` die richtige Wahl.

3. **Der Hook blockiert, und ein Fehler bricht das Release ab.** Bei einem Job wartet Helm nach der Dokumentation, bis
   er erfolgreich abgeschlossen ist; schlägt der Hook fehl, schlägt das Release fehl. Das ist gewollt: Ohne erfolgreiche
   Schema-App wird der Host nicht ausgetauscht. `backoffLimit` und `activeDeadlineSeconds` begrenzen die Wiederholungen
   und die Laufzeit.

4. **Wiederholbarkeit.** Die Schema-App ist idempotent: Ein erneuter Lauf mit derselben Version ändert nichts, und ein
   fehlgeschlagener Lauf lässt das Versionszeichen unverändert
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 6). Ein
   wiederholtes `helm upgrade` nach einem Fehlschlag ist deshalb sicher. Zwei Läufe gleichzeitig weist die Schema-App
   ab; ein zweites `helm upgrade`, solange der Job läuft, endet mit einem Fehler.

5. **Inkompatible Änderungen.** Sie laufen in zwei Schritten
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 2): ein Release mit `phase: expand`, später ein Release (oder ein eigener Lauf) mit `phase: contract`, sobald der
   Migrationslauf `COMPLETED` ist. Der zweite Schritt wird abgewiesen, solange die Daten nicht migriert sind; der Job
   schlägt dann fehl, und der Host wird nicht ausgetauscht.

6. **Rücknahme.** Die Reihenfolge ist umgekehrt
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 4): zuerst der Host auf das vorige Release, danach die Rücknahme des Schemas durch den Lauf `rollback`. Der Port
   des Runners kennt kein `undo`
   ([SPEC-281](../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung), Nr. 1), und Flyway
   (Open Source Edition), der Runner der Referenzbestückung, kennt keines; die Rücknahme ist deshalb eine
   Vorwärtskorrektur ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 7): Das
   Image für den Lauf baut der Build aus dem Stand des vorigen Release, und es enthält die Differenz als neues Skript.
   Enthält die Differenz destruktive Operationen, braucht der Lauf `SCHEMA_ALLOW_DESTRUCTIVE` und die Freigabe eines
   zweiten Principals; `plan` nennt das vorab. Ein Host des vorigen Release startet erst, wenn das Versionszeichen
   zurückgesetzt ist; seine Pods bleiben bis dahin nicht bereit. Ein `helm rollback --wait` würde deshalb auf diese Pods
   warten; ein Hook `post-rollback` liefe mit `--wait` erst danach (dieselbe Verklemmung wie bei Stolperstein 2). Ein
   möglicher Ablauf: `helm rollback` ohne `--wait`, danach den Job mit dem Argument `rollback` als eigenen Lauf starten
   und die Pods beobachten. Das mitgelieferte Rücknahme-Skript von d-migrate führt die Schema-App nie aus. Der Ablauf
   ist ein Vorschlag und gegen die eigene Umgebung zu prüfen.

7. **Rollen und Secrets getrennt.** Die Schema-App hat einen eigenen ServiceAccount und ein eigenes Secret mit den
   Zugangsdaten der DDL-Rolle; der Host hat beides nicht. Wer `kubectl` oder Helm benutzen darf, um den Job zu starten,
   trägt damit faktisch die Berechtigung zur Veröffentlichung; der startende Principal der Schema-App muss die
   Berechtigung `schema.publish` besitzen, ein destruktiver Lauf braucht die Freigabe eines zweiten Principals
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 5).

8. **Beobachtung.** Den Verlauf zeigen die Logs des Jobs (`kubectl logs job/<release>-schema-app`); das Ergebnis ist der
   Bericht `SchemaMigrationReport` ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
   Nr. 6), den der Betreiber als Nachweis archiviert. Die Anwendung zeigt den Stand des Nachladens in der Introspection
   (`SchemaReloadStatus`,
   [SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart), Nr. 5). Ein Job, den
   die Löschrichtlinie `hook-succeeded` entfernt, hinterlässt keine Logs; wer sie braucht, sichert sie vorher oder wählt
   eine Richtlinie ohne `hook-succeeded`.

9. **Werkzeuge und Lieferkette.** Das Image der Schema-App enthält den Runner und den Treiber des Persistenzprodukts als
   gepinnte Artefakte und die Skripte des Release, aber kein d-migrate
   ([SPEC-272](../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze));
   d-migrate erzeugt die Skripte nur im Build. In der Referenzbestückung sind der Runner Flyway Open Source Edition und
   der Treiber der PostgreSQL-JDBC-Treiber, mit Version, Hash und Lizenz in
   [SPEC-282](../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette). Das Image selbst wird
   wie jedes andere per Digest festgelegt. Die Vertrauensgrenze des Erstbezugs und die Hinweise zur Lizenz stehen in
   SPEC-272 und SPEC-282. Wer die Struktur genauer prüfen will, als es die Strukturprüfung der Schema-App tut, führt als
   eigenen Betreiberschritt `make schema-verify` aus (d-migrate in einem eigenen Container, nur lesend); er gehört nicht
   zum Job.

## 6. Verweise

Die verbindlichen Festlegungen stehen in der Spezifikation; dieses Dokument verweist nur dorthin:

- Schema-App, Kommandos, Ablauf, Rolle, Berechtigung:
  [SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle)
- Veröffentlichung und Nachladen ohne Neustart:
  [SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart)
- Betriebsregel mit Reihenfolge, Idempotenz, Expand und Contract, Rücknahme:
  [SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)
- Werkzeugkette der Skripte, Pinning und Vertrauensgrenze:
  [SPEC-272](../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)
- Port des Runners und seine Vertragsprüfung:
  [SPEC-281](../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)
- Werkzeuge und Pins der Referenzbestückung:
  [SPEC-282](../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)
- Persistenzschema, Migrationsablauf, Rollen und Nachweise:
  [SPEC-256](../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
  [SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)
- Rollen und Freigaben: [SPEC-202](../../spec/spezifikation.md#spec-202--rollen-und-freigaben)
- Szenarien, die die Reihenfolge im Deployment prüfen:
  [SPEC-258](../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)

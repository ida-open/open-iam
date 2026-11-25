# Betrieb auf Kubernetes mit Helm: Vorschlag für Chart und Schema-App

**Art dieses Dokuments:** Beispiel der Referenzanwendung. Es enthält keine Anforderungen und keine Festlegungen; die
verbindlichen Aussagen stehen in der Spezifikation des Frameworks. Die allgemeinen Regeln für den
Betrieb einer Schema-App stehen in der [Anleitung zum Einsetzen des
Framework-Teils](../user/typen-ohne-neustart-veroeffentlichen.md); dieses Dokument zeigt nur, wie die
Referenzanwendung sie mit Kubernetes und Helm umsetzt.

**Was dieses Dokument ist, und was nicht:** Es ist ein **Vorschlag zum Kopieren und Anpassen**. Ein Helm-Chart gehört
**nicht zur Lieferung** des Projekts. Die Beispiele tragen keine Zusage, keine Versionsgarantie und keine Prüfung
durch die Gates des Projekts; wer sie übernimmt, prüft sie gegen seine Umgebung, seine Helm-Version und seine
Kubernetes-Version. Alle YAML-Blöcke sind Beispiele und enthalten keine Zugangsdaten; Image-Referenzen und Namen sind
Platzhalter. Die Anleitung beschreibt den Betrieb der Referenzanwendung, der Beispielimplementierung des Projekts, und
ihrer Schema-App. Welche Werkzeuge dort verwendet werden (Skriptgenerator, Runner, Treiber, Basis-Image), steht in der
[Werkzeuge der Referenzanwendung](schema-werkzeuge.md) und ist für das Framework nicht verbindlich: Das Framework legt
für den Generator einen Vertrag fest, für den Runner einen Port und für das Lesen der Struktur der Datenbank den Port
`SchemaStructureReader`, aber kein Werkzeug und kein Datenbankprodukt. Mit einem anderen Generator oder Runner gilt
die Anleitung sinngemäß; was nur für die Werkzeuge der Referenzanwendung gilt, sagt der Text an der jeweiligen Stelle.

## 1. Ziel und Reihenfolge

Je Release gilt die Reihenfolge der [Anleitung zum Einsetzen des
Framework-Teils](../user/typen-ohne-neustart-veroeffentlichen.md) (Abschnitt 2): zuerst die Schema-App mit der neuen
Version der Typmodule (Stufe 4), danach die Anwendung bzw. der Betriebsadapter in der neuen Version (Stufe 5); die
Stufen 1 bis 3 sind der Build. Hier ist Stufe 4 der Job der Schema-App und Stufe 5 das Deployment der Anwendung. Der
Job ist der einzige Migrationsschritt: Die Schema-App migriert selbst, denn ihr Image enthält einen Runner (in der
Referenzbestückung Flyway) und die Skripte des Release. Ein Init-Container, ein zweiter Job oder ein anderer Container
für die Migration ist nicht nötig.

Mit Helm lässt sich das als Hook umsetzen: Die Schema-App läuft als Kubernetes-Job und wird als `pre-install`- und
`pre-upgrade`-Hook **vor** dem Anlegen bzw. Aktualisieren der Ressourcen der Anwendung ausgeführt. Ohne Helm genügt
ein Schritt der Pipeline, der das Image der Schema-App vor dem Deployment der Anwendung ausführt; die Anleitung gilt
dann sinngemäß.

## 2. Gerüst des Charts

```text
open-iam-app/
  Chart.yaml
  values.yaml
  templates/
    app-serviceaccount.yaml      # ServiceAccount der Anwendung
    app-deployment.yaml          # Deployment der Anwendung bzw. des Betriebsadapters
    app-service.yaml             # optional
    schema-app-rbac.yaml          # Hook-Ressourcen: ServiceAccount und Konfiguration der Schema-App
    schema-app-job.yaml           # Job der Schema-App als Hook
```

## 3. Chart.yaml und values.yaml (Beispiel)

```yaml
# Beispiel: Chart.yaml
apiVersion: v2
name: open-iam-app
description: Beispiel für den Betrieb einer Anwendung mit Schema-App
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

schemaApp:
  # Image der Schema-App (mit dem Runner und den Skripten), per Digest festgelegt; gebaut in Stufe 3
  # des Builds (Abschnitt 1)
  image: "registry.example.org/team/schema-app@sha256:<DIGEST-DER-SCHEMA-APP>"
  serviceAccountName: open-iam-schema-app    # getrennt von der Anwendung
  databaseSecret: open-iam-ddl-db            # Secret mit den Zugangsdaten der DDL-Rolle, getrennt von der Anwendung
  principalTokenSecret: open-iam-schema-publisher   # Zugang des startenden Principals (Berechtigung schema.publish)
  phase: expand                              # expand oder contract, siehe Abschnitt 5
  backoffLimit: 2
  activeDeadlineSeconds: 1800
```

Die Secrets `open-iam-app-db`, `open-iam-ddl-db` und `open-iam-schema-publisher` legt der Betreiber außerhalb des
Charts an (etwa mit seiner Secret-Verwaltung); sie stehen nicht im Repository. Die ServiceAccounts legt das Chart an
(Abschnitt 4): den der Schema-App als Hook-Ressource, den der Anwendung als gewöhnliche Ressource. Die Rolle der
Schema-App in der Datenbank hat DDL-Rechte und die Schreibrechte auf Versionszeichen, Snapshots, Audit und Outbox, die
Betriebsrolle der Anwendung nicht.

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
          volumeMounts:
            - name: schema-app-config
              mountPath: /etc/schema-app                              # enthält policy.yaml
              readOnly: true
          # Die Namen der Umgebungsvariablen und der Pfad der Konfiguration sind Platzhalter dieses
          # Beispiels; maßgeblich ist die Konfiguration der Schema-App (Kommandos, Policy).
      volumes:
        - name: schema-app-config
          configMap:
            name: {{ .Release.Name }}-schema-app-config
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
   und vor dem Anlegen der übrigen Ressourcen. ServiceAccount, ConfigMap und Secret, die er braucht, sind deshalb
   vorab bereitgestellt (die Secrets mit Zugangsdaten gehören dem Betreiber und stehen außerhalb des Charts) oder als
   Hook-Ressourcen mit kleinerem `helm.sh/hook-weight` im Chart angelegt (Beispiel oben, Gewicht `"-10"` gegen `"0"`).
   Hook-Ressourcen gehören nicht zum Release; ihr Aufräumen steuert `helm.sh/hook-delete-policy` (Voreinstellung
   `before-hook-creation`).
2. **Der Hook blockiert.** Helm wartet, bis der Job erfolgreich abgeschlossen ist; schlägt er fehl, schlägt das
   Release fehl, und die Anwendung wird nicht ausgetauscht. `backoffLimit` und `activeDeadlineSeconds` begrenzen die
   Wiederholungen und die Laufzeit.
3. **Wiederholbarkeit.** Die Regeln stehen in der [Anleitung](../user/typen-ohne-neustart-veroeffentlichen.md)
   (Abschnitt 2). Ein wiederholtes `helm upgrade` nach einem Fehlschlag ist sicher. Läuft zugleich ein zweiter Job,
   endet er mit Exit 2 und schlägt fehl. Auch ein Release ohne Skript (nur neue Snapshots, etwa eine andere
   Reihenfolge der Werte eines `ENUM`) braucht den Job: Er migriert nichts, veröffentlicht aber Snapshots und
   Versionszeichen.
4. **Inkompatible Änderungen.** Der Ablauf (Expand und Contract) und die Regeln, welche Änderungen kompatibel sind,
   stehen in der [Anleitung](../user/typen-ohne-neustart-veroeffentlichen.md) (Abschnitt 5). Mit Helm: ein Release mit
   `phase: expand`, später ein Release (oder ein eigener Lauf) mit `phase: contract`, sobald der Migrationslauf
   `COMPLETED` ist. Der zweite Schritt wird abgewiesen, solange die Daten nicht migriert sind; der Job schlägt dann
   fehl.

      Ob der Build für eine Änderung ein Skript erzeugt, hängt am Skriptgenerator. Der Generator der Referenzanwendung
   (d-migrate, [Werkzeuge der Referenzanwendung](schema-werkzeuge.md), Nr. 2 d)) erzeugt Skripte für die Erweiterung
   von `@Decimal`, eine größere Höchstlänge und den Wegfall von `@Size(max)`. Jede Verengung von `@Decimal`, jede
   andere Änderung von `precision` oder `scale` und jede kleinere oder neue Höchstlänge eines nicht pseudonymisierten
   Texts meldet er als `BLOCKED`, und Stufe 2 endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`.

5. **Rücknahme.** Ablauf, Voraussetzungen und Grenzen stehen in der
   [Anleitung](../user/typen-ohne-neustart-veroeffentlichen.md) (Abschnitt 6). Für die Referenzanwendung gilt
   zusätzlich:

   - Der Port des Runners kennt kein `undo`, und Flyway (Open Source Edition), der Runner der Referenzbestückung,
     kennt keines. Die Rücknahme ist deshalb eine Vorwärtskorrektur über einen eigenen Lauf mit dem Image des vorigen
     Stands; der Build baut es und legt die Differenz als neues Skript bei, soweit die Schemadatei abweicht.
     Zugelassen wird die Rücknahme im Build dieses Release, nicht im Job: Mit `SCHEMA_ALLOW_ROLLBACK = true` erzeugt
     Stufe 2 die Differenz und trägt `rollbackTo` in das Manifest ein. Enthält die Differenz destruktive Operationen,
     setzt der Build zusätzlich `SCHEMA_ALLOW_DESTRUCTIVE = true`.
   - Der Generator der Referenzanwendung kennzeichnet ein Skript als nicht umkehrbar (`irreversible`), wenn es die
     Höchstlänge einer Textspalte vergrößert oder entfernt (`@Size(max)`): Grund `TEXT_LENGTH_WIDENED` mit
     `maxLengthBefore` und `maxLengthAfter` (die zweite fehlt bei entfernter Länge), oder wenn es `precision` bzw.
     `scale` eines `decimal` erweitert (`@Decimal`): Grund `DECIMAL_WIDENED` mit `precisionBefore`, `scaleBefore`,
     `precisionAfter` und `scaleAfter` ([Werkzeuge der Referenzanwendung](schema-werkzeuge.md) Nr. 2 c) und d)). Das
     trifft auch die Pseudonymisierung eines Attributs mit `@Size(max)`, denn die Spalte eines pseudonymisierten
     Attributs hat keine Höchstlänge.
   - Für Helm: Der Job dieses Beispiels ist nur als Hook `pre-install` und `pre-upgrade` annotiert; `helm rollback`
     startet ihn nicht. Den Lauf `rollback` startet der Betreiber als eigenen Job mit dem Image des Rücknahme-Release
     und dem Argument `rollback`. Wird die Anwendung zuerst zurückgenommen, werden ihre Pods erst bereit, wenn das
     Schema zurückgesetzt ist; `helm rollback` läuft dann ohne `--wait`, und der Betreiber beobachtet die Pods nach
     dem Lauf `rollback`, bis sie bereit sind. Beide Abläufe (Schema zuerst, Anwendung zuerst) sind Vorschläge; wer
     einen übernimmt, erprobt ihn in der eigenen Umgebung.

6. **Rollen und Secrets getrennt.** Die Schema-App hat einen eigenen ServiceAccount und ein eigenes Secret mit den
   Zugangsdaten der DDL-Rolle; ServiceAccount und Secret der Anwendung tragen keine DDL-Rechte. Wer `kubectl` oder
   Helm benutzen darf, um den Job zu starten, trägt damit faktisch die Berechtigung zur Veröffentlichung; der
   startende Principal der Schema-App besitzt die Berechtigung `schema.publish`.

7. **Freigabe durch einen zweiten Principal.** Wann sie nötig ist und wie lange sie gilt, steht in der
   [Anleitung](../user/typen-ohne-neustart-veroeffentlichen.md) (Abschnitt 4); welche Arten ein Lauf braucht, nennt
   `plan` unter `requiredApprovals`. Mit Helm läuft `approve` vor `helm upgrade`, etwa als eigener Job mit dem Image
   des Release, den Argumenten `approve --kind <Art> --phase <Phase>` (je verlangte Art ein Aufruf), dem Zugang der
   DDL-Rolle und dem Access Token des zweiten Principals. `--phase` ist die Phase des Jobs, den die Freigabe decken
   soll (`schemaApp.phase`); ohne den Parameter gilt `expand` wie bei `migrate`. Eine destruktive Operation liegt
   meist in `contract` (Punkt 4); dafür läuft `approve` mit `--phase contract`. Fehlt die Freigabe, endet der Hook mit
   `SCHEMA_MIGRATION_BLOCKED` bzw. `SCHEMA_CHANGE_NOT_APPROVED`, und die Anwendung wird nicht ausgetauscht.

8. **Beobachtung.** Den Verlauf zeigen die Logs des Jobs (`kubectl logs job/<release>-schema-app`); das Ergebnis ist
   der Bericht `SchemaMigrationReport`, den der Betreiber als Nachweis archiviert (Anleitung, Abschnitt 3). Den Stand
   des Nachladens zeigt die Introspection des Frameworks (`SchemaReloadStatus`, Anleitung, Abschnitt 8). Die
   Löschrichtlinie `hook-succeeded` entfernt den Job samt Logs; wer sie braucht, sichert sie vorher oder wählt eine
   andere Richtlinie.

9. **Werkzeuge und Lieferkette.** Das Image der Schema-App enthält den Runner und den Treiber des Persistenzprodukts
   als gepinnte Artefakte und die Skripte des Release. Der Generator erzeugt die Skripte nur im Build. In der
   Referenzbestückung sind der Generator d-migrate, der Runner Flyway Open Source Edition und der Treiber der
   PostgreSQL-JDBC-Treiber, und der Dialekt der Persistenz ist PostgreSQL; Version, Hash bzw. Digest, Lizenz und die
   Vertrauensgrenze des Erstbezugs stehen in [Werkzeuge der Referenzanwendung](schema-werkzeuge.md). Das Image selbst
   wird wie jedes andere per Digest festgelegt.

        Als optionalen Betreiberschritt, der die Struktur genauer prüft als die Schema-App (etwa die Typen der
    Spalten), bietet die Referenzanwendung `make schema-verify` an; das Target gehört zur Referenzanwendung, dieses
    Repository führt es nicht. Es läuft nicht im Job und hängt nicht an der Strukturprüfung der Schema-App. Bei
    passender Struktur endet es mit `PASS` (Exit 0), bei einer Abweichung mit `FAIL` (Exit 1,
    `SCHEMA_VERSION_MISMATCH`); es läuft mit einer eigenen, nur lesenden Rolle. Die Datei des aktiven Stands ist
    `states/S<n>__<d>.yaml` des Release; der Betreiber nimmt sie als Release-Artefakt mit SHA-256 aus den Artefakten
    dieses Release. Ablauf, Rolle und Rechte stehen in [Werkzeuge der Referenzanwendung](schema-werkzeuge.md) Nr. 2
    g).

    ```text
    # Beispiel (Auszug): Ausgabe von make schema-verify der Referenzanwendung bei passender Struktur
    Status: IDENTICAL
    No differences found.
    ```

10. **TLS zur Datenhaltung.** Die Verbindung der Schema-App zur Datenhaltung folgt dem TLS-Profil mit Rückrufprüfung
   in der Voreinstellung. Stellt der Aussteller des Datenbankzertifikats weder OCSP noch eine Sperrliste bereit (etwa
   eine interne CA ohne Verteilpunkt), läuft die Schema-App nicht, der Job schlägt fehl, und das Framework in der
   Anwendung startet ebenso nicht. Fehlerbild und Abhilfe stehen in [Betrieb der
   Transportabsicherung](../user/betrieb-transportabsicherung.md), Abschnitt 2.1. Bei der Erstinstallation mit einer
   solchen Abweichung kann nur der Lauf `migrate` des Anfangsstands laufen; `plan`, `rollback` und `approve` enden auf
   der leeren Datenbank mit Exit 2 (ebenda, Abschnitt 4).

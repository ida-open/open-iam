# Betrieb auf Kubernetes mit Helm: Vorschlag für Chart und Schema-App

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; die verbindlichen
Aussagen stehen in der Spezifikation (Verweise im letzten Abschnitt).

**Was dieses Dokument ist, und was nicht:** Es ist ein **Vorschlag zum Kopieren und Anpassen**. Ein Helm-Chart gehört
**nicht zur Lieferung** des Projekts. Die Beispiele tragen keine Zusage, keine Versionsgarantie und keine Prüfung durch
die Gates des Projekts; wer sie übernimmt, prüft sie gegen seine Umgebung, seine Helm-Version und seine
Kubernetes-Version. Alle YAML-Blöcke sind Beispiele und enthalten keine Zugangsdaten; Image-Referenzen und Namen sind
Platzhalter. Die Anleitung beschreibt den Betrieb der Referenzanwendung, der Beispielimplementierung des Projekts, und
ihrer Schema-App. Welche Werkzeuge dort verwendet werden (Skriptgenerator, Runner, Treiber, Basis-Image), steht in der
[Werkzeuge der Referenzanwendung](referenzanwendung-schema-werkzeuge.md) (in der Spezifikation: Referenzbestückung
[SPEC-282](../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)) und
ist für das Framework nicht verbindlich: Das Framework legt für den Generator einen Vertrag fest
([SPEC-295](../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)), für den Runner einen Port
([SPEC-281](../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung)) und für das Lesen
der Struktur der Datenbank den Port `SchemaStructureReader`
([SPEC-297](../../spec/spezifikation.md#spec-297--port-schemastructurereader-und-vertragsprüfung)), aber kein Werkzeug
und kein Datenbankprodukt.
Mit einem anderen Generator oder Runner gilt die Anleitung sinngemäß; was nur für die Werkzeuge der Referenzanwendung
gilt, sagt der Text an der jeweiligen Stelle.

## 1. Ziel und Reihenfolge

Je Release gilt die Reihenfolge der Betriebsregel
([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
Nr. 1): zuerst die Schema-App mit der neuen Version der Typmodule, danach die Anwendung bzw. der Betriebsadapter in der
neuen Version. Passen die registrierten Typen nicht zum veröffentlichten Stand, verweigert das Framework den Start
(`SCHEMA_VERSION_MISMATCH`); eine bereits laufende Anwendung im alten Release bleibt unberührt, und das Framework in ihr
lädt den neuen Stand nach
([SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart)).

Die Betriebsregel zählt fünf Stufen ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
Nr. 2), und diese Zählung gilt auch hier: Die Stufen 1 bis 3 sind der Build (Schemadatei und Snapshots ableiten, Skripte
mit dem Skriptgenerator erzeugen, Image der Schema-App bauen), Stufe 4 ist der Job der Schema-App, Stufe 5 das
Deployment der Anwendung. Der Job ist der einzige Migrationsschritt: Die Schema-App migriert selbst, denn ihr Image
enthält einen Runner (in der Referenzbestückung Flyway) und die Skripte des Release. Ein Init-Container, ein zweiter
Job oder ein anderer Container für die Migration ist nicht nötig. Die einzige Vorgabe an den Betrieb ist, dass Stufe 4
vor Stufe 5 abgeschlossen ist.

Mit Helm lässt sich das als Hook umsetzen: Die Schema-App läuft als Kubernetes-Job und wird als `pre-install`- und
`pre-upgrade`-Hook **vor** dem Anlegen bzw. Aktualisieren der Ressourcen der Anwendung ausgeführt. Ein Hook
`post-upgrade` ist dafür falsch (Abschnitt 5, Stolperstein 2). Ohne Helm genügt ein Schritt der Pipeline, der das Image
der Schema-App vor dem Deployment der Anwendung ausführt; die Anleitung gilt dann sinngemäß.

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
Betriebsrolle der Anwendung nicht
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

## 5. Stolpersteine

1. **Ein `pre-install`-Hook läuft, bevor die übrigen Ressourcen des Charts existieren.** Die Helm-Dokumentation
   (Abschnitt „Available Hooks“, helm.sh) beschreibt `pre-install` als ausgeführt nach dem Rendern der Templates, aber
   vor dem Anlegen jeder Ressource in Kubernetes. ServiceAccount, ConfigMap und Secret, die der Job braucht, müssen
   deshalb schon vorhanden sein: entweder vorab bereitgestellt (die Secrets mit Zugangsdaten gehören dem Betreiber und
   stehen ohnehin außerhalb des Charts) oder als Hook-Ressourcen mit kleinerem `helm.sh/hook-weight` im Chart angelegt
   (Beispiel oben, Gewicht `"-10"` gegen `"0"`). Hook-Ressourcen gehören nicht zum Release: Die Dokumentation weist
   darauf hin, dass Helm sie nach dem Erreichen des Zustands „Ready“ nicht weiter verwaltet; ihr Aufräumen steuert
   `helm.sh/hook-delete-policy` (Voreinstellung `before-hook-creation`).

2. **`post-upgrade` ist falsch.** Die Helm-Dokumentation (Abschnitt „Available Hooks“) beschreibt `post-upgrade` als
   ausgeführt, nachdem alle Ressourcen aktualisiert sind. Ein Job als `post-upgrade`-Hook läuft also nach dem
   Aktualisieren der Anwendung und verletzt die Reihenfolge je Release
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 1): Die neuen Pods der Anwendung starten vor der Schema-App, und das Framework verweigert ihnen ohne passendes
   Versionszeichen den Start. Die richtige Wahl ist `pre-upgrade`.

3. **Der Hook blockiert, und ein Fehler bricht das Release ab.** Bei einem Job wartet Helm nach der Dokumentation, bis
   er erfolgreich abgeschlossen ist; schlägt der Hook fehl, schlägt das Release fehl. Das ist gewollt: Ohne erfolgreiche
   Schema-App wird die Anwendung nicht ausgetauscht. `backoffLimit` und `activeDeadlineSeconds` begrenzen die
   Wiederholungen und die Laufzeit.

4. **Wiederholbarkeit.** Ein erneuter Lauf mit demselben Release ändert nichts, wenn Versionszeichen und aktive
   Snapshots dem Ergebnis schon entsprechen und kein Skript aussteht
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 6). Scheitert
   ein Lauf, bleiben Versionszeichen und Snapshots unverändert, und die Wiederholung desselben Release setzt den Lauf
   fort (ebenda, Nr. 3). Ein wiederholtes `helm upgrade` nach einem Fehlschlag ist deshalb sicher. Zwei Läufe
   gleichzeitig schließt die Sperre der Schema-App aus: Der zweite Lauf endet mit Exit 2 (ebenda, Nr. 6), und sein Job
   schlägt fehl. Auch ein Release ohne Skript (nur neue Snapshots, etwa eine andere Reihenfolge der Werte eines `ENUM`)
   braucht den Lauf: Er migriert nichts, veröffentlicht aber Snapshots und Versionszeichen
   ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 2).

5. **Inkompatible Änderungen.** Sie laufen in zwei Schritten
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 2): ein Release mit `phase: expand`, später ein Release (oder ein eigener Lauf) mit `phase: contract`, sobald der
   Migrationslauf `COMPLETED` ist. Der zweite Schritt wird abgewiesen, solange die Daten nicht migriert sind; der Job
   schlägt dann fehl, und die Anwendung wird nicht ausgetauscht.

   Nicht jede Änderung lässt sich so ausrollen. Eine Erweiterung von `@Decimal` (`scale` wird nicht kleiner, und die
   Stellen vor dem Komma, `precision` − `scale`, werden nicht weniger) ist kompatibel; jede andere Änderung von
   `@Decimal` ist inkompatibel, und keine Migrationsstrategie deckt sie ab: Die Schema-App weist sie in Stufe 4 mit
   `SCHEMA_INCOMPATIBLE` ab
   ([SPEC-255](../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
   Nr. 3). Eine größere Höchstlänge (`@Size(max)`) und ihr Wegfall sind kompatibel, eine kleinere oder neue
   Höchstlänge ist inkompatibel; ebenso sind eine kleinere oder entfallene Mindestlänge (`@Size(min)`) und eine weitere
   Kardinalität kompatibel, eine größere oder neue Mindestlänge und eine engere Kardinalität inkompatibel
   (SPEC-255 Nr. 3).

   Der Build klassifiziert die Differenz nicht; Stufe 2 entscheidet nur, ob der Stand früher ist (Stolperstein 6).
   Ob der Build für eine Änderung ein Skript erzeugt, hängt am Skriptgenerator: Erzeugt er es nicht, auch für
   eine kompatible Änderung, meldet er `BLOCKED`, und Stufe 2 endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`. Der
   Befund übernimmt Grund und Diagnosen des Generators und nennt je betroffener Spalte Tabelle, Spalte, Typ und
   Attribut; es entsteht kein Skript, und das Manifest bleibt unverändert
   ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 4; Code:
   [SPEC-120](../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Mit dem
   Generator der Referenzanwendung (d-migrate,
   [Werkzeuge der Referenzanwendung](referenzanwendung-schema-werkzeuge.md), Nr. 2 d)) endet so
   jede Verengung von `@Decimal` (kleinere `scale` oder weniger Stellen vor dem Komma) und jede andere Änderung von
   `precision` oder `scale` sowie jede kleinere oder neue Höchstlänge eines nicht pseudonymisierten Texts. Die
   Erweiterung von `@Decimal` erzeugt er, ebenso eine größere Höchstlänge und den Wegfall von `@Size(max)`; die
   Rücknahme eines solchen Skripts erzeugt er nicht (Stolperstein 6).

6. **Rücknahme.** Eine Rücknahme ist ein eigenes Release, dessen Typmodule den vorigen Stand ergeben
   ([SPEC-271](../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
   Nr. 4). In der Voreinstellung ist sie nicht zugelassen. Zugelassen wird sie im Build dieses Release, nicht im Job:
   Mit `SCHEMA_ALLOW_ROLLBACK` `true` erzeugt Stufe 2 die Differenz zum früheren Stand und trägt `rollbackTo` in das
   Manifest ein ([SPEC-289](../../spec/spezifikation.md#3-defaults-und-konstanten)); ohne den Schalter endet Stufe 2
   vor dem Aufruf des Generators mit `SCHEMA_INCOMPATIBLE`, und ein Image ohne `rollbackTo` weist der Lauf mit demselben
   Code ab. Der Lauf `rollback` braucht dieselbe Berechtigung und dieselben Freigaben wie `migrate` (Stolperstein 8).
   Der Port des Runners kennt kein `undo`
   ([SPEC-281](../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung), Nr. 1), und Flyway
   (Open Source Edition), der Runner der Referenzbestückung, kennt keines; die Rücknahme ist deshalb eine
   Vorwärtskorrektur ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 7): Das
   Image für den Lauf baut der Build aus dem vorigen Stand, und es enthält die Differenz als neues Skript, soweit die
   Schemadatei abweicht; ändert die Rücknahme nur Snapshots, enthält es keines. Enthält die Differenz destruktive
   Operationen, braucht der Build zusätzlich `SCHEMA_ALLOW_DESTRUCTIVE` (der Wert gilt ebenfalls je Release und steht
   im Manifest; ohne ihn endet Stufe 2 mit `SCHEMA_GENERATION_BLOCKED`), und der Lauf braucht die Freigabe eines
   zweiten Principals; `plan` nennt das vorab.

   Ob die Rücknahme eines Skripts später entstehen kann, steht vor dem Ausrollen fest, und der Skriptgenerator meldet
   es: Erzeugt er die Gegenrichtung eines Skripts nicht, führt das Manifest für das Skript je betroffener Spalte einen
   Eintrag `irreversible` mit dem Grund des Generators, Tabelle und Spalte, bei der Spalte eines Attributs mit Typ und
   Attribut, und den weiteren Angaben des Generators
   ([SPEC-278](../../spec/spezifikation.md#3-defaults-und-konstanten), Anm. 4;
   [SPEC-295](../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators), Nr. 3). `plan` nennt das Skript mit
   diesem Eintrag und mit `reversible` `false`
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 2 b)), und der
   Bericht `SchemaMigrationReport` führt die Einträge der angewendeten Skripte (SPEC-257 Nr. 6). Der Generator der
   Referenzanwendung meldet das für jedes Skript, das die Höchstlänge einer Textspalte vergrößert oder entfernt
   (`@Size(max)` größer oder weggefallen): Grund `TEXT_LENGTH_WIDENED` mit der Höchstlänge vorher und nachher
   (`maxLengthBefore`, `maxLengthAfter`; die zweite fehlt bei entfernter Länge), und für jedes Skript, das `precision`
   oder `scale` eines `decimal` erweitert (`@Decimal`): Grund `DECIMAL_WIDENED` mit `precisionBefore`, `scaleBefore`,
   `precisionAfter` und `scaleAfter`. Die Rücknahme verengte die Länge bzw. `precision` oder `scale` wieder, und die
   erzeugt er nicht (SPEC-278 Anm. 4; [Werkzeuge der Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 2
   c) und d)). Wer eine solche Migration ausrollt, liest `plan`
   deshalb vorher: Danach führt kein Weg zurück außer einem Release, das die größere Länge behält.
   `planFullyRollbackable` und ein Rücknahme-Skript des Generators im Manifest ändern daran nichts;
   `planFullyRollbackable` heißt nur, dass die Anweisungen des Skripts transaktional laufen. Ein Release der Rücknahme
   hinter einem Skript mit `irreversible` endet im Build in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`; der
   Befund übernimmt Grund und Diagnosen des Generators und nennt den Eintrag `irreversible` des Skripts, das die
   Rücknahme zurücknähme (mit der Referenzanwendung `TEXT_LENGTH_WIDENED` mit den Höchstlängen bzw. `DECIMAL_WIDENED`
   mit `precision` und `scale`); es entsteht kein Skript, und das Manifest bleibt unverändert
   (SPEC-257 Nr. 7 b)). Mit der Referenzanwendung trifft das auch die Pseudonymisierung eines Attributs mit
   `@Size(max)`: Die Spalte eines pseudonymisierten Attributs hat keine Höchstlänge
   ([SPEC-254](../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)), und der Wechsel entfernt die Länge.
   Eine Rücknahme, die `pseudonymization` ändert, weist die Schema-App ohnehin mit `SCHEMA_INCOMPATIBLE` ab
   ([SPEC-241](../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel),
   Nr. 1; SPEC-257 Nr. 7 i)).

   Die Rücknahme wendet keine Migrationsstrategie an, auch wenn die Typmodule des früheren Stands noch eine deklarieren,
   und legt keinen Migrationslauf an (SPEC-257 Nr. 7 b)). Sie setzt den Stand voraus, den sie zurücknimmt (ebenda,
   Nr. 7 c), d), g), h) und i)):
   - Steht außer dem Skript der Rücknahme ein weiteres aus, etwa weil ein Lauf des zurückzunehmenden Release nicht
     abgeschlossen ist, endet `rollback` vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` und nennt die ausstehenden
     Skripte; der Job schlägt fehl. Abhilfe: zuerst den Stand herstellen, den die Rücknahme zurücknimmt (den Lauf
     `migrate` des zurückzunehmenden Release wiederholen, Stolperstein 4), danach `rollback` erneut starten.
   - Ist das zurückzunehmende Release eines mit Migrationsstrategie und bisher nur mit `phase: expand` gelaufen, steht
     das Skript seiner Phase `contract` aus, und `rollback` endet ebenso; ein `migrate` mit `phase: expand` ändert
     daran nichts. Eine Rücknahme aus dem Stand nach `expand` legt die Spezifikation nicht fest. Der Weg zurück: den
     Migrationslauf bis `COMPLETED` abschließen, den Lauf mit `phase: contract` starten (Stolperstein 5) und danach
     `rollback`. Solange der Migrationslauf nicht abgeschlossen ist, bleibt die Installation im Stand nach `expand`.
   - Verletzt der Bestand eine Bedingung des früheren Stands, die die Schemadatei des früheren Stands nicht selbst als
     Constraint ausdrückt (Wertebereich, Länge eines nicht pseudonymisierten Texts, Länge einer Liste, Kardinalität
     einer Relation, `precision` und `scale` eines `decimal`), zählt die Schema-App das vor jeder Änderung, ohne Werte
     auszulesen; bei einem `decimal` zählt sie die Objekte, deren Wert sich im früheren Stand nicht darstellen lässt.
     `rollback` endet mit `SCHEMA_MIGRATION_BLOCKED`, und der Befund nennt je Fall Typ, Attribut bzw. Relation,
     Bedingung und Anzahl. Abhilfe: den Bestand über die
     Anwendung so ändern, dass er den früheren Stand erfüllt, und `rollback` erneut starten.
   - Verengt der frühere Stand die Länge eines pseudonymisierten Attributs, endet `rollback` stets vor jeder Änderung
     mit `SCHEMA_MIGRATION_BLOCKED` und nennt Typ und Attribut, auch wenn jeder Wert passt: Die Datenbank trägt nur das
     Pseudonym, und für die Prüfung wird kein Klartext zurückgeführt. Eine Abhilfe über den Bestand gibt es nicht; eine
     solche Rücknahme ist nicht möglich, und wer zurück muss, braucht ein Release, das die Länge des aktiven Stands
     behält.
   - Verletzt der Bestand einen Constraint der Schemadatei des früheren Stands (`required`, eindeutiger Index, CHECK
     einer Werteliste), etwa weil Objekte einen Wert eines `ENUM` tragen, den der frühere Stand nicht kennt, scheitert
     das Skript der Rücknahme und ist zurückgerollt; `rollback` endet mit `SCHEMA_MIGRATION_BLOCKED`.
   - Ändert der frühere Stand `pseudonymization` eines Attributs gegenüber dem aktiven Stand, endet `rollback` vor jeder
     Änderung mit `SCHEMA_INCOMPATIBLE`, auch wenn kein Bestand betroffen ist.

   `plan` führt dieselben Prüfungen aus: Bei einem Befund einer Rücknahme endet es wie `rollback`, mit demselben Code
   und demselben Exit-Code, und lässt die Datenbank unverändert
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 2 a)).

   In allen diesen Fällen bleiben Schema, Versionszeichen, Snapshots und Bestand unverändert. Die Rücknahme ändert
   keinen Bestand; eine Bereinigung braucht ein eigenes Release mit Migrationsstrategie
   ([SPEC-255](../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
   Nr. 4).

   In welcher Reihenfolge Anwendung und Schema zurückgenommen werden, wählt der Betreiber; das Framework legt sie nicht
   fest und verweigert nur einer startenden Instanz den Start, deren registrierte Typen nicht zum veröffentlichten
   Stand passen (SPEC-271 Nr. 4 c)).
   - Schema zuerst: Den Lauf `rollback` starten, danach die Anwendung auf das vorige Release setzen. Laufende Instanzen
     übernehmen den Rücknahme-Stand beim Nachladen
     ([SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart), Nr. 3 (d));
     eine Instanz des aktuellen Release, die in dieser Zeit neu startet, startet nicht.
   - Anwendung zuerst: Die Anwendung auf das vorige Release setzen, danach den Lauf `rollback` starten. Pods des
     vorigen Release starten erst, wenn das Versionszeichen zurückgesetzt ist, und werden bis dahin nicht bereit.

   Für Helm gilt dabei:
   - Der Job dieses Beispiels ist nur als Hook `pre-install` und `pre-upgrade` annotiert; `helm rollback` startet ihn
     nicht. Den Lauf `rollback` startet der Betreiber als eigenen Job mit dem Image des Rücknahme-Release und dem
     Argument `rollback`.
   - Mit `--wait` markiert `helm rollback` das Release nach der Beschreibung der Option erst als erfolgreich, wenn die
     Pods bereit sind, und wartet höchstens bis `--timeout`. Wird die Anwendung zuerst zurückgenommen, werden die Pods
     vor der Rücknahme des Schemas nicht bereit; `helm rollback` läuft dann ohne `--wait`, und der Betreiber beobachtet
     die Pods nach dem Lauf `rollback`, bis sie bereit sind.

   Das mitgelieferte Rücknahme-Skript des Generators (`R<n>`) führt die Schema-App nie aus (SPEC-257 Nr. 7 a) und f)).
   Beide Abläufe sind Vorschläge; wer einen übernimmt, erprobt ihn in der eigenen Umgebung.

7. **Rollen und Secrets getrennt.** Die Schema-App hat einen eigenen ServiceAccount und ein eigenes Secret mit den
   Zugangsdaten der DDL-Rolle; ServiceAccount und Secret der Anwendung tragen keine DDL-Rechte. Wer `kubectl` oder Helm
   benutzen darf, um den Job zu starten, trägt damit faktisch die Berechtigung zur Veröffentlichung; der startende
   Principal der Schema-App muss die Berechtigung `schema.publish` besitzen
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 5).

8. **Freigabe durch einen zweiten Principal.** Einen Lauf mit einer destruktiven Operation oder mit einem Wechsel von
   `pseudonymization` gibt ein zweiter Principal vorab mit dem Kommando `approve` der Schema-App frei
   ([SPEC-269](../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle), Nr. 2 e) und
   Nr. 8). Die Art der Freigabe ist `DESTRUCTIVE` (Berechtigung `schema.destructive.approve`) oder `PSEUDONYMIZATION`
   (Berechtigung `schema.pseudonymization.approve`); welche Arten ein Lauf braucht, nennt `plan` unter
   `requiredApprovals`. Eine Freigabe gilt nur für einen Lauf aus einem Image mit gleichem `scriptsManifestSha256` und
   gleichen `snapshotVersions`, also für genau ein Release und eine Phase, bis `SCHEMA_APPROVAL_TTL` nach der Freigabe
   abgelaufen ist (Voreinstellung 24 Stunden, [SPEC-290](../../spec/spezifikation.md#3-defaults-und-konstanten)), und
   genau einmal; ein gescheiterter Lauf verbraucht sie nicht. Wer den Lauf startet, kann ihn nicht selbst freigeben.
   `approve` läuft deshalb vor `helm upgrade`, etwa als eigener Job mit dem Image des Release, den Argumenten
   `approve --kind <Art> --phase <Phase>` (je verlangte Art ein Aufruf), dem Zugang der DDL-Rolle und dem Access Token
   des zweiten Principals (ebenda, Nr. 2 e) und g)). `--phase` ist die Phase des Jobs, den die Freigabe decken soll
   (`schemaApp.phase`); ohne den Parameter gilt `expand` wie bei `migrate`. Eine destruktive Operation liegt meist in
   `contract` (Stolperstein 5): Ein `approve` ohne `--phase contract` legt für sie keine Freigabe an (ebenda,
   Nr. 8 e)). Fehlt die Freigabe, endet der Hook mit `SCHEMA_MIGRATION_BLOCKED` (destruktiv) bzw.
   `SCHEMA_CHANGE_NOT_APPROVED` (Pseudonymisierung), die Datenbank bleibt unverändert, und die Anwendung wird nicht
   ausgetauscht.

9. **Beobachtung.** Den Verlauf zeigen die Logs des Jobs (`kubectl logs job/<release>-schema-app`); das Ergebnis ist der
   Bericht `SchemaMigrationReport` ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
   Nr. 6), den der Betreiber als Nachweis archiviert. Den Stand des Nachladens zeigt die Introspection des Frameworks
   (`SchemaReloadStatus`,
   [SPEC-270](../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart), Nr. 5). Ein Job, den
   die Löschrichtlinie `hook-succeeded` entfernt, hinterlässt keine Logs; wer sie braucht, sichert sie vorher oder wählt
   eine Richtlinie ohne `hook-succeeded`.

10. **Werkzeuge und Lieferkette.** Das Image der Schema-App enthält den Runner und den Treiber des Persistenzprodukts
    als gepinnte Artefakte und die Skripte des Release, aber keinen Skriptgenerator (nach [SPEC-272
    Nr. 1](../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze));
    der Generator erzeugt die Skripte nur im Build, hinter dem Vertrag
    [SPEC-295](../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators). In der Referenzbestückung sind der
    Generator d-migrate, der Runner Flyway Open Source Edition und der Treiber der PostgreSQL-JDBC-Treiber, und der
    Dialekt der Persistenz ist PostgreSQL (SPEC-296), mit Version, Hash bzw. Digest und Lizenz in
    [Werkzeuge der Referenzanwendung](referenzanwendung-schema-werkzeuge.md). Das Image selbst wird
    wie jedes andere per Digest festgelegt. Die Vertrauensgrenze des Erstbezugs und die Hinweise zur Lizenz stehen in
    SPEC-272 und im Dokument zu den Werkzeugen der Referenzanwendung.

    Die Strukturprüfung der Schema-App liest die Struktur über den Port `SchemaStructureReader` (SPEC-297) und
    vergleicht Tabellen, Spalten mit Nullbarkeit, Primärschlüssel, Indizes und CHECKs mit der Datei des Stands
    (SPEC-257 Nr. 4 (d)); mit der Referenzanwendung liest ihn der Leser für PostgreSQL ([Werkzeuge der
    Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 7 f)).

    Wer die Struktur genauer prüfen will, als es die Strukturprüfung der Schema-App tut (etwa die Typen der Spalten),
    kann als eigenen Betreiberschritt `make schema-verify` laufen lassen; das Target gehört zur Referenzanwendung,
    dieses Repository führt es nicht. Der Schritt ist optional und läuft nur, wenn der Generator der Bestückung die
    Fähigkeit `compare` anbietet; dann vergleicht der Generator in einem eigenen Container die Datei des aktiven
    Stands mit der Datenbank ([SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise), Nr. 2;
    SPEC-295 Nr. 2). Ohne `compare` entfällt der Schritt. Er gehört nicht zum Job und ist keine Prüfung des
    Frameworks: Die Prüfung des Frameworks ist die Strukturprüfung der Schema-App (SPEC-257 Nr. 4 (d)), und sie hängt
    nicht am Ergebnis von `make schema-verify`. Gleich ist `PASS`, Abweichungen sind `FAIL` mit
    `SCHEMA_VERSION_MISMATCH` (SPEC-257 Nr. 2). Die Datei des aktiven Stands ist `states/S<n>__<d>.yaml` des Release,
    das aktiv ist, byte-gleich mit dessen `schema.yaml`. Sie liegt nicht im Image der Schema-App; der Betreiber nimmt
    sie als Release-Artefakt mit SHA-256 aus den Artefakten dieses Release (SPEC-257 Nr. 6).

    Der Generator der Referenzanwendung bietet `compare` an: `make schema-verify` ruft dort `schema compare` von
    d-migrate auf ([Werkzeuge der Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 2 g)). `schema
    compare` wertet den CHECK einer `ENUM`-Spalte als gleich, wenn Datei
    und Datenbank denselben Wertevorrat aufzählen, auch wenn die Datei `<spalte> IN ('<wert>', …)` führt und
    PostgreSQL `(<spalte> = ANY (ARRAY['<wert>'::text, …]))` zurückgibt ([Werkzeuge der
    Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 2 g) (b)). Bei passender
    Struktur endet der Schritt deshalb mit `PASS` (Exit 0), auch für einen Stand mit `ENUM`-Spalte, also schon mit dem
    Typ `account` der IAM-Module (Attribut `state`). Jede Zeile mit einer Abweichung ist eine echte Abweichung, auch
    ein CHECK mit anderem Wertevorrat, ein fehlender und ein zusätzlicher CHECK; der Schritt endet dann mit `FAIL`
    (Exit 1, `SCHEMA_VERSION_MISMATCH`). Die CHECKs prüft auch die Strukturprüfung der Schema-App, als Wertemenge
    (SPEC-257 Nr. 2 b) und Nr. 4 (d)).

    ```text
    # Beispiel (Auszug): Ausgabe von make schema-verify der Referenzanwendung bei passender Struktur
    Status: IDENTICAL
    No differences found.
    ```

    Der Schritt läuft mit einer eigenen Rolle, die nur liest: kein Recht, das eine Zeile einer Tabelle lesbar macht,
    kein Schreibrecht auf eine Tabelle, kein `CREATE` auf einem Schema und keine Mitgliedschaft in einer anderen Rolle
    (SPEC-257 Nr. 2 a)); welche Rechte der Generator darüber hinaus braucht, nennt die Bestückung. Für die
    Referenzanwendung hat die Rolle `CONNECT` auf die Datenbank, `USAGE` auf das Schema und an den Tabellen der
    Schemadatei nur `REFERENCES`, ohne `SELECT` und ohne weiteres Recht ([Werkzeuge der
    Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 2 g) (a)). Die Rolle liest damit
    Struktur und Katalog der Tabellen und keine Zeile einer Tabelle und sieht auch jeden CHECK ([Werkzeuge der
    Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 2 g) (b)).
    Die Rechte, die jede Rolle über `PUBLIC` erbt, bleiben bestehen; sie geben kein Recht an einer Tabelle der
    Schemadatei. Eine Rolle
    mit mehr Rechten an diesen Tabellen gibt dem Image des Generators Zugriff auf die Daten der Installation, in der
    Referenzanwendung einem unsignierten Image ([Werkzeuge der
    Referenzanwendung](referenzanwendung-schema-werkzeuge.md) Nr. 4 (a); THR-031 in der Spezifikation).

11. **TLS zur Datenhaltung.** Die Verbindung der Schema-App zur Datenhaltung folgt dem TLS-Profil mit Rückrufprüfung
    in der Voreinstellung
    ([SPEC-267](../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung), Nr. 1 (c) und Nr. 7 a)).
    Stellt der Aussteller des Datenbankzertifikats weder OCSP noch eine Sperrliste bereit (etwa eine interne CA ohne
    Verteilpunkt), läuft die Schema-App nicht, der Job schlägt fehl, und das Framework in der Anwendung startet
    ebenso nicht. Fehlerbild und Abhilfe stehen in [Betrieb der Transportabsicherung](betrieb-transportabsicherung.md),
    Abschnitt 3. Bei der Erstinstallation mit einer solchen Abweichung kann nur der Lauf `migrate` des Anfangsstands
    laufen; `plan`, `rollback` und `approve` enden auf der leeren Datenbank mit Exit 2 (ebenda, Abschnitt 2,
    „Erstinstallation mit Abweichung“).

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
- Vertrag des Skriptgenerators, Bericht und optionale Fähigkeit `compare`:
  [SPEC-295](../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)
- Werkzeuge, Pins und Grenzen der Referenzbestückung (Generator, Runner, `make schema-verify`):
  [SPEC-282](../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette)
- Fehlercodes, etwa `SCHEMA_GENERATION_BLOCKED` und `SCHEMA_INCOMPATIBLE`:
  [SPEC-120](../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)
- Kompatibilität und Migrationsstrategie:
  [SPEC-255](../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
- Persistenzschema, Migrationsablauf, Rollen und Nachweise:
  [SPEC-256](../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
  [SPEC-257](../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)
- Rollen und Freigaben: [SPEC-202](../../spec/spezifikation.md#spec-202--rollen-und-freigaben)
- Szenarien, die die Reihenfolge im Deployment prüfen:
  [SPEC-258](../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)

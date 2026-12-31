# Audit betreiben: Schlüssel, Prüfpunkte, Prüfung, Aufbewahrung, Lesen

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Betreiber der Installation und, für das [Lesen](#das-audit-eines-mandanten-lesen), für Prüfende
eines Mandanten und den Entwickler/Integrator. Jeder Mandant führt eine eigene Audit-Kette, dazu gibt es die Kette der
Installation. Gegen Veränderung geschützt sind die Ereignisse erst durch **signierte Prüfpunkte**, und die Schlüssel
dafür verantwortet der Betreiber.

## Die Signaturschlüssel anlegen und wechseln

**Anlass:** mit der Anlage **jedes Mandanten** und für die Installation; bei jeder Rotation, jedem Widerruf, jeder
Kompromittierung.

**Voraussetzungen:** `AuditKeyProvider` ist angebunden (Pflichtport; ohne ihn scheitert die Initialisierung mit
`PORT_NOT_CONFIGURED`). Die privaten Schlüssel liegen außerhalb der Datenhaltung und sind deren Administrator entzogen.

**Schritte** (in Ihrer Schlüsselverwaltung; das Framework erzeugt und speichert keinen Schlüssel):

1. Legen Sie je Mandant ein eigenes Schlüsselpaar an (`ED25519` oder `ECDSA_P256`) mit `keyId`, öffentlichem
   Schlüssel und Beginn der Gültigkeit, wahlweise Ende. Zwei Mandanten teilen kein Schlüsselpaar; die Schlüssel der
   Installation sind eigene.
2. **Rotieren:** Führen Sie den neuen Schlüssel neben dem alten; er gilt ab dem nächsten Prüfpunkt. Signiert wird mit
   dem gültigen Schlüssel mit dem spätesten Beginn.
3. **Widerrufen:** Setzen Sie `revokedAt`. Der Schlüssel signiert nicht mehr; seine früheren Prüfpunkte bleiben gültig.
4. **Kompromittierung melden:** Setzen Sie `compromisedFrom` und stellen Sie einen neuen Schlüssel bereit. Das
   Framework erzeugt unverzüglich einen Prüfpunkt damit. Die Ereignisse zwischen dem letzten Prüfpunkt vor
   `compromisedFrom` und dem neuen gelten als nicht geschützt.
5. Bewahren Sie die öffentlichen Schlüssel aller `keyId` bis zum Ablauf der Aufbewahrung der betroffenen Ereignisse.

**Erfolg:** Es entsteht ein Prüfpunkt ([überwachen](#die-prüfpunkte-überwachen)); die Prüfung meldet keinen Befund
`MANIPULATION`.

**Wenn es scheitert:** Fehlt ein gültiger Schlüssel, laufen die Audit-Einträge weiter, die Signatur wird alle
`AUDIT_CHECKPOINT_RETRY` (60 s) wiederholt, und die Prüfung weist das Fenster als `CHECKPOINT_OVERDUE` aus.

**Grenzen:** Wer Datenhaltung, Schlüssel und Prüfung zugleich beherrscht, kann Kette und Prüfpunkte neu berechnen.
Bestand und Verwahrung der Schlüssel sind Ihre Pflicht: Die Prüfung verifiziert allein mit dem Bestand des
Mandanten, und ein Schlüssel, den jemand dort ablegt, gilt für sie. Das Framework prüft nicht, von wem er stammt;
legen Sie Schlüssel nur selbst an, und halten Sie fest, welche `keyId` Sie angelegt haben.

## Die Prüfpunkte überwachen

**Anlass:** dauerhaft, ab dem ersten Mandanten.

**Voraussetzungen:** ein [Observability-Adapter](komposition.md#telemetrie-und-protokoll-anbinden). Ohne ihn entfallen
die Metriken; dann steht jeder Prüfpunkt als Logeintrag `INFO` mit `tenant_id` (für die Installation `scope` gleich
`installation`) und `sequence` im Protokoll (`System.Logger`), und jeder gescheiterte Versuch der Signatur als `WARN`.

**Schritte:**

1. Alarmieren Sie ohne Adapter auf den `WARN` der Signatur und auf das Ausbleiben des `INFO` je Intervall. Alarmieren
   Sie sonst, wenn `blf.audit.checkpoint.age` (Sekunden seit dem jüngsten Prüfpunkt; Attribut `tenant_id`, für die
   Installation `scope` = `installation`) das Intervall `AUDIT_CHAIN_SIGNING_INTERVAL` überschreitet (Voreinstellung
   24 h, höchstens 24 h; ein größerer Wert ist `AUDIT_CONFIGURATION_INVALID`).
2. Halten Sie je Mandant und für die Installation die letzte Nummer aus `blf.audit.checkpoint` bzw. dem Logeintrag
   (Attribut `sequence`) **außerhalb der Datenhaltung** fest. Sie brauchen sie bei der Prüfung und beim
   [Restore](betrieb-restore.md#datenhaltung-wiederherstellen).

**Erfolg:** Das Alter bleibt unter dem Intervall, und die Nummer steigt.

**Wenn es scheitert:** Prüfen Sie Schlüssel und Erreichbarkeit der Schlüsselverwaltung. Auch ein Mandant ohne
angelegten Schlüssel zeigt sich so.

**Grenzen:** Für einen gelöschten Mandanten gibt es keine regelmäßigen Prüfpunkte und diese Alters-Metrik mehr.
Mit Adapter gehen Metrik und Logeintrag über denselben begrenzten Puffer; ist der Empfänger nicht erreichbar und der
Puffer voll, entfallen die Meldung jedes Prüfpunkts, die des Signaturausfalls und das Alter zugleich. Alarmieren Sie
deshalb auch darauf, dass die Metrik ausbleibt.

## Die Audit-Kette prüfen

**Anlass:** regelmäßig nach Ihrem Plan, nach jedem Restore und bei jedem Verdacht. Das Framework startet die Prüfung
selbst nach einem Lauf des [Aufbewahrungsverfahrens](#das-aufbewahrungsverfahren-ausführen) und beim Initialisieren mit
Restore-Angabe.

**Voraussetzungen:** die öffentlichen Schlüssel des Mandanten; die letzte bekannte Prüfpunktnummer; der
[Auslöser ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern).

**Schritte:**

1. Rufen Sie je Mandant `AuditVerifier.verifyChain(tenantId, lastKnownSequence)` auf, für die Installation
   `verifyInstallationChain(lastKnownSequence)`. Auch gesperrte und gelöschte Mandanten sind zulässig.
2. Lesen Sie `result`, `findings` und `unprotectedFromAuditId` (ab hier sind Ereignisse noch durch keinen Prüfpunkt
   geschützt).

**Erfolg:** `result` ist `OK`, oder es gibt allein Befunde der Schwere `NOTICE`.

**Wenn es scheitert:**

- Ein Befund `MANIPULATION` heißt, dass Ereignisse oder Prüfpunkte nicht zueinander passen
  ([Befunde](#nachschlagen-befunde-der-prüfung)). Wie Sie darauf reagieren, regelt Ihr Betrieb.
- `result` `NOT_EXECUTED`: Die Prüfung lief nicht, weil die Datenhaltung nicht lesbar ist oder der Schlüsselbestand
  nicht geladen wurde. Beheben Sie das und prüfen Sie erneut; es ist kein bestandenes Ergebnis.
- `TENANT_UNKNOWN` (nie angelegter Mandant), `NOT_INITIALIZED`, `PERSISTENCE_UNAVAILABLE`.

**Grenzen:** Ohne `lastKnownSequence` bleibt das Löschen des jüngsten Prüfpunkts samt der Ereignisse danach
unerkannt.

## Das Aufbewahrungsverfahren ausführen

**Anlass:** **regelmäßig.** Das Framework plant keinen Lauf: Nur in Ihrem Aufruf werden Ereignisse ins Archiv überführt
und abgelaufene entfernt.

**Voraussetzungen:** Der [Auslöser ist abgesichert](betrieb-restore.md#auslöser-des-betreibers-absichern); der
Signaturschlüssel ist erreichbar. Zum Entfernen aus dem Archiv muss die
[Aufbewahrungsfrist](#die-aufbewahrungsfrist-benennen) benannt sein.

**Schritte:**

1. Rufen Sie je Mandant `AuditRetention.run(tenantId)` auf, auch für gesperrte und gelöschte Mandanten, und für die
   Installation `runInstallation()`.
2. Lesen Sie den Bericht: `archived` und `removed` (Zahl der überführten und entfernten Ereignisse), `finding` und
   `verification`, das Ergebnis der Prüfung nach dem Lauf ([Befunde](#nachschlagen-befunde-der-prüfung)).

**Erfolg:** Kein `finding`, und `verification` ist weder `NOT_EXECUTED` noch enthält sie einen Befund `MANIPULATION`.
`verification` fehlt, wenn nichts
festgeschrieben wurde oder die gesamte Kette eines gelöschten Mandanten entfernt ist. Das Entfernen einer solchen Kette
steht als `AUDIT_CHAIN_REMOVED` im Audit der Installation; ohne diesen Eintrag entfernt der Lauf nichts.

**Wenn es scheitert:**

- `finding` `CHECKPOINT_SIGNING_UNAVAILABLE`: Der Prüfpunkt ließ sich nicht signieren, und der Lauf entfernt nichts.
  Stellen Sie den Schlüssel bereit und rufen Sie erneut auf.
- `INSTALLATION_CONFIGURATION_INVALID`: Zum Entfernen der Kette eines gelöschten Mandanten fehlt `INSTALLATION_ID`.
- `TENANT_UNKNOWN`, `NOT_INITIALIZED`, `PERSISTENCE_UNAVAILABLE`.

**Grenzen:** Die Prüfpunkte im Abstand `AUDIT_CHAIN_SIGNING_INTERVAL` erzeugt ein Worker des Frameworks von selbst;
für sie brauchen Sie keinen Aufruf. Für gelöschte Mandanten entstehen im Intervall keine mehr; Ihre Läufe erzeugen
weiter welche.

## Die Aufbewahrungsfrist benennen

**Anlass:** vor dem produktiven Betrieb. **Ohne benannte Frist entfernt das Framework nichts aus dem Archiv:** Es wächst
unbegrenzt, und auch die Schlüssel gelöschter Mandanten bleiben dauerhaft.

**Voraussetzungen:** Ihre regulatorische Frist ist geklärt.

**Schritte:**

1. Setzen Sie `AUDIT_ARCHIVE_RETENTION` je Installation. Die Frist rechnet ab Erfassung des Ereignisses, gilt für alle
   Mandanten und die Installation und ist mindestens `AUDIT_ONLINE_RETENTION`.
2. Soll ein Ereignis länger im Online-Speicher bleiben, verlängern Sie `AUDIT_ONLINE_RETENTION` (Voreinstellung
   12 Monate). Kürzer als 12 Monate geht nicht.
3. Initialisieren Sie.

**Erfolg:** Bei jedem [Aufruf des Aufbewahrungsverfahrens](#das-aufbewahrungsverfahren-ausführen) wandern Ereignisse
nach der Online-Frist unverändert ins Archiv; nach Ablauf der Archivfrist entfernt es sie als zusammenhängenden Anfang
der Kette, mit Audit `AUDIT_RETENTION` und neuem Prüfpunkt.

**Wenn es scheitert:** `AUDIT_CONFIGURATION_INVALID` (Frist unter der Online-Frist, oder Online-Frist unter 12 Monaten);
die bisherige Konfiguration bleibt.

**Grenzen:** Jede andere Änderung oder Entfernung eines Ereignisses wird mit `AUDIT_EVENT_IMMUTABLE` abgewiesen.

## Das Audit eines Mandanten lesen

**Anlass:** Sie wollen nachvollziehen, wer was wann getan hat.

**Voraussetzungen:** `audit.read`, mandantenweit. Sie gilt für jedes Ereignis der Kette, auch zu Objekten, die Sie
nicht lesen dürfen. Der Port ist `AuditQueryPort`.

**Schritte:**

1. Rufen Sie `list` mit dem Sicherheitskontext auf, wahlweise mit `cursor` und `limit` (Voreinstellung 100, höchstens
   1000).
2. Lesen Sie die Einträge in der Reihenfolge der Kette, aus Online-Speicher und Archiv. Je Eintrag stehen das Ereignis
   (`event`) und `restricted`.
3. Solange `nextCursor` steht, rufen Sie die nächste Seite damit auf.

**Erfolg:** Die Ereignisse des Mandanten, ohne die schon entfernten. Ein Ereignis nennt Kennungen und codierte
Angaben, keine Attributwerte; bei Änderungen nennt es auch
[die ausgewerteten Regelstände](regelpakete.md#nachvollziehen-welche-regeln-eine-änderung-ausgewertet-hat). Auch eine
von einer Validierung abgewiesene Änderung steht im Audit. Bei Prozessbefehlen führt `evaluations` die Ergebnisse
der vorangegangenen Regelschritte des gewählten Wegs auf. Die `decisionId` im Audit bezeichnet die Entscheidung
der für den Befehl maßgeblichen Auswertung. Die Prozessansicht zeigt keine Regelergebnisse. Bei einem Regelschritt ohne
Treffer bleibt `matchedRuleIds` leer. Das gilt auch bei einem im Zweifel festgehaltenen Ergebnis. Dort fehlt
zusätzlich die `decisionId`.

Bei `PROCESS_STEP_SELECTION` bedeutet `basisReason = REVOKED_IN_DOUBT`, dass die Instanz den Weg zu einem
möglichen Entzug auf dem Ereignisstand (`candidate = O`) gewählt oder den Entzug ausgeführt hat. Der Grund
hat Vorrang vor allen anderen Auswahlgründen. Ein Eintrag mit `branchStepId` belegt den Wegwechsel.
Prüfen Sie danach den Status der [Prozessinstanz](auftraege-und-warteschlangen.md#prozessinstanzen) und die
Änderung der Zuweisung oder Beziehung. Ein Warteschritt kann noch ausstehen. `followUpInstanceId` nennt die
Folgeinstanz im Eintrag ihrer Anlage.

`basisReason = REJECTED_FALLBACK` bezeichnet die Fortsetzung mit dem Ereignisstand. `rejectedCode` nennt den
Fehler am gesperrten Stand oder, wenn bereits der Ereignisstand gewählt war, dessen Fehler. Liest der Schritt
eine zuvor ausgelassene Angabe und setzt deshalb auf dem Ereignisstand fort, fehlt der Code.
`omitted = true` kennzeichnet einen ausgelassenen Befehl. Nach einem Wegwechsel kann es auch bei
`RETURN_LIMIT` stehen. Dann wirkt noch die Sperre des verlassenen Zweigs. Die Auswahl nennt weder
Attribut noch Wert. Ermitteln Sie den Befehl über die Schrittkennung in der gebundenen Prozessdefinition
und prüfen Sie, ob Sie etwas von Hand nachtragen müssen.

Prüft das Framework eine Änderung auf eigene Vorteile, nennt das Ereignis auch das dabei angewandte Modell und
die in der Vorschau ausgewerteten Regeln berechneter Attribute. Bei einer Abweisung sehen Sie die bis dahin
ausgewerteten Stände. Das gilt auch bei einem Abbruch der Vorschau. Beim Beenden einer Zuweisung und beim
Zurückschreiben berechneter Werte finden Sie das angewandte Modell ebenfalls. Ein eigener Wächter kann diese
Angabe weglassen.

**Wenn es scheitert:** `ACCESS_DENIED`; `SCHEMA_VALIDATION_FAILED` (`limit` außerhalb des Bereichs oder ein `cursor`,
den die Kette nicht führt); `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`, `TENANT_UNKNOWN`, `TENANT_SUSPENDED`;
`POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`; `NOT_INITIALIZED`, `PERSISTENCE_UNAVAILABLE`.

**Grenzen:**

- Filter gibt es nicht. Das Audit der Installation liest kein Port für Principals.
- Gründe und Daten des Lebenszyklus (`fromReason`, `toReason`, `returnDate`, `entryDate`, `exitDate`, `rejoinDate`)
  stehen nur, wenn die Policy Ihnen das Lesen des jeweiligen Attributs an der Identität erlaubt. Sonst fehlen sie, und
  `restricted` ist gesetzt. Ein so gekürzter Eintrag lässt sich nicht gegen seinen `eventHash` nachrechnen; dafür
  [prüfen Sie die Kette](#die-audit-kette-prüfen).
- Wer `audit.read` hat, erfährt Kennungen, Aktionen und Principals auch zu Objekten, die er nicht lesen darf; auch
  Abweisungscodes und der Auslöser eines Übergangs lassen auf Grund und Daten schließen. **Das Lesen selbst wird nicht
  auditiert.** Vergeben Sie die Berechtigung nur, wo das vertretbar ist.

## Nachschlagen: Befunde der Prüfung

Die Installationsprüfung meldet auch Ereignisse, Prüfpunkte und belegte Kettenköpfe ohne Mandantensatz. Ein
gelöschter Mandant mit vorhandenem Satz bleibt zugeordnet. Fehlt im Befund `TENANT_RECORD_MISSING` die `tenantId`,
ist die gespeicherte Kennung ungültig. Suchen Sie sie mit Leserecht direkt in den Audit-Tabellen. Beim Restore
finden Sie die Kennung im Prüfergebnis. Das Protokoll lässt sie aus.


| Befund | Schwere | Bedeutung |
|---|---|---|
| `HASH_MISMATCH` | `MANIPULATION` | Inhalt eines Ereignisses passt nicht zu seinem Hash |
| `CHAIN_BROKEN` | `MANIPULATION` | ein Ereignis wurde entfernt oder eingefügt |
| `TENANT_RECORD_MISSING` | `MANIPULATION` | Audit-Daten liegen unter einer Kennung ohne Mandantensatz. Prüfen Sie die Herkunft der Daten und ob jemand den Mandantensatz entfernt hat. |
| `CHECKPOINT_HEAD_MISMATCH` | `MANIPULATION` | Prüfpunkt passt nicht zur Kette |
| `CHECKPOINT_SIGNATURE_INVALID` | `MANIPULATION` | Signatur ungültig |
| `CHECKPOINT_KEY_UNKNOWN` | `MANIPULATION` | Schlüssel des Prüfpunkts fehlt im Bestand des Mandanten |
| `CHECKPOINT_SEQUENCE_GAP` | `MANIPULATION` | Lücke in den Nummern ohne Ausweis durch einen Restore |
| `CHECKPOINT_NEWEST_MISSING` | `MANIPULATION` | die bekannte Nummer ist größer als die jüngste vorhandene |
| `RESTORE_GAP` | `NOTICE` | beim Restore ausgewiesene Lücke |
| `CHECKPOINT_OVERDUE` | `NOTICE` | Abstand zweier Prüfpunkte über dem Intervall |
| `KEY_COMPROMISED_WINDOW` | `NOTICE` | Prüfpunkte eines als kompromittiert gemeldeten Schlüssels |

Bei `CHAIN_BROKEN` prüfen Sie auch, ob eine Zeile eine fremde Installationskennung trägt oder an Position 0 oder
davor steht. Eine eingefügte Zeile bleibt gespeichert. Jede Prüfung meldet sie, bis der Betreiber sie bereinigt hat.

Weiterlesen: [Betreiber-Eingaben und Restore](betrieb-restore.md), [Mandanten verwalten](mandanten-verwalten.md).

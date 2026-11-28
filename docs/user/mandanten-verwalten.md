# Mandanten verwalten: anlegen, sperren, aufheben und löschen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation, der Mandanten einrichtet und entfernt, und für den
Entwickler/Integrator, der die Verwaltung in seine Komposition einbindet
([Eine Anwendung aus dem Framework zusammensetzen](komposition.md#4-mehrere-mandanten-in-einer-installation)).

## 1. Was ein Mandant ist und wer ihn verwaltet

Eine Installation bedient mehrere Mandanten in einer gemeinsamen Datenhaltung. Ein Mandant ist ein Datenraum: Seine
Objekte, Relationen, Ereignisse, Aufträge, sein Audit, seine Schlüssel und seine Regelpakete gehören nur ihm. Der
Mandant ist selbst ein Objekt der Installation. Die Verwaltung ist eine Funktion des Frameworks: Sie ist ein
berechtigter, auditierter Anwendungsfall der IAM-Module, kein Eingriff in die Datenbank.

Die **Berechtigung zur Verwaltung der Mandanten** ist von jeder Berechtigung auf die Daten eines Mandanten getrennt:

- Wer Mandanten verwaltet, liest und ändert dadurch keine Daten eines Mandanten.
- Wer Daten eines Mandanten liest oder ändert, verwaltet dadurch keine Mandanten.
- Einen Aufrufer mit Datenzugriff über alle Mandanten gibt es nicht. Wer beides braucht, bekommt beide Berechtigungen
  getrennt und im Mandantenkontext, den er jeweils nennt.

Neben ihr gibt es **eine zweite Berechtigung, die im Mandantenkontext gilt**: Mit ihr sperrt ein Principal den
**eigenen** Mandanten (Abschnitt 4). Sie erlaubt nur diesen einen Übergang und nur im Mandanten des Kontexts. Alle
anderen Übergänge bleiben bei der Berechtigung zur Verwaltung: anlegen, aufheben, zur Löschung vormerken, die
Vormerkung zurücknehmen und löschen. Ein Mandant teilt die zweite Berechtigung mit seiner Policy zu; ohne Zuteilung
hat sie niemand (Deny-by-default).

Die beiden Berechtigungen heißen `tenant.manage` (Verwaltung der Installation) und `tenant.suspend-own` (Sperren des
eigenen Mandanten). Über `tenant.manage` entscheidet mit der ausgelieferten Policy allein das **Berechtigungsmodell der
Installation**; ohne aktives Modell ist die Verwaltung verweigert ([das erste
Modell](autorisierung-einrichten.md#32-das-erste-modell)). Setzen Sie dafür auch `INSTALLATION_ID`
([Betreiber-Eingaben](betrieb-restore.md#1-was-sie-als-betreiber-festlegen)).

## 2. Der Mandantenkontext im Aufruf

Jeder Aufruf eines Ports nennt den Mandanten, in dessen Namen er läuft. Aus der Sicht des Aufrufers heißt das:

- Alles, was Sie lesen, ändern oder auslösen, geschieht im Mandanten Ihres Kontexts. Ein Objekt eines anderen
  Mandanten verhält sich wie ein nicht vorhandenes: derselbe Fehler, kein Hinweis auf seine Existenz.
- Wie der Mandant in den Aufruf kommt, hängt vom Transport ab, den Ihr Driving Adapter anbietet: Der OIDC-Adapter des
  Frameworks kann einen Claim des Tokens lesen, den die Konfiguration benennt; ein anderer Adapter nimmt ihn etwa aus
  dem Pfad oder einem Header. Fragen Sie den Entwickler/Integrator, welche Quelle Ihre Installation verwendet.
- Fehlt der Kontext oder ist er mehrdeutig, weist das Framework den Aufruf vor jedem Zugriff ab. Es liest und ändert
  dabei nichts.

## 3. Einen Mandanten anlegen

Ein neuer Mandant braucht keine Änderung am Schema, kein Release und keinen Neustart: Er ist eine neue Zeile in
der gemeinsamen Datenhaltung, kein neuer Datenraum im Sinn einer Datenbank.

1. Rufen Sie den Anwendungsfall zum Anlegen mit der Berechtigung zur Verwaltung auf. Nennen Sie die Kennung des
   Mandanten, die Sie vergeben (Platzhalter in den Beispielen: `tenant-a`). Mehr nimmt das Anlegen nicht entgegen.
2. Der Mandant ist danach aktiv, und das Framework erzeugt sein Audit-Ereignis. Für ihn beginnen eine eigene
   Audit-Kette mit eigener Absicherung, signiert mit einem eigenen Schlüssel, und ein eigener Schlüsselsatz für die
   Pseudonymisierung mit eigenem Tresor.
3. Richten Sie die Konfiguration des Mandanten ein: Freigabeschlüssel, Berechtigungsmodell, Regelpakete, Zielsysteme
   und Quellen. Er verwendet den Typbestand der Installation; ein eigener Typbestand je Mandant ist nicht möglich.
4. Richten Sie in Ihrem Driving Adapter ein, wie der Mandant eines Aufrufs bestimmt wird, etwa den Wert des Claims,
   der seine Kennung trägt.
5. Das Framework vergibt beim Anlegen keine Berechtigung an einen Principal des Mandanten. Aktivieren Sie das erste
   Berechtigungsmodell (oder richten Sie Ihre eigene Policy ein); darin teilen Sie auch die Berechtigung zum Sperren
   des eigenen Mandanten zu (Abschnitt 4).
6. Legen Sie die ersten Identitäten an und ordnen Sie Principals zu ([Start eines
   Mandanten](autorisierung-einrichten.md#21-start-eines-mandanten)). Für die Governance brauchen Sie mindestens drei
   Personen ([Rollen anlegen](zugriffe-verwalten.md#22-änderungen-brauchen-eine-freigabe)).

Legen Sie einen Mandanten mit einer Kennung an, die es schon gibt oder je gab, weist das Framework den Aufruf ab. Der
Mandant bleibt unverändert.

## 4. Einen Mandanten sperren und aufheben

Sperren Sie einen Mandanten, wenn sein Betrieb ruhen soll, etwa bei einem Sicherheitsvorfall oder einer Vertragspause.
Es gibt zwei Wege:

- **Der Installationsverwalter** sperrt jeden Mandanten. Er ruft den Anwendungsfall zum Sperren mit der Berechtigung
  zur Verwaltung auf, ohne Mandantenkontext.
- **Der Mandanten-Admin sperrt den eigenen Mandanten.** Ein Principal, dem die Policy des Mandanten die Berechtigung
  zum Sperren des eigenen Mandanten zuteilt, ruft denselben Anwendungsfall im Kontext seines Mandanten auf. Einen
  anderen Mandanten kann er so nicht sperren. Das Audit des Mandanten trägt ihn als auslösenden Principal.

Der weitere Ablauf ist für beide Wege gleich:

1. Rufen Sie den Anwendungsfall zum Sperren auf, wie oben beschrieben.
2. Danach weist das Framework jeden Aufruf in den Mandanten mit `TENANT_SUSPENDED` ab (Abschnitt 7). Die
   Abweisung geschieht vor jedem Zugriff, und der Aufruf ändert nichts. Die Daten des Mandanten bleiben erhalten.
3. Die übrigen Mandanten laufen unverändert weiter; die Sperre betrifft nur den einen Mandanten.
4. Zum Aufheben rufen Sie den Anwendungsfall zum Aufheben mit der Berechtigung zur Verwaltung auf. Der Mandant ist
   wieder aktiv, und seine Daten stehen wieder zur Verfügung.

**Aufheben kann der Mandanten-Admin nicht.** Ein gesperrter Mandant weist alle Aufrufe in ihm ab, auch den des
Mandanten-Admins, der ihn gesperrt hat, und die zweite Berechtigung deckt nur das Sperren. Wer seinen Mandanten sperrt,
braucht den Installationsverwalter, um ihn wieder zu öffnen; sprechen Sie diesen Weg ab, bevor Sie die Berechtigung
zuteilen.

Sperren und Aufheben sind auditierte Vorgänge und tragen den auslösenden Principal.

## 5. Einen Mandanten löschen: mit Frist

Das Löschen eines Mandanten folgt demselben Muster wie die Löschfrist der Identität: Es ist ein Vormerken mit Frist,
kein sofortiges Entfernen.

1. Rufen Sie den Anwendungsfall zum Löschen mit der Berechtigung zur Verwaltung auf. Der Mandant wird gesperrt (wie in
   Abschnitt 4) und für die Löschung vorgemerkt; die Frist beginnt.
2. Während der Frist bleiben alle Daten des Mandanten erhalten. Wollen Sie den Mandanten behalten, heben Sie die
   Vormerkung vor Ablauf der Frist auf: Die Frist bricht ab, und der Mandant ist wieder aktiv.
3. Mit dem Ablauf der Frist löscht das Framework den Mandanten und seine Daten. Der Übergang ist zeitgesteuert,
   idempotent und auditiert; ein Übergang, der während eines Ausfalls fällig wurde, wird nach dem Wiederanlauf
   nachgeholt. Als Auslöser des Fristablaufs erscheint „System“.
4. Nach dem Löschen sind die Daten des Mandanten nicht mehr vorhanden, und Aufrufe in ihm werden abgewiesen. Der
   Mandant bleibt als gelöschter Eintrag bestehen; seine Kennung wird nie wieder vergeben. Seine Audit-Ereignisse und
   ihre Absicherung bleiben bis zum Ablauf der Aufbewahrung (Abschnitt 5.1).

Die Dauer der Frist ist ein Konfigurationswert der Installation (`TENANT_DELETION_PERIOD`): ganze Tage, mindestens
einer, in der Voreinstellung 30 Tage. Ein kürzerer oder ungültiger Wert wird abgewiesen, und der bisherige bleibt
wirksam. Löschen Sie nie Zeilen eines Mandanten direkt in der Datenbank: Das umgeht Frist, Audit und
Löschprotokoll und kann die Audit-Kette des Mandanten brechen.

Das Löschen eines einzelnen Objekts oder einer Identität innerhalb eines Mandanten ist ein anderer Vorgang, den die
Anwendungsfälle des Mandanten regeln, nicht diese Anleitung.

### 5.1 Was mit den Schlüsseln geschieht

Die Schlüssel eines Mandanten enden nicht alle zugleich:

| Schlüssel | Beim Löschen |
|---|---|
| Schlüsselsatz der Pseudonymisierung und Schlüssel des Tresors | vernichten Sie nach dem Löschen des Mandanten; die Pseudonyme des Mandanten sind danach nicht mehr zuzuordnen |
| Schlüssel des `LookupKeyProvider` (Principal-Zuordnung, Quellen, Ausnehmungen) | vernichten Sie nach dem Löschen des Mandanten |
| Schlüssel, der die Absicherung der Audit-Kette signiert, und der Schlüssel, der sie prüft | bleiben erhalten, bis die Aufbewahrung der Audit-Ereignisse des Mandanten abgelaufen ist; vernichten Sie sie nicht früher |

Der Grund für die Ausnahme: Die Audit-Ereignisse und ihre Absicherung bleiben bis zum Ablauf der Aufbewahrung, und ihre
Echtheit lässt sich nur mit dem Schlüssel der Absicherung nachweisen. Ist keine Frist für die Aufbewahrung benannt,
läuft sie nicht ab, und der Schlüssel bleibt dauerhaft erhalten. Ist er früher vernichtet, bleibt die Kette lesbar,
aber ihre Prüfung ist nicht mehr möglich. Die Schlüssel eines Mandanten gehören nur ihm; der Schlüssel eines anderen
Mandanten ersetzt ihn nicht. Verwahren Sie den Schlüssel der Absicherung dort, wo Sie Ihre
übrigen Schlüssel halten, getrennt von der Datenhaltung des Audits, und nehmen Sie ihn in Ihre Sicherung auf.

## 6. Was Sie nicht tun können

Diese Wege gibt es nicht; planen Sie sie nicht ein:

- ein Objekt von einem Mandanten in einen anderen verschieben,
- eine Abfrage, Auswertung oder Relation über mehrere Mandanten,
- einen Benutzer mit Datenzugriff über alle Mandanten,
- einen eigenen Typbestand oder ein eigenes Schema je Mandant,
- einen einzelnen Mandanten getrennt wiederherstellen: Ein [Restore](betrieb-restore.md#3-wiederherstellen) betrifft
  die ganze Installation.

Brauchen Sie eine dieser Möglichkeiten, ist sie mit einer eigenen Installation zu lösen oder gehört nicht in dieses
Framework.

## 7. Fehlerbilder

Die Tabelle nennt den Code je Fehlerbild.

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| Der Aufruf wird mit `TENANT_CONTEXT_MISSING` abgewiesen | Der Driving Adapter hat keinen Mandanten gesetzt | Quelle des Kontexts im Driving Adapter prüfen (etwa Claim im Token) |
| Der Aufruf wird mit `TENANT_CONTEXT_AMBIGUOUS` abgewiesen | Zwei Quellen nennen verschiedene Mandanten (etwa Token und Pfad) | Eine Quelle festlegen oder beide angleichen; den Aufruf wiederholen |
| Der Aufruf wird mit `TENANT_SUSPENDED` abgewiesen | Der Mandant ist gesperrt oder für die Löschung vorgemerkt | Den Mandanten aufheben (Abschnitt 4) oder die Vormerkung vor Ablauf der Frist aufheben (Abschnitt 5) |
| Ein Objekt wird als nicht vorhanden gemeldet, das es gibt | Es gehört zu einem anderen Mandanten als dem Ihres Kontexts | Mandantenkontext des Aufrufs prüfen; ein Objekt eines anderen Mandanten ist nie sichtbar |
| Das Anlegen eines Mandanten wird mit `TENANT_ALREADY_EXISTS` oder `TENANT_ID_INVALID` abgewiesen | Die Kennung gibt es schon, gab es schon (auch gelöscht) oder ist ungültig | andere, gültige Kennung wählen |
| Ein Verwaltungsaufruf wird mit Zugriff verweigert abgewiesen | Dem Principal fehlt die Berechtigung zur Verwaltung, oder der Aufruf trägt einen Mandantenkontext (außer beim Sperren des eigenen Mandanten) | Berechtigung vergeben; sie ist von der Berechtigung auf Daten getrennt |
| Der Mandanten-Admin kann den eigenen Mandanten nicht sperren; der Aufruf wird mit Zugriff verweigert abgewiesen | Die Policy des Mandanten teilt ihm die Berechtigung zum Sperren nicht zu | Die Policy des Mandanten um die Berechtigung ergänzen (Abschnitt 3, Schritt 5) |
| Jede Verwaltung eines Mandanten wird verweigert | Kein Berechtigungsmodell der Installation ist aktiv | Ein freigegebenes Modell der Installation aktivieren (Abschnitt 1) |
| Der Mandanten-Admin kann den Mandanten nach dem Sperren nicht aufheben; der Aufruf wird mit `TENANT_SUSPENDED` abgewiesen | Ein gesperrter Mandant weist alle Aufrufe in ihm ab; Aufheben gehört zur Berechtigung zur Verwaltung | Der Installationsverwalter hebt die Sperre auf (Abschnitt 4) |
| Sperren oder Aufheben wird mit `TENANT_TRANSITION_INVALID` abgewiesen | Der Übergang passt nicht zum Zustand: etwa Sperren eines bereits gesperrten Mandanten oder Aufheben eines aktiven | Zustand des Mandanten prüfen; nur den passenden Übergang aufrufen |
| Die Prüfung der Audit-Kette eines gelöschten Mandanten ist nicht mehr möglich | Der Schlüssel der Absicherung wurde vor Ablauf der Aufbewahrung vernichtet | Schlüssel aus Ihrer Sicherung zurückspielen; ohne ihn bleibt die Kette nicht prüfbar (Abschnitt 5.1) |

## 8. Weiterlesen

- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md#4-mehrere-mandanten-in-einer-installation): der
  Mandantenkontext am Driving Adapter und die Prüfung der Trennung.
- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md#6-den-mandantenkontext-einhalten): was ein Adapter
  zur Trennung der Mandanten zusichert.

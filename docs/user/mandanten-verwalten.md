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

Wie Ihr Driving Adapter diese Berechtigung einem Principal zuordnet, entscheiden Sie
([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md#4-einen-driving-adapter-schreiben)); der Name der
Berechtigung steht in der Dokumentation der öffentlichen API.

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
   Mandanten, die Sie vergeben (Platzhalter in den Beispielen: `tenant-a`).
2. Der Mandant ist danach aktiv, und das Framework erzeugt sein Audit-Ereignis. Für ihn beginnen eine eigene Audit-Kette
   und ein eigener Schlüsselsatz für die Pseudonymisierung mit eigenem Tresor.
3. Richten Sie die Konfiguration des Mandanten ein: Regelpakete, Policies und Zielsysteme der Provisionierung. Er
   verwendet den Typbestand der Installation; ein eigener Typbestand je Mandant ist nicht möglich.
4. Richten Sie in Ihrem Driving Adapter ein, wie ein Principal dem Mandanten zugeordnet wird, etwa den Wert des Claims,
   der seine Kennung trägt.

Legen Sie einen Mandanten mit einer Kennung an, die es schon gibt, weist das Framework den Aufruf ab. Der Mandant
bleibt unverändert.

## 4. Einen Mandanten sperren und aufheben

Sperren Sie einen Mandanten, wenn sein Betrieb ruhen soll, etwa bei einem Sicherheitsvorfall oder einer Vertragspause.

1. Rufen Sie den Anwendungsfall zum Sperren mit der Berechtigung zur Verwaltung auf.
2. Danach weist das Framework jeden Aufruf in den Mandanten mit `TENANT_SUSPENDED` ab (Abschnitt 7). Die
   Abweisung geschieht vor jedem Zugriff, und der Aufruf ändert nichts. Die Daten des Mandanten bleiben erhalten.
3. Die übrigen Mandanten laufen unverändert weiter; die Sperre betrifft nur den einen Mandanten.
4. Zum Aufheben rufen Sie den Anwendungsfall zum Aufheben mit derselben Berechtigung auf. Der Mandant ist wieder aktiv,
   und seine Daten stehen wieder zur Verfügung.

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
4. Nach dem Löschen ist der Mandant nicht mehr vorhanden. Welche Nachweise bleiben und ob seine Kennung wieder vergeben
   werden darf, legt die Spezifikation fest; prüfen Sie das, bevor Sie eine Kennung wiederverwenden.

Die Dauer der Frist ist ein Konfigurationswert der Installation; die Voreinstellung steht in der Dokumentation der
Konfiguration. Löschen Sie nie Zeilen eines Mandanten direkt in der Datenbank: Das umgeht Frist, Audit und
Löschprotokoll und kann die Audit-Kette des Mandanten brechen.

Das Löschen eines einzelnen Objekts oder einer Identität innerhalb eines Mandanten ist ein anderer Vorgang, den die
Anwendungsfälle des Mandanten regeln, nicht diese Anleitung.

## 6. Was Sie nicht tun können

Diese Wege gibt es nicht; planen Sie sie nicht ein:

- ein Objekt von einem Mandanten in einen anderen verschieben,
- eine Abfrage, Auswertung oder Relation über mehrere Mandanten,
- einen Benutzer mit Datenzugriff über alle Mandanten,
- einen eigenen Typbestand oder ein eigenes Schema je Mandant.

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
| Das Anlegen eines Mandanten wird mit `TENANT_ALREADY_EXISTS` oder `TENANT_ID_INVALID` abgewiesen | Die Kennung gibt es schon oder ist ungültig | andere, gültige Kennung wählen |
| Ein Verwaltungsaufruf wird mit Zugriff verweigert abgewiesen | Dem Principal fehlt die Berechtigung zur Verwaltung | Berechtigung vergeben; sie ist von der Berechtigung auf Daten getrennt |

## 8. Weiterlesen

- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md#4-mehrere-mandanten-in-einer-installation): der
  Mandantenkontext am Driving Adapter und die Prüfung der Trennung.
- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md#6-den-mandantenkontext-einhalten): was ein Adapter
  zur Trennung der Mandanten zusichert.

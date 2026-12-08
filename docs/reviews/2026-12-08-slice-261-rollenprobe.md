# Rollen- und Transaktionsbeleg für Slice 261

**Stand** · 308a5234401d8b5c067decff941a375e3caa92b2 auf main

**Rolle** · Verifier

**Datum** · 2026-12-08

**Ergebnis** · Exit 0

Der Wegwerfklon enthielt den geplanten Hauptzweigstand. Die Vorprobe verwendete den PostgreSQL-Dienst des
Referenzdurchstichs aus einem eigenen Compose-Projekt mit zufällig zugewiesenem Loopback-Port.
Gepinntes Image
`postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`.
Compose 5.8.1, JDK 21.0.13.1 und PostgreSQL JDBC 42.7.7 mit geprüftem SHA-256 führten die Probe aus.
Die Startbedingung steht in `slice-261` §4.

| Beobachtung | Ergebnis |
| --- | --- |
| Rollen und Objektbesitz | PostgreSQL-Systemkataloge bestätigen eine eigene NOLOGIN-Rolle als Eigentümerin von Tresorschema, Tabelle und Funktion. |
| Funktionsgrenze | Die schemaqualifizierte Funktion `insert_marker(uuid, smallint)` ist SECURITY DEFINER und hat den festen Suchpfad `pg_catalog, pg_temp`. PUBLIC hält keine Rechte an Schema, Tabelle oder Funktion. Die Einrichtung erfolgte in einer einzigen Transaktion. |
| Rechte des Anwendungslogins | Direktes `SELECT`, direktes `INSERT` und `SET ROLE` auf die Tresorrolle scheiterten mit SQLSTATE `42501`. |
| Eng begrenzte Freigabe | Ein anderer Login mit `USAGE` und ohne `EXECUTE` scheiterte mit `42501`. Nach signaturspezifischem `GRANT EXECUTE` schrieb seine unveränderte Verbindung den erwarteten Tresormarker. Die Rückgabe bestätigte den NOLOGIN-Eigentümer als effektive Funktionsrolle. Die Freigabe wurde anschließend entzogen. |
| Gemeinsames Rollback | Die JDBC-Verbindung des Anwendungslogins schrieb das Objektmerkmal und rief danach die Tresorfunktion auf. Backend-PID und PostgreSQL-Transaktionskennung stimmten überein. Die unabhängige Beobachterverbindung sah vor Abschluss und nach Rollback null Marker. |
| Gemeinsamer Commit | Der zweite Durchgang nutzte ebenfalls eine gemeinsame Backend-PID und Transaktionskennung. Der Beobachter sah vor Abschluss null Marker und nach Commit beide. |

Die Rollenprobe trägt die Startbedingung. Die dauerhafte Betreiberressource und Referenzbindung sowie der
fachliche Nachweis für Pseudonyme, Suchschlüssel und Mengen folgen im Slice. Die Probe änderte keine
getrackten Dateien. Die PostgreSQL-Instanz mit Volume und Netzwerk, der Leseklon und temporäre Klassen
wurden entfernt. Das Laufprotokoll meldete acht bestandene Prüfungen.

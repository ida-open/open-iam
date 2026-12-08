# Umgebungsbeleg für Slice 260

**Stand** · 67a89ba33d198a7e1584eff0a6be796a28594767 auf main

**Rolle** · Verifier

**Datum** · 2026-12-08

**Ergebnis** · Exit 0

Der Wegwerfklon enthielt den geplanten Hauptzweigstand. Eine temporäre Compose-Überlagerung ergänzte den
PostgreSQL-Dienst des Referenzdurchstichs um eine zweite Instanz mit eigener Datenbank und eigenem Volume.
Beide liefen aus dem vorhandenen Pin
`postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`.
Die Probe verwendete Compose 5.8.1, JDK 21.0.13.1 und PostgreSQL JDBC 42.7.7 mit geprüftem SHA-256.
Der separate Eigentümer richtete die temporären Tabellen und Rechte ein.
[Slice 260 §4](../plan/planning/in-progress/slice-260-loeschprotokoll-und-vermerke-in-der-postgresql-ablage.md)

| Beobachtung | Ergebnis |
| --- | --- |
| Getrennte Datenhaltung | Die Cluster hatten unterschiedliche Systemkennungen. Nur der Primärspeicher enthielt die Probe-Tabelle `blf_tenant`. |
| Erfolgreicher TLS-Aufbau | JDBC verband sich mit `verify-full` und der erzeugten Test-CA. PostgreSQL bestätigte TLS in `pg_stat_ssl`. |
| TLS-Gegenproben | Klartext scheiterte mit SQLSTATE `28000` mit der Diagnose `no encryption`. Falscher Hostname und fremde CA scheiterten mit `08006`. Hostnamenprüfung und PKIX-Kettenprüfung lieferten den jeweiligen Grund. |
| Anmeldung | Das falsche Kennwort scheiterte mit SQLSTATE `28P01`. |
| Schreibrolle | Sie konnte beide Tabellen lesen und ergänzen. Einträge wurden für die zweite Verbindung nach Commit sichtbar. Löschen, Ändern, Leeren und die Eigentümeroperation `DROP TABLE` scheiterten mit `42501`. |
| Bereinigungsrolle | Sie konnte einen Vermerk lesen und löschen. Ergänzen und Ändern von Vermerken sowie Löschen des Löschprotokolls scheiterten mit `42501`. Das Löschprotokoll blieb erhalten. |
| Archiv-Neustart | Eine frisch aufgebaute TLS-Verbindung las den festgeschriebenen Eintrag aus demselben Archiv-Volume. |

Beim ersten Lauf hatte Compose nach dem Archiv-Neustart einen neuen Hostport vergeben. Alle TLS- und Rollenfälle
waren bereits grün, der anschließende JDBC-Zugriff auf den früheren Port wurde abgewiesen. Die Probe ermittelt
den Port jetzt nach jedem Neustart erneut. Der zweite Gesamtlauf war grün.
Der erfolgreiche Lauf meldete 15 bestandene Prüfungen.

Der Startbeleg deckt die temporäre Umgebung ab. Die permanente Test-PKI nach SPEC-052 mit Zwischenstelle,
OCSP und CRL, das produktive Profil `archive` nach SPEC-267 und die Port-Vertragsfälle nach SPEC-411 sind die
nachgelagerte Lieferarbeit von Slice 260. Die Probe hat keine getrackten Dateien verändert.
Für beide Läufe wurden die temporären Instanzen, Volumes, Netzwerke, Zertifikate, Schlüssel und Klone entfernt.

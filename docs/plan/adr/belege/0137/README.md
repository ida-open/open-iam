# Messbelege zur Schreibbindung von Modulen

Der [Messbericht für Slice 572](messbericht-slice-572.md) hält die Neubewertung von
[ADR-0137](../../0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) am 31.12.2026 fest.

## Messstände und Aufrufe

Gemeinsamer Vorgänger auf `main` ist `a49c6856ba03a388797b777d23da2dd094cb2b5c`. Der jeweilige
Messstand steht unter `COMMIT` im Protokoll. Die Dateilisten enthalten alle Unterschiede zum Vorgänger
nach `git diff --name-only`. Beide Messungen liefen in eigenen Arbeitsbäumen.

| Probe | Messstand | Geänderte Dateien | Aufruf aus der Wurzel des Messstands |
|---|---|---|---|
| [Vorlauf](vorlauf/protokoll.txt) vor Anbindung | `d5a7ba804cad5aa8a9410a832935e81274fe4e1e` | [Pfade](vorlauf/pfade.txt) | `make skalierungsmessung PROTOKOLL="$PWD/build/572vor.txt"` |
| [Nachlauf](nachlauf/protokoll.txt) mit Bestätigung | `2cbbde5ffc4901157cb28d0d8cf6300b95e21631` | [Pfade](nachlauf/pfade.txt) | `make skalierungsmessung PROTOKOLL="$PWD/build/572nach.txt"` |

Beide Aufrufe verwenden den [Messablauf](../../../../../tools/repo/skalierungsmessung.sh) des
jeweiligen Stands mit der [Messumgebung](../../../../../referenzanwendung/compose-messung.yaml)
und der [Ergänzung für Identity](../../../../../referenzanwendung/compose-messung-identity.yaml).
Die Skripte und Eingaben der Referenzanwendung liegen im Quellbaum des Messstands.
Im regulären Modus erzeugt die Steuerung pro Profil einen Bestand über die Driving Ports.
Die Zeilen `SCHEMA`, `REGEL`, `MODELL`, `LADEN` und `START` nennen Schema, Pakete, Versionen,
Prüfsummen und Umfang. Jeweils fünf Paare fahren mit je 10.000 Aufträgen auf Kopien desselben Bestands.

| Proben | Aufgabe | Image mit Tag und Digest |
|---|---|---|
| Vorlauf und Nachlauf | Datenbank und Archiv | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` |
| Vorlauf und Nachlauf | Replikate, Steuerung und Statusdienst | `eclipse-temurin:21-jre@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` |
| Vorlauf und Nachlauf | DDL-Erzeugung | `ghcr.io/pt9912/d-migrate:1.18.0@sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10` |

Compose adressiert Temurin allein mit dem Digest. Die Zuordnung zu `21-jre` stammt aus
[Probe P1](../0042/README.md). `JVM` im Protokoll nennt die Laufzeitversion.

## Ablage und Bearbeitung

| Inhalt | Vorlauf | Nachlauf |
|---|---|---|
| Sensorprotokoll einschließlich Gegenproben und Auswertung | [Protokoll](vorlauf/protokoll.txt) | [Protokoll](nachlauf/protokoll.txt) |
| Unveränderte Laufdaten der Steuerung | [Läufe](vorlauf/laeufe.tsv) | [Läufe](nachlauf/laeufe.tsv) |
| Abgeleitete Werte je Einzellauf | [Statistik](vorlauf/statistik.tsv) | [Statistik](nachlauf/statistik.tsv) |
| Auszüge aus äußerem Lauf und zeitgleichen Arbeiten | [Umgebung](vorlauf/umgebung.txt) | [Umgebung](nachlauf/umgebung.txt) |

Die [CPU-Zuordnung](kerne.txt) gibt für beide Reihen die Linux-Angabe `thread_siblings_list` wieder.
Die Dateien beider Proben sind nach ihrer Funktion benannt. Für beide gelten folgende Änderungen.

- Das Protokoll behält alle Zeilen in ihrer Reihenfolge. Lokale Datei- und Containerpfade sind auf
  Dateinamen oder Dienstnamen gekürzt, der Rechnername ist in beiden Reihen durch `messrechner` ersetzt.
  Bei `LAST`, `LAST_VOR` und `LAST_NACH` entfällt die letzte Prozessnummer. Die Container der Messung
  tragen das Präfix `messung` ohne zufällige Laufkennung. Fremde Container haben je Reihe eindeutige
  Ersatznamen nach Gruppe. Leerzeichen am Zeilenende entfallen.
- `umgebung.txt` enthält den Aufruf relativ zur Projektwurzel, Buchung, Stand, Ende, Rezeptfehler und
  Exit sowie ausgewählte Zeitbelege aus den parallelen Läufen. Überschriften und Zuordnungen sind ergänzt,
  Prozessnummern, Containerkennungen, lokale Pfade und fremde Projektnamen entfernt oder ersetzt.
  Die Prozessbilder nennen Zeit und zugeordnete Arbeit. Die Zeiten der parallel laufenden Mutationsproben
  geben Beginn und Ende des jeweiligen Aufrufs an.
- `statistik.tsv` fasst das Protokoll zusammen. `lauf`, `start_ns` und `dauer_ns` kommen aus `LAUF`,
  `commits` und `rollback` aus `AUFTEILUNG` (`abgeschlossene_commits`, `alle_rollback`).
  `sitzungen` summiert `bindungssitzungen` aus `GRUNDEINSTELLUNG` über die Replikate des Laufs.
  `bestätigt` gibt `bestaetigte_schreibvorgaenge` in Replikatreihenfolge wieder. Ein Strich im Vorlauf
  kennzeichnet fehlende Messfelder. Die Warteanteile berechnet der [Bericht](messbericht-slice-572.md)
  aus `COMMIT_ZEITEN_NS`. Die übrigen Spalten übernehmen `cpu1` bis `cpu3` aus `AUSLASTUNG`,
  `rechte_delta` und `digest` aus `PRUEFUNG` sowie den Exit aus `LAUF_EXIT`.
- In beiden Proben bleiben die neu erzeugten Detail-CSV für Rechte und Katalog, Build-Ausgaben außerhalb
  des Protokolls, Datenbankkopien, kurzlebige Dienstkonfigurationen und Schlüssel außerhalb der Ablage.
  Der Bericht verwendet die Summen aus dem Sensorprotokoll. Das vollständige äußere Protokoll und die
  lokalen Hilfsprogramme zur Ressourcenbuchung und Auswertung sind nicht abgelegt.

## Zweiter Nachlauf nach der Korrektur des Verzeichniszugriffs

Der [ergänzende Messbericht](messbericht-slice-572-nachlauf-2.md) wertet den Lauf vom 31.12.2026
mit zusätzlicher Identitätsprüfung bei der Registrierung aus. Der
[Messstand](nachlauf-2/protokoll.txt) ist `0411455de45f0460885533b693f25c5d2b328c95`.
Die [Dateiliste](nachlauf-2/pfade.txt) enthält den vollständigen Unterschied nach
`git diff --name-only` zum Vorgänger `24c68a5bf168834af71f77c39bc49baf7edfb0fc` auf `main`.
Der Aufruf im eigenen Arbeitsbaum war `make skalierungsmessung PROTOKOLL="$PWD/build/572neu.txt"`.

Messablauf, Eingaben, Images mit Tag und Digest und die CPU-Zuordnung entsprechen den obigen Angaben.
Die [Laufdaten](nachlauf-2/laeufe.tsv) sind unverändert. Für das Protokoll und die
[Statistik](nachlauf-2/statistik.tsv) gelten dieselben Bearbeitungen und Auslassungen wie im ersten
Nachlauf. Die [Umgebung](nachlauf-2/umgebung.txt) ergänzt Auszüge der kontrollierten Grenzen und
Dienste beim Wechsel der Speicherzuteilung. Die lokale Suchpfadvariable des Aufrufs ist entfernt.
Die Aufzeichnung beschreibt die Steuerung des Speicherlimits. Die lokalen Hilfsprogramme der
Ressourcenbuchung, der Docker-Weiterleitung und der Auswertung sind nicht abgelegt.

Die Zeitangaben für parallele Aufrufe stammen aus deren Start- und Endprotokollen. Einzelne
Prozessbilder ergänzen diese Zeitfenster. Fremde Projekte und Prozessnummern sind weggelassen.
`durchstich` kennzeichnet Container der parallel laufenden Embedded-Prüfung, `integration` solche
aus der Adapterintegration. Die Angaben zum Dienstabbau stammen aus der Laufkontrolle.

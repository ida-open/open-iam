# Audit-Ketten prüfen

Der Betreiber ruft die Offline-Prüfung nach
[SPEC-482](../../spec/specification.md#spec-482--ports-der-prüfung-und-aufbewahrung-des-audits)
und passend zum Prüfpunktintervall aus einer abgesicherten Umgebung regelmäßig auf. Das Kommando stellt keinen
Netzwerkendpunkt bereit. Beschränke Zugriff auf den Aufruf, die Datenbankverbindung und die getrennt verwahrte Datei
mit öffentlichen Schlüsseln auf berechtigte Betriebskonten. Die Datenbankverbindung benötigt Lesezugriff auf
Mandantenbestand, Audit-Ereignisse, Kettenköpfe und Prüfpunkte. Jede Kette wird in einem eigenen schreibfreien
PostgreSQL-Lesebild geprüft. Die Prüfung umfasst aktive, gesperrte und gelöschte Mandanten und die Installationskette.

Die Datenbankrolle benötigt Sicht auf sämtliche Mandantensätze und Audit-Zeilen. Blendet ein Zeilenfilter einen
Mandantensatz aus, meldet die Installationsprüfung für dessen Audit-Daten `TENANT_RECORD_MISSING`. Prüfen Sie die
Sicht der Rolle und ob der Satz entfernt wurde. Bei ungültiger Kennung fehlt das Feld `tenantId` im Befund. Ein
beschädigter Mandantensatz kann die Prüfung bereits beim Laden mit Exit 2 beenden.

## Konfiguration und Aufruf

| Umgebungsvariable | Wert |
|---|---|
| `OPENIAM_AUDIT_VERIFY_JDBC_URL` | JDBC-Verbindung zur bestehenden Datenhaltung. Die Bedienung übernimmt sie aus der geschützten Prozessumgebung. |
| `OPENIAM_AUDIT_VERIFY_INSTALLATION_ID` | Installationskennung der zu prüfenden Datenhaltung. |
| `OPENIAM_AUDIT_VERIFY_KEYS` | Pfad zur separaten, vom Betreiber gepflegten UTF-8-Datei mit den öffentlichen Schlüsseln. |
| `OPENIAM_AUDIT_VERIFY_SIGNING_INTERVAL` | Konfigurierter Prüfpunktabstand als ISO-8601-Dauer, höchstens `PT24H` (Vorgabe). |

Die Schlüsseldatei enthält Tabulatoren als Feldtrenner. Leere und mit `#` beginnende Zeilen sind Kommentare.
Vor Schlüsselzeilen eines Geltungsraums steht dessen `scope`-Zeile. Spalten in Reihenfolge:

- `scope`, `TENANT` oder `INSTALLATION`, Mandantenkennung oder `-`, letzte bekannte Prüfpunktsequenz oder `-`.
- `key`, `TENANT` oder `INSTALLATION`, Mandantenkennung oder `-`, Schlüsselkennung, `ED25519` oder
  `ECDSA_P256`, öffentliches DER-kodiertes SubjectPublicKeyInfo in Base64, Zeitpunkte für `validFrom`,
  `validUntil`, `revokedAt` und `compromisedFrom`. Für nicht gesetzte optionale Zeitpunkte steht `-`.

Eine `scope`-Zeile ohne Schlüsselzeilen bezeichnet einen geladenen leeren Bestand. Ohne `scope`-Zeile ist
der Schlüsselbestand des Geltungsraums ungeladen. Eine unlesbare oder mehrdeutige Datei lässt die Bestände
ungeladen. Historische Schlüssel bleiben einschließlich ihrer Metadaten in der Datei verfügbar, solange
ihre Prüfpunkte aufzubewahren sind. Die bekannte Sequenz stammt aus dem externen Prüfpunktnachweis.

`make audit-chain-verify` baut und startet die Prüfung mit der gepinnten JVM. Je Geltungsraum gibt sie eine
JSON-Zeile mit Ergebnis, Prüfgrenzen und Befunden ohne Audit-Inhalte oder Schlüsselmaterial aus.
Bei nicht ausführbarer Einrichtung steht eine Zeile für den Lauf. Für Automatisierung, die zwischen zwei
Fehlerstatus unterscheidet, erhält der direkte Aufruf den Statuscode unverändert:

```sh
bash tools/repo/gradle.sh audit-chain-verify
```

| Status | Ergebnis |
|---|---|
| 0 | Jede Prüfung wurde ausgeführt. Die Berichte sind befundfrei oder enthalten ausschließlich `NOTICE`. |
| 1 | Mindestens ein Bericht enthält einen Befund `MANIPULATION`. |
| 2 | Mindestens eine Prüfung war ohne einen festgestellten Manipulationsbefund nicht ausführbar. |

GNU Make meldet fehlgeschlagene Rezepte mit seinem eigenen Exit-Code 2 und nennt den fachlichen Statuscode
in der Rezeptfehlermeldung. Der direkte Aufruf ist für die Auswertung von 0, 1 und 2 vorgesehen.

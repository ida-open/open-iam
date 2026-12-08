# Welle wave-002-ports — Ports und Typen — Closure-Notiz

> **Template-Hinweis.** Vorlage für die Ergebnis-Notiz einer Welle.
> Kopiere nach `docs/plan/planning/done/<wave-id>-results.md` — die volle
> Kennung, unverändert (die Welle `wave-cache-warmup` schließt mit
> `wave-cache-warmup-results.md`). Ersetze Platzhalter und lösche diesen
> Block. Zugleich wandert die Welle-*Plan*-Datei per `git mv` nach `done/`,
> neben diese Notiz. Pflichtteile und Ablauf: Baseline-Regelwerk
> `modul-06-roadmap.md` §Wellen-Closure-Prozedur (Modul 6), Schritt 3.

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-002-ports

## Trigger-Audit

### Carveout-Audit

**Audit:** `slice-CO-AUDIT-wave-002-ports` (`slice-245`)  
**Prüfstand:** `11b9f643af0bf61c79455c6d3b4945129d63f38f` auf `main`.
Sichtung gegen das aktive Register und alle drei Einzelnachweise.  
**Audit-Ausgangspunkt:** `7a88094f628156e7c8992e7e5fc2f1c8893afec8`.  
**Prüfdatum:** 2026-12-08

| Carveout | Ausgang nach Sichtung | Weiterer Trigger und Träger |
|---|---|---|
| CO-002 | Aktiv. Mandantenbindung des Keycloak-Ziels, Schutz vor Weiterleitung und Testrollen sind durch `slice-048` und `slice-058` belegt. | `slice-249` weist die eindeutige Belegung von Zugangsdaten und Orten nach. `slice-250` bindet auch den Tokenabruf an die vorgesehene Gegenstelle. |
| CO-004 | Aktiv. `RecordViolation`, `CommandStore` und die Audit-Deklarationen liegen vor. Der PostgreSQL-Adapter ordnet die benannten Nicht-Primärschlüssel-Verletzungen bereits zu. Audit-Teil 4 ist mit `slice-055` belegt. | `slice-053` trägt den Ledger, den Fehler bei bereits belegtem Schlüssel samt Abgrenzung zur konkurrierenden Neuanlage und die Schemaressourcen. Der produktive kanonische Audit-Rest samt Lesen folgt in `wave-003-persistenz`, der Prüfpfad mit `AuditVerifier` in `wave-004-kern`. |
| CO-008 | Aktiv. Die Nachweise für das Ursachenformat, den Abweisungstyp, die Befehlsfelder, den Korrelationsparameter und die optionale Abgleichsform sind im Register eingegrenzt. | `slice-057` trägt R-23 nach dem Spezifikationsnachzug zu [ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md). `slice-244`, `slice-246`, `slice-247` und die Roadmap-Auslöser zu R-37, R-39, R-40 und R-44 tragen die benannten Restpfade. |

Die drei Carveouts bleiben im dritten Audit einschließlich Anlegewelle ausdrücklich weiter aktiv.
`wave-010-durchstich` führt sie als Neuanlagen. `wave-001-geruest-und-gates` bestätigt ihre Weitergeltung.
Bei CO-002 sind beide weiteren Träger konkret geplant. Die produktiven
Ledger- und Audit-Pfade von CO-004 haben erreichbare Startbedingungen. CO-008 führt je verbleibender Abweichung
den zugehörigen Auslöser und den Nachweis, mit dem sie endet. Die Einzeldokumente und der Index tragen den aktuellen
Prüftermin. Kein Eintrag hat alle Teile seines Auflösungs-Triggers erreicht.

**Belege:** `slice-048`, `slice-052`, `slice-055`, `slice-058`, `slice-108`,
`slice-118`, `slice-135`, `slice-145`, `slice-147` und die nachgezogenen Roadmap-Auslöser.

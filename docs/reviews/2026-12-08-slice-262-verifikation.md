# Verifikation slice-262 — Mandantensatz und Sperrhistorie in PostgreSQL

**Rolle:** Verifier · **Datum:** 2026-12-08 · **Stand:** `02a86cb82eb0afd04b76cba8a2928f312c2bf0ab` auf `main`.

**Gegenstand:** `slice-262`, integriert in `c055b778`, `20fe5742`, `417ac21a` und `843580e5`. DoD und Risiken
nach §§2, 5 und 6 des Slice-Plans. Grundlage sind `SPEC-301` Nr. 1 und 5, `SPEC-441` Nr. 3 d) bis f),
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

## Plan-vs-Code und DoD

| Zusage | Nachweis am integrierten Stand |
|---|---|
| Vollständiger Mandantensatz, Versionsprüfung und Historie | `PostgresTenantRegistry` speichert den Zustand und alle Felder mit dem Versionsvergleich in `update`. Der Portvertrag liest die offenen und geschlossenen Zeiträume in ihrer Reihenfolge zurück, auch die Felder zur Schlüsselvernichtung. Er prüft passendes und veraltetes `expectedVersion` einschließlich unverändertem Satz beim Fehlversuch. `list` filtert nach Zustand und sortiert nach UTF-8-Bytes. |
| Genaue Löschfrist | `since`, `deletionDueAt` und `erasureStartedAt` stehen im abgeleiteten Grundschema als ISO-UTC-Text. Die JDBC-Leseseite gibt `Instant` zurück. Die PostgreSQL-Probe liest den vollständigen Satz, prüft den Zeitpunkt unmittelbar vor der Frist, setzt den Beginn des Löschlaufs mit Nanosekunden und liest den Satz nach dem Versionswechsel aus `list`. |
| Geteilt, exklusiv, Vorrang und Wiedereintritt | Der Adapter verbindet die mandantenbezogene transaktionsgebundene Advisory-Sperre mit PostgreSQL-Zeilensperren. Der Test beobachtet die tatsächlich wartenden Writer- und Reader-Transaktionen in `pg_stat_activity`. Der Halter liest geteilt erneut, und der zuletzt gestartete geteilte Zugriff liest den vom Writer festgeschriebenen Stand. |
| Geltungsraum und Prüfsensor | `find`, `insert` und `update` prüfen den Mandanten über `tx.jdbc(tenantId)`; `list` prüft `INSTALLATION` vor SQL. Der Portvertrag deckt die Geltungsraumgrenze ab. Die Sensorzeile von `make durchstich` nennt die Mandantensperre und Löschfrist. |
| Alter Lesepfad und Abgrenzung | `timestamptz` wird weiter über `OffsetDateTime` gelesen. Die bestehende Referenzanwendung kann die Schlüsselkennungen als SQL-Array lesen und schreiben. Dabei vereinheitlicht `to_jsonb` die Leseseite für JSON- und SQL-Arrays. Fachliche Mandantenübergänge und Fälligkeit bleiben Aufgaben der Use Cases. Der Migrationsschritt der Referenzanwendung gehört nach Wave 003 §6 zu `wave-007-kompositionen`. Eine Typmigration vorhandener `timestamptz`-Spalten in Text muss den kanonischen ISO-UTC-Wert erzeugen; der Lesepfad setzt bei Text diese Form voraus. |

## Vorliegende Gegenproben und unabhängiger Review

- Die unabhängige Nachschau r2 bestätigt die Korrekturen zur Zeitpräzision und zur Lesbarkeit der Versionsprobe.
- Die Sperr-Gegenprobe zeigt die Vertragsfehler `PERS-CT-11` und `ISO-07` und den fehlenden wartenden Reader.
  Die Zeit-Gegenprobe auf den alten Spaltentypen meldet `Löschfrist beginnt zum exakten Instant` als einzige
  fehlgeschlagene Assertion in der zielgerichteten Suite. Der Fall erreicht diese Assertion nach dem
  allgemeinen Portvertrag und belegt damit den alten Lesezweig bei dessen bisheriger Auflösung.
- Die positiven Implementer-Protokolle melden Erfolg für den PostgreSQL-Durchstich und für beide
  Kompositionsdurchstiche. Im integrierten Stand führt `02a86cb8` die gemeinsame Sensorbeschreibung fort.

## Integrierte Nachweise auf `02a86cb8`

- `make gates` endete mit Exit 0. Die Vertragsmatrix meldet 556 von 556 Fällen. Der Stempelcheck ist grün.
- `make durchstich` endete mit Exit 0 und 90 Fällen. `make durchstich-keycloak` endete mit Exit 0 und
  13 Fällen. `make durchstich-ganzer-weg` endete mit Exit 0 und 1 Fall. Die XML-Berichte
  enthalten keine Ausfälle und keine übersprungenen Tests.

## Verdikt

Die Lieferpunkte sind am integrierten Stand belegt. Die getrennten Gegenproben decken den
Sperrvorrang und die exakte Zeitgrenze ab. Der Migrationsnachweis verbleibt in der Kompositionswelle.

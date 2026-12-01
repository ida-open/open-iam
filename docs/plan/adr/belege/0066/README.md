# Belege zu ADR-0066

P1 vom 2026-12-01.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-api-reference/`](p1-api-reference/) | Auszüge aus dem „SAP SuccessFactors API Reference Guide“, 2H 2026 (2026-11-13): je zitierter Stelle Seite und wenige Zeilen; Skript `auszug.py`, Aufruf `run.sh <textfassung>`, Ausgabe `auszug.out` |

Quelle: <https://help.sap.com/doc/a7c08a422cc14e1eaaffee83610a981d/2611/en-US/SF_HCM_OData_API_DEV.pdf>, abgerufen
am 2026-12-01. Weder das PDF noch seine Textfassung liegen im Repository:

- PDF: SHA-256 `3e793e9e13f1be363f376c6cd697f1c3be00b9c2e9eac6ea417d099b4a9d2ff4`
- Textfassung (Seiten durch Seitenvorschubzeichen getrennt, Seite = Index + 1): SHA-256
  `88ac0d8b755d9c31dacaa1558d98a67b7cdf0fcb1035e8b13513b2599f9ab1af`
- Der Abruf und der Aufruf, der aus dem PDF die Textfassung erzeugte: nicht abgelegt.

`auszug.py` gibt je Stelle die ersten Zeilen ab einem Suchmuster aus und fasst Leerraum zusammen; die Auszüge sind
damit keine zeichengetreue Wiedergabe des Satzes. Gelesen wurde gezielt, nicht das ganze Handbuch (3236 Seiten):
„nicht dokumentiert“ in ADR und Spezifikation heißt „an den gelesenen Stellen nicht gefunden“.

## Was P1 zeigt

- Bindung des OAuth-Clients: ohne „Bind to Users“ erlangen alle Business-Benutzer Token; sind allein „technical users“
  gebunden, diese und jeder Business-Benutzer; sind allein Business-Benutzer gebunden, nur diese (S. 19, 20). „business
  user“ und „technical user“ sind Begriffe des Handbuchs; die technische Identität dieses Projekts ist dort ein
  „business user“.
- Bewerber: `EmpEmployment` führt auch Sätze von in Onboarding angelegten Bewerbern (`hiringNotCompleted` = `true`);
  für das Lesen der Eigenschaft gibt es ein eigenes Ansichtsrecht (S. 738, 741). Ob solche Sätze `isECRecord` = `true`
  oder die Klasse `ST` tragen, zeigen die gelesenen Stellen nicht.
- Inaktive Benutzer: Status `t`, `f`, `T`, `F`, `e`, `d`; in der Voreinstellung nicht geliefert und nicht änderbar,
  außer mit eigenem Parameter, beschrieben für `upsert`, Insert und Update (S. 457, 460, 505, 506).
- Employee Central: Die gelesenen Stellen zeigen den Betrieb von `User` und Personen-Entitäten auch ohne Employee
  Central (S. 454, 1681). Ob `EmpEmployment` dort fehlt oder leer ist, zeigen sie nicht.


- Anmeldung: OpenID Connect über Identity Authentication, OAuth 2.0 mit SAML-Assertion, HTTP Basic abgekündigt
  (S. 13, 15 bis 17, 19, 25, 29). Der dort beschriebene Weg zum ID-Token nutzt `grant_type=password` (S. 16).
- E-Mail: Geschäftsschlüssel von `PerEmail` sind `personIdExternal` und `emailType` (S. 1258); die dienstliche Adresse
  hat ein eigenes Recht (S. 1259). Der Wert `8448` steht in einer Anfrage nach privater und Haupt-Adresse und in der
  Änderung der dienstlichen (S. 1259, 1260): Welcher Wert welche Art ist, trägt das Handbuch nicht. `isPrimary`
  kennzeichnet die Haupt-Adresse (S. 1260, 1702). `operation` = `DELETE` löscht den Satz (S. 1259).
- Schreiben: `upsert` legt Fehlendes an (S. 149, 457), meldet Fehler je Satz bei HTTP 200 (S. 150, 1681), ist ohne
  Angabe inkrementell; `purgeType=full` löscht Zeitscheiben (S. 160). `MERGE` ändert allein Genanntes, `PUT` setzt
  Ungenanntes zurück (S. 147, 502).
- `User`: Benutzername änderbar nach Recht (S. 460), keine gleichzeitigen Änderungen, Überschreiben durch HRIS-Sync
  (S. 458), nicht zeitlich gestaffelt (S. 453), inaktive nicht in der Voreinstellung (S. 455, 457).
- Zeitbezug: ohne Angabe der heutige Stand; Bereich über `fromDate`/`toDate` (S. 645, 646, 650, 651).
- Austritt: `lastDateWorked` ist der letzte Arbeitstag (S. 738, 745), `endDate` heißt „Termination date“ (S. 744);
  `latestTerminationDate` führt allein vergangene (S. 1262).
- Seiten und Grenzen: Server-Seitenfolge, Kopf `X-SF-Paging`, 1000 je Seite und je `upsert`, 300 000 je Abfrage,
  Sperre nach wiederholt fehlerhaften Anfragen, `429` mit `Retry-After` (S. 40, 41, 138 bis 144, 262, 665).
- Metadaten: `$metadata` je Teilmenge, Annotationen, `Entity('…')`, `refreshMetadata` (S. 90 bis 93).
- Rechte: `PerEmail` ist ohne Administrationsmodus per `upsert` änderbar (S. 623); die Administrationsrechte umfassen
  alle HRIS-Objekte (S. 624, 625).

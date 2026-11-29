# Belege zu ADR-0024

P1 vom 2026-11-24, P2 und P3 vom 2026-11-29. P1 und P3 brauchen Netz und schreiben nur `abfrage.out`.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-moto-abdeckung/`](p1-moto-abdeckung/) | Seite „iam“ der Dokumentation von moto (Version `latest`): je Operation aus SPEC-206 Nr. 1 die Markierung `[X]` oder `[ ]` und der Hinweis zur Paginierung; `ListGroupsForUser` und `ListEntitiesForPolicy`, die der Connector nicht aufruft, sind `[ ]`; Aufruf `run.sh`, Ergebnis `abfrage.out` |
| P2 | `motoserver/moto:5.2.6@sha256:344e076f31ad1f5ff1ec4492f741e7d42911d1c7a1ef9b1590f56c340b968513` | [`p2-moto-lauf-5.2.6/`](p2-moto-lauf-5.2.6/) | Lauf des Containers: Operationen, Kennungen nach Neuanlage, Rechtedurchsetzung, Seiten; Dienstmodell von botocore 1.44.9; Aufruf `run.sh`, Ergebnis `run.out` |
| P3 | wie P1 | [`p3-aws-identitystore-doku/`](p3-aws-identitystore-doku/) | Referenz der Identity Store API (Anfragen und Datentypen zu `ExternalIds`), mit Adresse und Abrufdatum je Seite |

## Was P2 und P3 zeigen

- moto 5.2.6 beantwortet die zugesagten IAM-Operationen, auch `ListGroupsForUser` und `ListEntitiesForPolicy`, die die
  Dokumentation (P1) als nicht implementiert führt (P2).
- Bei Identity Center enden `UpdateUser` und `UpdateGroup` mit 500, und die Suche nach einer `ExternalId` findet nichts
  (P2).
- `ListUsers`, `ListGroups`, `ListUserTags` und `GetGroup` von IAM ignorieren `MaxItems` (P2).
- Rechte setzt moto nach `reset-auth` je Aktion durch; `Resource` je Objekt, `Condition` und eine Rechtegrenze
  wirkten auf den erprobten Wegen nicht (P2).
- Die Anfragen `CreateUser` und `CreateGroup` führen weder in der Dokumentation (P3) noch im Dienstmodell (P2) ein Feld
  `ExternalIds`; die Seite zu `UpdateUser` nennt es nicht.

## Was nicht belegt ist

- Nichts davon sagt etwas über das Verhalten von AWS; P2 läuft gegen eine Nachbildung, P3 gibt die Dokumentation am
  Abrufdatum wieder.
- P1 beschreibt die Version `latest` der Dokumentation, nicht die gepinnte Version der Harness-Konfiguration; die
  gepinnte Version beantwortet die Operationen je Lauf (Abdeckungsnachweis, SPEC-206 Nr. 5).

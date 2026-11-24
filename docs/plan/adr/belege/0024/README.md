# Belege zu ADR-0024

Abfrage vom 2026-11-24 (Netz erforderlich, schreibt nur `abfrage.out`).

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `python:3.12-slim@sha256:5e2bdb1b0d542d5039cffb8181c65930093949194a65c365dfb1b0fe13a4fa5b` | [`p1-moto-abdeckung/`](p1-moto-abdeckung/) | Seite „iam“ der Dokumentation von moto (Version `latest`): je Operation aus SPEC-206 Nr. 1 die Markierung `[X]` oder `[ ]` und der Hinweis zur Paginierung; `ListGroupsForUser` und `ListEntitiesForPolicy`, die der Connector nicht aufruft, sind `[ ]`; Aufruf `run.sh`, Ergebnis `abfrage.out` |

## Was nicht belegt ist

- Die Seite beschreibt die Version `latest` von moto, nicht die gepinnte Version der Harness-Konfiguration; die gepinnte
  Version beantwortet die Operationen je Lauf (Abdeckungsnachweis, SPEC-206 Nr. 5). Ein Lauf des Containers gegen die
  Operationen liegt nicht bei.

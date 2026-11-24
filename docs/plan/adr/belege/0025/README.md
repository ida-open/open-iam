# Belege zu ADR-0025

Läufe vom 2026-11-23. Jede Testinstanz lief als Container per Digest auf `127.0.0.1`; Images und Zuordnung der
Rohergebnisse führt die Tabelle in ADR-0025 („Die Läufe vom 2026-11-23“).

| Datei | Inhalt |
|---|---|
| [`bericht.md`](bericht.md) | Bericht der Recherche: Kandidaten, Kriterien, Quelltext-Belege am Release-Tag, Ergebnisse der Läufe |
| `py-result.json`, `kc-result.json`, `i2-result.json` | Rohergebnis der eigenen Probe der Prüfpunkte (a) bis (e) gegen scim2-server, Keycloak und i2scim |
| `tester-py.jsonl`, `tester-kc.jsonl` | Ausgabe von scim2-tester gegen scim2-server und Keycloak (`--seed 42`) |
| `kc-rt.json`, `kc-schemas.json` | Antworten von Keycloak auf `ResourceTypes` und `Schemas` |
| [`scripts/scim_probe.py`](scripts/scim_probe.py) | Probe der Prüfpunkte gegen einen SCIM-2.0-Endpunkt |
| [`scripts/kc_test.py`](scripts/kc_test.py), [`scripts/kc_add_enterprise.py`](scripts/kc_add_enterprise.py) | Einrichtung von Realm, Client und Benutzerprofil in Keycloak und Probe gegen dessen SCIM-API |

## Änderungen beim Ablegen

- Die Skripte lesen den Administrator von Keycloak (`KC_ADMIN`, `KC_ADMIN_PASSWORD`) und das Secret des Probe-Clients
  (`SCIM_CLIENT_SECRET`) aus der Umgebung. Im Lauf standen dort die Startwerte des Probe-Containers und ein festes
  Secret des Probe-Realms als Literale; sonst ist der Code unverändert.
- Nicht abgelegt sind der heruntergeladene Quelltext der Kandidaten (er liegt an den Release-Tags, die der Bericht
  nennt), die Metadaten von PyPI und das Schlüsselpaar des Token-Endpunkts der Probe.
- `bericht.md` ist der Bericht unverändert bis auf einen Marker `d-check:ignore` an einem Pfad im Repository von
  Janssen; seine Verweise auf Dateien beziehen sich auf die damalige Ablage, die Rohergebnisse tragen hier dieselben
  Namen.

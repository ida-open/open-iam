# Belege zu ADR-0025

Läufe vom 2026-11-23. Jede Testinstanz lief als Container per Digest auf `127.0.0.1`.

| Lauf | Image (Tag und Digest der Manifest-Liste) | Rohergebnis |
|---|---|---|
| eigene Probe (a) bis (e), scim2-server 0.8.7 | `ghcr.io/python-scim/scim2-server:0.8.7@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f` | `py-result.json` |
| eigene Probe, Keycloak 26.8.2 | `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` | `kc-result.json`, `kc-rt.json`, `kc-schemas.json` |
| eigene Probe, i2scim 0.10.7 | `independentid/i2scim-universal:0.10.7@sha256:4e64a85970ce57024cfa6d4508e7ae7f7e6340c51935d0e1146292321d094c6c` | `i2-result.json` |
| scim2-tester 0.6.5 gegen scim2-server und Keycloak, `--seed 42` | `ghcr.io/python-scim/scim2-cli:0.8.0@sha256:eeadcd1545f1f5f5eb07f928aa403d9eb949c34f7e7018cf44dd8ba62c42e56a` | `tester-py.jsonl`, `tester-kc.jsonl` |

Die Tabelle gleicht der in [`ADR-0025`](../../0025-testinstanz-der-scim-integrations-e2e.md) („Die Läufe vom 2026-11-23“);
`images.sh` und `images.out` nennen Digest und Erstellungsdatum der Images, wie sie lokal vorliegen (Abfrage am
2026-11-24).

| Datei | Inhalt |
|---|---|
| [`bericht.md`](bericht.md) | Bericht der Recherche: Kandidaten, Kriterien, Quelltext-Belege am Release-Tag, Ergebnisse der Läufe |
| `py-result.json`, `kc-result.json`, `i2-result.json` | Rohergebnis der eigenen Probe der Prüfpunkte (a) bis (e) gegen scim2-server, Keycloak und i2scim |
| `tester-py.jsonl`, `tester-kc.jsonl` | Ausgabe von scim2-tester gegen scim2-server und Keycloak (`--seed 42`) |
| `kc-rt.json`, `kc-schemas.json` | Antworten von Keycloak auf `ResourceTypes` und `Schemas` |
| [`scripts/scim_probe.py`](scripts/scim_probe.py) | Probe der Prüfpunkte gegen einen SCIM-2.0-Endpunkt |
| [`scripts/kc_test.py`](scripts/kc_test.py), [`scripts/kc_add_enterprise.py`](scripts/kc_add_enterprise.py) | Einrichtung von Realm, Client und Benutzerprofil in Keycloak und Probe gegen dessen SCIM-API |
| `images.sh`, `images.out` | Digest und Erstellungsdatum der Images der Läufe (`docker image inspect`) |

## Nicht abgelegt

- Der heruntergeladene Quelltext der Kandidaten (er liegt an den Release-Tags, die der Bericht nennt) und die Metadaten
  von PyPI.
- Das Schlüsselpaar des Token-Endpunkts der Probe und der Schlüsselsatz `oauth/www/jwks.json`.
- Die Service-Provider-Konfiguration `oauth/www/spc.json`, mit der die Probe scim2-server startete; ihr Inhalt
  (`bulk.supported=false`, `filter`, `patch` und `etag` `true`) steht in `bericht.md` (Abschnitt 5). Ohne sie lässt sich
  die Probe gegen scim2-server nicht unverändert wiederholen.
- Die Aufrufe der Container (Start von Keycloak, scim2-server und i2scim) stehen im Bericht, nicht als Skript.

## Änderungen beim Ablegen

- Die Skripte lesen den Administrator von Keycloak (`KC_ADMIN`, `KC_ADMIN_PASSWORD`) und das Secret des Probe-Clients
  (`SCIM_CLIENT_SECRET`) aus der Umgebung. Im Lauf standen dort die Startwerte des Probe-Containers und ein festes
  Secret des Probe-Realms als Literale; sonst ist der Code unverändert.
- `bericht.md` ist der Bericht bis auf einen Marker `d-check:ignore` an einem Pfad im Repository von Janssen und die
  Abschnitte, die den Pfad der Arbeitsablage nannten (Kopf und Abschnitt 8): Sie nennen jetzt, was abgelegt und was nicht
  abgelegt ist. Die Rohergebnisse tragen hier dieselben Namen wie im Bericht.

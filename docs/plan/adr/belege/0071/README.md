# Belege zu ADR-0071

Laufzeiten, auf die sich [ADR-0071](../../0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) stützt. Beide
Protokolle liegen unverändert, wie der Lauf sie schrieb; sie enthalten keine Zugangsdaten. Ein Skript liegt nicht bei:
Gemessen sind die Targets des Repos selbst.

| Probe | Protokoll | Stand und Umgebung | Dauer |
|---|---|---|---|
| `make gates` | [`make-gates.log`](make-gates.log) | 2026-12-02, Rechner w3, Linux x86_64; Arbeitsbaum auf `7dff87b` mit dem Entwurf der ADR, ohne Docker; 23 von 25 stempelbaren Einheiten übernommen, zwei als Stichprobe gefahren | 41,2 s (`time`, nicht im Protokoll), Exit 0 |
| `make durchstich-ganzer-weg` | [`durchstich-ganzer-weg.log`](durchstich-ganzer-weg.log) | 2026-12-02, Rechner w3, frischer Klon; Stand nicht im Protokoll | 57 s (letzte Zeile des Protokolls), Exit 0 |

Images des Durchstichs, wie `referenzanwendung/compose.yaml` und `referenzanwendung/compose-keycloak.yaml` sie pinnen:
`postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` und
`quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3`.

Nicht gemessen: `make durchstich`, `make durchstich-keycloak`, Wiederholungen und Streuung.

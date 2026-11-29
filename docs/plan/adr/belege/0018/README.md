# Belege zu ADR-0018

| Probe | Verzeichnis | Images |
|---|---|---|
| Was ist ein `User` in Kubernetes | `kubernetes-user-1.37.3/` | `registry.k8s.io/kube-apiserver:v1.37.3@sha256:1a00343a748fe98faed757d719c4836465dfc63c96a6d3d07f2fc20397971773`, `registry.k8s.io/etcd:3.7.0-0@sha256:6ecefbe2510c4a30573a62a4d6dd175acf881ca67003fcd91849a16df7a724d5` |
| Wer handelt unter einer Vault-`entity` | `vault-entity-2.2.2/` | `hashicorp/vault:2.2.2@sha256:dfa48c2fa2b0099ccb47681ec5c4804bf5aec9d6879ecfee07ad4b92a5427ad6` |

`run.sh` startet die Container, ruft `probe.py` und räumt auf; `run.out` ist die Ausgabe des Laufs vom 2026-11-29.
Schlüssel, Zertifikate, Tokens und Kennwörter entstehen im Lauf.

## Kubernetes: was die Ausgabe zeigt

- Es gibt keine Ressource für Benutzer; `GET /api/v1/users` ist 404 (K1).
- Eine Bindung an einen Benutzernamen gelingt, ohne dass es den Benutzer gibt, auch an einen nie benutzten Namen (K3).
- Zwei Zertifikate mit gleichem `CN` und verschiedenen Schlüsseln und zwei Tokens mit verschiedener `uid` handeln unter
  demselben Benutzernamen und erhalten dieselben Rechte (K2, K4).

## Vault: was die Ausgabe zeigt

- Anmeldungen mit demselben Benutzerkonto und mit verschiedenen `secret_id` derselben AppRole ergeben dieselbe Entity
  (V1, V2).
- Anmeldedaten eines anderen Namens aus einem zweiten Mount lassen sich an dieselbe Entity binden; eine Policy an der
  Entity wirkt für beide (V3, V4).
- Je Mount trägt eine Entity höchstens einen Alias (V5).

## Was die Proben nicht belegen

- Wie ein bestimmter Cluster oder eine bestimmte Vault-Installation Anmeldungen einrichtet. Ob mehrere Menschen
  tatsächlich unter einem Namen oder einer Entity handeln, bestimmt diese Einrichtung.
- Andere Anmeldeverfahren als die genannten, etwa OIDC.

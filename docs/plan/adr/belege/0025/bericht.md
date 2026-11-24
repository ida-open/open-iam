# Ersatz für i2scim als SCIM-Testinstanz (ADR-0025, SPEC-221)

Stand: 2026-11-23. Recherche ohne Änderung am Repository. Läufe in Docker in einer Arbeitsablage außerhalb des
Repositorys (nicht abgelegt; abgelegt sind die Skripte und Rohergebnisse, siehe Abschnitt 8), Netz nur zum Ziehen von
Images und Quelltext.

## Kurzfazit

- **Empfehlung: scim2-server 0.8.7** (python-scim, Apache-2.0), Image
  `ghcr.io/python-scim/scim2-server:0.8.7@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`.
  Es ist das einzige untersuchte Produkt, das alle fünf Prüfpunkte (a) bis (e) **im Lauf** besteht, auch Prüfpunkt (c)
  mit `\"`, `\\` und `\uXXXX`. Außerdem prüft es ein **von der Harness ausgestelltes JWT** (RFC 9068) gegen eine
  JWKS-Adresse der Harness (SPEC-221 Nr. 5, ohne Umweg über den Proxy). Es meldet ETags und beantwortet ein veraltetes
  `If-Match` mit 412. Bulk lässt sich abschalten (dann 501).
- **Vorbehalte, die in ADR-0025 gehören:** ein Projekt in 0.x mit einem einzigen Maintainer, ohne `SECURITY.md` und
  ohne Advisories; Sicherheitskorrekturen kommen nur als Abhängigkeits-Updates in Releases (Renovate, „[security]“). Es
  ist ein Test-Server und kein Produktivprodukt. Derselbe Maintainer pflegt **scim2-tester** und die gemeinsame
  Bibliothek scim2-models, deshalb ist der Konformitätslauf mit scim2-tester für diesen Server **kein unabhängiges
  Orakel**.
- **Befund unabhängig vom Produkt:** scim2-tester 0.6.5 hat **keine Prüfung für Filter und Paginierung**. Prüfpunkte (c)
  und (e) sind mit diesem Werkzeug also immer `NOT_COVERED`, und `result` kann nach SPEC-221 Nr. 4 nie `PASS` werden,
  bei keinem Produkt. Die Harness braucht für (c) und (e) eigene Prüfungen oder ein zweites Werkzeug.
- **Zweite Wahl, im Moment nicht tragfähig: Keycloak 26.8.2 mit nativer SCIM-API** (Apache-2.0, offizielles Image,
  84 GitHub-Advisories, Feature seit 26.8 `DEFAULT`). Der Filter ist RFC-konform für `\"` und `\\` (Lauf), aber
  Prüfpunkt (d) **scheitert im Lauf**: Ein PATCH `replace` auf `members` ergänzt nur, statt zu ersetzen, und `remove`
  ohne Filter entfernt niemanden. Beide Fehler stehen offen als #52752 und #55307. Wird beides behoben, ist Keycloak
  der stärkere Kandidat, weil es Sicherheitskorrekturen des Herstellers hat.
- **i2scim 0.10.7, im Lauf bestätigt:** Prüfpunkt (c) ist `FAIL` (Einzelheiten unten), und die Suche auf `userName`
  unterscheidet zusätzlich Groß- und Kleinschreibung.
- Alle übrigen Server-Kandidaten scheitern laut Quelltext an Prüfpunkt (c) oder sind Bibliotheken bzw. haben eine
  verbotene Lizenz.

## 1. Kriterien (aus ADR-0025, SPEC-221, SPEC-142 Nr. 5, SPEC-196/SPEC-070)

| Nr. | Kriterium | Quelle |
|---|---|---|
| K1 | Lizenz in `LICENSE_POLICY`; die Testinstanz wird nur aufgerufen, nicht ausgeliefert, deshalb zählt ihre eigene Lizenz | SPEC-196, SPEC-070 |
| K2 | Container-Image, per Digest pinbar (offiziell oder reproduzierbar baubar) | SPEC-155 Nr. 3, SPEC-221 Nr. 1, SPEC-187 Nr. 5 |
| K3 | gepflegt, mit Sicherheitskorrekturen des Herstellers (letztes Release, Aktivität) | SPEC-142 Nr. 5, SPEC-187 Nr. 5, ADR-0025 (Trigger: 12 Monate) |
| (a) | `/ServiceProviderConfig` abrufbar, meldet `filter` und `patch` | SPEC-221 Nr. 3 |
| (b) | Anlegen, Lesen, Ersetzen, Löschen von `User` und `Group` | SPEC-221 Nr. 3 |
| (c) | `filter` auf `userName` und `externalId`, auch mit `"` und `\` im Wert (RFC 7644 §3.4.2.2: `compValue` ist ein JSON-String); dazu Operatoren und Gruppierung | SPEC-221 Nr. 3, SPEC-142 Nr. 3 |
| (d) | PATCH `add`, `remove`, `replace` auf `members` einer `Group` (RFC 7644 §3.5.2) | SPEC-221 Nr. 3 |
| (e) | Paginierung mit `startIndex`, `count`, `totalResults` | SPEC-221 Nr. 3, SPEC-142 Nr. 4 |
| K4 | Fehlerformat RFC 7644 §3.12 (`schemas`, `status` als String, `scimType`) | SPEC-143 (Klassifikation nach Status) |
| K5 | ETag: **kein Prüfpunkt**; SPEC-142 Nr. 2 nutzt `If-Match`, wenn das Ziel ETags meldet, SPEC-143 behandelt 412 | SPEC-142 Nr. 2, SPEC-143 |
| K6 | Bearer-Token bzw. Token-Endpunkt stellt die Harness (Fixture-Schlüsselpaar); sonst prüft der Proxy | SPEC-221 Nr. 5, ADR-0025 Tabelle letzte Zeile |
| K7 | ohne weiteren Dienst, Zustand je Lauf aus den Fixtures, Start innerhalb `TEST_DEADLINE_BUDGET_DEPLOYMENT` | SPEC-221 Nr. 1 a, SPEC-177 |
| K8 | Zugriffssteuerung für `SCIM-E2E-009` (sonst `notApplicable` mit Begründung); Log ohne Zugangsdaten | SPEC-151, SPEC-221 Nr. 1 b/c, SPEC-052 |

Bulk verwendet der Connector nicht (SPEC-142 Nr. 1); ein Produkt mit Bulk muss ihn abschalten können (SCIM-E2E-007,
SCIM-E2E-009).

## 2. Methode

- Quelltext je Kandidat am Release-Tag gelesen (Commit-SHA in der URL), mit Schwerpunkt auf dem Weg vom
  Filter-Token bis zum Vergleichswert.
- Lauf mit einer eigenen Probe gegen drei Instanzen (i2scim 0.10.7, Keycloak 26.8.2, scim2-server 0.8.7). Das Skript
  `scripts/scim_probe.py` bzw. `scripts/kc_test.py` prüft (a) bis (e). Die Probe legt
  Benutzer mit `userName`/`externalId` `qa"b`/`ext"1`, `bs\c`/`ext\2`, `sp" q`/`ext" 3`, `plain1`/`ext4` und
  `MixedCase`/`ExtCase` an und sucht danach mit JSON-maskierten Filtern. Dazu kommen `\u`-Escapes, Gruppierung,
  `not`, ungültige Filter, PUT, PATCH `members` (`add` als Array, `remove` mit Filter, `replace` ohne Filter, `remove`
  ohne Filter), Paging mit `count=2`, die Fehler 404/401, Bulk und ETag. Rohergebnisse: `i2-result.json`,
  `kc-result.json`, `py-result.json`.
- Zusätzlich lief scim2-tester 0.6.5 (über `ghcr.io/python-scim/scim2-cli:0.8.0@sha256:eeadcd1545f1f5f5eb07f928aa403d9eb949c34f7e7018cf44dd8ba62c42e56a`,
  denn ein eigenes Image von scim2-tester ist auf ghcr nicht öffentlich: `403`) gegen Keycloak und scim2-server, mit
  `--seed 42`. Rohergebnisse: `tester-kc.jsonl`, `tester-py.jsonl`.
- Nicht gelaufen: Janssen (Mindestanforderung 8 GB RAM, Consul, Vault, Datenbank, Traefik), WSO2 IS, Syncope,
  SCIMple, scimgateway, Casdoor; für sie gilt nur der Quelltext-Befund.

## 3. Kriterientabelle

Legende: **L** = belegt im Lauf, **Q** = belegt durch Quelltext/Doku, **✗** = nicht erfüllt, **?** = unbelegt,
**–** = entfällt (Ausschluss schon vorher). Fundstellen in Abschnitt 4 als [n].

| Kandidat (Version) | K1 Lizenz | K2 Image/Digest | K3 Pflege/Security | (a) | (b) | (c) Escapes | (d) members | (e) Paging | K4 Fehler | K5 ETag | K6 Harness-Token | K7 ohne Dienst |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **scim2-server 0.8.7** | Apache-2.0 Q [1] | ghcr, Digest L [2], Containerfile mit gepinnten Basis-Digests Q [3] | Release 2026-11-20, 29 Releases; 1 Maintainer, keine Advisories, Security nur über Renovate Q [4] | L [5] | L [5] | **L** [5][6] | **L** [5] | L [5] | L [5] | L (W/"n", 412) [7] | **L** RFC 9068 + JWKS [8] | L In-Memory [9] |
| Keycloak 26.8.2 (native SCIM-API) | Apache-2.0 Q | quay.io, Digest L [10] | Release 2026-11-05, 84 GHSA Q [11] | L (bulk false) [12] | L mit Einschränkungen [13] | **L** für `\"` `\\`; `\u` nicht aufgelöst L [14] | **✗ L**: `replace` ergänzt nur, `remove` ohne Filter wirkungslos; offen #52752, #55307 [15] | L [12] | L [12] | ✗ (`etag.supported=false`) Q [16] | ✗ nur eigene Tokens (Client Credentials am Keycloak-Endpunkt) Q [17] | L (start-dev, H2) |
| i2scim 0.10.7 (bisher) | Apache-2.0 | Docker Hub, Digest | Release 2026-11-19, Release-Hinweise mit CVEs | L | L | **✗ L** [18] | L [18] | L [18] | teilweise: `status` als Zahl L [18] | L | Q (SmallRye) | L |
| Janssen 2.6.1 (jans-scim) | Apache-2.0 Q | ghcr, AIO-Image „testing only“ Q [19] | monatliche Releases, 14 GHSA Q | ? | ? | Q für die Suche (`unescapeJson`) [20]; Operatoren nur klein geschrieben (`eq`, `and`) Q [20] | ? | ? | ? | ? | ✗ Tokens von jans-auth Q | ✗ 8 GB RAM, Consul, Vault, DB Q [19] |
| Apache SCIMple 1.0.0-M2 / main | Apache-2.0 | ✗ kein Projekt-Image (Community-Image nur von Dritten, ADR-0025 Option B) | Maven Central nur 1.0.0-M1 (2024-01) Q [21] | – | – | **✗ Q**: Wert nur `substring(1, n-1)` [22] | – | – | – | – | – | – |
| Apache Syncope 4.1.4 (SCIMv2-Erweiterung) | Apache-2.0 | Docker Hub (Core, braucht DB) | aktiv, ASF-Security | – | – | **✗ Q**: Grammatik `'"' .+? '"'`, `StringUtils.strip(right, "\"")` [23] | – | – | – | – | – | ✗ DB |
| WSO2 IS 7.3.0 (charon3 5.1.3) | Apache-2.0 | Docker Hub | aktiv | – | – | **✗ Q**: `StreamTokenizer` über URL-kodiertem Filter, nur äußere Quotes entfernt [24] | – | – | – | – | – | – |
| scimgateway 6.3.0 (plugin-loki) | MIT | Docker Hub | aktiv | – | – | **✗ Q**: `replace(/"/g, '')`, Split an `' and '`/`' or '` [25] | – | – | – | – | – | – |
| Microsoft SCIMReferenceCode (master) | MIT | ✗ kein Image | Referenzcode, keine Releases des Servers | – | – | **✗ Q**: Escape erkannt, nicht aufgelöst [26] | – | – | – | – | – | – |
| Casdoor 4.30.0 (SCIM über elimity + scim2/filter-parser 2.2.0) | Apache-2.0 | Docker Hub | aktiv | – | – | **✗ Q**: filter-parser schneidet nur die Quotes ab [27] | – | – | – | – | – | ✗ DB |
| Ping/UnboundID SCIM 2 SDK 6.1.0 | Apache-2.0 (Mehrfachlizenz) | – | aktiv | – | – | – | – | – | – | – | – | **kein Server**: „classes to help create SCIM 2 service providers“, ohne Speicher [28] |
| SCIM-SDK (Captain-P-Goldfish) 1.35.0, elimity-com/scim | BSD-3 bzw. MIT | – | – | – | – | – | – | – | – | – | – | **Bibliotheken**, kein fertiger Server |
| Zitadel 4.20.5 | **✗ AGPL-3.0** (verboten, SPEC-196) | – | – | – | – | – | – | – | – | – | – | – |

Nicht untersucht: Kanidm (eigenes SCIM-Profil), authentik (SCIM-Quelle als Eingang; die Lizenz meldet GitHub als
`NOASSERTION`), midPoint (nur SCIM-Connector).

## 4. Fundstellen

### scim2-server 0.8.7 (Empfehlung)

- [1] Lizenz: `LICENSE` am Tag; Image-Label `org.opencontainers.image.licenses="Apache-2.0"`; PyPI-Lizenz Apache 2.0.
  Repo: <https://github.com/python-scim/scim2-server/tree/4df71de6b9a9f86cf80fdf3c3b6bcf42a69a17f1>.
- [2] `docker buildx imagetools inspect ghcr.io/python-scim/scim2-server:0.8.7`: Manifest-Liste
  `sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`, amd64
  `sha256:6cd2eb115e3b9bb4532873c9f7acf23efb7e93051d30870af730ee8363cbbad7`, arm64
  `sha256:fafce028280abc8238298a7f6fa1396e6ebbf7b16d623ef3acdbbdf1d04463bb`. Das Label
  `org.opencontainers.image.revision` ist `4df71de6…` und damit der Commit des Tags `0.8.7`, erstellt am
  2026-11-20T15:35:43Z. Das Image trägt eine SLSA-Provenance von BuildKit. Es läuft als `USER nobody`.
- [3] `Containerfile` am Tag
  (<https://github.com/python-scim/scim2-server/blob/4df71de6b9a9f86cf80fdf3c3b6bcf42a69a17f1/Containerfile>):
  Basis `astral/uv:0.13.5-python3.14-trixie-slim@sha256:d8e73283…` und `python:3.14-slim-trixie@sha256:51dafde8…`,
  `uv sync --locked` mit `uv.lock`, Extras `precis`, `cursor`, `oauth`. Das Image lässt sich damit reproduzierbar aus
  dem Quelltext bauen. Laut README Z. 66-69 erscheint je Release ein Image auf ghcr.
- [4] Pflege: 29 Releases; 0.8.3 bis 0.8.7 zwischen 2026-10-25 und 2026-11-20 (PyPI). Seit 2026-08-23 mindestens
  100 Commits (Seitengrenze der API). Beiträge: `azmeuk` 248, `renovate[bot]` 23, weitere 8. GitHub Community Profile
  ohne `security`-Datei, `security-advisories` = `[]`. Sicherheitskorrekturen nur als Abhängigkeits-Updates, z. B.
  `ec34ffbd8f` „update dependency dnspython to v2.9.2 [security]“ (2026-11-18, in 0.8.7) und PR #47 „virtualenv
  vulnerability“. `doc/changelog.rst` nennt keine CVEs. Version 0.x, keine Hauptversion 1. Dieselbe Person pflegt
  scim2-models (780 Commits) und scim2-tester (314 Commits).
- [5] Lauf `py-result.json` (Image nach [2], `--bearer-token`):
  - (a) SPC meldet `filter.supported=true` (`maxResults` 1000), `patch`, `etag` und `bulk` (Voreinstellung `true`,
    abschaltbar, siehe [8]).
  - (b) Alle fünf `POST /Users` 201, PUT 200, `DELETE` 204, danach `GET` 404; Group POST/PUT/DELETE ebenso.
  - (c) Jede der sechs maskierten Suchen trifft genau den richtigen Benutzer. `externalId eq "ext4"` trifft
    `ext4`, `externalId eq "ext"4"` trifft nichts (richtig). `userName eq "mixedcase"` trifft `MixedCase`
    (`caseExact=false`), `externalId eq "extcase"` trifft nichts (`caseExact=true`). `(… or …) and active eq true`
    ergibt 2 Treffer, `not (…)` ergibt 4. Ein ungültiger und ein nicht abgeschlossener String ergeben 400
    `invalidFilter`. Auf `Group` trifft `externalId eq "g\"1"` genau einmal.
  - (d) `add` mit Array, `remove` mit `members[value eq "…"]`, `replace` ohne Filter (genau die neue Menge) und
    `remove` ohne Filter (leer) wirken richtig; die Antwort ist 204 ohne Body (RFC 7644 §3.5.2 erlaubt 204).
  - (e) Mit `count=2` kommen drei Seiten mit `startIndex` 1, 3, 5, `itemsPerPage` 2, 2, 1 und `totalResults` 5.
  - K4: 404 und 401 mit `schemas` Error und `status` als String.
  - Konformitätslauf scim2-tester 0.6.5: 309 von 309 `SUCCESS` (`tester-py.jsonl`).
- [6] Quelltext Filter: scim2-server parst mit `ScimFilter` aus scim2-models (`scim2_server/memory.py` Z. 21, 296);
  scim2-models 0.12.4 (in `uv.lock` Z. 1472-1473 gepinnt),
  <https://github.com/python-scim/scim2-models/blob/169ccf240e2f43341216d3deb901891ad11dff9d/scim2_models/path/grammar.py#L109-L112>
  `STRING: /"(?:[^"\\\x00-\x1F]|\\["\\\/bfnrt]|\\u[0-9A-Fa-f]{4})*"/` und
  [Z. 221](https://github.com/python-scim/scim2-models/blob/169ccf240e2f43341216d3deb901891ad11dff9d/scim2_models/path/grammar.py#L221)
  `return cast(str, json.loads(str(token)))`. Damit sind die JSON-Regeln vollständig umgesetzt.
  Operatoren und `and`/`or`/`not` sind unabhängig von der Groß- und Kleinschreibung (Z. 99-107, Flag `/i`); im Lauf
  ergab `userName EQ "etaguser"` 200 mit einem Treffer.
- [7] Lauf: `GET` liefert `ETag: W/"7"` und `meta.version`; PUT mit aktuellem `If-Match` 200; PUT und PATCH mit
  veraltetem `If-Match` 412 `Failed to update. Resource has changed on the server`; PUT einer `Group` mit `members` 200
  (das ist der Ersatzweg aus SPEC-142 Nr. 2).
- [8] OAuth-Lauf mit Fixture-Schlüsselpaar (RSA 2048, RS256): eine JWKS-Datei hinter einem statischen HTTP-Server,
  Start mit `--oauth-issuer https://issuer.test --oauth-audience https://scim.test/v2 --oauth-jwks-uri http://…/jwks.json --service-provider-config spc.json`.
  Ergebnisse: gültiges Token (`typ` `at+jwt`, `iss`, `aud`, `sub`, `client_id`, `iat`, `exp`, `jti`) 200; falsches
  `aud` 401 `Invalid access token: Invalid claim: 'aud'`; ohne Token 401 mit `WWW-Authenticate: Bearer`. Mit der
  SPC-Datei meldet die Instanz `bulk.supported=false`, und `POST /Bulk` ergibt 501 `Bulk is not supported`.
  `PUT /Schemas/…` ergibt 405, `POST /Roles` 404. Im Container-Log steht kein Token (0 Treffer für `eyJ`). Doku
  `doc/reference/cli.rst` Z. 71-108: Anforderungen an das Token (RFC 9068), JWKS über `--oauth-jwks-uri`;
  Z. 51-69: ohne Optionen ist jeder Endpunkt offen.
- [9] In-Memory: `doc/reference/cli.rst` Z. 1-12 („The server keeps the resources in memory. They are lost when it
  stops.“). Die Instanz ist nach etwa 3 s bereit. `--debug` loggt die WSGI-Umgebung samt `HTTP_AUTHORIZATION`
  (`scim2_server/testserver/cli.py` Z. 41-48, 174-178, 297) und darf deshalb nicht gesetzt sein.
  `--dynamic-tenants` lässt jeden Client Mandanten anlegen (cli.rst Z. 152-160) und ist ebenfalls verboten. Server:
  `ThreadingWSGIServer` aus `wsgiref` (cli.py Z. 35-38), also ein Test-Server.

### Keycloak 26.8.2 (zweite Wahl, derzeit ✗ an (d))

- [10] `quay.io/keycloak/keycloak:26.8.2`, Manifest-Liste
  `sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` (amd64 `sha256:75b5c435…`).
- [11] Releases 26.8.0 bis 26.8.2 (2026-10-01 bis 2026-11-05); `repos/keycloak/keycloak/security-advisories`: 84.
  Das Feature `SCIM_API` ist `Type.DEFAULT` in 26.8.2:
  <https://github.com/keycloak/keycloak/blob/e514445f9dcdabc5bdcf67cab56c1e49655de067/common/src/main/java/org/keycloak/common/Profile.java#L206>.
  In 26.6.0 war es `EXPERIMENTAL`, in 26.7.0 `PREVIEW`; in 26.5.0 fehlt es.
- [12] Lauf `kc-result.json`: SPC mit `filter` (`maxResults` 100), `patch`, `bulk=false`, `etag=false`. Paging über
  drei Seiten richtig. Fehlerformat RFC-konform (`status` String, `scimType` `invalidFilter`). `/Bulk` 404.
- [13] Einschränkungen (Doku `docs/documentation/server_admin/topics/scim/*.adoc` am Tag, Lauf):
  - `userName` wird klein geschrieben gespeichert (`MixedCase` wird `mixedcase`).
  - Die voreingestellte User-Profile-Regel `username-prohibited-characters` verbietet `"` und `\`
    (`UsernameProhibitedCharactersValidator.java` Z. 44); die Probe hat sie entfernt.
  - `externalId` braucht ein User-Profile-Attribut mit `kc.scim.schema.attribute` (`AbstractUserModelSchema.java`
    Z. 28).
  - PUT einer `Group` mit `members` ergibt 400 (`GroupResourceTypeProvider.java` Z. 104), sodass der Ersatzweg aus
    SPEC-142 Nr. 2 dort nicht funktioniert.
  - `externalId` einer `Group` ist nach dem Setzen unveränderlich (Herstellertest `GroupTest.java` Z. 147-158).
  - Mit scim2-tester: Discovery scheitert ohne Zuordnung zur Enterprise-Erweiterung („No extension describes
    urn:…:enterprise:2.0:User“). Danach 54 von 120 Prüfungen `ERROR`, u. a. „Display name is required“ (das Schema
    meldet `displayName` nicht als Pflicht) und 500 auf `/ResourceTypes/Group` (`tester-kc.jsonl`).
- [14] Filter: Der Lexer kennt JSON-Escapes
  (<https://github.com/keycloak/keycloak/blob/e514445f9dcdabc5bdcf67cab56c1e49655de067/scim/core/src/main/antlr4/org/keycloak/scim/filter/ScimFilterLexer.g4#L29-L34>),
  und `FilterUtils.extractCompValue` ruft `unescapeJsonString` auf
  ([Z. 64-67, 130-155](https://github.com/keycloak/keycloak/blob/e514445f9dcdabc5bdcf67cab56c1e49655de067/scim/core/src/main/java/org/keycloak/scim/filter/FilterUtils.java#L64-L155)).
  `\uXXXX` fällt dort in den `default`-Zweig und bleibt wörtlich stehen; im Lauf trifft `externalId eq "ext4"`
  nichts. Die sechs Suchen mit `\"` und `\\` treffen im Lauf alle richtig.
- [15] Lauf: Gruppe mit `{plain}`, dann `replace` `members` mit `[bslash, upper]`. Ergebnis 200, Mitglieder
  `{plain, bslash, upper}`; erwartet war `{bslash, upper}`. `remove` `members` ohne Filter ergibt 200, und alle drei
  bleiben. Ursache: `ModelSchema.replace` = `remove` + `add`
  ([Z. 109-114](https://github.com/keycloak/keycloak/blob/e514445f9dcdabc5bdcf67cab56c1e49655de067/scim/core/src/main/java/org/keycloak/scim/resource/schema/ModelSchema.java#L109-L114)),
  und der Remover für `members` iteriert nur über die übergebenen Werte; bei leerer Menge entfernt er nichts
  ([`GroupCoreModelSchema.java` Z. 148-167](https://github.com/keycloak/keycloak/blob/e514445f9dcdabc5bdcf67cab56c1e49655de067/scim/model/src/main/java/org/keycloak/scim/model/group/GroupCoreModelSchema.java#L148-L167)).
  `main` ist unverändert (letzte Änderung `dd4ae31d1b`, 2026-09-18). Offen sind
  <https://github.com/keycloak/keycloak/issues/52752> (`kind/bug`, `priority/normal`, mit der Frage „Is it a blocker
  for making the feature supported?“) und <https://github.com/keycloak/keycloak/issues/55307>; Fix-PR #55310 ist
  offen. RFC 7644 §3.5.2.3 verlangt, dass `replace` ohne Filter alle Werte ersetzt, §3.5.2.2, dass `remove` ohne Filter
  alle Werte entfernt.
- [16] `accessing-service-config.adoc` Z. 64: „ETag / resource versioning (`etag.supported` is `false`) … conditional
  requests such as `If-Match` are not honored.“
- [17] `accessing-endpoints.adoc`: Token per Client Credentials am Keycloak-Endpunkt, `aud` = SCIM-Basis-URL, Rolle
  `manage-users`. Ein fremd ausgestelltes JWT ist nicht vorgesehen. Die Harness müsste als Client am Token-Endpunkt
  von Keycloak auftreten (z. B. `private_key_jwt` mit Fixture-Schlüssel); das weicht von SPEC-221 Nr. 5 ab.

### i2scim 0.10.7 (Gegenprobe im Lauf)

- [18] Lauf `i2-result.json` (Image mit dem Digest aus SPEC-221, Voreinstellung Basic `admin`/`admin`):
  - `userName eq "qa\"b"`, `"bs\\c"`, `externalId eq "ext\"1"` und `"ext\\2"` treffen 0 Mal, obwohl die Benutzer
    existieren.
  - `userName eq "sp\" q"` ergibt 400 „attribute 'q\"' has no comparison operator“.
  - Gruppierung mit einem maskierten Wert ergibt 400 „missing close ')' bracket“.
  - Der **ungültige** Filter `userName eq "qa"b"` trifft `qa"b`, und der nicht abgeschlossene String ergibt 200 statt
    400.
  - `userName eq "mixedcase"` trifft `MixedCase` nicht (RFC 7643: `userName` `caseExact=false`).
  - Fehler 404 mit `"status": 404` als Zahl (RFC 7644 §3.12: String).
  - PATCH `members` (alle vier Formen) und Paging richtig.
  - Im Log steht `***************Authorization header: Basic YWRtaW46YWRtaW4=`.
  - Quelltextbefund: `keycloak-i2scim.md` B2 (Tag-Commit `ada24e8ca3ee4dc2b0115cf81d2a7f14f36b5b9a`).

### Übrige Kandidaten

- [19] Janssen: `docs/janssen-server/install/docker-install/quick-start.md` am Tag v2.6.1 (Commit <!-- d-check:ignore (Pfad im Repository von Janssen am Tag v2.6.1, nicht in diesem) -->
  `ed46610617f8fd01fb8be439a31a49fe83a6c764`): „This image is for testing and development purposes only“,
  Systemanforderung „8 GB RAM, 4 CPU, 20 GB Disk“, Start dauert „~3–5 minutes“, mit Consul, Vault, MySQL/PostgreSQL und
  Traefik.
- [20] <https://github.com/JanssenProject/jans/blob/ed46610617f8fd01fb8be439a31a49fe83a6c764/jans-scim/server/src/main/antlr4/io/jans/scim/service/antlr/scimFilter/antlr4/ScimFilter.g4#L9-L53>:
  `compareop : 'eq' | 'ne' | …` (nur klein; RFC 7644 §3.4.2.2: „case insensitive“), `CHAR` mit JSON-Escapes.
  `SubFilterGenerator.java` Z. 69-70: `StringEscapeUtils.unescapeJson(compValue)` auf dem Suchweg.
  `MatchFilterVisitor.java` Z. 76-79 (Abgleich im Speicher, z. B. für PATCH-Pfadfilter) entfernt nur die Quotes.
- [21] <https://repo1.maven.org/maven2/org/apache/directory/scimple/scim-core/maven-metadata.xml>: einzige Version
  `1.0.0-M1`, `lastUpdated` 20240118. Git-Tag `v1.0.0-M2` (Commit `fe17d130…`, 2025-02-20) ohne Artefakt auf Maven
  Central.
- [22] <https://github.com/apache/directory-scimple/blob/fe17d130263859e84b3b826680a0f5219c1356be/scim-spec/scim-spec-schema/src/main/java/org/apache/directory/scim/spec/filter/ExpressionBuildingListener.java#L155-L158>:
  `return jsonValue.substring(1, jsonValue.length() - 1);`; in `main` (`eb89cd589c51f08f75791d3f11ce0a29dc1d09e0`)
  unverändert. Der Lexer (`imports/Json.g4`) erkennt Escapes, löst sie aber nicht auf.
- [23] <https://github.com/apache/syncope/blob/32aaac41c51c4b6495e1a9fb937e82970632ebff/ext/scimv2/logic/src/main/antlr4/org/apache/syncope/core/logic/scim/SCIMFilter.g4#L42-L75>
  (`criteria : '"' .+? '"';`, `ANY : ~('"' | …)`, `WS : ' ';`) und `SearchCondVisitor.java` Z. 326
  (`StringUtils.strip(right, "\"")`).
- [24] WSO2 IS 7.3.0 (`product-is` `11e227bd…`) bindet `identity-inbound-provisioning-scim2` 3.6.17 ein (pom Z. 2721),
  dieses charon3 5.1.3 (pom Z. 345, Commit `95cd14ab…`).
  <https://github.com/wso2/charon/blob/97980d38b0806ee65ec9f0f7e75da3df19c77db1/modules/charon-core/src/main/java/org/wso2/charon3/core/utils/codeutils/FilterTreeManager.java#L54-L67>:
  `URLEncoder.encode(filterString)`, danach `StreamTokenizer`; Z. 355-360 `removeStartingAndEndingQuotes` ohne
  Unescape; Werte mit ` and ` oder ` or ` zerfallen in Tokens. In 5.1.5 ist der Code inhaltlich gleich.
- [25] <https://github.com/jelhub/scimgateway/blob/910f2bfcdb5334c8e30d5305babdbfa534e6f23c/lib/scimgateway.ts#L1796>:
  `o.value = decodeURIComponent(arrFilter.slice(2).join(' ').replace(/"/g, ''))`; Z. 1753-1754 Split an `' and '`
  und `' or '`.
- [26] <https://github.com/AzureAD/SCIMReferenceCode/blob/d8f1232b758fda1a25a6dd1cc30101299aad51cf/Microsoft.SystemForCrossDomainIdentityManagement/Protocol/FilterExpression.cs#L752-L790>:
  Ein `"` nach `\` gilt als maskiert, der Puffer bleibt aber unverändert (`input.Substring(1, index - 1)`). `\\"` am
  Ende wird falsch gelesen.
- [27] Casdoor `go.mod` Z. 39 und 76 am Tag v4.30.0 (`3ca9d111…`): `elimity-com/scim` (Stand 2023-04) und
  `scim2/filter-parser/v2 v2.2.0`.
  <https://github.com/scim2/filter-parser/blob/c1804a6eb74d5836a5423c3ec1f26197a3486e13/attrexp.go#L83-L87>:
  `strings.TrimPrefix(str, "\"")` und `TrimSuffix` ohne Unescape, obwohl die Grammatik `'\' Escaped` kennt
  (`internal/spec/grammar.pegn` Z. 59-62).
- [28] <https://github.com/pingidentity/scim2/blob/6cc9fb08957b703a21a3309bc084041bf663a25f/README.md>: Z. 69
  `scim2-sdk-server` „classes to help create SCIM 2 service providers“, Z. 208-214 Lizenzen (Apache-2.0, GPLv2,
  LGPLv2.1, UnboundID Free Use).
- scim2-tester ohne Filter und Paging:
  <https://github.com/python-scim/scim2-tester/tree/2c143c0a6122125bc588694a47fb9c7184f2430a/scim2_tester/checkers>
  enthält nur Discovery, CRUD, Attribut-Auswahl und PATCH. Die Tags von `scim2 test --help` sind `crud*`,
  `discovery`, `misc`, `patch*`, `resource-types`, `schemas` und `service-provider-config`.

## 5. Empfehlung

**scim2-server 0.8.7**, Apache-2.0,
`ghcr.io/python-scim/scim2-server:0.8.7@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`
(Quelle `https://github.com/python-scim/scim2-server`, Tag-Commit `4df71de6b9a9f86cf80fdf3c3b6bcf42a69a17f1`).

Start der Testinstanz (je Lauf ein frischer Container):

```text
scim2-server --hostname 0.0.0.0 --port 8080 \
  --oauth-issuer <Issuer der Harness> --oauth-audience <SCIM-Basis-URL> \
  --oauth-jwks-uri <JWKS der Harness> \
  --service-provider-config /cfg/spc.json        # bulk.supported=false, filter/patch/etag true
  # nicht: --debug, --dynamic-tenants, --bearer-token, --basic-auth
```

Optional, für die Strenge von SPEC-142 („weitere Typen und Schemaerweiterungen gibt es nicht“): Mit `--schema` und
`--resource-type` lassen sich nur die Kern-Schemata `User` und `Group` ausliefern. Voreingestellt ist zusätzlich die
Enterprise-Erweiterung (`cli.rst` „Serve other resource types“); den Connector stört sie nicht.

Begründung: Die Kriterien K1, K2, (a) bis (e), K4 bis K7 sind im Lauf erfüllt. K3 ist nur schwach erfüllt, nicht
schwächer als bei i2scim: Releases sind regelmäßig, Abhängigkeits-Sicherheitsupdates kommen über Renovate, es gibt
keine Advisories und keine Support-Politik. K8 ist ohne Zugriffssteuerung, also `SCIM-E2E-009` `notApplicable`.

Restrisiken:

1. **Unabhängigkeit des Orakels.** Server, Konformitätswerkzeug und das Modell darunter stammen von einem Maintainer.
   Liest scim2-models den Standard falsch, bestehen Server und scim2-tester zusammen. Gegenmittel: (c) und (e) prüft
   eine Harness-eigene Prüfung, die scim2-models nicht verwendet (ohnehin nötig, siehe Befund oben). Optional prüft
   ein zweites Werkzeug quer (scim-sanity, MIT, oder die scimply-Suite, MIT; beide nicht ausgeführt).
2. **Bus-Faktor 1**, 0.x, kein Produktivprodukt. Der Trigger „zwölf Monate ohne Release“ gilt weiter.
3. **Kein Rechtemodell:** Jedes gültige Token darf alles, was das SPC erlaubt. `SCIM-E2E-009` ist nicht entscheidbar.
   Die Abgrenzungen, die sich dennoch zeigen lassen (Bulk 501, `/Schemas` 405, fremde Typen 404), gehören als
   Begründung in den `notApplicable`-Eintrag.
4. **Python-WSGI-Testserver:** Lastverhalten und Timeouts sind nicht produktnah; die Fehlerinjektion liegt ohnehin am
   Proxy.

## 6. Änderungen in ADR-0025 und SPEC-221 (Vorschlag)

ADR-0025 hat Status `Proposed` und ist damit noch nicht immutable (AGENTS.md §3.5); die Änderung kann am Ort
geschehen. Die Spezifikation darf keine ADR nennen (Decken-Regel).

### ADR-0025

- **Entscheidung:** „scim2-server als Referenz-Testinstanz …“ statt i2scim. Nr. 1 neu: Produkt, Lizenz, Image und
  Digest wie in Abschnitt 5; In-Memory, frischer Container je Lauf; Startoptionen und Verbote wie in Abschnitt 5;
  Token der Harness nach RFC 9068 (`typ` `at+jwt`, Claims `iss`, `aud`, `sub`, `client_id`, `iat`, `exp`, `jti`)
  über `--oauth-jwks-uri`.
- **Nr. 2 Konformitätslauf:** scim2-tester deckt (a), (b) und (d) ab; für (c) und (e) hat 0.6.5 keine Prüfung. Diese
  beiden Punkte prüft ein Harness-eigener Prüfsatz (feste Fälle wie in Abschnitt 2: maskierte Werte mit `\"`, `\\`,
  `\uXXXX`, Wert mit Leerzeichen nach maskiertem Quote, Gruppierung, `not`, ungültiger Filter mit 400
  `invalidFilter`, Paging mit `count` unter `totalResults`). Er stützt sich nicht auf scim2-models. Ohne diesen
  Prüfsatz ist `result` bei jedem Produkt nie `PASS`. Das Werkzeug-Image ist `ghcr.io/python-scim/scim2-cli:0.8.0@sha256:eeadcd15…`
  (enthält scim2-tester 0.6.5); ein eigenes Image von scim2-tester ist nicht öffentlich.
- **Nr. 4 Tabelle neu**, je Zeile Befund, Prüfung, Folge:
  - SPC: `filter`, `patch` und `etag` wahr, `bulk` voreingestellt wahr und per SPC-Datei falsch; Prüfpunkt (a)
    prüft zusätzlich `bulk.supported=false`.
  - PATCH `members`: belegt im Lauf, Prüfpunkt (d).
  - Filter: belegt durch Quelltext (`grammar.py` Z. 112, 221) und Lauf, Prüfpunkt (c).
  - ETag: `W/"n"`, 412 bei veraltetem `If-Match`; der Connector nutzt `If-Match` (SPEC-142 Nr. 2).
  - PATCH-Antwort 204 ohne Body; der Connector liest danach den Zustand (Verifikation).
  - Token: belegt im Lauf; `SCIM-E2E-001` mit gültigem, `SCIM-E2E-005` mit ungültigem Token.
  - Log: ohne `--debug` kein `Authorization` im Log (Lauf). Die Canary-Ausnahme für das Log der Testinstanz entfällt.
  - Sicherheitskorrekturen: nur Release-Notizen und Renovate-Updates, keine Advisories.
  - Zugriffssteuerung: keine, also `SCIM-E2E-009` `notApplicable` mit Begründung.
- **Verglichene Alternativen:** A (i2scim) mit dem Laufbefund aus [18]. Neu: Keycloak native SCIM-API mit dem
  Laufbefund (d) aus [15], ohne ETag, Tokens nur von Keycloak. Neu: Janssen (schwer, Operatoren nur klein, nicht
  gelaufen). B (SCIMple) ergänzt um (c) nach [22]. Neu: Syncope, WSO2, scimgateway, Casdoor, Microsoft mit (c) nach
  Quelltext. Ping-SDK, SCIM-SDK und elimity sind Bibliotheken; Zitadel ist AGPL.
- **Konsequenzen:** Der Negativpunkt „mit 0.10.7 an (c) erwartet `FAIL`“ entfällt. Neu als Negativpunkte: das Orakel
  ist nicht unabhängig (Restrisiko 1), es gibt einen Harness-eigenen Prüfsatz für (c) und (e), Bus-Faktor 1.
- **Re-Evaluierungs-Trigger:** Die i2scim-spezifischen Punkte entfallen bzw. werden auf scim2-server umgeschrieben
  (zwölf Monate ohne Release, Advisory ab CVSS 7,0 ohne Korrektur in 90 Tagen, Lizenzwechsel). Neu:
  - „Keycloak behebt #52752 und #55307 (PATCH `replace`/`remove` auf `members`) in einer Version, für die der
    Hersteller Sicherheitskorrekturen bereitstellt“: dann Keycloak als Testinstanz prüfen, weil dort Advisories
    erscheinen.
  - „scim2-tester erhält Prüfungen für Filter oder Paginierung“: dann den eigenen Prüfsatz gegen das Werkzeug
    abgleichen.
- **Geschichte:** Zeile für die Änderung.

### SPEC-221 (und Folgestellen)

- **Nr. 1:** Produkt scim2-server, Image `ghcr.io/python-scim/scim2-server`, Version 0.8.7, Digest der Manifest-Liste
  `sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`. Quelle der Sicherheitskorrekturen sind
  die Releases des Projekts mit ihren Abhängigkeits-Updates, ohne Advisories und ohne Support-Politik; „jüngste mit
  Sicherheitskorrekturen“ ist damit das jüngste Release.
  - a) In-Memory-Speicher des Kommandos `scim2-server`, kein weiterer Container. Der Zustand geht beim Stopp verloren,
    jeder Lauf hat einen frischen Container, der Zustand entsteht aus den Fixtures über die API. Ressourcentypen
    `User` und `Group`; wenn gewünscht, über `--schema`/`--resource-type` auf die Kern-Schemata beschränkt.
  - b) Härtung: ausschließlich `--oauth-issuer`, `--oauth-audience`, `--oauth-jwks-uri` der Harness; weder
    `--bearer-token` noch `--basic-auth`, `--dynamic-tenants` oder `--debug`. Die SPC-Datei schaltet `bulk` ab.
  - c) Log: Das Log der Testinstanz enthält ohne `--debug` keine Zugangsdaten. Die Ausnahme für die Canary-Suche
    (`SEC-14`) entfällt, ein Treffer dort ist ein Befund.
  - d) Die Version für den Bericht kommt aus der Harness-Konfiguration (sie entspricht dem Label
    `org.opencontainers.image.version` des Images).
- **Nr. 3:**
  - Werkzeug: scim2-tester 0.6.5 im Image `ghcr.io/python-scim/scim2-cli:0.8.0` mit Digest, für (a), (b) und (d).
    Für (c) und (e) ein fester Prüfsatz der Harness (Fälle wie oben), weil scim2-tester sie nicht prüft.
  - (a) erweitert um „meldet `bulk` als nicht unterstützt“.
  - Der Satz „für i2scim 0.10.7 ist Prüfpunkt (c) … als `FAIL` erwartet …“ entfällt.
  - Der Satz zum normalisierenden Proxy entfällt oder bleibt als allgemeine Folge: Ein Produkt, das (c) nicht besteht,
    fällt nach Nr. 2 aus.
- **Nr. 4:** In `checks` zählt der Prüfsatz der Harness für (c) und (e) wie ein Werkzeugergebnis. Der Bericht nennt
  `tool` je Prüfpunkt oder führt ein zweites Werkzeugfeld.
- **Nr. 5:** Das Token ist ein JWT-Access-Token nach RFC 9068 (`typ` `at+jwt`; `iss`, `aud`, `sub`, `client_id`,
  `iat`, `exp`, `jti`), signiert mit dem Fixture-Schlüsselpaar. Die Harness stellt den öffentlichen Schlüssel als
  JWKS über HTTP im Testnetz bereit. Das Produkt prüft das Token selbst; der Proxy prüft nicht.
- **SPEC-142 Nr. 5:** „Die Referenz-Testinstanz … ist scim2-server …“.
- **SPEC-151 `SCIM-E2E-009`:** Die Regel „unterstützt das Produkt keine Zugriffssteuerung, steht der Fall als
  `notApplicable`“ greift. Die Begründung nennt die belegbaren Abgrenzungen (Bulk 501, Schemas 405, fremde Typen 404).
- **Historie** der Spezifikation: neue Zeile, ohne ADR-Verweis.
- **Belegdatei:** `keycloak-i2scim.md` Teil B bleibt als Begründung des Ausfalls von i2scim. Diese Datei ergänzt sie.

## 7. Alternative „normalisierender Proxy vor i2scim“ (nur falls scim2-server abgelehnt wird)

Was der Proxy tun müsste:

1. Jeden `filter` (Query-Parameter und `POST /.search`) und jeden PATCH-`path` mit Wertfilter nach der ABNF von
   RFC 7644 §3.4.2.2 parsen. Dazu gehören JSON-Strings mit allen Escapes, Operatoren ohne Rücksicht auf Groß- und
   Kleinschreibung, `not (…)`, Gruppierung und `valuePath`. Ungültige Filter beantwortet der Proxy selbst mit 400
   `invalidFilter`, denn i2scim nimmt nach [18] ungültige Filter an.
2. Werte **ohne** `"` und ohne Steuerzeichen kann der Proxy unmaskiert an i2scim geben (i2scim liest den Inhalt
   wörtlich): `"a\\b"` wird `"a\b"`.
3. Werte **mit** `"` sind in der Sprache von i2scim nicht ausdrückbar, weil i2scim bei jedem `"` umschaltet. Für sie
   muss der Proxy eine Obermenge abfragen (z. B. den Teil ohne diesen Vergleich, `pr` oder ein Präfix bis zum Quote),
   die Antwort selbst nachfiltern und `totalResults`, `startIndex` und `itemsPerPage` selbst neu berechnen. Das
   Paging muss er über alle Seiten von i2scim hinweg selbst führen.
4. `userName` ohne Rücksicht auf Groß- und Kleinschreibung vergleichen (i2scim tut es nicht, [18]). Das geht nur mit
   demselben Nachfiltern.
5. `status` im Fehlerkörper in einen String umschreiben (RFC 7644 §3.12).

Risiken:

- Der Proxy wird zur Teil-Implementierung der SCIM-Filtersemantik. Das ist Option D (eigener Fake) in kleinerem
  Umfang: Lesen Proxy und Connector den Standard gleich falsch, besteht der Lauf trotzdem. Das ist genau der Einwand
  aus ADR-0025 gegen Option D.
- Nachfiltern mit Paging ist fehleranfällig: Seitengrenzen, `totalResults` und Konsistenz bei gleichzeitigen
  Änderungen sind nicht atomar. Der Fall `SCIM-E2E-004` (Seitenfehler mitten im Lesen) wird mehrdeutig, weil der
  Proxy selbst mehrere Seiten liest.
- Der Proxy ist eigener Code mit eigener Prüfpflicht. Seine Filterlogik bräuchte eigene Tests gegen die ABNF, und der
  Konformitätslauf würde Proxy und i2scim zusammen bewerten, nicht das Produkt.
- Die übrigen Schwächen von i2scim bleiben: das Token im Log, die Voreinstellung Root `admin`/`admin`.

Bewertung: Der Proxy ist teurer und schwächer als der Wechsel zu scim2-server, das die Punkte ohne Nachbau erfüllt.

## 8. Artefakte der Recherche

Abgelegt unter `belege/0025/`:

- `scripts/scim_probe.py` und `scripts/kc_test.py` (Probe), `scripts/kc_add_enterprise.py`;
- `py-result.json`, `kc-result.json`, `i2-result.json` (Lauf-Rohdaten), `tester-py.jsonl` und `tester-kc.jsonl`
  (scim2-tester).

Nicht abgelegt (die Arbeitsablage der Recherche liegt außerhalb des Repositorys):

- `oauth/www/jwks.json` (Schlüsselsatz des Token-Endpunkts der Probe; der private Fixture-Schlüssel ist gelöscht) und
  `oauth/www/spc.json` (Service-Provider-Konfiguration der Testinstanz; ihr Inhalt, `bulk.supported=false` und
  `filter`, `patch` und `etag` `true`, steht in Abschnitt 5);
- `src/` mit den Quelltext-Klonen an den genannten Commits (sie liegen an den Release-Tags der genannten
  Repositorys).

Alle Container (`scimtest-*`) und das Netz `scimtest-net` sind entfernt.

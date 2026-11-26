# ADR-0025: Testinstanz der SCIM-Integrations-E2E

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
[`LH-RB-08`](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
[`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0024](0024-testumgebungen-der-cloud-ziele.md)

**Schärft:** [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung),
[`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e),
[`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)

## Kontext

[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) verlangt für einen
ausgelieferten SCIM-Connector Integrations-E2E gegen eine reale SCIM-Testinstanz (Service Provider), reproduzierbar und
mit deterministischen Fixtures; [`LH-RB-08`](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard) bindet die
Anbindung an SCIM 2.0 (RFC 7642, RFC 7643, RFC 7644). Die Gates laufen ohne Netz und ohne produktive Zugangsdaten
([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)), und Images werden per Digest
gepinnt ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3).
[`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 nennt Kriterien
für einen quelloffenen SCIM-Server als Container (Lizenz nach
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten), SCIM 2.0 mit `filter`, PATCH und
Service-Provider-Konfiguration, Sicherheitskorrekturen des Herstellers). Ohne benanntes Produkt sind die E2E-Läufe
nicht reproduzierbar, und die Fehlerinjektion ist nicht entscheidbar.

Die Fälle der Szenarien [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien) setzen
Zustände voraus, die ein fertiges Produkt nicht auf Anforderung erzeugt: eine Antwort 429 mit `Retry-After` in vier
Ausprägungen (`SCIM-E2E-003`), ein Verbindungsabbruch nach der Zielwirkung (`SCIM-E2E-002`), einen Seitenfehler mitten
im Lesen (`SCIM-E2E-004`), ein verworfenes Attribut (`SCIM-E2E-006`) und das Journal der Zielanfragen (`SCIM-E2E-007`).
Dieselbe Lage lösen die Cloud-Ziele mit einem Fault-Proxy des gemeinsamen Target-Fake-Rahmens
([ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
[`SPEC-205`](../../../spec/spezifikation.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 7); die
Fehlerinjektion hängt deshalb unabhängig vom Produkt am Proxy.

Der Prüfpunkt, an dem die Kandidaten auseinanderfallen, ist der Filter: RFC 7644 Abschnitt 3.4.2.2 führt den
Vergleichswert als JSON-String, ein Wert mit `"` oder `\` kommt also maskiert an. Gesichtet sind am 2026-11-23 die
Server und Bibliotheken der Optionen unten nach Quelltext am Release-Tag; drei liefen mit einer eigenen Probe der
Prüfpunkte (a) bis (e) aus
[`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)
Nr. 3 (i2scim 0.10.7, Keycloak 26.8.2, scim2-server 0.8.7), zwei davon zusätzlich mit scim2-tester 0.6.5. Unabhängig
vom Produkt gilt: scim2-tester 0.6.5 hat keine Prüfung für Filter und Paginierung, die Prüfpunkte (c) und (e) blieben
mit ihm allein bei jedem Produkt `NOT_COVERED`. Seine Prüfung der Service-Provider-Konfiguration prüft Abruf, Schema und
die Ablehnung schreibender Methoden, nicht die gemeldeten Fähigkeiten (im Lauf gegen scim2-server liest keine der 309
Prüfungen `filter.supported`, `patch.supported` oder `bulk.supported`), und ein Orakel für PATCH auf `members` mit
`replace` und `remove` ohne Filter ist für es nicht belegt; die Prüfpunkte (a) und (d) deckte es mit ihm allein nicht
ab.

Die Läufe vom 2026-11-23, auf die sich diese ADR stützt, liefen mit diesen Images (Manifest-Liste); Bericht, Skripte
und Rohergebnisse liegen unter [`belege/0025/`](belege/0025/README.md):

| Lauf | Image | Rohergebnis |
|---|---|---|
| eigene Probe (a) bis (e), scim2-server 0.8.7 | `ghcr.io/python-scim/scim2-server:0.8.7@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f` | `py-result.json` |
| eigene Probe, Keycloak 26.8.2 | `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` | `kc-result.json` |
| eigene Probe, i2scim 0.10.7 | `independentid/i2scim-universal:0.10.7@sha256:4e64a85970ce57024cfa6d4508e7ae7f7e6340c51935d0e1146292321d094c6c` | `i2-result.json` |
| scim2-tester 0.6.5 gegen scim2-server und Keycloak, `--seed 42` | `ghcr.io/python-scim/scim2-cli:0.8.0@sha256:eeadcd1545f1f5f5eb07f928aa403d9eb949c34f7e7018cf44dd8ba62c42e56a` | `tester-py.jsonl`, `tester-kc.jsonl` |

Aussagen über die übrigen Kandidaten stützen sich nur auf den Quelltext am Release-Tag, nicht auf einen Lauf.

Die Images tragen laut `docker image inspect` (Abfrage am 2026-11-24, [`images.out`](belege/0025/images.out)) diese
Erstellungsdaten: scim2-server 0.8.7 am 2026-11-20 (15:35 UTC), scim2-cli 0.8.0 am 2026-11-17 und i2scim 0.10.7 am
2026-11-19. Der Digest ist der der Manifest-Liste aus der Tabelle; für Keycloak liegt kein Erstellungsdatum bei.

Entscheidungsdruck: Ohne benanntes Produkt hat der Pflichtfall von
[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) keinen Gegenstand, und ein
Produkt, das SCIM 2.0 nur teilweise spricht, ließe den Connector gegen eine Abweichung vom Standard bestehen, statt
gegen den Standard.

## Entscheidung

Wir wählen **scim2-server als Referenz-Testinstanz, per Digest gepinnt, mit einem Konformitätslauf als Vorbedingung
der SCIM-Integrations-E2E (scim2-tester für den Prüfpunkt (b), ein eigener Prüfsatz der Harness ohne scim2-models für
(a), (c), (d) und (e)) und der Fehlerinjektion über den gemeinsamen Fault-Proxy**
([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)).

1. **Produkt.** scim2-server (Apache-2.0, Projekt python-scim, Python), Image `ghcr.io/python-scim/scim2-server`,
   Version 0.8.7 mit dem Digest der Manifest-Liste
   `sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f`. Die Testinstanz nutzt den
   In-Memory-Speicher ohne weiteren Container; jeder Lauf startet einen frischen Container, und der Zustand entsteht
   aus den Fixtures über die API. Die Version folgt der Regel aus [`SPEC-187` Nr.
   3](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung); weil das Projekt weder
   Security Advisories noch eine Support-Politik veröffentlicht, ist die Quelle der Sicherheitskorrekturen das jüngste
   Release mit seinen Abhängigkeits-Updates.
   - a) Härtung: Die Instanz startet nur mit `--oauth-issuer`, `--oauth-audience` und `--oauth-jwks-uri` der Harness
     und mit der Service-Provider-Konfiguration der Harness, die `bulk` abschaltet. Nicht gesetzt sind
     `--bearer-token`, `--basic-auth`, `--dynamic-tenants` (jeder Client legte Mandanten der
     Testinstanz an) und `--debug` (das Log enthielte den Header `Authorization`). Ohne eine Option zur
     Authentisierung wäre jeder Endpunkt offen.
   - b) Token: Die Harness stellt ein JWT-Access-Token nach RFC 9068 mit einem Fixture-Schlüsselpaar aus und den
     öffentlichen Schlüssel als JWKS im Testnetz bereit; die Instanz prüft das Token selbst.
   - c) Transport: Die Instanz spricht nur HTTP. Die TLS-Verbindung des Connectors mit dem Zertifikat der Test-PKI
     endet am Fault-Proxy, der im isolierten Testnetz weiterleitet
     ([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)
     Nr. 1 c)).
2. **Konformitätslauf als Vorbedingung.** Vor dem ersten Szenario prüft die Harness die Testinstanz über den Proxy ohne
   Injektion auf die Punkte, die der Connector braucht: (a) Service-Provider-Konfiguration mit `filter` und `patch`,
   `bulk` nicht unterstützt; (b) Anlegen, Lesen, Ersetzen und Löschen von `User` und `Group`; (c) Suche mit Filter
   samt Maskierung, `\uXXXX`, Groß- und Kleinschreibung, Gruppierung, `not` und ungültigen Filtern; (d) PATCH auf
   `members`; (e) Paginierung.
   - a) Werkzeug für (b) ist scim2-tester 0.6.5 (Apache-2.0) im Image `ghcr.io/python-scim/scim2-cli:0.8.0`, per
     Digest gepinnt; ein eigenes Image von scim2-tester ist nicht öffentlich.
   - b) Für (a), (c), (d) und (e) führt die Harness einen eigenen, festen Prüfsatz aus, der nicht auf scim2-models
     aufbaut, der Bibliothek unter scim2-server und scim2-tester: Er liest die gemeldeten Fähigkeiten der
     Service-Provider-Konfiguration (`filter` und `patch` unterstützt, `bulk` nicht), kodiert jeden Filter selbst nach
     RFC 7644 und liest nach jedem PATCH auf `members` die Gruppe, auch nach `replace` und `remove` ohne Filter.
   - c) Das Ergebnis steht im Berichtsfeld `conformance`, je Prüfpunkt mit `result` und `source` (`tool` oder
     `harness`). Ein nicht bestandener Lauf ist `ERROR` (Exit 2), kein Szenario läuft. Dann fällt dieses Produkt aus,
     und das Kriterienverfahren aus
     [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 greift für
     ein anderes Produkt.
3. **Fehlerinjektion und Journal über den Proxy.** Abbruch, Latenz, 429, 5xx, Seitenfehler, Weiterleitungen, das
   Verändern eines Attributs und das Journal der Zielanfragen stammen aus dem Fault-Proxy des Target-Fake-Rahmens, nicht
   aus dem Produkt. Aussteller des Bearer-Tokens und Token-Endpunkt ist die Harness; der Proxy prüft das Token nicht.
4. **Eigenschaften von scim2-server 0.8.7 und ihre Prüfung je Lauf.** Gelesen sind Quelltext und Dokumentation
   (`doc/reference/cli.rst`) am Tag 0.8.7 und der Quelltext von scim2-models 0.12.4, das `uv.lock` des Tags pinnt;
   gelaufen sind am 2026-11-23 die eigene Probe und scim2-tester (309 von 309 Prüfungen `SUCCESS`). Die Prüfung je Lauf
   ist der Konformitätslauf. Jede Eigenschaft hat eine Prüfung und eine Folge:

| Eigenschaft | Befund aus Quelltext, Dokumentation und Lauf | Prüfung je Lauf | Folge bei Nichterfüllung |
|---|---|---|---|
| Service-Provider-Konfiguration (RFC 7644) mit `filter` und `patch`, ohne Bulk | belegt im Lauf: `filter` und `patch` unterstützt; `bulk` voreingestellt unterstützt, mit der Datei der Harness nicht, `POST /Bulk` ergibt dann 501; `etag` meldet die Datei ebenfalls, ein Prüfpunkt ist es nicht | Prüfpunkt (a), Prüfsatz der Harness | `ERROR`, Produkt fällt aus (Nr. 2) |
| Anlegen, Lesen, Ersetzen, Löschen von `User` und `Group` | belegt im Lauf | Prüfpunkt (b), scim2-tester | `ERROR`, Produkt fällt aus |
| Filter mit maskierten Werten nach RFC 7644 Abschnitt 3.4.2.2 | belegt: Die Grammatik von scim2-models liest den Vergleichswert als JSON-String (`scim2_models/path/grammar.py`); im Lauf treffen alle maskierten Suchen genau den richtigen Benutzer, `\uXXXX` wird aufgelöst, Operatoren gelten ohne Rücksicht auf Groß- und Kleinschreibung, ungültige Filter ergeben 400 `invalidFilter` | Prüfpunkt (c), Prüfsatz der Harness | `ERROR`, Produkt fällt aus |
| PATCH (`add`, `remove`, `replace`) auf `members` | belegt im Lauf, auch `replace` und `remove` ohne Filter; die Antwort ist 204 ohne Body, der Connector liest den Zustand danach ohnehin (Verifikation) | Prüfpunkt (d), Prüfsatz der Harness | `ERROR`, Produkt fällt aus |
| Paginierung mit `startIndex`, `count` und `totalResults` | belegt im Lauf | Prüfpunkt (e), Prüfsatz der Harness | `ERROR`, Produkt fällt aus |
| Prüfung des Tokens der Harness (RFC 9068, JWKS der Harness) | belegt im Lauf: gültiges Token angenommen, falsche Audience und fehlendes Token mit 401 abgewiesen | `SCIM-E2E-001` mit gültigem, `SCIM-E2E-005` mit ungültigem Token | `ERROR` der Testumgebung, Produkt fällt aus |
| Log ohne Zugangsdaten | belegt im Lauf: ohne `--debug` kein Token im Container-Log | Canary-Suche `SEC-14` schließt das Log der Instanz ein | Ein Treffer ist ein Befund |
| Zugriffssteuerung | keine: Jedes gültige Token darf alles, was die Service-Provider-Konfiguration erlaubt | `SCIM-E2E-009` steht als `notApplicable` mit Begründung und den belegten Abgrenzungen (`POST /Bulk` 501, `PUT` auf `/Schemas/…` 405, `POST /Roles` 404) | Die Eskalation am Ziel ist für diese Instanz nicht nachweisbar (Konsequenzen) |
| Sicherheitskorrekturen des Herstellers | belegt über die Releases (zuletzt 0.8.7 vom 2026-11-20), Sicherheitskorrekturen nur als Abhängigkeits-Updates; das Projekt veröffentlicht weder Security Advisories noch eine Support-Politik | Quelle im Bericht, Prüfung bei Aufnahme und im Lizenz- und Advisory-Gate ([`SPEC-073`](../../../spec/spezifikation.md#spec-073--sbom-supply-chain-gates)) | Kriterium aus [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 verletzt; anderes Produkt |
| Speicher ohne weitere Dienste, Zustand je Lauf aus den Fixtures | belegt: In-Memory laut Dokumentation, bereit nach etwa 3 s im Lauf | Start und Bereitschaft innerhalb `TEST_DEADLINE_BUDGET_DEPLOYMENT` ([`SPEC-177`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) | `ERROR`, Produkt fällt aus |

Der Konformitätslauf mit scim2-tester ist für diesen Server kein unabhängiges Orakel: Server, Werkzeug und die
gemeinsame Bibliothek scim2-models pflegt derselbe Maintainer, und liest scim2-models den Standard falsch, bestehen
Server und Werkzeug zusammen. Für (a), (c), (d) und (e) schließt der eigene Prüfsatz diese Lücke, weil er ohne
scim2-models kodiert und feste Orakel aus RFC 7644 trägt; für (b) bleibt sie als Restrisiko (Konsequenzen).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — i2scim 0.10.7 als fertiger Server | Filter, PATCH, konfigurierbares Schema, bedingte Anfragen und JWT-Bearer; Apache-2.0 (in [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) erlaubt); Release vom 2026-11-19 mit Hinweisen auf behobene CVEs | Prüfpunkt (c) scheitert im Lauf und laut Quelltext: Der Filter-Parser löst die JSON-Escapes nicht auf, maskierte Werte treffen nicht, ein Wert mit `\"` und Leerzeichen ergibt 400, ein ungültiger Filter wird angenommen; `userName` wird mit Groß- und Kleinschreibung verglichen; `status` steht im Fehlerkörper als Zahl; Root-Zugang `admin`/`admin` und Basic-Auth sind voreingestellt, und das Log trägt den Header `Authorization`; kleine Nutzerbasis, Release ohne Hauptversion 1 |
| B — Keycloak 26.8.2 mit nativer SCIM-API | Apache-2.0, offizielles Image, Sicherheitskorrekturen des Herstellers mit veröffentlichten Advisories; der Filter ist für `\"` und `\\` im Lauf RFC-konform | Prüfpunkt (d) scheitert im Lauf: `replace` auf `members` ergänzt nur, `remove` ohne Filter entfernt niemanden (offen als [keycloak#52752](https://github.com/keycloak/keycloak/issues/52752) und [keycloak#55307](https://github.com/keycloak/keycloak/issues/55307)); `\uXXXX` wird nicht aufgelöst; keine ETags; Tokens nur vom eigenen Token-Endpunkt, also nicht das Token der Harness nach [`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) Nr. 5; `userName` wird klein gespeichert, und `PUT` einer `Group` mit `members` ergibt 400 |
| C — i2scim mit einem Proxy davor, der den Filter normalisiert | Das Produkt bliebe; Werte ohne `"` ließen sich unmaskiert durchreichen | Ein Wert mit `"` ist in der Filtersprache von i2scim nicht ausdrückbar: Der Proxy müsste eine Obermenge abfragen, selbst nachfiltern und `totalResults`, `startIndex` und `itemsPerPage` über alle Seiten selbst rechnen; er wird damit eine Teil-Implementierung der Filtersemantik und trägt das Risiko von Option D (lesen Proxy und Connector den Standard gleich falsch, besteht der Lauf); der Konformitätslauf bewertete Proxy und i2scim zusammen, nicht das Produkt; `SCIM-E2E-004` wird mehrdeutig, weil der Proxy selbst mehrere Seiten liest; die übrigen Schwächen von i2scim bleiben |
| D — Eigener SCIM-Fake im Target-Fake-Rahmen | Volle Kontrolle über Fehlerinjektion, Journal und Digest; ein Rahmen für alle Familien (wie bei den Cloud-Zielen, [ADR-0024](0024-testumgebungen-der-cloud-ziele.md)) | Der Fake wäre ein eigener Nachbau des Standards: Läsen Fake und Connector den Standard gleich falsch, bestünde der Lauf trotzdem; [`LH-RB-08`](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard) und [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) verlangen eine reale Testinstanz; eigener Code mit Pflegeaufwand |
| E — Apache SCIMple | Apache-2.0, Bibliothek mit Konformitätstests (`scim-compliance-tests`) | Der letzte Release auf Maven Central ist `1.0.0-M1` (Januar 2024); eine Bibliothek, kein fertiger Server, und das Community-Image ist kein Release des Projekts; laut Quelltext schneidet der Filter nur die äußeren Anführungszeichen ab und löst Escapes nicht auf (Prüfpunkt (c)) |
| F — Übrige gesichtete Server (Janssen 2.6.1, Apache Syncope 4.1.4, WSO2 IS 7.3.0, scimgateway 6.3.0, Microsoft SCIMReferenceCode, Casdoor 4.30.0, Keystone) | Fertige Server unter freien Lizenzen | Laut Quelltext lösen Syncope, WSO2, scimgateway, Microsoft und Casdoor die Escapes des Vergleichswerts nicht auf (Prüfpunkt (c)); Janssen kennt nur klein geschriebene Operatoren und braucht 8 GB RAM, Consul, Vault und eine Datenbank; Syncope und Casdoor brauchen eine Datenbank, Microsoft hat kein Image; Keystone ist seit 2022 archiviert; Zitadel steht unter AGPL-3.0 (in [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) verboten), das Ping-SDK, das SCIM-SDK und elimity sind Bibliotheken |
| G — Kommerzielles oder gehostetes SCIM-Zielsystem als Testkonto | Echtes Verhalten eines Anbieters einschließlich seiner Eigenheiten | Verlangt Netz und Zugangsdaten im Gate, ist nicht reproduzierbar und verletzt die Regel ohne produktive oder fremde Zugangsdaten ([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)); als optionale Zusatzprüfung zulässig, nicht als Pflichtcheck |
| H — Nichts festlegen (Produkt nur nach Kriterien in der Harness-Konfiguration) | Kein Festlegungsaufwand; das Produkt ist frei wählbar | Läufe sind nicht reproduzierbar, das Orakel hängt vom gewählten Produkt, und die Fehlerinjektion ist nicht entscheidbar |
| **I — scim2-server, per Digest, mit Konformitätslauf (scim2-tester und Prüfsatz der Harness) und Fehlerinjektion über den gemeinsamen Proxy (gewählt)** | Das einzige gesichtete Produkt, das alle fünf Prüfpunkte im Lauf besteht, auch (c) mit `\"`, `\\` und `\uXXXX`; prüft das Token der Harness selbst; meldet ETags und beantwortet ein veraltetes `If-Match` mit 412 (in der Probe, kein Prüfpunkt des Konformitätslaufs); Bulk lässt sich abschalten; Apache-2.0; der Konformitätslauf belegt vor jedem E2E-Lauf, dass die Instanz die Eigenschaften hat, die der Connector braucht; die Fehlerinjektion ist produktunabhängig | Ein Projekt in 0.x mit einem einzigen Maintainer, ohne Advisories und ohne Support-Politik; ein Test-Server, kein Produktivprodukt; kein Rechtemodell, daher `SCIM-E2E-009` nur `notApplicable`; scim2-tester ist für diesen Server kein unabhängiges Orakel; der Prüfsatz für (a), (c), (d) und (e) ist eigener Code der Harness; zwei weitere gepinnte Container (Testinstanz und Werkzeug) |

Unter den Konformitätswerkzeugen ist scim2-tester (Python, Apache-2.0) gewählt, weil es als eigenständiges Werkzeug
gegen einen laufenden Endpunkt läuft und seine Lizenz in
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) erlaubt ist. scim-sanity (MIT), die
scimply-Suite (Go, MIT) und `scim-compliance-tests` von SCIMple (Java) sind nach Lizenz und Aktivität gesichtet, aber
nicht ausgeführt worden; ein zweites Werkzeug zur Querprüfung ist nicht Teil der Entscheidung.

## Konsequenzen

- Positiv: Die SCIM-E2E haben ein benanntes, per Digest reproduzierbares Produkt; der Bericht trägt `targetVersion`,
  `targetImageDigest` und `conformance`
  ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4).
- Positiv: Die gepinnte Version besteht die Prüfpunkte (a) bis (e) im Lauf; die Pflichtfälle von
  [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) haben damit eine Instanz,
  die den Standard an den geprüften Punkten erfüllt.
- Positiv: Fehlerinjektion und Journal sind unabhängig vom Produkt und wie bei den übrigen Zielfamilien entscheidbar
  (`SCIM-E2E-002` bis `SCIM-E2E-004`, `SCIM-E2E-006`, `SCIM-E2E-007`).
- Positiv: Ein Produkt mit einer Lücke im Standard fällt vor den Szenarien auf, nicht als scheinbarer Fehler des
  Connectors.
- Negativ: Für den Prüfpunkt (b) ist das Orakel nicht unabhängig vom Produkt; eine falsche Lesart des Standards in
  scim2-models, die Server und Werkzeug teilen, bleibt dort unentdeckt.
- Negativ: Der Prüfsatz für (a), (c), (d) und (e) ist eigener Code der Harness mit eigener Pflege; seine Fälle und
  Orakel legt
  [`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)
  Nr. 3 b) fest.
- Negativ: Bus-Faktor 1 und eine Version in 0.x; Lastverhalten und Timeouts des Test-Servers sind nicht produktnah,
  die Zeitfehler erzeugt ohnehin der Proxy.
- Negativ: Ohne Rechtemodell ist die Eskalation am Ziel (`SCIM-E2E-009`) für die Referenz-Testinstanz nicht
  nachgewiesen; der Bericht führt nur die Abgrenzungen, die der Lauf belegt.
- Negativ: Die Instanz belegt SCIM 2.0 für diesen Server, nicht für jeden Service Provider; weitere Zielsysteme brauchen
  nach [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) eigene Läufe mit eigenem Digest.
  Herstellerspezifische Abweichungen sind nach
  [`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) nicht Gegenstand.
- Negativ: Ein Wechsel des Produkts ist eine reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen.
- Folgepflicht: Die Images der Testinstanz und des Werkzeugs werden per Digest gepinnt und im Lizenz- und
  Advisory-Gate geprüft ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)); die Eigenschaften der
  Entscheidung Nr. 4 prüft jeder Konformitätslauf.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Integrations-E2E mit Konformitätslauf | Je ausgeliefertem SCIM-Connector läuft vor `SCIM-E2E-001` der Konformitätslauf gegen die Testinstanz; ein nicht bestandener Lauf ist `ERROR` (Exit 2), kein Szenario läuft; danach alle Szenarien `SCIM-E2E-001` bis `SCIM-E2E-009` in der Embedded Runtime und in jeder weiteren Komposition der Referenzanwendung, `SCIM-E2E-009` gegen die Referenz-Testinstanz als `notApplicable` mit Begründung ([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) Nr. 3 und 4, [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien)) | `make scim-e2e-embedded`, `make scim-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `conformance` mit `result = PASS` und allen Prüfpunkten `PASS`, je mit `source` (`tool` für (b), `harness` für (a), (c), (d) und (e)), dazu `targetVersion` und bei Containern `targetImageDigest`; ein fehlendes Feld, ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf mit Exit 2 ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3 und 4) | `make connector-e2e-report` |
| d-check, Modul `pinsync` | Der Image-Digest von scim2-server und der von scim2-cli, den [`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) festlegt, ist derselbe wie der bei den Läufen dieser ADR; ein abweichender Wert ist `pinsync-mismatch`, Exit 1 ([`SPEC-294`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge), [`harness/sensors/docs-check.md`](../../../harness/sensors/docs-check.md)) | `make docs-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Konformitätslauf für die gepinnte Version `FAIL` oder `NOT_COVERED` meldet und eine neuere Version desselben
  Produkts den Befund nicht behebt (Messgröße: ein `ERROR` aus dem Berichtsfeld `conformance` in zwei
  aufeinanderfolgenden Aufnahmen einer neuen Version);
- scim2-server seit zwölf Monaten keine Veröffentlichung hat oder für einen Advisory mit CVSS-Basiswert ab 7,0
  ([`SPEC-195`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) gegen die gepinnte Version oder einen
  Bestandteil ihres Images innerhalb von 90 Tagen keine Korrektur erscheint;
- die Lizenz von scim2-server oder von scim2-tester wechselt und nicht mehr in
  [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) steht;
- Keycloak [keycloak#52752](https://github.com/keycloak/keycloak/issues/52752) und
  [keycloak#55307](https://github.com/keycloak/keycloak/issues/55307) (`replace` und `remove` auf `members`) in einer
  Version behebt, für die der Hersteller Sicherheitskorrekturen bereitstellt: dann Keycloak als Testinstanz bewerten,
  weil dort Advisories des Herstellers erscheinen;
- scim2-tester Prüfungen für Filter, Paginierung, die gemeldeten Fähigkeiten der Service-Provider-Konfiguration oder
  `replace` und `remove` ohne Filter auf `members` erhält: dann den eigenen Prüfsatz mit dem Werkzeug abgleichen;
- scim2-server ein Rechtemodell erhält: dann `SCIM-E2E-009` gegen die Referenz-Testinstanz als Pflichtfall führen;
- ein Pflichtfall aus [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien) nur mit
  einem Zustand bestehbar ist, den weder die Testinstanz noch der Fault-Proxy erzeugt (der Bericht weist ihn als
  `notApplicable` aus,
  [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 7);
- ein fertiges Server-Image mit Hauptversion 1 oder höher, Security Advisories des Herstellers und bestandenem
  Konformitätslauf verfügbar wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |

# ADR-0025: Testinstanz der SCIM-Integrations-E2E

**Status:** Proposed

**Datum:** 2026-11-22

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
[`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)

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
Service-Provider-Konfiguration, Sicherheitskorrekturen des Herstellers), aber kein Produkt. Ohne Produkt sind die
E2E-Läufe nicht reproduzierbar, und die Fehlerinjektion ist nicht entscheidbar.

Die Fälle der Szenarien [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien) setzen
Zustände voraus, die ein fertiges Produkt nicht auf Anforderung erzeugt: eine Antwort 429 mit `Retry-After` in vier
Ausprägungen (`SCIM-E2E-003`), ein Verbindungsabbruch nach der Zielwirkung (`SCIM-E2E-002`), einen Seitenfehler mitten
im Lesen (`SCIM-E2E-004`), ein verworfenes Attribut (`SCIM-E2E-006`) und das Journal der Zielanfragen (`SCIM-E2E-007`).
Dieselbe Lage lösen die Cloud-Ziele mit einem Fault-Proxy des gemeinsamen Target-Fake-Rahmens
([ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
[`SPEC-205`](../../../spec/spezifikation.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 7); die
Fehlerinjektion hängt deshalb unabhängig vom Produkt am Proxy.

Entscheidungsdruck: Ohne benanntes Produkt hat der Pflichtfall von
[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) keinen Gegenstand, und ein
Produkt, das SCIM 2.0 nur teilweise spricht, ließe den Connector gegen eine Abweichung vom Standard bestehen, statt
gegen den Standard.

## Entscheidung

Wir wählen **i2scim als Referenz-Testinstanz, per Digest gepinnt, mit einem Konformitätslauf (scim2-tester) als
Vorbedingung der SCIM-Integrations-E2E und der Fehlerinjektion über den gemeinsamen Fault-Proxy**
([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)).

1. **Produkt.** i2scim (Apache-2.0, Java/Quarkus, Image `independentid/i2scim-universal`, Version 0.10.7 mit dem Digest
   der Manifest-Liste `sha256:4e64a85970ce57024cfa6d4508e7ae7f7e6340c51935d0e1146292321d094c6c`) laut
   Projektbeschreibung: SCIM-Protokoll nach RFC 7644 außer Bulk (Bulk verwendet der Connector nicht,
   [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 1), Filter,
   PATCH, konfigurierbare Ressourcentypen und Schema nach RFC 7643, bedingte Anfragen nach RFC 7232, Authentisierung mit
   JWT-Bearer nach RFC 7523, Speicher-Backend In-Memory oder MongoDB. Die Testinstanz nutzt In-Memory ohne weiteren
   Container; die Version folgt der Regel aus
   [`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung-und-der-betriebsadapter)
   Nr. 5. Die Harness schaltet den voreingestellten Root-Zugang (`admin`/`admin`) und Basic-Auth ab, stellt den
   Algorithmus der Tokenprüfung ein (ohne Einstellung nimmt SmallRye JWT nur `RS256` an) und führt das Container-Log,
   in das i2scim den vollständigen Header `Authorization` schreibt, nicht in Bericht und Artefakte über
   ([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)
   Nr. 1).
2. **Konformitätslauf als Vorbedingung.** Vor dem ersten Szenario prüft scim2-tester (Apache-2.0, als Container mit
   Digest) die Testinstanz über den Proxy ohne Injektion auf die Punkte, die der Connector braucht:
   Service-Provider-Konfiguration mit `filter` und `patch`, Anlegen, Lesen, Ersetzen und Löschen, Suche mit Filter samt
   Maskierung, PATCH auf `members`, Paginierung. Das Ergebnis steht im Berichtsfeld `conformance`; ein nicht bestandener
   Lauf ist `ERROR` (Exit 2), kein Szenario läuft. Dann fällt dieses Produkt aus, und das Kriterienverfahren aus
   [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 greift für ein
   anderes Produkt.
3. **Fehlerinjektion und Journal über den Proxy.** Abbruch, Latenz, 429, 5xx, Seitenfehler, Weiterleitungen, das
   Verändern eines Attributs und das Journal der Zielanfragen stammen aus dem Fault-Proxy des Target-Fake-Rahmens, nicht
   aus dem Produkt. Aussteller des Bearer-Tokens bzw. Token-Endpunkt ist die Harness.
4. **Eigenschaften von i2scim 0.10.7 und ihre Prüfung je Lauf.** Gelesen sind Quellcode, Konfiguration und
   Release-Hinweise des Tags `v0.10.7`; die Prüfung je Lauf ist der Konformitätslauf. Jede Eigenschaft hat eine Prüfung
   und eine Folge:

| Eigenschaft | Befund aus Quellcode und Release-Hinweisen | Prüfung je Lauf | Folge bei Nichterfüllung |
|---|---|---|---|
| Service-Provider-Konfiguration (RFC 7644) mit `filter`, `patch` und ETag-Angabe | belegt: fest kodiert `filter`, `patch` und `etag` unterstützt, `bulk` nicht | Prüfpunkt (a) | `ERROR`, Produkt fällt aus (Nr. 2) |
| PATCH (`add`, `remove`, `replace`) auf `members` | `add` belegt (korrigiert in 0.10.6), `remove` und `replace` nur an anderen mehrwertigen Attributen getestet | Prüfpunkt (d) | `ERROR`, Produkt fällt aus |
| Filter mit Anführungszeichen und Rückwärtsschrägstrich im Wert | widerlegt: Der Filter-Parser löst die JSON-Escapes des Vergleichswerts nicht auf, den RFC 7644 Abschnitt 3.4.2.2 als JSON-String verlangt | Prüfpunkt (c); erwartet `FAIL` | `ERROR`, kein Szenario läuft; Folge nach dem Absatz unter der Tabelle |
| Abdeckung der Prüfpunkte durch scim2-tester | nicht belegbar ohne Lauf | Der Bericht weist `NOT_COVERED` aus | `ERROR`; das Werkzeug wird ergänzt oder gewechselt (reviewte Änderung der Harness-Konfiguration) |
| Sicherheitskorrekturen des Herstellers | belegt über die Release-Hinweise (zuletzt 0.10.7 vom 2026-11-19); das Projekt veröffentlicht weder Security Advisories noch eine Support-Politik | Quelle im Bericht, Prüfung bei Aufnahme und im Lizenz- und Advisory-Gate ([`SPEC-073`](../../../spec/spezifikation.md#spec-073--sbom-supply-chain-gates)) | Kriterium aus [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 verletzt; anderes Produkt |
| Backend In-Memory ohne weitere Dienste, Zustand je Lauf aus den Fixtures | belegt: `MemoryProvider` ist die Voreinstellung des Images, jeder Lauf startet mit leerem Volume `/scim` | Start und Bereitschaft innerhalb `TEST_DEADLINE_BUDGET_DEPLOYMENT` ([`SPEC-177`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) | `ERROR`; MongoDB als zweiter Container ist dann eine reviewte Änderung der Harness-Konfiguration |
| Prüfung des Bearer-Tokens der Harness (JWT, Fixture-Schlüsselpaar) | belegt: SmallRye JWT mit konfigurierbarem Schlüssel bzw. JWKS, Issuer, Audience und Algorithmus | Szenario `SCIM-E2E-001` mit gültigem, `SCIM-E2E-005` mit ungültigem Token | `ERROR` der Testumgebung; die Prüfung übernimmt der Proxy |

Prüfpunkt (c) mit Anführungszeichen und Rückwärtsschrägstrich ist für i2scim 0.10.7 als `FAIL` erwartet. Bestätigt der
erste Konformitätslauf das, sind die SCIM-Integrations-E2E mit dieser Testinstanz `ERROR`, und kein Pflichtfall von
[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) gilt als bestanden. Die Folge
ist dann eine von zwei, als reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen: ein anderes Produkt
nach den Kriterien von
[`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5, das den
Konformitätslauf besteht, oder ein Proxy vor i2scim, der den Filter normalisiert und mit i2scim zusammen den
Konformitätslauf besteht
([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e)
Nr. 3). Die Wahl von i2scim bleibt bis dahin, weil der Konformitätslauf die Abweichung entscheidet und nicht verbirgt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — i2scim als fertiger Server | Ein fertiges Produkt mit Filter, PATCH, konfigurierbarem Schema, bedingten Anfragen und JWT-Bearer; Apache-2.0 (in [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) erlaubt); letzte Veröffentlichung und Image-Aktualisierung November 2026; ein echter Service Provider statt eines eigenen Nachbaus | Kleine Nutzerbasis (Größenordnung 10 000 Pulls); Release 0.10.x ohne Hauptversion 1; der Filter-Parser löst JSON-Escapes nicht auf, sodass Prüfpunkt (c) als `FAIL` erwartet ist (Entscheidung Nr. 4); Root-Zugang `admin`/`admin` und Basic-Auth sind voreingestellt, und das Log trägt den Header `Authorization`; Fehlerinjektion bietet das Produkt nicht (sie liegt am Proxy); ein einzelnes Projekt als Abhängigkeit des Harness |
| B — Apache SCIMple | Apache-2.0, aktives Projekt, Bibliothek mit Konformitätstests (`scim-compliance-tests`) | Der letzte offizielle Release ist `1.0.0-M1` (Januar 2024); es ist eine Bibliothek, kein fertiger Server — ein Server müsste gebaut und gepflegt werden; das Community-Image `tirasa/scimple-server` (Stand Dezember 2024) ist kein Release des Projekts |
| C — Keystone | MIT, ein fertiger Server | Seit 2022 archiviert, keine Sicherheitskorrekturen des Herstellers; verletzt das Kriterium aus [`SPEC-142`](../../../spec/spezifikation.md#spec-142--scim-operationen-abgleich-und-paginierung) Nr. 5 |
| D — Eigener SCIM-Fake im Target-Fake-Rahmen | Volle Kontrolle über Fehlerinjektion, Journal und Digest; ein Rahmen für alle Familien (wie bei den Cloud-Zielen, [ADR-0024](0024-testumgebungen-der-cloud-ziele.md)) | Der Fake wäre ein eigener Nachbau des Standards: Läsen Fake und Connector den Standard gleich falsch, bestünde der Lauf trotzdem; [`LH-RB-08`](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard) und [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) verlangen eine reale Testinstanz; eigener Code mit Pflegeaufwand |
| E — Kommerzielles oder gehostetes SCIM-Zielsystem als Testkonto | Echtes Verhalten eines Anbieters einschließlich seiner Eigenheiten | Verlangt Netz und Zugangsdaten im Gate, ist nicht reproduzierbar und verletzt die Regel ohne produktive oder fremde Zugangsdaten ([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)); als optionale Zusatzprüfung zulässig, nicht als Pflichtcheck |
| F — Nichts festlegen (Produkt nur nach Kriterien in der Harness-Konfiguration) | Kein Festlegungsaufwand; das Produkt ist frei wählbar | Der Zustand, den der Re-Review beanstandet hat: Läufe nicht reproduzierbar, das Orakel hängt vom gewählten Produkt, Fehlerinjektion nicht entscheidbar |
| **G — i2scim, per Digest, mit Konformitätslauf (scim2-tester) und Fehlerinjektion über den gemeinsamen Proxy (gewählt)** | Reale Instanz mit freier Lizenz; der Konformitätslauf belegt vor jedem E2E-Lauf, dass die Instanz die Eigenschaften hat, die der Connector braucht, statt sie anzunehmen; ein Produkt, das ihn nicht besteht, fällt entschieden aus; die Fehlerinjektion ist produktunabhängig und einheitlich mit den übrigen Zielfamilien | Zwei weitere gepinnte Container (Testinstanz und Werkzeug); der Konformitätslauf belegt nur die geprüften Punkte, nicht ganz SCIM; mit 0.10.7 ist er an Prüfpunkt (c) als nicht bestanden erwartet, und bis zu einem anderen Produkt oder einem normalisierenden Proxy laufen keine SCIM-Szenarien; der Proxy ist eigener Code, der gepflegt werden muss; die Wahl eines kleinen Projekts bleibt ein Abhängigkeitsrisiko |

Die Konformitätswerkzeuge scim2-tester (Python, Apache-2.0), scim-sanity (MIT), die scimply-Suite (Go, MIT) und
`scim-compliance-tests` von SCIMple (Java) sind nach Lizenz und Aktivität gesichtet, aber nicht ausgeführt worden;
scim2-tester ist gewählt, weil es als eigenständiges Werkzeug gegen einen laufenden Endpunkt läuft und seine Lizenz in
[`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) erlaubt ist. Seine Abdeckung der Prüfpunkte weist
jeder Lauf aus (`NOT_COVERED`, Entscheidung Nr. 4).

## Konsequenzen

- Positiv: Die SCIM-E2E haben ein benanntes, per Digest reproduzierbares Produkt; der Bericht trägt `targetVersion`,
  `targetImageDigest` und `conformance`
  ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4).
- Positiv: Fehlerinjektion und Journal sind unabhängig vom Produkt und wie bei den übrigen Zielfamilien entscheidbar
  (`SCIM-E2E-002` bis `SCIM-E2E-004`, `SCIM-E2E-006`, `SCIM-E2E-007`).
- Positiv: Ein Produkt mit einer Lücke im Standard fällt vor den Szenarien auf, nicht als scheinbarer Fehler des
  Connectors.
- Negativ: Die Instanz belegt SCIM 2.0 für diesen Server, nicht für jeden Service Provider; weitere Zielsysteme brauchen
  nach [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) eigene Läufe mit eigenem Digest.
  Herstellerspezifische Abweichungen sind nach
  [`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-optionales-provisionierungsziel) nicht Gegenstand.
- Negativ: Ein Wechsel des Produkts ist eine reviewte Änderung der Harness-Konfiguration mit eigenen E2E-Läufen.
- Negativ: Mit i2scim 0.10.7 ist der Konformitätslauf an Prüfpunkt (c) als `FAIL` erwartet; bestätigt er das, gibt es
  bis zu einem anderen Produkt oder einem normalisierenden Proxy keinen Nachweis der SCIM-Integrations-E2E.
- Folgepflicht: Image von i2scim und Werkzeug werden per Digest gepinnt und im Lizenz- und Advisory-Gate geprüft
  ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)); die Eigenschaften der Entscheidung Nr. 4 prüft jeder
  Konformitätslauf.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Integrations-E2E mit Konformitätslauf | Je ausgeliefertem SCIM-Connector läuft vor `SCIM-E2E-001` der Konformitätslauf gegen die Testinstanz; ein nicht bestandener Lauf ist `ERROR` (Exit 2), kein Szenario läuft; danach alle Szenarien `SCIM-E2E-001` bis `SCIM-E2E-008` in Embedded und jedem ausgelieferten Betriebsadapter ([`SPEC-221`](../../../spec/spezifikation.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) Nr. 3 und 4, [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien)) | `make scim-e2e-embedded`, `make scim-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `conformance` mit `result = PASS` und allen Prüfpunkten `PASS`, dazu `targetVersion` und bei Containern `targetImageDigest`; ein fehlendes Feld, ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf mit Exit 2 ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3 und 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der erste Konformitätslauf für i2scim 0.10.7 an Prüfpunkt (c) `FAIL` meldet, wie erwartet: dann zwischen einem
  anderen Produkt und einem normalisierenden Proxy entscheiden (Entscheidung Nr. 4);
- der Konformitätslauf für die gepinnte Version `FAIL` oder `NOT_COVERED` meldet und eine neuere Version desselben
  Produkts den Befund nicht behebt (Messgröße: ein `ERROR` aus dem Berichtsfeld `conformance` in zwei
  aufeinanderfolgenden Aufnahmen einer neuen Version);
- i2scim seit zwölf Monaten keine Veröffentlichung hat oder für einen Advisory mit CVSS-Basiswert ab 7,0
  ([`SPEC-195`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) gegen die gepinnte Version innerhalb von 90
  Tagen keine Korrektur erscheint;
- die Lizenz von i2scim oder von scim2-tester wechselt und nicht mehr in
  [`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten) steht;
- ein Pflichtfall aus [`SPEC-151`](../../../spec/spezifikation.md#spec-151--scim-integrations-e2e-szenarien) nur mit
  einem Zustand bestehbar ist, den weder die Testinstanz noch der Fault-Proxy erzeugt (der Bericht weist ihn als
  `notApplicable` aus,
  [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 7);
- ein fertiges Server-Image mit Hauptversion 1 oder höher, Sicherheitskorrekturen des Herstellers und bestandenem
  Konformitätslauf verfügbar wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |

# Slice slice-352: Ziele, Freigabe und Modellkomposition der Referenzanwendung abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-357` Nr. 5 und 6 (Zielzugang) · `SPEC-041` a) bis c) und `SPEC-463` Nr. 3, 4
und 6 (Freigabenachweis) · `SPEC-300` Nr. 3 und 5, `SPEC-346` Nr. 3 f), `SPEC-349` Nr. 3 c), `SPEC-385`
Nr. 10, `SPEC-388` Nr. 1 und 7 (neutrales Profil, Lesesicht) · `SPEC-042` h), `SPEC-494` (Vorprüfung) ·
`SPEC-428` Nr. 1, 3 und 7, `SPEC-429` Nr. 1, 5 d) und 9 (Broker-Bindung) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Codex · Zweig: `slice-352`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Grenzen beim Aufruf eines betreibergebundenen Ziels, bei der Erzeugung eines
Freigabenachweises und an den Ports des Modellprofils. Die übrigen Fälle beobachten die Schnittstellen der festen
Policy der Basis und ihrer optionalen Broker-Bindung. Eine Zusage zur ganzen Verdrahtung braucht den passenden
Produktlauf aus §3.

**Ist und Ziel:** Nach der Closure von
[slice-351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md) misst der Lauf den
Modulstand mit `make coverage-check`. §3 nennt Commit, Zeilen, Untergrenze und Rest je Klasse. Die Untergrenze folgt der
Sperrklinke aus [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
Die Reihe bis [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
trägt das Ziel von 80 % aus `make test`. Der gemessene Rest nach diesem Slice bestimmt, welche Fälle der
nachfolgende Schnitt für dieses Ziel liefern kann.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vorprüfung der Basiswurzel, Identitätsauflösung mit eingebundenen IAM-Ports sowie Archiv- und Audit-Verdrahtung
  trägt [slice-351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md).
  Versionswechsel, Referenzschema und Auditprüfung trägt
  [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
  `BlfObjectPolicyData` gehört hier mit seinen Objektabfragen zum Nachweis. Der Produktfall bei Slice 353 prüft
  den historischen Versionsdatensatz und die Wirkung des folgenden Objektbefehls.
- Annahme der Betreiberliste, Claims, Audit und Zielentfernung liegen in `blf-security` bzw. der Provisionierung.
  Der Referenzfall prüft den Zugang zu einer übergebenen Konfiguration. Das Dateiformat der Zugangsdaten belegt
  der vorhandene `DateiSecretProviderTest`. Die Zielprobe reicht im Unit-Lauf ausschließlich künstliche Referenzen
  an den Connector weiter.
- Prüfung der Freigabe und Aktivierungsreihenfolge liegen beim Katalog und im echten Modellpfad. Die Modellregeln,
  Graphsuche und Aufwandsermittlung liegen bei `blf-policy`, die zeitgebundene PostgreSQL-Sicht bei
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
  Gegenstand hier sind Nachweisbytes, Lookup und Grenzentscheidungen der Referenzkomposition.
- Broker-Transport, fachliche Empfänger, Wiederanlauf und Katalog-Orakel haben die Produktträger in §3.
  Zum Unit-Anteil zählen Typmenge, Weitergabe der Konfiguration und Signale an den Eingang.
- Der Quellsatz `test` liefert die Messdaten. `durchstich` bleibt Träger der vorhandenen Produktbelege,
  `messung` trägt `make skalierungsmessung`. Ein ungedeckter Zweig ohne belegbaren Vertrag bleibt im Nenner
  und erhält bei der Closure einen konkret benannten Ausgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Ziel: `BetreibergebundenesZiel` prüft Mandant, Zielkonfiguration und Bindung für Lesen und Schreiben.
      Beim passenden Aufruf bleiben Nutzdaten, Sitzung und Zieladressen erhalten. Die Referenzen stammen aus dem
      wirksamen Betreiberstand. Abweisungen und der fehlende Stand lassen den Connector unberührt.
- [x] Freigabe: `Freigabe` erzeugt prüfbare kanonische Nachweisbytes je Mandant und Rolle für Regel- und
      Modellpakete. Die Erstellerprobe liefert einen Nachweis mit Erstellerunterschrift und ohne Freigabesignatur.
- [x] Komposition: Fälle beobachten Vorprüfung und neutrales Profil der Modellwurzel, den Auditentwurf ohne
      Identitätsbestand, die begrenzten Policy-Lesesichten und die Übergabe der Broker-Konfiguration und Signale.
      Die Tabelle in §3 benennt das eigene Orakel je Grenze und den vorhandenen Beleg für ihre Produktanbindung.

### Abnahme- und Closure-Pflichten

- [x] Die Satz- und Zustandsmatrix in §3 ordnet jeder berührten Zusage ihre Eingangsstände, vertragliche Vorrangpaare,
      Unit-Fall, vorhandenen Produktbeleg oder Abgrenzung zu. Orakel und Tags folgen dem Wortlaut der Zusage.
- [x] Die Zeilen für `referenzanwendung` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` folgen der
      Sperrklinke aus [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
      §7 nennt den gemessenen Ausgangswert und den neuen Stand, einschließlich des Restes bis zum Modulziel.
      Eine Anhebung steht in beiden Einträgen und in der Historie der Spezifikation.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Der Diff in §7 bleibt auf die Datei-Tabelle in §3 begrenzt. Jeder neue oder geänderte Fall hat seine tatsächlich
      geprüften Festlegungen als `@spec` im KDoc
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 5 und 6).
      `make spec-abdeckung` endet mit Exit 0 und die Matrix wird nach dem letzten Merge von `main` im Zweig
      erzeugt und committet. Den verbleibenden Unit-Bestand trägt
      [slice-459](../done/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md).
- [x] `make gates` ist grün. `make stempel-check` meldet gültige Integrations- und Generatorstempel. Bei einem
      ungültigen Stempel folgen `make contract-test` und `make integration-test`. Die erzeugten Stempel liegen
      mit Commit vor (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff unter `referenzanwendung/` löst `SPEC-542` Anm. 10 Nr. 7 aus. Die Planner-Closure fährt die
      bestehenden `make e2e-embedded` und `make keycloak-e2e-embedded` jeweils einmal nacheinander auf dem
      Stand, der nach `main` geht. §7 belegt Exit und Commit je Target
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review und getrennte Verifikation sind in `docs/reviews/` verankert, Doku ist bei geändertem öffentlichem
      Vertrag aktualisiert. §7 trägt den Steering-Loop-Eintrag, den Register-Beleg oder den Ausgang ohne
      Beobachtung und die Ausgänge aus §6.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/`, dort `BasiskompositionTest.kt`, `DateiSecretProviderTest.kt` als vorhandene Belege, dazu Fälle im Paket der Referenzanwendung | bei Bedarf update, neu | Die vorhandenen Fälle zu Provider-Wahl, Dateiform und Konfigurationsprüfung bleiben die Ausgangsbelege. Der Slice ergänzt die beobachtbaren Ziel-, Freigabe- und Kompositionsgrenzen. |
| `BetreibergebundenesZielTest.kt` im Unit-Paket der Referenzanwendung | neu | Lese- und Apply-Aufträge, Bindungsreferenzen und getrennte Fehlerausgänge |
| `FreigabeTest.kt` im Unit-Paket der Referenzanwendung | neu | Paketdigest, kanonische Signaturbytes und Rollen der Nachweise |
| `komposition/BlfModelCompositionTest.kt` im Unit-Paket | neu | Bauvorprüfung, Schemaableitung und Auditentwurf ohne Identitätsbestand |
| `PolicyLesesichtTest.kt` im Unit-Paket | neu | Objektabfragen am Lesestand und begrenzte feste Policy-Sichten |
| `ReferenceBrokerReceptionTest.kt` im Unit-Paket | neu | Brokerprüfung und reguläre Aufnahme am bestehenden Empfangsport |
| `referenzanwendung/src/main/`, darin `BetreibergebundenesZiel.kt` und `komposition/BlfModelComposition.kt` | bedingt | Ausschließlich die Zugriffs- und Sichtbarkeitsnähte aus dem folgenden Absatz. |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | bedingt | Anhebung nach beobachtetem Sensorhinweis. |
| `harness/README.md` §Sensors, `harness/sensors/test.md` | bedingt | Dieselbe Änderung wie die Bindung eines Sensors, falls ein Lauf andere Eingänge erhält. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Neu erzeugte Matrix und durch gelaufene Einheiten geschriebene Stempel. |

**Startabgleich.** Gemessen werden Zielaufruf, Freigabe, `BlfModelComposition` samt `IdentityFreeAuthorization`,
`BlfObjectPolicyData`, `NoPolicyData` und `ReferenceBrokerReception`. Die Messung nach 351 weist für diese Klassen
jeweils die ungedeckten Zeilen und den Modulwert aus. §3 hält den gemessenen Stand und die Grenze der vertraglich
belegbaren Restzeilen fest. Vorhandene Unit-Fälle zu fehlerhafter Korrelationslänge und Aktivierungsgruppe
bleiben die Ausgangsspur. `make durchstich-abdeckung` kann den Rest diagnostizieren. Die Zielmessung folgt
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Messung nach Slice 351.** Auf dem veröffentlichten Stand `cb924aa8e` meldet `make coverage-check` für
`referenzanwendung` 301 von 1.186 Zeilen (25,3 %) bei einer Untergrenze von 25 %. Die Messproben und die
übersetzten Klassen desselben Quellstands geben folgende Klassenfamilien an.

| Familie | Gedeckt | Gesamt | Offen |
|---|---:|---:|---:|
| `BetreibergebundenesZiel` | 0 | 33 | 33 |
| `Freigabe` | 0 | 32 | 32 |
| `BlfModelComposition` | 14 | 86 | 72 |
| `IdentityFreeAuthorization` | 0 | 17 | 17 |
| `BlfObjectPolicyData` | 0 | 11 | 11 |
| `NoPolicyData` | 0 | 8 | 8 |
| `ReferenceBrokerReception` | 0 | 18 | 18 |

Die sieben Familien enthalten 191 offene Zeilen. Bis 80 % fehlen bei unverändertem Nenner 648 gedeckte
Zeilen. Die Familien von Slice 353 enthalten weitere 342 offene Zeilen. Die mit beiden Plänen erfasste
Obergrenze enthält auch produktiven Verbindungsaufbau und native Verdrahtung. Selbst bei vollständig
geprüften 533 Zeilen bleiben 115 gedeckte Zeilen offen. Die Closure von 352 verankert die fachlich
beobachteten Fälle und die erzielte Untergrenze. Der Startabgleich des Folgeschnitts prüft weitere
belegbare Pfade am veröffentlichten Stand.

**Pfadabgleich.** Der einzige veröffentlichte Anspruch der Kernwelle liegt bei Slice 454. Dessen beabsichtigte
Schreibpfade liegen in Engine, Testkit und Nachweisen. Die für diese Referenzkomposition einschlägigen
Slices 073, 279, 315 und 316 sind offen. Der Zweig beansprucht die Referenzquellen in der Dateitabelle und
hält für die gemeinsam geschriebenen Untergrenzen, Matrix und Stempel die Reihenfolge aus Welle §5.

**Schmale Nähte.** Zielaufrufe arbeiten an `ProvisioningTarget`. Falls der konkrete `AdoptOperatorBindings`
einen Speicheraufbau nur für den Ziel-Wrapper erzwingt, bekommt dieser dessen gebundene Methode
`activeTarget` über eine interne Konstruktor-Naht mit derselben Signatur. Die Produktbindung ruft unverändert
die gleiche Methode auf. Die Unit-Probe zeichnet Anfrage, Antwort und Nichtaufruf auf. Für
`IdentityFreeAuthorization` genügt bei Bedarf Modulsichtbarkeit für den bestehenden Wrapper über
`AuthorizationStep` und `Clock`. `BlfObjectPolicyData` bindet bereits `ObjectStoreReads`.
`ReferenceBrokerReception` hat `MessagePublisher` und die übrigen Ports bereits als Eingänge.
Der Unit-Quellsatz kann die lokalen Portaufrufe mit kleinen Doubles der vorhandenen Schnittstellen beobachten.
`PostgresConnectionPool` öffnet beim Bau Verbindungen. Bei einer Abweisung in der Modellwurzel bleibt der
Verbindungs-Supplier unberührt.
Der Modellkonstruktor prüft die Aktivierungsgruppe und die Kennungsform vor dem Anlegen des Pools.
Der Vertrag für die ausdrückliche Initialisierung und seine Fehlerform steht in `SPEC-428` Nr. 1, 3 a) und 4.
Erfolgreiche Konstruktion, Verbindungsbezug und Transaktionen belegen die Produktträger. Die geprüfte
Verdrahtung umfasst keine JDBC-Klassenausnahme nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8.

**Erster Schnitt der Zielbindung.** Der vorhandene Konstruktor delegiert mit
`AdoptOperatorBindings::activeTarget` an einen internen Konstruktor mit derselben Funktionssignatur. Die Unit-Probe
verwendet reguläre Profile des Zielports mit synthetischen Kennungen und Referenzen. Sie beobachtet den Lookup,
die übergebene Sitzung und die vom Connector gelieferten Ergebnisse.

| Fallgruppe | Ort und erwarteter Ausgang |
|---|---|
| Wirksame Betreiberbindung | `SPEC-357` Nr. 5. Lookup mit Mandant, Ziel, Bindungskennung und Adaptertyp. Nur wirksame Secret-Referenzen in den beiden Connector-Aufträgen. |
| Abweichender Mandant | `SPEC-300` Nr. 9 b), `SPEC-137` Nr. 8 und `SPEC-139`. `PERMANENT/SCOPE_VIOLATION` vor Lookup und Connector. Dasselbe Ergebnis bei zugleich abweichender Zielkennung. |
| Abweichende Zielkonfiguration | `SPEC-357` Nr. 6. Andere Ziel- oder Bindungskennung, Adresse oder Aufrufreferenz ergibt `CONNECTOR_CONFIGURATION_INVALID` vor dem Lookup. |
| Fehlender oder falscher Betreiberstand | `SPEC-357` Nr. 5 und 6. Fehlender Stand ergibt `RETRYABLE`. Abweichender Stand aus dem Lookup ergibt den Konfigurationsfehler. Beide enden ohne Connector-Auftrag. |
| Prüfung der konfigurierten Adressen | `SPEC-357` Nr. 6. Eine passende erste Adresse genügt nur zusammen mit einer passenden zweiten. Abweichungen bei Schema, Host und Port werden einzeln beobachtet. |
| Ausfall der Bindungsabfrage | Technische Bestandsprobe. Der gewöhnliche Datenhaltungsausfall erreicht den Aufrufer als `TransactionFailed(UNAVAILABLE)`. Der Connector-Auftrag bleibt aus. |

Der native Fall „der Dateiprovider benötigt nur die tatsächlich übernommene Referenz“ hält den Übergang in
den real gebundenen Dateiprovider. Das Connector-Orakel für die Gegenstelle nach `SPEC-357` Nr. 5 trägt
[Slice 250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md).
Der Unit-Schnitt beobachtet den Konfigurationsausgang nach Nr. 6. Bei bestehender externer Kennung liefert der
reguläre unveränderte Zielzustand `ACCEPTED` und dieselbe Kennung. Beide Connector-Resultate bleiben erhalten.

Die sieben Zielbindungsfälle auf `931af9d41` bestanden am 2026-12-16 auf JDK 21 und JDK 25.
`make coverage-check` misst 28,1 % (334/1187), 33 gedeckte Zeilen mehr als am Start. Die Matrix meldet
2294 Fallkennungen und null Formbefunde. Architektur meldet null Befunde. Die Dokumentation meldete die
Zeilenlänge des Slice-250-Verweises im ersten Satz. Dieser Planstand prüft den Zeilenumbruch erneut.

**Freigabeschnitt.** `FreigabeTest` verifiziert ein Regel- und ein Modellpaket im `TENANT`-Scope. Die
erwarteten kanonischen Bytes der beiden gültigen Paketdateien stehen im Test. Der Test berechnet SHA-256
und das signierte Array selbst und prüft die Ed25519-Signaturen mit den jeweiligen öffentlichen Schlüsseln.
Er beobachtet verschiedene Schlüssel und Principals, UTC-Zeitform, gleichwertig angeordnete JSON-Schlüssel
und separate Rollen-, Mandanten- und Installationswerte in den zur Prüfung verwendeten Bytes. Die vierte
Probe hält den Erstellernachweis ohne Approver bei beiden Paketarten. `TenantModelPostgresTest` trägt die
Katalogannahme und Aktivierung. Diese Funktionen gehören zur Reichweite des Produktträgers.

**Modell- und Policy-Schnitt.** `BlfModelCompositionTest` beobachtet bei fehlender Längenangabe und den
zulässigen Grenzen 36 und 128 den ersten Aufruf des Verbindungs-Suppliers. Der Supplier beendet die Probe mit
seinem eigenen Fehler. Die Bestandsprobe `BasiskompositionTest` trägt die Konfigurationsabweisung, der
`TenantModelPostgresTest` die tatsächliche Kennungsform am Port und den erfolgreichen Aufbau. Snapshot und
Schemaableitung des neutralen Profils bleiben netzlos prüfbar.

Der vorhandene `IdentityFreeAuthorization`-Wrapper erhält Modulsichtbarkeit für die Unit-Naht. Mit einem
aufzeichnenden Berechtigungsschritt beobachtet der Test Mandant, Originalkontext und Sperrmodus beim Auflösen
sowie den Caller ohne Identität. Bei genannter Kennung beobachtet er den Auditentwurf mit Fehlercode, Korrelation,
gebundener Uhr und kanonischer UUID oder fehlender Kennung. Der gespeicherte Entwurf bleibt am Produktträger.

`PolicyLesesichtTest` hält Objektabfragen mit derselben Transaktion sowie Anker und Limit am Objektport fest.
Abweichender oder installationsweiter Geltungsraum endet vor Portzugriff. Die fehlende Relationsbindung und
`NoPolicyData` sind technische Proben der begrenzten Referenzadapter. Die echte Modellpolicy mit Relationen
hat ihren PostgreSQL-Träger in der Satztabelle.

**Brokerschnitt.** `ReferenceBrokerReceptionTest` nutzt die bestehende Kompositionsnaht für Publisher,
Arbeitsaufnahme und Rollenanschluss. Die Probe vergleicht die Abonnements bei nur einer und bei beiden
Rollen und beobachtet die gewählte Dauerhaftigkeit. Ein `RelationChanged.v2` aus dem regulären
`OutboxEventWriter` mit aufgezeichnetem Versandstand liefert die Nachricht für den Aufnahmefall.
`UNREACHABLE` und Stopp führen zu `RETRY` mit leerem Eingangsmitschnitt. Dazwischen erreicht der Aufruf
nach `VERIFIED` die gebundene Rolle mit Transaktion, Ereignisbytes und Ursachen. Der Wiederholungsaufruf
nach erfolgreicher Prüfung verwendet denselben Befund. PostgreSQL-Wirkung und echter Broker bleiben bei den
Trägern der Satztabelle.

Auf `47417fe2c` bestanden vier Freigabe- und vier Lesesichtfälle auf beiden JDKs. Die Modellfälle zur
Bauvorprüfung und zum Auditentwurf bestanden, das DDL-Orakel hatte die Attributnamen ohne Präfix erwartet.
Die unabhängige Spaltenerwartung folgt `SPEC-256` Nr. 2 mit `a_<attributeId>`. Der nächste Lauf hält alle
Gruppen zusammen fest.

### Satz- und Zustandsmatrix

| Stelle und Eingangszustände | Unit-Orakel | Produktbeleg oder Abgrenzung |
|---|---|---|
| `SPEC-300` Nr. 9 b), `SPEC-137` Nr. 8 und `SPEC-357` Nr. 5 und 6: Mandant passend oder fremd. Zielkennung und Zugang je passend oder abweichend, auch gemeinsam mit fremdem Mandanten. | Fremder Mandant ergibt `PERMANENT` mit `SCOPE_VIOLATION` vor der Bindungsabfrage, auch bei ungültiger Zielkonfiguration. Abweichende Zielkennung, Bindungskennung, Adressen oder mitgegebene Secret-Referenzen ergeben hier `CONNECTOR_CONFIGURATION_INVALID`, bevor die Abfrage läuft. Lesen und Schreiben halten denselben Geltungsbereich. | `BetreibergebundenesKeycloakZielTest` belegt die wirksame Referenz am Provider, den abgewiesenen fremden Mandanten und den Fehler nach Austausch der Bindungskennung. Sein Dateiprovider-Fall endet nach erfolgreicher Auflösung mit `CREDENTIALS_INVALID` vor einer Zielsystemwirkung. |
| `SPEC-357` Nr. 5 und 6: noch kein lokal wirksamer Stand, falsche Zielbindung, anderer Portfehler, wirksamer Stand. Jede konfigurierte Adresse hat einen Partner oder genau eine weicht ab. | Der Lookup erhält Mandant, Ziel-ID, Bindungs-ID und Connector-Typ. Fehlender wirksamer Stand ergibt `RETRYABLE`. `CONNECTOR_CONFIGURATION_INVALID` aus dem Lookup wird zum dauerhaften Connectorfehler. Andere Portfehler bleiben am Aufrufer erkennbar. Beim Erfolg bleiben Zieladressen, Zielobjekt, Auftragsnutzdaten und Sitzung erhalten. Die Referenzen kommen aus der Bindung. Die Prüfung nach Nr. 6 variiert Schema, Host und Port einzeln. | `OperatorBindingOperationsTest` und `OperatorBindingPostgresTest` tragen Übergabe, Claims, Restore- und Mandantengrenze des Betreiberstands. Die Prüfung der tatsächlich angesprochenen Gegenstelle vor Verbindungsaufbau folgt Nr. 5. Ihr Orakel liegt am Connector. |
| `SPEC-041` a) bis c), `SPEC-463` Nr. 3, 4 und 6: Regel- oder Modellpaket, gleichwertige JSON-Anordnung, verschiedene Mandanten, Installationskennungen und Rollen, Nachweis mit einer oder mit beiden Unterschriften. | Der Helper signiert `TENANT`-Nachweise. Die Probe bildet Digest und signiertes Array aus der Spezifikationsform, außerhalb von `PackageEnvelope` und `ApprovalTuple`. Sie prüft beide Signaturen mit zwei verschiedenen öffentlichen Schlüsseln und Principals der Allowlist, einschließlich Rollenwechsel als Gegenprobe. Die UTC-Zeitform prüft den zurückgegebenen Zeitstempel. Bei der Erstellerprobe fehlt `approver`. | `TenantModelPostgresTest` hält Annahme und Abweisungen bei Scope-, Integritäts- und Sequenzabweichungen. Die Annahme eines Erstellernachweises und die Pflicht beider Unterschriften vor Aktivierung liegen im Katalog. Signaturprüfung für `INSTALLATION` und Schlüsselfristen bleiben Kataloggegenstand. |
| `SPEC-042` h), `SPEC-494`: Kennungsform ohne Angabe, aktivierter Tokenmodus und ungültige Länge. | Der Connection-Supplier bleibt beim Konfigurationsfehler unberührt. Die vorhandene Probe zur leeren Aktivierungsgruppe bleibt ein eigener Beleg. Die statische Schemaableitung und der Snapshot belegen den registrierten Modelltyp und seine neutrale Typmenge. | `BasiskompositionTest` hält die fehlerhafte Höchstlänge vor Verbindung. `TenantModelPostgresTest` akzeptiert am Schemaport einen Token an der konfigurierten Grenze und weist den längeren ab. Echte Initialisierung und Anschluss eines Replikats bleiben Produktbelege. |
| `SPEC-346` Nr. 3 f), `SPEC-349` Nr. 3 c): ohne Identitätsbestand keine beanspruchte Kennung, gültig geformte Kennung, ungültige Form. | Ohne Kennung bleibt der aufgelöste Caller ohne Identität. Eine behauptete Kennung ergibt `IDENTITY_CONTEXT_MISMATCH` und einen Auditentwurf mit `REJECTED`, Fehlergrund, Principal, Mandantenreferenz, Korrelation und Zeit aus der gebundenen Uhr. Eine kanonische UUID bleibt im Entwurf erhalten, eine ungültige Form lässt das Feld leer. | `TenantModelPostgresTest` beobachtet die Abweisung der Aktivierung und den gespeicherten Principal samt behaupteter kanonischer Kennung im neutralen Profil. Die Prüfung gespeicherter Principal-Zuordnungen und der Audit-Write-Pfad gehören der Basis bzw. den Auditträgern. |
| `SPEC-300` Nr. 5, `SPEC-385` Nr. 10, `SPEC-388` Nr. 1 und 7: gleiche oder widersprechende Scope-Angabe, Installation oder Mandant, Suchtreffer bzw. fehlendes Objekt, Cursor und Limit. | `BlfObjectPolicyData` bindet Objektabfragen an dieselbe Tenant-Transaktion. Find und Page übergeben Typ, ID, Anker und Limit. Ein abweichender oder ein installationsweiter Scope stoppt vor Portzugriff. Die eingeschränkte Relationsquelle und beide Relationsmethoden enden im Hilfsadapter mit `PORT_NOT_CONFIGURED`. `NoPolicyData` stellt `GrantPolicy` die leere Sicht mit gleicher Transaktion und gleichem Scope bereit. | Die Modellwurzel bindet `PostgresPolicyDataSource`. `TenantModelPostgresTest` prüft den echten Objektwert und den stabilen Lesestand dieser Modellpolicy. `ObjectVersionProvenancePostgresTest` bindet `BlfObjectPolicyData` mit `GrantPolicy`, die die Sichtinhalte nicht liest. Die direkten Unit-Abfragen sind der Beleg für die Objektlesesicht des Hilfsadapters. |
| `SPEC-428` Nr. 1, 3 und 7, `SPEC-429` Nr. 1, 5 d) und 9: Calculation allein oder mit Prozess, gewählte Dauerhaftigkeit, `UNREACHABLE` vor `VERIFIED`, anschließend Stopp. | Der Test-Publisher sieht die Abonnements, Typmengen und Dauerhaftigkeit der gebundenen Rollen. Der Port liefert vor `VERIFIED` und nach Stopp `RETRY` ohne Arbeitsaufnahme. Die positive Kontrolle beobachtet nach Freigabe den Aufruf des gebundenen Handlers. | `BrokerMessageIntakeTest` trägt Wiederprüfung und Annahmegrenzen des Kerns. `ProzessBrokerDurchstichTest` belegt die Abonnements und je eine Prozess- und Calculation-Wirkung mit Probe-Publisher, kontrollierter Zustellung und PostgreSQL. Die Prüfung am realen Broker und die offenen Katalogorakel liegen bei Slice 463. |

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

### Gelaufene gezielte Gegenproben

Alle angeführten neuen Unit-Fälle liefen auf JDK 21 und JDK 25 am Technikstand `310a4ced8`.
Die regulären Gegenproben vergleichen gültige Kontrollen mit ihrem jeweils abweichenden Eingang.

| Fehlerklasse | Fall und beobachteter Ausgang |
|---|---|
| Mandant des Zielauftrags | `BetreibergebundenesZielTest` · „Fremder Mandant wird auch bei abweichender Zielkennung vor dem Lookup abgewiesen“: `PERMANENT/SCOPE_VIOLATION`, leerer Lookup- und Connector-Mitschnitt. |
| Konfiguration des Zielaufrufs | `Andere Zielkonfiguration im gleichen Mandanten` und `Eine passende Adresse genügt nicht`. `CONNECTOR_CONFIGURATION_INVALID` bei Abweichung von Kennung, Referenz, Schema, Host oder Port. |
| Fehlender oder abgewiesener Betreiberstand | `Fehlender wirksamer Betreiberstand` ergibt `RETRYABLE`. `Konfigurationsfehler der Bindungsabfrage` ergibt `PERMANENT/CONNECTOR_CONFIGURATION_INVALID`. |
| Ausfall der Bindungsabfrage | `Datenhaltungsfehler der Bindungsabfrage` liefert unverändert `TransactionFailed(UNAVAILABLE)` vor dem Connector-Aufruf. Technische Bestandsprobe. |
| Signaturbindung und unvollständiger Nachweis | `FreigabeTest` · `Eine Unterschrift deckt nur ihre Rolle ihren Mandanten und ihre Installation` und `Erstellernachweise für beide Paketarten`. Fremde Tupel verifizieren falsch. Beim Erstellernachweis fehlt `approver`. |
| Ungültige Korrelationskonfiguration und leere Aktivierungsgruppe | `BasiskompositionTest` · `beide Kompositionen weisen eine fehlerhafte Tokenhoechstlaenge vor der Datenhaltung ab` und `eine leere Aktivierungsgruppe`. `INSTALLATION_CONFIGURATION_INVALID` bzw. `EVENT_CONFIGURATION_INVALID` vor Verbindungsbezug. |
| Identitätsangabe ohne Identitätsbestand | `BlfModelCompositionTest` · `Abgewiesene Identitätsangaben erzeugen einen Auditentwurf mit optionaler kanonischer UUID`. `IDENTITY_CONTEXT_MISMATCH` mit `REJECTED`. Bei ungültiger Form bleibt die Kennung leer. |
| Abweichende Geltung | `PolicyLesesichtTest` · `Abweichender oder installationsweiter Geltungsraum endet vor Objektabfragen`. `ScopeViolation` vor Zugriff. Die Installationsabweisung gehört zum begrenzten Referenzadapter. |
| Fehlender Relationsport | `Die begrenzte Objektsicht meldet den fehlenden Relationsport`. `PORT_NOT_CONFIGURED` an der Variantenquelle, an `count` und an `relations`. Technische Probe des Objektadapters. |
| Broker vor Freigabe und nach Stopp | `ReferenceBrokerReceptionTest` · `Brokerfreigabe erlaubt reguläre Aufnahme und Stopp sperrt weitere Zustellung`. `RETRY`, kein Trace-Lesen und kein weiterer Aufruf der Rolle. Die reguläre Zwischenzustellung ergibt `ACKNOWLEDGE`. |

**Prüfstand des Implementers.** Auf beiden JDKs bestanden sieben Zielbindungsfälle, vier Freigabefälle,
vier Modellfälle, vier Lesesichtfälle und zwei Brokerfälle. `make spec-abdeckung` meldet 2306 Fälle mit Kennung,
506 Festlegungen ohne Nachweis und null Formbefunde. `make coverage-check` misst 35,5 % (422/1187).
Architektur- und Doku-Prüfung melden null Befunde.

**Kataloggrenze.** [Slice 429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md)
und [Slice 431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md) tragen
die dokumentierten Teilbelege. [Slice 455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md)
verankert Versionskonflikt und Objektlöschung in
[slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md),
Regelaktivierungs- und Rückschreibfolge in
[slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md) und Mandantenlöschung in
[slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md). Die gesonderten Freigabe-, Prozess-, Broker- und
Keycloak-Nachweise nach dem Tag-Abgleich liegen bei
[slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md). Die Unit-Fälle dieses Slice
ändern keinen dieser Katalogbefunde.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) liegt in `done/` und
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md) liegt in `done/` und der
Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. §3 hält den Startabgleich
und die konkret benötigten Nähte. Der Lauf prüft die aktiven Slices von Welle 004 auf gemeinsame Dateien der
Referenzanwendung. Ein laufender Slice derselben Komponente sperrt den Start.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein notwendiger Unit-Nachweis braucht einen Umbau über die in §3 beschriebenen
  Konstruktor- oder Sichtbarkeitsnähte hinaus, oder die Restmessung zeigt einen eigenen zusätzlichen Vertrauensrand.
  Die Zerlegung benennt den Träger für diesen Umfang.
- `in-progress` → `open`: Ein Slice aus Welle 004 schreibt im selben Hauptcode, oder für eine beobachtete
  Abweichung am Zielzugang fehlt eine entscheidende Festlegung. §7 nennt Dateischnitt bzw. Satz und Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und §7 verankert die gemessene Abdeckung, Review,
Verifikation sowie beide E2E-Pflichtläufe.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Zielaufruf kann eine inzwischen abweichende Adresse bereits bei der Konfigurationsprüfung sperren.
  `SPEC-357` Nr. 6 verlangt dort `CONNECTOR_CONFIGURATION_INVALID`. Nr. 5 führt für die tatsächlich abweichende
  Gegenstelle `BINDING_VIOLATION`. §7 benennt den Beleg für das getrennte Connector-Orakel oder die verbleibende
  Lücke. Die Unit-Probe hält die Abweisung der übergebenen Konfiguration am Ziel-Wrapper.
- Viele ungedeckte Zeilen der Modellwurzel liegen im erfolgreichen PostgreSQL-Aufbau. Die Messung aus §3 bestimmt,
  wie weit die belegbaren Unit-Fälle tragen. §7 hält den Rest und den dafür bereits zuständigen oder neu
  geschnittenen Träger fest.
- Die modellfreie und die modellgestützte Policy-Sicht haben verschiedene Reichweite. Ein Tag auf die gesamte
  Policy-Auswertung trotz eines bloßen Referenz-Portorakels bleibt ein Review-Befund mit
  Registerbezug `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die scheinbar gleiche Abweisung am Ziel-Wrapper und am Connector hat getrennte Ursachen. `BetreibergebundenesZielTest`
belegt `CONNECTOR_CONFIGURATION_INVALID` aus der Konfiguration. Die tatsächlich abweichende Gegenstelle mit
`BINDING_VIOLATION` trägt [Slice 250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md).
Erfolgreichen Verbindungsaufbau und Modelltransaktionen trägt `TenantModelPostgresTest`. Der native
`ObjectVersionProvenancePostgresTest` bindet die feste Zuteilung. Die tatsächliche Objekt- und Relationssicht
der ausgelieferten Modellpolicy liegt im PostgreSQL-Adapter. Die Policy-Tags des Slice bezeichnen nur das
Objektlese-Orakel und die gebundene Mandantengeltung.

### Lieferung und Prüfbelege

Der technische Lieferdiff `b48212c2a..5708ad8ce` umfasst 16 Dateien. Die Unit-Proben halten
Zielbindung, unabhängige Freigabewerte sowie das neutrale Modellprofil, die Lesesichten und die Broker-Portbindung.
Die Produktfälle in §3 tragen den erfolgreichen Aufbau, die Datenbankwirkung und den gebundenen Connector.
Der Diff bis zur Closure-Notiz umfasst 20 Dateien einschließlich Rollenberichten und
Registerbelegen. Der Lifecycle-Move und seine Verweise folgen getrennt.

Die JVM-Matrix bestätigt auf JDK 21 und 25 je 21 neue Unit-Fälle in fünf Suiten. `make coverage-check` misst
für `referenzanwendung` 422 von 1.187 Zeilen (35,5 %) und 184 von 749 Zweigen. Die Untergrenze nach der
Sperrklinke beträgt 35 % und steht gleich in Gate und Spezifikation. Bei unverändertem Nenner fehlen 528
Zeilen bis 80 %. Die bislang erfassten Familien des Folgeschnitts enthalten höchstens 342 offene Zeilen.
Der Startabgleich für Slice 353 prüft die fachlich belegbaren Pfade und den verbleibenden Bedarf.

`make stempel-check` bestätigt fünf gültige Integrations- und Generator-Einheiten. Die Matrix aus
`make spec-abdeckung` enthält 2.306 Fälle mit Kennung, 506 Festlegungen ohne Nachweis und 0 Formbefunde.
Alle drei ausgewiesenen Integrationseinheiten melden `Einheit PASS`. Die Vertragsprüfung meldet 558 Fälle PASS.

Die seriellen Produktdurchstiche liefen auf dem sauberen `5708ad8ce` nach dem letzten Main-Abgleich am
16. Dezember. Die drei Laufdatensätze nennen diesen Commit, den technischen Inhaltshash und Exit 0.

| Target | Laufzeit MEZ | Exit | JUnit |
|---|---|---:|---|
| `make e2e-embedded` | 09:30:49 bis 09:35:18 | 0 | 172 Fälle in `durchstichTest` |
| `make keycloak-e2e-embedded` | 09:35:19 bis 09:37:36 | 0 | 12 Fälle in `keycloakTest`, 1 Fall in `ganzerWegTest` |

Die JUnit-Berichte melden jeweils null Fehler und übersprungene Fälle. Bis zum Liefercommit folgen die
Closure-Dokumentation und ihre Lifecycle-Verweise im Rahmen der Ausnahme aus `SPEC-542` Anm. 10 Nr. 6 und 7.

Das technische Vollgate endete auf `5708ad8ce` nach 322 s mit Exit 0. Die Doku-Prüfung prüfte 2.760 Dateien
ohne Befund. Der Gate-Inhaltshash stimmt mit dem sauberen Arbeitsbaum überein und lautet
`14c6e2254f82a549461a526ab606e4deda49474c953732e781827b733bf8423f`.

Das [Code-Review](../../../reviews/2026-12-16-slice-352-abschluss-review.md) und die unabhängige
[Verifikation](../../../reviews/2026-12-16-slice-352-abschluss-verifikation.md) verankern die Prüfungen.
Der separate Validator entfällt für den internen Testschnitt. Die Produktdurchstiche beobachten die
reale Datenbank-, Broker- und Connector-Verdrahtung im jeweils angegebenen Aufbau.

### Risikoausgänge

- **Eingetreten.** Der Wrapper weist die übergebene Konfiguration vor dem Lookup ab. Den getrennten Fachnachweis
  der tatsächlich angesprochenen Gegenstelle trägt der in §3 verlinkte Slice 250.
- **Eingetreten.** Die verbleibende Reichweite der Modellwurzel und der Abstand zum Modulziel stehen in §3 und
  in der Abschlussmessung. Die tatsächliche Komposition zeigen die benannten Produktfälle. Der Startabgleich
  für [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
  prüft den noch belegbaren Umfang.
- **Entfallen.** Tags der Lesesicht nennen die tatsächlich beobachtete Übergabe. Die fachlich engeren
  Hilfsadapterproben halten ihren technischen Ausgang, die Produktträger der ganzen Lesesicht stehen in §3.

### Lerneintrag und Beobachtungs-Register

Die Konfigurationsprobe am Ziel-Wrapper zeichnet Lookup und Connector getrennt auf. Eine abweichende Adresse
im Auftrag und die tatsächlich angesprochene Gegenstelle haben verschiedene Träger. Die Freigabeprobe bildet
unabhängige Paketbytes und prüft die beiden tatsächlich signierenden Schlüssel an ihren öffentlichen Daten.

- [Reichweite des Abdeckungstags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-352.md)
- [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-352.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am Planstand `57d3db093` gesichtet.
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (offen) trägt das Risiko der überzähligen Portzuordnung. Weitere Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
den ausgewählten Befund beobachtbar machen. `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×)
begrenzt den Slice auf drei Liefer-Punkte. Zu `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×)
legt die Folge-ADR aus slice-328 die Bezugsgröße vor den Fällen fest. Verkörpert und weiter zu beachten sind
`BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.

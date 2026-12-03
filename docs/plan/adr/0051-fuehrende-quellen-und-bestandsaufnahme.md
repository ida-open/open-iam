# ADR-0051: Führende Quellen und Bestandsaufnahme: Port, CSV- und SAP-SuccessFactors-Adapter, Übernahme in zwei Phasen

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-QA-38`](../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0047](0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0066](0066-sap-successfactors-quelle-und-ziel.md), [ADR-0067](0067-port-module-und-domain-modelle.md)

**Schärft:** [`ARC-093`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-094`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-095`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-098`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-099`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`LH-FA-45.a`](../../../spec/specification.md#lh-fa-45a--übernahme-aus-führenden-quellen),
[`LH-FA-46.a`](../../../spec/specification.md#lh-fa-46a--bestandsaufnahme-und-kontohandlungen),
[`SPEC-356`](../../../spec/specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[`SPEC-358`](../../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter),
[`SPEC-359`](../../../spec/specification.md#spec-359--lauf-einer-führenden-quelle),
[`SPEC-360`](../../../spec/specification.md#spec-360--schutzschwellen-angehaltene-läufe-freigabe-und-verfall),
[`SPEC-361`](../../../spec/specification.md#spec-361--beteiligte-und-zurückgehaltene-werte),
[`SPEC-362`](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung),
[`SPEC-363`](../../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme),
[`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals),
[`SPEC-366`](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze),
[`SPEC-367`](../../../spec/specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates),
[`SPEC-368`](../../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung),
[`SPEC-369`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-370`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-371`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-372`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-373`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-374`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-375`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-376`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-377`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-378`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-379`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-381`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Identitäten eines Mandanten kommen aus führenden Quellen, die das System als Ganzes liest, abgleicht und bei auffälligen
Verlusten oder Änderungen erst nach Freigabe anwendet
([`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)). Eine Quelle ist
eine Vertrauensgrenze, ihre Daten sind unvertrauenswürdig, und ein Fehler darin kann viele Konten treffen. Umgekehrt
enthalten Zielsysteme Konten, die das System nicht verwaltet; die Bestandsaufnahme zeigt sie, und ein Konto wird erst
durch eine bewusste Handlung verwaltet
([`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)). Beides
läuft ohne Broker und Workflow-Server.

## Entscheidung

Wir wählen **einen Driven Port für führende Quellen mit ausgelieferten Adaptern für CSV und SAP SuccessFactors, die
Übernahme als Planung ohne Wirkung und anschließendes Anwenden je Identität, und die Bestandsaufnahme als rein lesende
Operation mit bestätigtem Zuordnen**.

1. **Port.** `IdentitySource` liegt im Port-Modul `open-iam-api`, genutzt von `open-iam-identity`
   ([ADR-0067](0067-port-module-und-domain-modelle.md)), und liefert den Vollbestand als benannte Textfelder mit einem
   Digest. Typen, Werte und Abgleich prüft das Framework, nicht der Adapter. Ausgeliefert werden `open-iam-source-csv`
   und der Adapter für SAP SuccessFactors ([ADR-0066](0066-sap-successfactors-quelle-und-ziel.md)); weitere Quellen sind
   eigene Adapter mit den Vertragsfällen des Testkits
   ([`SPEC-358`](../../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter)).
2. **Konfiguration.** Die Abbildung ist deklarativ; Ort und Zugang nennt nur eine Bindung des Betreibers
   ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)). Eine Konfiguration wirkt
   erst mit der Freigabe durch eine andere Person
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); ist die vorlegende Person gesperrt
   oder ausgeschieden, wird nicht freigegeben ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)).
3. **Phase eins, planen.** Der Lauf liest die Quelle vollständig, bildet den Plan ohne Wirkung, rät nichts und prüft die
   Schutzschwellen vor der ersten Änderung. Ein angehaltener Lauf wendet nichts an, bis eine andere Person genau diesen
   Stand freigibt, und verfällt sonst. Der Probelauf endet nach dieser Phase.
4. **Phase zwei, anwenden.** Je Identität eine Transaktion über die Use Cases der IAM-Module mit den üblichen Folgen
   ([ADR-0006](0006-transaktionale-outbox.md)), wiederholbar ohne zweite Wirkung und nach einem Abbruch fortsetzbar. Der
   Lauf wirkt kraft der freigegebenen Konfiguration; Werte zu Gunsten Beteiligter hält er zurück. Ein Austritt hängt
   nicht an einer Validierung ([ADR-0003](0003-deklarative-ausdruckssprache.md)): Weist eine die übrigen Änderungen
   eines Datensatzes zu einer bestehenden Identität ab, der ein Austrittsdatum erstmals setzt oder vorzieht, wendet der
   Lauf allein das Datum an, verknüpft eine noch unverknüpfte Identität dabei und weist den Datensatz als abgewiesen mit
   dem Kennzeichen `EXIT_APPLIED` aus
   ([`SPEC-359`](../../../spec/specification.md#spec-359--lauf-einer-führenden-quelle) Nr. 7 a)).
5. **Ausführung.** Worker der Module führen angeforderte und zeitgesteuerte Läufe in derselben JVM aus, je Quelle
   höchstens einen.
6. **Bestandsaufnahme** (`open-iam-provisioning`). Sie liest die Konten eines Ziels allein über lesende Operationen des
   Provisionierungs-Ports ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)) und hält nur den jüngsten
   Bericht. Zuordnen bestätigt genau die in einer Vorschau gezeigten Änderungen; Ausnehmen verhindert die Übernahme.
   Nichts ordnet die Bestandsaufnahme selbst zu.
7. **Konten übernehmen.** Ein Auftrag ändert ein nicht verwaltetes Konto nur nach bestätigter Zuordnung,
   freigegebener automatischer Erstübernahme ([ADR-0047](0047-zielaenderungen-mit-zweiter-person.md)) oder Nachweis
   der eigenen Anlage
   ([`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals)).

Zustände, Schwellen, Grenzen, Berechtigungen und Fehlercodes legt die Spezifikation fest (`Schärft:`).

## Verglichene Alternativen

Für die Anbindung der Quelle:

| Option | Pro | Contra |
|---|---|---|
| **A — Driven Port für den Vollbestand, Adapter für CSV und SAP SuccessFactors (gewählt)** | Das Framework steuert Zeitpunkt, Schwellen und Abgleich; CSV braucht kein weiteres System; weitere Quellen ohne Änderung des Kerns | Jede andere Quelle braucht einen eigenen Adapter oder einen Export als Datei; der Vollbestand wird bei jedem Lauf gelesen |
| B — Das liefernde System schreibt über die Driving Ports der Identitäten | Kein Port und kein Lauf im Framework | Das Verschwinden eines Datensatzes und der Umfang eines Fehlers sind nicht erkennbar, Schutzschwellen entfallen; widerspricht [`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) |
| C — Port für Änderungsmeldungen statt Vollbestand | Weniger Datenvolumen; Änderungen kommen früher an | Eine verlorene oder umgeordnete Meldung bleibt unbemerkt; widerspricht dem Vollbestand, den [`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) verlangt |
| D — Mehrere ausgelieferte Adapter für weitere Quellsysteme | Weniger Arbeit für Anwender dieser Systeme | Weitere Abhängigkeiten, Testinstanzen und Pflege; [`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) sagt allein die Adapter für CSV und SAP SuccessFactors zu |

Für die Übernahme:

| Option | Pro | Contra |
|---|---|---|
| **A — Erst planen, dann je Identität anwenden (gewählt)** | Schwellen und Probelauf vor jeder Wirkung; kurze Transaktionen; Wiederaufnahme nach Abbruch | Zwischen Planung und Anwendung kann sich der Stand ändern; ein abgebrochener Lauf lässt einen Teil angewandt |
| B — Der ganze Lauf in einer Transaktion | Alles oder nichts | Die Transaktion hielte Sperren über den ganzen betroffenen Bestand; ein Fehler an einem Datensatz verwirft alles |
| C — Datensatz für Datensatz beim Lesen anwenden | Kein Plan im Speicher; erste Änderungen sofort | Schutzschwellen sind erst nach den Änderungen bekannt; eine halb gelesene Quelle wirkt |
| D — Den gelesenen Inhalt in der Datenhaltung zwischenspeichern und daraus anwenden | Wiederaufnahme unabhängig von der Quelle | Eine zweite dauerhafte Kopie aller Personendaten der Quelle, die zu schützen und zu löschen wäre ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)) |

Für verwaiste und nicht verwaltete Konten:

| Option | Pro | Contra |
|---|---|---|
| **A — Lesende Bestandsaufnahme, Zuordnen mit bestätigter Vorschau (gewählt)** | Kein Konto wird ohne bewusste Handlung geändert; die Folgen sind vorher sichtbar | Jedes Konto, das nicht die Automatik übernimmt, braucht eine Handlung |
| B — Passende Konten bei der Bestandsaufnahme selbsttätig zuordnen | Wenig Handarbeit | Ein gesetztes Abgleichsmerkmal genügte, um ein fremdes Konto zu übernehmen; widerspricht [`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) |
| C — Keine Bestandsaufnahme, nur Drift-Prüfung verwalteter Konten | Kein weiterer Lauf und Bericht | Verwaiste Konten bleiben unsichtbar |

## Konsequenzen

- Positiv: Ohne Freigabe wirkt eine defekte, leere oder manipulierte Quelle höchstens im Rahmen der
  Schutzschwellen.
- Positiv: Der Nachweis läuft mit Dateien und mit einer Emulation der Schnittstelle von SAP SuccessFactors, ohne
  externes Quellsystem.
- Negativ: Jeder erste Lauf und jeder auffällige wartet auf eine zweite Person; solange die Gründe bestehen, werden auch
  Austritte aus der Quelle nicht wirksam.
- Negativ: Freigabe und Wiederaufnahme lesen die Quelle erneut; eine geänderte Datei macht die Freigabe ungültig oder
  beendet den Lauf mit angewandtem Teil, den erst der nächste Lauf vervollständigt.
- Negativ: Ein Verbot der Policy gegen den Anfordernden hält die einzelnen Änderungen eines Laufs nicht auf.
- Negativ: Wer die Quelldatei bearbeiten kann, wirkt wie die Quelle; den Schutz stellt der Betreiber sicher.
- Negativ: Der Vollbestand begrenzt die Größe einer Quelle und eines Ziels durch Grenzwerte und Laufzeit.
- Negativ: Berichte der Bestandsaufnahme können Personendaten verwaister Konten tragen.
- Folgepflicht: Die Betreiberanleitung führt den Schutz der Quelldatei und die Bindungen.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Mit eingeschalteter automatischer Erstübernahme übernimmt ein Auftrag jedes Konto, das dem Abgleichsmerkmal entspricht (`THR-044`) | `ARC-095` | Sie ist aus, bis eine Änderung mit zweiter Person sie einschaltet, und das Abgleichsmerkmal ist geschützt | ein Auftrag mit ihr ein Konto einer anderen Person oder ein privilegiertes Konto übernimmt (Messgröße: ein Fall) |
| Ein Wert, den jemand vor der Abbildung an der eigenen Identität gesetzt hat, gilt nach ihr als Abgleichsmerkmal weiter (`THR-044`) | `ARC-095` | Das Abgleichsmerkmal ist geschützt erst ab der Freigabe der Abbildung; ein früherer Wert ist ein gewöhnlicher Wert der Identität, und die Freigabe mit zweiter Person gilt der Abbildung, nicht den vorhandenen Werten | ein Auftrag wegen eines solchen Werts ein fremdes Konto übernimmt (Messgröße: ein Fall) oder die Freigabe vorhandene Werte prüfen soll |
| Nach einem Restore fehlen die im Verlustfenster aufgenommenen Anfordernden eines angehaltenen Laufs (`heldRequesters`) und sind bei einem späteren Lauf nicht von der Freigabe ausgeschlossen | `ARC-093` | Die Vier-Augen-Regel gilt weiter gegen die Anfordernden des Laufs und gegen die Ändernden der wirksamen Konfiguration; angehaltene Läufe verfallen beim Restore | eine so zugelassene Freigabe Werte zu Gunsten der Freigebenden anwendet (Messgröße: ein Fall) |
| Kontoname und Distinguished Name aus einem pseudonymisierten Attribut stehen im Bericht der Bestandsaufnahme im Klartext, auch beim Lesen ohne Leserecht an diesem Attribut; ist der Kontoname gleich dem maskierten Abgleichswert, schützt dessen Maskierung nichts (`THR-086`) | `ARC-095` | Das Lastenheft nimmt Kontonamen und Distinguished Names von der Maskierung wörtlich aus, und die Spezifikation folgt dem Wortlaut; der Abruf ist berechtigt, auf den Mandanten begrenzt und auditiert, und die übrigen Felder aus pseudonymisierten Attributen bleiben maskiert | ein Betreiber meldet Personendaten aus einem pseudonymisierten Attribut im Kontonamen eines Berichts (Messgröße: ein Fall) oder der Operator antwortet auf die Lesart-Frage zu Kontonamen mit der Maskierung |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E mit CSV-Fixtures und Fake-Zielsystem | `QUE-E2E-001` bis `QUE-E2E-026` und `BES-E2E-001` bis `BES-E2E-013` | `make identity-e2e-embedded`, `make identity-e2e-distributed` |
| E2E der Quelle SAP SuccessFactors gegen die Emulation | `SF-E2E-001` bis `SF-E2E-005` ([`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates)); nicht gebaut, die Fitness Function dazu trägt [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) | `make successfactors-e2e-embedded`, `make successfactors-e2e-distributed` |
| Sicherheitsfälle | `SEC-42` bis `SEC-45`: manipulierte Quelle, Selbstbegünstigung, Kontoübernahme, fremde Zugangsdaten | `make security-negative-test` |
| Port-Contract-Fixtures | `IdentitySource` mit den CSV-Fällen, lesende Kontenliste der Ziele, Gleichzeitigkeit nach [`SPEC-366`](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 9 | `make contract-test` |
| Leistungsmessung | Dauer von Quellenlauf und Bestandsaufnahme ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 6) | `make performance-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft einen dritten ausgelieferten Adapter neben CSV und SAP SuccessFactors, Änderungsmeldungen statt
  Vollbestand oder einen atomaren Lauf verlangt;
- die Messung von Quellenlauf oder Bestandsaufnahme
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) ihre
  Zeiten einen dann festgelegten Zeitwert verfehlen oder ein Bestand die Grenzwerte überschreitet;
- ein Lauf ohne Freigabe trotz überschrittener Schwelle anwendet oder ein Konto ohne Zuordnung, Automatik oder Nachweis
  geändert wird (Messgröße: ein Fall);
- zu Nr. 5 (Ausführung): zwei Läufe derselben Quelle laufen gleichzeitig, oder ein angeforderter oder zeitgesteuerter
  Lauf startet nicht ohne einen Broker, einen Workflow-Server oder einen Scheduler-Dienst (Messgröße: ein Fall);
- zu Nr. 6 (Bestandsaufnahme): sie ruft eine schreibende Operation eines Ziels auf, ordnet selbsttätig zu, eine
  Zuordnung ändert mehr als die gezeigte Vorschau, oder ein Auftraggeber verlangt die Berichte früherer Läufe
  (Messgröße: ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-01 | Zweiter ausgelieferter Quell-Adapter, Port erweitert | [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) |
| 2026-12-01 | Ort des Ports: Port-Modul `open-iam-api` | [ADR-0067](0067-port-module-und-domain-modelle.md) |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Titel, Kernsatz, Option A und positive Konsequenz nennen die Adapter für CSV und SAP SuccessFactors, wie Nr. 1; erster Trigger auf einen dritten Adapter; Re-Evaluierungs-Trigger zu Nr. 5 und Nr. 6 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Fitness Function nennt den Nachweis der Quelle SAP SuccessFactors mit der Emulation (Soll, getragen von [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md)); Bezug nennt ADR-0066 und [ADR-0067](0067-port-module-und-domain-modelle.md) | Review-Report [`2026-12-02-adr-paket-iam.md`](../../reviews/2026-12-02-adr-paket-iam.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Nachzug, weiter Proposed: hingenommene Folge zum Wert vor der Abbildung des Abgleichsmerkmals (`THR-044`) | — |
| 2026-12-03 | Nachzug, weiter Proposed: hingenommene Folge zum Klartext von Kontoname und Distinguished Name im Bericht (`THR-086`) | — |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |

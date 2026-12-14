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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-357` Nr. 5 und 6 (Zielzugang) · `SPEC-041` a) bis c) und `SPEC-463` Nr. 3, 4
und 6 (Freigabenachweis) · `SPEC-300` Nr. 3 und 5, `SPEC-346` Nr. 3 f), `SPEC-349` Nr. 3 c), `SPEC-385`
Nr. 10, `SPEC-388` Nr. 1 und 7 (neutrales Profil, Lesesicht) · `SPEC-042` h), `SPEC-494` (Vorprüfung) ·
`SPEC-428` Nr. 3 und 7, `SPEC-429` Nr. 1 und 9 (Broker-Bindung) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** —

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
[slice-351](slice-351-basiskomposition-der-referenzanwendung-abdecken.md) misst der Lauf den Modulstand mit
`make coverage-check`. §3 nennt Commit, Zeilen, Untergrenze und Rest je Klasse. Die Untergrenze folgt der
Sperrklinke aus [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
Die Reihe bis [slice-353](slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
trägt das Ziel von 80 % aus `make test`. Der gemessene Rest nach diesem Slice bestimmt, welche Fälle der
nachfolgende Schnitt für dieses Ziel liefern kann.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vorprüfung der Basiswurzel, Identitätsauflösung mit eingebundenen IAM-Ports sowie Archiv- und Audit-Verdrahtung
  trägt [slice-351](slice-351-basiskomposition-der-referenzanwendung-abdecken.md). Versionswechsel, Referenzschema
  und Auditprüfung trägt [slice-353](slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
  `BlfObjectPolicyData` gehört hier allein mit seiner eigenen Objektlesesicht zum Nachweis. Den historischen
  Versionsdatensatz prüft der zugehörige Produktfall bei slice-353.
- Annahme der Betreiberliste, Claims, Audit und Zielentfernung liegen in `blf-security` bzw. der Provisionierung.
  Der Referenzfall prüft den Zugang zu einer übergebenen Konfiguration. Das Dateiformat der Zugangsdaten belegt
  der vorhandene `DateiSecretProviderTest`. Die Zielprobe reicht im Unit-Lauf ausschließlich künstliche Referenzen
  an den Connector weiter.
- Prüfung der Freigabe und Aktivierungsreihenfolge liegen beim Katalog und im echten Modellpfad. Die Modellregeln,
  Graphsuche und Aufwandsermittlung liegen bei `blf-policy`, die zeitgebundene PostgreSQL-Sicht bei
  [slice-350](slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md). Gegenstand hier
  sind Nachweisbytes, Lookup und Grenzentscheidungen der Referenzkomposition.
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

- [ ] Ziel: `BetreibergebundenesZiel` prüft Mandant, Zielkonfiguration und Bindung für Lesen und Schreiben.
      Der passende Auftrag behält Nutzdaten und Sitzung und verwendet die Referenzen des wirksamen Betreiberstands.
      Die Grenzfälle führen bis zum erwarteten Ergebnis und halten den Connector unberührt.
- [ ] Freigabe: `Freigabe` erzeugt prüfbare kanonische Nachweisbytes je Mandant und Rolle für Regel- und
      Modellpakete. Die bewusst unvollständige Probe trägt nur die Erstellerunterschrift.
- [ ] Komposition: Fälle beobachten Vorprüfung und neutrales Profil der Modellwurzel, den Auditentwurf ohne
      Identitätsbestand, die begrenzten Policy-Lesesichten und die Übergabe der Broker-Konfiguration und Signale.
      Die Tabelle in §3 benennt das eigene Orakel je Grenze und den vorhandenen Beleg für ihre Produktanbindung.

### Abnahme- und Closure-Pflichten

- [ ] Die Satz- und Zustandsmatrix in §3 ordnet jeder berührten Zusage ihre Eingangsstände, vertragliche Vorrangpaare,
      Unit-Fall, vorhandenen Produktbeleg oder Abgrenzung zu. Orakel und Tags folgen dem Wortlaut der Zusage.
- [ ] Die Zeilen für `referenzanwendung` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` folgen der
      Sperrklinke aus [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
      §7 nennt den gemessenen Ausgangswert und den neuen Stand, einschließlich des Restes bis zum Modulziel.
      Eine Anhebung steht in beiden Einträgen und in der Historie der Spezifikation.
- [ ] Für jede tragende Bedingung hält die Tabelle in §3 einzelne Gegenproben mit Stelle, Mutation und rotem Fall aus
      einer Wegwerfkopie des committeten Stands. Bei einem Vertragsbefund benennt §7 die konkrete Stelle und ihren
      Träger. Bei offenen Orakeln bleibt der Abdeckungsstand sichtbar.
- [ ] Der Diff in §7 bleibt auf die Datei-Tabelle in §3 begrenzt. Jeder neue oder geänderte Fall hat seine tatsächlich
      geprüften Festlegungen als `@spec` im KDoc
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 5 und 6).
      `make spec-abdeckung` endet mit Exit 0 und die Matrix wird nach dem letzten Merge von `main` im Zweig
      erzeugt und committet. Den verbleibenden Unit-Bestand trägt
      [slice-459](slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md).
- [ ] `make gates` ist grün. `make stempel-check` meldet gültige Integrations- und Generatorstempel. Bei einem
      ungültigen Stempel folgen `make contract-test` und `make integration-test`. Die erzeugten Stempel liegen
      mit Commit vor (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff unter `referenzanwendung/` löst `SPEC-542` Anm. 10 Nr. 7 aus. Die Planner-Closure fährt die
      bestehenden `make e2e-embedded` und `make keycloak-e2e-embedded` jeweils einmal nacheinander auf dem
      Stand, der nach `main` geht. §7 belegt Exit und Commit je Target
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Review und getrennte Verifikation sind in `docs/reviews/` verankert, Doku ist bei geändertem öffentlichem
      Vertrag aktualisiert. §7 trägt den Steering-Loop-Eintrag, den Register-Beleg oder den Ausgang ohne
      Beobachtung und die Ausgänge aus §6. Die Wellen-Closure prüft Anker, Folge-Slice und Register zusammen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/`, dort `BasiskompositionTest.kt`, `DateiSecretProviderTest.kt` als vorhandene Belege, dazu Fälle im Paket der Referenzanwendung | bei Bedarf update, neu | Die vorhandenen Fälle zu Provider-Wahl, Dateiform und Konfigurationsprüfung bleiben die Ausgangsbelege. Der Slice ergänzt die beobachtbaren Ziel-, Freigabe- und Kompositionsgrenzen. |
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

**Schmale Nähte.** Zielaufrufe arbeiten an `ProvisioningTarget`. Falls der konkrete `AdoptOperatorBindings`
einen Speicheraufbau nur für den Ziel-Wrapper erzwingt, bekommt dieser dessen gebundene Methode
`activeTarget` über eine interne Konstruktor-Naht mit derselben Signatur. Die Produktbindung ruft unverändert
die gleiche Methode auf. Die Unit-Probe zeichnet Anfrage, Antwort und Nichtaufruf auf. Für
`IdentityFreeAuthorization` genügt bei Bedarf Modulsichtbarkeit für den bestehenden Wrapper über
`AuthorizationStep` und `Clock`. `BlfObjectPolicyData` bindet bereits `ObjectStoreReads`.
`ReferenceBrokerReception` hat `MessagePublisher` und die übrigen Ports bereits als Eingänge.
Der Unit-Quellsatz kann die lokalen Portaufrufe mit kleinen Doubles der vorhandenen Schnittstellen beobachten.
`PostgresConnectionPool` öffnet beim Bau Verbindungen. Der negative Kompositionstest beobachtet den
unberührten Verbindungs-Supplier.
Erfolgreiche Konstruktion, Verbindungsbezug und Transaktionen belegen die Produktträger. Die geprüfte
Verdrahtung umfasst keine JDBC-Klassenausnahme nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8.

### Satz- und Zustandsmatrix

| Stelle und Eingangszustände | Unit-Orakel | Produktbeleg oder Abgrenzung |
|---|---|---|
| `SPEC-300` Nr. 3 und 5, `SPEC-357` Nr. 5 und 6: Mandant passend oder fremd. Zielkennung und Zugang je passend oder abweichend, auch gemeinsam mit fremdem Mandanten. | Fremder Mandant wird vor der Bindungsabfrage und unabhängig vom Zielzustand abgewiesen. Abweichende Zielkennung, Bindungskennung oder Zugangsdaten der Konfiguration blockieren die Weitergabe. Lesen und Schreiben halten denselben Geltungsbereich. | `BetreibergebundenesKeycloakZielTest` beobachtet wirksame Referenz, fremden Mandanten und ausgetauschte Bindungskennung an der Referenzkomposition. Die Fälle unterbrechen den Weg am SecretProvider vor einer Zielsystemwirkung. |
| `SPEC-357` Nr. 5 und 6: noch kein lokal wirksamer Stand, falsche Zielbindung, anderer Portfehler, wirksamer Stand. Jede konfigurierte Adresse hat einen Partner oder genau eine weicht ab. | Nur der wirksame Stand darf den Connector erreichen. Fehlender Stand bleibt `RETRYABLE`. Eine typisierte Konfigurationsabweisung bleibt dauerhaft. Die Probe auf einen anderen Fehler lässt ihn durch. Für den passenden Stand erhält der Connector dieselbe Anfrage bzw. denselben Auftrag und die Sitzung. Zieladressen bleiben gleich, Referenzen kommen aus der Bindung. Schema, Host und Port werden getrennt geprüft. | `OperatorBindingOperationsTest` und `OperatorBindingPostgresTest` tragen Übernahme, Freigabe, Restore- und Mandantengrenze der Quelle des Stands. Die Abgrenzung zwischen abweichender Zielkonfiguration (Nr. 6) und einer tatsächlich abweichenden Gegenstelle (Nr. 5) wird bei der Fallanlage am konkreten Portwortlaut geprüft. |
| `SPEC-041` a) bis c), `SPEC-463` Nr. 3, 4 und 6: Regel- oder Modellpaket, gleichwertige JSON-Anordnung, verschiedene Werte für Mandant, Installation und Rolle, vollständiger oder bewusst unvollständiger Nachweis. | Vollständiges Tupel, kanonischer Digest, UTC-Zeitform, unterschiedliche öffentliche Schlüssel und zugeordnete Principals. Unabhängige Prüfung der erzeugten Unterschrift über die Bytes aus Nr. 6, je eigene Rolle und ihr Schlüssel. Fehlende Freigabe erhält allein die Erstellerunterschrift. Test prüft keine feste Uhrsekunde. | `TenantModelPostgresTest` prüft die Annahme und die Abweisungen bei Scope-, Integritäts- und Sequenzabweichungen. Der Helper erzeugt Nachweise für `TENANT`. `INSTALLATION`, abgelaufene Schlüssel, Laden und Relativfolge prüfen Katalog und vorhandene Fälle. |
| `SPEC-042` h), `SPEC-494`: Kennungsform ohne Angabe, aktivierter Tokenmodus und ungültige Länge. | Der Connection-Supplier bleibt beim Konfigurationsfehler unberührt. Die vorhandene Probe zur leeren Aktivierungsgruppe bleibt ein eigener Beleg. Neutrales `schema()` und Snapshot belegen registrierten Modelltyp ohne IAM-Identitätstyp. | `BasiskompositionTest` hält die fehlerhafte Länge vor Verbindung. `TenantModelPostgresTest` hält die tatsächlich konfigurierte Form am Schemaport. Echte Initialisierung und Anschluss eines Replikats bleiben Produktbelege. |
| `SPEC-346` Nr. 3 f), `SPEC-349` Nr. 3 c): ohne Identitätsbestand keine beanspruchte Kennung, gültig geformte Kennung, ungültige Form. | Ohne Kennung bleibt die Antwort der delegierten Auflösung. Mit Kennung folgen `IDENTITY_CONTEXT_MISMATCH` und Auditentwurf mit Principal, Mandant, Korrelation und Zeit aus der gebundenen Uhr. Nur eine korrekt geformte Kennung steht im Entwurf. | `TenantModelPostgresTest` beobachtet die Abweisung einer behaupteten Identität im neutralen Profil. Die Prüfung gespeicherter Principal-Zuordnungen und der Audit-Write-Pfad gehören der Basis bzw. den Auditträgern. |
| `SPEC-300` Nr. 5, `SPEC-385` Nr. 10, `SPEC-388` Nr. 1 und 7: gleiche oder widersprechende Scope-Angabe, Installation oder Mandant, Suchtreffer bzw. fehlendes Objekt, Cursor und Limit. | `BlfObjectPolicyData` bindet Objektabfragen an dieselbe Tenant-Transaktion. Find und Page übergeben Typ, ID, Anker und Limit. Widerspruch endet vor Portzugriff. Eingeschränkte Relation und Relationsabfrage bleiben ausgeschlossene Pfade dieses Hilfsprofils. `NoPolicyData` stellt der festen Policy ihre leere Sicht mit gleicher Transaktion und gleichem Scope zur Verfügung. | Die Modellwurzel bindet `PostgresPolicyDataSource`. `TenantModelPostgresTest` prüft echten Objektwert und stabilen Lesestand. `BlfObjectPolicyData` tritt im Bestand als Objektlesesicht in `ObjectVersionProvenancePostgresTest` auf. `NoPolicyData` trägt allein `GrantPolicy` ohne Datenabfrage. |
| `SPEC-428` Nr. 3 und 7, `SPEC-429` Nr. 1 und 9: konfigurierte Rollen einzeln und gemeinsam, Dauerhaftigkeit gewählt, `UNREACHABLE` vor `VERIFIED`, anschließend Stopp. | Der Test-Publisher sieht Abonnements, Typmengen und Dauerhaftigkeit aus der Konfiguration. Solange die Prüfung aussteht und nach Stopp nimmt der gebundene Port keine Arbeit an. Vorbereitung und Signale beobachten nur die Referenzbindung. Fehler- und Retry-Verarbeitung prüft der Kernel. | `BrokerMessageIntakeTest` trägt Rollen, Wiederprüfung und Aufnahmephasen. `ProzessBrokerDurchstichTest` beobachtet Rollenwirkung an echter PostgreSQL-Spur mit kontrollierter Zustellung. Slice-463 trägt den Nachweis der Produktkonfiguration und die offenen Katalogorakel. |

**Gegenproben.** Je Fehlerklasse steht vor dem Review eine beobachtete Einzelprobe im isolierten Arbeitsbaum.
Für den Ziel-Wrapper kippt jede Scope- und Zielgrenze einzeln. Von zwei Endpunkten weicht einer isoliert in Schema,
Host oder Port ab. Ein unverändert vom Aufrufer übernommener statt wirksamer SecretRef lässt den passenden Test rot
werden. Digest- und Tupelprüfung unterscheiden Änderung je Feld, vertauschte Rollen und fehlende Freigabe.
Die übrigen Proben setzen den Verbindungszugriff vor die Vorprüfung, übernehmen eine ungültige Identitätskennung
in den Entwurf, ändern Anker oder Mandant der Lesesicht, lassen eine gebundene Rolle aus oder starten den Intake
vor der Freigabe. Schutzwirkungen am realen Produkt werden am vorhandenen Produktträger beurteilt.

**Kataloggrenze.** [Slice 429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md)
und [Slice 431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md) tragen
die dokumentierten Teilbelege. [Slice 455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md)
verankert Versionskonflikt und Objektlöschung in
[slice-456](slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md), Regelaktivierungs- und Rückschreibfolge
in [slice-457](slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md) und Mandantenlöschung in
[slice-458](slice-458-mandantenloeschlauf-im-e2e-belegen.md). Die gesonderten Freigabe-, Prozess-, Broker- und
Keycloak-Nachweise nach dem Tag-Abgleich liegen bei
[slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md). Die Unit-Fälle dieses Slice
ändern keinen dieser Katalogbefunde.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) liegt in `done/` und
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-351](slice-351-basiskomposition-der-referenzanwendung-abdecken.md) liegt in `done/` und der Modul-WIP-Platz
nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. §3 hält den Startabgleich und die konkret
benötigten Nähte. Der Lauf prüft die aktiven Slices von Welle 004 auf gemeinsame Dateien der Referenzanwendung.
Ein laufender Slice derselben Komponente sperrt den Start.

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
  Gegenstelle `BINDING_VIOLATION`. §7 benennt bei einem Widerspruch den betroffenen Portaufruf, den Wortlaut und
  den Träger der Entscheidung. Der Unit-Fall verwendet allein ein belegtes Orakel.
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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.

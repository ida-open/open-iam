# Slice slice-351: Basiskomposition der Referenzanwendung abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-09](../../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-101` · `SPEC-187` Nr. 2 und 8 bis 12 · `SPEC-298` Nr. 2 bis 5 ·
`SPEC-428` Nr. 2 und Nr. 3 a), c) und f) · `SPEC-341` Nr. 1 · `SPEC-346` Nr. 2 b) und Nr. 3 ·
`SPEC-348` Nr. 4 · `SPEC-349` Nr. 3 c) · `SPEC-388` Nr. 1 · `SPEC-404` Nr. 7 · `SPEC-411` Nr. 1, 7 und 8 ·
`SPEC-418` bis `SPEC-420` · `SPEC-441` Nr. 3 f) und Nr. 7 · `SPEC-482` Nr. 1, 2 und 7 · `SPEC-538` bis `SPEC-539` ·
`SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** Codex · Zweig: `slice-351`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel.** Unit-Fälle belegen in der Basiskomposition die Vorprüfung der gebundenen Ports, die Übergabe des
Mandantenkontexts an die Identitätsauflösung und die Grenzen der Archivvorprüfung und der Audit-Lesekomposition.

**Ist und Ziel.** Nach den Closures von [slice-341](../done/slice-341-postgresql-archiv-abdecken.md) und
[slice-340](../done/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) misst der Lauf mit
`make coverage-check` den Stand von `referenzanwendung` aus `make test`. §3 hält den Commit, die Zeilen je
Gegenstand und die Untergrenze am Start fest. Die Untergrenze folgt der Sperrklinke auf dem Closure-Stand.
Diese Etappe,
[slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
und [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
tragen den Weg zum 80-%-Ziel aus `SPEC-538`. Die Startmessung zeigt den noch erreichbaren Anteil im Schnitt.
Messläufe mit Testumgebung dienen der Diagnose.

**Abgrenzung**

- [slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) trägt
  Zielkonfiguration, Betreiberbindung, Secret-Dateiformat, Freigabe und Modellkomposition einschließlich
  Policy-Fachdaten. Hier zählt die Vorprüfung der Basiswurzel für Identity- und Access-Bindungen und für die
  fehlende Guard-Bindung. Den Aufruf ohne Identitätsbestand nach `SPEC-346` Nr. 3 f) trägt die Modellkomposition
  in Slice 352.
- [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md) trägt
  Versionswechsel, Schema, den Audit-Betreiberaufruf in `AuditChainVerification` und die Ausgabe. Hier zählt die
  Übergabe von schreibfreiem Lesestand, Mandantenregister, Kettenleser und Schlüsseln in `AuditVerificationComposition`.
- Die Archivvorprüfung beobachtet Erreichbarkeit und die Konstruktorfreigabe des registrierten Identity-Profils.
  Die Löschablage ist im Vertrag für jede Installation mit aktiver Ablage Pflicht (`SPEC-411` Nr. 1).
  Die Referenzwurzel prüft ihre Bindung derzeit am registrierten Identity-Profil. Die vollständige Bindung und
  Wiederanwendung von Löschungen und Vermerken vor `READY`
  trägt [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md), die Abschaltung
  [slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md) und die IAM-Quellenvermerke beim Restore
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Die PostgreSQL-Rollen,
  Tabellen und die Datenbankwirkung trägt [slice-341](../done/slice-341-postgresql-archiv-abdecken.md).
- `SPEC-335` bindet den Keycloak-Anmelde-Realm über OIDC. Der hier gelesene E2E-Bestand belegt die
  Provisionierung in einen Ziel-Realm. Die produktneutralen Principal-Entscheidungen folgen `SPEC-346` und
  `SPEC-349`. Anmeldekomposition und die Einbindung ihres Issuers gehören zu den Aufbauten nach `SPEC-335`.
- Die E2E-Orakel zu Versionskonflikt und Objektlöschung, Aktivierungsfolge und Rückschreibvorrang, Mandantenlöschlauf
  sowie weiteren Prozess-, Broker-, Tresor- und Keycloak-Fällen tragen
  [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md),
  [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md),
  [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md) und
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
- Unit-Fälle prüfen Zusagen der Komposition an ihren vorhandenen Grenzen. `BlfModelMeasurement` und der
  Quellsatz `messung` tragen die Leistungsdiagnose. `durchstich` trägt die realen Produktläufe in §3.
  Ein gegenüber der Spezifikation abweichender Bestand bekommt für die Closure seinen Träger in §7.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Basiswurzel: Die Unit-Fälle beobachten Code und betroffenen Vertrag der Konfigurationsfehler vor Zugriff auf die
      Hauptdatenhaltung. Sie trennen das Bestandsprofil ohne registriertes `identity`, die nach Typen erforderlichen
      Bindungen und den bedingten Brokeranschluss. §3 benennt die vorhandenen Produktbelege und die offenen Bindungen.
- [x] Identitätssicht: Die Unit-Fälle beobachten die Zuordnung vor der Policy, mit Geltungsraum, Principal und
      Aufrufzeit. Abweichung und eine Zuordnung ohne vorhandene Zielidentität liefern die jeweilige Abweisung
      samt Audit-Entwurf. Ein Principal ohne Zuordnung und ohne beanspruchte Identität bleibt ohne Identität.
      Zugriffe auf Daten, Ergebnis der Policy und Audit-Persistenz tragen die gebundenen Fälle in §3.
- [x] Archiv- und Audit-Verdrahtung: Die Unit-Fälle beobachten die Freigabegrenze der Archivvorprüfung, einen
      gelesenen oder abgewiesenen Archivstand je Mandant und die gemeinsame schreibfreie Sicht der Audit-Prüfung.
      §3 nennt die Produktbelege und den Träger der vollständigen Wiederanwendung.

### Abnahme und Closure

- [x] Satz- und Zustandsmatrix: §3 enthält je Satz im Gegenstand den ausführbaren Fall, den Träger der
      Produktprobe oder die begründete Grenze. Die Namen der Fälle entsprechen den unmittelbar beobachteten Zusagen.
- [x] Untergrenze: Die Zeilen von `referenzanwendung` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach
      der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:
      größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in
      der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `referenzanwendung/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt`,
      `docs/developer/spec-abdeckung.md`, `stempel/` und die Unit-Sensorbindung in §3, dazu bei Bedarf die internen
      Nähte aus §3.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der Unit-Dateien trägt
      [slice-459](../done/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md)
      nach den drei Modul-Slices.
- [x] `make gates` und `make stempel-check` sind grün. Falls ein Integrations- oder Generator-Stempel ungültig ist,
      fährt der Implementer `make contract-test` und `make integration-test` und committet die erzeugten Stempel
      (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Jede Datei unter `referenzanwendung/` löst die Closure-E2E aus (`SPEC-542` Anm. 10 Nr. 7). Nach dem letzten
      Merge von `main` in den Zweig fährt die Closure alle bestehenden Targets aus `make help`, derzeit
      `make e2e-embedded` und `make keycloak-e2e-embedded`, einmal nacheinander auf dem Stand für `main`.
      §7 nennt je Target Exit 0 und Commit. Eine spätere Änderung außerhalb der Ausnahme nach `SPEC-054`
      löst den Lauf erneut aus ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/BasiskompositionTest.kt` | ergänzen | Vorprüfung anhand fehlender Bindungen, vorhandene Konfigurationsfälle als Ausgang |
| `IdentityReadAuthorizationTest.kt` unter `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | neu | Kontext, Auflösung, Urheber und Audit-Entwurf an der gebundenen Identitätsmethode |
| `IdentityArchiveStartupTest.kt` und `CompositionReadProbe.kt` im Unit-Paket `komposition` | neu | Archivprüfung mit gestellter Mandantenliste, getrennten Archivrollen und aufgezeichnetem Lesestand |
| `AuditVerificationCompositionTest.kt` im Unit-Paket `komposition` | neu | Betreiberliste, Lesetransaktion je Kette, Schlüsselsicht und Fehlerausgänge |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | neu | Unit-Fälle zu Principal-Auflösung, Archivvorprüfung und Audit-Lesekomposition |
| `Basiskomposition.kt`, `ReferenceIdentityReads.kt`, `IdentityArchiveStartup.kt`, `AuditVerificationComposition.kt` unter `referenzanwendung/src/main/` | interne Naht bei Bedarf | dieselbe geprüfte Vorprüfung und dieselben gebundenen Verträge am Produktpfad |
| `harness/README.md` §Sensors, `harness/sensors/test.md` | update | Unit-Fallbindung desselben Commits |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | beide Untergrenzen aus der Messung am Closure-Stand gleich fortschreiben |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach letztem Merge aus `make spec-abdeckung`, ausschließlich aus Läufen geschriebene Stempel |

**Startabgleich.** `make coverage-check` misst den Modulwert, die Untergrenze und den Abstand zum Ziel aus
`make test`. §3 hält ungedeckte Zeilen für `Basiskomposition`, `IdentityReadAuthorization`,
`IdentityArchiveStartup` und `AuditVerificationComposition` am gemessenen Start-Commit fest. Der Lauf vergleicht
den Rest bis zum Ziel mit dem vertraglich prüfbaren, disjunkten Umfang in 351, 352 und 353. Lässt sich eine
Restmenge wegen eines fehlenden Vertrags oder eines größeren Umbaus nicht belegen, benennt §6 den Träger oder die
Rückführung. Die Zahl der ausgeführten Zeilen bleibt eine Messgröße.

**Messung am Lieferstand von Slice 340.** `make coverage-check` auf `1b4266602` meldet für `referenzanwendung`
225 von 1.166 Zeilen (19,2 %) bei einer Untergrenze von 15 %. Die JaCoCo-Proben desselben Quellstands weisen
folgende Klassenfamilien aus.

| Familie | Gedeckt | Gesamt | Offen |
|---|---:|---:|---:|
| `Basiskomposition` | 121 | 392 | 271 |
| `IdentityReadAuthorization` | 0 | 30 | 30 |
| `IdentityArchiveStartup` | 0 | 20 | 20 |
| `AuditVerificationComposition` | 0 | 8 | 8 |

Bei unverändertem Nenner fehlen 708 gedeckte Zeilen bis 80 %. Die getrennten Familien von Slice 352 und 353
enthalten zusammen 533 offene Zeilen. Der rechnerische Spielraum in den drei Plänen enthält produktive
Konstruktor- und Laufpfade. Der Gegenstand dieses Slice umfasst die Vorprüfung und die drei gebundenen
Kompositionspfade in §1. Der Fallabgleich nimmt deren bestehende Produktträger als Grenze. Weitere belegbare
Zeilen bis zum Modulziel werden vor den folgenden Ansprüchen neu abgeglichen.

**Pfadabgleich.** `Basiskomposition` verwendet die bereits vorhandenen PostgreSQL-Ports. Die Audit-Komposition
verwendet deren schreibfreien Lesestand. Die Referenzanwendung bindet auch die Persistenz-Fixtures ein. Beim
späteren Anspruch von Slice 350 werden Port- und Fixture-Diff sowie die zugehörigen Prüfungen gegen den
veröffentlichten Referenzstand abgeglichen. Der Modul-WIP-Platz und die gemeinsamen Abschlussläufe folgen
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).

Der Startabgleich auf `9ddacb7e6` zählt 14 Dateien unter `referenzanwendung/src/test` und 64 Testdeklarationen.
Die Bestandsabfrage verwendet `git ls-files referenzanwendung/src/test` und
`rg -c '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b' referenzanwendung/src/test` ab.
`BasiskompositionTest` führt bereits Konto ohne gebundenen Guard, Broker-Prozessbetrieb ohne Intake,
Konfigurationsgrenzen und fehlenden Secret-Provider vor. Neue Fälle ergänzen die fehlenden Zellen. Die
vorhandenen Fälle unter `durchstich` bleiben Träger der in der Tabelle konkret beschriebenen Aussagen.

**Erster Testschnitt an der Basiswurzel.** Die bestehenden Kotlin-Fälle bleiben erhalten.

| Gegenprobe und Norm | Erwarteter Ausgang | Träger |
|---|---|---|
| Registrierte Identity ohne Suchschlüssel, `SPEC-346` Nr. 2 b) und `SPEC-428` Nr. 3 a) | `PORT_NOT_CONFIGURED` mit `LookupKeyProvider` vor der Hauptverbindung | Konstruktor und `PrincipalIdentityDurchstichTest` |
| Identity mit Suchschlüssel und ohne Löschablage, `SPEC-411` Nr. 1 und `SPEC-428` Nr. 3 a) | `PORT_NOT_CONFIGURED` mit `DeletionLogArchive`; weder Hauptverbindung noch Schlüsselabfrage | Konstruktor und `PrincipalIdentityDurchstichTest` |
| Modellpolicy im Bestandsprofil oder mit Identity ohne Rolle, `SPEC-388` Nr. 1 | `PORT_NOT_CONFIGURED` mit `EffectiveRoleSource` vor der Hauptverbindung | Der registrierte Rollentyp setzt den Zieltyp Identity voraus. Rollen-/Identity-Bindung und die positive Kontrolle folgen im vollständigen Profil. |
| Broker-Aufbewahrung 0 und 1 Tag, `SPEC-418` | `EVENT_CONFIGURATION_INVALID` bei 0, erster Verbindungsauftrag bei 1 mit gebundenem Broker | Der bestehende Prozess-Broker-Durchstich trägt die erfolgreiche Brokerbindung. |
| Bereinigungsintervall bei 1 s minus 1 ns und bei 1 s, `SPEC-419` | Abweisung mit `EVENT_CONFIGURATION_INVALID` oder erster Verbindungsauftrag | Konstruktor; erster Verbindungsauftrag beobachtet allein das Ende der Vorprüfung. |
| Aktivierungsgruppe 1 als lokale Minimalbelegung, `SPEC-420` | Erster Verbindungsauftrag; bestehender Fall hält die Abweisung bei 0. | Konstruktor und vorhandener lokaler Produktweg. |

Der erste Testschnitt auf `4471c4490` endete am 2026-12-16 um 08:20:30 MEZ mit Exit 0.
Die Unit-Suite `BasiskompositionTest` führt 25 Fälle auf JDK 21 und JDK 25 einschließlich sechs neuer Methoden.
`make coverage-check` misst 20,3 % (237/1166), zwölf zusätzliche Zeilen bei unverändertem Nenner.
Die Matrix meldet 2270 Fallkennungen und null Formbefunde. Die Dokumentation meldet null Befunde.

Die Konstruktorfälle beobachten die Reihenfolge der Abweisungen bei mehreren fehlenden Bindungen. Für
`DeletionLogArchive` und `DurableMarkArchive` isoliert `PrincipalIdentityDurchstichTest` in
„registrierte Identität verlangt Schlüssel und Archiv vor jeder Anfrage“ jeweils die fehlende Rolle bei gebundener
anderer Rolle und gebundenem Suchschlüssel. Der Lookup-Fall dieser Gruppe prüft die Priorität. Eine Einzelabsenz
bei beiden vorhandenen Archivrollen gehört an die Präsenznaht.

Die Grenzfälle zu `SPEC-419` und `SPEC-420` tragen den vorgegebenen Fehlercode oder den Verbindungsaufruf. Der
Bestand legt in der Vorprüfung bei unzulässigem Intervall und unzulässiger Gruppe keinen strukturierten
`InitializationFailed.parameter` fest. Ausdrücklicher Initialisierungsaufruf, Parameter und Rückkehr nach
`CREATED` folgen `SPEC-428` Nr. 1, 3 a) und 4. Träger ist die
[FrameworkLifecycle-Triggerstelle der Kernwelle](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap).
Die Closure verankert diese Grenze in §7.

**Identitätssicht.** Die interne Naht übernimmt die bereits gebundene Methode
`RecordPrincipalIdentity.resolveActor`. Die Unit-Fälle von `IdentityReadAuthorizationTest` halten
Transaktion, Mandant, Principal, angegebene Kennung und Aufrufzeit sowie die Rückgaben der Auflösung.
Die gewöhnlichen fachlichen Fehlereingänge unterscheiden abweichende Identitätsangabe und fehlende
Zielidentität am beobachteten Audit-Entwurf. Die unveränderte Weitergabe von `PRINCIPAL_KEY_UNAVAILABLE`
belegt die dritte Fehlerklasse. `PrincipalIdentityDurchstichTest` hält echte Datensicht, Policy und Audit-Persistenz.
Die Weitergabe an die gebundene Auflösung und die Reihenfolge der beiden lokalen Aufrufe sind Unit-Orakel nach
`SPEC-346` Nr. 3 d). `PrincipalResolutionTest` belegt den Vorrang bei fehlendem Ziel und abweichender Angabe
sowie den Urheberstand mit dem echten Resolver. Die Auswahl und Priorität nach a) bis c) trägt auch
`PrincipalIdentityDurchstichTest` („anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden
Schlüssel“). Die Policy-Reihenfolge am echten Objektport belegt dort „Objektlesepfad verwendet die Zuordnung und
erfasst Abweisungen am Mandanten“. Den Audit-Entwurf bei übergebener fachlicher Abweisung trägt e).

Die Prüfung des Identitätsschnitts auf `2a9651544` endete am 2026-12-16 um 08:22:31 MEZ mit Exit 0.
Fünf Fälle bestanden je JDK. Die Referenzanwendung erreicht 22,8 % (266/1166), die Architekturprüfung null Befunde.

**Archivvorprüfung und Portpräsenz.** Die Basiswurzel verwendet dieselbe Prüfung der Bindungen vor der ersten
Hauptverbindung. `BasiskompositionTest` isoliert den fehlenden Suchschlüssel bei beiden vorhandenen
Archivbindungen und hält das vollständige Profil mit dem wirklichen registrierten Rollenmodul. Das Orakel
beobachtet die Bindungsprüfung. Die Fälle isolierter Archive bleiben am nativen Träger oben.
`IdentityArchiveStartupTest` beobachtet gemeinsame und getrennte Verbindungsprüfungen, die native
Fehlerkategorie bei einer abgewiesenen Archivrolle, die Auswahl aus der Installationsliste und die
Freigabegrenze sowohl für einen leeren Archivstand als auch für eine Löschung oder einen Vermerk. Verbindungsversuche
und echte Lesefolgen trägt der vorhandene Durchstich. Die Mandantenliste enthält gültige Übergangsstände nach
`SPEC-301` Nr. 1 und 2. Den heutigen Abbruch bei gefundenem Eintrag beobachtet die Unit-Probe mit
`PORT_NOT_CONFIGURED` und `port = ArchiveRestore` als technische Grenze der Referenzwurzel. Die zugesagte
Wiederanwendung nach `SPEC-411` Nr. 8 trägt der in §1 benannte offene Slice 315.

Die Archivgruppe auf `ac45895ce` endete am 2026-12-16 um 08:27:14 MEZ mit Exit 0. Die XML-Suiten tragen je JDK
27 Basis-, fünf Identitäts- und fünf Archivfälle ohne Fehler. Die Referenzanwendung erreicht 24,8 % (293/1180).
Die Matrix meldet 2282 Fallkennungen und null Formbefunde. Architektur und Dokumentation sind grün.

**Audit-Lesekomposition.** Ein interner Konstruktor nimmt die vorhandenen Verträge des Registrier- und
Kettenlesens an. Der öffentliche Konstruktor bindet weiter `PostgresUnitOfWork.readOnlySnapshot`,
`PostgresTenantRegistry` und den bisherigen Kettenleser. `AuditVerificationCompositionTest` beobachtet den
Installationsaufruf für die Mandantenliste, dasselbe Transaktionsobjekt für Kopf, Prüfpunkte und Ereignisse je
Kette und die passende Schlüsselabfrage. Gewöhnliche Gegenproben halten `TENANT_UNKNOWN`,
`NOT_INITIALIZED` und `NOT_EXECUTED` bei nicht erreichbarem Schlüsselbestand. `AuditVerifierDurchstichTest`
trägt die drei `AVR-SC` und den echten Operator-Aufruf. Die PostgreSQL-Einheit trägt die schreibfreie Isolation.
Die reine Ausgabe und das Lesen der Operator-Schlüsseldatei bleiben bei Slice 353.

Die Audit-Gruppe auf `e3229986a` endete am 2026-12-16 um 08:30:15 MEZ mit Exit 0. Die XML-Suiten tragen je JDK
27 Basis-, fünf Identitäts-, fünf Archiv- und fünf Audit-Fälle. Die Referenzanwendung erreicht 25,3 % (301/1186)
auf dem vollständigen Nenner. Die daraus gemessene Sperrklinke ergibt 25 %. Die Matrix meldet 2287 Fallkennungen
und keine Formbefunde. Architektur und Dokumentation sind grün.

**Reihenfolge am Objektport.** `IdentityReadAuthorizationTest` führt einen gewöhnlichen `get` am wirklichen
`ObjectComponent` mit aufzeichnendem Berechtigungsschritt aus. Das Orakel beobachtet den gebundenen Aufrufer, den
Identitätsauftrag vor der Policy und dieselbe Transaktion für Auflösung, Objektlesen und Entscheidung.
Der bestehende `PrincipalIdentityDurchstichTest` trägt die Wirkung der wirklichen Policy und die
Audit-Persistenz. Der Unit-Fall verwendet den vorhandenen Konstruktor von `ObjectComponent`.

### Testnähte

- Die Vorprüfung der Basiswurzel nutzt den vorhandenen Verbindungs-Supplier als aufzeichnende Grenze. Weil
  `PostgresConnectionPool` den Vorrat beim Bau öffnet, belegt ein am ersten Supplier-Aufruf abgebrochener
  positiver Kontrollfall allein, dass die Vorprüfung durchlaufen ist. `PostgresArchive` prüft seine Verbindung
  ebenfalls beim Bau. Für Kombinationen mit bereits gebundener Ablage darf die bestehende Vorprüfung an einer
  kleinen internen Funktion über Profil, Bindungspräsenz und Konfiguration liegen. Der reale Konstruktor nutzt
  dieselbe Funktion vor Hauptdatenhaltung und Zielbindung.
- Die Identitätssicht verwendet `AuthorizationStep` und die vorhandene lokale Auflösung. Falls ein Test die
  Auflösung nicht mit schmalen vorhandenen Ports ausdrücken kann, bildet eine interne Funktionsnaht den Aufruf
  `RecordPrincipalIdentity.resolveActor` ab. Der Produktionspfad bindet diese Methode unverändert.
  Die Probe zeichnet `resolve`, `beginMutation` und `completeMutation` an ihren tatsächlichen Eingängen auf.
  Bei einem Ersatz für `resolveActor` belegt der Unit-Fall Übergabe und Ergebnisübernahme. Die Vorrangregeln der
  Auflösung belegen Fälle mit dem echten Resolver. Die Reihenfolge zur Policy gehört an einen Objektport.
- Die Archivvorprüfung verwendet die bestehende `UnitOfWork` und `TenantRegistry`. Eine kleine interne
  Lesenaht über Verbindungsprüfung, vorhandene Löschungen und vorhandene Vermerke trägt die fachliche
  Startgrenze. Der Produktpfad delegiert dafür an die beiden vorhandenen `PostgresArchive`-Rollen.
  Die Naht hält die getrennte Prüfung separat gebundener Rollen und die Nutzung einer gemeinsam gebundenen
  Instanz. Ein positiver Unit-Fall an der Naht belegt das Ende der Vorprüfung.
- Für die Audit-Komposition genügt bei Bedarf ein interner Konstruktor über `UnitOfWork`, `TenantRegistry` und
  `AuditChainStore`. Der bestehende öffentliche Konstruktor bindet weiter `PostgresUnitOfWork.readOnlySnapshot`
  und die vorhandenen PostgreSQL-Leser. Das Unit-Orakel beobachtet dieselbe Transaktion für Kopf, Prüfpunkte
  und Ereignisse je Kette. Die Mandantenliste hat einen eigenen Leseaufruf in der Installation. Die
  schreibfreie Bindung begründen der öffentliche Konstruktor und der Adapterfall. Testnähte verwenden nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 Fakes der schmalen Verträge.
  Der Schnitt benötigt weder zusätzliche Gradle-Kanten und JDBC-Doubles noch eine JDBC-Ausnahme.

### Zustands- und Satztabelle

| Stelle und Eingangsstände | Unit-Orakel | Produktprobe oder Grenze |
|---|---|---|
| `SPEC-101`, `SPEC-187` Nr. 2 und 8 bis 12, `SPEC-298` Nr. 2 bis 5: lokale Basis, weitere Komposition, PostgreSQL, Policy, Broker und Prozess-Adapter | Die Basiskonfiguration benötigt keine externe Prozessrolle. Verlangt der Aufrufer Broker-Prozessbetrieb, verhindert ein fehlender Intake den Start als `PORT_NOT_CONFIGURED` mit `MessageIntakePort`. Eine positive Kontrolle erreicht die nächste Konstruktorgrenze. | `GanzerWegTest` belegt PostgreSQL und die Provisionierungsstrecke der Basis, `ProzessTest` den lokalen Prozessweg. `ProzessBrokerDurchstichTest` belegt die Rollenübergabe mit PostgreSQL und einem Probe-Broker. Die Kafka- und Temporal-Bestückung gehört der weiteren Komposition. |
| `SPEC-428` Nr. 3 a), `SPEC-346` Nr. 2 b), `SPEC-411` Nr. 1, `SPEC-341` Nr. 1: Registry ohne und mit `identity`; Lookup-Key, Löschprotokoll und Vermerkarchiv je einzeln fehlend oder vollständig | Der fehlende erforderliche Port steht in `InitializationFailed.port`. Der Verbindungs-Supplier der Hauptdatenhaltung bleibt unberührt. Vollständige Konfiguration erreicht die nächste Grenze. Die Fälle isolieren jeden fehlenden Port. | `PrincipalIdentityDurchstichTest`, „registrierte Identität verlangt Schlüssel und Archiv vor jeder Anfrage“. Der Fall belegt diese Vorprüfung und keine erfolgreiche Wiederanwendung. |
| `SPEC-388` Nr. 1 und `SPEC-404` Nr. 7: Modellpolicy ohne Identity- oder ohne Rollenbestand, beide vorhanden; `account` ohne Guard | Fehlende Pflichtbindung meldet `EffectiveRoleSource` bzw. `DerivedEffectGuard` vor der Datenhaltung. Die positive Kontrolle für die Modellpolicy erreicht mit beiden Typen und allen benötigten Identity-Ports die nächste Konstruktorgrenze. | `BasiskompositionTest`, „Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung“. Der Konstruktor weist registriertes `account` ab, bis die Guard-Bindung in Welle 005 gebaut ist. `AccessReadDurchstichTest` belegt die Datenquellen für Zuweisungen und Owner, die Modellentscheidung trägt Slice 352. |
| `SPEC-428` Nr. 3 a), `SPEC-418` bis `SPEC-420`: Aufbewahrung, Gruppengröße und Intervall an den angegebenen Grenzen | In separat gültigem Kontext endet jede Verletzung vor Zugriff auf die Hauptdatenhaltung, mit dem vorgegebenen Code und, sofern der Vertrag ihn nennt, Port oder Parameter. Beidseits der Grenze beobachten. | Bestehende Unit-Fälle in `BasiskompositionTest` halten Command-Aufbewahrung, leere Aktivierungsgruppe und Korrelationslänge. Die registrierte Pseudonym-Variante ist separat gegen `SPEC-236` und die bestehende Konfiguration zu lesen. Aus dem vorhandenen Startcheck allein folgt keine Zusage für alle registrierten Typen. |
| `SPEC-346` Nr. 3 a) bis d), `SPEC-348` Nr. 4: gleicher Principal in zwei Mandanten, zugeordnet oder unzugeordnet, passende oder abweichende Angabe, Zuordnung ohne Ziel plus abweichende Angabe | Die Auflösung bekommt dieselbe Transaktion, den aus dem Caller gebundenen Mandanten, Principal und Aufrufzeit. Der Caller übernimmt ihre Identität und der Mutationsaufruf ihren Urheber. Die Priorität von Abweisungen folgt aus der Resolver-Probe. | `PrincipalIdentityDurchstichTest` belegt Objektlesung in zwei Mandanten, Vorrang bei anonymisierter Zuordnung und den gespeicherten Urheber einer Objektänderung. Die Identity-Unit-Fälle halten Schlüssel- und Datensatzprioritäten. |
| `SPEC-346` Nr. 3 e), `SPEC-349` Nr. 3 c): abweichender Kontext, fehlendes Ziel der Zuordnung, andere technische Fehler; kanonische oder ungültige angegebene Identität | Der fachliche Fehler trägt den Audit-Entwurf mit `IDENTITY_CONTEXT_REJECTED`, `REJECTED`, Fehlergrund, Principal, Mandantenreferenz, Aufrufzeit, Korrelationskennung und gegebenenfalls kanonischer Identitätskennung. Technische Fehler bleiben ohne diesen Entwurf. | Die PostgreSQL-Fälle zur Objektlesesicht zählen gespeicherte Abweisungen je Mandant und beobachten beim fehlenden Schlüssel einen unveränderten Zähler. Die Felder des Entwurfs belegt die Unit-Probe. |
| `SPEC-428` Nr. 3 c) und f), `SPEC-411` Nr. 7 und 8: gebundene Ablage erreichbar oder ausgefallen; kein Eintrag, Löschung oder jeweils eine einschlägige Vermerkkategorie | Der Ausfall einer erforderlichen Archivrolle stoppt die Vorprüfung mit typisiertem Fehler. Die Suche beobachtet Mandantenkennungen und lässt die Freigabe bei einem Treffer geschlossen. Ein Bestand ohne Treffer passiert die Vorprüfung. | `PrincipalIdentityDurchstichTest` belegt den Ausfall einer gemeinsam gebundenen Instanz und `ArchiveRestore` bei einem Quellen-Sperrvermerk oder einer archivierten Löschung. Der Bestand prüft dabei den Konstruktorabbruch. Die vollständige Wiederanwendung nach `SPEC-411` Nr. 8 trägt Slice 315. |
| `SPEC-441` Nr. 3 f) und Nr. 7, `SPEC-482` Nr. 1, 2 und 7: Installation oder benannter Mandant; aktiv, gesperrt, gelöscht, unbekannt; vor oder nach Initialisierung | Das Register liefert die Betreiberliste im Installations-Scope. Die Prüfung verwendet den jeweiligen Geltungsraum und liest Kopf, Prüfpunkte und Ereignisse je Kette in derselben Transaktion. Ein nie angelegter Mandant ergibt `TENANT_UNKNOWN`. Vor Initialisierung ergibt der Verifier `NOT_INITIALIZED`. | Die Operator-JVM in `AuditVerifierDurchstichTest` belegt die konfigurierte Bindung gegen PostgreSQL. Die Port-Vertragsfälle derselben Klasse halten die Mandantenzustände über eine eigene Verifier-Fixture. `AuditPruefLesebildIntegrationTest` belegt das schreibfreie, konsistente Adapter-Lesebild. Ausgabe und Exit-Codes trägt Slice 353. |

`SPEC-428` Nr. 1 und 3 beschreiben die ausdrückliche Initialisierung. Im Bestand läuft die Vorprüfung im Konstruktor
der Referenzwurzel. Auch bei einer Abweichung der Fehlerform, etwa beim Bereinigungsintervall, bleibt die Zusage der
Spezifikation maßgeblich. §7 verankert die verbleibende Grenze der Initialisierung. Ein direkter Aufruf der
Identitätsnaht beobachtet ihre Weitergabe und Abweisung. Die Reihenfolge zur Policy braucht einen Fall mit
beobachtbarer Entscheidung am Objektport.

Die §3-Tabelle wird vor dem ersten Fall am Startwortlaut abgeglichen. Der Scope der eingebundenen Ports,
ihre fachliche Reihenfolge und der konkrete Audit-Entwurf sind eigenständige Aussagen.
Die Auswertung von Rollen und die Verdrahtung eines realen OIDC-Issuers belegen ihre jeweiligen Träger.
`KeycloakDurchstichTest` und `GanzerWegTest` halten das Zielsystem und die konfigurierte
Provisionierungsstrecke. Die Zuordnungen aus
[slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) und
[slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md) gelten bis zum
jeweils beobachteten Teil. Die aus
[slice-455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) abgeleiteten vier
offenen Träger stehen in §1. Jeder Tag bleibt am beobachteten Unit- oder Produkt-Orakel.

### Gezielte Gegenproben

Auf `2cd13617a` endeten Unit, Abdeckung, Matrix und Doku am 2026-12-16 um 08:38:11 MEZ mit Exit 0. Die
Architekturprüfung auf `ce87580f0` meldete null Befunde. Die XML-Suiten beobachten je JDK 27 Basis-,
sechs Identitäts-, fünf Archiv- und fünf Audit-Fälle ohne Fehler.
Die Referenzanwendung erreicht 25,3 % (301/1186), 76 gedeckte Zeilen mehr als am Start bei
20 zusätzlichen Zeilen im Nenner. Die unveränderte Zielregel von 80 % entspricht beim gemessenen Nenner 949
gedeckten Zeilen, es fehlen 648. Die Untergrenze nach der Sperrklinke liegt bei 25 %. Die Abdeckungsmatrix
meldet 2288 Fallkennungen, 507 Festlegungen ohne Nachweis und null Formbefunde sowie drei gültige
Integrationseinheiten. Der Lieferlauf bindet die realen Durchstiche an den endgültigen Quellstand.

| Zusage oder Fehlerklasse | Beobachteter Fall und Ausgang | Produktträger oder Grenze |
|---|---|---|
| Identity-Pflichtport und Priorität | `BasiskompositionTest`: „Nur fehlender Suchschlüssel hält das ansonsten vollständig gebundene Profil an“ ergibt `PORT_NOT_CONFIGURED/LookupKeyProvider` | `PrincipalIdentityDurchstichTest`: „registrierte Identität verlangt Schlüssel und Archiv vor jeder Anfrage“ hält die Priorität bei mehrfach fehlender Bindung. |
| Lösch- und Vermerkarchiv getrennt | `BasiskompositionTest`: „Mit gebundenem Suchschlüssel wird die fehlende Löschablage gemeldet“ hält `DeletionLogArchive` bei beiden fehlenden Archiven. | Derselbe `PrincipalIdentityDurchstichTest` isoliert beide fehlenden Archivrollen mit jeweils anderer gebundener Rolle. |
| Pflichtbindung von Modellpolicy und Guard | `BasiskompositionTest`: „Modellpolicy in Bestandsprofil und Identity-Profil ohne Rolle meldet EffectiveRoleSource“, Guard-Fall meldet `DerivedEffectGuard`. | Die registrierte Rolle setzt den Zieltyp Identity voraus. „Registrierte Rollen und vollständige Identity-Bindungen passieren die Präsenzprüfung“ hält die positive Grenze. |
| Bedingter Broker | `BasiskompositionTest`: „Broker-Prozessbetrieb verlangt einen Intake vor dem Start“ meldet `MessageIntakePort`. | `ProzessBrokerDurchstichTest` bindet den Broker mit PostgreSQL. Die Unit-Kontrolle im Aufbewahrungsfall erreicht den Lieferanten. |
| Aufbewahrung, Intervall und Gruppe | `BasiskompositionTest`: bei 0 Tagen, 1 s minus 1 ns oder Gruppe 0 `EVENT_CONFIGURATION_INVALID`; 1 Tag, 1 s und Gruppe 1 erreichen den Lieferanten. | Strukturierter Parameter und Rückkehr nach `CREATED` für Intervall und Gruppe folgen der FrameworkLifecycle-Triggerstelle oben. |
| Identität und Urheber | „Lesesicht übernimmt die Auflösung für jeden gebundenen Mandanten“, „Mutation bindet zuerst den Kontext und übernimmt danach Identität und Urheber“ halten die gebundenen Werte. | `PrincipalResolutionTest` prüft Auswahl, Priorität und Urheberstand mit dem echten Resolver. Der Durchstich trägt die gesicherten Werte. |
| Objektport und leere Zuordnung | „Objektport entscheidet erst nach der Auflösung mit der zugeordneten Identität“ hält die Lesetransaktion; „Ohne Zuordnung und ohne Identitätsangabe bleibt die Lesesicht ohne Identität“. | `PrincipalIdentityDurchstichTest`: Objektlesepfad mit tatsächlicher Policy und mandantengebundenen Abweisungen. |
| Abweisung der Identität | „Fachliche Abweisungen halten den Grund und übernehmen nur kanonische Kennungen in den Auditentwurf“ hält `IDENTITY_CONTEXT_MISMATCH`, `ACCESS_DENIED` und die Entwurfsfelder. | `PrincipalResolutionTest`: Vorrang bei abweichender Zuordnung. `PrincipalIdentityDurchstichTest`: gespeichertes Audit des betroffenen Mandanten. |
| Suchschlüsselausfall | „Nicht verfügbarer Suchschlüssel erreicht den Aufrufer ohne Auditentwurf“ ergibt `PRINCIPAL_KEY_UNAVAILABLE` ohne fachlichen Entwurf. | `PrincipalIdentityDurchstichTest`: anonymisierte Zuordnung und unveränderter Audit-Zähler bei fehlendem Schlüssel. |
| Archivkonfiguration und Verbindungsfehler | `IdentityArchiveStartupTest`: „Ungültige Archivkonfiguration behält beim Abbruch ihren Fehlercode“, „Getrennte Vermerkablage meldet ihren Ausfall vor jedem Lesen des Mandantenstands“. | `ARCHIVE_CONFIGURATION_INVALID` bzw. `ARCHIVE_UNAVAILABLE` vor der Registerabfrage; der Durchstich trägt den realen Verbindungsabbruch. |
| Archivstand und Freigabegrenze | „Leerer Archivstand passiert die Prüfung für alle geführten Mandanten“, vorhandene Löschung und jede Vermerkkategorie ergeben `PORT_NOT_CONFIGURED/ArchiveRestore`. | Der Durchstich hält Löschung und Quellenvermerk; für die echte Anwendung vor `READY` ist Slice 315 der Träger. |
| Register und Audit-Lesebild | „Betreiberliste reicht den vollständigen Registerstand aus der Installationssicht durch“, gemeinsamer Lesestand für Kopf, Prüfpunkte und Ereignisse je gegebener Kette. | `AuditPruefLesebildIntegrationTest` trägt die PostgreSQL-Wirkung. `AVR-SC-01` im `AuditVerifierDurchstichTest` trägt die Mandantenzustände. |
| Unbekannter Mandant oder offener Start | „Unbekannter Mandant beendet den Versuch ohne Kettenzugriff“ ergibt `TENANT_UNKNOWN`; „Prüfung vor Initialisierung öffnet keinen Lesestand“ ergibt `NOT_INITIALIZED`. | `AuditVerifierDurchstichTest`, `AVR-SC-01`, hält die Abweisung des unbekannten Mandanten am wirklichen Port. |
| Nicht erreichbare Prüfschlüssel | „Nicht verfügbare Prüfschlüssel ergeben keinen ausgeführten Kettenlauf“ hält `NOT_EXECUTED` und das Ausbleiben der Kettenleseaufträge. | `AuditVerifierDurchstichTest`, `AVR-SC-03`, belegt fehlenden und wieder geladenen Schlüsselbestand. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`; seine Folge-[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-341](../done/slice-341-postgresql-archiv-abdecken.md) und
[slice-340](../done/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) liegen auf `main` in `done/`.
Der Platz für einen Modul-Slice nach
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. Kein Slice der Kernwelle, insbesondere
073, 279, 315 und 316, ändert gleichzeitig diese Kompositionsdateien. §3 enthält die Messung am geltenden
Startstand, den Pfadabgleich sowie den Abgleich der vorhandenen Fälle und Nähte.

**Rückführungen**

- `in-progress` → `next`, wenn der gemessene notwendige Umbau über die interne Naht aus §3 hinausgeht oder der
  Zuschnitt der belegbaren Gegenstände über den in [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)
  begrenzten Umfang wächst. §3 benennt betroffene Dateien und begründet den kleineren Schnitt.
- `in-progress` → `open`, wenn ein laufender Slice der Kernwelle dieselben Kompositionsdateien ändert und damit
  der Prüfstand wechselt. Wiederaufnahme nach dessen Merge mit neuer Startmessung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt und die Untergrenze am Closure-Stand dokumentiert. §7 verankert den grünen
Gate-Lauf, die gültigen Integrationsstempel, die seriellen E2E-Läufe je mit Exit und Commit sowie die Berichte
von Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Startmessung zeigt mehr ungedeckte Zeilen als die drei Modul-Slices mit den belegbaren Verträgen erreichen
  können. §7 benennt die verbleibenden Klassen und deren offenen Träger.
- Der positive Kompositionsbau öffnet reale Verbindungen zu Hauptdatenhaltung und Ablage. Wird für eine im
  Schnitt enthaltene fachliche Entscheidung ein größerer Umbau nötig, greift die Rückführung in §4.
- Das Archiv enthält Löschungen oder Vermerke, die im Bestand nur die Freigabe verhindern. §7 unterscheidet dieses
  Orakel von deren vollständiger Wiederanwendung bei
  [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md).
- Die gefundenen E2E- und Restore-Teilbelege bleiben in der Satztabelle am tatsächlichen Orakel. Liegt eine
  Festlegung zwischen Testfixture und produktiver Wurzel, benennt §7 den zuständigen Träger aus §1.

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

### Lieferung und Prüfbelege

Der technische Lieferdiff `9ddacb7e6..01c793943` umfasst 18 Dateien. Die regulären Unit-Fälle
beobachten Pflichtbindungen, Startgrenzen, Principal-Auflösung und Urheber, Archivvorprüfung sowie die
Verdrahtung des Audit-Lesestands. Die Basiswurzel und der Audit-Adapter nutzen ihre öffentlichen
Produktbindungen. Die Satztabelle in §3 benennt die vorhandenen realen Träger und die neu beobachteten Grenzen.

Bis zum Commit der Closure-Notiz umfasst der Diff 24 Dateien. Die Rollenberichte, Registerbelege
und der Lifecycle-Trigger in Welle 004 ergänzen den technischen Diff. Der Move und seine Verweise folgen getrennt.

Die JVM-Matrix bestätigt auf JDK 21 und 25 je 43 Fälle in vier Suiten. 24 Fälle sind neu. `make coverage-check`
misst für `referenzanwendung` 301 von 1.186 Zeilen (25,3 %) und 150 von 749 Zweigen. Die Untergrenze nach der
Sperrklinke beträgt 25 % und steht gleich in Gate und Spezifikation. Bei unverändertem Nenner fehlen 648 Zeilen
bis 80 %. Die bisher abgegrenzten Klassenfamilien der beiden Folgeschnitte enthalten rechnerisch höchstens 533
offene Zeilen. Der Startabgleich der Folgeschnitte prüft ihre belegbaren Zusagen und den verbleibenden Umfang.

`make stempel-check` bestätigt fünf gültige Integrations- und Generator-Einheiten. Die Matrix aus
`make spec-abdeckung` enthält 2.288 Fälle mit Kennung, 507 Festlegungen ohne Nachweis und 0 Formbefunde.
Alle drei ausgewiesenen Integrationseinheiten melden `Einheit PASS`. Die Vertragsprüfung meldet 558 Fälle PASS.

Die seriellen Produktdurchstiche liefen auf dem sauberen `01c793943` nach dem letzten Main-Abgleich am
16. Dezember. Die drei Laufdatensätze nennen diesen Commit, den technischen Inhaltshash und Exit 0.

| Target | Laufzeit MEZ | Exit | JUnit |
|---|---|---:|---|
| `make e2e-embedded` | 08:47:36 bis 08:52:39 | 0 | 172 Fälle in `durchstichTest` |
| `make keycloak-e2e-embedded` | 08:52:40 bis 08:55:01 | 0 | 12 Fälle in `keycloakTest`, 1 Fall in `ganzerWegTest` |

Die JUnit-Berichte melden jeweils null Fehler und übersprungene Fälle. Bis zum Liefercommit folgen die
Closure-Dokumentation und ihre Lifecycle-Verweise im Rahmen der Ausnahme aus `SPEC-542` Anm. 10 Nr. 6 und 7.

Das technische Vollgate endete auf `01c793943` nach 311 s mit Exit 0. Die Doku-Prüfung prüfte 2.755 Dateien
ohne Befund. Der Gate-Inhaltshash stimmt mit dem sauberen Arbeitsbaum überein und lautet
`4da5f9d020e393dbad6d6018b1225543d97326c8f47b958c7125e0d5612a347f`.

Das [Code-Review](../../../reviews/2026-12-16-slice-351-abschluss-review.md) und die unabhängige
[Verifikation](../../../reviews/2026-12-16-slice-351-abschluss-verifikation.md) verankern die Prüfungen.
Der separate Validator entfällt für den internen Testschnitt. Die Produktdurchstiche beobachten die reale
Verdrahtung.

Die Referenzwurzel prüft Aufbewahrung, Bereinigungsintervall und Gruppengröße im Konstruktor.
Die regulären Fälle nach `SPEC-419` und `SPEC-420` beobachten die Wertgrenzen, den Fehlercode und den nächsten
Verbindungsaufruf. `SPEC-428` Nr. 1, 3 a) und 4 fordert die Prüfung im ausdrücklich aufgerufenen
`FrameworkLifecycle.initialize`, die beiden Parameternamen in `InitializationFailed.parameter` und die
Rückkehr nach `CREATED`. Diese Produktpflicht hat ihren Trigger mit der Lifecycle-Bindung in
[Welle 004 §4](../wave-004-kern.md#4-slices-in-dieser-welle).

### Risikoausgänge

- **Eingetreten.** Die noch erreichbare Zeilenzahl bis 80 % gehört in den Startabgleich der Folgeschnitte.
  Die dafür geplanten Klassenfamilien und ihre Grenzen stehen in §3. Die verbleibenden Träger sind
  [slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) und
  [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
- **Entfallen.** Die zulässigen Unit-Nähte halten die Vorprüfung und die gebundenen Aufrufe. Die beiden
  Produktläufe belegen die Komposition mit tatsächlichen PostgreSQL- und Keycloak-Verbindungen.
- **Eingetreten.** Ein vorhandener Archivtreffer hält die Freigabe zurück. Die vollständige Wiederanwendung
  vor `READY` trägt der in §6 verlinkte Slice 315.
- **Eingetreten.** Die verbleibende Form des Initialisierungsfehlers wird mit der Lifecycle-Bindung aus
  Welle 004 geprüft. §7 nennt den konkreten Aufruf, Parameter und erwarteten Endzustand.

### Lerneintrag und Beobachtungs-Register

Eine Positivprobe für gebundene Lesepfade beginnt mit einem im Produkt möglichen Speicherzustand. Mandantenstatus
und Audit-Kopfbild haben dieselben Herkunftsregeln wie im Durchstich. Der Unit-Fall beobachtet Transaktion und
Geltungsraum für jede Leseart. Der Produktlauf belegt die wirkliche Verbindung und die fachliche Wirkung.

- [Tag-Reichweite](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-351.md)
- [Leseorakel](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-351.md)
- [Tragende Reihenfolge](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-351.md)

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 geprüft. Für
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` ordnet §3 jeder Typ- oder Archivprobe den tatsächlich
beobachteten Teil zu. Die verkörperte Regel aus `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`
hält die Reihenfolge unabhängiger Checks aus den Erwartungen heraus. Gegen
`BEO-ALL/tragende-stelle-ohne-fall` hält §3 die einzelnen Ausfälle an der jeweils benutzten Grenze.

Alle berührten Sub-Areas GF.

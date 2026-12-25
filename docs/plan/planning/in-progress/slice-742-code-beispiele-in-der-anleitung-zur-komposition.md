# Slice slice-742: Code-Beispiele in der Anleitung zur Komposition

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
(Dokumentation der Komposition) ·
[LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)

**Berührte Spec-Stellen:** `SPEC-101` · `SPEC-428` · `SPEC-513` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-742.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer eine Anwendung zusammensetzt, findet in `docs/user/komposition.md` zu sieben Aufgaben ein kurzes Beispiel
aus Code, der übersetzt wird, und den Link auf die ganze Datei.

**Herkunft:** Hinweis des Nutzers am 2026-12-24: viel Prosa, kaum Code. Er hat Anlage und Bau freigegeben (nach Angabe
des Koordinators). Es gibt noch kein Release.

**Ist:** Die Anleitung hat 949 Zeilen, zwei Code-Blöcke und keinen Link auf Code. Der Block zu Keycloak läuft so nicht:
Er bindet weder Suchschlüssel noch Ablagen, und der Bau der Referenzkomposition endet ohne sie mit
`PORT_NOT_CONFIGURED`.

**Warum ohne Welle:** Der Slice hat keine Closure-Bedingung, die mehr beobachtet als seine DoD (Baseline-Regelwerk
`modul-06-roadmap.md` §Wann Arbeit eine Welle braucht). Kein anderer Slice wartet auf ihn.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein produktiver Code — ein Beispiel zeigt, was besteht; fehlt etwas dafür, bleibt der Abschnitt ohne
  Beispiel.
- Keine Änderung der Spezifikation — die Festlegungen stehen; die Anleitung zeigt sie nur.
- Keine übrigen Anleitungen unter `docs/user/` — sie kommen erst, wenn der Nutzer mit dieser zufrieden ist.
- Keine Beispiele zu nicht gebauten Teilen und kein Hinweis darauf in der Anleitung — der Nutzer will in
  Anwenderdokumenten weder Chronik noch Planung noch Baustand. §3 nennt die Abschnitte; das Beispiel kommt mit dem
  Slice, der den Teil baut.
- Kein Abgleich der Ausschnitte mit der Datei — ein Test mit Stempel sähe eine Änderung an `docs/` nicht (`SPEC-513`).
  Möglich ist der Abgleich in `make docs-check-host` vor dessen Stempel; er ist eine neue Fehlerklasse des Gates und
  braucht eine Festlegung in der Spezifikation. Das wird ein eigener Slice, wenn die Form der Beispiele dem Nutzer
  gefällt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Beispiele:** Im Testquellsatz der Referenzanwendung liegen übersetzte und ausgeführte Beispiele zu sieben
      Aufgaben: Ports verdrahten; eigenen Typ anmelden; `SecretProvider` und `LookupKeyProvider` umsetzen; Person
      anlegen und ändern; Hintergrundarbeit starten und beenden; Stand der Prozesse lesen; Keycloak anbinden.
- [x] **Anleitung:** `docs/user/komposition.md` zeigt zu jeder dieser Aufgaben einen kurzen Ausschnitt und verlinkt
      direkt davor die Datei. Text, den ein Ausschnitt ersetzt, entfällt; keine Aussage und kein Anker geht verloren.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). — steht aus, siehe §7.
- [ ] `make gates` grün. — Exit 0 auf `4b6eed880`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/` (je Aufgabe eine Datei) | neu | Beispiele; öffentliche Funktionen und Klassen, damit auch der Quellsatz `durchstich` sie sieht |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/BeispieleTest.kt` | neu | Führt die Beispiele ohne Testumgebung aus (Zellen B1 bis B4 und B7) |
| `referenzanwendung/src/durchstich/` (`NeuberechnungTest.kt`, `ProzessTest.kt`) | update | Startet und beendet den Worker über das Beispiel (Zelle B5), liest den Stand über das Beispiel (Zelle B6) |
| `docs/user/komposition.md` | update | Ausschnitte, Links, gekürzter Text |
| `docs/developer/bauen-und-testen.md` | update | Wo die Beispiele liegen; wer ein Beispiel ändert, zieht den Ausschnitt nach |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Ansatz:**

- **Referenz oder Bibliothek:** Die Referenzanwendung ist eine Vorlage und kein Baustein. Jeder Ausschnitt, der
  `Basiskomposition` nutzt, sagt das. Zur Hintergrundarbeit nennt der Text die Klassen der Bibliotheken:
  `RecalculationWorker` und `ProcessWorker` starten eigene Fäden mit `start` und enden mit `close`. `ProvisioningWorker`
  hat keine eigene Zeitsteuerung; die Anwendung ruft `runOnce` regelmäßig selbst auf. Das Beispiel zeigt den Worker mit
  eigenem Faden.
- **`ProvisioningWorker` ohne Beispiel:** Die Tabelle der Worker sagt, dass die Anwendung `runOnce` regelmäßig aufruft,
  etwa mit einem `ScheduledExecutorService`, und dass Protokoll und `lastFailure` einen Fehler nennen. Der zuerst
  geplante Verweis auf `GanzerWegTest.kt` entfiel nach F-6 des Reviews: Den Takt macht dort eine private Testhilfe.
  Grund für das fehlende Beispiel, geprüft am Code von `main` am 2026-12-24: Im Quellsatz `durchstich` bindet jeder
  Aufbau mit Ziel das von Keycloak; ein Ziel mit Double gibt es dort nicht. `ProzessTest.kt` bindet eine Adresse, die
  kein Fall aufruft, und einen `SecretProvider`, der jeden Aufruf abweist. Die Doubles in `BasiskompositionTest.kt` und
  `BetreibergebundenesZielTest.kt` sind privat und liegen im Quellsatz `test`. Für das Beispiel entsteht kein neuer
  Aufbau.
- **Eigener Typ:** Das Beispiel übergibt seinen `TypeModuleProvider` ausdrücklich an `Basiskomposition.registry`. Es
  legt keinen Diensteintrag unter `META-INF/services` an (`SPEC-283` Nr. 6 e)). Der Text der Anleitung nennt den
  Diensteintrag, den ein Typmodul der Anwendung braucht.
- **Ausschnitt:** Höchstens etwa 25 Zeilen, zusammenhängend und wörtlich aus der Datei, ohne gemeinsame Einrückung.
  Importe stehen nicht darin. Marken im Quelltext gibt es nicht.
- **Schlüssel im Beispiel:** Der `LookupKeyProvider` hält Zufallsschlüssel im Speicher. Text und KDoc sagen, dass eine
  Anwendung ihre Schlüsselverwaltung anbindet. Kein Beispiel enthält echte Zugangsdaten.
- **Übrige Schlüssel-Ports** (`AuditKeyProvider`, `PseudonymKeyProvider`, `SystemRoleProvider`): Der Text verweist auf
  die [Verträge](../../../user/eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port).
- **Anker:** Überschriften bleiben wörtlich, weil andere Dokumente auf sie zeigen.

**Wohin welches Beispiel**, geprüft am Code von `main` am 2026-12-24; der Implementer prüft es beim Bau erneut:

- „Eine erste IAM-Anwendung …“: eigener Typ. „Ports verdrahten“: Verdrahtung und Provider.
- „Alles in einem JVM-Prozess betreiben“: Hintergrundarbeit. „Prozesse ausführen“: Stand lesen.
- „Zielsysteme …“: Keycloak. „Wiederholungen sicher machen“: Person anlegen und ändern.

**Gebaut, aber ohne eigenes Beispiel** — die Gründe stehen allein hier, nicht in der Anleitung:

- „Das Datenbankschema aktuell halten“: Link auf `Referenzschema.kt`, das die Schemadatei ableitet; das Anwenden der
  Skripte ist Sache des Datenbankprodukts.
- „Die Form der Korrelationskennung festlegen“ und „Bausteine auswählen …“ ohne Provisionierung: je ein Parameter; das
  Beispiel zu „Ports verdrahten“ nennt `correlationIdTokenMaxLength`, zu `provisioningEnabled` bleibt der Satz.
- „Den Mandanten eines Aufrufs bestimmen“: Das Beispiel „Person anlegen und ändern“ bildet den Sicherheitskontext mit
  Mandant; der Abschnitt verlinkt es.
- „Die Komposition prüfen“: Link auf das vorhandene Beispiel in `docs/user/eigenen-adapter-schreiben.md`.
- „Auf mehrere Services verteilen“ und die übrigen Nachschlage-Abschnitte: Auswahl und Tabellen, kein Aufruf.

**Ohne Beispiel, weil es dazu keinen lauffähigen Code gibt** — allein hier genannt, nicht in der Anleitung; das Beispiel
kommt mit dem bauenden Slice:

- „Das Framework initialisieren“, „Das Framework abschalten“ (`FrameworkLifecycle`) und „Gescheiterte
  Neuberechnungen …“ (`RecalculationJobPort`):
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- „Mit Spring Boot oder Micronaut verdrahten“, Kafka, NATS, Temporal und Telemetrie:
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- „Access Tokens …“ samt „Die Mindestlänge …“ und den Nachschlage-Abschnitten dazu:
  [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md).
- „Verbraucher neben dem Broker …“ und `LocalEventConsumer`:
  [slice-711](../open/slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md).
- `ProcessActivity` in „Prozesse ausführen“:
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- `IssuerRejectionPort` in „Den Mandanten eines Aufrufs bestimmen“:
  [slice-745](../open/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md).

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Verdrahtung vollständig, ohne und mit Restore-Angabe; Korrelationskennung mit 64 Zeichen, die keine UUID ist; Start ohne zugeteilte Rechte | Komposition entsteht, die Anlage gelingt und ist ohne Rechte `ACCESS_DENIED`; der Start mit Angabe prüft die Audit-Ketten, und die Kette der Installation nennt die übergebene Kennung | Unit am Tabellenbestand | Beispiel bindet `LookupKeyProvider`, eine Ablage, die Auditschlüssel, das Typregister, die Rechte, die `installationId` oder die Länge der Korrelationskennung nicht |
| B2 | eigener Typ mit `TypeModuleProvider` | Registratur führt Typ und Felder des Beispiels, die Eindeutigkeit von `serial_number` und die Höchstzahl 1 von `device_user` | Unit | Provider nennt die Klasse nicht; `@Unique` bzw. `max = 1` fehlt |
| B3 | `SecretProvider` und `LookupKeyProvider` des Beispiels | bestehen `SecretProviderContract` und `LookupKeyContract` des Testkits | Unit | fremder Mandant erhält den Schlüssel; unbekannte Referenz liefert einen Wert |
| B4 | Person anlegen, ändern, Änderung mit derselben `commandId` wiederholen | Version 2, geänderter Wert, zweite Wirkung bleibt aus; eine neue `commandId` endet mit `OBJECT_VERSION_CONFLICT` | Unit am Tabellenbestand | erwartete Version falsch; neue `commandId` bei der Wiederholung |
| B5 | `RecalculationWorker` starten, einen Neuberechnungsauftrag bearbeiten, beenden | je ein Faden für Neuberechnung und Prozesse läuft; Auftrag bearbeitet; nach `close` läuft keiner | E2E (`make e2e-embedded`) | Worker nicht gestartet; nicht geschlossen |
| B6 | Instanzen nach Status und Korrelationskennung lesen; zwei Instanzen bei einer je Seite | genau die erwartete Instanz mit ihrem Status; beide über zwei Seiten | E2E (`make e2e-embedded`) | Status, Korrelationskennung bzw. Cursor nicht übergeben |
| B7 | Ziel, Provider und Betreiberbindung zu Keycloak | Übergabe gelingt, die Bindung nennt `targetId` und Referenz | Unit am Tabellenbestand | andere `targetId` in der Bindung |

**Beim Bau geprüft am 2026-12-25:** Der Tabellenbestand trägt die Wiederholung mit derselben `commandId`; B4 bleibt im
Quellsatz `test`. Den fehlenden `LookupKeyProvider` und die fehlende Ablage halten schon `BasiskompositionTest`
„Registriertes Identity-Profil meldet die fehlende Suchschlüsselbindung“ und „Mit gebundenem Suchschlüssel wird die
fehlende Löschablage gemeldet“; B1 wiederholt sie nicht. B5 läuft in einer eigenen Datenbank: Die Worker bearbeiten alle
Mandanten, und Bestand anderer Fälle darf ihren letzten Fehler nicht setzen.

**Rot gesehen am 2026-12-25** in einer Wegwerfkopie von `7f14c1a6b`, je Mutation am Beispiel einzeln: B1 (9), B2 (2),
B3 (4), B4 (3) und B7 (4) mit `BeispieleTest`; B5 (4: Neuberechnung bzw. Prozesse nicht gestartet, nicht geschlossen)
und B6 (3) mit `NeuberechnungTest` und `ProzessTest`, je Mutation gegen ein eigenes PostgreSQL. Jede färbte den Fall
ihrer Zelle rot. Die beiden Testklassen liefen davor unverändert grün, 14 und 17 Fälle. Das ersetzt die E2E-Targets der
Closure nicht.

**Nach dem Review am 2026-12-25** ([Report](../../../reviews/2026-12-25-slice-742-review.md)): `verdrahten` verlangt
`installationId` und die Rechte ohne Voreinstellung, damit das Beispiel die Werte der Vorlage nicht still übernimmt
(F-1). B2 prüft auch `@Unique` und `max = 1` (F-8). Die Anleitung ist nach dem Vorschlag des Reports gekürzt.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Beispiele, je Aufgabe | B1 bis B7 |
| DoD Beispiele, Hintergrundarbeit: `ProvisioningWorker` | Ausnahme: kein Beispiel (Ansatz); Review hält den Satz zu `runOnce` und `lastFailure` gegen den Code |
| DoD Anleitung: Ausschnitt und Link je Aufgabe | Review: jeder Ausschnitt steht wörtlich in der verlinkten Datei; das Ziel des Links prüft `make docs-check-host` |
| DoD Anleitung: keine Aussage geht verloren | Review; der Bericht des Implementers nennt je gestrichener Stelle, wo ihre Aussage jetzt steht |
| DoD Anleitung: kein Anker geht verloren | `make docs-check-host` für Links aus dem Repo; dazu Vergleich der Überschriften vor und nach dem Diff |
| `SPEC-101`: Bausteine, Ports, Reihenfolge, Fehler eines fehlenden Ports | B1; der übrige Text bleibt, Review |
| `SPEC-428`: `initialize` und `shutdown` | Ausnahme: nicht gebaut; der Text bleibt |
| `SPEC-513`: `docs/` ist kein Eingang eines Stempels | Ausnahme: Grenze in §6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md)
liegt in `done/`, und kein Slice in `in-progress/` ändert `docs/user/komposition.md`, ohne dass die Änderung auf seinem
Zweig committet ist. Aus slice-602 kommt die Regel zu `changedBy` in `docs/user/ziele-und-quellen.md`; das Beispiel zu
Keycloak (B7) nennt deshalb bei der Übergabe, wer handelt. Das
[Planreview](../../../reviews/2026-12-24-slice-742-plan-review.md) ist eingearbeitet.

**Berührungen — sie halten den Start nicht an; wer als Zweiter auf `main` geht, zieht nach:**

- [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) ändert auf seinem Zweig „Prozesse
  ausführen“ in derselben Anleitung. Sein Text zu den Ereignistypen bleibt erhalten.
- [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) entfernt den
  Parameter `processEventsFromBroker` der Referenzkomposition. Kein Beispiel nennt ihn; die Beispiele übergeben
  Parameter mit Namen. Er ändert auch `ProzessTest.kt`, das B6 umbaut, und die Stempel der Referenzanwendung; die
  Stempel schreibt nach dem Merge der eigene Lauf. Danach setzt `RecalculationWorker` auch wartende Prozessinstanzen
  fort; der Text zur Hintergrundarbeit sagt es.
- [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
  [slice-739](../open/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) ändern nach ihren Plänen
  `docs/user/pseudonymisierung.md`, nicht diese Anleitung. Ändern sie die Verdrahtung, übersetzt ihr Lauf die Beispiele
  mit.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Beispiele und Umbau der Anleitung gehen nicht in einem Review
  durch; Hintergrundarbeit, Prozesse und Keycloak werden dann ein eigener Slice.
- `in-progress` → `open` (blockiert): Ein Beispiel zu einer der sieben Aufgaben braucht eine Änderung in produktivem
  Code; der Mensch entscheidet, ob der Abschnitt ohne Beispiel bleibt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Grenze:** Kein Lauf meldet, wenn Ausschnitt und Datei auseinanderlaufen. Ändert ein Slice ein Beispiel oder jemand
  allein die Anleitung, hält das Review den Ausschnitt gegen die Datei. Die Datei selbst bleibt durch Übersetzung und
  Fälle richtig, und der Link führt immer zum geltenden Stand. — **Ausgang:** weiter offen, im Register als
  [Ausschnitt ohne Abgleich](../observations/BEO-ALL/ausschnitt-der-anleitung-ohne-abgleich/evidence/slice-742.md). Am
  Stand `4b6eed880` sind alle acht Ausschnitte wörtlich. Ein eigener Slice folgt nach §1, wenn dem Nutzer die Form
  gefällt.
- Ein Beispiel zeigt die Referenzkomposition, und ein Leser hält sie für einen Baustein. — **Ausgang:** entfallen. Jeder
  Ausschnitt nennt sie Vorlage. Kennung und Rechte verlangt das Beispiel ohne Voreinstellung; was die Vorlage sonst
  selbst füllt, nennt eine Tabelle (F-1, F-3).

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

**Closure, vorbereitet am 2026-12-25.** `docs/user/komposition.md` zeigt zu sieben Aufgaben kurze Ausschnitte aus Code,
der übersetzt und in Fällen ausgeführt wird, je mit Link auf die ganze Datei. Die Seite hat zugleich weniger Prosa als
vorher: 515 statt 593 Zeilen, samt dem Text aus slice-296.

- **Ausstehend vor `done/`:**
  - [slice-296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegt vorher auf `main`; sein
    Anteil ist in diesem Zweig schon enthalten.
  - `make e2e-embedded` und `make keycloak-e2e-embedded` auf dem Stand nach diesem Merge: Der Diff ändert Dateien unter
    `referenzanwendung/`. Sie belegen auch B5 und B6.
  - Matrix nach dem letzten Merge mit `make spec-abdeckung` neu erzeugen; danach das Häkchen zu `@spec` und Matrix.
  - `make gates` auf `main` nach dem Merge.
- **Was hat funktioniert:** Jedes Beispiel läuft in einem Fall. Deshalb ließ sich F-1 im Code beheben und nicht nur im
  Text: Wer die Rechte weglässt, dessen Aufruf übersetzt nicht.
- **Was ging anders als geplant:**
  - Der erste Stand hatte Code, aber mehr Prosa als vorher (F-5). Die Seite wurde nach dem Vorschlag des Reviews
    gekürzt.
  - Beim Kürzen gingen zwei Aussagen verloren, eine davon zur Sicherheit (V-1, V-2). Beide stehen wieder da.
- **Review und Verifikation:** Das [Review](../../../reviews/2026-12-25-slice-742-review.md) blockierte wegen F-1 bis
  F-5; die Nachschau dort ist bestanden. Die [Verifikation](../../../reviews/2026-12-25-slice-742-verifikation.md) ist
  nicht blockierend: 26 eigene Mutationen, alle rot. V-1 und V-2 sind eingearbeitet, der Plan ist zu `GanzerWegTest.kt`
  nachgezogen.
- **Läufe:** `make gates` auf `4b6eed880` mit Exit 0, samt `make test`. Danach ändern sich allein Dateien unter
  `docs/`. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.
- **Lerneintrag, benannte Lücke:** Das erste Beispiel übernahm still die festen Rechte und die Kennung der Vorlage. Es
  lief und war grün, denn genau die Voreinstellungen machten es lauffähig. Wer es abschrieb, hätte eine
  Rechteverwaltung ohne Berechtigungsmodell gehabt, ohne dass etwas scheitert. Kein Fall fragte danach, was das
  Beispiel nicht nennt; erst das Review las die Voreinstellungen der Vorlage.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Ein Beispiel zum Abschreiben nennt jede Voreinstellung mit
  Wirkung auf Rechte, Kennung oder Schlüssel, oder sein Aufruf verlangt sie ohne Voreinstellung; ein Fall mit leerer
  Zuteilung belegt es. Kürzt ein Slice eine Anleitung, hält eine zweite Person jede gestrichene Zeile gegen die neue
  Fassung.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** drei neue Einträge: [Beispiel mit stiller
  Vorgabe](../observations/BEO-ALL/beispiel-uebernimmt-still-voreinstellungen/evidence/slice-742.md) (F-1, F-4),
  [Aussage beim Kürzen verloren](../observations/BEO-ALL/aussage-beim-kuerzen-verloren/evidence/slice-742.md) (V-1,
  V-2) und der Eintrag aus §6. `BEO-ALL/anleitung-nennt-weg-ohne-fall` aus §8 trat nicht ein. Übrige Befunde ohne
  Eintrag: im Slice behoben.
- **Folge-Slice:** `slice-775` streicht in der Tabelle „Eigene Ereignistypen“ die Zeile „Zu früh entfernt, in anderen
  Mandanten?“ (N-1 der Nachschau). Bis dahin bleibt sie als Warnung stehen.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Der Slice hat keine Welle; das Repo hat Wellen,
  und deshalb prüft die nächste Wellen-Closure auch ihn (Baseline-Regelwerk `modul-06-roadmap.md` §Wann Arbeit eine
  Welle braucht) und setzt das Häkchen.
- **Risiken aus §6:** eines weiter offen, eines entfallen; Ausgänge dort.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert den Testquellsatz und den
Quellsatz `durchstich` der Referenzanwendung und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-24, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/anleitung-nennt-weg-ohne-fall` (ein Beleg; hier fährt
jeder gezeigte Weg in einem Fall).

Alle berührten Sub-Areas GF.

# Slice slice-864: Auswahl je Testklasse aus dem eigenen Werkzeug beziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)

**Berührte Spec-Stellen:** `SPEC-487` (Pin und Prüfung), `SPEC-513` Anm. 6 und `SPEC-542` Anm. 10 Nr. 12 und 13. Die
Nummern 12 und 13 kommen erst mit den ADRs zur Integration und zu E2E nach `main`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Open IAM bezieht Aufzeichnung und Auswahl je Testklasse in einer gepinnten Version aus dem eigenen Werkzeug,
führt dafür allein noch seine Einstellungen und löscht den eigenen Kern.

**Anlass.** Der Nutzer hat am 2027-01-02 entschieden, dass aus Aufzeichnung und Auswahl ein Werkzeug in einem eigenen
Repository mit eigenem Lastenheft und eigener Spezifikation entsteht: `t-check`. Die Schwester-Repositorys werden
ebenfalls in Kotlin geschrieben und sollen es von Anfang an benutzen. Blieben zwei Fassungen des Kerns bestehen,
müsste jede Korrektur an beiden erfolgen.

**Ausgangsstand**, gemessen am Zweig `slice-844`, Commit `696bed23f`: Der Kern unter `openiam.aufzeichnung` in
`build-logic` umfasst 31 Java-Dateien mit rund 7.800 Zeilen. Bezug auf dieses Repository hat er an mehreren Stellen:

| Stelle | Bezug |
|---|---|
| `Sonde`, `Umbau`, `Geheimnis` | Paketpräfix der Projekte, je als eigene Konstante `PROJEKT` |
| `Vorgabe`, `Sonde` | Namen der Umgebungsvariablen mit `OPENIAM_`, Muster für PostgreSQL und Docker |
| `Wechselnd` | Vorgabewert mit der Systemeigenschaft des Compose-Projekts |
| `openiam.aufzeichnung.gradle.kts` | Namen der Test-Tasks, Orte der Listen |

**Ausdrücklich NICHT in diesem Slice**

- Kein Bau des Werkzeugs. Seine Anforderungen, seine Testsuite und seine Anleitung gehören in sein Repository; die
  Spezifikation von Open IAM nennt keine davon.
- Kein Umbau am Kern in Open IAM vorher. `slice-843`, `slice-844` und `slice-863` liefern ihn, wie geplant; ein Umbau
  daneben ließe ihre Freigaben erlöschen.
- Keine Einführung in einem anderen Repository. `open-pep` ist als erstes weiteres vorgesehen und plant sie selbst.
- Keine weiteren gemeinsamen Hilfen. `stempel.sh`, der Budget-Runner, `solid-check`, `coverage-check`, der
  Signaturstand der Ports und die Vorabversions-Ablage könnten die Schwester-Repositorys ebenfalls brauchen; jede ist
  eine eigene Entscheidung mit eigenem Vertrag.
- Keine Änderung daran, welche Läufe Pflicht sind und wann ein voller Lauf verlangt ist. Der Slice wechselt den Träger
  der Auswahl, nicht ihre Regeln.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Pin und Prüfung.** Version und Prüfsumme des Werkzeugs stehen an einer Stelle im Repository. Ein Target holt
      es mit Netz, eines in `make gates` prüft Version und Prüfsumme ohne Netz. Fehlt es oder weicht es ab, endet die
      Prüfung mit Exit 2, und kein Lauf übernimmt ein Ergebnis.
- [ ] **B. Umstellung.** `make integration-test`, seine Targets je Adapter, `make e2e-embedded` und
      `make keycloak-e2e-embedded` zeichnen mit dem Werkzeug auf und wählen mit ihm aus. Der Kern in `build-logic` und
      seine eigenen Proben sind gelöscht. Paketpräfix, Test-Tasks, Testumgebung und Listen stehen in der Konfiguration.
- [ ] **C. Nachweis der Einstellungen.** Jedes vorher freigegebene Target ist mit dem Werkzeug neu freigegeben, nach der
      Freigabemessung mit drei Läufen über alle Testklassen (§4). Die Freigabe nennt die Version des Werkzeugs und die
      Prüfsummen der Einstellungen anstelle der Prüfsummen des Kerns.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Vor dem Review läuft `make e2e-embedded` einmal voll und seriell über den Runner, weil der Slice den Start der
      Testprozesse ändert. Er ist zugleich der Lauf vorwärts der Freigabemessung, solange sich danach kein Code ändert.
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0, wenn der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7 ändert, nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`.
      `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit,
      Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibung der Aufzeichnung, Target-Zeilen in `harness/README.md` und die
      Rollen-Anweisungen zur Stempelplanung zeigen auf das Werkzeug.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Pin-Datei des Werkzeugs an der Wurzel, `repo.mk`, `gradle/verification-metadata.xml` | create, update | A: eine Stelle für Version und Prüfsumme, Target zum Holen, Prüfung in `make gates`; Muster `a-check.mk` |
| `build-logic/src/main/java/openiam/aufzeichnung/` | delete | B: Kern liegt im Werkzeug |
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts`, Build-Datei der Referenzanwendung | update | B: Werkzeug statt eigener Archive, Einstellungen des Repositorys |
| `tools/repo/aufzeichnung.sh`, `tools/repo/integration-test.sh`, `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh`, `EmbeddedInventory.kt` | update | B: Aufruf des Werkzeugs |
| Listen und Regelsätze unter `tools/repo/aufzeichnung/` | update, move | B: Form des Werkzeugs; der Inhalt bleibt |
| `tools/repo/aufzeichnung-probe.sh`, `tools/repo/aufzeichnung-e2e-probe.sh`, `tools/repo/aufzeichnung/probe/` | update, delete | B, C: Proben des Kerns entfallen, Proben der Einstellungen und Skripte bleiben |
| `tools/repo/aufzeichnung-freigabe.sh`, `freigabe.tsv` | update | C: Messung ruft das Werkzeug; Version und Einstellungen in der Freigabezeile |
| `tools/repo/stempel.sh`, `tools/repo/stempel-check.sh` | update | A: Version des Werkzeugs als Eingang, wo es heute die Quellen des Kerns sind |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, `harness/sensors/aufzeichnung.md`, `.claude/agents/`, `.claude/commands/` | update | Bedienung und Grenze |

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Pin | Richtige Version: Exit 0. Fehlendes Werkzeug, andere Version, geändertes Byte: je Exit 2 mit Angabe des Targets zum Holen | Vergleich der Prüfsumme entfernt | Probe |
| A2 Ohne Netz | Nach dem Holen laufen `make gates` und `make integration-test` mit gesperrtem Netzzugang des Builds | Auflösung zur Laufzeit | Probe |
| A3 Neue Version | Anderer Pin: Die Freigabe jedes Targets gilt nicht mehr, der Lauf nennt den Grund und fährt jede Testklasse | Version nicht in der Freigabe verglichen | Probe |
| B1 Kein zweiter Kern | Kein Quelltext unter `openiam.aufzeichnung`; kein Skript ruft ihn | Alter Aufruf bleibt in einem Skript | Probe |
| B2 Einstellungen | Fehlende oder unbekannte Angabe, Paketpräfix ohne Treffer, unbekannter Test-Task, unlesbare Liste: je Exit 2, kein Stempel, keine Übernahme | Je Angabe ein stiller Vorgabewert | Probe |
| B3 Altbestand | Einträge des bisherigen Kerns in der Ablage des Benutzers: Kein Lauf übernimmt daraus; jede Klasse fährt mit dem Grund `NEU` | Alte Formatversion angenommen | Probe |
| B4 Abgeschaltet | Werkzeug im Aufruf abgeschaltet: volle Läufe mit Exit, Fällen und Stempel wie ohne Werkzeug | Auswahl trotz Abschaltung | Integration |
| C1 Freigabemessung | Persistenz zuerst, danach `make e2e-embedded`, dann die übrigen vorher freigegebenen Targets, je nach den Regeln der Messung: vorwärts und rückwärts dieselben Methoden je Testklasse oder erklärt; am unveränderten Stand fährt keine; jeder eingebaute Fehler nennt den erwarteten Grund; jede übersprungene Klasse besteht mit den Fehlern, bei denen sie übersprungen war | Je Stufe eine Angabe der Einstellungen entfernt: keine Freigabe | Integration, E2E |
| C2 Bindung | Andere Version: keine Freigabe gilt. Geänderte Einstellung allein der E2E: deren Freigabe gilt nicht, die der Integration gilt, und umgekehrt. Geänderte gemeinsame Einstellung: keine gilt | Version nicht verglichen; Einstellung der E2E zählt für die Integration | Probe |

**Stempel je Testklasse.** Der Slice fügt keine Integrations- oder E2E-Testklasse hinzu und ändert keine. Träger,
wechselnde Werte und Listen der bestehenden bleiben; C1 belegt ihren Eingang.

**Dauer der Messung**, übernommen aus den Rechnungen der Messregel, nicht für das Werkzeug gemessen:

| Teil | Laufzeit |
|---|---|
| Messung von Persistenz und `make e2e-embedded`, der Lauf vor dem Review eingerechnet | rund 4 bis 6 h |
| dieselbe, wenn sich nach dem Review Code ändert und Abweichungen einen weiteren Lauf verlangen | rund 6 bis 8 h |
| Abschlusslauf von `make e2e-embedded`, der noch einmal jede Klasse fährt | 50 bis 56 min |
| übrige Integrationseinheiten und `make keycloak-e2e-embedded` | nicht gerechnet; die Dauer bei Keycloak misst `slice-863` |

Ein Vergleich der Aufzeichnungen und der Auswahl beider Kerne anstelle der Messung ist verworfen: Er bräuchte rund 3 bis
4 h und die Integration, fände keinen Fehler, den beide Kerne gleich machen, und verlangte eine zweite Messregel. Vor
dem Start nennt der Implementer dem Nutzer die Dauer mit den dann bekannten Zahlen.

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, Satz 1 und 2 | A1, A2 |
| DoD A, Satz 3 | A1, A3 |
| DoD B, Satz 1 | B4, C1 |
| DoD B, Satz 2 | B1 |
| DoD B, Satz 3 | B2 |
| DoD C, Satz 1 | C1 |
| DoD C, Satz 2 | C2, A3, B3 |
| `SPEC-487`, gepinnte Version ohne Netz geprüft | A1, A2 |
| `SPEC-542` Anm. 10 Nr. 12 und 13, Verhalten der Läufe | B4, C1, C2; was allein der Kern zusagt, belegt die Testsuite des Werkzeugs |
| Fitness Function der Messregel und der ADR zur Bindung aus §4 | C1, C2; vor `next → in-progress` je Zeile ergänzt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat das eigene Repository und die Planung angeordnet. Die Baufreigabe für diesen Slice steht
aus.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) liegt in `done/`.
- Das Werkzeug ist in einer festen Version veröffentlicht. Ihre Anleitung und ihr Testbericht decken jede Art der
  Änderung und jede Fähigkeit, die der Kern in Open IAM zu diesem Zeitpunkt hat; der Plan nennt Version und Bericht.
- Die ADR zur Freigabemessung mit drei Läufen über alle Testklassen, vom Nutzer am 2027-01-02 angenommen, liegt samt
  ihrem Text der Spezifikation auf `main`, und `Bezug:` verlinkt sie. Sie kommt mit `slice-843` oder `slice-844`
  dorthin.
- Eine weitere ADR ist angenommen und ihr Text der Spezifikation auf `main`. Sie regelt allein die Bindung: Die Freigabe
  hängt an der Version des Werkzeugs und an den Einstellungen statt an den Prüfsummen des Kerns, und sie sagt, was nach
  einer neuen Version neu zu messen ist. Ablauf und Umfang der Messung ändert sie nicht.
- Kein Slice in `in-progress/` ändert den Kern, den Runner, `tools/repo/durchstich.sh` oder
  `tools/repo/integration-test.sh`.
- Ein unabhängiges Planreview ist ohne offenen blockierenden Befund.

**Reihenfolge:** nach [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) und
[slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md), wenn der Nutzer sie nicht zurückstellt:
Beide ändern dieselben Dateien, und jede Änderung am Kern nach der Übernahme bräuchte eine neue Version.

**Rückführungen:**

- `in-progress` → `open`, wenn die Messung nach C1 keine Freigabe ergibt und die Ursache im Werkzeug liegt. Der
  bisherige Kern bleibt, und der Befund geht an das Repository des Werkzeugs.
- `in-progress` → `next`, wenn die Umstellung eines Targets eine Änderung am Werkzeug verlangt. Der Slice wartet auf
  die nächste Version.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Der eigene Kern ist gelöscht, und für jedes Target, das vorher freigegeben war, steht eine Freigabezeile mit der Version
des Werkzeugs. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst.

- Eine Korrektur am Kern verlangt künftig eine Version des Werkzeugs, einen neuen Pin und den Nachweis nach C. Das ist
  langsamer als eine Änderung im selben Repository. **Ausgang:** offen bis zur Closure.
- Das Werkzeug muss jeder neuen Version von JDK, Kotlin, Gradle und JUnit folgen. Bleibt es zurück, blockiert es deren
  Anhebung hier, oder die Auswahl ist so lange aus. **Ausgang:** offen bis zur Closure.
- Ein Fehler im Werkzeug trifft alle Repositorys, die es benutzen, zugleich. Der volle Lauf an Welle-Closure und Release
  begrenzt ihn. **Ausgang:** offen bis zur Closure.
- Hängt jede neue Version an einer vollen Messung, kostet sie rund 4 bis 6 h, und bis dahin ist die Übernahme aus. Ob
  eine Version ohne Änderung an der Auswahl weniger verlangt, entscheidet die ADR zur Bindung.
  **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-02 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [Eingangsmenge eines Werkzeugs](../observations/BEO-ALL/eingangsmenge-eines-werkzeugs-ungeprueft/observation.md),
  offen: B2 weist ein Paketpräfix ohne Treffer und einen unbekannten Test-Task ab.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.

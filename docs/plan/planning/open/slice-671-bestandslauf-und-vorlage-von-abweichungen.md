# Slice slice-671: Bestandslauf und Vorlage von Abweichungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e),
f), h), Boundary, Negative ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) ·
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) ·
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (unvollständiger Nachweis),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Grund einer Seite),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) (Aktivsein) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Vorlage),
[ADR-0220](../../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) (Befund im Rückruf) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (verschwiegener Bestand) ·
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (mehrere Einträge bei `EXCLUSIVE`)

**Berührte Spec-Stellen:** `SPEC-679` Nr. 1 und Nr. 2 · `SPEC-446` Nr. 7 b) und d) · `SPEC-386` Nr. 6 · `SPEC-677` Nr.
7 c) und d) · `SPEC-676` Nr. 3 · `SPEC-675` Nr. 1 und Nr. 6 · `SPEC-486` · `SPEC-674` Nr. 2 · `SPEC-682` (`PRV-CT-07`,
`PRV-CT-15`, `PRV-CT-47`, Teilfälle aus `PRV-CT-98` bis `PRV-CT-100`, `PRV-CT-102`, `PRV-CT-114`, `PRV-CT-145`,
`PRV-CT-151`, `PRV-CT-156`, `PRV-CT-210`, `PRV-CT-211`, `PRV-CT-220` und, Istzustand, `PRV-CT-225`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die Bibliothek nimmt den Bestand eines Ziels auf, legt jede Abweichung der Fachdomäne vor und handelt nach
deren Antwort: zurückführen, allein einschränken oder nur melden. Ihren eigenen Befund schreibt die Fachdomäne in
derselben Transaktion.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil er
für ein Review zu groß war ([Review](../../../reviews/2026-12-23-plaene-slice-541-666-667-review.md)). Beide Gegenstände
liegen zusammen, weil Bestandsaufnahme und Auftrag dieselbe Vorlage rufen. Der Operator hat den Schnitt als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Stand je Inhalt, Operationen und Verifikation eines Auftrags —
  [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) und
  [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md); bis zu diesem Slice wird eine
  Abweichung dort im Audit gemeldet und nicht zurückgeführt.
- `inSync`, `drift` und die übrigen Lesesichten —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Nachweis zu `undeclared` am Connector — geliefert mit
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md); Übernahme eines Objekts mit nicht
  deklariertem Inhalt — [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) (EA-38).
- `PRV-CT-210` an PostgreSQL, darunter der wirkliche Deadlock —
  [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) (O-18), der den ersten E2E-Lauf der
  Bibliothek baut.
- Bestandslauf ohne passende Zuordnung der Zugangsdaten und Wechsel des Zugangs —
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); Rangfolge der Werte und Sperre der Bindung —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md); Lauf für eine Bindung in `RETIRED`
  — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Nicht geführte Objekte einzeln nennen und entfernen, und `foreign` ohne die nachweislich eigenen —
  [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md). Bis dahin besteht
  kein `PTC-CT-20`, und jedes nicht geführte Objekt zählt in `foreign` (Übergangsfall in §3).
- Aufgegebener Inhalt, der wieder erscheint —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md) (A-13).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Vorlage und Antwort:** `DriftHandler` mit den Angaben der Vorlage und der Wirkung jeder Antwort; V-1 bis
      V-12, V-22 bis V-31 und V-37 sind grün, ihre Mutationen rot.
- [ ] **Bestandslauf:** `DomainInventoryPort` mit Bearbeitung über die Schleife, Wiederaufnahme,
      Unvollständigkeit und Klassifikation; V-13 bis V-21 und V-32 bis V-36 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die drei Antworten, wann erneut gefragt wird, was ein
      unvollständiger Lauf nicht belegt, dass keine Antwort nicht deklarierten Inhalt entfernt und was `decide` darf:
      eigene Datensätze in der übergebenen Transaktion lesen und schreiben, aber weder `execute` noch `record` noch ein
      anderes System rufen, weil es mehrmals laufen kann.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734 und 716 bleiben grün, auch G-1
      bis G-4 und die Zelle „Ohne Vorlage“. V-22 ersetzt die Übergangsfälle „Nicht deklarierter Inhalt bis slice-671“
      aus slice-541 und „Gemeldeter nicht deklarierter Inhalt bis slice-671“ aus slice-839; „Fall → Ziel“ nennt beide
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` | update | `DomainInventoryPort`, `InventoryRun`, `DriftHandler`, `Drift`, `FieldDrift`, `DriftDirection`, `DriftDecision` (`SPEC-679` Nr. 1) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt` | update | Arbeit `DOMAIN_INVENTORY_RUN` (`SPEC-486`) |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DomainInventory.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Bestandslauf, Befund und Meldung |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Vorlage in eigener Transaktion, Rückführung im Auftrag, Schleife mit der zweiten Arbeit, Datensatz des Laufs |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Fälle nach dem Kopf dieses Plans |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` | update | `BGW-SC` für `DOMAIN_INVENTORY_RUN` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/developer/auftraege-und-warteschlangen.md` | update | dritter Liefer-Punkt, zweite Arbeit |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Sagt eine Zelle
nichts anderes, ist `inventory = COMPLETE` nachgewiesen (Vorspann von `SPEC-682`).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| V-1 Keine stille Rückkehr | B, `PRV-CT-98` | Soll `{a, b, c}`, b fehlt im Ziel, Antwort `REPORT_ONLY`, neues Soll `{b, c}`: `DriftHandler` erhält zur neuen `desiredVersion` `missingMembers` `{b}` und leere `additionalMembers`; ohne Bestandsaufnahme davor ebenso. Danach `{b, c, d}`: b erneut vorgelegt. b kommt erst nach `RESTORE` zurück, ebenso ein Eintrag eines Felds mit `UNION` | `REPORT_ONLY` gilt über die Sollversion hinaus; b kommt ohne `RESTORE` zurück |
| V-2 Fehlende Ressource | B, `PRV-CT-99` | Nach `RESTORE` Anlage mit ganzem Soll | `RESTORE` legt allein mit dem neuen Mitglied an |
| V-3 Lebende Schutzmaßnahme | B, `PRV-CT-102`, `PRV-CT-156` | Von Hand erneut eingefügtes x wird nach einer Bestandsaufnahme ohne Vorlage entfernt; nach dem Ende der Maßnahme wird x vorgelegt. Maßnahme mit `DISABLED`, von Hand aktiviert: nach einer Bestandsaufnahme erneut `DISABLE` ohne Vorlage | Wartet auf eine Antwort |
| V-4 Aktivsein | B, `PRV-CT-102`, `PRV-CT-156` | Von Hand wieder aktiviert, je nach dem letzten Bedarf mit `onLastDemand = DISABLE` und bei einem Bedarf mit `DISABLED` ohne `protective`, kein Aufruf ohne `RESTORE`: `activeDiffers` ohne `presenceDiffers`; Ressource gelöscht: umgekehrt | Aktivsein als `presenceDiffers` gemeldet; Aktivieren bei einem Bedarf mit `DISABLED` gilt nicht als Abweichung |
| V-5 Antworten | B, `PRV-CT-100` | `RESTORE`: x entfernt, dann b hinzugefügt; `RESTRICT`: allein x entfernt; `REPORT_ONLY`: kein Auftrag. Neues Soll mit d vor dem Schreiben der Rückführung: b und d kommen; neues Soll ohne b: b nicht. Ohne Vollständigkeitsbeleg bleibt x auch bei `RESTORE` | `RESTRICT` wie `RESTORE`; Rückführung geht mit der neuen Version verloren; x ohne Beleg entfernt |
| V-6 Früher Verlangtes | B, `PRV-CT-100` | War x früher verlangt und bestätigt entfernt, ist es wieder eingefügt eine Abweichung und wird vorgelegt | Früher Verlangtes wird ohne Vorlage entfernt |
| V-7 Angaben der Vorlage | B, `PRV-CT-100` | `missingMembers` `{b}`, `additionalMembers` `{x}`; Feld mit `UNION`: `LESS`, `MORE`, `BOTH`; Feld mit `EXCLUSIVE` ohne Rangfolge und Feld mit `secret`: `UNKNOWN`. Audit, Log und Metrik nennen weder Namen von Mitgliedern noch Feldwerte | Fehlend und zusätzlich vertauscht; Richtung statt `UNKNOWN` geraten; Name im Audit |
| V-8 Feld ohne Rangfolge | B, `PRV-CT-100` | Bei `RESTRICT` kein Aufruf | Leeres Feld geschrieben |
| V-9 Häufigkeit der Vorlage | B, `PRV-CT-100` | Neues Soll mit d, b fehlt; der erweiternde Auftrag erhält `REPORT_ONLY` und scheitert vorübergehend: Der nächste Versuch fügt d hinzu, und `decide` läuft in dieser `desiredVersion` genau einmal zu b. Danach zwei Bestandsaufnahmen bei unverändertem Soll: je eine weitere Vorlage zu b | Jeder Versuch des Auftrags legt dieselbe Abweichung erneut vor; die Bestandsaufnahme überspringt eine in dieser `desiredVersion` schon beantwortete |
| V-10 Vorlage scheitert | B, `PRV-CT-100` | `decide` wirft, ohne zu schreiben: wie `REPORT_ONLY`; der laufende Auftrag wird `VERIFIED`, die Vorlage steht mit `DRIFT_DETECTED` im Audit (`SPEC-679` Nr. 2). Ohne Umsetzung: slice-840, hier nach einer Bestandsaufnahme | Auftrag bricht ab; gilt als `RESTORE`; Audit-Ereignis fehlt |
| V-11 `RESTORE` unter einer Schutzmaßnahme | B, `PRV-CT-19` und `PRV-CT-48`, zu Z-06, Z-28 und Z-29 | Je eigener Lauf mit `RESTORE`: abweichendes neutrales Feld, abwesende Ressource bei `ABSENT`, deaktivierte bei `DISABLED`: kein Schreibaufruf, kein `CREATE`, kein `ENABLE` | Der Weg über `DriftHandler` prüft die Sperre nicht |
| V-12 Sperren | B, `PRV-CT-102` | Erweiterungssperre und `RESTORE`: x entfernt, b erst nach ihrem Ende. Nach einem Restore mit Angabe kein Aufruf für ein bestätigtes, fehlendes a; nach `RESTORE` `HELD` bis zur Freigabe; ein Entzug läuft sofort | Erweiternder Auftrag unter der Erweiterungssperre; Rückführung läuft unter der Restore-Sperre |
| V-13 Abgebrochener Bestandslauf | B, `PRV-CT-114` | Nach Abbruch der Bearbeitung endet der Lauf mit genau einem Bericht | Lauf wird nicht wieder aufgenommen und bleibt `RUNNING`; jeder Versuch schreibt einen Bericht |
| V-14 Gesperrte Bindung | B, `PRV-CT-114` | Bindung nach `run` und vor der Bearbeitung gesperrt: Der Lauf endet `INCOMPLETE` mit `BINDING_NOT_ACTIVE` | Lauf bleibt `RUNNING` |
| V-15 Anstoß | B, `BGW-SC` | Die Szenarien nach `SPEC-486` Nr. 4 laufen für `DOMAIN_INVENTORY_RUN`; höchstens ein Lauf je Mandant und Aufruf | `more` stets falsch; gelöschter Mandant bearbeitet |
| V-16 Unvollständiger Lauf | B, `PRV-CT-15`, `PRV-CT-47`, `PRV-CT-151` | Fehlende Seite, `complete = false` oder, eigener Lauf, allein `inventory = PARTIAL` nachgewiesen: `INCOMPLETE` mit `INVENTORY_INCOMPLETE`; weder Verwaist- noch Abwesenheitsbeleg, keine Entfernung und keine Anlage | Fehlende Seite gilt als leer; Lauf mit `PARTIAL` endet `COMPLETE`; fehlendes Objekt gilt als abwesend |
| V-17 Klassifikation im Lauf | B, `PRV-CT-47`, Zusatz nach `SPEC-679` Nr. 1 | Vollständiger Lauf mit fremdem, außerhalb liegendem, mehrdeutigem und verwaistem Objekt: je eine Meldung mit der Situation, keine Zieländerung, mehrdeutig gesperrt; auch `RESTORE` übernimmt nichts Fremdes | `RESTORE` übernimmt ein fremdes Objekt; verwaist nicht gemeldet |
| V-18 Vorlage aus dem Lauf | B, `PRV-CT-07` | Abweichung in der Bestandsaufnahme gefunden: `DriftHandler` entscheidet, `drifts` zählt sie | Lauf meldet ohne Vorlage |
| V-19 Gleichzeitiges Ende | B, Zusatz nach `SPEC-679` Nr. 1 | Zwei Instanzen beenden denselben Lauf gleichzeitig: ein Ende, ein Bericht | Ende ohne Vergleich des Zustands: zwei Berichte |
| V-20 Objekt ohne `active` | B, `PRV-CT-156` | `list` liefert zu einer geführten Ressource einer Klasse mit `DISABLE` kein `active`: Der Lauf ist `COMPLETE`, keine Abweichung zum Aktivsein | Lauf endet `INCOMPLETE`; fehlendes `active` ergibt eine Abweichung |
| V-21 Grund einer nicht lesbaren Seite | B, `PRV-CT-145` | Seite `UNREADABLE` mit deklariertem Grund: Der Lauf endet `INCOMPLETE`, der Grund steht als `cause` im Audit-Ereignis des Laufs. Nicht deklarierter Grund mit synthetischem Wert: ohne `cause`, der Wert steht nirgends | Grund einer nicht lesbaren Seite fehlt im Audit-Ereignis; nicht deklarierter Grund übernommen |
| V-32 Verschwiegenes Objekt im Bestand | B, `PRV-CT-220`, Bestandslauf | Das Ziel verschweigt ein geführtes Objekt; der Connector meldet, je eigener Lauf, die Seite als `UNREADABLE` und `complete` falsch: `INCOMPLETE`, keine Ressource abwesend oder verwaist. Der `DriftHandler` antwortet auf jede Vorlage `RESTORE`: kein Auftrag für die nicht gezeigte Ressource | Unvollständiger Lauf belegt Abwesenheit; eine nicht gezeigte Ressource wird vorgelegt und wiederhergestellt |
| V-33 Wieder geschuldet ohne Vorlage | B, `PRV-CT-05`, „Entwurf ohne `PROCEED`“, Zusatz nach `SPEC-677` Nr. 9 a) | Wie OA-2 aus slice-734, der `DriftHandler` antwortet auf jede Vorlage `REPORT_ONLY`: Der einschränkende Auftrag zu a entsteht, wird gesendet und nach der Frist `VERIFIED`; a wird nicht vorgelegt | a gilt als Abweichung und bleibt nach `REPORT_ONLY` stehen |
| V-34 Älterer Stand nach `VERIFIED` | B, `PRV-CT-221`, Nach `VERIFIED` | Der Test setzt das Ziel auf einen älteren Stand zurück, danach Bestandsaufnahme: Abweichung an den `DriftHandler`, der Inhalt der Schutzmaßnahme ohne Vorlage entfernt | Älterer Stand gilt als bestätigt; Schutzmaßnahme wartet auf die Antwort |
| V-35 Nicht belegt gespeichert | B, Zusatz nach `SPEC-677` Nr. 7 a) | Ein Lesen mit `TRANSIENT` und, eigener Lauf, `UNDETERMINED` bestätigt keinen Inhalt; eines mit `PERSISTED` bestätigt ihn | Jedes Lesen bestätigt |
| V-22 Nicht deklarierter Inhalt | B, `PRV-CT-211`, `PRESENT` und `UNDETERMINED` | Connector mit bestandenem `PTC-CT-31`, je eine Klasse mit und ohne `fullyManaged`. `PRESENT`: mit `fullyManaged` `DRIFT_DETECTED` und Vorlage, `undeclaredContent` wahr und sonst leer; ohne keine Vorlage. `UNDETERMINED`: keine Vorlage. Sicht und `inSync`: slice-656 | `PRESENT` ohne `fullyManaged` wird vorgelegt; `UNDETERMINED` wird vorgelegt |
| V-23 Antwort dazu | B, `PRV-CT-211`, `PRESENT` und „Mit weiterer Abweichung“ | Allein `PRESENT`, je `RESTORE` und `RESTRICT`: kein Auftrag, kein Schreibaufruf. Fehlt außerdem b, `RESTORE`: b hinzugefügt, sonst nichts | `RESTORE` legt für den nicht deklarierten Inhalt einen Auftrag an |
| V-24 Entzug daneben | B, `PRV-CT-211`, Entzug | Entzug neben `PRESENT`: gesendet, `VERIFIED`, kein `PROTECTIVE_MEASURE_BLOCKED` | Entzug wartet oder scheitert wegen `PRESENT` |
| V-25 Befund gemeinsam | B, `PRV-CT-210`, Gemeinsam | `decide` liest und schreibt einen eigenen Datensatz mit der Antwort. `RESTORE`: Befund, Audit und Auftrag bestehen. Abbruch nach `decide`, vor dem Commit: nichts davon, der nächste Lauf legt erneut vor | Antwort vor der Transaktion festgeschrieben |
| V-26 Wurf nach dem Schreiben | B, `PRV-CT-210`, Wurf | `decide` wirft nach dem Schreiben und, eigener Lauf, das Anlegen des Auftrags scheitert aus einem anderen Grund als `CONFLICT`: kein Befund, `REPORT_ONLY`, auditiert | Datensatz bleibt nach dem Wurf |
| V-27 Abgefangene Verletzung | B, `PRV-CT-210`, Abgefangene Verletzung | `decide` legt einen vorhandenen Schlüssel erneut an, fängt den Fehler und antwortet `RESTORE`: `REPORT_ONLY`, nichts aus `decide` besteht | Abgefangene Verletzung gilt als Antwort |
| V-28 Konflikt | B, `PRV-CT-210`, Deadlock; gestellter `CONFLICT` | Der erste Versuch endet mit `CONFLICT`, auch wenn `decide` ihn abfängt: Transaktion und Rückfrage laufen erneut, genau ein Befund. Wiederholungen erschöpft und, als Zusatz nach `SPEC-679` Nr. 1, `UNAVAILABLE`: weder Antwort noch Befund, kein Ereignis mit `REPORT_ONLY`, danach erneute Vorlage. Wirklicher Deadlock: slice-667 | Abgefangener `CONFLICT` gilt als Antwort; erschöpfte Wiederholungen gelten als `REPORT_ONLY` |
| V-29 Unbekannter Ausgang des Commits | B, `PRV-CT-210`, Unbekannter Ausgang | Der Commit gelang, sein Ausgang ist unbekannt: kein Ereignis mit `REPORT_ONLY`; bei erneuter Vorlage findet `decide` seinen Befund | Unbekannter Ausgang gilt als `REPORT_ONLY` |
| V-30 Zweite Abweichung | B, `PRV-CT-210`, Zweite Abweichung | In derselben `desiredVersion`: eigene Vorlage, eigener Befund | Zweite Abweichung nicht vorgelegt |
| V-31 Sperre der Ressource | B, `PRV-CT-210` | Eine neue Sollversion gleichzeitig mit `decide` entsteht erst nach dem Commit | Ressource erst nach `decide` gesperrt |
| V-36 Sperre des Mandanten im Lauf | B, Zusatz nach `SPEC-301` Nr. 6 a) (1) | Sperre je (a) zwischen zwei Seiten, (b) nach der letzten Seite, vor Bericht, Ereignissen und Aufträgen; je `SUSPENDED` und `DELETION_PENDING`; danach Aufheben: kein weiteres Lesen; kein Bericht, kein Ereignis, kein Auftrag; nach dem Aufheben beginnt der Lauf von vorn und endet mit genau einem Bericht | Prüfung allein vor dem Lesen; Lauf setzt an der alten Seite fort |
| V-37 Mehrere Einträge bei `EXCLUSIVE` | B, `PRV-CT-225`, Istzustand | `action` mit zwei Einträgen: Abweichung mit `UNKNOWN`, `RESTRICT` ändert nichts | `RESTRICT` setzt den Wert |
| Nicht geführte Objekte bis slice-677 | B, Übergangsfall ohne Kennung | Lauf mit je einem nicht geführten Objekt mit `ownershipMarker` wahr, falsch und leer: `COMPLETE`, `foreign` ist 3, keines wird genannt oder geändert. In slice-677 ersetzt N-1 den Fall | Objekt mit wahrem Merkmal fehlt in der Zahl; Name im Audit |

Dass `decide` weder `execute` noch `record` noch ein anderes System ruft, ist eine Pflicht der Fachdomäne und hat hier
keinen Fall; die Anwenderdokumentation nennt sie. Die zwei Zeilen von
[ADR-0220](../../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md), die `make e2e-embedded` verlangen, trägt
slice-667.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Bestandslauf | läuft durch · Bearbeitung abgebrochen · Bindung vor der Bearbeitung gesperrt |
| Antwort des `DriftHandler` | `RESTORE` · `RESTRICT` · `REPORT_ONLY` · scheitert · nicht umgesetzt |
| Transaktion der Rückfrage | gelingt · Wurf vor · nach dem Schreiben · abgefangene Verletzung · Konflikt einmal · erschöpft · Abbruch · Ausgang unbekannt; neue Sollversion gleichzeitig |
| Abweichung | Inhalt fehlt · zusätzlich · beides · Ressource fehlt · Aktivsein · nicht deklarierter Inhalt, mit · ohne `fullyManaged`, allein · neben einer anderen; gefunden durch Auftrag · Bestandsaufnahme |
| Soll zwischen Antwort und Schreiben | unverändert · erweitert · ohne das Fehlende |
| Bestand | vollständig · Seite nicht lesbar · `complete = false` · Nachweis allein `PARTIAL` · `active` fehlt |
| Sperre | keine · Erweiterungssperre · Sperre nach Restore |
| Vollständigkeitsbeleg | vorhanden · fehlt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat V-1 bis V-37 und den Übergangsfall gegen die Spezifikation gelesen;
V-32 bis V-37 sind noch ungeprüft; der Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md)
liegt in `done/`. Über jede
vorgelegte ADR, die `SPEC-679` Nr. 1 oder `SPEC-677` Nr. 7 ändert, ist entschieden; nimmt der Operator sie an, führt §3
den Teil dieses Slice oder nennt dessen Träger. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der
Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vorlage und Bestandslauf gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten. Wird allein die Vorlage zu groß, bilden V-25 bis V-31 einen
  eigenen Teil.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Zwei Instanzen können das Ziel in einem Lauf doppelt lesen (`SPEC-679` Nr. 1). Der Aufwand ist nicht gemessen. —
  **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.

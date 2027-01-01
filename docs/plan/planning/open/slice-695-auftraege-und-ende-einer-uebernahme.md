# Slice slice-695: Aufträge und Ende einer Übernahme

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) ·
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) ·
[ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Übernahme) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (verschwiegener Inhalt)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 · `SPEC-675` Nr. 5 c), d) · `SPEC-676` Nr. 3 b) · `SPEC-677` Nr. 1, Nr. 7
f) · `SPEC-679` Nr. 2 bis Nr. 4 · `SPEC-681` · `SPEC-682` (`PRV-CT-177`, `PRV-CT-178`, `PRV-CT-179` ohne die Teilfälle
späterer Slices, Teilfälle aus `PRV-CT-211` und `PRV-CT-220`, `PRV-CT-229` (3))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Übernahme gelingt als Ganzes oder endet als Ganzes. Nach einem Abbruch schreibt kein Auftrag mehr am
fremden Objekt, und eine Meldung nennt das unvollständige Ende.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) angelegt. Er liegt direkt nach slice-691, der andere
Aufträge bei der Aufnahme überholt; dort hätte er keinen Raum. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ende der Löschfreigabe, Überholen eines anderen offenen Auftrags und Sperre bei einem laufenden —
  [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md). Hier stehen die Fälle aus
  `PRV-CT-178` dazu.
- Übernahme mit einer Operation ohne Nachweis —
  [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-14).
- Klasse in `unguardedClasses` — [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Erweiternde Entfernung in einer Übernahme, auch im Teil „Neustart“ von `PRV-CT-179` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md); die Angaben dazu entstehen erst
  dort.
- Ausfall der Quelle für Zulassungen (`PRV-CT-182`) —
  [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md) (AQ-6).
- Erneute Übernahme einer eigenen Ressource nach einer Ablösung, auch der eigene Entzug neben ihr (`PRV-CT-179`,
  „Eigene Ressource“) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam`, dort unverändert — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-70).
- Wiedererteilen eines Entzugs nach einem Abbruch — nicht vorgesehen
  ([ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md)); die Dokumentation nennt es.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Aufnahme und Abschluss:** Eine Absicht, je Art ein Auftrag, Reihenfolge und gemeinsames `ADOPTED`; EA-1
      bis EA-16, EA-30 bis EA-40 und NP-8 sind grün, ihre Mutationen rot.
- [ ] **Ende ohne Übernahme:** Abbruch, Meldung, Stand des Objekts und neue Ableitung; EA-17 bis EA-29 sind grün, ihre
      Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, dass Entzüge zuerst wirken und nach einem Abbruch bestehen
      bleiben, wie eine gescheiterte Übernahme endet, was die beiden Meldungen bedeuten, dass ein verbotener Inhalt am
      fremden Objekt bis zum Abschluss bleibt und dass ein Mensch einen Entzug im Zielsystem zurücknimmt. Die Fachdomäne
      vergleicht allein Aufträge mit `adoption` mit der Freigabe der Übernahme und lässt nacheinander mehrere Aufträge
      je Art und einen ohne Operation zu.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682
      und 691 bleiben grün, auch G-1 bis G-4. Den Übergangsfall „Abbruch einer Übernahme bis slice-695“ aus slice-673
      ersetzen EA-17, EA-19 und EA-20; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`). Den Übergangsfall „Kennzeichen am
      Auftrag bis slice-695“ aus slice-541 ersetzt EA-37 für Aufträge einer Übernahme; „Fall → Ziel“ nennt ihn.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Zuordnung der Aufträge zur Absicht, `adoption`, an der Absicht festgehaltenes Eigentum und bisheriger Umfang, Entzug mit `ADOPTED`, Reihenfolge des Markers, Abschluss, Abbruch mit neuer Ableitung, Angabe zum Ende ohne `ADOPTED`, Zähler je Inhalt, Vorschau |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-177` bis `PRV-CT-179` und `PRV-CT-229` (3) nach den Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector; ihr `OrderStore` vergleicht allein Aufträge mit `adoption` mit der Freigabe |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Sagt eine
Zelle nichts anderes, ist die Fachdomäne nicht `iam` und hat keinen `RestoreHold`. Das Objekt ist fremd, führt
Mitglied a und trägt eine Kennung, die das Ziel vergibt. Verlangt ist b, dazu ein neutraler Marker. Vorschau und
Freigabe decken den Entzug von a, b und den Marker. „Marker-Auftrag“ ist der neutrale.

**Aufnahme und Abschluss** (`SPEC-675` Nr. 5 d) (1) bis (5) und (7)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| EA-1 Erfolg | B, `PRV-CT-177` | Nach `adopt` eine Absicht und drei Aufträge. Gesendet: Entzug von a, b, Marker. `ADOPTED` erst mit dem letzten `VERIFIED`. Vorher ist die Wiederholung `WRITE_LOCKED` ohne neuen Auftrag, danach liefert sie den Beleg | `ADOPTED` schon nach dem einschränkenden Auftrag; Marker vor dem erweiternden; die Wiederholung erzeugt Aufträge |
| EA-2 Abgewiesen | B, `PRV-CT-177` | Die Freigabe deckt b nicht: `ACCESS_DENIED`, auditiert, keine Absicht, kein Auftrag, kein Aufruf | Aufträge in getrennten Transaktionen; nur das erste `create` geprüft |
| EA-3 Teilweise | B, `PRV-CT-177` | Entzug `VERIFIED`, b in `QUARANTINED` und, eigener Lauf, unter der Restore-Sperre in `HELD`: kein `ADOPTED`, Absicht offen, `adopt` `WRITE_LOCKED`, kein Marker | `QUARANTINED` beendet die Absicht; `HELD` beendet sie; Marker vor dem erweiternden |
| EA-4 Soll erreicht | B, `PRV-CT-177` | Ein neutraler Auftrag ohne Operation liest, kein Schreibaufruf, `ADOPTED` | Ohne Änderung entsteht kein Auftrag |
| EA-5 Erneut | B, `PRV-CT-177` | Der Test fügt a nach dem Entzug wieder hinzu: ein zweiter einschränkender Auftrag, `ADOPTED` erst danach. Eigener Lauf: Der Test entfernt b nach dem Hinzufügen, bevor der Marker-Auftrag liest: ein zweiter erweiternder Auftrag, `ADOPTED` erst danach | Zur selben Art entsteht kein weiterer Auftrag; `ADOPTED` trotz a; ein weiterer Auftrag entsteht allein für einen Entzug |
| EA-30 Vorhandenes Mitglied | B, `PRV-CT-177` | Das Objekt trägt auch m, und die Freigabe weist m als bleibend aus. Der Test entfernt m, nachdem b `VERIFIED` ist und bevor der Marker-Auftrag liest: Ein weiterer erweiternder Auftrag fügt m hinzu, ohne Vorlage an den `DriftHandler` und ohne neue Freigabe; Marker und `ADOPTED` erst danach | Ein fehlendes, als bleibend ausgewiesenes Mitglied gilt als Abweichung oder wird nicht wieder hinzugefügt |
| EA-31 Nicht ausgewiesenes Mitglied | B, `PRV-CT-177` | Der Test fügt y hinzu, das die Freigabe nicht ausweist; je eigener Lauf mit der Antwort `REPORT_ONLY`, `RESTRICT` und `RESTORE`: Kein Aufruf und kein Auftrag entfernt y, `ADOPTED` folgt. Danach Bestandsaufnahme mit `RESTRICT`: ein Entzug von y | Die Übernahme entfernt ein nicht ausgewiesenes Mitglied; ein nicht ausgewiesenes Mitglied hindert `ADOPTED`; `RESTRICT` bzw. `RESTORE` legt während der Übernahme einen Auftrag an (je eine) |
| EA-32 Geänderter Feldwert | B, `PRV-CT-177` | Der Test ändert während der Übernahme einen vorhandenen Feldwert, den die Freigabe ausweist: Die Übernahme setzt ihn wieder, ohne Vorlage an den `DriftHandler` | Ein geänderter ausgewiesener Feldwert gilt als Abweichung |
| EA-6 Grenze | B, `PRV-CT-177` | Der Test fügt a nach jedem Entzug wieder hinzu, bevor der offene Auftrag liest: beim ersten und zweiten Mal je ein weiterer Auftrag und Entzug, beim dritten keiner. Der lesende geht mit `DRIFT_DETECTED` nach `QUARANTINED`, a bleibt, kein `ADOPTED`, Absicht offen; insgesamt drei Entzüge. Danach `DISCARD` und eine neue Übernahme, a kehrt einmal zurück: ein weiterer Auftrag, `ADOPTED`. Eigener Lauf mit Neustart nach dem zweiten Mal: gleich | Derselbe Inhalt erzeugt ohne Grenze weitere Aufträge; der Zähler beginnt nach einem Neustart von vorn; die Aufträge der Aufnahme zählen mit; der Zähler überdauert die Absicht |
| EA-7 Grenze je Inhalt | B, Zusatz nach `SPEC-675` Nr. 5 d) (4) | a kehrt zweimal zurück, danach zeigt ein Lesen das ebenfalls zu entziehende c einmal wieder: Auch c erhält einen weiteren Auftrag, `ADOPTED` | Zähler gilt für die ganze Übernahme |
| EA-8 Weiterer Auftrag abgewiesen | B, Zusatz nach `SPEC-675` Nr. 5 d) (4) | a kehrt zurück, die Fachdomäne weist den weiteren Auftrag ab: Der lesende geht mit `ACCESS_DENIED` nach `QUARANTINED`, kein Auftrag der Übernahme sendet mehr | Die übrigen Aufträge senden weiter |
| EA-9 Gemischter Auftrag | B, `PRV-CT-177` | Fachdomäne mit `RestoreHold`: ein Auftrag, Entzug, b, Marker in dieser Folge, `ADOPTED`; Abbruch wie EA-17 | Marker vor b; der Auftrag wird geteilt |
| EA-10 Marker mit Zugang | B, Zusatz nach `SPEC-675` Nr. 5 d) (3) | Das Feld des Markers trägt `grants`: Er steht im erweiternden Auftrag, ein neutraler entsteht nicht | Marker steht immer in einem neutralen Auftrag |
| EA-11 Ersatz zwischen zwei Aufträgen | B, `PRV-CT-177` | Der Test ersetzt das Objekt nach dem Entzug: kein weiterer Aufruf, auch nicht der Marker, `OWNERSHIP_MISSING` | `targetIdentity` allein beim ersten Auftrag verglichen |
| EA-12 Freigabe deckt den Entzug nicht | B, `PRV-CT-178` | Mitglied x, Schutzmaßnahme gegen x, ihr Auftrag in `QUARANTINED` mit `OWNERSHIP_MISSING`, dazu ein offener erweiternder. Die Freigabe nennt x nicht: `ACCESS_DENIED`, beide Aufträge unverändert | Ein abgewiesenes `adopt` überholt die alten Aufträge; der Entzug von x fehlt im Auftrag der Übernahme und bleibt unbemerkt; `adopt` gelingt trotz des nicht gedeckten x |
| EA-13 Freigabe deckt ihn | B, `PRV-CT-178` | Wie EA-12, die Freigabe nennt x: beide `DISCARDED` mit `ORDER_SUPERSEDED`, x entfernt, `ADOPTED`, die Meldung zur Schutzmaßnahme endet | Ein alter Auftrag bleibt offen; x gilt mit dem überholten Auftrag als aufgegeben |
| EA-14 Anderer Auftrag läuft | B, `PRV-CT-178` | Je eigener Lauf in `IN_PROGRESS` und in `RECONCILING`: `WRITE_LOCKED`, nichts geändert | `adopt` gelingt neben einem laufenden Auftrag |
| EA-15 Erweiterungssperre | B, `PRV-CT-178` | Die Übernahme entfernt x und setzt danach den Marker, sonst nichts, `ADOPTED`; nach dem Ende der Sperre folgt b auf dem gewöhnlichen Weg. Eigener Lauf, beides nicht zu schreiben: ein Auftrag ohne Operation, `ADOPTED`. Eigener Lauf, das Feld des Markers trägt `grants`: Er wird unter der Sperre nicht geschrieben | b wird unter der Sperre gesendet; Marker fehlt; kein Auftrag ohne Operation; ein erweiternder Marker wird unter der Sperre geschrieben |
| EA-16 Vorschau und Umfang | B, Zusatz nach `SPEC-675` Nr. 5 c), d) (2) | Die Vorschau nennt jeden geschuldeten Entzug, auch den einer Schutzmaßnahme, und dass Entzüge zuerst wirken und nach einem Abbruch bleiben. Ein ohne Vollständigkeitsbeleg zurückgehaltener Entzug steht in keinem Auftrag der Übernahme und bleibt gemeldet | Vorschau verschweigt einen Entzug; sie verschweigt die Folge eines Abbruchs; der Auftrag trägt auch Zurückgehaltenes |
| EA-33 Verbotener Inhalt kommt hinzu | B, `PRV-CT-179` | Schutzmaßnahme gegen z, das bei der Aufnahme fehlt; die Freigabe nennt z nicht. Der Test fügt z hinzu, je eigener Lauf bei offenem Entzug von a und vor dem Lesen des Marker-Auftrags: keine Vorlage, kein Aufruf entfernt z, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `ADOPTED` | Der offene Entzug nimmt z ungedeckt mit; z hält die Übernahme an; z bleibt ungemeldet; z wird vor `ADOPTED` entzogen (je eine) |
| EA-34 Entzug mit dem Abschluss | B, `PRV-CT-179` | Fortsetzung von EA-33: Die Transaktion, die `ADOPTED` speichert, legt einen Auftrag mit `adoption` falsch an. Er entfernt z ohne neue Freigabe der Übernahme, die Meldung endet. Eigener Lauf, z ist vor dem Lesen zum Abschluss wieder fort: kein Auftrag | Nach `ADOPTED` entsteht kein Auftrag für z; der Auftrag für z trägt `adoption` wahr; der Auftrag entsteht erst nach dem Commit von `ADOPTED` |
| EA-35 Freigabe nennt z; Abbruch | B, `PRV-CT-179` | Die Freigabe nennt z als entfallend: Die Übernahme entfernt z. Eigener Lauf wie EA-33, Abbruch vor `ADOPTED`: ein Auftrag für z ohne Aufruf in `QUARANTINED` mit `OWNERSHIP_MISSING`; neue Freigabe mit z als entfallend und `adopt`: z entfernt, `ADOPTED` | Auch ausgewiesenes z wartet bis `ADOPTED`; nach dem Abbruch wird z am fremden Objekt entzogen |
| EA-36 Neustart | B, Zusatz zu `PRV-CT-179` nach `SPEC-679` Nr. 3 | Neustart, nachdem der Marker gesetzt ist und bevor sein Auftrag verifiziert; z kommt hinzu: kein Aufruf für z vor `ADOPTED`, danach wie EA-34. Der Wortlaut mit erweiternder Entfernung: slice-658 | Nach einem Neustart gilt das Objekt am eigenen Marker als eigen; das Eigentum bei der Aufnahme ist nicht gespeichert |
| EA-37 Kennzeichen | B, `PRV-CT-179` | Das `create` jedes Auftrags der Übernahme trägt `adoption` wahr, auch das eines weiteren wie in EA-5; der Wert bleibt nach ihrem Ende. Jeder andere Auftrag trägt falsch, auch aus der neuen Ableitung nach EA-26 | Ein weiterer Auftrag trägt falsch; der Wert wechselt mit dem Ende; ein Auftrag aus der neuen Ableitung trägt wahr |
| EA-38 Nicht deklarierter Inhalt | B, `PRV-CT-211`, Übernahme | Klasse mit `fullyManaged`, das Objekt meldet `PRESENT`: `ADOPTED`, danach Vorlage mit `undeclaredContent` wahr. Teilweise übernommen: slice-656 | `PRESENT` hindert `ADOPTED`; nach der Übernahme keine Vorlage |
| EA-39 Verschwiegener Inhalt | B, `PRV-CT-220`, Übernahme | Das Ziel verschweigt am zu übernehmenden Objekt ein Mitglied, eigener Lauf ein Feld; der Connector meldet `UNREADABLE`: kein Schreibaufruf, kein `ADOPTED` | Übernahme schreibt trotz `UNREADABLE`; sie endet `ADOPTED` |
| EA-40 Später Aufruf neben einer Übernahme | B, Zusatz nach `SPEC-677` Nr. 9 a) mit Nr. 7 f) | Während einer offenen Übernahmeabsicht kehrt ein Aufruf aus der Zeit davor ohne `PROCEED` mit `UNKNOWN` zurück; er sollte z hinzufügen, gegen das eine lebende Schutzmaßnahme steht: Der Aufruf steht in `calls`, vor `ADOPTED` entsteht kein Auftrag für z, danach ein Entzug | Rückkehr legt den Auftrag während der Übernahme an; offener Aufruf fehlt |
| NP-8, Teil Übernahme: nicht lesbarer Auftrag | B, `PRV-CT-229` (3), Herkunft [slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) | Ein Auftrag der Übernahme ist nicht lesbar: Keiner ihrer Aufträge sendet, kein `ADOPTED` | Ein Teil der Übernahme wird gesendet |

**Ende ohne Übernahme** (`SPEC-675` Nr. 5 d) (6)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| EA-17 Verworfen nach dem Entzug | B, `PRV-CT-177` | Entzug `VERIFIED`, `DISCARD` von b in `QUARANTINED`: Marker-Auftrag `DISCARDED` mit `ORDER_SUPERSEDED`, Absicht beendet, genau ein Ereignis `ADOPTION_INCOMPLETE` mit `resourceId`, `orderId` und Code des verworfenen, gemeldet. Objekt fremd, a bleibt entfernt; neue Vorschau, Freigabe und `adopt` gelingen ohne weiteres Verwerfen | Nach `DISCARD` läuft der andere weiter; Ende nicht gemeldet; a wird wieder hinzugefügt; Ereignis nennt einen mitverworfenen Auftrag |
| EA-18 Verworfen vor dem ersten Aufruf | B, `PRV-CT-177` | Der Entzug steht ohne gesendeten Aufruf in `QUARANTINED`, `DISCARD`: `ADOPTION_ABANDONED`, b wird nicht gesendet | Das Ende trägt immer `ADOPTION_INCOMPLETE`; b wird gesendet |
| EA-19 Unbekannter Ausgang | B, `PRV-CT-177` | b mit unbekanntem Ausgang, danach entzieht die Fachdomäne die Freigabe: kein weiterer Aufruf, `ADOPTION_INCOMPLETE`, der Aufruf bleibt in `calls`, die Schreibsperre besteht bis zum Nachweis | Ende trägt immer `ADOPTION_ABANDONED`; der Abbruch hebt die Schreibsperre auf |
| EA-20 Neue Sollversion | B, `PRV-CT-177` | b in `QUARANTINED` und, eigener Lauf, in `HELD`: Absicht beendet, genau ein `ADOPTION_INCOMPLETE`, neues `adopt` gelingt | Eine neue Sollversion lässt die Absicht offen; sie beendet einen Auftrag in `HELD` nicht |
| EA-21 Laufender Auftrag beim Ende | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Neue Sollversion, während der Entzug in `IN_PROGRESS` und, eigener Lauf, in `RECONCILING` steht: b und Marker sofort `DISCARDED`, die Absicht bleibt offen und `adopt` `WRITE_LOCKED`, bis auch der Entzug `DISCARDED` ist | Absicht endet vor dem laufenden Auftrag |
| EA-22 Quellobjekt gelöscht | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | O und P verlangen die Ressource, O wird bei offener Übernahme gelöscht: alle Aufträge `DISCARDED`, Absicht beendet, gemeldet, kein weiterer Aufruf; die stabile Kennung der Absicht steht nirgends mehr | Allein `DISCARD` beendet die Übernahme; die Kennung überdauert das Ende der Absicht |
| EA-23 Unteilbar | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Der Test bricht die Transaktion des Abbruchs vor dem Commit ab: alle Aufträge und die Absicht unverändert, kein Ereignis; die Wiederholung gelingt | Mitverworfene Aufträge oder Ende der Absicht in eigener Transaktion |
| EA-24 Fremd trotz eigenem Merkmal | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Der Marker ist gesetzt, seine Verifikation bleibt nicht lesbar, `DISCARD`. Danach zeigt das Objekt das eigene Merkmal: fremd, kein Aufruf, auch nach einem Neustart vor dem nächsten Abgleich und nach einem Bestandslauf. Mit Bedarf `ABSENT` ist `releaseRemoval` mit `RELEASE` `OWNERSHIP_MISSING`. Zwei Treffer: mehrdeutig | Objekt gilt am Marker als eigen; die Angabe wird nicht gespeichert; Merkmalsbefund trägt das Löschen; die Angabe macht jeden Befund zu fremd |
| EA-25 Ende der Angabe | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Wie EA-24, je eigener Lauf: neue Übernahme `ADOPTED`; der Test löscht das Objekt, eigene Anlage `APPLIED`; Anlage mit unbekanntem Ausgang und belegter Wirkung: Danach gilt das Objekt als eigen, ein Entzug läuft. Nach dem Ende der Ressource steht die Angabe nirgends | Die Angabe bleibt nach `ADOPTED`; sie bleibt nach einer eigenen Anlage; sie überdauert die Ressource |
| EA-26 Neue Ableitung | B, `PRV-CT-178` | Wie EA-13, Abbruch vor dem Entzug: neue `desiredVersion`, ein Auftrag für x ohne Aufruf in `QUARANTINED` mit `OWNERSHIP_MISSING`, erneut `PROTECTIVE_MEASURE_BLOCKED` | Nach dem Abbruch keine neue Ableitung; der Entzug von x ist aufgegeben |
| EA-27 Allein durch die Freigabe entfallen | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Abbruch, bevor a entzogen ist: Kein Auftrag entzieht a, und die nächste Vorschau nennt a nicht als geschuldet | a bleibt nach dem Abbruch zu entfernen |
| EA-28 Neue Sollversion leitet einmal ab | B, Zusatz nach `SPEC-675` Nr. 5 d) (6) | Wie EA-20: genau eine neue `desiredVersion`, die der Fachdomäne | Der Abbruch erzeugt eine zweite Sollversion |
| EA-29 Löschfreigabe danach | B, Zusatz nach `SPEC-675` Nr. 2 c) | Aufbau wie LU-1 (slice-691), die Ressource trägt also einen Eigentumsnachweis: Während der Übernahme ist `releaseRemoval` mit `RELEASE` `WRITE_LOCKED`. Nach dem Abbruch besteht keine Freigabe, und ein neues `RELEASE` wird angenommen; am fremden Objekt kein `DELETE` | Sperre überdauert die Absicht; die alte Freigabe lebt auf |

**Satztabelle:** Stellen ohne Nummer davor gehören zu `SPEC-675` Nr. 5 d), Absatz „Aufträge der Übernahme“.

| Satz | Ausgang |
|---|---|
| Eine Absicht, je Art ein Auftrag; gemischt mit `RestoreHold` | EA-1; EA-9 |
| (1) Eine Transaktion; jedes `create` geprüft; Abweisung `ACCESS_DENIED`, nichts geändert | EA-2 |
| (1) Nichts zu ändern: Auftrag ohne Operation | EA-4 |
| (1) Unter der Erweiterungssperre Entzüge und neutraler Marker, sonst Auftrag ohne Operation; das Übrige danach | EA-15 |
| (2) Anderer Auftrag in `IN_PROGRESS` oder `RECONCILING`: `WRITE_LOCKED` | EA-14; [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) (LU-8) |
| (2) Jeder andere offene `DISCARDED`; kein Entzug aufgegeben | EA-13; [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) (LU-1) |
| (2) Der einschränkende Auftrag trägt jeden geschuldeten Entzug, außer Zurückgehaltenem und einem Löschen oder Deaktivieren mit Löschfreigabe | EA-12, EA-13; EA-16; [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) (LU-2, LU-5), Deaktivieren [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| (3) Marker im Auftrag der Art seines Felds; neutral nach dem erweiternden; im gemischten zuletzt | EA-10; EA-1, EA-3; EA-9 |
| (3) Ausnahme bei einer erweiternden Entfernung | [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| (4) Bis `ADOPTED` bleibt zu entfernen und hinzuzufügen, was die Freigabe ausweist und die Übernahme umfasst | EA-5 |
| (4) Ausgewiesenes, das seither fehlt oder ersetzt ist, stellt die Übernahme wieder her | EA-30, EA-32 |
| (4) Nicht ausgewiesenes hindert `ADOPTED` nicht und bleibt; jede Antwort wirkt wie `REPORT_ONLY`; danach neue Vorlage (auch `SPEC-679` Nr. 1) | EA-31 |
| (4) Nicht ausgewiesener Inhalt, dessen Abwesenheit eine lebende Schutzmaßnahme verlangt: keine Abweichung, in keinem Auftrag der Übernahme, hindert `ADOPTED` nicht, gemeldet | EA-33; war er schon bei der Aufnahme da: EA-12 |
| (4) Fremde Ressource: Auftrag in der Transaktion von `ADOPTED`; er gehört nicht zur Übernahme | EA-34, EA-35 |
| (4) Eigene Ressource: Auftrag neben der Übernahme, Reihenfolge, Inhalt, Ende, `RELEASE_WITHDRAWN`; Inhalt außerhalb des bisherigen Umfangs | [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| `SPEC-674` Nr. 3 und `SPEC-675` Nr. 5 c) (2): `adoption`; Vergleich mit der Freigabe allein bei Aufträgen damit | EA-37; EA-34; `iam` [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-70) |
| `SPEC-677` Nr. 7 f): Vorrang von Nr. 5 d) (4) bei offener Übernahmeabsicht | EA-33; ohne Übernahme [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md) (M-13) |
| `SPEC-679` Nr. 3: `adoption` am Auftrag; Eigentum bei der Aufnahme, bisheriger Umfang | EA-37; EA-36, Umfang [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| (4) Je Art höchstens ein offener; weiterer Auftrag | EA-5 |
| (4) Weiterer abgewiesen: keiner sendet, `ACCESS_DENIED` | EA-8 |
| (4) Zum dritten Mal: `DRIFT_DETECTED`; Aufträge nach (1) zählen nicht; je Inhalt | EA-6; EA-6; EA-7 |
| (5) `ADOPTED` mit dem letzten `VERIFIED`, wenn sein Lesen alle Wirkungen zeigt | EA-1, EA-5 |
| (5) Offen in jedem anderen Zustand; `adopt` `WRITE_LOCKED` | EA-1, EA-3 |
| (6) Einer `DISCARDED`: keiner sendet, jeder andere offene ist es in derselben Transaktion | EA-17 bis EA-19, EA-22; EA-23 |
| (6) Einer in `IN_PROGRESS` oder `RECONCILING` mit seinem Ende; die Absicht mit dem letzten | EA-21 |
| (6) Neue `desiredVersion`, auch in `HELD` und `QUARANTINED` | EA-20 |
| (6) Auditiert und gemeldet | EA-17, EA-18 |
| (6) Ausgeführtes bleibt; ein ungeklärter Aufruf bleibt in `calls` | EA-17; EA-19 |
| (6) Eigentum wie vor dem Aufruf | EA-17; eigene Ressource [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| (6) Fremd auch mit eigenem Merkmal; Rang 1 bis 3 gehen vor; Nr. 4 d) gilt nicht | EA-24 |
| (6) Ende mit `ADOPTED`, eigener Anlage, belegter Wirkung und der Ressource | EA-25 |
| (6) Was allein die Freigabe entfallen ließ, ist nicht mehr zu entfernen | EA-27 |
| (6) Neue Ableitung; nicht nach einer neuen Sollversion; `OWNERSHIP_MISSING`, `PROTECTIVE_MEASURE_BLOCKED` | EA-26; EA-28; EA-26 |
| (6) Neue Übernahme mit neuer Vorschau, Freigabe und `adopt` | EA-17, EA-25 |
| (7) Gleicher Aufruf trifft die Absicht mit allen Aufträgen | EA-1 |
| (7) `targetIdentity` vor jedem Schreibaufruf und bei der Verifikation; weicht sie ab, sendet keiner | EA-11; Verifikation [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) (Z-34) |
| Absatz „Löschfreigabe“ | [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) |
| Übrige Sätze zu Nr. 5 c) und d) | [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md); unbekannter Ausgang [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) |
| `SPEC-675` Nr. 5 c): Vorschau nennt Reihenfolge, Folge eines Abbruchs und jeden geschuldeten Entzug | EA-16 |
| `SPEC-676` Nr. 3 b): neutraler Auftrag einer Übernahme unter der Sperre | EA-15; übrige Sätze [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md) |
| `SPEC-677` Nr. 1: Ausnahme von der Sperre; Reihenfolge der Arten | EA-15; EA-1; übrige Sätze [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) und [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| `SPEC-677` Nr. 2 a) 6. (3): Ausfall der Quelle | [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md); eigene Ressource [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| `SPEC-677` Nr. 2 e): offene Klasse · Operation ohne Nachweis · eigene Ressource | [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) · [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) · [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| `SPEC-679` Nr. 2: `ADOPTION_INCOMPLETE`, `ADOPTION_ABANDONED` mit `resourceId`, `orderId`, Code | EA-17, EA-19, EA-20; EA-18; EA-17 |
| `SPEC-679` Nr. 3: Angabe zum Ende, ihre Entstehung und ihr Ende; Zähler je Inhalt | EA-24, EA-23, EA-25; EA-6, EA-7 |
| `SPEC-679` Nr. 4 a): stabile Kennung in der Übernahmeabsicht bis zu deren Ende | EA-22; Ende der Ressource [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) (L-25) |
| `SPEC-681`: `ORDER_SUPERSEDED`, `WRITE_LOCKED` | EA-13, EA-17; EA-3, EA-14 |
| Fitness Function [ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md): `PRV-CT-177` und `PRV-CT-178` in `make contract-test` | EA-1 bis EA-6, EA-9, EA-11 bis EA-15, EA-17 bis EA-20, EA-26 und EA-30 bis EA-32, der Lauf liest den Bericht aus `make test`; Teilfälle nach §1 in den dort genannten Slices |
| Fitness Function [ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md): `PRV-CT-179`, `PRV-CT-178` in `make contract-test`; Signatur | EA-33 bis EA-35, EA-37; EA-12; `make port-signaturen-check`, das Feld entsteht in [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) |
| `SPEC-678` Nr. 1, „Belegtes Leserecht“ ([ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md)) | EA-39 für die Übernahme; Fitness Function: der Connector in [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md), die Bibliothek in den dort genannten Slices |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Zu ändern | nichts · Entzug · Erweiterung · Marker · alle drei; Marker neutral · erweiternd |
| Stand je Auftrag | offen · `IN_PROGRESS` · `RECONCILING` · `HELD` · `QUARANTINED` · `VERIFIED` · `DISCARDED`; gesendet: nichts · `APPLIED` · Ausgang unbekannt |
| Anderer offener Auftrag | keiner · wartend · `IN_PROGRESS` · `RECONCILING` · der einer Schutzmaßnahme |
| Freigabe | deckt alles · deckt einen Auftrag nicht · deckt einen geschuldeten Entzug nicht · entzogen |
| Fachdomäne | ohne · mit `RestoreHold` |
| Erweiterungssperre | besteht nicht · besteht · endet nach der Übernahme |
| Ziel nach einem Aufruf | wie geschrieben · Inhalt kehrt ein-, zwei-, dreimal zurück · ausgewiesener Inhalt fehlt · ist geändert · nicht ausgewiesener kommt hinzu, ohne · mit Schutzmaßnahme dagegen · ersetzt · trägt das eigene Merkmal |
| Lesen des Objekts | ganz · Mitglied oder Feld verschwiegen, also `UNREADABLE` |
| Ende | `ADOPTED` · verworfen · Freigabe entzogen · neue Sollversion · Quellobjekt gelöscht |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat EA-1 bis EA-40 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. EA-39 und EA-40 sind noch ungeprüft.

**Start** (`next` → `in-progress`):
[slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Aufnahme und Ende gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten; der Abbruch in EA-9 und die neue Übernahme in EA-6 gehören zum
  zweiten Teil. Der Übergangsfall „Abbruch einer Übernahme bis slice-695“ bleibt bis zum zweiten Teil; sonst liefe nach
  einem Verwerfen der andere Auftrag am fremden Objekt weiter.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Nach einem Abbruch bleibt ein Entzug am fremden Objekt bestehen; die Entscheidung nimmt das an. Die Meldung und die
  Dokumentation nennen es. — **Ausgang:** bei der Closure.
- Bis slice-658, 659, 684 und 690 fehlen die Teilfälle nach §1. Vor slice-687 gibt es kein Release, und bis slice-657
  schreibt außer `iam` keine Fachdomäne in ein Zielsystem. — **Ausgang:** bei der Closure.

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

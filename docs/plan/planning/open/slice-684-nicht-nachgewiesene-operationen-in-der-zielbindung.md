# Slice slice-684: Nicht nachgewiesene Operationen in der Zielbindung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i),
Negative (Capability) · [ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) (Übernahme) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Nachweis ohne Folge für Operationen) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Folge eines fehlenden Nachweises)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 und Nr. 5 a), b) · `SPEC-677` Nr. 2 e), Nr. 7 a) und Nr. 8 e) · `SPEC-678`
Nr. 1 („Nachweis der Zeitgrenze“, „Belegtes Leserecht“) · `SPEC-681` · `SPEC-682` (`PRV-CT-167` ohne Lesesicht,
Bericht und `iam`, Teilfall „Ohne Nachweis“ aus `PRV-CT-220`) · `SPEC-057` (`SEC-539`, Teil „ohne Nachweis kein
Schreibaufruf“)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Wer eine Zielbindung freigibt, sieht je Klasse, welche gewollten Operationen an diesem Ziel mangels Nachweis
nicht laufen. Alles andere läuft; Genanntes beginnt erst nach neuer Freigabe, ein Entzug, sobald er nachgewiesen ist.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) angelegt. Er setzt die neue Fassung und
den Nachweis je Konfiguration aus slice-663 voraus, der dafür keinen Raum hat. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `unprovenOperations` und `ClassOperations` als Typen —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Liste unter `proposed`, `findings` und `bindingFindings` nach einem entfallenen Nachweis —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Liste einer Nachfolgerin — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` mit leerer Liste — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-66).
- `PTC-CT-28` selbst und sein Nachweis — geliefert mit [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md);
  hier entsteht die Folge, wenn er fehlt.
- `PTC-CT-31` selbst — geliefert mit [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md); was
  ohne ihn in der Sicht steht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- `PTC-CT-36` selbst — geliefert mit [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md)
  (K-16 bis K-25); hier entsteht die Folge, wenn er für eine Klasse fehlt.
- Klassen ohne Schutz der Teile (`unguardedClasses`) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Liste und Freigabe:** Bildung der Liste und Abweisung einer veralteten; NN-1 bis NN-8 sind grün, ihre Mutationen
      rot.
- [ ] **Ausführung:** Hinzukommender und entfallender Nachweis, gemischter Auftrag und Übernahme, fehlender
      Nachweis der Zeitgrenze und des Leserechts; NN-9 bis NN-22 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, was die zweite Person liest, was nach einem
      hinzugekommenen Nachweis eine neue Freigabe braucht, dass ohne Nachweis der Zeitgrenze auch kein Entzug läuft,
      dass ohne Nachweis des Leserechts jede Ressource der Klasse als nicht lesbar gilt und sich ein solches Ziel nicht
      verwalten lässt, und dass die Fachdomäne liegen gebliebene Aufträge selbst wieder aufnimmt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682,
      691, 695, 667, 663, 683 bleiben grün, auch G-1 bis G-3 und G-4 mit der Ausnahme aus slice-667. Ihre Connectoren
      führen `PTC-CT-36` je Klasse als bestanden (`SPEC-682`, Einleitung). Die Übergangsfälle „Nicht nachgewiesene
      Operationen bis slice-684“ aus slice-839 und „Listen des Aufrufers“, Lauf `unprovenOperations`, aus slice-541
      ersetzen NN-1, NN-7 und NN-9; „Fall → Ziel“ nennt beide (`make umzugsbilanz`). Aus „Übrige Nachweise bis zu ihrem
      Slice“ (slice-839) entfällt der Rest zu `PTC-CT-28` und `PTC-CT-36`.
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Liste bei der Vorlage, Vergleich bei der Freigabe, Prüfung je Operation vor dem Schreibaufruf |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-167` ohne die Teilfälle späterer Slices, „Ohne Nachweis“ aus `PRV-CT-220` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. An k1 fehlt
der Nachweis für `CREATE`, `ADD_MEMBER` und `REMOVE_MEMBER`, an k2 keiner; alle Operationen tragen `released`. Die
geltende Fassung, Audit und Journal des Fake-Connectors sind das Orakel, bis slice-656 die Lesesicht baut.

**Liste und Freigabe** (`SPEC-675` Nr. 3 und Nr. 5 a), b)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NN-1 Liste der Vorlage | B, `PRV-CT-167` | Die gespeicherte Vorlage nennt allein k1 mit genau den drei Operationen, auch wenn der Aufrufer anderes angibt; eine weitere Operation mit `released = false` ohne Nachweis fehlt | Liste bleibt leer; Angabe des Aufrufers übernommen; Operation mit `released = false` genannt |
| NN-2 Dem Connector unbekannt | B, `PRV-CT-167` | Der Deskriptor nennt `CREATE` nicht: dieselbe Liste | Liste nennt allein Operationen aus dem Deskriptor |
| NN-3 Neben offenen Klassen | B, `PRV-CT-167` | k1 steht auch in `unguardedClasses`: Beide Listen nennen k1 | Liste lässt Klassen aus `unguardedClasses` weg |
| NN-4 Freigabe gelingt | B, `PRV-CT-167` | `CREATE` und `REMOVE_MEMBER` an k1 ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`; `UPDATE` an einer anderen Ressource von k1 und `CREATE` an k2 laufen | Genannte Operation hindert die Freigabe; sie sperrt die ganze Klasse |
| NN-5 Offener Entzug | B, `PRV-CT-167` | Ein `UPDATE` an der Ressource mit dem offenen Entzug wartet | Neutrale Änderung läuft vor dem offenen Entzug |
| NN-6 Nachweis entfällt vor der Freigabe | B, `PRV-CT-167` | An k2 entfällt der Nachweis zwischen Vorlage und Freigabe: `CAPABILITY_MISSING`, geltende Fassung unverändert | Freigabe prüft die Nachweise nicht erneut |
| NN-7 Nachweis kommt vor der Freigabe hinzu | B, `PRV-CT-167` | `CAPABILITY_MISSING`, geltende Fassung unverändert; nach neuer Vorlage und Freigabe läuft `CREATE` | Freigabe gelingt, obwohl eine genannte Operation inzwischen nachgewiesen ist |
| NN-8 Konfiguration ohne jeden Nachweis | B, `PRV-CT-167` | Die Liste nennt alle Operationen mit `released`. Kommen die Nachweise vor der Freigabe hinzu: wie NN-7; bis zur Freigabe der neuen Vorlage läuft alles unter der geltenden | Ohne jeden Nachweis bleibt die Liste leer |

**Ausführung** (`SPEC-677` Nr. 2 e), Nr. 7 a) und Nr. 8 e)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NN-9 Nachweis nach der Freigabe | B, `PRV-CT-167` | Gleiche Version und Konfiguration: Der Auftrag mit `REMOVE_MEMBER` läuft nach `RESUME` ohne neue Freigabe, ein neuer sofort; `CREATE` und `ADD_MEMBER` weiter ohne Aufruf | Hinzugekommener Nachweis lässt das Anlegen laufen; er hält auch den Entzug auf |
| NN-10 Neue Fassung mit leerer Liste | B, `PRV-CT-167` | Die sonst gleiche Vorlage ist eine neue Fassung mit leerer Liste; nach ihrer Freigabe läuft `CREATE` nach `RESUME` | Geänderte Liste gilt als gleicher Inhalt und verwirft die Vorlage |
| NN-11 Nachweis entfällt nach der Freigabe | B, `PRV-CT-167` | Bindung bleibt `ACTIVE`, Liste unverändert, `CREATE` an k2 ohne Aufruf `QUARANTINED`, `UPDATE` läuft. Den Befund trägt slice-656 | Entfallener Nachweis sperrt die Bindung; `CREATE` läuft, weil die Liste es nicht nennt |
| NN-12 Geheimes Listenfeld | B, `PRV-CT-167` | Feld mit `UNION`, `secret` und `grants`, `UPDATE` genannt, ein Eintrag entfällt: `CAPABILITY_MISSING` ohne Aufruf und genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert | Abgewiesene Änderung eines geheimen Listenfelds bleibt ungemeldet |
| NN-13 Gemischter Auftrag | B, `PRV-CT-167` | Fachdomäne mit `RestoreHold`, `ADD_MEMBER` genannt: Der Entzug ist gesendet und verifiziert, danach `QUARANTINED` | Gemischter Auftrag sendet den Entzug nicht |
| NN-14 Übernahme | B, `PRV-CT-167`, `PRV-CT-177` | Fremdes Objekt, ein zu entfernendes und ein hinzuzufügendes Mitglied in zwei Aufträgen, je eigener Lauf `ADD_MEMBER` genannt und ohne Nachweis: Keiner sendet, auch nicht den Entzug; der an der Reihe ist, geht mit `CAPABILITY_MISSING` nach `QUARANTINED`. Eigene Ressource: slice-659 | Übernahme sendet den nachgewiesenen Teil; Fähigkeit allein am eigenen Auftrag geprüft |
| NN-15 Gemischter Auftrag ohne nachgewiesenen Entzug | B, Zusatz nach `SPEC-677` Nr. 2 e) | `REMOVE_MEMBER` und `ADD_MEMBER` genannt, allein `ADD_MEMBER` inzwischen nachgewiesen: kein Aufruf, `QUARANTINED` mit `CAPABILITY_MISSING` | Erweiterung läuft, obwohl die Liste sie nennt |
| NN-16 Zeitgrenze einer Operation | B, `PRV-CT-167`, eigener Lauf | Allein `PTC-CT-28` fehlt, für `UPDATE`: Die Liste nennt `UPDATE`; ein Auftrag damit endet ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, die übrigen Operationen laufen | Fehlender Fall `PTC-CT-28` wirkt nicht |
| NN-17 Zeitgrenze von `read` | B, `PRV-CT-167`, eigener Lauf | Allein `PTC-CT-28` fehlt, für `read`: Die Liste nennt jede Operation mit `released`; keine sendet, auch kein Entzug | `read` zählt nicht; Entzug ausgenommen |
| NN-18 Nicht anwendbar | B, `PRV-CT-167`, eigener Lauf | `PTC-CT-28` für `UPDATE` ist `notApplicable`, die Angabe der Komposition aus diesem `ConnectorEvidence` gebildet: mit Grund nicht genannt, `UPDATE` läuft; ohne Grund genannt | `notApplicable` ohne Grund zählt als bestanden; mit Grund als fehlend |
| NN-19 Nachweis zu `undeclared` fehlt | B, `PRV-CT-211`, Ohne Nachweis | Allein `PTC-CT-31` fehlt, Klasse mit `fullyManaged`: Die Liste nennt nichts, die Freigabe gelingt, jede Operation läuft | Fehlender `PTC-CT-31` zählt wie der Fall einer Operation |
| NN-20 Leserecht ohne Nachweis | B, `PRV-CT-220`, Ohne Nachweis, eigener Lauf | `PTC-CT-36` fehlt allein für k1; der Connector meldet dort `FOUND` und `ABSENT`. Die Vorlage nennt jede Operation von k1 mit `released`. Kein Auftrag von k1 sendet etwas, auch kein Entzug, und keiner ist `VERIFIED`, auch wenn das Gelesene dem Sollzustand entspricht. Aufträge von k2 werden `VERIFIED` | Fehlender Nachweis bleibt ohne Folge; Entzug ausgenommen; Auftrag ohne Unterschied wird `VERIFIED`; k2 ist ebenso gesperrt |
| NN-21 Lesen ohne Nachweis | B, `PRV-CT-220`, Ohne Nachweis; Code als Zusatz nach `SPEC-678` Nr. 1 | Wie NN-20: Der Bestandslauf der Bindung ist `INCOMPLETE`; jedes Ergebnis zu k1 zählt als `UNREADABLE` mit `CAPABILITY_MISSING`, auch das eines Vorab-Abgleichs | Seite von k1 zählt als gelesen und der Lauf endet `COMPLETE`; allein die Seite, nicht `read`, gilt als nicht lesbar |
| NN-22 Leserecht nicht anwendbar | B, Zusatz nach `SPEC-678` Nr. 1 | Je eigener Lauf, die Angabe der Komposition je aus dem `ConnectorEvidence` gebildet, eine Zeile von `PTC-CT-36` mit Grund `notApplicable`, ohne Grund und nicht bestanden: mit Grund laufen Lesen und Schreiben von k1, sonst wie NN-20 | `notApplicable` mit Grund zählt als fehlend; ohne Grund oder nicht bestandene Zeile zählt als bestanden |

**Satz zur Zeitgrenze** (`SPEC-678` Nr. 1, „Nachweis der Zeitgrenze“; `SEC-539`): Ohne bestandenen Fall für die
Operation gilt sie als nicht nachgewiesen (NN-16), ohne den für `read` jede (NN-17); `notApplicable` zählt allein mit
Grund als bestanden (NN-18). Die Ausnahme für `iam` trägt slice-660 (U-66). Die Beispiel-Connectoren der Bestandsfälle
führen den Nachweis ab diesem Slice, sonst sendet keiner.

**Satz zum Leserecht** (`SPEC-678` Nr. 1, „Belegtes Leserecht“;
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md), Fitness Function „Fehlender Nachweis ohne Folge“ in
`make contract-test`): Ohne bestandenen `PTC-CT-36` gilt jede Operation der Klasse als nicht nachgewiesen (NN-20) und
jedes Lesen als nicht lesbar (NN-21); welche Zeile zählt, sagt NN-22. Die Ausnahme für `iam` trägt slice-660 (U-66).

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Nachweis der Operation | besteht · fehlt · entfällt vor · nach der Freigabe · kommt vor · nach der Freigabe hinzu |
| Fehlender Fall | Fall der Operation · `PTC-CT-28` der Operation · `PTC-CT-28` von `read` · `PTC-CT-31` · `PTC-CT-36` der Klasse; bestanden · fehlt · `notApplicable` mit · ohne Grund |
| Operation | erweiternd · neutral · einschränkend · gemischt · Übernahme; mit · ohne `released`; im Deskriptor · nicht |
| Nennung | in der Liste · nicht; Klasse zugleich in `unguardedClasses` · nicht |
| Fassung | erste Vorlage · neue neben geltender |
| Auftrag beim Eintreffen des Nachweises | liegt in `QUARANTINED` · entsteht danach |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat NN-1 bis NN-22 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. NN-20 bis NN-22 sind noch ungeprüft.

**Start** (`next` → `in-progress`):
[slice-683](slice-683-anfangsgeheimnis-bei-der-anlage.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Freigabe und Ausführung gehen nicht in einem Review
  durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- `CAPABILITY_MISSING` nennt nicht, welcher Vertragsfall fehlt. Die Dokumentation verweist auf den Nachweis des
  Connectors. — **Ausgang:** bei der Closure.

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

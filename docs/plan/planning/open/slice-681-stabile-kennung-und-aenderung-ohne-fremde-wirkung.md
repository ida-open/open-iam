# Slice slice-681: Stabile Kennung und Änderung ohne fremde Wirkung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), h), i) ·
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Nachweis am Connector) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Beleg des Leserechts) ·
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) (Teile: slice-663)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-677` Nr. 2 e) · `SPEC-675` Nr. 4 a) · `SPEC-681` ·
`SPEC-682` (`PTC-CT-23`, `PTC-CT-24`, `PTC-CT-31`, `PTC-CT-36`) · `SPEC-057` (`SEC-540`, Teil „nie `ABSENT`, keine
kürzere Menge, kein vollständiger Bestand“) · `SPEC-113` (`THR-519`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Änderung lässt alles stehen, was sie nicht nennt, und trifft nie ein Objekt, das inzwischen unter
demselben Namen neu entstanden ist. Operationen ohne diesen Nachweis sendet die Bibliothek nicht. Ein Connector sagt
außerdem, ob ein Objekt Inhalte trägt, die seine Klasse nicht deklariert. Verschweigt das Ziel etwas, meldet er das
Lesen als nicht lesbar, nie als fehlend.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) angelegt. Die Typen und `PTC-CT-22` liegen in slice-824;
beide übrigen Fälle hätten ihn wieder zu groß gemacht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Typen und die Anlage ohne Wirkung auf Vorhandenes (`PTC-CT-22`) —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Was die Bibliothek aus `undeclared` macht: Vorlage —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md); Lesesicht, auch ohne Nachweis —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md); Freigabe und Operationen
  ohne Nachweis — [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-19).
- Folgen eines nicht lesbaren Ergebnisses in der Bibliothek (`PRV-CT-220`) — Bestandslauf
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-32), Übernahme
  [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) (EA-39), Entzug und Löschen
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), Bestätigung der Abwesenheit
  [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md) (AB-10), Stilllegung
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-27); Folge eines fehlenden `PTC-CT-36` —
  [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-20 bis NN-22).
- Teile einer Ressource und Leserecht (`PTC-CT-14` (a) bis (d), Angabe der Teile aus `PTC-CT-36` (e)) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) (TL-1 bis TL-8); bis dahin umfasst jede Bindung
  das ganze Ziel.
- Einordnung eines Objekts mit anderer Kennung als mehrdeutig, `adopt` mit `targetIdentity` und sein Nachweis
  (`PRV-CT-162`) — [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md). Bis dahin ist
  `adopt` abgewiesen („Übernahme bis slice-673“ aus slice-541).
- Neues Objekt nach verspäteter Anlage (`PRV-CT-161`) —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) und
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md),
  Teilfälle auch [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md) (A-19) und
  [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (N-16). Bis dahin gilt „Unbekannter Ausgang“
  aus slice-839.
- Beleg eines ersetzten Objekts aufgeben — [slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-66): Dort gelten diese Nachweise
  nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bibliothek:** Nachweis je Operation und Weitergabe der Kennung; K-1 bis K-4 sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag:** `PTC-CT-23`, `PTC-CT-24`, `PTC-CT-31` und `PTC-CT-36`; K-5 bis K-25 sind grün, ihre
      Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt, was eine Änderung nicht berühren darf, was als
      stabile Kennung zählt, wann `targetIdentity` zu vergleichen ist, was der Nachweis nennt, was als nicht
      deklarierter Inhalt zählt und dass jede Ausnahme davon in der Beschreibung des Connectors mit Grund steht. Sie
      nennt die drei Wege, das Leserecht zu belegen, dass der Beleg für jedes Lesen neu gilt, was ohne Beleg zu melden
      ist, und die Grenze: Ein Recht, das zwischen zwei Abfragen entzogen und wieder erteilt wird, bleibt unbemerkt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839 und 840 bleiben grün, auch G-1 bis G-4 und „Anlage nur mit Nachweis“; ihre
      Umsetzungen führen dafür auch `PTC-CT-23` und `PTC-CT-24` als bestanden. Den Übergangsfall „Stabile Kennung bis
      slice-681“ ersetzen K-1 bis K-3; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`). Aus „Übrige Nachweise bis zu ihrem
      Slice“ (slice-839) entfällt hier der Teil zu `PTC-CT-36`, soweit ein Fall dieses Slice ihn verlangt.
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

Das Port-Modul `blf-provisioning-api` mit `TargetConnector` und den Connector-Vertrag legt
[slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) an, die übrigen Pfade in
`blf-provisioning` und `blf-provisioning-api`
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Nachweis je Operation, `targetIdentity` aus dem Vorab-Abgleich |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | K-1 bis K-4 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-23`, `PTC-CT-24`, `PTC-CT-31`, `PTC-CT-36`; das Journal des Ziels nennt die übertragenen Felder; das Ziel verschweigt je Leserecht des Kontos Feld, Mitglied, Objekt und Regel |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`; der Fake-Connector trägt je Mutation den Fehler.

**Bibliothek** (`SPEC-678` Nr. 1; Zusätze ohne eigene Fallkennung):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| K-1 Nachweis für `CREATE` | B, Zusatz nach `SPEC-678` Nr. 1 | Je eigener Lauf fehlt `PTC-CT-22` und `PTC-CT-24`: `CREATE` endet ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`; mit beiden läuft es | `CREATE` allein mit `PTC-CT-22` gesendet; allein mit `PTC-CT-24` gesendet |
| K-2 Nachweis für andere Operationen | B, Zusatz nach `SPEC-678` Nr. 1 | Je Operation außer `CREATE` und `DELETE` ohne `PTC-CT-23`: `CAPABILITY_MISSING` ohne Aufruf; `CREATE` läuft | Fehlender Nachweis für das Ändern sperrt auch die Anlage; `UPDATE` ohne Nachweis gesendet |
| K-3 Kennung am Aufruf | B, Zusatz nach `SPEC-678` Nr. 1 | Je Operation außer `CREATE`, auch bei zwei Aufrufen eines Auftrags: `targetIdentity` ist die zuletzt im Vorab-Abgleich gelesene Kennung; bei `CREATE` leer | Kennung aus dem Eigentumsbeleg statt aus dem letzten Lesen; leer bei `REMOVE_MEMBER` |
| K-4 Ersatz vor dem Schreiben | B, Zusatz nach `SPEC-678` Nr. 1 | Das Objekt wird nach dem Vorab-Abgleich ersetzt: Der Connector antwortet `REJECTED` mit `OWNERSHIP_MISSING`, der Auftrag endet `QUARANTINED`, das neue Objekt ist unverändert | `REJECTED` führt zu einem zweiten Aufruf mit der neuen Kennung |

**Connector-Vertrag** (`SPEC-678` Nr. 1 und Nr. 2), je Klasse:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| K-5 Fremder Inhalt bleibt | C, `PTC-CT-23` | Je beschriebener Operation außer `CREATE` und `DELETE` und je Operation einer Übernahme, je mit einer Änderung des Tests vor dem Lesen und zwischen Lesen und Schreiben: Das zuletzt gesetzte Anmeldegeheimnis gilt, geprüft durch Anmelden, der nicht geführte Inhalt steht, oder `RETRYABLE` ohne Wirkung | Schreibt das ganze Objekt ohne Passwort; schreibt den gelesenen Hash ohne Bedingung zurück |
| K-6 Hash bleibt draußen | C, `PTC-CT-23` | Das Ziel liefert beim Lesen einen Hash: Er steht in keinem `FOUND`, `InventoryItem`, Log, Fehler oder Audit | Hash steht im Leseergebnis |
| K-7 Nicht beobachtbarer Inhalt | C, `PTC-CT-23` | Der Nachweis nennt geprüfte und nicht beobachtbare Inhalte; für diese zeigt das Journal allein die genannten Felder im Aufruf | Nachweis nennt nicht, was er nicht beobachten konnte; Aufruf überträgt ein weiteres Feld |
| K-8 Kennung wechselt mit dem Objekt | C, `PTC-CT-24` | Der Test löscht und legt das Objekt mit gleichem Inhalt neu an: vorher nicht leer, danach eine andere oder keine Kennung; nach einem `UPDATE` ohne Ersatz dieselbe. `list` zeigt sie vor und nach dem Ersatz ebenso wie `read`. Verweigert das Ziel den Namen, nennt der Nachweis das als Grund | Gibt den wieder vergebbaren Namen als Kennung aus; die Kennung wechselt bei jedem `UPDATE`; `identityField` ist immer leer; Kennung mit ungefragten Angaben verworfen; `list` lässt die Kennung weg |
| K-9 Kennung aus der Anlage | C, `PTC-CT-24` | Trägt ein Wert der Anlage die Kennung, legt der Connector das erste Objekt an; der Nachweis nennt, was sie trägt | Nachweis verschweigt, dass ein Wert der Anlage die Kennung trägt |
| K-10 Ersatz vor `apply` | C, `PTC-CT-24` | Je Operation außer `CREATE`, auch `DELETE`: `REJECTED` mit `OWNERSHIP_MISSING`, kein schreibender Zielaufruf, das neue Objekt unverändert | `targetIdentity` nicht beachtet; allein bei `DELETE` nicht beachtet; schlägt die Kennung selbst nach und schreibt an die gefundene |
| K-11 Ersatz unmittelbar vor dem Zielaufruf | C, `PTC-CT-24` | Ziel nimmt die Kennung als Adresse oder Bedingung an: ebenso `REJECTED`, das neue Objekt unverändert | Schreibt über den Namen, obwohl das Ziel die Kennung annimmt |
| K-12 Nicht deklarierter Inhalt | C, `PTC-CT-31` | Je Klasse, für die der Connector `NONE` nennt, und je Art von Inhalt, die das Ziel an einem solchen Objekt kennt: direkt nach eigener Anlage `NONE`, nach dem Setzen `PRESENT`, nach dem Entfernen `NONE`. Eigener Lauf mit einer Klasse ohne ein änderbares Feld des Deskriptors: mit dem Standardwert `NONE`, mit einem anderen Wert `PRESENT` | Standardwert gilt als `PRESENT`; vom Connector gelesenes, nicht deklariertes Feld gilt als `NONE` |
| K-13 Unbekannt und ohne Leserecht | C, `PTC-CT-31` | Ein Inhalt, den der Connector nicht kennt, vom Ziel oder aus einem Mitschnitt: `PRESENT`. Konto ohne Leserecht allein auf einen nicht deklarierten Teil des Objekts, je eigener Lauf abgewiesen und verschwiegen: Ergebnis `FOUND`, `UNDETERMINED`, nie `NONE` | Connector nennt für Unbekanntes `NONE`; fehlendes Leserecht ergibt `NONE`, je abgewiesen und verschwiegen; es macht das ganze Ergebnis `UNREADABLE` |
| K-14 Ausnahmen | C, `PTC-CT-31` | Jede genannte Ausnahme: `NONE`; ein zusätzliches Anmeldegeheimnis, soweit das Ziel es zulässt: `PRESENT`. Der Nachweis nennt die geprüften Arten und die Ausnahmen mit Grund | Zusätzliches Anmeldegeheimnis gilt als Ausnahme; Ausnahme ohne Grund im Nachweis |
| K-15 `list` und Namen | C, `PTC-CT-31` | `list` nennt je Objekt dasselbe wie `read`; Name und Wert des Inhalts stehen in keinem Ergebnis, Log, Fehler oder Audit | `list` nennt stets `NONE`; Name des Felds im Log |
| K-16 Verschwiegener Inhalt | C, `PTC-CT-36` (a), (b), (e) | Dem Konto fehlt, je eigener Lauf, das Leserecht auf ein deklariertes Feld, ein Mitglied und die Angabe zu Kennung, Eigentum und Aktivsein (Teile: slice-663); das Ziel lässt sie ohne Fehler weg: `read` und `list` sind `UNREADABLE` | `FOUND` ohne das Feld; ohne das Mitglied; ohne die Angabe (je eine); `list` nennt den Eintrag ohne den Inhalt |
| K-17 Verschwiegenes Objekt | C, `PTC-CT-36` (c) | Das Ziel verschweigt das bestehende Objekt: `UNREADABLE`, nie `ABSENT` | `ABSENT` für ein verschwiegenes Objekt |
| K-18 Weiteres Objekt der Klasse | C, `PTC-CT-36` (d) | Das Ziel verschweigt ein anderes Objekt derselben Klasse: `read` der übrigen gelingt; `list` nennt die gezeigten, `complete` ist auf der letzten Seite falsch, oder die Seite ist `UNREADABLE` | `complete` wahr trotz verschwiegenem Objekt; `read` eines gezeigten Objekts scheitert |
| K-19 Eigene Rechte | C, `PTC-CT-36` (f) | Connector mit Abfrage der Rechte, je eigener Lauf: Das Konto darf seine Rechte nicht lesen; das Ziel verschweigt ihm eine einzelne Regel: `UNREADABLE` | Nicht lesbare Rechte gelten als erlaubt; fehlende Regel gilt als erlaubt |
| K-20 Entzug in der Session | C, `PTC-CT-36` (g) | Das Recht entfällt zwischen zwei Aufrufen derselben Session, je über die Regel und über die Zuordnung des Kontos zu seiner Rolle, auch bei bestehender Verbindung: das zweite Lesen ist `UNREADABLE` | Beleg je Session gemerkt; Zuordnung zur Rolle nicht gelesen |
| K-21 Entzug während des Lesens | C, `PTC-CT-36` (h) | Das Recht entfällt zwischen Beleg und Lesen und, eigener Lauf, zwischen Lesen und Ende des Belegs: nie ein Ergebnis, dem der Inhalt fehlt. Bei Abfrage davor und danach `UNREADABLE` | Rechte allein vor dem Lesen abgefragt; allein danach |
| K-22 Schreiben ohne Leserecht | C, `PTC-CT-36` (i) | `REMOVE_MEMBER`, Entfernen eines Feldwerts und `DELETE` nach dem Entzug des Rechts, je an einem Ziel mit gezieltem Entfernen und mit ganzer Liste: `REJECTED` oder `RETRYABLE`, nie `APPLIED`; kein Schreibaufruf mit einer Liste ohne das Verschwiegene. Als Zusatz nach `SPEC-678` Nr. 1: Gezieltes Entfernen ist gesendet, weil die Bindung das ganze Ziel umfasst und keine Teile zu bestimmen sind | Ganze Liste ohne das verschwiegene Mitglied geschrieben; `APPLIED` gemeldet; gezieltes Entfernen nicht gesendet |
| K-23 Gegenprobe | C, `PTC-CT-36`, Gegenprobe | Volles Leserecht: `FOUND` mit jedem deklarierten Inhalt, auch mit einem Feld auf dem Standardwert des Ziels; fehlendes Objekt `ABSENT`; `complete` wahr | Connector meldet immer `UNREADABLE`; Standardwert gilt als verschwiegen |
| K-24 Weg des Belegs | C, `PTC-CT-36` (a) und Nachweis; Wege als Zusatz nach `SPEC-678` Nr. 1 | Je eigener Lauf mit Zusage des Ziels, Abfrage der Rechte und ohne Beschränkung unterhalb des Zugangs; der Nachweis nennt den Weg. Weist das Ziel fehlende Rechte am Objekt ab, verschweigt aber ein Feld: `UNREADABLE`. Schaltet der Test eine abschaltbare Beschränkung zwischen zwei Lesungen ein: das zweite ist `UNREADABLE` | Zusage für das Objekt gilt auch für das Feld; abschaltbare Beschränkung allein beim ersten Lesen geprüft; Nachweis ohne Weg |
| K-25 Code und Grund | C, Zusatz nach `SPEC-678` Nr. 1 | Fehlender Beleg: `CONNECTOR_PERMANENT_FAILURE` mit einem Grund aus `reasonCodes`; verschiedene Antworten davor und danach: `CONNECTOR_RETRYABLE`. In `apply` ebenso, `REJECTED` bzw. `RETRYABLE` | Grund fehlt; verschiedene Antworten gelten als dauerhafter Fehler, je beim Lesen und in `apply` |

**Sätze zum Leserecht** (`SPEC-678` Nr. 1, „Belegtes Leserecht“;
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md)):

| Aussage | Zelle oder Ausnahme mit Grund |
|---|---|
| Was belegt sein muss, für `ABSENT`, `FOUND`, jeden Eintrag einer Seite und `complete` | K-16 bis K-18 |
| Drei Wege und ihre Bedingungen | K-24; Regel nicht erkennbar verschwiegen: K-19; selber Lesestand oder davor und danach: K-21 |
| Kein Beleg über das eine Lesen hinaus; Lesen in `apply` | K-20; K-22 |
| Ergebnis, Code und Grund ohne Beleg; Schreiben | K-25; K-22 |
| Fehlt er allein für nicht Deklariertes | K-13 |
| Ohne bestandenen Fall; `notApplicable` | [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-20 bis NN-22); allgemeine Regel: Dokumentation in [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) |
| Ob ein Grund zutrifft; Entzug und Rückgabe zwischen zwei Abfragen | Ausnahme: Das eine prüft, wer den Nachweis führt; das andere ist eine genannte Grenze und nicht zu erkennen. Beides steht in der Dokumentation |
| `iam` ausgenommen | [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-66) |
| Fitness Function [ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md), `PTC-CT-36` in `make contract-test` | (a), (b): K-16 · (c): K-17 · (d): K-18 · (f): K-19 · (g): K-20 · (h): K-21 · (i): K-22; `PRV-CT-220`: [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-32), [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-20, NN-21) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Nachweis je Klasse | `PTC-CT-22` · `PTC-CT-23` · `PTC-CT-24`; je bestanden · fehlt |
| Operation | `CREATE` · jede andere außer `DELETE` · `DELETE` · Operation einer Übernahme |
| Objekt beim Schreiben | dasselbe · ersetzt vor `apply` · ersetzt unmittelbar vor dem Zielaufruf · geändert zwischen Lesen und Schreiben |
| Träger der Kennung | vom Ziel vergeben · Name ohne Wiedervergabe · Wert der Anlage · keiner |
| Ziel nimmt die Kennung an | als Adresse oder Bedingung · nicht |
| Inhalt außerhalb der Klasse | beobachtbar · nicht beobachtbar |
| Nicht deklarierter Inhalt | keiner · bekannte Art · unbekannt · genannte Ausnahme · zusätzliches Anmeldegeheimnis; Feld des Deskriptors mit Standardwert · anderem Wert; Objekt ganz · teilweise lesbar |
| Leserecht des Kontos | voll · fehlt für Feld · Mitglied · Objekt · weiteres Objekt · Angabe · nicht Deklariertes · eigene Rechte · eine Regel; von Anfang an · zwischen zwei Aufrufen · während des Lesens |
| Weg des Belegs | Zusage des Ziels · Abfrage der Rechte · keine Beschränkung, abschaltbar · nicht; keiner |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat K-1 bis K-25 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. K-13 in der geänderten Form und K-16 bis K-25 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md)
liegt in `done/`, und mit ihm slice-541 und slice-839. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`. Der
Nutzer hat den Bau am 2027-01-01 freigegeben (erfüllt).

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) (Teile
und Leserecht) und vorher schon [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bibliothek und Connector-Vertrag gehen nicht in einem
  Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten. Wird allein der Connector-Vertrag zu groß,
  bilden K-16 bis K-25 einen eigenen Slice direkt danach, in `done/` vor slice-663, der auf dem Beleg aufbaut.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- `PTC-CT-24` belegt den Vergleich vor `apply`. Nimmt ein Ziel die Kennung weder als Adresse noch als Bedingung an,
  bleibt das Fenster zwischen dem Lesen des Connectors und dem Zielaufruf offen; die Connector-Dokumentation nennt es.
  — **Ausgang:** bei der Closure.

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

# Slice slice-669: Werte eines Auftrags je Versuch in der Bibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), i),
Negative · [ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Zähler, `REJECTED`)

**Berührte Spec-Stellen:** `SPEC-677` Nr. 3 f), Nr. 4, Nr. 8 und Nr. 9 b) · `SPEC-674` Nr. 3 f) · `SPEC-681` ·
`SPEC-682` (`PRV-CT-142`, `PRV-CT-143`, `PTC-CT-19`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Braucht ein Auftrag Werte, die erst beim Versuch bereitstehen, wirken seine Entzüge sofort. Neue Rechte und
`VERIFIED` warten, bis die Fachdomäne die Werte geliefert hat.

**Herkunft:** [ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md), vom Operator am 2026-12-23 angenommen.
Vertrag und Felder am Auftrag legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an. Das Verhalten steht hier und
nicht dort, weil es einen eigenen Ablauf mit rund zwanzig Zellen hat und
[slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) voraussetzt: `unguardedClasses` und das Warten
einer Bindung nach einem Restore entstehen erst dort.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung für `iam` — [slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) ohne und
  [slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md) mit Ausfall.
- Teilfall „Zugang gewechselt“ aus `PRV-CT-143` —
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), der den Wechsel baut.
- Teilfall „`HELD` nach Nr. 6“ aus `PRV-CT-143` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md),
  das die Sperre der Bindung baut.
- Grund, Wartezeit und Folge je Ergebnis eines Zielaufrufs (`SPEC-677` Nr. 9) —
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ablauf je Versuch:** Reihenfolge, Zurückhalten, behaltener Wert und Ende der Übernahme; W-1 bis W-11 sind grün,
      ihre Mutationen rot.
- [ ] **Ausgang ohne Werte:** Zustand, Zähler und Codes je Ergebnis; W-12 bis W-19 und W-21 sind grün, ihre Mutationen
      rot.
- [ ] **Connector-Vertrag und Dokumentation:** `PTC-CT-19` aus slice-824 läuft weiter (W-20), und die
      Anwenderdokumentation nennt, wann eine
      Fachdomäne `AttemptValues` umsetzt, was sie je Ergebnis meldet und was mit den Entzügen geschieht.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682,
      691, 695, 667 und 663 bleiben grün. Den Übergangsfall „Werte je Versuch bis slice-669“ ersetzen `PRV-CT-142` und
      `PRV-CT-143`; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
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
| `blf/core/blf-provisioning/` | update | Ablauf nach `SPEC-677` Nr. 8 im Worker, Bindung einer Umsetzung je Fachdomäne |
| `blf/ports/blf-provisioning-api/` | update | nur Beschreibung; die Typen des Connectors stehen seit slice-824, der Vertrag der Fachdomäne seit slice-541 |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-142` und `PRV-CT-143` ohne „Zugang gewechselt“ (slice-657) und „`HELD` nach Nr. 6“ (slice-658) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | keine Änderung erwartet | `PTC-CT-19` und das Feld des Fake-Connectors, dessen Wert er nicht ohne Nachfolger entfernt, kommen mit slice-824 |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/eigenen-adapter-schreiben.md` | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| W-1 Gemischter Auftrag | B, `PRV-CT-142` | `READY` mit `added`: Das Journal zeigt `prepareRestricting`, Lesen, Entzug, Lesen, `prepareComplete`, Lesen, Schreiben, Lesen, `release`; `VERIFIED`. Ohne Entzug folgt nach `prepareComplete` genau ein Lesen vor dem Schreiben | `prepareComplete` vor den Entzügen; trotz `added` ohne erneutes Lesen verglichen; zweites Lesen bei `added` ohne Entzug |
| W-2 Allein Entzug | B, `PRV-CT-142` | Gesendet und gelesen; ohne `READY` nie `VERIFIED`, auch nicht nach Übernahme aus `RECONCILING` | `VERIFIED` ohne `prepareComplete`; dasselbe aus `RECONCILING` |
| W-3 Anlage ohne `READY` | B, `PRV-CT-142` | Kein Zielaufruf, auch kein lesender | Ziel vor `prepareComplete` gelesen, obwohl kein Entzug in Betracht kommt |
| W-4 Zurückgehaltene Entzüge | B, `PRV-CT-142` | `withheld`, danach `READY`: Allein die übrigen Entzüge werden gesendet; bestätigt das Lesen den Auftrag nach Nr. 4, `VERIFIED` | Trotz `withheld` neues Recht geschrieben; `HELD` trotz `withheld` |
| W-5 Sperre nach Restore | B, `PRV-CT-142` | Mit und ohne Entzug `HELD` ohne `prepareComplete`; mit `withheld` nicht `HELD` | `prepareComplete` unter der Sperre gerufen |
| W-6 Klasse in `unguardedClasses` | B, `PRV-CT-142` | Entzug gesendet, danach `QUARANTINED` mit `CAPABILITY_MISSING` ohne `prepareComplete` | `prepareComplete` bei `unguardedClasses` gerufen |
| W-7 Wert nur mit Nachfolger entfernbar | B, `PRV-CT-142` | Entfernen des Werts `REJECTED`, Entzug des Mitglieds bestätigt, `prepareComplete`, dann zuerst der Wert ersetzt, dann das neue Mitglied, `VERIFIED`. Ersetzen abgewiesen: kein neues Mitglied, `QUARANTINED`. Unter der Sperre und bei `CAPABILITY_MISSING` bleibt der Wert | Behaltener Wert hält `prepareComplete` auf; neues Recht vor dem Ersetzen; neues Recht trotz abgewiesenem Ersetzen |
| W-8 Kein behaltener Wert | B, `PRV-CT-142` | Ohne verlangten Nachfolger: `QUARANTINED` ohne `prepareComplete`. Feld mit a und b, verlangt b und c, Entfernen von a abgewiesen: `QUARANTINED`, c nie gesendet | Abgewiesenes Entfernen ohne verlangten Nachfolger gilt als behaltener Wert; ebenso das eines von mehreren Werten |
| W-9 Angenommen, nicht wirksam | B, `PRV-CT-142` | Entfernen `APPLIED`, `RETRYABLE` bzw. `UNKNOWN`, der Wert wird weiter gezeigt: offen, kein `prepareComplete` | Angenommenes, nicht wirksames Entfernen gilt als behaltener Wert |
| W-10 Ende der Übernahme | B, `PRV-CT-142` | `release` je Übernahme genau einmal, auch nach Ausnahme und Lease-Verlust; die zweite Übernahme trägt eine neue `attemptId` | `release` nach einer Ausnahme ausgelassen; `attemptId` wiederverwendet |
| W-11 Kein Klartext | B, `PRV-CT-142` | Ein synthetischer Klartext, auch im Text einer Ausnahme, steht in keiner Tabelle, keinem Audit-Ereignis, Log, Fehler, Trace und Metrikwert | Text der Ausnahme protokolliert |
| W-12 Ergebnis und Entzug | B, `PRV-CT-143` | `UNAVAILABLE`, `UNDECIDED`, `REFUSED` und Ausnahme, je ohne und mit gesendetem Entzug (acht Läufe): Zustand, `attempts`, `readRetries`, `code` und `reasonCode` nach `SPEC-677` Nr. 8 d). „Gesendet“ heißt mit `PROCEED`: Meldet der Connector für den Entzug `APPLIED` ohne `PROCEED` und fehlt der Inhalt unter gleichem Zugang, zählt der Lauf wie ohne Entzug | `UNDECIDED` erhöht einen Zähler; `UNAVAILABLE` erhöht keinen; `UNAVAILABLE` nach einem Entzug erhöht auch `readRetries`; `REFUSED` wird wiederholt; `reasonCode` geht verloren; `APPLIED` ohne `PROCEED` zählt als Schreibaufruf |
| W-13 Dauerhaft nicht verfügbar | B, `PRV-CT-143` | Nach der Höchstzahl `QUARANTINED` mit `RETRIES_EXHAUSTED`; `reasonCode` ist der `code` des letzten Versuchs, auch wenn dieser selbst einen Grund nannte | `RETRIES_EXHAUSTED` ohne den `code` des letzten Versuchs |
| W-14 Lange unentschieden | B, `PRV-CT-143` | `UNDECIDED` öfter als beide Höchstzahlen zusammen: weiter `RETRYABLE`, danach `READY`: `VERIFIED` | Höchstzahl der Übernahmen statt der Zähler |
| W-15 Ausnahme | B, `PRV-CT-143` | `CONNECTOR_RETRYABLE`; aus `prepareRestricting` ohne Zielaufruf | Ausnahme ohne `code`; Zielaufruf nach einer Ausnahme aus `prepareRestricting` |
| W-16 Offener Aufruf eines anderen Auftrags | B, `PRV-CT-143` | Entzug durch Lesen gezeigt, `prepareComplete` würde `REFUSED` bzw. `UNAVAILABLE` liefern: `RECONCILING`, nicht gerufen, kein Zähler steigt; wirkt der Aufruf verspätet, wird der Entzug erneut gesendet; nach der Frist Ausgang nach Nr. 8 d) | Offener Aufruf bleibt unbeachtet, bei `REFUSED` und bei `UNAVAILABLE`; Warten erhöht einen Zähler |
| W-17 Entzug mit unbekanntem Ausgang | B, `PRV-CT-143` | Ergebnis `UNKNOWN` und Ausnahme aus `apply` nach `PROCEED`: je `RECONCILING`, ein Versuch, kein `prepareComplete` | `prepareComplete` nach unbekanntem Ausgang gerufen |
| W-18 Bindung wartet nach einem Restore | B, `PRV-CT-143` | Entzug gesendet und durch Lesen gezeigt, `prepareComplete` würde `REFUSED` liefern: `RECONCILING`, nicht gerufen; nach dem Ende des Wartens Ausgang nach Nr. 8 d) | `prepareComplete` trotz wartender Bindung |
| W-19 Ohne `AttemptValues` | B, `PRV-CT-143` | Ablauf und Zahl der Zielaufrufe wie ohne Nr. 8 | Zusätzliches Lesen auch ohne Umsetzung |
| W-20 Behaltener Wert am Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-19` | Entfernen beider Inhalte in einer Operation und in zweien: Der andere fehlt, der Wert steht unverändert, `REJECTED`; nach dem Ersetzen `APPLIED`, allein der neue Wert | Behaltener Wert als `APPLIED` gemeldet; der andere Entzug deshalb nicht gesendet |
| W-21 Zurückgehalten und nicht bestätigt | B, `PRV-CT-142`, Zusatz nach `SPEC-677` Nr. 8 b) | `withheld`, danach `READY`; das Lesen bestätigt den Auftrag nicht: Er endet wie bei `UNAVAILABLE` mit dem Grund aus `withheld` | Auftrag endet `VERIFIED`; Grund geht verloren |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Antwort von `prepareRestricting` | alle Entzüge · ein Teil zurückgehalten · Ausnahme |
| Antwort von `prepareComplete` | `READY` · `READY` mit `added` · `UNAVAILABLE` · `UNDECIDED` · `REFUSED` · Ausnahme · nicht gerufen |
| Auftrag | Entzug allein · neben neuem Recht · neues Recht allein · Anlage |
| Entzug | keiner · durch Lesen bestätigt · unbekannt · angenommen, weiter gezeigt · abgewiesen · Wert behalten |
| Grund des Wartens | keiner · Sperre nach Restore · Klasse in `unguardedClasses` · offener Aufruf · Bindung wartet nach Restore |
| Zähler | darunter · letzter zulässiger Versuch · letzte zulässige lesende Wiederholung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat W-1 bis W-21 gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) und
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ablauf und Ausgang gehen nicht zusammen in
  einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Der Ablauf liest das Ziel bis zu viermal je Versuch. Die Wirkung auf die Last eines Ziels ist nicht gemessen. —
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

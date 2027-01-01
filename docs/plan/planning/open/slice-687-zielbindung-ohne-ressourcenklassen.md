# Slice slice-687: Zielbindung ohne Ressourcenklassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c),
Negative (überlappende Bindungen) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0198](../../adr/0198-zielbindung-ohne-ressourcenklassen.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3, Nr. 5 a), b), f) und Nr. 7 a) · `SPEC-677` Nr. 2 a) · `SPEC-679` Nr. 1 und
Nr. 3 · `SPEC-680` · `ARC-223` · `SPEC-682` (`PRV-CT-180`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne belegt einen Bereich, den sie ohne die Bibliothek nutzt, mit einer Zielbindung ohne Klassen.
Jede Überschneidung fällt damit auf, über Mandanten, Fachdomänen und die Ziele von `iam` hinweg.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0198](../../adr/0198-zielbindung-ohne-ressourcenklassen.md) angelegt. Er ist der letzte: Sein Fall braucht
Verzeichnis und Teile (slice-667, 663), Ziele von `iam` (660), Lesesicht (656), `reasons` (658) sowie Stilllegung und
entfallenden Teil (659). Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Leere `connectorId` und `connectorVersion` als Form des Typs —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Einhalten der Nutzungsregeln durch die Fachdomäne: Die Bibliothek ruft das Ziel nicht auf und prüft es nicht
  ([ADR-0198](../../adr/0198-zielbindung-ohne-ressourcenklassen.md)); die Dokumentation nennt die Pflichten.
- Ablösung zwischen einer Bindung mit und einer ohne Klassen — nicht vorgesehen; hier allein die Abweisung.
- `iam` legt keine Bindung ohne Klassen vor; hier allein die Überschneidung mit seinen Zielen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bindung und Überschneidung:** Vorlage, Freigabe, Verzeichnis und Koordination; BK-1 bis BK-8 sind grün, ihre
      Mutationen rot.
- [ ] **Abweisung und Ende:** Kein Betrieb durch die Bibliothek, Restore, Stilllegung und Löschlauf; BK-9 bis BK-15 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt Zweck, Koordination von Anfang an, Nutzung allein in `ACTIVE`,
      die Prüfung nach einem Restore und das Beenden eigener Zugriffe vor Stilllegung oder Aufgabe eines Teils.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün, auch `PRV-CT-110`, `PRV-CT-135`, `PRV-CT-137` und U-11. Den
      Übergangsfall „Bindung ohne Klassen bis slice-687“ aus slice-541 ersetzen BK-1 und BK-10; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Zweig ohne Klassen in Vorlage, Freigabe, `checkBindings`, `applyRestore`, Lesesicht, Logeintrag zur Zuordnung und Bestandslauf; Spalten der Umsetzung leer allein hier |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-180` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für BK-5 |
| `referenzanwendung/src/durchstich/`, `harness/sensors/durchstich.md` | update | Träger P: `PRV-CT-180` über Mandanten |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss. Träger P sind dieselben Fälle an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded`;
ihn verlangt die Fitness Function der ADR für die Überschneidung über Mandanten. „Belegt“ heißt: `ACTIVE`, ohne Klassen,
mit den Teilen p1 und p2.

**Bindung und Überschneidung** (`SPEC-675` Nr. 3 und Nr. 5):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BK-1 Freigabe ohne Umsetzung | B, `PRV-CT-180` | Keine Umsetzung eingebunden, keine Zuordnung: Vorlage und Freigabe durch eine zweite Person gelingen, `ACTIVE`, `connectorId` und `connectorVersion` leer, je Teil ein Eintrag; `findings` leer, auch nach einer neuen Initialisierung; kein `WARN` zur Zuordnung | Freigabe verlangt auch ohne Klassen eine Umsetzung; `checkBindings` sperrt wegen der Version; kein Eintrag im Verzeichnis |
| BK-2 Gleiche Person | B, `PRV-CT-180` | `FOUR_EYES_VIOLATION` | Personenvergleich entfällt ohne Klassen |
| BK-3 Anderer Mandant | B und P, `PRV-CT-180` | Je eigener Lauf eine Bindung ohne und eine mit Klassen am selben Teil, je in beiden Reihenfolgen: die spätere `BINDING_OVERLAP`; Antwort und Audit nennen die frühere nicht | Zwei Bindungen ohne gemeinsame Klasse gelten als getrennt; Antwort nennt die frühere |
| BK-4 Andere Fachdomäne | B und P, `PRV-CT-180` | Im selben und in einem anderen Mandanten: `BINDING_OVERLAP` | Eine Bindung einer anderen Fachdomäne zählt nicht |
| BK-5 Ziel von `iam` | I, `PRV-CT-180` | Der Betreiber übergibt ein Ziel am selben Teil: allein dieses `BLOCKED` | Bindung ohne Klassen zählt für die Übergabe nicht; sie wird selbst gesperrt |
| BK-6 Nachgewiesene Koordination | B, `PRV-CT-180` | Gleiche `coordinationRef` mit Beleg, selber Mandant, je eigener Lauf für zwei ohne Klassen und für eine ohne und eine mit: beide `ACTIVE` | Ausnahme gilt ohne Klassen nicht; sie gilt allein zwischen zwei ohne Klassen |
| BK-7 Koordination ohne Nachweis | B, `PRV-CT-180` | Gleiche Angabe ohne Beleg des Betreibers und Beleg mit der Angabe an nur einer der beiden: die spätere `BINDING_OVERLAP` | Gleiche `coordinationRef` genügt ohne Beleg |
| BK-8 Gegenprobe | B, `PRV-CT-180` | Bindung mit Klassen ohne Umsetzung: nicht freigegeben | Freigabe verlangt auch mit Klassen keine Umsetzung |

**Abweisung und Ende** (`SPEC-675` Nr. 3, Nr. 5 b) und Nr. 7, `SPEC-679` Nr. 1, `SPEC-680`):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BK-9 Kein Betrieb | B, `PRV-CT-180` | Bedarf, `adopt` und Bestandslauf: `SCHEMA_VALIDATION_FAILED`, kein Auftrag; die fachliche Änderung ist zurückgerollt | Ein Bedarf wird angenommen; `adopt` wird angenommen; Bestandslauf beginnt |
| BK-10 Form | B, `PRV-CT-180`; Prüfwert und Höchstalter als Zusatz nach `SPEC-675` Nr. 3 | Nur eine der beiden Listen leer; `replaces` zu ihr und von ihr; `configurationDigest` bzw. `confirmationMaxAge` gesetzt: je `SCHEMA_VALIDATION_FAILED` | je Angabe: angenommen |
| BK-11 Aufgegebener Teil | B, `PRV-CT-180` | Neue Fassung ohne p2: p2 ist danach für einen anderen Mandanten frei, p1 nicht | Eintrag des aufgegebenen Teils bleibt |
| BK-12 Restore | B, `PRV-CT-180` | Mit Angabe: `ACTIVE`, `findings` leer, `reasons` nennt `RESTORE`; nach der Freigabe der Restore-Sperre ist `reasons` leer | `applyRestore` kennzeichnet die Bindung; `reasons` nennt `RESTORE` nicht |
| BK-13 Stilllegung | B und P, `PRV-CT-180` | Nach `retireBinding` ist der Bereich in einem anderen Mandanten freigebbar | Eintrag bleibt nach der Stilllegung |
| BK-14 Restore vor die Stilllegung | B, `PRV-CT-180` | Mit Angabe: `ACTIVE` mit `RESTORE`; die Stilllegung gelingt unter der Restore-Sperre, der Bereich ist danach frei | Restore-Sperre weist die Stilllegung ab |
| BK-15 Löschlauf | B und P, `PRV-CT-180` | Nach dem Löschlauf des Mandanten ist der Bereich frei | Teilnehmer übergeht Bindungen ohne Klassen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Klassen | beide Listen leer · nur eine · keine |
| Andere Bindung am selben Teil | keine · ohne · mit Klassen · Ziel von `iam`; gleiche · andere Fachdomäne; gleicher · anderer Mandant; früher · später |
| Koordination | keine · gleiche Angabe mit · ohne Beleg · Angabe an nur einer |
| Lebenslauf | vorgelegt · `ACTIVE` · neue Fassung ohne einen Teil · nach Restore · `RETIRED` · Löschlauf |
| Operation an ihr | Bedarf · `adopt` · Bestandslauf · Ablösung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat BK-1 bis BK-15 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor `wave-008-release` die Bibliothek
veröffentlicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Abweisung und Ende gehen mit der Überschneidung nicht
  in einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten. BK-9 und
  BK-10 gehören zum ersten Teil; sonst nähme eine Bindung ohne Klassen Bedarfe an.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Zwei Personen eines Mandanten können einen Bereich ohne Nachweis belegen und so eine andere Freigabe oder ein Ziel von
  `iam` aufhalten. Der Betreiber sieht es in Log und Bericht. — **Ausgang:** bei der Closure.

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

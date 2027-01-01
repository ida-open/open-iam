# Slice slice-698: Belegter Bereich nach einer Stilllegung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), j) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 a) und d), Nr. 7 f) (1) bis (5) · `SPEC-677` Nr. 3 · `SPEC-679` Nr. 2, Nr. 3
und Nr. 4 e) und f) · `SPEC-428` Nr. 1 · `SPEC-357` Nr. 4 · `SPEC-682` (`PRV-CT-203`, zwei Teilfälle aus `PRV-CT-202`) ·
`SPEC-057` (`SEC-538`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Zielbindung lässt sich auch stilllegen, wenn der Ausgang eines Aufrufs unbekannt ist. Ihr Bereich bleibt
belegt, bis dieser Aufruf nicht mehr wirken kann. Ist dafür keine Frist nachgewiesen, geben ihn zwei Personen frei, die
das unabhängig vom Connector festgestellt haben.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) angelegt. Er liegt nach slice-697, der die
Stilllegung ohne ungeklärten Aufruf baut; beides zusammen wäre für ein Review zu groß. Der Operator hat Schnitte als
Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Voraussetzungen, Meldung und Ende ohne ungeklärten Aufruf — [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md).
- Verzeichnis der Bereiche und Sperrzeile — [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md);
  frühere Bereiche von `iam` — [slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md). Hier
  kommen die Nummern und die Einträge anderer Fachdomänen dazu.
- Vergleich von Personen statt Principals — [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md)
  (PV-15).
- Lesen des Ziels nach der Stilllegung — nicht vorgesehen
  ([ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Belegter Bereich:** Stilllegung mit ungeklärtem Aufruf, Frist, Koordination und Freigabenummern; BB-1 bis BB-10
      und BB-18 sind grün, ihre Mutationen rot.
- [ ] **Feststellung und Löschumfang:** Freigabe durch zwei Personen, Ende der Angaben und Restore; BB-11 bis BB-17 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, wie lange der Bereich belegt bleibt, was die beiden Personen
      feststellen und welche Folge ein Irrtum hat.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün, auch die früheren Bereiche von `iam` aus slice-679. Den
      Übergangsfall SR-19 aus slice-697 ersetzen BB-1 und BB-11; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration und des E2E-Laufs | update | `approval_seq` und `abandon_seq` an `blf_installation_prov_area`, `last_seq` an `blf_installation_prov_lock`, `lateEffectsExcluded` an der ersten Bestätigung; Prüfung auf Überschneidung, Abgleich und Arbeitslauf |
| `iam/application/open-iam-provisioning/` | Abgleich | erste Übergabe und Ersatz vergeben bzw. übernehmen `approval_seq`; geändert nur, wenn die Bibliothek das nicht allein leistet |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-203`, zwei Teilfälle aus `PRV-CT-202` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `referenzanwendung/src/durchstich/` | update | Träger P: BB-2, BB-6 bis BB-10, BB-14, BB-15 und BB-18 an PostgreSQL |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | Matrix neu erzeugt; Beschreibung der Läufe an PostgreSQL |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, P derselbe Fall
an PostgreSQL in `make e2e-embedded`, I der Vertragslauf mit `iam`. Die Uhr ist steuerbar. Sagt eine Zelle nichts
anderes, hat ein Aufruf unbekannten Ausgang, `lateEffectBound` ist 1 h, die Umsetzung fehlt, und P1 und P2 haben die
Bindung in Mandant A mit Rest stillgelegt.

**Belegter Bereich** (`SPEC-675` Nr. 7 f) (1), (2) und (4), `SPEC-679` Nr. 3):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BB-1 Ungeklärter Aufruf im Rest | B, `PRV-CT-202` | Umsetzung brauchbar, je eigener Lauf: `RECONCILING` mit Frist: `BINDING_IN_USE`; `RETRYABLE` hinter einem Aufruf ohne Frist, ohne `PTC-CT-15`: zulässig. Der Rest nennt die Zahl der Aufrufe und derer ohne Frist; ein neuer Aufruf ändert `digest` | Ein Entzug hinter einem Aufruf ohne Frist hindert auf Dauer; ein Aufruf mit Frist gilt als nicht mehr ausführbar; Aufrufe fehlen in `digest` |
| BB-2 Bis zum Ende der Frist | B und P, `PRV-CT-203` | Freigabe einer anderen Bindung im selben Bereich in A und, eigener Lauf, in B: `BINDING_OVERLAP`; `areaHeld` wahr, `areaUntil` nennt das Ende | Der Bereich ist trotz ungeklärtem Aufruf sofort frei; er ist allein im eigenen Mandanten belegt |
| BB-3 Nach der Frist | B, `PRV-CT-203` | Die Freigabe gelingt ohne Lesen; mit Neustart dazwischen gleich | Der Bereich bleibt nach dem Ende der Frist belegt; die Frist beginnt nach dem Neustart neu |
| BB-4 Mehrere Aufrufe | B, Zusatz nach `SPEC-675` Nr. 7 f) (4) | Zwei Aufrufe mit Frist: frei nach dem späteren Ende. Einer ohne Frist daneben: `areaUntil` leer, weiter belegt | Das früheste Ende zählt; ein Aufruf ohne Frist wird übergangen |
| BB-5 Ohne Frist | B, `PRV-CT-203` | Nach beliebiger Zeit `BINDING_OVERLAP` | Der Bereich wird ohne Frist durch Zeitablauf frei |
| BB-6 Koordination | B und P, `PRV-CT-203` | Eine neue Bindung mit derselben nachgewiesenen `coordinationRef`: `BINDING_OVERLAP`; eine schon freigegebene läuft weiter | Koordination hebt den belegten Bereich auf; sie gilt dort gar nicht mehr |
| BB-7 Schon freigegeben, anderer Mandant | B und P, `PRV-CT-203` | Koordinierte Bindung in B: neue Fassung und Ablösung vor dem Ende der Frist gelingen, auch zwei Ablösungen nacheinander | Die Ausnahme gilt allein im eigenen Mandanten; eine neue Fassung oder eine Nachfolgerin erhält eine neue `approval_seq` (je eine) |
| BB-8 Erst danach hinzugenommen | B und P; `iam` I und P, `PRV-CT-203` | Je eigener Lauf: Eine schon freigegebene nimmt den belegten Teil hinzu: `BINDING_OVERLAP`. Ein übergebenes Ziel von `iam` nennt die `coordinationRef` erst jetzt: `BLOCKED` mit `BINDING_OVERLAP`. Eine Ablösung nimmt am selben Teil die Klasse des belegten Bereichs hinzu: `BINDING_OVERLAP`, die Vorgängerin läuft weiter. Eine Ablösung benennt allein eine Klasse um: gelingt | Hinzugekommener Teil, später genannte Koordination oder hinzugekommene Klasse behält die frühere `approval_seq` (je eine) |
| BB-9 Nummern | B, Zusatz nach `SPEC-679` Nr. 3; `iam` I | Erste Freigabe und erste Übergabe erhalten die nächste Nummer, der Ersatz eines Ziels von `iam` übernimmt sie, ein vom Abgleich angelegter Eintrag erhält eine neue. Ein früherer Eintrag zählt nicht als geltender Bereich | je Weg: andere Nummer |
| BB-10 Mandant gelöscht | B und P, `PRV-CT-203` | Der Mandant der koordinierten Bindung wird vor dem Ende der Frist gelöscht: Keine Zeile der Tabellen `blf_installation_prov_` nennt seine `tenantId` oder `bindingId`; der belegte Eintrag ist unverändert, eine dritte Bindung bleibt `BINDING_OVERLAP` | Der Eintrag nennt die koordinierte Bindung und ihren Mandanten |

**Feststellung, Löschumfang und Restore** (`SPEC-675` Nr. 7 f) (3) und (5), `SPEC-679` Nr. 4 e)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BB-11 Zwei Feststellungen | B, `PRV-CT-203` | Ohne Frist: P1 und P2 mit `lateEffectsExcluded`: sofort freigebbar, je Person ein `LATE_EFFECTS_EXCLUDED` mit `causeCode` | Die erste Feststellung wird nicht auditiert |
| BB-12 Eine Person, verschiedene Werte | B, `PRV-CT-203` | Allein P1: weiter belegt. P1 und P2 mit verschiedenen Werten: Der zweite Aufruf ersetzt den ersten, `false`. P1 ändert den eigenen Wert: `false`. Neustart zwischen P1 und P2: P2 `true` | Die Aussage einer Person gibt den Bereich frei; verschiedene Werte geben ihn frei; der Wert der ersten Bestätigung geht verloren |
| BB-13 Nach der Stilllegung | B, Zusatz nach `SPEC-675` Nr. 7 f) (3) und (5) | Zur stillgelegten Bindung mit belegtem Bereich: zwei Feststellungen geben ihn frei; ihr `digest` umfasst allein Ressourcen mit offenem Aufruf, Code und Grund sind leer. Mit `false` und nach dem Ende des Bereichs: `BINDING_NOT_ACTIVE`; eine erste Bestätigung entfällt mit diesem Ende | Ein Aufruf mit `false` wirkt erneut; die erste Bestätigung überdauert das Ende |
| BB-14 Angaben nach der Frist | B und P, `PRV-CT-203` | Quellobjekt nach der Stilllegung gelöscht, keine weitere Freigabe, keine Umsetzung: Nach dem Ende der Frist und einem Arbeitslauf sind Einträge, Ressource, `externalKey` und Eigentumsnachweis fort, auch in keinem Auftrag; vorher bestehen sie | Angaben bleiben bis zur nächsten Freigabe; der Arbeitslauf überspringt eine Bindung ohne Umsetzung |
| BB-15 Eintrag schon entfernt | B und P, `PRV-CT-203` | Die Freigabe in B nach der Frist entfernt den Eintrag: Nach einem Arbeitslauf ist keine Angabe mehr da. Eigener Lauf nach zwei Feststellungen: sofort | Ohne Eintrag bleibt die Ressource |
| BB-16 Was vom Aufruf bleibt | B, Zusatz nach `SPEC-675` Nr. 7 f) (3) | Auftrag in `RECONCILING`: `DISCARDED`, `operations` ist leer; der Aufruf nennt allein, was seine Frist bestimmt | `operations` bleibt gefüllt; der Aufruf entfällt, und der Bereich ist frei |
| BB-17 Restore | B, `PRV-CT-203` | Mit Angabe auf den Stand zwischen P1 und P2: Bindung und Aufträge bestehen, die erste Bestätigung nicht; `abandonBinding` ist `WRITE_LOCKED` und gelingt nach der Freigabe der Restore-Sperre | Die erste Bestätigung überdauert den Restore |
| BB-18 Gleichzeitige Nummern | P, Zusatz nach `SPEC-679` Nr. 3 | Freigabe einer koordinierten Bindung und Stilllegung gleichzeitig, beide Reihenfolgen: Die Freigabe davor läuft weiter, die danach ist `BINDING_OVERLAP`; keine Nummer doppelt, kein `40P01` | `last_seq` ohne Sperre erhöht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-675` Nr. 7 f) (1): Aufrufe im Rest, `areaHeld`, `areaUntil` | BB-1; BB-2, BB-4 |
| (2) Ausnahme für einen Entzug hinter einem ungeklärten Aufruf | BB-1 |
| (3) `RestoreNotice`; Bestätigung an einer stillgelegten Bindung; `operations`, `calls` | BB-17; BB-13; BB-16 |
| (4) Belegt bis `countsUntil`, spätestes Ende, ohne Lesen; ohne Frist weiter | BB-2 bis BB-4; BB-5 |
| (4) Koordination allein für schon Freigegebene und ihre Nachfolgerinnen | BB-6 bis BB-8, BB-18 |
| (4) Ohne ungeklärten Aufruf sofort | [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-2) |
| (5) Feststellung beider, verschiedene Werte, stillgelegte Bindung | BB-11; BB-12; BB-13 |
| `SPEC-675` Nr. 3 a) und d): Ausnahme von `RETIRED`; Bestand der Einträge | BB-2; BB-3, BB-14 |
| `SPEC-679` Nr. 2: `LATE_EFFECTS_EXCLUDED` | BB-11 |
| `SPEC-679` Nr. 3: Nummern, Vergabe, Übernahme, kein Verweis auf eine andere Bindung | BB-7 bis BB-9, BB-18; BB-10 |
| `SPEC-679` Nr. 4 e): allein der ungeklärte Aufruf steht aus; Arbeitslauf; fehlender Eintrag; zweite Bestätigung | BB-14; BB-14; BB-15; BB-15 |
| `SEC-538`: Bereich bis zum Ende der Frist; Feststellung im Audit | BB-2, BB-5; BB-11 |
| Fitness Function [ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md): `PRV-CT-203` in `make contract-test` | BB-2, BB-3, BB-5 bis BB-8, BB-10 bis BB-12, BB-14, BB-15 und BB-17, der Lauf liest den Bericht aus `make test`; Löschumfang ohne ungeklärten Aufruf [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-20) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ungeklärte Aufrufe | einer · mehrere; mit Frist · ohne · gemischt |
| Zeit | vor · nach dem Ende der Frist; mit Neustart |
| Andere Bindung | neu · schon freigegeben · neue Fassung · Nachfolgerin · von `iam`; ohne · mit derselben Koordination; im selben · in einem anderen Mandanten |
| Feststellung | keine · eine · zwei gleiche · zwei verschiedene; bei · nach der Stilllegung |
| Quellobjekt und Mandant | besteht · gelöscht; Mandant im Löschlauf |
| Restore | keiner · vor · zwischen den Bestätigungen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat BB-1 bis BB-18 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) liegt in `done/`. Kein
Slice in `in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bereich und Feststellung gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten. BB-14 bis BB-17 gehören zum ersten Teil, sonst blieben
  Angaben eines gelöschten Quellobjekts ohne Ende stehen. Der Lauf mit zwei Feststellungen in BB-15 gehört zum zweiten
  Teil; bis dahin bleibt `lateEffectsExcluded` `OPERATION_NOT_RELEASED` (SR-19).
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Irren sich beide Personen, kann ein alter Aufruf noch wirken, während die neue Bindung schon arbeitet. Der Operator
  hat das angenommen; die Dokumentation nennt es. — **Ausgang:** bei der Closure.
- Ohne Frist und ohne Feststellung bleiben die Angaben des ungeklärten Aufrufs stehen, auch nach dem Löschen des
  Quellobjekts. Das ist die Ausnahme, die der Datenschutzbeauftragte vor dem ersten Release bestätigt
  ([Roadmap](../in-progress/roadmap.md), `wave-008-release`). — **Ausgang:** bei der Closure.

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

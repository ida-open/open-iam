# Slice slice-679: Frühere Bereiche und Sperre über Mandanten für iam

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil A für `iam`: `contested` und frühere Bereiche),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)
(Frist nach unbekanntem Ausgang),
[ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) (Ersatz und Entfernen einer Bindung von
`iam`)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 4 b) · `SPEC-675` Nr. 3 d) und e) · `SPEC-677` Nr. 2 a) und Nr. 3 · `SPEC-357`
Nr. 3 · `SPEC-453` Nr. 1 · gelesen: `SPEC-679`, `SPEC-680`, `SPEC-681`, `SPEC-682`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein entferntes, ersetztes oder geändertes Ziel von `iam` gibt seinen bisherigen Bereich frei, sobald kein
Aufruf dort mehr wirken kann, und überschneiden sich Ziele zweier Mandanten, sind beide gesperrt.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 aus
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) abgetrennt, weil er mit 68 Zellen
nicht in ein Review passte ([Review](../../../reviews/2026-12-23-plaene-slice-541-673-bis-678-review.md), F-3). Die
Zellen behalten ihre Kennung. Der Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umzug, Übergabe, Ersatz und Befund beider Mandanten (U-29) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- `contested` in Lesesicht und Bericht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- `contested` für andere Fachdomänen — es entsteht allein aus der Übergabe des Betreibers und damit allein für `iam`
  (`SPEC-674` Nr. 4 b)). Ihre belegten Bereiche nach einer Stilllegung mit Rest:
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md). Ablösung und Stilllegung der übrigen:
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `DOMAIN_TARGET` in der Übergabe — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).
- Release — nicht vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Sperre über Mandanten:** `contested` bei Übergabe, Schreiben des Workers und unveränderter Übergabe; U-26 bis
      U-28 sind grün, ihre Mutationen rot.
- [ ] **Frühere Bereiche:** Eintrag mit `countsUntil` und `areaOrders` nach Entfernen, Ersatz und Wechsel, Ende nach
      bekanntem Ausgang oder Frist; U-8b, U-8c, U-13 und U-30 bis U-34 sind grün, ihre Mutationen rot. Der Betreiber
      kann `lateEffectBound` nach der Dokumentation für ein entferntes Ziel nachtragen.
- [ ] **Gleichzeitige Vorgänge:** U-35 bis U-38 sind an PostgreSQL grün, ihre Mutationen rot.


### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-660 und slice-667 bleiben grün, ebenso `KC-E2E-004`, `KC-E2E-009`, `LC-E2E-014` und
      `PROV-E2E-004`. Den Übergangsfall „Früherer Bereich bis slice-679“ ersetzen U-8b und U-30 bis U-33, „Sperre über
      Mandanten bis slice-679“ ersetzt U-26; „Fall → Ziel“ nennt beide (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `contested` und
      `areaOrders` stehen allein in der Datenhaltung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **Security-Fall:** `SEC-227` (`SPEC-057`): Seine Vertragsfälle `PRV-CT` sind mit diesem Slice alle grün; die
      Closure-Notiz nennt je Kennung den Lauf.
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | `contested`, frühere Bereiche mit `counts_until` und `areaOrders`, Entscheidung unter der Sperre der Zielbindung (`SPEC-675` Nr. 3 d) und e)) |
| `iam/application/open-iam-provisioning/src/main/` | update | Übergabe trägt frühere Bereiche ein und prüft gesperrte Bindungen auch unverändert erneut (`SPEC-674` Nr. 4 b)); `lateEffectBound` eines entfernten Ziels |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für `PRV-CT-136` bis `PRV-CT-138` und den Rest aus `PRV-CT-79` |
| `referenzanwendung/src/durchstich/` | update | Träger P: U-26 bis U-28 und U-30 bis U-38 an PostgreSQL |
| `docs/user/ziele-und-quellen.md`, Betreiberanleitung der Release-Dokumentation | update | Bereich nach Entfernen, Ersatz und Wechsel; Lösung einer Überschneidung zweier Mandanten; `lateEffectBound` für ein entferntes Ziel nachtragen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger I ist der IAM-Anschluss in `make test`, P ein E2E an PostgreSQL aus `referenzanwendung/` hinter
`make e2e-embedded` (`SPEC-682`). A und B sind zwei Mandanten.

**Bereich nach entferntem Ziel** (`SPEC-675` Nr. 3 d), `SPEC-677` Nr. 3):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| U-8b Bereich nach entferntem Ziel | I, `PRV-CT-79` | Offener Aufruf eines verworfenen und, eigener Lauf, eines zuvor `VERIFIED` beendeten Auftrags: Eine Bindung eines anderen Mandanten im selben Bereich ist `BINDING_OVERLAP`; nach der Frist und erneuter Übergabe `ACTIVE`, ohne Zielaufruf. Zwei offene Aufrufe: erst nach dem späteren Ende. Ohne offenen Aufruf sofort `ACTIVE` | Bereich über die Frist hinaus gehalten; vor dem Ende frei; frühestes statt spätestes Ende |
| U-8c Entferntes Ziel ohne Angabe | I, `PRV-CT-79` | Ohne `lateEffectBound` weiter `BINDING_OVERLAP`; mit nachgetragener Angabe für das entfernte Ziel nach der Frist `ACTIVE`. Mit Angabe gilt die Frist auch bei `NONE` und bei einem Aufruf der vorherigen Fassung ohne Nachweis | Ohne Angabe frei; Nachtrag gilt nicht für ein entferntes Ziel; `NONE` ohne Frist |
| U-13 Unveränderte Übergabe | I, Zusatz nach `SPEC-357` Nr. 3 und `SPEC-674` Nr. 4 b) | Die Bindung ist allein wegen des entfernten Ziels eines anderen Mandanten mit unbekanntem Ausgang gesperrt (U-8b). Nach dem Ende der Frist und einer unveränderten Übergabe: `ACTIVE`, ihr Entzug `VERIFIED`, Stand der Übergabe gleich, kein `OPERATOR_BINDING_CHANGE` | Unveränderte Übergabe prüft nicht erneut; sie schreibt einen neuen Stand |

**Sperre über Mandanten** (`SPEC-674` Nr. 4 b), `SPEC-675` Nr. 3 e), `SPEC-677` Nr. 2 a)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| U-26 Überschneidung zweier Mandanten | I und P, `PRV-CT-136` | Ziel in A `ACTIVE` mit offenem Entzug, Übergabe in B im selben Bereich: B `BLOCKED`, in Bestand und Auditkette von A keine Zeile neu. Danach der Worker in A: kein Schreibaufruf, `BINDING_NOT_ACTIVE`, `version` um eins erhöht, ein Audit-Ereignis, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`. Lesesicht und Bericht prüft slice-656 | `contested` wird nicht gesetzt; der Worker liest `contested` nicht |
| U-27 Lösung in A | I und P, `PRV-CT-136` | B entfernt sein Ziel: A bleibt gesperrt. Unveränderte Übergabe in A: `ACTIVE`, Entzug `VERIFIED` | Unveränderte Übergabe übergeht eine Bindung mit `contested` |
| U-28 Zweiter Endpunkt | I und P, `PRV-CT-136` | Allein der zweite Endpunkt der Bindung überschneidet: gleiches Ergebnis wie U-26 | Eintrag allein für den ersten Endpunkt |

**Frühere Bereiche und gleichzeitige Vorgänge** (`SPEC-675` Nr. 3 d)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| U-30 Entferntes Ziel | I und P, `PRV-CT-137` | Unbekannter Ausgang: belegt; nach dem Ende der Frist ohne weitere Übergabe und ohne Zielaufruf in A frei; ohne Frist weiter belegt | Eintrag entfällt trotz unbekannten Ausgangs; er bleibt nach dem Ende der Frist |
| U-31 Bereichswechsel | I und P, `PRV-CT-137`, eigener Lauf | Aufruf von A in a läuft, A erhält `container` b, B erhält a: B `BLOCKED`, A schreibt in b und nicht in a. Der Aufruf endet `UNKNOWN`: B weiter `BLOCKED`; nach der Frist und erneuter Übergabe in B: `ACTIVE` | Geänderter Bereich wird sofort frei; früherer Eintrag erlaubt der eigenen Bindung das Schreiben; er sperrt sie |
| U-32 Ersatz mit anderem Endpunkt | I und P, `PRV-CT-137`, eigener Lauf | Wie U-31, A ersetzt das Ziel unter neuer `bindingId` mit anderem Endpunkt | Ersetzter Bereich wird sofort frei |
| U-33 Ende des früheren Bereichs | I und P, `PRV-CT-137`, je eigener Lauf | Aufruf endet bekannt: sofort frei. Zwei offene Aufrufe: frei nach dem späteren Ende. Ein neuer unbekannter Ausgang in b verlängert a nicht | `countsUntil` nimmt das früheste Ende; ein Aufruf ohne Frist zählt nicht; `countsUntil` steht schon, solange ein vorher begonnener Auftrag läuft; ein späterer Aufruf in b verlängert a |
| U-34 Restore | I und P, `PRV-CT-137` | Restore mit Angabe: Die Einträge der Ziele von `iam` bestehen, die Belegungen der Zugänge nicht | `applyRestore` leert das Verzeichnis; es behält die Belegungen der Zugänge |
| U-35 Übergabe gegen Freigabe | P, `PRV-CT-138` | Die Freigabe in A hält die Sperrzeile, zugleich Löschlauf in B, Worker in A und B und Übergabe in B: Alle enden ohne `40P01`; die Übergabe wartet und sieht den Eintrag von A | Übergabe nimmt die Sperrzeile nach den Zielbindungen |
| U-36 Zwei letzte Aufträge | P, `PRV-CT-138`, eigener Lauf | Die zwei letzten Aufträge eines entfernten Ziels enden gleichzeitig: `countsUntil` steht auf dem späteren Ende; bei zwei bekannten Ausgängen bleibt kein Eintrag | Entscheidung ohne erneutes Lesen unter der Sperre der Zielbindung |
| U-37 `contested` aufgehoben | P, `PRV-CT-138`, eigener Lauf | Eine Übergabe hebt `contested` zwischen Lesen und Schreiben des Workers auf: Die Bindung bleibt `ACTIVE` | Worker schreibt `BLOCKED` ohne erneutes Lesen |
| U-38 Wechsel gegen Worker | P, `PRV-CT-138`, je Reihenfolge ein Lauf | Die Übergabe wechselt A von a nach b und hält vor dem Commit; ein Worker will in a senden: Er wartet und sendet danach nicht in a. Umgekehrt hält er den Aufruf zuerst fest: a bleibt belegt | Worker prüft die Bindung ohne Sperre; Übergabe liest Aufträge vor der Sperre der Zielbindung |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Anderer Mandant im selben Bereich | keiner · Ziel von `iam` · früherer Bereich · Freigabe läuft gleichzeitig; Eintrag mit · ohne `contested` |
| Früherer Bereich | keiner · nach Entfernen · Ersatz · Wechsel; Auftrag läuft · Ausgang bekannt · unbekannt mit · ohne Frist; ein · zwei Aufrufe |
| `lateEffectBound` des entfernten Ziels | gesetzt · fehlt · nachgetragen |
| Übergabe des Betreibers | geändert · unverändert, je mit und ohne gesperrte Bindung |
| Gleichzeitig | Freigabe · Löschlauf · Worker · Übergabe, je Reihenfolge |
| Initialisierung | ohne · mit Restore-Angabe |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegt in `done/`. Kein Slice in
`in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) beginnt, der
`contested` liest; kein Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Sperre und frühere Bereiche gehen nicht in einem
  Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein zu früh freigegebener Bereich lässt zwei Mandanten in dasselbe Ziel schreiben. U-31, U-33, U-36 und U-38 prüfen
  die Ränder. — **Ausgang:** bei der Closure.
- Slices aus W005, W006 und W014 starten ebenfalls nach slice-660 und ändern `open-iam-provisioning`; die Startbedingung
  lässt nie zwei zugleich zu. Der Planner legt die Reihenfolge beim Übergang nach `next/` fest. — **Ausgang:** bei der
  Closure.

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

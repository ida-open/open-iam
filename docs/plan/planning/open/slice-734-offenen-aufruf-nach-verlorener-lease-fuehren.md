# Slice slice-734: Offenen Aufruf nach verlorener Lease führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) ·
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md)

**Berührte Spec-Stellen:** `SPEC-677` Nr. 3, Nr. 7 a) und Nr. 9 a) · `SPEC-119` Nr. 3 (Fencing) · `SPEC-678` Nr. 1
(`lateEffectBound`) · `SPEC-682` (`PRV-CT-05`, „Entwurf ohne `PROCEED`“, ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Bleibt ein Entwurf im Ziel womöglich stehen, führt die Bibliothek den Aufruf als offen, auch wenn der Worker
den Auftrag inzwischen verloren hat. Ein Entzug gilt erst als bestätigt, wenn dieser Entwurf ihn nicht mehr zurücknehmen
kann; war er es schon, ist er wieder geschuldet.

**Herkunft:** einer von achtunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-24 aus
[slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md) herausgelöst: Vertragsfall am Connector und
Folge in der Bibliothek waren zusammen für ein Review zu groß. X-33 behält seine Nummer. Grundlage ist die geprüfte
Klarstellung ([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)). Der Bau ist nicht
freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Entwurf, Sperren und Verwerfen am Connector (`PTC-CT-17`) — geliefert mit
  [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md) und
  [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md).
- Schreibsperre, Frist und Fortsetzung nach einem Aufruf mit `PROCEED` — geliefert mit
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md); hier gelten sie auch ohne `PROCEED`.
- Logeinträge mit `SENT_POSSIBLE` und `NOT_SENT`, auch nach gescheitertem Speichern —
  [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md) (ZL-10, ZL-12), direkt danach.
- `REPORT_ONLY` neben dem wieder geschuldeten Entzug —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-33), der den `DriftHandler` baut.
- Verworfener Auftrag ohne Übernahme, nicht mehr geführte Ressource und eine beendete Löschfreigabe —
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) (E-28, E-29, L-26). Erst dort hat das Löschen
  eines Quellobjekts eine Folge.
- Aufgegebener Inhalt — [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md)
  (A-21).
- Vorrang einer offenen Übernahmeabsicht —
  [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) (EA-40).
- Feld mit `narrowToWide` — [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md), der die
  Rangfolge der Werte auswertet.
- Bindung in `RETIRED` und Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (ZL-6); ein schon bestätigter Entzug
  bleibt dort bestätigt.
- Neue Typen — `calls` und `lateEffectBound` stehen seit slice-674 bzw. slice-824.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Offener Aufruf:** Eintrag in `calls` nach `UNKNOWN` ohne `PROCEED`, mit und ohne Lease; X-33, OA-1, OA-5, OA-7
      und OA-8 sind grün, ihre Mutationen rot.
- [ ] **Wieder geschuldeter Entzug:** neuer Auftrag mit der Rückkehr; OA-2 bis OA-4, OA-9 bis OA-11 sind grün, ihre
      Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, dass ein bestätigter Entzug wieder geschuldet sein kann, dass
      Erweiterungen dann bis zum Ende der belegten Frist warten, ohne belegte Frist bis zur Klärung auf anderem Weg, und
      dass ein Entzug bis zur Rückkehr des Aufrufs zu früh als bestätigt erscheinen kann.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675, 674, 678, 733 und 741 bleiben grün, auch G-1 bis G-4 und der
      Übergangsfall „Rest der Lease und Startprüfung bis slice-716“.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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

Die Pfade legt [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird
die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Eintrag nach der Rückkehr unter der Sperre der Ressource, auch ohne Lease; Wiederholung des Speicherns; Prüfung von `calls` im Übergang nach `VERIFIED`; wieder geschuldeter Entzug in derselben Transaktion |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | X-33 und Teilfälle aus `PRV-CT-05` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Fake-Connector | update | `UNKNOWN` ohne `PROCEED` mit stehen gebliebenem Entwurf, der später wirksam wird; Rückkehr an steuerbarer Stelle |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Aufbau von OA-1
bis OA-10: gestellte Uhr, Fake-Connector mit Entwurf, `lateEffectBound` 10 Minuten, `PTC-CT-15` bestanden; Worker 1
füllt allein den Entwurf und kehrt ohne `PROCEED` zurück.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-33 Entwurf steht noch | B, Zusatz nach `SPEC-677` Nr. 3 und `SPEC-678` Nr. 1 | `CONVERGENT_SET` mit bestandenem `PTC-CT-15`; `ADD_MEMBER` a endet ohne `PROCEED` mit `UNKNOWN`, der Fake-Connector lässt den Entwurf stehen. Neues Soll ohne a und mit b: Der Entzug von a wird sofort gesendet, b wartet mit `WRITE_LOCKED`. (1) `lateEffectBound` 10 Minuten, der Entwurf wird nach 9 Minuten wirksam: Der Entzug ist vorher nicht `VERIFIED`, a wird erneut entzogen, nach der Frist und einem Lesen ohne a ist er `VERIFIED`, danach b. (2) Der Nachweis nennt keine Grenze: Beide Aufträge bleiben offen, nie `VERIFIED` und nie `QUARANTINED`, `attempts` steigt durch das Warten nicht | Ohne `PROCEED` beginnt keine Frist; Entzug nach dem ersten Lesen `VERIFIED`; fehlende Grenze durch einen Standardwert ersetzt; Grenze aus dem Deskriptor statt aus dem Nachweis |
| OA-1 Entzug nach der Rückkehr | B, `PRV-CT-05` | `ADD_MEMBER` a, Worker 2 übernimmt, danach kehrt Worker 1 mit `UNKNOWN` zurück: Der Aufruf steht in `calls`, `endedAt` ist die Rückkehr, Zustand, Zähler und Codes des Auftrags sind unverändert. Danach Soll ohne a und mit b: Der Entzug wird sofort gesendet, b wartet. Der Entwurf wirkt nach 9 Minuten: a wird erneut entzogen, nach der Frist `VERIFIED`, danach b | Eintrag nur bei passender `leaseVersion`; `endedAt` ist die Übernahme; Zähler steigt |
| OA-2 Entzug vor der Rückkehr `VERIFIED` | B, `PRV-CT-05` | Mit der Rückkehr entsteht genau ein einschränkender Auftrag zu a mit gleicher `desiredVersion`, der alte bleibt `VERIFIED`; weiter wie OA-1 | Kein neuer Auftrag; a gilt als Abweichung; alter Auftrag wird geändert; Auftrag entsteht in eigener Transaktion |
| OA-3 Anderer Wert verlangt | B, Zusatz nach `SPEC-677` Nr. 9 a) | Je eigener Lauf ein Feld ohne `UNION` und ein Feld mit `secret`, ohne `narrowToWide`: Der Entwurf setzt v1, ein Auftrag danach v2, `VERIFIED`. Mit der Rückkehr ist v2 wieder hinzuzufügen, der Auftrag wartet bis zum Ende der Frist. Der Entwurf wirkt vorher: Danach steht v2 im Ziel | Feld wird geleert; kein Auftrag, weil das Ziel v2 noch zeigt; v1 bleibt stehen |
| OA-4 Soll verlangt a wieder; zwei Aufrufe | B, Zusatz nach `SPEC-677` Nr. 9 a) | Je eigener Lauf: a ist bei der Rückkehr wieder verlangt: kein Entzug. Zwei Aufrufe kehren zurück: zwei Einträge, ein Auftrag | Vergleich mit dem Sollzustand des alten Auftrags; je Rückkehr ein Auftrag |
| OA-5 Wettlauf | B, Zusatz nach `SPEC-677` Nr. 9 a) | Die Rückkehr liegt zwischen dem Lesen von `calls` und dem Übergang des Entzugs nach `VERIFIED`, in beiden Reihenfolgen: Am Ende steht der Aufruf in `calls`, und ein Entzug zu a ist offen | `calls` ohne Sperre der Ressource gelesen; Eintrag ohne diese Sperre gespeichert |
| OA-7 Speichern scheitert | B, `PRV-CT-05` | Das erste Speichern scheitert, je mit und ohne gültige Lease: Danach steht der Aufruf in `calls`. Der Logeintrag: slice-716 (ZL-12) | Keine Wiederholung, je mit und ohne Lease |
| OA-8 Andere Ergebnisse | B, Zusatz nach `SPEC-677` Nr. 9 a) | `STOPPED`, `RETRYABLE` und `REJECTED` ohne `PROCEED` nach der Übernahme, je eigener Lauf: kein Eintrag, kein Auftrag | Jede späte Rückkehr trägt ein |
| OA-9 Erweiterungssperre | B, `SPEC-676` Nr. 3 | Unter ihr entsteht zu OA-2 allein der einschränkende Auftrag, zu OA-3 keiner; nach ihrem Ende trägt die Ableitung v2 | Erweiternder oder neutraler Auftrag entsteht unter der Sperre; einschränkender fehlt |
| OA-10 Schutzmaßnahme ohne Beleg | B, `SPEC-677` Nr. 9 a) mit `SPEC-676` Nr. 1 e) (4) | a steht unter einer Schutzmaßnahme ohne Beleg: Mit der Rückkehr entsteht kein Auftrag, die Meldung `PROTECTIVE_MEASURE_BLOCKED` bleibt; mit dem Beleg wird a entzogen | Rückkehr übergeht das Zurückhalten |
| OA-11 Gesperrter Mandant | B, `SPEC-301` Nr. 6 a) (2) | Wie OA-2, der Mandant ist bei der Rückkehr gesperrt, je `SUSPENDED` und `DELETION_PENDING`: Der Aufruf steht in `calls` mit `endedAt`, der neue Auftrag entsteht und ruht, kein Zielaufruf; nach dem Aufheben läuft er genau einmal | Eintrag wegen der Sperre verworfen; der neue Auftrag läuft in der Sperre |

OA-6 ist nicht vergeben; der Fall steht als E-28 in slice-666. Alle Zellen dieses Slice sind noch ungeprüft.

**Satztabelle zum offenen Aufruf ohne Lease** (`SPEC-677` Nr. 9 a) ab „Ein `apply` ohne `PROCEED`“):

| Aussage | Zelle oder Ausnahme mit Grund |
|---|---|
| Ohne `PROCEED` ist nichts gesendet, außer bei `UNKNOWN` | OA-8; X-33 |
| Eintrag nach der Rückkehr unter der Sperre der Ressource, `endedAt` ist die Rückkehr | OA-1, OA-5 |
| Auch, wenn der Worker sein Ergebnis verwirft (`SPEC-119` Nr. 3, Fencing); Zustand, Zähler und Codes unverändert | OA-1; ohne Übernahme: slice-666 (E-28) |
| Nur solange die Ressource geführt und ihre Bindung nicht `RETIRED` ist | Ausnahme: slice-666 (E-29); slice-659, „Rückkehr nach der Stilllegung“ |
| Scheitert das Speichern, wiederholt die Instanz es | OA-7 |
| Der Übergang nach `VERIFIED` prüft `calls` unter derselben Sperre | OA-5 |
| Wieder zu entfernen ist, was der Sollzustand nicht verlangt, auch nach `VERIFIED`, in derselben Transaktion (Nr. 7 a)) | OA-2, OA-4 |
| Feld ohne `UNION` oder mit `secret`: der verlangte Wert ist wieder hinzuzufügen | OA-3; einschränkender Wechsel: Ausnahme, slice-658, „Zurückgekehrter weiterer Wert“ |
| Fehlende Aufträge zur aktuellen `desiredVersion` | OA-2, OA-4 |
| Vorrang wie Nr. 7 f) | OA-9, OA-10; offene Übernahmeabsicht: Ausnahme, slice-695 (EA-40) |
| `SPEC-301` Nr. 6 a) (2): in der Sperre festhalten, daraus entstehende Aufträge ruhen | OA-11; offener Aufruf mit gültiger Lease: Ausnahme, slice-674 (MS-1) |
| Für den einschränkenden gelten Nr. 3 e) und f) | OA-1, OA-2 |
| Ende von Anwesenheit und Aktivsein nach `SPEC-675` Nr. 2; eine beendete Löschfreigabe lebt nicht auf | Ausnahme: slice-666 (L-26) |
| Aufgegebenes bleibt aufgegeben | Ausnahme: slice-676 (A-21) |
| Für `iam` gilt der Teil zum schon bestätigten Entzug nicht | Ausnahme: slice-660 (ZL-6) |
| `lateEffectBound` umfasst den stehen gebliebenen Entwurf; ohne belegte Grenze bleibt gesperrt | X-33 |
| Logeinträge (`SPEC-119` Nr. 3, „Verlorene Lease“; `SPEC-128`) | Ausnahme: slice-716 (ZL-10, ZL-12) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Lease bei der Rückkehr | gültig · verloren; Auftrag verworfen: slice-666 |
| Ergebnis ohne `PROCEED` | `UNKNOWN` · jedes andere |
| Entzug bei der Rückkehr | noch nicht entstanden · offen · im Übergang · schon `VERIFIED` |
| Sollzustand bei der Rückkehr | verlangt den Inhalt nicht · wieder · anderer Wert |
| Speichern des Eintrags | gelingt · scheitert zuerst |
| Grenze im Nachweis | genannt · fehlt; Entwurf wirkt vor ihrem Ende · nie |
| Vorrang | keiner · Erweiterungssperre · Schutzmaßnahme ohne Beleg |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat X-33 und OA-1 bis OA-11 gegen die Spezifikation gelesen; der Bericht
liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md) liegt in `done/`, nach der
Reihenfolge der Welle also auch slice-733. Über jede vorgelegte ADR, die `SPEC-677` Nr. 3, Nr. 7 a) oder Nr. 9 a)
ändert, ist entschieden. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Nutzer hat den Bau dieses
Slice eigens freigegeben.

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md) beginnt; kein
Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Liefer-Punkte gehen nicht in einem Review durch; die Naht
  liegt zwischen den ersten beiden.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zur Rückkehr des Aufrufs kann ein Entzug zu früh als bestätigt erscheinen; endet die Instanz vorher, führt die
  Bibliothek keinen offenen Aufruf. Die Spezifikation nimmt das hin, die Dokumentation nennt es. — **Ausgang:** bei der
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

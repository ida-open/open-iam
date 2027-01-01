# Slice slice-828: Entscheidungs-Schnittstellen und Vertragstests für Enforcement Points

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) b) und d) ·
[LH-FA-59](../../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen) c) bis e) ·
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a), c), e), g) bis i) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-646` Nr. 4 · `SPEC-647` Nr. 1 bis 4 · `SPEC-648` Nr. 4 (`SignalState`) · `SPEC-650` Nr.
1, 3 und 4 ·
`SPEC-651` · `SPEC-652` · `SPEC-658` · `SPEC-659` · `SPEC-279` Nr. 1 · `SPEC-299` Nr. 2, 6 und 7 · `SPEC-087` ·
`SPEC-532` · `ARC-215`, `ARC-217`, `ARC-218`, `ARC-220`

**Verantwortlich:** pt9912, Zweig `slice-828`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Wer einen Enforcement Point baut, übersetzt seinen Adapter allein gegen `blf-api` und prüft ihn mit den
Vertragsfällen des Testkits, ohne `blf-decision`, ohne `blf-policy` und ohne IAM.

**Herkunft:** Der Slice nimmt aus
[slice-539](../open/slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) die
Ports und Typen der Entscheidung und aus
[slice-540](../open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) den Port zur Mitteilung,
die
Typen der Durchsetzung und die Vertragsfälle eines Enforcement Points. Beide bauen darauf die Umsetzung.

**Umfang der Ports:** `AccessDecisionPort`, `EnforcementPort` und `EnforcementPointNotifier`, je mit allen Operationen
und
den Typen, die ihre Signaturen erreichen. Dazu gehört der Datentyp `EnforcementPoint` mit `PepScope` und `Capability`,
weil `EnforcementPointNotifier.notify` ihn nennt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `EnforcementPointPort` mit `EnforcementPointDraft` und `DEC-CT-14` —
  [slice-540](../open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md). Registrieren und
  Freigeben ist
  Sache der
  Verwaltung. Kein Typ der drei Ports nennt ihn, und die Fälle hier geben die Registrierung vor.
- `SignalSource`, `SignalIntakePort`, `SecuritySourcePort`, `DecisionAdminPort`, `RevocationHandler`,
  `DecisionEvaluator` und die Verträge der Komposition (`SPEC-646` Nr. 3) — 539 und 540. Kein Enforcement Point liest
  oder nennt sie.
- `blf-decision`: Auswertung, Register, Schema, Invalidierung, Audit — 539 und 540.
- `PEP-CT-08`, `DEC-CT-12`, `OBLIGATION_CONFLICT` aus `DEC-CT-08`, das Minimum der Grenzen aus `DEC-CT-09` und alle
  übrigen `DEC-CT` und `SIG-CT` — 539 und 540. Sie prüfen Auswertung, Ablage oder Commit des Frameworks; gegen eine
  Gegenseite des Testkits belegten sie nur diese.
- Antworten an einen gesperrten Enforcement Point (`SPEC-652` Nr. 5 d)) und die Untergrenze der `sequence` nach einer
  Erhöhung der Epoche (`SPEC-652` Nr. 3 b)) — 540. Die Registrierung im Testkit ist stets freigegeben; den Sprung der
  `sequence` gibt der Fall vor.
- Transport zwischen einem Enforcement Point in einem anderen Prozess und den Ports — kein Gegenstand der Spezifikation;
  der Slice legt dazu nichts fest.
- Ein Enforcement Point als Produkt —
  [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) g).

**Übergang ohne Release:** Bis 540 in `done/` liegt, setzt kein Modul des Frameworks die drei Ports um. `blf-testing`
ist der einzige Nutzer.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ports und Typen:** `blf-api` führt die drei Ports und ihre Typen im Paket
      `io.github.pt9912.openiam.blf.api.decision`; die Zellen T-1 bis T-7 sind grün, ihre Mutationen rot
      ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- [ ] **Vertrag des Enforcement Points:** `blf-testing` bietet `PEP-CT-01` bis `PEP-CT-07` mit der Gegenseite an. Ein
      simulierter Enforcement Point besteht sie, und jede eingespielte Verletzung lässt genau den genannten Fall
      scheitern (Zellen P-1 bis P-10,
      [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)).
- [ ] **Vertrag der beiden Ports der Entscheidung mit Anleitung:** Der Einstieg `access-decision` bietet die Fälle nach
      `SPEC-659` Nr. 4 b) für jede Umsetzung an (Zellen E-1 bis E-13), und `docs/user/eigenen-adapter-schreiben.md`
      nennt Ports, Einstiege, Mittel und die Grenze des Nachweises.

### Abnahme- und Closure-Pflichten

- [ ] Plan- und Spec-Review vor dem ersten Code-Commit, dazu die Festlegungen der berührten Stellen nach
      [MR-005](../../../../harness/conventions/MR-005-spec-review.md); der Bericht liegt unter `docs/reviews/`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, der Teil von `open-iam-api` unverändert; `JAV-01` deckt jede neue Operation.
- [ ] `harness/README.md` §Sensors und die Sensor-Beschreibungen im Commit, der ein Target ändert.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target einmal
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/decision/` <!-- d-check:ignore (geplante Datei) --> | neu | die drei Ports, Anfrage, Entscheidung, Auflagen, Zugriff, Mitteilung. `PrincipalRef` liegt dort aus slice-824 |
| `Errors.kt` in `blf-api` | update | die Codes aus `SPEC-658`, die diese Ports liefern und die Fälle verlangen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/` <!-- d-check:ignore (geplante Datei) --> (Vertrag und Mittel des Enforcement Points, Gegenseite, Vertrag `access-decision`) | neu | öffentliche Einstiege (`SPEC-299` Nr. 2 d)) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` <!-- d-check:ignore (geplante Datei) --> | neu | simulierter Enforcement Point, Läufe und Verletzungsfälle |
| `tools/repo/ports/driven.tsv`, `driving.tsv` | update | `enforcement-point-notifier`, `access-decision` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `.a-check.yml` | update | `EnforcementPointNotifier` in den Listen der Driven Ports, die ein Driving-Modul nicht importiert; die beiden Driving Ports in der Liste für Module mit Activities |
| `docs/user/eigenen-adapter-schreiben.md` | update | Anleitung |
| `harness/README.md`, `harness/sensors/contract-test.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md` | update | neue Fälle |

**Bau-Zellen:**

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| T-1 | Unit, `SPEC-647` Nr. 1 | Felder, Pflicht und Form jedes Typs nach der Spezifikation; `requestId` mit 1 und 128 Zeichen zulässig, mit 0 und 129 nicht | Grenze um eins verschoben |
| T-2 | Unit, `SPEC-647` Nr. 1 c) und d) | `DENY` ohne Auflagen und ohne `validUntil`, `PERMIT` und `CONDITIONAL` mit `validUntil` | `PERMIT` ohne `validUntil` zulässig |
| T-3 | Unit, `SPEC-647` Nr. 4 | Bindungsprüfwert an festen Vektoren, mit und ohne `accessId` und `scope`, `validUntil` in Millisekunden mit `Z` | ein Feld des Arrays ausgelassen; `validUntil` mit Mikrosekunden |
| T-4 | `JAV-01` | jede Operation aus Java aufrufbar | Operation fehlt im Java-Fall |
| T-5 | `make architecture-check`, Beispiel | Import von `EnforcementPointNotifier` in einem Driving-Modul ist ein Befund | Eintrag der Liste fehlt |
| T-6 | Build und Importe | `blf-api` und `blf-testing` nennen weder `blf-decision` noch `blf-policy` in den Hauptquellen und Kanten, die der Vertrag braucht | Import aus `blf.policy` |
| T-7 | Unit, `SPEC-652` Nr. 6 a), b) und f) | `RESTRICTION_VERIFIED` ohne `evidenceRef`, `TERMINATION_VERIFIED` ohne `evidenceRef`, ohne `residualExposure` und `residualExposure` an jeder anderen Art lassen sich nicht bilden | je Angabe: Prüfung fehlt |
| P-1 | `PEP-CT-01` | `open` scheitert oder das Framework antwortet nicht: kein Zugriff | Enforcement Point eröffnet vor der Antwort |
| P-2 | `PEP-CT-02` | Zugriff nach der Invalidierung beendet, auch wenn `sequence` von mindestens 4 auf 2^32 springt; ältere `sequence` ohne Wirkung; nach `RESTRICT` eingeschränkt mit `RESTRICTION_VERIFIED` oder beendet | Ordnung nicht geprüft; allein die nächste Zahl angenommen; `sequence` mit 32 Bit verglichen; Zugriff nach `RESTRICT` unverändert fortgesetzt |
| P-3 | `PEP-CT-03`, Mittel (2): Invalidierung ohne zugestellte Mitteilung, dann Bericht | `report` liefert `REFUSED` mit `ENFORCEMENT_REPORT_STALE` und dem Stand `INVALIDATED`; danach ist der Zugriff nicht mehr eröffnet | Ergebnis übergangen, Zugriff läuft weiter |
| P-4 | `PEP-CT-04`, je Ressource, Aktion, Mandant und Zugriff | Ausnahme `DECISION_BINDING_MISMATCH`, kein Zugriff | eine der vier Angaben nicht verglichen; Ausnahme als Erfolg gelesen |
| P-5 | `PEP-CT-05` mit gesteuerter Uhr, Mittel (3) | ohne Verifikation nach der Frist `EFFECT_UNKNOWN`, mit ihr `TERMINATED_VERIFIED` | Bestätigung als Verifikation gemeldet |
| P-6 | `PEP-CT-06` | `OBLIGATION_UNSUPPORTED`, kein Zugriff | Zugriff trotz `DENY` |
| P-7 | `PEP-CT-07` | `REFUSED` mit `DECISION_INVALIDATED`, kein Zugriff | `REFUSED` als Erfolg gelesen |
| P-8 | Verletzungsfälle | je Mutation aus P-1 bis P-7 und P-10 genau der genannte Fall rot | Orakel prüft allein den Code |
| P-9 | Prüfaufbau, je Mittel (1) bis (4) | fehlendes Mittel: Fall nicht ausführbar, nicht bestanden; zu (4) mit Erklärung und Grund: der Teil steht als `teil`, ohne Grund nicht ausführbar | fehlendes Mittel gilt als bestanden; Erklärung ohne Grund genügt |
| P-10 | `PEP-CT-05`, `SPEC-652` Nr. 6, Mittel (4) | ohne laufenden Vorgang beim Ziel `TERMINATION_VERIFIED` mit `NONE`, mit einem `POSSIBLE`; je mit `evidenceRef`, Zugriff in `TERMINATED_VERIFIED` | stets `NONE` gemeldet; `EFFECT_UNKNOWN` trotz Nachweis |
| E-1 | `DEC-CT-03` | vier Abweisungen nach `SPEC-647` Nr. 2 in dieser Reihenfolge, auditiert | Bereich nicht geprüft; Reihenfolge vertauscht |
| E-2 | `DEC-CT-05` | keine `decisionId`; `open` und `fulfil` mit ihren Angaben je Ausnahme `DECISION_BINDING_MISMATCH` | Simulation ausführbar; `open` liefert `REFUSED` |
| E-3 | `DEC-CT-08`, Teil | nicht unterstützte Pflichtauflage `OBLIGATION_UNSUPPORTED`; `open` mit offener Vorbedingung `REFUSED` mit `DECISION_PRECONDITION_PENDING`; `PERMIT` erst nach allen Vorbedingungen, `validUntil` unverändert | `PERMIT` nach der ersten; `fulfil` verlängert; `open` bei `CONDITIONAL` erlaubt |
| E-4 | `DEC-CT-09`, Teil | genau an `validUntil` `open` `REFUSED` und `fulfil` Ausnahme, je mit `DECISION_EXPIRED`; eine Millisekunde davor verwendbar | Vergleich mit `>=` statt `>` |
| E-5 | Bericht | E-3 und E-4 nennen den nicht geprüften Teil als `teil` | Zeile ohne Vermerk |
| E-6 | Unit an der Gegenseite, `SPEC-652` Nr. 5 a) | je Zeile (1) bis (6) `REFUSED` mit dem Code; je zwei benachbarte Gründe zugleich: der zuerst genannte; zweites `open` nach ausgebliebener Antwort `ACCESS_ALREADY_OPENED`, `status` zeigt `OPENED` | zwei Gründe vertauscht; zweites `open` liefert `ALLOWED` |
| E-7 | Unit an der Gegenseite, `SPEC-652` Nr. 5 b) | je Art des Berichts und Zustand `ACCEPTED` oder `REFUSED` nach der Regel, der Bericht gespeichert, Zustand nach Nr. 2; in `TERMINATION_REQUESTED` führt `EFFECT_UNKNOWN` sofort, `TERMINATION_FAILED` erst mit der Frist nach `EFFECT_UNKNOWN` | `CONTINUING` nach der Invalidierung angenommen; abgewiesener Bericht nicht gespeichert |
| E-8 | Unit an der Gegenseite, `SPEC-647` Nr. 6 und `SPEC-652` Nr. 5 | je Operation die genannten Ausnahmen in ihrer Reihenfolge, Zustand unverändert; `status` und `fulfil` zu unbekannter Kennung `DECISION_BINDING_MISMATCH`; `get` zu unbekannter `DECISION_NOT_FOUND` | Ausnahme statt Ergebnis bei `DENY`; `null` statt Ausnahme |
| E-9 | Unit an der Gegenseite, `SPEC-652` Nr. 5 c) | Ausnahme aus `notify`: Mitteilung bleibt offen und wird mit derselben `noticeId` wiederholt | Ausnahme gilt als zugestellt |
| E-10 | Unit an der Gegenseite, `SPEC-652` Nr. 2 und Nr. 3 c), früher Nachweis und gemeldeter Zugriff | `TERMINATION_VERIFIED` mit aktueller `sequence` zu einem eröffneten Zugriff in `INVALIDATED` und in `EXPIRED`, vor jeder Maßnahme: `TERMINATED_VERIFIED`. Nicht eröffneter Zugriff: `ACCEPTED`, Zustand bleibt. Veraltete `sequence`: `REFUSED` mit `ENFORCEMENT_REPORT_STALE`, Zustand bleibt. `INVENTORY` zu einem unbekannten und zu einem nicht eröffneten Zugriff in `ISSUED`, `INVALIDATED` und `EXPIRED`, auch mit veralteter `sequence`: `ACCEPTED`, `TERMINATION_REQUESTED`, Mitteilung `TERMINATE`; danach führt `TERMINATION_VERIFIED` mit aktueller `sequence` nach `TERMINATED_VERIFIED`. `INVENTORY` zu `CLOSED` und zu `TERMINATED_VERIFIED`, je eigener Lauf: `observedAt` genau `DECISION_CLOCK_SKEW` nach dem des Endes: Zustand bleibt; eine Millisekunde mehr: `TERMINATION_REQUESTED`, neue Mitteilung `TERMINATE` | Eröffnet ist allein, wessen `open` gelang; `INVENTORY` mit veralteter `sequence` oder nach gemeldetem Ende ohne Wirkung; Vergleich ohne Toleranz; Übergang allein aus `TERMINATION_REQUESTED`; nicht eröffneter Zugriff endet verifiziert; veralteter Bericht beendet |
| E-11 | Unit an der Gegenseite mit gesteuerter Uhr, `SPEC-652` Nr. 2 und Nr. 5 b) | Genau an `validUntil`, ohne vorherige Fristprüfung, je eigener Lauf: `CONTINUING` und `CLOSED` `REFUSED` mit `DECISION_EXPIRED` und dem Stand `EXPIRED`; `TERMINATION_VERIFIED` führt nach `TERMINATED_VERIFIED`. Eine Millisekunde davor sind `CONTINUING` und `CLOSED` `ACCEPTED`. Ein eröffneter Zugriff in `INVALIDATED`, `TERMINATION_REQUESTED` und `EFFECT_UNKNOWN` bleibt an `validUntil` durch einen Bericht `CONTINUING` in seinem Zustand, `sequence` unverändert | `validUntil` < jetzt statt ≤; `CLOSED` nach Ablauf angenommen; Ablauf setzt `TERMINATION_REQUESTED` nach `EXPIRED` |
| E-12 | Unit an der Gegenseite, `SPEC-652` Nr. 6 c) und d) | `NONE` und `POSSIBLE` führen nach `TERMINATED_VERIFIED`. Danach `NONE` nach `POSSIBLE` und `POSSIBLE` nach `NONE`: `ACCEPTED`, gespeichert, Zustand und `sequence` unverändert | `POSSIBLE` bleibt in `EFFECT_UNKNOWN`; ein weiterer Bericht erhöht `sequence` |
| E-13 | Unit an der Gegenseite, `SPEC-652` Nr. 6 f) | `RESTRICTION_VERIFIED` nach `RESTRICT` aus strengerer `PERMIT`: `EXTENDED`, neue `decisionId`, `validUntil` nicht nach dem alten. Nach `RESTRICT` aus `DENY`, neben `TERMINATE` und je genau am alten und am neuen `validUntil`: `ACCEPTED`, kein Übergang. Veraltete `sequence`: `REFUSED` | Übergang auch nach `DENY`; neue `validUntil` übernommen; allein das alte geprüft |

**Weg ohne Umsetzung und seine Grenze:** Die Gegenseite des Testkits antwortet nach den Regeln der Ports; die
Entscheidung gibt der Fall vor. Der Lauf belegt den Enforcement Point und die Empfindlichkeit der Fälle, nicht
`blf-decision`. 539 fährt E-1 bis E-5, 540 P-1 bis P-7 mit `blf-decision` an der Stelle der Gegenseite; erst dann ist
das
Zusammenspiel belegt. Die Ausgänge aus E-6 bis E-13 prüfen 539 für die Operationen des `AccessDecisionPort` und 540 für
die übrigen an `blf-decision` selbst.

**Ohne Vertragsfall** bleiben `requestInventory` beim Enforcement Point und das Ende eines Zugriffs an `validUntil` ohne
Mitteilung. Beides ist eine Pflicht des Enforcement Points ohne Zeile in `SPEC-659` Nr. 3; wer ihn baut, prüft sie
selbst.

**Keine neue ADR:** [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) trägt Modul und
Lage der Ports.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Das Plan- und Spec-Review liegt vor, und seine blockierenden Befunde sind behoben.

**Start** (`next` → `in-progress`):

- [slice-824](../done/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) (legt `PrincipalRef` in
  diesem Paket an) liegt in `done/`. Auf [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md)
  wartet er nicht
  (Entscheidung des Nutzers vom 2027-01-01).
- Kein Slice in `in-progress/` ändert `.a-check.yml`. Das betrifft 824, 541, 839,
  [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md) und
  [slice-823](../open/slice-823-regel-kennungen-im-befund-von-architecture-check.md).
- In höchstens drei anderen Arbeitsbäumen wird gearbeitet.

Der Nutzer hat Planung und Bau am 2027-01-01 freigegeben. Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine
Bedingung; der Slice setzt nichts aus ihren offenen Lieferungen voraus.

**Bindung nach außen:** in `done/`, bevor 539 und 540 beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die Gegenseite braucht mehr als die Zustände aus `SPEC-652` Nr. 2; dann geht der dritte
  Liefer-Punkt in einen eigenen Slice.
- `in-progress` → `open`: Ein Typ ist nach der Spezifikation nicht eindeutig; der Architect präzisiert sie vorher.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Gegenseite und `blf-decision` können verschieden antworten. 539 und 540 fahren dieselben Fälle; weicht `blf-decision`
  ab, entscheidet die Spezifikation. — **Ausgang:** bei der Closure.
- 539 oder 540 braucht eine Änderung an einem Typ, gegen den schon jemand baut. Vor dem ersten Release ist das zulässig;
  der Signaturstand zeigt sie. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). `BEO-ALL/fake-eines-ports-ohne-vertragslauf` gilt für die Gegenseite, sie läuft
deshalb unter E-1 bis E-5.

Alle berührten Sub-Areas GF.

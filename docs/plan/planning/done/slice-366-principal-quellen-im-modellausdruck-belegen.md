# Slice slice-366: Principal-Quellen im Modellausdruck belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-460` Nr. 3 b) und d) · `SPEC-384` Nr. 2 d) und Nr. 4 c) · `SPEC-385` Nr. 3 und
Nr. 4 · `SPEC-382` Nr. 3 und Nr. 6 · `SPEC-386` Nr. 4 a) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-366.

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Fälle belegen, dass eine Bedingung des Modells `principal.principalId`, `principal.principalType` und
`principal.systemRoles` nach `SPEC-460` Nr. 3 b) und `SPEC-385` Nr. 3 liest: in der Entscheidung, im Prüffall und
im Vergleich eigener Vorteile. Die Anwenderdokumentation nennt die Quellen und die zulässigen Ausdrücke.

**Ist, geprüft am 2026-12-25:** [slice-308](../done/slice-308-sammlungs-regelausdruecke-anbinden.md) hat Parser,
Typprüfung und Auswertung gebaut. `principal.issuer` ist in der Entscheidung belegt, die Annahme aller vier Quellen in
`ModelPackageReadTest`. Der Hauptcode bleibt; ein roter Fall ist eine Planänderung.

**Herkunft:** Abweichungen aus
[slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6 (Verifikation
A-2). Die Proben P77, P80 und P81 dort gehen in den Zellen P1, P2, P5 und P10 auf.

**Änderungsvergleich:** `principal.*` ist dort offen (`SPEC-386` Nr. 4 a)). `MutationModelComparison` behandelt jeden
Namen dieser Quelle gleich; Zelle P8 belegt es für `systemRoles`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine weiteren Operatoren oder Typen im Ausdruck —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Das Modell der Installation und die Abweisung von `principal.systemRoles` darin (`SPEC-384` Nr. 8) —
  [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md), Zelle K5: Bis dahin gibt es keinen Weg,
  ein
  solches Modell zu prüfen.
- Kein weiterer Bezeichnerraum für Regelpakete — nur die Quellen, die `SPEC-460` Nr. 3 b) nennt, werden lesbar; ein
  Bezeichner eines Regelpakets folgt weiter seiner Form.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung und Prüffall: Jede Zelle aus §3 hat ihren Fall und wird unter ihrer Mutation rot.
- [x] Kommentare: Die Grenzen in `ModelDecisionTest` und an „Principal ohne Eintrag hat keine Identitaet“ in
      `ModelCaseReadTest` sagen nicht mehr, der Parser nehme die Quellen nicht an.
- [x] Anwenderdokumentation: `autorisierung-einrichten.md` nennt Quellen, Funktionen und Literale, wie das Modell sie
      annimmt.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b). — Exit 0 auf `0ea28dea3` und, gemeinsam
      mit slice-296, auf `2ea2ea2e3`; kein eigener Auslöser. Auf `main` nach dem Merge, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/test/` (`ModelDecisionTest`, `ModelCaseReadTest`, `ChangeKindGuardTest`, `DecisionFixture`) | update | Zellen P1 bis P8 und P10; `DecisionFixture.subject` nimmt Systemrollen und den Typ des Principals entgegen |
| `blf/testing/blf-testing/src/test/` (`ModellSystemrolleTest`) | neu | Zelle P9: Autorisierungsschritt mit ausgelieferter Policy und `SystemRoleProvider` |
| `docs/user/autorisierung-einrichten.md` | update | Quellen, Funktionen und Literale, wie das Modell sie annimmt; Wortlaut zu F-4 im [Planreview](../../../reviews/2026-12-25-slice-366-plan-review.md), ohne Baustand und Planung |
| `harness/sensors/test.md` | update | Testbindung der Policy-Fragen |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel aus den Läufen |

**Matrix:**

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `eq(principal.principalId, …)` mit eigener und fremder Kennung, als Erlaubnis und als Verbot neben einer Erlaubnis | Erlaubnis `ALLOW` bzw. `DENY`; Verbot `DENY` bzw. `ALLOW` | Unit | `principalId` liest `issuer` |
| P2 | `eq(principal.principalType, "USER")`, mit `call`: gleicher und anderer Typ; als Erlaubnis und als Verbot | wie P1 | Unit | `principalType` liest `principalId` |
| P3 | wie P2, Principal mit Typ `USER`, aber ohne `call`; dazu `exists(principal.principalType)` | Bedingung unbekannt: Erlaubnis `DENY`, Verbot `DENY` | Unit | Bindung von `principalType` an `call` entfällt |
| P4 | mit `call`, aber ohne Typ am Principal | `eq` unbekannt: Erlaubnis `DENY`, Verbot `DENY`; `exists` falsch | Unit | fehlender Typ als leerer Text |
| P5 | `containsItem(principal.systemRoles, "security-officer")`, mit der Systemrolle und ohne; als Erlaubnis und als Verbot | mit: `ALLOW`, Verbot `DENY`; ohne: `DENY`, Verbot `ALLOW` | Unit | `systemRoles` immer leer |
| P6 | ohne Systemrolle; `security-officer` steht in `call.permissions` und als Berechtigungsname einer Katalogrolle | `DENY` | Unit | `systemRoles` liest `call.permissions` |
| P7 | Frage eines Prozesses, Erlaubnis für ihn, dazu ein Verbot ohne `process` über je eine der drei Quellen | `DENY` | Unit | fehlender Principal gilt als leerer Wert |
| P8 | eigene Änderung schafft den Weg zu einer Erlaubnis mit P5 als Bedingung; dasselbe als Verbot | Erlaubnis `OWN_ADVANTAGE_REJECTED`; Verbot zulässig | Unit | `principal.*` im Vergleich nicht offen |
| P9 | Autorisierungsschritt, aktives Modell mit der Erlaubnis aus P5; der Provider teilt die Rolle zu und entzieht sie vor der nächsten Entscheidung; eine Aktion, die nicht vorbehalten ist | erst `ALLOW`, dann `ACCESS_DENIED` | Unit | Systemrollen über die Entscheidung hinaus gehalten; Rollen nicht an den Port gegeben |
| P10 | Prüffälle über `checkCandidate` zu P1, P2, P3 und P5; dazu ein Principal, den `principals` nicht führt | Ergebnis je Fall gleich der Entscheidung; ohne Eintrag keine Systemrolle | Unit | `systemRoles` des Falls nicht übernommen |

Die Menge der Systemrollen ist geschlossen und führt allein `security-officer` (`SPEC-382` Nr. 3). Einen Principal mit
mehreren gibt es nicht; unbekannte und doppelte Einträge im Prüffall weisen `ModelCaseReadTest` und
`ModelCaseSetsTest` schon ab.

**Mutationen:** Lauf am 2026-12-25 auf `9b9b99cc5` in einer Wegwerfkopie, der Grundlauf war grün. Jede Mutation der
Matrix wurde an einem Fall ihrer Zelle rot. Dazu rot: `systemRoles` liest die Berechtigungsnamen der Katalogrollen (P6),
der fehlende Principal gilt allein bei `principalType` als leerer Wert (P7), und ein nicht geführter Principal
erhält die Systemrolle eines anderen Eintrags (P10).

**Dritter Kommentar:** Auch der Fall „Bedingung liest fields der Anfrage und scheitert an fremder Textform“ in
`ModelDecisionTest` sagte, der Leser nehme `resource.offerId` und `resource.relationTypeId` nicht an. Er tut es; der
Kommentar nennt jetzt allein, was der Fall liest.

**Satztabelle:**

| Satz | Zellen |
|---|---|
| `SPEC-460` Nr. 3 b) | P1, P2, P5; `principal.issuer`: Bestand |
| `SPEC-460` Nr. 3 d) | Bestand: `CollectionDateExpressionsTest`, `ModelPackageReadTest` |
| `SPEC-385` Nr. 3 | P3, P7 |
| `SPEC-385` Nr. 4 | P4 |
| `SPEC-382` Nr. 3 und Nr. 6 | P5, P6, P9; Ausfall des Providers: Bestand in `SecurityTest` |
| `SPEC-384` Nr. 2 d) | Bestand: `ModelPackageReadTest`, „Bedingungen mit jeder Quelle …“ |
| `SPEC-384` Nr. 4 c) | P10 |
| `SPEC-386` Nr. 4 a) | P8 |
| `SPEC-384` Nr. 8 | Ausnahme: [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md), K5 |
| DoD Entscheidung und Prüffall / Kommentare / Anwenderdokumentation | P1 bis P10 / Review / Review gegen `ModelExpressionTypesTest` und `ModelExpressionValuesTest` |

- Die Untergrenzen von `blf-model` und `blf-policy` gelten weiter; wer Code ändert, bringt die Fälle mit
  (`wave-011-testabdeckung` §5).
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md),
[slice-377](../done/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md) und
[slice-308](../done/slice-308-sammlungs-regelausdruecke-anbinden.md) liegen in `done/`. Der Slice ändert keinen
Hauptcode und darf neben slice-296, slice-280 und slice-434 laufen. Nach dem Zusammenführen fahren die Test-Einheiten
mit ungültigem Stempel neu. Das [Planreview](../../../reviews/2026-12-25-slice-366-plan-review.md) ist eingearbeitet.
Der Nutzer hat den Bau am 2026-12-25 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Fall wird rot und verlangt Hauptcode in `blf-policy`; der Planner ergänzt §3 und
  den Start.
- `in-progress` → `open` (blockiert): Ein Fall wird rot, weil die Spezifikation eine Lage offen lässt; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall wird rot, weil die Auswertung abweicht. Dann braucht der Slice Hauptcode in `blf-policy`; er wartet auf
  jeden Slice, der dort ändert. — **Ausgang:** entfallen. Alle Fälle waren am unveränderten Hauptcode grün und unter
  ihren Mutationen rot; die Verifikation hat das mit eigenen Mutationen bestätigt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Closure am 2026-12-25.** Fälle belegen, wie eine Bedingung des Modells `principal.principalId`,
`principal.principalType` und `principal.systemRoles` liest: in der Entscheidung, im Prüffall und im Vergleich eigener
Vorteile. Die Anleitung zur Autorisierung nennt Quellen, Funktionen und Literale so, wie das Modell sie annimmt. Der
Hauptcode ist unverändert.

- **Nach dem Merge:** `make gates` auf `main`; das Häkchen in §2 folgt dort.
- **Was hat funktioniert:** Der Planreview hielt den Plan gegen den Code und nicht nur gegen die Spezifikation. Er
  machte aus einem Bau-Slice einen Beleg-Slice, bevor jemand den Parser anfasste.
- **Was ging anders als geplant:**
  - Der Plan nannte als ersten Liefer-Punkt einen Fehler im Parser, den slice-308 schon behoben hatte. Der dritte
    Liefer-Punkt, das Modell der Installation, liegt bei
    [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) (Planreview F-1 und F-2).
  - Ein dritter Kommentar in `ModelDecisionTest` war ebenso überholt (§3).
- **Review und Verifikation:** beide nicht blockierend
  ([Review](../../../reviews/2026-12-25-slice-366-review.md),
  [Verifikation](../../../reviews/2026-12-25-slice-366-verifikation.md)). F-1, V-1 und V-2 sind eingearbeitet. Die
  Verifikation fuhr 18 eigene Mutationen, alle rot auf JDK 21 und 25.
- **Läufe:** `make gates` auf `0ea28dea3` mit Exit 0, samt `make test`. Danach ging der Zweig in slice-296 auf; dort
  endete `make gates` auf `2ea2ea2e3` und `make spec-abdeckung` nach dem letzten Merge von `main` auf `ca40907ce` mit
  Exit 0.
  `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.
- **E2E:** kein eigener Lauf nötig; beide Targets liefen auf `2ea2ea2e3` mit slice-296.
  Der Diff dieses Slice ändert Testquellen von `blf-policy` und `blf-testing`, `harness/sensors/test.md`,
  `docs/` und `stempel/`. Nichts davon ist ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
- **Lerneintrag, benannte Lücke:** Der Plan vom 2026-12-11 beschrieb einen Kern als offen, den slice-308 am 2026-12-21
  gebaut hat. slice-308 zog weder diesen Plan noch die Anleitung und die Kommentare nach, die das Alte sagten. Ohne
  Planreview hätte der Bau mit einer Änderung am Parser begonnen, die niemand braucht.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Liegt zwischen Plan und Start ein Slice, der dieselben
  Dateien ändert, prüft der Planner das „Ist“ am Code neu und trägt das Datum ein. Schließt ein Slice, sucht er in
  `open/`, Anleitung und Testkommentaren nach dem Verhalten, das er geändert hat.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** neu [Plan zu
  Gebautem](../observations/BEO-ALL/offener-plan-beschreibt-schon-gebauten-code/evidence/slice-366.md) (Planreview
  F-1); Belege zu [Kommentar neben dem
  Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-366.md) und [Satz ohne
  Zeile](../observations/BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle/evidence/slice-366.md) (V-1). F-1 des
  Reviews und V-2 ohne Eintrag: im Slice behoben.
- **Folge-Slice:** [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md), Zelle K5; dessen Plan
  nennt diesen Slice als Vorgänger.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slice und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiko aus §6:** entfallen, Begründung dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Tests
von `blf-policy` und `blf-testing` und die Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.

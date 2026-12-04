# Slice slice-183: Lücken der IAM-Vertragsfälle: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-501` · `SPEC-500` · `SPEC-358` · `SPEC-450` · `SPEC-299` · `SPEC-304` · `SPEC-300`

**Verantwortlich:** open-iam-w1 (Zweig slice-183)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-152` bei den Fällen `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09` und `TGT-CT` als
„Architect-Frage, Träger offen“ benannt statt gebaut hat, stehen in der Spezifikation fest, und Fälle, Doubles und
Sichtbarkeit in `blf-testing` und `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der
Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)); wo es schweigt,
schärft die Spezifikation und kennzeichnet die Lesart. Die Lücken (Quelle: Plan `slice-152` §3, Spalten „Spec-Lücken“
1 bis 9 und die Frage zur Sichtbarkeit; die Verifikation `docs/reviews/2026-12-04-slice-152-verifikation.md` V-3
nennt den fehlenden Träger):

1. `REF-CT-03` (`SPEC-501` Nr. 11): ob das Paar mit Attributtyp als OID und das mit maskiertem Komma als wahrer Fall
   „dieselbe Schreibweise“ ist; ein OID-Typ ohne Schema-Kenntnis ist nach `SPEC-501` Nr. 4 c) nicht als derselbe
   erkennbar. Der Fall führt das OID-Paar heute als Teil-Vermerk.
2. `REF-CT-02` (`SPEC-501` Nr. 6): der Ausgang je Reference nach `STOP` aus `lockShared`; `ReferenceOutcome` kennt
   keinen Wert dafür, der Fall verlangt allein „kein schreibender Aufruf“.
3. `SourceRecord.position` (`SPEC-358` Nr. 1): Beginn, Schritt und Eindeutigkeit der Zählung; der Fall ordnet nach
   `position` und prüft sie nicht.
4. `SRC-CT-03` (`SPEC-500`): der Code beim Abbruch während des Lesens; der Fall verlangt einen der vier
   `SOURCE_*`-Codes, nicht einen bestimmten.
5. Form des Aufbaus für einen Driving Adapter (`SPEC-299` Nr. 2 d), `SPEC-304` Nr. 1): wie der Aufrufer dem Harness
   Principal, Mandant, Aussteller und Konfiguration übergibt und wie der Harness einen `IssuerRejectionPort` übergibt
   und seine Aufrufe liest, damit die Aufruf-Hälfte von `ISO-09` baubar wird; dazu, was als Begründung der
   Konfiguration „alle“ zählt (`SPEC-300` Nr. 2 e): leer, Leerzeichen). `AdapterCall` und `DrivingAdapterHarness` sind
   heute Bau-Setzung von `slice-152`. Der Entscheid zu dieser Lücke ist **gemeinsam mit Lücke 1 von
   [slice-197](../done/slice-197-luecken-der-rollen-zuweisungs-angebots-und-grant-ports-architect-entscheid-danach-faelle.md)
   zu treffen**: die Form der Mittel des Aufrufers im Aufbau der Rollen-, Zuweisungs-, Angebots- und Grant-Ports
   (Zustand lesen, verstellbare Uhr, `IamBackgroundWorkPort`); beide betreffen dieselbe Stelle der Spezifikation
   (`SPEC-299` Nr. 2 d)). Die Reste, die auf diesen Entscheid warten, trägt
   [slice-202](../open/slice-202-reste-der-ports-von-zugriff-und-rollen-zustand-lesen-zeitsteuerung-mandanten-szenario-und-grant-berechtigung.md);
   dieser Slice entscheidet allein, `slice-202` baut.
6. `TGT-CT-04` (`SPEC-450` Nr. 10): die Zahl der Aufrufe von `beforeWrite` je `apply`; ein Ziel mit einem Aufruf
   macht „STOP beim zweiten Aufruf“ zum Teil-Fall.
7. `TGT-CT-01` (`SPEC-450` Nr. 5 gegen Nr. 7): bei mehr als einem Treffer `MATCH_AMBIGUOUS`, ob zusätzlich `failure`
   mit `AMBIGUOUS` steht; der Fall prüft `failure` dort nicht.
8. `TGT-CT-06` (`SPEC-450` Nr. 10): das Ergebnis der Wiederholung (`ALREADY_PRESENT` oder `ACCEPTED`); der Fall prüft
   es nicht.
9. `REF-CT-01` (`SPEC-501` Nr. 5): der Wert von `ReferenceHolder.value` des Eintrags an `formerDn` und der Vergleich
   „nach der Matching-Rule des Attributs“, für den kein Eintrag in anderer Schreibweise einen Fall hat.
10. Sichtbarkeit von `runCases`, `oracle` und `ContractCase` in `blf-testing` (`internal`) und die Kopie `IamCases.kt`
    in `open-iam-testing`: öffentlich machen (die Kopie entfällt) oder die Kopie behalten und per Test an die Vorlage
    binden; die Kopie driftet, bis es entschieden ist.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-185` führt die Szenarien der Driving Ports des Audits und
der Aussteller und nennt `ISO-08` und `ISO-09` als `slice-152` zugehörig; die Form des Aufbaus (Lücke 5) trägt er
nicht. `slice-187` trägt G-8 (`ISO-01` des Ports `audit-key` und die Liste der Isolationsfälle in `SPEC-304` Nr. 1) an
derselben Stelle der Spezifikation; beide Entscheide gehören zusammen, die Lücken sind verschieden. `slice-173` und
`slice-182` nennen keine dieser Lücken. Die Angleichung von `ProvisioningTarget` (`checkMapping`, `listAccounts`,
`runDate`, `lockShared`, `attributes`) trägt `wave-005-iam`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Fälle, die `slice-152` gebaut hat — sie bleiben; dieser Slice trägt nur, was dort mangels Festlegung als
  Teil-Fall oder als „benannt statt gebaut“ steht.
- Die Audit-Hälfte von `ISO-09` (`ISSUER_TENANT_REJECTED`, `ISSUER_REJECTION_LIMIT`, Sammelereignis) — sie braucht die
  Umsetzung von `IssuerRejectionPort` in `blf-security` (`wave-004-kern`) und `slice-179`; hier allein die
  Aufruf-Hälfte.
- Die Fälle, die Typen von `open-iam-api` verlangen (`TGT-CT-07` bis `-10`, `-13`, `-15`, Rest von `-11`, `-12`, `-14`)
  — `wave-005-iam`.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Lücken 1 bis 10 stehen fest: 1 bis 4 und 6 bis 9 in `SPEC-501`, `SPEC-358`, `SPEC-500` und `SPEC-450`, 5 in
      `SPEC-299` Nr. 2 d) bzw. `SPEC-304` Nr. 1 (zusammen mit Lücke 1 von `slice-197`), 10 als Entscheid zur
      Sichtbarkeit (Architect, Lastenheft zuerst, mit Lesart-Kennzeichnung je Lücke).
- [ ] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls in `open-iam-testing` bzw.
      `blf-testing` mit einer Verletzung, die ihn und nur die Fälle färbt, die dieselbe Zusage prüfen; die Teil-Vermerke
      von `slice-152` fallen weg, wo die Festlegung sie schließt; die Sichtbarkeit folgt dem Entscheid zu Lücke 10, und
      bleibt die Kopie `IamCases.kt`, bindet ein Test sie an die Vorlage.
- [ ] Doku und Register: Teil-Vermerke in `docs/developer/bauen-und-testen.md` nachgezogen, die Zeile von
      `make contract-test` in `harness/README.md` bei geänderter Bindung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-501`, `SPEC-358`, `SPEC-500`, `SPEC-450`, `SPEC-299`, `SPEC-304`; nicht dieser Lauf |
| `iam/testing/open-iam-testing/src/main`, `src/test` | update | Fälle `REF-CT`, `SRC-CT`, `ISO-09`, `TGT-CT`, Aufbau des Driving Adapters, Doubles und Katalog der Verletzungen |
| `blf/testing/blf-testing/src/main` | update | nur, wenn der Entscheid zu Lücke 10 `runCases`, `oracle` und `ContractCase` öffentlich macht |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 1 bis 10, `slice-152` liegt in
`done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` oder `blf-testing` ändert, liegt in
`in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei Familien
  (Referenzen, Quelle, Driving Adapter, Ziel); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-152` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als ein Fall von `slice-152` sie auslässt oder liest; Fälle und Doubles
  von `slice-152` sind dann nachzuziehen — **Ausgang:** bei Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa die Zahl der `beforeWrite`-Aufrufe bei einem Ziel mit einem
  Aufruf); sie steht als Teil-Vermerk statt als Fall — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-152` stehen hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

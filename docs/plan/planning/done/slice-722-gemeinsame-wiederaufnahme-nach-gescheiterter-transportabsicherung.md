# Slice slice-722: Gemeinsame Wiederaufnahme nach gescheiterter Transportabsicherung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) d), f)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 d) · `SPEC-483` Nr. 6 · `SPEC-139` (Gründe, gelesen) · `SPEC-155`
(`PROV-E2E-003`, gelesen)

**Verantwortlich:** Claude (Implementer), Zweig slice-722.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Nach dem Erneuern eines Zertifikats nimmt eine berechtigte Person alle betroffenen Aufträge eines Ziels der
IAM-Provisionierung mit einer Entscheidung wieder auf, statt jeden einzeln.

**Herkunft:** am 2026-12-24 mit dem Text zum Warten bei gescheiterter Transportabsicherung angelegt; für `iam` bleibt
der dauerhafte Fehler, allein die gemeinsame Wiederaufnahme wird weiter. Der Operator hat den Bau am
2026-12-24 freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung von `ProvisioningOrderPort` in `src/main` und `PROV-E2E-003` —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md); heute gibt es allein den
  Vertrag
  und sein Double.
- Warten in anderen Fachdomänen — [slice-721](../open/slice-721-warten-auf-ein-nicht-gesichertes-ziel.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Vertrag:** Die Szenarien von `resumeTarget` und das KDoc am Port nennen beide Gründe; WA-1 bis WA-3 sind
      grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [x] Bestand: Die übrigen Szenarien von `ProvisioningOrderPort` bleiben unverändert grün.
- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `57beaa544` und auf `main` (`2d522be3e`), siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt` | update | KDoc von `resumeTarget`: beide Gründe |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ResumeTargetScenarios.kt` | update | WA-1 bis WA-3; Menge in `effect` |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryOrderBatch.kt`, `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderCatalog.kt` | update | Menge des Doubles, drei neue Verletzungen |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ViolationTests.kt` | update | `@spec` am Fall der Verletzungen von `resumeTarget` |
| `docs/user/ziele-und-quellen.md` | update | Schritt 3 unter „Entscheiden“: auch `TRANSPORT_NOT_SECURED`, nachdem die Ursache behoben ist |
| `spec/architecture.md` | update | `resumeTarget`, Diagramm und Text: beide Gründe wie in `SPEC-483` Nr. 6 |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt, Stempel der gefahrenen Einheiten |

`harness/README.md` und `harness/sensors/contract-test.md` nennen die Menge von `resumeTarget` nicht und bleiben
unverändert (P-6 des Plan-Reviews).

Alle Zellen laufen als Vertragsfälle in `make contract-test`.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| WA-1 Menge | `SPEC-483` Nr. 6, `POR-SC-07` | Aufträge eines Ziels in `QUARANTINED` mit `RETRIES_EXHAUSTED` und mit `TRANSPORT_NOT_SECURED`, beide mit Zählern über 0: je `RESUMED` ohne Code, `RECONCILING`, beide Zähler 0, Version um eins höher | Neu `SET_ONLY_RETRIES_EXHAUSTED`: allein `RETRIES_EXHAUSTED` zählt |
| WA-2 Übrige Gründe | `SPEC-483` Nr. 6, `POR-SC-07` | Je ein Auftrag mit jedem der zwölf übrigen Gründe der Tabelle in `SPEC-139`: unverändert, nicht genannt. `CONNECTOR_PERMANENT_FAILURE` entfällt dort als Grund, es ist ein `ErrorCode` | Neu `SET_ALL_PERMANENT_REASONS`: jeder Grund mit dem Audit-Ergebnis `PERMANENT_FAILURE` zählt; Bestand `SET_IGNORES_REASON` |
| WA-3 Überholt | `SPEC-119` Nr. 3 d), `POR-SC-07` | Überholter Auftrag mit `TRANSPORT_NOT_SECURED`: bleibt unverändert `QUARANTINED`, die Antwort nennt ihn mit `REJECTED` | Neu `SUPERSEDED_TRANSPORT_RESUMED`: allein dieser wird aufgenommen; Bestand `SUPERSEDED_RESUMED` |

Die drei neuen Verletzungen stehen in `BatchDefect` und in `ProvisioningOrderCatalog.batches`, je mit genau
`POR-SC-07`. Grenze der Teststufe: `PROVISIONING_DECISION` und der Code `PROVISIONING_RESUME_REJECTED` sind am Vertrag
nicht beobachtbar (Grenze `NO_RESUME` von `POR-SC-07`); beides belegt `PROV-E2E-003` in
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-119` Nr. 3 d), Menge und Wirkung am Auftrag | WA-1, WA-2 |
| `SPEC-119` Nr. 3 d), überholter Auftrag bleibt, `REJECTED` | WA-3 |
| `SPEC-119` Nr. 3 d), `PROVISIONING_DECISION` mit `RESUMED` und `REJECTED`, Code `PROVISIONING_RESUME_REJECTED`, zuerst lesen | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), `PROV-E2E-003` (Zelle SW-1) |
| `SPEC-119` Nr. 3 d), Satz „Prüfung“: `SEC-18` | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), Zellen SW-2 und SW-3 |
| ebenda: `PROV-E2E-003` | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), vollständig |
| ebenda: `LC-E2E-014` | [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) |
| `SPEC-483` Nr. 6 a), b), c) und e): Berechtigung, leere Menge, nicht lesbare Aufträge | Bestand: `POR-SC-08`, `POR-SC-09` (leere Menge ohne Identität); Codes an der Umsetzung: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), SW-1 bis SW-3 |
| `SPEC-483` Nr. 6 d), eigene Person | Bestand: `POR-SC-09`; Ereignis am Audit nicht am Vertrag beobachtbar |
| `SPEC-483` Nr. 6 f), Bedingung entscheidender Handlungen nach der Berechtigung | Bestand: `POR-SC-09`; Ereignis wie bei d) |
| Wiederholung mit derselben `commandId` | Bestand: `POR-SC-10` |

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Grund | `RETRIES_EXHAUSTED` · `TRANSPORT_NOT_SECURED` · je einer der zwölf übrigen |
| Auftrag | aktuell · überholt; dieses · anderes Ziel; `QUARANTINED` · jeder andere Zustand |

Erwartung je Zelle, alle in `POR-SC-07`, nach `SPEC-483` Nr. 6 und `SPEC-119` Nr. 3 d):

| Grund | `QUARANTINED`, aktuell, dieses Ziel | überholt | anderes Ziel | anderer Zustand |
|---|---|---|---|---|
| `RETRIES_EXHAUSTED` | aufgenommen (WA-1) | `REJECTED`, unverändert (WA-3) | unverändert, nicht genannt | unverändert, nicht genannt |
| `TRANSPORT_NOT_SECURED` | aufgenommen (WA-1) | `REJECTED`, unverändert (WA-3) | unverändert, nicht genannt | unverändert, nicht genannt |
| die zwölf übrigen | unverändert, nicht genannt (WA-2) | nicht gefahren: schon der Grund schließt aus | nicht gefahren, ebenso | nicht gefahren, ebenso |

Ziel und Zustand laufen je mit beiden Gründen. Ihre Verletzungen im Katalog (`SET_ALL_TARGETS`, `SET_IGNORES_STATE`)
wirken auf beide Gründe; dass die Zellen mit `TRANSPORT_NOT_SECURED` für sich tragen, belegen zwei Mutationen in der
Wegwerfkopie: anderes Ziel bzw. anderer Zustand zählt allein bei diesem Grund.

**Mutationen in der Wegwerfkopie** auf dem Commit mit dem Code (Betreff „slice-722: resumeTarget nimmt auch Aufträge mit
gescheiterter Transportabsicherung gemeinsam auf“), am Double, je mit dem roten Fall; ohne Mutation sind alle Fälle
grün:

| Zelle | Mutation | Rot |
|---|---|---|
| WA-1 | allein `RETRIES_EXHAUSTED` zählt; allein `TRANSPORT_NOT_SECURED` zählt | `POR-SC-07`; `POR-SC-07` bis `POR-SC-10` |
| WA-2 | alle Gründe mit `PERMANENT_FAILURE` zählen; je einer der zwölf übrigen zählt zusätzlich (zwölf Läufe) | je allein `POR-SC-07` |
| WA-3 | der überholte Auftrag wird allein bei `TRANSPORT_NOT_SECURED` bzw. allein bei `RETRIES_EXHAUSTED` aufgenommen | je allein `POR-SC-07` |
| anderes Ziel | es zählt allein bei `TRANSPORT_NOT_SECURED`; allein bei `RETRIES_EXHAUSTED` | `POR-SC-07`; `POR-SC-07` bis `POR-SC-09` |
| anderer Zustand | er zählt allein bei `TRANSPORT_NOT_SECURED`; allein bei `RETRIES_EXHAUSTED` | `POR-SC-07`; `POR-SC-07` und `POR-SC-10` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat WA-1 bis WA-3 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. Erfüllt am 2026-12-24
([Bericht](../../../reviews/2026-12-24-slice-722-plan-review.md)); seine Befunde sind in diesen Plan eingearbeitet.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `ProvisioningOrders.kt` oder
`ResumeTargetScenarios.kt`, und der Operator hat den Bau freigegeben. Er wartet nicht auf die Eröffnung der Welle,
weil er allein Vertrag und Double ändert.

**Bindung nach außen:** in `done/`, bevor der Teil von
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, der
`ProvisioningOrderPort` umsetzt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vertrag verlangt eine Änderung an
  `ProvisioningOrderView` oder `ResumeResult`.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis slice-512 gibt es keinen produktiven Aufruf; der Gewinn für den Betrieb entsteht erst dort. — **Ausgang:**
  eingetreten, wie erwartet. Träger ist
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
  mit der Umsetzung von `ProvisioningOrderPort` und den Zellen SW-1 bis SW-3.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure, 2026-12-24.** Der Vertrag von `resumeTarget` nimmt neben `RETRIES_EXHAUSTED` auch Aufträge mit
`TRANSPORT_NOT_SECURED` gemeinsam wieder auf. Im Betrieb nutzbar ist das erst mit der Umsetzung des Ports in slice-512.

- **Was hat funktioniert:** Der Plan-Review fand vor dem Bau Zellen auf der falschen Teststufe und eine Mutation, die
  schon vorher rot war (P-1 bis P-3). Review und Verifikation fanden danach keinen Fehler am Code.
- **Was ging anders als geplant:** Matrix und Erwartung je Zelle kamen erst mit `370420cca` in §3, also nach dem
  Übergang nach `in-progress/`, aber vor dem Code (`5ed66b356`). Der Slice ging direkt von `open/` nach `in-progress/`.
  Die DoD verlangt die Matrix vorher; nachzuarbeiten ist nichts (V-2).
- **Berichte:** [Plan-Review](../../../reviews/2026-12-24-slice-722-plan-review.md), P-1 bis P-6 eingearbeitet.
  [Review](../../../reviews/2026-12-24-slice-722-review.md): 1 INFO, nicht merge-blockierend.
  [Verifikation](../../../reviews/2026-12-24-slice-722-verifikation.md): Liefer-Punkt bestätigt, 1 LOW, 1 INFO.
- **Befunde:**
  - V-1, Satztabelle unvollständig: behoben. §3 nennt jetzt den Satz „Prüfung“ aus `SPEC-119` Nr. 3 d) und
    `SPEC-483` Nr. 6 d) und f). `SEC-18` hatte keinen Slice; jetzt trägt ihn slice-512.
  - F-1, Verweisziel ohne das genannte Beispiel: behoben. Die Anleitung
    [TLS-Verbindungen betreiben](../../../user/betrieb-transportabsicherung.md#abgelaufenes-zertifikat-der-gegenstelle)
    führt das abgelaufene Zertifikat und die gemeinsame Wiederaufnahme und sagt, dass die Umsetzung noch fehlt.
- **Lerneintrag, benannte Lücke:** Für `SEC-18`, den Prüffall der Spezifikation zur Wiederaufnahme ohne oder mit
  teilweiser Berechtigung, war kein Slice vorgesehen. Sichtbar wurde das erst am Satz „Prüfung“ der zitierten Stelle,
  den die Satztabelle ausließ. Geschlossen ist die Lücke mit SW-2 und SW-3 in slice-512. Eine Regel, dass die
  Satztabelle auch diesen Satz je Kennung führt, ist damit nicht eingetragen; darüber entscheidet die Wellen-Closure.
- **Beobachtungs-Register:** Belege zu
  [Nachweis ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-722.md) (V-1) und
  [Anleitung](../observations/BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht/evidence/slice-722.md)
  (F-1).
  V-2 ohne Eintrag: `BEO-ALL/plan-nach-code` meint einen Plan nach dem Code, hier stand er davor.
- **E2E an der Closure:** entfällt, der Diff enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
- **Stempel:** `stempel.sh check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- **Lauf auf `main`:** `make gates` Exit 0 auf `2d522be3e`, dem Merge dieses Slice.
- **Risiken aus §6:** eines, eingetreten mit Träger.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-24 gegen das
[Register](../observations/README.md). Für den Bau gelten:

- `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (offen): Heute gibt es allein das Double. WA-2 nennt deshalb jeden
  Grund einzeln, damit die Umsetzung in slice-512 dieselbe Menge trifft.
- `BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (offen): `REJECTED` hat mehrere Ursachen, und der
  Vertrag zeigt den Code nicht. In WA-3 ist der Principal berechtigt, und der Auftrag betrifft nicht die eigene Person.
- `BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (offen): Die zwölf Gründe in WA-2 hält kein Lauf gegen
  `SPEC-139`; das Review vergleicht beide Listen.
- `BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` und
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation` (verkörpert): getroffen durch P-1 bis P-4 des Plan-Reviews und
  in §3 behoben.

Alle berührten Sub-Areas GF.

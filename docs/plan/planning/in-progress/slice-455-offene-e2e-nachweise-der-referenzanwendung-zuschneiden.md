# Slice slice-455: Offene E2E-Nachweise der Referenzanwendung zuschneiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** [`SPEC-085`](../../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)
(`E2E-007`, `E2E-011`, `E2E-053`) ·
[`SPEC-304`](../../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) (`TEN-E2E-004`) ·
[`SPEC-384`](../../../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung)
Nr. 2 f) ·
`SPEC-004` j) · `SPEC-545` Anm. 12 Nr. 6.

**Verantwortlich:** Codex (Architect, Zweig `slice-455`).

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect legt den Zuschnitt und die Träger für die konkret fehlenden Nachweise der Referenzanwendung
aus [slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) §7 fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Assertions und fachliche Änderungen gehören in die Träger, die der Architect in §2 benennt.
- Die übrige Fallinventur aus slice-429 bleibt der Beleg des Nachtaggens. Eine technische Variante oder ein
  Teilbeleg begründet für sich keine weitere Pflichtzeile des Katalogs.
- Form und Verlinkung von Vertragsfall-Kennungen führen
  [slice-450](../open/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) und
  [slice-451](../open/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Objektmutation und Löschung.** Die Satztabelle ordnet `E2E-007` den Konkurrenzfall aus `DurchstichTest.kt`
      und das Rücklesen des Gewinnerwerts samt aktueller Objektversion nach Erfolg und Versionskonflikt zu. Für
      `E2E-011` vergleicht sie die Löschprobe mit der Nutzlast- und Auditvorgabe sowie der vollständigen Form des
      Löschprotokolls. Für `TEN-E2E-004` grenzt sie die geprüften direkten Modulaufrufe vom Nachweis über den
      Mandanten-Löschlauf ab, der alle betroffenen Modulbestände über Frist und Gruppen erreicht. Jede nach dem
      Abgleich fehlende Pflicht erhält einen Träger.
- [ ] **Aktivierung und Neuberechnung.** Die Satztabelle für `E2E-053` ordnet den bestehenden Aktivierungs-,
      Prozessabbruch- und Prioritätsfällen ihre Schritte und Orakel je Komposition zu. Sie weist die fehlende Folge
      für den alleinigen Stand 1 nach Aktivierungsfehlern vor Commit und beim Audit, mit Prozessabbruch nach der
      ersten festgeschriebenen Gruppe und Wiederaufnahme, gesondert aus. Sie prüft auch die Gegenproben für
      Regelentfall, fehlenden gepinnten Stand und vollständig ausgelassene Ergebnisse ohne Objektmutation.
      Jede fehlende Pflicht erhält einen Träger. Der Zuschnitt hält die Auftrags- und Abschlussorakel für T1, T2
      und T3 einschließlich der offenen Einträge je Stand.
- [ ] **Policy-Graph.** Die Satztabelle zu `SPEC-384` Nr. 2 f) trägt die Gegenprobe als Pflicht-Orakel. Dieselbe
      wirksame Rolle und ein erreichbares Ziel gleichen Typs bleiben erhalten. Nur das geprüfte Zielattribut
      wechselt zwischen Übereinstimmung und Abweichung. Erwartet sind `ALLOW` und `DENY` ohne wirksames
      Quellenverbot. Ort und Träger der Probe stehen fest.

Die Träger führen den übernommenen Satz oder Pflichtfall mit Ort und erwarteter Wirkung im Ziel oder in der DoD.
Der Architect hält je Katalogzeile fest, welche Teilbelege zusammen das geltende Orakel tragen und ob dafür eine
Präzisierung der Zeile nötig ist.

- [ ] `make gates` grün. Die Closure hält die Stempelpflicht für Integrations- und Generator-Einheiten ein.
- [ ] Review und Verifikation durch getrennte Kontexte. Die Reports liegen unter `docs/reviews/`.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt wird.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Dieser Plan, §3 und §7 | update | Satztabelle der Pflicht-Orakel mit vorhandenem Beleg, Komposition, konkretem Rest und Träger. |
| `spec/specification.md` (`SPEC-085`, `SPEC-304`) | update bei Bedarf | Präzisierung der betroffenen Katalogzeilen, wenn ihre vorhandenen Pflicht-Orakel mehrere Fälle tragen. |
| Trägerpläne unter `docs/plan/planning/` | update oder neu | Konkrete Ziele und Abnahmekriterien für die noch fehlenden Pflicht-Orakel, mit bestehendem Träger, soweit passend. |

Quellen für die Satztabelle sind `DurchstichTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt`,
`AustrittUeberAlleModuleTest.kt`, `RuleActivationPostgresTest.kt`, `RuleActivationProcessTest.kt`,
`RecalculationPriorityPostgresTest.kt` und `TenantPolicyGraphDurchstichTest.kt` im Quellsatz `durchstich`.
[slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
trägt den Versionskonflikt am Speicher.
[slice-346](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md) trägt den
Engine-Nachweis der Auftragsgruppen. Der Architect liest diese Belege gegen die Durchstich-Orakel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-429 liegt in `done/`. Der abgelegte E2E-Bericht und die Fallliste aus §7
weisen die in §2 genannten fehlenden Zuordnungen oder Orakel aus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die Satztabelle findet einen Widerspruch zwischen Katalog und Lastenheft, der eine
  Vertragsentscheidung über die in §2 genannten Nachweise hinaus verlangt. Der Planner trennt diese Entscheidung ab.
- `in-progress` → `open`: Eine laufende Änderung ersetzt eine der hier betroffenen Katalogzeilen. Die Entscheidung
  wartet auf den integrierten Wortlaut.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Satztabelle weist jeden Pflichtschritt aus §2 mit Beleg oder auflösbarem Träger aus. Review und Verifikation
bestätigen die Zuordnung und `make gates` ist grün. §7 enthält den Steering-Loop-Eintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Gleiche Kennungen an mehreren Teilbelegen können einen unvollständigen Szenarioablauf als grün ausweisen.
  Die Satztabelle hält die Pflicht-Orakel und die Bestückung je Komposition fest.
- Eine plausible Alternative zum ausgeschriebenen Haltepunkt kann einen anderen Auftragsübergang beobachten.
  Die Entscheidung hält fest, nach welcher festgeschriebenen Gruppe gelesen, angehalten oder neu gestartet wird.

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

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt die Sub-Area `*` (Kürzel `ALL`). Der Slice berührt darin
die Szenarien-Kataloge und die Planung ihrer Nachweise.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 gesichtet.
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` führt den Beleg zur unvollständigen fachlichen Zuordnung.
Die Ausgangsfälle stehen in slice-429 §7.

Alle berührten Sub-Areas GF.

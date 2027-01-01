# Slice slice-838: Nicht lesbare Zeile in Provisionierung, Zuweisung und Rollenneuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md). Der erste Träger der
Regel ist der Worker der Provisionierungsbibliothek
([slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 · `SPEC-531` Nr. 1 · `SPEC-119` Nr. 3 · `SPEC-451` Nr. 5 · `SPEC-674` Nr. 2
· `SPEC-315` Nr. 4 und Nr. 5 · `SPEC-424` Nr. 4 · `SPEC-308` Nr. 5 b). Die Texte ändert der Architect vor dem Start; der
Slice baut sie.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich die gespeicherte Zeile eines fälligen Provisionierungsauftrags, einer fälligen Zuweisung oder eines
Auftrags der Rollenneuberechnung nicht lesen, hält sie die übrigen fälligen Einheiten ihres Mandanten nicht auf, und der
Betreiber erfährt, welche Zeile es ist. Der Slice liefert dafür Vertrag und Vertragsfälle, bevor die drei Arbeiten
gebaut werden.

**Ausgangslage:** `SPEC-486` Nr. 1 d) legt das für Neuberechnung, Prozessschritt und Abbruch fest;
[slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) baut es. Für die Arbeiten
`PROVISIONING_ORDER`, `DOMAIN_PROVISIONING_ORDER`, `ASSIGNMENT_DUE` und `ROLE_RECALCULATION` fehlt der Satz; dort lässt
eine solche Zeile den Mandanten scheitern, und spätere Entzüge bleiben aus.

**Träger des Baus:** Den Worker der Aufträge baut
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), den Umzug von `iam`
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), die fälligen Zuweisungen
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md). Für die Rollenneuberechnung nennt
kein offener Plan die Arbeit `ROLE_RECALCULATION`; der Träger ist vor dem Start festzulegen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neuberechnung, Prozessschritt und Abbruch — [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md).
- Die übrigen Arbeiten aus `SPEC-486` und `SPEC-531` — ob sie dieselbe Regel brauchen, sagt der Architect mit der
  Festlegung.
- Die Umsetzung in den drei Arbeiten — sie liegt bei ihren Trägern; der heutige Worker der IAM-Provisionierung entfällt
  mit slice-660.
- Das Reparieren der Zeile — dafür ist der Betreiber zuständig.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vertragsfälle:** Das Testkit führt je Arbeit die Fälle zu übrigen Einheiten, Meldung und Heilung; eine gestellte
      Umsetzung besteht sie, jede gezielte Verletzung wird rot (NP-1 bis NP-4).
- [ ] **Speicher:** Double und PostgreSQL nennen die nicht lesbare Zeile mit ihrer Kennung, soweit der Port des Auftrags
      oder der Zuweisung schon besteht (NP-5).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | update, vor dem Start | Ausgang der nicht lesbaren Zeile je Arbeit |
| `blf/testing/blf-testing/src/main/` (`BackgroundWorkScenarios.kt`), `iam/testing/open-iam-testing/src/main/` (`RoleRecalculationScenarios.kt`, `ProvisioningOrderContract.kt`) | update | NP-1 bis NP-5 samt gezielter Verletzung |
| `iam/ports/open-iam-api/src/main/` (`Provisioning.kt`), `blf/ports/blf-api/src/main/` (`Persistence.kt`) | update, wenn nötig | falls ein Port die nicht lesbare Zeile nennen muss |
| Speicher in `blf-persistence-postgresql` und Doubles der Testkits | update, wenn nötig | wie vorige Zeile |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

**Vorab zu klären** (Architect):

- Welchen Ausgang die Zeile je Arbeit bekommt, ob `SPEC-486` Nr. 1 d) übertragbar ist und was mit einem Entzug
  geschieht, den die Zeile selbst trägt.
- Bei Aufträgen: Ob die nicht lesbare Zeile spätere Aufträge desselben Ziels oder Objekts zurückhält, weil die
  Reihenfolge je Ziel zählt, und was das für einen späteren Entzug heißt.
- Bei Zuweisungen: Was gilt, wenn das Ende einer befristeten Zuweisung an der nicht lesbaren Zeile hängt.
- Ob `blf.work.row.unreadable` diese Arbeiten mitzählt oder ein eigenes Signal entsteht.
- Ob weitere Arbeiten aus `SPEC-531` dieselbe Regel brauchen.

**Zellen** (vorläufig, endgültig nach der Spezifikation):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| NP-1 | je Arbeit drei fällige Einheiten, die Zeile der ersten ist nicht lesbar, eine übrige ist ein Entzug | die zwei übrigen im selben Aufruf bearbeitet, der Entzug wirkt genau einmal | Lesefehler beendet die Gruppe | Unit, Vertrag |
| NP-2 | NP-1 über mehrere Aufrufe | Zeile gemeldet, ohne Inhalt, in begrenzter Zahl | Zeile still übergangen | Unit, Vertrag |
| NP-3 | NP-1, danach ist die Zeile wieder lesbar | sie wird nach ihrem gespeicherten Stand bearbeitet, genau einmal | Übergehen ändert Zustand oder Versuche | Unit, Vertrag |
| NP-4 | Gegenfall: `TransactionFailed` beim Lesen | Mandant gescheitert | Ausfall wie eine nicht lesbare Zeile behandelt | Unit, Vertrag |
| NP-5 | Lesen der fälligen Einheiten an Double und PostgreSQL mit einer nicht lesbaren Zeile | die Zeile mit Kennung, danach die übrigen | Zeile fehlt oder das Lesen endet mit einer Ausnahme | Vertrag, Integration |

**Satztabelle:** Sie entsteht mit den Texten des Architects vor `next` → `in-progress`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist noch nicht freigegeben; der Nutzer gibt ihn frei.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Der Architect hat den Ausgang festgelegt; die Sätze liegen gegengelesen auf `main`, und §3 trägt Zellen und
  Satztabelle danach.
- Der Träger der Rollenneuberechnung steht fest.
- Ein unabhängiges Planreview ist bestanden.
- `wave-004-kern` liegt in `done/`, außer der Nutzer erlaubt mit der Freigabe einen früheren Beginn.
- Kein anderer laufender Slice ändert eine der genannten Dateien.

**Bindung nach außen:** Die Festlegung steht in der Spezifikation, bevor
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) beginnt. Dieser Slice liegt in
`done/`, bevor [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) beginnt. Die Träger
fahren NP-1 bis NP-4 gegen ihre Arbeit.

**Rückführungen:**

- `in-progress` → `next`: Ein Port braucht eine neue Operation; dann geht sie mit ihrem Vertragsfall voraus.
- `in-progress` → `open`: Eine Zeile lässt sich nicht übergehen, ohne dass ein Entzug verloren geht; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine übergangene Zeile trägt selbst einen Entzug, der dann ausbleibt. Der Architect legt den Ausgang fest, NP-2 macht
  sie sichtbar. — **Ausgang:** bei der Closure.
- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) baut den Worker, bevor die
  Vertragsfälle vorliegen. Seine Startbedingung verlangt deshalb die Festlegung; die Fälle fährt, wer als Zweiter nach
  `main` geht. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
die Testkits `blf-testing` und `open-iam-testing`, gegebenenfalls Ports und Speicher.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.

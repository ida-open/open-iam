# Slice slice-703: Prozess auch bei unbestimmtem Attribut weiterlaufen lassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md) ·
[ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) und
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), beide in Teilen abgelöst ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4) bis (7), h) sechzehntens bis neunzehntens und k) (1), (3), (4), (6) ·
`SPEC-123` · `SPEC-340` Nr. 3 d) und Nr. 7 a) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess soll einer Person U eine Rolle entziehen und liest davor einen berechneten Wert. U ändert nach dem
Auslöser eine Angabe, aus der dieser Wert entsteht, und er wird unbestimmt. Der Prozess läuft dann sofort mit den
Angaben beim Auslöser weiter, lässt aus, was nicht entzieht, und der Entzug tritt ein. Ohne belegte Änderung am
auslösenden Objekt bleibt es beim gescheiterten Versuch.

**Herkunft:** [ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md), vom Operator am 2026-12-23
angenommen. Den Bau hat er nicht freigegeben.

**Stand nach den Vorgängern:** Nach
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) wirkt O bei
unbestimmtem
Attribut allein, wenn der nächste Befehl ein Entzug ist. Nach
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
läuft der Prozess nach einem
Scheitern weiter, aber nicht bei `EVALUATION_BASIS_DORMANT`. Ob eine Änderung fremd ist, stellen
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) und
[slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Weiterlaufen, wenn allein ein anderes Objekt, eine Beziehung oder eine Aktivierung den Wert unbestimmt macht:
  [ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md) nimmt diese Grenze hin.
- Kein Weiterlaufen für Instanzen ohne Liste ihrer eigenen Schreibungen, wenn die Ursache an einem berechneten Attribut
  hängt: Ihnen fehlt der Beleg.
- Kein Warten auf verbleibende Versuche: Der Operator hat „sofort“ gewählt.
- Keine Änderung am unmittelbaren Entzug und am Warten auf eine eigene Schreibung —
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) und
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md). Beide gehen vor (U10, Y1).
- Kein neuer Grund, Fehlercode oder neue Aktion im Audit und keine Änderung an Speicher und Schema: Die vorhandenen
  Angaben reichen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Unbestimmtes Attribut:** Mit Beleg läuft der Prozess weiter, ohne ihn scheitert der Versuch; U1 bis U7, Y1 und
      Y2 sind grün, ihre Mutationen rot.
- [ ] **Ruhende Beziehung unmittelbar gelesen:** Entscheiden die Sichten erst auf N verschieden, gilt dasselbe; U8, U11
      und Y3 sind grün, ihre Mutationen rot.
- [ ] **Urheber, Vorrang und Audit:** U9 und U10 sind grün, ihre Mutationen rot; das Audit nennt `REJECTED_FALLBACK` mit
      `EVALUATION_BASIS_DORMANT`. U1 läuft auch in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Bestand: Vor dem Start liest der Planner jeden Fall, der nach `EVALUATION_BASIS_DORMANT` einen gescheiterten
      Versuch erwartet, auf einen späteren Entzug und eine belegte Änderung am auslösenden Objekt. Treffen beide zu,
      kehrt sich die Erwartung um; „Fall → Ziel“ nennt die ersetzten (`make umzugsbilanz`). V4 aus slice-651 und Z6 aus
      slice-699 bleiben unverändert grün.
- [ ] `docs/user/regelpakete.md` und `docs/user/auftraege-und-warteschlangen.md` nennen, dass ein Prozess auch bei einem
      unbestimmten Wert weiterläuft, wann nicht, und dass eine ausgelassene Rolle von Hand nachzutragen ist, auch wenn
      der Wert sich kurz darauf wieder bestimmen lässt.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert den Quellsatz der E2E unter `referenzanwendung/` und ist damit Auslöser nach `SPEC-542` Anm. 10
      Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und
      Commit ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Ändert der Bau Start oder Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich
      vor dem Review; die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, `ProcessCommandStep.kt` | update | die zwei weiteren Fälle für O, Vorrang nach Warten und unmittelbarem Entzug, Urheber von O und N, Fehler des Versuchs |
| Feststellung fremder Änderungen aus [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) und [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) (`blf-process`) | update | Einschränkung auf eingehende Attribute des auslösenden Objekts, je unbestimmtem Attribut; der Planner nennt die Datei beim Start |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | `EVALUATE_RULE` hält bei unbestimmtem Attribut und bei verschiedenen Sichten das Resultat von O |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | verschiedene Sichten als eigener Ausgang, getrennt vom unbestimmten Attribut |
| neue Klasse für U1 bis U10 und Y1 bis Y3 (`blf-process`) | neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessEreignisgrundlageDurchstichTest.kt` | update | U1 in der Stufe E2E |
| `docs/user/regelpakete.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Folgen nach §2 |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa vier Kotlin-Dateien im Hauptcode, 14 Zellen, drei Liefer-Punkte. Keine neue Tabelle, Spalte oder
Port-Änderung.

**Zustandsraum:** Ausgang von N (unbestimmtes Attribut, Sichten verschieden) × Stand auf O (bestimmt aus der
Ereignisversion, unbestimmt, offen) × Ursache (belegte Änderung am auslösenden Objekt, anderes Objekt, Beziehung,
Aktivierung, eigene Schreibung, mehrere zugleich) × Zahl unbestimmter Attribute (eines, zwei) × nächster Befehl von O
(Entzug, `REPLACE_RELATION`, anderer) × Entzug danach (keiner, unmittelbar, hinter Activity oder `EMIT_EVENT`) × Schritt
(Regel, Befehl) × Liste der eigenen Schreibungen (liegt, fehlt). Rangfolge: Warten vor unmittelbarem Entzug vor
Weiterlaufen vor Scheitern.

U ist die Person, deren alte Rolle der Prozess am Ende beendet, K ein berechnetes Attribut, N der gesperrte Stand, O der
Stand des Ereignisses. „Weiter“ heißt: Der Schritt ist erledigt, kein Versuch gezählt, die Rolle endet genau einmal. Wo
nichts anderes steht, liest der Weg K, und O ergibt erst `ASSIGN_ROLE`, dann den Entzug. U1 bis U10 sind die Fälle aus
[ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | (a) U ändert eine eingehende Angabe, K wird unbestimmt; je am Befehl und am Regelschritt; (b) K liest eine pseudonymisierte Angabe und wird nach dem Auslöser durch ein anderes Objekt unbestimmt; U setzt die Angabe erneut mit demselben Wert | je weiter, keine neue Rolle, `REJECTED_FALLBACK` mit `EVALUATION_BASIS_DORMANT`; `omitted` am Befehl, nicht am Regelschritt | Unit; E2E | (a) der Fehlercode fehlt in k); `ASSIGN_ROLE` wirkt nach O; Regelschritt ausgenommen; (b) eine Änderung mit `sameValue` zählt nicht |
| U2 | wie U1, der einzige Entzug steht hinter `INVOKE_ACTIVITY`, eigener Lauf hinter `EMIT_EVENT` | weiter, die Activity läuft bzw. das Ereignis entsteht einmal | Unit | Suche endet an Activity oder `EMIT_EVENT`; der Schritt wird übersprungen |
| U3 | wie U1 ohne Entzug auf dem Weg von O | gescheiterter Versuch, danach `FAILED` | Unit | Bedingung „Entzug steht aus“ fehlt |
| U4 | K wird allein dadurch unbestimmt, dass eine gelesene Beziehung nach dem Auslöser ruht; am Objekt ändert niemand etwas, eigener Lauf: nur eine Angabe, die K nicht liest | gescheiterter Versuch | Unit | k) gilt bei jeder Ursache; jede Änderung am Objekt zählt |
| U5 | K liest eine Angabe eines anderen Objekts, U ändert allein diese | gescheiterter Versuch | Unit | Beleg an einem anderen Objekt zählt |
| U6 | U ändert eine eingehende Angabe, und zugleich ruht eine gelesene Beziehung | weiter | Unit | jede zweite Ursache schließt k) aus |
| U7 | (a) K schon beim Auslöser unbestimmt; (b) allein die Regel von K neu aktiviert; (c) Instanz ohne `originalState`; (d) zwei unbestimmte Attribute, Beleg nur für eines | je gescheiterter Versuch | Unit | (a) unbestimmt gilt auf O als „nein“; (b) Aktivierung zählt als Beleg; (c) fehlende Liste gilt als leer; (d) ein Beleg genügt für alle |
| U8 | Eine Regel liest unmittelbar eine ruhende Beziehung und eine Angabe. (a) U ändert die Angabe, nun entscheiden beide Sichten verschieden, auf O gleich; (b) niemand ändert etwas, die Beziehung ruht seit dem Auslöser, und beide Sichten entscheiden verschieden; (c) die Regel liest ein berechnetes Attribut und die ruhende Beziehung; allein ein anderes Objekt ändert sich, das Attribut bekommt einen anderen bestimmten Wert, und nun entscheiden beide Sichten verschieden | (a) weiter; (b) und (c) gescheiterter Versuch | Unit | (a) allein unbestimmte Attribute zählen; (b) O wird nicht auf seine Auswertbarkeit geprüft; (c) jeder Unterschied an einem berechneten Attribut zählt |
| U9 | `REPLACE_RELATION` ist nächster und letzter Entzug: (a) die bisherige Beziehung besteht; (b) der Ersatz nützte auf O der Person V, die K unbestimmt gemacht hat, eigener Lauf: die neben einer belegten Änderung die Regel von K aktiviert hat; dabei nennt allein die Aktivierung V, weder ein Beitrag am Vermerk noch die Urhebermenge von K | (a) Beziehung zum ursprünglichen Ziel, Urheber von O und N; (b) keine Wirkung, Abweisung auditiert, ein Versuch mit `EVALUATION_BASIS_DORMANT` | Unit | (b) nur die Urheber von O ohne den neuesten Stand zählen; die Beiträge des Vermerks fehlen; die Urheber der Aktivierung fehlen |
| U10 | Nächster Befehl von O ist `END_ASSIGNMENT`; Ursache wie U1 und wie U5 | die Rolle endet je nach [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Audit `UNDETERMINED_ATTRIBUTE`, bei hinzugekommener U `ADDED_IDENTITY` | Unit | k) geht a) (7) vor; `REJECTED_FALLBACK` verdrängt den Grund |
| U11 | wie U8 (c), die Regel liest dazu `exists(s)`: (a) niemand ändert `s`, der Schlüssel seiner Form ist vernichtet; (b) `s` trägt beim Ereignis allein eine Form unter K1, U setzt es nach dem Wechsel auf K2 neu, K1 wird vernichtet | (a) gescheiterter Versuch; (b) weiter | Unit | (a) der Vergleich läuft auch bei derselben Version; (b) nicht entscheidbar gilt als gleich |
| Y1 | wie U1, der Prozess hat selbst einen Eingang von K geschrieben: die Aufgabe des Vermerks steht aus und die Frist läuft; danach ist K auf O offen | `WAIT` ohne Versuch; danach Ausgang wie ohne die neuen Fälle | Unit | das Weiterlaufen geht dem Warten vor; ein offenes Attribut gilt auf O als bestimmt |
| Y2 | wie U1, die geänderte Angabe geht erst über einen berechneten Zwischenwert in K ein, der selbst gleich bleibt | weiter | Unit | allein unmittelbare Eingänge von K zählen |
| Y3 | wie U8 (c), dazu ändert U eine Angabe, aus der das berechnete Attribut entsteht; dasselbe ohne Liste der eigenen Schreibungen | weiter; gescheiterter Versuch | Unit | ein berechnetes Attribut zählt nie; die fehlende Liste gilt als leer |

U11 baut auf U8 (c), nicht auf U8 (b): Dort scheitert die Auswertung von N und die von O nicht, und das berechnete
Attribut zählt nicht als Unterschied. So entscheidet allein der Vergleich von `s`. Bei U8 (b) scheiterte auch O, und
die Mutation zu (a) bliebe grün. In den Zellen zum Vergleich ist `s` `DETERMINISTIC`, K1 der ältere, K2 der neuere
`MAC`-Schlüssel; der lesende Schritt verwendet `exists(s)`, nicht `eq`, sofern die Zelle nichts anderes nennt.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (7): sonst gilt k), wenn dessen Voraussetzungen vorliegen; andernfalls scheitert der Versuch | U1; U3 bis U5, U7 |
| k) (1), unbestimmtes Attribut: nicht zu warten; a) (7) ergibt keinen Entzug | Y1; U10 |
| … O trägt jedes bestimmt aus der Ereignisversion; für jedes ein Beleg | U7 (a), Y1; U7 (d) |
| … Eingehen in jeder Stufe | Y2 |
| … Änderung an anderem Objekt, Relation, Ruheeintrag, Aktivierung genügt nicht, schließt aber nicht aus | U4, U5, U7 (b); U6 |
| … nicht ohne `originalState` | U7 (c) |
| k) (1), verschiedene Sichten: O nicht, verschiedene Werte am auslösenden Objekt; Beleg beim berechneten Attribut; ohne `originalState` zählt es nicht | U8 (a), (b); U8 (c), Y3; Y3 |
| a) (8) an k) (1), verschiedene Sichten | U11 |
| k) (3): `causes` des Vermerks und jeder fremden Änderung und Aktivierung | U9 (b) |
| k) (4): Regelschritt | U1 am `EVALUATE_RULE`; U8 |
| k) (6): Fehler des Versuchs | U9 (b) |
| Nr. 4 h), sechzehntens · siebzehntens · achtzehntens · neunzehntens | U1, U2, U3, U6 · U4, U5, U7 · U8 · U9 |
| `SPEC-123`: Grund beim Weiterlaufen und beim unmittelbaren Entzug; `rejectedCode` | U1; U10 |
| `SPEC-340` Nr. 3 d) und Nr. 7 a): Weiterlaufen ist kein Schrittfehler | U1, U8 (a): kein Versuch gezählt |
| Fitness Function [ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md), U1 bis U10 | gleichnamige Zellen in der dort genannten Stufe |
| DoD Unbestimmtes Attribut / Ruhende Beziehung / Urheber, Vorrang, Audit | U1 bis U7, Y1, Y2 / U8, U11, Y3 / U9, U10, U1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): Der Operator muss den Bau noch eigens freigeben; am 2026-12-23 hat er allein die
Entscheidung angenommen. `wave-014-nachtraege-am-kern` ist eröffnet, und es liegen in `done/`:

- [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) und
  [slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md), deren Regeln dieser
  Slice erweitert,
- [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) für den Wert auf O und
  die Feststellung fremder Änderungen,
- [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) für den Beleg über den
  Rechtezähler, ohne den U1 (b) nicht herstellbar ist; er setzt
  [slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) voraus.

Der Planner liest §3 dann gegen den Stand auf `main`. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
`ProcessCommandStep.kt` oder `ProcessKernel.kt`.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release (`wave-008-release`) in `done/`: Bis dahin kann eine
Änderung an der eigenen Angabe den eigenen Entzug abwenden, wenn sie einen berechneten Wert unbestimmt macht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): U8 und Y3 gehen in einen eigenen Slice mit derselben Bindung nach außen. Bis dahin
  scheitert der Versuch bei verschiedenen Sichten wie bisher.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Zuweisung entfällt, die ein späterer Versuch noch bewirkt hätte. Die Entscheidung nimmt das an; ihr Trigger
  nennt, wann neu abzuwägen ist, und die Anwenderdokumentation nennt es — **Ausgang:** bei der Closure.
- Die Vorgänger sind noch nicht gebaut; Namen und Schnitt der Feststellung aus slice-643 und slice-652 können sich
  ändern. Der Planner gleicht §3 beim Start ab — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine` und Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.

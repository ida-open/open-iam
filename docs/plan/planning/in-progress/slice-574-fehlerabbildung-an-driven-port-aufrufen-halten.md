# Slice slice-574: Fehlerabbildung an Driven-Port-Aufrufen halten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler);
[Beobachtung](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/observation.md).

**Berührte Spec-Stellen:** `SPEC-082`, `SPEC-658`, `SPEC-677`, `SPEC-681` (bestehende Vertrags- und
Prüfgrundlagen, lesender Abgleich).

**Verantwortlich:** Claude (slice-574)

**Autor:** Codex (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die bereits dreimal beobachtete Lücke in der Zuordnung der vertraglich geschuldeten Fehlerabbildung zu
tatsächlichen Driven-Port-Aufrufstellen hat eine dauerhafte, im Rollenablauf verankerte Review-Regel. Ein regulärer
Plan und ein unabhängiges Review können anhand der konkreten Aufrufstellen, geltenden Ausnahme-/Fehlerverträge
und zugehörigen bereits geschuldeten Fallbelege feststellen, ob jede geänderte Aufrufgrenze ihren vereinbarten
Ausgang trägt. Die Lücke ist bei Closure durch die tatsächlich geschriebene Regel und einen konkret nachvollziehbaren
Anwendungsbeleg geschlossen. Der Träger räumt die vorgefundene übergreifende Beobachtung aus; er startet keinen
W16-Produktbau.

**Abgrenzung:**

- Bestehende fachliche Schutz-, Ausnahme-, Fehler- und Testverträge gelten weiter. Die Regel macht die tatsächliche
  Zuordnung im vorhandenen Plan-/Review-/Verifikationsweg prüfbar. Sie legt keine neue Portoperation, neue
  fachliche Abweisung, neue Schutzabnahme oder Gate-Schwelle fest.
- Produktcode, Produkt-Testfälle und die vollständigen regulären Abnahmeläufe liegen in den jeweils zuständigen
  Produkt-Slices. Dieser Harness-Slice liest zur Anwendung die tatsächlichen früheren Aufruf- und Fallbelege.
- Die bestehende geschlossene spezifische Nacharbeit in slice-531 und slice-550 wird als Beleg ausgewertet.
  Der Gegenstand dieses Slice ist die wiederkehrende, übergreifende Review-Lücke, nicht der erneute Bau dieser
  bereits geschlossenen Slices.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Verkörperte Review-Regel mit Anwendungsbeleg:** Das Implementer-Vorgehen und der Reviewer-Skill
      verankern die Aufrufstellen-/Ausgangszuordnung aus §3. Ein unabhängiger schriftlicher Abgleich an tatsächlich
      vorhandenen Aufrufstellen und vorhandenen regulären Fällen zeigt nachvollziehbar, dass die Zuordnung die
      konkrete wiederkehrende Beobachtung erfasst. Der Bericht benennt die tatsächlich geprüften Stellen und
      ihre vertraglichen Ausgänge. Die Regel bleibt innerhalb der bereits bindenden Fehler- und Nachweispflichten.
      Der Registereintrag trägt anschließend `verkörpert` mit tatsächlichen Zielorten, Herkunftsanker und Beleg.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] `make stempel-check` nennt keine Integrations-/Generator-Einheit ohne gültigen Stempel; eine genannte
      Einheit wird nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) regulär gefahren.
- [ ] Die Dateiliste in §7 belegt die E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7; bei einem Auslöser fährt die
      Closure die dort geschuldeten Läufe nach
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben; bestehende Evidence-Belege bleiben erhalten.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register, auch für wellenlose Arbeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.claude/commands/implement-slice.md` Schritt 18 | update | Bestehende Plan-/Nachweispflichten konkret auf die tatsächlichen geänderten Driven-Port-Aufrufgrenzen und geltenden normierten Ausnahme- und Fehlerausgänge bezogen. |
| `.harness/skills/reviewer.md` §Prüfungen im Plan- und Code-Review | update | Unabhängiger Abgleich der tatsächlichen Aufrufstellen und der vertraglich geschuldeten Ausgänge gegen die vorgesehenen regulären Fallträger. |
| `docs/reviews/` | neu | Unabhängige Prüfung und Verifikation der Regel und der tatsächlichen Anwendung, mit auflösbaren Belegen. |
| `docs/plan/planning/observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/state.md` | update | Tatsächlich verkörperter Ausgang mit Herkunfts-Anker erst bei bestätigter Closure. |
| Dieser Plan, ggf. betroffene Registerbelege | update | Closure und tatsächliche Anwendung. |

**Konkrete Regelwirkung:** Bei einem neuen oder geänderten Driven-Port-Aufruf, dessen Vertragsgrundlage eine
bestimmte Ausnahme- oder Fehlerfolge zusagt, ordnet §3 des betroffenen Slice die tatsächliche Aufrufstelle,
den geltenden Normsatz, dessen regulären Ausgang und den zugeordneten bereits geschuldeten Fallbeleg zu.
Bei mehreren betroffenen Aufrufen oder unterscheidbaren Ausnahmearten hält die Zuordnung die tatsächlich
verschiedenen vertraglichen Ausgänge vollständig. Das Review liest die Aufrufstellen und den regulären
Beleg gegen die geltende Zusage. Eine allgemeine Fehlerklasse oder eine Aussage über ausschließlich die
schon abgefangenen Fälle ersetzt den Abgleich nicht. Eine tatsächlich nicht geregelte fachliche Folge geht
an den Architect nach dem bestehenden Verfahren. Die geltenden Kriterien zur Prüfung von Fällen, zur
Nachweisform und zu Schutzgrenzen sind vollständig erhalten.

**Anwendungsbeleg:** Der unabhängige Lauf liest die vorhandenen, bereits geschlossenen Belege zu slice-531
und slice-550 und die tatsächlichen zugehörigen Aufruf-/Teststellen des heutigen Bestands. Er hält in seinem
Bericht die normierte Wirkung, die tatsächlichen betreffenden Aufrufe und vorhandenen regulären Beobachtungen
in einer vollständigen konkreten Zuordnung fest. Er prüft anhand der belegten früheren Abweichung, dass die
neue explizite Regel die fehlende Zuordnung erfasst, die im ursprünglichen Review erst später erkannt wurde.
Für die geplanten 539, 540, 541 und 660 benennt er die tatsächliche Anwendung des Regelwegs auf deren bestehende
fachliche Zulassungs-, Fehler- und Port-Verträge. Die Produktfälle bleiben ihren dortigen Lieferträgern
zugeordnet. Es entsteht kein eigener Sensor und keine neue Schwelle oder fachliche Fallverpflichtung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die unabhängig geprüfte Planung ist freigegeben, die vorhandenen
Beobachtungs- und historischen Fallbelege stehen auf `main`; die konkrete Reservierung der beiden Guide-Dateien
ist bestätigt und der Operator hat den Start des Harness-Slice gesondert erlaubt. Die formale W16-Eröffnung
kann vor dem Start dieses Slice liegen. 539, 540, 541 und 660 setzen weiterhin W4-Closure und ihre bisherigen
Produktstarttrigger voraus und übernehmen die verkörperte Review-Regel nach der tatsächlichen 574-Closure.

**Rückführungen:**

- `in-progress` → `next`: Der geprüfte Entwurf enthält neben dem konkreten Regelgegenstand eine eigenständige
  fachliche Produktfestlegung, deren Umsetzung eigene Planung erfordert.
- `in-progress` → `open`: Die unabhängig gelesenen historischen Belege erlauben keine konkrete Zuordnung zur
  wiederkehrenden Beobachtung; der Planner und Reviewer bestimmen den tatsächlich tragenden Regelgegenstand.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die dauerhaft geschriebene Regel mit Herkunftsanker sowie der konkrete unabhängige Anwendungsbeleg liegen auf
`main`. Der Registerstand verweist auf den tatsächlichen Regelort und den verankerten Beleg. `make gates` ist grün,
§7 enthält den Lerneintrag und die vollständigen Nachweise.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Formulierung kann nur die bereits bekannten konkreten Aufrufe wiederholen. Die Überprüfung hält die
  normierte Ausnahmeklasse und die tatsächliche Aufrufstellen-/Ausgangszuordnung auf allgemein anwendbarer
  Review-Ebene; die konkreten Beispiele verankern diese Zuordnung.
- Ein übergreifender Prüfsatz kann unbeabsichtigt fachliche neue Abnahmebedingungen vorgeben. Der gemeinsame
  Review-Abgleich gegen vorhandene Vertrags- und Harness-Regeln hält die bestehende Pflichtmenge.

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
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)). Der Slice betrifft
Harness-Regeln des gemeinsamen Produkt- und Review-Ablaufs sowie deren Anwendung auf konkrete Port-Verträge.

**Vorgelagert — offene Beobachtungen sichten:** Die Eröffnungsprüfung von W16 am 2026-12-22 hat
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` mit drei tatsächlichen Belegen (`slice-137`, `slice-376`,
`slice-531`) festgestellt. Dieser Slice übernimmt die übergreifende Regelbildung aufgrund des erreichten Triggers.
Die anderen bereits verkörperten allgemeinen Review- und Vertragsregeln gelten weiter. Beim tatsächlichen
Start ist der gemergte Registerstand erneut zu sichten.

Alle berührten Sub-Areas GF.

# Slice slice-364: Ausdrücke und Werte des Modells angleichen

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-384` Nr. 2 d) · `SPEC-186` Nr. 2, 3 und 5 · `SPEC-460` Nr. 4 und 6.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-364`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die `condition` eines Modells nimmt die Operatoren und Funktionen nach `SPEC-186` Nr. 2 und 3 an, wie
`SPEC-384` Nr. 2 d) es sagt, und die Auswertung trägt sie; Literal und Attribut auch der Typen `UUID`, `DATE`, `ENUM`
und `LIST<TEXT>`; `containsItem` über jede Liste nach `SPEC-460` Nr. 6. Pseudonymisierte Attribute sind in `exists`,
`isNull` und im Vergleich mit demselben Attribut zulässig (`SPEC-186` Nr. 5). Ein `BOOLEAN` im Prüffall ist der
JSON-Wert nach `SPEC-460` Nr. 4, nicht die Zeichenkette `"true"`.

Abweichungen aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6
(Verifikation A-2): Der Code nimmt nur die Operatoren der Policy an; eine Probe auf `00674a911` zeigte `startsWith` und
`if` mit passender Signatur abgewiesen. Die Mutationen P73, P89, C77 und C87 bis C89 in slice-343 §3 blieben grün. Der
Slice gleicht den Code an die Spezifikation an; kein Architect-Durchgang.

**Bündelung:** Alle Punkte liegen in der Typprüfung des Ausdrucks in `ModelPackageReader`, in der Auswertung in
`ModelEvaluation` und im Lesen der Werte nach `SPEC-460` Nr. 4 in `ModelCaseReader`, über dieselbe Tabelle aus Typen und
Signaturen. Aus demselben Punkt „Profil des Modells“ in slice-343 §6 trägt
[slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) die Aktionen und Datensätze, weil sie die
Struktur
der Regel nach `SPEC-383` betreffen, nicht den Ausdruck; die Quellen `principal.*` trägt
[slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md), weil ihre Ursache im Parser von `blf-model`
liegt.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind die angenommenen Operatoren und Typen und die pseudonymisierten Attribute
unter `exists`, `isNull` und `eq`/`ne` desselben Attributs (`SPEC-186` Nr. 5), für die slice-391 keine Erwartung setzt;
ebenso Frage 4 von slice-391, wenn erst `if` einen Restausdruck mit einem Zahlenwert ergibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Quellen `principal.principalId`, `principal.principalType`, `principal.systemRoles` —
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).
- Keine Aktionen außerhalb des heutigen Profils und keine Datensätze —
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md).
- Keine neuen Operatoren der Regelsprache — die Familien Text, Sammlungen und Datum bauen slice-307, slice-308 und
  slice-309 in dieser Welle; dieser Slice nimmt an, was `SPEC-186` schon festlegt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Typprüfung: `ModelPackageReader` nimmt jeden Operator und jede Funktion nach `SPEC-186` Nr. 2 und 3 mit passender
      Signatur an und die Typen aus §1; pseudonymisierte Attribute nach `SPEC-186` Nr. 5; je Familie ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und für Nr. 5 zu
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), mit Gegenfall
      unpassender Signatur.
- [ ] Auswertung: `ModelEvaluation` wertet jeden angenommenen Operator aus; je Familie ein Prüffall mit `ALLOW` und
      `DENY` über `checkCandidate`.
- [ ] Werte im Prüffall: `BOOLEAN` als JSON-Wert, die neuen Typen in ihrer Textform nach `SPEC-460` Nr. 4; die Proben
      C87 bis C89 aus slice-343 §3 werden rot; jedes Glied einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md`
      §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelEvaluation`, `ModelCaseReader`) | update | Typprüfung, Auswertung, Werte |
| `blf/core/blf-policy/src/test/` | update | Fälle je Familie |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: klären, ob die Auswertung die Operatoren der Regelsprache aus `blf-model` mitnutzt oder eigene trägt;
  §3 nennt den Weg je Familie.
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
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt in `done/`,
weil seine Frage 1 festlegt, wo dieser Slice den Vergleich angleicht. Kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`; aus `wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Familien passen nicht in einen Lauf; dann teilt der
  Planner nach Familien.
- `in-progress` → `open` (blockiert): Die Auswertung einer Familie braucht slice-307, slice-308 oder slice-309, der
  noch nicht in `done/` liegt.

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

- Neue Operatoren in der Auswertung des Modells erweitern, was eine Regel erlauben kann; ein Fehler dort gewährt ein
  Recht. Jede Familie braucht deshalb einen `DENY`-Fall.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (verkörpert, `AGENTS.md` §3.9) — zwei Kodierungen
eines Werts.

Alle berührten Sub-Areas GF.

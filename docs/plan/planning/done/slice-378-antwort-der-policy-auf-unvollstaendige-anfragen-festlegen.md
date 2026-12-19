# Slice slice-378: Antwort der Policy auf unvollständige Anfragen festlegen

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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 1 c), h) und Nr. 8 · `SPEC-385` Nr. 3 und Nr. 7 c).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Policy antwortet auf drei Anfragen, die etwas nennen, was Sicht oder Frage nicht tragen, nach den
festgelegten Stellen (slice-558 §3, F38 bis F40); Code und Fälle in `blf-policy` folgen:

- Identität: `SPEC-382` Nr. 1 c) und Nr. 8 mit `POL-CT-24`. Eine Identität, die im Mandanten der Anfrage nicht
  vorhanden ist, auch eine, die allein in einem anderen Mandanten aktiv ist, wird bei jedem Wert von `active`
  verweigert, mit derselben Entscheidung wie eine, die in keinem Mandanten vorhanden ist; E07 wird rot.
- `explicit` und Relationsfrage: `SPEC-382` Nr. 1 h) und Nr. 8 mit `POL-CT-25`, Verweis in `SPEC-385` Nr. 7 c). Eine
  `PolicyRequest` mit `explicit` bei einer Aktion außerhalb von `attribute.*` und `relation.*` und eine Frage
  `relation.*` ohne `relationTypeId` oder `targetId` lassen sich nicht bilden (`IllegalArgumentException`); E35 wird
  rot.
- Unbekanntes Ziel: Ein Ziel, das im Mandanten der Anfrage nicht vorhanden ist, auch allein in einem anderen
  Mandanten, verweigert jede Umsetzung (`DENY`) mit derselben Entscheidung wie ein Ziel in keinem Mandanten
  (`SPEC-382` Nr. 1 h)).

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation
r6, Auflage A-2), drei Lücken. Der Code ergibt in allen drei Fällen `DENY`. Die Mutationen E07 (unbekannte Identität wie
eine fehlende nach `SPEC-385` Nr. 3) und E35 (`explicit` wirkt wie bei einer Relation) bleiben grün, und der Fall zur
Relationsfrage lässt `DENY` und `FAILED` zu.

**Zustandsraum:** Die Identität vorhanden und aktiv, vorhanden und nicht aktiv, unbekannt mit `active` wahr und
unbekannt ohne `active`. `explicit` gesetzt und nicht gesetzt, je Art der Frage. Das Ziel der Relationsfrage vorhanden,
fehlend und unbekannt. Je Zelle sind Ergebnis und Kennung erwartet, unter einer Erlaubnis und unter einem Verbot.

**Bündelung:** Alle drei sind Lücken derselben Frage: Was antwortet die Policy, wenn die Anfrage etwas nennt, das
Stand oder Sicht nicht tragen? `SPEC-382` Nr. 1 und Nr. 8 tragen die Antworten; die Fälle stehen in `ModelDecisionTest`
und `TenantModelPolicyTest`. Kein vorhandener Slice trägt diese Stellen.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Ändert eine festgelegte Stelle allein die Antwort auf die Anfrage und nicht die Auswertung
einer Bedingung, entfällt der Abgleich; §7 nennt das.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüfung der Anfrage beim Aufrufer der Policy — der Slice legt die Antwort der Policy fest; ob ein Aufrufer
  eine solche Anfrage stellen darf, ist nicht Gegenstand.
- Keine Änderung an Lastenheft und Spezifikation — alle drei Punkte sind festgelegt (`SPEC-382` Nr. 1 c), h) und
  Nr. 8, `SPEC-385` Nr. 7 c)).
- Kein Aufwand der Relationsauswertung — [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Vertragsfälle: `POL-CT-24` und `POL-CT-25` stehen im Testkit nach `SPEC-382` Nr. 8 und laufen gegen
      `blf-policy`.
- [ ] Fälle: Je Zelle der Matrix ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit
      genau einer Erwartung nach `SPEC-382` Nr. 1 c) oder h), unter einer Erlaubnis und einem Verbot; E07 und E35 sind
      rot.
- [ ] Code: `blf-policy` folgt `SPEC-382` Nr. 1 c) und h); jedes Glied der geänderten Bedingungen ist einzeln mutiert in
      einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-382` Nr. 1 c), h) und Nr. 8, `SPEC-385` Nr. 3 und Nr. 7 c)) | read | Constraint; festgelegt in slice-558 (F38 bis F40) |
| Policy-Vertragsfälle im Testkit | update | `POL-CT-24`, `POL-CT-25` |
| `blf/core/blf-policy/src/main/` (`ModelEvaluation`, `TenantModelPolicy`), `PolicyRequest` | update | Antwort nach `SPEC-382` Nr. 1 c) und h); `PolicyRequest` weist die unbildbaren Anfragen ab |
| `blf/core/blf-policy/src/test/` (`ModelDecisionTest`, `TenantModelPolicyTest`) | update | Fälle je Zelle der Matrix |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix mit der Erwartung je Zelle und ihrer Spec-Stelle.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F38 bis F40) ist eingearbeitet; der
  Liefer-Punkt „Festlegung“ wird zu „Vertragsfälle“ (`POL-CT-24`, `POL-CT-25`), die übrigen nennen die festgelegten
  Stellen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt in `done/`,
weil seine Frage 1 festlegt, wo dieser Slice den Vergleich angleicht. Kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`; aus `wave-011-testabdeckung` hält slice-331 nicht `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Antwort verlangt eine neue Fehlerkennung im Vertrag von
  `PolicyPort`; dann teilt der Planner nach Punkt.
- `in-progress` → `open` (blockiert): Eine Antwort braucht eine Änderung des Lastenhefts; dann wartet der Slice auf den
  Change Request.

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

- Eine Antwort, die eine unvollständige Anfrage nicht verweigert, kann ein Recht gewähren. Jede Zelle braucht deshalb
  einen Fall unter einem Verbot.
  — **Ausgang:** entfallen: dieser Slice liefert nichts; das Risiko steht in §6 von
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md).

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

- **Gegenstand:** übernommen von
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md)
  — Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): beide ändern
  `ModelEvaluation` und `ModelDecisionTest`, zusammen elf Dateien. Ziel, Zustandsraum und Herkunft bleiben in §1
  dieses Plans, auf den slice-375 zeigt; Gegenstand, §3 und DoD stehen dort. Dieser Slice hat nichts geliefert, die
  Liefer-Punkte der DoD bleiben leer.
- **Was ging anders als geplant:** Die drei Liefer-Punkte dieses Slice sind in slice-375 einer, weil Vertragsfälle,
  Fälle und Code dieselbe Matrix tragen.
- **Steering-Loop-Eintrag:** Ein Schnitt ohne eigene Zusage und mit kleinem Diff geht in einen verwandten Slice
  derselben Welle — gezählt, nicht verkörpert; die Regel steht schon in `.claude/agents/planner.md` · seit slice-326.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen; die Zusammenlegung folgt dem
  freigegebenen Einordnungsbericht, kein Befund.
- **Folge-Slices:** keine.
- **Risiken aus §6:** jedes mit Ausgang *entfallen* in §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — vor der Festlegung gegen den Wortlaut prüfen, ob eine Stelle
die Antwort schon trägt; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.

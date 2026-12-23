# Slice slice-325: Zusammenwirken selbst beantragter Rollen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)
· Träger der Positionen [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** SPEC-386 Nr. 4 und 8 · SPEC-404

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der ganze Weg hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
(Zusammenwirken)“: Zwei von anderen genehmigte, selbst beantragte Rollen derselben Person und ein früher gesetztes,
auf eigene Vorteile geprüftes Attribut ergeben zusammen einen berechneten Wert, der eine Zuordnung im Ziel verlangt.
Die Person erhält Wert und Zuordnung, gleich in welcher Reihenfolge die Zuweisungen und ihre Verarbeitung laufen.

Die W4-Referenzinstallation bindet keinen Governance-Antragsweg (SPEC-314 Nr. 1) und keinen `DerivedEffectGuard`;
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) hält das Kriterium
deshalb nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Antrag, Genehmigung und Zuweisung selbst — die Governance- und Access-Slices von `wave-005-iam` bauen sie; dieser
  Slice nutzt sie.
- Die eigene genehmigte Anfrage als Einzelfall („Boundary (eigene genehmigte Anfrage)“) — ein eigenes Kriterium; es
  gehört zum Antragsweg, nicht zum Zusammenwirken zweier Zuweisungen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Aufbau legt zwei selbst beantragte, von anderen genehmigte Rollen und ein früher geprüft gesetztes Attribut
      an, aus denen zusammen ein berechneter Wert eine Zuordnung im Ziel verlangt.
- [ ] Beide Zuweisungen laufen einmal vor und einmal nach der Verarbeitung der jeweils anderen; in jedem Fall stehen
      Wert und Zuordnung, mit Aufträgen und Audit.
- [ ] Eine Gegenprobe, die die Verarbeitung einer genehmigten Zuweisung als eigene Handlung der Person prüft, macht
      den Fall rot; sie steht mit Ergebnis in §3.
- [ ] Die Positionen [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary tragen je
      mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [ ] **E2E-Szenarien:** `POL-E2E-051` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Aufbau des Durchstichs mit Antrag und Genehmigung | neu | Zwei Rollen, zwei Genehmigende, ein geprüftes Attribut |
| Durchstich des ganzen Wegs mit Ziel | neu / update | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Zusammenwirken)“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Referenzkomposition bindet den Governance-Antragsweg mit Genehmigung und
eine Umsetzung von `DerivedEffectGuard` nach SPEC-404.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die erzwungene Reihenfolge der Verarbeitung braucht eine
  Steuerung der Worker, die der Durchstich nicht hat.
- `in-progress` → `open` (blockiert): Ein Antragsweg mit Genehmigung durch andere ist nicht gebunden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` und die bestehenden E2E-Targets nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) sind grün, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Reihenfolge ist im Lauf nicht beobachtbar und der Fall belegt sie nur dem Namen nach.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Durchstich der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

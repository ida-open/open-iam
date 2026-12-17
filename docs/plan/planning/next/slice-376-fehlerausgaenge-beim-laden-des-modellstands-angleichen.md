# Slice slice-376: Fehlerausgänge beim Laden des Modellstands angleichen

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
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-041` d), e) und i) · `SPEC-382` Nr. 1 b).

**Verantwortlich:** Claude · Zweig `slice-376`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `TenantModelPolicy` meldet jedes Scheitern beim Laden eines Stands so, wie `SPEC-382` Nr. 1 b) es sagt. Ein
Stand, dessen Inhalt nicht zu seinem `digest` passt, ergibt `FAILED` mit `rejectedStand`, damit das Audit-Ereignis nach
`SPEC-041` i) entsteht. Ein Ausfall beim Lesen durch die Sicht ergibt `FAILED` mit `POLICY_UNAVAILABLE`, auch wenn die
Sicht eine `BlfException` mit `POLICY_LIMIT_EXCEEDED` wirft. Zuerst legt ein **Architect-Durchgang** fest, ob der
Abgleich von `packageId`, `version` und kanonischer Form zur Prüfung beim Laden nach `SPEC-041` d) zählt und
`rejectedStand` trägt; der Wortlaut nennt `digest`, `installationId`, `scope` und die Unterschriften.

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation
r6, Auflage A-2), zwei Abweichungen und eine Lücke. Der Digest war eine Lücke, bis die Nachschau zum Code-Review ihn als
Abweichung einordnete (F-4). Heute ergibt ein falscher Digest `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`;
die Sicht mit `POLICY_LIMIT_EXCEEDED` ergibt diesen Code statt `POLICY_UNAVAILABLE`. Der Fall `Inhalt eines anderen
Stands wird nicht ausgewertet` prüft `rejectedStand` nicht.

**Zustandsraum:** Die Prüfungen beim Laden (`digest`, `packageId`, `version`, kanonische Form) je mit dem Stand
„passt“ und „passt nicht“; der Ausfall der Sicht mit den Kennungen `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und
einer weiteren. Je Zelle sind Ergebnis, Kennung und `rejectedStand` erwartet; „passt“ ist die Kontrolle.

**Bündelung:** Alle drei Punkte sind Fehlerausgänge von `TenantModelPolicy` unter derselben Stelle `SPEC-382` Nr. 1 b).
Die Lücke entscheidet, ob die Angleichung für den Digest drei weitere Prüfungen mitnimmt. Getrennt bauten zwei Slices
denselben Ausgang zweimal.
[slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) passt nicht: Er legt den Bericht von
`checkCandidate`
fest, nicht das Laden für `decide`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bericht von `checkCandidate` bei nicht passendem `PackageRef` —
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- Keine Änderung am Weg des Audit-Ereignisses — der Slice liefert die Angabe `rejectedStand`, aus der es nach
  `SPEC-041` i) entsteht.
- Keine Prüfung der Unterschriften, von `installationId` oder `scope` — sie nennt `SPEC-041` d) ausdrücklich, und die
  Fälle von slice-330 belegen sie nicht als abweichend.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung: Eine Entscheidung des Architects legt in `SPEC-041` d) oder `SPEC-382` Nr. 1 b) fest, ob `packageId`,
      `version` und kanonische Form zur Prüfung beim Laden zählen und `rejectedStand` tragen, mit Zeile in der
      Historie; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit der Stelle in `Schärft:`.
- [ ] Laden: Fälle in `TenantModelPolicyTest` je Prüfung der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): „passt“
      wertet aus, „passt nicht“ ergibt `FAILED` mit der Kennung nach `SPEC-382` Nr. 1 b) und `rejectedStand` (der
      `digest` immer, die übrigen nach der Festlegung). Der Code folgt.
- [ ] Ausfall der Sicht: Fälle je Kennung der Matrix ergeben `FAILED` mit `POLICY_UNAVAILABLE`; die Probe aus
      slice-330 §6 ist rot, jedes Glied der geänderten Bedingung ist einzeln mutiert in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6).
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
| `spec/specification.md` (`SPEC-041` d) oder `SPEC-382` Nr. 1 b), Historie) | update | Festlegung des Architects |
| `blf/core/blf-policy/src/main/` (`TenantModelPolicy`) | update | `rejectedStand` und Kennung beim Ausfall der Sicht |
| `blf/core/blf-policy/src/test/` (`TenantModelPolicyTest`) | update | Fälle je Zelle der Matrix |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix mit der Erwartung je Zelle und ihrer Spec-Stelle.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält slice-331 nicht `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Angabe `rejectedStand` braucht eine Änderung am Typ des
  Ergebnisses von `PolicyPort` in `blf-api`, die über einen kleinen Vertragsschnitt hinausgeht; dann teilt der Planner.
- `in-progress` → `open` (blockiert): [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) hält
  `in-progress/` und ändert dieselbe Prüfung des Stands; dieser Slice wartet auf dessen Closure.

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

- Zählt die Festlegung `packageId`, `version` und Form nicht zur Prüfung beim Laden, bleibt ein solcher Stand ohne
  Audit-Ereignis; die Entscheidung nennt das ausdrücklich, statt es dem Code zu überlassen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — der Digest war eine Zusage, die als Lücke stand; Paket,
Version und Form prüft der Architect gegen den Wortlaut, bevor sie Lücke heißen; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.

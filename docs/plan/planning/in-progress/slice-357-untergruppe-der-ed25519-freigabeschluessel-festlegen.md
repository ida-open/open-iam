# Slice slice-357: Untergruppe der Ed25519-Freigabeschlüssel festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 (Prüfung der Liste) · `SPEC-463` Nr. 6 c) (Schlüsselform).

**Verantwortlich:** Claude (Zweig `slice-357`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-336` Nr. 1 sagt, ob ein Ed25519-Schlüssel der Allowlist einen Punkt der Untergruppe primer Ordnung
tragen muss und ob der neutrale Punkt abgewiesen wird; die Prüfung in `blf-catalog` und ihre Fälle folgen dem Satz.

Spec-Lücke 1 aus [slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md)
§6 (Code-Review F-3): `SPEC-336` Nr. 1 verlangt für einen Ed25519-Schlüssel die SPKI-Form, nicht die Untergruppe primer
Ordnung und nicht die Abweisung des neutralen Punkts. `Ed25519PublicPoint` weist beides ab, ohne Zusage und ohne Fall.
Die Prüfung der Gruppenordnung verdeckt zugleich `y >= p` und die Wurzelprüfung: Mutiert man eines davon allein, bleibt
`:blf-catalog:test` grün, und fiele die Ordnungsprüfung bei einem Umbau weg, färbte keine Probe rot.

Zuerst ein **Architect-Durchgang**: Der Architect entscheidet zwischen zwei Wegen. Entweder verlangt `SPEC-336` Nr. 1
die Untergruppe primer Ordnung und weist den neutralen Punkt ab, oder der Satz stellt beides frei und die Prüfung
entfällt. Danach baut der Implementer die Fälle zu dem Satz, je Glied der Prüfung einen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Prüfung von P-256-Schlüsseln — deren Glieder haben Fälle mit roter Mutation
  (slice-329 §3); die Lücke betrifft allein Ed25519.
- Keine Änderung am Lastenheft — die Frage ist eine technische Festlegung der Schlüsselprüfung; das Lastenheft sagt die
  Freigabe vor Aktivierung zu, nicht die Gruppe des Punkts.
- Keine Installations-Allowlist — ihr Träger ist die Zeile in [wave-004-kern](../wave-004-kern.md) §4
  („Installations-Allowlist der Freigabeschlüssel“).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt in `SPEC-336` Nr. 1 fest, ob ein Ed25519-Punkt in der Untergruppe primer
      Ordnung liegen muss und ob der neutrale Punkt abgewiesen wird, mit Zeile in der Historie der Spezifikation; eine
      ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-336` in `Schärft:`.
- [ ] `Ed25519PublicPoint` folgt dem Satz; je Glied der Prüfung (Dekodierung, `y >= p`, Wurzel, Gruppenordnung,
      neutraler Punkt) ein Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) mit
      `ALLOWLIST_INVALID` bzw. Übernahme, und jedes Glied einzeln mutiert mit rotem Fall in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6); ein Glied, das ein anderes verdeckt, nennt §3 mit dem Punkt, der es trennt.
- [ ] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `spec/specification.md` (`SPEC-336` Nr. 1, Historie) | update | Entscheidung des Architects |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/Ed25519PublicPoint.kt` | update, falls die Prüfung entfällt | Prüfung folgt dem Satz |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest`) | update | Fälle je Glied zu [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und `SPEC-336` Nr. 1 |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang der Mutationsproben aus slice-329 §3 („Grün geblieben“): `y >= p` allein und die Wurzelprüfung allein sind
  dort gegenüber der Gruppenordnung äquivalent, die Gruppenordnung allein und `point != IDENTITY` allein ohne Zusage.
  Feste Punkte B, 3B, 5B, 10B liegen schon als Fälle vor; ein Punkt kleiner Ordnung und der neutrale Punkt fehlen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-catalog` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält kein Slice `in-progress/`, der die Untergrenze von `blf-catalog` anhebt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung berührt außer Ed25519 auch die Prüfung von
  P-256 oder die Freigabe beim Laden; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts; dann wartet der Slice auf
  den Change Request.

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

- Entfällt die Prüfung, sinkt die Abdeckung von `blf-catalog`; die Untergrenze 90 liegt 13 Zeilen unter dem Ist
  (Nachschau von slice-329, F-9).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-catalog`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (verkörpert, `AGENTS.md` §3.9) — ein Punkt in zweiter Kodierung.

Alle berührten Sub-Areas GF.

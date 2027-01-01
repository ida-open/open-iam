# Slice slice-826: Leserecht des Moduls an ausgeschlossenen Relationsarten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice liegt vor dem
ersten Release in `done/`; `wave-004-kern` schließt ohne ihn, und er wartet nicht auf deren Closure.

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0246](../../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) Nr. 4, 5 und 9. Die Folge-ADR, die diese
Nummern ergänzt oder ablöst, gibt es noch nicht (§4).

**Berührte Spec-Stellen:** `SPEC-456` Nr. 6 d) bis g) · `SPEC-383` · `SPEC-253` Nr. 12 d) · `SPEC-440` Nr. 4 d) ·
`SPEC-057` (`SEC-134`) · THR-048. Die Texte ändert der Architect vor dem Start; der Slice baut sie.

**Verantwortlich:** —

**Autor:** Claude (Architect). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Kern fragt das Leserecht des zuständigen Moduls, wenn eine Prüfung oder Simulation einer Relationsart
folgt, deren Lesen die Objektports ausschließen. Wer das Recht hat, prüft und simuliert vollständig. Wer es nicht hat,
erfährt nichts über diese Beziehungen, auch nicht aus dem Ergebnis einer Regel.

Es geht um fünf Relationsarten: `org_unit_parent`, `identity_unit`, `identity_manager`, `identity_responsible` und
`role_assignment`.

**Warum fest eingeplant:** Der Happy Path von
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) sagt
einem berechtigten Anwender die betroffenen Objekte zu. Wer das Leserecht des Moduls hat, ist berechtigt. Nach
[slice-822](slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md)
fehlen ihm Objekte, die über eine dieser Relationsarten abhängen. Das ist ein Zwischenstand, den der Nutzer am
2027-01-01 mit diesem Folge-Slice hingenommen hat.

**Was der Slice ablöst** (Entscheidungen 2 und 3 in §3 von slice-822):

| Fall | Nach slice-822 | Mit diesem Slice |
|---|---|---|
| Regel über eine solche Relationsart | Das Ergebnis lässt auf die Beziehung schließen, auch ohne Recht des Moduls | Ohne das Recht `ACCESS_DENIED`, mit dem Recht das Ergebnis |
| Betroffene Objekte hinter einer solchen Relationsart | fehlen für jeden, der Hinweis steht immer | Mit dem Recht genannt; ohne das Recht fehlen sie, und der Hinweis steht |
| Änderung nennt eine solche Relation | `ACCESS_DENIED` für jeden | Mit dem Recht geprüft und simuliert, ohne das Recht `ACCESS_DENIED` |

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Öffnung von `getRelation` und `listRelations`: Sie antworten bei diesen Relationsarten weiter `ACCESS_DENIED`.
  Gelesen werden die Beziehungen über den Port ihres Moduls.
- Kein Schreiben über die Objektports: Die fünf Arten bleiben verwaltet.
- Kein Audit der Abweisung beim Ändern: Der Nutzer hat am 2027-01-01 dagegen entschieden. Den Logeintrag baut
  [slice-063](slice-063-log-der-ablehnungen.md).
- Keine Änderung des Lastenhefts: Der Slice erfüllt eine bestehende Zusage.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Angabe des Moduls:** Ein Modul nennt dem Kern je Relationsart die Aktion, die das Lesen verlangt. Identity und
      Access nennen sie für ihre Arten; ohne Angabe bleibt eine Art ausgeschlossen wie nach slice-822.
- [ ] **Fragen in der Laufzeit:** `validate` und `evaluate` fragen diese Aktion über den Autorisierungsschritt bei der
      genannten Relation, der Kardinalität, dem Regelpfad, den betroffenen Objekten und für den Hinweis
      `restrictedToReadable`.
- [ ] **Vertrag und Anleitung:** Die Vertragsfälle der Laufzeit prüfen das Verhalten an Double und Kern; die Anleitung
      nennt die Angabe des Moduls und die neue Abweisung bei Regeln.
- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot. Die Mutationen
      laufen in Wegwerfkopien des committeten Stands; der Beleg nennt je Mutation Fall und Meldung.
- [ ] Die erweiterten Schritte von `SEC-134` laufen in `make e2e-embedded`. Neue Fälle tragen `@spec`, die
      [Matrix](../../../developer/spec-abdeckung.md) ist neu erzeugt.
- [ ] Die Signaturen von `BusinessLogicRuntime` sind unverändert; `make port-signaturen-schreiben` zeigt allein den
      neuen Vertrag.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel, sonst fährt die
      Closure `make integration-test`. Jedes E2E-Target läuft einmal auf dem Stand, der nach `main` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder in §7 festgehalten, dass keine
      Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api` | ändern | Vertrag für die Angabe der verlangten Aktion je Relationsart |
| `blf/core/blf-engine` · Laufzeit | ändern | Fragen an den Stellen des zweiten Liefer-Punkts |
| Module Identity und Access | ändern | Angabe für ihre Relationsarten |
| `blf/testing/blf-testing` | ändern | Double und Vertragsfälle |
| `referenzanwendung` | ändern | Verdrahtung und E2E-Schritte zu `SEC-134` |
| `docs/user/` | ändern | Anleitung für Module und für Aufrufer der Laufzeit |

Dateien, Bindungsort und Zellen mit Erwartung und roter Mutation trägt der Architect mit der Folge-ADR ein.

### Vorab zu klären

Beide Punkte klärt der Architect in der Folge-ADR und der Spezifikation.

**1. Verantwortliche ohne passendes Leserecht.** Zur einzelnen Verantwortlichen einer Dienstidentität gibt es keine
Leseaktion. `identity.responsibility.read` gilt allein mandantenweit für die Listen (`SPEC-383`). Zu entscheiden ist, ob
`identity_responsible` diese Aktion verlangt, eine eigene Aktion je Identität erhält oder ausgeschlossen bleibt. Im
letzten Fall bliebe die Zusage des Lastenhefts dort offen; das ginge dann an den Nutzer.

**2. `organisation.read` auf Typebene.** Der Hinweis folgt allein aus den Rechten und braucht deshalb eine Frage auf
Typebene. `SPEC-383` lässt `organisation.read` mandantenweit allein für die Liste ohne Vorgesetzte zu. Zu entscheiden
ist, ob diese Verwendung erweitert wird oder der Hinweis anders entsteht. Der Hinweis darf dabei nicht verraten, ob es
eine verborgene Beziehung gibt.

Für Rollenzuweisungen kommt `access.report.read` in Betracht, für Einheiten und Vorgesetzte `organisation.read`. Auch
diese Zuordnung legt erst die Folge-ADR fest.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):

- [slice-822](slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md)
  liegt in `done/`.
- Beide Punkte aus §3 „Vorab zu klären“ sind entschieden, und §3 trägt die Zellen.
- Der Nutzer hat die Folge-ADR und die Texte der Spezifikation angenommen; zuvor hat ein Review beide gemeinsam gelesen.
- Der Nutzer hat den Bau am 2027-01-01 freigegeben (erfüllt).
- Kein anderer Lauf ändert den Hauptquelltext von `blf-engine`. Das betrifft vor allem
  [slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md).

**Reihenfolge:** nach slice-569, damit die Klärung keinen dieser Slices aufhält. Ist sie früher fertig, darf die
Koordination ihn vorziehen.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Diff ist nicht mehr in einem Review lesbar. Geteilt wird nach den beiden ersten
  Liefer-Punkten.
- `in-progress` → `open`: Die Spezifikation trägt eine Zelle nicht. Der Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, Review und Verifikation liegen vor, `make gates` und alle E2E-Targets sind auf dem Stand
grün, der nach `main` geht. §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Wer das Leserecht des Moduls nicht hat, erhält bei einer Regel über eine solche Relationsart `ACCESS_DENIED` statt
  bisher eines Ergebnisses. Anwendungen müssen das Recht vergeben oder die Abweisung behandeln.
  **Ausgang:** bei Closure.
- Die zusätzlichen Fragen verlängern Prüfung und Simulation. Messwerte gibt es nicht. **Ausgang:** bei Closure.
- Ein Modul nennt eine zu schwache Aktion und öffnet damit seine Beziehungen. **Ausgang:** bei Closure.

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

Bei Closure mit Läufen, Review, Verifikation, Lerneintrag, Register und Risikoausgängen ausfüllen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Port-Modul, Kern, Module,
Testkit, Referenzanwendung und Anleitung darin.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2027-01-01 gesichtet. Treffer
in `*`: `BEO-ALL/verborgener-wert-bestimmt-die-antwort` (derselbe Gegenstand) und
`BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (Abweisung ohne Recht gegen Abweisung ohne Angabe).

Alle berührten Sub-Areas GF.

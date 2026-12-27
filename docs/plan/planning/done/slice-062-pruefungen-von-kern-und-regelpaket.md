# Slice slice-062: Prüfungen von Kern und Regelpaket

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) (Scope);
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md).

**Berührte Spec-Stellen:** `SPEC-041` · `SPEC-042` · `SPEC-442` · `SPEC-486` · `SPEC-494`

**Verantwortlich:** Codex (Zweig `slice-062`).

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Objekt-, Schema- und Katalogports prüfen mitgegebene Korrelationskennungen nach der Installationsform.
Fehlgeschlagene Paketladevorgänge auf den erreichbaren Mutations- und Arbeitspfaden erzeugen ihr Audit-Ereignis.
Der Läufer der Neuberechnung weist fremde Arbeitsarten nach SPEC-486 ab.

[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt die Befunde R-1, R-19, R-20 und R-21.
Dieser Slice trägt die betroffenen Aufrufstellen von R-1, den Ladeaudit für Objektmutation, Katalogaktivierung und
Neuberechnung aus R-20 und den Nachweis der Abweisung aus R-21.

**Abgrenzung**

- Paketunterschriften, Freigabenachweise und Allowlist stehen in den dafür vorgesehenen Katalogpfaden.
- Annahme und produktive Auswertung der übrigen Ausdrücke aus R-19 folgen den im
  [Wellenplan](../wave-004-kern.md#anschlussbedingungen-aus-der-roadmap) verankerten Ausdrucksfamilien.

Die produktiven Prüfwege für `REJECT`, `DECIDE` und `REQUEST_ACTION` sind
[Slice 302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[Slice 303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) zugeordnet. Ihre
öffentlichen `validate` - und `evaluate` -Einstiege trägt
[Slice 304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
mit Aufrufform und Ladeaudit aus R-20; dort wird auch `analyzeDependencies` nachgewiesen.
[Slice 311](../done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md) übernimmt R-20
für Prozessschritt und Aktivierungsarbeit.
[Slice 310](../done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md) verbindet
die Aufrufform aus R-1 mit gespeicherten Kennungen und dem Prozesswiederanlauf in E2E-046.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Objekt-, Schema- und Katalogports prüfen die Korrelationskennung nach SPEC-042 h) und SPEC-494 vor
      Datenzugriff. Die Fälle belegen die Installationsgrenzen, ungültige Zeichen und die erhaltene Schreibweise.
- [x] Objektmutation, Katalogaktivierung und Neuberechnung melden abgewiesene Ladevorgänge im Audit nach
      SPEC-041 i). Tests beobachten die Korrelation, den Fehlercode und die ausbleibende Fachwirkung.
- [x] `RecalculationRunner` beantwortet andere Arbeit nach `SPEC-486`; Fall je Art der Arbeit.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`, `blf-catalog` und `blf-engine` | update | Gemeinsame Aufrufform und Weitergabe der Ladeabweisung. |
| Referenzkomposition | update | Installationseinstellung und Auditbindung. |
| Tests | neu / update | Formgrenzen, abgewiesenes Laden und fremde Arbeitsarten. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet und führt diesen Slice in ihrer Slice-Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein weiterer Ladepfad benötigt einen eigenen
  Transaktionseigner oder eine neue Runtime-Bindung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-486` wird für die Arbeitsarten geändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** entfallen. Die produktive Prüfung und der gezielt ausgelöste Audit-Ausfall belegen die Auswirkungen.
- Die Spezifikation sagt nicht, was ein Worker nach `SPEC-486` mit einem Fehler der Laufzeit (`java.lang.Error`) tut,
  der nach `SPEC-382` Nr. 1 b) den Aufrufer unverändert erreicht: weiterlaufen, Faden verlieren oder den Prozess
  beenden. [Slice 290](../in-progress/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)
  trägt die offene Festlegung mit Betreiber und Architect.
  **Ausgang:** weiter offen. Die Betriebsentscheidung bleibt über §7 und Slice 290 nachverfolgbar.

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

- **Was hat funktioniert:** Die Referenzkompositionen binden dieselbe Formprüfung an Objekt-, Schema-
  und Katalogports. Die Prüfungen erhalten die Schreibweise und weisen unzulässige Eingaben vor
  Datenzugriff ab. Der Läufer weist fremde Arbeitsarten nach SPEC-486 ab.
- **Was ging anders als geplant:** Eine fehlgeschlagene Audit-Transaktion lässt die fällige letzte Lease stehen.
  Die wiederholte Prüfung liest den Paketstand erneut. Eine bestätigte reguläre Abweisung schreibt Audit
  und Quarantäne gemeinsam. Die bestätigte Policy-Modellabweisung schreibt Audit und ungezählte Wiederholung
  in derselben Transaktion. Die Wiederholung prüft den dann relevanten Modellstand.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-062-code.md),
  [Nachschau R4](../../../reviews/2026-12-09-slice-062-code-r2.md) und
  [Nachschau R5](../../../reviews/2026-12-09-slice-062-code-r3.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-062-verifikation.md).
- **Steering-Loop-Eintrag:** Beim letzten übernommenen Versuch die Fehlerfolge mit und ohne gespeichertes
  Audit beobachten. Regelpaket und Policy-Modell erhalten getrennte Orakel für Versuchszähler,
  Lease-Zustand und genau ein Ereignis. Die Installationseinstellung am tatsächlichen Portaufbau prüfen.
- **Beobachtungs-Register:**
  [Ladeaudit](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-062.md) und
  [offene Betriebsregel](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-062.md).
- **Folge-Slices:** [Slice 290](../in-progress/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)
  trägt die Betriebsregel für Laufzeitfehler.
  [Slice 310](../done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md) trägt E2E-046 und
  [Slice 311](../done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md) die übrigen
  Ladepfade des Prozessschritts und Aktivierungsauftrags. Die Regelsprache und Runtime-Leser folgen dem Wellenplan.
- **Risiken aus §6:** Die Fälle beobachten die Formgrenze und den Audit-Ausfall am produktiven Pfad.
  Entscheidung und Beleg für das Ende eines Workers nach einem Laufzeitfehler bleiben offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

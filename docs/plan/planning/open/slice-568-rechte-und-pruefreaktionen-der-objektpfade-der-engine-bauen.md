# Slice slice-568: Rechte und Prüfreaktionen der Objektpfade der Engine bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) · `SPEC-386` Nr. 4 f), Nr. 5 und Nr. 9 a) (2) · `SPEC-361` Nr. 2 ·
`SPEC-440` Nr. 6 b) · `SPEC-366` Nr. 1 a) · `SPEC-356` Nr. 7.

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)). **Datum:**
2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Stellen **Nr. 6, 8, 9, 11 und 18** der Tabelle in §1 von
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), geschnitten bei
der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 434b). Frage, Ist bei Aufnahme
und Erwartung für den Bau stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Ein Fall belegt jede Reaktion und Portzusage der Stellen Nr. 6 (anderer Code im `Reject`), Nr. 8 (Urheber bei
einem bestehenden Vermerk), Nr. 9 (Eingabe eines berechneten Attributs ohne Prüfung), Nr. 11 (Vorbedingungen des
Schreibpfads und `actor` des Audits) und Nr. 18 (Vergleichsinformation am `MutationGuard`); wo die Festlegung vom Ist
abweicht, folgt der Code ihr.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Stellen der Tabelle —
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) (Nr. 3, 4, 5,
  7, 17)
  und
  [slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) (Nr. 1, 2, 10, 12 bis 16).
- Fälle zu Wegen, die der Hauptquelltext noch nicht führt (etwa der Lauf einer führenden Quelle in Nr. 9 oder der
  fällige Austritt mit `lifecycle-scheduler` in Nr. 11) — der Slice, der den Weg baut, trägt den Fall, für den
  Quellenlauf [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), für den
  Austritt [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md). §3 nennt vor dem
  Code, welche Wege der Bestand führt.
- `jobs` mit den Urhebern je Auftrag und die Prüfung unbekannter Urheber gegen jede Identität (`SPEC-386` Nr. 3 und
  Nr. 9 a), Fassung nach Lastenheft 0.115.0) —
  [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md). Stelle
  Nr. 8 wird
  vor dem Start gegen den geltenden Wortlaut gelesen.
- `validations = NONE` und Beziehungen als Änderung des `ObjectWriter` (Nr. 11) —
  [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) lässt beides zu. Hier bleibt `NONE` abgewiesen;
  der Fall belegt die Reaktion.
- Keine Änderung der Spezifikation — eine Lücke geht als Frage an die Spezifikation (Rückführung in §4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Stelle Nr. 6, 8, 9, 11 und 18 folgt der Code der Spalte „Erwartung für den Bau“ in
      [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) §1; eine
      Zeile,
      die das Ist bestätigt, ändert ihn nicht.
- [ ] Je dieser Stellen ein Fall mit seiner Spezifikationsstelle im KDoc und eine rote Mutation, die in einem eigenen
      Arbeitsbaum läuft (`AGENTS.md` §6). Zu Nr. 18 unterscheidet der Fall die drei Zustände (gleich, verschieden,
      Vergleich fehlt) und `ATTRIBUTE_SOURCE_MANAGED` bei einem geführten Attribut ohne Pseudonymisierung; der
      Bestandsfall in `ObjectMutationCommandRightsTest` legt sich darauf fest (§3 von
      [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; der Slice ändert sie nicht |
| `blf/core/blf-engine/src/main/` | update | Rechteprüfung der Neuberechnung (Nr. 6, 8), Eingabe berechneter Attribute (Nr. 9), Vorbedingungen und `actor` des Schreibpfads (Nr. 11), Vergleichsinformation an den `MutationGuard` (Nr. 18) |
| `blf/core/blf-engine/src/test/` | update | Fälle zu den fünf Stellen, darunter `ObjectMutationCommandRightsTest` |
| `iam/application/open-iam-identity/src/test/` | update | Reaktion des Identitätswächters zu Nr. 18, falls das Orakel sie dort verlangt (§3 von [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)) |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

Vor `next → in-progress` nennt §3 je Stelle die Zustandsmatrix aus ihrem Wortlaut (etwa Nr. 11: Weg × Handelnder —
Principal, Verarbeitung, Lauf, Systemakteur — × Zahl der Änderungen und Handelnden) mit Erwartung und Mutation je
Zelle, die Satztabelle der zitierten Stellen und je Weg aus Nr. 9 und Nr. 11, ob der Hauptquelltext ihn führt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt in
`done/`; beide
ändern die Schreibwege von `blf-engine`. Kein Slice
in `in-progress/` ändert den Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Nr. 18 verlangt eine Änderung der Datenstruktur am `MutationGuard` in `blf-api`
  ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); sie geht in einen
  eigenen Slice davor.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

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

- Eine Festlegung ändert das Ist einer Stelle, und Fälle in anderen Modulen, die es ausgeben, ändern sich mit (aus
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) §6). —
  **Ausgang:** bei
  Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

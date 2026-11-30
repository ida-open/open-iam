# Slice slice-017-review-qualitaet-randbedingungen: Review: Qualitätsanforderungen, Randbedingungen und Rahmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** [LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-09](../../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[LH-QA-10](../../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz),
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität),
[LH-QA-17](../../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit),
[LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-23](../../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[LH-QA-25](../../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[LH-QA-26](../../../../spec/lastenheft.md#lh-qa-26--wartbarkeit-iam-publikations--und-kompatibilitätsqualität),
[LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen),
[LH-QA-39](../../../../spec/lastenheft.md#lh-qa-39--dauer-von-quellenlauf-und-bestandsaufnahme),
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[LH-QA-27](../../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
[LH-QA-28](../../../../spec/lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e),
[LH-QA-29](../../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e),
[LH-QA-30](../../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e),
[LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
[LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[LH-QA-36](../../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[LH-QA-37](../../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[LH-QA-38](../../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[LH-RB-02](../../../../spec/lastenheft.md#lh-rb-02--zurückgezogen-randbedingung),
[LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp),
[LH-RB-04](../../../../spec/lastenheft.md#lh-rb-04--zurückgezogen-randbedingung),
[LH-RB-05](../../../../spec/lastenheft.md#lh-rb-05--zurückgezogen-randbedingung),
[LH-RB-06](../../../../spec/lastenheft.md#lh-rb-06--zurückgezogen-randbedingung),
[LH-RB-07](../../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[LH-RB-08](../../../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
[LH-RB-09](../../../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard),
[LH-RB-10](../../../../spec/lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele),
[LH-RB-11](../../../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-RB-13](../../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[LH-RB-15](../../../../spec/lastenheft.md#lh-rb-15--lizenz-mit),
[LH-RB-16](../../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff).

**Berührte Spec-Stellen:** die Abschnitte von `spec/specification.md` und `spec/architecture.md`, die die
Rückverfolgbarkeit der
Spezifikation den Anforderungen aus §Bezug zuordnet, dazu Lastenheft §1, §2, §5 und §6 sowie die Stellen, die
keiner Anforderung zugeordnet sind.

**Verantwortlich:** Claude Code (Zweig `slice-017`)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Anforderungen aus §Bezug samt ihren Stellen in Spezifikation und Sicht sind einmal geprüft; der Bericht
nennt Befunde und Ungeprüftes.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Korrekturen an `spec/`, ADRs oder Anleitungen — Gegenstand von `slice-031`; so lassen sich die Prüfungen
  gleichzeitig führen.

- Anforderungen anderer Gebiete — eigene Slices der Welle.
- Neue Messungen an Zielsystemen oder Werkzeugen — sie gehören in den Slice, der das Teil baut.
- Neue Zusagen und Funktionen — ein Review prüft den Bestand.
- Die Gegenstände von `slice-006` bis `slice-010` — sie bleiben in `open/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Bericht unter `docs/reviews/` führt zu jeder Anforderung aus §Bezug einen Befund oder Negativbefund und
      nennt, was ungeprüft blieb.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Für diesen
      Slice ist es der Bericht aus dem ersten Punkt; ein zweites volles Review gibt es nicht.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/reviews/<Datum>-slice-017.md` | neu | Bericht nach der Vorlage des Review-Berichts |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-011-review-leitfaden-spec` liegt in `done/`.

**Budget:** Gebiet rund 9334 Zeilen; Aufwand 75 Agentenminuten; erwartet rund 12 HIGH.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): entfällt; Ungeprüftes nennt der Bericht.
- `in-progress` → `open` (blockiert — Carveout?): Der Prüfstand ändert sich während des Laufs.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt. — **Ausgang:** weiter offen: →
  `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`.
- MEDIUM aus dem Folgelauf zu `slice-013` (`docs/reviews/2026-11-30-slice-013-folgelauf.md`, `F2-X-2`): im Bericht
  weiter offen (X-1). — **Ausgang:** weiter offen: → `BEO-ALL/uebergebener-befund-ohne-traeger`.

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

- **Was hat funktioniert:** Ein Lauf, gleichzeitig mit drei weiteren: 3 HIGH, 18 MEDIUM (einer außerhalb des Gebiets),
  9 LOW, 2 INFO. Jede Kennung aus §Bezug steht im Bericht (mechanisch nachgezählt; ein eigener Verifikationslauf fand
  nicht statt).
- **Was ging anders als geplant:** Die Pflichtfälle von zwölf Qualitätsanforderungen und die Werte in §3 bis §6 der
  Spezifikation blieben ungeprüft; der Bericht nennt sie.
- **Aufwand und Ertrag:** 14 Agentenminuten gegen 75 je Gebiet für Prüfung und Korrektur; 3 HIGH gegen erwartete rund
  12.
- **Freigaben des Nutzers:** 2026-11-30: Zuschnitt als reiner Prüf-Slice mit festem Budget; Ablage der Berichte;
  Entscheidungen zu den HIGH (slice-031).
- **Verschobene Befunde:** HIGH gehen an slice-031; MEDIUM, LOW und INFO bleiben im Bericht, die Closure der Welle
  entscheidet.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Zugesagte Werte sind in der Spezifikation als verstellbare Defaults
  geführt (H-2, slice-031).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-017.md` ergänzt in
  `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` und `BEO-ALL/zusage-ohne-prueffall`; neu
  `BEO-ALL/uebergebener-befund-ohne-traeger`, dazu Beleg in `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`.
- **Folge-Slices:** slice-031.
- **Risiken aus §6:** weiter offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

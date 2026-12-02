# Slice slice-034-mandantengrenze-verweise-und-ruecknahme: Grenze der Verweis-Funktionen und Rücknahme

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-501`, `SPEC-137`, `SPEC-239`, `SPEC-450`, `SPEC-452`, `SPEC-357`, `SPEC-364`,
`SPEC-440`, `SPEC-119`, `SPEC-340`, `SPEC-382`, `SPEC-206`, `SPEC-503`, `ARC-112`; im Lastenheft
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Verweis-Funktionen wirken nicht über die Grenze eines Mandanten, und die Rücknahme eines
freigeschalteten Werts bleibt nicht neben einem abgewiesenen Teil des Auftrags stehen.

Befunde N-M-7 und N-M-5 (beide MEDIUM) aus `2026-11-30-slice-031-nachschau.md` (Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`). Entschieden vom Nutzer
am 2026-11-30: ein eigener Slice, vor den übrigen MEDIUM. Am selben Tag dazugenommen, ebenfalls aus dem Bericht:
N-M-6 und N-M-4.

- N-M-7: Suchbasen und Konto-Basen wählt der Aufrufer frei. Teilen sich zwei Mandanten ein Verzeichnis und darf das
  Verweiskonto des einen weiter lesen und schreiben, entfernt er Mitgliedschaften in Gruppen des anderen.
- N-M-5: Als Entzug gelten Deaktivieren, Löschen und Entziehen einer Zuordnung. Das Entfernen eines Werts aus einem
  freigeschalteten Feld wie `sshPublicKey` unterbleibt, wenn ein anderer Teil abgewiesen wird.

- N-M-6: Das Audit eines Verweis-Entfernens trägt keine Namen und DNs, `accountRef` entsteht allein aus `formerDn`;
  beim Entfernen über Namen nennt es weder Konto noch Gruppen.
- N-M-4: Die Sperrliste für `ldap` führt einige Felder für Anmeldegeheimnis und Gültigkeit nicht, etwa
  `authPassword`, `pwdStartTime`, `pwdEndTime`, `shadowMax`.

**Übernimmt:** `slice-033`.

Nach dem Review (`docs/reviews/2026-11-30-slice-034.md`, H-1) dazugenommen: N-H-1, weil beide dieselbe Definition des
Entzugs in SPEC-239 betreffen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen MEDIUM der Berichte — sie liest der Slice, der den jeweiligen Teil baut.
- Zusätzliche Objektklassen für LDAP-Einträge — Gegenstand von `slice-032`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Verweis-Funktionen: auf Basen begrenzt, die nicht der Aufrufer festlegt, und das Audit nennt, wessen Verweise
      wo entfernt wurden; samt Pflichtfällen, darunter zwei Mandanten in einem Verzeichnis.
- [x] Die Rücknahme eines Werts aus einem freigeschalteten Feld läuft wie ein Entzug, und SPEC-239 und SPEC-137
      bestimmen den Entzug in jedem Fall gleich; samt Pflichtfällen.
- [x] Die Sperrliste für `ldap` führt die Felder für Anmeldegeheimnis und Gültigkeit, samt Pflichtfall.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`.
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
| `spec/lastenheft.md` | update | Grenze der Basen, Audit, eine Definition des Entzugs, gesperrte Felder ohne Zusage der Vollständigkeit |
| `spec/specification.md`: SPEC-501, SPEC-357, SPEC-440, SPEC-364, SPEC-503 | update | Festlegung der Basen, `within`, `OperatorDeclarations.referenceScope`, Namen ohne `=`, Audit, Höchstzahl |
| `spec/specification.md`: SPEC-137, SPEC-239, SPEC-119, SPEC-340, SPEC-382, SPEC-450 | update | eine Definition des Entzugs (übernommen von `slice-033`), Ausgang behaltener Werte |
| `spec/specification.md`: SPEC-452 | update | Sperrliste `ldap` und, wegen derselben Lücke, `active-directory`; freischaltbare und einschränkende Felder, auch `google` |
| `spec/specification.md`: SPEC-206 | update | `UntagUser`, sonst ist ein zurückgenommener Tag nicht entfernbar |
| `spec/specification.md`: Pflichtfälle | update | `REF-CT-03`, `TGT-CT-08`, `TGT-CT-12`, `LDAP-E2E-013` bis `-015`, `PROV-E2E-019`, `POL-E2E-034`, `SEC-83` |
| `spec/architecture.md`, [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), `docs/user/` | update | Sicht, Entscheidungen, Anleitungen |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Grenze verlangt mehr als eine Angabe an der Bindung.
- `in-progress` → `open` (blockiert — Carveout?): Eine neue Zusage im Lastenheft ist nötig und nicht entschieden.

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

- Bis zur Umsetzung baut ein Slice die Funktionen ohne Mandantengrenze. — **Ausgang:** entfallen: Die Grenze steht
  in der Spezifikation, bevor ein Slice die Funktionen baut.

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

- **Was hat funktioniert:** Ein Review, eine Korrekturrunde, eine Nachschau; H-1, H-2 und N-H-1 sind behoben.
- **Was ging anders als geplant:** Der Slice übernahm slice-033 und brachte neue Zusagen ins Lastenheft; die Grenze
  verlangt mehr als eine Angabe an der Bindung (Rückführungs-Trigger aus §4 nicht gezogen). Die Zusage zu gesperrten
  Feldern wurde enger (N-M-1).
- **Reviews:** `docs/reviews/2026-11-30-slice-034.md` und
  `docs/reviews/2026-11-30-slice-033-und-slice-034-nachschau.md`. Ein
  eigener Verifikationslauf fand nicht statt.
- **Freigaben des Nutzers:** 2026-11-30: N-M-4 und N-M-6 dazu (über „Bitte nicht unötig pausieren“ als Empfehlung
  angenommen); Push nach Review.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Mindestumfang der Feldsperre im Lastenheft (slice-035).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-034.md` ergänzt in
  `BEO-ALL/korrektur-erzeugt-neue-luecke`; die Regel „eine Nachschau“ hat die Schleife begrenzt.
- **Folge-Slices:** slice-035.
- **Risiken aus §6:** entfallen, siehe §6.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

# Slice slice-329: Abdeckungslücken in Katalog, Modell und IAM-Ports schließen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-027`, `SPEC-041`, `SPEC-336` (Regelpaket, Freigabe, Freigeberschlüssel) ·
[LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) ·
[LH-FA-36.a](../../../../spec/specification.md#lh-fa-36a--mandantenkontext-und-isolation) · `SPEC-460` (Ausdrücke) ·
`SPEC-123` (Audit-Ereignis) · `SPEC-358` (Port der führenden Quelle) · `SPEC-338` (Verantwortliche).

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

**Ziel:** `blf-catalog`, `blf-model`, `open-iam-api` und `open-iam-domain` erreichen das Ziel nach `SPEC-538`, mit
Fällen zu den Zusagen ihrer ungedeckten Teile. Der Slice ist der erste mit Fällen der Welle: Er hat den kleinsten
Abstand und erprobt den Ablauf aus Fällen, Mutationsproben und Anheben der Untergrenzen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:


- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Umbau des Hauptcodes — der Slice liefert Fälle. Braucht ein Fall eine Naht (Sichtbarkeit, Konstruktor), nennt §3
  sie mit Grund vor dem Code; mehr ist eine Plan-Änderung.
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Katalog: Regelpaket-Katalog, Mandanten-Allowlist und Freigeberschlüssel (`RulePackageCatalog`, `TenantAllowlist`,
      `AllowlistRecords`, `ApprovalKeys`, `Ed25519PublicPoint`) haben Fälle zu Happy, Boundary und Negative aus
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), darunter eine
      abgewiesene Unterschrift und ein fremder Mandant.
- [ ] Modell: Zahlausdrücke (`NumericExpressions`) und die Audit-Ergänzungen (`Audit*Supplement`, `AuditJson`) haben
      Fälle zu `SPEC-460` und `SPEC-123`; die Fälle liegen in `blf-model-tests`.
- [ ] IAM-Ports: `SourcePort` und die kleineren Typen in `open-iam-api` sowie `RoleOwnerPrincipal` in `open-iam-domain`
      haben Fälle zu
      [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- [ ] Die Untergrenzen der berührten Module sind nach
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem
      Closure-Stand angehoben, in `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` gleich; `make coverage-check`
      meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [ ] Gezielte Mutationsproben: Je Liefer-Punkt ist mindestens eine Mutation einer geprüften Stelle in einem eigenen
      Arbeitsbaum des committeten Stands rot beobachtet; die Tabelle steht in §3.
- [ ] `make gates` grün.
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
| `blf/core/blf-catalog/src/test/` | neu, update | Fälle zu Katalog, Allowlist, Schlüsseln |
| `blf/testing/blf-model-tests/src/test/` | neu, update | Fälle zu Zahlausdrücken und Audit-Ergänzungen; `blf-model` hat keine eigenen Tests (`make architecture-check`) |
| `iam/ports/open-iam-api/src/test/`, `iam/domain/open-iam-domain/src/test/` | neu, update | Fälle zu Quellport und Verantwortlichen |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Die Abstände sind klein (gemessen 2026-12-10: Katalog 77,6 %, Modell 78,2 %, Ports 71,7 %, Domäne 73,6 %); der Slice
  nimmt die Zeilen mit Zusage, nicht die billigsten.
- Mutationsproben (Tabelle im Lauf, je Liefer-Punkt mindestens eine): Unterschriftsprüfung der Freigabe immer wahr;
  Allowlist ignoriert den Mandanten; Rundung eines Zahlausdrucks vertauscht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-327 liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`, und
keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-296, slice-297, slice-303 für `blf-catalog` und
`blf-model`). Die ADRs aus slice-328 und slice-342 sind `Accepted`, und dieser Plan ist nach ihnen neu geschnitten
(Welle §5).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht; dann trägt ein vorgelagerter Slice den Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert (slice-296,
  slice-297, slice-303 für `blf-catalog` und `blf-model`), geht nach `in-progress/`; dieser Slice wartet auf dessen
  Closure, weil seine Fälle sonst einen Stand prüfen, der gerade wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für die berührten Module mindestens
das Ziel nach `SPEC-538` oder §7 nennt die Spec-Lücke, die es verhindert, und die Closure-Notiz verankert Review und
Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` — ein Fall prüft die Zusage, nicht das Ist;
`BEO-ALL/fitness-mutation-wirkungslos` — die Mutationsproben der DoD laufen in einem eigenen Arbeitsbaum und müssen rot
werden; `BEO-ALL/tragende-stelle-ohne-fall` — jede Exit- oder Fehlerzusage im Gegenstand bekommt ihren Fall.

Alle berührten Sub-Areas GF.

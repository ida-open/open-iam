# Slice slice-066: Freigabenachweis der Regelpakete

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Berührte Spec-Stellen:** `SPEC-041` · `SPEC-185` · `SPEC-463` · `SPEC-113`

**Verantwortlich:** open-iam-w2 (Agent), Zweig `slice-066`

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Regelkatalog nimmt und aktiviert ein Paket allein mit Freigabenachweis nach `SPEC-041`: Digest,
`installationId`, `scope` und die Unterschriften von Ersteller und Freigebendem werden geprüft, die beiden sind
verschiedene Principals mit verschiedenen Schlüsseln aus der Allowlist, und eine fehlende Unterschrift ist
`RULE_PACKAGE_NOT_APPROVED`. Heute nimmt `submit` allein die Bytes, und `activate` aktiviert einen Stand ohne
Unterschriften: Ein Principal mit beiden Rechten aktiviert Kundenlogik allein. Die Bedrohung führt das Register der
Spezifikation als `THR-006` und `THR-051` mit dem Negativtest `SEC-52`, Status offen bis zum bestandenen Test
(`SPEC-113`). Sicherheitsrelevant, deshalb früh in der Reihenfolge (Drift-Log der Roadmap).

Löst R-26 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review der Closure
von `wave-010-durchstich` F-1 b); `slice-040` §3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Reihenfolge und `RULE_PACKAGE_SUPERSEDED` (`SPEC-041` f)) und die Ereignisse nach h) über `REJECTED` hinaus —
  `wave-004-kern`, deren Zeile den Regelkatalog führt.
- Verwaltung und Wechsel der Allowlist (`SPEC-185` übrige Nummern, `SPEC-336`) — `wave-004-kern`; hier gilt eine
  Allowlist, die die Komposition übergibt.
- Personen hinter den Principals (`SPEC-041` c), zweiter Satz) — `wave-005-iam` mit der Zuordnung nach `SPEC-346`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `submit`, `activate` und das Laden prüfen Digest, `installationId`, `scope` und beide Unterschriften
      (`SPEC-041` a), d)); ein Fehler ist `RULE_PACKAGE_SCOPE_MISMATCH` bzw. `RULE_PACKAGE_INTEGRITY_FAILED` (e)), der
      aktive Stand bleibt unverändert. Fall je Bedingung, rot unter Mutation.
- [ ] Eine fehlende Unterschrift, ein Schlüssel ohne Principal, derselbe Schlüssel oder derselbe Principal für beide
      Rollen ist `RULE_PACKAGE_NOT_APPROVED` (`SPEC-041` c), e)); die Fälle aus `SEC-52` für Regelpakete grün.
- [ ] Das Paket der Referenzanwendung trägt einen Freigabenachweis mit zwei Schlüsseln, die der Lauf erzeugt; die
      Allowlist übergibt die Komposition; `make durchstich` und `make durchstich-ganzer-weg` grün.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog` (`RulePackageCatalog`) | update | Prüfung des Freigabenachweises bei Entgegennahme, Aktivierung und Laden |
| `blf-security` oder `blf-model` | update | Prüfung der Unterschriften nach `SPEC-463` Nr. 6 |
| Basiskomposition, `regelpakete/`, Durchstich-Tests | update | Nachweis, Schlüssel je Lauf, Allowlist |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-062` liegt nicht in `in-progress/`, beide ändern `RulePackageCatalog.kt`.
Der Start läuft parallel zu `slice-054`, nicht danach: Beide teilen keine Datei (`slice-054` ändert das Keycloak-Ziel,
dieser Slice den Katalog der Regelpakete); die Verteilung hat der Mensch am 2026-12-02 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Prüfung der Unterschriften verlangt einen Port in `blf-api`; der Port geht in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): `SPEC-463` Nr. 6 legt ein Verfahren fest, das die gepinnte JDK nicht trägt.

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
  **Ausgang:** bei Closure.
- Schlüssel der Unterschriften gelangen ins Repository (`AGENTS.md` §3.1, keine Schlüssel im Repo) — **Ausgang:** bei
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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/urheberregeln-oeffnen-ketten` (2×) — Ersteller und Freigebender
sind Urheber; die Prüfung c) hält Principals, nicht Personen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

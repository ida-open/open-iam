# Slice slice-160: Autorisierungsschritt: nicht aktive Identität, Systemrollen und vorbehaltene Aktionen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) (Nr. 6: vorbehaltene Aktionen).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 2 c) bis e), Nr. 3, Nr. 4 und Nr. 8 · `SPEC-383` · `SPEC-393` · `SPEC-500`
(`SRP-CT`)

**Verantwortlich:** Codex (Implementer, Zweig `slice-160`).

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Autorisierungsschritt von `blf-security` hält die Schritte c) bis e) von `SPEC-382` Nr. 2: Ist dem
Principal eine Identität zugeordnet und ist sie nicht `active`, endet die Operation mit `ACCESS_DENIED`, ohne den Port
zu fragen; bei einer vorbehaltenen Aktion (`SPEC-383`) ohne die Systemrolle `security-officer` ebenso; die Systemrollen
bestimmt der Schritt je Entscheidung über `SystemRoleProvider` und trägt sie in `Subject.systemRoles`. Ein Systemkontext
erhält nie eine vorbehaltene Aktion (`SPEC-382` Nr. 4).

Dazu gehört der Ausfall des Providers am Schritt, `POL-CT-20` (`SPEC-382` Nr. 8): Wirft `SystemRoleProvider`,
überschreitet der Aufruf `POLICY_MAX_DURATION` (`SPEC-393`) oder liefert der Provider keine Menge, gilt die Policy
nach `SPEC-382` Nr. 3 als nicht auswertbar. Der
Schritt endet mit `POLICY_UNAVAILABLE`, nie mit `ACCESS_DENIED` oder `ALLOW`, ohne Frage an den Port, ohne Wirkung und
ohne Audit-Ereignis; danach ist der Principal wieder erreichbar.

**Herkunft:** [`slice-137`](../done/wave-002-ports/slice-137-policy-ports-und-systemrollen.md), §3 „Benannt statt
gebaut“
(Aufruf von `SystemRoleProvider`, Prüfung vorbehaltener Aktionen) und Verifikation V-1, V-2 (Nr. 2 c) war dort nicht
benannt); `POL-CT-20` und `POLICY_MAX_DURATION` als „nicht auswertbar“ aus der Closure von
[`slice-163`](../done/wave-002-ports/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md)
(Review F-2 c)).

**Fehlergrenze aus
[`slice-193`](../done/wave-002-ports/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md):**
Beim Autorisierungsschritt unterscheidet der Lesefehler-Fall den gewöhnlichen Ausfall von einer weitergereichten
`TransactionFailed` sowie `ScopeViolation` und `Error` (`SPEC-382` Nr. 1 b), `SPEC-441`).
Auslöser ist die Umsetzung der Lesesicht am Schritt. Der Fall führt die fehlerhafte Wiedergabe als
`POLICY_UNAVAILABLE` auf die gewöhnliche Lesestörung zurück.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Zuordnung der Identität zum Principal (`SPEC-382` Nr. 2 b), `SPEC-346` Nr. 3) und das Setzen von `Caller.identity`
  durch `resolve` — `open-iam-identity`, `wave-005-iam`; die Fälle hier setzen die Identität im `Caller` selbst und
  belegen allein, was der Schritt mit ihr tut.
- `POL-CT-06` mit der Bedingung entscheidender Handlungen (`SPEC-348` Nr. 2) — `slice-161`; der Fall braucht die
  Zuordnung und das Audit der Handlung, beides nicht in `blf-security`.
- Die Zuteilung der Rolle `security-officer` — sie bestimmt der Provider des Betreibers (`SPEC-382` Nr. 3); das
  Framework liefert keine Umsetzung von `SystemRoleProvider`.
- Die ausgelieferte Policy und ihre Prüfung der Identität — `wave-004-kern` (`slice-073`); die Prüfung im Schritt gilt
  unabhängig von der Umsetzung des Ports.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Schritt weist eine zugeordnete, nicht aktive Identität mit `ACCESS_DENIED` ab, ohne den Port zu fragen, auch
      für eine Operation, die keine Erlaubnis der Policy braucht (`SPEC-382` Nr. 2 c), Nr. 5 a) und e)); die Abweisung
      ist wie eine fehlende Berechtigung der Operation erfasst.
- [x] Der Schritt fragt `SystemRoleProvider` je Entscheidung und füllt `Subject.systemRoles`; eine vorbehaltene Aktion
      ohne `security-officer` endet mit `ACCESS_DENIED`, in einem Systemkontext immer; bei Ausfall des Providers trägt
      der Principal die Rolle nie (`SRP-CT-03`); bei Wurf, Zeitüberschreitung oder fehlender Menge endet der Schritt
      mit `POLICY_UNAVAILABLE` (`SPEC-382` Nr. 3, `POL-CT-20`).
- [x] Je Weg ein Fall im Test des Schritts — nicht aktive Identität, vorbehaltene Aktion mit und ohne Rolle,
      Systemkontext, Ausfall des Providers (Wurf, Überschreitung von `POLICY_MAX_DURATION`, fehlende Menge),
      jeder rot unter dem
      Bruch seiner Sicherung (Mutationsprobe).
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
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security` (`DefaultAuthorizationStep`) | update | Schritte c), d), e) von `SPEC-382` Nr. 2; `SystemRoleProvider` je Entscheidung |
| `blf-security` (`SystemRolesAtDecision`) | neu | Zeitgrenze für den Provider, gültige Ergebnismenge und strukturierte Meldung des Ausfalls nach SPEC-128 |
| `blf-security` (`AuthorizationLog`) | neu | Korrelierte Abweisungen und Adapterabbrüche nach SPEC-128 |
| `blf-security` (Test des Schritts) | update | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): Fälle mit zählendem Policy-Double und gebundener Frist |

- Der Vier-Argument-Konstruktor bindet keinen Provider. Bei einem gebundenen Provider begrenzt ein quittierbarer
  Aufruf ohne Transaktion dessen Laufzeit. Den Policy-Port fragt der Aufruf weiterhin im Transaktionsfaden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [`slice-137`](../done/wave-002-ports/slice-137-policy-ports-und-systemrollen.md)
liegt in `done/`, `wave-003-persistenz` ist eröffnet und kein anderer Slice in `in-progress/` ändert
`DefaultAuthorizationStep`. `SPEC-382` Nr. 3 legt die Abweisung bei Ausfall des Providers fest.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die vorbehaltenen Aktionen brauchen einen Katalog jenseits von
  `SPEC-383` (etwa eine Liste je Modul); er geht in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-382` Nr. 2 oder Nr. 3 wird in Reihenfolge, Name oder Abweisung
  geändert.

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

- Der Schritt prüft die nicht aktive Identität, und `GrantPolicy` weist sie ebenfalls ab: Bricht die Prüfung im Schritt,
  bleibt die Suite grün, solange kein Fall zählt, dass der Port nicht gefragt wird (`BEO-ALL/tragende-stelle-ohne-fall`)
  — **Ausgang: entfallen.** Der Test scheitert beim ersten unerlaubten Aufruf, die Gegenprobe prüft die Schranke.
- Heute setzt `resolve` die Identität nie; die Prüfung im Schritt ist bis `wave-005-iam` ohne Aufrufer und allein durch
  die Fälle belegt — **Ausgang: weiter offen.** Die Referenz setzt die Identität für den PostgreSQL-Fall, der produktive
  Zuordnungspfad gehört zu `wave-005-iam`. Beleg im Beobachtungs-Register.
- Eine fehlende Menge und eine leere Menge haben unterschiedliche Folgen. `POL-CT-20` belegt den Ausfall und die
  Wiederkehr, der Fall der vorbehaltenen Aktion belegt die reguläre leere Menge. **Ausgang: entfallen.** Der Fall
  unterscheidet reguläre leere Rollen, fehlende Ergebnismenge und Wiederkehr des Providers.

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

- **Was hat funktioniert:** Die Identitätsschranke, ihr korreliertes Abweisungslog und der Provider-Abbruch sind belegt.
  Auch ein werfender Log-Handler erhält den Fachfehler.
- **Was ging anders als geplant:** Die Erstverifikation fand die fehlende Meldung zur inaktiven Identität und ein zu
  grobes Orakel für das Wartebudget. Beide Gegenproben sind auf `e38f43e4` gezielt rot.
- **Steering-Loop-Eintrag:** Geschärfter Test. Das Wartebudget wird am Argument des Warteaufrufs gegen 1.000.000.000 ns
  geprüft.
  liegt in `blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/SecurityTest.kt`
- **Beobachtungs-Register:**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-160.md).
- **Folge-Slices:** Die produktive Zuordnung der Identität folgt `wave-005-iam`. Die entscheidende Handlung hat ihren
  Fall in `slice-161`.
- **Risiken aus §6:** Die Ausgänge stehen bei den Einträgen.
- **Nachweise auf `main` (`e38f43e4`):** `make gates` mit 556 grünen Port-Vertragsfällen und Stempelcheck.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` jeweils mit Exit 0.
  [Nachschau](../../../reviews/2026-12-08-slice-160-r4.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-160-verifikation-r2.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/auslassung-ohne-benennung` (verkörpert): was `SPEC-382` Nr. 2 und Nr. 3 hier
auslässt, steht in §1 und §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

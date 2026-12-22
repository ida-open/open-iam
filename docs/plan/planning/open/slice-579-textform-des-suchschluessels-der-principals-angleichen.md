# Slice slice-579: Textform des Suchschlüssels der Principals angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis g) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Berührte Spec-Stellen:** `SPEC-346` Nr. 1 b) und Nr. 2 · `SPEC-446` Nr. 3 c) und `SPEC-470` (Speicherform von
Bytefolgen) · `SPEC-349` (Datensätze, Suche je Principal) · `SPEC-340` Nr. 2 (Ruheeintrag) · Eintragsart
`PRINCIPAL_LINK_END` des Einschränkungsprotokolls. Den Nachtrag schreibt der Architect vor dem Bau (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `principalKey` hat an jeder Stelle, an der er gespeichert, verglichen oder archiviert wird, dieselbe
festgelegte Textform, und ein vorhandener Bestand findet seine Principals danach weiter.

**Herkunft:** Code-Review R8 von [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md).
`principalKey` ist eine Bytefolge und steht nach `SPEC-446` Nr. 3 c) als `TEXT` in Base64url, ohne Auffüllzeichen
(`SPEC-470`), also mit 43 Zeichen. `PrincipalKeys.key` in `PrincipalRecords.kt` speichert dagegen 64
Hexadezimalzeichen. Der Code weicht ab.

**Warum ein eigener Slice:** Die Stelle liegt schon auf `main` und ist kein Gegenstand von slice-315. Das
Angleichen betrifft gespeicherte Zeilen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Schreiber von Zuordnungen — sie kommen mit den übrigen Slices von `wave-005-iam` und benutzen die Form.
- Keine Abfrage je Principal — sie baut [slice-532](slice-532-zuordnungen-der-principals-berechtigt-abfragen.md).
- Kein Eintrag `PRINCIPAL_LINK_END` — ihn schreibt
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); er
  übernimmt die Form.
- `principal_pair_lookup` bleibt: Er ist ein Digest des Paars, kein Suchschlüssel unter einem Mandantenschlüssel.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Eine Form:** Bildung, Speicherung und Vergleich von `principalKey` in Zuordnung und Ruheeintrag verwenden die
      festgelegte Form über eine gemeinsame Stelle. Die Zellen K-1 bis K-3 in §3 laufen in `make test`, K-1 auch in
      `make integration-test`.
- [ ] **Vorhandener Bestand:** Zeilen mit der alten Form werden behandelt, wie es der Architect festgelegt hat, auch
      nach dem Restore einer Sicherung mit alter Form. Die Zellen K-4 und K-5 belegen es, und die Betreiberanleitung
      nennt einen nötigen Schritt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/main/` (`PrincipalRecords.kt`, `RecordDormancy.kt`, `RecordPrincipalIdentity.kt`) | update | Form an einer Stelle bilden; Vergleiche lesen sie |
| `iam/ports/open-iam-api/src/main/` (`Dormancy.kt`) | gelesen | Vertrag des Ruheeintrags, KDoc zur Form |
| `iam/application/open-iam-identity/src/test/` | update | K-1 bis K-3, vorhandene Fixtures auf die Form |
| Integrationseinheit der Persistenz (`PrincipalLinkIntegrationTest.kt`) | update | K-1 und, falls festgelegt, K-4 und K-5 an gespeicherten Zeilen |
| `referenzanwendung/src/durchstich/` (Fixtures mit `principal_key`) | update | Fixtures auf die Form |
| `docs/referenzanwendung/` | update, falls §4 einen Umstellungsschritt festlegt | Schritt des Betreibers |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | aus den Läufen |

**Zellen** (die festgelegte Form ist Base64url ohne Auffüllzeichen mit 43 Zeichen, die alte 64 Hexadezimalzeichen):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| K-1 | Zuordnung mit bekanntem HMAC als festem Vergleichswert | die Zeile führt genau die festgelegte Form; Suche über Principal und `principalKey` trifft sie | andere Kodierung beim Schreiben | Unit, Integration |
| K-2 | Zeile einer gelöschten Identität und Ruheeintrag desselben Principals | beide werden über dieselbe Form gefunden | eine der beiden Stellen kodiert selbst | Unit |
| K-3 | Schreiben eines Werts in anderer Form, je andere Länge, Füllzeichen, andere Kodierung | abgewiesen vor dem Schreiben, falls der Nachtrag das Abweisen nennt; sonst entfällt die Zelle | Prüfung der Form ausgelassen | Unit |
| K-4 | Bestand mit Zeilen und Ruheeinträgen in alter Form | nach der Festlegung aus §4; der Principal wird aufgelöst, und es entsteht keine zweite Zeile zu ihm | mit der Festlegung zu benennen | nach §4 |
| K-5 | Restore einer Sicherung mit alter Form nach der Umstellung | nach der Festlegung aus §4 | mit der Festlegung zu benennen | nach §4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Nachtrag des Architects gilt auf `main`. `SPEC-346` Nr. 2 nennt die Form aus
`SPEC-446` Nr. 3 c) ausdrücklich, und der Umgang mit Zeilen und Ruheeinträgen in Hexadezimalform ist festgelegt, auch
nach dem Restore einer älteren Sicherung. K-4 und K-5 bekommen Erwartung, Mutation und Stufe. K-3 bleibt nur, wenn der
Nachtrag das Abweisen nennt.

**Start** (`next` → `in-progress`): [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
liegt in `done/`, [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und kein Slice in
`in-progress/` ändert `PrincipalRecords.kt` oder `RecordDormancy.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor im Hauptcode der erste Schreiber einer Zuordnung entsteht
und bevor
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) beginnt.
Dessen Eintrag trägt `principalKey` in die Ablage, die nur angehängt wird.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung verlangt ein eigenes Upgrade-Werkzeug mit
  eigenem Target; dann trägt ein Folge-Slice den zweiten Liefer-Punkt.
- `in-progress` → `open` (blockiert): Ein weiterer Speicherort von `principalKey` taucht auf, zu dem der Nachtrag
  nichts sagt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Umgang mit dem Bestand in Hexadezimalform ist offen (§4). — **Ausgang:** bei der Closure.
- Ein Slice von `wave-005-iam` schreibt Zuordnungen, bevor dieser schließt; dann entstehen neue Zeilen in alter Form.
  — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert ein IAM-Modul und
Fixtures.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich`
(Bildung und Vergleich an einer Stelle).

Alle berührten Sub-Areas GF.

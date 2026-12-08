# Slice slice-193: Lücken der Policy-Ports: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 1 · `SPEC-385` Nr. 6 · `SPEC-387` Nr. 7 c) · `SPEC-087`

**Verantwortlich:** Codex (Zweig `slice-193`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die drei Lücken, die
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) benennt und die
die Spezifikation nicht entscheidet, stehen fest, und `PolicyPort`, `PolicyDataSource` und `CursorKeyProvider` mit ihren
Doubles und Fällen folgen ihr, soweit die Festlegung am Port sichtbar ist:

- **G-163-1:** `SPEC-387` Nr. 7 c) bindet `CursorKeyProvider.current(tenantId)` für einen Mandanten ohne aktuellen
  Schlüssel an eine Ausnahme. Der Abruf scheitert mit `POLICY_UNAVAILABLE`, wenn die Seite einen Folgecursor braucht.
- **G-163-2:** Die Linie zwischen Sicht und Port bei Ausfall. `slice-163` liest `SPEC-385` Nr. 6 („eine nicht lesbare
  Datenhaltung“ ist `POLICY_UNAVAILABLE`) und `SPEC-382` Nr. 1 b) („eine Ausnahme des Adapters“) so, dass eine Ausnahme
  beim Bilden der Sicht, im Lesen der Sicht (`view.find`) oder im Port „nicht auswertbar“ ist, die der Transaktion der
  `UnitOfWork` und ein `java.lang.Error` nicht. Die Lesart ist bestätigt oder geändert; danach hat das Lesen der Sicht
  (`view.find` wirft bei Ausfall) ein konformes Double und einen Fall, der unter dem Bruch rot wird.
- **G-163-3:** `PolicyDecision` bei `DENY`: `code` und `model`. `ISO-01` hält für „Objekt nur in B“ und „Kennung, die
  nirgends besteht“ allein dasselbe `outcome`;
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) f) „gibt nichts preis“
  verlangt gleiche Antworten. `SPEC-382` Nr. 1 k) bindet die vollständige Entscheidung einschließlich `code` und
  `model` an dieselbe Antwort. Eine Modellreferenz folgt den Sichtbarkeitsregeln der jeweiligen Operation.

Zu G-163-2 gehört die Frage aus
[`slice-192`](../done/slice-192-srp-ct-03-und-ckp-ct-03-fassen-allein-exception.md)
(Review F-1, Verifikation V-3): Gilt die Lesart „ein `java.lang.Error` ist keine Ausnahme des Adapters“ für jeden
Driven Port, und welches Verdikt trägt der `Error` je Port? Heute ist es uneinheitlich: `PolicyPort` `FAIL`
(`runCases`), `SRP-CT-03` und `CKP-CT-03` `ERROR` (`slice-192`, Option C nach der Vorgabe des Architect vom
2026-12-04), `LKP-CT-03`, `SPV-CT-03` und weitere `runCatching`-Stellen bestanden (Träger
[`slice-215`](../done/slice-215-weitere-throwable-hinnahmen-der-vertraege-bei-ausfall-je-stelle-entscheiden.md)).
Der Architect nennt auch die Spezifikations-Stelle, die `ERROR` für einen `Error` des Adapters trägt: Das KDoc von
`attemptWithException` begründet sie mit `SPEC-382` Nr. 1 b), `SPEC-087` trägt die Abbildung auf `ERROR`.

**Herkunft:** [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md),
Review F-1 und Verifikation V-2 (G-163-2), §3 „Kriterien der Anforderungen gegen den Weg“ (G-163-3) und Verifikation V-4
(G-163-1).

**Berührung mit `slice-182`** (Lücken der Policy-*Abfragen*, auf `main`): Dieser Slice trägt allein die Fragen der
Ports von `slice-163`. `slice-182` führt `PolicyQueryPort`: Nr. 8 (`reason` und `complete` bei `FAILED`, also ebenfalls
Ausfall — wie die Lesart G-163-2 gilt, gilt sie dort) und Nr. 11 (aktiver Stand je Geltungsraum, ob `SPEC-304` Nr. 1
den Port aufnimmt). Eine Entscheidung des Architect zu G-163-2 oder G-163-3 gilt für beide Slices, und der später
startende zieht sie nach, statt sie zu doppeln; der Implementer prüft beim Start beide Listen gegeneinander.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Lücken der Policy-Abfragen (`PolicyQueryPort`), darunter Nr. 8 und Nr. 11 dort — `slice-182`.
- Isolationsfälle der sechs Verträge mit Daten — `slice-191`.
- Die Einengung der Hinnahme in `SRP-CT-03` und `CKP-CT-03` — `slice-192`.
- Ausfall des Providers und Zeitüberschreitung am Autorisierungsschritt — `slice-160`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Signaturen und KDoc von `CursorKeyProvider`, `PolicyDecision` und der Sicht der Policy entsprechen der Festlegung
  zu G-163-1 bis G-163-3; jede Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist belegt (Kennung
  der Stelle im Bericht).
  `ISO-01` prüft `current(WITHOUT_KEYS)` fachlich. Eine gewöhnliche Ausnahme ist zulässig, ein `Error` ergibt
  `FAIL` und hat eine Verletzung im Katalog.
- [x] `CKP-CT`, `POL-CT` und `PDS-CT` führen je Festlegung, die am Port sichtbar ist, einen Fall, grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog `PolicyDefect`), darunter der Fall zum
      Lesen der Sicht bei Ausfall (G-163-2); `ISO-01` prüft für `DENY` die festgelegte Form statt allein `outcome`. Eine
      Festlegung, die der Architect hinter den Port legt, steht mit dieser Angabe in §7.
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
| `blf-api` (`SystemAccess`, `Authorization`, `PolicyData`) | update | KDoc zum geltenden Vertrag |
| `blf-testing` (CursorKey-, Policy- und PolicyDataSource-Fälle) | update | Schlüssel, Lesefehler, Antwortgleichheit |
| `blf-testing` (Policy-Verletzungskatalog und Speicheradapter) | update | Gezielte Gegenproben der drei Verträge |
| `harness/README.md` §Sensors | update | Scope der Vertragsfälle nachziehen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

- **G-163-1:** `ISO-01` ruft `current` ohne Schlüssel wiederholt auf. Beide Versuche enden mit einer gewöhnlichen
  Ausnahme. Rückgabe eines Schlüssels und `Error` sind getrennte fachliche Verletzungen. `byId` behält seine
  eigenen Nullproben. Der Abfrage-Aufbau stellt seinen Schlüsselprovider nicht bereit; das Speicherdouble bildet
  Cursor ohne Schlüssel. `wave-004-kern` trägt den offenen Nachweis zu einem fehlenden Ausgangsschlüssel
  für einen benötigten Folgecursor. Auslöser ist der Aufbau der produktiven Berechtigungsabfrage mit Cursor-Kodierung.
- **G-163-2:** `PDS-CT-01` beobachtet eine in der offenen Sicht injizierte Lesestörung am Rückgabekanal von `find`.
  Die Injektion hat eine optionale Facette und der Fall weist die ausgelassene Beobachtung als `Teil` aus.
  `POL-CT-02` beobachtet Ausfall beim Bilden der Sicht, Ausfall im Port und einen gewöhnlichen Lesefehler;
  `TransactionFailed`, `ScopeViolation` und `Error` tragen getrennte Gegenproben. `POL-CT-18` wendet dieselbe
  Einstufung für einen unerwarteten `Error` an.
- **G-163-3:** `ISO-01` vergleicht die vollständigen `DENY`-Antworten zu fremder und unbekannter Kennung nach
  Einzelaufruf, nach Abfragen in beiden Mandanten und im Stapel. Eine optionale Facette von `PolicyDeterminations`
  setzt unterschiedliche Modellstände in A und B. Die zugehörigen Antworten müssen den Stand ihres Geltungsraums
  nennen; ein Gegenadapter liefert für beide `DENY` aus A denselben Stand aus B. Die bisherigen Konstruktoren und
  Adapter bleiben verwendbar; bei Aufbauten ohne Modellsteuerung nennt der Fall die Herkunft im Teil-Vermerk.

**G-163-2 festgelegt.** `SPEC-382` Nr. 1 b) bindet den Ausfall der Lesesicht an `POLICY_UNAVAILABLE` und belässt
Transaktionsfehler beim Vertrag der Transaktion. `SPEC-087` bindet das Testverdikt `ERROR` für die benannten
Ausfallaufrufe und trägt damit die Ausfallregel für `slice-215`. Der geprüfte Textstand `8c314d7d` bestand
`make gates` mit 514 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-193-spec-review-g163-2.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-193-spec-review-g163-2-r2.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-163-1 bis G-163-3 (Architect hat
sie festgelegt oder als am Port nicht beobachtbar erklärt),
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) liegt in
`done/`, und kein Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert, liegt in `in-progress/`. Der
Slice geht `slice-147` (Signaturstand) voraus: Er legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die drei Festlegungen wachsen auseinander; sie teilen sich
  dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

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

- Die Festlegung ändert die Signatur einer Operation, nachdem `slice-147` den Stand abgelegt hat — **Ausgang:**
  entfallen. Die Ports behalten ihre Signaturen und der Textstand entsteht nach diesem Slice.
- Die Entscheidung zu G-163-3 widerspricht `slice-182` — **Ausgang:** entfallen. Die allgemeine Policy-Zusage
  aus `SPEC-382` gilt für `DENY`; `SPEC-387` führt die eigenen Lesefälle der autorisierten Abfrage.
- Eine Sicherung hält ohne rote Gegenprobe — **Ausgang:** eingetreten und behoben. `ISO-01` unterscheidet den
  gleichlautend fremden Modellstand. Der Ausfall des produktiven Signierschlüssels bleibt bei `wave-004-kern`.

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

- **Was hat funktioniert:** `CKP-CT`, `POL-CT` und `PDS-CT` unterscheiden fehlenden Schlüssel, Fehler im
  offenen Lesestand und Mandantengrenze. `ISO-01` vergleicht die vollständigen `DENY`-Antworten, mit gesteuerten
  verschiedenen Modellständen auch deren Herkunft. Gegenmutanten färben die betroffenen Vertragsfälle.
- **Was ging anders als geplant:** Der Erstreview fand die Einstufung einer fachlichen Cursor-Abweisung und die
  fehlende Beobachtung eines gleichlautend fremden Modellstands. Die Nachschau bestätigt beide Korrekturen.
  Der erste JVM-Lauf zeigte, dass der Test-Cache beim Mandantenmutanten eine Lesestörung verdeckte. Die
  gezielte Korrektur lässt den Lesefehler auch für einen bereits bekannten Schlüssel wirken. Aufbauten ohne
  Modellsteuerung erhalten weiterhin einen Teil-Vermerk.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten am integrierten Stand `bc100689` mit Exit 0.
  [Erstreview](../../../reviews/2026-12-08-slice-193-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-193-code-review-r2.md) ·
  [Prüfung der Katalogkorrektur](../../../reviews/2026-12-08-slice-193-code-review-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-193-verifikation.md).
- **Steering-Loop-Eintrag:** Wertgleichheit zweier verdeckter Antworten belegt die Isolation erst mit einem
  je Geltungsraum unterscheidbaren, vom Orakel beobachteten Ursprung des Metadatums.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt einen neuen Beleg.
- **Folge-Slices:** `wave-004-kern` prüft den fehlenden Signierschlüssel für einen benötigten Folgecursor beim Bau
  der produktiven Abfrage mit Cursor-Kodierung. `slice-160` trägt die Fehlergrenze am Autorisierungsschritt.
- **Risiken aus §6:** Die Fälle prüfen die Portgrenzen und die dort sichtbaren Gegenproben. Der produktive
  Signierpfad hat den genannten Träger und Auslöser.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/abschliessende-liste-unvollstaendig` (offen): die Menge der Lücken ist die Liste
aus §1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

- **Konventionen-Dichte:** `PolicyDefect` und die Vertragsfamilien geben Kennungen, Testdoubles und Gegenproben vor.
- **Phase-Reife:** Öffentliche Fixture-Konstruktoren und die Verträge stehen; die Fälle schärfen einzelne Beobachtungen.
- **Evidenz-/Diskrepanz-Risiko:** Der Fall trennt gewöhnliche Lesestörung, Transaktionsfehler und `Error`. Jede
  Gegenprobe verändert einen beobachtbaren Kanal. Nicht injizierbare Störungen bleiben im Vermerk `Teil` sichtbar.
- **Reconciliation-Aufwand:** Fälle behalten Kennungen, Fixture-Konstruktoren bleiben unverändert. Die optionale
  Ausfall-Facette kapselt die zusätzliche Anforderung an Testaufbauten.

# Slice slice-786: Ende des Schutzes eines Merkmals festhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` ([Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a) ·
[ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2 und Nr. 3.

**Berührte Spec-Stellen:** `SPEC-365` Nr. 4 b) und g) · `SPEC-366` Nr. 12 (`MatchAttributeDirectory`) · `SPEC-402` Nr.
2, Nr. 5, Nr. 6 (`CAU-E2E-21` e)) und Nr. 7 a), b), h) und i) — im Slice nicht geändert; die Herkunft des Beitrags bei
der Initialisierung legt der Architect vorher fest (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Endet in `open-iam-provisioning` der Schutz eines Merkmals, stehen die Urheber dieses Endes in der Schutzlage
`Protection`. Danach schreibt kein Prozess das Merkmal an der Identität dessen, der den Schutz beendet hat.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-563-plan-review.md), F-1, F-2 und F-4):
aus [slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md).
Vorher steht die Abbildung fest in
der Komposition mit Version 1, und kein Modul schützt ein Merkmal.

**Offene Frage an den Architect** (F-2): Woher nimmt `open-iam-provisioning` bei der Initialisierung den Beitrag vorher?
Empfehlung aus dem Review: Es speichert je Mandant die Mitglieder seines Beitrags und des Konfigurationsteils mit jeder
Transaktion, die sie ändert, und die Initialisierung vergleicht mit diesem Stand. Fehlt er, entsteht keine Schutzlage,
wie bei der Einrichtung (`SPEC-402` Nr. 7 h) (5)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Stand `Protection` und keine Lesung im Prozessbefehl —
  [slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md).
- Kein Weg „Entfernen eines Ziels“ mit `CAU-E2E-21` a) bis d) —
  [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md), direkt danach.
- Keine Quellenwege, kein Beitrag von `open-iam-identity` und kein `SEC-53` (m) —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Kein Einschränkungsprotokoll, das den letzten schützenden Auftrag überholt —
  [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md).
- Keine Bestätigung selbst — [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und
  [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md); hier
  läuft `CAU-E2E-21` e) bis zum Schreiben nach ihr.
- Keine Freigabe einer Abbildung selbst —
  [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Beitrag:** `open-iam-provisioning` setzt `MatchAttributeDirectory` um und vergleicht seinen Beitrag und dessen
      Konfigurationsteil vor und nach jeder Transaktion, die sie ändern kann (M1, W1 bis W7).
- [ ] **Initialisierung:** `CAU-E2E-21` e) läuft vollständig, auch nach der Bestätigung (I1 bis I3).
- [ ] **Anleitung:** `docs/user/regelpakete.md`, verlinkt aus `docs/user/ziele-und-quellen.md`, nennt die Reihenfolge
      vor einem Release, das ein berechnetes Abgleichsmerkmal streicht: erst ein Regelpaket ohne die Regel aktivieren,
      dann das Release, und den Ausweg über zwei Berechtigte ohne das Merkmal.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `iam/application/open-iam-provisioning/src/main/` | neu / update | `MatchAttributeDirectory`; Vergleich beider Beiträge bei Freigabe der Abbildung, Abschluss, Verwerfen und Überholen eines Auftrags |
| `blf/core/blf-engine`, `blf/core/blf-catalog` | update, soweit nötig | Aufruf des Vergleichs in der Transaktion der Aktivierung eines Regelpakets und in der Initialisierung |
| Schemaressource von `open-iam-provisioning`, DDL-Stände, Migrationspaar | update, soweit die Antwort zu F-2 einen Stand verlangt | gespeicherter Beitrag je Mandant |
| `Basiskomposition.kt` | update | `MatchAttributeDirectory` binden |
| Tests in `open-iam-provisioning`, `referenzanwendung/src/durchstich/` | neu | Zellen der Matrix |
| `docs/user/regelpakete.md`, `docs/user/ziele-und-quellen.md` | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Zustandsraum:** Weg (Freigabe, Abschluss, Verwerfen, Überholen, Löschprotokoll, Aktivierung, Initialisierung) ×
Mitglied (verlässt den ganzen Beitrag, verlässt allein den Konfigurationsteil, bleibt) × Urheber (bekannt, `onlyBy`,
`unknown`).

**Matrix nach Klassen** (M ist das Quellattribut eines Abgleichsmerkmals; „vereinigt“ heißt: `Protection` von M enthält
die `causes`; je Zelle bleibt der Stand unverändert, wenn M im Beitrag bleibt):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `MatchAttributeDirectory`: aktuelle Abbildung; Abbildung eines nicht abgeschlossenen Auftrags; berechnetes Merkmal mit Eingaben über Attribut und Beziehung; zwei Mandanten | je genau die Mitglieder nach `SPEC-365` Nr. 4 b) | Unit | Eingaben fehlen; alte Abbildung fehlt; Mandant nicht verglichen |
| W1 | Freigabe einer Abbildung ohne M; mit einem anderen Ziel, das M weiter nennt | vereinigt; unverändert | Unit | Weg vereinigt nicht; Vergleich je Ziel |
| W2 | wie W1, ein offener Auftrag nennt M noch | sofort vereinigt; beim Abschluss des Auftrags kommen dessen `causes` hinzu | Unit | Vergleich allein des ganzen Beitrags |
| W3 | Abschluss des letzten Auftrags, der M nennt | vereinigt mit den `causes` des Auftrags, auch mit `unknown` | Unit | Weg vereinigt nicht |
| W4 | Verwerfen desselben durch zwei Entscheidende | vereinigt mit den Entscheidenden | Unit | Entscheidende fehlen |
| W5 | Überholen desselben durch eine Änderung | vereinigt mit den Urhebern der überholenden Änderung | Unit | überholende Änderung fehlt |
| W6 | Löschprotokoll verwirft den letzten Auftrag, der M nennt | vereinigt mit `unknown` | Unit | Anwenden vereinigt nicht |
| W7 | Aktivierung eines Regelpakets, das eine Eingabe des berechneten Merkmals streicht | vereinigt mit den `causes` der Zeile `ACTIVATION` und `onlyBy` | Unit | Aktivierung vergleicht nicht |
| I1 | `CAU-E2E-21` e): Initialisierung, deren Schema das Merkmal nicht mehr berechnet; danach schreibt ein Prozess E an U und an X | `OPERATION` mit `unknown`, genau ein `CAUSES_UNKNOWN`, `blf.causes.unknown` um eins erhöht; beide Male `CAUSES_MISSING` | E2E | leere Liste ohne `unknown` |
| I2 | wie I1; V und F, deren Identitäten E nicht tragen, bestätigen die Schutzlage; danach schreibt ein Prozess E an U und an X | beide Male geschrieben | E2E | `confirm` lässt `unknown` stehen |
| I3 | Initialisierung mit unverändertem Schema; Transaktion mit `OPERATION`, die in keinen Stand, kein Ereignis und keinen Auftrag schreibt; Verwerfen eines Auftrags | kein `CAUSES_UNKNOWN`; leere Liste; das Verwerfen zählt nicht | Unit | jede Initialisierung führt `unknown` |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-365` Nr. 4 b), `SPEC-366` Nr. 12: Beitrag | M1 |
| `SPEC-365` Nr. 4 g): ganzer Beitrag und Konfigurationsteil | W1, W2 |
| `SPEC-365` Nr. 4 g): Wege von `open-iam-provisioning` | W1, W3 bis W7, I1; Entfernen eines Ziels: Ausnahme, [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md); Einschränkungsprotokoll: Ausnahme, [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md) |
| `SPEC-365` Nr. 4 g): Wege von `open-iam-identity` | Ausnahme: [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| `SPEC-402` Nr. 2 und Nr. 5: `OPERATION` ohne bekannten Principal | I1, I3 |
| `SPEC-402` Nr. 6, `CAU-E2E-21` e) | I1, I2 |
| [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Fitness Function, Einheitsfälle der Schutzlage und der Aktivierung | W1 bis W7; Quellenwege: Ausnahme, [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 3 | W2 |
| DoD Beitrag / Initialisierung / Anleitung | M1, W1 bis W7 / I1 bis I3 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Spezifikation nennt auf `main`, woher `open-iam-provisioning` bei der
Initialisierung den Beitrag vorher nimmt (F-2), und §3 führt I1 danach.

**Start** (`next` → `in-progress`):
[slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md),
[slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md),
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) und
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) liegen in `done/`. Ein Planreview
dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) beginnt, und vor dem ersten Release: Bis
dahin bliebe die Freigabe einer Abbildung ohne Schutzlage.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Initialisierung (I1 bis I3) geht als eigener Slice danach.
- `in-progress` → `open` (blockiert): Ein Weg ändert einen Beitrag, ohne in `SPEC-365` Nr. 4 g) zu stehen; der Architect
  entscheidet.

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

- Fehlt ein Weg, bleibt der Schutz an ihm offen; W1 bis W7 und I1 nennen je Weg einen Fall, und das Review hält die
  Liste in `SPEC-365` Nr. 4 g) dagegen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
den Kern, die Referenzanwendung und zwei Seiten der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.

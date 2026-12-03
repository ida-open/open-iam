# Slice slice-009: Missbrauchswege über Lebenszyklus, Rückführung und führende Quellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).

**Berührte Spec-Stellen:** `SPEC-113`, `SPEC-226`, `SPEC-348`, `SPEC-361`, `SPEC-365` (geändert); `SPEC-224`,
`SPEC-239`, `SPEC-356`, `SPEC-362`, `SPEC-408` (gelesen, Entscheidung offen für `SPEC-356` und `SPEC-362`); `ARC-059`,
`ARC-061`, `ARC-093`, `ARC-095`, `ARC-096`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-009.

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Für die Missbrauchswege ohne Entscheidung an Identitäten und Quellen steht ein Ausgang fest.

Bedrohungen an den Grenzen der Driving Ports und der führenden Quelle:

- Wer `identity.lifecycle.deactivate` hat, setzt den Grund `LEFT` und löst nach Ablauf der Frist die Löschung der
  Konten aus; eine Reaktivierung bis dahin macht es rückgängig, danach entstehen neue Konten (`THR-027`).
- Eine Person mit zwei Principals, die das Framework nicht als dieselbe Person erkennt, stellt Anforderung und
  Freigabe einer Rückführung (`THR-029`).
- Wer unter zwei Identitäten geführt ist, die das Framework nicht als dieselbe Person erkennt, löst eine
  Sicherheitssperre aus und hebt sie auf (`THR-025`), oder legt eine Änderung eines Ziels vor und gibt sie frei
  (`THR-052`).
- Eine Quelle mit anderem Korrelationsmerkmal erkennt gelöschte Identitäten nicht und legt sie neu an (`THR-043`).
- Der Wechsel des Korrelationsmerkmals sperrt nach `SPEC-356` Nr. 3 f) bei „Verknüpfungen oder Sperren“; offen ist, ob
  er bei Sperrvermerken sperrt und wie sich der Wechsel zu
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) („Kein Lauf
  legt sie neu an“) verhält. Befunde: H-4 des Reviews zu `slice-014` (Verifikation V-2), N-L-2 der Nachschau zu
  `slice-031`.
- Wer die eigene Identität mit `source.unlink` entknüpft, hält Austritt und Austrittsdatum der Quelle von ihr fern.
- Wer die Quellenkonfiguration freigibt, kann über zwei Identitäten oder nicht zugeordnete Principals derselben Person
  anfordern und freigeben (`THR-043`, Freigabe).
- Wird ein Attribut erst durch eine geänderte Abbildung Abgleichsmerkmal, gilt ein zuvor selbst gesetzter Wert weiter.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Connectoren.
- Die Absprache zweier Personen — [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md) nimmt sie
  hin.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice.
- [x] Bedrohungsregister und Negativtests entsprechen dem Ausgang.
- [x] Anwenderdokumentation nennt die Betreiberpflichten, die der Ausgang verlangt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Verhalten bzw. Grenze und Negativtests |
| `docs/plan/adr/` | neu / update | Entscheidung je Punkt |
| `docs/user/` | update | Betreiberpflichten |

**Fortschreibung (Lauf):** Ausgang je Punkt aus §1; ADRs schreibt der Architect, dieser Lauf nennt sie als Vorschlag.

| Punkt (§1) | Ausgang | Stelle |
|---|---|---|
| `THR-027` Löschen durch Berechtigte | hingenommen, Vorschlag 1 | `SPEC-226` Nr. 8, Register, Betreiberpflicht in `identitaeten-verwalten.md` |
| `THR-025` Sperre über zwei Identitäten | hingenommen, Vorschlag 2 | `SPEC-348` Nr. 13, Register, Betreiberpflicht in `autorisierung-einrichten.md` |
| `THR-029` Rückführung über zwei Principals | hingenommen, Vorschlag 2 | `SPEC-348` Nr. 13, Register, `pseudonymisierung.md` |
| `THR-052` Zieländerung über zwei Identitäten | hingenommen, Vorschlag 2 | `SPEC-348` Nr. 13, Register, `ziele-und-quellen.md` |
| Wert vor der Abbildung des Abgleichsmerkmals | hingenommen, Vorschlag 3 | `SPEC-365` Nr. 4 f), Register `THR-044`, `ziele-und-quellen.md` |
| `THR-043` Freigabe der Quellenkonfiguration über zwei Identitäten oder nicht zugeordnete Principals | hingenommen, Vorschlag 2 | `SPEC-348` Nr. 13, Register `THR-043` („Nicht verhindert“), `autorisierung-einrichten.md` |
| `THR-043` anderes Korrelationsmerkmal; Wechsel bei Sperrvermerken; Neuanlage gelöschter Identitäten | weiter offen (A), Träger [slice-127](../in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md) | Register `THR-043` („Offen“); sonst nichts geändert |
| `source.unlink` der eigenen Identität | weiter offen (B), Träger [slice-127](../in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md) | nichts geändert; Grenze steht in `SPEC-361` Nr. 6 |

Der Ausgang „hingenommen“ gilt erst mit der Annahme der drei ADRs
([ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), alle `Proposed`)
durch den Operator; bis dahin steht die Spezifikation den ADRs voraus, und die erste DoD-Zeile ist nicht abgeschlossen.

Kein Pflichtfall für die hingenommenen Punkte: Zwei Identitäten oder nicht zugeordnete Principals eines Menschen sind
für das Framework zwei Personen, der Fall ist von der erlaubten Handlung zweier Personen nicht zu unterscheiden. Was ein
Pflichtfall belegen kann, belegen für den erkannten Fall `SEC-20` (a), (c) und `SEC-24` (b) (derselbe Principal),
`SEC-61` und `GOV-E2E-021` (zweiter Principal derselben Person); zu `THR-027` gibt es keinen Fall zur berechtigten
Deaktivierung mit `LEFT`. `SEC-03` belegt das Audit beider Handlungen. Kein Code, nichts rot gesehen; der engste Sensor
ist `make docs-check-host`.

**Vorschläge an den Architect** (je Vorschlag Grenze, Warum tragbar, Erneut prüfen, wenn):

1. Zeile in [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) (Proposed), Grenze `ARC-059`: Wer
   `identity.lifecycle.deactivate` hat, löst mit `LEFT` allein die Löschung der Konten aus (`THR-027`). Warum tragbar:
   [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) verlangt die Wirkung je Grund;
   derselbe Austritt aus Datum oder Quelle wirkt ohne Person, eine zweite Person allein für den Grund widerspräche ihm;
   der Übergang steht mit Grund und Principal im Audit, die Outbox trägt beides nicht, `REACTIVATE` bis `deletionDueAt`
   nimmt ihn zurück. Erneut prüfen, wenn ein Konto nach einem unbemerkten Austritt gelöscht wurde (Messgröße: ein Fall)
   oder das Lastenheft eine zweite Person für `LEFT` verlangt. Löst das Risiko aus §6: Eine Minderung wird nicht
   gewählt.
2. Folge-ADR, die [ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md) (Accepted) und
   [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) schärft statt sie zu ändern, `Bezug:`
   [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) („Ein Principal ohne
   zugeordnete Identität ist von anderen nur als Principal unterscheidbar“), `Schärft:` `ARC-059`, `ARC-061`, `ARC-093`,
   `ARC-096`, `SPEC-348` Nr. 13: Dieselbe Person erkennt das Framework allein über Zuordnung und Verantwortung
   (`THR-025`, `THR-029`, `THR-052` und die Freigabe der Quellenkonfiguration zu `THR-043`).
   Alternativen: Erkennen aus Attributen (Fehltreffer,
   [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); Zuordnungszwang für jeden
   Principal (die Anwendung bestimmt ihre Principals, das Framework kennt nicht alle); eine dritte Person je Handlung
   (verlangt das Lastenheft nicht). Erneut prüfen, wenn ein Mensch über zwei Identitäten oder nicht zugeordnete
   Principals ein Recht erreicht, das ihm als eine Person verwehrt wäre (Messgröße: ein Fall).
3. Zeile in [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) (Proposed), Grenze `ARC-095`: Ein Wert,
   den jemand vor der Abbildung an der eigenen Identität gesetzt hat, gilt nach ihr weiter. Die Zeile zu `THR-044`
   begründet mit „das Abgleichsmerkmal ist geschützt“; das gilt erst ab der Freigabe. Erneut prüfen, wenn ein Auftrag
   wegen eines solchen Werts ein fremdes Konto übernimmt (Messgröße: ein Fall) oder die Freigabe vorhandene Werte prüfen
   soll.

**Geschrieben:** Vorschlag 1 als Zeile in [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), Vorschlag 2 als
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) (Proposed), Vorschlag 3
als Zeile in [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md). A und B stehen in
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) nur als offen,
Entscheidung des Menschen.

**Entscheidung des Menschen** (beide berühren das Lastenheft; Stand `Draft`, Änderung als eigene, reviewte Änderung):

- **A, `THR-043`:** [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  i) sagt „Kein Lauf legt sie neu an“, hält aber nur den Suchwert des Korrelationsmerkmals (`SPEC-362` Nr. 3 letzter
  Satz: eine Quelle mit anderem Merkmal erkennt die gelöschte Identität nicht). `SPEC-356` Nr. 3 f) sperrt den Wechsel
  bei „Verknüpfungen oder Sperren“, nicht bei Sperrvermerken (Befunde V-2, N-L-2). Optionen: A1 `SPEC-356` Nr. 3 f) um
  Sperrvermerke erweitern, Pflichtfall in `SEC-43` (nur Spezifikation, schließt den Wechsel derselben Quelle); A2 den
  Vermerk mehrere Suchwerte tragen lassen (Architektur-Wirkung, mehr Suchwerte gelöschter Personen, nie vollständig); A3
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) auf „deren
  Korrelationsmerkmal der Vermerk trifft“ begrenzen (Lastenheft-Änderung). Empfehlung: A1 und A3.
- **B, `source.unlink`:** Wer die eigene Identität entknüpft, hält den Austritt der Quelle von ihr fern; das Lastenheft
  kennt dafür keinen Selbstausschluss. Optionen: B1 Negativ-Kriterium bei
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) j) („Entknüpfen
  einer Identität der eigenen Person wird abgewiesen“), Zeile in `SPEC-348` Nr. 8, Pflichtfall in `SEC-43`; B2 hinnehmen
  mit ADR und Betreiberpflicht. Empfehlung: B1, weil das fällige Austrittsdatum schon gegen die eigene Person geschützt
  ist (`THR-039`).

**Gelesen wurden:** `spec/specification.md` (`SPEC-057`, `SPEC-113`, `SPEC-224`, `SPEC-225`, `SPEC-226`, `SPEC-227`,
`SPEC-228`, `SPEC-239`, `SPEC-348`, `SPEC-356`, `SPEC-361`, `SPEC-362`, `SPEC-364`, `SPEC-365`, `SPEC-408`, die
Governance-E2E-Tabelle), `spec/lastenheft.md` (Kriterien zu Entscheidenden Handlungen und
dieselbe Person, Lebenszyklus, Quellen, Berechtigungsmodell), je die Tabelle der hingenommenen Bedrohungen und die
Trigger von [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) und
[ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md);
`docs/reviews/2026-12-02-slice-014-verifikation.md` (V-2), `docs/reviews/2026-12-02-slice-031-verifikation.md` (N-L-2),
die vier geänderten Dateien unter `docs/user/` und `harness/conventions/MR-004-bedrohungsregister.md`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Verantwortlicher ist benannt.

**Rückführungen:**

- `in-progress` → `next`: Die Punkte brauchen getrennte Entscheidungen.
- `in-progress` → `open`: Ein Ausgang braucht eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Minderung der Löschung durch eine Person widerspricht dem datierten Austritt aus führenden Quellen. —
  **Ausgang:** entfallen; die Minderung wird nicht gewählt, die Hinnahme steht als Zeile in
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) (`Proposed`) mit Trigger.
- Zwei Punkte brauchen eine Entscheidung des Menschen und ein Lastenheft, das sie trägt (§3, A und B). —
  **Ausgang:** weiter offen; Träger von A (Wechsel des Korrelationsmerkmals bei Sperrvermerken, Neuanlage gelöschter
  Identitäten) und B (`source.unlink`) nach der Entscheidung des Operators:
  [slice-127](../in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md).
  Die Freigabe der Quellenkonfiguration zu `THR-043` ist hingenommen und gehört nicht dazu.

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

- **Was hat funktioniert:** Plan, Entscheidung und Spezifikation sind vor dem Code geschnitten; es gibt keinen
  Produktcode im Diff. Review ([Review](../../../reviews/2026-12-03-slice-009.md), w2) und Verifikation
  ([Verifikation](../../../reviews/2026-12-03-slice-009-verifikation.md), w3, Stand `0335da1d`) liefen auf anderen
  Maschinen als der Bau (w1). `make gates` ist im Closure-Lauf auf `a428180a` grün.
- **Was ging anders als geplant:**
  - Review F-1 bis F-5 (3 MEDIUM, 2 LOW): drei Ausgänge für `THR-043` (Freigabe) in ADR, Register und Plan; ein
    Beleg der Fälle, den `SEC-20` und `SEC-24` nicht führen; eine Betreiberpflicht, die auf ein Ereignis ohne Grund
    verwies; ein Verweis zu weit; der Wortlaut „Zuordnung zweier Identitäten“. Eingearbeitet.
  - Verifikation V-1 (MEDIUM): `slice-127` war als Träger genannt, ohne dass die Datei lag, und für `source.unlink`
    stand keiner da; erledigt, `slice-127` in `open/` trägt A und B. V-2 bis V-4 und V-7 (LOW, INFO) sind im Plan
    nachgezogen.
  - **Offen geblieben:** (a) [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
    [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) und
    [ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) sind `Proposed`;
    die Annahme liegt beim Operator. Deshalb bleibt die erste DoD-Zeile offen: „hingenommen“ gilt erst mit der
    Annahme, bis dahin stehen Spezifikation, Register und Anwenderdokumentation den ADRs voraus. Lehnt der Operator
    ab, stehen die Grenzen ohne ADR dort. (b) A und B tragen
    [slice-127](../in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md)
    (Ausgang „weiter offen“).
  - **Akzeptiertes Negativ, ohne Träger** (INFO, keine Lücke): V-5 und Review F-9 — „jedes Konto des Ziels“ in
    `SPEC-365` Nr. 4 f) und `ziele-und-quellen.md` ist weiter als `SPEC-365` Nr. 2 und damit zu streng, nicht zu
    mild. V-6 — der Dateiname von
    [ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md)
    trägt den alten Wortlaut „nicht-zugeordnete-identitaeten“ und bleibt (eine
    Umbenennung bräche jeden Link, der Titel ist berichtigt); ein Satz in `autorisierung-einrichten.md` und eine
    Historie-Zeile der Spezifikation (ein Protokoll, wird nicht geändert) tragen ihn noch. V-8 — zu `THR-027` gibt
    es keinen Fall zur berechtigten Deaktivierung mit `LEFT`, und kein Gate liest die Betreiberpflicht; das ist die
    Grenze der Hinnahme.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-009.md) (0 HIGH, 3 MEDIUM, 2 LOW, 4 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-009-verifikation.md) (0 HIGH, 1 MEDIUM, 3 LOW, 4 INFO). Die
  Closure ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Nennt ein Plan
  einen Träger für einen Ausgang „weiter offen“, liegt dessen Datei vor dem Handoff an die Verifikation; und schreibt
  ein Plan „hingenommen“ in die Ausgangs-Spalte, solange die tragende ADR `Proposed` ist, steht der Vorbehalt der
  Annahme in derselben Zeile (V-1, V-2). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-009.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2)
  - `BEO-ALL/zusage-ohne-prueffall` (F-3, V-8)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-5, V-6)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-3, V-4, V-7)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (V-1, F-8)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-6, V-2)
  Funde ohne Klasse im Register, je einmal aufgetreten, keine neue Beobachtung angelegt: ein Ausgang für dieselbe
  Kennung weicht an drei Orten ab (F-1); ein Verweis trägt weniger als der Satz (F-4).
- **Folge-Slices:**
  [slice-127](../in-progress/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md)
  (A: Wechsel des Korrelationsmerkmals bei Sperrvermerken, Neuanlage gelöschter Identitäten; B: `source.unlink`).
- **Carveouts:** keiner.
- **Validation:** nicht nötig. Der Slice ändert Plan und Dokumente; ein Wert für End-Nutzer entsteht nicht.
- **Risiken aus §6:** (1) Minderung gegen datierten Austritt: entfallen, die Hinnahme steht in
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md).
  (2) Entscheidungen A und B: weiter offen, Träger slice-127.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.

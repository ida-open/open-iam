# Slice slice-044: Der ganze Weg der Referenzanwendung als ein Target

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Berührte Spec-Stellen:** `SPEC-225` · `SPEC-451`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-044`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein `make`-Target fährt auf einem frischen Klon den ganzen Weg der Welle gegen PostgreSQL und Keycloak:
Identität anlegen, Regel, Rolle, provisionieren, entziehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Funktion in Kern und IAM-Modulen — die Teile liefern `slice-040`, `slice-041` und `slice-042`; dieser Slice verbindet
  sie in der Komposition. Korrekturen an der Naht zwischen Zuweisungsschranke und Provisionierung gehören hierher;
  was darüber hinausgeht, ist eine Rückführung (§4).
- Skalierungsmessung — `slice-043`; das Target wartet nicht auf sie.
- Entscheidung über die Abweichungen zwischen Code und Spezifikation — ein anderer Vorgang; sie trägt der dritte
  Closure-Punkt der Welle. Dieser Slice benennt nur, was der ganze Weg zusätzlich zeigt.
- Weitere Kompositionen und Parität — `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein `make`-Target startet PostgreSQL und Keycloak aus Docker Compose mit per Digest gepinnten Images und fährt
      auf einem frischen Klon: Identität anlegen, auf die die Regel zutrifft; berechneten Wert zurückgeschrieben finden;
      Rolle über den Prozess zugewiesen; Recht in Keycloak zurückgelesen; Identität so ändern, dass die Regel nicht
      mehr zutrifft; Zuweisung beendet; Recht in Keycloak entfernt, zurückgelesen
      ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
      [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
      Beleg: Verifikation, DoD-Tabelle Zeile 1 (`make durchstich-ganzer-weg` dreimal grün auf `53412e8`, Schritt für
      Schritt mit Zeile in `GanzerWegTest`), Rot-Belege VM-1, VM-2, VM-4 der Verifikation, M-A und M-B des Reviews und
      die Mutationen (a) bis (c) des Implementers (§7); mit V-1 (§7).
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 auf `53412e8`); Closure-Lauf mit dieser Notiz (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report vom 2026-12-01 auf open-iam-w1 (Stand `8ae6470`), Implementer auf open-iam-w3; zum Nachblick auf
      die Korrekturen siehe §7.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Zeile `make durchstich-ganzer-weg` in
      `harness/README.md` §Sensors und `docs/developer/bauen-und-testen.md` (`93c25d8`); Review F-9 siehe §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Komposition der Referenzanwendung | unverändert | Die Bindung besteht schon: `Basiskomposition` gibt der Schranke `desiredState` aus `open-iam-provisioning`, wenn der Aufrufer keinen anderen Teilnehmer nennt (`SPEC-451` Nr. 6); der Weg nennt keinen |
| `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh` | update | Dasselbe Skript startet PostgreSQL und Keycloak aus den vorhandenen Compose-Dateien; ein Argument wählt den Aufruf von `gradle.sh` (`keycloak` wie bisher oder `ganzer-weg`). Kein neues Image, kein neuer Pin |
| `referenzanwendung/build.gradle.kts` | update | Task `ganzerWegTest` im Quellsatz `durchstich` mit Tag `ganzer-weg`; `durchstichTest` schließt den Tag aus |
| `repo.mk`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Target `durchstich-ganzer-weg` (Werkzeug, kein Gate) mit seiner Zeile; die Zeile von `make durchstich` nennt die Aufträge der Provisionierung (V-7 aus `slice-041`) |
| Test des ganzen Wegs (`GanzerWegTest`) | neu | Abfolge nach dem Ziel, gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope) |

Ansatz:

- Der Weg nutzt die Compose-Dateien und Skripte aus `slice-039` und `slice-041`; ein neuer Pin entsteht nur, wenn ein
  Image hinzukommt.
- Jeder Worker des Wegs (Prozess, Neuberechnung, Provisionierung) läuft im Prozess der Anwendung; das Target wartet auf
  beobachtbare Zustände (Instanz `COMPLETED`, Auftrag `VERIFIED`), nicht auf feste Zeiten.

Plan des Laufs (Schritt 4, vor dem Code; Ist-Zustand gegen den Plan gemessen auf `0da78c0`):

1. **Echte Schranke statt Double.** Die Zuweisung entsteht allein über den Prozess `rolle_bei_anlage` des Pakets
   `anzeigename` 1.1.0 und die Zuweisungsschranke aus `open-iam-access`, der Entzug über `rolle_bei_aenderung`; der
   Test setzt weder Relation noch Zuweisung und ruft `desiredState.changed` nicht selbst. Das Double in
   `KeycloakDurchstichTest` bleibt: Es prüft Wiederholung und Ausfall des Ziels, die der ganze Weg nicht trägt.
2. **Rolle als Datensatz mit `approval_required = false`.** Wie in `slice-042` eine benannte Grenze zu
   [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f): Vorlage und Freigabe der
   Rolle durch eine zweite Person baut die Welle nicht, die Referenzanwendung legt die Rolle per SQL an. Das Double aus
   `slice-041` setzte das Kennzeichen nicht; die echte Schranke weist eine solche Rolle fail-closed ab (F-8/V-6 aus
   `slice-042`).
3. **Abfolge und Warten.** Mandant, Rolle, Paket 1.1.0 aktiv; Identität der Abteilung `berichte` anlegen → Aufträge
   der Neuberechnung `COMPLETED`, `display_name` zurückgeschrieben → Instanzen `COMPLETED`, Zuweisung `ACTIVE` mit
   Herkunft `RULE` → jüngster Auftrag der Provisionierung `VERIFIED` → Realm-Rolle `viewer` in Keycloak über eigene
   Aufrufe der Admin-API zurückgelesen; Abteilung ändern → Zuweisung `ENDED`/`REVOKED` → jüngster Auftrag `VERIFIED` →
   `viewer` entfernt, zurückgelesen, das Konto bleibt. Jedes Warten fragt den Zustand im Takt ab und endet an einer
   Frist mit dem gelesenen Zustand in der Meldung; keine feste Wartezeit ersetzt einen Zustand.
4. **Worker im Prozess der Anwendung.** `RecalculationWorker` und `ProcessWorker` der Komposition laufen gestartet;
   `ProvisioningWorker` hat keine eigene Zeitsteuerung (seine Grenze), der Test ruft `runOnce` in einem eigenen Faden
   derselben JVM im Takt. Alle drei laufen während des ganzen Wegs nebeneinander.
5. **Kette am Ende.** Die Audit-Kette des Mandanten wird nachgerechnet (`SPEC-249`): Wurzel, Anschluss, jeder Hash
   einschließlich `governance`, Sequenz lückenlos und Kopf; dazu je ein Ereignis `ROLE_ASSIGNMENT_CHANGE` `EXECUTED`
   für Zuweisung und Entzug mit Identität und Rolle in `governance`.
6. **Target.** `make durchstich-ganzer-weg` ruft `tools/repo/durchstich-keycloak.sh ganzer-weg`; Projektname,
   Ports, Zertifikat und Geheimnis je Lauf wie bei `make durchstich-keycloak`. `gradle.sh ganzer-weg` fährt
   `:referenzanwendung:ganzerWegTest`, offline wie `keycloak`.
7. **Tests-Zeile:** bindet an [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Auftrag in der
   Transaktion der Schranke, `VERIFIED` erst nach dem Zurücklesen, Entzug) und an den Scope von
   [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e).
8. **Mutationen vor Handoff**, je in einer Wegwerfkopie des committeten Stands: (a) die Rolle mit
   `approval_required = true` → rot beim Warten auf die Zuweisung; (b) `ProvisioningTarget.apply` schreibt nicht →
   rot beim Warten auf `VERIFIED` bzw. beim Zurücklesen; (c) `END_ASSIGNMENT` meldet die Änderung nicht an
   `DesiredStateParticipant` → das Recht bleibt, rot.

Benannt statt gebaut, vor dem ersten Code bekannt:

- Das Target ist kein Gate; ob es oder ein anderes Durchstich-Target in `make gates` kommt, entscheidet der Operator
  bei der Closure der Welle (V-4 aus `slice-041`, F-6/V-5 aus `slice-042`).
- [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) nur im Scope: Der Weg
  ist ein Joiner und ein Entzug, kein Fall der Messmethode darüber hinaus (Leaver, Drift, Fremdbestand, Rechtegrenze,
  Gegenprobe gegen einen entfernten Runner).
- Ein Mandant, ein Replikat, eine Identität; die Serialisierung der Instanzen je auslösendem Objekt (F-1 aus
  `slice-042`) prüft der Weg nicht.
- Was der ganze Weg zusätzlich zeigt, benennt §3 nach dem Code; entschieden wird es nicht hier (§1).

Fortgeschrieben nach dem Code — was der ganze Weg zusätzlich zeigt (benannt, nicht entschieden, §1):

- Die Naht Schranke ↔ Provisionierung brauchte keine Verdrahtung: Die Bindung bestand (Tabelle oben), und der Weg lief
  im ersten Lauf. Kein Teil verhielt sich anders als in seinen Tests; keine Rückführung nach §4.
- Das Rückschreiben der Neuberechnung startet eine weitere Instanz `rolle_bei_aenderung` (`ObjectChanged.v2`
  `UPDATED`, Handelnder `recalculation`), die zuweisen will und mit `NO_EFFECT` endet: drei Instanzen für zwei
  Mutationen. Die Tests der Teile zeigen das nicht, `ProzessTest` fährt keinen Worker der Neuberechnung. Es vergrößert
  die Fläche der Spec-Lücke F-1 aus `slice-042` (Instanzen je auslösendem Objekt nicht serialisiert): Läuft diese
  Instanz nach einer späteren, die entzieht, weist sie wieder zu. Der Weg wartet zwischen den Mutationen, das Target
  bricht daran nicht.
- Kein Audit-Ereignis der Provisionierung in der Kette (`PROVISIONING_RESULT` nach `SPEC-123`): Die Kette des Wegs
  führt Paket, Anlage, Rückschreiben, Zuweisung, Änderung und Entzug, keinen Auftrag. Benannt schon in `slice-041` §3
  Nr. 9; der ganze Weg bestätigt es.
- Die Änderung der Abteilung erreicht die Provisionierung allein über die Schranke: `open-iam-provisioning` ist nicht
  als `MutationParticipant` gebunden (`SPEC-451` Nr. 6). Benannt in `slice-041` §3 Nr. 13; auf dem Weg ohne Wirkung,
  weil die Abbildung kein Attribut außer dem Abgleichsmerkmal führt.
- Nach dem Entzug bleibt das Konto in Keycloak aktiv, ohne Realm-Rolle — wie `SPEC-452` Nr. 2 f) („ein verwaltetes Konto
  bleibt“); keine Abweichung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-040`, `slice-041` und `slice-042` liegen in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Die Naht zwischen Schranke und Provisionierung braucht mehr als Verdrahtung; die Korrektur
  wird ein eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Ein Teil verhält sich im ganzen Weg anders als in seinen eigenen Tests, und
  die Korrektur liegt außerhalb der Naht.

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

- Die Annahmen der Tests von `slice-041` über `DesiredStateParticipant` und die Relation `role_assignment` weichen von
  der Schranke aus `slice-042` ab — **Ausgang:** entfallen (Begründung in §7).
- Drei Worker hintereinander machen das Target zeitabhängig und unzuverlässig — **Ausgang:** entfallen (Begründung in
  §7).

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

- **Was hat funktioniert:** Der ganze Weg läuft als ein Target: `make durchstich-ganzer-weg` startet PostgreSQL und
  Keycloak aus den vorhandenen Compose-Dateien, legt die Identität an, findet `display_name` zurückgeschrieben, lässt
  die Rolle allein über Prozess und Zuweisungsschranke zuweisen, liest die Realm-Rolle in Keycloak zurück, ändert die
  Abteilung und liest den Entzug zurück; das Konto bleibt. Die Naht Schranke ↔ Provisionierung brauchte keine
  Verdrahtung, keine Rückführung nach §4. Verifikation: drei Läufe grün auf `53412e8`, Testzeit 2,5 s;
  `make durchstich-keycloak` 5 von 5 und `make durchstich` 31 von 31 daneben grün. Kein HIGH in Review und
  Verifikation. Damit liegt das Target, das der zweite Closure-Punkt von `wave-010-durchstich` §3 verlangt.
  `make docs-check` und `make gates` im Closure-Lauf mit dieser Notiz: je Exit 0.
- **Mutationen als Beleg (Plan §3 Nr. 8, V-3):** Die Mutationen des Implementers, je in einer Wegwerfkopie des
  committeten Stands; Quelle ist der Bericht des Implementers an diese Closure, im Repository bleibt keine Spur.
  - (a) Rolle mit `approval_required = true` — rot bei „Zuweisung über den Prozess: nicht erreicht“.
  - (b) Der Connector schreibt die Realm-Rolle nicht — rot, Auftrag `QUARANTINED`.
  - (c) Die Schranke meldet `ENDED` nicht an `DesiredStateParticipant` — rot bei „Auftrag des Entzugs VERIFIED“; das
    eigene Zurücklesen des Tests in Keycloak erreicht der Lauf dabei nicht. Dass es trägt, zeigt M-B des Reviews
    („Connector entfernt nicht, meldet Erfolg“, rot über das eigene Zurücklesen).
  - Kein anderer Kontext hat (a) bis (c) nachgefahren. Belegt in den Reports sind M-A bis M-D des Reviews und VM-1 bis
    VM-4 der Verifikation; VM-4 macht die Zusicherung „berechneter Wert zurückgeschrieben“ rot, die keine Mutation
    davor traf.
- **Was ging anders als geplant:**
  - Die Kette am Ende zählte verschiedene Werte von `identityId`, statt `governance` zu vergleichen; ohne `identityId`
    blieb der Weg grün (Review F-1, M-C). Plan §3 Nr. 5 sagte „mit Identität und Rolle in `governance`“ zu. Seit
    `53412e8` vergleicht der Fall `governance` beider Ereignisse als ganze Map (VM-1, VM-2 rot).
  - Der ganze Weg zeigte ein Verhalten, das kein Teiltest zeigt: Das Rückschreiben der Neuberechnung startet eine
    dritte Instanz `rolle_bei_aenderung`, drei Instanzen für zwei Mutationen (§3, Review F-4). `ProzessTest` fährt
    keinen Worker der Neuberechnung; erst der Weg, in dem alle Worker der Komposition nebeneinander laufen, sieht sie.
  - Was der Weg sonst zusätzlich zeigt (§3, „Fortgeschrieben nach dem Code“), war vor dem Code benannt.
- **Reviews:** `docs/reviews/2026-12-01-slice-044.md` (Stand `8ae6470`, open-iam-w1), Verifikation
  `docs/reviews/2026-12-01-slice-044-verifikation.md` (Stand `53412e8`, open-iam-w2). Implementer auf open-iam-w3.
- **Korrekturen nach dem Review (`53412e8`):** Nachblick von open-iam-w1 auf `53412e8`, ohne Report; Ergebnis im
  Gruppenkanal am 2026-12-01: „F-1 geschlossen“. Die Verifikation, ein dritter Kontext, hat F-1 selbst gebrochen (VM-1,
  VM-2) und F-3 und F-7 im Text bestätigt. Die DoD-Zeile „Review“ stützt sich auf den Report; dieselbe Lesart wie bei
  `slice-040` bis `slice-042`.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-010-durchstich`: Ein Teiltest, dessen Gegenstand auf Ereignisse reagiert, fährt alle Worker der Komposition,
  die auf dieselben Ereignisse reagieren — oder der ganze Weg wird gebaut, bevor die Teile schließen; die dritte
  Instanz sah erst `slice-044`, nach drei geschlossenen Teilen. Und eine Zusicherung, die einen Plan-Satz über Inhalte
  hält, vergleicht den erwarteten Wert, statt Werte zu zählen (F-1). `BEO-ALL/tragende-stelle-ohne-fall` steht mit
  diesem Slice bei 5×; `BEO-ALL/verhalten-erst-im-ganzen-weg` ist neu, 1×. Kein Zielort und kein Herkunfts-Anker:
  Verkörpert ist mit diesem Slice nichts (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-044.md` in `BEO-ALL/tragende-stelle-ohne-fall` ergänzt (F-1, F-2, V-1) — 5×, über der Schwelle;
    Stand `offen` bis zum Lese-Schritt der Welle (Vorschlag im Steering-Loop-Eintrag).
  - `BEO-ALL/verhalten-erst-im-ganzen-weg/` neu angelegt (dritte Instanz, F-4) — 1×.
  - `evidence/slice-044.md` in `BEO-ALL/target-zeile-hinter-dem-inhalt` ergänzt (F-9) — 3×, Schwelle erreicht; Stand
    `offen` bis zum Lese-Schritt der Welle.
  - `evidence/slice-044.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (V-2, V-4 aus der Korrektur `53412e8`)
    — 15×, Stand bleibt `verkörpert`; wie bei `slice-040` bis `slice-042`: Die Regel steht im Abschnitt Spec-Review
    des Reviewer-Skills, dieses Auftreten ist ein Code-Slice.
  - Geprüft und nicht zitiert: `BEO-ALL/auslassung-ohne-benennung` — was der Weg zusätzlich zeigt, stand vor dem Code
    in §3 oder kam nach dem Code dorthin, bevor das Review lief; `transition` in `governance` (V-2) trägt schon
    `slice-042`. `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` — alle Mutationen liefen in Wegwerfkopien bzw.
    eigenen Arbeitsbäumen. `BEO-ALL/dod-sagt-ungebautes-zu` — die Verifikation bestätigt den Liefer-Punkt.
    „Prüfling außerhalb der Gate-Kette“ (F-5) und „ADR-Wortlaut weiter als die Gate-Kette“ (F-6) nicht eingetragen:
    Beide haben ihren Träger in der Closure der Welle (unten), ein Register-Eintrag wäre eine zweite Quelle.
    „Warten ohne Endzustand“ (F-8) nicht eingetragen: einmal beobachtet, ohne Wirkung auf einen grünen Lauf.
  - Über der Schwelle stehen mit diesem Slice `tragende-stelle-ohne-fall` (5×) und neu
    `target-zeile-hinter-dem-inhalt` (3×), weiter `auslassung-ohne-benennung` (5×) und `zugesagte-handlung-ohne-port`
    (4×), dazu die verkörperte `korrektur-erzeugt-neue-luecke` (15×).
- **Folge-Slices:** keine neuen. Folge dieser Closure: Mit diesem Slice in `done/` liegen alle Slices von
  `wave-010-durchstich` in `done/` bis auf `slice-043`; dessen Closure ist nicht Teil dieser.
- **Befunde, je Ausgang:**
  - F-1 (MEDIUM) — **geschlossen** mit `53412e8` (oben).
  - F-3 (INFO) und F-7 (LOW) — **geschlossen** mit `53412e8`: Die KDoc von `GanzerWegTest` nennt den Takt der
    Provisionierung, die Zeile „Kopplung“ von `durchstich-keycloak.sh` nennt den Aufruf. Die Spec-Lücke
    `ProvisioningWorkPort` aus `slice-041` (dort Liste Nr. 4) bleibt mit deren Übergabe.
  - V-3 (INFO) — **geschlossen** mit dieser Notiz: Ergebnis und Ort der Mutationen (a) bis (c) oben.
  - V-1 (LOW) und V-2 (INFO) — **weiter offen:** Die Kette unterscheidet Zuweisung und Entzug allein über
    `objectRef.version` (VM-3 grün), und der Vergleich hält `governance` ohne `transition` fest, gegen `SPEC-314`
    Nr. 4 b) (`slice-042` V-2). Trigger: `transition` im Feld `governance` wird gebaut; dann wird `GanzerWegTest`
    bewusst angepasst und unterscheidet die zwei `EXECUTED` daran. V-1 → `BEO-ALL/tragende-stelle-ohne-fall`.
  - F-2 (INFO) — **weiter offen:** Die Kette wird mit `ChainedAuditWriter.eventHash` nachgerechnet, derselben Funktion
    wie im Code; dass `governance` aus dem Hash fällt, bleibt grün (M-D). Das ist `slice-042` V-1, dort weiter offen
    mit Träger `wave-003-persistenz`; → `BEO-ALL/tragende-stelle-ohne-fall`.
  - F-9 (INFO) — **weiter offen:** Die Zeile von `make durchstich` nennt die Aufträge der Provisionierung, ihre
    Bindung nicht [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), und der Compose-Pfad fehlt;
    → `BEO-ALL/target-zeile-hinter-dem-inhalt`, 3×. Den Ausgang weist der Lese-Schritt der Welle zu.
  - F-8 (INFO) — **bewusst stehen gelassen:** `await` endet erst an der Frist, auch wenn ein Auftrag schon in einem
    Endzustand steht; das verlängert allein einen roten Lauf, die Meldung nennt den Zustand. Hinweis für die
    Entscheidung zu F-5: Kommt das Target in `make gates`, kostet jeder rote Lauf bis zu 60 s je Warten.
  - V-4 (INFO) — **bewusst stehen gelassen:** Zeile 12 im Kopf von `durchstich-keycloak.sh` hat 192 Zeichen; der Inhalt
    trifft zu, kein Gate liest Skripte auf Zeilenlänge, und eine Änderung am Skript nach der Verifikation hätte keinen
    anderen Kontext gesehen.
  - V-5 und V-6 (INFO) — Belege für die Ausgänge der Risiken 2 und 1 (unten).
  - F-4, F-5, F-6 und V-7 (INFO) — **übergeben** an die Closure der Welle (Liste unten); F-2 steht dort zusätzlich
    als Hinweis.
  - Bei dieser Closure von Hand geprüft: jeder der neun Commits `d4331cf` bis `ad5dd32` mit `slice-044:` nennt eine
    `LH-*`- oder `ADR-*`-Kennung, keine `SPEC-*` oder `ARC-*`.
- **Übergeben an die Closure von `wave-010-durchstich` — hier nicht entschieden:**
  1. Dritter Closure-Punkt (Abweichungen zwischen Spezifikation und Code), Planner bzw. Architect: Die dritte Instanz
     aus dem Rückschreiben der Neuberechnung (F-4) vergrößert die Fläche der Spec-Lücke `slice-042` F-1 (`SPEC-462`
     Nr. 2 c)): Läuft diese Instanz nach einer späteren, die entzieht, weist sie wieder zu.
  2. Dritter Closure-Punkt: Die Provisionierung schreibt kein Audit-Ereignis (V-7), gegen
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) c) und die Audit-Assertions der Messmethode
     von [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e); benannt seit
     `slice-041` §3 Nr. 9.
  3. Operator, Entscheidung über `make gates` (F-5): Die Trigger aus `slice-040` F-9/V-9, `slice-041` V-4 und
     `slice-042` F-6/V-5 sind mit diesem Slice eingetreten — das Target des ganzen Wegs liegt vor. Der ganze Weg deckt
     Mandantentrennung, Fencing, die Abweisung `ROLE_APPROVAL_REQUIRED`, Herkunftsfilter, die Versionsprüfung von
     `delete` und den Ausfall des Connectors nicht; die laufen allein in `make durchstich` und
     `make durchstich-keycloak`. Ein Gate allein aus `make durchstich-ganzer-weg` trüge sie nicht.
  4. Architect, zusammen mit Punkt 3 (F-6): [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3
     zählt `make durchstich` und jeden Test mit Testumgebung zu dem, was in jedem `make gates` läuft; `repo.mk` führt
     `durchstich`, `durchstich-keycloak` und `durchstich-ganzer-weg` als „KEIN Gate“.
  5. Hinweis (F-2): Der Test rechnet die Kette mit derselben Hash-Funktion wie der Code; `slice-042` V-1
     („`governance` im Hash ohne Fall“) bleibt offen, Träger dort `wave-003-persistenz`.
- **Risiken aus §6:**
  1. Annahmen der Tests von `slice-041` gegen die Schranke aus `slice-042` — **entfallen:** Auf demselben Stand laufen
     `make durchstich-keycloak` mit dem Double (5 von 5) und der ganze Weg mit der echten Schranke ohne Double grün
     (V-6). Die eine abweichende Annahme, die Rolle ohne `approval_required`, setzt der Weg ausdrücklich
     (§3 Nr. 2); unter (a) weist die Schranke ab. Das Double prüft nur noch Wiederholung und Ausfall des Ziels.
  2. Zeitabhängigkeit dreier Worker — **entfallen:** Jedes Warten fragt einen Zustand im Takt von 50 ms ab und endet
     erst an einer Frist von 60 s; eine feste Wartezeit gibt es nicht. Sechs Läufe der Verifikation erreichten das Ende
     des Wegs in 2,5 bis 2,7 s Testzeit (V-5), dazu die Läufe von Review und Implementer. Grenze: ein Rechner ohne
     Last, unter Last nicht geprobt; ein langsamerer Rechner verschiebt die Testzeit gegen eine Frist mit mehr als
     zwanzigfacher Reserve.
- **Drei Paarungen:** prüft die Closure der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer über die der Teile hinaus; die tragen ihre Risiken in
`slice-040` bis `slice-042`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

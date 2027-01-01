# Slice slice-623: Lebenszyklus, Datierung und Ruheeinträge der Identität bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Happy, Boundary, Negative ·
[LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) Happy, Boundary, Negative ·
[LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) ·
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-224` · `SPEC-225` · `SPEC-226` · `SPEC-229` · `SPEC-230` · `SPEC-231` · `SPEC-232` ·
`SPEC-233` · `SPEC-339` · `SPEC-340` Nr. 1, Nr. 2, Nr. 5 und Nr. 6 · `SPEC-341` Nr. 1 f) und Nr. 9 · `SPEC-386` Nr. 2
und Nr. 6, je für Austritt und Bestätigen, und Nr. 4 a) für ruhende Beziehungen · `SPEC-402` Nr. 7 b), g) und l) ·
`SPEC-404` Nr. 7 für Lebenszyklus und Bestätigen · `SPEC-531` Nr. 1 und Nr. 4 (`BGW-SC-10`) · `SPEC-1017` — gelesen,
nicht geändert, ausgenommen der Absatz zu `SPEC-224` Nr. 2 aus §3, den der Architect entscheidet.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Identität tritt ein, wird gesperrt, tritt aus und kehrt zurück, von Hand oder zu einem Datum. Nach einem
Austritt ruhen ihre Beziehungen, bis eine andere Person sie bestätigt.
Der E2E-Fall zum Austritt prüft mit dem produktiven Schreiber von `IdentityLifecycleChanged.v1` den
Prozessbeginn an `identityId` im selben Commit (`SPEC-465` Nr. 4, slice-738).

**Herkunft:** Teilung von [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
am 2026-12-23; er war mit fünf Gegenständen zu groß. Er behält Mandantenverwaltung, Quellenlauf und Bestandsaufnahme.
Übernommen sind seine Positionen zu Lebenszyklus und Datierung (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Die Zuordnungstabellen in
slice-490 und slice-492 sind archiviert und nennen weiter slice-510; für diese Positionen gilt dieser Plan.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien `LC-E2E` und `IDN-E2E`, die §2 nicht nennt — sie laufen nach diesem Slice in
  [slice-753](slice-753-lebenszyklus-der-identitaet-im-e2e-belegen.md) und
  [slice-754](slice-754-datierung-und-dienstidentitaeten-im-e2e-belegen.md); Löschen und Rückkehr danach in
  [slice-554](slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md).
- Mandantenverwaltung, Löschlauf der Mandanten, Quellenlauf und Bestandsaufnahme — sie trägt
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Der Löschlauf hängt sich an
  die hier gebaute Zeitsteuerung `ARC-060`, der Quellenlauf ruft den hier gebauten Austritt auf.
- Das Löschen der Identität als Objekt und das Ende ihrer Ruheeinträge dabei — das trägt
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md). Hier entsteht allein der
  Sollzustand `DELETED` nach Ablauf der Löschfrist.
- Die erneute Benennung einer Verantwortlichen als Bestätigung — sie trägt
  [slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md).
- Der Wegfall der Verantwortung beim Austritt der Verantwortlichen — ihn trägt
  [slice-553](slice-553-wegfall-der-verantwortung-schreiben-und-in-der-wirksamkeit-lesen.md).
- Einträge ins Einschränkungsprotokoll, angewendete Sperren und das gemeinsame Aufheben — sie trägt
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), der
  danach startet und die Befehle dieses Slice erweitert.
- Das Erfassen der Zeitzone bei der Initialisierung — das trägt
  [slice-529](slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md).
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übergänge:** `IdentityLifecyclePort` führt jeden Übergang nach `SPEC-224` aus, mit Prüfreihenfolge,
      Vier-Augen-Regel, Audit und Sollzustand nach `SPEC-225`, gebunden in der Referenzanwendung. Der Übergang mit
      `LEFT` beendet Zugriffe aus Anfragen (`SPEC-424` Nr. 6 a)). Der Weg schreibt über den Einzelschreiber von
      `iam_access_grant` mit `CauseSet`; ein Fall ist rot unter „Weg vereinigt nicht“.
- [ ] **Datierung:** Eintritt, Austritt, Rückkehr, Wiedereintritt und Löschfrist wirken über die Zeitsteuerung `ARC-060`
      nach `SPEC-226` und `SPEC-339`, mit steuerbarer Uhr, auch nach einem Ausfall und nach einem Restore.
      Eine nicht lesbare Zeile hält die übrigen fälligen Übergänge nicht auf (NP-1 bis NP-4).
- [ ] **Ruheeinträge:** Jeder hier gebaute Austritt legt Ruheeinträge an oder erneuert sie. `DormancyPort` hat eine
      Umsetzung mit `list` und `confirm` nach `SPEC-340` Nr. 5. Urheber gehen im selben Commit in die Kantenmenge
      ein, und `confirm` prüft auf eigene Vorteile (RU-1 bis RU-6, RU-8, RU-9). Eine ruhende Beziehung gilt nicht als
      eigener Vorteil (E-1 bis E-4).

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle aus §3 wird unter ihrer Mutation rot.
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen Fall,
      dessen `@spec`-Tag sie nennt ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md))
      und der ihren Wortlaut prüft; die neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen unter „Ohne Nachweis“.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice bindet einen neuen Worker. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `POL-E2E-016`, `POL-E2E-017`, `PROV-E2E-015`, `TEN-E2E-005` laufen vollständig in `make
      e2e-embedded`, die Szenarien mit Zielsystem in `make keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat
      einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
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
| `iam/application/open-iam-identity/src/main/` | neu, update | Umsetzung von `IdentityLifecyclePort` und `DormancyPort`, Zeitsteuerung `ARC-060` in `adapter.driving`, Austritt über `DormantRelationWriter.kt` |
| `iam/application/open-iam-identity/src/test/` | neu, update | Zellen RU und LZ, Übergänge und Fälligkeit mit steuerbarer Uhr |
| `blf/core/blf-policy/src/` | update | `MutationModelComparison.kt`: Vorteil nach der Entscheidung aus beiden Sichten; E-1 bis E-4, geänderte Erwartungen in `GuardPreviewTest.kt` und `UnknownCausesGuardTest.kt` |
| `blf/core/blf-engine/src/` | update | `ObjectMutationRights.kt`: Eine ab ihrer Anlage ruhende Beziehung steht nachher als ruhend im Vergleich; Fälle dazu |
| `iam/application/open-iam-provisioning/src/` | update | Rest von A-15: `account` nach verifiziertem Löschen entfernen |
| `iam/application/open-iam-access/src/main/` | update | Meldung der Stellungen beim Austritt (`SPEC-340` Nr. 1 b)), soweit die Rolle sie schon führt |
| `referenzanwendung/src/` | update | Bindung von Ports und Worker, E2E nach [LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) |
| `docs/developer/spec-abdeckung.md`, `docs/user/`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Bedienung von Austritt und Bestätigen, Beschreibung der neuen Fälle, Stempel |

Matrix der Übergänge (Zustand, Grund, Befehl, fälliges Datum) und Satztabelle trägt der Planner vor `next` →
`in-progress` hier ein, aus dem dann geltenden Wortlaut. Die Satztabelle zu `SPEC-225` Nr. 2 enthält das Abschalten,
wenn sich die Berechtigungen nicht bestimmen lassen: Der echte Übergang nach `DISABLED` prüft die Zellen I9 bis I12 aus
[slice-794](slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md), der sie mangels Übergang am Verzeichnis-Double
belegt.

### Nicht lesbare Zeile eines fälligen Übergangs

Für `LIFECYCLE_DUE` (`BGW-SC-10`), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md).
Die Zellen laufen in `make test` gegen die Umsetzung in `open-iam-identity`:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| NP-1 | drei fällige Übergänge, die Zeile des ersten nicht lesbar, ein übriger ist ein Austritt | `WorkResult(2, false)`, der Austritt wirkt genau einmal, die Zeile ist unverändert | Lesefehler beendet die Gruppe; Zeile zählt in `more` |
| NP-2 | NP-1 dreimal in 300 s, einmal danach | `iam.work.row.unreadable` steigt je Aufruf um 1; zwei Warnungen mit `table` und `record_id`, ohne Inhalt und Ausnahmetext | still übergangen; Warnung je Aufruf |
| NP-3 | NP-1, danach Zeile lesbar | nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert den gespeicherten Stand |
| NP-4 | `TransactionFailed` beim Lesen | Mandant gescheitert, Zähler unverändert | Ausfall gilt als nicht lesbare Zeile |

### Ruheeinträge bei Austritt und Bestätigen

Der Austritt legt Ruheeinträge an oder erneuert sie, `DormancyPort.confirm` entfernt sie. Beide Wege baut dieser Slice;
heute gibt es dafür allein den Port. Den Austritt aus einem Quellenlauf belegt RU-7 in
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
Bei einem Eintrag der Art `RELATION` schreiben beide über
`DormantRelationWriter`, der die Urheber im selben Commit in die Kantenmenge aus Quelle und Relationsart vereinigt
(`SPEC-340` Nr. 1, [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
W-4). [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
belegt den Schreiber allein; `SPEC-340` verlangt jeden Weg. Die erneute Benennung einer Verantwortlichen trägt
[slice-462](slice-462-identitaetsanlage-und-verantwortung-anbinden.md).

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| RU-1 | erster Austritt einer Identität mit `identity_unit`, mit `identity_manager` als Quelle und als Ziel und mit einer Relation eines Typmoduls; je von Hand und datiert | je Relation ein Eintrag; die Kantenmenge ihrer Quelle enthält nach dem Commit zusätzlich die `causes` des Austritts | Austritt legt den Eintrag ohne Vereinigung an; Vereinigung an der Identität statt an der Quelle | Unit |
| RU-2 | erneuter Austritt durch eine andere Person bei bestehendem Eintrag | `version` erhöht; Kantenmenge enthält beide Personen | Erneuern vereinigt nicht; Erneuern ersetzt | Unit |
| RU-3 | datierter Austritt ohne `dueCauses` | Kantenmenge enthält `unknown` | `unknown` beim Vereinigen verloren | Unit |
| RU-4 | `confirm` von zwei Einträgen verschiedener Quellen | beide Einträge fehlen; jede der beiden Kantenmengen enthält den Bestätigenden, die bisherigen Urheber bleiben | Bestätigen entfernt ohne Vereinigung; vereinigt allein den ersten | Unit |
| RU-5 | `confirm` abgewiesen: eigene Person (`FOUR_EYES_VIOLATION`); einer von zwei Einträgen veraltet und ein Eintrag zu `identity_responsible` (je `DORMANCY_STATE_INVALID`) | Einträge und Kantenmengen unverändert, Abweisung auditiert | Einträge einzeln festgeschrieben; `identity_responsible` zugelassen | Unit |
| RU-6 | Austritt und `confirm` bei einer Stellung (`ROLE_OWNER`) | Eintrag entsteht bzw. fehlt; keine Kantenmenge ändert sich | jede Art vereinigt in eine Kantenmenge | Unit |
| RU-8 | `confirm` durch V, die Vorgesetzte der zurückgekehrten Identität I; deren `identity_manager` ist schon bestätigt. Der Eintrag gilt einer Relation von I zu einem Objekt, die schon vor dem Austritt bestand; das aktive Modell erlaubt V über I ein Recht am Objekt. V gehört zu keiner der beteiligten Personen. Je einmal allein und neben einem zweiten Eintrag ohne Vorteil; Gegenprobe: eine Person ohne Weg über I bestätigt. Eigener Lauf: Statt des Rechts erhielte V durch die Bestätigung ein Konto im Ziel | V: `OWN_ADVANTAGE_REJECTED`, auditiert; alle genannten Einträge, Kantenmengen, Aufgaben und Aufträge unverändert, Recht und Konto bestehen nicht. Gegenprobe: gelingt, V hat das Recht, `rightsChange` im Audit | `confirm` ruft `RightsChangeGuard` nicht auf; `confirm` ruft `DerivedEffectGuard` nicht auf; die Prüfung erhält V nicht als Handelnde; sie vergleicht den Stand nach dem Entfernen mit sich selbst; der zweite Eintrag wird trotz Abweisung entfernt | Unit, mit der ausgelieferten Policy |
| RU-9 | Austritt, je von Hand und datiert, mit aufzeichnenden Ports | Der Rechtezähler wird zuerst erhöht, danach die `assignmentRevision` der Identität; erst dann folgen Sollzustand und Ruheeinträge. So bleibt die Antwort, ob eine Beziehung ruht, für jede Transaktion stabil, die diese `assignmentRevision` hält | Zustand vor der `assignmentRevision` geschrieben, je Weg; `assignmentRevision` vor dem Rechtezähler | Unit |

### Eigene Vorteile mit ruhenden Beziehungen

Der Architect hat am 2026-12-23 entschieden: Eine neue ruhende Beziehung ist kein eigener Vorteil, auch wenn die
betroffene Person sie selbst anlegt. Sie gewährt nichts, bis eine andere Person sie bestätigt. Die Prüfung wird damit
weniger streng; sicher ist das nur zusammen mit RU-8. Beides kommt deshalb im selben Merge auf `main`.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| E-1 | I ist zurückgekehrt, ihre Stellung als Vorgesetzte von J ruht, das Modell gibt daraus ein Recht. I entfernt die Beziehung und legt sie neu an; ebenso eine andere Person | Beides gelingt, der Eintrag bleibt, I hat das Recht nicht | Vorteil in nur einer Sicht weist ab; `RelationState(false)` fest für neue Beziehungen | Unit |
| E-2 | wie E-1, ohne Ruheeintrag, I legt an | `OWN_ADVANTAGE_REJECTED`, nichts geschrieben | neue Beziehung immer als ruhend geführt | Unit |
| E-3 | Regel R1 erlaubt über die neue ruhende Beziehung, R2 erlaubt dieselbe Aktion allein in der Sicht ohne die ruhenden | `OWN_ADVANTAGE_REJECTED` | beide Sichten nur je Regel zusammengeführt | Unit |
| E-4 | (a) Verbot, solange keine Beziehung besteht; die neue ruht. (b) Verbot aus einer ruhenden Beziehung, die betroffene Person entfernt sie | (a) gelingt, das Verbot gilt weiter; (b) `OWN_ADVANTAGE_REJECTED` | (a) Verbot nur in der Sicht mit allen gewertet; (b) nur in der Sicht ohne die ruhenden | Unit |

**Bestandsfälle mit neuer Erwartung,** beide halten das Objekt allein über eine ruhende Beziehung:

- `GuardPreviewTest`, V7 „die Werte je Sicht entscheiden in ihrer Sicht“, erste Erwartung: zugelassen statt abgewiesen.
- `UnknownCausesGuardTest`, „vorgemerkte und ruhende Beziehungen fuehren zur Identitaet“, Teil `dormant = true`:
  ebenso; der Teil zu vorgemerkten Zugriffen bleibt.

Unverändert bleiben die Fälle zum Aufwachen einer ruhenden Beziehung in `ChangeKindGuardTest` und
`ChangeEvaluationGuardTest`, V12 in `GuardPreviewTest` und `POL-E2E-045`. Ändert sich einer davon, ist das ein Befund.

**Wortlaut des Spec-Commits,** Startbedingung nach §4; den Commit schreibt der Architect, dieser Slice nicht.

`SPEC-386` Nr. 4 a), nach dem letzten Satz („… jeweils vorher und nachher gleich ist.“):

```text
     Ob die Änderung zu Gunsten wirkt, folgt der Entscheidung aus beiden Sichten (SPEC-385 Nr. 9): Ein Vorteil durch
     eine Erlaubnis in einer Sicht zählt nicht, wenn in der anderen nach der Änderung keine Regel `i` dieselbe Aktion an
     `x` erlauben kann. Ein Vorteil durch ein entfallendes Verbot in einer Sicht zählt nicht, wenn dasselbe Verbot in
     der anderen nach der Änderung für `(i, x)` sicher ist. Im Zweifel zählt er. Eine Beziehung, die ab ihrer Anlage
     ruht (SPEC-341 Nr. 1 f)), steht nachher als ruhend im Vergleich; ihr Bestätigen ist eine eigene Änderung (Nr. 2).
```

`SPEC-341` Nr. 1 f), letzter Satz; er ersetzt den Satz „Validierungen fragen deshalb …“, den slice-302 dort einfügt:

```text
     Validierungen (SPEC-461 Nr. 3) und der Vergleich vorher und nachher (SPEC-386 Nr. 4) fragen deshalb auch nach den
     Beziehungen, die die Änderung anlegt;
```

Historie, mit dem Datum des Einbaus:

```text
| <Datum> | Eigene Vorteile mit ruhenden Beziehungen: maßgeblich ist die Entscheidung aus beiden Sichten, eine ab ihrer Anlage ruhende Beziehung zählt nachher als ruhend (SPEC-386 Nr. 4 a), SPEC-341 Nr. 1 f)) |
```

### Identität ohne Lebenszyklus

Aus slice-315 übernommen. Fälle, die Identitäten am Objektport vorbei anlegen, scheiterten dort im ersten E2E-Lauf,
weil jede Änderung einer Identität den Sollzustand ableitet und ihr Datensatz des Lebenszyklus fehlte. Die Spezifikation
sagt nicht, was dann gilt. **Vorschlag an den Architect** für einen Absatz am Ende von `SPEC-224` Nr. 2, noch keine
Festlegung:

> Wer Identitäten außerhalb der Ports in die Datenhaltung überträgt, überträgt oder schreibt je Identität ihren
> Datensatz in derselben Transaktion; das Framework ergänzt keinen. Fehlt der Datensatz einer vorhandenen Identität,
> wenn eine Änderung ihren Sollzustand ableitet (`SPEC-225`), ist der Bestand verletzt: Das Framework nimmt keinen
> Zustand an und überspringt die Identität nicht. Die Transaktion endet ohne Wirkung mit `IllegalStateException` ohne
> Kennungen und Fehlercode.

Die Zelle gilt unter diesem Wortlaut; weicht die Festlegung ab, zieht der Planner sie vor `next/` nach.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| LZ-1 | vorhandene Identität mit Paar im Ziel, Datensatz des Lebenszyklus entfernt; je einmal Attribut ändern und Rolle entziehen; Gegenprobe mit Datensatz | ohne Datensatz `IllegalStateException` ohne Kennung im Text, und Objekt, Zuweisung, `desiredVersion`, Aufträge, Audit und Outbox sind unverändert; mit Datensatz gelingen beide | Identität übersprungen; `ACTIVE` angenommen; Kennung im Text (so der heutige Code) | Unit |

### Löschen im Ziel nach Ablauf der Löschfrist

**Rest von A-15 (Löschen im Ziel):** Mit dem Übergang nach Ablauf der Löschfrist entsteht der erste Auftrag mit
`DELETED`. Nach seinem `VERIFIED` ist das `account` entfernt (`SPEC-225` Nr. 6), auch wenn das Konto im Ziel schon
fehlte und ein ausgenommenes an seiner Stelle liegt; dieses bleibt unberührt. Rot, wenn das `account` stehen bleibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Architect hat über den Vorschlag zu `SPEC-224` Nr. 2 aus §3 entschieden, und LZ-1
folgt der Festlegung.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-579](slice-579-textform-des-suchschluessels-der-principals-angleichen.md) liegt in `done/` (Ruheeinträge zu
Stellungen tragen `principalKey`), ebenso
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (A-15 ändert die
Provisionierung). [slice-831](slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md) liegt in `done/`:
Der Entzug gelingt auch, wenn ein aktives Regelpaket nicht lädt.
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md)
liegt in `done/`; seine Vertragsfälle gelten für die fälligen Übergänge.
Der Spec-Commit zu `SPEC-386` Nr. 4 a) und `SPEC-341` Nr. 1 f) mit dem Wortlaut aus §3 liegt reviewt
auf `main`; weicht er ab, folgen E-1 bis E-4 ihm. Kein Slice in `in-progress/` nennt in §3 `DormantRelationWriter.kt`,
`IdentityMutationParticipant.kt`, `MutationModelComparison.kt` oder `ObjectMutationRights.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md),
[slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md),
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-553](slice-553-wegfall-der-verantwortung-schreiben-und-in-der-wirksamkeit-lesen.md) oder
[slice-529](slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 wächst im Lauf um ein Modul außerhalb
  der genannten.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `SPEC-340` Nr. 1 verlangt Ruheeinträge auch für benannte Genehmigende eines Zugriffsangebots und Prüfende einer
  Kampagne. Angebote und Kampagnen bauen
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md); beide Pläne
  tragen die Zellen dazu (dort §3). — **Ausgang:** bei der Closure.
- Ob eine neu angelegte ruhende Beziehung beim Vergleich eigener Vorteile zählt, war offen. — **Ausgang:** entfallen;
  der Architect hat am 2026-12-23 entschieden, dass sie nicht zählt (§3, E-1 bis E-4).
- Drei Liefer-Punkte tragen zwei Gegenstände; wird die Matrix der Übergänge zu groß, geht die Datierung in einen eigenen
  Slice; RU-8 und E-1 bis E-4 bleiben zusammen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert IAM-Module und
die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-23: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.

# Slice slice-534: Einschränkungsprotokoll in der Ablage führen und nach dem Restore anwenden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) bis f), „Happy
Path“, „Boundary (Herkunft der Einträge)“, „Boundary (Reihenfolge)“, „Boundary (ohne Policy und gesperrter Mandant)“,
„Boundary (Löschung und fehlendes Objekt)“, „Boundary (offener Auftrag)“, „Boundary (Neustart ohne Restore)“, „Boundary
(Restore ohne Angabe)“, „Boundary (Aufheben einer Sperre)“, „Boundary (Ablage nicht erreichbar)“, „Negative
(gescheiterte Transaktion)“ · aus Lastenheft 0.106.0 (Antrag „Auslöser der Sicherheitssperre im
Einschränkungsprotokoll“): b) und e) zum Auslöser einer Sicherheitssperre, „Happy Path (Auslöser der Sperre)“,
„Boundary (Auslöser nicht in der Datenhaltung)“, „Negative (Aufheben durch den Auslöser nach dem Restore)“,
aus Lastenheft 0.107.1 „Negative (Auslöser nicht prüfbar)“ · aus Lastenheft 0.108.0 (Antrag „Ausweg bei nicht
prüfbarem Auslöser der Sicherheitssperre“): b) zum Schlüsselwechsel und e) zum gemeinsamen Aufheben, „Boundary
(gemeinsames Aufheben)“, „Negative (gemeinsames Aufheben durch dieselbe Person)“, „Negative (Schlüsselwechsel)“ · aus
Lastenheft 0.109.0 (Antrag „Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre“): e) zur
Unterscheidung von ungültiger Angabe, endgültig fehlendem und zeitweise nicht erreichbarem Schlüssel, „Negative
(Schlüssel zeitweise nicht erreichbar)“, „Boundary (Schlüssel wieder erreichbar)“, „Negative (Auslöser nicht prüfbar)“
und „Boundary (gemeinsames Aufheben)“ in der Fassung von 0.109.0, aus Lastenheft 0.109.1 „Negative (Ausfall ohne
Frist)“ und „Boundary (gemeinsames Aufheben)“ mit einem Lauf je Fall · Folgeänderungen aus Lastenheft 0.102.0:
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Port der Ablage),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d),
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6,
[ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md) (je teilweise abgelöst durch
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** festgelegt vor dem Code (Historie-Zeile vom 2026-12-17 zu Lastenheft 0.109.1), hier
gelesen, nicht geändert: `SPEC-982` (Port, Arten, Ablage, Löschen) · `SPEC-983` (Führen, Rückstand, Bestätigen) ·
`SPEC-984` (Anwenden) · `SPEC-985` (Angabe zum Auslöser) · `SPEC-986` (gemeinsames Aufheben) · `SPEC-987` · `SPEC-224`
Nr. 1, Nr. 3 und Nr. 4 · `SPEC-227` Nr. 1 · `SPEC-228` Anm. 1 · `SPEC-226` Nr. 6 d) · `SPEC-346` Nr. 2 und Nr. 8 ·
`SPEC-348` Nr. 1 und Nr. 8 · `SPEC-382` Nr. 5 h) · `SPEC-411` · `SPEC-428` Nr. 1 und Nr. 3 d) und f) · `SPEC-301`
Nr. 5 b) · `SPEC-366` Nr. 5 · `SPEC-299` Nr. 6 · `SPEC-500` (`RLA-CT-01` bis `RLA-CT-03`) · `SPEC-123` · `SPEC-234`
(`LC-E2E-015`, `LC-E2E-016`) · `SEC-528`, `SEC-529` · Rückverfolgbarkeitstabelle `SPEC-280` ·
`ARC-523`, `ARC-097`, `ARC-102`, `ARC-103` und Ablauf R1 bis R9. Schon vorher festgelegt: der Fall der Angabe zum
Auslöser in `SPEC-224` Nr. 3 a) bis e), Zweck `HOLD_TRIGGER` in `SPEC-346` Nr. 2, `SPEC-546`,
`HOLD_TRIGGER_KEY_UNAVAILABLE` in `SPEC-120` und `SPEC-129`, Verwahrung nach `SPEC-202` Nr. 6. `SPEC-428` Nr. 1
(`InitializationReport`) bleibt ohne neues Feld: Das Anwenden steht im Audit je Eintrag (`SPEC-984` Nr. 5), der
Rückstand in `blf.archive.pending.age` (`SPEC-983` Nr. 3).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede bestätigte Einschränkung nach
[LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) schreibt einen Eintrag in
das Einschränkungsprotokoll der Ablage, und jede Initialisierung wendet die Einträge, die der Stand der Datenhaltung
nicht enthält, an, bevor sie Anfragen bedient, Aufträge wieder aufnimmt, Läufe beginnt oder zeitgesteuerte Übergänge
ausführt; eine danach angewendete Sicherheitssperre heben weder ihr Auslöser noch dieselbe Person auf, und bei nicht
prüfbarer Angabe heben zwei Security Officer verschiedener Personen gemeinsam auf. Port, Schritte und Wirkung stehen in
`SPEC-982` bis `SPEC-987` und `ARC-523`, die Entscheidung in
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md).

**Herkunft:** Lastenheft 0.102.0, angenommener Antrag [CR — Einschränkungen überdauern den
Restore](../../cr/CR-einschraenkungen-ueberdauern-den-restore.md). Der Antrag ist in zwei Slices geschnitten: dieser
trägt a) bis f),
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) die
Wiederanlaufsperre g) bis i). Grund: Die Sperre ändert die Zustandsmaschine der Provisionierungsaufträge und den
Signaturstand von `open-iam-api`, dieser Slice die Ablage und die Initialisierung; zusammen wären es mehr als drei
Liefer-Punkte. Der Re-Evaluierungs-Trigger von
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) („das Lastenheft
verlangt weiteren Zustand, der einen Restore überstehen muss“) ist eingetreten.

Bestand am Basis-Commit `6fbf9d408`: `Archives.kt` in `blf-api` führt `DeletionLogArchive` und `DurableMarkArchive`,
keinen Port für das Protokoll; `InitializationReport` (`Lifecycle.kt`) hat in `src/main` keine Umsetzung außerhalb von
`blf-api` (gemessen mit `grep -rl 'InitializationReport' --include=*.kt blf iam referenzanwendung | grep src/main`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Wiederanlaufsperre, Freigabe und Abfrage der zurückgehaltenen Aufträge
  ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bis i)) — Folge-Slice
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md). Die
  Stelle der Sperre in der Initialisierung steht in `SPEC-428` Nr. 3 d) und `SPEC-988` Nr. 2; dieser Slice baut sie
  nicht.
- Bestätigung der Vertrauensanker und Sperrstände aus der Ablage
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) und h)) und Sperre
  externer Freigaben ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  f)) — [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) und
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md).
  Der Abgleich der Vertrauensstände liegt im selben Schritt der Ablage wie das Protokoll
  ([ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 3, `SPEC-428`
  Nr. 3 f)); ihre Ablage bauen sie selbst.
- Bindung der Wiederanwendung von Löschprotokoll und Vermerken in der Initialisierung —
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) in `wave-004-kern` ; dieser
  Slice setzt sie
  voraus und fügt den Schritt des Protokolls an.
- Wiederanwenden der Einträge mit `unknown` in `causes` und Bindung des Protokolls nach dem Modulverzeichnis
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und 6,
  `SPEC-402` Nr. 7 i), `SPEC-984` Nr. 1 a) und Nr. 4) — Nachfolger
  [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md) in
  `wave-005-iam`. Er startet nach diesem Slice und ändert dessen Code, wo das Anwenden `OPERATION` ohne `unknown`
  schreibt; dieser Slice muss das nicht vorwegnehmen.
- Einschränkungen auf Wegen, die am Start noch nicht in `src/main` liegen (Fristende und Zugriffe aus Angeboten
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), Rezertifizierung
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md)) — sie schreiben ihren Eintrag mit
  ihrem Bau; Liefer-Punkt 2 liefert den Vertrag im Testkit, gegen den sie geprüft werden. §3 nennt die Wege, die am
  Start bestehen. Die Wege des Lebenszyklus aus
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) und der
  Quellenläufe aus [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) liegen
  am Start in `src/main`
  (§4); ihre Einträge schreibt dieser Slice.

**Schnitt des gemeinsamen Aufhebens (Review A-3, entschieden):** Dieser Slice baut das Aufheben einer angewendeten
Sicherheitssperre, das gemeinsame Aufheben und die wiederholbare Abweisung bei nicht erreichbarer Schlüsselverwaltung
(Liefer-Punkt 1), nicht [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).
Grund: Der Fall entsteht allein mit einer angewendeten Sperre (`appliedHold`,
`SPEC-985` Nr. 3), und die entsteht erst mit dem Anwenden dieses Slice;
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) baut Sperre und Aufheben
mit `holdTriggeredBy` und hätte keinen Zustand, an dem die Fälle prüfbar wären. Dafür startet dieser Slice nach
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (§4) und
erweitert dessen Befehle am
`IdentityLifecyclePort`, statt sie selbst zu bauen.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Aufheben einer angewendeten Sperre:** `REACTIVATE` und `CHANGE_REASON` aus `SECURITY_HOLD` mit `appliedHold`
      prüfen die Angabe nach `SPEC-985` Nr. 4 und den Fall nach `SPEC-224` Nr. 3; `CONSENT_HOLD_RELEASE` am
      `IdentityLifecyclePort` mit `HoldReleaseConsent` in `iam_hold_release_consent`, Prüfreihenfolge, erster und
      zweiter Zustimmung, Ende der Zustimmung und Nebenläufigkeit nach `SPEC-986`, Audit nach `SPEC-227` Nr. 1;
      `appliedHoldEntryId` in der Antwort (`SPEC-228` Anm. 1). Fälle in `make test` und im Vertrag des Testkits:
      Aufheben durch den Auslöser, durch einen weiteren Principal seiner Person und durch einen anderen Security
      Officer bei prüfbarer Angabe; je mehrdeutige Antwort nach `SPEC-224` Nr. 3 d) (Ausnahme von `readableKeyIds`, von
      `activeKeyId` und von `mac`, Aufruf über `HOLD_TRIGGER_KEY_TIMEOUT`, leerer Bestand, Bestand ohne den aktiven
      Schlüssel, `mac` ohne 32 Bytes) `HOLD_TRIGGER_KEY_UNAVAILABLE` ohne Ausweg; ungültige Form bei nicht
      erreichbarer Schlüsselverwaltung mit dem Ausweg nach a); jede Prüfung nach `SPEC-986` Nr. 2 a) bis f) mit ihrem
      Code und Audit, auch zweite Zustimmung derselben Person über einen anderen Principal, abgelaufene erste
      Zustimmung (`SPEC-987`) und gleichzeitige Zustimmungen; erste Zustimmung bei geändertem Fall nach `SPEC-224`
      Nr. 3 e), einmal von c) nach d) (zweite abgewiesen, erste erfasst, endet der Ausfall bei weiter fehlendem
      Schlüssel, vollendet die zweite) und einmal von c) nach b) (zweite `LIFECYCLE_TRANSITION_INVALID`, die erste
      vollendet nie, ein Security Officer hebt allein nach Nr. 4 auf); Wechsel nach `LEFT` über die zweite Zustimmung
      mit beginnender Löschfrist; `SEC-529`.
- [ ] **Protokoll führen:** `RestrictionLogArchive` in `blf-api` und PostgreSQL-Adapter in `blf-archive-postgresql`
      (`SPEC-982`, `SPEC-411`), `IamRestrictionLedger` in `open-iam-api` mit Umsetzung in `open-iam-identity`, Eintrag
      in der Transaktion jeder Einschränkung auf den Wegen, die am Start in `src/main` liegen, Schreiben nach dem Commit
      mit der Angabe zum Auslöser, Rückstand bei nicht erreichbarer Ablage oder Schlüsselverwaltung und Bestätigen nach
      `SPEC-983`, Entfernen beim Löschen eines Mandanten (`SPEC-982` Nr. 5, `SPEC-301` Nr. 5 b)), kein Versand ab dem
      Beginn seines Löschlaufs (E-1, E-2 in §3), steigende Zeitpunkte je Identität mit `lastRestrictionAt` (`SPEC-983`
      Nr. 2, `SPEC-224` Nr. 1), Tabelle und Umstellung bestehender Ablagen (`SPEC-411` Nr. 4 a), Nr. 6, Nr. 7 und Nr.
      9); `RLA-CT-01` bis `RLA-CT-03` im Testkit (`blf-testing`) gegen Double und Adapter; Fälle in `make test` und in
      der Integrationseinheit von `blf-archive-postgresql`, darunter „Boundary (Ablage nicht erreichbar)“ und „Negative
      (gescheiterte Transaktion)“ samt Gegenprobe.
- [ ] **Anwenden in der Initialisierung:** `applyRestrictionLog` je Teilnehmer nach `SPEC-984` und `SPEC-428` Nr. 1
      und Nr. 3 f) mit den Fällen „Happy Path“ und allen Boundary-Kriterien von
      [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
      außer der Wiederanlaufsperre, Audit je Anwenden (`RESTRICTION_APPLIED`), kein erneutes Anwenden eines enthaltenen
      Eintrags, unbekannte Art, unbekannter `reasonCode` und ungültige Nutzlast fail-closed (`SPEC-984` Nr. 2), Austritt
      unter einer Sperre des Stands mit `sourceExitDue` aus `RESTRICTION_LOG` und Löschfrist ab dem Eintrag (`SPEC-984`
      Nr. 3 c), `SPEC-224` Nr. 1, `SPEC-339` Nr. 3 a), `SPEC-359` Nr. 5 i)); die Kriterien zum Auslöser der Sperre aus
      Lastenheft 0.106.0, 0.107.1, 0.108.0, 0.109.0 und 0.109.1 (Bezug), darunter „Negative (Ausfall ohne Frist)“ mit
      mindestens 100 Versuchen über mindestens 400 Tage gesteuerter Uhr; die Restore-Fälle `LC-E2E-015` und
      `LC-E2E-016` (`SPEC-234`) in `make e2e-embedded`, solange das Makefile kein eigenes Target dafür führt, und
      `SEC-528` (a) und (b). Den Restore-Test nach `SPEC-203` Nr. 4 d) (e) fährt
      [slice-580](slice-580-wiederherstellung-der-datenhaltung-messen.md); `SEC-528` (c) und (d) trägt
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Spec-Review und vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Eintrag vor dem Abschluss der Transaktion geschrieben,
      „enthalten“-Vermerk entfernt, Frage an die Policy beim Anwenden eingesetzt, Löschfrist ab dem Zeitpunkt des
      Anwendens, Anwenden nach dem ersten bedienten Aufruf, früherer Schlüssel beim Wechsel aufgegeben, zweite
      Zustimmung allein gegen den Principal statt gegen die Person geprüft, zeitweiser Ausfall der
      Schlüsselverwaltung als endgültig fehlender Schlüssel behandelt (rot wird „Negative (Schlüssel zeitweise nicht
      erreichbar)“), Ausfall nach einer Frist oder einer Zahl gescheiterter Aufrufe als endgültig behandelt (rot wird
      „Negative (Ausfall ohne Frist)“), mehrdeutige Antwort als nicht geführter Schlüssel behandelt, etwa eine
      gefangene Ausnahme als leerer Bestand (rot wird der Fall der mehrdeutigen Antwort), zweite Zustimmung ohne
      erneute Feststellung des Falls (rot wird der Fall von c) nach b)); je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen nach
      **Berührte Spec-Stellen** bekommen ein Spec-Review nach
      [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor dem Code; unabhängige Verifikation belegt die
      DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: Die Festlegungen liegen (**Berührte Spec-Stellen**,
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)); erst das Spec-Review,
dann
Matrix und Satztabelle hier, dann Code. Streicht oder ergänzt der Lauf Zeilen der Tabelle, ist das eine Planänderung
vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt` | update | `RestrictionLogArchive`, `RestrictionEntry` (`SPEC-982`) |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/` | update / neu | `IamRestrictionLedger` (`SPEC-983`), `CONSENT_HOLD_RELEASE` in `LifecycleTransitions`, `appliedHoldEntryId` (`SPEC-986`, `SPEC-228` Anm. 1) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/PostgresArchive.kt` und Schema der Integration | update | Tabelle `blf_archive_restriction`, Rückstand, Entfernen je Mandant (`SPEC-411`) |
| `blf/adapters/driven/blf-persistence-postgresql/` (neutrales Schema, DDL) | update | `iam_restriction_applied`, `iam_restriction_pending`, `iam_hold_release_consent` (`SPEC-366` Nr. 5) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ArchiveContracts.kt` | update | `RLA-CT-01` bis `RLA-CT-03` |
| Wege der Einschränkungen in `iam/application/open-iam-identity/`, `open-iam-access/`, `open-iam-governance/` | update | Eintrag in der Transaktion über `IamRestrictionLedger`, je Weg, der am Start in `src/main` liegt |
| Lebenszyklus in `iam/application/open-iam-identity/` (Umsetzung aus [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md)) | update | `appliedHold`, Prüfung der Angabe, `CONSENT_HOLD_RELEASE` (Liefer-Punkt 1) |
| Schritt der Initialisierung (Ort nach [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)) | update | `applyRestrictionLog` vor `READY` (`SPEC-428` Nr. 3 f)) |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Bindung des Ports |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ArchiveTransport.kt`, `ArchiveTransportTest.kt` | update | Versand ausstehender Einträge des Einschränkungsprotokolls als dritte Art mit eigenem Backoff und Rückstand (`SPEC-411` Nr. 2, `SPEC-983` Nr. 3); heute führt er Löschprotokoll und Vermerke |
| Testdateien in `blf-archive-postgresql`, `blf-testing`, `open-iam-*` und `referenzanwendung`, `JavaCallersTest.java` (`JAV-01`) | neu / update | Happy, Boundary, Negative nach [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore); Java-Aufruf neuer Operationen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |

**Bau-Zellen zum Versand ab Beginn des Löschlaufs eines Mandanten** (`SPEC-411` Nr. 6 b), `SPEC-301` Nr. 1 c)); die
Fälle zu Vermerken und Löschprotokoll trägt
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (M-2 bis M-4):

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| E-1 | `make test`: Mandanten A und B in `DELETION_PENDING` mit je einem ausstehenden Eintrag, allein A mit `erasureStartedAt`; Versand für beide | A: kein `append`, der Eintrag bleibt ausstehend. B: genau ein `append`, der Eintrag ist ausgebucht | Prüfung auf `erasureStartedAt` im Versand entfernt |
| E-2 | `make test`: Der Löschlauf will beginnen, während `append` noch läuft | `erasureStartedAt` wird erst gesetzt, wenn der Eintrag bestätigt und ausgebucht ist | Versand liest den Mandantensatz ohne geteilte Sperre |
| E-3 | `make e2e-embedded`, `E2E-067` (b), Teil zu `applyRestrictionLog`, mit dem Testmodul aus [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md): Der Teilnehmer des Moduls schreibt beim Anwenden, je Mandant in `ACTIVE`, `SUSPENDED` und `DELETION_PENDING` (`SPEC-446` Nr. 7 a)) | Gelingt mit Audit; nach `CANCEL_DELETION` gilt die Einschränkung. Aufruf von einem anderen Thread und für einen anderen Mandanten: `NOT_INITIALIZED` | Während des Schritts gelingt jeder Aufruf; `execute` weist den gesperrten Mandanten ab; Ausnahme allein in `SUSPENDED` |

E-3 setzt [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md) in `done/` voraus; liegt er beim
Start noch nicht
dort, trägt der spätere der beiden die Zelle.

**Zustandsraum (die Matrix mit Fällen steht vor dem ersten Code-Commit hier):**

| Achse | Stände |
|---|---|
| Art der Einschränkung | Sicherheitssperre · Aufheben einer Sperre · Austritt · gelöste Zuordnung · geänderte Zuordnung · beendete Zuweisung · beendeter Zugriff |
| Herkunft | Aufruf · zeitgesteuert · Lauf einer führenden Quelle · Wechsel des Grundes |
| Ablage | erreichbar · nicht erreichbar mit Rückstand |
| Transaktion | abgeschlossen · gescheitert (Versionskonflikt, Policy) |
| Initialisierung | mit Restore-Angabe · ohne (Neustart) · Restore ohne Angabe |
| Eintrag gegen Stand | nicht enthalten · enthalten · Objekt fehlt im Stand · Objekt gelöscht im Verlustfenster |
| Mandant | aktiv · gesperrt · zur Löschung vorgemerkt, vor und ab `erasureStartedAt` |
| Angabe zum Auslöser | prüfbar · Form ungültig · Schlüssel endgültig fehlend · Schlüsselverwaltung nicht erreichbar |
| Zustimmung zum gemeinsamen Aufheben | keine · erste erfasst · erste abgelaufen · erste mit anderem Fall |

Paare mit Rangfolge: Löschung × jeder Eintrag (Löschung geht vor); letzter Eintrag × Sperre im Stand; Anwenden × erster
bedienter Aufruf, Auftrag, Lauf, Übergang (Anwenden zuerst).

Messbefehl für den Bestand vor dem Code: `grep -n 'interface'
blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt` und `grep -rl 'InitializationReport'
--include=*.kt blf iam referenzanwendung | grep src/main`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-005-iam` ist eröffnet (`ls docs/plan/planning/wave-005-*.md` hat
einen Treffer auf `main`), [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) und
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) liegen in `done/`, ebenso
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md),
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe) und
[slice-579](slice-579-textform-des-suchschluessels-der-principals-angleichen.md) (Form von
`principalKey` im Eintrag `PRINCIPAL_LINK_END`), und
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) steht auf `Accepted`
(ADR-Index).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Schritt nach `SPEC-428` Nr. 3 f) verlangt eine Umsetzung
  der Initialisierung, die [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
  nicht geliefert hat.
  Dann trägt ein eigener Slice diesen Teil, und dieser behält Protokoll und Anwenden.
- `in-progress` → `open` (blockiert): Eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag
  dazu liegt unter `docs/plan/cr/` und ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün,
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) steht auf `Accepted`, und
die Closure-Notiz verankert Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Review F-6 zu Lastenheft 0.105.1 (fehlender Auslöser einer angewendeten Sicherheitssperre): *entfallen*. Der Operator
  hat am 2026-12-17 entschieden; der angenommene Antrag [CR — Auslöser der Sicherheitssperre im
  Einschränkungsprotokoll](../../cr/CR-ausloeser-der-sicherheitssperre-im-einschraenkungsprotokoll.md) steht ab
  Lastenheft 0.106.0 in
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e). Die Form steht
  in `SPEC-985`.
- Kein Ausweg bei nicht prüfbarer Angabe zum Auslöser (Review F-3 zur Umsetzung der Operator-Entscheidungen):
  *entfallen*. Der Operator hat am 2026-12-17 entschieden; der angenommene Antrag [CR — Ausweg bei nicht prüfbarem
  Auslöser der
  Sicherheitssperre](../../cr/CR-ausweg-bei-nicht-pruefbarem-ausloeser-der-sicherheitssperre.md) steht ab Lastenheft
  0.108.0 in [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e):
  Ein Schlüsselwechsel macht eine bestehende Angabe nicht unprüfbar, und bei nicht prüfbarer Angabe heben zwei
  Security Officer verschiedener Personen gemeinsam auf, auch durch den Wechsel nach `LEFT` beim fälligen Austritt
  ([LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)). Die Form steht in
  `SPEC-985` und `SPEC-986`. Die Rückführung nach §4 gilt nicht: Die Zusage ist angenommen.
- Das gemeinsame Aufheben einer Sicherheitssperre bei nicht prüfbarem Auslöser und die wiederholbare Abweisung baute
  kein Slice verbindlich (Review A-3 zum Antrag „Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre“):
  *entfallen*. Dieser Slice baut beides in Liefer-Punkt 1, Grund in §1 („Schnitt des gemeinsamen Aufhebens“);
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) schließt es in §1 aus.
- Wege der Einschränkungen, die erst
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) bauen, schreiben ihren Eintrag
  nur, wenn jene Slices den Vertrag aus Liefer-Punkt 2 lesen. Der Planner zieht deren §3 nach, sobald Liefer-Punkt 2 auf
  `main` liegt.
- Die Wiederherstellung kann durch die zusätzlichen Schritte das Recovery Time Objective von
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) verfehlen; das ist ein
  Re-Evaluierungs-Trigger von
  [ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md). Die Messung nach
  `SPEC-203` Nr. 4 zeigt es; sie ist die einzige
  Stelle, die nicht vor dem Code festgelegt werden kann.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `blf-api`, die Ablage, die Persistenz, die IAM-Module und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/lastenheft-wortlaut-wartet-auf-change-request` (offen, ein Beleg) — Risiko in §6;
`BEO-ALL/adr-trigger-ohne-uebergabe-an-das-audit` (offen, ein Beleg) — der eingetretene Trigger von
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) ist mit
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) behandelt;
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` und
`BEO-ALL/spec-commit-nach-dem-review` (verkörpert) — deshalb die Festlegungen vor dem Code mit Spec-Review;
`BEO-ALL/fake-eines-ports-ohne-vertragslauf`
(verkörpert) — Liefer-Punkt 2 fährt den Vertrag gegen Double und Adapter. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.

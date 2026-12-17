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
[ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md) (je mit Folge-ADR in Liefer-Punkt 1),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-411` Nr. 8 (Ports der Ablage) · `SPEC-428` Nr. 1 (`InitializationReport`), Nr. 3 f) und
Nr. 6 · `SPEC-222` (Restore-Schritte) · `SPEC-224` Nr. 3 (`holdTriggeredBy`, `since`, `deletionDueAt`, früherer
Schlüssel, gemeinsames Aufheben, Erreichbarkeit der Schlüsselverwaltung, wiederholbare Abweisung) und Nr. 4 · `SPEC-227`
Nr. 1 · `SPEC-348` Nr. 1 (Zustimmung zum gemeinsamen Aufheben) und Nr. 8 · `SPEC-226` Nr. 5 und Nr. 6 · `SPEC-346` Nr. 8
und Orakel von `GOV-E2E-019` in `SPEC-317` · `SPEC-315` Nr. 7 · `SPEC-424` Nr. 7 · `SPEC-412` Nr. 8 · `SPEC-301` Nr. 6
a) · `SPEC-382` Nr. 5 h) (Ausnahme von der Frage an die Policy) · `SPEC-203` (Wiederherstellungsmessung) · `SPEC-085`
(`E2E-025`) · Rückverfolgbarkeitstabelle · `ARC-097` c) und Ablauf R1 bis R9 — geändert allein in Liefer-Punkt 1 durch
den Architect. Die Spezifikation trägt die Öffnungen schon (Historie-Zeilen vom 2026-12-17 zu Lastenheft 0.105.1,
0.108.0 und 0.109.0): Das Anwenden und den Port „legt diese Spezifikation noch nicht fest“. Schon festgelegt ist der
Fall der Angabe zum Auslöser (Historie-Zeile zu Lastenheft 0.109.1): `SPEC-224` Nr. 3 a) bis e), Zweck `HOLD_TRIGGER`
in `SPEC-346` Nr. 2, `SPEC-546`, `HOLD_TRIGGER_KEY_UNAVAILABLE` in `SPEC-120` und `SPEC-129`, Verwahrung nach `SPEC-202`
Nr. 6.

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
ausführt; vorher legt der Architect Port, Schritte und Wirkung fest und schreibt die Folge-ADRs zu
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6 und
[ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md).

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
  Folge-ADR zu [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) legt
  hier nur fest, an welcher Stelle der Initialisierung die Sperre greift.
- Bestätigung der Vertrauensanker und Sperrstände aus der Ablage
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) und h)) und Sperre
  externer Freigaben ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  f)) — [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) und
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md). Die Folge-ADR zu
  [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) legt die Reihenfolge
  aller Schritte nach einem Restore fest, damit jene Slices sie nicht neu entscheiden; ihre Ablage bauen sie selbst.
- Bindung der Wiederanwendung von Löschprotokoll und Vermerken in der Initialisierung —
  [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) in `wave-004-kern`; dieser Slice setzt sie
  voraus und fügt den Schritt des Protokolls an.
- Einschränkungen auf Wegen, die am Start noch nicht in `src/main` liegen (Fristende und Zugriffe aus Angeboten
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), Rezertifizierung
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md), Lebenszyklus und Quellenläufe
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)) — sie schreiben ihren Eintrag mit
  ihrem Bau; Liefer-Punkt 2 liefert den Vertrag im Testkit, gegen den sie geprüft werden. §3 nennt die Wege, die am
  Start bestehen.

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

- [ ] **Festlegungen des Architects vor dem Code**, als eigener Commit in `spec/specification.md` und
      `spec/architecture.md` mit Historie-Zeile, dazu die Folge-ADRs mit `Supersedes` bzw. `Schärft:` und ADR-Index.
      Jede Frage hat eine Antwort:
      - a) **Port der Ablage** neben `DeletionLogArchive` und `DurableMarkArchive` (`SPEC-411` Nr. 8): Operationen für
           Schreiben, Lesen ab einem Stand, Rückstand und das Entfernen beim Löschen eines Mandanten
           ([LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)); Form eines Eintrags nach
           [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b), auch die
           nicht rückrechenbare Form des Principals und, bei einer Sicherheitssperre, des Auslösers mit seiner Person
           samt Schlüssel und dessen Wechsel (Lastenheft 0.106.0): Ein früherer Schlüssel bleibt erhalten, solange
           ein Eintrag ihn braucht, und wird allein mit dem Mandanten vernichtet
           ([LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)), sodass ein Wechsel keine
           bestehende Angabe unprüfbar macht (Lastenheft 0.108.0). Der Schlüssel gehört zu einer eigenen Klasse:
           nicht zu den Schlüsseln der Absicherung, die das Löschen des Mandanten nach
           [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) erhält, und nicht zu denen
           der Pseudonymisierung, die
           [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) über
           ihren Port auch vorher vernichten lässt; vernichtet wird er allein mit den Einträgen beim Löschen des
           Mandanten. Schlüsselverwaltung, Antworten und Zeitgrenze stehen schon in `SPEC-224` Nr. 3 a) bis d)
           (`LookupKeyProvider`, Zweck `HOLD_TRIGGER`, `SPEC-546`); hier bleibt die übrige Form der Angabe. Der
           PostgreSQL-Adapter.
      - b) **Schreiben:** Eintrag nach dem Abschluss der Transaktion, „enthalten“-Vermerk in der Datenhaltung in der
           Transaktion der Einschränkung und in der des Anwendens, Nachholen und Meldung des Rückstands, Zeitpunkt der
           Bestätigung ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) c)).
      - c) **Initialisierung:** Schritt in `SPEC-428` Nr. 3 und Felder in `InitializationReport`, Restore-Schritte nach
           `SPEC-222`; Reihenfolge aller Schritte nach einem Restore in der Folge-ADR zu
           [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), auch die
           Stellen von [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g),
           [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) und
           [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f).
      - d) **Anwenden und Wirkung:** Ausnahme von der Frage an die Policy (`SPEC-382` Nr. 5 h)), Audit-Ereignis mit dem
           Auslöser „System“, gesperrter Mandant (`SPEC-301` Nr. 6 a)), Löschfrist ab dem Zeitpunkt des Eintrags mit
           `since` und `deletionDueAt` ohne Widerspruch (Nachschau N-3), letzter Eintrag beim Aufheben einer Sperre,
           Vorrang der erneut angewendeten Löschung, entfallende aktivierende Übergänge
           ([LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e)), überholte
           offene Aufträge ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
           f)); Begründung der Lesart in `GOV-E2E-019` (Nachschau N-4); Vier-Augen-Regel einer angewendeten Sperre
           gegen den Auslöser aus dem Eintrag, bei ungültiger Angabe oder endgültig fehlendem Schlüssel Abweisung
           eines Security Officers allein und gemeinsames Aufheben durch zwei Security Officer verschiedener
           Personen, auch durch den Wechsel nach `LEFT`, bei nicht erreichbarer Schlüsselverwaltung wiederholbare
           Abweisung jedes Aufhebens und jeder Zustimmung ohne Zustandsänderung
           ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e)):
           Befehle, Zustimmungen, Dauer einer offenen ersten Zustimmung, die übrigen Fehlerkennungen und das
           Audit; Fall, `HOLD_TRIGGER_KEY_UNAVAILABLE` und die erste Zustimmung bei geändertem Fall stehen schon in
           `SPEC-224` Nr. 3 (`SPEC-224` Nr. 3 und Nr. 4, `SPEC-227` Nr. 1, `SPEC-348` Nr. 1 und Nr. 8), mit der Form von
           `holdTriggeredBy` in `SPEC-224` Nr. 3.
      - e) **Zuordnungen und Vertretungen:** Folge-ADR zu
           [ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6 (gelöste und
           geänderte Zuordnung nach dem Restore) und zu [ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md),
           soweit Vertretungen nach dem Restore berührt sind.
      - f) **Fälle:** Restore-Fälle in `SPEC-203`, die Fälle zu
           [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) und `E2E-025`
           (`SPEC-085`), Lebenszyklus-E2E zu
           [LH-QA-32](../../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) mit dem
           Pflichtfall des zeitweise nicht erreichbaren Schlüssels und des Aufhebens nach seiner Rückkehr
           (Lastenheft 0.109.0), Zeilen der Rückverfolgbarkeitstabelle.
      Jede verworfene Alternative steht mit Grund in der ADR oder neben der Festlegung.
- [ ] **Protokoll führen:** Port in `blf-api`, PostgreSQL-Adapter in `blf-archive-postgresql`, Eintrag in der
      Transaktion jeder Einschränkung auf den Wegen, die am Start in `src/main` liegen, Rückstand bei nicht erreichbarer
      Ablage, Entfernen beim Löschen eines Mandanten; Vertrag des Ports im Testkit (`blf-testing`) gegen Double und
      Adapter; Fälle in `make test` und in der Integrationseinheit von `blf-archive-postgresql`, darunter „Boundary
      (Ablage nicht erreichbar)“ und „Negative (gescheiterte Transaktion)“ samt Gegenprobe.
- [ ] **Anwenden in der Initialisierung:** Schritt nach Festlegung c) und d) mit den Fällen „Happy Path“ und allen
      Boundary-Kriterien von [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
      außer der Wiederanlaufsperre, Audit je Anwenden, kein erneutes Anwenden eines enthaltenen Eintrags; die Kriterien
      zum Auslöser der Sperre aus Lastenheft 0.106.0, 0.107.1, 0.108.0 und 0.109.0 (Bezug); die Restore-Fälle nach
      Festlegung f) in dem Target, das die Festlegung nennt. Dazu die Fälle zu `SPEC-224` Nr. 3: je mehrdeutige
      Antwort nach d) (Ausnahme von `readableKeyIds`, von `activeKeyId` und von `mac`, Aufruf über
      `HOLD_TRIGGER_KEY_TIMEOUT`, leerer Bestand, Bestand ohne den aktiven Schlüssel, `mac` ohne 32 Bytes)
      `HOLD_TRIGGER_KEY_UNAVAILABLE` ohne Ausweg; ungültige Form bei nicht erreichbarer Schlüsselverwaltung mit dem
      Ausweg nach a); erste Zustimmung bei geändertem Fall nach e), einmal von c) nach d) (zweite abgewiesen, erste
      erfasst, endet der Ausfall bei weiter fehlendem Schlüssel, vollendet die zweite) und einmal von c) nach b) (zweite
      `LIFECYCLE_TRANSITION_INVALID`, die erste vollendet nie, ein Security Officer hebt allein nach Nr. 4 auf).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Festlegungen und vor dem ersten Code-Commit die Matrix und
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
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen aus
      Liefer-Punkt 1 bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst die Festlegungen (Liefer-Punkt 1) als eigener Commit mit Spec-Review, dann Matrix und Satztabelle
hier, dann Code. Die Tabelle nennt die Dateien nach dem Stand vor der Festlegung; streicht oder ergänzt sie Zeilen, ist
das eine Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | Liefer-Punkt 1, Stellen nach **Berührte Spec-Stellen**, Historie-Zeile |
| `docs/plan/adr/` und ADR-Index | neu | Folge-ADRs zu [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 6 und [ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt` | update | Port des Einschränkungsprotokolls (Festlegung a)) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Lifecycle.kt` | update | Felder in `InitializationReport` (Festlegung c)) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand (`make port-signaturen-schreiben`) |
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/PostgresArchive.kt` und Schema der Integration | update | Ablage des Protokolls, Rückstand, Entfernen je Mandant |
| `blf/adapters/driven/blf-persistence-postgresql/` (neutrales Schema, DDL) | update | „enthalten“-Vermerk (Festlegung b)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ArchiveContracts.kt` | update | Vertrag des Ports |
| Wege der Einschränkungen in `iam/application/open-iam-identity/`, `open-iam-access/`, `open-iam-governance/` | update | Eintrag in der Transaktion, je Weg, der am Start in `src/main` liegt |
| Schritt der Initialisierung (Ort nach [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)) | update | Anwenden vor `READY` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Bindung des Ports |
| Testdateien in `blf-archive-postgresql`, `blf-testing`, `open-iam-*` und `referenzanwendung` | neu / update | Happy, Boundary, Negative nach [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |

**Zustandsraum (vorläufig; die Matrix mit Fällen steht nach Liefer-Punkt 1 hier):**

| Achse | Stände |
|---|---|
| Art der Einschränkung | Sicherheitssperre · Aufheben einer Sperre · Austritt · gelöste Zuordnung · geänderte Zuordnung · beendete Zuweisung · beendeter Zugriff |
| Herkunft | Aufruf · zeitgesteuert · Lauf einer führenden Quelle · Wechsel des Grundes |
| Ablage | erreichbar · nicht erreichbar mit Rückstand |
| Transaktion | abgeschlossen · gescheitert (Versionskonflikt, Policy) |
| Initialisierung | mit Restore-Angabe · ohne (Neustart) · Restore ohne Angabe |
| Eintrag gegen Stand | nicht enthalten · enthalten · Objekt fehlt im Stand · Objekt gelöscht im Verlustfenster |
| Mandant | aktiv · gesperrt |

Paare mit Rangfolge: Löschung × jeder Eintrag (Löschung geht vor); letzter Eintrag × Sperre im Stand; Anwenden × erster
bedienter Aufruf, Auftrag, Lauf, Übergang (Anwenden zuerst).

Messbefehl für den Bestand vor dem Code: `grep -n 'interface'
blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt` und `grep -rl 'InitializationReport'
--include=*.kt blf iam referenzanwendung | grep src/main`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-005-iam` ist eröffnet (`ls docs/plan/planning/wave-005-*.md` hat
einen Treffer auf `main`), und [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/`.
Der Commit der Festlegungen (Liefer-Punkt 1) ist der erste Commit nach dem Start.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Festlegung c) verlangt eine Umsetzung der Initialisierung, die
  [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) nicht geliefert hat, oder Festlegung a) mehr als
  einen neuen Port. Dann trägt ein eigener Slice diesen Teil, und dieser behält Protokoll und Anwenden.
- `in-progress` → `open` (blockiert): Eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag
  dazu liegt unter `docs/plan/cr/` und ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, die Folge-ADRs stehen auf `Accepted`, und
die Closure-Notiz verankert Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Review F-6 zu Lastenheft 0.105.1 (fehlender Auslöser einer angewendeten Sicherheitssperre): *entfallen*. Der Operator
  hat am 2026-12-17 entschieden; der angenommene Antrag [CR — Auslöser der Sicherheitssperre im
  Einschränkungsprotokoll](../../cr/CR-ausloeser-der-sicherheitssperre-im-einschraenkungsprotokoll.md) steht ab
  Lastenheft 0.106.0 in
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e). Die Form legt
  Liefer-Punkt 1 a) und d) fest.
- Kein Ausweg bei nicht prüfbarer Angabe zum Auslöser (Review F-3 zur Umsetzung der Operator-Entscheidungen):
  *entfallen*. Der Operator hat am 2026-12-17 entschieden; der angenommene Antrag [CR — Ausweg bei nicht prüfbarem
  Auslöser der
  Sicherheitssperre](../../cr/CR-ausweg-bei-nicht-pruefbarem-ausloeser-der-sicherheitssperre.md) steht ab Lastenheft
  0.108.0 in [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e):
  Ein Schlüsselwechsel macht eine bestehende Angabe nicht unprüfbar, und bei nicht prüfbarer Angabe heben zwei
  Security Officer verschiedener Personen gemeinsam auf, auch durch den Wechsel nach `LEFT` beim fälligen Austritt
  ([LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)). Die Form legen
  Liefer-Punkt 1 a) und d) fest. Die Rückführung nach §4 gilt nicht: Die Zusage ist angenommen.
- Das gemeinsame Aufheben einer Sicherheitssperre bei nicht prüfbarem Auslöser
  ([LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), Lastenheft 0.108.0
  und 0.108.1, mit der wiederholbaren Abweisung aus 0.109.0) baut kein Slice verbindlich (Review A-3 zum Antrag „Ausweg
  bei nicht prüfbarem Auslöser der Sicherheitssperre“, *weiter offen*): Es braucht einen Befehl am
  `IdentityLifecyclePort` und den Zustand einer offenen ersten Zustimmung. Dieser Slice nimmt die Kriterien in Bezug und
  Liefer-Punkt 3, schließt in §1 aber die Wege des Lebenszyklus aus, die am Start nicht in `src/main` liegen, und §3
  nennt weder `open-iam-api` noch den Lebenszyklus-Dienst.
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) baut die Übergänge, nennt
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) aber nicht. Dasselbe gilt
  schon für das abgewiesene Aufheben durch den Auslöser nach dem Restore (Lastenheft 0.106.0). Den Schnitt entscheidet
  der Planner vor dem Start; Liefer-Punkt 1 d) legt die Form unabhängig davon fest.
- Wege der Einschränkungen, die erst
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) und
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) bauen, schreiben ihren Eintrag
  nur, wenn jene Slices den Vertrag aus Liefer-Punkt 2 lesen. Der Planner zieht deren §3 nach, sobald Liefer-Punkt 2 auf
  `main` liegt.
- Die Wiederherstellung kann durch die zusätzlichen Schritte das Recovery Time Objective von
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) verfehlen; das ist ein
  Re-Evaluierungs-Trigger von
  [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md). Die Messung nach
  `SPEC-203` zeigt es.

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
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) geht hier in
Liefer-Punkt 1; `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` und `BEO-ALL/spec-commit-nach-dem-review`
(verkörpert) — deshalb Liefer-Punkt 1 vor dem Code mit Spec-Review; `BEO-ALL/fake-eines-ports-ohne-vertragslauf`
(verkörpert) — Liefer-Punkt 2 fährt den Vertrag gegen Double und Adapter. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.

# Slice slice-344: Auditprüfung und Schlüsselbestand belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-222` Nr. 3 bis 5 (Audit-Kette, Prüfoperation) · `SPEC-193`
(`AUDIT_CHAIN_SIGNING_INTERVAL`) · `SPEC-482` · `SPEC-480` Nr. 6 f) (Abweichung des Ausstellers) · `SPEC-236` Nr. 4, 5
und 7 (Schlüsselbestand und Siegelschlüssel) · `SPEC-244` (Mindestlänge) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-344`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10, neu geschnitten 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Festlegungen zu Prüfoperation, Siegelschlüssel und erfasstem Schlüsselstand, die `blf-security` umsetzt
und die heute kein Fall aus `make test` prüft, haben je einen Unit-Test: `SPEC-222` Nr. 3 bis 5 mit `SPEC-193`,
`SPEC-480` Nr. 6 f) und `SPEC-236` Nr. 4, 5 und 7. Ein Prozentziel ist nicht der Zweck des Slice.

**Ist beim Neuschnitt (2026-12-12, `e05e25732`):** `blf-security` 95,5 % (971 von 1017 Zeilen, Untergrenze 90) im
Bericht von `make coverage-check`. Das Ziel von 80 % aus dem ersten Schnitt ist erreicht: Seit
[slice-393](../done/slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md) und
[slice-402](../done/slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md) fahren
`StoredAuditVerifierTest`, `AuditIssuerKeyRecordTest` und `PseudonymKeyStoreTest` in `make test` von `blf-testing`,
und ihre Messdatei zählt für `blf-security`. Der Gegenstand bleibt trotzdem: Die Messdateien unter `stempel/`, je
Quelldatei mit JaCoCo ausgewertet, zeigen in den sieben Klassen des Gegenstands 19 ungedeckte Zeilen und fehlende Zweige
an Stellen, die eine Festlegung der Spezifikation tragen (§3, Zeilen ohne Fall). Darunter sind ganze Befunde der
Prüfoperation (`CHECKPOINT_OVERDUE`, `CHECKPOINT_NEWEST_MISSING`), die Abweisung eines Signaturintervalls über 24 h, das
Fortfahren unter einer vorhandenen Siegelzeile und der Wechsel der Siegelzeile durch den Abgleich. Diese Stellen prüft
bisher kein Fall aus `make test`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein zweiter Fall zu dem, was vorhandene Fälle, auch die aus slice-393 und slice-402, schon prüfen — §3 nennt
  sie; dieser Slice ergänzt die Zellen, die dort fehlen.
- Kein Fall zur Betreiberbindung, zu `DefaultAuthorizationStep`, `SystemRolesAtDecision` oder `PseudonymEqualityForms`
  — die Betreiberbindung trägt [slice-332](../done/slice-332-betreiberbindung-belegen.md) mit seinem Folge-Slice
  slice-408; die übrigen Klassen liegen außerhalb von Audit und Schlüsselbestand und gehen, wo sie eine Zusage ohne
  Fall tragen, in die Matrix aus slice-342.
- Keine Auditprüfung der Referenzanwendung (`make audit-chain-verify`, Exit des Gates nach `SPEC-222` Nr. 4 g)) —
  die trägt [slice-353](../open/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Keine produktive Anbindung von Rückführung oder Pseudonymisierung — `slice-279`, `slice-280` und `slice-317` aus
  `wave-004-kern` tragen sie; die Fälle hier prüfen die Einheit.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Prüfoperation: `StoredAuditVerifier`, `AuditCheckpointChecks`, `AuditRecordChecks`, `AuditCheckpointSignatures`
      und `AuditIssuerKeyRecord` haben je Zelle dieses Zustandsraums einen Fall oder, wo der Wortlaut das Ergebnis nicht
      festlegt, eine Zeile der Satztabelle mit Träger; Erwartung aus `SPEC-222` Nr. 3 bis 5, `SPEC-193` und `SPEC-480`
      Nr. 6 f): Signaturintervall genau 24 h und eine Einheit darüber; Abstand zweier gültiger Prüfpunkte gleich dem
      Intervall und eine Einheit darüber, je für einen Mandanten in `ACTIVE` und in `DELETED`; `lastKnownSequence`
      fehlt, gleich, größer ohne und größer mit Ausweis nach Nr. 5; Kettenkopf mit passender, abweichender `auditId` und
      abweichendem Hash; Prüfpunkt an, vor und ohne seine Position in der Kette; Prüfpunkt mit unzulässiger Form von
      Hash oder Signaturzeit; Schlüssel, dessen öffentlicher Schlüssel nicht zu seinem `algorithm` passt (`SPEC-207`);
      Prüfpunkt eines anderen Mandanten
      ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)); Datenhaltung
      zwischen zwei Seiten nicht lesbar, für die Prüfung und für `isRecorded`; je Glied des Treffers nach
      `SPEC-480` Nr. 6 f) ein Ereignis, dem allein dieses Glied fehlt. Paare nach der Rangfolge von `SPEC-222`
      Nr. 4 g): Befund und Nichtausführung zugleich, `MANIPULATION` und `NOTICE` zugleich.
- [ ] Siegelschlüssel: `PseudonymSealBinding` und `RecordPseudonymKeyStore` (Siegelzeile) haben je Zelle einen Fall oder
      eine Zeile der Satztabelle mit Träger; Erwartung aus `SPEC-236` Nr. 5 und Nr. 7 a), b) und d) mit
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Zeile fehlt
      oder liegt vor; `activeKeyId(VAULT)` nennt den Schlüssel der Zeile, einen anderen oder ist nicht bestimmbar; der
      genannte Schlüssel trägt keine Marke, je eine von `retiredAt`, `revokedAt`, `compromisedFrom`, `destroyedAt` oder
      einen anderen Zweck, je in der Sicht des Providers und im erfassten Stand, oder die Länge 127 bzw. 128 Bit
      (`SPEC-244`); zweite Erstbindung gegen eine zwischenzeitlich angelegte Zeile; Abgleich auf einen Schlüssel mit
      späterem, gleichem und früherem `validFrom`, auf dieselbe Kennung, auf einen Schlüssel ohne erfassten Stand und
      mit Marke, gegen eine Zeile, die nicht der erwarteten entspricht; die Zeile eines Mandanten aus dem Geltungsraum
      eines anderen.
- [ ] Erfasster Schlüsselstand: `RecordPseudonymKeyStore` (Schlüsselzeilen) hat je Zelle einen Fall oder eine Zeile der
      Satztabelle mit Träger; Erwartung aus `SPEC-236` Nr. 4 b) und c): je Feld (`activatedAt`, `retiredAt`,
      `revokedAt`, `destroyedAt`) Erfassen, Beibehalten und Überschreiben eines erfassten Werts; `compromisedFrom`
      früher, gleich und später; `version` um eins, um null und um zwei; Aktivierung eines Schlüssels mit erfasster
      Marke; Fortschreiben eines `VAULT`-Schlüssels unter ausschließlicher Sperre der Siegelzeile (Nr. 7 d)); ein
      Bestand über mehr als eine Seite.
- [ ] Satztabelle (vor dem ersten Fall in §3): jeder Satz und Teilsatz der Spec-Stellen, die Matrix, Fälle und KDoc
      zitieren, mit seinem Ausgang — Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund. Eine Zelle, deren
      Ergebnis der Wortlaut nicht festlegt (etwa ein Signaturintervall von null oder darunter, oder `CHECKPOINT_OVERDUE`
      nach der Löschung eines Mandanten), bekommt keinen Fall, der das Ist festschreibt, sondern einen Träger in `open/`
      (`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`).
- [ ] Untergrenze: Die Zeilen von `blf-security` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze. Jede
      Zeile, die das Ist über die neue Untergrenze hebt, sichert ein Fall zu
      (`BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung`).
- [ ] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft, und die Stelle trägt die Aussage des KDoc (`BEO-ALL/rang-zeiger-traegt-aussage-nicht`); keine
      Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins, der Schlüssel des Mandanten fest auf einen Wert — und
      mit einem roten Fall beobachtet, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle
      aus Stelle, Mutation und rotem Fall steht in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder
      ist in §7 als Spec-Lücke mit Träger benannt (Lehre aus slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-security/src/test/`,
      `blf/testing/blf-testing/src/test/` (Fälle über den gebundenen Doubles,
      [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
      Nr. 2 b)), `docs/developer/bauen-und-testen.md` (neue Testklassen, `AGENTS.md` §4), `spec/specification.md`
      (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein die Testnähte aus §3.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
      nennt es eine, fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang).
- [ ] Durchstiche: Der Diff reicht über den Core hinaus (`blf/testing/`, `tools/repo/coverage/untergrenzen.txt`); die
      Closure fährt `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` einmal, nacheinander,
      auf dem Stand nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`, nie zugleich mit
      einem anderen Slice; Exit und Commit stehen in §7. Ist einer rot, geht der Slice zurück an den Implementer
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `blf/testing/blf-testing/src/test/` | neu, update | Fälle über `AuditPruefBestand`, `SatzWelt` und den gebundenen Doubles, neben `StoredAuditVerifierTest`, `AuditIssuerKeyRecordTest` und `PseudonymKeyStoreTest` ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b)) |
| `blf/core/blf-security/src/test/` | neu, update | Fälle an internen Klassen ohne Port, wo kein Double nötig ist |
| `docs/developer/bauen-und-testen.md` | update | nennt neue Testklassen von `make test` (`AGENTS.md` §4) |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

Liefer-Punkte sind die drei ersten Zeilen der DoD. Satztabelle, Untergrenze, Erwartungen, Mutationsproben und der Beleg
des reinen Test-Slice sind Pflichten des Ablaufs wie in jedem Modul-Slice der Welle, keine Liefer-Punkte.

**Zeilen ohne Fall beim Neuschnitt** (Messdateien `stempel/*-jdk21.abdeckung` auf `e05e25732`, je Quelldatei mit
JaCoCo ausgewertet; „Zweige“ heißt: die Zeile läuft, mindestens ein Zweig nicht). Die Tabelle ist der Ausgang, nicht die
Grenze: Der Lauf misst beim Start neu.

| Klasse | Zeilen ohne Fall | Zweige ohne Fall | Stelle der Zusage |
|---|---|---|---|
| `StoredAuditVerifier` | 37 (Intervall abgewiesen), 55 f. (Cursor zwischen Seiten entfernt) | 36, 91 (Mandant in `DELETED`) | `SPEC-193`; `SPEC-222` Nr. 4 b), g) |
| `AuditCheckpointChecks` | 64 f. (Prüfpunkt ohne Signaturbytes), 100 (`CHECKPOINT_OVERDUE`), 106 (`CHECKPOINT_NEWEST_MISSING`) | 47, 68, 70, 83 bis 89, 95, 98 f., 105, 117 | `SPEC-222` Nr. 3, Nr. 4 e), f), h), Nr. 5 d) |
| `AuditCheckpointSignatures` | — | 29 (Form der Hashes), 41, 59 bis 62 (Schlüssel passt nicht zum Verfahren), 72 (Form der Zeit) | `SPEC-222` Nr. 4 e), Nr. 6; `SPEC-207` |
| `AuditRecordChecks` | 73 (Kettenkopf versetzt), 91 (Prüfpunkt außer Position), 108 (Hash nicht berechenbar) | 48, 59, 67, 72, 89 f., 93 | `SPEC-222` Nr. 4 b), c), e) |
| `AuditIssuerKeyRecord` | 41, 43 (Cursor zwischen Seiten entfernt) | 26, 61, 63 (Glieder des Treffers) | `SPEC-480` Nr. 6 f) (1) bis (3) |
| `PseudonymSealBinding` | 22 f. (Fortfahren unter vorhandener Zeile), 48 (Provider nicht bestimmbar), 54 (Konflikt der Erstbindung) | 21, 28, 30, 37, 44 bis 46 | `SPEC-236` Nr. 5, Nr. 7 a), b); `SPEC-244` |
| `RecordPseudonymKeyStore` | 95 bis 99 (Wechsel der Siegelzeile) | 26, 29, 48, 62, 66, 77, 85 bis 91, 103 bis 108, 111 | `SPEC-236` Nr. 4 b), c), Nr. 7 d) |

`PseudonymKeyRecord` hat keine Zeile und keinen Zweig ohne Fall; seine Zusagen prüfen die Zellen von Liefer-Punkt 2
und 3 über `canBeActive` und `requiredMac` mit.

- **Überschneidung mit vorhandenen Fällen:** Was `StoredAuditVerifierTest` (Seiten, `HASH_MISMATCH`, `CHAIN_BROKEN`,
  leere Kette, `TENANT_UNKNOWN`, `NOT_INITIALIZED`, leerer Schlüsselbestand, beschädigter Prüfpunkt, Fenster nach
  falschem Prüfpunkt, Restore-Lücke, große Sequenzen, `KEY_COMPROMISED_WINDOW`, Governance-Rohformen),
  `AuditCheckpointSignaturesTest` (feste Signaturen, Long-Darstellung, ungültiger Unicode), `AuditIssuerKeyRecordTest`
  (Vertragsfälle, Nichtinitialisierung, Wiederholung bei `CONFLICT`) und `PseudonymKeyStoreTest` (gebrauchte
  `MAC`-Kennungen, Erstbindung mit Rücknahme, abweichender Provider, abgelöster Siegelschlüssel) prüfen, bekommt keinen
  zweiten Fall. Die Matrix des Laufs nennt je Zelle, ob ein Fall sie schon trägt.
- **Weg für die Befunde der Prüfoperation:** `AuditVerifierContract` (`AVR-SC-02`) prüft `CHECKPOINT_OVERDUE`,
  `CHECKPOINT_NEWEST_MISSING` und den Kopfversatz, läuft in `make test` aber allein gegen `MemoryAuditVerifier`; gegen
  `StoredAuditVerifier` läuft er nur im Durchstich. Bindet der Lauf ihn über `AuditPruefBestand` an
  `StoredAuditVerifier`, zählen diese Fälle ohne zweite Formulierung; sonst schreibt er sie in
  `StoredAuditVerifierTest`. Die Wahl steht im Plan des Laufs vor dem ersten Fall.
- **Matrix der Festlegungen:** [slice-342](../open/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md) liegt in
  `open/`; seine Matrix gibt es noch nicht. Die Zeilen oben stammen aus der Zeilenabdeckung und den Stellen der
  Spezifikation, die die Klassen umsetzen.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Eine Zeile oder ein Zweig ohne Zusage der Spezifikation bekommt keinen Fall; die Satztabelle nennt die Stelle, §7 den
  Träger. Kandidaten: Signaturintervall von null oder darunter (`SPEC-193` nennt allein die Obergrenze), Prüfpunkt ohne
  berechenbare Signaturbytes und Ereignis ohne berechenbaren Hash bei lesbarer Zeile (`SPEC-222` Nr. 4 e) nennt den
  strukturell beschädigten Eintrag, nicht diesen), Ende des Fensters von `CHECKPOINT_OVERDUE` bei einem Mandanten in
  `DELETED`, Form der Abweisung eines Rückschritts im erfassten Stand (Ausnahme oder `false`).
- Stufe aller neuen Fälle: Unit nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1; kein Fall im
  Quellsatz `durchstich`.
- Testnähte: keine erwartet. Die Seitengrenze von 100 Gliedern bzw. Schlüsseln erreichen die Fälle über den Bestand,
  nicht über eine Naht.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Prüfpunkt mit falschem Vorgänger akzeptiert;
  Abstand mit `>=` statt `>` verglichen; `lastKnownSequence` mit `>=` verglichen; Kopf allein über die `auditId`
  geprüft; Prüfpunkt eines anderen Mandanten zugelassen; Siegelzeile ohne Abgleich mit `activeKeyId` fortgeführt; je
  Marke des Schlüssels einzeln weggelassen; Mindestlänge um eins verschoben; Abgleich mit `>=` auf `validFrom`;
  ausschließliche Sperre der Siegelzeile weggelassen; je Glied von `checkProgress` einzeln.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-332](../done/slice-332-betreiberbindung-belegen.md) liegt in `done/`; kein anderer Slice dieser Welle hält
`in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-279, slice-280, slice-317), liegt in
`in-progress/`. slice-342 ist keine Bedingung. Stand 2026-12-12 (`e05e25732`): erfüllt —
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`, slice-328 und slice-332 liegen in
`done/`, in `in-progress/` liegt allein slice-389 aus `wave-012-teststufen`, der `blf-security` nicht ändert, und
slice-279, slice-280 und slice-317 liegen in `open/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, jede Zelle aus §2 hat einen Fall oder steht in der Satztabelle
mit Träger, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger in `open/`, und der Fall prüft
  die Zusage, nicht das Ist.
- Die Satztabelle findet Zellen, deren Ergebnis der Wortlaut nicht festlegt (Kandidaten in §3); jede braucht einen
  Träger, bevor die Closure sie als Ausnahme führt.
- Die Bindung von `AuditVerifierContract` an `StoredAuditVerifier` über `AuditPruefBestand` braucht eine Fixture, die
  der Bestand nicht herstellen kann (etwa Laden des Schlüsselbestands nach `setVerificationKeysLoaded`); dann trägt
  `StoredAuditVerifierTest` die Fälle, und der Plan des Laufs nennt den Grund.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen. Treffer:
`BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung` (offen, 1×) — die neue Untergrenze hängt an zugesicherten Zeilen,
DoD-Punkt Untergrenze; `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (offen, 1×) — Kandidaten in §3,
DoD-Punkt Satztabelle; `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (offen, 7×, wartet auf die Closure der Welle) — KDoc
gegen den Wortlaut; `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (offen, 6×, vor der Schwelle verkörpert) —
Zustandsraum in der DoD, Matrix vor dem ersten Fall; `BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die
Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen rot werden, je Teil einer Bedingung;
`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — drei Liefer-Punkte;
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 9×) — wer eine solche Lücke findet, zählt sie dort;
verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`,
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`.

Alle berührten Sub-Areas GF.

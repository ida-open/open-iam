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
[slice-393](../done/wave-012-teststufen/slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md) und
[slice-402](../done/wave-012-teststufen/slice-402-logik-von-betreiberbindung-siegel-und-katalog-aus-dem-durchstich-ziehen.md) fahren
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
  die trägt [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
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

- [x] Prüfoperation: `StoredAuditVerifier`, `AuditCheckpointChecks`, `AuditRecordChecks`, `AuditCheckpointSignatures`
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
- [x] Siegelschlüssel: `PseudonymSealBinding` und `RecordPseudonymKeyStore` (Siegelzeile) haben je Zelle einen Fall oder
      eine Zeile der Satztabelle mit Träger; Erwartung aus `SPEC-236` Nr. 5 und Nr. 7 a), b) und d) mit
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Zeile fehlt
      oder liegt vor; `activeKeyId(VAULT)` nennt den Schlüssel der Zeile, einen anderen oder ist nicht bestimmbar; der
      genannte Schlüssel trägt keine Marke, je eine von `retiredAt`, `revokedAt`, `compromisedFrom`, `destroyedAt` oder
      einen anderen Zweck, je in der Sicht des Providers und im erfassten Stand, oder die Länge 127 bzw. 128 Bit
      (`SPEC-244`); zweite Erstbindung gegen eine zwischenzeitlich angelegte Zeile; Abgleich auf einen Schlüssel mit
      späterem, gleichem und früherem `validFrom`, auf dieselbe Kennung, auf einen Schlüssel ohne erfassten Stand und
      mit Marke, gegen eine Zeile, die nicht der erwarteten entspricht; die Zeile eines Mandanten aus dem Geltungsraum
      eines anderen.
- [x] Erfasster Schlüsselstand: `RecordPseudonymKeyStore` (Schlüsselzeilen) hat je Zelle einen Fall oder eine Zeile der
      Satztabelle mit Träger; Erwartung aus `SPEC-236` Nr. 4 b) und c): je Feld (`activatedAt`, `retiredAt`,
      `revokedAt`, `destroyedAt`) Erfassen, Beibehalten und Überschreiben eines erfassten Werts; `compromisedFrom`
      früher, gleich und später; `version` um eins, um null und um zwei; Aktivierung eines Schlüssels mit erfasster
      Marke; Fortschreiben eines `VAULT`-Schlüssels unter ausschließlicher Sperre der Siegelzeile (Nr. 7 d)); ein
      Bestand über mehr als eine Seite.
- [x] Satztabelle (vor dem ersten Fall in §3): jeder Satz und Teilsatz der Spec-Stellen, die Matrix, Fälle und KDoc
      zitieren, mit seinem Ausgang — Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund. Eine Zelle, deren
      Ergebnis der Wortlaut nicht festlegt (etwa ein Signaturintervall von null oder darunter, oder `CHECKPOINT_OVERDUE`
      nach der Löschung eines Mandanten), bekommt keinen Fall, der das Ist festschreibt, sondern einen Träger in `open/`
      (`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`).
- [x] Untergrenze: Die Zeilen von `blf-security` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze. Jede
      Zeile, die das Ist über die neue Untergrenze hebt, sichert ein Fall zu
      (`BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung`).
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft, und die Stelle trägt die Aussage des KDoc (`BEO-ALL/rang-zeiger-traegt-aussage-nicht`); keine
      Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins, der Schlüssel des Mandanten fest auf einen Wert — und
      mit einem roten Fall beobachtet, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle
      aus Stelle, Mutation und rotem Fall steht in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder
      ist in §7 als Spec-Lücke mit Träger benannt (Lehre aus slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-security/src/test/`,
      `blf/testing/blf-testing/src/test/` (Fälle über den gebundenen Doubles,
      [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
      Nr. 2 b)), `docs/developer/bauen-und-testen.md` (neue Testklassen, `AGENTS.md` §4), `spec/specification.md`
      (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein die Testnähte aus §3.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
      nennt es eine, fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang).
- [x] E2E: Die Closure fährt die bestehenden E2E-Targets `make e2e-embedded` und `make keycloak-e2e-embedded` einmal,
      nacheinander, auf dem Stand nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`, nie
      zugleich mit einem anderen Slice; Exit und Commit stehen in §7. Ist einer rot, geht der Slice zurück an den
      Implementer ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)). Der Diff ändert keinen
      Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (`src/test/` von `blf-testing`, `untergrenzen.txt`, `docs/`, `spec/`,
      `stempel/`); die Läufe gehen über die Pflicht hinaus.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` | neu, update | Fälle über `AuditPruefBestand`, `SatzWelt` und den gebundenen Doubles, neben `StoredAuditVerifierTest`, `AuditIssuerKeyRecordTest` und `PseudonymKeyStoreTest` ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b)) |
| `blf/core/blf-security/src/test/` | keine Änderung | Stand nach dem Lauf: Jede Zelle der Matrix erreicht ihre Klasse über die gebundenen Doubles in `blf-testing`; kein Fall braucht eine interne Klasse ohne Port |
| [`docs/plan/planning/open/slice-409-…`](../done/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) | neu | Träger der Kandidaten ohne Zusage aus der Satztabelle (E1 bis E18) |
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
- **Matrix der Festlegungen:** [slice-342](../done/slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md)
liegt in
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

### Plan des Laufs (Implementer, 2026-12-12)

**Gelesen wurden:** `SPEC-222` Nr. 2 bis 6, `SPEC-193`, `SPEC-482`, `SPEC-480` Nr. 6 b) bis f), `SPEC-236` Nr. 3 bis 5
und 7, `SPEC-237` Nr. 4, `SPEC-244`, `SPEC-207`, `SPEC-441` Nr. 2 g), `SPEC-445`, `SPEC-537` Nr. 8, `SPEC-539`;
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a),
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b).

**Ist beim Start** (`make test` und `make coverage-check` auf `c56121c15`): `blf-security` 971 von 1017 Zeilen, 763 von
976 Zweigen, Untergrenze 90, Regel 95. Die Zeilen ohne Fall decken sich mit der Tabelle oben.

**Wahl für die Befunde der Prüfoperation:** `AuditPruefBestand` setzt `FixtureAuditVerifier` um, und
`StoredAuditVerifierTest` fährt `AuditVerifierContract` gegen `StoredAuditVerifier`. Die Fixture braucht nichts, was
der Bestand nicht herstellen kann: `setVerificationKeysLoaded` setzt `PruefSchluesselSicht.missing`,
`loseLatestCheckpointAndTail` kürzt Prüfpunkte und Kette und setzt den Kopf zurück. Die Grenzen der Vertragsfälle
(24 h und 1 s) sind nicht die der Matrix; die Grenzzellen bekommen eigene Fälle.

**Doubles:** allein die gebundenen aus den `testFixtures` von `blf-testing` (`MemoryUnitOfWork`, `MemoryRecordStore`,
`MemoryAuditChainStore`, `MemoryTenantRegistry`, `MemoryPseudonymKeys`, `MemoryAuditKeys`). Einen Provider, der einen
Schlüssel mit Marke oder zu kurzer Länge als aktiv nennt, stellt `MemoryPseudonymKeys` mit dem `PseudonymDefect`, der
genau diese Zusage bricht (`ACTIVE_KEY_IGNORES_RETIREMENT`, `…_REVOCATION`, `…_DESTRUCTION`, `…_SIZE`); `SPEC-236` Nr. 5
nennt diesen Provider als Fall. Lese- und Sperrbeobachtung geschieht über Delegation an das gebundene Double, wie die
Sichten von `AuditPruefBestand.store`: Die Sicht reicht jeden Aufruf weiter und hält die Sperrart fest oder wirft an
einer Seitengrenze. Kein eigener Fake eines Ports ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)).
**Nachgezogen nach dem Review (F-2):** Der Prüfport las die Schlüssel über `PruefSchluessel`, einen eigenen
`AuditKeyProvider` aus slice-393. Er ist entfernt, auch aus `KatalogWelt`. Die Schlüssel verwahrt `MemoryAuditKeys`;
`PruefSigner` signiert über dessen `sign`. Der Prüfport liest über `PruefSchluesselSicht`, die an das Double
weiterreicht und allein Fehler einspielt: einen nicht geladenen Bestand (`missing`) und fehlende Schlüssel (`hidden`).
Ein Schlüssel eines anderen Mandanten in der Antwort ist der Defekt `KEYS_IGNORE_SCOPE`, ein `ECDSA_P256`-Schlüssel auf
P-384 der Defekt `KEY_INSTALLATION_WRONG_CURVE` des Doubles; P9 läuft deshalb in der Installationskette.

**Stufe:** alle neuen Fälle Unit nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a), im
Quellsatz `test` von `blf-testing`. **Testnähte:** keine. **Fall → Ziel:** kein Fall entfällt oder zieht um.

**Neue und geänderte Testquellen** (`blf/testing/blf-testing/src/test/kotlin/…/testing/`): `AuditPruefBestand`
(`FixtureAuditVerifier`, konfigurierbares Intervall, Kopf setzen, Glied mit nachgezogenem Hash fälschen),
`StoredAuditVerifierTest` (Vertragsfälle), neu `AuditPruefoperationTest` (Liefer-Punkt 1), `AuditIssuerKeyRecordTest`
(Glieder, Cursor, Grenze der Versuche), neu `PseudonymSiegelTest` (Liefer-Punkt 2), neu `PseudonymSchluesselstandTest`
(Liefer-Punkt 3).

#### Satztabelle

Ausgang: **F** Zelle mit Fall, **V** vorhandener Fall, **K** Kandidat ohne Festlegung mit Träger
[slice-409](../done/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) (E-Nummer), **A** Ausnahme
mit
Grund, **L** Fall auf einer Lesart (unten).

| Stelle | Satz oder Teilsatz | Ausgang |
|---|---|---|
| `SPEC-193` | konfigurierbar bis höchstens 24 h; größerer Wert `AUDIT_CONFIGURATION_INVALID` | F P1, L7 |
| `SPEC-193` | Untergrenze des Intervalls | K E1 |
| `SPEC-222` Nr. 2 a) | `sequence` steigt je Mandant lückenlos ab 1 | V (Seiten, Restore), F P13; `sequence` ≤ 0: K E6 |
| `SPEC-222` Nr. 2 c) | `keyId` nennt einen Schlüssel des Mandanten `tenantId` des Prüfpunkts; nie mit Schlüssel eines anderen | F P10 |
| `SPEC-222` Nr. 2 c) | unzulässige Zeichenkette ergibt beim Prüfen `CHECKPOINT_SIGNATURE_INVALID` | F P8 (`keyId`), L3 (`headHash`, `anchorHash`) |
| `SPEC-222` Nr. 2 c) | Zeiten als RFC 3339 mit neun Nachkommastellen | V (Signaturen); Zeit außerhalb von RFC 3339: K E5 |
| `SPEC-222` Nr. 3, Nr. 4 f) | Prüfpunkt im Abstand des Intervalls; Abstand darüber ist `CHECKPOINT_OVERDUE` | F P3 |
| `SPEC-222` Nr. 3, Nr. 4 b) | `DELETED`: kein Prüfpunkt im Intervall mehr; die Prüfung läuft unverändert | F P3 (Löschung nach beiden Prüfpunkten); Löschung zwischen beiden: K E2 |
| `SPEC-222` Nr. 4 b) | offline gegen die Schlüssel des Mandanten; der Schlüssel eines anderen gilt nicht | V (`CHECKPOINT_KEY_UNKNOWN`) |
| `SPEC-222` Nr. 4 b) | Hashes ab `anchorHash` bis zum Kettenkopf | V; Kopf abweichend: F P6, L1; Kopf auf beschädigtem Glied: K E3 |
| `SPEC-222` Nr. 4 b) | Prüfpunkt mit vorhandenem Kopf gegen `headHash` und Position | V (Hash), F P7 (Position), L2 |
| `SPEC-222` Nr. 4 b) | Kopf durch Aufbewahrung entfernt: nur Signatur und `sequence` | V (Restore-Fall); Kopf fehlt ohne Aufbewahrung, gleiche Position zweier Prüfpunkte: K E4 |
| `SPEC-222` Nr. 4 c) | `unprotectedFromAuditId` | V |
| `SPEC-222` Nr. 4 e) | `CHAIN_BROKEN` bei Entfernung oder Einfügung | V; fremdes Ereignis: F P10, L4 |
| `SPEC-222` Nr. 4 e) | `CHECKPOINT_NEWEST_MISSING`, wenn `lastKnownSequence` größer als die jüngste vorhandene `sequence` ist | F P5 |
| `SPEC-222` Nr. 4 e) | „und kein Ausweis nach Nr. 5 erklärt es“ | V (Restore-Fall, bekannte Sequenz in der Lücke); größer als die jüngste und doch ausgewiesen: A, Nr. 5 d) setzt n = max(r, L) + 1 > L; jüngster Prüfpunkt beschädigt: K E16 |
| `SPEC-222` Nr. 4 e) | strukturell beschädigter Prüfpunkt `CHECKPOINT_SIGNATURE_INVALID` mit seiner `sequence` | V (mit Sprung), F P13 (ohne Sprung) |
| `SPEC-222` Nr. 4 e) | strukturell beschädigtes Ereignis `HASH_MISMATCH` | V; Ereignis ohne berechenbaren Hash bei lesbarer Zeile: K E5 |
| `SPEC-222` Nr. 4 e) | „Die Diagnose enthält die Stelle“ | L6 |
| `SPEC-222` Nr. 4 f) | `CHECKPOINT_OVERDUE` als `NOTICE` | F P3 |
| `SPEC-222` Nr. 4 g) | `OK` ohne Befund; jeder Befund `FINDINGS`, auch allein `NOTICE` | F P3, P12 |
| `SPEC-222` Nr. 4 g) | `NOT_EXECUTED` bei nicht lesbarer Datenhaltung; übrige Felder fehlen, `findings` leer | V (erste Seite), F P11 (zwischen Seiten, Befund davor) |
| `SPEC-222` Nr. 4 h) | Prüfpunkt fremden Schlüssels ist `MANIPULATION` des Mandanten seiner Kette | V, F P10 |
| `SPEC-222` Nr. 5 b), d), Schlusssatz | Ausweis mit demselben Bereich ist `RESTORE_GAP`, sonst `CHECKPOINT_SEQUENCE_GAP` | V; F P14; `from` nach `to`: K E6 |
| `SPEC-222` Nr. 6 a), `SPEC-207` | `algorithm` je Schlüssel `ED25519` oder `ECDSA_P256` | F P9; doppelte `keyId` im Bestand eines Mandanten: K E6 |
| `SPEC-480` Nr. 6 b), f) | Treffer: `SECURITY_POLICY_RELAXED`, `parameter`, `scope = issuer:<issuer>`, `newValue = minBits` | V (`parameter`), F I1 |
| `SPEC-480` Nr. 6 f) (2), (3) | Kette nicht lesbar: `PERSISTENCE_UNAVAILABLE` | V (erste Seite), F I2 |
| `SPEC-445` | mindestens 1, sonst `INSTALLATION_CONFIGURATION_INVALID` | F I3 |
| `SPEC-236` Nr. 3, `SPEC-244` | `bits` unter 128 nie aktiv | F S7 |
| `SPEC-236` Nr. 3 | `keyId` aus `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen | K E11 |
| `SPEC-236` Nr. 4 b) | der Stand wächst allein, je Feld; `compromisedFrom` fehlend oder früher | F K1, K2 |
| `SPEC-236` Nr. 4 b) | mit erfasster Marke nicht mehr als aktiviert | F K4; Aktivierung und Marke in einem Schritt: K E14 |
| `SPEC-236` Nr. 4 c) | Compare-and-Set auf `version`, ein Datensatz je `keyId` | V (veralteter Stand), F K3, L5; Sprung um zwei, Erstanlage ungleich 1: K E12; Wechsel von Zweck oder Kennung: K E14 |
| `SPEC-236` Nr. 5 | `activeKeyId` nicht bestimmbar, auch bei Marke oder zu kurzer Länge in der Provider-Sicht: `PSEUDONYMIZATION_UNAVAILABLE` | F S4, S5, S7; anderer Zweck: K E7 |
| `SPEC-236` Nr. 5 | gebrauchte Schlüssel des Bestands | V (Leser), F K6 (über eine Seite hinaus) |
| `SPEC-236` Nr. 5 | `retiredAt` aus derselben Provider-Sicht wie `activeKeyId` | K E10 |
| `SPEC-236` Nr. 7 a) | Zeile geteilt sperren, unter der Sperre lesen; fortfahren allein mit dem Schlüssel der Zeile ohne erfasste Marke | V (anderer Schlüssel, `retiredAt`), F S2, S6; erfasster anderer Zweck: K E7 |
| `SPEC-236` Nr. 7 b) | Zeile fehlt: anlegen; von zwei gleichzeitigen gelingt eine, die andere wird einmal wiederholt wie bei einem doppelten Suchschlüssel (`SPEC-237` Nr. 4) | V, F S9, L8; Grenze auf eine Wiederholung und `PSEUDONYMIZATION_UNAVAILABLE` danach: K E18 |
| `SPEC-236` Nr. 7 d) | die Zeile ändert allein der Abgleich, ausschließlich gesperrt, auf späteres `validFrom`, ohne erfasste Marke | F S10; Ziel ohne erfassten Stand: K E8; Form der Abweisung: K E9; dieselbe Kennung mit anderem `validFrom`: K E17 |
| `SPEC-236` Nr. 7 d) | Fortschreiben eines `VAULT`-Schlüssels unter ausschließlicher Sperre der Zeile | K E13 |
| `SPEC-441` Nr. 2 g), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Mandant, der nicht zum Geltungsraum passt, ist ein Fehler (`ScopeViolation`) | V (`read`), F S11, K9; Geltungsraum `INSTALLATION`: K E15 |

**Lesarten** (je Fall im KDoc genannt):

- L1: Ein Kettenkopf, der ein anderes als das letzte vorhandene Glied oder dessen Hash anders nennt, ist eine Entfernung
  oder Einfügung am Ende der Kette, also `CHAIN_BROKEN` (`SPEC-222` Nr. 4 b), e)).
- L2: Ein Prüfpunkt vor der Position eines älteren geschützten ist `CHECKPOINT_HEAD_MISMATCH`: Nr. 4 b) prüft die
  Position, und die geschlossene Menge (Nr. 4 d)) führt für die Prüfung des Kopfs allein diesen Code.
- L3: „Eine unzulässige Zeichenkette“ in Nr. 2 c) umfasst `headHash` und `anchorHash` außerhalb von 64 Hexziffern in
  Kleinbuchstaben, die derselbe Absatz zuvor festlegt.
- L4: Ein Ereignis eines anderen Mandanten in der Kette ist eine Einfügung; der Fall hält allein `MANIPULATION` an
  seiner `auditId` fest, nicht den Code.
- L5: Compare-and-Set auf `version` (Nr. 4 c)) verlangt, dass jede Fortschreibung `version` ändert; eine ohne Änderung
  ist abgewiesen.
- L6: Die „Stelle“ eines Befunds an einem Prüfpunkt ist seine `sequence` (Nr. 4 e)).
- L7: Die Konfigurationsprüfung nach `SPEC-193` ist für die Prüfoperation die Konstruktion von `StoredAuditVerifier`.
- L8: Die Bindung beendet den Versuch der unterlegenen Erstbindung (Nr. 7 b)) mit `TransactionFailed` der Art
  `CONFLICT`; die Wiederholung führt der Anwendungsfall aus (`SPEC-441` Nr. 2 d) und e)). Die Wiederholung prüft die
  gefundene Zeile nach Nr. 7 a).

#### Matrix der Stände

Erwartung aus der Stelle; „abgewiesen“ heißt: kein Erfolg (`false` oder Ausnahme, E9), und der gespeicherte Stand
bleibt.

| Zelle | Stand | Erwartung | Stelle | Fall |
|---|---|---|---|---|
| P1 | Intervall 24 h; 24 h + 1 ns | konstruiert; `AUDIT_CONFIGURATION_INVALID` | `SPEC-193`, L7 | neu |
| P3 | Intervall 1 h; Abstand gleich und 1 ns darüber, Mandant `ACTIVE` und `DELETED` (Löschung nach beiden) | `OK`; `FINDINGS` mit genau `CHECKPOINT_OVERDUE` als `NOTICE` | Nr. 3, Nr. 4 b), f), g) | neu |
| P5 | `lastKnownSequence` fehlt, gleich, größer ohne Ausweis | `OK`; `OK`; genau `CHECKPOINT_NEWEST_MISSING` | Nr. 4 e) | fehlt: Vertragsfall `AVR-SC-02`; mit Ausweis: V; neu |
| P6 | Kopf passend, mit abweichender `auditId`, mit abweichendem Hash | `OK`; genau `CHAIN_BROKEN`; genau `CHAIN_BROKEN` | Nr. 4 b), e), L1 | passend: V; neu |
| P7 | Prüfpunkt an, vor seiner Position | `OK`; genau `CHECKPOINT_HEAD_MISMATCH` an seiner `sequence` | Nr. 4 b), L2, L6 | an: V; neu |
| P8 | `keyId` mit einzelnem Surrogat; `headHash`, `anchorHash` in Großbuchstaben | `CHECKPOINT_SIGNATURE_INVALID` an seiner `sequence` | Nr. 2 c), L3, L6 | neu |
| P9 | Installationsschlüssel `ECDSA_P256` mit Schlüsselpaar auf P-384 (Defekt `KEY_INSTALLATION_WRONG_CURVE`), mit ihm signiert; derselbe auf P-256 | `CHECKPOINT_SIGNATURE_INVALID`; `OK` | Nr. 6 a), `SPEC-207` | neu |
| P10 | Prüfpunkt mit `tenantId` B in der Kette von A, mit dem Schlüssel von A signiert; Ereignis von B mit nachgezogenem Hash in der Kette von A | genau ein Befund `MANIPULATION` an der `sequence` bzw. `auditId` | Nr. 2 c), Nr. 4 e), h), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), L4, L6 | neu |
| P11 | Kette über zwei Seiten, auf der ersten ein geändertes Glied; Cursor zwischen den Seiten entfernt bzw. Lesen scheitert dort | `ChainVerification(tenantId, NOT_EXECUTED)` | Nr. 4 g) | neu |
| P12 | `HASH_MISMATCH` und `CHECKPOINT_OVERDUE` zugleich | `FINDINGS` mit beiden, `MANIPULATION` und `NOTICE` | Nr. 4 g) | neu |
| P13 | beschädigter Prüfpunkt ohne Sprung der `sequence` | genau `CHECKPOINT_SIGNATURE_INVALID` | Nr. 4 b), e) | neu |
| P14 | Sprung mit Ausweis falschen Anfangs, falschen Endes; Restore mit L < r | `CHECKPOINT_SEQUENCE_GAP`; `CHECKPOINT_SEQUENCE_GAP`; genau `RESTORE_GAP` | Nr. 5 b), d), Schlusssatz | neu |
| I1 | je Glied des Treffers allein abweichend: `action`, `scope`, `newValue` | `false`; mit allen Gliedern `true` | `SPEC-480` Nr. 6 b), f) | `parameter`: V; neu |
| I2 | Cursor zwischen zwei Seiten entfernt | `PERSISTENCE_UNAVAILABLE` | `SPEC-480` Nr. 6 f) (2), (3) | neu |
| I3 | `maxAttempts` 1 und 0 | konstruiert; `INSTALLATION_CONFIGURATION_INVALID` | `SPEC-445` | neu |
| S2 | Zeile liegt vor, Provider nennt ihren Schlüssel; erfasster Stand fehlt bzw. ohne Marke | liefert die Zeile, gelesen unter geteilter Sperre | Nr. 7 a) | neu |
| S4 | kein aktiver `VAULT`-Schlüssel; Verwahrung nicht erreichbar | `PSEUDONYMIZATION_UNAVAILABLE`, keine Zeile angelegt | Nr. 5 | neu |
| S5 | Provider nennt Schlüssel mit `retiredAt`, `revokedAt`, `compromisedFrom` bzw. `destroyedAt` als aktiv | `PSEUDONYMIZATION_UNAVAILABLE`, keine Zeile | Nr. 5 | neu |
| S6 | erfasster Stand des Schlüssels der Zeile mit `revokedAt`, `compromisedFrom` bzw. `destroyedAt` | `PSEUDONYMIZATION_UNAVAILABLE` | Nr. 7 a) | `retiredAt`: V; neu |
| S7 | Länge 127 (als aktiv genannt) und 128 | `PSEUDONYMIZATION_UNAVAILABLE`; gebunden | Nr. 3, Nr. 5, `SPEC-244` | neu |
| S9 | Erstbindung, während eine andere Transaktion die Zeile angelegt hat, ohne Sperre bzw. bis zum Anlegen fehlend gelesen; Wiederholung mit demselben bzw. einem anderen aktiven Schlüssel | `TransactionFailed` `CONFLICT`, die Zeile der anderen bleibt; Wiederholung bindet sie bzw. `PSEUDONYMIZATION_UNAVAILABLE` | Nr. 7 a), b), L8 | neu |
| S10 | Abgleich auf späteres, gleiches, früheres `validFrom`; auf Schlüssel mit erfasster Marke (je eine der vier); gegen eine Zeile, die nicht der erwarteten entspricht; Bindung danach | ersetzt unter ausschließlicher Sperre; abgewiesen (sieben Zeilen); `false`; die Bindung liest den neuen | Nr. 7 a), d) | neu |
| S11 | Zeile von A aus dem Geltungsraum von B lesen und setzen; B bindet daneben seinen Schlüssel | `ScopeViolation`; jede Zeile bleibt bei ihrem Mandanten | `SPEC-441` Nr. 2 g), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | neu |
| K1 | je Feld `activatedAt`, `retiredAt`, `revokedAt`, `destroyedAt`: erfassen, beibehalten, überschreiben, entfernen | `true`, `true`, abgewiesen, abgewiesen | Nr. 4 b) | neu |
| K2 | `compromisedFrom` erfassen, früher, gleich, später, entfernen | `true`, `true`, `true`, abgewiesen, abgewiesen | Nr. 4 b) | früher: V; neu |
| K3 | `version` um eins, um null | `true`; abgewiesen | Nr. 4 c), L5 | neu |
| K4 | Aktivierung bei erfasster Marke (je eine der vier); Marke an aktiviertem und an nie aktiviertem Schlüssel | abgewiesen; `true`, `true` | Nr. 4 b) | neu |
| K6 | mehr Schlüssel als eine Seite; je `MAC` mit `activatedAt`, `retiredAt`, `revokedAt`, `compromisedFrom`, ohne Zeit, vernichtet, dazu `VAULT` | `readKeys` vollständig; `read` genau die gebrauchten `MAC` (ohne `destroyedAt`, mit `activatedAt`, `retiredAt`, `revokedAt` oder `compromisedFrom`) | Nr. 4, Nr. 5, 5 a) | neu |
| K9 | `readKey`, `readKeys`, `compareAndSetKey` für A im Geltungsraum von B | `ScopeViolation` | `SPEC-441` Nr. 2 g), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | `read`: V; neu |

**Gegen die Liste „benannt statt gebaut“:** Die drei Liefer-Punkte sagen allein Fälle und Satzzeilen zu; Produktivcode,
Durchstiche, Auditprüfung der Referenzanwendung und Betreiberbindung schließt §1 aus, und keine Zelle verlangt sie. Die
Mandantentrennung nach [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
halten P10, S11 und K9; jede andere Boundary- oder Negative-Zusage der Stellen steht in der Satztabelle mit Fall oder
Träger.

**Untergrenze:** größtes Vielfaches von 5 unter dem Ist auf dem Closure-Stand nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7, erwartet 95; die Zeilen
über der Untergrenze tragen die Fälle der Matrix, und die Mutationsproben unten belegen, dass sie zusichern.

#### Mutationsproben (Lauf, 2026-12-12)

Je Mutation ein Lauf von `:blf-testing:test` mit den sechs Klassen `AuditPruefoperationTest`, `StoredAuditVerifierTest`,
`AuditIssuerKeyRecordTest`, `PseudonymSiegelTest`, `PseudonymSchluesselstandTest` und `PseudonymKeyStoreTest` im
Wegwerf-Arbeitsbaum des committeten Stands `7d81f0697`; M18b lief dort mit dem Fall des Folge-Commits (Kopf mit fremder
`auditId`). Die Spalte „rot“ nennt die Zellen der Matrix; „alt“ ist ein Fall, der vor diesem Slice bestand.

| Nr. | Stelle | Mutation | rot |
|---|---|---|---|
| M01 | `StoredAuditVerifier` Konstruktion | `signingInterval > MAX` → `>=` | P1 (und jeder Fall mit 24 h) |
| M02 | `StoredAuditVerifier` Konstruktion | `signingInterval <= ZERO ||` weg | grün: E1 in slice-409 |
| M03 | `StoredAuditVerifier.verify` | Fang von `AuditCursorNotFound` weg | P11 |
| M04 | `StoredAuditVerifier.verify` | Fang von `TransactionFailed` weg | P11, alt |
| M05 | `StoredAuditVerifier` Ergebnis | `findings.isEmpty()` → alle `CHECKPOINT_OVERDUE` | P3, AVR-SC |
| M06 | `StoredAuditVerifier` Seiten | Schleife nach der ersten Seite beendet | P11, alt |
| M07 | `AuditCheckpointChecks.checkOverdue` | `>` → `>=` | P3 |
| M08 | `AuditCheckpointChecks.checkOverdue` | Ende ohne Löschzeit | grün: E2 in slice-409 |
| M09 | `AuditCheckpointChecks.checkNewest` | `>` → `>=` | P5 und weitere |
| M10 | `AuditCheckpointChecks.checkNewest` | `lastKnown > newest + 1` | P5, AVR-SC |
| M11 | `AuditCheckpointChecks.checkSignature` | `checkpoint.tenantId != tenantId` weg | P10 |
| M12 | `AuditCheckpointChecks.checkSignature` | Mandant fest auf `audit-foreign-checkpoint` | P3, P5, P7 bis P9, P12 bis P14 |
| M13 | `AuditCheckpointChecks.check` | Schlüssel ohne Filter auf den Mandanten | alt |
| M14 | `AuditCheckpointChecks.checkSequence` | `fromSequence == previous + 1` → `>=` | P14 |
| M15 | `AuditCheckpointChecks.checkSequence` | `toSequence == sequence - 1` → `<=` | P14 |
| M16 | `AuditCheckpointChecks.checkSequence` | Restore-Zweig `next && toSequence < sequence` weg | P14 |
| M17 | `AuditCheckpointChecks.check` | beschädigter Prüfpunkt immer mit Sprung | P13 |
| M18 | `AuditRecordChecks.finish` | `head.auditId != lastId ||` weg | grün auf `7d81f0697`; Fall ergänzt |
| M18b | wie M18 | wie M18 | P6 (Kopf mit fremder `auditId`) |
| M19 | `AuditRecordChecks.finish` | Hash des Kopfs nicht verglichen | P6 |
| M20 | `AuditRecordChecks.protectedHead` | `current < lastPosition` → `false` | P7 |
| M21 | `AuditRecordChecks.belongsToChain` | Mandant des Ereignisses nicht verglichen | P10 |
| M22 | `AuditCheckpointSignatures.bytes` | Form von `headHash` nicht geprüft | P8 |
| M23 | `AuditCheckpointSignatures.bytes` | Form von `anchorHash` nicht geprüft | P8 |
| M24 | `AuditCheckpointSignatures.ijson` | I-JSON nicht geprüft | P8 |
| M25 | `AuditCheckpointSignatures.matchesAlgorithm` | Kurvenprüfung `true` | P9 |
| M26 | `AuditCheckpointSignatures.matchesAlgorithm` | Glied `curve` weg | grün: äquivalent, siehe unten |
| M26a bis M26c | `AuditCheckpointSignatures.matchesAlgorithm` | Glied `generator`, `order` bzw. `cofactor` einzeln weg | grün: äquivalent, siehe unten |
| M27 | `AuditIssuerKeyRecord` Konstruktion | `maxAttempts < 1` → `< 0` | I3 |
| M28b | `AuditIssuerKeyRecord.isRecorded` | Fang von `AuditCursorNotFound` weg | I2 |
| M29 | `AuditIssuerKeyRecord.matches` | Glied `scope` weg | I1, alt |
| M30 | `AuditIssuerKeyRecord.matches` | Glied `newValue` weg | I1, alt |
| M31b | `AuditIssuerKeyRecord.matches` | Glied `action` → `true` | grün: äquivalent, `AuditEventDraft` lässt `policyChange` allein an `SECURITY_POLICY_RELAXED` zu |
| M32 | `PseudonymSealBinding.acquire` | Zeile ohne Abgleich mit `activeKeyId` fortgeführt | S10, alt |
| M33 | `PseudonymSealBinding.acquire` | Lesen unter `SHARED` → `NONE` | S2 |
| M34 | `PseudonymSealBinding.providerActive` | `bits >= 128` → `>= 127` | S7 |
| M35 | `PseudonymSealBinding.providerActive` | `bits >= 128` → `> 128` | S7 |
| M36 bis M39 | `PseudonymSealBinding.providerActive` | je Marke `retiredAt`, `revokedAt`, `compromisedFrom`, `destroyedAt` einzeln weg | S5 |
| M40 | `PseudonymSealBinding.providerSeal` | erfasste Marke nicht geprüft | S6, alt |
| M41 | `PseudonymSealBinding.acquire` | Erstbindung nie | S2, S4, S6, S7, S9 bis S11 |
| M42 | `RecordPseudonymKeyStore.compareAndSetSeal` | `validFrom >` → `>=` | S10 |
| M43 | `RecordPseudonymKeyStore.compareAndSetSeal` | `next.keyId != expected.keyId` weg | grün: E17 in slice-409 |
| M44 | `RecordPseudonymKeyStore.compareAndSetSeal` | Sperre `EXCLUSIVE` → `NONE` | S10 |
| M45 | `RecordPseudonymKeyStore.compareAndSetSeal` | Abgleich mit `expected` weg | grün: äquivalent, `RecordStore.update` vergleicht den Vorstand |
| M46 | `RecordPseudonymKeyStore.compareAndSetSeal` | erfasste Marke nicht geprüft | S10 |
| M47 | `RecordPseudonymKeyStore.compareAndSetSeal` | Schlüssel ohne erfassten Stand zugelassen | grün: E8 in slice-409 |
| M48, M49 | `checkProgress` | Glied `keyId` bzw. `purpose` weg | grün: E14 in slice-409 |
| M50 | `checkProgress` | `version == old + 1` → `>=` | K3 |
| M51 bis M54 | `checkProgress` | `retains` je `activatedAt`, `retiredAt`, `revokedAt`, `destroyedAt` weg | K1 |
| M55 | `checkProgress` | `compromisedFrom <=` → `<` | K2 |
| M56 | `checkProgress` | Bedingung `compromisedFrom` `true` | K2 |
| M57 | `checkProgress` | Aktivierungsregel weg | K4 |
| M58 | `checkProgress` | Glied `next.canBeActive` weg | K1, K4 |
| M59 | `checkProgress` | Glied `old.activatedAt != null` weg | K4, alt |
| M60 | `RecordPseudonymKeyStore.readKeys` | Schleife nach der ersten Seite beendet | K6 |
| M61 | `requireKeyScope` | Mandant fest auf `key-state` | K9, S2, S4 bis S7, S9 bis S11 |
| M62 | `requireKeyScope` | Prüfung weg | grün: äquivalent, der Satzspeicher weist den fremden Mandanten ab |
| M63 | `compareAndSetKey` | Sperre der Siegelzeile bei `VAULT` weg | grün: E13 in slice-409 |
| M64 | `compareAndSetKey` | `version == 1` beim Anlegen weg | grün: E12 in slice-409 |
| M65 | `PseudonymKeyRecord.canBeActive` | Marke `retiredAt` weg | K4, S10 |

**Mutationsproben nach dem Review** (Wegwerf-Arbeitsbaum von `0c2df71c3`, dieselben Klassen und dazu
`ModellKatalogTest`, die Fälle von `AuditKeyContract` und `AuditViolationTest`):

| Nr. | Stelle | Mutation | rot |
|---|---|---|---|
| R1 | `PseudonymSealBinding.initialize` | Vorprüfung unter `EXCLUSIVE`: `throw conflict()` → `unavailable()` | S9 |
| R2 | `PseudonymSealBinding.initialize` | gescheitertes Anlegen: `throw conflict()` → `unavailable()` | S9 (Zeile bis zum Anlegen fehlend gelesen) |
| R3 | `PseudonymSealBinding.conflict` | beide Stellen `unavailable()` (Mutation des Reviews) | S9 |
| R4 | `PseudonymSealBinding.initialize` | Vorprüfung unter `EXCLUSIVE` weg | S9, allein über die Vorbedingung des Falls (Zahl der fehlend gelesenen Zeilen); im Verhalten äquivalent, `compareAndSetSeal` liest unter `EXCLUSIVE` und weist ab |
| R5 | `PseudonymSealBinding.acquire` | Zeile ohne Abgleich mit `activeKeyId` fortgeführt | S9, S10, alt |
| K6a bis K6d | `PseudonymKeyRecord.requiredMac` | allein `activatedAt`; je `retiredAt`, `revokedAt`, `compromisedFrom` einzeln weg | K6 (K6a, K6d auch alt) |
| K6e, K6f | `PseudonymKeyRecord.requiredMac` | Glied `destroyedAt == null` bzw. `purpose == MAC` weg | K6 (K6e auch alt) |
| M25 | `AuditCheckpointSignatures.matchesAlgorithm` | Kurvenprüfung `true` | P9 über `KEY_INSTALLATION_WRONG_CURVE` |
| M26 bis M26c | `AuditCheckpointSignatures.matchesAlgorithm` | je Glied `curve`, `generator`, `order`, `cofactor` einzeln weg | grün: äquivalent, siehe unten |
| F2a | `StoredAuditVerifier.verifyInSnapshot` | Ausnahme von `keys` nicht als `NOT_EXECUTED` gelesen | AVR-SC, alt (Bestand nicht geladen über `PruefSchluesselSicht.missing`) |
| F2b | `MemoryAuditKeys.keys` (gebundenes Double) | `compromisedFrom` nie genannt | Fenster der Kompromittierung in `StoredAuditVerifierTest`, Vertragsfälle in `AuditViolationTest` |
| F2c | `MemoryAuditKeys.sign` (gebundenes Double) | signiert mit einem fremden Schlüssel | P3, P5, P7, P9, P12 bis P14 und weitere, Vertragsfälle in `AuditViolationTest` |

F2b und F2c belegen, dass die Fälle der Prüfoperation über das gebundene Double laufen: Eine Abweichung des Doubles
färbt sie und die Vertragsfälle des Ports zugleich.

**Äquivalenz von M26 bis M26c:** `verifies` prüft eine Signatur mit dem Anbieter der JDK (`SunEC`), und der
verifiziert ECDSA allein auf den benannten Kurven P-256, P-384 und P-521. Ein öffentlicher Schlüssel mit expliziten
Parametern, die keiner davon gleichen, endet dort mit einer `GeneralSecurityException`, die `verifies` als `false`
liest. P-384 und P-521 weichen von P-256 in Kurve, Erzeuger und Ordnung zugleich ab, der Kofaktor ist bei allen drei 1.
Fällt ein einzelnes Glied weg, weist daher jedes übrige einen Schlüssel auf P-384 oder P-521 ab; erst `matchesAlgorithm`
ganz auf `true` (M25) lässt ihn durch. **Grenze:** Die Äquivalenz hängt am Anbieter der JDK; ein Anbieter, der explizite
Parameter annimmt, machte jedes Glied tragend.

**Stand nach dem Lauf** (`make gates` auf `4188ce13f`, nach der Nacharbeit zum Review; der Lauf auf dem Closure-Stand
steht in §7): `blf-security` 989 von 1017 Zeilen (97,2 %), 835 von 976 Zweigen; Untergrenze in
`SPEC-539` und `untergrenzen.txt` 95, `make coverage-check` ohne Hinweis. Die Hüllen der Integrationseinheiten von
`blf-archive-postgresql`, `blf-persistence-postgresql` und `open-iam-connector-keycloak` nennen
`blf/testing/blf-testing`; `make integration-test` hat ihre Stempel nach den neuen Fällen neu geschrieben. In den
sieben Klassen des Gegenstands bleibt `AuditRecordChecks` Zeile 108 ohne Fall (E5). **Abweichung von der Matrix:** I1
prüft für `action` ein Ereignis anderer Aktion ohne `policyChange`; ein Ereignis mit `policyChange` und anderer Aktion
als `SECURITY_POLICY_RELAXED` lässt `AuditEventDraft` nicht zu (M31b).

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
  die Zusage, nicht das Ist. **Ausgang: entfallen.** Kein Fall zeigte ein Verhalten gegen die Spezifikation; Review und
  Verifikation fanden keinen solchen Befund.
- Die Satztabelle findet Zellen, deren Ergebnis der Wortlaut nicht festlegt (Kandidaten in §3); jede braucht einen
  Träger, bevor die Closure sie als Ausnahme führt. **Ausgang: eingetreten.** E1 bis E18 und die Lesarten L1 bis L8
  trägt [slice-409](../done/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) in `open/`.
- Die Bindung von `AuditVerifierContract` an `StoredAuditVerifier` über `AuditPruefBestand` braucht eine Fixture, die
  der Bestand nicht herstellen kann (etwa Laden des Schlüsselbestands nach `setVerificationKeysLoaded`); dann trägt
  `StoredAuditVerifierTest` die Fälle, und der Plan des Laufs nennt den Grund. **Ausgang: entfallen.**
  `StoredAuditVerifierTest` fährt `AVR-SC-01` bis `-03` über `AuditPruefBestand` gegen `StoredAuditVerifier`; der
  Bestand stellt jede Fixture her, die Nichtausführung über `PruefSchluesselSicht` (Verifikation V-M2).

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

- **Was hat funktioniert:** Vier neue und drei geänderte Testdateien in `blf/testing/blf-testing/src/test/` belegen die
  Prüfoperation (`AuditPruefoperationTest`, `AuditIssuerKeyRecordTest`, `StoredAuditVerifierTest` mit `AVR-SC-01` bis
  `-03` gegen `StoredAuditVerifier`), den Siegelschlüssel (`PseudonymSiegelTest`) und den erfassten Schlüsselstand
  (`PseudonymSchluesselstandTest`) über `SatzWelt`, `AuditPruefBestand` und die gebundenen Doubles, ohne Hauptcode und
  ohne Testnaht. Satztabelle und Matrix standen vor dem ersten Fall; jede Zelle ohne Wortlaut ging als **K** an
  slice-409 statt in einen Fall. `blf-security` liegt bei 97,2 % (989 von 1017 Zeilen, 835 von 976 Zweigen); die
  Untergrenze steigt nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7
  von 90 auf 95, in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie.
- **Was ging anders als geplant:** Das Review fand trotz Matrix drei MEDIUM-Befunde. F-1: Der Teilsatz „die andere wird
  einmal wiederholt“ (`SPEC-236` Nr. 7 b)) hatte keinen Ausgang, eine Mutation an ihm blieb grün. F-2: Die Fälle der
  Prüfoperation liefen über den eigenen Fake `PruefSchluessel` statt über `MemoryAuditKeys`, entgegen der Aussage des
  Plans über die Doubles. F-3: Das KDoc von K6 kürzte den Wortlaut von `SPEC-236` Nr. 5. Die Nacharbeit schloss alle
  drei, die Verifikation bestätigte sie mit eigenen Mutationen (V-M1, V-M2). Die Klassen kehrten in der Verifikation
  nicht wieder; V-1 und V-2 sind Nachzüge.
- **Steering-Loop-Eintrag (geschärfte Regel, im Lerneintrag benannt, nicht verkörpert):** Eine Vorbedingung des Aufbaus
  kann eine Mutation rot färben, die sich im Verhalten nicht unterscheidet. R4 (Vorprüfung unter `EXCLUSIVE` in
  `PseudonymSealBinding.initialize` entfernt) wird allein über `hiddenSealReads == 0` rot, weil `compareAndSetSeal` die
  Zeile selbst unter `EXCLUSIVE` liest und gleich abweist. Eine solche Mutation zählt in der Mutationstabelle als
  äquivalent im Verhalten, mit dem Aufbau als Grund, nicht als roter Beleg der Bedingung; §3 weist R4 so aus. Die
  Finding-Klassen dieses Slice: Tragende Stelle ohne Fall · Fake eines Ports ohne Vertragslauf · Rang-Zeiger trägt die
  Aussage nicht · Mutationstabelle lässt Glieder einer Verknüpfung aus · Lesart im KDoc nicht gekennzeichnet · Zwei
  Ausgänge für einen Teilsatz · Kommentar sagt mehr als der Code.
- **Benannte Spec-Lücken:** E1 bis E18 und die Lesarten L1 bis L8 aus §3, Träger
  [slice-409](../done/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md); dazu
  `AuditRecordChecks`
  Zeile 108 ohne Fall (E5).
- **Gate-Beleg:** `main` (`2281011b0`) in `f2013f12d` gemergt, Konflikt allein in der Historie von
  `spec/specification.md`, beide Seiten erhalten. `make gates` Exit 0 auf `31fa80dc1` (182 s), Test-Stempel in
  `4d55a98c1`. Auf `888596447` `make coverage-check` Exit 0 (22 s): `blf-security` 97,2 % (989/1017), Zweige 835/976,
  Untergrenze 95, ohne Hinweis; 22 Module, keines unter der Untergrenze. Den Lauf auf dem Closure-Stand belegt der
  Nachweis nach dem Move.
- **E2E:** auf `4d55a98c1`, nacheinander, je mit Speicherdeckel 8G und ohne anderen `make`-Lauf:
  `make e2e-embedded` Exit 0, 171 Fälle, 0 rot (239 s); `make keycloak-e2e-embedded` Exit 0, 12 + 1 Fälle, 0 rot
  (121 s). Pflicht waren sie nicht: Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)). Bis zum Closure-Stand ändern sich allein
  `stempel/` und Dokumente unter `docs/`.
- **Integration:** `make stempel-check` nannte nach dem Merge die drei Integrationseinheiten, deren Hülle
  `blf/testing/blf-testing` nennt. `make contract-test` Exit 0 (556 Fälle PASS, 21 s), dann `make integration-test`
  auf `4d55a98c1` Exit 0 (211 s): `blf-archive-postgresql` 6, `blf-persistence-postgresql` 139,
  `open-iam-connector-keycloak` 6 Fälle gelaufen, DDL des Archivs übernommen, der Persistenz als Stichprobe; Stempel in
  `888596447`. Danach `make stempel-check` Exit 0 ohne ungültigen Stempel (28 s).
- **Reiner Test-Slice:** Start ist `c56121c15` auf `main`. Der Merge `f2013f12d` brachte `main` bis `2281011b0` mit;
  der Anteil dieses Slice ist `git diff --stat 2281011b0 HEAD -- . ':!docs' ':!stempel'`: sieben Dateien unter
  `blf/testing/blf-testing/src/test/` (1082 Zeilen hinzu, 77 weg), `spec/specification.md` (`SPEC-539`, eine Zeile der
  Historie) und `tools/repo/coverage/untergrenzen.txt`. Unter `docs/` Plan, slice-409, Review, Verifikation, Register,
  Welle und `docs/developer/bauen-und-testen.md`; unter `stempel/` 18 Dateien. Kein `src/main/`, keine Testnaht,
  `blf/core/blf-security/src/test/` unverändert.
- **Doku-Update:** `docs/developer/bauen-und-testen.md` nennt die neuen Testklassen und seit V-1 `MemoryAuditKeys` im
  Aufbau, ebenso das KDoc von `AuditPruefBestand` (`31fa80dc1`); kein öffentlicher Vertrag berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-344-review.md), F-1 bis F-7, I-1, I-2.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-344-verifikation.md), DoD bis zur Closure
  erfüllt. V-1 in `31fa80dc1`; V-2 im Stand nach dem Lauf in §3 (Zweige 835 von 976, Lauf auf `4188ce13f`) und im
  Gate-Beleg oben; V-3 oben, mit den E2E-Targets statt der abgelösten Durchstiche.
- **Beobachtungs-Register:** `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (F-2;
  [Beleg](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/evidence/slice-344.md); 3×, Schwelle erreicht,
  wartet auf die Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md)) ·
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-3;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-344.md); 8×, wartet auf dieselbe
  Closure) · `BEO-ALL/tragende-stelle-ohne-fall` (F-1;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-344.md); verkörpert). Ohne Beleg:
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — kein Fall schreibt ein Ist fest (Verifikation,
  Lesarten), die Zellen ohne Wortlaut trägt slice-409; `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` — keine Klasse
  des Reviews kehrte in der Verifikation wieder. F-4 bis F-7 sind Klassen ohne Eintrag im Register und bleiben unter
  der Schwelle eines neuen.
- **Risiken aus §6:** eines eingetreten mit Träger slice-409, zwei entfallen, siehe §6.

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

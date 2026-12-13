# Slice slice-332: Betreiberbindung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-357` (Bindung durch den Betreiber) · `SPEC-368` · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-332`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Übernahme der Bindungen von Quellen und Zielen durch den Betreiber in `blf-security` ist mit Unit-Tests zu
`SPEC-357` und jedem Fehlercode nach `SPEC-368` belegt.

**Ist und Ziel:** `blf-security` 29,1 % (296 von 1017 Zeilen, Untergrenze 25) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 368 Zeilen. Ziel: `blf-security` hebt seine Untergrenze nach der
Sperrklinke; 80 % erreicht es mit [slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md).
Gemessen wird
allein `make test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zu Auditprüfung und Schlüsselbestand — die trägt
  [slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md);
  `blf-security` erreicht das Ziel mit ihm.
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

- [x] Übernahme: `AdoptOperatorBindings` hat Fälle zu `SPEC-357` mit jedem Fehlercode nach `SPEC-368`, darunter eine
      Bindung über die Grenze des Mandanten
      ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)).
- [x] Datensätze und Prüfung: `OperatorBindingRecords`, `OperatorBindingValidation` und `OperatorBindingChanges` haben
      Fälle zu `SPEC-357`: gültige Bindung, jede Abweisung, Änderung gegen den Bestand.
- [x] Kodierung: `OperatorBindingCodec` hat Fälle zum Rundweg jedes Felds und zur Abweisung einer unzulässigen Form vor
      dem Vergleich (`AGENTS.md` §3.9).
- [x] Untergrenze: Die Zeilen von `blf-security` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-security/src/test/`,
      `blf/testing/blf-testing/src/test/` (Fälle über den gebundenen Doubles,
      [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
      Nr. 2 b)), `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`,
      dazu allein die Testnähte aus §3.
- [x] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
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
| `blf/core/blf-security/src/test/` | neu | Fälle zu Prüfung und Kodierung (interne Klassen, ohne Port) |
| `blf/testing/blf-testing/src/test/` | neu | Fälle zu Übernahme, Zugang, Belegungen und Restore über den gebundenen Doubles ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b)) |
| `docs/plan/planning/open/` | neu | [slice-408](../in-progress/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md) trägt die Abweichungen und Spec-Lücken E1 bis E10 (unten) |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `AdoptOperatorBindings` (161), `OperatorBindingRecords` (71), `OperatorBindingValidation` (51),
  `OperatorBindingChanges` (45), `OperatorBindingCodec` mit Hilfsfunktionen (40). Die Liste ist der Ausgang, nicht die
  Grenze: §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Durchstiche über `make test`
  hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Codec verliert ein Feld der Bindung; Bindung
  über die Grenze des Mandanten zugelassen; ein Fehlercode durch einen anderen ersetzt; in jeder Prüfung mit mehreren
  Gliedern jedes Glied einzeln.

**Plan des Laufs (2026-12-12, vor dem ersten Fall).**

- Ist beim Start: Messdateien unter `stempel/` auf `67b398d61`, ausgewertet mit JaCoCo je Quelldatei. `blf-security` 914
  von 1017 Zeilen (89,9 %), Regel nach `SPEC-539` 85, geltend 25. Die Planzahl 29,1 % ist überholt: Seit slice-402
  fahren `OperatorBindingAdoptionTest` und die Szenarien `OBP-SC-01` bis `OBP-SC-11` in `make test` von `blf-testing`
  die Übernahme, und ihre Messdatei zählt für `blf-security`. Ungedeckt im Gegenstand: `AdoptOperatorBindings` 40
  Zeilen (Zugang `activeTarget`, `releaseClaims`, `applyRestore`, Zustand des Mandanten, Wiederholung, Fehlschlag der
  Abweisung, Übergabe ohne Wirkung auf einen frischen Mandanten), `OperatorBindingRecords` 23 (Freigabe und Restore der
  Belegungen und Stände, Konfliktzweige), `OperatorBindingChanges` 4, `OperatorBindingValidation` 1,
  `OperatorBindingCodec` 0; dazu fehlende Zweige in allen fünf.
- Überschneidung mit slice-402: Was `OBP-SC-01` bis `OBP-SC-11` und die drei Fälle von `OperatorBindingAdoptionTest`
  prüfen, bekommt keinen zweiten Fall: Form der `bindingId`, Quelle ohne `location`, CSV mit relativem Pfad, Ziel ohne
  `targetId` oder Endpunkt, doppelte `targetId`, `referenceSecretRefs` an einer Quelle oder gleich einer `secretRef`,
  SuccessFactors mit HTTP, großem Host, leerem Port, ohne `companyId`, mit zweitem Segment, Netzquelle ohne Endpunkt
  oder `secretRef`, Belegung über Mandanten (auch die Bindung mit fremder `tenantId`, `OBP-SC-11`, und der Wert eines
  anderen Mandanten, `OBP-SC-05`, beide zu
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), vollständige Liste,
  Entfernen, Ersatz, Kennung ohne Stand, Vergleich jedes Felds, Fehlschlag der Übernahme, unbekanntes Quellprofil,
  Erklärung mit fremder Klasse, `DECLARED`, `CHANGED`, `WITHDRAWN` und die Warnung.
- Ort der Fälle: Prüfung und Kodierung sind interne Klassen ohne Port; ihre Fälle liegen im Test-Task von
  `blf-security`. Übernahme, Zugang, Belegungen und Restore brauchen `UnitOfWork`, `RecordStore`, `TenantRegistry`,
  `CounterStore` und die Kette; nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 b)
  laufen sie im Test-Task von `blf-testing` über `SatzWelt` und die gebundenen Doubles. Eigene Umsetzungen allein für
  Ports ohne Vertragsfälle: `AuditWriter` vor `ChainedAuditWriter` (zählt Aufrufe, spielt `CONFLICT` oder
  `UNAVAILABLE` ein) und `TargetRemovalParticipant`. Die Liste der Pfade in der DoD nennt deshalb auch
  `blf/testing/blf-testing/src/test/`.
- Stufe aller neuen Fälle: Unit nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1; kein Fall im Quellsatz `durchstich`.
- Gelesen wurden `SPEC-357` Nr. 1 bis 7, `SPEC-368`, `SPEC-300` Nr. 3 b) und d), `SPEC-441` Nr. 2 e) und g),
  `SPEC-445`, `SPEC-366` Nr. 3 b) und Nr. 8, `SPEC-506` Nr. 1, `SPEC-095` f).
- Testnähte: keine. Kein Hauptcode ändert sich.

Matrix der Stände aus der DoD, je Zelle Erwartung und Spec-Stelle; jede Zelle bekommt einen Fall. Spalte „Ort“: S ist
`blf-security`, T ist `blf-testing`.

| Zelle | Ort | Stand | Erwartung | Stelle |
|---|---|---|---|---|
| Z1 | T | leere Erstübergabe an einen Mandanten ohne Stand, zweimal | keine Versionszeile, kein Ereignis, `adopted` leer, kein Zugang | `SPEC-357` Nr. 3 Satz 2, Nr. 5 letzter Satz |
| Z2 | T | nach der Übernahme eines Ziels: passende Bindung; andere `targetId`; anderer `adapterType`; unbekannte Kennung; Kennung einer Quellbindung mit `targetId` und Adapter des Ziels; Kennung allein im Mandanten B | die Bindung; sonst je `CONNECTOR_CONFIGURATION_INVALID` | `SPEC-357` Nr. 6, Nr. 2 (Bindung nennt den Adapter) |
| Z3 | T | nach einer Übernahme scheitert die nächste Transaktion (`UNAVAILABLE`); danach dieselbe Liste ohne Fehler | `PERSISTENCE_UNAVAILABLE`, Stand und Kette bleiben, kein Zugang; danach Zugang ohne neues Ereignis | `SPEC-357` Nr. 3 |
| Z4 | T | ungültige Übergabe, deren `REJECTED` nicht erfasst werden kann; danach gültige Übergabe | `PERSISTENCE_UNAVAILABLE`, kein Ereignis, Stand bleibt, kein Zugang; danach Zugang | `SPEC-357` Nr. 2 und 3, `SPEC-441` Nr. 2 e) |
| M1 | T | Mandant unbekannt, `DELETED`, `SUSPENDED`, `DELETION_PENDING`, je mit gültiger und mit ungültiger Liste | `TENANT_UNKNOWN` bzw. `TENANT_SUSPENDED`, kein Ereignis, kein Stand, keine Belegung | `SPEC-300` Nr. 3 b) und d) |
| W1 | T | Budget 3: `CONFLICT` beim Anhängen zweimal; dreimal; Budget 1: einmal | angenommen nach 3 Versuchen; `PERSISTENCE_UNAVAILABLE` nach genau 3 bzw. 1, nichts geschrieben | `SPEC-441` Nr. 2 e) |
| W2 | T | `UNAVAILABLE` beim Anhängen | ein Versuch, `PERSISTENCE_UNAVAILABLE` | `SPEC-441` Nr. 2 e) |
| W3 | T | ungültige Übergabe, Budget 3: `CONFLICT` beim Erfassen zweimal; dreimal | `OPERATOR_BINDING_INVALID` mit einem `REJECTED`; `PERSISTENCE_UNAVAILABLE` ohne Ereignis | `SPEC-357` Nr. 2, `SPEC-441` Nr. 2 e) |
| W4 | T | `targetsNaming` nennt ein Ziel erst nach der Planung | Wiederholung; das Ziel ist entfernt, die Kennung steht bei den entfernten, der Rechtezähler steigt um 1 | `SPEC-357` Nr. 2, Nr. 4 h), `SPEC-441` Nr. 2 e) |
| R1 | T | Entfernen einer Zielbindung; Entfernen einer Quellbindung | Rechtezähler +1; unverändert | `SPEC-357` Nr. 4 h) |
| R2 | T | Endpunkt einer Zielbindung mit Erklärung geändert, Erklärung gleich | `changed` nennt die Bindung, kein Eintrag `singleHolder`, Rechtezähler unverändert | `SPEC-357` Nr. 7 c), `SPEC-366` Nr. 3 b) |
| B1 | T | Löschlauf von A mit drei Belegungen: Grenze 2, 2, 2 in Transaktionen von A und der Installation | 2, 1, 0 freigegeben; danach bindet B jeden Wert | `SPEC-357` Nr. 2 a) |
| B2 | T | `releaseClaims` für A in einer Transaktion von B | `ScopeViolation`, keine Belegung frei | `SPEC-441` Nr. 2 g) |
| B3 | T | Restore nach Übernahmen in A und B | kein Stand, keine Belegung, kein Zugang; B bindet einen Wert von A; die erneute Übergabe von A schreibt ein Ereignis mit allen Kennungen als hinzugefügt und macht den Zugang wirksam | `SPEC-357` Nr. 2 a), Nr. 3, `SPEC-366` Nr. 8 |
| P2 | T | Stand aus 201 Quellbindungen (mehr als zwei Seiten des Satzspeichers): Übernahme, dieselbe Liste umgekehrt, Restore | ganz gelesen, kein zweites Ereignis; danach weder Stand noch Belegung | `SPEC-357` Nr. 3, Nr. 2 a) |
| P1 | T | Instanz ohne Teilnehmer und ohne Zielpfad, Kennung ohne Stand in `removedBindingIds` | keine Wirkung, kein Ereignis | `SPEC-357` Nr. 2 („trifft das auf kein Ziel zu“) |
| V1 | S | `SecretRef` ohne `scope`, ohne `name`, in `secretRefs` und `referenceSecretRefs` | ungültig | `SPEC-357` Nr. 2, `SPEC-095` f) |
| V2 | S | Quellbindung mit `singleHolder` | ungültig | `SPEC-357` Nr. 7 a) |
| V3 | S | `kubernetes`/`User` und `vault`/`entity` mit Begründung aus 1 und 128 Zeichen aller Zeichenarten; `kubernetes`/`entity`, `vault`/`User`, anderer Typ mit `User`, Begründung leer, 129 Zeichen, Leerzeichen, Umlaut | gültig; ungültig | `SPEC-357` Nr. 7 a) |
| V4 | S | SuccessFactors mit Abfrage, Fragment, Benutzerangabe, Port, ohne Host, nicht lesbarer Adresse | ungültig | `SPEC-357` Nr. 2, `SPEC-506` Nr. 1 |
| V5 | S | CSV mit U+0000 im Pfad | ungültig | `SPEC-357` Nr. 2 |
| V6 | S | Zielbindung mit leerem `adapterType` (`""`), mit leerer `targetId` (`""`) | ungültig | `SPEC-357` Nr. 2 |
| V7 | S | Kennung mit unzulässigem Zeichen in `removedBindingIds` | ungültig | `SPEC-357` Nr. 2 |
| V9 | S | einzelnes Surrogat in `location`; derselbe Ort mit einem Paar | ungültig; gültig | `SPEC-357` Nr. 2 a) (kanonisches JSON, Lesart unten) |
| K1 | S | Bindung mit jedem Feld; mit fehlenden und mit leeren optionalen Gruppen | Rundweg gleich, `null` und leere Liste bleiben getrennt | `SPEC-357` Nr. 1 |
| K2 | S | `settings` in anderer Einfügereihenfolge | gleiche Kodierung | `SPEC-357` Nr. 1 (`Map`) und Nr. 3 (Vergleich mit dem Stand) |

- Lesart zu V9: Die Belegung bildet `claim_key` aus dem kanonischen JSON des Werts (`SPEC-357` Nr. 2 a)); RFC 8785
  verlangt gültiges Unicode, ein einzelnes Surrogat hat keine kanonische Form. Die Spezifikation nennt die Abweisung
  nicht für die übrigen Felder der Bindung; V9 prüft deshalb allein `location`, die übrigen Felder stehen als E6 beim
  Träger.
- Klasse „Fall schreibt das Ist fest, wo die Spezifikation schweigt“: Durchgesehen sind alle Zellen von V und K.
  Entfernt sind der Fall zu einem eigenen Quellprofil unter vorbehaltener Kennung (E9), die Felder `technicalAccounts`
  und `settings` in V9 (E6) und die Angabe aus einem Leerzeichen in V6 (E10). Lesarten mit Träger sind V9 (oben, E6),
  V7 und K2: V7 verlangt `OPERATOR_BINDING_INVALID` für eine Kennung unzulässiger Form in `removedBindingIds`,
  `SPEC-357` Nr. 2 sagt zugleich, eine Kennung ohne Stand, die kein Ziel nennt, bleibe ohne Wirkung (E12); K2 verlangt
  die gleiche gespeicherte Form für `settings` in anderer Einfügereihenfolge, Nr. 3 vergleicht nach `bindingId` und
  verlangt sie nicht (E13). Legt slice-408 die Folge anders fest, sind diese Fälle anzupassen; ihr KDoc nennt die
  Lesart als Zusage. Jede übrige Zelle prüft eine Folge, die ihre Spec-Stelle nennt.
- Ausnahmen ohne Fall, Träger ist
  [slice-408](../in-progress/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md):
  - E1 Abweichung: Das Budget der Wiederholung ist ohne Angabe 3, `SPEC-445` nennt 5; die Komposition übergibt keines.
  - E2 Abweichung: Ein Budget unter 1 endet mit `IllegalArgumentException`, `SPEC-445` nennt
    `INSTALLATION_CONFIGURATION_INVALID`.
  - E3 Lücke: Leeres Schema, leerer Host und ein Port außerhalb von 1 bis 65535 eines Endpunkts weist die Prüfung ab;
    `SPEC-357` Nr. 1 nennt allein `port: Int`.
  - E4 Lücke: Wechselt an derselben Kennung Ziel, Adaptertyp oder Klasse der Erklärung, schreibt die Übernahme
    `WITHDRAWN` und `DECLARED`; `SPEC-357` Nr. 7 c) nennt „geänderte“ Erklärungen ohne diese Abgrenzung.
  - E5 Lücke: Ob ein gesperrter Mandant Zugang zu einer Zielbindung erhält; `SPEC-357` Nr. 5 und 6 sagen es nicht.
  - E6 Lücke: Abweisung einer Bindung mit einzelnem Surrogat außerhalb der belegten Werte (Lesart zu V9).
  - E7 Lücke: Übernahme ohne `TargetRemovalParticipant` mit Zielpfad (Kennung ohne Stand, Entfernen einer
    Zielbindung) und eine Quellbindung mit leerer Liste `referenceSecretRefs`: Code bzw. Gültigkeit nicht festgelegt.
  - E8 Lücke: Der Löschlauf weist eine Grenze unter 1 mit `IllegalArgumentException` ab; `SPEC-357` Nr. 2 a) nennt
    keine Grenze.
  - E9 Lücke: Ein eigenes Quellprofil unter `csv`, `successfactors` oder einer Kennung ohne andere Zeichen als
    Leerzeichen (`isBlank`, auch die leere) verweigert die Komposition mit `IllegalArgumentException`; `SPEC-357` Nr. 2
    nennt die Kennungen vorbehalten, aber keine Folge.
  - E10 Lücke: Ein `adapterType` oder eine `targetId` aus Leerzeichen gilt als nicht genannt, ebenso `scope` oder
    `name` einer `SecretRef` aus Leerzeichen (`isNotBlank`); `SPEC-357` Nr. 2 sagt nicht, ob eine solche Angabe
    „nennt“.
  - E11 Lücke: Nennen zwei Kennungen einer Übergabe dasselbe Ziel, meldet `notifyRemoval` es einmal (`distinct()`,
    Mutation D7 des Reviews bleibt grün); `SPEC-357` Nr. 4 sagt nicht, ob je Ziel oder je Kennung entfernt wird.
  - E12 Lücke: Form der Kennungen in `removedBindingIds` gegen „bleibt … ohne Wirkung“ (`SPEC-357` Nr. 2), Lesart V7.
  - E13 Lücke: Gleichheit der gespeicherten Form bei gleichem Wert (`SPEC-357` Nr. 1 und 3), Lesart K2.
- Untergrenze: Die Zeile 49 von `AdoptOperatorBindings` (Default von `sourceProfiles`) trägt keine Zusage der
  Spezifikation; kein Fall prüft sie, und die Untergrenze hängt nicht an ihr. Sie folgt der Regel aus dem Ist ohne diese
  Zeile.
- V6 (leere `targetId`) und P2 kamen nach dem ersten Messlauf hinzu: Die Auswertung je Zeile zeigte den Zweig der
  leeren `targetId` und das Lesen über eine Seite hinaus ohne Fall.
- Ohne Fall, weil unter den Sperren der Übernahme nicht erreichbar: die Konfliktzweige in `OperatorBindingRecords`
  (`delete`, `update`, verschwundene Belegung, Belegung des eigenen Mandanten) und der Vergleich der Version in
  `AdoptOperatorBindings.adopt`; seine Mutation ist äquivalent, weil die Übernahme die Änderungen aus dem exklusiv
  gelesenen Stand neu bildet und ein anderer Modus an der Prüfung des Modus scheitert (W4). Die Mutationstabelle nennt
  sie mit diesem Ausgang.

### Mutationen

Je Mutation ein Lauf von `:blf-security:test` und `:blf-testing:test` mit dem Filter `*OperatorBinding*` (darin auch
`OperatorBindingAdoptionTest` mit den Szenarien `OBP-SC-*`), in einem Wegwerfbaum neben dem Repo auf dem committeten
Stand `fe7bce1f5`, M25 bis M27 erneut auf `eec5651f3`; der Baum ist entfernt. Der Zweig wird nicht rebased und geht
mit `--no-ff` nach `main`, so liegen die genannten Commits auf dem Hauptzweig. Nach der Nacharbeit zum Review liefen
M4, M6, M7, M18, M19 und M24 erneut auf `5c0c2936e`: M4, M6, M7 und M24 rot wie unten, M18 und M19 grün, weil der Fall
zu E9 entfernt ist. Ohne Mutation sind alle 29 Fälle der
vier Klassen grün. V ist `OperatorBindingValidation`, K `OperatorBindingCodec`, A `AdoptOperatorBindings`, R
`OperatorBindingRecords`, C `OperatorBindingChanges`. Genannt ist die Zelle des roten Falls.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| M1, M2 | V `valid` | `scope` bzw. `name` der `SecretRef` nicht geprüft | rot: V1 |
| M3 | V `valid` | `referenceSecretRefs` nicht geprüft | rot: V1 |
| M4 | V `valid` | `canEncode` durch wahr ersetzt | rot: V9 |
| M5 | V `validSource` | Quelle mit `singleHolder` zugelassen | rot: V2 |
| M6, M7 | V `validTarget` | leere `targetId` bzw. leerer `adapterType` zugelassen | rot: V6 |
| M8 | V `validTarget` | Klasse gegen jede zulässige Klasse statt die des Adaptertyps | rot: V3 und `OperatorBindingAdoptionTest` |
| M9, M10, M11 | V `JUSTIFICATION` | 1 bis 129 Zeichen; 0 bis 128 Zeichen; Leerzeichen erlaubt | rot: V3 |
| M12, M13, M14 | V `validSuccessFactors` | Abfrage, Fragment bzw. Gleichheit von Autorität und Host nicht geprüft | rot: V4 (M14 auch `OBP-SC-04`) |
| M15 | V `validSuccessFactors` | nicht lesbare Adresse wirft statt ungültig | rot: V4 |
| M16 | V CSV-Profil | `InvalidPathException` gilt als gültig | rot: V5 |
| M17 | V `check` | Form der Kennungen in `removedBindingIds` nicht geprüft | rot: V7 |
| M18, M19 | V `init` | vorbehaltene Kennung bzw. Leerzeichen als Kennung angenommen | ohne Fall (E9) |
| M20, M21 | K `write` | `workloadIdentity` bzw. `settings` nicht geschrieben | rot: K1 und weitere |
| M22 | K `read` | fehlende `referenceSecretRefs` als leere Liste gelesen | rot: K1, P2, B3 |
| M23 | K `write` | Port des Endpunkts fest 443 | rot: K1 und `OBP-SC-02` |
| M24 | K `write` | `settings` in Einfügereihenfolge als Liste | rot: K2, K1 |
| M25, M26, M27 | A `activeTarget` | `targetId`, `adapterType` bzw. Art der Bindung nicht verglichen | rot: Z2 |
| M28 | A `activeTarget` | Stand der Version 0 gilt | rot: Z1 |
| M29 | A `activeTarget` | erste Prüfung der lokalen Freigabe entfernt | grün, äquivalent unter der Annahme, dass das Lesen des Stands gelingt: dieselbe Prüfung steht danach erneut; scheitert das Lesen, wirft der Aufruf statt `null` zu liefern, der Zugang bleibt verweigert |
| M30 | A `unavailable` | Freigabe bei `PERSISTENCE_UNAVAILABLE` nicht entzogen | rot: Z3, Z4 |
| M31 | A `reject` | Fehler der Erfassung verschluckt | rot: Z4, W3 |
| M32, M33 | A `requireActiveTenant` | `DELETED` als gesperrt; `DELETION_PENDING` als aktiv | rot: M1 |
| M34 | A `applyLocked` | Prüfung des Mandanten vor der Prüfung der Liste entfernt | grün, äquivalent: Übernahme und Abweisung prüfen den Mandanten in ihrer Transaktion erneut, Code und Wirkung gleich |
| M35 | A `retryConflicts` | `>` statt `>=` | rot: W1, W3 |
| M36 | A `retryConflicts` | `UNAVAILABLE` wiederholt | rot: W1, Z3, Z4 |
| M37 | A `adopt` | Prüfung des Modus entfernt | rot: W4 |
| M38 | A `adopt` | Prüfung der Version entfernt | grün, äquivalent (oben) |
| M39 | A `adopt` | Übergabe ohne Wirkung behält die eben angelegte Versionszeile | rot: Z1 |
| M40 | A `mode` | Rechtezähler immer geteilt | rot: W4, R1 |
| M41 | A `releaseClaims` | Prüfung des Geltungsraums entfernt | rot: B2 |
| M42 | R `releaseClaims` | Grenze plus 1 | rot: B1 |
| M43, M44 | A `applyRestore` | Belegungen bzw. Stände nicht entfernt | rot: B3, P2 |
| M45 | A `applyRestore` | lokale Freigaben nicht entzogen | grün, äquivalent unter der Annahme, dass „erneute Übergabe“ (`SPEC-357` Nr. 3) jede Instanz meint: Nach dem Restore hat jeder Stand die Version 0; eine Übergabe an einer anderen Instanz reicht dann für den Zugang in dieser |
| M46 | R `stand` | allein die erste Seite gelesen | rot: P2 |
| M47 | C `advancesRights` | entfernte Ziele zählen nicht | rot: W4, R1 |
| M48 | C `declarationChanges` | gleiche Erklärung schreibt `CHANGED` | rot: R2 |
| M49 | C `removals` | Quellbindung als entferntes Ziel | rot: R1 und `OBP-SC-*` |

Ohne Mutation, weil ohne Fall mit Träger
[slice-408](../in-progress/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md): Budget ohne Angabe und
unter 1
(E1, E2), Form des Endpunkts (E3), Übergang einer Erklärung mit anderem Schlüssel (E4), Zugang im gesperrten Mandanten
(E5), Übernahme ohne Teilnehmer mit Zielpfad (E7), Grenze des Löschlaufs unter 1 (E8), vorbehaltene Profilkennung
(E9, M18 und M19); ohne Mutation, weil unter den Sperren nicht erreichbar: die Konfliktzweige in R. Grün ohne Fall,
Spec-Lücke mit demselben Träger: `notifyRemoval` meldet jedes Ziel einmal (`distinct()`), wenn zwei Kennungen dasselbe
Ziel nennen (E11, D7 des Reviews).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) liegt
in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-331](../done/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) liegt in `done/`;
kein anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert
(slice-279, slice-280, slice-317), liegt in `in-progress/`. slice-342 ist keine Bedingung.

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

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang: entfallen** — `blf-security` 94,9 % (966 von 1017
  Zeilen) aus `make test` auf dem Closure-Stand.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang: eingetreten** — das Budget der Wiederholung weicht von `SPEC-445` ab (E1, E2 in §3); kein
  Fall schreibt das Ist fest, Träger
  [slice-408](../in-progress/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md). Das Modul erreicht das
  Ziel
  trotzdem.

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

- **Was hat funktioniert:** Drei Testdateien belegen Prüfung und Kodierung (`OperatorBindingValidationTest`,
  `OperatorBindingCodecTest` in `blf-security`) sowie Übernahme, Zugang, Wiederholung, Belegungen und Restore
  (`OperatorBindingOperationsTest` in `blf-testing` über `SatzWelt` und die gebundenen Doubles), ohne Hauptcode und ohne
  Testnaht. Unter dem Filter `*OperatorBinding*` laufen 29 Fälle. `blf-security` steigt von 89,9 % beim Start auf
  94,9 % (966 von 1017 Zeilen); die Untergrenze steigt nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 von 25 auf 90, in
  `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie. Vierzehn eigene Mutationen
  der Verifikation über alle fünf Klassen wurden an der Zelle rot, die §3 nennt.
- **Was ging anders als geplant:** Die Planzahl 29,1 % war beim Start überholt: Seit slice-402 fahren
  `OperatorBindingAdoptionTest` und `OBP-SC-01` bis `OBP-SC-11` die Übernahme in `make test`. Das Review fand zwei
  Klassen. F-1: Die zuerst eingetragene Untergrenze 95 hing an einer Zeile ohne Zusicherung (Default
  `sourceProfiles = emptyMap()`), gedeckt allein, weil ein Testhelfer den Parameter wegließ; die Nacharbeit nahm den
  Helfer zurück, die Untergrenze ist 90. F-2: Fälle schrieben das Ist fest, wo `SPEC-357` keine Folge nennt (V8, V9
  außerhalb von `location`); nach der Nacharbeit fand die Verifikation dieselbe Klasse an K2 und V7 (V-1).
- **Steering-Loop-Eintrag (benannte Spec-Lücken):** `SPEC-357` legt für E3 bis E13 in §3 keine Folge fest, darunter
  die drei Lesarten, die Fälle halten: V9 (E6), V7 (E12) und K2 (E13). Träger ist
  [slice-408](../in-progress/slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md); er führt V7, V9 und K2
  als
  Fälle, die mit der Festlegung anzupassen sind (V-1, Weg b): Text, am Code ändert sich nichts). Die beiden
  Finding-Klassen sind neu im Register: `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (F-2, V-1) und
  `BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung` (F-1). Verkörpert ist keine Regel: §1 „Kein Fall, der ein
  Verhalten gegen die Spezifikation festschreibt“ deckt den Verstoß, nicht das Schweigen der Stelle; beide Einträge
  stehen bei 1×.
- **Spec-Lücke aus D7 (V-2):** Mutation D7 (`distinct()` in `notifyRemoval`) bleibt grün. `SPEC-357` Nr. 4 sagt nicht,
  ob ein Ziel, das zwei Kennungen derselben Übergabe nennen, je Ziel oder je Kennung entfernt wird. Lücke E11, Träger
  slice-408.
- **Gate-Beleg:** `make gates` Exit 0 nach dem Merge von `main` (`bfa8af1f8`), Stempel in `7d3a5964d`;
  `coverage-check` meldet `blf-security` 94,9 % gegen Untergrenze 90 ohne Hinweis auf eine höhere Untergrenze,
  `contract-test` 556 Fälle PASS. Den Lauf auf dem Closure-Stand belegt der Nachweis nach dem Move.
- **Durchstiche:** nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf
  `7d3a5964d`, nacheinander: `make durchstich` 181 Fälle (253 s), `make durchstich-keycloak` 12 Fälle (70 s),
  `make durchstich-ganzer-weg` 1 Fall (61 s), je Exit 0. Bis zum Closure-Stand ändern
  sich allein Dokumente unter `docs/` und `stempel/`.
- **Integration (V-6):** `make integration-test` auf `7d3a5964d` Exit 0 (231 s): die drei Einheiten mit
  ungültigem Stempel gelaufen (`blf-archive-postgresql` 6, `blf-persistence-postgresql` 139,
  `open-iam-connector-keycloak` 6 Fälle), DDL des Archivs übernommen, der Persistenz als Stichprobe; Stempel in
  `7c00948ae`. Davor `make contract-test` Exit 0 (556 Fälle, 31 s), danach `make stempel-check` Exit 0 ohne ungültigen
  Stempel (45 s).
- **Reiner Test-Slice:** Start ist `67b398d61` auf `main`. Der Merge `bc34f5d1c` brachte `main` bis `bfa8af1f8` mit;
  der Anteil dieses Slice ist `git diff --stat bfa8af1f8 HEAD -- . ':!docs' ':!stempel'`: drei Testdateien unter
  `blf/core/blf-security/src/test/` und `blf/testing/blf-testing/src/test/` (683 Zeilen hinzu), `spec/specification.md`
  (`SPEC-539`, eine Zeile der Historie) und `tools/repo/coverage/untergrenzen.txt`. Unter `docs/` außer Plan und Reviews
  zusätzlich `docs/developer/bauen-und-testen.md` (V-3): Sie ist die Sensor-Beschreibung von `make test`, die nach
  `AGENTS.md` §4 im selben Commit nachzieht, wenn neue Fälle hinzukommen. Kein `src/main/`, keine Testnaht.
- **Doku-Update:** `docs/developer/bauen-und-testen.md` nennt `OperatorBindingOperationsTest`; kein öffentlicher Vertrag
  berührt.
- **Review:** [Review](../../../reviews/2026-12-12-slice-332-review.md), F-1 bis F-5.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-332-verifikation.md), Merge nicht blockiert. V-1
  nach Weg b) (§3, slice-408), V-2 als E11, V-3 hier, V-4 (29 Fälle) und V-5 (E9 auf `isBlank`, E10 mit `scope` und
  `name` einer `SecretRef`) in §3 und slice-408, V-6 oben. Nachtrag 4 (Merge mit `--no-ff`, kein Rebase) trägt der
  Merge nach `main`.
- **Hinweis für slice-344:** Seine Annahme, `blf-security` liege unter 80 %, gilt nicht mehr; sein §1 trägt einen
  Vermerk, Ziel und DoD schneidet der Planner vor dem Start neu.
- **Beobachtungs-Register:** `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (F-2, V-1;
  [Beleg](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-332.md); neu,
  1×) · `BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung` (F-1;
  [Beleg](../observations/BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung/evidence/slice-332.md); neu, 1×) ·
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (F-2 nach V-1;
  [Beleg](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-332.md); 5×, wartet auf die
  Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md)) · `BEO-ALL/rang-zeiger-traegt-aussage-nicht`
  (KDoc von K2 und V7, V-1;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-332.md); 7×, wartet auf dieselbe
  Closure) · `BEO-ALL/tragende-stelle-ohne-fall` (D7, F-5, V-2;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-332.md); verkörpert).
- **Risiken aus §6:** eines entfallen (80 %), eines eingetreten mit Träger slice-408, siehe §6.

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.

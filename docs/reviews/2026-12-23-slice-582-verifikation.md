# Review-Report: slice-582 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-582` @ `9a53af7a8` (nicht auf `main`), verglichen mit der Merge-Basis zu `main`
(`cccec450f` ist enthalten). Der Code steht auf `b60d9018c`; danach kamen Stempel und Pläne. Die Pläne anderer Slices
im Diff sind nur als Träger gelesen.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-582 (§1 bis §3, §6), Code-Review vom selben Tag (Stand `7a54c7864`)
- Lauf- und Mutationsprotokolle des Implementers
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 ·
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
- SPEC-004 j), SPEC-386 Nr. 3, 5, 8 und 9 a), SPEC-388 Nr. 1, SPEC-402 Nr. 7 bis 9, SPEC-399

**Verdikt:** Die Prüfung gegen jede Identität und der Vermerk halten, ein Weg zu einem ungeprüften Recht fand sich
nicht. Vor der Closure zu beheben sind V-1 (Code) und V-2 (DoD-Zeile). Die Läufe mit Docker stehen aus.

---

## DoD-Punkte

*Ausstehend* heißt: Der Beleg fehlt noch, weil Läufe mit Docker nicht möglich waren, oder der Punkt gehört an die
Closure. Die drei Liefer-Punkte sind sicherheitskritisch: Ein ungeprüfter Wert kann nach einem Restore jemandem ein
Recht geben. Sie brauchen deshalb rote Mutationen.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Prüfung gegen jede Identität | bestätigt | Code gegen SPEC-386 Nr. 3 und 5 gelesen; P1 bis P18 laut Protokoll rot unter ihrer Mutation; eigene Mutation M4 rot; eigener Lauf der Tests von `blf-engine`, `blf-policy`, `blf-testing` grün. `RCG-CT-01` (f) am Guard: siehe „Einengungen“ |
| Vermerk mit `jobs`, beide Adapter, Weg für vorhandene Vermerke | teils bestätigt, Rest ausstehend | Double und Engine: W- und V-Zellen rot unter Mutation, eigener Lauf grün. V9, V10 und das Target `make recalculation-block-upgrade` laut Protokoll grün. Die ganze Integrationseinheit der Persistenz ist auf dem Stand nach F-2 und F-4 nicht grün gelaufen. V-1 betrifft dasselbe Rückschreiben |
| Nachweis: B bis F in `make e2e-embedded`, Restore mit und ohne Gewinn | ausstehend | E1 bis E4 und E6 grün im Lauf vom 2026-12-23 00:30, also vor F-2; Mutationen rot. Der volle Lauf auf dem Endstand fehlt. Wortlaut: V-2 |
| Satztabelle, jede Zelle unter ihrer Mutation rot | bestätigt bis auf V-1 | Protokolle zu P1–P18, W1–W13, V1–V7, V9, V10, E1–E4, E6; V8 durch den Defekt `ERASE_COUNTS_BLOCK_JOBS`. Der Satz zum Berechnungsstand hat an der Grenze keine Zelle |
| `make e2e-embedded` einmal vor dem Review | bestätigt | Protokoll `BUILD SUCCESSFUL`, nach Zeitstempel auf `ecff04c7e`; nach `d3adf9aea` lief die betroffene Klasse erneut. §7 nennt Exit und Commit noch nicht |
| `@spec` und Matrix | teils bestätigt, Matrix ausstehend | Die neuen Fälle tragen `@spec`; `make spec-abdeckung` lief vor W10 bis W12 und V10 |
| `make stempel-check` ohne Integrations- oder Generator-Einheit | nicht bestätigt, ausstehend | eigener Lauf nennt **drei** Einheiten: Archiv, Persistenz, Keycloak-Connector; siehe V-3 |
| E2E bei Auslöser | ausstehend | Auslöser liegt vor (Schema und Quellen der Referenzanwendung); `e2e-embedded` und `keycloak-e2e-embedded` sind geschuldet |
| `make gates` | ausstehend | Exit 0 auf `5bf8672f0`; nach V-1 und den Stempeln neu zu fahren |
| Review | bestätigt, mit Rest | Bericht liegt vor, F-1 und F-3 haben Träger. F-2 und F-4 entstanden danach; ihr Code ist hier geprüft |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | §6 und §7 |

## F-2 am Code

**Stimmt der Umfang?** Ja. SPEC-386 Nr. 9 a) macht allein „das Attribut“ unbestimmt, SPEC-004 j) nimmt nur ein nach dem
Vorrang ausgelassenes und ein durch einen Vermerk zurückgehaltenes Ergebnis aus. `RecalculationRightCheck.decision`
setzt genau die gehaltenen und, nach einer Abweisung, die gemeinsam geprüften Attribute auf unbestimmt. Jedes andere
erhält sein Ergebnis und seine eigene Urhebermenge.

**Kann so mittelbar ein Recht entstehen?** Nein, kein Weg gefunden:

- Liest ein rechterelevantes Attribut ein anderes berechnetes, auch über mehrere Stufen, gilt dieses selbst als
  rechterelevant und wird mit abgewiesen (W12, eigene Mutation M3 rot).
- Ein geschriebenes Attribut beruht auf dem gespeicherten Stand, nie auf dem abgewiesenen Wert (W11).
- Liest ein anderes Objekt den geschriebenen Wert, prüft dessen Auftrag erneut; das Ereignis trägt `unknown` weiter.
- Ziele nach SPEC-404 sind in §1 ausgenommen und liegen bei slice-523.

## Prüfpunkt W11

**Ja, ein Folgeauftrag rechnet `note` neu.** Das Setzen von `UndeterminedValue` ist eine Änderung mit neuer Version;
`RecalculationScheduler.schedule` legt im selben Commit den Auftrag an. Probe ohne Datenbank, `note` liest `calc`:

| Schritt | Abweisung | Grenze |
|---|---|---|
| nach der Berechnung | `calc` unbestimmt, `note` auf dem alten Wert | gleich, Auftrag wartet auf Wiederholung |
| nach dem Folgeauftrag | `calc` und `note` unbestimmt | gleich |
| danach | kein fälliger Auftrag, keine Schleife | gleich |
| `calc` kehrt zum Ausgangswert zurück | Vermerk endet, ein weiterer Folgeauftrag setzt `note` wieder | gleich |

Das Risiko in §6 kann als **entfallen** schließen. Eine Zelle dafür gibt es nicht; sie gehört mit V-1 in dieselbe
Testklasse.

## V10

Bestätigt am Code und am Protokoll. Der Übergang nimmt die Tabelle ausschließlich, prüft erst danach, ob die Spalte
fehlt, und schreibt das DDL in derselben Transaktion. Der Fall wartet, bis beide Übergänge am Schreiber hängen, und
erwartet genau eine Einrichtung und den unveränderten Vermerk. Ohne Sperre, ohne Warten und ohne Vergleich wird er rot.
Der Lauf der ganzen Einheit steht aus. Das Risiko zum Upgrade in §6 kann danach als entfallen schließen.

## Einengungen der DoD und Fitness Functions

- **`RCG-CT-01` (f), slice-530:** sauber ausgewiesen. Der Träger nennt Guard, Fall (f), `checked`, `exemptAt` und die
  Zellen G1 bis G7 und nimmt die Ausnahme aus slice-582 zurück. Der Guard ist bis dahin strenger als verlangt.
- **E5, slice-618:** Der Träger trägt es wirklich, mit E2E-Zellen und als Startbedingung von slice-509. In der DoD-Zeile
  steht es aber nicht: V-2.
- **[ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md):** `POL-E2E-047`
  ist in der Stufe E gefordert. Die Zellen B, D, E und F laufen dort, nicht nur in einer tieferen Stufe. Das
  Neuschreiben trägt
  slice-618, das Bestätigen slice-583, das ganze Szenario slice-509. Die übrigen Fälle der Fitness Function gehören zu
  Quellmenge und Tilgung, nicht zu diesem Slice.
- **[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md):** Sie nennt `authz-e2e-*`; diese Targets gibt es
  noch nicht. Der Slice sagt keinen ihrer Fälle zu.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Endet die Prüfung an der Grenze, schreibt die Berechnung seit F-2 die übrigen Attribute, hält aber für keines den Berechnungsstand fest. Ein Auftrag mit älterem Paketstand überschreibt den neueren Wert danach. | SPEC-004 j), „Vorrang beim Rückschreiben“ | `blf-engine` `RecalculationRunner.kt` · „if (decision?.reason != ErrorCode.POLICY_LIMIT_EXCEEDED) recordStand“ | ja — Probe unten | Nebenwirkung einer Abweisung auf unbeteiligte Werte |
| V-2 | MEDIUM | Der dritte Liefer-Punkt sagt „die Zellen B bis F aus `POL-E2E-047`“ ohne Einschränkung zu. Zu diesen Zellen gehört, dass die Werte nach dem Neuschreiben wieder bestimmt werden (E5); das ist nicht gebaut. §3 und §6 sagen es, die DoD nicht. | SPEC-399, slice-582 §2 und §3 | slice-582 §2, „Nachweis“ | ja — Lesen | DoD-Zeile sagt zu, was der Plan als nicht gebaut führt |
| V-3 | LOW | In der Liste der ausstehenden Läufe fehlt die Einheit des Archivs. Auch ihr Stempel ist ungültig. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) | `stempel/integration-blf-archive-postgresql-jdk21` | ja — `make stempel-check` | Liste ausstehender Läufe unvollständig |
| V-4 | LOW | Ist ein Attribut mit Vermerk nicht mehr rechterelevant, etwa nach einem Modellwechsel, schreibt die nächste Berechnung seinen neuen Wert, und der Vermerk bleibt daneben stehen. Der Ablauf bestand schon an der Merge-Basis. Ob das Attribut später ungeprüft wieder rechterelevant werden kann, ist nicht untersucht. | SPEC-386 Nr. 9 a) (2) | `blf-engine` `RecalculationRunner.kt` · „writeWithoutGuard“ | ja — Probe | Vermerk hält nur bei rechterelevantem Ergebnis |
| V-5 | INFO | Weist die gemeinsame Prüfung ab, nimmt das Ereignis auch die Urheber der anderen Vermerke auf. Kein Fall hält das: Die Mutation M1 bleibt grün. | SPEC-386 Nr. 8 d) | `blf-engine` `RecalculationRightCheck.kt` · „val holding = if (freeRejected) blocks else retained“ | ja — M1 | Verhalten ohne haltenden Fall |

### V-1: Fehlerfall und Korrektur

`calc` ist rechterelevant, `note` nicht. Das Paket wechselt von Stand 1 auf Stand 2, der `note` anders berechnet. Für
das Objekt sind zwei Aufträge offen, einer je Stand, und die Prüfung überschreitet ihre Grenze.

| Ablauf in der Probe | heute | mit der Korrektur |
|---|---|---|
| Auftrag zu Stand 2 | `note` neu, kein Berechnungsstand | `note` neu, Stand festgehalten |
| danach Auftrag zu Stand 1 | `note` fällt auf den alten Wert zurück, Auftrag wartet | Ergebnis ausgelassen, Auftrag `COMPLETED` |
| drei weitere Wiederholungen beider | `note` springt jedes Mal, von 3 auf 9 Versionen | `note` bleibt, 2 Versionen |

Solange die Grenze überschritten ist, wechselt der Wert bei jeder Wiederholung und erzeugt jedes Mal Version und
Folgeaufträge. Ein Recht entsteht dadurch nicht. An der Merge-Basis blieb `note` in diesem Fall unverändert; der
fehlende Berechnungsstand für `calc` ist dagegen Altbestand.

Die Korrektur ist, den Berechnungsstand auch an der Grenze festzuhalten, also die Bedingung zu streichen. In der
Wegwerfkopie blieben damit alle Tests von `blf-engine`, `blf-policy` und `blf-testing` grün. Das zeigt zugleich, dass
kein Fall den Satz hält: Es braucht eine neue Zelle mit beiden Paketständen an der Grenze. SPEC-004 j) verlangt das
Festhalten ausdrücklich, eine Entscheidung ist nicht nötig.

### V-2: Klasse vollständig

Es ist dieselbe Klasse wie F-1, deshalb ist jede DoD-Zeile gegen §1 und §3 gelesen. Betroffen ist allein diese. Zum
ersten Liefer-Punkt ein Hinweis ohne Änderungsbedarf: Fall (j) erreicht der Vertragslauf am Guard nicht, weil er an (f)
abbricht; `UnknownCausesGuardTest` belegt ihn. Vorschlag für die Zeile:

> Die Zellen B bis F aus `POL-E2E-047` laufen in `make e2e-embedded` bis zum unbestimmten Wert; das Bestimmen nach dem
> Neuschreiben aller Eingaben (E5) trägt slice-618.

## Eigene Läufe

Wegwerfkopie von `9a53af7a8`, ohne Docker, danach entfernt.

| Lauf | Ergebnis |
|---|---|
| Tests von `blf-engine`, `blf-policy`, `blf-testing` | grün |
| M1: Ereignis ohne die Urheber der anderen Vermerke | **grün**, V-5 |
| M2: Berechnungsstand auch an der Grenze | **grün**, V-1 |
| M3: nur ein Teil der gemeinsam abgewiesenen Attribute unbestimmt | rot |
| M4: `unknown` nicht an den Guard gegeben | rot |
| Proben zu W11, V-1 (mit und ohne Korrektur) und V-4 | wie oben |

Der rote Lauf der Persistenz-Integration um 02:09 fällt mit der vollen Platte zusammen: Die Fälle scheitern quer durch
unbeteiligte Bereiche mit `PSQLException`. Als Beleg zählt er in keine Richtung.

## Restrisiken in §6

Die Risiken zu slice-618, slice-619 und slice-620 sind richtig benannt und haben Träger. Offen sind die Ausgänge zu W11
und zum Upgrade (Vorschlag jeweils oben) und zu slice-568. V-4 fehlt dort und braucht einen Träger. Der Hinweis auf
slice-621 fehlt ebenfalls: Zwischen Aktivierung und Neuberechnung können Urheber ungezählt bleiben. Das ist keine
Lücke in der DoD dieses Slice, aber ein Rest desselben Schutzes.

## Plan gegen Diff

Jede geänderte Datei steht in der Tabelle in §3, die Aufrufstellen des Vermerks dort als Gruppe, und kein Ausschluss
aus §1 ist mitgebaut. W10 bis W12 und V10 stehen im Plan. Der Plan nennt slice-566 an einer Stelle noch unter
`in-progress/`; das zieht das Verschieben nach.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Closure-blockierend:** V-1 und V-2, dazu die ausstehenden Läufe.

**Vor der Closure, in dieser Reihenfolge:**

1. V-1 beheben, mit neuer Zelle; dabei den Folgeauftrag zu W11 als Fall aufnehmen.
2. V-2: DoD-Zeile ergänzen. V-4: Träger benennen. V-5 an slice-619 geben.
3. `make test`, danach `make integration-test` mit allen drei Einheiten, Stempel committen.
4. `make spec-abdeckung`, `make e2e-embedded`, `make keycloak-e2e-embedded` auf dem Stand für `main`, danach
   `make gates`.
5. §6 und §7: Ausgänge der Risiken, Exit und Commit je Lauf, Lerneintrag, Register.

**Übergabe:** V-1 geht an den Implementer, V-2 und V-4 an den Planner. Nach V-1 genügt eine Nachschau auf diese Änderung
und die ausstehenden Läufe.

---

## Nachschau zu V-1 — 2026-12-23

**Gegenstand:** `7d19eaa8f..3222ad248`. Gelesen über `git show` und `git diff`, dazu die Protokolle des Implementers.
Kein eigener Lauf. Die Läufe mit Docker gehören nicht dazu.

**Ergebnis:** V-1 ist geschlossen. Zwei Hinweise, keiner blockiert.

| Frage | Ergebnis |
|---|---|
| Berechnungsstand an der Grenze | `recordStand` läuft ohne Bedingung vor `writeCompared`, in derselben Transaktion wie Werte, Vermerk und Auftrag. Scheitert der Vergleich der Lease, entfällt alles |
| Wiederholung | unverändert `RETRY` ohne gezählten Versuch. Vorrang und Ablage lassen dieselbe Folge erneut zu (SPEC-441 h)), der Auftrag rechnet also wieder |
| Unterdrücktes Ergebnis des geprüften Attributs | nein. Ausgelassen wird allein das Ergebnis eines älteren Stands. Der Auftrag des neueren bleibt fällig, und der Vermerk hält `calc` bis dahin unbestimmt |
| Auftrag des älteren Stands | endet `COMPLETED` und verlässt die offenen Einträge, wie SPEC-004 j) es bei ausgelassenen Ergebnissen verlangt. Bei geschriebenem und abgewiesenem Ergebnis galt das schon vorher |

**Zurückgehaltene Ergebnisse:** Mit SPEC-004 j) verträglich. Der Satz „schreiben keinen Stand“ steht im Absatz zu
Urhebermengen und `StandCauseStore.unite`, meint also den Urheberstand. Für den Berechnungsstand nennt j) den
gesicherten
und den unbestimmt gesetzten Wert; das zurückgehaltene Ergebnis nennt es nicht ausdrücklich. Der Vorrang verlangt das
Festhalten der Sache nach: Er fragt nach einer festgeschriebenen Berechnung mit höherer Folge. Ohne Eintrag beendete ein
Auftrag des älteren Stands den Vermerk mit einem überholten Ergebnis (Mutation W13b). Beim Abschluss mit `COMPLETED`
verhielt sich der Code schon vor dem Slice so.

**Fälle:** W13 bis W15 halten, was ihre Zellen sagen. Alle Mutationen sind rot; W14b und W15 waren es erst nach der
Schärfung in `f1757baeb`. `make gates` endete auf `3222ad248` mit Exit 0; die Stempel der drei Integrationseinheiten
sind weiter ungültig.

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-6 | INFO | W13 wiederholt den Auftrag des neueren Stands, prüft aber dessen Ausgang nicht. Dass er an der Grenze `RETRY` bleibt, belegt dort kein Vergleich. Ein `assertEquals(outcome, …)` in der Schleife genügt. | `RecalculationBlockJobsTest` · „ein Auftrag des aelteren Stands ueberschreibt“ |
| V-7 | INFO | Der Kommentar „Jeder Ausgang mit Commit“ ist zu weit: Auch die Wiederholung nach `POLICY_UNAVAILABLE` schreibt den Auftrag fest, ohne Berechnungsstand (so W14). Treffend: „Jeder Ausgang, der Werte schreibt, bestätigt oder zurückhält“. | `RecalculationRunner.recordStand` |

Zur Spezifikation: Ein Halbsatz in SPEC-004 j) zum zurückgehaltenen Ergebnis würde die Lesart festhalten. Er passt in
den Entwurf, den der Architect zu slice-621 vorbereitet.

Die Antwort zu W11 ist mit W15 belegt; das Risiko in §6 kann als entfallen schließen.

## Abschlussprüfung — 2026-12-23

**Gegenstand:** `80c8660a5`. Danach kommt `main` mit slice-566 in den Zweig; die Läufe sind dort zu wiederholen.

**Ergebnis:** Auf diesem Stand sind alle Liefer-Punkte belegt und alle Befunde V-1 bis V-7 erledigt oder bei einem
Träger. Zu schließen ist der Slice erst nach dem Einarbeiten von `main` und dem Rest unten.

### Befunde

| ID | Stand |
|---|---|
| V-2 | erledigt: Der dritte Liefer-Punkt grenzt E5 und die offene Anfrage aus F mit Träger ab |
| V-3 | erledigt: alle drei Integrationseinheiten gelaufen, Stempel gültig |
| V-4 | Träger slice-622, in DoD, Satztabelle und §6 genannt |
| V-5 | Träger slice-619, Zelle E7 |
| V-6 | erledigt: W13 prüft jetzt den Ausgang der Wiederholung |
| V-7 | erledigt: Der Kommentar nennt Schreiben, Bestätigen und Zurückhalten und nimmt `POLICY_UNAVAILABLE` aus |

Der Nachtrag der DoD-Zeilen sagt nichts zu, was nicht gebaut ist. Träger von E5 ist nach dem Neuschnitt slice-628; der
Plan nennt noch slice-618.

### Läufe

Gelesen sind die Protokolle und die Testberichte im Arbeitsbaum. Den Commit nennt nur der Gate-Nachweis; bei den
übrigen Läufen folgt er aus Skript und Zeitstempeln.

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test` | `60fcf5e8a` | erfolgreich; `blf-engine`, `blf-policy` und `blf-testing` ohne übersprungenen Fall |
| `make contract-test` | `60fcf5e8a` | 598 PASS, 0 FAIL |
| `make solid-check` | `60fcf5e8a` | 0 FAIL |
| `make integration-test` | `734ded20e` | 5 Einheiten PASS: drei Integrationseinheiten gelaufen (8, 176 und 10 Fälle, keiner übersprungen), DDL des Archivs als Stichprobe, DDL der Persistenz aus dem Stempel übernommen |
| `make spec-abdeckung` | `778561ae8` | 0 Befunde, Matrix committet |
| `make e2e-embedded` | `80c8660a5` | 217 Fälle, keiner übersprungen oder rot, darunter die vier Fälle zum Restore mit unbekannten Urhebern |
| `make keycloak-e2e-embedded` | `80c8660a5` | 14 Fälle und der ganze Weg mit 1 Fall, keiner übersprungen oder rot |
| `make gates` | `80c8660a5` | Exit 0, der Gate-Nachweis nennt den Commit; `stempel-check` nennt keine Einheit mehr |

### Liefer-Punkte

| Punkt | Stand | Beleg |
|---|---|---|
| Prüfung gegen jede Identität | bestätigt | wie oben; `RCG-CT-01` (f) am Guard bei slice-530 |
| Vermerk mit `jobs` | bestätigt | W- und V-Zellen im Double, die Persistenz-Einheit mit V9 und V10 gegen PostgreSQL |
| Nachweis B bis F und Restore | bestätigt | voller Lauf von `make e2e-embedded` nach allen Codeänderungen |

### Hält ein Vermerk nach einem Wechsel des Paketstands länger als nötig?

**Am heutigen Code nach Lesung nein.** Der Ablauf aus der Prüfung des Spezifikationsentwurfs setzt eine wartende Aufgabe
des Vermerks und neu geschriebene Eingaben voraus. Beides gibt es nicht: Kein Hauptquelltext setzt `rewritten`, und eine
solche Aufgabe legt niemand an. Ein Vermerk endet heute allein, wenn eine Berechnung den Ausgangswert ergibt.

Der ausgelassene ältere Auftrag nimmt dafür nichts weg. Ist die Regel gleich geblieben, hat die Berechnung des neueren
Stands dieselben Eingaben gelesen und hätte den Vermerk selbst beendet. Spätere Änderungen erhalten Aufträge am aktiven
Stand. Hat sich die Regel geändert, darf das ältere Ergebnis nicht zählen (W13). Nicht untersucht ist eine Änderung, die
gleichzeitig mit der Aktivierung festgeschrieben wird. Mit dem Setzen von `rewritten` und der Aufgabe des Vermerks wird
der Ablauf erreichbar; der Slice, der sie baut, braucht dafür einen Fall.

### Rest vor der Closure

1. `main` mit slice-566 einarbeiten; Signaturstand, Matrix und Stempel neu erzeugen; `make test`,
   `make integration-test`, `make spec-abdeckung`, beide E2E-Targets und `make gates` wiederholen.
2. Plan: E5 zu slice-628; der Satz „Ausstehend sind alle drei Einheiten“ in der DoD ist überholt.
3. §6: Ausgänge zu slice-568 und zum Upgrade. Das Upgrade kann nach V9, V10 und dem Lauf des Targets als entfallen
   schließen.
4. §7: Exit und Commit je Lauf, auch des Laufs vor dem Review, Lerneintrag, Register und Paarungen.

## Nach dem Einarbeiten von slice-566 und main — 2026-12-23

**Gegenstand:** `d2bb62bfe` mit den Merges `d083bddf1` und `d6066c31c`. Geprüft durch Lesen; kein eigener Lauf.

**Ergebnis:** Kein Fehler im Code gefunden. Ein Testbeleg fehlt (V-8). Er soll vor den großen Läufen entstehen.

| Frage | Antwort |
|---|---|
| `PackageCatalog` in `EngineWorld.kt` | Beide Zusagen gelten: `relation` sucht über alle Snapshots, `activeStands` liefert je Paket den zuletzt aktivierten Stand, und `standContent` liest frühere Stände weiter |
| Zelle Z1 | Belegt: Bei `unknown` allein an der Kantenmenge oder an `$id` eines Endes wirkt `DELETE_RELATION`, und die Rechteprüfung erhält `unknown`. `CREATE_RELATION` und `REPLACE_RELATION` weisen im selben Fall ab |
| Abweisung vor der Rechteprüfung | Stimmt: `UPDATE_OBJECT` und `CREATE_RELATION`/`REPLACE_RELATION` prüfen `unknown` am Prozess und nach dem Vereinigen der Stände erneut, beides vor der Rechteprüfung. `CREATE_OBJECT` prüft es am Prozess und liest keinen bestehenden Stand |
| Weitere Stellen aus slice-566 | V-8 und V-9 |
| [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) | Kein Widerspruch durch slice-582 gefunden; V-10 zur Zuordnung |

| Nr. | Schwere | Befund |
|---|---|---|
| V-8 | MEDIUM | `END_ASSIGNMENT` hat dieselbe Übergangsstelle wie Z1, aber keinen Fall. `AssignmentGate.checkEnd` übergibt `unknown` aus den vereinigten Ständen, im Code richtig. Kein Fall in `AssignmentGateTest` prüft das Feld mit dem Wert wahr; ein fest falscher Wert bliebe nach Lesung grün. Heute ändert das kein Ergebnis, weil der Guard `unknown` bei `PROCESSING` nicht auswertet; slice-354 baut darauf auf |
| V-9 | INFO | Kein Fall gefunden, der einen Prozessbefehl mit vereinigten Urhebern bis in Auftrag und Rückschreiben verfolgt. Ereignis, offener Eintrag und Auftrag erhalten dieselben `write.causes`. Belegt sind beide Hälften: die vereinigten Urheber im Ereignis bei `CREATE_RELATION` und `REPLACE_RELATION`, und `unknown` aus Auftrag oder offenem Eintrag in der Prüfung (W1). Kein weiterer Fall nötig |
| V-10 | INFO | An den Planner, nicht slice-582: slice-614 weist die Fitness Function von [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) slice-615 zu. Dessen Plan nennt die ADR nicht; `stepDeferrals`, die Wiederholung ohne Versuch und `PDS-CT-07` nennt dafür kein Slice |

**Abdeckung der Klasse zu V-8:** `RightsChange` entsteht im Hauptcode an drei Stellen. `RecalculationRightCheck` ist
durch W1 belegt, `ObjectMutationRights` durch Z1, `AssignmentGate` ist offen; mit diesem Fall ist sie vollständig.
Verlangt ist: `END_ASSIGNMENT` ohne `unknown` am Prozess, je einmal mit `unknown` an der Zuweisungslage und an `$id` der
Identität oder Rolle; der Befehl wirkt, `RightsChange.unknown` ist wahr. Rote Mutationen wie Z1, Zelle in §3.

**Zu [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md):**
slice-582 ändert weder den Vergleich in Regeln noch die Gleichheitsformen oder die Lesesicht. Die begrenzte Zahl der
Versuche in der Neuberechnung behält die ADR bei.

**Rest vor der Closure:** V-8; danach die großen Läufe, sobald slice-566 auf `main` ist, auf dem Stand, der nach `main`
geht. Die Punkte 2 bis 4 der Liste oben gelten weiter, soweit der Plan sie nicht schon führt.

## Abschlussbestätigung — 2026-12-23

**Gegenstand:** `0124c6790`. Geprüft durch Lesen von Code, Plan und abgelegten Belegen; kein eigener Lauf.

**Ergebnis:** Code, Tests und Läufe sind vollständig. Abschlussreif ist der Slice, sobald V-11 und der Rest unten im
Plan stehen. Beides ist Plantext und braucht keinen neuen großen Lauf.

**V-8 ist geschlossen** (`2b7590a91`, Zelle Z2). Der Fall prüft `END_ASSIGNMENT` mit `unknown` an `$id` der
Identität und der Rolle, an der Zuweisungslage der Identität und an der einer weiteren derselben Person, dazu die
Gegenprobe ohne `unknown`. Laut Protokoll machen alle sechs Mutationen diesen Fall rot.

| Lauf | Stand | Exit |
|---|---|---|
| `make test` | `f3e11f89e` | 0 |
| `make contract-test` | `f3e11f89e` | 0; 598 PASS, 0 FAIL |
| `make integration-test` | `f3e11f89e` | 0; 5 Einheiten PASS |
| `make spec-abdeckung` | `f3e11f89e` | 0; 0 Befunde |
| `make stempel-check` | `f3e11f89e` | 0; Stempel gültig |
| `make e2e-embedded` | `0124c6790` | 0 |
| `make keycloak-e2e-embedded` | `0124c6790` | 0 |
| `make gates` | `0124c6790` | 0; der Gate-Nachweis nennt den Commit |

Die abgelegten Testberichte aller Läufe nennen keinen übersprungenen und keinen roten Fall. Zwischen beiden Ständen
ändern sich allein Stempel und Matrix. `main` ist seither nur unter `docs/` weiter.

**Liefer-Punkte:** Alle drei sind belegt, mit den Trägern, die die DoD nennt.

| Nr. | Schwere | Befund |
|---|---|---|
| V-11 | MEDIUM | Die Satztabelle in §3 führt die Fitness Functions der zitierten ADRs nicht, obwohl die Regel für den Planner (seit slice-566) jede Zeile verlangt. Betroffen sind [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md). Genannt ist allein `POL-E2E-047` |

**Stand der Zeilen zu V-11:**

| Zeile | Träger nach Suche in den Plänen |
|---|---|
| [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md): `PERS-CT-34`, `PERS-CT-35` | slice-581 |
| [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md): `TGT-CT-18` | slice-586, dazu slice-501 bis slice-506 |
| [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md): `E2E-063`, `E2E-064` | slice-584, slice-585 und weitere |
| [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md): `POL-E2E-047` | hier E4; Rest slice-618, slice-583, slice-509 |
| [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md): `PROV-E2E-023` | slice-587 |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md): `POL-E2E-035`, `POL-E2E-037` | genannt in slice-359 bzw. slice-624; ob sie das Szenario tragen, ist nicht geprüft |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md): `POL-E2E-014`, `-015`, `-032`, `-039`, `-043` bis `-046`, `SEC-46`, `SEC-55`, `SEC-56` | kein Plan und kein Test nennt die Kennung |

Die letzte Zeile ist keine Lücke im Code dieses Slice. Den Träger legt der Planner fest; ob vorhandene Fälle die
Szenarien inhaltlich schon belegen, ist nicht geprüft.

**Rest vor der Closure:** V-11; in der DoD der überholte Satz „Ausstehend sind alle drei Einheiten“; in §6 die Ausgänge
zu slice-568 und zum Upgrade; §7 mit Exit und Commit je Lauf, Lerneintrag und Register.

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

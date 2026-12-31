# Review-Report: slice-567 — 2026-12-31 · Verifikation

**Review-Art:** Verifikation von DoD, Spezifikation und Plan gegen Code nach Modul 11

**Gegenstand:** `slice-567`, Diff von `main` `a28437292` bis `fc573c8e9`; Code und Tests in der Fassung von `5794b0fd4`

**Skill:** `.claude/agents/verifier.md` @ `cf9f81f58` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- Plan von `slice-567` §§1 bis 8
- [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- SPEC-486 Nr. 1 und Nr. 5, SPEC-531 Nr. 1 und Nr. 5, SPEC-004 j), SPEC-128, SPEC-241 Nr. 2, SPEC-428 Nr. 7, SPEC-454
  Nr. 7, SPEC-455, SPEC-542 Anm. 10, SPEC-992, SPEC-993, SPEC-1011, SPEC-1012
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten; Protokolle des Implementers zu Mutationen, Prozessnachweis,
  `make gates`, `make integration-test` und `make e2e-embedded`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | W4 verlangt auch für `PROCESS_STEP`: Kehrt A nicht zurück, beginnt B nach Ablauf der Lease von A; Mutation „Platz bis zur Rückkehr“. Kein Fall prüft das am Prozesskern. Belegt die Übernahme den Platz ohne Ende, bleiben alle Fälle grün (Probe 1). Ein hängender Schritt hielte dann jeden Schritt mit abgelaufener Lease in diesem Replikat auf, auch einen Entzug. | SPEC-486 Nr. 5 e); Plan §3 W4 | `ProcessLeaseTest.kt` · „`der zweite Faden arbeitet hinter der gesperrten Lease weiter`“ endet vor dem Ablauf | ja — Einzellauf mit Mutation | Zelle für zwei Arbeiten, Fall nur an einer |
| V-2 | MEDIUM | W14 verlangt die Grenze der Gruppe vor einer Einheit mit abgelaufener Lease. Am Prozesskern ist sie nur vor einem letzten Versuch belegt. Läuft ein Schritt mit abgelaufener Lease und übrigen Versuchen in der Gruppe eines gewöhnlichen mit, bleiben alle Fälle grün (Probe 2). Er verlöre dann einen Versuch durch den Fehler eines anderen. | SPEC-486 Nr. 5 e); Plan §3 W14 | `ProcessLeaseTest.kt` · „`die früher fällige größere Kennung läuft vor der Grenze`“ setzt keine abgelaufene Lease | ja — Einzellauf mit Mutation | Zelle für zwei Arbeiten, Fall nur an einer |

**Zu V-1 und V-2.** Beides sind Lücken im Nachweis, keine Fehler im Code: Zwei Probefälle in der Wegwerfkopie sind am
unveränderten Prozesskern grün und unter der jeweiligen Mutation rot (Proben 3 bis 5). Für `RECALCULATION` sind beide
Erwartungen belegt und unter derselben Mutation rot. Beide Befunde gehören zu derselben Klasse. In den übrigen
Proben unten ist keine weitere Lücke dieser Klasse aufgefallen.
Es genügen zwei Fälle in `ProcessLeaseTest`, je einmal rot gezeigt. Sie ändern allein Testcode.

## DoD

Kritikalität nach `harness/conventions.md`. „Offen bis zur Closure“ heißt: noch zu belegen, kein Mangel des Codes.

| DoD-Punkt | Kritikalität und Grund | Stand | Beleg |
|---|---|---|---|
| Anhalten der JVM (W1, W6, W7, W10) | korrektheitskritisch: Ein Worker, der nach Speichermangel weiterläuft oder still steht, lässt Entzüge aus oder schreibt aus einem unsicheren Zustand | erfüllt | `WorkerErrorTest`, `WorkerErrorCompositionTest` an allen sechs Fabriken; rot unter den Mutationen aus Probe 6 und 7 |
| Fortsetzen oder anhalten (W2 bis W5a, W8, W9, W12a, W13 bis W15, W14a) | sicherheits- und korrektheitskritisch: Ein zu Unrecht verlorener oder aufgehaltener Versuch lässt einen Entzug ausbleiben | Code erfüllt; Nachweis nicht vollständig | Alle geprüften Erwartungen je Arbeit unter Mutation rot, außer V-1 (W4) und V-2 (W14) am Prozesskern |
| Meldung (W11, W12, W12a), Anleitung und Beispiel | korrektheitskritisch bei `work.halted`: Ohne die Metrik bleibt eine angehaltene Arbeit unbemerkt; sonst unkritisch | erfüllt | `WorkerErrorTest`, `WorkerErrorCompositionTest`, `IamBackgroundWorkPortTest`. `docs/user/komposition.md` und `docs/user/auftraege-und-warteschlangen.md` trennen die Fehlerarten, beide Namensräume und die Wiederaufnahme nach dem Neustart; `Hintergrundarbeit.kt` stimmt damit überein |
| Jede Zelle in ihrer Teststufe und rot; Satztabelle stimmt | wie die Liefer-Punkte | nicht vollständig erfüllt | V-1 und V-2. Alle übrigen Zellen haben ihren Fall als Unit. Die Satztabelle stimmt mit dem Bau überein; ihre Ausnahmen haben einen offenen Slice oder den Slice ihres Workers |
| `@spec` an neuen Fällen; Matrix neu erzeugt | unkritisch: Zuordnung, keine geschützte Entscheidung | erfüllt | `make spec-abdeckung` Exit 0 mit den Stempeln aus `f65e06ab0`; alle Integrationseinheiten stehen als „Einheit PASS“. Nach V-1 und V-2 erneut erzeugen |
| `make stempel-check` nennt keine Einheit ohne gültigen Stempel | korrektheitskritisch: Ein ungültiger Stempel belegt den Stand nicht | erfüllt | `make integration-test` auf `cf9f81f58` Exit 0, drei Einheiten neu gefahren. Danach nennt `make stempel-check` keine, zuletzt in `make gates` auf `2cda0fdc4` |
| Alle E2E-Targets auf dem Stand für `main` | korrektheitskritisch: Allein diese Läufe zeigen die Komposition mit den gebundenen Workern im Ganzen | erfüllt für `f65e06ab0`; verfällt mit V-1 und V-2 | `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander, je Exit 0. Die Laufnachweise nennen `f65e06ab0`, einen sauberen Baum und denselben `artifactDigest` wie §7; die Berichte führen 478, 14 und einen Fall, keiner übersprungen. Danach ist allein der Plan geändert (Ausnahme nach SPEC-542 Anm. 10 Nr. 6) |
| `make e2e-embedded` vor dem Review | unkritisch: zusätzlicher Vorablauf | erfüllt | Exit 0 auf `b4f0c501e` vor dem Code-Review, erneut Exit 0 auf `5794b0fd4` vor der Nachschau |
| Angaben je E2E-Lauf in §7 | unkritisch: Beschreibung des Laufs | erfüllt | §7 nennt Rechner, Limits, zeitgleiche Aufrufe, Warte- und Laufzeit; Zeiten, Exit und Limits stimmen mit den Protokollen überein. Die Begründung gegen eine Anrechnung des Vorabtests trifft zu: direkter Aufruf ohne Stempel des Runners und anderer Commit (Nr. 6 b) (2) und (5)) |
| `make gates` grün; unabhängige Verifikation | korrektheitskritisch: Eingang der Freigabe | `make gates` erfüllt für `2cda0fdc4`; Verifikation liegt mit diesem Bericht vor, ohne Bestätigung der DoD | Protokoll mit Exit 0. `fc573c8e9` ergänzt allein eine Zeile im Plan |
| Review mit Report | unkritisch: Nachweis der Rolle | erfüllt | Code-Review und Nachschau vom 2026-12-31; F-8 (INFO) ist mit `f65e06ab0` erledigt |
| Closure-Notiz, Register, Ausgänge der Risiken, drei Paarungen | unkritisch: Abschlussdokumentation | offen bis zur Closure | §7 führt die Läufe, aber noch keinen Lerneintrag, keinen Registereintrag und keine Folge-Slices; von vier Risiken in §6 haben zwei einen Ausgang |

Keine DoD-Zeile sagt zu, was §1 ausschließt oder ein Vorgänger als Grenze nennt.

## Plan gegen Diff

- **Vollständig:** Alle Dateien aus den Tabellen A und B sind im Diff, außer `RecalculationRunnerClaimTest.kt`, das der
  Plan als unverändert führt.
- **Kein Überhang:** Außerhalb der Tabellen stehen der Plan, Review-Reports und die Angaben der Sensoren. `spec/`,
  Schwellen, Ausnahmelisten und Build-Konfiguration sind unverändert; keine Inline-Suppression.
- **Ausgeschlossenes:** Die Zustellung (`EVENT_DELIVERY`), Quellenläufe, die Zeitsteuerung des `ProvisioningWorker` und
  neue Zählungen sind nicht mitgebaut.

**Arbeiten aus SPEC-486 Nr. 1.** Gezählt wird allein die Einheit mit gehaltener Lease; alles davor und danach hält die
Arbeit an.

| Arbeit | Behandlung im Code | Stand |
|---|---|---|
| `RECALCULATION` | gezählt um die Bearbeitung und die Prüfung nach dem letzten Versuch, sonst ungezählt | entspricht Nr. 5 b), c), e), f) |
| `PROCESS_STEP` | wie zuvor; Meldung nach dem Commit und Entscheidung einer Verzweigung ungezählt | entspricht; Nachweis V-1, V-2 |
| `PSEUDONYMIZATION_RUN` | Lauf mit Lease gezählt; Abgleich, Übernahme und Restprüfung ungezählt | entspricht |
| `RECALCULATION_CATCHUP`, `RULE_ACTIVATION`, `EVENT_PROCESSING` | ungezählt | entspricht |
| `PROCESS_WAKE`, `PROCESS_ABORT`, `PROCESS_CLEANUP` | ungezählt | entspricht |
| `ISSUER_REJECTION_SUMMARY` | ungezählt | entspricht |
| `DERIVED_VALUE_ERASURE`, `CLEANUP`, `EVENT_DELIVERY`, `PROCESS_RESTING_EVENT`, `AUDIT_CHECKPOINT`, `DOMAIN_PROVISIONING_ORDER`, `DOMAIN_INVENTORY_RUN` | im Kern noch ohne Umsetzung und ohne Worker | nichts anzuschließen |

**Arbeiten aus SPEC-531.** Umgesetzt ist allein `PROVISIONING_ORDER`: gezählt ab der Übernahme des Auftrags, davor
ungezählt; Metriken `iam.work.halted` und `iam.work.tenant.failed`. Die übrigen Arbeiten der Tabelle haben noch keinen
Worker.

**Kompositionen.**

| Komposition | Worker-Fabriken | Bindung |
|---|---|---|
| `Basiskomposition` | Neuberechnung, Prozess, Aussteller, Pseudonymisierung, Provisionierung | alle fünf über `WorkerBinding`; ohne Angabe `Runtime.halt` mit Status 1; Momentwerte enden mit der Komposition |
| `BlfModelComposition` | Neuberechnung | ebenso |

**Prozessnachweis (`AGENTS.md` §3.6).** `JvmProofPolicy.java` erhält nur zusätzliche Einträge, keiner entfällt. In der
Sollform sind die Aufrufe aus `ProcessKernel.claimGroup` und `advance` an den neuen Körpern wieder vorhanden, dort
kommen drei hinzu. Der Implementer hat fünf Mutationen rot gezeigt. Keine Lockerung.

**Stempel (`AGENTS.md` §3.8).** Stempel ändern sich allein in Commits nach Läufen von `make test` und
`make integration-test`; die Hashes der drei Integrationseinheiten stimmen mit dem Protokoll des Laufs überein.

## Belege mit Commit

`c329ab525`, `a49c6856b`, `a56478e38`, `e59fb2719` und `fc11045b9` aus dem Plan liegen auf `main`. §7 nennt
`b4f0c501e`, `5794b0fd4`, `cf9f81f58`, `f65e06ab0` und `2cda0fdc4`; sie liegen im Zweig. Sie kommen auf `main`, wenn der
Zweig ohne Rebase und ohne Squash übernommen wird; sonst braucht §7 andere Commits. `f65e06ab0` enthält die aktuelle
Spitze von `main`.

## Eigene Proben

Wegwerfkopie von `cf9f81f58`, gedeckelt auf 4 GB, ohne Container. Gefahren sind die Fälle der betroffenen Klassen, bei
Probe 1 und 2 zusätzlich alle Fälle von `blf-process`, `blf-testing` und `referenzanwendung`. Ohne Änderung ist jede
Auswahl grün (Exit 0).

| Nr. | Zelle · Änderung in der Kopie | Exit | Ergebnis |
|---|---|---|---|
| 1 | W4 · Prozesskern belegt den Platz ohne Ende | 0 | alle Fälle grün: V-1 |
| 2 | W14 · Prozesskern begrenzt die Gruppe allein vor dem letzten Versuch | 0 | alle Fälle grün: V-2 |
| 3 | W4, W14 · zwei Probefälle in `ProcessLeaseTest`, Code unverändert | 0 | beide grün |
| 4 | W4 · Probefälle mit der Änderung aus 1 | 1 | B beginnt nach Ablauf der Lease von A nicht |
| 5 | W14 · Probefälle mit der Änderung aus 2 | 1 | der abgelaufene Schritt läuft in der Gruppe mit |
| 6 | W1, W6, W7 · kein Rückruf; Rückruf je Faden; `StackOverflowError` wie ein anderer `Error`; Fäden laufen weiter; Logfehler ungeschützt; `close` wartet auf den eigenen Faden; Rückruf wartet auf andere Fäden | je 1 | `WorkerErrorTest` und Fälle je Worker |
| 7 | W10 · Bindung je Fabrik entfernt (fünf an der Basiskomposition, eine am Modell); `exit` statt `halt` an beiden; Status 2 | je 1 | `WorkerErrorCompositionTest` |
| 8 | W2 · Zählung entfernt an `RECALCULATION`, `PROCESS_STEP`, `PSEUDONYMIZATION_RUN`, `PROVISIONING_ORDER`; Kennzeichnung bleibt stehen | je 1 | Fälle der jeweiligen Arbeit |
| 9 | W3, W8 · fehlende Kennzeichnung gilt als gezählt; Zählung eines Mandanten entscheidet für alle; ganzer Worker hält an; Verzweigung bzw. Meldung als gezählt | je 1 | Fälle je Arbeit |
| 10 | W4, W14 · an `RECALCULATION`: Platz ohne Ende, Grenze vor abgelaufener Lease bzw. letztem Versuch entfällt, Rest zählt B; an `PROCESS_STEP`: kein Platz, Grenze vor letztem Versuch entfällt, Folge nach Kennung | je 1 | `RecalculationLeaseTest`, `ProcessLeaseTest`, auch W15 |
| 11 | W5 · kein Beenden; Beenden nicht bei `VirtualMachineError`; Platz frei vor der weiteren Transaktion; je Kern ohne Prüfung auf `ACTIVE`, allein mit `leaseVersion`, Frist ab der Suche | je 1 | Fälle zur letzten Prüfung an beiden Kernen |
| 12 | W9 · Wartezeit entfällt; Faden nach dem Schließen; Takt je Taktgeber überschrieben | je 1 | `WorkerErrorTest`, `RecalculationWorkerTest`, `WorkRoundsTest` |
| 13 | W11 · weiteres Feld im Log | 1 | `WorkerErrorTest` |
| 14 | W13 · Abbruch beim ersten `Error`; VM-Fehler läuft weiter; Unterbrechung missachtet; IAM- und Kernzähler vertauscht; `Error` der Meldung verschluckt | je 1 | Fälle am gemeinsamen Lauf und je Arbeit |

Für W5a, W7 d), W12, W12a und W14a liegen rote Protokolle des Implementers zur Nacharbeit vor. Seither ändern sich im
Code allein `ProcessEmitEventTest.kt` und `WorkerErrorTest.kt`. Die Proben liefen zum Teil neben den E2E-Läufen
aus §7, ohne `make` und mit eigenem Speicherlimit.

## Offen bis zur Closure

In dieser Reihenfolge:

1. V-1 und V-2 schließen, je Fall einmal rot zeigen.
2. `make gates`; dabei entstehen die Stempel von `blf-testing` neu. Nennt `make stempel-check` eine Integrations- oder
   Generator-Einheit, `make integration-test`. Danach `make spec-abdeckung`; Stempel und Matrix in einen Commit.
3. `make e2e-embedded` und `make keycloak-e2e-embedded` erneut: `ProcessLeaseTest.kt` liegt außerhalb der Ausnahme nach
   SPEC-542 Anm. 10 Nr. 6, und danach „laufen sie erneut“. §7 nennt die neuen Läufe.
4. Lerneintrag, Register, Folge-Slices und die Ausgänge der beiden Risiken in §6 und §7; Häkchen in §2.
5. Übernahme ohne Rebase und Squash, solange `main` bei `a28437292` steht; sonst nach dem Merge von `main` Punkt 2 und 3
   für den neuen Stand. `make gates` auf `main`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zelle für zwei Arbeiten, Fall nur an einer (2)

## Verdikt

**DoD noch nicht bestätigt.** Anhalten der JVM und Meldung sind bestätigt. Beim Fortsetzen oder Anhalten ist der Code
richtig, am Prozesskern fehlen zwei Fälle (V-1, V-2). Sie gehen an den Implementer und gehören in diesen Slice. Eine
Nachverifikation prüft danach allein diese beiden Fälle mit ihrem Rot-Beleg, die erneuten Läufe und die Stempel.

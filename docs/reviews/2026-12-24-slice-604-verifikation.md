# Verifikation: slice-604, Schalter von a-check — 2026-12-24

**Review-Art:** Verifikation — geprüft gegen Plan, DoD, Spezifikation und Entscheidungen (Modul 11).

**Gegenstand:** slice-604, Zweig `slice-604` am Stand `f9a0a797b`, Diff ab `5f6a97b0e`.

**Rolle:** Verifier · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei.

**Eingangs-Kontext:**

- Pläne von slice-604, slice-074 und slice-487
- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-076 d), SPEC-080, SPEC-082, SPEC-279 Nr. 2 und 4, SPEC-057 `SEC-26`, SPEC-113 Anm. 2, SPEC-542 Anm. 10 Nr. 7
- Das parallele Review ist nicht gelesen.

## Ergebnis

Die drei Liefer-Punkte sind erfüllt. Kein Befund hält den Slice auf. Bei der Closure bleibt zu entscheiden, wer die
Grenze von 3 s trägt (V-1); der Folge-Slice zu `THR-031` beschreibt noch den Stand vor diesem Slice (V-2).

## DoD

| Punkt | Ergebnis | Beleg |
|---|---|---|
| Konfiguration und Skripte | erfüllt | drei Schalter wie in der ADR, Nr. 2; die sieben Einträge unter `allowed_imports` sind genau die der ADR; Bestand 0 Befunde (eigener Lauf); vier Schlüssel ergeben Exit 2 |
| Beispiele | erfüllt | B17 mit `app-impurity`, B44, B45; `beispiele_soll` 45; Schlüsselprobe mit allen vier Schlüsseln; eigener Lauf: 84 Befunde wie erwartet |
| Beschreibung | erfüllt | Sensor-Beschreibung, zwei Zeilen im Index und Reviewer-Skill folgen den Folgepflichten der ADR; `repo.mk` und `bauen-und-testen.md` nennen keine Zahl und bleiben zu Recht unverändert |
| Satztabelle, jede Zelle rot unter ihrer Mutation | erfüllt | eigene Mutationen unten, zu jeder Zelle mindestens eine rote |
| `make stempel-check` | auf dem Zweig ohne Befund | Teil von `make gates`; der Diff ändert allein den Stempel `fixtures-architecture-check` |
| E2E an der Closure | entfällt | siehe unten |
| `make gates` | erfüllt auf dem Zweig | der Nachweis unter `.harness/state/` nennt `f9a0a797b` und dessen Baum; der Lauf auf `main` steht aus |
| Review, Closure-Notiz, Register, Risiken, Paarungen | offen | Closure-Pflichten |

Kein DoD-Punkt sagt etwas zu, das §1 ausschließt.

**E2E-Auslöser:** Der Diff enthält keinen. Er ändert nichts unter `referenzanwendung/` oder `referenzanwendung-typen/`,
nichts am Rahmen nach SPEC-513 Anm. 6 Satz 3 und keines der drei Skripte `durchstich*.sh`, die Nr. 7 nennt; diese rufen
die geänderten Skripte nicht. Die Aussage des Implementers stimmt. Das gilt, solange `repo.mk` unverändert bleibt.

**Kritikalität:** K1 bis K4 und I1 bis I6 sind sicherheitskritisch: Eine Verletzung nähme die Prüfung einer
Vertrauensgrenze (`THR-031`) still aus dem Gate. Für beide liegen rote Mutationen vor. S1 und S2 schützen gegen einen
stillen Ausfall der Prüfung und sind ebenso belegt.

## Spezifikation und Entscheidung

| Stelle | Urteil |
|---|---|
| SPEC-076 d) | erfüllt: geschlossene Liste in Kotlin und Java, genaue Einträge, Wildcard und Standardbibliothek sind Befunde |
| SPEC-080 | erfüllt, auch „an jeder Stelle“ für `ignore_configurations` und `acknowledge` |
| SPEC-082 | erfüllt: `ARCH-NEG-12` mit B18 und B44, ausgeschriebener Name mit B17, Quelldatei ohne Schicht mit B45, vier Schlüssel |
| SPEC-279 Nr. 2 und 4 | erfüllt: S1, S2 und Q1 |
| `SEC-26` (a) | Verhalten erfüllt; siehe V-3 zum Beleg |
| [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2, 5, 6, 7 a) | erfüllt; die Nummern 44 und 45 statt 42 und 43 lässt Nr. 6 zu |

Zu `SEC-26` (a) eine eigene Probe: Ein Typmodul mit einer Kante auf `blf-persistence-postgresql` und einem Import von
`AtomicLong` ergibt Exit 1 mit je einer Zeile, `shape-unlisted` an der Build-Datei und `import-unlisted` an der Quelle.
Die Methode im Typmodul hält der Test aus slice-075. Teil (b) berührt dieser Slice nicht.

## Eigene Mutationen

Wegwerfkopie von `f9a0a797b`, unveränderter Lauf Exit 0.

| Zelle | Mutation | Ergebnis |
|---|---|---|
| K4 | Suche wieder aus einer Pipe mit `grep -q` | rot in allen drei Läufen auf sauberem Stand, je 4 bis 7 rote Proben |
| K1, K2, K3 | je Schlüssel aus der Prüfung entfernt; Prüfung der Escapes entfernt | fünfmal rot |
| S1, S2 | `coverage: fail` entfernt; Schicht-Glob trifft das Verzeichnis | je rot an beiden Dateien |
| S2 | `**/*.java` unter `exclude` | rot |
| Q1 | `qualified_names` entfernt; `java.sql` aus `tech` entfernt; Muster `java.sql` unter `constructs` geändert | je rot an der erwarteten Zeile |
| N1 | `java.io` aus der Sperrliste entfernt | rot an `B18Datei.kt` |
| I1 bis I4, I6 | `allowed_imports` entfernt; `AtomicLong`, `java.util.`, `java.time.` und `kotlin.` aufgenommen | fünfmal rot |
| I5 | jeder der sieben Einträge einzeln entfernt | siebenmal rot |
| C1 | `AtomicLong` im Typmodul; Spring und ein Typmodul im Kern ausgeschrieben; Datei ohne Schicht | je Exit 1 mit dem erwarteten Befund |
| — | fremder Eintrag `java.text.` in der Liste | grün, wie im Plan als Ausnahme benannt; hält das Review |

**K4 im Einzelnen:** Der Fehler bestand schon vor dem Slice. Je 40 Läufe mit dem Schlüssel am Dateianfang:

| Skript | `allow` durchgelassen | `ignore_symbols` durchgelassen |
|---|---|---|
| Basis `5f6a97b0e` | 11 | 21 |
| Stand mit der Pipe | 2 | 29 |
| Stand `f9a0a797b` | 0 | 0 |

Die einzelne Probe trifft den Fehler also nur mit einer Wahrscheinlichkeit; rot wird der Satz über die Zahl der
Formen. `ignore_configurations` ging mit der Pipe in 27 von 40 Läufen durch, am Stand in keinem.

## Plan gegen Diff

Alle geänderten Dateien stehen in §3, und der Diff enthält nichts, was §1 ausschließt. Die Reparatur der Suche (K4)
nennt der Plan als beim Bau gefunden. `main` ist seit der Basis weitergelaufen; ein Probe-Merge hat keinen Konflikt, und
`main` ändert keine der hier geprüften Stellen der Spezifikation.

## Findings

### V-1 — LOW — Die Grenze von 3 s hat keinen Träger nach der Closure

**Quelle:** Die Entscheidung zu a-check, §Konsequenzen, „bleibt der Trigger als eingetreten offen“, und die
Re-Evaluierungs-Trigger ihrer Vorgängerin.
**Stelle:** Plan von slice-604, §6, Zeile 242.

Der Plan verweist auf eine gesonderte Entscheidung des Operators. Kein offener Slice führt sie: slice-487 behandelt die
Dauer von `make gates` und nennt `architecture-check` nicht. Mit dem Ausgang „weiter offen“ verlöre sich der Punkt. Drei
eigene Läufe dauerten 6,8 bis 7,8 s, unter Fremdlast (Last 18 bis 25 bei 20 Kernen); die Messung auf ruhigem Rechner
steht aus.

**Vorschlag:** Bei der Closure einen Träger benennen: slice-487 um den Punkt erweitern oder einen Slice für die
Folge-ADR anlegen. Dem Operator beide Wege der ADR vorlegen: schnellere Mustersuche in a-check oder eine neue Grenze.

### V-2 — LOW — slice-074 beschreibt den Stand vor diesem Slice

**Quelle:** Entscheidung zu a-check, Nr. 7 c) und Folgepflicht „Security Owner“.
**Stelle:** Plan von slice-074, §1, Bedrohung im Wortlaut; Plan von slice-604, §1.

slice-074 trägt die Neubewertung von `THR-031`, nennt aber eine Sperrliste statt der geschlossenen Liste für Importe und
allein die Vorgängerin der Entscheidung. Der Plan von slice-604 nennt slice-074 nicht.

**Vorschlag:** Bei der Closure slice-074 nachziehen (Liste, geltende Entscheidung, Belege) und in §7 als Träger nennen.

### V-3 — INFO — Kein laufendes Beispiel für die Abhängigkeit eines Typmoduls

**Quelle:** SPEC-057 `SEC-26` (a), Eingang „Abhängigkeit auf ein Adaptermodul“.

Kein Beispiel ändert die Build-Datei eines Typmoduls; die Regel dazu hält allein die Allowlist, und die Probe oben
bestätigt sie. SPEC-082 verlangt das Beispiel nicht, der Plan nennt die Ausnahme. Für einen `PASS`-Report zu `SEC-26`
braucht slice-074 aber einen wiederholbaren Lauf dafür und für Teil (b).

### V-4 — INFO — Zeilenumbruch im Kopfkommentar

`tools/repo/architecture-fixtures.sh`, Kopfkommentar zu (2): Eine Zeile ist nach der Änderung nicht neu umbrochen und
länger als 120 Zeichen; ebenso die Kommentarzeile zur Sperrliste in `.a-check.yml`. Kein Gate prüft das.

## Bei der Closure zu entscheiden

1. **Grenze von 3 s:** Operator; Träger nach V-1. Sie hält den Slice nicht auf.
2. **`THR-031`:** Der Slice setzt nichts herab. Der Eintrag bleibt Hoch und `OPEN`, bis `SEC-26` (a) und (b) `PASS`
   haben; danach entscheidet der Security Owner in slice-074.
3. **Eigenschaftskette:** Der Bestand hat keinen Befund dieser Klasse; der Trigger ist nicht eingetreten.

## Verdikt

**Bestätigt.** V-1 und V-2 gehören in die Closure; eine neue Verifikationsrunde braucht es nicht.

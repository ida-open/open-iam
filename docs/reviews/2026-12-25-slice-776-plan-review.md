# Review-Report: slice-776 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-776 (Driving Ports im Kontext einer Activity sperren), Commit `e163a0c1a`; Code auf den
Zweigen slice-296 (`cdc50b01c`), slice-775 (`de35dbae9`), slice-434 (`f0326f939`) und slice-280 (`2607c6921`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-401 Nr. 3 b) und d), SPEC-082, SPEC-279 Nr. 1, SPEC-454 Nr. 3 e), SPEC-486 Nr. 1 b) und Nr. 3, SPEC-531 Nr. 3,
  `SEC-57`
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md)
- Pläne zu slice-297, slice-434, slice-775, slice-777; wave-004-kern
- Code: Umsetzungen der Driving Ports in `blf-engine`, `blf-process`, `blf-catalog`, `blf-security` und
  `open-iam-provisioning`; `.a-check.yml`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Start ist zu früh angesetzt. Der Slice ändert `ObjectComponent.kt`, `RecalculationRunner.kt`, `RecalculationCatchup.kt` und `RuleActivationWork.kt`; slice-434 ändert dieselben Dateien gerade. slice-777 baut dieselben Operationen `runDue` um. §4 nennt allein `ProcessKernel.kt`, und die Welle sagt „ohne offenen Vorgänger“. | wave-004-kern §4 | Plan §4; wave-004-kern, Strang „Activities“ | ja — `git diff main...slice-434` | Berührung nicht genannt |
| F-2 | MEDIUM | G5 ist nicht baubar. Woran ein Modul einer Activity zu erkennen ist, steht nirgends: `ProcessActivity` entsteht erst in slice-297, und kein Modul dieses Repos enthält eine Activity. Für Anwendungen soll das Testkit die Regel liefern; es hat dafür noch kein Mittel. Außerdem sagt SPEC-082, `architecture-check` weise `-19` nicht ab. Dieser Satz müsste mit der Regel fallen, der Plan ändert die Spezifikation aber nicht. | SPEC-082; SPEC-401 Nr. 3 d) | Plan §2 dritter Punkt, §3 Zelle G5 | nein — Entscheidung | Erwartung ohne Gegenstand |
| F-3 | MEDIUM | `ACCESS_DENIED` ist an `BackgroundWorkPort` und `IamBackgroundWorkPort` nicht vorgesehen: SPEC-486 Nr. 3 zählt die Fehler auf, und Nr. 1 b) nennt abschließend, was unverändert endet. SPEC-401 Nr. 3 d) verlangt ihn an jedem Driving Port. Eine Umsetzung hinter `TenantRun` machte daraus `PERSISTENCE_UNAVAILABLE`. | SPEC-486 Nr. 1 b) und Nr. 3; SPEC-401 Nr. 3 d) | Plan Kopf „gelesen, nicht geändert“ | ja — Vergleich der Texte | Texte widersprechen sich |
| F-4 | MEDIUM | G6 hält nicht, was es verspricht. Zählt der Fall allein Operationen auf, erkennt er weder, welche davon ändern, noch eine neue Umsetzung eines schon geführten Ports. Genau die kommt: slice-280 bringt `PseudonymKeyWork`, die IAM-Slices bringen ihre Ports. Offen ist auch der Ort; allein die Referenzanwendung sieht alle Module. | SPEC-401 Nr. 3 d); SPEC-279 Nr. 1 | Plan §3, Zelle G6 und Dateitabelle | ja — Fall unten | Zelle trifft den Fall nicht |
| F-5 | LOW | Eine gebaute Umsetzung mit ändernder Operation fehlt in der Dateitabelle: `BrokerMessageIntake` (`MessageIntakePort`). | SPEC-279 Nr. 1 | Plan §3, Dateitabelle | ja — Suche im Hauptquelltext | Umfang fehlt im Plan |
| F-6 | LOW | Der Kontext gehört nicht in die öffentliche API. Dort könnte ihn jede Anwendung als Vertrag benutzen und selbst beenden. `blf-model` führt schon `LoadRejections`, `FrameworkLog` und `TenantRun`, und jedes betroffene Modul hängt davon ab. | Maintainability; [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md), Konsequenzen | Plan §3, erste Zeile | nein — Review | Ort der Klasse |
| F-7 | LOW | Die Satztabelle lässt zwei Angaben aus: die Coroutine und den Thread, der den Kontext seines Erzeugers nicht übernimmt. | SPEC-401 Nr. 3 d) | Plan §3, Satztabelle | ja — Vergleich | Satz ohne Zeile |

## Wortlaut

**F-1, §4, Start ersetzen:**

> slice-775 und slice-434 liegen in `done/`. Kein Slice in `in-progress/` nennt in §3 `ProcessKernel.kt` oder ändert den
> Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`); das schließt slice-777 ein, der dieselben
> Operationen `runDue` umbaut. Neben slice-280 darf der Slice laufen; wer später auf `main` geht, prüft
> `PseudonymKeyWork`. Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt
> den Bau eigens frei.

In wave-004-kern „ohne offenen Vorgänger“ ersetzen durch „nach slice-775 und slice-434, nicht neben slice-777“.

**F-2:** Liefer-Punkt „Architektur“, Zelle G5, die Zeile zu `tools/repo/architecture/` und die Rückführung „zu groß“
streichen. In §1 unter „NICHT in diesem Slice“:

> - `ARCH-NEG-19` mit Regel, Beispiel und Regel im Testkit — eigener Slice nach slice-297: Erst dort gibt es
>   `ProcessActivity` und ein Modul mit einer Activity. Bis dahin hält das Review die Regel (`SPEC-082`); die Sperre zur
>   Laufzeit wirkt unabhängig davon.

In der Satztabelle bei `ARCH-NEG-19` und bei `SEC-57` diesen Slice als Ausnahme nennen. Er braucht vor dem Bau eine
Antwort des Architects: woran ein Modul einer Activity zu erkennen ist und in welcher Form das Testkit die Regel für
Anwendungen liefert.

**F-3, SPEC-486, vor dem Bau, mit Freigabe:**

- Nr. 1 b): nach „und die Fehler des Aufrufs selbst: `NOT_INITIALIZED`,“ einfügen „`ACCESS_DENIED` nach SPEC-401 Nr. 3
  d),“.
- Nr. 3: nach „`PERSISTENCE_UNAVAILABLE`“ einfügen „, dazu `ACCESS_DENIED` aus dem Ausführungskontext einer Activity
  (SPEC-401 Nr. 3 d))“.

SPEC-531 Nr. 3 verweist darauf und bleibt. Im Plan unter der Matrix:

> Die Prüfung steht in jeder Operation an erster Stelle, bei `runDue` vor der Prüfung von `work` und `scope` und vor
> `TenantRun`.

**F-4, G6 ersetzen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G6 | alle Driving Ports nach SPEC-279 Nr. 1 in `blf-api` und `open-iam-api`; alle Klassen der Module, die einen davon umsetzen | jede Operation ist als lesend oder ändernd eingeordnet; jede ändernde jeder Umsetzung endet aus dem Kontext mit `ACCESS_DENIED`. Der Fall wird rot bei einem Port ohne Einordnung, einer neuen Operation ohne Einordnung und einer Umsetzung ohne Fall in G1 | Unit, `referenzanwendung` | Umsetzung ohne Prüfung ergänzt; Operation aus der Einordnung entfernt |

In der Dateitabelle ergänzen:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| neue Klasse in `referenzanwendung/src/test/` | neu | G6: Sie sieht die Umsetzungen aller Module und findet sie über den Klassenpfad, nicht über eine Liste |

**F-5 und F-6, §3, Dateitabelle, erste und zweite Zeile ersetzen:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Ausführungskontext in `blf-model` | neu | Marke mit Ende, an gestartete Threads vererbt; die Marke selbst wird beim Ende ungültig, nicht nur der Eintrag des ersten Threads |
| `ObjectComponent`, `RulePackageCatalog`, `TenantAllowlist`, `AdoptOperatorBindings`, `BrokerMessageIntake` | update | Prüfung vor jeder ändernden Operation |

`signaturstand.txt` und `SPEC-532` entfallen im Plan.

**F-7, Satztabelle, Zeile zu bestehenden Thread-Pools ersetzen:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 3 d): bestehende Thread-Pools, Threads ohne Übernahme des Kontexts, andere Prozesse, REST | Ausnahme: hingenommene Grenze; Anwenderdokumentation |
| `SPEC-401` Nr. 3 d): Coroutine | G2: Sie läuft auf dem Thread der Activity oder einem daraus gestarteten; auf einem bestehenden Pool gilt die Grenze darüber |

## Antwort zum Start

Nach slice-296 allein nicht. slice-775 ändert `ProcessKernel.kt`, slice-434 den Hauptquelltext von `blf-engine`. Sind
beide in `done/`, kann slice-776 beginnen, vor oder nach slice-777, nicht daneben.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Ende des Kontexts gegen [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) Nr. 5 | stimmt; G4 prüft normale Rückkehr und Ausnahme |
| Eigene Threads des Frameworks | die Abfragen mit Frist in `blf-security` übernehmen den Kontext bewusst nicht und rufen keinen Driving Port |
| Abschluss des Schritts nach der Activity | ruft Handler, keinen Driving Port; die Sperre stört ihn nicht |
| `AuditIssuerKeyRecord`, die Abfrage-Ports und `get`, `list` am Objektport | lesen allein; keine Prüfung nötig |
| `SEC-57`, Outbox-Eintrag ohne `CauseSet` | Bestand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Berührung nicht genannt (1) · Erwartung ohne Gegenstand (1) · Texte widersprechen sich (1) · Zelle
trifft den Fall nicht (1) · Umfang fehlt im Plan (1) · Ort der Klasse (1) · Satz ohne Zeile (1)

## Verdikt

**Baubar nach slice-775 und slice-434**, sobald die Wortlaute eingearbeitet sind und der Satz zu F-3 auf `main` steht.
Eine Nachschau ist nicht nötig, wenn sie unverändert übernommen werden.

**Übergabe:** Der Architect bestätigt F-3 und beantwortet die zwei Fragen zu `ARCH-NEG-19`. Der Planner arbeitet ein und
legt den Slice zu `ARCH-NEG-19` an.

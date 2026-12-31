# Review-Report: slice-776 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen, Bestand und laufende Arbeiten der Welle 4.

**Gegenstand:** slice-776, §4 von slice-699 und slice-799, wave-004-kern und Drift-Log.
Eigene Wegwerfkopie von `main` bei `631cce261` aus `git archive`, Entwurf mit `git apply` übernommen.
SHA-256 des vorab geprüften Diffs `7ffca35cdcc4d8fcaf36d5fc0bb5c9d2bad6a5fc63ebbf00d0a35dc400c95326`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

**Eingangs-Kontext**

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).
  ARC-004, ARC-008, ARC-087, ARC-090 und THR-051.
- SPEC-401 Nr. 3 d), SPEC-279 Nr. 1, SPEC-057 SEC-57, SPEC-128, SPEC-336 Nr. 1, SPEC-357 Nr. 2,
  SPEC-484, SPEC-486 Nr. 1 und 3 und SPEC-531 Nr. 3. Suche nach `Ausführungskontext`, `changedBy`,
  `AllowlistPort`, `OperatorBindingPort`, `runDue`, `admittedWhen`, `IssuerRejectionPort`,
  `ReidentificationPort`, `PseudonymizationRunPort`, `NOT_INITIALIZED` und `ACCESS_DENIED`.
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md).
  Abgrenzung zu [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0159](../plan/adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md),
  [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) und
  [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md).
  Für die Nachweise [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3, 4 und 6, `harness/README.md`, Pläne zu slice-297 und slice-657.
  Planreviews zu slice-776, slice-567, slice-572, slice-791 und slice-799 samt Nachschauen zu 567 und 791.
- §§3 und 4 zu slice-562, slice-567, slice-572, slice-699, slice-791, slice-799 und slice-816 auf
  `main` und in deren Arbeitsbäumen. Je Zweig `git diff --name-only main...<zweig>` und
  `git status --short --untracked-files=all` für die betroffenen Pfade.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ein vor die Sperre gezogenes `entries.toList()` bei unveränderter Lage von `objectId` lässt alle vorgesehenen Fehlercodes, Stand, Transaktionszahl und Audit unverändert. Eine Liste mit eigener Zugriffsfunktion kann vor der Abweisung bereits eine Ausnahme auslösen. | SPEC-401 Nr. 3 d), §3 A | slice-776 §3 · „der Kopie der Einträge“ | nein, A1 beobachtet den ersten Listenzugriff nicht | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Eine Sperre hinter der Prüfung von Arbeit oder Geltungsraum lässt G1 mit gültigen Eingaben grün, während etwa `EventProcessing.runDue` bei Installation zuerst `SCHEMA_VALIDATION_FAILED` liefert. Auch eine Sperre vor der Initialisierungsprüfung bleibt in B ungeprüft. | SPEC-401 Nr. 3 d), SPEC-486 Nr. 1 b), SPEC-531 Nr. 3 | slice-776 §3 · „vor der Prüfung von `work` und `scope`“ | nein, G1 fehlt die konkurrierende Fehlerbedingung | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Eine Abweisung am Eingang von `AdoptOperatorBindings.apply` überspringt `warnActor` in `applyLocked`. Bei einer Angabe ohne Principal kann so die Pflichtwarnung ausfallen, obwohl G1 die Meldung der Abweisung sieht. | SPEC-357 Nr. 2, SPEC-128 | slice-776 §3 B · „`AdoptOperatorBindings.kt`“ | nein, A2 erfasst allein die Allowlist | Zustand ohne Zelle |
| F-4 | MEDIUM | Bei zwei gleichzeitig laufenden Aufrufen kann das Ende einer geteilten Marke den zweiten Aufruf vorzeitig freigeben. Auch der Verlust der äußeren Marke beim Verlassen eines inneren Kontexts bleibt mit einem einzigen aktiven Aufruf in A3 und A4 unentdeckt. | SPEC-401 Nr. 3 d), [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) Nr. 5 | slice-776 §3 A · „Nur der umschließende Aufruf beendet seine Marke.“ | nein, der unabhängige Thread in A3 führt keinen zweiten Kontext | Tragende Stelle ohne Fall |
| F-5 | MEDIUM | In der Liste fehlen `DefaultReidentification.request`, `decide` und `execute` mit Verbrauch der Freigabe sowie `DefaultPseudonymizationRuns.resume`. Die Worker-Zeile erfasst auch das Schreiben der Zähler durch `IssuerRejections.record` nicht, und der Testort zu `OrderProcessor` fehlt bei den Unit-Fällen je Umsetzung. | SPEC-279 Nr. 1, SPEC-401 Nr. 3 d), SPEC-484 | slice-776 §3 B · „Prüfung vor jeder ändernden Operation“ | ja, G6 bei `make test` erkennt ausgelassene Operationen | Umfang fehlt im Plan |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Abseits F-1 bis F-5 geprüft, ohne Befund. 775, 434, 777, 280 und 804 liegen in `done/`. Die Pfade in A sind frei. Die Übergaben B und C von 562 liegen auf dessen Zweig bereits vor. 776 nennt keinen der dort gesperrten drei Pfade. |
| `docs/plan/planning/in-progress/` | Geprüft, ohne Befund. 699 behält Prozesskern und Standwahl, 799 die Objektkomponente. Die Nennungen in den wartenden Arbeiten begründen keinen Anspruch. Die Basiskomposition folgt 572. Die beiden Übergaben der Neuberechnung zwischen 567 und 791 bleiben getrennt. |
| Welle 4 und Drift-Log | Geprüft, ohne Befund. Erst nach Integration von 562, 699, 572, 799, 567 und 791 kommt B in Betracht. 297 wartet auf den ganzen Slice, der Importnachweis liegt bei 781. |
| `spec/` und `docs/plan/adr/` | Geprüft, ohne Befund. Der Vorrang aus SPEC-401 gilt auch bei fehlender Nennung im einzelnen Port. Die Warnung zu `changedBy` gilt selbst bei Abweisung. Das Ende von `execute` bestimmt die Dauer des Kontexts. |
| `blf/ports/blf-api/` und `blf/domain/blf-model/` | Geprüft, ohne Befund. Der Port verlangt keinen Sicherheitskontext. Die Logfelder stehen über `scopeFields` bereit. 567 A nutzt getrennte Pfade, 567 B behält die Änderung am Logger. |
| `blf/core/blf-catalog/` | Abseits F-1 geprüft, ohne Befund. `CatalogFixture` bietet die Initialisierungsabfrage, Transaktionszähler, gespeicherte Stände und Audit. `TenantAllowlistInputTest` belegt den Mitschnitt beider Geltungsräume. |
| `blf/core/blf-engine/`, `blf/core/blf-process/` und `blf/core/blf-security/` | Abseits F-2, F-3 und F-5 geprüft, ohne Befund. Prozessfortsetzung, Importe und Worker bleiben bis B gesperrt. |
| `iam/application/open-iam-provisioning/` und `referenzanwendung/` | Abseits F-2 und F-5 geprüft, ohne Befund. `admittedWhen` bindet die Initialisierungsabfrage vor Neuberechnung und Auftragsverarbeitung. Der Embedded-Lauf bleibt bei 816. |
| `harness/` | Geprüft, ohne Befund. A ergänzt nur eigene Angaben im Fall-Commit. Die gemeinsame Sensorfassung, Matrix, Deskriptoren und Stempel bleiben gesperrt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (3) · Zustand ohne Zelle · Umfang fehlt im Plan.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-5 bleiben vor dem Anspruch offen.

**Übergabe:** Zurück an die Planung und danach zur unabhängigen Nachschau der fünf Befunde.
Die Nachschau ersetzt den erneuten Pfadabgleich nach §4 vor dem Anspruch nicht.
Statische Planprüfung ohne Test-, Mutations- oder Gate-Lauf. Die Verifikation bleibt getrennt.

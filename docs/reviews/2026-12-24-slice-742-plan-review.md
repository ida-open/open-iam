# Review-Report: slice-742 — 2026-12-24

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules, den Code und die Anleitung.

**Gegenstand:** Plan zu slice-742 (Code-Beispiele in der Anleitung zur Komposition), Commit `c80d67c2b`. In `379fc76f7`
steht derselbe Text.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Nutzerwunsch laut Auftrag: weniger Prosa, mehr Code-Beispiele oder Verweise darauf; Anwenderdokumente ohne Chronik,
  Planung und Baustand
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)
- SPEC-054, SPEC-253 Nr. 4 e), SPEC-283 Nr. 6 e), SPEC-513, SPEC-542 Anm. 10 Nr. 6 und Nr. 7, `SOLID-ZEIT-01`
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `AGENTS.md` §3 (Hard Rules)
- `docs/user/komposition.md`, `docs/user/eigenen-adapter-schreiben.md`
- Code: `Basiskomposition.kt`, `TabellenDatenbank.kt`, `TabellenSql.kt`, `BasiskompositionTest.kt`,
  `KompositionsStartTest.kt`, `TypartefakteTest.kt`, `ProzessTest.kt`, `PostgresRecalculationStore.kt`,
  `RecalculationWorker.kt`, `ProvisioningWorker.kt`, die Build-Dateien von `referenzanwendung` und `blf-testing`,
  `d-check-gestempelt.sh`
- Zweige `slice-296` und `slice-735`, nur ihre Änderungen gegenüber `main`

**Nicht gefahren.** Kein Gradle-Lauf und kein Test. Die Aussagen zur Ausführbarkeit folgen aus dem gelesenen Code. Kein
Beispiel ist übersetzt, denn der Plan enthält noch keines.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | B5 lässt einen Worker „Unit am Tabellenbestand“ einen Auftrag bearbeiten. Der Tabellenbestand kann das für Neuberechnungen nicht: Die Abfrage der fälligen Aufträge vergleicht mit `ROW(…) <= ROW(?, ?)`, und er wirft bei jeder Funktion außer `coalesce`, `to_jsonb` und `convert_to`. Der Worker fängt die Ausnahme in `lastFailure`, der Auftrag bleibt liegen. | Maintainability (Ausführbarkeit der Matrix) | Plan §3, Matrix, Zeile B5; `PostgresRecalculationStore.kt` · `due`; `TabellenSql.kt` · `function` | ja — B5 in `make test` | Teststufe trägt den Fall nicht |
| F-2 | MEDIUM | Der Plan nennt `ProvisioningWorker` unter „Hintergrundarbeit starten und beenden“. Die Klasse hat weder `start` noch `close`; sie hat allein `runOnce`, und ihr KDoc sagt „Der Worker hat keine eigene Zeitsteuerung“. Ein Leser, der den drei Klassen gleich folgt, betreibt keine Provisionierung. | Maintainability (Plan gegen Code) | Plan §2 „Hintergrundarbeit starten und beenden“; §3 „Referenz oder Bibliothek“; `ProvisioningWorker.kt` | ja — Übersetzung | Plan nennt eine Schnittstelle, die der Code nicht hat |
| F-3 | MEDIUM | Der Plan sagt nicht, wie das Beispiel seinen Typ anmeldet. Der naheliegende Weg der Anleitung ist der Diensteintrag. In Testquellen ist er verboten, und `TypartefakteTest` lädt alle Provider des Classpath und erwartet genau fünf Typen; ein Eintrag macht ihn rot. | SPEC-283 Nr. 6 e), SPEC-253 Nr. 4 e) | Plan §3, Matrix, Zeile B2; `TypartefakteTest.kt` · `die Typartefakte nennen genau die Typen …` | ja — `make test` | Plan lässt einen verbotenen Weg offen |
| F-4 | MEDIUM | Das Ziel verspricht ein Beispiel „zu jeder gebauten Aufgabe“, die DoD nennt sieben. Gebaute Abschnitte fehlen ohne Grund in beiden Listen: Datenbankschema, Korrelationskennung, Bausteine ohne Provisionierung, Sicherheitskontext und Prüfen der Komposition. Der Implementer kann nicht erkennen, ob sie vergessen oder ausgeschlossen sind. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Begründung je Ausschluss) | Plan §1 Ziel; §3 „Wohin welches Beispiel“ und „Ohne Beispiel …“ | nein — Review | Ausschluss ohne Begründung |
| F-5 | LOW | Die Begründung gegen den Vergleich von Ausschnitt und Datei gilt für einen Test mit Stempel, nicht allgemein. `make docs-check-host` läuft bei jedem Doku-Stand und in `make gates` und prüft schon heute etwas vor seinem Stempel. Ein Vergleich dort würde im verursachenden Slice rot. | SPEC-054, SPEC-513 | Plan §1, letzter Ausschluss; §6 „Grenze“; `d-check-gestempelt.sh` | nein — Review | Begründung trägt weniger als behauptet |
| F-6 | LOW | §4 nennt zu slice-735 allein den Parameter. Sein Zweig ändert auch `ProzessTest.kt`, das B6 umbaut, und die Stempel der Referenzanwendung. | Maintainability | Plan §4 „Berührungen“ | ja — `git diff main...slice-735` | Berührung unvollständig |
| F-7 | INFO | Die DoD macht die E2E-Läufe davon abhängig, ob der Diff einen Auslöser ändert. Jede Datei unter `referenzanwendung/` ist einer; die Läufe sind hier immer fällig. | SPEC-542 Anm. 10 Nr. 7 | Plan §2, Pflicht „Ändert der Diff einen Auslöser …“ | nein — Review | Bedingung ist immer erfüllt |

## Wortlaut

**F-1, Matrix, Zeile B5 ersetzen:**

> | B5 | `RecalculationWorker` starten, einen Neuberechnungsauftrag bearbeiten, beenden | Auftrag bearbeitet; nach
> `close` läuft kein Faden des Workers | E2E (`make e2e-embedded`) | Worker nicht gestartet; nicht geschlossen |

In der Dateitabelle:

- Zeile `BeispieleTest.kt`: „(Zellen B1 bis B4 und B7)“.
- Zeile `referenzanwendung/src/durchstich/`: „(`NeuberechnungTest.kt`, `ProzessTest.kt`) | update | Startet und beendet
  den Worker über das Beispiel (Zelle B5), liest den Stand über das Beispiel (Zelle B6)“.

`NeuberechnungTest.kt` startet den Worker schon heute gegen PostgreSQL. Der Quellsatz `durchstich` liegt außerhalb der
Zone von `SOLID-ZEIT-01`.

**F-2, §3 „Referenz oder Bibliothek“, letzten Satz ersetzen:**

> Zur Hintergrundarbeit nennt der Text die Klassen der Bibliotheken: `RecalculationWorker` und `ProcessWorker` starten
> eigene Fäden mit `start` und enden mit `close`. `ProvisioningWorker` hat keine eigene Zeitsteuerung; die Anwendung
> ruft `runOnce` regelmäßig selbst auf. Das Beispiel zeigt beides.

**F-3, §3 „Ansatz“, neuer Punkt:**

> - **Eigener Typ:** Das Beispiel übergibt seinen `TypeModuleProvider` ausdrücklich an `Basiskomposition.registry`. Es
>   legt keinen Diensteintrag unter `META-INF/services` an (`SPEC-283` Nr. 6 e)). Der Text der Anleitung nennt den
>   Diensteintrag, den ein Typmodul der Anwendung braucht.

**F-4, §1 Ziel ersetzen:**

> **Ziel:** Wer eine Anwendung zusammensetzt, findet in `docs/user/komposition.md` zu sieben Aufgaben ein kurzes
> Beispiel aus Code, der übersetzt wird, und den Link auf die ganze Datei.

Und in §3 nach „Wohin welches Beispiel“:

> **Gebaut, aber ohne eigenes Beispiel:**
>
> - „Das Datenbankschema aktuell halten“: Link auf `Referenzschema.kt`, das die Schemadatei ableitet; das Anwenden der
>   Skripte ist Sache des Datenbankprodukts.
> - „Die Form der Korrelationskennung festlegen“ und „Bausteine auswählen …“ ohne Provisionierung: je ein Parameter; das
>   Beispiel zu „Ports verdrahten“ nennt `correlationIdTokenMaxLength`, zu `provisioningEnabled` bleibt der Satz.
> - „Den Mandanten eines Aufrufs bestimmen“: Das Beispiel „Person anlegen und ändern“ bildet den Sicherheitskontext mit
>   Mandant; der Abschnitt verlinkt es.
> - „Die Komposition prüfen“: Link auf das vorhandene Beispiel in `docs/user/eigenen-adapter-schreiben.md`.
> - „Auf mehrere Services verteilen“ und die übrigen Nachschlage-Abschnitte: Auswahl und Tabellen, kein Aufruf.

**F-5, §1, letzten Ausschluss ersetzen:**

> - Kein Abgleich der Ausschnitte mit der Datei — ein Test mit Stempel sähe eine Änderung an `docs/` nicht
>   (`SPEC-513`). Möglich ist der Abgleich in `make docs-check-host` vor dessen Stempel; er ist eine neue Fehlerklasse
>   des Gates und braucht eine Festlegung in der Spezifikation. Das wird ein eigener Slice, wenn die Form der Beispiele
>   dem Nutzer gefällt.

**F-6, §4, Punkt zu slice-735, Satz anfügen:**

> Er ändert auch `ProzessTest.kt`, das B6 umbaut, und die Stempel der Referenzanwendung; die Stempel schreibt nach dem
> Merge der eigene Lauf.

**F-7, §2, Pflicht zu E2E ersetzen:**

> - [ ] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die
>   Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.

Der Link auf die ADR bleibt stehen.

## Antworten zu den Fragen des Auftrags

- **Gibt es die Klassen, Funktionen und Testquellen?** Ja. Alle genannten Klassen, Ports und Verträge stehen im Code.
  Abweichend ist allein die Bedienung von `ProvisioningWorker` (F-2).
- **Lassen sich die Beispiele übersetzen und ausführen?** Übersetzen: Es spricht nichts dagegen. `src/test` sieht
  `SecretProviderContract` und `LookupKeyContract` über die Test-Fixtures von `blf-testing`; `BasiskompositionTest`
  nutzt schon Klassen aus demselben Hauptquellsatz. Eine Änderung der Build-Datei ist nicht nötig. Ausführen: B5 nicht
  auf der genannten Stufe (F-1). Anlegen, Ändern und die Übergabe der Betreiberbindung laufen heute in
  `BasiskompositionTest` am Tabellenbestand; das trägt B4 und B7. Die Wiederholung mit derselben `commandId` fand ich
  dort nicht als Fall. Scheitert sie an einer nicht unterstützten Anweisung, gehört B4 ebenfalls in den Quellsatz
  `durchstich`.
- **Ist die Auswahl vollständig?** Die Liste der nicht gebauten Teile stimmt: Die Module für OIDC, Spring Boot,
  Micronaut, Kafka, NATS, Temporal und Telemetrie haben keine Quellen, und für `FrameworkLifecycle`,
  `RecalculationJobPort` und `IssuerRejectionPort` gibt es keine produktive Umsetzung. Gebaute Abschnitte fehlen (F-4).
- **Passt der Schnitt?** Ja. Zwei Liefer-Punkte, und die Rückführung nennt, was abgetrennt wird.
- **Architekturregeln und Hard Rules?** Kein Verstoß im Plan, wenn F-3 eingearbeitet ist. Das neue Paket liegt unter
  `referenzanwendung/`, das `.a-check.yml` ganz als Komposition führt. Nach F-1 wartet kein Fall in `src/test` auf einen
  Worker.
- **Berührungen?** Zu slice-296 richtig: Sein Zweig ändert „Prozesse ausführen“ in dieser Anleitung. Zu slice-735
  unvollständig (F-6).
- **Verzicht auf den Vergleichstest?** Für diesen Slice tragfähig. Es gibt aber einen billigen und sicheren Weg im
  Doku-Gate (F-5): ein Textvergleich ohne neues Werkzeug, vor dem Stempel wie die Ausnahmen von `make solid-check`.
  Eine reine Doku-Änderung fährt ihn über `make docs-check-host`, eine Änderung am Beispiel über `make gates`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ist-Aussage zum Block für Keycloak (`PORT_NOT_CONFIGURED` ohne Suchschlüssel und Ablagen) | geprüft, ohne Befund; die Komposition prüft das vor der ersten Verbindung |
| B1, B3, B6, B7: Teststufe und rote Mutation | geprüft, ohne Befund |
| Verweise auf slice-297, slice-511, slice-512, slice-522, slice-711 und die Bedingung in wave-004-kern | geprüft, ohne Befund |
| Nutzervorgabe: kein Baustand in der Anleitung | geprüft, ohne Befund; der Plan hält ihn heraus |
| Suppression und Stempel von Hand | geprüft, ohne Befund |
| `BEO-ALL/anleitung-nennt-weg-ohne-fall` | geprüft, ohne Befund; ein Beleg, wie der Plan sagt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Teststufe trägt den Fall nicht · Plan nennt eine Schnittstelle, die der Code nicht hat
· Plan lässt einen verbotenen Weg offen · Ausschluss ohne Begründung · Begründung trägt weniger als behauptet ·
Berührung unvollständig · Bedingung ist immer erfüllt

## Verdikt

**Merge-blockierend:** ja — F-1 bis F-4 gehören vor dem Start in den Plan. Mit dem Wortlaut oben ist er baubar; eine
Nachschau braucht es dafür nicht. F-5 bis F-7 blockieren nicht.

**Übergabe:** Die Findings gehen an den Planner (Rückkante Review → Plan), die Finding-Klassen in die Closure-Notiz des
Slice. Der Report ersetzt keine Verifikation.

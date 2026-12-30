# Verifikation von slice-788 — Mandantensperre während eines Provisionierungsauftrags

**Review-Art:** Verifikation der DoD, der Entscheidungen und des Diffs gegen den Plan
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** slice-788 auf Basis von `41cce2bb7` auf dem Hauptzweig, alle Änderungen auf dem Zweig
`slice-788` bis einschließlich „Prüfstempel für den zweiten Entzug festhalten“.

**Rolle:** Verifier · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- Plan slice-788 §§1 bis 8, Grenze zu slice-785, Architekturklärung, Design-Review, Code-Review und Nachschau.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) mit „Sperre während eines Auftrags“,
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Abgrenzung zu
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung).
- SPEC-301 Nr. 1 f) und Nr. 6 a), SEC-31 (c), SPEC-119 Nr. 3, SPEC-165, SPEC-210, SPEC-386 Nr. 6,
  SPEC-451, SPEC-483 und SPEC-542 Anm. 10. [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- AGENTS.md, Verifier-Rolle und Kritikalität nach `harness/conventions.md`. Laufprotokolle,
  Mutationspatches und XML-Ergebnisse des Implementers.

## Verdikt

**Beide Lieferpunkte sind bestätigt. Kein Befund blockiert die Übergabe an die Validation.**
Die Closure-Pflichten am Lieferstand bleiben offen.

## Kritikalität und DoD

| Lieferpunkt | Einstufung und Folge eines Bruchs | Prüfung |
|---|---|---|
| Laufender Versuch | Sicherheitskritisch. Eine Erweiterung könnte einem gesperrten Mandanten Rechte im Ziel verschaffen. Eine falsch gezählte Unterbrechung kann den ausstehenden Entzug verhindern. | P11, P13, P13 a und P13 b erfüllt |
| Beleg einer Anlage | Korrektheitskritisch. Geht die Kennung verloren, kann die Fortsetzung das eigene Konto verkennen. Die ausstehende Aktivierung muss dem angelegten Konto zugeordnet bleiben. | P12 erfüllt |

## Plan und gebauter Stand

- **P11.** `OrderTransactions` liest den Mandanten geteilt nach dem Rechtezähler und vor der Änderung.
  Ein inaktiver Mandant bricht die Transaktion auch beim erhöhenden Rechtezähler ab. `permitsRead` beendet
  die eigene Prüfung vor dem Zielaufruf. `AuftragsunterbrechungTest` vergleicht bei beiden Sperrzuständen
  an fünf Haltepunkten den Stand von Auftrag, Paar, Konto, Rechten, Audit und Ziel. Er erfasst Entzug,
  Erweiterung und den zweiten Auftrag. Nach einem Konflikt bleibt der Abbruch auch bei sofortigem Aufheben wirksam.
- **P12.** `recordDelivered` trennt den Nachweis und das Kennzeichen am Paar von der Änderung am Auftrag.
  Die Unit-Fälle prüfen Kennung beim erneuten Lesen, einmalige Anlage und Zuordnung. Für P11 b und c sowie P12
  hält `AuftragssperrfolgeDurchstichTest` den Stand an PostgreSQL fest. Bei gleichzeitiger Anlage und Entzug
  prüft er beide Aufträge, die verbliebene Zuordnung, das eigene Konto und bei Active Directory die ausstehende
  Aktivierung nach der Fortsetzung. Das Ziel ist ein Speicherziel. `StandCauseUpgradePlanTest` prüft die
  Kontopositionen im historischen Profil mit und ohne Aktivierungsfeld.
- **P13.** Das Sperrintervall umfasst den Beginn der Lease und schließt ihr Ende aus. Die Tests trennen
  abgelaufene Leseversuche, eine alte Sperre, einen offenen Entzug und die reine Bestätigung des achten
  Versuchs vor dem Verifikationslesen oder vor dessen Commit. P13 belegt den gespeicherten Zähler.
  Die Sicht nach SPEC-483 nennt diesen Zähler, der Slice ändert den Port nicht.
- **P13 a.** `claim` unterscheidet eine schreibende Lease vom bloßen Abgleich. Ein Lesefehler verbraucht eine
  lesende Wiederholung. Der erste freigegebene Schreibaufruf zählt Versuch neun und löscht die Möglichkeit
  im selben Vergleich und Schreiben. Die Fälle prüfen eine erneute Unterbrechung, mehrere Sperren einer Lease,
  regulären Misserfolg, Lesegrenze, Verifikation, Verwerfen und Quarantäne.
- **P13 b.** Der Zielstand von `account-creation-upgrade` und der Ausgangsstand von `order-suspension-upgrade`
  sind bytegleich. Das zweite Paar ergänzt allein `retry_after_suspension` als optionales Boolean.
  Die Unit prüft fehlenden und leeren Wert sowie wahr. `PostgresRecordMigrationIntegrationTest` vergleicht
  den Bestandsauftrag nach beiden Schritten und den Katalog mit dem Neuaufbau.

Die Satztabelle und die Dateiliste decken den Diff. Keine DoD-Zeile übernimmt einen Ausschluss aus §1.
Die Prüfung vor der Übernahme bleibt P10 von slice-785. Bestandslauf, Drift-Prüfung, ungeklärte Ausgänge
anderer Fachdomänen und Bibliotheksumzug bleiben außerhalb. Die einmalige Ausnahme bei ausbleibender
Fachantwort betrifft andere Fachdomänen. Die Unterscheidung nach Neustart trägt slice-802 W2 mit slice-541 ZL-13.
Die Benutzeranleitung nennt den noch möglichen Aufruf nach vorheriger Freigabe und die Zählung nach dem Aufheben.

## Gegenproben und Sensoren

| Gegenstand | Geprüfter Beleg |
|---|---|
| P11 | Fehlende Mandantenprüfung, abweichende Sperrart, Freigabe eines weiteren Schreibens und Ergebnis trotz Sperre ändern Sperrprotokoll, Zahl der bearbeiteten Aufträge oder Stand. Im Konfliktfall weicht der Auftrag nach sofortigem Aufheben ab. |
| P12 | Ohne Kennung fehlt der Nachweis. Ohne Aktivierungsmerkmal meldet der Fall falsch statt wahr. Mitschreiben am Auftrag verletzt den gespeicherten Vergleichsstand. |
| P13 | Die Gegenproben zu den Intervallgrenzen und zum Versuchslimit verfehlen den erwarteten Zustand. Der frühere Zähler ergab an beiden Haltepunkten sieben statt acht. |
| P13 a und b | Auf JDK 21 und 25 jeweils 13 rote Unit-Gegenproben. Bei Verlust nach Lesefehler erfolgt nur ein Entzug, bei fehlender Zählung steht acht statt neun. Ohne den Migrationsschritt weicht die gelesene Auftragszeile ab. |
| [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Neue Fälle tragen `@spec`. `make spec-abdeckung` beendet die Erzeugung der Matrix mit null Befunden und Exit 0. |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) | Generator und PostgreSQL-Integration liefen mit PASS. Die Hashes der geänderten Einheiten stimmen mit den Protokollen überein. `make stempel-check` in den Gates nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel. |
| `make gates` | Exit 0 auf dem letzten Quellstand. Nach diesem Lauf änderten sich ausschließlich die zugehörigen Unit-Stempel und Messdateien. Der frühere Sammellauf mit erfolgreicher Integration endete bei `make solid-check` mit einem Befund. Der Gate-Lauf meldet dort null Befunde. |
| P9 | Die Messreihen und die Summen der Wartebeobachtungen passen zu §3. Kein Durchsatzmedian sank. Der Vergleich isoliert die zusätzliche Mandantenprüfung vor der Konfliktkorrektur. |

Eigene Prüfungen umfassten den Diff einschließlich `git diff --check`, die Schemavergleiche, den Abgleich
der Prüfstempel und die Auswertung der Lauf- und Fehlerbelege. Die vorliegenden Sensorausgaben deckten die
Verifikation ab. Die Rolle startete keinen eigenen Build und keine E2E-Targets.

## Findings

Keine neuen Befunde. Die Nachschau schließt F-1 bis F-3 des Code-Reviews.

**Finding-Klassen dieses Laufs:** keine.

## Ausstehend

- Die Änderungen unter `referenzanwendung/` lösen nach SPEC-542 Anm. 10 Nr. 7 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) die E2E-Läufe aus.
  Die Closure fährt die Targets nacheinander auf dem Lieferstand und hält Exit und Commit je Target fest.
- Die Closure übernimmt die Berichte, bestätigt die Gates auf dem Hauptzweig, trägt den Ausgang beider Risiken
  und den Lerneintrag ein und führt das Beobachtungsregister fort. Die drei Paarungen prüft die Wellen-Closure.

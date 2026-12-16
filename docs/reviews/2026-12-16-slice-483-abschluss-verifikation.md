# Verifikation zu Slice 483 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 483 mit Anspruchsbasis `54c088c64750ee8f49ef0f82482547d110ab5130`,
Quellstand `d15951cb9f849ea1f31c32c741f20f39db3f2a78`
und technischem Lieferstand `17950583bd6358060eacff43fddf0e9bec1a3939`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 483 §1–3 und §5–7, Slice 482 §7, Slice 350 §4 sowie
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- SPEC-256 Nr. 11, SPEC-470 Nr. 5, 6 a), 8 und 9, SPEC-446 Nr. 2 sowie SPEC-542 Anm. 10.
- [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

| Zusage | Nachweis |
|---|---|
| Gewöhnlicher Index, erste Mandantenspalte | SPEC-256 Nr. 11 und SPEC-470 Nr. 6. Die öffentliche Ableitung der Klasse `PostgresSchema` gibt den gewöhnlichen Index auf `[tenant_id, id]` tatsächlich aus. Die identische Ressource mit `[id, tenant_id]` erreicht bei unverändert gültigem Primärschlüssel die genaue Meldung zur führenden Mandantenspalte. |
| Gleichheitsindex und Ressourcenformat | SPEC-470 Nr. 6 a), Nr. 8 und Nr. 9. Ein gewöhnlicher Index über vorhandene `text,json`-Spalten erscheint im abgeleiteten Format `1.0`. In derselben Ressource macht `type: equality` die Indexart unzulässig. Das Orakel prüft Ressourcenadresse und exakte verschachtelte Ursache. Der bestehende Snapshot-Fall trägt den positiven `1.1`-Ausgabebeleg. |
| Geschlossene Menge der Constraint-Arten | SPEC-470 Nr. 5 und Nr. 9. Der vorhandene Positivfall beobachtet den ausgegebenen Fremdschlüssel der Modulressource. Ersetzt die Fixture `foreign_key` durch `probe`, prüft der neue Fall die Ressourcenadresse und den Namen des abgewiesenen Constraints in der Parserursache. |
| Typisierte Gleichheitsregel | SPEC-470 Nr. 6 a). Der reine Validator akzeptiert aus Snapshots abgeleitete Werte und `text,json` an einer gültigen Installationstabelle. Der geänderte Nutzwerttyp `text,text` und das separat umgekehrte Paar `json,text` scheitern an derselben typspezifischen Gleichheitsregel. Die Installationstabelle hält die Prüfung der Spaltenfolge frei von einer vorgelagerten Mandantenindexbindung. |
| Lokaler Fremdschlüssel und abgeleiteter ENUM-CHECK | Die gültige Zielschlüsselreihenfolge bleibt in der Fremdschlüsselressource erhalten. Die veränderte lokale Reihenfolge trifft die Mandantengrenze nach SPEC-256 Nr. 11 b). Der typisierte ENUM-CHECK ist Teil der aus Snapshots abgeleiteten Tabelle. Fehlende Spalte und falscher Spaltentyp führen im selben Validator zur Meldung mit Tabellen-, Constraint- und Spaltenname nach SPEC-470 Nr. 9. |
| Grenzen der Tags und Sensorbindung | Der Quellcommit ändert eine Unit-Datei, den Plan, den Sensorindex und die Unit-Sensorbeschreibung. Die sieben Tagverweise tragen konkrete Satzteile zur Schemaform. Die vollständigen Produktannahmen zu Mandantenbetrieb, pseudonymisierten Feldern, Ersatzpersistenz und Reproduzierbarkeit je Komposition liegen außerhalb dieser Unit-Fälle. Aus der geschlossenen Pfadliste nach SPEC-542 Anm. 10 Nr. 7 folgt kein E2E-Pflichtlauf für diesen Diff. |

## Unit-Messung, Matrix und Gegenprobe

Der veröffentlichte Ausgang aus Slice 482 zählt im PostgreSQL-Adapter 2.313 von 3.240 Unit-Zeilen
und 1.403 von 1.988 Zweigen. Bis zur Zielmarke 80 % fehlen auf diesem Stand 279 gedeckte Zeilen.

| Stand | Gedeckte Unit-Zeilen | Gedeckte Zweige | Nötige Zeilen bis 80 % | Rest |
|---|---:|---:|---:|---:|
| Slice 482 · `d119cf5b` | 2.313/3.240 | 1.403/1.988 | 2.592 | 279 |
| Slice 483 · `d15951cb9` | 2.319/3.240 | 1.413/1.988 | 2.592 | 273 |

Die Unit-Messung endete um 21:15:50 MEZ mit Exit 0. Der Rohvergleich zeigt sechs zusätzlich
abgedeckte Zeilen und zehn zusätzlich abgedeckte Zweige. Die Modulnenner und die 70-%-Untergrenze
sind in beiden Messungen gleich. Die Gate-Anzeige weist 71,5 % aus.
Der SHA-256 der archivierten Ausgangsmessung entspricht ihrem Manifest.

Der als erfolgreich protokollierte reguläre Unit-Lauf auf `d15951cb9` schreibt die Adapterstempel nach einem
beobachteten PASS je JDK. Die tatsächlichen JUnit-Ablagen weisen auf JDK 21 und JDK 25 jeweils 39 Suiten
mit 295 grün ausgeführten Adapterfällen aus. In `PostgresSchemaTest` sind alle 16 Methoden grün, darunter
die sechs neuen. Die Suiten melden null Failures, Errors und Skips. Die Vertragsprüfung meldet 558 PASS.

`make spec-abdeckung` endete auf `d15951cb9` um 21:20:28 MEZ mit Exit 0. Die Fallliste führt die
sieben neuen Zuordnungen für sechs verschiedene Unit-Methoden als PASS. In der Matrix steigen die
Unit-Zähler zu SPEC-256 von 22 auf 24 und zu SPEC-470 von fünf auf zehn. Der Gesamtbestand zählt
2.383 getaggte Fälle und 488 Positionen ohne Nachweis bei null Befunden. Der Block „Ohne Nachweis“
ist zur Anspruchsbasis bytegleich. Die beiden Spec-Kennungen tragen abgegrenzte Satzteile.

Die getrennte Gegenprobe auf demselben Quellcommit endete um 21:15:44 MEZ mit Make-Exit 2.
Sie stellt sechs Eingaben im Test auf zulässige Schemaformen zurück. Unveränderte Abweisungsorakel
verlangen weiter eine `IllegalArgumentException`. Die echte JUnit-Ablage meldet pro JDK genau sechs
`AssertionFailedError` mit `nothing was thrown`. Kein anderer Adapterfall ist rot. Die veränderten Formen
betreffen die Indexspalten, Indexart, Constraint-Art, den lokalen Fremdschlüssel sowie den Typ des
Gleichheits- und ENUM-CHECK-Felds. Die beiden regulären positiven Läufe belegen die übrigen Ausgänge.

Die Stempelvorprüfung endete um 21:16:16 MEZ mit Exit 0 und meldete den ungültigen PostgreSQL-Stempel.
Der erste anschließende Integrationsaufruf endete vor Docker mit Exit 2. Die erneute Stempelprüfung hatte
via `make test` den erzeugten Vertragsbericht entfernt. Der für die Integration nötige PASS-Bericht wurde
im folgenden Aufruf erneut ausgegeben.

Der erneute Vertrags- und Integrationsaufruf auf `d15951cb9` endete um 21:19:36 MEZ mit Exit 0.
Die archivierte native JUnit-Ablage enthält 30 Suiten mit 145 bestandenen PostgreSQL-Fällen, ohne Skips,
Failures oder Errors. Der native Adapter wurde als Stichprobe tatsächlich ausgeführt und schrieb den Eingangshash
`1ee9fe57c595d4f1d54356d38111f414bc0126feefdeb950b262ecf8875edc26`. Alle fünf Integrations- und
Generatoreinheiten melden PASS. Die Nachprüfung endete um 21:20:01 MEZ mit Exit 0 und weist alle
fünf Stempel als gültig aus.

## Liefergate und Verdikt

`make gates` endete auf `17950583` um 21:25:00 MEZ mit Exit 0. Der Gate-Stempel nennt exakt
`17950583bd6358060eacff43fddf0e9bec1a3939`. Beim unabhängigen Abgleich war der Lieferworktree sauber.
Der technische Bindungscommit enthält die erzeugte Matrix und die im Lauf geschriebenen Stempel.
Das Vollgate reproduziert 2.319/3.240 Zeilen und 1.413/1.988 Zweige. Die Doku-Prüfung meldet
null Befunde, 22 Module liegen auf oder über ihrer Untergrenze und 558 Vertragsfälle bestehen.
`make stempel-check` meldet gültige Stempel und führt keine offene Integrations- oder Generatoreinheit.

**Verdikt.** Die Lieferbedingungen aus Slice 483 §2 sind erfüllt. Die sechs neuen Unit-Methoden tragen
eng benannte Satzteile zu Schemaformen. Die Liefermessung weist für Slice 350 noch 273 gedeckte
Unit-Zeilen bis 80 % aus. Die Risikoausgänge und der Registerbezug gehen in die Slice-Closure ein.
Die Prüfung der drei Paarungen bleibt der Wellen-Closure zugeordnet.

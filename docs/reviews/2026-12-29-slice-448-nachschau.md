# Review-Report: slice-448 — 2026-12-29

**Review-Art:** Code, unabhängige Nachschau zu F-1

**Gegenstand:** slice-448, Änderung seit dem [Erstreview](2026-12-29-slice-448.md) bis einschließlich
„Zuordnungen der Ressourcenarten in beiden Initialisierern prüfen“, Baum `372ab8264f18e3fd0617e70f0eaff622dbe57579`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-29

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

- Plan slice-448 §3 N2, F-1 aus dem Erstreview, `AGENTS.md` §§3 bis 6 und `harness/README.md`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 2.
- Suche in der Spezifikation nach `objectId`, `NEW`, `ACCESS_REQUEST`, `wirksamen Brücken` und den Kennungen.
  Gelesen wurden SPEC-382 Nr. 1 h), SPEC-384 Nr. 4 e) (2) und SPEC-460 Nr. 12 d) bis f).

## Findings

Keine neuen Befunde.

| ID im Erstreview | Ausgang | Nachweis |
|---|---|---|
| F-1 | geschlossen | `make process-proof-check` erfasst die vollständige Hilfsklasse `Resource$WhenMappings` und zusätzlich `Resource.<clinit>`. Beide Gegenproben treffen auf JDK 21 und 25 jeweils nur den betroffenen Initialisierer. |

**Unabhängiger Abgleich**

Ich habe die Patches, die gebauten JVM-Körper, die Istlisten und die Befunde der vom Implementer ausgeführten
Läufe auf beiden JDKs verglichen. Die unveränderten Berichte stimmen je JDK mit dem Gate-Lauf überein.
Sein Baum entspricht dem Prüfstand.

`Resource.<clinit>` belegt `TYPED_KINDS` mit OBJECT, NEW, ALL_OF_TYPE und ANY_OF_TYPE. Der Initialisierer
der Hilfsklasse schreibt für diese vier Arten die Zahlen 1 bis 4, für TENANT die 5 und für RECORD die 6.
Der Konstruktor liest die Tabelle vor dem Sprung bei 159. Die 1 führt zur Pflicht bei 196, die 2 zur Wahl
bei 225 und die übrigen vier zur Abweisung einer vorhandenen Objektkennung bei 231.
Damit bleibt der Datensatz für ACCESS_REQUEST ohne Typ und Objekt zulässig.

| Gegenprobe | Ergebnis je JDK |
|---|---|
| OBJECT und RECORD vertauscht | Die alte Auswahl meldet keinen Befund. Die neue meldet genau `FORM` für `Resource$WhenMappings.<clinit>`. Die Feldzugriffe bei 9 und 79 sind vertauscht. |
| NEW durch RECORD in der Typmenge ersetzt | Genau `FORM` für `Resource.<clinit>`. Allein der Feldzugriff bei 24 ändert sich. |

Der Hauptkonstruktor bleibt in beiden Gegenproben gleich. Die 3955 bisherigen Formen sind erhalten.
Zu den beiden Initialisierern kommen die Hilfsklasse und ihr Tabellenfeld. Die 3959 Formen des regulären
Laufs stimmen auf beiden JDKs vollständig mit der gemeinsamen und der jeweiligen JDK-Sollliste überein.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/process-proof` | Auswahl und Sollformen decken beide Zuordnungen ab. Kein weiterer Befund. |
| `harness` | Der Eintrag für `make process-proof-check` und die Sensorbeschreibung stimmen mit der Auswahl überein. |
| `docs/plan/planning` | N2 enthält beide Zuordnungen und die zugehörigen Gegenproben. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** F-1 ist geschlossen. Der korrigierte Stand geht an die unabhängige Verifikation.

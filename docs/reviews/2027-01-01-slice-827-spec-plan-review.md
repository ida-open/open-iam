# Review-Report: slice-827, Plan und Spezifikation — 2027-01-01

**Review-Art:** Plan, dazu die geänderten Stellen der Spezifikation — gegen Lastenheft, Spezifikation, Sicht, ADRs und
den Code.

**Gegenstand:** Diff `dc1284aa9..1479f8b72`, Plan von slice-827 und `SPEC-1015`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Plan slice-827
- [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-RB-13](../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
  [LH-RB-15](../../spec/lastenheft.md#lh-rb-15--lizenz-mit)
- Spezifikation: `SPEC-059`, `SPEC-060`, `SPEC-062`, `SPEC-064`, `SPEC-065`, `SPEC-107`, `SPEC-108`, `SPEC-201`
- Code: `settings.gradle.kts`, Build-Dateien unter `blf/`, `openiam.vertragsverbraucher.gradle.kts`, `tool-pins.txt`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SPEC-1015` Nr. 4 sagt je Modul `-sources.jar` mit `META-INF/LICENSE`, die Adresse des Repositorys im POM und Gradle Module Metadata zu. Keine Zelle prüft sie, und der Nachweis nach Nr. 7 findet ihr Fehlen nicht: Gradle fällt ohne Metadaten auf das POM zurück, und V-10 bleibt grün. Ebenso ohne Zelle: der andere Ort der Ablage (Nr. 5), die Nennung ausgelassener Module (Nr. 2) und die ignorierten Dateien (Nr. 3). | Spezifikation, Zusage ohne Prüfform; [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | slice-827 §3 · Zellen V-2, V-5, V-8 und V-9; `SPEC-1015` · „sowie Gradle Module Metadata“ | ja — `make vorabversion-probe` nach dem Bau | Teilsatz ohne Zelle |
| F-2 | INFO | Ein Verbraucher mit Gradle oder Maven braucht das Übersetzungsziel der Module und eine Kotlin-Version, die ihre Metadaten liest. Beides steht im Build, der Plan nennt es nicht als Teil der Anleitung. | Maintainability | slice-827 §2 · „**Anleitung:**“ | nein | Voraussetzung nicht genannt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Modulliste | geprüft, ohne Befund: Genau die elf genannten Module haben Hauptquellen; keines hängt von einem Modul ohne Quellen ab, die transitive Auflösung ist also möglich |
| Testkit | geprüft, ohne Befund: `blf-testing` hängt zur Laufzeit allein von `blf-api` und `blf-model` ab; die Test-Fixtures sind von der Komponente ausgenommen |
| Annahme zu zwei Publikationen | bestätigt: Gradle 9.9.3 führt dafür den Abbruch „Publishing is not able to resolve a dependency on a project with multiple publications that have different coordinates“. Kein Lauf gefahren |
| Versionsschema | geprüft, ohne Befund: Ein Nachfolger hat eine höhere Commitzahl; Gradle und Maven vergleichen sie als Zahl und ordnen `0.0.0-dev` unter `0.1.0` |
| Keine Veröffentlichung | geprüft, ohne Befund: [LH-RB-13](../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith) regelt Release-Artefakte; `SPEC-1015` Nr. 1 und Nr. 6 schließen die Vorabversion als Release, Kandidat und Nachweis aus |
| Werkzeuge | geprüft, ohne Befund: Maven und JDK sind in `tool-pins.txt` gepinnt |
| Keine ADR | geprüft, ohne Befund: weder Schichtung noch Modulvertrag noch Gate geändert; beide Targets sind kein Gate |
| Decken-Regel, Liefer-Punkte, Mutationen | geprüft, ohne Befund: drei Liefer-Punkte, je Zelle eine herstellbare Mutation |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Teilsatz ohne Zelle · Voraussetzung nicht genannt

## Verdikt

**Merge-blockierend:** ja, wegen F-1; zu beheben ist allein die Zellentabelle.

**Übergabe:** Die Findings gehen an den Verfasser der Pläne, die Klassen zusätzlich in die Closure des Slice. Es folgt
höchstens eine Nachschau, sie prüft allein die blockierenden Findings.

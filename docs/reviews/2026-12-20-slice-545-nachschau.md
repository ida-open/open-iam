# Review-Report: slice-545 — Nachschau am 2026-12-20

**Review-Art:** Fokussierte Code-Nachschau zu F-1, F-2 und F-3.

**Gegenstand:** Korrektur `d5de418f7` am Stand `d15423f21` mit Hauptzweigbasis `772bc8430`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- [Erstes Code-Review](2026-12-20-slice-545-review.md), slice-545 §1–3 und `AGENTS.md` §3.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
  und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) und
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1–2.
- [Spezifikation](../../spec/specification.md), SPEC-401 Nr. 1 e) (2) und Nr. 4 a), b), g), h),
  SPEC-441 Nr. 4 f) (3). Suchgegenstände: Positionsbeleg, Eigenänderung, Versionsherkunft und Fremdänderung.

## Findings

### F-1 · HIGH · teilweise geschlossen · Fehlende Position bei identischer Speicherform

**Quelle:** SPEC-401 Nr. 1 e) (2), Nr. 4 b), g), SPEC-441 Nr. 4 f) (3).

**Pfad:** `ProcessVersionHistory.kt` · `val possible = when` und `if (id !in changed)`.

Für die eigene Instanz zieht die Historie den gebundenen Schreibschritt heran. Bei fehlendem Versionsbezug liefert
der wirksame Command-Eintrag der Instanz die infrage kommenden Felder. Der neue Fall in `ProcessOwnWritesTest`
prüft das Overlay bei vollständigem Beleg und den Herkunftsfehler bei fehlendem Feld sowie bei einem APPLIED-Alteintrag.
NO_EFFECT und eine vom Schritt unberührte Position bleiben lesbar.

**Restbefund:** Für die Schreibung einer anderen Prozessinstanz liefert die Fallunterscheidung eine leere Menge.
Bei gleicher Pseudonymform erkennt der Leser deren Positionsänderung weiterhin allein an einem vorhandenen Feldeintrag.
Fehlt dieser, ordnet N die später gelesene Position der Vorgängerversion zu und überspringt die Herkunft der Schreibung.
Auch für eine Fremdänderung verlangt Nr. 4 b) die relevanten Urheber und Nr. 4 g) die Klärung fehlender Herkunft.

**Verifizierbar:** statisch am Aufbau von `changes` und der Rückverfolgung in `foreign`. Der neue Fall mit gleicher
Speicherform prüft den fehlenden Eintrag einer eigenen Schreibung. Die Klasse erfordert die vollständige Abdeckung
von Eigen- und Fremdschreibungen einschließlich der lesbaren Bestandsformen.

### F-2 · MEDIUM · als Codebefund geschlossen

Das gemeinsame Paketgerüst führt Kopie, Regel und Branch vor beiden Befehlsvarianten aus. Der neue Rollenfall prüft
für zwei zulässige Delegaten die vollständige Zuweisungsliste und die gemeldete Identität. Im Änderungsfall prüft
er zusätzlich N und FOREIGN_CHANGE am letzten Schritt. Die Rolle hat eine leere Berechtigungsliste.

Der Markierungsfall prüft die Wahl bei hinzugekommener Identität am beschriebenen Objekt sowie Folgeanlage und
Abbruch bei fehlendem Beleg. Die Rollenwirkung für zulässige Delegaten und die Markierung im Schutzfall haben damit
jeweils ein vom Ziel abhängiges Orakel. Der Schutzfall verwendet einen Objektbefehl. Für die Abnahme sind dies
zwei getrennte Beobachtungen. Die E2E-Ausführung auf dem Übergabestand steht aus.

### F-3 · LOW · geschlossen

Die Zeichenzählung im Diff `772bc8430..d15423f21` ergab 469 hinzugefügte oder ersetzte Kotlin-Hauptquellzeilen
unter `blf/` und `iam/`. Jede dieser Zeilen hat höchstens 120 Zeichen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| blf-process, Eigenversionen und Altbefehle der Instanz | geprüft, ohne weiteren Befund |
| referenzanwendung, Eigenkopie, Zielmarkierung und positives Rollenorakel | geprüft, ohne weiteren Befund |
| blf und iam, geänderte Kotlin-Hauptquellzeilen | geprüft, ohne Befund |

`git diff --check 772bc8430..d15423f21` war erfolgreich. Der übergebene Gatelauf gilt für `62b0e1fdf`.
Der Diff von dort zum Prüfstand enthält nur Stempel und Abdeckungsmatrix. Die Nachschau war statisch.

## Summary

| Kategorie | Offene Befunde |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Offene Finding-Klasse:** Fehlende Position bei identischer Speicherform.

## Verdikt

**Merge-blockierend:** ja, F-1 für die Herkunft einer Fremdschreibung. **Übergabe:** Implementer.

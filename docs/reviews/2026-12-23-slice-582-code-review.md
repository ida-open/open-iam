# Review-Report: slice-582 — 2026-12-23

**Review-Art:** Code — gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** Zweig `slice-582`, Stand `7a54c7864`, gegen die Merge-Basis mit `main`

**Skill:** `.harness/skills/reviewer.md` Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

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

- Plan slice-582, dazu slice-530, slice-354 und slice-359
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l) und m)
- [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6,
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)
- SPEC-386 Nr. 3 bis 5, 8 und 9, SPEC-388 Nr. 1, SPEC-392, SPEC-402 Nr. 8 und 9, SPEC-304
- `AGENTS.md` (Hard Rules)
- Protokolle des Implementers zu Gates, Integration, E2E und Mutationen, nur gelesen

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die DoD verlangt `RCG-CT-01` gegen `ModelRightsChangeGuard` als bestanden, §3 und ein Test halten fest, dass (f) dort abweicht: Der Haken ist nicht wahr setzbar. Der genannte Träger slice-530 liefert (f) nicht sicher: Er begrenzt sein Ziel auf Relationsbefehle und Zuweisungsschranke, schließt `checked` beim Zurückschreiben aus und verlangt zugleich dafür einen Fall; `ModelRightsChangeGuard` und `RCG-CT-01` nennt er nicht. | SPEC-402 Nr. 9 l), SPEC-304; slice-582 §2 und §3 | Plan slice-582 · „`RCG-CT-01` besteht gegen das Double und gegen `ModelRightsChangeGuard`“ (Z. 97); Plan slice-530 · „`checked` und die Regeln beim Zurückschreiben“ (Z. 86) gegen „Zurückschreiben mit“ (Z. 119) | ja — `ModelRightsGuardContractTest` hält die Abweichung | DoD-Zeile sagt zu, was der Plan als nicht gebaut führt |
| F-2 | MEDIUM | Wird eine Berechnung abgewiesen, verwirft das Rückschreiben auch die neuen Werte der nicht rechterelevanten Attribute, der Auftrag endet trotzdem `COMPLETED`. In der Probe blieb `note` ohne Wert, bis ein weiterer Auftrag lief. Der Fehler bestand laut Quelltext der Merge-Basis schon vorher; unbekannte Urheber führen häufiger hinein. | SPEC-386 Nr. 9 a): allein „das Attribut“ wird unbestimmt; [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | `blf-engine` `RecalculationRightCheck.kt` · „if (freeRejected) after.copy(properties = before.properties)“ (Z. 153) | ja — Probe P-1; kein Fall im Bestand | Nebenwirkung einer Abweisung auf unbeteiligte Werte |
| F-3 | LOW | Die Suche bildet für jede Identität des Mandanten zuerst Rollen und vorgemerkte Beziehungen, mindestens zwei Portabfragen, und filtert danach; gezählt wird dafür ein Schritt. Bei großen Mandanten hält jede Prüfung den Rechtezähler entsprechend lange, und ein Auftrag an der Grenze wiederholt das. §6 nennt das Risiko, eine Messung hat keinen Träger: slice-359 misst andere Formen. | [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), SPEC-392 | `blf-policy` `UnknownCauseSearch.kt` · „return identities().map(subject).filter“ (Z. 46) | ja — Messung mit großem Mandanten; hier nur gelesen | Aufwand benannt, nicht gemessen |
| F-4 | LOW | Für `make recalculation-block-upgrade` liegt kein Lauf des Targets vor, und kein Fall hält die Sperre gegen eine gleichzeitige Schreibtransaktion. Die Integration deckt Übernahme, Wiederholung und den Abbruch mit Rollback, ruft aber die Klasse und nicht den Weg über Skript und Generator. | slice-582 §3 V9, §6 | `blf-persistence-postgresql` `PostgresRecalculationBlockUpgrade.kt` · „LOCK TABLE blf_recalculation_block“ (Z. 21) | ja — Probe P-3 für das Target; Sperre ungeprüft | Upgrade-Weg ohne Lauf des Targets |
| F-5 | INFO | Mehrere rechterelevante Attribute ohne Vermerk werden gemeinsam geprüft. Gibt nur eines einen Vorteil, werden alle unbestimmt und erhalten einen Vermerk. Der Plan legt das fest, es ist die sichere Seite; SPEC-386 Nr. 9 a) spricht vom einzelnen Attribut. | SPEC-386 Nr. 9 a), slice-582 §3 | `blf-engine` `RecalculationRightCheck.kt` · „if (free.isNotEmpty()) run.checkFree“ (Z. 72) | ja — Probe P-2 | Spezifikation lässt die Prüfeinheit offen |

### Proben

Wegwerf-Arbeitsbaum des committeten Stands, danach entfernt.

- **P-1:** Objekt mit den berechneten Attributen `calc` (rechterelevant) und `note` (nicht rechterelevant), Auftrag mit
  unbekannten Urhebern, Guard antwortet `OWN_ADVANTAGE_REJECTED`. Ergebnis: Auftrag `COMPLETED`, `calc` unbestimmt mit
  Vermerk, `note` ohne Wert. Gegenprobe mit `Allow`: beide Werte geschrieben.
- **P-2:** Beide Attribute rechterelevant, der Guard weist allein eine Änderung von `calc` ab. Ergebnis: eine Prüfung,
  beide Attribute unbestimmt, auch `note` mit Vermerk.
- **P-3:** `make recalculation-block-upgrade` gegen PostgreSQL 19 mit der Tabelle ohne `jobs`: erster Lauf richtet die
  Spalte ein, zweiter meldet sie als eingerichtet, beide Exit 0. Die Tabelle war leer; Bestandszeilen deckt allein der
  Integrationsfall.
- **P-4:** Probe-Merge mit `main` (`cccec450f`) und slice-566 (`2496617aa`), Konflikte zugunsten dieses Zweigs: Tests
  von `blf-policy`, `blf-engine`, `blf-testing` und `blf-process` grün, die E2E-Quellen übersetzen. Grün sind auch
  `port-signaturen-check`, `architecture-check`, `solid-check` und `process-proof-check`. Kein E2E-Lauf.

## Antworten auf die Fragen des Auftrags

1. **Umgehung:** keine gefunden. Gelesen sind gemischte Urheber, mehrere Attribute und Vermerke, Regeln ohne Weg,
   vorgemerkte und ruhende Beziehungen, Zugriffsangebote, Grenze (weist ab), Wiederholung und Zusammenlegen (vereinigt
   `unknown`).
2. **Gegenrichtung:** Entzüge und Werte ohne Vorteil werden geschrieben. Unnötig betroffen sind die Werte aus F-2 und
   F-5.
3. **Vermerk:** Schreiben, Lesen und Bestand ohne `jobs` ohne Befund. Für das Upgrade reicht der Beleg mit dem
   Negativfall der Integration und P-3; die Lücke steht in F-4.
4. **`RCG-CT-01` (f):** F-1. Kein Sicherheitsproblem: Der Guard ist strenger als verlangt, und kein Hauptcode setzt
   `onlyBy`.
5. **Läufe nach `ecff04c7e`:** reichen für das Review. Die Änderung verschiebt eine reine Funktion ohne anderes
   Verhalten; Gates, die betroffene E2E-Klasse und die passenden Mutationen liefen danach. Der volle Lauf an der
   Closure bleibt geschuldet.
6. **Tests, Kommentare, Doku:** ohne Befund außer F-1 und F-4.

**Zu den zwei Punkten des Planners**

- `rewritten` ohne Schreiber: kein Sicherheitsproblem. Ein Vermerk hält den Wert länger zurück als nötig.
- Vereinigte Urheber im Ereignis: kein Sicherheitsproblem, die Menge ist größer als die des Auftrags. Umgekehrt
  öffnete ein Verengen auf die Urheber des Auftrags eine Lücke: Liest ein Auftrag mit bekanntem Urheber eine unbekannt
  geänderte Eingabe, erfährt der Folgeauftrag an einem zweiten Objekt nur über das Ereignis von `unknown`. Der eigene
  Auftrag der unbekannten Änderung ergibt danach denselben Wert und kein Ereignis. Das ist gelesen, nicht geprobt.

**Überschneidungen**

- `main` mit slice-078: keine gemeinsame Quelldatei; die neuen Architekturregeln finden im Probe-Merge P-4 nichts.
- slice-566: Beide ändern `docs/developer/spec-abdeckung.md` (Konflikt), `harness/sensors/durchstich.md` und
  `tools/repo/ports/signaturstand.txt` (laufen zusammen). Matrix, Signaturstand und Stempel sind nach dem Merge neu zu
  erzeugen. Fachlich berühren sich beide bei Urhebern und `unknown`: slice-566 vereinigt gelesene Stände in
  Prozessschritte, dieser Slice gibt `unknown` bei `PROCESSING` weiter, ohne dort anders zu entscheiden.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api/` | geprüft, ohne Befund |
| `blf/core/blf-policy/` | geprüft, außer F-3 ohne Befund |
| `blf/core/blf-engine/` | geprüft, außer F-2 und F-5 ohne Befund; Befehle tragen nie `unknown` |
| `blf/adapters/driven/blf-persistence-postgresql/` | geprüft, außer F-4 ohne Befund |
| `blf/testing/blf-testing/` | Vertragsfälle geprüft, ohne Befund; Fixtures nur überflogen |
| `iam/application/open-iam-access/` | geprüft, ohne Befund |
| `referenzanwendung/` | geprüft, ohne Befund |
| `tools/repo/`, `repo.mk`, `harness/`, `docs/user/` | geprüft, ohne Befund |
| Inline-Suppression, Kommentare nach §3.7, Zeilenlänge in `src/main` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** DoD-Zeile sagt zu, was der Plan als nicht gebaut führt · Nebenwirkung einer Abweisung
auf unbeteiligte Werte · Aufwand benannt, nicht gemessen · Upgrade-Weg ohne Lauf des Targets · Spezifikation lässt die
Prüfeinheit offen

## Verdikt

**Merge-blockierend:** ja, allein F-1. Der Befund betrifft die Pläne, nicht den Code.

F-2 blockiert nicht, obwohl MEDIUM: Der Slice hat den Fehler nicht eingeführt, und er gibt kein Recht. Er braucht vor
der Closure eine Korrektur oder einen benannten Träger. F-3 bis F-5 blockieren nicht.

**Übergabe:** F-1 geht an den Planner, F-2 bis F-4 an den Implementer, F-5 an den Architect. Die DoD prüft der Verifier
getrennt.

# Review-Report: slice-236, Code — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-236`, Stand `ba452238742fc0689784441372ab1c9dc34dda56`, Basis `18081a85`.
Der Diff umfasst den Vorabplan `52ea8ef1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-236` §3, Bereitschaftsmatrix und [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-041, SPEC-222, SPEC-336, SPEC-352 und SPEC-403](../../spec/specification.md).
- [SPEC-411, SPEC-429, SPEC-462 und SPEC-492](../../spec/specification.md).
- [SPEC-063](../../spec/specification.md#spec-063--abi--und-versionierungsvertrag).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Eine gefüllte Bestätigungsgruppe wird auch mit `installationId` ohne Mandant akzeptiert. `SPEC-403` ordnet das Bestätigungsereignis der Änderung am Objekt des Mandanten zu. `SPEC-352` führt diese Aktion in der Liste der Installationsereignisse nicht. Das Orakel setzt die Gruppe nur mit Mandantenkennung und prüft beim Gegenfall allein die Aktion. | `SPEC-123` a), `SPEC-403` Nr. 4, `SPEC-352` Nr. 6 | `Audit.kt` · `confirmation == null || action == "CALCULATION_CONFIRMATION"` | Ja, gültigen Bestätigungsentwurf mit derselben Feldgruppe in die Installationskette umsetzen. | Aktionsgruppe ohne Geltungsraumbindung |
| F-2 | MEDIUM | Ein `RULE_PACKAGE_CHANGE` mit gefüllter `ruleApproval` und `outcome = REJECTED` ist ohne `reasonCode` konstruierbar, auch für `LOADED`. Beide Regelstellen verlangen die Fehlerkennung ausdrücklich. Der Test für `LOADED` setzt sie im Positivfall und variiert sie in keinem Gegenfall. | `SPEC-041` h) und i), `SPEC-123` a) | `Audit.kt` · `LOADED erfasst ein fehlgeschlagenes Laden` | Ja, im bestehenden abgewiesenen Entwurf die Fehlerkennung entfernen. | Pflichtangabe eines abgewiesenen Audit-Ereignisses fehlt |
| F-3 | MEDIUM | Der gemeinsame Writer-Guard weist die neuen Felder korrekt einzeln ab. Die Prüfung hält nur `decisionId` und `evaluations` dagegen. Lässt eine Änderung beispielsweise `allowlistChange` aus dem Guard fallen, akzeptiert der Bestandsschreiber einen gültigen Mandantenentwurf und bildet den Hash ohne das Feld. Das gilt auch bei der Direktfunktion und bleibt im Test grün. | `SPEC-123`, „Manipulationserkennung“, `slice-236` §3 | `SecurityTest.kt` · `unkodierte Audit-Inhalte werden vor dem ersten Anhängen abgewiesen` | Ja, den Guard eines weiteren mandantenfähigen Felds einzeln über `eventHash` und einen gemischten Batch prüfen. | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Feldformen und Abwesenheit | Zehn neue Typformen tragen die neun optionalen Felder. `AuditGap` und `UUID` werden wiederverwendet. Sortierung und Mehrzahl der Auswertungen, getrennte Entscheidungskennungen, beide Allowlist-Geltungsräume, die drei Installationsabweichungen, die drei Formen der Kettenwartung und der neutral gehaltene Ablehnungszähler entsprechen den Quellen. Bestandsentwürfe können die Gruppen weglassen. |
| Konstruktorformen | Der bisherige vollständige JVM-Konstruktor mit 13 Parametern bleibt im unveränderten Aufrufpfad und im vorhandenen Reflection-Test erhalten. Der neue delegierende 17-Parameter-Konstruktor stellt die bisherige volle Form und die synthetische Kotlin-Maske bereit. Der neue Test ruft beide Formen der 17-Parameter-Signatur auf. |
| Writer und bestehende Hashes | Der Validierungsdurchlauf geht der ersten Mutation des Logs voraus. `eventHash` verwendet dieselbe Vorprüfung über `content`. Die kanonische Ausgabe für die bisherige unterstützte Form bleibt im Diff unverändert. |
| Lokaler ABI-Umfang | Die aus der Datenklasse erzeugten JVM-Signaturen von `copy` und `copy$default` ändern sich durch die neuen Felder. Der Slice-Plan nennt für `copy` Quellaufrufe und verspricht die JVM-Form ausdrücklich für Konstruktoren. Ein früher veröffentlichter Stand, gegen den dies ein Release-Befund wäre, war für diese Prüfung nicht belegt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Aktionsgruppe ohne Geltungsraumbindung ·
Pflichtangabe eines abgewiesenen Audit-Ereignisses fehlt · Tragende Stelle ohne Fall.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-3 betreffen den typisierten Vertrag und seinen Hash-Schutz.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.

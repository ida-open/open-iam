# Review-Report: slice-442 — 2026-12-14

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen und Hard Rules. Prüfung der
geänderten Spezifikation gegen Lastenheft, ADR und Prüfform.

**Gegenstand:** slice-442, Diff `bf7a596bf..302b01664` auf `review-nachschau-slice-442`. Der Diff umfasst die
Spezifikationskorrektur `acda9aab2`. Erstbericht `2026-12-14-slice-442-review.md` auf `review-slice-442`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-14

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

- slice-442 §1, §3 und §7, Erstbericht F-1 bis F-3 und Vorbefunde aus slice-418, slice-424 und slice-441.
  slice-161 §1 bis §3 beschreibt den vorgesehenen Aufbau mit realer Policy und beobachtbarer Operation.
- `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 a), Nr. 5 und Nr. 6, `SPEC-299` Nr. 5, `SPEC-382` Nr. 3 und Nr. 8,
  `SPEC-393`, `ARC-034`, `ARC-082` und `ARC-083`.
- Lastenheft zur Autorisierung, zur Entscheidung der Policy und zum Nachweis des eigenen Adapters.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- Entscheidungen zum Policy-Vertrag, zu Stempeln, zur Herkunft der Vertragsberichte und zur Abdeckungsmatrix.
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- `AGENTS.md` §3.1, §3.5 bis §3.8 und §4. Implementer-Belege aus `.harness/state/slice-442-review-*`.

---

## Findings

Keine neuen Findings.

### Ausgang der Erstbefunde

| ID | Klasse | Ausgang am korrigierten Diff |
|---|---|---|
| F-1 | Tag nennt mehr, als der Fall prüft | Behoben für beide Tags. Der Fall am direkten Rollen-Warteschritt verlangt bei unverstrichener Zeit genau 1000 ms und die Abweisung des injizierten Timeouts als `POLICY_UNAVAILABLE`. Sein Freitext zu `SPEC-393` benennt diese Teilzusage. Der zweite Fall beobachtet bei Ausnahme, blockierendem Provider und fehlender Menge an einer gewöhnlichen und einer vorbehaltenen Aktion `POLICY_UNAVAILABLE` vor Port und Lesesicht. Er beobachtet nach Wiederkehr des Providers dessen gemeldete Rolle am Port. `SPEC-382` Nr. 3 und der Freitext benennen diesen Teilnachweis. In Fallliste und Matrix stehen die Teilnachweise, `POL-CT-20` hat dort keine Zeile. |
| F-2 | Wächter-Rand ohne Träger | Behoben für die in §3 beschriebenen Formen. Im Zustand ohne Zaun entfernt der Zeilenleser vor der Öffnungsprüfung einen geordneten oder ungeordneten Marker mit horizontalem Abstand. Im aktiven Zaun bleibt der Listenmarker Bestandteil der Zeile. Die Schließprüfung verlangt dasselbe Zaunzeichen, mindestens die Länge der Öffnung und lediglich horizontalen Leerraum als Rest. `codezaun_am_listenmarker` prüft die exakte Menge der Befunde für Codezeilen und die Falllisten- und Matrixzeile für die echte Tabelle nach der Schließung. `katalog_im_beispiel` hält fremde und kürzere Marken. `zaunmarke_nach_text` hält fehlenden Abstand und die Zifferngrenze. |
| F-3 | Satz quantifiziert weiter als sein Träger | Behoben. Die Aussage zum KDoc-Fließtext nennt allein die IAM-Verbraucher-Probe mit `OWN-ADAPTER-06`. Der ausführbare Tag steht am Testkit-Fall, der den exakten Eintrag der Ergebnisdatei prüft. |

**Rest zu F-1.** slice-442 §3 und §7 halten den vollständigen `POL-CT-20` an einer Operation mit konkreter
Policy-Umsetzung, Beobachtung von Schreibwirkung und Audit und Wiederkehr für beide Aktionsarten als verbleibenden
Vertragsnachweis fest. Der Planner trägt den Fall bei der Closure in die DoD des vorgesehenen slice-161 ein.

### Spezifikationskorrektur

`acda9aab2` präzisiert in `SPEC-545` Anm. 12 Nr. 1 a) die Textform von Öffnungs- und Schließzeilen, die bei
Katalog-Kennungen ausgewertet werden. Das trägt die Definition der Katalog-Kennung aus einer Tabelle nach
Nr. 1 b) der Entscheidung mit zeilenweiser Erkennung nach Nr. 2 a). Aus den geänderten Sätzen und der Historienzeile
folgt keine Änderung der Anforderungen an Port-Verträge, Policy oder Audit. Die Spec-Texte bleiben innerhalb der
Decken-Regel. Die vorgeschriebene Prüfform nach `SPEC-545` Anm. 12 Nr. 5 hält Öffnung, Codeinhalt,
Schließung und die wieder erkannte Tabelle jeweils am beobachtbaren Ergebnis. Die Mutationen zur Öffnung und zur
Schließbedingung lassen die zugehörigen Beispiele fehlschlagen. Die Policy-Tags folgen der Regel aus
Nr. 5 und Nr. 6, dass der Wortlaut des Tags gegen die Assertion geprüft wird.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | Geprüft, ohne Befund. Die geänderte Syntaxfestlegung hat eine Prüfform und ist mit Lastenheft und ADR vereinbar. |
| `docs/plan/` | Geprüft, ohne Befund. §3 benennt die Syntaxformen und die fachliche Grenze der Teilnachweise. §7 benennt den Rest mit vorgesehenem Träger. |
| `tools/repo/` und `tools/repo/spec-abdeckung/` | Geprüft, ohne Befund. Die Beispiele prüfen neben dem Exit auch die Fallzeilen, die Matrix und die genaue Befundmenge. Die Einzelmutationen treffen Listenmarker, Öffnungsabstand und Schließbedingungen. |
| `blf/core/blf-security/` | Geprüft, ohne Befund. Die zwei Tags passen zum jeweils beobachteten Ergebnis. |
| `iam/testing/open-iam-testing/` und `blf/testing/blf-testing/` | Geprüft, ohne Befund. Die IAM-Probe nennt ihre Kennung im KDoc-Fließtext. Die BLF-Verbraucher-Probe führt ihre Kennungen im Rumpf. |
| `harness/` | Geprüft, ohne Befund. Beschreibung und Sensorzeile begleiten die Änderung des Prüfumfangs. |
| `docs/developer/` | Geprüft, ohne Befund. Anleitung und Matrix entsprechen den Tags und der protokollierten Fallliste. Die Matrixerzeugung meldete null Befunde. |
| `stempel/` | Geprüft, ohne Befund. Die Hashes der geänderten Einheiten stehen in den Implementer-Protokollen mit `PASS`. |

Die Nachschau fuhr `make spec-abdeckung-selbsttest` mit ausgelassener Vorprüfung `build-tools-verify`. Der
ursprüngliche Aufruf scheiterte beim Schreibzugriff auf die Lockdatei im Gradle-Cache. Der Selbsttest lief mit
28 Beispielen und 58 wirksamen Mutationen durch. Die Implementer-Protokolle belegen den vollständigen
`make gates`-Lauf und die Matrixerzeugung.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die drei Klassen aus dem Erstbericht stehen beim jeweiligen Ausgang.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind für den geprüften Stand `302b01664` behoben. Der vollständige
`POL-CT-20` ist als verbleibender Vertragsnachweis an den Planner übergeben.

**Übergabe:** Verifier prüft die DoD. Der Planner übernimmt die Erstbefundklassen in die Slice-Closure und verankert
`POL-CT-20` mit dem vollständigen Orakel im vorgesehenen Trägerplan.

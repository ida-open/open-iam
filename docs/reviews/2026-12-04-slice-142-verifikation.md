# Review-Report: slice-142 (Verifikation) — 2026-12-04


**Kopf**
- **Gegenstand:** slice-142, IAM-Use-Case-Ports von Identität, Mandant, Zuordnung und Quellen.
- **Review-Art:** Verifikation (Modul 11): DoD- und Entscheidungs-Konformität plus Plan-vs-Code-Diff.
- **Verifikation:** Maschine w1. Das ist eine andere Maschine als der Bauer; Bauer und Review waren Subagenten von w3.
- **Rolle:** Verifier-Subagent (`.claude/agents/verifier`), frischer Kontext.
- **Modell:** Sonnet 5.5 (`claude-sonnet-5-5`).
- **Datum:** 2026-12-04.
- **Verifizierter Stand:** `ac0352529c3f6d4fedd9d9be4bfdf5e0082fdc1f`.
  - Das ist die Spitze von origin/main nach `git pull`.
  - Vorfahr von main: ja, es ist die Spitze selbst.
  - Nicht-Markdown-Änderungen seit diesem Stand: keine.
- **Bau und Nacharbeit:** `7f9fdb5c`, `03d42790`, `4af186ed` (Signaturen nach den Spec-Entscheiden `ea55b3cd`),
  Stempel `5fa923e6` und `32317986`.
  - Nach `4af186ed` liegt auf `ac035252` auch Code anderer Slices (slice-145 und slice-150). Der Beleg gilt für den
    Gesamtstand.
- **Review:** `2026-12-04-slice-142-review` (0 HIGH, 7 MEDIUM, 4 LOW, 2 INFO).
- **Arbeitsweise:** Wegwerf-Worktrees `../open-iam-ver142` und `../open-iam-ver142m`, nach dem Lauf entfernt. In
  `/Development/open-iam` habe ich nichts geändert, kein Commit, kein Push.

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-142`, `SPEC-301`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext**
- Plan `slice-142` §1 bis §8 im Stand von `main`, **noch nicht gekürzt**.
- Review-Report und Spec-Entscheide `ea55b3cd`: `SPEC-301` Nr. 8, `SPEC-341` Nr. 10, `SPEC-349` Nr. 7, `SPEC-366` Nr.
  10, `SPEC-104`.
- `SPEC-356`, `SPEC-358`, `SPEC-359`, `SPEC-360`, `SPEC-362` Nr. 5, `SPEC-346` Nr. 5, `SPEC-347`, `SPEC-441` Nr. 10.
- Fälle `JAV-01`, `TEN-E2E-010`, `IDN-E2E-053`, `QUE-E2E-053`.
- `AGENTS.md` §3.2, §3.7, §3.8, §4.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Belege des Bauers: `make gates` grün, drei Durchstiche auf `ac035252` (Zusage).

## Sensoren, von mir gefahren (auf `ac035252`)

| Sensor | Ergebnis |
|---|---|
| `make architecture-check` | 0 Befunde |
| `make architecture-fixtures` | grün, 29 Beispiele, 31 Befunde wie erwartet, Schlüsselprobe Exit 2 |
| `make solid-check` | 0 Befunde |
| `make docs-check-host` | 1450 Dateien, 0 Befunde |
| `make stempel-check` | Selbstprobe und Stempel gültig |
| `make test` | grün, 40 von 42 Einheiten übernommen, 2 per Stichprobe gefahren |
| `make contract-test` | PASS, 207 Fälle PASS, 0 FAIL |
| `make gates` (nur im Worktree-Stand, kein gemeinsamer Nachweis berührt) | Exit 0 |

- **Durchstiche:** nicht gefahren, wie beauftragt.
- **Zeilenlänge:** `src/main` der betroffenen Dateien hat keine Zeile über 120 Zeichen.
- **Suppression:** keine neue (`@Suppress`, `@SuppressWarnings`, `noqa`).

## Bestätigte Zeilen

**DoD-Punkt 1: Ports und Verträge in `open-iam-api`, `SOURCE_*` in `ErrorCode`** — bestätigt, mit Einschränkung V-4.
Ich habe Zeile für Zeile gegen die Spec gelesen:
- **`SPEC-301` Nr. 8** — `TenantAdministrationPort` stimmt in allen Punkten:
  - `transition` hat `tenantId` und Befehl als Text und liefert `TenantView`.
  - `suspendOwn` hat keine Rückgabe.
  - `get` und `list(context, permitted, cursor?, limit?)`, `list` ohne Voreinstellung.
  - `TenantView` ohne `locks`.
- **`SPEC-341` Nr. 10** — passt:
  - `IdentityPort` (5 Operationen), `OrganisationPort` (9) und `DormancyPort` (2) stimmen.
  - Die Ergebnistypen (`*WriteResult`, `UnitView`, `DormancyEntryView` mit `relationExists`) stimmen.
  - Kennungen sind UUID, `openingId` und `markId` sind Text.
  - `IdentityLifecycleParticipant` hat 6 Operationen mit den Parametern der Spec.
  - `IdentityRemovalParticipant` ist ein `fun interface`.
- **`SPEC-349` Nr. 7 / `SPEC-346` Nr. 5** — `PrincipalLinkPort` (8 Operationen) und `PrincipalBootstrapPort` (ohne
  Kontext, mit `TenantId`) passen. `requestedBy` und `decidedBy` sind `ActorRecord`.
- **`SPEC-366` Nr. 10, `SPEC-359` Nr. 10, `SPEC-360` Nr. 6 a)** — `SourcePort` besteht aus drei Teilen mit 7, 6 und 3
  Operationen (höchstens 11) und deklariert selbst nichts. Weiter passen:
  - Der Bericht hat 7 Ergebnisse, 10 Gründe und 5 Kennzeichen, zusammen 22 Namen in `counts`.
  - `SourceRunView` hat die Felder ohne Digests, Basiswerte und `causes`.
  - `heldValues` liefert `IamPage<HeldValue>` mit `TypedValue?`.
  - `reject` trägt `contentDigest`.
  - `runs` und `sources` sind Seiten.
- **`SPEC-358`** — `IdentitySource`, `SourceRequest`, `SourceSnapshot` und `SourceRecord` passen. Die vier
  `SOURCE_*`-Codes und die neun Codes der Eingabeprüfung stehen in `ErrorCode` und `ErrorCodeTest`.
- **`DurableMarkLedger`** — `record` und `closed` stehen in `SPEC-362` Nr. 5 a), die Lücke ist damit geschlossen.
  `payload` ist Text.
- **`TenantId`** — finale Klasse, kein `@JvmInline`, Wertgleichheit, `@JvmStatic isValid`. **`PermittedTenants`** —
  `All` und `Only`, ohne Kern-Verweis auf IAM.
- **`.a-check.yml`** — die acht Driving Ports stehen in `constructs`. Die Probe `interface SourcePortConfigurationX`
  in `open-iam-identity` ergibt `construct-leak`. Dasselbe gilt für `interface IdentityPort` und
  `TenantAdministrationPortY`.

**DoD-Punkt 2: Port-Namen ohne Spec, als Lücke benannt** — bestätigt. `DurableMarkLedger` ist inzwischen in der Spec.
Für `IdentityLifecyclePort` trägt das KDoc eine Grenze (siehe V-6).

**DoD-Punkt 4: `make gates` grün** — bestätigt durch eigenen Lauf (Exit 0).

**Review F-1 bis F-13**

| Review | Stand |
|---|---|
| F-2, F-3, F-6, F-7, F-8, F-9, F-10, F-11, F-13 | behoben, im Code belegt |
| F-5 | behoben; `slice-147` Z. 38 trägt die Portliste (Exit 2) |
| F-4 | KDoc-Grenze gesetzt, Träger offen (V-6) |
| F-1 | offen (V-1) |
| F-12 | [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ist weiter `Proposed`, Zuständigkeit Architect |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `ISO-08` und `ISO-09` sind nicht gebaut (`git grep` im Code: kein Treffer). Die Plan-Datei auf `main` führt sie aber unverändert in §1 und DoD-Punkt 3 (Z. 74) und in §3 mit „Träger: `slice-142`“. Der angekündigte Träger `slice-148` nimmt sie nicht an: §1 NICHT nennt „`ISO-08`/`ISO-09`: `slice-142`, `slice-143`; dieser Slice legt allein den Ort an“. Auf `slice-142` zeigen auch `slice-171` Z. 54, `slice-134` Z. 139 und `slice-140` Z. 53/157. `slice-163` Z. 47 sagt „`slice-134` bis `slice-143`“, `slice-143` und `slice-152` nennen sie nicht. Wird `slice-142` jetzt gekürzt, trägt niemand die Fälle (Review F-1 bleibt wirksam). | AGENTS.md §4 Verifier-Regel (DoD gegen „Benannt statt gebaut“); `SPEC-304` Nr. 1 | `slice-142` §1, §2, §3; `slice-148` §1; `slice-171` Z. 54 | ja (`git grep "ISO-08"`) | DoD sagt Ungebautes zu, Träger zirkulär |
| V-2 | MEDIUM | „Wirksame Konfiguration einer Quelle nicht lesbar“ (Lesart-Frage): Der Punkt hat keine Lesart-Kennung (kein `LF-142-n`) und keinen Eintrag in Roadmap oder Slice in `open/`. Er steht nur in `slice-142` §3 („Träger: Entscheidung des Operators“) und im KDoc von `SourcePortConfiguration`. Das Muster von `slice-094` und `LF-123-1` verlangt Kennung, Trigger und Roadmap-Zeile. Ob die Frage den Operator erreicht hat, kann ich aus dem Repo nicht bestätigen. | Skill Benannt-statt-gebaut; `slice-094` §Lesart-Fragen | `slice-142` §3, `SourcePort.kt` KDoc | ja (`git grep "LF-142"` leer) | Träger ohne Beleg |
| V-3 | MEDIUM | Benannt ohne Träger-Beleg auf `main`. Betroffen sind die sieben fehlenden Lesungen von `IdentityDirectory` („Träger `wave-005-iam`“) sowie `DormancyRecorder`, `AssignmentRevision` und `PrincipalIdentity` („`slice-143` bzw. Kern-Ports“). `slice-143` nennt `DormancyRecorder` und `AssignmentRevision` nicht. `PrincipalIdentity` trägt `slice-166` Z. 49. Für `IdentityDirectory` steht in der Roadmap keine Zeile. Der Träger steht allein in `slice-142` §3, das bei der Closure gekürzt wird. | Skill (Träger plus Trigger); `SPEC-341` Nr. 1 a), d), e) | `slice-142` §3; `slice-143`; `roadmap.md` Drift-Log | ja (`git grep`) | Benannt statt gebaut mit Träger ohne Beleg |
| V-4 | MEDIUM | DoD-Punkt 1 sagt zu: „`IdentityDirectory` … dort legt der Bau die Signaturen fest, sie gehen in den Signaturstand“. `IdentityDirectory.kt` ist unverändert (`git diff`), und es besteht noch kein Signaturstand (`slice-147`, [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)). Die Spec sagt „Die Operationen und Signaturen legt der Bau fest“. Die Zeile sagt mehr zu, als der Plan baut (§3: „keine Änderung“, fehlende Operationen benannt). Das ist ein Befund an der DoD, nicht am Code. | AGENTS.md §4 Verifier-Regel; `SPEC-341` Nr. 1 a) | `slice-142` §2 Punkt 1, §3 Z. 104/113/122 | ja | DoD sagt Ungebautes zu |
| V-5 | MEDIUM | Der Beleg der drei Durchstiche steht nur als Zusage im Auftrag, in keiner Datei. `git grep ac035252 -- docs` liefert nichts. Ich habe die Durchstiche beauftragungsgemäß nicht gefahren. Der Slice ändert Nicht-Markdown-Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` (Kotlin, Java, `.a-check.yml`), also gilt [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); AGENTS.md §6 (Beleg mit Commit) | Closure-Notiz `slice-142` §7 (noch „offen“) | nein (nicht von mir gefahren) | Durchstich-Beleg unbestätigt |
| V-6 | MEDIUM | `IdentityLifecyclePort` (`execute`, `get`, `LifecycleCommand`, `IdentityLifecycleView`) ist Bau-Setzung. Die Spec nennt die Operationen nicht, `git grep` findet die Typen weder in der Spec noch in einem Slice in `open/`. Das KDoc trägt die Grenze. §3 verspricht „der Planner legt einen Slice in `open/` an oder schließt die Zeile vor der Closure“, getan ist beides noch nicht. | Review F-4; AGENTS.md §3.7 (Grenze) | `IdentityLifecyclePort.kt`; `slice-142` §3 | ja | Handlung ohne Port nicht als Lücke benannt (Träger offen) |
| V-7 | LOW | Der JavaCallersTest-Zweig `tenantIdIsAClassWithValueEquality` prüft nur Gleichheit. Mutation M9 (`equals` liefert für jeden `TenantId` wahr) überlebt: `open-iam-api`- und `blf-api`-Tests grün. | Skill: tragende Stelle ohne Fall | `JavaCallersTest.java` | ja (Mutation) | Tragende Stelle ohne Fall |
| V-8 | LOW | `JAV-01` gleicht Operationen nach Namen ab. Eine Überladung ohne Aufruf (M10, `OrganisationPort.get(..., Int)`) bleibt grün. Dazu kommt, dass `JavaCallersTest` prüft, ob ein Teil eine Operation trägt, nicht welche. Ein Tausch gleich großer Teile bliebe grün (nur Verschieben ändert die Zahlen 7/6/3). | `SPEC-104` JAV-01 („Menge der aufgezeichneten Operationen gleicht der Menge seiner Operationen“) | `JavaCallersTest.java` `declared(...)` | ja | Tragende Stelle ohne Fall |
| V-9 | INFO | Mengen und Zählungen der Berichtstypen sind in diesem Slice ohne Fall: M7 (`EXIT_PENDING` entfernt) und M8 (`locks` an `TenantView`) überleben. Sie gehören nach Plan §1 zu `QUE-E2E-053` bzw. `TEN-E2E-010` der Umsetzung. Diese drei neuen Pflichtfälle (`TEN-E2E-010`, `IDN-E2E-053`, `QUE-E2E-053`) und `JAV-01` haben in `docs/plan/planning/` keine Kennungs-Zeile, nur die generischen E2E-Fälle von `wave-005-iam`. | `SPEC-304`; `SPEC-367` | Plan | nein | Fall ohne Träger-Zeile |
| V-10 | INFO | Die nicht gebaute Prüfung der einzelnen Portnamen in `constructs`: M16 (`DormancyPort` aus dem Muster entfernt, `interface DormancyPort` in `open-iam-identity`) bleibt in `make architecture-check` und `make architecture-fixtures` ohne Befund. Der Plan benennt das („ein Beispiel der Regel `ARCH-NEG-17` deckt sie“) und trägt es zu `slice-147`. Die Bestätigung gilt nur für die Namen als Gruppe. | `SPEC-279` Nr. 1/4 | `.a-check.yml` | ja | Benannt, Träger `slice-147` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Signaturen gegen `SPEC-301`/`341`/`349`/`366` (Parameter, Ergebnistypen, UUID, Enums, 22 Namen, `heldValues`, `sources`, `units`, `suspendOwn` ohne Rückgabe) | geprüft, ohne Befund |
| `IdentitySource` + Verträge, `PermittedTenants`, `SOURCE_*`-Codes | geprüft, ohne Befund |
| Teile ≤ 11 Operationen (`SPEC-181`), Teilnamen (`SPEC-441` Nr. 10 a) | geprüft, ohne Befund |
| Suppression, Zeilen > 120 in `src/main`, §3.7-Konjunktive in den neuen KDocs | geprüft, ohne Befund |
| Stempel von Hand, Gate-Lockerung (§3.6), `spec/` geändert | geprüft, ohne Befund (Stempel schreibt der Lauf) |
| Spec-Straten-Decken-Regel (Diff berührt `spec/` nicht) | geprüft, ohne Befund |
| `docs/user/*` | kein Widerspruch zu `transition(…, "CREATE")` und `suspendOwn` (Doku nennt keine Operation) |
| Durchstiche | **nicht geprüft** (siehe V-5) |
| `.harness/baseline/` | nicht geprüft |

## Mutationen (16 nachgefahren, im Wegwerf-Worktree, nach jedem Lauf zurückgesetzt)

| # | Mutation | Ergebnis |
|---|---|---|
| M1 | `@JvmInline` an `TenantId` (Gleichheit entfernt) | tot (`compileTestJava`: cannot find symbol, `JavaCallersTest:67,138,…`) |
| M2 | `suspend` an `suspendOwn` | tot (Übersetzung, `JavaCallersTest:64`) |
| M3 | Operation `extra` an `DormancyPort` ohne Aufruf | tot (`JavaCallersTest.dormancyPort`, Z. 115) |
| M4 | Voreinstellung `permitted = All` an `list` | tot (`keineOperationTraegtEineVoreinstellung`, Z. 203) |
| M5 | Funktion im Rumpf von `SourcePort` | tot (`sourcePort`, `sourcePortBestehtAusDreiTeilenOhneEigeneOperation`) |
| M6 | `SOURCE_COLUMN_MISSING` aus `ErrorCode` | tot (`ErrorCodeTest`, 2 Fälle) |
| M7 | `EXIT_PENDING` aus `SourceReportResult` | **überlebt** (V-9) |
| M8 | Feld `locks` an `TenantView` | **überlebt** (V-9) |
| M9 | `TenantId.equals` ohne Wertvergleich | **überlebt** (V-7) |
| M10 | Überladung `OrganisationPort.get(…, Int)` ohne Aufruf | **überlebt** (V-8) |
| M11 | `blocks` von `SourcePortLinks` nach `SourcePortRuns` | tot (Teile-Zählung 7/6/3, Z. 213) |
| M12 | 12 Funktionen in `SourcePortLinks` | tot (`make solid-check`: `MAX_FUNCTIONS_PER_INTERFACE`, `SourcePort.kt:248`) |
| M13 | `interface SourcePortConfigurationX` in `open-iam-identity` | tot (`make architecture-check`: `construct-leak`) |
| M14 | `interface IdentityPort` und `TenantAdministrationPortY` in `open-iam-identity` | tot (`construct-leak`, 2 Befunde) |
| M15 | `DormancyPort` aus `constructs` entfernt, Probe-Deklaration | **überlebt** (`architecture-check` und `architecture-fixtures` grün; V-10) |
| M16 | Basislauf unmutiert (Kontrolle) | grün |

Zwei Läufe zu M12 und M13 sind als „M12 Teile-Verschiebung“ und „M13 solid-check“ gezählt. Der erste Versuch mit 6
Zusatzfunktionen (3+6 = 9) lag unter der Grenze und zählt nicht. Der gültige Lauf hat 12 Funktionen. Die Mutationen M1
bis M5 sind genau die drei Gegenproben aus `JAV-01` plus die Reihenfolge-/Teile-Regeln.

Die Mutationsläufe fuhren mit `GTASKS=:open-iam-api:test` in einer Kopie von `gradle.sh`. Die Stempel-Stichprobe darin
endete jeweils mit ERROR, weil das Task-Filter sie stört. Das betrifft nur den Wegwerf-Worktree und lässt das
Gradle-Ergebnis unberührt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 (V-1 bis V-6) |
| LOW | 2 (V-7, V-8) |
| INFO | 2 (V-9, V-10) |

**Zählung:** 10 Befunde.

**Verdikt:** Der Code erfüllt DoD-Punkte 1, 2 und 4 und den Entscheid-Stand. Er ist nicht beanstandet, alle Sensoren
sind grün, die Mutationen töten die tragenden JAV-01-Fälle.

Die Closure ist **noch nicht freigegeben**, aus Gründen, die der Planner schließt, nicht der Code:
1. Der Plan ist wie gekürzt angekündigt noch nicht gekürzt (DoD-Punkt 3, V-1) und die DoD-Zeile zu `IdentityDirectory`
   sagt mehr zu als gebaut (V-4).
2. Der Träger für `ISO-08` und `ISO-09` ist nicht `slice-148`. Dessen Text und `slice-171`, `slice-134`, `slice-140`
   und `slice-163` zeigen auf `slice-142` zurück. Der Planner muss einen Träger tatsächlich eintragen (V-1).
3. Die Träger für V-2, V-3 und V-6 (Lesart-Frage, `IdentityDirectory`-Lesungen, `DormancyRecorder`,
   `AssignmentRevision`, `IdentityLifecyclePort`-Zeile) müssen in Roadmap, Slice in `open/` oder Closure-Notiz stehen.
   Dasselbe gilt für den Belegstand der Durchstiche mit Commit `ac035252` (V-5), den ich nicht bestätigen konnte.

Offen bleiben außerdem die Closure-Pflichten: §7 Notiz mit Lerneintrag, Beobachtungs-Register, Ausgang für jedes
Risiko aus §6.

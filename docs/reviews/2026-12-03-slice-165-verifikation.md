# Review-Report: slice-165 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan, `SPEC-236` Nr. 8, `SPEC-241` Nr. 2 b),
`SPEC-441` Nr. 2 g) und die Entscheidungen; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-165 auf dem Zweig `slice-165`, Spitze `7b777872` (`origin/slice-165`); Bau `aaae541b` bis
`e3b75fae` mit Merge von `main`, Einarbeitung `cfdf30a6` (Review F-1 bis F-5), Stempel `d6f2148e`, `7b777872`;
Review-Report `2026-12-03-slice-165-review` (0 HIGH, 2 MEDIUM, 1 LOW, 2 INFO). Die Spezifikation habe ich von
`origin/main` gelesen (`4b4efe91`); `spec/` ist dort gleich dem Zweig (`git diff HEAD origin/main -- spec` leer).

**Skill:** `.claude/agents/verifier` (Modul 11) · Gleiche Maschine, anderer Kontext (frischer Lauf; Worktree
`open-iam-slice-165` nur lesend, Mutationen in einer Wegwerfkopie des committeten Stands unter dem Scratchpad, nie im
Arbeitsbaum). **Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-165`, `SPEC-236`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-165 (§1 bis §8), insbesondere §3 „Festlegung gegen Form“, „Fälle und die Mutation“ und „Benannt
  statt gebaut“ (G-165-1, -3, -4, -5); Report der Geschwister-Slice slice-138 (Lücken G-2, G-3)
- [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope)
- `SPEC-236` Nr. 1 bis 8, `SPEC-241` Nr. 2 b), `SPEC-441` Nr. 2 g) und Nr. 4 d), `SPEC-500` (`VLT-CT-06`)
- [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [`ADR-0060`](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `AGENTS.md` (§3.7, §3.8, §4, §6)

**Läufe dieses Verifiers (alle auf `7b777872`, Arbeitsbaum sauber vor und nach den Läufen):**

- `make gates` Exit 0 (BUILD SUCCESSFUL; `contract-test`: Status PASS, 160 Fälle PASS, 0 FAIL; `stempel-check`:
  Selbstprobe und Stempel gültig; `git status` nach dem Lauf leer, die Stempel im Commit sind die des Laufs).
- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`: je Exit 0 (Compose-Projekte angelegt,
  Gradle-Tests mit den Tags gefahren, BUILD SUCCESSFUL), nacheinander, auf diesem Stand
  ([`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- Zwei Mutationen als Stichprobe (Wegwerfkopie, `tools/repo/gradle.sh test` ohne Stempel-Übernahme, siehe unten).
- `make docs-check-host` vor dem Commit dieses Reports: 0 Befunde (Zeile unten).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

Kästchen im Plan nicht gesetzt (Aufgabe des Implementers bzw. der Closure).

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Signaturen von `PseudonymVault` und `PseudonymKeyProvider` gleich der Festlegung; Abweichungen nachgezogen, Übereinstimmung belegt | bestätigt | `PseudonymVault.kt` und `PseudonymKeys.kt` gegen `SPEC-236` Nr. 8 (Spec von `origin/main`) Zeile für Zeile: `find`, `get` `VaultEntry?`; `insert`, `addRef`, `release`, `reseal` `Unit`, `reseal` mit `lookups: List<VaultLookup>`; `eraseTenant(tx, tenantId, limit: Int): Int`; `activeKeyId` `String`, `keyState` `PseudonymKeyState` ohne `?`. Plan §3 „Festlegung gegen Form“ belegt je Stelle a) bis h) mit Kennung und trennt Abweichung (c, d, g, h) von Gleichstand (a, b, e, f). KDoc nennt Abweisung, Unbekanntes und Ausnahmen im Indikativ |
| 2 Je festgelegtes Verhalten ein Fall, grün gegen konformes, rot gegen verletzendes Double (`PseudonymDefect`); die Fälle, die bisher jede Ausnahme hinnehmen, prüfen die festgelegte Form | bestätigt, mit V-1 und V-4 | Doppeltes `insert`: `VLT-CT-02`, `ISO-04` (`expectUniqueness` prüft Typ, Code, `typeId`, `attributeId`), Einbauten `VAULT_DUPLICATE_*`; unbekannter Eintrag: `VLT-CT-06` mit `VAULT_ADDREF_UNKNOWN_SILENT`, `VAULT_RESEAL_UNKNOWN_SILENT`, `VAULT_RELEASE_UNKNOWN_THROWS`, `VAULT_GET_/FIND_THROWS_FOR_UNKNOWN`, `VAULT_GET_PLACEHOLDER_FOR_UNKNOWN`; `activeKeyId` ohne aktiven und `keyState` unbekannt/fremd/vernichtet: `PKP-CT-05` mit `ACTIVE_KEY_*` (vier) und `KEY_STATE_*`. Alle im Plan genannten Einbauten stehen im Enum `PseudonymDefect` und in `PseudonymViolationTest` (Suche je Name: je 1 Treffer); `PseudonymViolationTest` ist unter `make gates` grün, also färbt jeder Einbau genau die genannte Fallmenge. Rest der „Hinnahme“: V-1, V-4 |
| 3 `make gates` grün | bestätigt, selbst gefahren | Exit 0 auf `7b777872`, siehe Läufe |
| 4 Review durchgeführt, Report liegt vor | bestätigt | `docs/reviews/2026-12-03-slice-165-review.md`, 0 HIGH, 2 MEDIUM, 1 LOW, 2 INFO; Ausgang je Finding unten |
| 5 Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | `docs/user/eigenen-adapter-schreiben.md` nennt `find`/`get` `null`, Abweisung `UNIQUENESS_VIOLATED` mit `typeId`/`attributeId`, `addRef`/`reseal` Ausnahme, `release` Erfolg, `eraseTenant(…, limit)` mit Zahl, `activeKeyId` wirft, `keyState` wirft für Fremdes; deckt sich mit `SPEC-236` Nr. 8; keine Zahl aus dem Bestand neu genannt |
| 6 bis 9 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; die zwei Risiken in §6 tragen „bei Closure“ statt eines Ausgangs; das Kästchen setzt der Träger mit der Closure; kein Befund vor der Closure |

## Review F-1 bis F-5: tatsächlich behoben?

| Finding | Urteil | Beleg |
|---|---|---|
| F-1 (MEDIUM) `ISO-01`, `ISO-02`, `ISO-06` nehmen Ausnahme für Fremdes hin | behoben, Rest benannt | `expectNone` verlangt jetzt `null`; `ISO-01` und `ISO-06` verlangen `null` für Fremdes im selben Mandanten (anderer Attributkontext, Token nur in B, Kontext von B mit `tenantId` B); Einbau `VAULT_READ_THROWS_FOR_FOREIGN` färbt `VLT-CT-01`, `VLT-CT-05`, `ISO-01`, `ISO-03`, `ISO-06` rot (Test grün). Verbleibend lax: Aufrufe, deren `AttributeContext.tenantId` vom Mandanten des Aufrufs abweicht (`expectNotFound`); als G-165-5 benannt, siehe V-1 |
| F-2 (MEDIUM) G-165-2 ist keine Lücke, Fall fehlt | behoben | `keepsAnOwnLookup` in `VLT-CT-04` (`reseal` mit behaltenem und neuem Suchschlüssel, `find` unter beiden); Einbau `VAULT_RESEAL_REJECTS_OWN_LOOKUP` färbt `VLT-CT-04` rot; G-165-2 aus §3 entfernt, Tabelle „Fälle“ führt die Zeile f) mit `SPEC-241` Nr. 2 b) |
| F-3 (LOW) KDoc sagt für `addRef` mehr als der Fall | behoben | KDoc von `expectUnknown` und `unknownEntriesAndTheLimitOfErase`: die Meldung von `reseal` nennt weder Siegelung noch Suchschlüssel; „`addRef` übergibt keinen von beiden“ |
| F-4 (INFO) Lückenliste enthält Lesarten, die die Spec trägt | behoben, Rest in V-1 | G-165-4 auf „mehrere mögliche aktive Schlüssel desselben Zwecks“ verengt; ruhend und vernichtet jetzt Fall (`namesNoActiveKeyForARetiredOrDestroyedKey`, `ACTIVE_KEY_IGNORES_RETIREMENT`, `ACTIVE_KEY_IGNORES_DESTRUCTION`); G-165-1 und G-165-3 bleiben als Lücken an den Architect |
| F-5 (INFO) kein Einbau für `find`/`get` | behoben | `VAULT_GET_THROWS_FOR_UNKNOWN`, `VAULT_GET_PLACEHOLDER_FOR_UNKNOWN`, `VAULT_FIND_THROWS_FOR_UNKNOWN`, `VAULT_READ_THROWS_FOR_FOREIGN` im Katalog und in `PseudonymViolationTest` mit Fallmengen; Test grün |

## Benannte Lücken (Plan §3 „Benannt statt gebaut“)

| Lücke | Urteil |
|---|---|
| G-165-1 `eraseTenant` mit `limit` 0 oder negativ | benannt, kein Fall, kein Verbot im Double; die DoD sagt es nicht zu; Spec-Lücke (`SPEC-236` Nr. 8 g) und `SPEC-441` Nr. 4 d) nennen den Rand nicht) geht an den Architect |
| G-165-3 `insert` mit `refCount` 0 oder negativ | benannt, kein Fall; DoD sagt es nicht zu; an den Architect |
| G-165-4 (Teil) Wahl unter mehreren möglichen aktiven Schlüsseln | benannt; der Teil „ruhend/vernichtet“ ist als Fall gebaut und nicht mehr Lücke; die Wahl liegt hinter dem Port |
| G-165-5 Kontext mit abweichendem `tenantId` | benannt, mit V-1 |
| (G-165-2) | entfallen mit F-2, kein Verweis mehr im Plan |

Ob der Träger die Zeilen in die Closure übernimmt (Lücken G-165-1, -3, -5 als Folge an den Architect, G-165-4 als
Rest), ist heute nicht zu prüfen: §7 ist leer, die Closure legt der Träger an.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | G-165-5 nennt `SPEC-441` Nr. 2 g) (3) „nennt `AttributeContext` nicht“ und lässt `ISO-01`, `ISO-02` für Kontext mit fremdem `tenantId` „kein Ergebnis oder Ausnahme“ hinnehmen. Nr. 2 g) (3) sagt allgemein „Trägt ein Argument einer Operation selbst einen Mandanten (…, ebenso ein Datensatz mit `tenantId`), ist er gleich dem `tenantId` des Aufrufs“; sonst `ScopeViolation`. Trägt die Regel auch für den Tresor, wäre eine Ausnahme vorgeschrieben und „oder `null`“ zu weit; trägt sie nicht, ist es eine Lücke. Beides bleibt offen, die DoD-Zeile 2 („prüfen die festgelegte Form“) reicht über das Gebaute hinaus. | `SPEC-441` Nr. 2 g) (3); `SPEC-236` Nr. 8; Plan §2 Punkt 2, §3 G-165-5 | `PseudonymVaultContract.kt` · „expectNotFound(\"get unter A mit dem Kontext von B\")“, „expectNotFound(\"find unter A mit dem Kontext von B\")“ | nein — Spec-Frage; Mutation „Double liefert für fremden Kontext einen Eintrag“ wird rot, „liefert `null` statt `ScopeViolation`“ bleibt grün | Lückenliste enthält Lesart, die die Spec möglicherweise trägt |
| V-2 | LOW | Das KDoc von `expectNone` sagt „für einen Aufruf, der keinen Eintrag liefern darf: ohne Ergebnis oder mit Ausnahme“; die Hilfe verlangt seit `cfdf30a6` allein `null` (`get(...) == null`), eine Ausnahme bricht den Fall. Das KDoc beschreibt den früheren Zustand. | `AGENTS.md` §3.7 (Kommentar nennt, was die Stelle hat) | `PseudonymVaultContract.kt` · „Wie [get], für einen Aufruf, der keinen Eintrag liefern darf: ohne Ergebnis oder mit Ausnahme.“ | nein — kein Gate liest Kommentare | KDoc sagt weniger streng als der Fall |
| V-3 | LOW | Plan §3, Tabelle „Fälle“, Zeile b) nennt `ISO-02` als Fall der Einbauten `VAULT_GET_/FIND_THROWS_FOR_UNKNOWN` und `VAULT_READ_THROWS_FOR_FOREIGN`; in `PseudonymViolationTest` färbt keiner dieser Einbauten `ISO-02` rot (`ISO-02` fährt `find` nur mit dem Kontext von B unter A, `expectNotFound`, G-165-5). Die Tabelle sagt mehr zu, als der Katalog hält; die Zeile nennt zudem `VLT-CT-06` ohne Einbau, der es allein rot färbt (`VAULT_GET_THROWS_FOR_UNKNOWN` färbt es zusammen mit anderen). | Plan §3 gegen `PseudonymViolationTest` | Plan · „`VLT-CT-06`, `ISO-01`, `ISO-02`, `ISO-06`“; `PseudonymViolationTest.kt` · „VAULT_READ_THROWS_FOR_FOREIGN“ mit `ISO-01`, `ISO-03`, `ISO-06` | ja — Zeile des Plans gegen die Fallmengen des Tests gelesen | Plan-Tabelle nennt Fall, den kein Einbau rot färbt |
| V-4 | LOW | `ISO-03` (`changesStayInTheTenant`) ruft `addRef`, `release` und `reseal` unter A für ein Token, das nur B trägt, mit `runCatching` und wertet das Ergebnis nicht aus. Mit `context(A)` (Mandant gleich) ist das nach `SPEC-236` Nr. 8 d) und e) ein unbekannter Eintrag mit festgelegter Form; der Fall nimmt dort weiter „jede Ausnahme“ und jeden Erfolg hin. `VLT-CT-06` prüft dieselbe Form für den eigenen Mandanten und hält die Zusage in Summe; die Lücken-Liste nennt diese Hinnahme nicht (G-165-5 gilt dem `tenantId` des Kontexts). | `SPEC-236` Nr. 8 d), e); Plan §2 Punkt 2 | `PseudonymVaultContract.kt` · „runCatching { unitOfWork.inTenant(A) { tx -> vault.addRef(tx, A, c, \"t-only-b\") } }“ | ja — Mutation im Klon: `addRef` für ein Token nur in B gelingt unter A still und ändert B nicht; `ISO-03` bleibt grün, `VLT-CT-06` färbt es (nicht gefahren) | Fall nimmt die Form hin, die die Spec festlegt (durch Nachbarfall gedeckt) |
| V-5 | INFO | Der Beleg gilt für `7b777872`. `origin/main` liegt drei Commits davor (`2a389529`, `6783276b`, `4b4efe91`, Einarbeitung und Stempel von slice-139); sie berühren Dateien von `blf-testing` (`MemoryEngineContracts.kt`, `EngineDefect.kt`, `MemoryBroker.kt`, `MemoryObservability.kt`, `MemoryProcessEngine.kt`), keine Datei von slice-165; `spec/` ist gleich. Nach dem Zusammenführen ändern sich Eingang und Stempel von `blf-testing`; ein Lauf `make gates` und die drei Durchstiche auf dem Merge-Stand sind der Beleg der Closure (`AGENTS.md` §6: Beleg nennt einen Commit auf dem Hauptzweig). | `AGENTS.md` §6 · „Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“ | `git log HEAD..origin/main` | ja — `git diff --stat HEAD origin/main` | Beleg auf Zweig-Spitze, `main` seither weiter |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spec-Treue `blf-api` gegen `SPEC-236` Nr. 8 (von `origin/main`) | geprüft, ohne Befund: Signaturen, Rückgaben und Aufruf-Formen a) bis h); „Ausnahme ohne festen Typ“ und „Meldung trägt weder Klartext noch Schlüsselmaterial“ stehen im KDoc des Ports |
| `SPEC-241` Nr. 2 b) (`reseal` mit behaltenem Suchschlüssel) | geprüft, ohne Befund: Fall `VLT-CT-04` und Einbau decken die Stelle; die Doku nennt sie nicht, sagt aber nichts Falsches |
| `SPEC-500` `VLT-CT-06` und `SPEC-236` Nr. 1 c) `PKP-CT-05` gegen die Fälle | geprüft, ohne Befund: Aufbau und Orakel der Zeilen sind abgedeckt (unbekannt: `null`, Ausnahme ohne Änderung, Erfolg ohne Wirkung; `reseal` auf Suchschlüssel eines anderen; `limit` kleiner, wiederholt, zuletzt 0; `activeKeyId` ohne aktiven nie `null`/leer; `keyState` unbekannt/fremd wirft, vernichtet mit `destroyedAt`) |
| „Ausdrücklich NICHT“ (Plan §1) und Vorgänger-Grenzen | geprüft, ohne Befund: keine Spec-Stelle, kein Persistenz-Adapter, keine Rückführungs-/Lauf-Kennungen (`slice-166`) im Diff; keine DoD-Zeile sagt `limit` 0, `refCount` 0, die Wahl unter mehreren aktiven oder Schlüsselmaterial in der Meldung des Schlüsselsatzes zu |
| „Gemessen vor dem Code“ gegen Bestand (`AGENTS.md` §4) | geprüft, ohne Befund: kein Aufrufer von `eraseTenant`/`keyState` außerhalb von `blf-testing` (Review hat gesucht, `make gates` übersetzt alle Artefakte grün); keine Target-Zeile und keine Sensor-Beschreibung geändert, keine Zahl aus dem Bestand neu in Doku oder Beschreibung |
| Mutation M1 (Wegwerfkopie): `addRef` für einen unbekannten Eintrag kehrt unbedingt still zurück (Einbau des Katalogs ohne Bedingung im konformen Double) | geprüft: rot — `ContractGateTest` „jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble“ schlägt an, dazu 14 Fälle von `PseudonymViolationTest`; 661 Tests, 15 fehlgeschlagen. Der rot werdende Fall ist im Log nicht namentlich genannt; ich nehme `VLT-CT-06` an, belegt ist es nicht |
| Mutation M2 (Wegwerfkopie): `keyState` des konformen Doubles meldet `destroyedAt = null` für vernichtete Schlüssel (kein Einbau des Katalogs) | geprüft: rot — `PKP-CT-05` „keyState nennt für den vernichteten Schlüssel … statt … mit destroyedAt“; `ContractGateTest` rot; 661 Tests, 10 fehlgeschlagen |
| Kommentare (`AGENTS.md` §3.7) | geprüft, Befund V-2; Suche nach „sonst“, „wäre“, „würde“, „früher“, „bisher“, „nachgezogen“, „Review“, `F-n`, `slice-` in neuen Kommentaren: keine Treffer; die „statt“ im Katalog `PseudonymDefect` beschreiben den Fehler des Einbaus im Indikativ, nicht eine verworfene Alternative |
| Zeilenlänge Kotlin und Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund: keine neue Kotlin-Zeile über 120 Zeichen, kein `@Suppress`, kein `@SuppressWarnings`; `make solid-check` in `make gates` grün |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: `make gates` auf dem Stand schreibt keinen Stempel um (Arbeitsbaum danach sauber), `make stempel-check` Selbstprobe und Stempel gültig; kein Hinweis auf von Hand geschriebene Stempel |
| Hard Rules §3.1, §3.3, §3.5, §3.6 | geprüft, ohne Befund: keine Host-Toolchain vorausgesetzt (Mutationen über `tools/repo/gradle.sh`), kein `git mv` im Diff von `cfdf30a6`, keine ADR und keine Spec-Stelle geändert, keine Schwelle gesenkt |
| Durchstich-Beleg ([`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | geprüft, ohne Befund: der Slice ändert Nicht-Markdown außerhalb der Ausnahmen; drei Targets Exit 0 auf `7b777872` (Rest in V-5) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Lückenliste enthält Lesart, die die Spec möglicherweise trägt · KDoc sagt weniger
streng als der Fall · Plan-Tabelle nennt Fall, den kein Einbau rot färbt · Fall nimmt die Form hin, die die Spec
festlegt (durch Nachbarfall gedeckt) · Beleg auf Zweig-Spitze, `main` seither weiter

## Verdikt

**Verifiziert:** ja, mit Auflagen — DoD-Punkte 1 bis 5 halten gegen Code, Plan und Spezifikation von `origin/main`;
Review F-1 bis F-5 sind behoben; `make gates` und die drei Durchstiche sind auf `7b777872` Exit 0; zwei Mutationen
außerhalb des Katalogs färben Fälle rot.

**Merge-blockierend:** nein für den Zweigstand. Die **Closure** braucht: Beleg auf dem Merge-Stand (V-5); §7 mit den
Lücken G-165-1, -3 und -5 als Folge an den Architect (V-1) und G-165-4 als Rest; Ausgang der zwei Risiken in §6
(erstes: eingetreten oder entfallen — kein Adapter außerhalb von `blf-testing` hat eine Form übernommen; zweites: die
Stellen haben Fälle, Rest G-165-1, -3, -5); DoD-Punkte 6 bis 9 durch den Träger.

**Übergabe:** V-1 geht als Frage an den Architect (gilt `SPEC-441` Nr. 2 g) (3) für `AttributeContext` des Tresors,
und welche Form ist dann festgelegt: `ScopeViolation` oder `null`); V-2 und V-3 sind Nachzug an KDoc und Plan, V-4
an den Fall oder die Lückenliste; V-5 ist Beleg-Pflicht der Closure. Die Finding-Klassen gehen in die
Slice-Closure §7. Diese Verifikation ersetzt weder Review noch Validierung.

# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Nachschau

**Review-Art:** Spec-Review, Nachschau nach Ende-Regel 4 des Leitfadens. Sie prüft allein, ob die HIGH und MEDIUM des
Gebiets aus dem ersten Lauf (`2026-11-30-slice-013.md`) und dem Folgelauf (`2026-11-30-slice-013-folgelauf.md`)
behoben sind und ob die im Slice geänderten Stellen Neues brechen. Kein zweites volles Review.

**Gegenstand:** Arbeitskopie auf `ab8cdcd` (`main`), nicht festgeschriebene Änderungen und unversionierte Dateien.

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

- Plan `slice-013-review-autorisierung-audit-mandanten` mit „Korrektur nach Review und Folgelauf“ und Nachtrag
- beide Berichte; Entscheidungen des Nutzers, wie im Auftrag der Nachschau genannt (H-2, H-3, H-4, H-7, F2-H-1 bis
  F2-H-3, Token-Schlüssellänge, die beiden Audit-Ausnahmen, Online-Aufbewahrung)
- Diff von `spec/` (Lastenheft und Sicht vollständig, Spezifikation satzweise je Abschnitt), von `docs/plan/adr/`,
  `docs/user/`, `docs/referenzanwendung/` und `docs/plan/planning/`; die berührten Abschnitte, soweit eine Prüffrage
  es verlangt, im ganzen Wortlaut

## Frühere Findings

### HIGH

| Früher | Stand | Beleg |
|---|---|---|
| H-1 | behoben | Untergrenze 12 Monate in `SPEC-191`, `SPEC-192`; `SEC-13` (h), (i) |
| H-2 | behoben | `AUDIT_CHAIN_REMOVED` im Audit der Installation, in derselben Transaktion (`SPEC-123` e)); `SEC-13` (j) |
| H-3 | behoben | `destroyKeys`, `keys`, `keyDestructionPending` (`SPEC-236`, `SPEC-301` Nr. 5 e)); `PKP-CT-04`, `TEN-E2E-004` |
| H-4 | behoben | Sperre beim Anwenden vor der Annahme von Anfragen (`SPEC-301` Nr. 7); `TEN-E2E-006` |
| H-5 | behoben | Bestand mit Zustand und Länge, Abgleich durch das Framework; Rest siehe NS-M-1 und NS-M-2 |
| H-6 | behoben, Korrektur bricht | Kein zweites Token mehr (`lookups[]`, `SPEC-237` Nr. 4); die zugleich eingeführte Regel zum fehlenden Schlüssel widerspricht dem, siehe NS-H-1 |
| H-7 | behoben | `POST /v1/objects/search`, `GET` nach pseudonymisiertem Attribut abgewiesen (`SPEC-238` Nr. 3 a), `SPEC-496`); Rest siehe NS-M-4 |
| H-8 | behoben | `proposedProtected` (`SPEC-382` Nr. 1 h)); `POL-CT-19`, `PSEUDO-E2E-005` |
| F2-H-1 | behoben | `SPEC-452` Nr. 2 j) und k), `identifyingFields`; Rest siehe NS-M-6 |
| F2-H-2 | behoben | `SPEC-425` Nr. 3; `approvalStages` führt eine bis drei Stufen (`SPEC-308` Nr. 1 c)), der leere Fall besteht nicht |
| F2-H-3 | behoben | `SPEC-425` Nr. 3 d); `GOV-E2E` mit direktem Entfernen, zweitem Principal und späterem Verbot |

### MEDIUM

M-1 bis M-15 und F2-M-1 bis F2-M-9 sind behoben; offen ist keines. Die ergänzten Pflichtfälle zu M-10 bis M-15 und
F2-M-3 bis F2-M-9 stehen in den Katalogen. M-9 ist durch die Entscheidung zur Schlüssellänge ersetzt. F2-X-1 und
F2-X-2 stehen in §6 von `slice-014` und `slice-017`.

## Neue Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS-H-1 | HIGH | Eine Instanz ohne den neuen Schlüssel muss nach `SPEC-236` Nr. 5 mit `PSEUDONYMIZATION_UNAVAILABLE` scheitern, sobald der gemeinsame Stand ihn führt; der Migrationsauftrag entsteht erst mit diesem Stand. Lastenheft, `SPEC-237` Nr. 4 und `PSEUDO-E2E-014` verlangen für genau diese Instanz, auch während des Laufs, eine gelungene Anlage (stabil: `UNIQUENESS_VIOLATED` aus dem Index). Eine Umsetzung kann nicht beides erfüllen; vor dem ersten Abgleich hängt das Ergebnis vom Zeitpunkt ab. [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md) und `docs/user/pseudonymisierung.md` sagen das Gelingen zu. | P1 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary (gleichzeitige Anlage beim Schlüsselwechsel) | `spec/specification.md` · „ein Schlüssel, den das Framework ohne `destroyedAt` führt“ gegen „von denen eine den neuen Schlüssel noch nicht sieht“; `spec/lastenheft.md` · „auch während der Migrationsauftrag läuft“ | nein — erst der Pflichtfall am Code | Fail-closed-Regel widerspricht dem Fall, für den die Korrektur gebaut ist |

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS-M-1 | MEDIUM | Der Abgleich ist an seinen Randfällen offen. Eine Instanz mit älterem Bestand nennt den früheren Schlüssel als aktiv; ihr Abgleich schreibt den Stand zurück und legt Läufe an, im Wechsel mit den anderen, entgegen „genau einmal“. Ob er für gesperrte, zu löschende und gelöschte Mandanten läuft, steht nirgends: Er kann den vom Löschlauf entfernten Stand neu erfassen, und `DESTROYED` entsteht in Abgleich und letzter Transaktion des Löschlaufs zweimal. | P1 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [`LH-FA-37`](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | `spec/specification.md` · „Er erfasst jede Änderung genau einmal“ (`SPEC-236` Nr. 4); „je genannten Schlüssel“ (`SPEC-301` Nr. 5 e)) | nein | Abgleich ohne Festlegung für abweichende Sichten und Mandantenzustände |
| NS-M-2 | MEDIUM | `PSEUDONYM_KEY_CHECK_INTERVAL` hat eine Untergrenze und keine Obergrenze. Mit einem sehr großen Wert entstehen `PSEUDONYM_KEY_CHANGE` und `REKEY_VAULT` erst bei der nächsten Initialisierung: Ein kompromittierter Tresorschlüssel wird still nicht abgelöst (Klasse von H-1 und M-3). | P2 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Rückführung | `spec/specification.md` · „60 s (mindestens 1 s)“ (`SPEC-495`) | nein | Schutzwirkung an einem Wert ohne Obergrenze |
| NS-M-3 | MEDIUM | Die Absenkung geht „an die Initialisierung“, ohne dass eine Schnittstelle sie trägt: Weder `SPEC-480` Nr. 5 noch `InitializationParticipant` nennt, wie der Kern Aussteller, Wert, Begründung und Mandanten des Ausstellers erhält, wie der Adapter von der Erfassung erfährt und woher `CREATE` die Abweichungen nimmt. Es fällt auf 3000 Bit zurück, also geschlossen; ein Prozess ohne den Adapter legt aber einen Mandanten ohne das Ereignis an, während ein anderer die kurzen Schlüssel annimmt. | P1 · [`LH-FA-24`](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i); Beobachtung `zugesagte-handlung-ohne-port` | `spec/specification.md` · „die ihn nicht an die Initialisierung übergibt“ (`SPEC-480` Nr. 6 c)) | nein | Zugesagte Handlung ohne Port |
| NS-M-4 | MEDIUM | `GET /v1/objects` soll nach den Berechtigungsschritten abgewiesen und auditiert werden, doch `AttributeQuery`, „die einzige“ Signatur, führt nicht, dass der Wert aus der Adresse kam. Ebenso offen ist, wie die Abweisung eines Query-Parameters an `POST /v1/objects/search` ins Audit kommt; kein Pflichtfall prüft diesen Aufruf, obwohl das Kriterium (Suchwert in der Adresse) das Audit verlangt. | P1, P4 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `spec/specification.md` · „ein Query-Parameter ist `SCHEMA_VALIDATION_FAILED`“ (`SPEC-496`); „diese Signatur ist die einzige der Operation“ | nein | Zugesagte Handlung ohne Port |
| NS-M-5 | MEDIUM | Zugesagt ist ein Audit-Ereignis je Abweisung mit abschließend genannten Ausnahmen. Die Abweisung eines Ausstellers, der für den Mandanten nicht gilt, geschieht im Driving Adapter ohne Sicherheitskontext und vor dem Port (`SPEC-480` Nr. 5, `SPEC-300` Nr. 2 e)); sie steht in keiner Ausnahme und kann kein Ereignis erzeugen. | P1 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | `spec/lastenheft.md` · „Ausgenommen sind allein Aufrufe, die ohne Wirkung vor jedem Datenzugriff abgewiesen werden“ | nein | Zusage weiter als der Weg, der sie erfüllt |
| NS-M-6 | MEDIUM | Bei nachträglich pseudonymisiertem Kennungsfeld endet ein Auftrag, der „anlegt oder ändert“, vor dem Zielaufruf; ein Entzug „wirkt weiter“. Für einen Auftrag mit Entzug und Änderung sagen `SPEC-452` Nr. 2 k) und `SPEC-239` Nr. 2 b) (Entzug zuerst) Verschiedenes; `PSEUDO-E2E-007` prüft allein Anlage und reinen Entzug. Nach der engen Lesart bleibt die Zuordnung bis zur neuen Abbildung bestehen. | P1, P4 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `spec/specification.md` · „Ein Auftrag, der ein Zielobjekt anlegt oder ändert, endet vor dem Zielaufruf“ | nein | Entzug neben Änderung ohne Festlegung und Pflichtfall |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS-L-1 | LOW | `iam.tenant.erasure.pending` fehlt in der Aufzählung der Momentwerte des Observability-Ports. | Maintainability | `spec/specification.md` · „Momentwerte (`gauge`)“ | nein | Aufzählung unvollständig |
| NS-L-2 | LOW | `objectRef.kind` `SECURITY_POLICY` ist „für eine TLS-Einstellung“ beschrieben; die Absenkung der Token-Schlüssel erzeugt dasselbe Ereignis, ohne dass ihr `objectRef` genannt ist. | Maintainability | `spec/specification.md` · „für eine TLS-Einstellung (`id` = Parameter)“ | nein | Aufzählung unvollständig |
| NS-L-3 | LOW | Das Lastenheft nennt weiter den „gemeldeten“ Wechsel des Schlüssels; Spezifikation und ADR sagen, dass er am Bestand erkannt wird. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `spec/lastenheft.md` · „gemeldete Wechsel des Schlüssels“ | nein | Wortlaut ohne Wirkung |
| NS-L-4 | LOW | Die Invariante der Sicht sagt „jeder Aufruf, auch ein abgewiesener“, ohne die Ausnahmen des Lastenhefts. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `spec/architecture.md` · „jeder Aufruf, auch ein abgewiesener“ | nein | Sicht weiter als der Vertrag |
| NS-L-5 | LOW | Fehlendes Komma: „gebundenem Messaging-Adapter einer globalen … TLS-Abweichung“ liest sich als ein Fall. | Maintainability | `docs/user/komposition.md` · „gebundenem Messaging-Adapter einer globalen“ | nein | Tippfehler |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS-I-1 | INFO | In der Arbeitskopie liegen neben den Korrekturen Änderungen an `slice-015` (Zustandsdiagramm) und die neuen `slice-024` bis `slice-027`; sie gehören nach §3 des Plans nicht zu `slice-013` (schon `I-3`). | `AGENTS.md` §6 Parallele Läufe | `git status` | ja — `git status` | Zwei Gegenstände in einer Arbeitskopie |

## Geprüft auf Aussperrung, stillen Ausfall, Mandantentrennung

Ohne Befund blieben:

- Sperrreihenfolge beim Entfernen der Kette (Mandant, dann Installation): keine Transaktion mit der Gegenrichtung
  gefunden.
- Aktivieren eines Modells ohne nicht aktive Identität: Der Weg über einen Principal ohne Zuordnung bleibt.
- Löschlauf, der auf die Vernichtung wartet, und wiedergekehrter Mandant: dauerhaft gesperrt mit Signal, die übrigen
  bedient; die Dauer hängt allein an Ursache bzw. Bestätigung, wie entschieden.
- Beim Entzug zählende antragstellende Person: Direktes Entfernen und Antrag verhalten sich gleich; zeitgesteuerte
  Übergänge sind nicht berührt.
- Mandantentrennung: Liste je Aussteller, `destroyKeys` und `keys` je Mandant (`PKP-CT-02`, `PKP-CT-04`),
  Ereignisse zur Absenkung allein in Ketten der Mandanten des Ausstellers.
- Mit NS-H-1 verbunden: Die Regel zum fehlenden Schlüssel verhindert heute auch, dass `REKEY_VAULT` einer Instanz ohne
  den neuen Schlüssel dessen Suchschlüssel entfernt. Eine Korrektur, die sie lockert, berührt diese Wirkung.

## Lastenheft: über die Entscheidungen hinaus geändert

Aus den Korrekturen ohne eigene Entscheidung des Nutzers, je mit dem Finding, das sie trägt:

| Änderung | Wirkung | Anlass |
|---|---|---|
| [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a): Liste der Mandanten je Aussteller | neu, stärker | M-8 |
| [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Policy erhält vor dem Speichern weder Klartext noch Pseudonym | neu, weist mehr ab | H-8 |
| [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Kriterium gleichzeitige Anlage, rückführbar | neu; siehe NS-H-1 | H-6 |
| [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h): Angebotsänderung wie Rollenänderung | stärker | F2-M-1 |
| [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f): TLS-Abweichungen auch im Audit jedes nicht gelöschten Mandanten | stärker | M-6 |
| [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): eigener Connector nach seinen Angaben | benannte Grenze | F2-H-1 |
| [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a): allein „nachträglich“ pseudonymisiert; Beispiel des Happy Path getauscht | Folge, nicht schwächer | F2-H-1 |

Die übrigen Änderungen folgen den genannten Entscheidungen. Schwächer als vorher sind allein das Kriterium (Restore)
eines Mandanten (H-4, entschieden) und die Verwendbarkeit eines pseudonymisierten Attributs als Kennung (F2-H-1,
entschieden).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` — Decken-Regel in den hinzugefügten Zeilen | geprüft, ohne Befund |
| `spec/architecture.md` — geänderte Stellen | geprüft, ohne Befund über NS-L-4 hinaus |
| `docs/plan/adr/` — geänderte ADRs, alle `Proposed` | geprüft, ohne Befund über NS-H-1 hinaus |
| `docs/plan/adr/belege/0029/` | Vorhandensein geprüft; Inhalt nicht nachgemessen |
| `docs/user/`, `docs/referenzanwendung/` — geänderte Stellen | geprüft, ohne Befund über NS-H-1 und NS-L-5 hinaus |
| `docs/plan/planning/` — Plan und §6-Einträge | geprüft, ohne Befund über NS-I-1 hinaus |

**Grenzen:** Unveränderte Abschnitte sind nur gelesen, soweit eine Prüffrage es verlangte. Kein Netz, keine Container;
`make doc-trace` ist nicht gelaufen.

## Verdikt

**Merge-blockierend:** ja — NS-H-1 ist offen. Nach Ende-Regel 5 folgt eine Korrektur und eine letzte Nachschau allein
dazu; ändert sie das Lastenheft, gilt zusätzlich Ende-Regel 7. Sechs neue MEDIUM sind zu beheben oder begründet mit
Slice in `open/` zu verschieben. Alle früheren HIGH und MEDIUM sind in ihrem ursprünglichen Befund behoben.

**Entscheidung nötig:**

- NS-H-1: Scheitert eine Instanz ohne den neuen Schlüssel (dann ändern sich Kriterium und Pflichtfälle), oder gelingt
  ihre Anlage (dann muss die Regel zum fehlenden Schlüssel „noch nicht gesehen“ von „verschwunden“ unterscheiden).
- NS-M-5: Ist die Abweisung am Aussteller eine weitere Ausnahme vom Audit, oder wird sie auditiert.

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.

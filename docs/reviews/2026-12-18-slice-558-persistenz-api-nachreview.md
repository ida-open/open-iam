# Review-Report: slice-558 — 2026-12-18 (Nachreview Persistenz, API und Testkit)

**Review-Art:** Nachreview zum Spec-Review nach MR-005, Liefer-Punkt 3 „Persistenz, API, Archiv und Testkit“, in
frischem Kontext. Geprüft sind allein die Korrekturen zu N-1 bis N-7 des Berichts
`2026-12-18-slice-558-spec-persistenz-api-nachschau.md` und die Klassen, zu denen sie gehören, über alle Träger des
Commits.

**Gegenstand:** Commit `e9cfe4276` auf dem Zweig `slice-558`, gelesen allein mit `git show`. Der Commit berührt
`spec/specification.md`, slice-558 (§3 F58, F63, F64, F66, F71, F72, Satz- und Mengentabelle, §6), slice-446,
slice-448, slice-514 und slice-557. Lastenheft und Sicht sind nicht berührt.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Bericht `2026-12-18-slice-558-spec-persistenz-api-nachschau.md` (N-1 bis N-7, Klassen)
- slice-446, slice-448, slice-514, slice-557 und slice-558 §3 und §6 am Stand `e9cfe4276`
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) a),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Entscheidung, Re-Evaluierungs-Trigger),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 3 bis 6 und Trigger
- Unveränderte Nachbarstellen: `SPEC-441` Nr. 2 e), Nr. 3, Nr. 6; `SPEC-301` Nr. 1 a); `SPEC-299` Nr. 2 c), d);
  `SPEC-088`; `SPEC-087` Ausfalltabelle
- Code am Stand `slice-558`, soweit eine Prüffrage es verlangte: `ContractSupport.kt` (`ContractFaults`),
  `UnitOfWorkContract.kt`, `RecordStoreContract.kt` (`RecordStoreSubject`), Schema `blf_tenant`
- `AGENTS.md` (Hard Rules)

---

## Ausgang je Befund der Nachschau

| Befund | Ausgang | Beleg am Stand `e9cfe4276` |
|---|---|---|
| N-1 | geschlossen | `VLT-CT-02`: nach jeder Verletzung des Tresors in derselben Transaktion `insert`, Commit, `get` in neuer Transaktion; die Mutation „einfaches `INSERT`“ endet mit `25P02` und wird rot, ebenso das abgebrochene Double |
| N-2 | geschlossen, Rest R-4 | Die Probe der Testinstanz (`SPEC-299` Nr. 2 d) (1)) deckt jeden Port; ohne Probe ist der Ausfall ausdrücklich `FAIL` |
| N-3 | geschlossen, Rest R-5 | `SPEC-441` Nr. 2 d) und h) (5) nennen `TenantRegistry.insert`; `PERS-CT-11` prüft beide Richtungen (siehe unten) |
| N-4 | geschlossen, Rest R-3 | slice-448 Nr. 9 nennt kein KDoc ohne Beleg mehr; der Fall über die Erzeugung steht in slice-514 §1 |
| N-5 | geschlossen | F64 und §6 zitieren [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) mit dem Bestätigen des Löschens trotz nicht bestätigt deaktivierter Konten |
| N-6 | geschlossen in der Spezifikation, Rest R-2 | `SPEC-441` Nr. 2 a): Abbruch nach jedem Fehler der Datenhaltung, Menge der weiteren Operationen ist jede, die `tx` nimmt; `PERS-CT-28` mit vierter Ausführung |
| N-7 | geschlossen | Proben `X1` und `X_` trennen `[A-Z][A-Z0-9_]*` vom alten `[A-Z][A-Z_]*[A-Z]`; `1X`, `x` und `X-` halten die Gegenrichtung |

**Probe der Testinstanz und ADR.** `ContractEnvironment` ist eine optionale Schnittstelle des Aufbaus im öffentlichen
Testkit. Sie bringt keine Modulkante, keine Schicht und kein Werkzeug, ändert das Berichtsformat nach `SPEC-081` nicht
und führt keinen neuen Status ein; `PASS`, `FAIL` und `ERROR` bestehen schon. Für den Gate-Ausgang gilt
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 3 unverändert: Jedes
Ergebnis außer `PASS` macht das Gate rot. Kein Trigger von
[ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) oder
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) tritt ein. Das entfallende
Kriterium „`IOException` in der Ursachenkette“ stand in keiner ADR. Die Festlegung präzisiert `SPEC-087` und
`SPEC-299` und braucht keine ADR (INFO R-6).

**Einstufung und fail-open.** Probe vor und nach dem Fall, `PASS` → `ERROR`, ohne Probe `FAIL` ist schlüssig und
schließt nach der Seite von `PASS`: Eine Probe, die `false` liefert oder wirft, macht keinen Fall grün, und ein
Ausfall ohne Probe bleibt rot. Auf dem Weg „Adapter macht die Instanz kaputt, Probe danach `false`“ verschwindet eine
Verletzung nicht. Sie steht als `ERROR` im Bericht und hält das Gate rot. Kein Stempel entsteht, weil ein Stempel
nur nach `PASS` entsteht. Offen ist allein, welcher Status gilt, wenn der Fall `FAIL` meldet und die Probe danach
`false` liefert (R-1). Das betrifft die Diagnose, nicht die Schutzwirkung.

**`23505` gegen [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung).** Richtung „zu eng“:
Zwei gleichzeitige `CREATE` derselben `tenantId` lesen `NONE`. Unter PostgreSQL wartet das zweite `INSERT` auf den
Primärschlüssel des ersten und endet nach dessen Commit mit `23505`. Das ist `CONFLICT`. Die Wiederholung nach e)
liest den Satz und endet mit `TENANT_ALREADY_EXISTS`; die Kennung bleibt eindeutig (a)). `PERS-CT-11` hält das an
Adapter und Double, die Mutation „`23505` an `blf_tenant` als `UNAVAILABLE`“ wird rot. Richtung „zu weit“: Der Fall
an einer anderen Tabelle bleibt `UNAVAILABLE`, die Mutation „jeder `23505` als `CONFLICT`“ wird rot. `blf_tenant`
trägt allein den Primärschlüssel `tenant_id`, `find` liest genau ihn, auch einen gelöschten Satz. Ein deterministisches
Doppel an `TenantRegistry.insert` entsteht so nicht. Die Aussage zum deterministischen Doppel stimmt für Wege nach
`SPEC-441` Nr. 2 e): erschöpfte Versuche, dann `PERSISTENCE_UNAVAILABLE`. Für Wege mit eigener Regel zu `CONFLICT`
ist sie ungeprüft (R-5).

**Abbruchregel gegen PostgreSQL.** Jeder Fehler einer Anweisung bricht eine PostgreSQL-Transaktion ab, außer er
läuft in einer Untertransaktion oder wird mit `ON CONFLICT` vermieden. Die Regel „`RecordViolation`, `StoreViolation`
eines Speichers oder Fehler der Datenhaltung“ deckt das und geht weiter: Eine Verletzung, die ein Adapter vor dem
Zugriff erkennt, bricht ebenfalls ab. `ScopeViolation` und Programmfehler vor dem Zugriff stehen nicht in der
geschlossenen Liste, und PostgreSQL sieht sie nicht. Beides passt. Die Ausnahme des Tresors steht an der Regel
(„allein nach einer `StoreViolation` des Tresors … fortsetzbar … (`VLT-CT-02`)“), und `VLT-CT-02` hält sie mit
`insert` und Commit. Die Mutation „Merker allein nach den Verletzungen“ macht die vierte Ausführung rot: Entweder
kehrt `execute` normal zurück, oder d1 ist festgeschrieben.

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | MEDIUM | Meldet ein Fall `FAIL` (verletzte Aussage oder unerwartete `Exception`) und liefert die Probe danach `false`, ist der Status zweideutig. „Eine verletzte Testaussage bleibt `FAIL`“ steht neben „die Probe …, wenn sie … nach dem Fall `false` liefert …; sie ergeben `ERROR`, die Probe auch statt `PASS`“. Ein Adapter, der die Instanz beschädigt und wirft, oder ein Fehlerfall, der seinen Ausfall wegen eines Fehlers nicht aufhebt, erscheint je nach Testkit als Fehler des Adapters oder der Umgebung. Beide Lesarten halten das Gate rot ([ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 3), und F72 nennt für diese Kombination weder Fall noch Mutation. | Spec-Review Frage 1 (zwei Lesarten ohne Schutzwirkung) | `spec/specification.md` · „sie ergeben `ERROR`, die Probe auch statt `PASS`“ (`SPEC-087`) | nein — kein Fall kombiniert `FAIL` mit Probe `false` | Vorrang zweier Einstufungen nicht festgelegt |
| R-2 | MEDIUM | `PERS-CT-28` verlangt in der vierten Ausführung einen Fehler der Datenhaltung „den die Fehlerinjektion (SPEC-087) am folgenden Schreiben auslöst“. Die Fehlerinjektion des Testkits kennt allein `ContractFaults.failNextCommit`, und `RecordStoreSubject` trägt keine. slice-557 §3 hat keine Zeile für die Erweiterung des `fun interface`, den Aufbau des `RecordStore` und den Integrationsaufbau gegen PostgreSQL. Die Zeilen `PostgresUnitOfWork` und `MemoryDatabase.kt` nennen weiter allein `RecordViolation` und `StoreViolation`, nicht den Fehler der Datenhaltung. Wer nach §3 baut, hat für die vierte Ausführung kein Mittel und für den Merker die alte, engere Menge. | Skill: Plan-Review (§1/§2 gegen §3), Handlung ohne Port; Klasse aus N-6 | slice-557 §3 · „merkt sich `RecordViolation` und `StoreViolation` eines Speichers“ | nein — Plan-Zelle; `make contract-test` würde erst nach dem Bau rot | Ausnahme erfasst nur einen Teil derselben Ursache |
| R-3 | LOW | Der Fall über die Erzeugung eines Prüfpunkts (`SPEC-222` Nr. 2 c), F58) steht in slice-514 §1 als Teilsatz. §2 hat dafür keinen Liefer-Punkt, und **Berührte Spec-Stellen** nennt `SPEC-222` nicht. Die DoD-Zeile „jede Stelle aus Berührte Spec-Stellen“ erfasst den Fall damit nicht. | Skill: Plan-Review ordnet jedem Teilsatz aus §1 einen Liefer-Punkt in §2 zu; Klasse aus N-4 | slice-514 §1 · „Mit der Erzeugung eines Prüfpunkts entsteht ein Fall über sie“ | nein | Erwartung ohne Bau-Ort |
| R-4 | LOW | `SPEC-087` sagt allgemein „nicht erreichbare Infrastruktur … ist `ERROR`, nicht `PASS`“ und im selben Absatz „auch die einer nicht erreichbaren Testinstanz ohne Probe“ sei `FAIL`. Die Grenze steht in `SPEC-299` Nr. 2 d) (1) („erkennt … allein an den übrigen Anzeigen“), nicht an der allgemeinen Regel. Auf das Verhalten hat das keine Wirkung, weil beide Status nicht `PASS` sind. | Spec-Review LOW (Wortlaut); Klasse aus F-1, F-14, N-6 | `spec/specification.md` · „Ein Timeout, nicht erreichbare Infrastruktur oder nicht beobachtbarer Zustand ist `ERROR`“ | nein | Ausnahme nicht an der allgemeinen Regel |
| R-5 | INFO | Die Mengentabelle sagt, ein deterministisches Doppel an einer der fünf Operationen ende nach `TRANSACTION_MAX_ATTEMPTS` mit `PERSISTENCE_UNAVAILABLE`. Das gilt für Wege nach `SPEC-441` Nr. 2 e). Ob `insertActivation`, `RecalculationStore.insert` oder `CommandStore.put` auf einem Weg mit eigener Regel zu `CONFLICT` laufen (Hintergrundarbeit, Prozessschritt), ist nicht geprüft. Zuständig ist der Bau von slice-448 Nr. 17. | Maintainability | slice-558 §3 Mengentabelle · „endet nach `TRANSACTION_MAX_ATTEMPTS` mit `PERSISTENCE_UNAVAILABLE` wie `UNAVAILABLE`“ | nein | — |
| R-6 | INFO | `ContractEnvironment` braucht keine ADR (Begründung oben). Erweitert ein späterer Slice die Probe zu einem Pflichtteil des Aufbaus oder zu einem eigenen Status, ist das ein neuer Scope nach `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `spec/specification.md` · „Setzt der Aufbau `ContractEnvironment` (`reachable(): Boolean`) um“ (`SPEC-299` Nr. 2 d) (1)) | nein | — |

## Klassen über alle Träger

Regel seit slice-330: Tritt eine Klasse wieder auf, nennt der Report sie und verlangt ihre vollständige Abdeckung.
Geprüft über Spezifikation, Satz- und Mengentabelle, F58 bis F72 und slice-446, slice-448, slice-514 und slice-557.

- **Ausnahme erfasst nur einen Teil derselben Ursache / Ausnahme nicht an der allgemeinen Regel** (F-1, F-14, N-6):
  In der Spezifikation, in F71, in den Mengen „Ausgänge“ und „Operationen“ und in slice-557 §1 und §2 ist die Klasse
  geschlossen. Offen ist sie in slice-557 §3 (R-2) und an der allgemeinen Regel von `SPEC-087` (R-4). Die
  Abdeckung verlangt jede Zelle, die die Abbruchmenge oder die Grenze der Probe nennt.
- **Erwartung ohne Bau-Ort** (N-4): Der Bau-Ort ist benannt, aber nicht in §2 von slice-514 gebunden (R-3).
- **Quantor enger oder weiter als die Grundmenge** (F-19, N-2, N-3): an `SPEC-441` Nr. 2 d), h) (5) und `SPEC-087`
  in beiden Richtungen geschlossen. Die Gegenrichtung der Mengentabelle nennt alle übrigen Anleger. Ohne Rest.
- **Genannte Mutation trennt die Lesarten nicht** (N-7): F63, F66, F71 und F72 sind geprüft. Jede genannte Mutation
  trennt die neue Festlegung von der verworfenen. Ohne Rest.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang von `e9cfe4276` | geprüft, ohne Befund: sechs Dateien, jede Änderung gehört zu N-1 bis N-7; Lastenheft und Sicht nicht berührt |
| `SPEC-441` Nr. 2 a), d), h) (5), `PERS-CT-11`, `PERS-CT-28` | geprüft, ohne Befund außer R-2, R-5: Abbruchregel gegen PostgreSQL schlüssig, `23505` in beiden Richtungen mit roter Mutation |
| `SPEC-500` (`VLT-CT-02`) | geprüft, ohne Befund: Ausnahme des Tresors an der Regel und im Fall, beide Mutationen rot |
| `SPEC-087`, `SPEC-299` Nr. 2 d) (1) | geprüft, ohne Befund außer R-1, R-4, R-6: Probe baubar, nicht fail-open, keine ADR nötig |
| Satztabelle, Mengentabelle, Zellen F58, F63, F64, F66, F71, F72, §6 | geprüft, ohne Befund außer R-5: jede geänderte Stelle hat Zeile und Ausgang |
| slice-446 Nr. 4, slice-448 Nr. 9 und Nr. 17 | geprüft, ohne Befund: gleichlautend mit §3, Dateizeilen für Probe und `PERS-CT-11` vorhanden |
| slice-514, slice-557 | geprüft, ohne Befund außer R-2, R-3 |
| Decken-Regel und Historie | geprüft, ohne Befund: keine neue Zeile der Spezifikation nennt ADR, Slice, Welle oder Commit; die neue Historienzeile nennt allein Stellen; Prosazeilen ≤ 120 Zeichen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Vorrang zweier Einstufungen nicht festgelegt · Ausnahme erfasst nur einen Teil
derselben Ursache · Erwartung ohne Bau-Ort · Ausnahme nicht an der allgemeinen Regel

„Ausnahme erfasst nur einen Teil derselben Ursache“, „Ausnahme nicht an der allgemeinen Regel“ und „Erwartung ohne
Bau-Ort“ treten nach der Nachschau erneut auf. Nach `v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Pflege gehört die Prüfung des Reviewer-Skills in die Closure von slice-558.

## Verdikt

**Merge-blockierend:** nein. Es gibt keinen Widerspruch zum Lastenheft, keine Verletzung der Decken-Regel und keine
Zusage des Lastenhefts ohne Prüfform (Regel für Spec-Reviews, slice-382). N-1 bis N-7 sind geschlossen; R-1 bis R-4
sind Reste ohne Schutzwirkung. Keine Verletzung wird fail-open als `ERROR` verdeckt. Eine ADR für `ContractEnvironment`
ist nicht nötig.

**Übergabe:** R-2 und R-3 sind Plan-Zellen von slice-557 bzw. slice-514; ihr Planner kann sie am Start ziehen. R-1
und R-4 gehen an die Welle-Closure. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558. Dieser Report
ersetzt keine Verifikation.

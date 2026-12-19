# Review-Report: slice-558 — 2026-12-18 (Nachschau Spec-Review Persistenz, API, Archiv und Testkit)

**Review-Art:** Nachschau zum Spec-Review nach MR-005, Liefer-Punkt 3 „Persistenz, API, Archiv und Testkit“. Geprüft
sind allein die Korrekturen zu F-1 bis F-24 des Berichts `2026-12-18-slice-558-spec-persistenz-api.md` und die dort
genannten wiederkehrenden Klassen über alle Träger: Spezifikation, Satztabelle, Zellen von §3, neue Mengentabelle,
Pläne slice-446, slice-448 und slice-557. Es ist die einzige Nachschau; danach wird nichts mehr korrigiert.

**Gegenstand:** Commit `05b9faf91` auf dem Zweig `slice-558`, geprüft allein über `git show` und `git diff`. Der
Commit berührt fünf Dateien: `spec/specification.md`, slice-558 (§3 Zeilen F50 bis F75, Satztabelle, neue
Mengentabelle, §6 Persistenz/API), slice-446 (Nr. 4 und 10), slice-448 (Nr. 6, 9, 15 bis 19, §3) und slice-557 (§1,
Liefer-Punkte, §3, Start). Jede Änderung gehört zu Liefer-Punkt 3; Lastenheft und Sicht sind nicht berührt.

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

- Bericht `2026-12-18-slice-558-spec-persistenz-api.md` (F-1 bis F-24, Klassen)
- slice-558 §3 und §6, slice-446, slice-448, slice-557 am Stand `05b9faf91`
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und n),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- Unveränderte Nachbarstellen: `SPEC-441` Nr. 1, Nr. 2 b) bis g), Nr. 3 b), d), f); `SPEC-236` Nr. 8 b), f), i);
  `SPEC-237` Nr. 4; `SPEC-500` (`VLT-CT-02`, `VLT-CT-06`); `SPEC-301` Nr. 1 a), Nr. 2; Fehlercode
  `TENANT_ALREADY_EXISTS`; `SPEC-087` Ausfalltabelle; `SPEC-429` Nr. 9; `SPEC-647` Nr. 5; `SPEC-653` Nr. 2 f);
  `SPEC-483` Nr. 9 a) bis c); `SPEC-348` Nr. 2
- Code am Stand `05b9faf91`, soweit eine Prüffrage es verlangte: `PostgresUnitOfWork.kt`, `PostgresPseudonymVault.kt`,
  `postgresql-vault.sql` (`insert_entry`, `reseal_entry`), `PostgresTenantRegistry` in `PostgresStores.kt`,
  `PersistenceSettings.kt`, die Fänger von `StoreViolation` in `EngineObjectWriter`, `ObjectComponent` und
  `ObjectRelationWriter`, `ObjectTransactions.kt`, `ProcessKernel.step`
- `AGENTS.md` (Hard Rules)

---

## Ausgang je Befund des Vorberichts

| Befund | Ausgang | Beleg am Stand `05b9faf91` |
|---|---|---|
| F-1 | geschlossen, Rest N-1 und N-6 | `SPEC-441` Nr. 2 a) bestimmt die abgebrochene Transaktion für jede Bindung, nach `RecordViolation` und `StoreViolation` von `ObjectStore`/`RelationStore`, auch für eine weitere Operation; `PERS-CT-28` hat drei Ausführungen |
| F-2 | geschlossen, Rest N-5 | `SPEC-501` Nr. 7 a) und `SPEC-483` Nr. 9 d) trennen `EXECUTED`/`STARTED`/`COMPLETED` von der Abweisung; kein Widerspruch mehr, Entwurf je `outcome` baubar |
| F-3 | geschlossen | slice-448 Nr. 6: `BindTest` bleibt ohne Tag, `PERS-CT-21` trägt die Stelle über `pageByValue` |
| F-4 | geschlossen | `SPEC-454` Nr. 12 f): Einstieg verlangt die Fixture, werfendes Mittel ist `ERROR`; mit der Signatur baubar |
| F-5 | geschlossen, Rest N-7 | Muster `[A-Z][A-Z0-9_]*`; die neue Mutation wird rot |
| F-6 | geschlossen | `PERS-CT-18`: Geltungsraum je `append`, `seal` einmal, Meldung ohne A, B und Installation; Mutation „Prüfung nach `seal` entfernt“ in allen drei Aufrufen rot |
| F-7 | teilweise geschlossen, offen als N-2 | `SPEC-087` nennt ein Kriterium; die geschlossene Liste lässt die Ausfälle der übrigen Ports aus |
| F-8 | geschlossen | F71 und slice-557: PostgreSQL rollt das `COMMIT` still zurück, der Treiber meldet es nicht |
| F-9 | geschlossen | Zeile `SPEC-445` nennt alle vier Verwendungen; die Suche nach Name und Kennung ergibt genau diese |
| F-10 | geschlossen | `SPEC-280`, Zeile [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität): `PERS-CT-01` bis `PERS-CT-28` |
| F-11 | geschlossen | Zeile `PERS-CT-28` eingerückt wie die übrigen |
| F-12 | geschlossen | F53 und §6 stützen sich auf [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz); der Wortlaut „vollständigen Attributwerte“ steht dort |
| F-13 | geschlossen | `SPEC-128` grenzt die Menge ab; akzeptiertes Negativ mit Grund und Auslöser in §6 |
| F-14 | geschlossen | `SPEC-441` Nr. 2 g) (1) nennt Tresor, Verträge nach b) und `AuditWriter.append` an der Regel |
| F-15 | geschlossen | `SPEC-382` Nr. 1 b): Eintrag nach `SPEC-128` mit dessen Feldern und Bedingungen |
| F-16 | geschlossen | `SPEC-443` Nr. 7: ein Kriterium, allein `subjects` |
| F-17 | geschlossen | `SPEC-441` Nr. 4 c) ohne Altform; F67 und slice-448 Nr. 19 Lesart B mit Gegenfall in B |
| F-18 | geschlossen | `SPEC-256` Nr. 1 a) verweist auf die Ableitung und `SPEC-441` Nr. 5 |
| F-19 | geschlossen, in Gegenrichtung offen als N-3 | `SPEC-441` Nr. 2 d) und h) (5) gleichlautend; die Menge ist jetzt enger als ihr Grund |
| F-20 | geschlossen | Start von slice-557 nennt `PostgresUnitOfWork.kt`, `PostgresUnitOfWorkTest.kt` und den Vorrat |
| F-21 | geschlossen | Mengentabelle mit zehn Mengen |
| F-22 | geschlossen | Titel Nr. 18 „festgelegt, F49“, Zeile `docs/plan/adr/` entfernt |
| F-23 | geschlossen | `SPEC-532` Anm. 7 Nr. 1 verweist auf `SPEC-079` |
| F-24 | geschlossen | Klartext bei `TOKENIZED` ist Programmfehler, `PERS-CT-21` prüft ihn |

**Antwort zu PostgreSQL und Tresor.** Ein Fehler einer Anweisung, auch `23505`, versetzt eine PostgreSQL-Transaktion
immer in den abgebrochenen Zustand, außer die Anweisung läuft in einer Untertransaktion (`SAVEPOINT` oder ein
PL/pgSQL-Block mit `EXCEPTION`) oder der Konflikt wird vermieden (`INSERT … ON CONFLICT DO NOTHING`). Der Adapter hält
„fortsetzbar“: `blf_vault.insert_entry` und `reseal_entry` fügen mit `ON CONFLICT DO NOTHING` ein, ein unvollständiger
Eintrag fällt über `RAISE SQLSTATE 'VLT01'` im `EXCEPTION`-Block zurück, die Funktion liefert `false`, und erst
Kotlin wirft die `StoreViolation`; PostgreSQL sieht keinen Fehler. Die Spezifikation legt allein die Eigenschaft fest,
nicht den Weg; für den Vertrag genügt das. Kein Fall hält die Eigenschaft (N-1).

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Ausnahme „nach einer `StoreViolation` des Tresors … bleibt sie fortsetzbar“ hält kein Fall: `VLT-CT-02` und `VLT-CT-06` prüfen Verletzung und unveränderten Eintrag, keine weitere Operation in derselben Transaktion und keinen Commit danach; F71 verwirft „Abbruch auch nach dem Tresor“ ohne rote Mutation. Ein eigener Adapter mit einfachem `INSERT` besteht jeden Fall, und bei einer Kollision von `(context, token)` endet `SPEC-237` Nr. 4 mit `25P02` als `UNAVAILABLE` statt mit einem neuen Token. | Skill: Tragende Stelle ohne Fall; Spec-Review Frage 4 | `spec/specification.md` · „bleibt sie fortsetzbar, weil SPEC-237 Nr. 4 in ihr ein neues Token zieht“ (`SPEC-441` Nr. 2 a)) | ja — Mutation `insert_entry` ohne `ON CONFLICT`: `make contract-test` und `make integration-test-blf-persistence-postgresql` bleiben grün | Tragende Stelle ohne Fall |
| N-2 | MEDIUM | Die geschlossene Liste „Nicht erreichbare Infrastruktur zeigen allein an“ nennt `TransactionFailed`, ein Mittel und eine Frist. Der Satz davor im selben Absatz stuft jede nicht erreichbare Infrastruktur als `ERROR` ein; eine nicht erreichbare Verwahrung, Quelle, Schlüsselverwaltung oder ein Broker, den ein Fall nicht erwartet, liefert eine andere Ausnahme und ist nach der Liste `FAIL`. Ein Ausfall der Umgebung im Integrationslauf erscheint so als Fehler des Adapters. | Spec-Review Frage 1 (Widerspruch in einer Stelle) | `spec/specification.md` · „Nicht erreichbare Infrastruktur zeigen allein an“ (`SPEC-087`) | nein | Menge enger als ihr Grund |
| N-3 | MEDIUM | `CONFLICT` bei `23505` gilt jetzt allein für Zähler, Auftrag und `commandId`. `TenantRegistry.insert` ist ein einfaches `INSERT`, und `CREATE` sperrt nach `SPEC-301` Nr. 2 vor dem Anlegen nichts; von zwei gleichzeitigen `CREATE` derselben `tenantId` mit verschiedener `commandId` endet der zweite mit `UNAVAILABLE` und `PERSISTENCE_UNAVAILABLE` statt nach Wiederholung mit `TENANT_ALREADY_EXISTS` ([LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)). | Spec-Review Frage 1; Klasse aus F-19 | `spec/specification.md` · „ein `23505` beim Anlegen des Schlüssels eines Zählers, eines Auftrags oder einer `commandId` (d)) sind `CONFLICT`“ (`SPEC-441` Nr. 2 h) (5)) | nein — kein Fall prüft gleichzeitiges `CREATE` | Quantor enger als seine Grundmenge |
| N-4 | MEDIUM | slice-448 Nr. 9 verschiebt die Abweisung bei der Erzeugung auf „ein Fall über die Erzeugung …, bis dahin steht sie im KDoc ohne Tag“. Kein Slice baut diesen Fall: slice-448 schließt „Fälle für neue Festlegungen“ aus, F58 nennt ihn als „Erwartung für den Bau“ mit Ausgang slice-448 Nr. 9. Die Mutation „Prüfung nach `sign`“ wird so nicht rot, und das KDoc nennt eine Abweisung, die sein Fall nicht belegt (AGENTS.md §3.7). | Skill: Tragende Stelle ohne Fall; AGENTS.md §3.7 | slice-448 · „bis dahin steht sie im KDoc ohne Tag“ | ja — Mutation „Prüfung nach `sign`“ in einer Wegwerfkopie, `make test` bleibt grün | Erwartung ohne Bau-Ort |
| N-5 | LOW | §6 und die Zelle „Verworfen“ zu F64 sagen, [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) verlange die Erfassung der Abweisung nicht, die Spezifikation tue es an beiden Stellen. `confirmAccountRelease` ist eine entscheidende Handlung nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) („das Bestätigen, eine Identität trotz nicht bestätigt deaktivierter Konten … zu löschen“), und j) verlangt selbst „abgewiesen und auditiert“; allein für `SPEC-501` Nr. 7 d) stammt die Pflicht aus der Spezifikation. | Spec-Review Frage 1 (Lastenheft-Wortlaut) | slice-558 §6 · „Das Lastenheft verlangt nicht allgemein, jede Abweisung zu erfassen“ | nein | Begründung zitiert den falschen Punkt des Lastenhefts |
| N-6 | LOW | „In einer abgebrochenen Transaktion wirft jede weitere Operation eines Speichers“ lässt offen, ob Tresor, `PolicyDataSource.view` und die Verträge nach b) dazugehören; unter PostgreSQL endet eine Tresoroperation nach einer `RecordViolation` mit `25P02` als `UNAVAILABLE`. Die Regel nennt zudem allein die beiden Verletzungen; einen anderen Fehler der Datenhaltung, den `work` fängt, bricht PostgreSQL ebenso ab, und sein `COMMIT` geht still verloren. | Spec-Review Frage 1; Klasse aus F-1 | `spec/specification.md` · „In einer abgebrochenen Transaktion wirft jede weitere Operation eines Speichers“ (`SPEC-441` Nr. 2 a)) | nein | Ausnahme erfasst nur einen Teil derselben Ursache |
| N-7 | LOW | Die rote Mutation zu F63 („ein Wert mit Kleinbuchstaben oder Bindestrich“) färbt auch einen Fall rot, der das alte, engere Muster `[A-Z][A-Z_]*[A-Z]` behält; dass der Fall nach dem Bau genau `[A-Z][A-Z0-9_]*` prüft, hält sie nicht. | Skill: Tragende Stelle ohne Fall | slice-558 §3 · „ein Wert mit Kleinbuchstaben oder Bindestrich in `ErrorCode` ergänzt: Fall rot“ (F63) | ja — `ErrorCodeTest` mit altem Muster in einer Wegwerfkopie: genannte Mutation rot, kein Unterschied zum neuen | Genannte Mutation trennt die Lesarten nicht |

## Klassen über alle Träger

Regel seit slice-330: Klasse nennen, vollständige Abdeckung verlangen. Geprüft über Spezifikation, Satztabelle, Zellen
F50 bis F75, Mengentabelle, slice-446, slice-448 und slice-557.

- **Quantor weiter als die Grundmenge** (F-19): an `SPEC-441` Nr. 2 h) (5) behoben, dafür in Gegenrichtung zu eng
  (N-3); dieselbe Bewegung bei `SPEC-087` (N-2). Die übrigen Mengen der Mengentabelle sind gegen den Bestand gehalten
  und ohne Befund (`Resource`, Textform, `limit`, `outcome`, `grantId`, `ScopeViolation`,
  `TRANSACTION_MAX_ATTEMPTS`). Die Zeile „Verletzungen, die eine Transaktion abbrechen“ stimmt mit `SPEC-441` Nr. 4 c)
  überein; die drei Fänger im Hauptcode werfen weiter, und auch die gewandelte `BlfException` oder
  `AuditedRejection` setzt die Transaktion nicht fort (`ObjectTransactions.reject` und das Scheitern eines
  Prozessschritts schreiben in einer neuen).
- **Ausnahme nicht an der allgemeinen Regel** (F-1, F-14): `ScopeViolation`, Tresor und `seal` stehen an ihrer Regel.
  Rest: N-6.
- **Aufrufer, der nicht ruft** (F-3): slice-448 Nr. 6, 16, 17 und 19 und slice-446 Nr. 4 und 10 nennen den Aufruf
  ihres Falls richtig. Nr. 9 nennt ihn richtig und lässt die Stelle ohne Fall und ohne Bau-Ort (N-4).
- **Mandantenfall ohne trennende Eingabe** (F-6): `PERS-CT-18` und F67 (Gegenfall in B) geschlossen; F70 trägt den
  Mandanten im Orakel. Ohne Rest.
- **Falscher Punkt des Lastenhefts** (F-12): F53 behoben; F64 und §6 zu
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) neu (N-5).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang von `05b9faf91` | geprüft, ohne Befund: fünf Dateien, jede Änderung zu Liefer-Punkt 3; Lastenheft und Sicht nicht berührt |
| `SPEC-441` Nr. 2 a), `SPEC-446` Nr. 3 g), `SPEC-236` Nr. 8 c), `PERS-CT-28` | geprüft, ohne Befund außer N-1, N-6: Abbruch, weitere Operation, Rückkehr und Wiederholung an einer Stelle; Mutationen „Merker entfernt“, „im Double festgeschrieben“ und „weitere Operation gesendet“ rot |
| `SPEC-441` Nr. 2 g) (1), d), h) (5), Nr. 4 a) (3), Nr. 4 c), `PERS-CT-18`, `PERS-CT-21` | geprüft, ohne Befund außer N-3 |
| `SPEC-443` Nr. 7, `SPEC-382` Nr. 1 b), `SPEC-128`, `SPEC-256` Nr. 1 a), `SPEC-532` Anm. 7 Nr. 1, Zeile `SPEC-445`, `SPEC-280` | geprüft, ohne Befund |
| `SPEC-454` Nr. 12 f), `SPEC-087` | geprüft, ohne Befund außer N-2: Mittel mit der Signatur baubar, werfendes Mittel an beiden Stellen `ERROR` |
| `SPEC-501` Nr. 7 a), `SPEC-483` Nr. 9 d) | geprüft, ohne Befund: Entwurf je `outcome` baubar, Abweisung erfassbar |
| Satztabelle, Zellen F50 bis F75, Mengentabelle | geprüft, ohne Befund außer N-5, N-7: jede geänderte Stelle hat eine Zeile und einen Ausgang |
| slice-446, slice-448, slice-557 | geprüft, ohne Befund außer N-4: Festlegungen gleichlautend mit §3, der Start von slice-557 deckt den Umfang |
| Decken-Regel und Historie | geprüft, ohne Befund: die neuen Sätze nennen keine ADR, keinen Slice, keine Welle und keinen Commit; die neue Historienzeile nennt allein Stellen |
| `spec/architecture.md` | geprüft, ohne Befund: keine Kante kommt hinzu oder entfällt, die Sicht braucht keine Änderung |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Menge enger als ihr Grund · Quantor enger als seine
Grundmenge · Erwartung ohne Bau-Ort · Begründung zitiert den falschen Punkt des Lastenhefts · Ausnahme erfasst nur
einen Teil derselben Ursache · Genannte Mutation trennt die Lesarten nicht

„Begründung zitiert den falschen Punkt des Lastenhefts“ tritt zum dritten Mal auf, die Familie „Quantor weiter bzw.
enger als seine Grundmenge“ zum fünften; nach `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Pflege gehört die
Prüfung des Reviewer-Skills in die Closure von slice-558.

## Verdikt

**Merge-blockierend:** nein — kein Widerspruch zum Lastenheft, keine Verletzung der Decken-Regel und keine Zusage des
Lastenhefts ohne Prüfform (Regel für Spec-Reviews, slice-382). Von F-1 bis F-24 sind 22 geschlossen; F-7 ist teilweise
offen (N-2), F-19 in Gegenrichtung offen (N-3). Kein HIGH ist offen; ein Slice in `open/` ist nicht verlangt.

**Übergabe:** Nach der Regel der Nachschau wird nichts mehr korrigiert. MEDIUM und LOW gehen an die Welle-Closure,
die entscheidet, was davon ein Slice wird; N-1 und N-4 betreffen Fälle, die slice-557 bzw. slice-448 bauen könnten.
Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558 und von dort in den Zähler. Dieser Report ersetzt
keine Verifikation.

# Verifikation: slice-385 — 2026-12-12

**Gegenstand:** slice-385, Zweig `slice-385`, Stand `f86656b52` (`main` `ac5cce14a` enthalten). `f86656b52` schreibt
allein die Stempel, die `make gates` auf `8cbeb7b76` geschrieben hat.

**Prüfgrundlage:** DoD, §1 und §3 des Plans,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang),
[LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Review von slice-385
(F-1 bis F-5), §3 der Träger slice-389, slice-392 und slice-393 auf `main` und im Diff dieses Zweigs.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

- `make stempel-check` im Arbeitsbaum des Zweigs auf dem reinen Stand `f86656b52`, mit `MemoryMax=4G`: Exit 0.
  `test`: 45 von 47 Einheiten übernommen, Stichprobe `test-blf-security-jdk21` und `test-referenzanwendung-jdk25`
  PASS; die drei Fixture-Sätze übernommen. Der Lauf nennt keine Integrations- oder Generator-Einheit ohne gültigen
  Stempel. Danach ist der Arbeitsbaum unverändert, die eingecheckten Stempel passen also zum Stand.
- Gradle, `MemoryMax=8G`, `timeout 900`: `:blf-engine:test --tests '*ObjectMutationCommandRightsTest'` und
  `:blf-policy:test` mit `OwnAdvantage*`, `PolicyGraphEdgeTest`, `ProcessRuleDecisionTest`,
  `TypeQuestionPrecedenceTest`. Exit 0, beide Test-Tasks ausgeführt (nicht `UP-TO-DATE`). JUnit-Berichte: 18, 9, 54,
  1, 1 und 2 Fälle, ohne Fehlschlag.

Gelesen statt gefahren:

- Protokoll `make gates` des Implementers (Lauf 11:14 auf `8cbeb7b76`): Exit 0, `blf-policy` 95,9 % Zeilen bei
  Untergrenze 95 %, `stempel-check` gültig.
- Mutationsprotokolle m1 bis m9 des Implementers. Sie liefen im eigenen Arbeitsbaum `open-iam-s385-mut`, wie die
  Pfade in den Protokollen zeigen; m1 bis m5 auf dem Stand vor F-1, m6 bis m9 auf `d1dcf38fa`.

Nicht gefahren: Durchstiche, `make integration-test`, `make gates` (Closure).

## DoD

- **`blf-policy`: Fälle in `make test`, aus `durchstich` entfernt:** erfüllt. Die Namen der 54 Fälle von
  `MutationRightsSourcesPostgresTest` auf `main` sind als Menge gleich denen in `OwnAdvantageSourcesTest`; die Datei
  fehlt im Quellsatz. Aus `MutationRightsPostgresTest` fehlen genau die neun Fälle von Tabelle B, aus
  `TenantModelPostgresTest` die zwei, aus `TenantPolicyGraphDurchstichTest` und `TenantPolicyRuleDurchstichTest` je
  einer von Tabelle C. 54 + 9 + 4 = 67 verlagert. Die zwölf umgestuften Fälle stehen weiter im Quellsatz. Einen neuen
  Fake eines Ports gibt es nicht; `GuardWorld` ist der bestehende Testaufbau. Kein Hauptcode geändert: Der Diff
  berührt allein `src/test`, `src/durchstich`, `docs/`, `harness/sensors/` und `stempel/`.
- **Kein Verlust beim Umzug, Mutation je Fall rot:** erfüllt. §3 nennt je Fall Quelle, Ziel und die Entsprechung der
  Zusicherungen. Die Mutationen decken jeden der 67 Fälle: m1 („nie Vorteil“) macht 42 Fälle von A und die fünf
  abweisenden von B rot, m1c 12 von A und zwei von B, m1d und m1f je einen von B (zusammen 54 und 9). m2, m3, m4 und
  m4b je einen Fall von C. Die Nachfolger in `blf-engine` werden von m5 bis m9 rot. m1b und m1e bleiben grün; das
  ist F-5 des Reviews und steht im Plan als angenommen.
- **`make gates` grün:** belegt für `8cbeb7b76` (Protokoll, Exit 0). `f86656b52` fügt allein die Stempel hinzu, und
  mein `make stempel-check` übernimmt sie. Die Durchstiche und das Aggregat der Integration sind Sache der Closure.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-385-review.md`.
- **Doku bei öffentlichem Vertrag:** Kein öffentlicher Vertrag ist berührt. `harness/sensors/durchstich.md` ist
  nachgezogen: Die gestrichenen Sätze sind die umgezogenen Fälle, die verbleibenden nennen nur Fälle im Quellsatz.
- **Closure-Notiz, Register, Risiken, Paarungen:** offen, Pflichten der Closure.

Abgleich mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“: Keine DoD-Zeile sagt Adapterfälle, E2E-Fälle, eine
höhere Untergrenze, Umbau des Hauptcodes oder Unit-Fälle anderer Module zu. Der Unit-Fall für
`identitiesOfActors` ist nicht gebaut. Zu „Keine neuen Fälle“ siehe V-2.

## Review-Nachschau

- **F-1:** behoben. Die fünf Fälle in `OwnAdvantageCommandTest` heißen jetzt „Objektbefehl, dessen Leserecht erst der
  Wert nachher gibt, wird abgewiesen“, „Anlegen einer Relation an eine andere Identität gelingt“, „Anlegen einer
  Relation an die eigene Identität wird abgewiesen“, „Entfernen einer Relation an eine andere Identität gelingt“ und
  „Löschen eines Objekts ohne Weg zum Handelnden gelingt“. Jeder prüft allein `RightsCheck.Reject` bzw.
  `RightsCheck.Allow` und verspricht nichts darüber hinaus. Die vier übrigen Namen und die KDoc-Zeilen sagen
  ebenfalls nichts über Audit, Outbox oder Bestand. Tabelle B in §3 führt die neuen Namen.
- **F-2:** behoben. `assertChanged`, `createRelation`, `deleteRelation`, `deleteProbe`, `deleteObject`, `holdings`,
  `employeeIdentity` und `serviceIdentity` gibt es in `MutationRightsFixture` und `MutationRightsPostgresTest` nicht
  mehr. `seedProbe` und `seedRelation` bleiben, weil `prepareBackground` sie im selben Fixture aufruft. Unter den
  übrigen öffentlichen Mitgliedern des Fixtures fand ich keines ohne Aufrufer.
- **F-3 bis F-5:** im Plan §3 angenommen. F-3 ist durch den neuen Engine-Fall für die Abweisung von `create`
  geschlossen (unten).

## Abdeckung beim Umzug

**Die drei neuen Engine-Fälle** in `ObjectMutationCommandRightsTest`, gegen die Zuschreibung in Tabelle B gelesen:

- „Abweisung des Anlegens zu eigenen Gunsten hinterlässt allein ihr Audit“ hält, was Zeile 3 von B zuschreibt. Code
  `OWN_ADVANTAGE_REJECTED`; Objekte, Relationen, Aufträge, Outbox und Aufzeichnungen (`state.commands`) gleich dem
  Vorher; kein Teilnehmer schreibt mit; das letzte Audit trägt `OBJECT_CREATE`, `REJECTED`, Grund und
  `AuditRightsChange(emptyList(), listOf(OWNER))`. Der Vergleich der Aufträge trägt, denn derselbe Aufbau
  (`ownerPrepared`, `scheduling`) legt im zulässigen Fall einen Auftrag an.
- „zulässiges Anlegen schreibt Objekt, Relation, Auftrag, Outbox und Audit mit geprüftem Urheber“ hält Zeile 2. Er
  prüft das Objekt mit Wert, die Relation `OWNER` zum Ziel, genau einen Auftrag am neuen Objekt, eine nicht leere
  Outbox mit allein geprüften Urhebern und ein Audit `EXECUTED` mit `rightsChange`.
- „Anlegen und Entfernen einer Relation legen je einen Auftrag am Quellobjekt an“ hält den Auftrag in Zeile 4 und 6.
  Nach `createRelation` und nach `deleteRelation` liegt je genau ein Auftrag an `n`, dessen `summary` über `owner`
  liest. Dazwischen leert der Fall die Aufträge.

Die übrigen in A und B genannten Nachfolger bestehen unter ihrem Namen: die vier Fälle in
`ObjectMutationCommandRightsTest`, „Abweisung zu eigenen Gunsten …“ in `ObjectMutationRightsOrderTest`,
`RuleGraphCalculationPreviewTest`, `OCP-SC-02` und `OCP-SC-07` bis `OCP-SC-10`, „Personenprojektion enthält
Dienstidentität …“ sowie die beiden Fälle in `SecurityTest`.

**Stichprobe mit fünf Zeilen gegen `git show main:`:**

1. A: alle 54 Namen als Menge verglichen (oben); Inhalt gelesen für die abweisenden Fälle über zweiten Principal und
   Dienstprincipal (Grenze siehe F-4).
2. B: „Entfernen einer Relation, das ein Verbot des Handelnden entfallen lässt, wird abgewiesen“. Der
   Durchstich-Fall prüft Code, unveränderten Bestand, keine Aufzeichnung und Audit `RELATION_DELETE` `REJECTED`. Der
   Unit-Fall hat dieselbe Lage (Verbote, Relation Prüfobjekt → Handelnder, Entfernen) und prüft `Reject`. Die
   Wirkung hält „Abweisung zu eigenen Gunsten …“ für `deleteRelation`.
3. B: „Löschen eines Objekts ohne Weg zum Handelnden gelingt …“. Der Durchstich-Fall prüft Version 2, Objekt und
   Relation entfernt, `assertChanged` ohne Aufträge (Revision +1, Outbox, Aufzeichnung) und die Audits `EXECUTED`.
   Der Unit-Fall: gleiche Lage, `Allow`. Die Wirkung hält „Löschen prüft das Objekt und alle entfernten Relationen …“
   (Version, Objekt, Relationen, Outbox, Audit). Den Rechtezähler hält „zulässige Operationen öffnen vor dem Lesen …“.
4. C: „Auswertungsgrenze hat nach einer Erlaubnis Vorrang …“. Prüffall mit 10001 Berechtigungen `FAILED` und nicht
   bestanden; danach Entscheidung `FAILED` mit `POLICY_LIMIT_EXCEEDED`. Den Weg zum Aufrufer am Objektport hält
   `SecurityTest`.
5. C: „nur passende Prozessregeln erlauben Schreiben …“. Die sieben Entscheidungen sind gleich. Das Modell ist
   regel- und fallgleich mit `RuleExamples.processModel` samt geschütztem Attribut. Es ist in `ProcessRuleDecisionTest`
   nachgebaut, weil `RuleExamples` im Quellsatz `durchstich` liegt.

In keiner der fünf Zeilen fehlt ein Nachfolger.

## Umgestufte Fälle

Alle zwölf stehen unverändert im Quellsatz. Jeder steht wortgleich in §3 seines Trägers, im Diff dieses Zweigs:
slice-392 vier (`MutationRightsPostgresTest`), slice-393 sechs (vier aus `TenantModelPostgresTest`, zwei aus
`TenantPolicyRuleDurchstichTest`), slice-389 zwei. Auf `main` nennen die drei Pläne sie noch nicht; sie kommen mit
dem Merge dieses Zweigs. Siehe V-1.

## Befunde

### V-1 — INFO: Träger der sechs Katalogfälle wechselt auf dem Zweig von slice-393

- `befund`: Auf dem Zweig `slice-393` (`ca33b6ccc`) gibt slice-393 die sechs Katalog- und Belegfälle aus slice-385
  namentlich an slice-402 weiter (§3, Zeile „… (aus `slice-385`) | `slice-402`“). slice-402 liegt auf `main` in
  `open/`. §3 „Umgestuft“ von slice-385 nennt weiter slice-393. Die Kette bleibt geschlossen, ist aber nach beiden
  Merges indirekt. Außerdem gibt `git merge-tree` Inhaltskonflikte in den Plänen von slice-392 und slice-393 aus, für
  `slice-385` gegen `slice-392` und `slice-385` gegen `slice-393`. Beide Seiten ergänzen §3 an derselben Stelle.
- `pfad`: Plan von slice-385 · §3 „Umgestuft“, Spalte „Träger“
- `verifizierbar`: ja — `git merge-tree --write-tree slice-385 slice-393`
- Erwartete Handlung: Wer als Zweiter auf `main` merged, behält die Namensliste des jeweils anderen. Die Closure von
  slice-385 nennt slice-402 als Endträger der sechs Fälle, falls slice-393 vorher auf `main` liegt. Nicht blockierend.

### V-2 — INFO: §1 „Keine neuen Fälle“ neben vier neuen Engine-Fällen

- `befund`: §1 schließt neue Fälle aus. Der Diff bringt vier neue Fälle in `ObjectMutationCommandRightsTest` mit. §3
  begründet sie als Nachfolger von Zusicherungen der Durchstich-Fälle, die nach dem Umzug kein Fall hielt. DoD
  Zeile 2 verlangt sie damit. Ein Fall für Zeilenabdeckung im Sinn des Ausschlusses ist keiner. Eine DoD-Zeile sagt
  nichts aus „Ausdrücklich NICHT“ zu; der Wortlaut von §1 ist aber enger als das Gebaute.
- `pfad`: Plan von slice-385 · §1 „Keine neuen Fälle“
- `verifizierbar`: nein
- Erwartete Handlung: Die Closure-Notiz sagt in einem Satz, dass Nachfolger-Fälle nicht unter den Ausschluss fallen.

### V-3 — INFO: Mutationsbeleg liegt nur im flüchtigen Arbeitsverzeichnis

- `befund`: Die Protokolle m1 bis m9 liegen allein im Scratchpad des Laufs. m1, m1c und m1f nennen die Namen vor F-1.
  Ein Commit, auf dem die Mutationen liefen, ist nicht festgehalten.
- `pfad`: Plan von slice-385 · §3 „Mutation je Klasse“
- `verifizierbar`: nein
- Erwartete Handlung: §7 trägt die Mutationen mit rot gewordenen Fällen und Stand (m1 bis m5 vor `7c091073b`,
  m6 bis m9 auf `d1dcf38fa`) und nennt die Umbenennung durch F-1.

## Verdikt

**Verifiziert, nicht blockierend.** Jede Liefer-Zeile der DoD ist durch Code, Lauf oder Mutationsprotokoll belegt.
F-1 und F-2 sind behoben. Die drei neuen Engine-Fälle halten, was Tabelle B ihnen zuschreibt, und die Stichprobe
findet keinen verborgenen „kein Fall“. Die Stempel sind konsistent. V-1 bis V-3 gehen an die Closure.

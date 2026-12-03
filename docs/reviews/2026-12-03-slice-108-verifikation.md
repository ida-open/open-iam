# Verifikation slice-108: Spec-Lücken aus dem Review von slice-065 — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und
die Zusagen von `SPEC-137` Nr. 11 c) (2), `SPEC-166`, `SPEC-220` Nr. 5 b) und Nr. 6 a), `SPEC-185` Anm. 2, `SPEC-041`
e), `SPEC-141` Nr. 5, `SPEC-450` Nr. 2 (`matchValue`), `SPEC-341` Nr. 1 a), `SPEC-452`, mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat w1 (architect), reviewt hat w2 (0 HIGH, 4 MEDIUM,
2 LOW, 3 INFO), eingearbeitet in `20ee1e9`. Keine Aussage daraus ist ohne eigene Lesung der Spec-Stellen und des Codes
übernommen. Der Verifier ist zugleich zweiter Leser von `SPEC-220` Nr. 6 a) (Abschnitt unten).

**Stand:** `20ee1e9` (Spec `f44b787` und `20ee1e9`), Arbeitsbaum `/Development/open-iam-verif-108` (detached).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die DoD-Punkte 1 und 3 und die Festlegungen aus Punkt 2 außer der Standard-Rolle sind bestätigt. Die
Standard-Rolle (`SPEC-220` Nr. 6 a)) ist im Text widerspruchsfrei, der Code liefert aber in einem Teilfall
`MAPPING_VIOLATION` statt `PRIVILEGE_EXCEEDED` (V-1, MEDIUM). `make docs-check-host`: 725 Dateien, 0 Befunde. Befunde:
0 HIGH, 1 MEDIUM, 2 LOW, 1 INFO.

## DoD-Zeilen

**(1) Halbsatz `SPEC-137` Nr. 11 c) (2): bestätigt.** Zwei Sätze: Ziel mit getrennten Aufrufen sendet jeden weiteren
Entzug für sich (folgt `SPEC-450` Nr. 6 f): „sendet es die übrigen dennoch", „getrennte Aufrufe oder Transaktionen"),
Ziel mit einer Transaktion endet den Versuch mit dem Fehler, der nächste liest zuerst (Nr. 11 c) (4)). Der neue Gehalt
(Satz zur Transaktion) ist in Plan §3 als solcher benannt (Review F-3 erledigt). Er widerspricht Nr. 11 c) (1) und (3)
nicht. `SPEC-166`: der Halbsatz „für jede Antwort des Ziels mit einem r, auch bei unbekanntem Ausgang und nicht lesbarem
Istzustand" ändert die Formel nicht (gleiche Formel wie Nr. 5 c)/`SPEC-119`); Plan §1 nimmt ihn von der Ausnahme
`Retry-After` aus (Review F-1 erledigt).

**(2) `SPEC-220` Nr. 5 b) und Festlegungen: bestätigt, Standard-Rolle mit V-1.**
- Nr. 5 b): „Das Ziel führt keine Zuordnung dieser Art, also gibt es keinen Entzug von ihr, der fehlen könnte" ist ohne
  den vorigen Satz lesbar. Code: `Grants.kt` `known` filtert Entzüge auf bekannte Formen, `KeycloakTarget.differences`
  liefert die Entzüge und wirft `plan.blocked` erst bei leerer Differenz. Bestätigt.
- `revokedAt` gleich Aktivierung: `PackageApprovals.kt:188` `it <= now`; `SPEC-041` e) („zum Zeitpunkt der Aktivierung
  oder davor") und `SPEC-185` Anm. 2 stimmen überein. Bestätigt.
- Weiterleitung mit zwei Verstößen: `KeycloakTarget.kt` `redirectReason` prüft `!sameServer` vor `!secure`, also
  `SCOPE_VIOLATION`; `SPEC-141` Nr. 5 gleich. Bestätigt.
- Standard-Rolle: siehe Zweitlesen und V-1.

**(3) `matchValue` und `subjectPersonIds`: bestätigt.** `matchValue?` mit a2) („fehlt, wenn die Abbildung keinen Wert
bestimmt", `SPEC-340` Nr. 7 d) trägt „Abgleichsmerkmal ohne Wert"); `RecordIdentityDirectory.personIds` liefert
`responsible ?: identityId`, gleich `SPEC-341` Nr. 1 a) und `SPEC-348` Nr. 5. Die Art in der Differenz entfällt (Plan).

**Übrige DoD-Zeilen.** `make docs-check-host` grün (0 Befunde). „`make gates` entfällt" in der DoD, aber die
Fortschreibung in §3 sagt „Sensor: `make docs-check-host` und `make gates` grün" (V-2). Spec-Straten: der Text-Diff
der Spec nennt weder ADR noch Slice, Welle oder Commit-Hash; das Lastenheft ist unberührt; die elf Historie-Zeilen des
Slice haben zwei Zellen. Träger der Fälle (Review F-4): `wave-004-kern` nennt „Fall `revokedAt` gleich dem Zeitpunkt der
Aktivierung (`SPEC-041` e))", `wave-006-adapter` „Fall Weiterleitung mit zwei Verstößen (`SPEC-141` Nr. 5)"; beide
Gegenstände genannt (Formatfehler V-3).

## Zweitlesen von `20ee1e9`: `SPEC-220` Nr. 6 a)

Text: „Nennt die Zielvorgabe die Standard-Rolle in `assignments`, endet der Auftrag mit `PRIVILEGE_EXCEEDED`, wenn die
Positivliste sie nicht nennt; nennt die Positivliste sie, gilt Nr. 5 b) und `MAPPING_VIOLATION` nach den Entzügen."

- Gegen `SPEC-137` Nr. 8 (Zuordnung außerhalb der Positivliste: `PRIVILEGE_EXCEEDED`, nachdem Entzüge ausgeführt sind),
  `SPEC-452` Nr. 2 e) (Positivliste in der Abbildung) und Nr. 11 c) (1) (Entzug vor fremdem `reasonCode`):
  **widerspruchsfrei**.
  Der zweite Fall folgt Nr. 5 b) und `SPEC-137` Nr. 11 c) (1).
- Gegen den Code: `OrderProcessor.plan` setzt bei `forbidden.isNotEmpty()` `PRIVILEGE_EXCEEDED` und beendet den Auftrag
  vor `apply` oder nach den Entzügen; `Grants.kt` `UserGrants.plan` sperrt die Standard-Rolle. Beide sind dort
  richtig, aber
  **nicht in jedem Fall wirksam**: `UserGrants.plan` setzt `unknown` für die Standard-Rolle **ohne Prüfung der
  Positivliste**
  (`standardRole(realm, it) || it in positive && !known(it)`). Hat der Benutzer im Ziel keinen ausstehenden Entzug,
  wirft
  `KeycloakTarget.differences` das `MAPPING_VIOLATION` schon im ersten `readState`; `OrderProcessor.run` wertet
  `state.failure`
  vor `plan()` und beendet den Auftrag mit `MAPPING_VIOLATION` (`readFailed`, `PERMANENT`), nie mit
  `PRIVILEGE_EXCEEDED`.
  `KeycloakTargetVerbotTest.assertNeverAssigned(ref, "Default-Roles-Ziel")` hält diesen Stand (Lesen:
  `MAPPING_VIOLATION`, Positivliste nennt sie nicht). `PRIVILEGE_EXCEEDED` entsteht nur ohne Treffer oder bei
  ausstehendem
  Entzug. Ein Test auf Auftragsebene für die Standard-Rolle fehlt.
- **Der Haken darf nach meiner Lesung nicht gesetzt werden, solange V-1 offen ist.** Der Text ist in sich und gegen
  die drei
  Stellen stimmig; die Aussage „die Festlegungen folgen dem Stand des Codes" (Plan §3) trifft für diesen Satz in einem
  Teilfall
  nicht zu.

## Befunde

- **V-1 (MEDIUM): Spec sagt `PRIVILEGE_EXCEEDED`, der Code im Teilfall `MAPPING_VIOLATION`.** Standard-Rolle in
  `assignments`, nicht in der Positivliste, Benutzer im Ziel vorhanden, kein Entzug ausstehend: Spec
  `PRIVILEGE_EXCEEDED`,
  Code `MAPPING_VIOLATION` (Lesen scheitert vor der Rechtegrenze des Aufrufers). Weder Roadmap-Zeile noch Plan nennen
  einen
  Träger. Auflösung (Entscheidung nicht beim Verifier): entweder Träger benennen (Zeile in
  `wave-005-iam`/`wave-006-adapter`
  und Closure-Notiz: `standardRole` in `UserGrants.plan` nur für Zuordnungen der Positivliste sperren, Auftragsfall mit
  Standard-Rolle außerhalb der Positivliste), oder den Satz auf den Stand des Codes zurücknehmen.
- **V-2 (LOW): „make gates entfällt" (DoD) gegen „`make docs-check-host` und `make gates` grün" (Fortschreibung §3).**
  Eine der beiden Zeilen ist zu berichtigen.
- **V-3 (LOW): Formatfehler in der Roadmap-Zeile `wave-006-adapter`:** „die Nachweise `Fall Weiterleitung mit zwei
  Verstößen
  (`SPEC-141` Nr. 5), KC-E2E-007`" schachtelt Codeabschnitte; der Fall steht innerhalb eines Code-Spans.
  `docs-check-host`
  findet es nicht.
- **V-4 (INFO): Reste im Plan.** DoD (2) nennt für die Standard-Rolle noch „gebaut ist `MAPPING_VIOLATION` wie bei
  unbekannter Art", §3 und Spec sagen `PRIVILEGE_EXCEEDED` zuerst; Kopf und §3-Tabelle führen `SPEC-450` Nr. 2 noch mit
  `differences` bzw. „Art in der Differenz", was dieser Slice nicht mehr ändert.

## Offene Closure-Zeilen (ohne Wertung)

- Review durchgeführt, Report liegt vor: Review (`2026-12-03-slice-108.md`) liegt vor; Haken in der DoD offen.
- Closure-Notiz mit Steering-Loop-Lerneintrag (§7 „offen bis zur Closure").
- Jedes Risiko aus §6 trägt einen Ausgang.
- Die drei Liefer-Punkte tragen noch keinen Haken in der DoD.

## Verifiziert?

Bis auf die Closure: **nicht**, solange V-1 offen ist (Standard-Rolle in Punkt 2). Mit einem benannten Träger oder
zurückgenommenem Satz und Berichtigung von V-2 und V-3 ist slice-108 verifiziert.

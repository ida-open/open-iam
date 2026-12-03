# Zweitlesen der Spezifikations-Änderung f44b787 (slice-108)

* Rolle: Reviewer (Modul 10), zweiter Leser, frischer Kontext; Spec-Zweitlesen, kein Review-Report mit Schema
* Vorbehalt: gelesen gegen den Code auf `88c9e84`; kein Docker, kein Durchstich, keine Mutationsprobe
* Gegenstand: Commit f44b787, `spec/specification.md` (37 Zeilen neu, 17 entfernt)
* Datum: 2026-12-03
* Modell: Sonnet 5.5

## Befunde je Stelle

1. SPEC-041 e) und SPEC-185 Anm. 2, `revokedAt` gleich dem Zeitpunkt der Aktivierung: **ohne Befund.**
   `PackageApprovals.kt`: `val revoked = entry.revokedAt?.let { it <= now } ?: false`
   deckt „nicht nach dem Zeitpunkt der
   Aktivierung, auch bei Gleichheit"; der Fehlercode `RULE_PACKAGE_INTEGRITY_FAILED` passt zum ersten Satz von e).
   INFO: `FreigabenachweisTest` hat keinen Fall mit `revokedAt == now`; die Gleichheit hält allein der Code.
2. SPEC-166, `Retry-After` für jede Antwort mit r: **ohne Befund.** `OrderStateMachine.kt` gibt `failure.retryAfter` an
   `readFailed` (RETRYABLE, OUTCOME_UNKNOWN), `retryAfterWrite` und `mismatch` → `unreadable` weiter, alle über
   `ProvisioningLimits.wait`; `min(max(Backoff, r), Höchstwartezeit)` ohne Jitter auf r.
3. SPEC-137 Nr. 11 c) (2), Entzug nach einem Fehler, Transaktion: **ohne Befund.** Kein Widerspruch zu SPEC-450 Nr. 6 f)
   („getrennte Aufrufe oder Transaktionen") und zu Nr. 11 c) (4); der Verweis auf (4) trifft die Wiederholung.
   `KeycloakTarget.change` sendet jeden Entzug einzeln über `failures.attempt`.
4. **SPEC-220 Nr. 5 b) „Ihr Entzug fehlt nicht" gegen den Code: ohne Befund; die neue Fassung trägt.**
   - „Das Ziel führt keine Zuordnung dieser Art, also gibt es keinen Entzug von ihr":
     `Grants.kt` `UserGrants.read` liest
     nur `REALM_ROLE`, `CLIENT_ROLE`, `GROUP`; `plan` bildet `allowed` aus `positive.filter(::known)` (Zeile 176) und
     `want` aus `desired.filter(::known)` (177), eine unbekannte Art erzeugt weder Entzug noch Zuordnung.
   - „Treffer trägt die Differenzen der Entzüge, die `readState` ohne sie feststellen kann": `unknown` setzt
     `blocked = MAPPING_VIOLATION` (169 bis 171); `GrantPlan.differences` lässt bei `blocked` die `ASSIGN` weg, die
     `REVOKE` bleiben (46 bis 48); `KeycloakTarget.differences` lässt `ACTIVATE` weg (177) und nennt `DEACTIVATE`.
   - „`apply` führt sie aus", „wird nie zugeordnet": `KeycloakTarget.change` führt die `revokeWrites` aus und endet
     mit `plan.blocked != null` vor `grow` (Zeile 253).
   - „Das Lesen scheitert mit `MAPPING_VIOLATION`", „Gibt es keinen solchen Entzug, scheitert schon das erste Lesen":
     `differences` wirft bei `blocked != null && result.isEmpty()` (182).
   - Die Fassung ersetzt „Ihr Entzug fehlt nicht", das einen fehlenden Entzug einer unbekannten Art voraussetzte;
     der Code
     hat nie einen solchen Entzug.
   - LOW: `apply` selbst endet mit `ACCEPTED`, nicht mit `MAPPING_VIOLATION` (Kommentar `KeycloakTarget.change`);
     die Spec
     sagt „das Lesen scheitert", das stimmt, und „der Auftrag endet dauerhaft" in Nr. 6 a), das stimmt über das Lesen.
     Kein Widerspruch, nur eine Zweistufigkeit, die ein Leser von Nr. 6 a) allein nicht sieht.
5. SPEC-220 Nr. 6 a), Standard-Rolle in `assignments`: **ohne Befund.**
   `plan` setzt `blocked`, auch wenn die Rolle nicht
   in der Positivliste steht (`standardRole(realm, it) || ...`, Zeile 169); die Spec sagt „wie für eine Zuordnung, deren
   Art das Ziel nicht kennt", ohne die Bedingung „der Positivliste" zu übernehmen, und deckt das. Test:
   `KeycloakTargetVerbotTest` (`standard`, `assertNeverAssigned`).
6. SPEC-141 Nr. 5, Weiterleitung mit zwei Verstößen: **ohne Befund.** `KeycloakTarget.kt` Zeile 321 prüft
   `!sameServer` vor `!secure` (322), der Klassenkommentar (Zeile 53) sagt dasselbe.
7. SPEC-450 Nr. 2 a2), `matchValue` nullbar: **ohne Befund.** `TargetObject.matchValue: TypedValue?` und der KDoc nennen
   SPEC-340 Nr. 7 d); der Querverweis trifft. Der Verweis „(Nr. 5)" trifft den `readState`-Satz.
   INFO: Der Connector endet bei fehlendem `matchValue` ohne Treffer über `externalId` mit `MAPPING_VIOLATION`
   (`KeycloakTarget.find`, Zeile 137); das ist mit SPEC-340 Nr. 7 d) (Bearbeitung endet mit `MAPPING_VIOLATION`)
   vereinbar, a2) sagt es nicht.
8. SPEC-341 Nr. 1 a), `subjectPersonIds` einer Dienstidentität ohne Verantwortliche: **ohne Befund.**
   `RecordIdentityDirectory.personIds` liefert `responsible ?: identityId`; „nie leer" und der Verweis auf SPEC-348
   Nr. 5 (Person der Dienstidentität) stimmen.
9. Historie, sechs neue Zeilen: **ohne Befund.** Je zwei Zellen, Datum und Text; Verweise auf SPEC-137, SPEC-166,
   SPEC-220, SPEC-041, SPEC-185, SPEC-141, SPEC-450, SPEC-341 lösen auf.

## Querprüfungen

- Straten-Richtung: kein ADR, Slice, keine Welle, kein Commit-Hash im neuen Text; das Lastenheft ist nicht berührt;
  die neuen Sätze präzisieren (Gleichheit, Reihenfolge, Zuordnung der Fehlerfälle) und erweitern keine Zusage.
- Zeilenlänge: `make docs-check-host` auf `88c9e84` im Arbeitsbaum: 719 Dateien, 0 Befunde.
- Widerspruch zu anderen Spec-Stellen: keiner gefunden (SPEC-137 Nr. 11 e), SPEC-450 Nr. 6 f), SPEC-340 Nr. 7 d),
  SPEC-452 Nr. 3 gelesen).

## Ergebnis

Kein HIGH, kein MEDIUM, ein LOW, zwei INFO. Der Zweitleser-Haken darf gesetzt werden.

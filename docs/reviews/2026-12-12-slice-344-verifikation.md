# Verifikation: slice-344 — 2026-12-12

**Gegenstand:** slice-344, Zweig `slice-344`, Stand `4188ce13f` auf der Basis `c56121c15`. Der Stand enthält die
Nacharbeit zum Review (`0c2df71c3`, `57cfff11d`, `8d7273c53`, `4188ce13f`). `main` ist noch nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 und §3 des Plans mit Satztabelle, Lesarten L1 bis L8, Matrix und beiden
Mutationstabellen; slice-409 (E1 bis E18, DoD);
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a) und §Übergang,
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b); `SPEC-193`, `SPEC-207`, `SPEC-222`, `SPEC-236` Nr. 4, 5 und 7, `SPEC-237` Nr. 4, `SPEC-244`, `SPEC-441`
Nr. 2 d), e) und g), `SPEC-480` Nr. 6 f), `SPEC-539`; das Review von slice-344 mit F-1 bis F-7.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Gradle-Läufe liefen in einem Wegwerf-Arbeitsbaum auf `4188ce13f`, mit `MemoryMax=6G`, je mit
`:blf-testing:test` und den Klassen `AuditPruefoperationTest`, `PseudonymSiegelTest`, `PseudonymSchluesselstandTest`,
`AuditIssuerKeyRecordTest`, `StoredAuditVerifierTest`, `PseudonymKeyStoreTest`, `ModellKatalogTest` und
`AuditViolationTest`. Der Arbeitsbaum ist entfernt. Parallel lief `make integration-test` der Closure von slice-389.

- **V-M0, Grundlauf:** Exit 0. 12, 8, 6, 5, 10, 2, 6 und 55 Fälle, alle ohne Fehler.
- **V-M1 (F-1, Mutation des Reviews):** In `PseudonymSealBinding.initialize` wird an beiden Stellen
  `throw conflict()` zu `unavailable()`. Ergebnis: Exit 1. Rot ist allein „die Verliererin einer Erstbindung endet mit
  CONFLICT, und ihre Wiederholung findet die Zeile“. Im Review blieb diese Mutation grün.
- **V-M2 (F-2):** In `PruefSchluesselSicht.keys` entfällt `check(scope !in missing)`. Ergebnis: Exit 1. Rot sind in
  `StoredAuditVerifierTest` die Bindung der Vertragsfälle `AVR-SC-01` bis `-03` und „geladener leerer
  Schlüsselbestand eigener Scope und Nichtausführung sind unterscheidbar“. Der Fehler, den die Sicht einspielt, trägt
  also die Nichtausführung in beiden Fällen.
- **`make stempel-check`** im Arbeitsbaum des Zweigs, ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“. Keine
  Integrations- oder Generator-Einheit hat einen ungültigen Stempel. Die drei Integrationsstempel stammen aus
  `57cfff11d`; der Arbeitsbaum blieb unverändert.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `gates5.log` (21:35, nach dem Kopf-Commit 21:33): Exit 0. `coverage-check` meldet `blf-security` mit 97,2 %
  (989/1017), Untergrenze 95 und ohne Hinweis. `contract-test` meldet 556 Fälle `PASS`, `umzugsbilanz` meldet `PASS`
  ohne bilanzpflichtigen Fall, `stempel-check` „Stempel gueltig“. `.harness/state/gates-passed.head` nennt
  `4188ce13f`, und der Arbeitsbaum ist sauber.
- `test3.log`: `make test` schreibt die Stempel von `blf-testing` und den Modulen, die es einbinden.
- `integ3.log`: `make integration-test` fährt fünf Einheiten mit `PASS`, darunter die drei Integrationseinheiten, deren
  Hülle `blf/testing/blf-testing` nennt.
- `mut/ergebnis.tsv` und `mut/ergebnis2.tsv`: Sie decken sich mit den beiden Tabellen in §3. R1 bis R5, K6a bis K6f,
  M25, F2a bis F2c sind rot, M26 bis M26c grün.

Nicht gefahren habe ich `make gates`, die Durchstiche und `make integration-test`.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **Behoben.** Siehe die Prüfung zu S9 unten. | V-M1, R1 bis R4 |
| F-2 MEDIUM | **Behoben.** Siehe die Prüfung zu den Doubles unten. | V-M2, F2a bis F2c, `git grep` |
| F-3 MEDIUM | **Behoben.** Das KDoc von K6 nennt den vollen Wortlaut von `SPEC-236` Nr. 5. Der Bestand enthält je eine Form mit `retiredAt`, `revokedAt` und `compromisedFrom` allein. K6b bis K6d entfernen je ein Glied und sind rot. | `PseudonymSchluesselstandTest`, `ergebnis2.tsv` |
| F-4 LOW | **Behoben.** §3 führt die vier Glieder `curve`, `generator`, `order` und `cofactor` einzeln (M26 bis M26c). Die Begründung der Äquivalenz liegt im Anbieter der JDK: SunEC verifiziert ECDSA allein auf P-256, P-384 und P-521. Diese weichen von P-256 in Kurve, Erzeuger und Ordnung zugleich ab. Die Grenze ist ausgewiesen: Ein Anbieter mit expliziten Parametern macht jedes Glied tragend. Das trägt. M25 zeigt, dass die Prüfung als Ganzes zusichert. | Plan §3, „Äquivalenz von M26 bis M26c“ |
| F-5 LOW | **Behoben.** Das KDoc von P10 kennzeichnet beide Lesarten, die Stelle (L6) und das fremde Ereignis (L4). | `AuditPruefoperationTest` |
| F-6 LOW | **Behoben.** Die Satztabelle führt den Teilsatz nur noch als **K** E17, gleich mit M43 und slice-409. | Plan §3, Zeile zu `SPEC-236` Nr. 7 d) |
| F-7 LOW | **Behoben.** Das KDoc von `Sicht` nennt die fehlend gelesene Siegelzeile, die `inner` nicht fragt. | `PseudonymSiegelTest` |
| I-1, I-2 INFO | **Nichts verlangt.** | — |

### F-1: Wiederholung der Erstbindung (S9)

- **Der genaue Ausgang wird geprüft.** Die Verliererin endet mit `assertThrows<TransactionFailed>` und der Art
  `CONFLICT`. Die Zeile der ersten bleibt erhalten. Beides gilt für den Weg über die Vorprüfung unter `EXCLUSIVE` (eine
  fehlend gelesene Zeile) und für den Weg über das gescheiterte Anlegen (drei fehlend gelesene Zeilen).
- **Die Wiederholung findet tatsächlich statt.** Der Fall ruft dieselbe Bindung `loser` erneut auf, und die Zeile wird
  dabei nicht mehr verdeckt. Nennt der Provider den Schlüssel der Zeile, bindet die Wiederholung sie. Nennt er einen
  anderen, endet sie nach Nr. 7 a) mit `PSEUDONYMIZATION_UNAVAILABLE`. Den Mangel aus dem Review, eine neue Bindung mit
  dem Provider der Gewinnerin, gibt es nicht mehr.
- **L8 ist als Lesart gekennzeichnet und trägt.** Nr. 7 b) sagt „wird einmal wiederholt wie bei einem doppelten
  Suchschlüssel (SPEC-237 Nr. 4)“. Nach `SPEC-441` Nr. 2 d) und e) heißt `CONFLICT`, dass nichts festgeschrieben ist,
  und der Anwendungsfall führt `work` neu aus. Engere Regeln wie die eine Wiederholung gehen vor. L8 legt die
  Wiederholung deshalb in den Anwendungsfall. Das KDoc nennt das ausdrücklich als „Lesart“. Die Grenze auf eine
  Wiederholung und `PSEUDONYMIZATION_UNAVAILABLE` danach trägt E18 in slice-409. Dessen DoD verlangt, L1 bis L8 zu
  bestätigen oder durch einen Satz der Spezifikation zu ersetzen.
- **Mutation des Reviews:** rot (V-M1, R3). R1 und R2 sind je Stelle einzeln rot.
- **R4 ist ehrlich ausgewiesen.** Ohne die Vorprüfung unter `EXCLUSIVE` liest `compareAndSetSeal` die Zeile selbst
  unter `EXCLUSIVE` und weist ab, das Verhalten bleibt also gleich. Rot wird der Fall allein über die Vorbedingung
  `hiddenSealReads == 0`. §3 sagt genau das. Grenze: V-2.

### F-2: Doubles der Auditprüfung

- **`PruefSchluessel` ist überall entfernt.** `git grep` findet den Namen nur noch in Plan und Review.
  `KatalogWelt.verify` bindet `MemoryAuditKeys(null)`.
- **Jeder Fall läuft über `MemoryAuditKeys`.** `StoredAuditVerifier` wird in den Testquellen an genau zwei Stellen
  gebaut: in `AuditPruefBestand.verifier` mit `PruefSchluesselSicht(custody)` über `MemoryAuditKeys` und in
  `KatalogWelt`. `MemoryAuditKeys` ist das gebundene Double; `AuditMemoryContracts` fährt `AuditKeyContract` gegen es.
  Schlüssel entstehen über `custody.introduce`, signiert wird über `custody.sign`. Fremder Mandant und P-384 kommen
  aus den Defekten `KEYS_IGNORE_SCOPE` und `KEY_INSTALLATION_WRONG_CURVE`. F2b und F2c ändern das Double und färben
  die Fälle der Prüfoperation zugleich mit den Vertragsfällen.
- **`PruefSchluesselSicht` reicht weiter und spielt allein Fehler ein.** `sign` und alles Übrige gehen per Delegation
  an das Double. `keys` wirft für einen Geltungsraum in `missing` und lässt Schlüssel in `hidden` weg. Eine eigene
  Logik des Ports hat die Sicht nicht. V-M2 zeigt, dass der eingespielte Fehler trägt.
- **Weitere eigene Umsetzungen eines Ports:** `git grep` über die Testquellen des Diffs findet keine. Die Treffer sind
  `object : AuditChainStore by …` in `AuditPruefBestand`, `AuditPruefoperationTest`, `AuditIssuerKeyRecordTest` und
  `StoredAuditVerifierTest`, dazu `Sicht : RecordStore by inner`. Sie reichen an gebundene Doubles weiter und werfen an
  einer Seitengrenze oder liefern eine Zeile als fehlend. `ReadFaults : UnitOfWork` in `AuditIssuerKeyRecordTest`
  stand schon vor dem Diff und reicht an `unit.execute` weiter. `PruefSigner` setzt keinen Port um.

## Lesarten L1 bis L8

| Lesart | KDoc | Stelle | in slice-409 |
|---|---|---|---|
| L1 | P6 „Lesart: Ein Kettenkopf …“ | `SPEC-222` Nr. 4 b), e) | DoD, Punkt Lesarten |
| L2 | P7 „Lesart: Ein Prüfpunkt, dessen Kopf vor …“ | Nr. 4 b), d) | ebenso |
| L3 | P8 „Lesart: Unzulässig sind auch `anchorHash` und `headHash` …“ | Nr. 2 c) | ebenso |
| L4 | P10 „Nr. 4 e), Lesart: Ein Ereignis eines anderen Mandanten …“ | Nr. 4 e) | ebenso |
| L5 | K3 „Lesart: Compare-and-Set auf `version` verlangt …“ | `SPEC-236` Nr. 4 c) | ebenso |
| L6 | P7, P8 und P10 „die Stelle des Befunds (Nr. 4 e)) ist seine `sequence`“ | `SPEC-222` Nr. 4 e) | ebenso |
| L7 | P1 „Lesart: Die Konfigurationsprüfung der Prüfoperation ist die Konstruktion“ | `SPEC-193` | ebenso |
| L8 | S9 „Lesart: Die Bindung beendet den Versuch …“ | `SPEC-236` Nr. 7 b), `SPEC-441` Nr. 2 d), e) | ebenso, Grenze E18 |

**Kein Fall schreibt ein Ist fest, wo die Spezifikation schweigt.** Jede Zelle der Satztabelle ohne Wortlaut steht als
**K** mit E-Nummer in slice-409. Die Fälle umgehen diese Zellen ausdrücklich:

- P3 legt die Löschung hinter beide Prüfpunkte, weil `SPEC-222` Nr. 4 b) dort „unverändert“ sagt (E2).
- P8 prüft den Kopf nur als enthalten.
- Die Abweisungen fangen `false` wie `IllegalArgumentException` (E9).
- K3 prüft keinen Sprung um zwei (E12).

Die grünen, nicht äquivalenten Mutationen M02, M08, M43, M47, M48, M49, M63 und M64 haben je eine E-Nummer. Die
äquivalenten (M26 bis M26c, M31b, M45, M62, R4) sind begründet.

## DoD

- **Prüfoperation (Liefer-Punkt 1):** erfüllt.
  - Jede Zelle der DoD hat einen Fall, P1 bis P14 und I1 bis I3. Der Vertragsfall `AVR-SC-02` deckt „fehlt“ in P5
    ab, `V` deckt den Ausweis ab.
  - Die übrigen Zellen stehen als **K**: Prüfpunkt ohne Position E4, Kopf auf beschädigtem Glied E3,
    Löschung zwischen den Prüfpunkten E2.
- **Siegelschlüssel (Liefer-Punkt 2):** erfüllt.
  - Fälle S2 bis S11. Anderer Zweck ist E7, dieselbe Kennung E17, ein Ziel ohne erfassten Stand E8, eine Abweichung
    in derselben Provider-Sicht E10.
- **Erfasster Schlüsselstand (Liefer-Punkt 3):** erfüllt.
  - Fälle K1 bis K4, K6 und K9. Der Sprung um zwei ist E12, die Sperre beim Fortschreiben eines `VAULT`-Schlüssels
    E13.
- **Satztabelle:** erfüllt. Sie steht vor der Matrix und gibt jedem Satz einen Ausgang.
- **Untergrenze:** auf `4188ce13f` erfüllt.
  - 989/1017 sind 97,25 %, die Regel nach
    [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ergibt 95.
  - Die Zeile in `SPEC-539` und die in `tools/repo/coverage/untergrenzen.txt` sind zeichengleich mit `blf-security 95`.
  - Die Historie der Spezifikation hat eine Zeile ohne ADR, Slice oder Commit.
  - `make coverage-check` gibt für `blf-security` keinen Hinweis aus.
  - Die DoD verlangt den Lauf auf dem Closure-Stand (V-3).
- **Erwartungen:** erfüllt. Jeder neue Fall nennt seine `SPEC-*`- oder `LH-*`-Stelle. Stichproben gegen den Wortlaut
  (P3 mit Nr. 4 b) „unverändert“, K6 mit Nr. 5, S9 mit Nr. 7 b)) tragen die Aussage.
- **Mutationsproben:** erfüllt. Zwei Tabellen in §3, gefahren in einem eigenen Arbeitsbaum. Zwei eigene Mutationen
  sind rot (V-M1, V-M2).
- **Reiner Test-Slice:** erfüllt.
  - `git diff --name-only c56121c15..4188ce13f` nennt außer den erlaubten Pfaden nichts. Erlaubt sind
    `blf/testing/blf-testing/src/test/`, `docs/plan/` (Plan, slice-409), `docs/reviews/`,
    `docs/developer/bauen-und-testen.md`, `spec/specification.md`, `tools/repo/coverage/untergrenzen.txt` und
    `stempel/`.
  - Kein Hauptcode ist geändert, keine Testnaht ist hinzugekommen.
  - Den Beleg mit `git diff --stat` bis zum Closure-Commit schreibt §7.
- **`make gates` grün:** belegt für `4188ce13f` (`gates5.log`, `gates-passed.head`). `make stempel-check` nennt
  keine Einheit (eigener Lauf).
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-344-review.md`.
- **Doku bei öffentlichem Vertrag:** Kein öffentlicher Vertrag ist berührt. Die neuen Testklassen stehen in
  `docs/developer/bauen-und-testen.md` (Grenze: V-1).
- **Durchstiche, Closure-Notiz, Register, Risiken, Paarungen:** stehen noch aus und gehören zur Closure (V-3).
- **DoD gegen „Ausdrücklich NICHT“ und „benannt statt gebaut“:** Keine Zeile der DoD sagt Hauptcode zu, einen Fall
  zur Betreiberbindung, die Auditprüfung der Referenzanwendung oder einen Durchstich-Test. Der Punkt „Durchstiche“
  sagt Läufe an der Closure zu, keine Fälle. Ohne Befund.

## Entscheidungs-Konformität

- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md):** Die Untergrenze stammt aus der Messung der
  gestempelten Test-Tasks von `make test`. Kein Fall liegt im Quellsatz `durchstich`.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a):** Alle neuen Fälle sind Units ohne
  Testumgebung. Kein eigener Fake eines Ports, siehe F-2. §Übergang: Die Integrationsstempel sind gültig.
- **[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b):** Die Fälle laufen über `SatzWelt`, `MemoryRecordStore` mit den deklarierten Tabellen, `MemoryPseudonymKeys`
  mit `PseudonymDefect`, `MemoryAuditKeys` und die Fakes von `MemoryContracts`.

## Plan gegen Code

Jede Zeile der Datei-Tabelle in §3 hat ihre Änderung im Diff. `blf/core/blf-security/src/test/` bleibt unverändert, wie
§3 sagt. Der Nachtrag zu F-2 in §3 beschreibt den Code. Die Klassen, die §3 als neu oder geändert nennt, sind im Diff.
Abweichung: V-2.

## Befunde

### V-1 — LOW: `docs/developer/bauen-und-testen.md` nennt die Schlüssel der Auditprüfung nicht

Der Absatz sagt: „Ihr Aufbau `AuditPruefBestand` liegt über den Fakes, die die Vertragsfälle von `UnitOfWork`,
`AuditLog`, `AuditChainStore` und `TenantRegistry` bestehen.“ Seit `0c2df71c3` liest er die Schlüssel über
`MemoryAuditKeys`, das die Vertragsfälle von `AuditKeyContract` besteht. Der Absatz sagt also weniger, als da ist, und
nichts Falsches. Die Closure ergänzt `AuditKeyProvider` in der Aufzählung. Dasselbe gilt für das KDoc der Klasse in
seinem ersten Satz; der letzte Satz nennt `MemoryAuditKeys` dort schon.

### V-2 — LOW: „Stand nach dem Lauf“ in §3 nennt einen älteren Stand

§3 nennt „`make gates` auf dem Stand mit dem Fall zu M18b“ und 833 von 976 Zweigen. Der letzte Gate-Lauf ging auf
`4188ce13f` (`gates5.log`) mit 989 von 1017 Zeilen und 835 von 976 Zweigen. Die Zeilenzahl und damit die Untergrenze
bleiben gleich. Die Closure nennt in §7 den Stand und den Lauf, auf dem sie die Untergrenze belegt.

Grenze zu R4: S9 prüft mit `hiddenSealReads == 0`, ob die Verdeckung so lief, wie der Fall sie beschreibt. Damit hängt
der Fall an der Zahl der Lesezugriffe auf die Siegelzeile. Entfällt die Vorprüfung, verhält sich der Code gleich, aber
der Fall wird rot. Das ist kein Ist zu einem Ergebnis, über das die Spezifikation schweigt, und §3 legt es offen.
Nacharbeit ist nicht verlangt. Es lohnt sich als Satz im Lerneintrag: Eine Vorbedingung des Aufbaus kann eine
Mutation rot färben, die sich im Verhalten nicht unterscheidet.

### V-3 — Läufe und Belege an der Closure

- Der Diff reicht über den Core hinaus (`blf/testing/`). Die Closure fährt `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` nacheinander, auf dem Stand nach dem letzten Merge von
  `main` ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- Nach dem Merge von `main` belegt `make coverage-check` die Untergrenze 95 auf dem Closure-Stand neu.
- `make stempel-check` darf danach keine Integrations- oder Generator-Einheit nennen. Nennt es eine, fährt die Closure
  `make integration-test` und committet die Stempel.
- §7 trägt `git diff --stat` vom Start- bis zum Closure-Commit, die Finding-Klassen des Reviews in den genannten
  Beobachtungen, den Ausgang der drei Risiken aus §6 und den Lerneintrag.

## Verdikt

**Die DoD ist bis zur Closure erfüllt.** Erfüllt sind die drei Liefer-Punkte, die Satztabelle, die Erwartungen, die
Mutationsproben, die Pfadliste des reinen Test-Slice, `make gates` auf `4188ce13f` und das Review. F-1 und F-2, die
den Merge blockierten, sind behoben. Die Mutation des Reviews ist jetzt rot (V-M1), und die Schlüssel laufen allein über
das gebundene Double (V-M2, F2b, F2c). F-3 bis F-7 sind erledigt.

Den Slice blockiert keine Nacharbeit am Code. Offen für die Closure sind:

- V-3: die drei Durchstiche, die Untergrenze auf dem Closure-Stand und `make stempel-check` nach dem Merge von `main`;
- V-1: eine Zeile in `docs/developer/bauen-und-testen.md`;
- V-2: der Stand in §3 bzw. §7;
- die Pflichten der Closure aus der DoD: Notiz, Register, Ausgang der drei Risiken aus §6 und Paarungen.

# Verifikation: slice-388 — 2026-12-12

**Frage:** Bauen wir es richtig? Gegen die DoD von slice-388, die Entscheidung des Menschen in §1 (Kennzeichen
`uniqueMatchKey` und `targetDerivedReasonCode`) und Befund F-1 des Reviews vom 2026-12-12.

**Gegenstand:** Zweig `slice-388`, HEAD `008847163` (enthält den Merge von `main` mit `15cd2caa5`). Arbeitsbaum
`open-iam-slice-388`. **Modell:** claude-opus-5-5. Durchstiche liefen nicht; sie laufen an der Closure
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).

## Selbst gefahrene Sensoren

- `make gates` (MemoryMax 12G) auf `008847163`: Exit 0, Arbeitsbaum danach sauber.
- `make stempel-check` auf `008847163`: Exit 0, „Selbstprobe und Stempel gueltig“; es nennt keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel.
- `make contract-test`, dann `make integration-test` (8G) auf `008847163`: Exit 0, fünf Einheiten PASS.
- `STICHPROBE_INTEGRATION=integration-open-iam-connector-keycloak-jdk21 make integration-test` (8G): Exit 0, die
  Keycloak-Einheit lief (`stichprobe PASS`), Hash gleich dem Stempel.
- Mutation `view-clients` in `referenzanwendung/keycloak/realm-openiam-ziel.json`, `make test` (6G, Wegwerfbaum,
  danach entfernt): Exit 2, `RealmRechteKopplungTest` rot in `test` und `testJdk25`.

Hinweis zum Ablauf: `make integration-test` scheiterte zuerst mit Exit 2 an der Vorbedingung
`build/reports/contract-test/contract-test.json`, weil ein vorher gefahrenes `make stempel-check` die Berichte neu
abgelegt hatte. Nach `make contract-test` lief es grün. Das ist kein Befund dieses Slice. Ein eigener, abgebrochener
Lauf hat den Keycloak-Stempel kurz entzogen; der erzwungene Lauf hat ihn mit demselben Hash wieder geschrieben, der
Arbeitsbaum ist sauber.

## DoD

- **Vertragsfälle — erfüllt.** Der Bericht der gefahrenen Einheit führt `TGT-CT-01` bis `-06`, `-11`, `-12` und
  `-14` mit Status PASS; der Fake (`memory`) im Bericht von `make contract-test` führt dieselben neun `ruleId`.
- **Systemfälle — erfüllt.** Der Fall `I K 1` (Pflichteinrichtung) steht nicht mehr im Quellsatz `durchstich`; §3
  „Plan des Laufs“ und die Matrix nennen Quelle, Ziel und Zusicherungen. Dazu Rechtegrenze, drei Fehlerantworten und
  Realm `master`.
- **Umgestellt — erfüllt.** Stempel gültig und vom Lauf bestätigt; `src/integration/compose.yaml` mit Keycloak allein,
  Image und Digest wie `referenzanwendung/compose-keycloak.yaml`; `SPEC-542` Anm. 10 Nr. 9 und Historienzeile.
- **`make gates` — erfüllt;** Durchstiche und Aggregat auf dem Stand für `main` sind Sache der Closure.
- **Review — erfüllt.** F-1 behoben (unten).
- **Doku — erfüllt.** `SPEC-450` Nr. 5 und Nr. 10, `harness/README.md` §Sensors und Sensor-Belege,
  `harness/sensors/integration-test.md`.
- **Closure-Notiz, Register, Risiken aus §6, Paarungen — offen;** §7 trägt bisher allein die Review-Zeile.

DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“: Keine Zeile sagt zu, was dort ausgeschlossen ist. Der
Hauptcode des Connectors ist unverändert.

## F-1 — behoben

`RealmRechteKopplungTest` (Referenzanwendung, `make test`) vergleicht Realm-Rollen, Client-Rollen und Gruppen des
Service-Accounts von `openiam-provisioning` in beiden Realm-Dateien. Die Mutation `view-clients` in der Datei der
Referenzanwendung färbt ihn rot (selbst gefahren). Der Stempel der Einheit wird bei einer Änderung an einer der beiden
Dateien ungültig: Die Referenzanwendung hängt an `:open-iam-connector-keycloak`, dessen Verzeichnis samt
`src/integration/` in ihrer Hülle liegt. Der Sensor-Beleg in `harness/README.md` nennt Rollenfall und Kopplungsfall.
Die Klasse `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` ist für diesen Umzug abgedeckt.

## Kennzeichen und Adapter ohne Kennzeichen

Keine Schwächung. Beide Kennzeichen stehen auf `false`. Ohne `uniqueMatchKey` ist der Zweig in `readsAllHits` der
bisherige Code mit beiden Orakeln; ohne `targetDerivedReasonCode` gibt `ownReasonCodes` die Liste unverändert zurück,
und der erwartete `reasonCode` bleibt `REVOKE_REFUSED`. Das zusätzliche Orakel bei zwei Abweisungen greift nur mit
Kennzeichen. `make contract-test` meldet weiter 152 Fälle für `open-iam-testing`, alle PASS.

## Merge von `main`

Nichts verloren. Gegen `15cd2caa5` ändert der Zweig in `SPEC-542` Anm. 10 Nr. 9 allein die Zeile „Umgestellte
Adapter“ (`open-iam-connector-keycloak` ergänzt); „Teilweise umgestellte Adapter: `blf-persistence-postgresql`“ und
die Historienzeile dazu vom 2026-12-11 stehen. `harness/sensors/integration-test.md` führt alle drei Einheiten,
`harness/README.md` die Zeile des neuen Targets; in der Zeile von `make durchstich-keycloak` fehlt „Pflichtrolle“, weil
der Fall umzog. `repo.mk` und `.a-check.yml` tragen die Änderungen des Slice über `main`.

## Befunde

- **V-1 INFO:** `008847163` nimmt aus der Zeile von `make test` in `harness/README.md` „Rechte im Keycloak-Realm“
  wieder heraus, das `13aa21eac` eingetragen hatte; die Commit-Nachricht nennt das nicht. Den Kopplungsfall nennt
  weiter der Sensor-Beleg. Ob die Zeile ihn nennen soll (AGENTS.md §4), entscheidet die Closure; blockiert nicht.
- **V-2 INFO:** Der Kopplungsfall vergleicht die direkten Zuordnungen des Service-Accounts, nicht Zusammensetzungen
  oder Standardrollen. Beide Dateien definieren derzeit keine zusammengesetzte Realm-Rolle und keine `defaultRole`;
  eine solche Ergänzung allein in der Datei der Referenzanwendung bliebe unbemerkt. Restrisiko, kein Fehler.

## Verdikt

**Bestanden, mit Auflagen an die Closure.** Kein blockierender Befund.

Auflagen an die Closure:

1. `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` und `make integration-test` auf dem
   Stand, der nach `main` geht, Exit 0 mit Commit, Dauer je Target in §7 (DoD Punkt 4). Vor `make integration-test`
   muss `build/reports/contract-test/contract-test.json` aus `make contract-test` vorliegen.
2. Closure-Notiz mit Lerneintrag, Verweis auf diese Verifikation, Register-Beleg (§8 nennt zwei offene
   Beobachtungen), Ausgang je Risiko aus §6.
3. V-1 entscheiden.

# Slice slice-440: Abweichungen zwischen Fällen und Festlegungen der Keycloak-Anbindung und des Testkits entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode und Double wie die übrigen Träger der Welle (etwa
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md));
die Ränder der Tags
trägt
[slice-441](../done/wave-011-testabdeckung/slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md).

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.

**Berührte Spec-Stellen:** `SPEC-450` Nr. 5 und Nr. 10 · `SPEC-220` Nr. 1 a), Nr. 3, Nr. 6 a) und Nr. 9 c)
· `SPEC-365` Nr. 3 c) ·
`SPEC-138` Nr. 7 · `SPEC-452` Nr. 2 e) · `SPEC-299` Nr. 2 · `SPEC-366` Nr. 10 · `SPEC-441` Nr. 10 b) · `SPEC-104`.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-440`

**Autor:** Claude (Planner, Closure von
[slice-424](../done/wave-011-testabdeckung/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht danach eine Entscheidung des Architects: Die Spezifikation legt die
Reaktion fest, oder der Fall prüft nur noch, was die Stelle sagt, oder der Fall entfällt mit Entscheidung als Ziel
der Umzugsbilanz. Die Stellen sind beim Review und der Nachschau von slice-424 aufgefallen; dort bekam keine eine
Entscheidung, weil der Slice nur Kommentare ändert und der Tag die Abweichung als Freitext zeigt. Die Klasse „Fall
schreibt Ist fest, wo die Festlegung schweigt oder anders sagt“ kehrte dort in sieben Stellen wieder
(`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`).

1. **Mehrdeutiges Abgleichsmerkmal:** `KeycloakTargetTest` „zwei Benutzer mit demselben Abgleichsmerkmal sind
   mehrdeutig“ erwartet `failure` `AMBIGUOUS`. `SPEC-450` Nr. 5: „Mehr als ein Treffer ist `MATCH_AMBIGUOUS`; der
   Connector liefert sie alle in `matches` ohne `failure` … `readState` meldet mehr als einen Treffer nie als
   `failure`“. Lesart A: Der Connector hält Nr. 5 nicht, der Code ändert sich. Lesart B: `SPEC-220` Nr. 4 (mehr als ein
   Benutzer ist mehrdeutig) nennt den Fehler des Connectors, Nr. 5 gilt für das Double; der Wortlaut „nie“ trägt B
   nicht. Lesart C: Die Spezifikation nennt beides mit Bedingung.
2. **Standard-Rolle des Realms außerhalb der Positivliste:** `KeycloakTargetVerbotTest` erwartet
   `MAPPING_VIOLATION`; `SPEC-220` Nr. 6 a) nennt `PRIVILEGE_EXCEEDED`, wenn die Positivliste die Rolle nicht
   nennt, `MAPPING_VIOLATION`, wenn sie sie nennt. Lesart A: Der Fall prüft den Zweig „Positivliste nennt sie“; dann
   fehlt der Fall für den anderen Zweig. Lesart B: Der Code liefert den falschen Code.
3. **Abbildung ohne Feld für das Kennzeichen:** `KeycloakTargetOwnershipTest` „ohne Feld für das Kennzeichen“
   erwartet beim `apply` `MAPPING_VIOLATION` und kein Schreiben; `SPEC-365` Nr. 3 c) nennt
   `CONNECTOR_CONFIGURATION_INVALID` für die Abbildung ohne den Nachweis, zum `apply` sagt der Satz nichts. Lesart A:
   Die Abbildung scheitert vor dem `apply` (`checkMapping`), der Fall prüft den falschen Pfad. Lesart B: Das `apply`
   kennt eine zweite Abweisung, die die Spezifikation nennen muss.
4. **Realm `master`:** `KeycloakTargetTest` „Realm master ist kein Ziel“ erwartet aus `readState`
   `MAPPING_VIOLATION`; `SPEC-220` Nr. 1 a) nennt den Verstoß am Feld `scope` bei `checkMapping`, Vorlegen und
   Freigeben mit `CONNECTOR_CONFIGURATION_INVALID`, keine Verbindung. Der Fall prüft `readState` mit
   `MAPPING_VIOLATION` und keinem Token. Die Integration aus
   [slice-426](../done/wave-011-testabdeckung/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md)
   beobachtet beim selben Connector für `readState` die Schreibweisen `master`, `Master` und `MASTER`, für
   `apply` den Realm `master`: beide Pfade ergeben `MAPPING_VIOLATION` und lassen den Anfragezähler unverändert.
   `SPEC-220` Nr. 9 c) belegt die Abweisung des Verwaltungs-Realms. Den Laufzeitcode von `readState` und `apply`
   ordnet der Architect getrennt von `checkMapping`, Vorlegen und Freigabe ein.
5. **Groß- und Kleinschreibung von Rollen, Client und Gruppenpfad:** `KeycloakTargetVergleichTest` und
   `KeycloakTargetKindsTest` halten Rollennamen ohne, Clientname und Gruppenpfad mit Unterscheidung fest;
   `SPEC-138` Nr. 7 delegiert an „den Standard der Familie“, `SPEC-220` Nr. 3 nennt für Keycloak allein den
   Benutzernamen, `SPEC-452` Nr. 2 e) verweist für den Pfad auf die Vergleichsregeln des Ziels.
6. **Fallkatalog `provisioning-target`:** `ContractGateTest.expectedFixtures` führt `TGT-CT-01` bis `06`, `11`, `12`,
   `14`; `SPEC-450` Nr. 10 definiert `TGT-CT-01` bis `15`, es fehlen `07` bis `10`, `13` und `15`. Der Satz
   „Fallkatalog je Port“ (`SPEC-299` Nr. 2) trägt den Ist-Stand des Doubles nicht ganz. Lesart A: Die fehlenden Fälle
   sind Pflichtfälle des Doubles, der Katalog wächst. Lesart B: Die Spezifikation nennt, welche Fälle ein Double
   führt. Der Vertragsbericht von `KeycloakIntegrationTest` aus
   [slice-426](../done/wave-011-testabdeckung/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md)
   beobachtet auf dem realen Connector PASS für neun Kennungen: `TGT-CT-01` bis `TGT-CT-06` vollständig,
   `TGT-CT-11`, `TGT-CT-12` und `TGT-CT-14` teilweise. Für `TGT-CT-11` fehlen `STABLE_ID` und `PRESELECTED_ID`.
   `TGT-CT-12` enthält allein den ersten Fall mit drei Störungen am `ASSIGN`, `TGT-CT-14` den ersten und sechsten
   Fall. Der Architect entscheidet den Geltungsbereich von `TGT-CT-07` bis `TGT-CT-10`, `TGT-CT-13`, `TGT-CT-15`
   sowie der offenen Teilfälle für das Double und den realen Connector. Die Variante des zweiten Falls von
   `TGT-CT-12` zum ungeschriebenen Feld ist in Nr. 9 konkretisiert.
7. **`SourcePort` und `SPEC-441` Nr. 10 b):** `JavaCallersTest`
   `sourcePortBestehtAusDreiTeilenOhneEigeneOperation` nennt `SPEC-441` Nr. 10 b); der Absatz gilt für Teile eines
   Ports in `blf-api`, `SourcePort` liegt in `open-iam-api`, sein Block mit den drei Teilen steht in `SPEC-366`
   Nr. 10. Lesart A: Der Tag zeigt auf `SPEC-366` Nr. 10, `SPEC-441` Nr. 10 b) bleibt als Rangzeiger der Regel.
   Lesart B: `SPEC-441` Nr. 10 gilt für jeden Port, den die Spezifikation in Teile schneidet; dann sagt sie es.
   `SPEC-366` Nr. 10 verweist selbst auf `SPEC-441` Nr. 10 und `SPEC-181`, spricht für Lesart B.
8. **Frage an den Architect — „Vertrag“ in `SPEC-104`:** Meint „Vertrag“ in `SPEC-104` jeden Vertrag in
   `open-iam-api`? Die Antwort entscheidet, ob ein Satz in `SPEC-104` die Java-Nutzbarkeit der fünf Verträge
   (`JavaCallersTest`, Tag `SPEC-104`, Review F-15) festlegt oder ob ein Pflichtfall sie trägt; bis dahin zählt der
   Tag der fünf Verträge die größere Zusage.
9. **`TGT-CT-12` zweiter Fall, Feld „ungeschrieben“:** `KeycloakTargetKindsTest` „TGT-CT-12 weist das Ziel den ersten
   Entzug ab, geht der zweite raus, ohne neue Zuordnung und ohne Aktivieren“ (Tag `TGT-CT-12 zweiter Fall`).
   `SPEC-450` Nr. 10 nennt für `keycloak` ein freischaltbares Feld; der Connector führt keines, `emailVerified` kommt
   im Hauptcode nicht vor, der Fall prüft den Teil „Feld ungeschrieben“ nicht. Lesart A: Der Connector führt das Feld,
   der Code ändert sich und der Fall prüft es. Lesart B: Die Spezifikation nennt das Feld nur für ein Ziel, das es
   führt; dann trägt der Tag nur den Teil, den der Fall prüft. `wave-006-adapter` trägt den Fall 2 nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle über die hinaus, die eine Entscheidung verlangt — die Ränder der Tags (Ist ohne Festlegung in
  `JavaCallersTest`, Zahlen, Rollennamen) trägt slice-441; sie hängen an Nr. 8 nur in einem Punkt, den slice-441 nennt.
- Keine Änderung des Verfahrens von `make spec-abdeckung` — die eingerückte Tabelle und die Herkunft des
  Verbraucher-Projekts trägt slice-442.
- Keine Entscheidung über Fälle anderer Module — der Gegenstand ist die Liste oben.
- Kein Anheben einer Untergrenze — die Module liegen in `make coverage-check` (`SPEC-537`) unverändert.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Je Nummer 1 bis 9 steht die Wahl des Architects in §3 vor dem ersten Eingriff (Lesart und
      Wortlaut der Stelle); wo die Spezifikation die Reaktion festlegt, steht sie in `spec/specification.md`, ohne ADR
      und Slice im Text; wo sie schweigen bleibt, steht die Stelle in §7 als benannte Grenze mit Träger.
- [ ] Fälle und Code: Zustandsraum und Satztabelle in §3 vor dem ersten Fall. Zustandsraum je Nummer aus dem Wortlaut:
      Nr. 1 Zahl der Treffer (0 · 1 · 2 · mehr als 2) gegen Ort der Meldung (`matches` · `failure`); Nr. 2 Rolle
      (in der Positivliste · außerhalb) gegen Code (`MAPPING_VIOLATION` · `PRIVILEGE_EXCEEDED`); Nr. 3 Feld für das
      Kennzeichen (vorhanden · fehlt) gegen Pfad (`checkMapping` · `apply`); Nr. 4 Realm (`master` · anderer) gegen Pfad
      (`checkMapping` · `readState` · `apply` · Vorlegen · Freigeben);
      Nr. 5 Schreibweise (gleich · nur im Fall verschieden)
      je Rolle, Client, Gruppenpfad; Nr. 6 die sechs fehlenden Kennungen und die drei Teilkennungen auf den Pfaden
      Double und realer Connector (vollständiger Fall · Teilfall · Ausnahme mit Grund). Jeder Satz der zitierten
      Stellen steht in der Satztabelle mit Zelle und Fall, Probe mit Träger oder
      Ausnahme mit Grund. Jeder geänderte oder neue Fall wird unter der Mutation seiner Entscheidung rot.
- [ ] Tags: Jeder Fall der Liste trägt `@spec` mit der Stelle, deren Nummer gegen den Wortlaut gelesen ist; ein Tag
      nennt keine Abweichung als Zusage; `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-450`, `SPEC-220`, `SPEC-365`, `SPEC-138`, `SPEC-452`, `SPEC-299`, `SPEC-366`, `SPEC-104`, Historie) | update | Reaktionen und Lesarten der Nummern 1 bis 9, soweit der Architect sie festlegt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetTest`, `KeycloakTargetVerbotTest`, `KeycloakTargetOwnershipTest`, `KeycloakTargetVergleichTest`, `KeycloakTargetKindsTest`) | update | Fälle und Tags nach der Entscheidung |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` | update (bedingt) | wo die Entscheidung das Ist des Connectors ändert (Nr. 1 bis 4) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (`KeycloakIntegrationTest`) | update (bedingt) | Nr. 4 und 6, Laufzeitpfade und Vertragsbericht nach der Entscheidung |
| `iam/testing/open-iam-testing/src/test/` (`ContractGateTest`, Katalog des Doubles) | update (bedingt) | Nr. 6, wenn der Katalog wächst |
| `iam/ports/open-iam-api/src/test/java/` (`JavaCallersTest`) | update | Tag der Nr. 7 und, nach Nr. 8, der Verträge |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Vor dem ersten Eingriff** (Reihenfolge): (1) Der Implementer liest je Nummer Wortlaut der Stelle und Rumpf des
Falls und schreibt Zustandsraum und Satztabelle. (2) Der Architect wählt je Nummer die Lesart und beantwortet Nr. 8.
(3) Erst dann entstehen Änderungen. Eine Nummer ohne Lesart ist ein Befund, kein Fall.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Je Entscheidung eine Mutation im Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6): Nr. 1 Treffer in `failure` statt `matches`; Nr. 2 Code vertauscht;
Nr. 3 und Nr. 4 Pfad der Abweisung ausgelassen; Nr. 5 Vergleich ohne Unterscheidung; Nr. 6 ein Fall des Katalogs
gestrichen. Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und
`pgrep -ax make`, nie neben einem fremden `make`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-424](../done/wave-011-testabdeckung/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)
liegt in `done/` und gemergt auf `main`; kein Slice in `in-progress/` ändert Testdateien von
`open-iam-connector-keycloak` oder `open-iam-testing` in großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Satztabelle hat mehr als rund 30 Zeilen mit Ausgang „Fall ändert sich“; dann
  teilt der Planner nach Testdatei.
- `in-progress` → `open` (blockiert): Der Architect legt Nr. 8 nicht fest; dann entscheidet der Operator, und der
  Teil der Verträge in `JavaCallersTest` wartet in slice-441.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Entscheidung ändert das Ist des Connectors (Nr. 1 bis 4); dann ändern sich Fälle der Integrationseinheit
  `integration-open-iam-connector-keycloak-jdk21`, und die Closure fährt `make integration-test`.
- Eine Lesart widerspräche dem Lastenheft
  ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f), Lastenheft sticht);
  sie wird eine benannte Grenze mit Träger, keine Festlegung.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieser Liste;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Tag nennt die Abweichung nicht als Zusage.

Alle berührten Sub-Areas GF.

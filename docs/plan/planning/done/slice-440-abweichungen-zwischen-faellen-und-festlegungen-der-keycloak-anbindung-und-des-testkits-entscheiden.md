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
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) und l) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.

**Abgleich mit dem Lastenheft 0.105.1** (Architect, 2026-12-17):

- [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)
  ist seit der Planung unverändert.
- [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
  ist neu und berührt die Liste an zwei Stellen: i) verlangt, dass der Connector nicht unterstützte oder nicht sicher
  ausführbare Operationen vor dem Schreiben abweist und seine Garantien nachgewiesen sind (trägt Nr. 3, Nr. 4 und
  Nr. 6); l) lässt die Zusagen der IAM-Provisionierung unverändert und gibt den Connectoren keine weitere Operation.
- [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)
  ist in c) nur im Wortlaut der Transportabsicherung geändert;
  [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)
  a) nennt die Contract-Tests jedes Connectors (Nr. 6).
- [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
  bis
  [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  und
  [LH-RB-07](../../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)
  („Keycloak kein Pflicht-IdP“) betreffen Authentisierung, Restore und Policy, nicht den Connector als
  Provisionierungsziel; keine Nummer ändert sich dadurch.

**Berührte Spec-Stellen:** `SPEC-220` Nr. 1, Nr. 4 und Nr. 6 · `SPEC-138` Nr. 7 · `SPEC-441` Nr. 10 · `SPEC-104` ·
Historie. Gelesen und unverändert: `SPEC-450` Nr. 5 und Nr. 10 · `SPEC-365` Nr. 3 · `SPEC-452` Nr. 2 e) und l) ·
`SPEC-299` Nr. 2 · `SPEC-366` Nr. 10.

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

- [x] Entscheidung: Je Nummer 1 bis 9 steht die Wahl des Architects in §3 vor dem ersten Eingriff (Lesart und
      Wortlaut der Stelle); wo die Spezifikation die Reaktion festlegt, steht sie in `spec/specification.md`, ohne ADR
      und Slice im Text; wo sie schweigen bleibt, steht die Stelle in §7 als benannte Grenze mit Träger.
- [x] Fälle und Code: Zustandsraum und Satztabelle in §3 vor dem ersten Fall. Zustandsraum je Nummer aus dem Wortlaut:
      Nr. 1 Zahl der Treffer (0 · 1 · 2 · mehr als 2) gegen Ort der Meldung (`matches` · `failure`); Nr. 2 Rolle
      (in der Positivliste · außerhalb) gegen Code (`MAPPING_VIOLATION` · `PRIVILEGE_EXCEEDED`); Nr. 3 Feld für das
      Kennzeichen (vorhanden · fehlt) gegen Pfad (`checkMapping` · `apply`); Nr. 4 Realm (`master` · anderer) gegen Pfad
      (`checkMapping` · `readState` · `apply` · Vorlegen · Freigeben);
      Nr. 5 Schreibweise (gleich · nur im Fall verschieden)
      je Rolle, Client, Gruppenpfad; Nr. 6 die sechs fehlenden Kennungen und die drei Teilkennungen auf den Pfaden
      Double und realer Connector (vollständiger Fall · Teilfall · Ausnahme mit Grund). Jeder Satz der zitierten
      Stellen steht in der Satztabelle mit Zelle und Fall, Probe mit Träger oder
      Ausnahme mit Grund. Jeder geänderte oder neue Fall wird unter der Mutation seiner Entscheidung rot.
- [x] Tags: Jeder Fall der Liste trägt `@spec` mit der Stelle, deren Nummer gegen den Wortlaut gelesen ist; ein Tag
      nennt keine Abweichung als Zusage; `make spec-abdeckung` endet ohne Befund, die Matrix liegt mit Commit vor.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
      Beleg: `make gates` Exit 0 auf `63c2936da`;
      `make keycloak-e2e-embedded` Exit 0 auf `8771143c6`
      (KeycloakDurchstichTest 12/12, GanzerWegTest 1/1), gefahren an der Closure.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-220`, `SPEC-138`, `SPEC-441`, `SPEC-104`, Historie) | update | Reaktionen und Lesarten der Nummern 1 bis 9, soweit der Architect sie festlegt (Tabelle unten) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetTest`, `KeycloakTargetVerbotTest`, `KeycloakTargetOwnershipTest`, `KeycloakTargetVergleichTest`, `KeycloakTargetKindsTest`) | update | Fälle und Tags nach der Entscheidung |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`, `Grants`) | update | Nr. 1 (`find`), Nr. 2 (`Grants.standardRole` genau), Nr. 3 (`NONE` wie fehlendes Kennzeichen) und Nr. 5 (`UserGrants.key`, `rolesWrite`) ändern das Ist des Connectors; Nr. 4 lässt es |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (`KeycloakIntegrationTest`) | update | Nr. 4: Tag auf `SPEC-220` Nr. 1 a); Nr. 6: Kommentar des Vertragsberichts nennt die Träger der fehlenden Teile |
| `iam/testing/open-iam-testing/src/test/` (`ContractGateTest`) | update | Nr. 6: Der Katalog wächst in diesem Slice nicht; der Kommentar von `expectedFixtures` nennt Teilmenge und Träger |
| `iam/ports/open-iam-api/src/test/java/` (`JavaCallersTest`) | update | Tag der Nr. 7; nach Nr. 8 ein Fall über jedes öffentliche Interface von `open-iam-api` |
| `iam/ports/open-iam-api/src/test/kotlin/` (`JavaFremdeSignaturen.kt`) | neu | Nr. 8: gestellte Kotlin-Interfaces der Gegenprobe je Merkmal (Value Class als Parameter, Rückgabe, Typargument; `suspend`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `docs/plan/planning/in-progress/roadmap.md` (Zeile `wave-006-adapter`, Drift-Log) | update | Träger der Nr. 6 und Nr. 9 in der Zeile der Welle (Review F-4) |
| `docs/plan/planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md` | update | Träger der Nr. 2 bis 4 für `checkMapping`, Vorlegen und Freigeben (Review F-4) |
| `docs/plan/planning/open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md` | update | Träger der Nr. 4 für `listAccounts` (Review F-4) |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Vor dem ersten Eingriff** (Reihenfolge): (1) Der Implementer liest je Nummer Wortlaut der Stelle und Rumpf des
Falls und schreibt Zustandsraum und Satztabelle. (2) Der Architect wählt je Nummer die Lesart und beantwortet Nr. 8.
(3) Erst dann entstehen Änderungen. Eine Nummer ohne Lesart ist ein Befund, kein Fall.

**Entscheidungen des Architects** (2026-12-17, gegen Lastenheft 0.105.1). Je Nummer die Wahl, der tragende Wortlaut,
was die Spezifikation danach sagt und was der Implementer ändert. Keine Wahl ist eine Lesart des Lastenhefts; eine
Frage an den Operator entsteht nicht.

| Nr. | Wahl | Wortlaut, der sie trägt | Spezifikation | Fälle und Code |
|---|---|---|---|---|
| 1 | Lesart A: `SPEC-450` Nr. 5 gilt für jeden Connector, auch für `keycloak` | `SPEC-450` Nr. 5 „nie als `failure`“; `SPEC-220` Nr. 4 nennt den Ausgang des Auftrags, den das Framework aus der Zahl der Treffer bildet; [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative und [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) d) verlangen Quarantäne ohne Anlage und Änderung, das Framework hält das für beide Formen | `SPEC-220` Nr. 4, letzter Satz: `readState` liefert alle Treffer ohne `failure` | `find` liefert jeden Treffer vollständig gelesen statt `AMBIGUOUS`; der Fall „zwei Benutzer … mehrdeutig“ prüft zwei Treffer ohne `failure`, Tag `SPEC-450` Nr. 5 und `SPEC-220` Nr. 4; Zustandsraum 0 · 1 · 2 · mehr als 2 Treffer |
| 2 | Lesart A, präzisiert: `PRIVILEGE_EXCEEDED` ist der Ausgang des Auftrags, den das Framework vor dem Aufruf bildet; der Connector antwortet auf die Standard-Rolle in `assignments` immer mit `MAPPING_VIOLATION` | `SPEC-137` Nr. 8 (vor dem Aufruf, auch nicht zum Lesen); `SPEC-450` Nr. 2 c) (die Zielvorgabe führt allein Zuordnungen der Positivliste) | `SPEC-220` Nr. 6 a) trennt Auftrag und Connector; die Standard-Rolle ist allein der genaue Name `default-roles-` und Realm in Kleinschreibung, den Keycloak bildet (Review F-2, [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) „Sicht“: allein „die Standard-Rolle des Realms“ ist ausgenommen) | `Grants.standardRole` vergleicht genau mit `"default-roles-" + realm.lowercase()`; der zweite Fall in `KeycloakTargetVerbotTest` trägt `SPEC-220` Nr. 6 a) ohne Abweichung; den Zweig „außerhalb“ am Auftrag trägt `StandardRolleAusserhalbPositivlisteTest`; Fälle F-2 in der Liste unten |
| 3 | Lesart A mit zweiter Abwehr: `checkMapping` weist die Abbildung ab (`SPEC-365` Nr. 3); erreicht sie den Connector dennoch, legt `apply` nichts an | `SPEC-365` Nr. 3 (der Nachweis ist Pflicht der Abbildung); [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) (vor dem Schreiben abweisen) | `SPEC-220` Nr. 1 b) neu; `ownershipMarker = NONE` gilt wie ein fehlendes Feld (Review F-3, `SPEC-452` Nr. 2 c)) | `KeycloakTarget.markerField` liefert bei `NONE` kein Feld, `create()` weist ab; Tag des Falls `SPEC-220` Nr. 1 b); Fall F-3 in der Liste unten; Pfad `checkMapping`: Ausnahme, der Port führt die Operation im Code nicht, Träger [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) |
| 4 | wie Nr. 3: `checkMapping`, Vorlegen und Freigeben mit `CONNECTOR_CONFIGURATION_INVALID`; `readState`, `apply` und `listAccounts` dauerhaft `MAPPING_VIOLATION` ohne Verbindung und ohne Token | [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a) und Negative (Verwaltungs-Realm: kein Aufruf am Ziel); [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | `SPEC-220` Nr. 1 a) ergänzt | kein Code; Tags von `KeycloakTargetTest` und `KeycloakIntegrationTest` auf `SPEC-220` Nr. 1 a) statt Nr. 9 c); `checkMapping`, Vorlegen und Freigeben: Träger slice-247; `listAccounts`: Träger [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| 5 | Rollennamen beider Arten, `clientId` und Gruppenpfad gelten genau, mit Groß-/Kleinschreibung | `SPEC-138` Nr. 7 überlässt es dem Ziel, `SPEC-220` nannte es nicht; [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Fremdbestand)“ und e): Ein Vergleich ohne Schreibweise kann eine fremde Rolle `Viewer` als `viewer` der Positivliste lesen und entziehen; der genaue Vergleich scheitert schlimmstenfalls mit `TARGET_DEFINITION_MISSING` | `SPEC-220` Nr. 6 b) neu; `SPEC-138` Nr. 7 verweist darauf | `UserGrants.key` und `Grants.rolesWrite` (heute `associateBy { … lowercase() }`) vergleichen genau; der Fall „Rollennamen gelten ohne Groß-Kleinschreibung“ kehrt sich um; ein Fall belegt, dass eine fremde Rolle in anderer Schreibweise weder als gehalten zählt noch entzogen wird; ein zweiter, dass beim Zuordnen genau die verlangte Schreibweise zugeordnet wird (Review F-1) |
| 6 | Lesart A: Der Katalog ist `TGT-CT-01` bis `TGT-CT-15` für Double und jeden Connector; die Spezifikation bleibt | `SPEC-299` Nr. 2 („mit der dort vorgeschriebenen Fallmenge“), `SPEC-450` Nr. 10; [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a), [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | unverändert | kein neuer Fall: Jeder fehlende Fall prüft eine Operation oder ein Feld, das der Port im Code noch nicht führt (`allowedChanges`, `checkMapping`, `listAccounts`, `lockShared`, `runDate`, `STABLE_ID`, `PRESELECTED_ID`, Attribute). Er kommt mit der Angleichung von `ProvisioningTarget` an `SPEC-450`, die `wave-005-iam` und `wave-006-adapter` tragen (Zeile `wave-006-adapter` der Wellentabelle), in Katalog, Double und Keycloak zugleich; `TGT-CT-07` mit [slice-250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md), `TGT-CT-08` mit slice-247. Die Teilfälle `TGT-CT-11`, `-12` und `-14` bleiben `teil` nach `SPEC-299` Nr. 2 c) |
| 7 | Lesart B: `SPEC-441` Nr. 10 gilt für jeden Port, dessen Block seine Teile nennt | Die Spezifikation stützt sich schon so darauf: `SPEC-181`, Begriff „Port“ (`SPEC-279`), `SPEC-299` Nr. 2 d) (1), `SPEC-366` Nr. 10; Bestand: `ObjectStore` (Nr. 4), der Port nach Nr. 6, `SourcePort` | `SPEC-441` Nr. 10 Einleitung, a), b) und c) | Tag des Falls `sourcePortBestehtAusDreiTeilenOhneEigeneOperation`: `SPEC-441` Nr. 10 b) und `SPEC-366` Nr. 10 |
| 8 | „Vertrag“ in `SPEC-104` ist jedes öffentliche Interface von `open-iam-api`, das kein Port ist | Wortlaut „eines Ports oder eines Vertrags“ ohne Einschränkung; [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (eigener Adapter ohne internes Paket), [LH-QA-25](../../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) (Java-Consumer) | `SPEC-104` nennt die Menge; kein neuer Pflichtfall neben `JAV-01` | ein Fall in `JavaCallersTest` prüft jedes öffentliche Interface von `open-iam-api`, Ports und Verträge, den Bestand über Reflection statt über eine Liste: kein Parameter- oder Rückgabetyp ist eine `@JvmInline` Value Class, keine Operation ist `suspend`; Gegenprobe je Merkmal. Die fünf Fälle der Verträge bleiben mit Tag `SPEC-104` |
| 9 | Lesart A: `keycloak` führt `emailVerified` als freischaltbares Feld; die Spezifikation bleibt | `SPEC-452` Nr. 2 l) (Tabelle, Spalte freischaltbar); [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) und „Happy Path (Freischaltung)“ | unverändert | kein Code in diesem Slice: Der Connector schreibt keine Attribute der Abbildung (Grenze in `KeycloakTarget`). Der Tag des zweiten Falls nennt allein den geprüften Teil, der Kommentar „Feld ungeschrieben“ als Grenze. Träger: die Zeile `wave-006-adapter` der Wellentabelle, die `TGT-CT-12` Fall 1 (Stammdatum) und Fall 2 (`emailVerified`) im Keycloak-Connector nennt |

Zustandsraum der Nr. 3: Kennzeichen vorhanden · fehlt · `NONE`, je mit und ohne verlangte Anlage. Zustandsraum der
Nr. 4: `readState` prüft `master` in drei Schreibweisen, `apply` in einer. Die Pfade `checkMapping`, Vorlegen und
Freigeben rufen im Code den Connector nicht; sie sind Ausnahme mit Träger slice-247, keine Zeile „Fall ändert sich“;
`listAccounts` fehlt im Port, Träger slice-510.

**Liste für den Implementer** (vollständig; je Punkt Fall, Tag und die Mutation, die ihn rot macht):

1. Nr. 1, `KeycloakTargetTest`: `find` liefert bei zwei und bei mehr als zwei Benutzern jeden Treffer gelesen in
   `matches`, ohne `failure`; Tag `SPEC-450` Nr. 5 und `SPEC-220` Nr. 4. Mutation: Treffer in `failure` statt
   `matches`.
2. Nr. 2, `KeycloakTargetVerbotTest`: Zielvorgabe mit der Standard-Rolle in `assignments` endet mit
   `MAPPING_VIOLATION`, ohne Zuordnung; Tag `SPEC-220` Nr. 6 a). Mutation: Code vertauscht.
3. Nr. 2, F-2: An einem verwalteten Benutzer liefert `readState` eine Realm-Rolle `Default-Roles-<realm>` in
   `assignments`, die Rolle `default-roles-<realm>` nicht; ein Realm mit Großbuchstaben (`Kunden`) erkennt
   `default-roles-kunden` als Standard-Rolle. Tag `SPEC-220` Nr. 6 a). Mutation: `standardRole` zurück auf
   `equals(ignoreCase = true)`.
4. Nr. 3, `KeycloakTargetOwnershipTest`: `apply` mit fehlendem `ownershipMarker` und verlangter Anlage endet dauerhaft
   mit `MAPPING_VIOLATION`, ohne schreibenden Aufruf und ohne `recordCreation`; Tag `SPEC-220` Nr. 1 b). Mutation: die
   Prüfung vor der Anlage ausgelassen.
5. Nr. 3, F-3: derselbe Fall mit `ownershipMarker = "NONE"`; kein Benutzer, kein Attribut `NONE`, kein
   `recordCreation`. Tag `SPEC-220` Nr. 1 b). Mutation: die Prüfung auf `NONE` entfernt (nur `null` abgewiesen).
6. Nr. 4, `KeycloakTargetTest` und `KeycloakIntegrationTest`: Realm `master` in drei Schreibweisen in `readState`, in
   einer in `apply`, je `MAPPING_VIOLATION` ohne Token; Tag `SPEC-220` Nr. 1 a) statt Nr. 9 c). Mutation: Abweisung im
   Init von `Call` ausgelassen.
7. Nr. 5, `KeycloakTargetVergleichTest`: Der Fall „Rollennamen gelten ohne Groß-Kleinschreibung“ kehrt sich um; eine
   gehaltene fremde Rolle `Viewer` neben `viewer` der Positivliste zählt nicht als gehalten und wird nicht entzogen;
   Tag `SPEC-220` Nr. 6 b). Mutation: `UserGrants.key` zurück auf `lowercase`.
8. Nr. 5, F-1: Das Ziel führt die zuweisbaren Rollen `Viewer` und `viewer` (beide Reihenfolgen der Antwort), verlangt
   ist `viewer`; der schreibende Aufruf ordnet genau `viewer` mit seiner `id` zu, nie `Viewer`. Ist allein `Viewer`
   zuweisbar, endet die Zuordnung mit `TARGET_DEFINITION_MISSING` ohne Schreiben. Tag `SPEC-220` Nr. 6 b) und Nr. 2.
   Mutation: Nachschlagen in `rolesWrite` zurück auf `lowercase`.
9. Nr. 6, `KeycloakIntegrationTest` und `ContractGateTest`: allein Kommentare (Teilmenge, Träger Zeile
   `wave-006-adapter`, slice-250, slice-247). Mutation: ein Fall des Katalogs gestrichen, `ContractGateTest` rot.
10. Nr. 7, `JavaCallersTest`: Tag des Falls `sourcePortBestehtAusDreiTeilenOhneEigeneOperation` auf `SPEC-441` Nr. 10
    b) und `SPEC-366` Nr. 10.
11. Nr. 8, `JavaCallersTest`: ein Fall über jedes öffentliche Interface von `open-iam-api` per Reflection: kein
    Parameter- oder Rückgabetyp `@JvmInline`, keine Operation `suspend`; Gegenprobe je Merkmal an einem gestellten
    Interface.
12. Nr. 9, `KeycloakTargetKindsTest`: Tag des zweiten Falls allein auf den geprüften Teil, Kommentar „Feld
    ungeschrieben“ als Grenze.

Dazu aus der Nachschau der Spec-Review: N-1, ein Fall für eine `clientId`, die sich allein in der Schreibweise
unterscheidet (`KeycloakTargetKindsTest`, Tag `SPEC-220` Nr. 6 b) und Nr. 10 b); Mutation: Suche des Clients ohne
Schreibweise), und der Tag `SPEC-220` Nr. 6 b) am bestehenden Fall zum Gruppenpfad. N-2 bleibt Restrisiko: Kotlin
`lowercase()` ist schon ohne Sprachumgebung (`Locale.ROOT`); Keycloak bildet den Namen mit der Sprachumgebung seines
Servers, die der Connector nicht kennt, kein Fall trennt beides.

**Zustandsraum und Erwartung je Zelle** (Implementer, vor dem ersten Fall; Fallnamen gekürzt, Klasse ohne
`KeycloakTarget`-Präfix: `Test`, `VerbotTest`, `OwnershipTest`, `VergleichTest`, `KindsTest`):

| Nr. | Zelle | Erwartung | Stelle | Fall oder Ausnahme |
|---|---|---|---|---|
| 1 | 0 Treffer | `matches` leer, kein `failure` | `SPEC-450` Nr. 5 | `Test` „Lesen ohne Treffer, mit Treffer …“ |
| 1 | 1 Treffer | ein Treffer in `matches`, kein `failure` | `SPEC-450` Nr. 5 | `Test` „Lesen ohne Treffer, mit Treffer …“ |
| 1 | 2 Treffer | beide gelesen in `matches`, kein `failure` | `SPEC-450` Nr. 5, `SPEC-220` Nr. 4 | `Test` „zwei und drei Benutzer …“ |
| 1 | 3 Treffer | alle drei in `matches`, kein `failure` | `SPEC-450` Nr. 5, `SPEC-220` Nr. 4 | `Test` „zwei und drei Benutzer …“ |
| 1 | Ort `failure` | nie bei mehr als einem Treffer; `MATCH_AMBIGUOUS` bildet das Framework | `SPEC-220` Nr. 4 | Connector: `Test` „zwei und drei …“; Framework: außerhalb §1 (Modul der Provisionierung) |
| 2 | Standard-Rolle in der Positivliste | Connector: nie zugeordnet, Lesen `MAPPING_VIOLATION` | `SPEC-220` Nr. 6 a) | `VerbotTest` „… auch wenn die Positivliste sie nennt“ |
| 2 | Standard-Rolle außerhalb | Connector: wie oben `MAPPING_VIOLATION`; Auftrag `PRIVILEGE_EXCEEDED` vor dem Aufruf | `SPEC-220` Nr. 6 a), `SPEC-137` Nr. 8 | `VerbotTest` „… auch außerhalb der Positivliste“; Auftrag: `StandardRolleAusserhalbPositivlisteTest` |
| 2 | Name genau / andere Schreibweise / Realm mit Großbuchstaben | allein `default-roles-` + Realm klein ist die Standard-Rolle; andere Schreibweise ist Fremdbestand in `assignments` | `SPEC-220` Nr. 6 a) | `VerbotTest` „die Standard-Rolle gilt allein mit dem genauen Namen …“ |
| 2 | Standard-Rolle in `listAccounts` (auch eine Realm-Rolle in anderer Schreibweise wird geliefert) | Ausnahme: der Port führt `listAccounts` nicht | `SPEC-220` Nr. 6 a) | Träger [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| 3 | Kennzeichen vorhanden, Anlage | Anlage mit Attribut, `recordCreation` vor dem Senden | `SPEC-365` Nr. 3 c) | `OwnershipTest` „die Anlage meldet ein Kennzeichen …“ |
| 3 | Kennzeichen fehlt, Anlage | `apply` dauerhaft `MAPPING_VIOLATION`, kein Aufruf, kein Token, kein `recordCreation` | `SPEC-220` Nr. 1 b) | `OwnershipTest` „ohne Feld für das Kennzeichen …“ |
| 3 | `NONE`, Anlage | wie „fehlt“; kein Attribut `NONE` | `SPEC-220` Nr. 1 b) | `OwnershipTest` „mit NONE als Feld …“ |
| 3 | vorhanden, ohne Anlage | Lesen liefert das Kennzeichen | `SPEC-365` Nr. 3 c) | `OwnershipTest` „das Lesen meldet das Kennzeichen …“ |
| 3 | `NONE`, ohne Anlage | Lesen liefert kein Kennzeichen, auch bei einem Attribut `NONE` | `SPEC-220` Nr. 1 b) letzter Satz | `OwnershipTest` „mit NONE als Feld …“ |
| 3 | fehlt, ohne Anlage | Ausnahme: Nr. 1 b) gilt allein für eine verlangte Anlage, der Weg ohne Anlage hat dort keine Reaktion | — | — |
| 3 | Pfad `checkMapping` | Ausnahme: der Port führt `checkMapping` nicht | `SPEC-220` Nr. 1 b) | Träger [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) |
| 4 | `master` in `readState` (`master`, `Master`, `MASTER`) | dauerhaft `MAPPING_VIOLATION`, kein Aufruf, kein Token | `SPEC-220` Nr. 1 a) | `Test` „Realm master ist kein Ziel“; Integration „der Realm master wird in jeder Schreibweise …“ |
| 4 | `master` in `apply` (`master`, `Master`, `MASTER`) | wie oben, kein `beforeWrite` | `SPEC-220` Nr. 1 a) | dieselben zwei Fälle |
| 4 | anderer Realm | Aufruf am Ziel wie gewohnt | `SPEC-220` Nr. 1 | jeder übrige Fall der Klassen (Realm `ziel`, `Kunden`) |
| 4 | `checkMapping`, Vorlegen, Freigeben | Ausnahme: der Port führt `checkMapping` nicht | `SPEC-220` Nr. 1 a) | Träger slice-247 |
| 4 | `listAccounts` | Ausnahme: der Port führt `listAccounts` nicht | `SPEC-220` Nr. 1 a) | Träger [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| 5 | Rollenname gleich / nur im Fall verschieden (beide Arten) | `sameGrant` wahr / falsch | `SPEC-220` Nr. 6 b) | `VergleichTest` „Rollennamen gelten mit Groß-Kleinschreibung …“ |
| 5 | gehaltene Rolle `Viewer` neben `viewer` der Positivliste | zählt nicht als gehalten, kein Entzug, Fremdbestand | `SPEC-220` Nr. 6 b) | `VergleichTest` „eine gehaltene Rolle Viewer ist nicht viewer …“ |
| 5 | Zuordnen bei zuweisbaren `Viewer` und `viewer` / allein `Viewer` | genau `viewer` mit Kennung / `TARGET_DEFINITION_MISSING` ohne Schreiben | `SPEC-220` Nr. 6 b), Nr. 2 | `VergleichTest` „beim Zuordnen gilt der genaue Rollenname …“ |
| 5 | `clientId` gleich / nur im Fall verschieden | `sameGrant` falsch; Suche des Clients genau, Lesen `TARGET_DEFINITION_MISSING` | `SPEC-220` Nr. 6 b), Nr. 10 b) | `VergleichTest` „Art und Client …“; `KindsTest` „ein Client, dessen clientId sich allein …“ |
| 5 | Gruppenpfad gleich / nur im Fall verschieden | gleich / außerhalb der Positivliste, nicht entzogen | `SPEC-220` Nr. 6 b) | `VergleichTest` „der Pfad einer Gruppe gilt genau“; `KindsTest` „der Gruppenpfad gilt genau …“ |
| 5 | Zuordnen einer Gruppe, `group-by-path` liefert den Pfad in anderer Schreibweise | `TARGET_DEFINITION_MISSING`, keine Zuordnung | `SPEC-220` Nr. 6 b) | `KindsTest` „liefert das Ziel zum Pfad eine Gruppe in anderer Schreibweise …“ |
| 6 | `TGT-CT-07` bis `-10`, `-13`, `-15` auf Double und Connector | Ausnahme: Operation oder Feld fehlt im Port | `SPEC-450` Nr. 10 | Träger Zeile `wave-006-adapter`, slice-250 (`-07`), slice-247 (`-08`); Kommentar in `ContractGateTest` und `KeycloakIntegrationTest` |
| 6 | Teilfälle `TGT-CT-11`, `-12`, `-14` | `teil` | `SPEC-299` Nr. 2 c) | bestehende Prüfung in `ContractGateTest`; Träger Zeile `wave-006-adapter` |
| 7 | `SourcePort` aus drei Teilen | Vereinigung ohne eigene Operation | `SPEC-441` Nr. 10 b), `SPEC-366` Nr. 10 | `JavaCallersTest` `sourcePortBestehtAusDreiTeilenOhneEigeneOperation` |
| 8 | jedes öffentliche Interface von `open-iam-api` | kein `@JvmInline`-Typ in Parameter, Rückgabe oder Typargument, kein `suspend` | `SPEC-104` | `JavaCallersTest` `keinOeffentlichesInterfaceTraegtEineValueClassOderSuspend`; Gegenprobe `diePruefungErkenntJedesMerkmalAnEinemGestelltenInterface` |
| 9 | `TGT-CT-12` zweiter Fall, Feld ungeschrieben | Ausnahme: der Connector schreibt keine Attribute der Abbildung | `SPEC-450` Nr. 10 | Grenze im KDoc; Träger Zeile `wave-006-adapter` |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `KeycloakTargetTest` „zwei Benutzer mit demselben Abgleichsmerkmal sind mehrdeutig“ | `KeycloakTargetTest` „zwei und drei Benutzer mit demselben Abgleichsmerkmal liefert readState alle als Treffer ohne failure“ | Ziel hält alles |
| `KeycloakTargetVergleichTest` „Rollennamen gelten ohne Groß-Kleinschreibung, in beiden Arten“ | `KeycloakTargetVergleichTest` „Rollennamen gelten mit Groß-Kleinschreibung, in beiden Arten“ | Ziel hält alles |
| `KeycloakTargetVerbotTest` „die Standard-Rolle des Realms wird nie zugeordnet, auch außerhalb der Positivliste und in anderer Schreibweise“ | `KeycloakTargetVerbotTest` „die Standard-Rolle des Realms wird nie zugeordnet, auch außerhalb der Positivliste“ | `KeycloakTargetVerbotTest` „die Standard-Rolle gilt allein mit dem genauen Namen aus dem Realm in Kleinschreibung“ |

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Je Entscheidung eine Mutation im Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6): Nr. 1 Treffer in `failure` statt `matches`; Nr. 2 Code vertauscht;
Nr. 3 und Nr. 4 Pfad der Abweisung ausgelassen, Nr. 3 zusätzlich die Prüfung auf `NONE`; Nr. 2 zusätzlich
`standardRole` ohne Unterscheidung; Nr. 5 `UserGrants.key` und, getrennt, `rolesWrite` ohne Unterscheidung; Nr. 6 ein
Fall des Katalogs gestrichen (Liste oben). Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit
`timeout`, nach `free -g` und `pgrep -ax make`, nie neben einem fremden `make`.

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

- Eine Entscheidung ändert das Ist des Connectors (Nr. 1 und Nr. 5); dann ändern sich Fälle der Integrationseinheit
  `integration-open-iam-connector-keycloak-jdk21`, und die Closure fährt `make integration-test`. — **Ausgang:**
  eingetreten. Nr. 1 und Nr. 5 ändern das Ist, `KeycloakIntegrationTest` ändert sich (Realm `master` in `apply`).
  Getragen vom Integrationsstempel `integration-open-iam-connector-keycloak-jdk21` mit `PASS`, nach dem letzten Code-
  und Fallstand in `8c608286b`, nach der Zusammenführung mit `main` in `63c2936da`; `make stempel-check` nennt keine
  Einheit ohne gültigen Stempel (Verifikation §Laufbelege).
- Der Fall nach Nr. 8 findet ein öffentliches Interface von `open-iam-api` mit `@JvmInline`-Typ oder `suspend`; dann
  ändert sich die öffentliche API, und der Signaturstand (`make port-signaturen-check`) zieht nach. — **Ausgang:**
  entfallen. Der Fall `keinOeffentlichesInterfaceTraegtEineValueClassOderSuspend` findet am Bestand nichts (Lauf V0
  der Verifikation grün); die öffentliche API und der Signaturstand bleiben unverändert.
- Eine Lesart widerspräche dem Lastenheft
  ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f), Lastenheft sticht);
  sie wird eine benannte Grenze mit Träger, keine Festlegung. — **Ausgang:** entfallen. Keine Wahl liest einen Satz
  des Lastenhefts aus, jede legt ein technisches Wie fest (Spec-Review, Negativbefund „Lesarten“; Verifikation
  §Risiken).
- N-2 (Nachschau der Spec-Review): Keycloak bildet den Namen der Standard-Rolle mit der Sprachumgebung seines Servers,
  der Connector mit `lowercase()` ohne Sprachumgebung (`Locale.ROOT`); unter einer Sprachumgebung wie Türkisch und
  einem Realm mit `I` weichen beide ab. Steht die Positivliste ohne diesen Namen, liefert der Connector die
  Standard-Rolle als Fremdbestand in `readState` (`SPEC-220` Nr. 6 a) letzter Satz). Übernimmt der Betreiber den Namen,
  den Keycloak gebildet hat, in die Positivliste, erkennt der Connector die Standard-Rolle nicht und kann sie zuordnen
  und entziehen, entgegen `SPEC-220` Nr. 6 a) und
  [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) (Nachschau zum Code-Review
  N-1, Verifikation V-1). — **Ausgang:** eingetreten. Folge-Slice
  [slice-548](../in-progress/slice-548-standard-rolle-des-keycloak-ziels-unter-anderer-sprachumgebung-abweisen.md): Die
  Prüfung der Positivliste weist jeden Rollennamen ab, der nur unter einer anderen Sprachumgebung dem Namen der
  Standard-Rolle gleicht, mit Fall und Mutation; vorab legt der Architect die Abweisung in `SPEC-220` Nr. 6 a) fest.
- V-2 (Verifikation): Der Satz von `SPEC-220` Nr. 6 a), dass der Connector die Standard-Rolle nicht in `listAccounts`
  liefert, hatte keine Zeile in der Satztabelle. — **Ausgang:** eingetreten, Ausnahme mit Träger
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md): Die Zeile „2 |
  Standard-Rolle in `listAccounts`“ steht in §3, und slice-510 führt den Satz im Kopf („Standard-Rolle nicht geliefert,
  eine Realm-Rolle in anderer Schreibweise geliefert“) und in §3 („die Standard-Rolle des Realms liefert er nicht, eine
  Realm-Rolle in anderer Schreibweise schon (`SPEC-220` Nr. 6 a)), je mit Fall“).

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Belege.** Spec-Review: [Report](../../../reviews/2026-12-17-slice-440-spec-review.md) in `863e8d4f3` (vier MEDIUM,
F-1 bis F-4), Nachschau in `256ab8d1c`: F-1 bis F-7 geschlossen, N-1 (LOW) und N-2 (INFO) offen. Code-Review:
[Report](../../../reviews/2026-12-17-slice-440-code-review.md) in `be76f742c` (zwei MEDIUM, F-1 und F-2). Nachschau:
[Report](../../../reviews/2026-12-17-slice-440-code-review-2.md) in `a313392d5`; F-1 bis F-7 geschlossen, die Klasse
„Zweig einer Sicherung ohne roten Fall“ vollständig abgedeckt, N-1 (LOW) an die Closure. Verifikation:
[Bericht](../../../reviews/2026-12-17-slice-440-verifikation.md) in `4ab0d1895` an `a313392d5`: DoD bestätigt unter dem
Vorbehalt der Closure, Mutationen V1 bis V3 selbst gefahren und rot, kein HIGH, kein MEDIUM. Nach der Verifikation:
V-2 in `7dbcae0ab` (Zeile der Satztabelle, Satz in slice-510), V-3 in `8508fa4c7` (`docs/user/ziele-und-quellen.md`
nennt die genaue Schreibweise bei Keycloak und ihre Wirkung), V-1 mit dieser Notiz (§6, slice-548).

**DoD.** Die Liefer-Punkte stützen sich auf die Tabelle „Definition of Done“ der Verifikation; ihre Vorbehalte
(benannte Grenzen in §7, V-2, V-3) erledigen diese Notiz und die Commits oben. Offen bleiben die Zeile zu
`make gates` und E2E, bis der E2E-Lauf unten belegt ist, und die Prüfung der drei Paarungen durch die Closure von
[wave-004-kern](../wave-004-kern.md).

**Gates und Stempel.** `main` ist in `11a5066fc` zusammengeführt und liegt bis `5ef13f637` im Zweig; die Matrix ist
danach in `0b380dcb6` neu erzeugt, der Integrationsstempel des Connectors in `63c2936da` nachgezogen. `make gates` ist
auf `63c2936da` grün. `make stempel-check` nennt laut Verifikation keine Integrations- oder Generator-Einheit ohne
gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); den Stand nach der
Zusammenführung hält derselbe Lauf in `make gates`.

**E2E.** `make keycloak-e2e-embedded` läuft an der Closure auf dem Stand, der nach `main` geht
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); Exit und Commit trägt die
Closure hier nach. Zur Pflicht: Der Diff gegen `main` berührt weder `referenzanwendung/` noch den Rahmen nach
`SPEC-513` Anm. 6 Satz 3 noch ein Skript eines E2E-Targets; nach dem Wortlaut von `SPEC-542` Anm. 10 Nr. 7 löst er
kein E2E aus (Code-Review F-8), die Verifikation zählt den Hauptcode des Connectors als Auslöser. Der Lauf fährt, weil
Nr. 1 und Nr. 5 das Verhalten des Connectors ändern, den das Target fährt.

**Benannte Grenzen mit Träger** (DoD „Entscheidung“; je Träger gegen seinen Text gelesen):

- Nr. 3 und Nr. 4, Pfade `checkMapping`, Vorlegen und Freigeben — der Port führt `checkMapping` nicht. Träger
  [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md): Kopf „`SPEC-220` Nr. 1 a) und b) und
  Nr. 6 a) für `checkMapping`, Vorlegen und Freigeben“; DoD „Keycloak meldet als Verstoß eine Abbildung mit Realm
  `master` in jeder Schreibweise (am Feld `scope`), eine, deren `ownershipMarker` fehlt oder `NONE` ist, und eine, die
  die Standard-Rolle nennt“; §3 „je mit Fall für `checkMapping`, Vorlegen und Freigeben“.
- Nr. 4, `listAccounts` mit Realm `master` — der Port führt `listAccounts` nicht. Träger
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md): Kopf „`SPEC-220` Nr. 1 a)
  und Nr. 6 a) für `listAccounts`“; §3 „eine Abbildung mit Realm `master` in jeder Schreibweise endet dauerhaft mit
  `MAPPING_VIOLATION`, ohne Verbindung und ohne Token (`SPEC-220` Nr. 1 a))“. Dieselbe Zeile trägt V-2 (§6).
- Nr. 6, `TGT-CT-07` bis `-10`, `-13`, `-15` und die vollen Fälle von `-11`, `-12`, `-14` — Operation oder Feld fehlt
  im Port. Träger: die Zeile `wave-006-adapter` der Wellentabelle in der
  [Roadmap](../in-progress/roadmap.md) („mit der Angleichung von `ProvisioningTarget` an `SPEC-450` die fehlenden
  Vertragsfälle `TGT-CT-09`, `-10`, `-13` und `-15` und die vollen Fälle von `TGT-CT-11`, `-12` und `-14` für Double
  und Keycloak (`TGT-CT-07` mit `slice-250`, `TGT-CT-08` mit `slice-247`)“);
  [slice-250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md) §3 („Den vorhandenen `TGT-CT-07`
  zur falschen Gegenstelle … am konkreten Ablauf anbinden“); slice-247 DoD („Der gemeinsam nutzbare Vertragsfall
  `TGT-CT-08` prüft die Abbildungsoperation einschließlich Abweisung“).
- Nr. 9, `TGT-CT-12` zweiter Fall, Feld `emailVerified` ungeschrieben — der Connector schreibt keine Attribute der
  Abbildung. Träger: dieselbe Zeile `wave-006-adapter` („im Keycloak-Connector die Tests von `TGT-CT-12` Fall 1
  (Stammdatum, Antwort 400) und Fall 2 (`emailVerified`)“).

- **Was hat funktioniert:** Die Reihenfolge „Satztabelle und Zustandsraum, dann Wahl des Architects, dann Code“ hielt:
  Jede der neun Nummern hatte vor dem ersten Eingriff eine Lesart mit tragendem Wortlaut, und die Spec-Review fand vor
  dem Code die zwei Sicherheitszweige (F-1 zuweisbare Rollen, F-3 `NONE`), die sonst erst als überlebende Mutation
  aufgefallen wären. Die Mutationen je Entscheidung (M1 bis M11e, J1 bis J10) und die drei unabhängigen der
  Verifikation sind rot.
- **Was ging anders als geplant:** Nr. 8 brauchte eine Gegenprobe je Zweig der Reflection-Prüfung (Code-Review F-2,
  J4 bis J10), weil Kotlin den Namen einer Operation mit Value Class verändert und die Namensprüfung die übrigen
  Zweige verdeckte. Das Restrisiko N-2 durchlief drei Fassungen („bleibt Restrisiko“ in §3, „akzeptiert“ in §6,
  eingetreten mit Folge-Slice), weil keine der ersten beiden ein Ausgang eines Slice-Risikos war. Der Plan hatte die
  Träger der Grenzen zunächst nur genannt (Spec-Review F-4); die Sätze kamen erst nach dem Review in die Träger.
- **Steering-Loop-Eintrag:**
  - *Benannte Spec-Lücke mit Träger:* `SPEC-220` Nr. 6 a) bestimmt die Standard-Rolle als `default-roles-` und den
    Realm in Kleinschreibung, „so bildet Keycloak ihn“; unter einer Sprachumgebung wie der türkischen bildet Keycloak
    ihn anders, und keine Stelle sagt, was der Connector mit einem solchen Namen in Positivliste und Zielvorgabe tut.
    Träger:
    [slice-548](../in-progress/slice-548-standard-rolle-des-keycloak-ziels-unter-anderer-sprachumgebung-abweisen.md),
    Teil A
    (Architect, Vorbedingung vor dem Code) und Teil B (Fall und Mutation); Register
    `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt`.
  - *Neue Klasse, gezählt:* `BEO-ALL/risiko-mit-ausgang-einer-bedrohung` — ein Slice-Risiko mit „akzeptiert, ohne
    Träger“; die Liste der drei Ausgänge in Schritt 24 von `.claude/commands/implement-slice.md` und die Regel zum
    Ausgang „hingenommen“ dort hielten erst in der Verifikation. Keine neue Regel bei 1×.
  - *Keine Spec-Lücke:* Code-Review F-8 und Verifikation lesen die Auslöserliste von `SPEC-542` Anm. 10 Nr. 7
    verschieden (Hauptcode eines Connectors). Der Wortlaut ist geschlossen („Kein anderer Pfad löst E2E aus“) und
    trägt die Lesart von F-8; den Connector fährt die Closure von [wave-004-kern](../wave-004-kern.md) nach Nr. 6 c)
    mit jedem E2E-Target. Den Lauf dieses Slice berührt das nicht, er fährt.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-440.md` angelegt in
  `BEO-ALL/tragende-stelle-ohne-fall` (Spec-Review F-1, N-1; Code-Review F-1, F-2),
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (Spec-Review F-3),
  `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` (Spec-Review F-2),
  `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (Spec-Review F-4),
  `BEO-ALL/abschliessende-liste-unvollstaendig` (Spec-Review F-6),
  `BEO-ALL/target-zeile-hinter-dem-inhalt` (Code-Review F-4),
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (Code-Review F-5),
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (Code-Review F-6),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-7),
  `BEO-ALL/auslassung-ohne-benennung` (V-2),
  `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (V-3) und
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-5).
  Neu angelegt, je mit `observation.md`, `state.md` (offen) und `evidence/slice-440.md`:
  `BEO-ALL/risiko-mit-ausgang-einer-bedrohung` (Code-Review F-3, Nachschau N-1, V-1),
  `BEO-ALL/vorausgesetztes-verhalten-des-ziels-nicht-benannt` (Spec-Review F-7, N-2) und
  `BEO-ALL/begriff-an-zwei-stellen-mit-verschiedener-reichweite` (Spec-Review F-5); keine bestehende Klasse trägt
  diese Gegenstände. Keine Klasse erreicht mit diesem Slice genau drei Evidence-Dateien: die drei neuen stehen bei
  eins, die übrigen lagen schon darüber, die Closure von [wave-004-kern](../wave-004-kern.md) liest sie in ihren
  Steering-Loop-Einträgen. Ohne Eintrag: Code-Review F-8 (INFO, oben, keine Spec-Lücke), F-9 (INFO, ohne Handlung) und
  V-4 (INFO): Der Integrationsfall zu Realm `master` in `apply` lief unter keiner Mutation, er prüft denselben Init von
  `Call` wie der Unit-Fall, der unter M6 und M6b rot ist; keine Stelle ohne roten Fall.
- **Folge-Slices:**
  [slice-548](../in-progress/slice-548-standard-rolle-des-keycloak-ziels-unter-anderer-sprachumgebung-abweisen.md)
  (Standard-Rolle des Keycloak-Ziels unter anderer Sprachumgebung abweisen) — ist eine Datei in `open/`, eingetragen in
  [wave-004-kern](../wave-004-kern.md). Getragen von bestehenden Slices, je mit dem Satz im Plan (oben): slice-247,
  slice-510, slice-250 und die Zeile `wave-006-adapter`.
- **Risiken aus §6:** Risiko 1 eingetreten, getragen vom Integrationsstempel; Risiko 2 und 3 entfallen mit Grund;
  N-2 eingetreten, Folge-Slice slice-548; V-2 eingetreten, Ausnahme mit Träger slice-510 — je in §6.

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

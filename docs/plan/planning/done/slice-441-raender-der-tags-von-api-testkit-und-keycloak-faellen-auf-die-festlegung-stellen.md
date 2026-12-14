# Slice slice-441: Ränder der Tags von API-, Testkit- und Keycloak-Fällen auf die Festlegung stellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Test-Slice ohne eigene Untergrenze; der Slice
schließt die Klasse, die slice-424 in der Nachschau hinterlässt.

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5 ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).

**Berührte Spec-Stellen:** `SPEC-104` · `SPEC-181` · `SPEC-300` Nr. 2 b) · `SPEC-301` Nr. 1 a), Nr. 3 c) und Nr. 8 ·
`SPEC-314` Nr. 8 · `SPEC-341` Nr. 10 · `SPEC-220` Nr. 1 a), Nr. 3 und Nr. 6 · `SPEC-365` Nr. 3 c) · `SPEC-450` Nr. 10 ·
`SPEC-138` Nr. 7 · `SPEC-452`.

**Verantwortlich:** Claude (Zweig `slice-441`).

**Autor:** Claude (Planner, Closure von
[slice-424](../done/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Jeder Fall und jeder Tag, den die Nachschau 2 und die Verifikation von slice-424 als Rand meldeten, nennt
nur noch, was die Spezifikation trägt: Ein Fall prüft das Ist nur dort, wo eine Stelle es festlegt; ein Tag nennt nicht
mehr, als der Fall prüft. Herkunft: Review von slice-424 (Nachschau 2: F-12, F-13, F-15, F-16) und Verifikation (V-4,
V-5, V-6). Die Fälle liegen in `JavaCallersTest.java` (`open-iam-api`), `KeycloakTargetVergleichTest`,
`KeycloakTargetKindsTest`, `KeycloakTargetOwnershipTest` und `KeycloakTargetTest` (Connector). Die Stellen:

1. **`keineOperationTraegtEineVoreinstellung`** (F-12): 29 Typen, Tag `SPEC-301` Nr. 8 und `SPEC-314` Nr. 8.
   „Ohne Voreinstellung eines Parameters“ steht im Wortlaut nur dort (`TenantAdministrationPort`; die neun Ports von
   `SPEC-314` Nr. 1) und in `SPEC-341` Nr. 10 (vier Driving Ports von Identität, Organisation, Ruhe, Lebenszyklus);
   die dritte Stelle fehlt im Tag. Für `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort` samt drei Teilen,
   `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `ProvisioningOrderPort` und die fünf Verträge nennt keine
   Stelle die Voreinstellung (`SPEC-349` Nr. 7 und `SPEC-366` Nr. 10 verlangen nur den Sicherheitskontext als ersten
   Parameter). Die Schleife schreibt dort das Ist fest.
2. **`keinPortTraegtMehrAlsElfOperationen`** (F-13): Tag `SPEC-181` „höchstens elf“, der Fall bestätigt mit
   `assertEquals(10, declared(AccessRequestPort.class).size())` eine Zahl, die `SPEC-181` nicht festlegt; ein elfter
   Eintrag im Block (zulässig nach `SPEC-181`) färbt den Fall rot. Der Freitext „für die dreizehn Ports ohne ihre
   Teile“ liest sich, als hätten diese Ports Teile; die dreizehn sind die Auswahl des Falls, nicht eine Menge aus
   `SPEC-181` (die Schwelle gilt je Interface).
3. **Die fünf Verträge unter `SPEC-104`** (F-15): Tag „Java-Nutzbarkeit eines Vertrags, außerhalb der Ports von
   `JAV-01`“; `JAV-01` nennt keinen der fünf, `SPEC-104` sagt die Java-Nutzung Ports zu (`SPEC-341` Nr. 1: „Keine
   Driving Ports sind die Verträge“) und von einem Vertrag nur: kein Typ in der Signatur ist eine `@JvmInline` Value
   Class, keine Operation `suspend`. Der Freitext nennt die größere Zusage, die Fälle belegen Übersetzung und Gleichheit
   der aufgezeichneten Menge. **Der Slice hängt hier an der Antwort des Architects zu „Vertrag“ in `SPEC-104`**
   ([slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
   Nr. 8): Ohne sie stellt der Slice den Tag auf die kleinere Zusage.
4. **`tenantIdIsAClassWithValueEquality`** (F-16): `isValid("a b")` ist der Bezeichner nach `SPEC-301` Nr. 1 a) und
   trägt keinen Tag; `assertNotEquals` der Hashwerte von `t1` und `t2` fordert mehr, als Wertgleichheit verlangt; der
   Satz „ein `null` aus Java ist ein Programmfehler“ bleibt ungeprüft.
5. **Tag der Rollennamen** (V-4): `KeycloakTargetVergleichTest` „Rollennamen gelten ohne Groß-Kleinschreibung“ trägt
   `SPEC-138` Nr. 7 „Groß-/Kleinschreibung von Rollennamen, soweit das Ziel sie vorsieht“ und zeigt nicht, dass
   `SPEC-220` Nr. 3 für Keycloak nur den Benutzernamen nennt, anders als seine zwei Geschwister.
6. **Drei Tags tragen knapp** (V-5): (a) `@spec TGT-CT-12 zweiter Fall, …` zählt in der Matrix für den ganzen zweiten
   Fall, der Teil „Feld ungeschrieben“ ist nicht geprüft; (b) „jede Anlage wählt ein anderes Kennzeichen“ (`SPEC-365`
   Nr. 3 c) Zufallswert): Verschiedenheit zweier Werte ist notwendig, nicht hinreichend für „Zufallswert“; den Teil
   „128 Bit“ prüft ein Nachbarfall; (c) der Tag am Fall „Realm master ist kein Ziel“ lautet „kein Ziel und keine
   Verbindung, ohne den Code MAPPING_VIOLATION“ und lässt sich gegenteilig lesen.
7. **Zwei Stellennummern für dieselbe Gleichheit** (V-6): `SPEC-452` Nr. 3 an den beiden Pfad-Fällen in
   `KeycloakTargetKindsTest`, `SPEC-452` Nr. 2 e) am Pfad-Fall in `KeycloakTargetVergleichTest`; Nr. 3 nennt `GROUP`
   mit dem Pfad, Nr. 2 e) regelt die Gleichheit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Festlegung in der Spezifikation und keine Entscheidung über Abweichungen zwischen Fall und Festlegung
  (Standard-Rolle, Mehrdeutigkeit, Realm `master`, Schreibweise, Fallkatalog) — das ist
  [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md);
  dieser Slice stellt nur Fälle und Tags auf das, was heute gilt oder nach slice-440 gilt.
- Keine Änderung von `src/main` — ein Fall, der nur mit geändertem Code grün wird, ist ein Befund für slice-440.
- Kein Werkzeugrand von `make spec-abdeckung` und keine Herkunft des Verbraucher-Projekts — das trägt
  [slice-442](../in-progress/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).
- Keine Fälle für Festlegungen ohne Nachweis — die Matrix zeigt sie, die Fall-Slices der Module tragen sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Klasse gelesen: §3 trägt vor dem ersten Eingriff den Zustandsraum und die Satztabelle. Zustandsraum je Stelle
      aus §1 (Wortlaut der Spezifikation): Typ des Ports (Driving Port mit Stelle · Driving Port ohne Stelle · Vertrag
      · Port mit Teilen) gegen die Aussage des Falls (Voreinstellung · Anzahl · Übersetzung); Tag (nennt Zusage der
      Stelle · nennt mehr) gegen Rumpf (prüft · prüft nicht). Satztabelle: jeder Satz von `SPEC-301` Nr. 1 a) und
      Nr. 8, `SPEC-314` Nr. 8, `SPEC-341` Nr. 10, `SPEC-181`, `SPEC-104` und `SPEC-300` Nr. 2 b) mit Zelle und Fall,
      Probe mit Träger oder Ausnahme mit Grund.
- [x] Fälle und Tags: Jede Stelle aus §1 ist umgestellt (der Fall prüft die Stelle, die ihn trägt, der Tag nennt sie,
      der Freitext nennt die Grenze) oder steht mit Grund in §7; der Fall mit `isValid("a b")` trägt seinen Tag, der
      Hash-Vergleich ist auf Wertgleichheit gestellt oder entfällt in der Umzugsbilanz mit Entscheidung; jede
      Stellennummer ist gegen den Wortlaut gelesen. Die Fälle werden unter der Mutation „Wert der Zahl, Menge oder
      Voreinstellung im Hauptcode geändert, der Wortlaut hält“ nicht rot und unter „Verletzung der Stelle“ rot.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form; die Matrix liegt mit Commit vor, erzeugt
      nach dem letzten Merge von `main` in den Zweig; `make umzugsbilanz` meldet keinen Wegfall ohne Eintrag.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `iam/ports/open-iam-api/src/test/java/io/github/pt9912/openiam/iam/api/JavaCallersTest.java` | update | Stellen 1 bis 4 aus §1: Menge der Typen, Zahl, Tag der Verträge, Bezeichner |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` (`KeycloakTargetVergleichTest`, `KeycloakTargetKindsTest`, `KeycloakTargetOwnershipTest`, `KeycloakTargetTest`) | update | Stellen 5 bis 7 aus §1: Tags und Freitext |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über die fünf
Dateien, die §1 nennt: `JavaCallersTest.java` (`iam/ports/open-iam-api/src/test`) und vier Dateien unter `src/test` von
`open-iam-connector-keycloak` (`.kt` und `.java`); Fälle sind die Zeilen mit `@Test`, `@TestFactory`,
`@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen die `LH-`, `SPEC-` und Katalog-Kennungen im Text
der Datei. Summe: 5 Dateien mit Fall (98 Fälle), davon 5 mit `@spec` (98 Fälle), 0 mit Kennung im Kommentar (0) und 0
ohne Kennung (0); 0 Hilfsdateien ohne Fall. Der Lauf misst am Start neu (Schritt 12 von `implement-slice.md`); weicht
die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.
Die `@spec`-Zeilen übersteigen die Fälle um Mehrfach-Tags (JavaCallersTest 32 gegen 31, KeycloakTargetVergleichTest
4 gegen 3, KeycloakTargetKindsTest 45 gegen 33, KeycloakTargetOwnershipTest 7 gegen 7, KeycloakTargetTest 43 gegen
24). Jeder der 98 Fälle trug am Start schon ein `@spec`; der Slice setzt keine fehlenden Tags nach, sondern stellt
ihre Ränder und drei Rümpfe auf die Festlegung. Eine Zahl „vorher ohne Tag“ gibt es nicht.

Katalog-Kennungen des Plans: `JAV-01` und `TGT-CT-12` stehen in der ersten Spalte einer nicht eingerückten Tabelle der
Spezifikation und sind taggbar. Die Zahl „29 Typen“ der Stelle 1 stimmt mit der Liste `PORTS` in `JavaCallersTest.java`
überein.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `JavaCallersTest.java` | 31 | 32 | SPEC-104 SPEC-181 SPEC-300 SPEC-301 SPEC-314 SPEC-441 | Stellen 1 bis 4 aus §1: `SPEC-301` Nr. 8, `SPEC-314` Nr. 8, `SPEC-341` Nr. 10, `SPEC-181`, `SPEC-104`, `SPEC-301` Nr. 1 a); Fälle der Stellen am Start |
| `KeycloakTargetVergleichTest.kt` | 3 | 4 | SPEC-138 SPEC-452 | Stellen 5 und 7 aus §1: `SPEC-138` Nr. 7, `SPEC-452` Nr. 2 e) |
| `KeycloakTargetKindsTest.kt` | 33 | 45 | [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) SPEC-135 SPEC-137 SPEC-138 SPEC-220 SPEC-450 SPEC-452 TGT-CT-12 TGT-CT-14 | Stellen 6 a) und 7 aus §1: `SPEC-452` Nr. 3 und Nr. 2 e), `TGT-CT-12` zweiter Fall |
| `KeycloakTargetOwnershipTest.kt` | 7 | 7 | SPEC-365 SPEC-450 | Stelle 6 (b) aus §1: `SPEC-365` Nr. 3 c) |
| `KeycloakTargetTest.kt` | 24 | 43 | [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) SPEC-135 SPEC-137 SPEC-141 SPEC-162 SPEC-163 SPEC-220 SPEC-267 SPEC-450 | Stelle 6 c) aus §1: Fall „Realm master ist kein Ziel“ (`SPEC-220` Nr. 1 a)); die übrigen 23 Fälle bleiben |

**Vor dem ersten Eingriff** (Reihenfolge): (1) Der Implementer liest je Stelle den Wortlaut und den Rumpf des Falls
und schreibt Zustandsraum und Satztabelle. (2) Der Architect wählt je Stelle den Ausgang (`trägt` · `umgestellt` ·
`entfällt mit Entscheidung`) und, falls slice-440 noch nicht entschieden hat, die Lesart der Verträge. (3) Erst dann
entstehen Änderungen.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Je Stelle Mutation und erwartete Farbe: ein Port
mit Voreinstellung eines Parameters, für den eine Stelle sie ausschließt (rot); ein Port mit Voreinstellung, für den
keine Stelle sie ausschließt (grün); ein elfter Eintrag im Block eines Ports (grün), ein zwölfter (rot); ein Vertrag
mit `suspend`-Operation (rot). Wegwerfbaum des committeten Stands (`AGENTS.md` §6), jeder Lauf unter
`systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und `pgrep -ax make`.

**Messung am Start** (Stand `c8b9b363e`; Messbefehl: je Datei `grep -cE` auf `@Test`, `@TestFactory`,
`@ParameterizedTest` und `@RepeatedTest` am Zeilenanfang, `grep -c` auf `@spec`, Kennungen mit `grep -oE`): Dateiliste,
Fälle, `@spec`-Zeilen und Kennungen stimmen mit der Tabelle oben überein; keine Abweichung, §1 und die DoD bleiben. Der
Fall „Realm master ist kein Ziel“ (Stelle 6 c)) liegt in `KeycloakTargetTest.kt`, nicht in `KeycloakTargetKindsTest.kt`;
die Zeilen der Tabelle sind danach geführt. Keine Datei des Gegenstands ist ausgeschlossen, kein Fall entfällt oder
zieht um: Die Umzugsbilanz verlangt keine Zeile „Fall → Ziel“.

**Zustandsraum** (Wortlaut der Spezifikation gelesen, je Stelle geöffnet; Ausgang `trägt`, `Tag gestellt`,
`Ist im KDoc genannt`):

| Typ des Ports | Aussage des Falls | Wortlaut | Erwartung | Ausgang |
|---|---|---|---|---|
| `TenantAdministrationPort` (Driving Port mit Stelle) | Voreinstellung | `SPEC-301` Nr. 8 und Nr. 3 c): „ohne Voreinstellung“ | keine Operation mit `$default` | trägt; Tag `SPEC-301` Nr. 3 c) kommt hinzu |
| neun Ports von `SPEC-314` Nr. 1 | Voreinstellung | `SPEC-314` Nr. 8 „Jede Operation der Ports nach Nr. 1 … ohne Voreinstellung“ | wie oben | trägt |
| `IdentityPort`, `OrganisationPort`, `DormancyPort`, `IdentityLifecyclePort` (Driving Ports von `SPEC-341` Nr. 1) | Voreinstellung | `SPEC-341` Nr. 10 „Jede Operation der Driving Ports … ohne Voreinstellung“ | wie oben | Tag `SPEC-341` Nr. 10 kommt hinzu |
| `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort` und seine drei Teile, `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `ProvisioningOrderPort` (Driving Port ohne Stelle) | Voreinstellung | `SPEC-349` Nr. 7, `SPEC-366` Nr. 10, `SPEC-363`/`SPEC-364`: Kontext als erster Parameter; „Typen und Kennungen nach `SPEC-341` Nr. 10“ führt die Typen, nicht den Satz zur Voreinstellung | keine Festlegung | Ist im KDoc genannt, kein Tag; die Schleife bleibt (Grenze 4) |
| fünf Verträge (`DormancyRecorder` u. a.) | Voreinstellung | `SPEC-341` Nr. 11, `SPEC-366` Nr. 12, `SPEC-309` Nr. 8 f): `tx` als erster Parameter, nichts zur Voreinstellung | keine Festlegung | Ist im KDoc genannt, kein Tag; die Schleife bleibt (Grenze 4) |
| dreizehn Ports ohne Teile | Anzahl | `SPEC-181`: höchstens elf, Schwelle je Interface | jede Zahl bis elf zulässig | Tag nennt die Auswahl; der Fall verlangt nur eine nichtleere Operationsliste von `AccessRequestPort`, die Zahl 10 entfällt |
| fünf Verträge | Übersetzung | `SPEC-104`: „kein Typ in der Signatur eines Ports oder eines Vertrags ist eine `@JvmInline` Value Class, keine Operation ist `suspend`“; die Java-Nutzbarkeit sagt der Absatz Ports zu | kleinere Zusage: Parametertyp und `suspend` | Tag gestellt: kleinere Zusage |

| Tag | Rumpf | Ausgang |
|---|---|---|
| `SPEC-104` „Java-Nutzbarkeit eines Vertrags“ (fünf Fälle) | ruft jede Operation mit `new`, `Set.of` auf; ein `@JvmInline`-Parametertyp oder `suspend` bricht die Übersetzung; die aufgezeichnete Menge gleicht der Menge der Operationen | nannte mehr: Tag gestellt auf die kleinere Zusage |
| `SPEC-181` „für die dreizehn Ports ohne ihre Teile“ | zählt dreizehn Interfaces je auf höchstens elf | Tag und KDoc: die dreizehn sind die Auswahl des Falls |
| `SPEC-300` Nr. 2 b) und `SPEC-301` Nr. 1 a) (`TenantId`) | Wertgleichheit, `isValid("a b")`; Hash-Ungleichheit, Finalität, `null`, Länge nicht gefordert oder nicht geprüft | Tags nennen Finalität, `null`, Wertgleichheit und die Form; das KDoc nennt die Ausnahme des Konstruktors als nicht geprüft |
| `SPEC-138` Nr. 7 Rollennamen | `sameGrant` ohne Groß-/Kleinschreibung | Tag nennt, dass `SPEC-220` für Keycloak die Schreibweise von Rollennamen nicht nennt |
| `SPEC-452` Nr. 3 und Nr. 2 e) (Gruppenpfad, drei Fälle) | Pfad als Name; Gleichheit nach Pfad | Tag gestellt: Nr. 2 e) regelt die Gleichheit, Nr. 3 den Namen |
| `TGT-CT-12` zweiter Fall | zweiter Entzug, keine neue Zuordnung, kein Aktivieren, `failure`; „Feld ungeschrieben“ nicht | Tag nennt den ungeprüften Teil |
| `SPEC-365` Nr. 3 c) „Zufallswert“ | zwei Anlagen, zwei Kennzeichen | Tag gestellt: Verschiedenheit ist notwendig, nicht hinreichend |
| `SPEC-220` Nr. 1 a) „Realm master“ | `readState` mit `Master`: `failure`, kein Token | Tag gestellt: Wortlaut ohne Gegenlesart |

**Satztabelle** (jeder Satz der Stellen, Zelle = Zeile des Zustandsraums oder Tag-Tabelle):

| Stelle und Satz | Zelle | Fall | Probe oder Ausnahme |
|---|---|---|---|
| `SPEC-301` Nr. 1 a) „Bezeichner aus `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen“ | Tag `SPEC-301` Nr. 1 a) | `tenantIdIsAClassWithValueEquality` mit den Grenzen 1, 64, 0, 65, `_-` und zwei Zeichen außerhalb | trägt |
| `SPEC-301` Nr. 1 a) „sonst `TENANT_ID_INVALID`“, „ändert sich nie, nie wiederverwendet“ | — | keiner | Ausnahme: gehört dem Port und der Mandantenverwaltung, nicht dem Typ; die Fälle von `open-iam-identity` tragen sie |
| `SPEC-301` Nr. 8 „Jede Operation … ohne Voreinstellung“ und Nr. 3 c) „ohne Voreinstellung“ | Zeile 1 | `keineOperationTraegtEineVoreinstellung` | Mutation: Voreinstellung an einer Operation des Ports, rot |
| `SPEC-301` Nr. 8 „Sicherheitskontext als ersten Parameter“, `IamPage<T>`, Verweis auf die übrigen Ports | — | `tenantAdministrationPort` (JAV-01) übersetzt nur mit Kontext als erstem Argument | Ausnahme: nicht dieser Fall, der Tag nennt allein die Voreinstellung |
| `SPEC-314` Nr. 8 „Voreinstellung“ | Zeile 2 | `keineOperationTraegtEineVoreinstellung` | Mutation an einem der neun Ports |
| `SPEC-314` Nr. 8 „Kontext erster Parameter“, `commandId`, `BlfException` | — | JAV-01 je Port | Ausnahme wie oben |
| `SPEC-341` Nr. 10 „Voreinstellung“ | Zeile 3 | `keineOperationTraegtEineVoreinstellung` | Mutation an einem der vier Ports |
| `SPEC-341` Nr. 10 Typen der Kennungen, `Instant`, `LocalDate` | — | JAV-01 übersetzt mit den Typen | Ausnahme: Gegenstand von `JAV-01` |
| `SPEC-181` „11“ je Interface | Zeile 6 | `keinPortTraegtMehrAlsElfOperationen` | Mutation: zwölfte Operation rot, elfte grün |
| `SPEC-104` Absatz Ports, `JAV-01` | — | 22 Fälle `JAV-01`, nicht dieser Slice | Ausnahme: bleibt wie in slice-424 |
| `SPEC-104` „Vertrag“, kein `@JvmInline`-Typ, kein `suspend` | Zeile 7 | fünf Vertragsfälle | Mutation: `suspend` an einer Operation eines Vertrags rot |
| `SPEC-300` Nr. 2 b) „finale Klasse mit Wertgleichheit“ | — | `tenantIdIsAClassWithValueEquality` mit `Modifier.isFinal` | trägt |
| `SPEC-300` Nr. 2 b) „ein `null` aus Java ist ein Programmfehler“ | — | `tenantIdIsAClassWithValueEquality` mit `assertThrows(RuntimeException.class, ...)` | trägt; die Art der Ausnahme nennt die Spezifikation nicht |
| `SPEC-300` Nr. 2 b) „keinen Nullwert“, „ohne Mandant nicht ausdrückbar“ | — | keiner | Ausnahme: Übersetzungszeit der Kotlin-Aufrufer, kein Lauf |

**Gelesen wurden** (nicht im Kopf als Änderung): `SPEC-349` Nr. 7, `SPEC-366` Nr. 10 bis Nr. 12, `SPEC-363`,
`SPEC-364`, `SPEC-441` Nr. 10, `SPEC-220` Nr. 3, `SPEC-137`, `SPEC-135`.

**Lesarten und Grenzen.** (1) Lesart ohne Votum des Architects: „Typen und Kennungen nach `SPEC-341` Nr. 10“ in
`SPEC-349` Nr. 7 und `SPEC-366` Nr. 10 verweist nach dem Wortlaut auf Typen und Kennungen; ein Satz zur Voreinstellung
steht dort nicht, und `SPEC-366` Nr. 10 nennt den Satz nicht im Verweis. Der Slice stellt die Schleife darum auf die
vierzehn Ports mit Satz (4). Die Frage an den Architect, ob der Verweis den Satz einschließt, hat als Träger
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md),
dort Nr. 18 (mit der Closure nachgetragen). Bis zur Entscheidung bleibt
eine Voreinstellung an den Ports ohne Satz grün. (2) „Vertrag“ in `SPEC-104`: bis zur Antwort des Architects
([slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
Nr. 8) trägt der Tag die kleinere Zusage, den Parametertyp und `suspend`. (3) Benannt, nicht gewählt, mit Träger:
`sourcePortBestehtAusDreiTeilenOhneEigeneOperation` (Tag auf `SPEC-441` Nr. 10 b), slice-440 Nr. 7; Hinweis für den
Architect: `SPEC-366` Nr. 10 nennt den Port selbst als aus drei Teilen bestehend und verweist dabei auf `SPEC-441`
Nr. 10 und `SPEC-181`, was für die Lesart B dort spricht; der Hinweis steht seit der Closure in Nr. 7);
`readState` mit `Master` (slice-440 Nr. 4); Schreibweise von Rolle, Client und Gruppenpfad (slice-440 Nr. 5); den Code
`MAPPING_VIOLATION` ohne Feld für das Kennzeichen (slice-440 Nr. 3). Träger seit der Closure slice-440 Nr. 9:
`TGT-CT-12` zweiter Fall — der Connector führt kein freischaltbares Feld, das `SPEC-450` Nr. 10 für `keycloak` nennt,
und `emailVerified` kommt im Hauptcode nicht vor; in der Roadmap trägt `wave-006-adapter` den Fall 2 nicht. (4) Die
drei Rümpfe sind geändert, in dieser Reihenfolge: die Schleife von `keineOperationTraegtEineVoreinstellung` läuft über
die vierzehn Ports mit Satz (vorher alle Typen von `PORTS`, jetzt `PORTS_MIT_VOREINSTELLUNGSSATZ`);
`assertEquals(10, declared(AccessRequestPort.class).size())` ist
`assertFalse(declared(AccessRequestPort.class).isEmpty())`;
in `tenantIdIsAClassWithValueEquality` entfällt `assertNotEquals` der Hashwerte, es kommen `Modifier.isFinal`,
`assertThrows(RuntimeException.class, () -> new TenantId(null))` und `isValid` für `a`, 64 mal `a`, `Az09_-`, die Länge
0, die Länge 65, `a b` und `a.b` hinzu.

**Aussagen „nicht geprüft“ und „nennt nicht“ im KDoc.** Jede trägt einen Träger oder sagt, dass das Ist die Festlegung
ist:

| Stelle im KDoc | Träger oder Aussage |
|---|---|
| `JavaCallersTest`: Vertrag ohne Satz zur Java-Nutzbarkeit | slice-440 Nr. 8 |
| `JavaCallersTest`: Voreinstellung an Ports ohne Satz bleibt grün | Lesart (1) oben, Träger slice-448 Nr. 18 |
| `JavaCallersTest`: Art der Ausnahme von `TenantId` | `SPEC-300` und `SPEC-301` nennen keine Art; das Ist ist die Festlegung |
| `JavaCallersTest`: Zahl für einen einzelnen Port | `SPEC-181` nennt keine; das Ist ist die Festlegung |
| `KeycloakTargetTest`: `readState` und `MAPPING_VIOLATION` bei `Master` | slice-440 Nr. 4 |
| `KeycloakTargetOwnershipTest`: Code `MAPPING_VIOLATION` ohne Feld | slice-440 Nr. 3 |
| `KeycloakTargetVergleichTest`, `KeycloakTargetKindsTest`: Schreibweise der Rollen, Clients, Gruppenpfade | slice-440 Nr. 5; zwei Pfad-Fälle werden rot, wenn die Schreibweise nicht beachtet wird |
| `KeycloakTargetKindsTest`: `TGT-CT-12` zweiter Fall, Feld | slice-440 Nr. 9 |

**Stempel der Integrationseinheit.** Die Änderung der Testquellen des Keycloak-Connectors machte den Stempel
`integration-open-iam-connector-keycloak-jdk21` ungültig; auf `main` ist er gültig. `make contract-test` und
`make integration-test-open-iam-connector-keycloak` liefen mit Exit 0 und schrieben den Stempel neu, er steht im Commit.

**Mutationen** (Wegwerfkopie der committeten Stände `fb997e387` und `cee5ecad9`, je Lauf `:open-iam-api:test` bzw.
`:open-iam-connector-keycloak:test` unter `systemd-run` mit `MemoryMax=8G`, nur der Hauptcode mutiert, danach
zurückgesetzt; gesehene Farbe, dazu die Erwartung der DoD, wo sie abweicht):

| Stelle | Mutation | Fall | Farbe |
|---|---|---|---|
| `SPEC-301` Nr. 8 | `TenantAdministrationPort.get` mit `tenantId = ""` | `keineOperationTraegtEineVoreinstellung` | rot |
| `SPEC-341` Nr. 10 | `DormancyPort.list` mit `cursor = null` | `keineOperationTraegtEineVoreinstellung` | rot |
| `SPEC-314` Nr. 8 | `RoleCatalogPort.get` mit Voreinstellung | `keineOperationTraegtEineVoreinstellung` | rot |
| ohne Stelle | `PrincipalLinkPort.get` mit Voreinstellung | `keineOperationTraegtEineVoreinstellung` | grün |
| `SPEC-181` | zwölfte Operation an `AccessRequestPort` | `keinPortTraegtMehrAlsElfOperationen` | rot an `<= 11` |
| `SPEC-181` | elfte Operation an `AccessRequestPort` | `keinPortTraegtMehrAlsElfOperationen` | grün (rot allein im Aufzeichnungsfall `accessRequestPort`) |
| `SPEC-104` | `suspend` an `AssignmentRevision.advance` | `assignmentRevision` | rot (Übersetzung) |
| `SPEC-104` | `@JvmInline`-Parametertyp an `AssignmentRevision.advance` | `assignmentRevision` | rot (Übersetzung) |
| `SPEC-452` Nr. 2 e) | Name einer `GROUP` ohne Beachtung der Schreibweise gleich | zwei Pfad-Fälle in `KeycloakTargetKindsTest` und `KeycloakTargetVergleichTest`, je einer | rot |
| `SPEC-220` Nr. 1 a) | Vergleich mit `master` mit Beachtung der Schreibweise | `Realm master ist kein Ziel` | rot |
| `SPEC-365` Nr. 3 c) | `newMarker` liefert einen festen Wert | `jede Anlage wählt ein anderes Kennzeichen` | rot; der Fall zu 128 Bit bleibt grün |
| `SPEC-300` Nr. 2 b) | `TenantId` als `open class` | `tenantIdIsAClassWithValueEquality` | rot |
| `SPEC-300` Nr. 2 b) | Konstruktor nimmt `String?` und ersetzt `null` durch `"x"` | `tenantIdIsAClassWithValueEquality` | rot |
| `SPEC-301` Nr. 1 a) | Länge bis 65, bis 63, ab 0 Zeichen; `.` im Zeichensatz | `tenantIdIsAClassWithValueEquality` | je rot |
| `SPEC-181` | zwölfte Operation an `AccessRequestPort` (zweite Probe nach dem Umbau) | `keinPortTraegtMehrAlsElfOperationen` | rot |

Ohne Lauf: `TGT-CT-12` zweiter Fall und die Tags der
Rollennamen ändern nur den Wortlaut, ihr Rumpf bleibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-424](../done/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md) ist
abgeschlossen und liegt in `done/` auf `main` (erfüllt, keine Bedingung mehr); der Start verlangt: Kein Slice in
`in-progress/` ändert `JavaCallersTest.java` oder Testdateien von `open-iam-connector-keycloak` in großem Umfang (bei
Konflikt mit
[slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
läuft zuerst dessen Closure, weil beide `KeycloakTargetVergleichTest` und `JavaCallersTest` berühren).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Satztabelle hat mehr als rund 30 Zeilen mit Ausgang `umgestellt`; dann teilt
  der Planner nach Testdatei.
- `in-progress` → `open` (blockiert): Der Architect hat „Vertrag“ in `SPEC-104` in slice-440 nicht beantwortet und
  Stelle 3 braucht die Antwort; dann steht Stelle 3 als Nummer in slice-440 und die übrigen Stellen laufen weiter.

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

- Ein Fall, der das Ist festschrieb, entfällt oder wechselt die Menge; dann ändert sich der Eingang der Einheiten von
  `open-iam-api` und `open-iam-connector-keycloak`, und `make gates` fährt sie.
- Eine Stelle bleibt ohne Festlegung, weil sie die Entscheidung in slice-440 braucht; sie steht dann als Nummer dort,
  nicht als Ausnahme hier.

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

- **Stand der Closure:** Kopf des Implementers und der Nacharbeit `54ffec3c3`; `main` (mit slice-445 und der Regel
  „Läufe und Speicher“) liegt im Zweig. Review F-1 bis F-7 und Verifikation (erfüllt mit zwei Text-Auflagen A-1, A-2,
  beide in `54ffec3c3` geschlossen) sind unten mit Ausgang geführt; die Closure ändert keine Testquelle.
- **Gegenstand und Ergebnis:** 98 Fälle stehen auf der Festlegung: `JavaCallersTest` 31, `KeycloakTargetVergleichTest`
3,
  `KeycloakTargetKindsTest` 33, `KeycloakTargetOwnershipTest` 7, `KeycloakTargetTest` 24. **Kein Nachtag:** Alle 98
  trugen am Start ein `@spec` (Mehrfach-Tags). Der Slice stellt die Ränder der Tags und drei Rümpfe in
  `JavaCallersTest.java` auf die Festlegung: `keineOperationTraegtEineVoreinstellung` (vierzehn Ports mit Satz),
  `keinPortTraegtMehrAlsElfOperationen` (Nicht-leer-Prüfung statt der Zahl zehn), `tenantIdIsAClassWithValueEquality`
  (Finalität, `null`, `isValid`-Grenzen, kein Hash-Vergleich). Die Keycloak-Dateien änderten allein Kommentare und Tags
  (Nur-Kommentare-Vergleich der Verifikation: 0 Zeilen, Gegenprobe mit geändertem Literal: 2). Kein `src/main`, keine
  Spezifikation, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, also kein E2E.
- **Mutationsproben** (Wegwerfkopie, Verifikation, `:open-iam-api:test --tests '*JavaCallersTest'`): zwölfte Operation
an
  `AccessRequestPort` rot (`keinPortTraegtMehrAlsElfOperationen`); Voreinstellung an `TenantAdministrationPort` rot
  (`keineOperationTraegtEineVoreinstellung`); `TenantId` als `open class` rot; Voreinstellung an `PrincipalLinkPort`
  (Port ohne Satz) grün, elfte Operation an `AccessRequestPort` grün — wie der Plan vorsieht.
- **Zahlen:** Fälle 31 / 3 / 33 / 7 / 24 = 98 am Start und am Kopf gleich; `@spec`-Zeilen 32→35, 4→4, 45→47, 7→7,
  43→43. `make umzugsbilanz`: Fälle 2309 gegen 2309, keine Befunde. `make spec-abdeckung`: 1196 Fälle mit Kennung,
  0 Befunde, Matrix nach dem letzten Merge von `main` neu erzeugt.
- **Review:** [Review](../../../reviews/2026-12-14-slice-441-review.md), merge-blockierend schmal (F-1 und F-2),
Nacharbeit
  in einer Runde. F-1 (MEDIUM, Klassen-KDoc nennt Voreinstellung an allen Ports), F-3 (LOW, KDoc zu den Verträgen),
  F-4 (LOW, KDoc zur Nicht-leer-Prüfung) und F-5 (INFO, Stempel der Integrationseinheit) im Slice geschlossen. F-2
  (MEDIUM, zwei Ist-Stellen ohne Träger): Träger vergeben (unten). F-6 (INFO, `SourcePort`): slice-440 Nr. 7 mit dem
  Zusatz zu `SPEC-366` Nr. 10. F-7 (INFO, Pfad-Fälle rot unter der Schreibweise): slice-440 Nr. 5.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-441-verifikation.md), Verdikt erfüllt mit zwei
  Text-Auflagen. A-1 (zwei Trümmerzeilen im KDoc von `tenantIdIsAClassWithValueEquality`) und A-2 (Plan §3 „fünf“
  statt „drei“ Rümpfe) geschlossen in `54ffec3c3`. Offen blieb der Gate-Nachweis am Kopf: Die Closure liefert ihn
  (`make gates` Exit 0, unten).
- **Abweichungen zwischen Fall und Festlegung** (gebündelt an die Träger, kein neuer Slice):
  - [slice-440](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)
    Nr. 9: `TGT-CT-12` zweiter Fall, Feld „ungeschrieben“ (`KeycloakTargetKindsTest`; der Connector führt kein
    freischaltbares Feld, `SPEC-450` Nr. 10). Nr. 7 trägt den Zusatz: `SPEC-366` Nr. 10 verweist selbst auf `SPEC-441`
    Nr. 10 und `SPEC-181`, spricht für Lesart B.
  - [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
    Nr. 18 (Nr. 13 bis 17 sind dort für slice-449 vorgesehen): Lesart von „Typen und Kennungen nach `SPEC-341` Nr. 10“
    in
    `SPEC-349` Nr. 7 und `SPEC-366` Nr. 10 (Frage an den Architect; Träger von Lesart (1)).
  - Aus der Träger-Tabelle in §3 unverändert: slice-440 Nr. 3, 4, 5 und 8.
- **Risiken aus §6, Ausgang:** (1) Ein Fall, der das Ist festschrieb, wechselt die Menge: eingetreten (drei Rümpfe),
  der Eingang von `open-iam-api` und `open-iam-connector-keycloak` änderte sich, `make gates` fuhr die Einheiten, die
  Stempel liegen im Zweig; der Stempel der Integrationseinheit des Keycloak-Connectors gilt für den Stand nach dem
  Merge von `main` (`make integration-test`, Exit 0). (2) Eine Stelle braucht die Entscheidung aus slice-440:
  eingetreten
  für `TGT-CT-12` zweiter Fall und `SourcePort`, sie stehen als Nr. 9 und Nr. 7 dort, nicht als Ausnahme hier.
- **Was hat funktioniert:** Der Nur-Kommentare-Vergleich mit Gegenprobe trennte „nur Kommentare“ von den drei Rümpfen
  belegbar; die Mutationstabelle in §3 vor dem Lauf nannte die Farben, die Verifikation fuhr sie unabhängig und fand
  dieselben.
- **Was ging anders als geplant:** (a) Der Auftrag sagte „nur Kommentare und Tags“, der Plan sah drei Rumpfänderungen
  vor; der Nutzer gab sie ausdrücklich frei. (b) Der Auftrag nannte einen „Nachtag“ (1+1+12+0+19); das war ein
  Messfehler: `@spec`-Zeilen minus Fälle je Datei, also Mehrfach-Tags, alle 98 Fälle trugen ein `@spec`. (c) Dritter
  Lauf der Klasse „Ist-Hinweis ohne Träger“ nach slice-420 F-3 und slice-447 F-3 (F-2): zwei Ist-Stellen standen im
  Plan ohne Nummer eines Trägers.
- **Doku-Update:** keiner. Der Diff ändert Testquellen, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
  Validator: n/a (interne Wartung der Testkommentare und -rümpfe).
- **Folge-Slices dieser Closure:** keiner. Die Abweichungen gehen als Nr. 9 und Nr. 7 an slice-440 und als Nr. 18 an
  slice-448.
- **Steering-Loop-Eintrag (Lerneintrag):** Keine neue Regel. Beobachtung: Ein Ist-Hinweis ohne Träger steht zum dritten
  Mal im Review (slice-420, slice-447, slice-441); jedes Mal trug der Plan den Hinweis, aber die Nummer des Trägers
  fehlte. Träger der Beobachtung: `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (Evidence `slice-441.md`); die
  Regeln
  7 und 11 des Eintrags „seit slice-424“ und „seit slice-447“ in `docs/plan/planning/wave-011-testabdeckung.md` §5
  tragen die Klasse, ein weiterer Satz wäre dieselbe Forderung ein viertes Mal. Die Wellen-Closure liest den Eintrag.
  Benannt, ohne Träger außer dem Plan: Eine Zahl „Fälle ohne Kennung“ aus `@spec`-Zeilen minus Fällen zählt
  Mehrfach-Tags, nicht Nachtags; Plan §3 trägt die Messung je Datei.
- **Beobachtungs-Register:** Evidence `slice-441.md` in `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`,
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` und `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`
  (jetzt 9 Dateien). Keine neue Beobachtung.
- **Belege:** `make gates` Exit 0 auf dem Stand nach dem Merge von `main` und der Träger-Nachträge (Closure); danach
  `make integration-test` Exit 0 (fünf Einheiten PASS, Stempel der Keycloak-Einheit neu), `make spec-abdeckung` Exit 0
  (0 Befunde), `make umzugsbilanz` Exit 0 (2309 gegen 2309), `make docs-check-host` Exit 0. Läufe der Verifikation:
  `make stempel-check`, `make solid-check`, `make spec-abdeckung-selbsttest`, Mutationsproben (oben).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — Stellen 1, 2, 4, 6 a) bis c);
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — Stellen 3, 5, 7.

Alle berührten Sub-Areas GF.

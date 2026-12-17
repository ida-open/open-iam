# Verifikation für Slice 440 vom 2026-12-17

**Gegenstand:** `a313392d5` auf Zweig `slice-440`, mit `main` bis `2271acea1` zusammengeführt (`cb6ceed9a`).
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-17.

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

## Prüfgrundlage

- slice-440 §1 bis §8 am Stand `a313392d5`: Liste Nr. 1 bis 9, „Ausdrücklich NICHT“, Entscheidungen des Architects,
  Liste für den Implementer, Zustandsraum je Zelle, „Fall → Ziel“, §6.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a), e) und Negative;
  `SPEC-220` Nr. 1, 1 a), 1 b), 2, 4, 6 a), 6 b) und 10 b); `SPEC-450` Nr. 5; `SPEC-104`; `SPEC-441` Nr. 10 b);
  `SPEC-366` Nr. 10; `SPEC-138` Nr. 7.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md); `AGENTS.md` §3.7, §3.8, §4, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Spec-Review mit Nachschau, Code-Review, Nachschau zum Code-Review (`2026-12-17-slice-440-*`); die Mutationsbelege
  des Implementers (`mutationen.txt`, `mutationen2.txt`) samt der Treiber, die sie schrieben.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `a313392d5` = HEAD; `gates-passed.diffsha` gleicht der
  Ausgabe von `tools/harness/working-tree-hash.sh` an diesem Stand.
- **`make stempel-check`** ohne Docker, Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel. `stempel.sh integration-hash` ergibt für alle drei Integrations- und beide
  Generator-Einheiten genau den Hash des eingecheckten Stempels; `integration-open-iam-connector-keycloak-jdk21` trägt
  `PASS` aus `8c608286b`, also nach dem letzten Code- und Fallstand des Connectors. Die geänderten Fälle von
  `KeycloakIntegrationTest` liefen damit gegen Keycloak.
- **Matrix.** In einer Wegwerfkopie aus `tools/repo/worktree-add.sh` auf `a313392d5` mit den Eingängen des letzten
  `make test` dieses Stands: `tools/repo/spec-abdeckung.sh` Exit 0, „0 Befunde“; die erzeugte
  `docs/developer/spec-abdeckung.md` ist bytegleich mit der eingecheckten. Die Matrix gehört zum gemergten Stand.
- **Mutationen** in derselben Kopie, je Lauf der Test-Task des Moduls unter
  `timeout 3000 systemd-run --user --scope -q -p MemoryMax=6G`, erst bei höchstens einem fremden schweren Lauf und
  mindestens 9 GB verfügbar. Kopie und Zweig sind entfernt.

| Lauf | Änderung | Ergebnis |
|---|---|---|
| V0 | keine (`:open-iam-connector-keycloak:test`, `:open-iam-api:test`) | grün |
| V1 | `Grants.groupId`: `group["path"]` gegen den Pfad mit `equals(…, ignoreCase = true)` | rot: `KeycloakTargetKindsTest` „liefert das Ziel zum Pfad eine Gruppe in anderer Schreibweise …“ (kein `failure`) |
| V2 | `javaUnreachable`: Zweig „Rückgabe“ gestrichen | rot: `JavaCallersTest.diePruefungErkenntJedesMerkmalAnEinemGestelltenInterface` |
| V3 | `find` liefert nach dem Lesen allein den ersten Treffer (`take(1)`) | rot: `KeycloakTargetTest` „zwei und drei Benutzer …“ |

Die Belege des Implementers (M1 bis M11e, F1, M6b, J1 bis J10, je rot) sind mit ihren Treibern gelesen: Jede
Mutation ersetzt genau die Stelle ihrer Entscheidung, der Treiber setzt nach jedem Lauf zurück und meldet eine nicht
angewandte Mutation gesondert; keine solche Meldung steht in den Belegen. V1 bis V3 bestätigen die Stichproben
unabhängig, V3 in einer Form, die der Implementer nicht fuhr.

- **E2E.** Der Diff ändert den Hauptcode des Keycloak-Connectors, einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7;
  `make keycloak-e2e-embedded` läuft an der Closure
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). Hier nicht gefahren.

## Nachrechnung der Fälle

- **Nr. 1** (`KeycloakTargetTest` „zwei und drei Benutzer …“): Die Suche liefert `ada@example.org` und
  `Ada@Example.org`; beide gleichen dem Abgleichswert ohne Schreibweise (`SPEC-220` Nr. 3) und werden je einzeln
  gelesen, Rollen `viewer` bzw. `editor`. Erwartet zwei Treffer in Suchreihenfolge, `failure` leer, `MATCH_VALUE`.
  Dritter Lauf mit `ADA@example.org` dazu: drei Treffer. Unter M1 (Ausnahme bei mehr als einem) und V3 (erster
  allein) rot. Den Ausgang `MATCH_AMBIGUOUS` prüft der Fall nach eigener Grenze nicht; er gehört dem Framework.
- **Nr. 2** (`KeycloakTargetVerbotTest`): Realm `ziel`, gehalten `default-roles-ziel` und `Default-Roles-ziel`:
  `readState` liefert allein die zweite, ohne Differenz (außerhalb der Positivliste). Realm `Kunden`, gehalten
  `default-roles-kunden` und `default-roles-Kunden`: allein die zweite. Mit `ignoreCase` (M3a) fielen beide weg, mit
  dem Realm ohne Kleinschreibung (M3b) wäre `default-roles-Kunden` die Standard-Rolle: beide rot. Der Fall „auch
  außerhalb der Positivliste“ prüft Lesen `MAPPING_VIOLATION`, `apply` `ACCEPTED` ohne schreibenden Aufruf; das deckt
  `SPEC-220` Nr. 6 a) mit Nr. 5 b) (der Auftrag endet über das Lesen). `PRIVILEGE_EXCEEDED` am Auftrag trägt
  `StandardRolleAusserhalbPositivlisteTest` (Tags `SPEC-137` Nr. 8, `SPEC-220` Nr. 6 a)).
- **Nr. 3** (`KeycloakTargetOwnershipTest`): `apply` ohne `externalId` ruft `create`; `markerField` liefert bei `null`
  und bei `NONE` kein Feld, `create` wirft vor `recordCreation`, `beforeWrite` und dem ersten Aufruf; das Token holt
  `Call` erst beim Senden. Erwartet `PERMANENT`/`MAPPING_VIOLATION`, `session.order` und `creations` leer, keine
  Anfrage, kein Token. Das Lesen mit Feld `NONE` an einem Benutzer mit Attribut `NONE` liefert kein Kennzeichen.
- **Nr. 4** (`KeycloakTargetTest` „Realm master ist kein Ziel“, Integrationsfall): `Call` weist im Init jede
  Schreibweise von `master` ab, vor Endpunkt und Token. Drei Schreibweisen je `readState` und `apply`, keine
  Anfrage, kein Token, kein `beforeWrite`; Integration: Anfragezähler unverändert.
- **Nr. 5** (`KeycloakTargetVergleichTest`, `KeycloakTargetKindsTest`): „beim Zuordnen“ mit den zuweisbaren Rollen in
  beiden Reihenfolgen; mit `lowercase` gewönne in der zweiten Reihenfolge `Viewer` (letzter Eintrag im
  `associateBy`), und allein `Viewer` würde zugeordnet: rot (M8). „Viewer ist nicht viewer“: verlangt `viewer`, gehalten
  `Viewer` → Differenz `ASSIGN viewer`; ohne Vorgabe keine Differenz und kein schreibender Aufruf. Client `App` statt
  `app`: `clientUuid` filtert genau, `TARGET_DEFINITION_MISSING`, keine Rolle von `c-1` gelesen. Gruppe: Antwort
  `/Team/A` auf `/team/a` → `TARGET_DEFINITION_MISSING`, kein `PUT` (V1, F1).
- **Nr. 8** (`JavaCallersTest`): Die Prüfung liest den Bestand aus Klassenverzeichnis oder Archiv und verlangt vier
  bekannte Interfaces darin. Die Gegenprobe deckt jeden Zweig von `javaUnreachable` und `inline`; der Befund für
  `GestellteRueckgabe` (Rückgabe der Value Class über `String`) entsteht über den veränderten Namen, der für
  `GestellteListenrueckgabe` allein über das Typargument der Rückgabe (V2, J4).
- **Nr. 6, 7, 9:** allein Tags und Kommentare. Der Tag `SPEC-366` Nr. 10 am Fall zu `SourcePort` deckt den Rumpf (die
  drei Teile mit 7, 6 und 3 Operationen); der Tag des zweiten Falls von `TGT-CT-12` nennt allein, was der Rumpf prüft.

**Tags gegen Rumpf:** Jeder neue oder geänderte Tag in den fünf Connector-Klassen, `KeycloakIntegrationTest`,
`JavaCallersTest` und `ContractGateTest` ist gelesen; keiner nennt eine Abweichung als Zusage, und jeder deckt sich
mit dem Rumpf. Die Stellen existieren (`make spec-abdeckung` ohne Befund).

## Definition of Done

| DoD-Zeile | Urteil und Beleg |
|---|---|
| Entscheidung | **Erfüllt bis auf die Closure.** Je Nr. 1 bis 9 steht die Wahl in §3 vor dem ersten Eingriff. `SPEC-220` Nr. 1 a), 1 b), 4, 6 a), 6 b), `SPEC-138` Nr. 7, `SPEC-441` Nr. 10 und `SPEC-104` tragen sie ohne ADR und Slice im Text; Nr. 6 und Nr. 9 lassen die Spezifikation bewusst. Die benannten Grenzen mit Träger (Nr. 3 und 4: `checkMapping` → slice-247, `listAccounts` → slice-510; Nr. 6 und 9: Zeile `wave-006-adapter`, slice-250, slice-247) stehen in §3, in den KDocs und in den Trägern; in §7 schreibt sie die Closure. |
| Fälle und Code | **Erfüllt mit Rest V-2.** Zustandsraum und Satztabelle stehen in §3; jede Zelle hat Fall oder Ausnahme mit Grund; die Nachrechnung oben stimmt. Jeder neue oder geänderte Unit-Fall ist unter seiner Mutation rot (Belege des Implementers, V1 bis V3). Rest: V-2 (ein Satz ohne Zeile), V-4 (Integrationsfall ohne Mutationslauf). |
| Tags | **Erfüllt.** Tags gegen Rumpf gelesen; `make spec-abdeckung` ohne Befund; die Matrix ist bytegleich mit dem Lauf am gemergten Stand. |
| `make gates`, E2E | **Erfüllt für `a313392d5`;** E2E an der Closure (`make keycloak-e2e-embedded`, Auslöser im Diff). `main` liegt inzwischen weiter (V-5). |
| Review | **Erfüllt:** Spec-Review mit Nachschau, Code-Review mit Nachschau, je anderer Kontext. |
| Doku-Update | **Teilweise:** `harness/sensors/test.md` und die Zeile von `make test` nachgezogen; die Anwenderdoku sagt die genaue Schreibweise der Keycloak-Namen nicht (V-3). |
| Closure-Notiz, Register | Offen, wie vor der Closure erwartet. |
| Risiken aus §6 | **Offen mit Befund V-1.** Risiko 1 ist eingetreten, sein Träger ist der neue Integrationsstempel (`PASS`, Hash gleich). Risiko 2 ist entfallen: Der Fall nach Nr. 8 findet nichts (V0 grün). Risiko 3 ist entfallen, keine Wahl widerspricht dem Lastenheft. Risiko 4 (N-2) trägt „akzeptiert“, das ist kein Ausgang (V-1). |
| Wellen-Closure | Nicht Gegenstand dieses Slice. |

**Gegen „Ausdrücklich NICHT“:** Neue Fälle entstehen allein aus den Entscheidungen und den Befunden der Reviews;
das Verfahren von `make spec-abdeckung` und die Untergrenzen von `make coverage-check` sind unverändert; Fälle anderer
Module sind allein die der Liste (`JavaCallersTest`, `ContractGateTest`); `StandardRolleAusserhalbPositivlisteTest`
ist unverändert. Eine Liste „Benannt statt gebaut“ führt der Plan nicht. Keine DoD-Zeile sagt etwas zu, das dort
ausgeschlossen ist. Ohne Befund an der DoD.

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Das Restrisiko N-2 trägt den Ausgang „akzeptiert, ohne Träger“. Ein Slice-Risiko hat nur eingetreten, entfallen oder weiter offen; „akzeptiert“ ist der Ausgang einer Bedrohung und braucht eine ADR. Die Begründung deckt zudem den Zweig nicht, in dem der Betreiber den unter türkischer Sprachumgebung gebildeten Namen in die Positivliste übernimmt: Dann erkennt der Connector die Standard-Rolle nicht und kann sie zuordnen und entziehen (Nachschau zum Code-Review, N-1), entgegen `SPEC-220` Nr. 6 a). Den Ausgang wählt die Closure; „weiter offen“ verlangt einen Träger mit Kennung. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst; `SPEC-220` Nr. 6 a) | slice-440 §6 · „Ausgang: akzeptiert, ohne Träger.“ | nein | Restrisiko ohne gültigen Ausgang |
| V-2 | LOW | Der Satz von `SPEC-220` Nr. 6 a), dass der Connector die Standard-Rolle nicht in `listAccounts` liefert, hat keine Zeile in der Satztabelle und keinen Träger. Für `listAccounts` nennt die Tabelle allein den Realm `master`, und slice-510 übernimmt allein diesen. Der Port führt `listAccounts` nicht; die Zeile ist eine Ausnahme mit Träger slice-510. | slice-440 §2 „Jeder Satz der zitierten Stellen steht in der Satztabelle“ | slice-440 §3 · Zeile „4 \| `listAccounts`“ | nein | Satz der Stelle ohne Zeile |
| V-3 | LOW | Rollennamen, `clientId` und Gruppenpfad gelten bei Keycloak jetzt genau. Für den Betreiber ändert das die Wirkung: Ein Eintrag der Positivliste in anderer Schreibweise endet mit `TARGET_DEFINITION_MISSING`, eine gehaltene Rolle in anderer Schreibweise bleibt Fremdbestand. Die Anwenderdoku sagt das nicht; die Zeile zu `TARGET_DEFINITION_MISSING` nennt für Keycloak allein die nicht zuweisbare Rolle und den unsichtbaren Client. | slice-440 §2 „Doku-Update bei Änderung eines öffentlichen Vertrags“; `SPEC-220` Nr. 6 b) | `docs/user/ziele-und-quellen.md` · Zeile „`TARGET_DEFINITION_MISSING`“ | nein | Verhaltensänderung ohne Anwenderdoku |
| V-4 | INFO | Der geänderte Integrationsfall „der Realm master wird in jeder Schreibweise …“ (`apply` neu in drei Schreibweisen) lief unter keiner Mutation; M6 und M6b liefen allein gegen den Unit-Task. Er prüft denselben Init von `Call` wie der Unit-Fall, der unter beiden rot ist. | slice-440 §2 „Jeder geänderte oder neue Fall wird unter der Mutation seiner Entscheidung rot“ | `KeycloakIntegrationTest.kt` · `val applied = listOf("master", "Master", "MASTER")` | ja — Integrationseinheit mit M6b | Integrationsfall ohne Mutationslauf |
| V-5 | INFO | `main` liegt seit der Zusammenführung weiter (`3549e429c`, Closure von slice-153) und ändert unter anderem `docs/developer/spec-abdeckung.md` und die Roadmap. Gate-Nachweis und Matrix gelten für `a313392d5`, nicht für den Stand, der nach `main` geht. | [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | `.harness/state/gates-passed.head` | ja — Zusammenführung, `make gates`, `make spec-abdeckung`, `make keycloak-e2e-embedded` | Nachweis an einem Zwischenstand |

Keine Klasse kehrt aus einer früheren Verifikationsrunde wieder; dies ist die erste. V-1 deckt sich mit N-1 der
Nachschau zum Code-Review.

## Verdikt

**DoD bestätigt, unter dem Vorbehalt der Closure.** Alle Liefer-Punkte sind behauptet und belegt: die
Entscheidungen in Plan und Spezifikation, die Fälle mit Nachrechnung und roten Mutationen (selbst gefahren: V1 bis V3),
die Tags mit befundfreier, bytegleicher Matrix, gültige Stempel einschließlich der Integrationseinheit des Connectors.
Nichts blockiert den Merge. Die Closure erledigt: Ausgang für N-2 mit Träger (V-1); Zeile oder Träger für die
Standard-Rolle in `listAccounts` (V-2); Anwenderdoku oder benannte Grenze zur Schreibweise (V-3); Zusammenführung mit
`main`, `make gates`, Matrix und `make keycloak-e2e-embedded` auf dem Stand, der nach `main` geht (V-5); §7 mit den
benannten Grenzen der Nr. 3, 4, 6 und 9. V-4 bleibt als Hinweis.

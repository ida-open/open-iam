# Verifikation für Slice 549 vom 2026-12-18

**Review-Art:** Verifikation, gegen DoD, Spec und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `e70cf59e7` auf Zweig `slice-549` (Teil B, Diff `dc3e238c4..e70cf59e7`); Teil A (`699776e75` bis
`dc3e238c4`, darunter das Spec-Review `d05cf4d69` und seine Nachschau) liegt auf `main`. Das Code-Review `35f2fc8a7`
kam während des Laufs hinzu und ist gelesen, nicht geprüft.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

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

**Eingangs-Kontext:**

- slice-549 §1 bis §8 am Stand `e70cf59e7`: Ziel, Teil A Nr. 1 bis 4, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  Zustandsraum Z1 bis Z18, Grenze zum einzelnen Surrogat, Mutationstabelle, §6.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Geltungsbereich ein Realm,
  Negative „unbekannte Realm-Zuordnung“, Negative „Verwaltungs-Realm“); `SPEC-220` Nr. 1 Einleitung, a), c),
  Nr. 6 a); `SPEC-057` Zeile `SEC-16`; `SPEC-542` Anm. 10 Nr. 7; `SPEC-513` Anm. 6 Nr. 3.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `AGENTS.md` §3.7, §3.8, §4, §6.
- Spec-Review `2026-12-18-slice-549-spec.md` (F-1 bis F-5, Nachschau); Code-Review `2026-12-18-slice-549-code.md`
  (gelesen).
- Belege des Implementers: Commit-Texte von `01630e943`, `5fe009bba`, `e70cf59e7`; Gate-Nachweis unter
  `.harness/state/`; Mutationstabelle in §3. Mutationsläufe liegen nicht als Beleg vor; zwei sind hier selbst gefahren.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `e70cf59e7`. `tools/harness/working-tree-hash.sh` in
  einer Wegwerfkopie genau dieses Commits (`git worktree` außerhalb des Repos, inzwischen entfernt) ergibt
  `229cc08c…02ef`, gleich `gates-passed.diffsha`.
- **`make stempel-check`** ohne Docker (gedeckelt 3 GB), Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49
  Einheiten übernommen, Stichprobe PASS; es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `stempel.sh integration-hash` für
  `integration-open-iam-connector-keycloak-jdk21` ergibt `8c2ab76b…8c8c`, gleich dem in `e70cf59e7` erneuerten
  Stempel: Die Einheit lief mit dem Fall Z18 auf dem Stand des Diffs.
- **`make umzugsbilanz`** Exit 0: Basis `dc3e238c4`, 2941 → 2952 Fälle, bilanzpflichtig 0, Befunde 0. Die elf neuen
  Fälle sind die zehn von `KeycloakTargetRealmTest` und Z18.
- **`make spec-abdeckung`** Exit 0, „0 Befunde“; die erzeugte Matrix ist bytegleich mit der eingecheckten (Arbeitsbaum
  danach sauber). `SPEC-220` steigt von 42/1 auf 52/2 (Unit/Integration), genau die neuen Fälle.
- **Orakel**, nachgerechnet mit einem Java-Programm auf der JDK 21.0.13.1 des Repos:
  - `İzmir Ì 100%2F` → `%C4%B0zmir%20%C3%8C%20100%252F`; `U+1D538` → `%F0%9D%94%B8`; 255 × `U+1D538` = 255 Codepunkte,
    510 UTF-16-Einheiten, kodiert 3060 Zeichen (gleich der Zahl in `SPEC-220` Nr. 1 c)).
  - `"maſter".equalsIgnoreCase("master")` und `"MAſTER"…` sind wahr, `"maſter".lowercase() == "master"` ist falsch.
  - `İzmir`: ohne Sprache und Litauisch `i U+0307 zmir`, Türkisch `izmir`. `KÌ`: ohne Sprache und Türkisch `k U+00EC`,
    Litauisch `k i U+0307 U+0300`. Beide stimmen mit den Erwartungen in Z13 und Z14 und in den Fällen.
  - Java `String.isBlank()`: `U+00A0` falsch, `U+2003` wahr, leer wahr — gleich der Prüfung mit
    `Character.isWhitespace` im Code und der Lesart „`isBlank()` der JVM“ in Z2 und Z3.
  - Einzelnes Surrogat: `a\uD800b` und `a\uDC00b` ergeben beide das Segment `a%3Fb`; das Ersatzzeichen von
    `toByteArray(UTF_8)` ist `?`, nicht `U+FFFD` (V-1).
- **Mutationen** in der Wegwerfkopie von `e70cf59e7`, je allein `:open-iam-connector-keycloak:test --tests
  '*KeycloakTargetRealmTest*'` (gedeckelt 6 GB, vorher kein paralleler Gate-, Integrations- oder E2E-Lauf, 13 GB frei):
  - `name.equals("master", ignoreCase = true)` → `name.lowercase() == "master"`: rot genau
    „master wird Zeichen fuer Zeichen …“ (1 von 10), wie die Tabelle sagt.
  - `codePointCount(…) > 255` → `length > 255`: rot genau „die Grenze des Namens liegt bei 255 Codepunkten …“
    (1 von 10), wie die Tabelle sagt.
  - Gegenprobe unverändert: 10 von 10 grün.
  - Die Mutation der Integrationszeile (`URLEncoder`) ist nicht nachgefahren (Docker); dass Keycloak `+` im Pfad nicht
    als Leerzeichen dekodiert und die Anlage dann mit `TARGET_DEFINITION_MISSING` endet, ist plausibel, hier aber
    unbestätigt.

## Abgleich je DoD-Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Festlegung (Teil A) | erfüllt | `SPEC-220` Nr. 1 c) trägt Form (Nr. 1), Reaktion je Ort einschließlich `checkMapping` und `listAccounts` (Nr. 2), Fehlercodes (Nr. 3; die Stelle in `docs/user/` kann die Spezifikation nach der Referenz-Richtung nicht nennen, sie steht in Teil B), Nr. 6 a) mit `SpecialCasing.txt` als Regel und den Klammern als Beispiele (Nr. 4); kein ADR und kein Slice im Text; zwei Zeilen in der Historie. Das Spec-Review `d05cf4d69` liegt vor dem ersten Fall (`5fe009bba`). |
| Fall und Code (Teil B) | erfüllt, mit V-1, V-2 und V-4 | Zustandsraum (`01630e943`) steht vor dem ersten Fall. Z1 bis Z17 haben je einen Fall in `KeycloakTargetRealmTest`, beide Orte (`readState`, `apply`) und beide Adressen (Admin API, Token-Endpunkt) je Annahme, ohne Aufruf und ohne Token je Abweisung. Z18 liegt in `make integration-test-open-iam-connector-keycloak`, belegt das einmalige Dekodieren in beide Richtungen (der geführte Name gelingt, der zweimal kodierte endet mit `TARGET_DEFINITION_MISSING`) und die Standard-Rolle aus Keycloak selbst. Jeder neue Fall trägt ein Tag der Stelle und hat eine benannte Mutation; zwei davon sind hier rot belegt. `make spec-abdeckung` ohne Befund, Matrix mit Commit. |
| `make gates` grün; E2E nach Auslöser | erfüllt | Gate-Nachweis für `e70cf59e7`, Hash in Wegwerfkopie gleich. E2E-Auslöser siehe unten: keiner. |
| Review | Report liegt vor | Code-Review `35f2fc8a7` (gelesen, nicht geprüft). |
| Doku-Update | erfüllt, mit V-5 | `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-rechte-im-ziel.md` nennen Form, Codepunkte, `ſ`, Codes und `TARGET_DEFINITION_MISSING`; `harness/README.md` und `harness/sensors/integration-test.md` nennen den neuen Fall (`AGENTS.md` §4). |
| Closure-Notiz, Register, Risiken, Paarungen | offen bis zur Closure | §6: Das Risiko ist eingetreten — die Integrationseinheit hat einen neuen Fall, ihr Stempel ist gültig. |

**Plan-Kopf und Datei-Tabelle gegen den Diff.** Jede Datei des Diffs steht in §3 (die Stempel von
`referenzanwendung` unter `stempel/`, weil seine Hülle den Connector enthält); keine Zeile der Tabelle bleibt ohne
Änderung außer `spec/specification.md`, die Teil A auf `main` trägt. Abweichung am Kopf: V-3.

**DoD gegen „Ausdrücklich NICHT“ und die Grenze von slice-548.** Keine DoD-Zeile sagt `checkMapping` zu (Teil B
prüft allein `readState` und `apply`), keine ändert die Menge der Namen nach Nr. 6 a) (die Fälle prüfen sie am
Connector-Weg), und `master` bleibt abgewiesen. Die Grenze aus slice-548 (Code-Review F-1, Verifikation V-2) ist der
Gegenstand dieses Slice und mit Z13, Z14 und Z18 geschlossen.

**E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7).** Der Diff berührt keinen: keine Datei unter `referenzanwendung/`, keine
des Rahmens nach `SPEC-513` Anm. 6 Nr. 3, kein Skript unter `tools/repo/`. Hauptquelltext des Keycloak-Connectors und
`src/integration/compose.yaml` der Integrationseinheit sind nach dem geschlossenen Satz von Nr. 7 („Kein anderer Pfad
löst E2E aus“) keine Auslöser; den geänderten Code fährt die Integrationseinheit, deren Stempel gültig ist. Die
Realms der Referenzanwendung (`openiam-ziel`, `openiam-ohne-kennzeichen`) bestehen allein aus unkodierten Zeichen,
ihr Segment ist bytegleich mit dem bisherigen. **Die Closure fährt kein E2E-Target**
([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Ein Name mit einem einzelnen Surrogat besteht `realmName` und geht als `%3F` an das Ziel (`a\uD800b` und `a\uDC00b` beide als `a%3Fb`); `SPEC-220` Nr. 1 c) nennt ihn nicht, kein Fall belegt die Reaktion, und das Ersatzzeichen ist ein reserviertes Zeichen, kein `U+FFFD`. Braucht einen Träger: Satz in Nr. 1 c) (Architect) und Fall. | [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); `SPEC-220` Nr. 1 c) | `KeycloakTarget.kt` · `name.toByteArray(Charsets.UTF_8)`; Plan §3 · „kodiert ihn mit dem Ersatzzeichen der JVM“ | ja — ein Fall in `make test` mit `a\uD800b` | Rand der Eingabe ohne Festlegung |
| V-2 | LOW | Das vorausgesetzte Verhalten aus Nr. 1 c) „weist beim Anlegen … ab“ (Leerraum, reservierte Zeichen) und die Spalte mit 255 Codepunkten belegt kein Fall; `SPEC-220` Nr. 1 sagt, die genannten Fälle belegen es je Version. Z18 belegt allein das Dekodieren; der Rest ruht auf dem Lesen des Images im Spec-Review. Braucht einen Träger. | `SPEC-220` Nr. 1 Einleitung und c); Spec-Review F-2 | `spec/specification.md` · „**Vorausgesetztes Verhalten:** Keycloak weist beim Anlegen eines Realms“ | ja — Fall in `make integration-test-open-iam-connector-keycloak` | Vorausgesetztes Verhalten des Ziels ohne benannten Fall |
| V-3 | INFO | Der Kopf nennt unter „Berührte Spec-Stellen“ `SPEC-220` Nr. 1 „oder“ `SPEC-452` Nr. 2 und nicht die Zeile `SEC-16` von `SPEC-057`, die Teil A geändert hat. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Plan-Kopf · „**Berührte Spec-Stellen:**“ | nein — Review | Plan-Kopf hinter dem Diff |
| V-4 | LOW | Das Tag des Falls zu `İzmir` sagt „ohne Sprache und unter Türkisch … nie zugeordnet“; der Rumpf verlangt allein `default-roles-izmir` (Türkisch). `default-roles-i̇zmir` (ohne Sprache) prüft er nur gehalten (nie geliefert, nie entzogen), nicht verlangt. | `AGENTS.md` §3.7 (Tag nennt, was der Fall belegt); Z13 | `KeycloakTargetRealmTest.kt` · `assertStandardRole("\u0130zmir", …, "default-roles-izmir")` | ja — am Rumpf: der verlangte Teil nennt allein den Namen nach Türkisch | Tag sagt mehr als der Rumpf |
| V-5 | INFO | Beide Betreiber-Dokumente sagen, das Framework weise einen anderen Namen „beim Vorlegen und Freigeben“ mit `CONNECTOR_CONFIGURATION_INVALID` ab; `checkMapping` baut slice-247. Das folgt dem bestehenden Satz zu `master` und ist durch „Ausdrücklich NICHT“ gedeckt. | `SPEC-220` Nr. 1 c); slice-247 | `docs/user/ziele-und-quellen.md` · „weist das Framework beim Vorlegen und Freigeben mit `CONNECTOR_CONFIGURATION_INVALID` ab“ | nein — Review | Betreiber-Doku beschreibt Verhalten eines offenen Trägers |
| V-6 | INFO | `SEC-16` nennt seit Teil A den Namen des Realms als Pfadsegment; kein Fall trägt die Kennung `SEC-16`, und kein Slice in `open/` oder `next/` nennt sie. Das Orakel decken Z4, Z11, Z16 und Z18 inhaltlich ab, ohne die Kennung. | `SPEC-057` Zeile `SEC-16`, `THR-021` | `spec/specification.md` · „im Namen des Realms aus der Abbildung, den der Keycloak-Connector als Pfadsegment setzt“ | nein — kein Gate führt `SEC-*` | Sicherheitsfall ohne Träger |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `realmName` gegen Nr. 1 c): Leerraum nach Java, 255 Codepunkte, 18 reservierte Zeichen, `.`/`..`, `master` mit `ſ`, genau ein Name | geprüft, ohne Befund |
| `pathSegment`: UTF-8, `unreserved` nach RFC 3986, Hex groß, Byte vorzeichenlos | geprüft, ohne Befund (Rand V-1) |
| Jeder Ort, an dem der Realm in eine Adresse geht (Admin API, Token-Endpunkt) | geprüft, ohne Befund — kein weiterer unkodierter Gebrauch |
| Zustandsraum Z1 bis Z18 gegen Fälle | geprüft, ohne Befund (V-4) |
| Tags gegen Rümpfe, die übrigen neun Fälle von `KeycloakTargetRealmTest` und Z18 | geprüft, ohne Befund |
| KDoc von `KeycloakTarget`, `realmName`, `pathSegment`, `KeycloakTestumgebung` | geprüft, ohne Befund |
| `realm-kodiert.json`, `compose.yaml` (zweiter Import), `TargetTestBase.tokenPaths` | geprüft, ohne Befund |
| Plan-Datei-Tabelle §3 gegen Diff | geprüft, ohne Befund |
| DoD gegen „Ausdrücklich NICHT“ und Grenze von slice-548 | geprüft, ohne Befund |
| `harness/README.md` und `harness/sensors/integration-test.md` gegen den Lauf der Einheit | geprüft, ohne Befund |
| slice-247 (Nachzug der Reaktion von `checkMapping`) | geprüft, ohne Befund |
| [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative „unbekannte Realm-Zuordnung“ | geprüft, ohne Befund — Z18 belegt `TARGET_DEFINITION_MISSING` für einen angenommenen, nicht geführten Namen |
| Stempel (`AGENTS.md` §3.8), Integrationsstempel gegen Hash | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Rand der Eingabe ohne Festlegung · Vorausgesetztes Verhalten des Ziels ohne
benannten Fall · Plan-Kopf hinter dem Diff · Tag sagt mehr als der Rumpf · Betreiber-Doku beschreibt Verhalten eines
offenen Trägers · Sicherheitsfall ohne Träger

## Verdikt

**Merge-blockierend:** nein. Kein Befund verletzt eine DoD-Zusage; die Liefer-Punkte sind erfüllt, die
Closure-Pflichten offen.

**Übergabe an den Planner:**

- V-4 ist im Slice behebbar (ein verlangter Name mehr oder ein engeres Tag) und gehört vor die Closure.
- V-1 und V-2 brauchen einen Träger: V-1 einen Satz des Architects in `SPEC-220` Nr. 1 c) und einen Fall, V-2 einen
  Integrationsfall je unterstützter Version; beide als Slice in `open/` oder als benannte Grenze in der Closure-Notiz.
- V-6 braucht einen Träger für `SEC-16`; V-3 und V-5 sind Hinweise.
- Die Closure fährt kein E2E-Target; `make integration-test` übernimmt den gültigen Stempel der Keycloak-Einheit.

Dieser Report ist ein Lauf-Beleg und ersetzt das Code-Review nicht.

## Nachschau

**Gegenstand:** `e3512c4d6` auf Zweig `slice-549`, Nacharbeit `dd83e3c07`, `0c1898ae8`, `836eca3fc`, `4b21265fd`,
`e3512c4d6`; Festlegungen des Architects `598539c81` und `f09fa33b6` (`SPEC-220` Nr. 1 a), c) (1) bis (4), Nr. 6 b),
`THR-020`). Grundlage: Code-Review F-1, F-2, I-1 bis I-3, dieser Bericht V-1 bis V-6, Spec-Nachschau N-1 bis N-3.
Zugleich Nachschau des Spec-Commits `f09fa33b6`. **Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) ·
**Datum:** 2026-12-18.

### Laufbelege der Nachschau

Selbst gefahren:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `e3512c4d6`. `tools/harness/working-tree-hash.sh` in
  einer Wegwerfkopie genau dieses Commits (`git worktree` außerhalb des Repos, entfernt) ergibt `e934286c…3fee0`, gleich
  `gates-passed.diffsha`.
- **`make stempel-check`** ohne Docker (gedeckelt 3 GB), Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49
  Einheiten übernommen, Stichprobe PASS. Es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `stempel.sh integration-hash` ergibt
  für alle drei Integrationseinheiten den eingecheckten Hash, für `integration-open-iam-connector-keycloak-jdk21`
  `8de6019c…05a3`: Die Einheit lief mit Z23 auf dem Stand des Diffs.
- **Orakel**, nachgerechnet mit einem Java-Programm auf der JDK 21.0.13.1 des Repos, nach dem Wortlaut von Nr. 1 c) und
  (1), unabhängig vom Code:

  | Name | Vergleichsform | Ergebnis | Zelle |
  |---|---|---|---|
  | `maßter`, `masŧer`, `mæster`, `ᴍaster` (`U+1D0D`, Schrift LATIN, ohne Zerlegung) | unverändert, sechs Zeichen | abgewiesen (Platzhalter) | Z25 |
  | `ma` `U+FB06` `er`; `master` in Fettschrift (`U+1D426` …, Schrift COMMON) | `master` (allein über NFKD) | abgewiesen | Z21 |
  | `Мастер` | leer | angenommen | Z22 |
  | `masters`; `maßer`; `ma5ter`; `Müller` | `masters` (7); `maßer` (5); `ma5ter`; `muller` | angenommen | Z22 |
  | `a\uD800b`, `a\uDC00b`, `\uDBFF`, `a\uDFFF`; Paar `U+1D538` | —; `a` | abgewiesen; angenommen | Z20, Z7 |
  | `" "`, `"\t\n"`, `U+2003`, `master `, ` kunden`, `kunden\t` | — | abgewiesen (Leerraum) | Z2, Z19 |
  | `U+00A0`; `kun den`; `ma ster`; `master` `U+00A0` | leer; `kunden`; `master`; `master` | angenommen; angenommen; abgewiesen; abgewiesen | Z3, Fall zu Z19 |
  | `mast` `U+0435` `r` (kyrillisches `е`) | `mastr` (5) | angenommen — die Grenze (2) | — |

  Jede Zeile stimmt mit Zustandsraum und Fall überein.
- **Mutationen** in einer Wegwerfkopie von `e3512c4d6`, je allein `:open-iam-connector-keycloak:test --tests
  '*KeycloakTargetRealmTest*'` (gedeckelt 6 GB, vorher 13 GB frei, kein paralleler Lauf aus diesem Zweig):
  - Platzhalter entfällt (`|| codePoint >= ASCII_END` gestrichen): rot genau „lateinische Buchstaben ausserhalb von
    ASCII …“ (`maßter`), 1 von 16, wie die Tabelle sagt.
  - Filter ohne Bedingung LATIN: rot genau „Gegenproben zur Vergleichsform …“ (`Мастер`), 1 von 16, wie die Tabelle
    sagt.
  - Gegenprobe unverändert: 16 von 16 grün. Kopie entfernt.

### Befunde der Vorrunden

| Befund | Stand |
|---|---|
| Code-Review F-1 (Verweiswort im KDoc) | geschlossen: „Angenommen ist genau ein Name, den [realmName] zulässt. Einen Namen, den [realmName] nicht zulässt …“ |
| Code-Review F-2, V-1 (einzelnes Surrogat) | geschlossen: Abweisung in Nr. 1 c), `realmName` und Z20 (hoch, tief, allein, am Ende); KDoc von `pathSegment` nennt die Kopplung |
| Code-Review I-1, Spec-Nachschau N-1 (Kollation) | geschlossen in der Festlegung: (1) mit Platzhalter (`maßter`), (2) als Grenze mit Wirkung; Rest siehe V-7 |
| Code-Review I-2 (E2E-Auslöser) | neu festgestellt, unten: keiner |
| Code-Review I-3, V-5 (`checkMapping` in `docs/user/`) | Träger slice-247, dort nachgezogen (Vergleichsform, Surrogat, Leerraum) |
| V-2, N-3 (vorausgesetztes Verhalten ohne Fall) | geschlossen: (3) auf das Belegte beschränkt, Z18 und Z23 in `make integration-test-open-iam-connector-keycloak`, Stempel gültig; (4) ohne Zusage |
| V-3 (Plan-Kopf) | geschlossen am Kopf (Nr. 6 b), `SEC-16`, `THR-020`); Rest V-9 |
| V-4 (Tag größer als Rumpf) | geschlossen: `assertStandardRole` verlangt jeden Namen aus der Liste, für `İzmir` beide |
| V-6 (`SEC-16` ohne Fall) | geschlossen: Fall „Injection-Payloads im Namen des Realms …“ trägt `@spec SEC-16`, die Matrix führt `SEC-16` mit 1 Unit-Fall |
| N-2 (Nachbarstellen) | geschlossen: Nr. 1 a) und Nr. 6 b) verweisen auf (1) |

### Nachschau des Spec-Commits `f09fa33b6`

- **Sachlich richtig.** (1) ist bestimmt: Reihenfolge NFKD, Filter (ASCII-Ziffern und -Buchstaben, Buchstaben der
  Schrift LATIN), Kleinschreibung allein `A`–`Z`, Länge sechs, Platzhalter an jeder Stelle. Code (`comparisonForm`,
  `latinLetter`, `readsAsMaster`) setzt genau das um; das Orakel oben folgt dem Wortlaut. `ß` = `s` unter
  `utf8mb4_general_ci` stimmt. (1) und (2) zusammen decken den Raum: (2) nennt jede Gleichsetzung, die (1) nicht
  erkennt, nicht nur die Beispiele. Die Kette in (2) folgt dem Code und der übrigen Nummer: Token-Endpunkt 401 oder 400
  ergibt `CREDENTIALS_INVALID` (`KeycloakTarget`, `SPEC-135`), der Verwaltungs-Realm führt keinen Client
  `realm-management` (Nr. 1 a)), Nr. 9 a) endet dann mit `INSUFFICIENT_RIGHTS` ohne weiteren Aufruf.
- **Kein Widerspruch zu [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).** a)
  schließt `master` ohne Groß-/Kleinschreibung beim Vorlegen aus; jede solche Schreibweise hat die Vergleichsform
  `master` und liegt in (1). Was (2) erst beim Aufruf aufhält, ist kein `master` nach a), sondern ein Name, den erst
  eine Kollation gleichsetzt. Die weiteren Abweisungen (`mas-ter`, `mæster`) schränken ein, das Lastenheft sagt keinen
  Namen zu; Operator-Entscheidung vom 2026-12-18. Die Begrenzung über den Selbsttest stützt sich auf e) des Lastenhefts.
- **Übriges `SPEC-220`:** Nr. 1 a), Nr. 6 b) und Nr. 9 c) verweisen stimmig; Decken-Regel ohne Befund (kein ADR,
  Slice, Commit). Ein Satz bleibt eng: V-10.

### E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

`git diff --name-only dc3e238c4..e3512c4d6`: keine Datei unter `referenzanwendung/`, kein Pfad des Rahmens nach
`SPEC-513` Anm. 6 Nr. 3, kein Skript unter `tools/repo/`. Die Stempel `test-referenzanwendung-*` liegen unter
`stempel/`. **Kein Auslöser; die Closure fährt kein E2E-Target**
([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

**Plan gegen Diff.** Jede Datei des Diffs steht in §3; Zustandsraum Z19 bis Z25 hat je Zeile einen Fall mit den
genannten Namen (Z19 „ein Name mit Leerraum am Anfang oder Ende …“, Z20 „… einzelnen Surrogat …“, Z21 „… Vergleichsform
master …“, Z22 „Gegenproben …“ und `xmaster` im Fall zu Z9/Z10, Z23 Integration, Z24 mit `SEC-16`, Z25 „lateinische
Buchstaben …“). Die Tags nennen, was der Rumpf prüft. `harness/README.md` und `harness/sensors/integration-test.md`
nennen Z23 (`AGENTS.md` §4).

### Findings der Nachschau

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-7 | LOW | Der Selbsttest nach `SPEC-220` Nr. 9 ist im Connector nicht gebaut (bestätigt: kein Aufruf an `realm-management`, keine effektiven Rollen in `src/main/`; KDoc der Klasse „Grenze: … Selbsttest … führt er nicht“ seit slice-048). (2) und `THR-020` stützen die Begrenzung der Wirkung auf ihn; als Festlegung ist das richtig (Nr. 9, Lastenheft e)), am Code trägt heute allein, dass die Zugangsdaten im Verwaltungs-Realm nicht gelten. Kein Slice in `open/` oder `next/` trägt Nr. 9; slice-006 nennt ihn nicht. Blockiert diesen Slice nicht: Seine DoD sagt den Selbsttest nicht zu, und der Slice macht die Lage nur enger (mehr Namen abgewiesen). Braucht einen Träger: Folge-Slice in `open/` für Nr. 9 a) bis e) mit Fällen. | [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e); `SPEC-220` Nr. 1 c) (2), Nr. 9; `THR-020` | `KeycloakTarget.kt` · „den Selbsttest, der ihn danach nach Nr. 9 a) mit `INSUFFICIENT_RIGHTS` aufhält, führt der Connector nicht“ | ja — Fall in `make test`: Selbsttest scheitert, kein weiterer Aufruf | Gegenmaßnahme stützt sich auf ungebauten Teil ohne Träger |
| V-8 | LOW | `docs/user/betrieb-rechte-im-ziel.md` beschreibt den Selbsttest als vorhanden („Das Framework prüft den ersten Punkt selbst, **vor jeder Arbeit im Ziel** (Selbsttest)“, Fehlerbild „**Alle** Aufträge mit `INSUFFICIENT_RIGHTS` … Selbsttest“, Grenze „Selbsttest: …“), ebenso `docs/user/ziele-und-quellen.md` (Fehlerbild „Der Connector verweigert, wenn sein Selbsttest scheitert“, „bei gescheitertem Selbsttest“). Die Drift besteht seit 2026-11-29; mit den Sätzen dieses Slice („führt der Keycloak-Connector nicht“) widerspricht jedes der beiden Dokumente jetzt sich selbst. Wiederkehrende Klasse (V-5). | `SPEC-220` Nr. 9 gegen `KeycloakTarget`; V-5 | `docs/user/betrieb-rechte-im-ziel.md` · „Das Framework prüft den ersten Punkt selbst“ | nein — Review | Betreiber-Doku beschreibt Verhalten eines offenen Trägers |
| V-9 | INFO | Die Datei-Tabelle in §3 nennt für `spec/specification.md` weiter „`SPEC-220` Nr. 1 oder `SPEC-452` Nr. 2“; der Kopf nennt die berührten Stellen richtig. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Plan §3 · „`SPEC-220` Nr. 1 oder `SPEC-452` Nr. 2, `SPEC-220` Nr. 6 a), Historie“ | nein — Review | Plan-Kopf hinter dem Diff |
| V-10 | INFO | An den Architect: Nr. 1 c) sagt „so adressiert jeder Aufruf allein diesen Realm“. Unter einer Kollation nach (1) adressiert das Segment `Kunden` auch den Realm `kunden`; gemeint ist, dass kein Aufruf das Segment verlässt. (1) nennt die Kollation, eine Ratelücke für den Bau entsteht nicht. | `SPEC-220` Nr. 1 c) | `spec/specification.md` · „so adressiert jeder Aufruf allein diesen Realm“ | nein | — |

**Wiederkehrende Klassen.** V-8 gehört zur Klasse „Betreiber-Doku beschreibt Verhalten eines offenen Trägers“ (V-5).
Verlangt ist die Abdeckung der Klasse in den beiden Dokumenten für Keycloak, keine Einzelkorrektur: Jede Aussage über
einen Teil, den die Grenze im KDoc von `KeycloakTarget` als nicht geführt nennt (Attribute der Abbildung, Löschen,
Konten von Programmen über das Verbot der Anlage hinaus, Selbsttest, Seiten der Suche über die erste hinaus, dazu
`checkMapping`), hat einen Träger in `open/` oder `next/` oder nennt die Grenze. Gefunden: `checkMapping` trägt
slice-247, die Seiten der Suche slice-517, den Selbsttest keiner. Attribute, Löschen und Konten von Programmen sind in
dieser Nachschau nicht gegen die beiden Dokumente gelesen; die Abdeckung der Klasse schließt sie ein.
V-9 gehört zur Klasse „Plan-Kopf hinter dem Diff“
(V-3); die Tabellenzeile ist die einzige verbliebene Stelle.

### Urteil der Nachschau

**Merge-blockierend:** nein. Alle Befunde der Vorrunden sind geschlossen; kein Befund verletzt eine DoD-Zusage. Die
Festlegung `f09fa33b6` ist richtig und widerspricht weder dem Lastenheft noch dem übrigen `SPEC-220`.

**Übergabe an den Planner:**

- V-7: Folge-Slice in `open/` für den Selbsttest nach `SPEC-220` Nr. 9 (Träger der Wirkungsgrenze in (2) und
  `THR-020`); die Closure-Notiz nennt ihn als benannte Grenze.
- V-8: im Slice vor der Closure korrigieren. Die Sätze widersprechen jetzt dem Text, den dieser Slice in dieselben
  Dokumente geschrieben hat; die Korrektur ist Doku, kein Code. Die Stellen zum Selbsttest nennen ihn als nicht
  geführt mit dem Folge-Slice aus V-7; die übrigen Teile der Klasse (oben) liest der Lauf mit.
- V-9 im Slice (eine Zeile), V-10 an den Architect.
- Die Closure fährt kein E2E-Target.

# Verifikation für Slice 548 vom 2026-12-18

**Gegenstand:** `e579678fa` auf Zweig `slice-548` (Teil B, Diff `4ff2e017c..e579678fa`); Teil A `056a6ddaf` und das
Spec-Review `4ff2e017c` liegen auf `main`. Das Code-Review `42fc2267f` kam während des Laufs hinzu und ist gelesen,
nicht geprüft.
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

## Prüfgrundlage

- slice-548 §1 bis §8 am Stand `e579678fa`: Ziel, Teil A Nr. 1 bis 4, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  „Messung vor dem Code“, Zustandsraum je Zelle, Satztabelle, „Benannt statt gebaut“, Mutation (geplant), §6.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Absatz „Sicht“;
  `SPEC-220` Nr. 6 a) mit (1) und (2), Nr. 6 b), Nr. 10 c) und Historie; `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md);
  `AGENTS.md` §3.7, §3.8, §6; `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Spec-Review `2026-12-18-slice-548-spec.md` (F-1 bis F-3); Code-Review `2026-12-18-slice-548-code.md` (gelesen).
- Belege des Implementers: Commit-Texte von `ea6d376e7`, `140b25c82`, `e579678fa`; Gate-Nachweis unter
  `.harness/state/`. Mutationsbelege liegen nicht vor; die Mutationen sind hier selbst gefahren.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `e579678fa`. `tools/harness/working-tree-hash.sh` in
  einer Wegwerfkopie genau dieses Commits ergibt `fd92fc31…2d20`, gleich `gates-passed.diffsha`. Im Arbeitsbaum des
  Zweigs weicht der Hash ab, weil dort inzwischen das Code-Review `42fc2267f` liegt.
- **`make stempel-check`** ohne Docker, Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
  Nr. 4 a)). Der Stempel `integration-open-iam-connector-keycloak-jdk21` ist in `e579678fa` erneuert und gültig: Der
  Diff ändert den Hauptquelltext des Connectors, also lief die Integrationseinheit gegen Keycloak nach dem letzten
  Codestand.
- **`make spec-abdeckung`** am Stand `e579678fa`: Exit 0, „0 Befunde“; die erzeugte `docs/developer/spec-abdeckung.md`
  ist bytegleich mit der eingecheckten (Arbeitsbaum danach sauber). `SPEC-220` steigt von 38 auf 42 Fälle, das sind
  die vier neuen Fälle; die zehn neu als „ohne Fall“ geführten `SPEC-982` bis `SPEC-991` stammen aus den
  Spec-Änderungen auf `main`, nicht aus diesem Slice.
- **Orakel.** Ein Java-Programm (JDK 21.0.13.1 des Repos) rechnet `toLowerCase` unter `Locale.ROOT`, `tr`, `az` und
  `lt` für jeden Realm des Mengen-Falls nach. Jede erwartete Menge stimmt, unter anderem `KUNDEI` → `kundei`
  (ohne Sprache, Litauisch) und `kundeı` (Türkisch, Aserbaidschanisch); `KUNDEİ` → `kundei` + `U+0307` (ohne Sprache,
  Litauisch) und `kundei` (Türkisch); `KI` + `U+0301` → drei; `KÌ` → zwei; `KI` + `U+0307` → drei; `ziel` → einer.
  Über alle Sprachumgebungen der JVM ergibt keine eine vierte Kleinschreibung einer Probe aus `I`, `İ`, `Ì`, `Í`,
  `Ĩ`, `J`, `Į` und Akzenten. Für einen Realm der Form `[A-Za-z0-9._-]{1,255}` weicht allein Türkisch ab; der Satz im
  KDoc von `KeycloakTarget` stimmt.
- **Mutationen** in einer Wegwerfkopie von `e579678fa` (`git worktree` außerhalb des Repos, inzwischen entfernt), je
  Lauf `:open-iam-connector-keycloak:test --tests '*KeycloakTargetVerbotTest*'` unter
  `systemd-run --user --scope -p MemoryMax=4G`, bei höchstens einem fremden schweren Lauf und 13 GB verfügbar.

| Lauf | Änderung in `Grants` | Ergebnis (19 Fälle) |
|---|---|---|
| V0 | keine | grün |
| M1 | Mutation aus §1: `standardRole` allein `name == "default-roles-" + realm.lowercase()` | rot: „eine gehaltene Realm-Rolle unter dem Namen nach Türkisch …“, „der Name nach Türkisch wird nie zugeordnet …“ |
| M2 | `CASINGS`: Türkisch durch `Locale.ROOT` ersetzt | rot: die beiden aus M1 und der Mengen-Fall |
| M3 | `CASINGS`: Litauisch weggelassen | rot: der Mengen-Fall |
| M4 | Vergleich mit `equals(…, ignoreCase = true)` | rot: „eine gehaltene Realm-Rolle …“, „eine Rolle, die sich von jedem Namen allein in der Schreibweise unterscheidet …“ und der bestehende Fall „die Standard-Rolle gilt allein mit dem genauen Namen …“ |

Jeder der vier neuen Fälle wird unter wenigstens einer Mutation rot; unter der Mutation aus §1 allein werden es zwei
(Befund V-1).

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Festlegung (Teil A) | erfüllt | `SPEC-220` Nr. 6 a) nennt Nr. 1 (Namen ohne Sprache, Türkisch, Litauisch, höchstens drei), Nr. 2 (Positivliste, `assignments`, `checkMapping`, `PRIVILEGE_EXCEEDED`/`MAPPING_VIOLATION`), Nr. 3 (weder `readState` noch `listAccounts`; Schreibweise bleibt Fremdbestand) und Nr. 4 ((1)); kein ADR- oder Slice-Bezug im Text, Historie-Zeile 2026-12-18. Spec-Review `4ff2e017c` (02:54) vor dem ersten Fall (`140b25c82`, 03:02). |
| Fall und Code (Teil B) | erfüllt, mit Befund V-1 an der DoD | Zustandsraum und Satztabelle stehen in §3 vor dem ersten Fall (`ea6d376e7`). Jeder neue Satz hat Zelle und Fall oder Ausnahme mit Träger (slice-247, slice-510) bzw. Probe (`StandardRolleAusserhalbPositivlisteTest`). Die Zellen „Realm mit `İ`“ und Litauisch prüft der Mengen-Fall, begründet mit der Realm-Form (V-2). Jeder neue Fall trägt `@spec SPEC-220 Nr. 6 a)`; Tags gegen Rümpfe ohne Abweichung. `make spec-abdeckung` ohne Befund, Matrix mit Commit. |
| `make gates` grün; E2E nach Nr. 7 | erfüllt | Gate-Nachweis an `e579678fa` bestätigt. Der Diff berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/`, kein Rahmen, kein Skript unter `tools/repo/`; `stempel/test-referenzanwendung-*` liegt unter `stempel/`): keine E2E an der Closure, solange der Zweig bis zum Merge keinen Auslöser aufnimmt. |
| Review durchgeführt | erfüllt | `2026-12-18-slice-548-code.md` (`42fc2267f`), nicht merge-blockierend. |
| Doku-Update | erfüllt | `docs/user/ziele-und-quellen.md` und `docs/user/betrieb-rechte-im-ziel.md` nennen die Namen und beide Ausgänge; Inhalt deckt sich mit Nr. 6 a). Zur Abweisung durch `checkMapping` als Zielbild siehe Code-Review F-2. |
| Closure-Notiz mit Lerneintrag | offen | Closure; §7 „Offen bis zur Closure“. |
| Beobachtungs-Register | offen | Closure. |
| Ausgang je Risiko aus §6 | offen | Closure. Risiko 2 (Sicht in `readState` ändert die Integrationseinheit) ist durch den gültigen Integrationsstempel belegbar. |
| Drei Paarungen von der Wellen-Closure | offen | Wellen-Closure. |

**Plan-Kopf gegen Diff:** Bezug, Berührte Spec-Stellen (Teil A auf `main`), Welle und Verantwortlich stimmen; der
Diff berührt keine Spec-Stelle. **Datei-Tabelle §3 gegen gebauten Stand:** Jede Zeile ist gebaut, und der Diff
ändert außer dem Plan keine Datei außerhalb der Tabelle (`stempel/*.abdeckung` fällt unter die Zeile `stempel/`).
**DoD gegen „Ausdrücklich NICHT“ und „Benannt statt gebaut“:** Keine DoD-Zeile sagt `checkMapping` oder
`listAccounts` zu; der Doku-Punkt verlangt allein die Nennung der Reaktion.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die DoD verlangt, dass jeder neue Fall „unter der Mutation aus §1 rot“ wird; unter M1 bleiben der Mengen-Fall (er ruft `standardRoleNames` statt `standardRole`) und der Fall „allein in der Schreibweise“ grün, der unter dem alten Code gar nicht rot werden kann. Beide werden unter M3 bzw. M4 rot, wie §3 „je Teil der Bedingung“ plant. | `v7.0.0` · `regelwerk/modul-11-verification.md` | Plan §2 · „Jeder neue Fall trägt `@spec SPEC-220 Nr. 6 a)` und wird unter der Mutation aus §1 rot“ | ja — Mutationen M1 bis M4 oben | DoD-Zeile verspricht eine Röte, die der Fall nicht tragen kann |
| V-2 | INFO | Die Realm-Form `[A-Za-z0-9._-]{1,255}`, an der `readState` und `apply` jeden anderen Realm mit `MAPPING_VIOLATION` abweisen, steht in keiner Spec-Stelle; sie bestimmt, dass `İ` und Litauisch den Vergleich am Connector nie erreichen. Der Plan nennt den Träger offen; das Code-Review führt denselben Punkt als F-1. | [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) | `KeycloakTarget.kt` · „private val REALM = Regex("[A-Za-z0-9._-]{1,255}")“ | nein — Spec-Entscheidung, kein Gate | Code-Grenze ohne Spec-Stelle |
| V-3 | INFO | Spec-Review F-1 (Grenze (2) verbirgt eine fremde Realm-Rolle unter einem der Namen) verlangt die Zustimmung des Operators zur Lesart in der Closure-Notiz; sie liegt nicht vor. Der verlangte Fall liegt vor („eine gehaltene Realm-Rolle unter dem Namen nach Türkisch …“, Rolle `default-roles-kundeı` nicht geliefert). | [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) | `2026-12-18-slice-548-spec.md` · „Die Zustimmung zur Lesart gehört in die Closure-Notiz“ | nein — Entscheidung des Operators | Lesart des Lastenhefts ohne Zustimmung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Grants.standardRoleNames` und `standardRole` gegen `SPEC-220` Nr. 6 a) (Menge, genauer Vergleich, alle drei Orte) | geprüft, ohne Befund |
| Orakel des Mengen-Falls gegen `toLowerCase` der JVM unter `ROOT`, `tr`, `az`, `lt` | geprüft, ohne Befund |
| Tags `@spec SPEC-220 Nr. 6 a)` der vier neuen Fälle gegen ihre Rümpfe; KDoc der Fälle und von `KeycloakTarget` gegen den Code (`AGENTS.md` §3.7) | geprüft, ohne Befund |
| Spec-Review F-2 (Klammern als Ersetzung von Hand): Code nutzt `Locale`, der Mengen-Fall hat `I` + `U+0307` | geprüft, ohne Befund |
| Stempel nach `AGENTS.md` §3.8 und [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff | geprüft, ohne Befund (keiner) |
| Träger slice-247 und slice-510 gegen Teil A Nr. 2 und Nr. 3 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** DoD-Zeile verspricht eine Röte, die der Fall nicht tragen kann · Code-Grenze ohne
Spec-Stelle · Lesart des Lastenhefts ohne Zustimmung

## Verdikt

**Merge-blockierend:** nein. Code und Fälle erfüllen `SPEC-220` Nr. 6 a) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) im gebauten Umfang; jeder neue
Fall ist durch eine Mutation belegt. V-1 liegt an der DoD-Zeile, nicht am Code: Die Closure hakt den Punkt mit den
Mutationen M1 bis M4 ab. V-2 braucht vor der Closure einen Träger (Spec-Stelle durch den Architect oder Slice in
`open/`), V-3 die Zustimmung des Operators in der Closure-Notiz, sonst die Rückführung nach §4 des Plans.

**Übergabe:** an den Planner zur Closure; die Finding-Klassen gehen in §7 und von dort in den Zähler. Dieser Report
ist ein Lauf-Beleg und ersetzt kein Review.

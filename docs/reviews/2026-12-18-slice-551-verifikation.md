# Verifikation für Slice 551 vom 2026-12-18

**Review-Art:** Verifikation, gegen DoD, Spec und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `120663a8c` auf Zweig `slice-551` (Teil B, Diff `f6fb5c0f1..120663a8c`); Teil A (Festlegung in
`SPEC-220` Nr. 1 c) und Nr. 9 f) bis h), `SPEC-135`, Spec-Review `50711922c` mit Nachzug `f6fb5c0f1`) liegt auf
`main`. Das Code-Review `f444e0df4` kam während des Laufs auf den Zweig; es ist weder gelesen noch geprüft.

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

- slice-551 §1 bis §8 am Stand `120663a8c`: Ziel, Teil A und sein Ergebnis, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  Teil B Weg, Zustandsraum, Satztabelle, Mutationstabelle, Sensoren, „Benannt statt gebaut“, §6.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) und Negative
  „Verwaltungs-Realm“; `SPEC-220` Nr. 1 c) (2), Nr. 8 a), e), f), Nr. 9 Satz 1 und a) bis h); `SPEC-135`;
  `SPEC-141` Nr. 5; `SPEC-542` Anm. 10 Nr. 7; `SPEC-513` Anm. 6 Nr. 3.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `AGENTS.md` §3.7, §3.8, §4, §6.
- Verifikation von slice-549 (`2026-12-18-slice-549-verifikation.md`, Nachschau V-5, V-7, V-8, „Wiederkehrende
  Klassen“), weil die DoD-Zeile „Doku-Update“ daraus stammt.
- Belege des Implementers: Commit-Texte `2c453d7ec` bis `120663a8c`; Gate-Nachweis unter `.harness/state/`;
  Mutations- und Sensorliste in §3. Mutationsläufe liegen nicht als Beleg vor; zwei sind hier selbst gefahren.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `120663a8c`. `tools/harness/working-tree-hash.sh` in einer
  Wegwerfkopie genau dieses Commits (`git clone --shared` unter dem Scratchpad, inzwischen gelöscht) ergibt
  `15bd2b80…93c9`, gleich `gates-passed.diffsha`.
- **`make stempel-check`** ohne Docker (gedeckelt 3 GB) im Arbeitsbaum des Zweigs, Exit 0, „Selbstprobe und Stempel
  gueltig“, 47 von 49 Einheiten übernommen, Stichprobe `test-blf-api-jdk25` und `test-blf-policy-jdk25` PASS, alle
  fünf Fixture-Sätze übernommen. Es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `stempel.sh integration-hash` für
  `integration-open-iam-connector-keycloak-jdk21` ergibt `e13c2c05…06f8`, gleich dem Stempel aus `9681360b6`: Die
  Einheit lief mit beiden neuen Fällen auf dem Stand des Diffs. Arbeitsbaum danach sauber.
- **`make umzugsbilanz`** (gedeckelt 3 GB) Exit 0: Basis `f6fb5c0f1`, 2972 → 2992 Fälle, bilanzpflichtig 0, Befunde 0.
  Die zwanzig neuen Fälle sind die 18 von `KeycloakTargetSelbsttestTest` und die zwei der Integrationseinheit.
- **Matrix.** `docs/developer/spec-abdeckung.md` führt `integration-open-iam-connector-keycloak-jdk21` mit „Einheit
  PASS“. Die Zählungen steigen genau um die getaggten neuen Fälle: `SPEC-220` Unit 58 → 76, Integration 3 → 5;
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Unit 2 → 4, Integration 0 → 1;
  `SPEC-135` 11 → 13; `SPEC-141` 13 → 14. Die Matrix (`7f01fec28`) ist älter als die zwei Folge-Commits, die allein
  Plan und `harness/README.md` ändern.
- **Mutationen** in der Wegwerfkopie von `120663a8c`, je allein `:open-iam-connector-keycloak:test` (eigene Kopie des
  Gradle-Caches, gedeckelt 6 GB; vorher 14 GB verfügbar und genau ein anderer `make`-Lauf):
  - (a) Selbsttest nach statt vor dem Deaktivieren: bei `apply` mit `externalId` und Vorgabe `DISABLED` setzt `apply`
    den Selbsttest aus, `raw` überspringt ihn, `change` ruft ihn nach dem Deaktivieren. Rot: 10 von 159, alle im Ort
    `DEACTIVATE`, darunter „in apply geht der Selbsttest dem Lesen, Deaktivieren, Entzug, der Anlage und
    recordCreation voraus“ und „jede Menge außer genau den vier endet in jedem Ort mit INSUFFICIENT_RIGHTS“
    („DEACTIVATE: [RejectedRevocation(kind=DEACTIVATE …)]“).
  - (b) Bindung der `clientId` entfernt (Vergleich in `fetchToken`): rot genau „liefern die Zugangsdaten bei der
    Erneuerung eine andere clientId, endet der Aufruf ohne das neue Token“ (1 von 159), wie die Tabelle in §3 sagt.
  - Die Gegenprobe unverändert trägt der gültige Stempel des Test-Tasks (oben); nicht eigens gefahren.
- **Aufbau der Integrationsfälle nachgerechnet** an `realm-openiam-ziel.json`: Die Benutzer-Policy nennt die drei
  Service-Accounts, die Berechtigung auf `Clients` nennt `realm-management` (`…a1`) mit `view`, die auf `Users`
  `view` und `manage`; damit finden (1) und (2) für beide zusätzlichen Clients, und allein (3) weicht ab
  (`view-realm` unmittelbar; `view-events` über die Gruppe `realm-zusatz`). Der Fall mit der Pflichteinrichtung
  erwartet nach Token und (1) bis (3) die Suche nach `m-1`, weil `vorgabe(null, null)` keine externe Kennung trägt.
  Im Fall „weitere Rolle“ erwartet der Proxy `erwartet + erwartet` (je `readState` und `apply` Token und drei
  Aufrufe); `apply` mit `ext-1` und `m-1` ist kein eigener Service-Account und plant keine Anlage, also folgt der
  Selbsttest unmittelbar. Journal leer und `/g-a` bleibt: kein Schreiben.
- **Realm der Referenzanwendung** (zu §6): Beide Dateien unter `referenzanwendung/keycloak/` tragen am Service-Account
  von `openiam-provisioning` genau die vier Rollen, ohne Gruppe; keine Gruppe trägt eine Rolle aus `realm-management`,
  keine Rolle von `realm-management` ist dort als zusammengesetzt definiert; die Berechtigung auf `Clients` nennt
  `realm-management`. Gelesen mit `jq`, kein Lauf.

## Abgleich je DoD-Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Festlegung (Teil A) | erfüllt | `SPEC-220` Nr. 1 c) sagt „so verlässt kein Aufruf dieses Segment“ und nennt `Kunden`/`kunden` unter der Kollation (V-10); Nr. 9 f) bis h) legen Aufrufe, Ausgänge und Stellung fest, `SPEC-135` den 404 im Selbsttest; kein ADR und kein Slice in Nr. 9; Historie mit zwei Zeilen vom 2026-12-18. Das Spec-Review `50711922c` liegt vor dem ersten Fall (`37c8456f6`). |
| Fall und Code (Teil B) | erfüllt, mit V-2, V-3 und V-4 | Zustandsraum und Satztabelle (`2c453d7ec`) stehen vor dem ersten Fall. Jede Zelle der DoD hat einen Fall; jede Scheitern-Zelle läuft in allen vier Orten mit Ausgang, `trace`, ohne `beforeWrite`/`recordCreation`, `FAILED` ohne `rejectedRevocations`, `readState` ohne Treffer. Je Ausgang von g) eine Zelle außer Verbindungsabbruch (V-3) und TLS (Ausnahme mit Grund). Integration: Pflichteinrichtung, `view-realm`, Rolle aus Gruppe, ohne Schreiben. Tags je Fall; `make spec-abdeckung` laut Matrix ohne Befund. Benannte Mutation fehlt für einen Fall (V-2). |
| `make gates` grün; Stempel; E2E nach Auslöser | erfüllt | Gate-Nachweis für `120663a8c`, Hash in Wegwerfkopie gleich. `make stempel-check` nennt keine Einheit ohne gültigen Stempel. E2E-Auslöser: keiner (unten). |
| Review | Report liegt vor | Code-Review `f444e0df4` (weder gelesen noch geprüft). |
| Doku-Update | Selbsttest erfüllt; Lesung der Klasse ohne Beleg (V-1) | Beide Dokumente und das KDoc nennen den Selbsttest als geführt; „führt … noch nicht“ zum Selbsttest ist entfallen. Gegen den Spec-Satz geprüft: Stellung nach dem Token und vor jedem anderen Aufruf, „nicht genau einmal“, die vier Rollen, 403/404/unlesbar → `INSUFFICIENT_RIGHTS`, kein Deaktivieren/Entzug, Ergebnis je Auftrag, Grenze nach e), `master` nach Nr. 1 c) (2). Kein Widerspruch. |
| Closure-Notiz, Register, Risiken, Paarungen | offen bis zur Closure | §6: Die Rollen und Berechtigungen der Realms der Referenzanwendung sind statisch belegt (oben); einen E2E-Lauf an der Closure verlangt Nr. 7 nicht. |

**Plan-Kopf und Datei-Tabelle gegen `git diff main...slice-551` (bis `120663a8c`).** Jede Datei des Diffs steht in
§3: Hauptquelltext, drei Testdateien, vier Dateien der Integrationseinheit, `harness/README.md`,
`harness/sensors/integration-test.md`, beide Betreiber-Dokumente, die Matrix und `stempel/` (die Stempel von
`referenzanwendung`, weil seine Hülle den Connector enthält). Die Zeile `spec/specification.md` trägt Teil A auf
`main`. Der Kopf nennt die berührten Spec-Stellen von Teil A; der Diff von Teil B berührt keine. Keine Abweichung.

**DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenze von slice-549.** Keine DoD-Zeile sagt
`listAccounts`, `administrativeRights`, `KC-E2E-007` (g), Prüfungen nach Nr. 9 e) oder eine Änderung der Vergleichsform
zu. Die Grenze aus slice-549 (V-7: Selbsttest ohne Träger) ist der Gegenstand dieses Slice und geschlossen; V-10 ist mit
Teil A geschlossen. Der Rest der Klasse aus V-8 ist V-1.

**E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7).** Der Diff berührt keinen: keine Datei unter `referenzanwendung/`, keine
des Rahmens nach `SPEC-513` Anm. 6 Nr. 3 (`build-logic/`, Wurzel-Build, `gradle/`, `gradlew`, `tools/repo/gradle.sh`,
`tools/repo/tool-pins.txt`, `Makefile`, `*.mk`, `harness/mk/*.mk`), kein Skript unter `tools/repo/`. Hauptquelltext
des Keycloak-Connectors, seine Test- und Integrationsquellen, `stempel/` und Dokumente sind keine Auslöser; Nr. 7 ist
geschlossen („Kein anderer Pfad löst E2E aus“). **Die Closure fährt kein E2E-Target**
([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)). Dass `make keycloak-e2e-embedded` den
Selbsttest erst beim nächsten Auslöser durchläuft, trägt das Risiko in §6.

## Findings

Output-Schema nach `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die DoD sagt zu, dass Attribute der Abbildung, Löschen und Konten von Programmen (Grenze im KDoc) gegen beide Betreiber-Dokumente gelesen sind und jede Aussage Grenze oder Träger nennt. Weder §3 noch ein Commit nennt ein Ergebnis dieser Lesung; der Diff ändert an beiden Dokumenten allein Stellen zum Selbsttest. | slice-551 DoD „Doku-Update“ Satz 2; slice-549 Verifikation „Wiederkehrende Klassen“ | `docs/user/ziele-und-quellen.md` · „Einem Programm Rechte in Keycloak geben“ (Abschnitt ohne Grenze und Träger) | nein — Verifikation | Betreiber-Doku beschreibt Verhalten eines offenen Trägers |
| V-2 | LOW | Der Fall „ein doppelter Name und die Reihenfolge ändern die Menge nicht“ steht in keiner Zeile der Mutationstabelle; die Mutation „genaue Menge“ (`containsAll`) macht ihn nicht rot. | slice-551 DoD „Fall und Code“ („unter einer je Fall benannten Mutation rot“) | Plan §3 · „Mutationen (Implementer, 2026-12-18)“ | nein — Verifikation | Fall ohne benannte Mutation |
| V-3 | LOW | Nr. 9 g) nennt Verbindungsabbruch als `RETRYABLE`; Satztabelle (Zeile g) Ausgänge) und Zustandsraum führen dafür weder Zelle noch Ausnahme. Der Code fängt ihn im selben Zweig wie die Zeitüberschreitung, deren Zelle besteht. | `SPEC-220` Nr. 9 g) | Plan §3 · „Zellen 404, 2xx, 3xx, 429, 5xx, Zeit, 401, 403, 400; TLS als Ausnahme“ | nein — Verifikation | Satz der Spec ohne Ausgang in der Satztabelle |
| V-4 | INFO | Die DoD nennt im Zustandsraum „`query-users` und `query-groups` allein über `view-users` nach e)“; der Zustandsraum führt dazu keine Zeile, die Satztabelle gibt e) als Ausnahme mit Grund (Grenze, kein Verhalten). Für den Connector ist die Antwort dieselbe wie die Pflichtmenge. | slice-551 DoD „Fall und Code“; `SPEC-220` Nr. 9 e) | Plan §3 · „e) Grenze \| Ausnahme mit Grund“ | nein | — |
| V-5 | INFO | Lesart des Plans zu g): `id` prüft der Selbsttest allein am gefundenen Eintrag, nicht an jedem Eintrag der Antwort. Sie steht in §3 Teil B und widerspricht dem Satz nicht; ein Eintrag ohne `id`, der nicht passt, wird nie adressiert. | `SPEC-220` Nr. 9 g) | Plan §3 · „oder der gefundene Eintrag `id` nicht als Text führt“ | nein | — |

**Wiederkehrende Klasse.** V-1 ist der dritte Befund der Klasse „Betreiber-Doku beschreibt Verhalten eines offenen
Trägers“ (slice-549 V-5, V-8). Verlangt ist die vollständige Abdeckung der Klasse in beiden Dokumenten für Keycloak,
keine Einzelkorrektur: je Teil der Grenze im KDoc von `KeycloakTarget` (Attribute der Abbildung, Löschen samt Nr. 5 und
Nr. 8 e), Konten von Programmen über das Verbot der Anlage und den eigenen Service-Account hinaus, Seiten der Suche)
die Aussagen beider Dokumente, und je Aussage Grenze, Träger in `open/` oder `next/` (etwa slice-510 für
Bestandsaufnahme und Verwaltungsrechte, slice-517 für Seiten) oder „kein Widerspruch“, als Ergebnis in §3.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `KeycloakTarget` gegen Nr. 9 f): Reihenfolge, „genau einer“ in (1), ohne Groß-/Kleinschreibung in (2), Menge in (3), Kodierung von Kennungen und `clientId` | geprüft, ohne Befund |
| `KeycloakTarget` gegen Nr. 9 g): 404 und unlesbare 2xx (auch über `MAX_BODY`) `INSUFFICIENT_RIGHTS`, übrige Antworten über `check`, Bindung der `clientId` vor dem neuen Token | geprüft, ohne Befund |
| `KeycloakTarget` gegen Nr. 9 h) und Nr. 8 f): eigener Service-Account und Anlage-Abweisungen vor dem Token, Selbsttest vor `recordCreation`, `beforeWrite`, Deaktivieren und Entzug, genau einmal je `Call`, kein Halten über den Aufruf | geprüft, ohne Befund; Mutation (a) rot |
| Bestehende Fälle mit „ohne Aufruf am Ziel“ (`master`, `NONE`, `service-account-`, Realm-Formen) | geprüft: belegen `tokens == 0` bzw. unverändertes `tokens`, nicht allein `calls` |
| Betreiber-Doku zum Selbsttest gegen `SPEC-220` Nr. 9 und Nr. 1 c) (2) | geprüft, ohne Befund |
| `harness/README.md` und `harness/sensors/integration-test.md` (`AGENTS.md` §4): Zeile und Beschreibung nennen die neuen Fälle, keine Bestandszahl | geprüft, ohne Befund |
| Stempel (`AGENTS.md` §3.8): Stempel aus Läufen, Hash der Integrationseinheit nachgerechnet | geprüft, ohne Befund |
| Commits: Kennungen `slice-551` und die Anforderung, keine `SPEC-`/`ARC-`-Kennung | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Betreiber-Doku beschreibt Verhalten eines offenen Trägers · Fall ohne benannte
Mutation · Satz der Spec ohne Ausgang in der Satztabelle

## Verdikt

**Merge-blockierend:** nein für den Code — Festlegung, Bau, Fälle, Stempel und Gate-Nachweis tragen die Zusage von
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) und dem Negative
„Verwaltungs-Realm“; beide selbst gefahrenen Mutationen sind rot. Vor der Closure offen: V-1 (Lesung der Klasse mit
Ergebnis in §3, wo nötig Doku), V-2 (Mutation für den Fall benennen und fahren) und V-3 (Zelle oder Ausnahme).

**Übergabe an den Planner:**

- V-1 im Slice: die Lesung nach „Wiederkehrende Klasse“ oben, Ergebnis in §3; Doku nur, wo eine Aussage weder Grenze
  noch Träger hat.
- V-2 und V-3 im Slice (Plan-Zeilen; V-2 mit einem Mutationslauf).
- V-4 und V-5 sind Hinweise.
- §6: Ausgang mit dem statischen Beleg oben.
- Die Closure fährt kein E2E-Target.

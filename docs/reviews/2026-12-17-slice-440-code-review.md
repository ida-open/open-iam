# Review-Report: slice-440 — 2026-12-17

**Review-Art:** Code

**Gegenstand:** Zweig `slice-440`, Commits `ff52d053c` (Plan §3), `7f70e7db8` (Code, Fälle, Tags, Stempel) und
`e5e8186af` (Matrix, Stempel der Integration), gegen `256ab8d1c` (Nachschau der Spec-Review). Die Commits von Architect
und Spec-Review davor sind als Kontext gelesen, nicht geprüft.

**Skill:** `.harness/skills/reviewer.md` @ 12 · <!-- d-check:ignore (Repo-Skill) -->
**Modell:** Claude Opus 5.5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext**

- slice-440 §1 bis §6, darin die Entscheidungen Nr. 1 bis 9, die Liste für den Implementer, der Zustandsraum je Zelle
  und die Tabelle „Fall → Ziel“.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i).
- `SPEC-220` Nr. 1 a) und b), Nr. 2, Nr. 3, Nr. 4, Nr. 6 a) und b), Nr. 10 b) und c); `SPEC-450` Nr. 5; `SPEC-104`;
  `SPEC-441` Nr. 10; `SPEC-366` Nr. 10; `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md);
  [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) (`Proposed`) für die Zeilenlänge.
- `AGENTS.md` §3 und §4; Spec-Review und Nachschau zu slice-440 (N-1, N-2).
- Die Mutationsliste des Implementers (M1 bis M11e, je rot); die fehlenden Mutationen unten sind am Kontrollfluss und
  am Bytecode der gestellten Interfaces (`javap`) durchgerechnet, nicht gefahren: Beim Lauf lief ein fremdes
  `make gates`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SPEC-220` Nr. 6 b) sagt für den Gruppenpfad zu, dass eine in anderer Schreibweise verlangte Zuordnung mit `TARGET_DEFINITION_MISSING` endet, auch wenn die Datenbank des Ziels die Schreibweise nicht unterscheidet. Im Code hält das allein der Vergleich nach `group-by-path`; kein Fall lässt `group-by-path` einen Pfad in anderer Schreibweise liefern. Unter der Mutation `!path.equals(group["path"] as? String, ignoreCase = true)` bleiben alle Fälle grün, und `apply` ordnet für `/team/a` die Gruppe `/Team/A` zu, eine andere Gruppe mit eigenen Rechten. | `SPEC-220` Nr. 6 b), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Fremdbestand)“, Skill „Tragende Stelle ohne Fall“ | `Grants.kt` · `if (group["path"] != path) throw Failed(permanent("TARGET_DEFINITION_MISSING"))` | ja — die Mutation oben auf committetem Stand, `make test` bleibt grün | Zweig einer Sicherung ohne roten Fall |
| F-2 | MEDIUM | Plan §3 verlangt die Gegenprobe je Merkmal, darunter die Rückgabe. In Kotlin-Bytecode trägt eine Operation mit Value Class als Parameter oder Rückgabe einen veränderten Namen (`give-rO_Ensw()`, Rückgabe `String`). `GestellteRueckgabe` wird deshalb allein über die Namensprüfung rot. Die Prüfung `inline(method.getGenericReturnType())` hat keine Gegenprobe; sie ist die einzige Stelle, die eine Rückgabe `List<Value Class>` erkennt, deren Name unverändert bleibt. Streicht man sie, bleiben beide Fälle grün, und eine solche Operation in `open-iam-api` bleibt unbemerkt. | `SPEC-104`, slice-440 §3 Nr. 8 („Gegenprobe je Merkmal“), Skill „Tragende Stelle ohne Fall“ | `JavaCallersTest.java` · `if (inline(method.getGenericReturnType())) {` | ja — Zeile gestrichen, `make test` bleibt grün (durchgerechnet am Bytecode der gestellten Interfaces) | Zweig einer Sicherung ohne roten Fall |
| F-3 | LOW | Das Restrisiko N-2 steht in §3 als „bleibt Restrisiko“. Abhängig von der Sprachumgebung des Keycloak-Servers bildet Keycloak den Namen der Standard-Rolle anders als der Connector mit `lowercase()`. Es steht nicht in §6 und hat keinen Träger mit Kennung (Slice in `open/`, Grenze in `SPEC-220` Nr. 6 a)). Fehlt der Eintrag in §6, verlangt die Closure keinen Ausgang dafür. | Baseline `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | slice-440 §3 · „N-2 bleibt Restrisiko“ | nein | Restrisiko ohne Träger |
| F-4 | LOW | Der neue Reflection-Fall bindet in `make test` die Signaturen jedes öffentlichen Interfaces von `open-iam-api` (`SPEC-104`) und liest dafür das Klassenverzeichnis oder Archiv des Hauptquellsatzes. `harness/sensors/test.md` nennt weder diese Bindung noch die Prüfung der Java-Aufrufer. | `AGENTS.md` §4 (Sensor-Beschreibung im selben Commit) | `harness/sensors/test.md` · `## Testbindung der Textoperationen` (kein Abschnitt zu `open-iam-api`) | nein — Review-Regel | Neuer Fall ohne Zeile in der Sensor-Beschreibung |
| F-5 | LOW | Neue KDoc-Zeile in `src/main` mit 121 Zeichen. | Skill „Kotlin-Zeile über 120 Zeichen“ ([ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) `Proposed`) | `Grants.kt` · `nach SPEC-452 Nr. 3, über die unmittelbaren Abrufe nach SPEC-220 Nr. 10. Verglichen wird die Art, bei Rollen der Name,` | ja — Zeichenzählung | Kotlin-Zeile über 120 Zeichen |
| F-6 | LOW | Beide Tags zum Realm `master` sagen „readState und apply … in jeder Schreibweise“; `apply` prüft jeder der beiden Fälle allein mit `master`. Der Plan legt „`apply` in einer“ fest; der Tag nennt mehr, als der Rumpf prüft. Die Abweisung liegt in `Call` und gilt für beide Wege; deshalb keine Wirkung auf das Verhalten. | `AGENTS.md` §3.7, `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` | `KeycloakTargetTest.kt` · `@spec SPEC-220 Nr. 1 a) readState und apply mit dem Realm master in jeder Schreibweise`; ebenso `KeycloakIntegrationTest.kt` | nein | Tag nennt mehr als der Fall prüft |
| F-7 | LOW | Laut KDoc scheitert das Lesen „dauerhaft“ mit `TARGET_DEFINITION_MISSING`; der Fall prüft allein `reasonCode`, nicht `errorClass`. Die übrigen neuen Fälle des Diffs prüfen `PERMANENT` mit. | `AGENTS.md` §3.7 (Kommentar sagt nur, was die Stelle prüft) | `KeycloakTargetKindsTest.kt` · `und das Lesen ohne möglichen Entzug scheitert dauerhaft mit` | nein | Kommentar sagt mehr als der Fall |
| F-8 | INFO | `SPEC-542` Anm. 10 Nr. 7 löst kein E2E aus: Der Diff berührt `referenzanwendung/`, `tools/repo/` und den Rahmen nicht, `stempel/test-referenzanwendung-*` liegt außerhalb. `make keycloak-e2e-embedded` fährt den Connector, dessen Verhalten Nr. 1 und Nr. 5 ändern. Nach der geschlossenen Liste läuft es erst an der Welle-Closure. Ob Hauptcode eines Connectors Auslöser sein soll, entscheidet der Architect. | `SPEC-542` Anm. 10 Nr. 6 b) und c), Nr. 7 | `spec/specification.md` · `Kein anderer Pfad löst E2E aus` | nein | Auslöserliste ohne Connector-Code |
| F-9 | INFO | Restrisiko „Integration nicht unter Mutation“: Der Rumpf von `KeycloakIntegrationTest` ist unverändert (nur KDoc und Tags), `make integration-test-open-iam-connector-keycloak` lief mit PASS (`e5e8186af`). Die Entscheidungen hält die Unit-Stufe unter M1 bis M10; §6 Risiko 1 trägt `make integration-test` an der Closure. Kein weiterer Träger nötig. | slice-440 §6 | slice-440 §6 · „die Closure fährt `make integration-test`“ | nein | — |

**Klasse für die Nachschau:** „Zweig einer Sicherung ohne roten Fall“ umfasst F-1 und F-2. Die Nachschau prüft die
ganze Klasse, nicht nur die zwei Stellen. Unter `SPEC-220` Nr. 6 b) gelten fünf Stellen genau: `key` (M7, M9b,
M9c), `rolesWrite` (M8), `clientUuid` (M9a), `standardRole` (M3a) und `groupId` (F-1). Jede wird unter der Mutation
auf Vergleich ohne Schreibweise rot. In `javaUnreachable` wird jeder Zweig, der einen Befund erzeugt, unter seiner
Streichung rot, sonst ist er als Grenze benannt: Name (M11b), `suspend` (M11a), generischer Parameter (M11c),
generische Rückgabe (F-2), direkter Parameter- oder Rückgabetyp. Den direkten Typ verändert Kotlin im Namen; die
Namensprüfung erfasst ihn schon.

---

## Prüfung gegen `SPEC-220` (Auftrag Nr. 1)

| Stelle | Code | Ergebnis |
|---|---|---|
| Nr. 4 / `SPEC-450` Nr. 5: mehrere Treffer in `matches` | `find` liefert `List<Found>`, `readState` bildet je Treffer `observe` | ohne Befund; ein Treffer ohne `id` lässt das ganze Lesen mit `OPERATION_REJECTED` scheitern, das ist kein `failure` wegen der Zahl |
| Nr. 1 b): Marker fehlt oder `NONE` | `markerField` filtert `NONE`; `create` prüft vor `recordCreation` und `beforeWrite`, ein Lesen vor der Anlage gibt es nicht | ohne Befund; vor jedem Aufruf am Ziel, `Call` holt kein Token im Init |
| Nr. 1 b) letzter Satz: `NONE` nie Attributname | `observe` liest über `markerField` | ohne Befund (Fall mit Attribut `NONE`) |
| Nr. 1 a): `master` | `Call.realm` mit `equals("master", true)` vor Endpunkt und Token | ohne Befund |
| Nr. 6 a): genau `default-roles-` + Realm klein | `name == "default-roles-" + realm.lowercase()`; Kotlin `lowercase()` ist `Locale.ROOT` | ohne Befund; N-2 siehe F-3 |
| Nr. 6 b): Rollen, Client, Pfad genau, auch beim Zuordnen | `key` ohne `lowercase`, `rolesWrite` mit genauem Schlüssel, `clientUuid` mit `==`, `groupId` mit `!=` | Code ohne Befund; Fall für `groupId` fehlt (F-1) |
| Rest-`ignoreCase`/`lowercase` gegen Nr. 6 b) | `username`-Filter (Nr. 3), `startsWith(SERVICE_ACCOUNT_PREFIX, ignoreCase)` (Nr. 8 a)), `master` (Nr. 1 a)), Schema und Host der Gegenstelle (kein Name im Ziel) | ohne Befund: jede ist eine der Ausnahmen, die Nr. 6 b) nennt, oder betrifft keinen Namen im Ziel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-iam-connector-keycloak/src/main` — `KeycloakTarget`, `Grants` | geprüft, ohne Befund außer F-5 (Code gegen `SPEC-220` siehe Tabelle oben) |
| `open-iam-connector-keycloak/src/test` — fünf Klassen | geprüft, ohne Befund außer F-1, F-6 und F-7: Jeder Tag gegen den Rumpf Satz für Satz gelesen. Zwei und drei Treffer mit Zuordnungen und Reihenfolge; `NONE` mit Anlage und Lesen; Standard-Rolle in beiden Realms; `Viewer`/`viewer` in `sameGrant`, Differenz, `apply` und Zuordnen in beiden Antwortreihenfolgen; `clientId` `App` |
| `open-iam-connector-keycloak/src/integration` | geprüft, ohne Befund außer F-6; nur KDoc und Tag geändert |
| `open-iam-api/src/test` — `JavaCallersTest`, `JavaFremdeSignaturen.kt` | geprüft, ohne Befund außer F-2. Kein falsch-grüner Zweig bei leerem Klassenverzeichnis: `containsAll` verlangt vier bekannte Interfaces. Die gestellten Interfaces liegen im Testquellsatz und damit außerhalb des gelesenen Verzeichnisses. `@JvmInline` ist zur Laufzeit sichtbar, M11c belegt es. Gegenproben für Name, Typargument und `suspend` sind echt (M11a bis M11e rot) |
| `open-iam-testing/src/test` — `ContractGateTest` | geprüft, ohne Befund; allein KDoc mit Teilmenge und Trägern |
| Fall → Ziel | geprüft, ohne Befund: Der Diff benennt drei Fälle um, alle drei stehen in der Tabelle. Der weggefallene Teil „andere Schreibweise“ des dritten Falls widerspricht der neuen Fassung von Nr. 6 a) und hat im neuen Fall seinen Rest |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund außer F-7: Indikativ, keine verworfene Alternative. Slice-Nummern stehen allein als Träger einer Grenze („Träger: slice-247“), nicht als Begründung. Der Verweis „trägt `slice-440` Nr. 4“ ist entfernt |
| Plan §3 (`ff52d053c`) | geprüft, ohne Befund außer F-3: Zustandsraum je Nummer mit Erwartung, Stelle und Fall oder Ausnahme mit Träger |
| Mutationsliste | geprüft: jede geplante Mutation gelaufen und rot; fehlend für `groupId` (F-1) und den Rückgabezweig (F-2); für „jeden Treffer gelesen“ hält der Fall die Zuordnungen je Treffer, eine Mutation ohne Lesen des Benutzers würde rot (durchgerechnet) |
| Restrisiken | N-2: F-3; Integration: F-9; Sensor-Beschreibung: F-4; E2E-Auslöser: F-8 |
| Suppression, Host-Toolchain, `git mv`, Commit-Nachrichten | geprüft, ohne Befund; keine `SPEC-*`/`ARC-*` in den Nachrichten |
| `stempel/`, `docs/developer/spec-abdeckung.md` | gelesen, nicht nachgerechnet; Stempel nach `AGENTS.md` §3.8 sind Sache des Verifiers |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 5 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zweig einer Sicherung ohne roten Fall (2) · Restrisiko ohne Träger · Neuer Fall
ohne Zeile in der Sensor-Beschreibung · Kotlin-Zeile über 120 Zeichen · Tag nennt mehr als der Fall prüft · Kommentar
sagt mehr als der Fall · Auslöserliste ohne Connector-Code.

## Verdikt

**Merge-blockierend:** nein im Code: Der Hauptcode hält `SPEC-220` Nr. 1 a), 1 b), 4, 6 a) und 6 b) an jeder
Stelle. Die Übergabe an den Verifier wartet auf F-1 und F-2. Beide sind Testlücken an einer Sicherung und gehören in
diesen Slice; die Klasse oben gibt den Umfang vor. F-3 bis F-7 behebt der Implementer oder begründet sie. F-8 geht an
den Architect, F-9 erfordert nichts.

**Übergabe:** Der Implementer schließt die Klasse aus F-1 und F-2, je Stelle mit Mutation. Eine gezielte unabhängige
Nachschau prüft die Korrektur am korrigierten Diff vor der Übergabe an den Verifier und nennt den Ausgang je Finding.

# Verifikation slice-058: Keycloak-Testinstanz mit Pflichteinrichtung — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen der Spec-Stellen, nicht gegen den Diff; den hat das Review getan.

**Vorbehalt:** Gebaut hat slice-058 die Maschine w3, reviewt hat w2 ([Review](2026-12-02-slice-058.md)); der Verifier
hat weder gebaut noch reviewt. Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge und
der Review. Keine Aussage des Reviews ist übernommen, ohne dass ein eigener Lauf oder eine eigene Lesung sie trägt.

**Stand:** `4bafe99` (Spitze von `main`, Arbeitsbaum `/Development/open-iam-verif-058`, detached, sauber). Slice-Commits
seit dem Anspruch `a7779e9`: `ee13b1e` Plan, `cc262c4` Realm-Datei, Compose-Kommentar und Fall, `400a0bb` Doku-Gate,
`9f266eb` Stempel; dazu der Review-Commit `4bafe99`. Der Anspruch liegt auf dem Hauptzweig (`bfce83a` Move nach
`in-progress/`, `a7779e9`).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2.

**Ergebnis:** Die drei Liefer-Punkte der DoD sind auf `4bafe99` bestätigt: `make durchstich-keycloak`,
`make durchstich-ganzer-weg` und `make gates` enden mit Exit 0, und fünf eigene Mutationen der Realm-Einrichtung sind
rot. Die Closure-Zeilen der DoD stehen aus. Kein HIGH, kein MEDIUM; zwei LOW (Review F-1, F-2) gehören in die
Closure, zwei Befunde aus dem Review (F-3, F-4) verlangen dort allein einen Eintrag.

## DoD Zeile für Zeile

Bezüge: [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e). Mutationen M-Nr. stehen unten.

| Nr. | Behauptung (§2) | Beleg (selbst gefahren oder gelesen) | Verdikt |
|---|---|---|---|
| 1 | Realm-Datei: aus `realm-management` allein `query-users`, `query-clients`, `query-groups`, `view-users`; `kc-admin-api` Default; feingranulare Berechtigungen für die Positivliste; kein `manage-users`, keine andere `manage-`-Rolle, weder `view-clients` noch `view-realm` | Datei gelesen: `clientRoles.realm-management` genau die vier; `defaultClientScopes` führt `kc-admin-api`; `adminPermissionsEnabled: true`; Richtlinie `openiam-provisioning` nennt allein `service-account-openiam-provisioning`; Berechtigungen `clients` (`view` auf `reports-app`, `realm-management`), `users` (`view`, `manage`, `map-roles`, `manage-group-membership` auf `Users`), `roles` (`map-role` auf `viewer`, `reader`), `groups` (`view`, `manage-membership` auf `/berichte`) = Tabelle `SPEC-212` d); kein Treffer auf `manage-`, `view-clients`, `view-realm` in der Datei; `make durchstich-keycloak` Exit 0 trägt, dass die Einrichtung in Keycloak 26.8.2 ankommt | bestätigt |
| 2 | Der Durchstich liest die Rollen des Service-Accounts aus `realm-management`, findet genau diese vier; mit zusätzlichem `manage-users` rot | Fall `der Service-Account trägt aus realm-management allein die Rollen der Pflichteinrichtung`: `managementRoles()` liest mit dem Token des Service-Accounts `…/role-mappings/clients/{id}/composite` (wirksame Menge), `assertEquals` gegen die vier. M-A (`manage-users` zusätzlich) rot mit genau diesem Fall (1 von 7); M-B (`view-users` fehlt) rot mit genau diesem Fall | bestätigt |
| 3 | `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün, Pflichtlauf nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Beide Exit 0 auf `4bafe99`, siehe Läufe; `keycloakTest` 7 Fälle, 0 übersprungen, 0 fehlgeschlagen; `ganzerWegTest` 1 Fall, 0 Fehler. `make durchstich` nicht gefahren, siehe V-5 | bestätigt |
| 4 | `make gates` grün | Exit 0, 53 s; `26 von 28 stempelbaren Einheiten uebernommen`, `gesamt: 0 Befund(e)`, `solid-check: 8 Befund(e), davon 0 FAIL`; Arbeitsbaum danach sauber | bestätigt |
| 5 | Review durchgeführt, Report liegt vor | [Review](2026-12-02-slice-058.md) von w2, nicht vom Bauer w3; Verdikt „nicht Merge-blockierend“ deckt sich mit den eigenen Läufen (F-1, F-2 bestätigt, siehe Befunde) | bestätigt |
| 6 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | Zeile `make durchstich-keycloak` in `harness/README.md` trägt den Rollen-Fall; sie nennt weder PostgreSQL noch die Einrichtung (V-1). `compose-keycloak.yaml` trägt den Kopplungs-Kommentar | teilweise (V-1) |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 steht auf „offen bis zur Closure“ | steht aus |
| 8 | Beobachtungs-Register fortgeschrieben | kein Eintrag zu slice-058 unter `docs/plan/planning/observations/` (§8 nennt „keine Treffer“ für die Sicht davor) | steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | das eine Risiko („Eine Aufgabe des Wegs gelingt unter der Pflichteinrichtung nicht“) trägt „Ausgang: bei Closure“, keinen Wert. Die Läufe zeigen: **entfallen** (alle Aufgaben des Wegs laufen unter der Einrichtung grün, einschließlich Anlegen, Rolle, Client-Rolle, Gruppe, Entzug) | steht aus; Ausgang „entfallen“ ist belegt |
| 10 | Die drei Paarungen sind getragen | Closure-Pflicht der Welle; nichts zu prüfen vor der Closure | steht aus |

Die Liefer-Kästchen des Slice sind alle leer; der Bericht setzt keine.

## Plan §3 gegen den Diff (`a7779e9..4bafe99`, soweit slice-058)

| Zeile des Plans | Im Diff | Ergebnis |
|---|---|---|
| `realm-openiam-ziel.json` (update) | ja, +95/−15: `adminPermissionsEnabled`, feste Kennungen für `reports-app`, `viewer`, `reader`, `/berichte`, Stub `realm-management`, Client `admin-permissions` mit Richtlinie und vier Berechtigungen, vier Rollen statt sechs | wie geplant |
| `compose-keycloak.yaml` (update, Kommentar) | ja, +2 Zeilen Kommentar, Digest unverändert | wie geplant |
| `KeycloakDurchstichTest` (Fall zu den Rollen) | ja, +13: `managementRoles()` und ein Fall | wie geplant |
| `GanzerWegTest` (unverändert) | nicht im Diff | wie geplant |
| `harness/README.md` (update, „nennt Einrichtung und Rollen-Fall“) | ja, eine Zeile; die endgültige Zelle (`400a0bb`) nennt den Fall, nicht die Einrichtung | teilweise (V-1) |
| Im Diff, nicht im Plan | `CO-002` nicht berührt; Stempel der Referenzanwendung (`9f266eb`, generiert, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)); Plan §3 selbst in `400a0bb` nachgezogen | V-2 |

Spec-Stellen, gelesen gegen die Realm-Datei:

| Stelle | Zusage | Realm-Datei, Test, Sensor | Ergebnis |
|---|---|---|---|
| `SPEC-095` b) | dedizierter Client mit Service-Account; aus `realm-management` allein die vier Rollen; `kc-admin-api` Default | Client `openiam-provisioning`, Konto mit vier Rollen, `defaultClientScopes` mit `kc-admin-api`; Fall prüft die wirksame Menge | bestätigt. Der Selbsttest des Connectors (`SPEC-220` Nr. 9) und der Bericht `serviceAccountRoles` sind ausdrücklich nicht Gegenstand (§1) |
| `SPEC-095` c) | keine Rollen für Konfiguration von Realm oder Clients | keine `manage-`-Rolle, kein `view-realm` in der Datei; M-A rot | bestätigt |
| `SPEC-212` a), b) | Default-Scope; `adminPermissionsEnabled` | beide gesetzt | bestätigt |
| `SPEC-212` c) | genau die vier Rollen, nie `manage-users`, `view-clients`, `view-realm` | siehe oben; `view-clients` entfällt, die Suche nach `clientId` gelingt dennoch (Fall Client-Rolle und Gruppe grün) | bestätigt |
| `SPEC-212` d) | Richtlinie nennt genau diesen Benutzer; vier Berechtigungen nach Tabelle | siehe Zeile 1. Abweichung der Form: `Users` wählt die Ressource `Users` aus, die Spec sagt „keine Auswahl“; Wirkung gleich (Review F-5) | bestätigt, Form INFO |
| `SPEC-212` i) | keine Verwalterkonten im Realm | Realm führt als Benutzer allein den Service-Account; `admin-permissions` ist ein Client mit Service-Account ohne Rolle von `realm-management` (Review P-3) | bestätigt |
| `SPEC-117` (Harness), `SPEC-170` | Testinstanz trägt die Pflichteinrichtung; Digest und Linie ändern sich nur reviewt | Compose-Digest unverändert; Einrichtung im Import, 26.8.2 | bestätigt für die gepinnte Version; Bindung der Kennungen an die Version unbenannt (F-3) |
| Sensor-Zeile `make durchstich-keycloak` | trägt Einrichtung und Rollen-Fall (Plan §3) | nennt „Rollen des Service-Accounts; Keycloak“; keine Zahl aus dem Bestand | teilweise (V-1) |

## Mutationen

Wegwerfkopie des Stands (`git archive 4bafe99` in den Scratchpad, mit `.harness/state`), je eine Mutation an
`referenzanwendung/keycloak/realm-openiam-ziel.json`, je ein `make durchstich-keycloak`; die Arbeitskopie blieb
unberührt. Vor jeder Mutation wurde die Datei aus dem Stand wiederhergestellt und als JSON gelesen.

| M | Mutation | Exit | rote Fälle von 7 | Maßgebliche Zeilen |
|---|---|---|---|---|
| A | `manage-users` zusätzlich beim Service-Account | 2 | 1 | `der Service-Account trägt aus realm-management allein die Rollen der Pflichteinrichtung() FAILED`; 6 grün |
| B | `view-users` entfernt | 2 | 1 | derselbe Fall; die Zuordnungs-Fälle bleiben grün: `view-users` trägt nichts für den Weg, nur der Rollen-Fall hält die Menge |
| C | Berechtigung `roles` (`map-role` auf `viewer`, `reader`) entfernt | 2 | 5 | Wiederholung, Entzug der Realm-Rolle, Ausfall, Zuweisung, Client-Rolle und Gruppe |
| D | Berechtigung `groups` ohne `manage-membership` | 2 | 1 | `Client-Rolle und Gruppe werden zugeordnet und entzogen …` (`KeycloakDurchstichTest.kt:273`) |
| E | Berechtigung `users` ohne `map-roles` | 2 | 5 | die fünf Zuordnungs-Fälle; der Rollen-Fall grün (die Rollen sind Mitgliedschaften des Imports, nicht der Berechtigung) |

Alle fünf erwartet rot. Gelesen als Beleg für die Richtungen „Rolle zu viel“ (A), „Rolle zu wenig“ (B), „Berechtigung zu
wenig“ (C, D, E). Der Plan nennt neun Mutationen des Autors (§3); sie sind nicht wiederholt, drei davon (`Roles`,
`Groups`, `Users`) sind in der Form C, D, E mit den Erwartungen des Plans (fünf, ein bzw. fünf Fälle) deckungsgleich.

## Läufe

Alle auf `4bafe99`, seriell, im Arbeitsbaum `/Development/open-iam-verif-058`, Docker, Maschine w2. Vor dem Start lief
kein fremdes Compose-Projekt (`docker ps` leer, `pgrep` ohne `make` oder `gradle`).

| Befehl | Exit | Dauer | Maßgebliche Zeilen |
|---|---|---|---|
| `make durchstich-keycloak` | 0 | 76 s | `BUILD SUCCESSFUL in 50s`; `keycloakTest`: 7 Fälle, 0 übersprungen, 0 Fehler |
| `make durchstich-ganzer-weg` | 0 | 40 s | `BUILD SUCCESSFUL in 13s`; `ganzerWegTest`: 1 Fall, 0 Fehler |
| `make gates` | 0 | 53 s | `26 von 28 stempelbaren Einheiten uebernommen`; `compose-pin-check: 11 Image-Zeile(n) geprueft`; `gesamt: 0 Befund(e)`; `solid-check: 8 Befund(e), davon 0 FAIL`; Fixture-Stempel `PASS` |
| 5 × `make durchstich-keycloak` in der Wegwerfkopie (M-A bis M-E) | 2 | 47 bis 73 s | siehe Mutationen; die Compose-Umgebung wird je Lauf entfernt, nach den Läufen kein Container offen |

`make docs-check-host` mit diesem Bericht: siehe Commit. Die ersten beiden Läufe tragen die Übersetzung der ersten
Fahrt; keine Streuung in den Fällen.

## Befunde

| ID | Kategorie | Befund | Beleg | Ort |
|---|---|---|---|---|
| V-1 | LOW | Die Sensor-Zeile nennt nicht mehr PostgreSQL, obwohl das Target beide Dienste startet, und nicht die Einrichtung, die Plan §3 zusagt; sie nennt allein den Rollen-Fall. Bestätigt Review F-1, mit Befund aus Zeilen, nicht aus Läufen: die Zeile `make durchstich-ganzer-weg` nennt „PostgreSQL und Keycloak“. | `harness/README.md` Z. 86 gegen Z. 90 und Skript | **vor der Closure**: Zelle nachziehen (eine Zeile) |
| V-2 | LOW | `CO-002` bleibt `Aktiv`, trägt Zeilen `Z. 39 "manage-users"` und `"view-clients"` der Realm-Datei, die dort nicht mehr stehen, und nennt Trigger 2 („ohne `manage-users` und ohne `view-clients`“) als eingetreten, ohne dass Plan §1 und §3 es nennen (§1: „für `manage-users`“; §3 ohne Zeile für `CO-002`). Der Beleg für Trigger 2 ist mit den Läufen dieses Berichts erbracht, für beide Werte. Bestätigt Review F-2. | `CO-002` Z. 14, 42, 55, 70–71; Plan §1, §3 | **in die Closure**: Plan §1 und §3 nachziehen, in `CO-002` die zwei Zeilen der Geltungs-Konfiguration auflösen, Trigger 2 belegen; der Carveout bleibt wegen `slice-048` `Aktiv` |
| V-3 | INFO | Die festen Kennungen und der Stub `realm-management` sind für Keycloak 26.8.2 erprobt; ihre Bindung an die Version nennt weder der Compose-Kommentar noch die Image-Zeile (Review F-3, P-2). Wirkung: laut, nicht still (der Server startet nicht). | `compose-keycloak.yaml` | **in die Closure** als Zeile im Lerneintrag; keine Datei nötig |
| V-4 | INFO | Kein Fall belegt die Obergrenze (Review F-4): Wird eine Berechtigung weiter, fällt kein Fall der Testinstanz, auch nicht in meinen fünf Mutationen, da keine das Gegenteil von „zu wenig“ ist. Die Fälle `KC-E2E-007` (d), (f), (h) trägt kein Slice in `open/` oder `next/` (`grep -rl KC-E2E-007 docs/plan/planning`: einziger Treffer ist `slice-058`); `slice-006` trägt die Offene-Fragen-Seite, nicht die Fälle. Plan §1 nennt als Träger `wave-006-adapter` (Selbsttest, `serviceAccountRoles`) und „Release-Nachweis“ (Gegenprobe), ohne Kennung eines Slice. | `grep` in `docs/plan/planning`; Plan §1, §3 | **in die Closure** als Ausgang mit Kennung: §7 `Folge-Slices` nennt den Träger der Fälle (d), (f), (h); ist keiner da, entsteht ein Slice in `open/`. Das ist ein Eintrag, kein Code in slice-058 |
| V-5 | INFO | `make durchstich` nicht gefahren: der Diff ändert allein Realm-Datei, Compose-Kommentar und `KeycloakDurchstichTest`; keine Kernpfade, kein Code der Produktivmodule, das Target liest die Realm-Datei nicht. | `git diff --stat` | keine Aktion |
| V-6 | INFO | Beim ersten Mutationslauf fehlte `.harness/state/tools` in der Kopie (`gradle.sh` Exit 2, kein Befund am Stand); der Lauf wurde mit der Umgebung wiederholt. Die Wegwerfkopie braucht `.harness/state`, wie der Arbeitsbaum. | `gradle.sh: … fehlt oder zeigt ins Leere` | keine Aktion |
| V-7 | INFO | Mutation B zeigt: Fehlt `view-users`, sind nur der Rollen-Fall und sonst nichts rot. Die Einrichtung führt die Rolle also für `SPEC-095` b), nicht für den Weg; der Rollen-Fall ist ihr einziger Wächter. | M-B | keine Aktion |

### Ausgang je Review-Befund

| Review | Ausgang | Verifikation |
|---|---|---|
| F-1 LOW | vor der Closure (V-1) | bestätigt |
| F-2 LOW | Closure (V-2) | bestätigt |
| F-3 INFO | Closure, Lerneintrag (V-3) | bestätigt |
| F-4 INFO | Closure, Träger mit Kennung (V-4) | bestätigt, mit der Prüfung der Träger |
| F-5 INFO | keine Aktion | bestätigt: `Users` als ausgewählte Ressource; die Fälle legen neue Benutzer an und ordnen sie zu, grün |

Zur Frage, ob F-1 bis F-4 vor oder in die Closure gehören. F-1 ist eine Zeile, die der Implementer im selben Zug mit der
Closure nachzieht; sie ändert keinen Code und braucht keinen neuen Lauf, wohl aber `make docs-check-host`, das Target
steht in `make gates`. F-2 bis F-4 sind Teile der Closure-Notiz (§7 `Was ging anders als geplant`, `Folge-Slices`,
Steering-Loop-Eintrag) und der Carveout-Nachzug. Kein Befund hält den Übergang nach `done/` auf.

## Grenzen

- Bestätigt ist die Einrichtung für die gepinnte Version 26.8.2 und den Weg der Fälle. Dass das Ziel Überschussrechte
  abweist (`KC-E2E-007` (d), (f), (h)), ist nicht gezeigt, und die Gegenprobe mit einer zweiten technischen Identität
  ist laut §1 nicht Gegenstand.
- Die Mutationen A bis E ändern allein die Realm-Datei; keine mutiert die Fälle des Tests selbst.
- Die Spec ist nur gegen die Realm-Datei und die Fälle gelesen, nicht neu gegen das Lastenheft geprüft.
- Der Bericht ersetzt kein Review und setzt keine DoD-Kästchen.

## Übergabe

Implementer: V-1 (Zelle der Sensor-Zeile), danach Closure (DoD 7 bis 10; §6 mit Ausgang „entfallen“; §7 mit Lerneintrag;
Register; V-2, V-3, V-4 in §7 und `CO-002`). Planner: Träger mit Kennung für `KC-E2E-007` (d), (f), (h) (V-4).

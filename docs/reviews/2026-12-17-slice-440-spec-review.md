# Review-Report: slice-440 Spec-Entscheidungen — 2026-12-17

**Review-Art:** Design (Spec-Commits des Architects vor dem Code, nach MR-005 gegen Lastenheft 0.105.1)

**Gegenstand:** `git diff main...slice-440`, Commits `6027b198a`, `97d905675`, `6eca94987` auf Zweig `slice-440`,
Basis `9b2431cf8` auf `main`. Geprüft: Plan von slice-440 (Kopf, §3 Tabelle „Entscheidungen des Architects“ Nr. 1
bis 9, §6) und `spec/specification.md` (`SPEC-220` Nr. 1 a) und b), Nr. 4, Nr. 6 a) und b), `SPEC-138` Nr. 7,
`SPEC-441` Nr. 10, `SPEC-104`, Historie-Zeile).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`)
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- slice-440 (Plan am Stand `6eca94987`)
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a) bis f) und Kriterien,
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a) bis o) und Kriterien,
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) und l)
- Nachbarstellen `SPEC-137` Nr. 8, `SPEC-138` Nr. 3 und 7, `SPEC-220` Nr. 1 bis 10, `SPEC-279` Nr. 1,
  `SPEC-299` Nr. 2, `SPEC-365` Nr. 3, `SPEC-366` Nr. 10, `SPEC-450` Nr. 2 c), 3, 5, 10, `SPEC-452` Nr. 2 c) und e)
- Hauptcode `open-iam-connector-keycloak` (`KeycloakTarget`, `Grants`), `open-iam-provisioning`
  (`OrderProcessor`), `ObjectMapping` in `open-iam-api`; Tests `StandardRolleAusserhalbPositivlisteTest`,
  `KeycloakTargetVergleichTest`, `KeycloakTargetTest`
- Gepinntes Image `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e…` ohne Netz gelesen: Klassen aus
  `keycloak-model-jpa`, `keycloak-server-spi-private`, `keycloak-services` mit `javap`
- Roadmap (Wellentabelle, Drift-Log 2026-12-03 und 2026-12-04), slice-247, slice-250, slice-510, slice-517
- `AGENTS.md` (Hard Rules, §3.4 Decken-Regel), keine ADR (der Plan nennt für die Entscheidungen keine)

---

## Findings

Form nach §Output-Schema des Skills, je Finding als Liste (die Tabelle der Vorlage hielte die Zeilengrenze nicht).
Kein Finding blockiert den Start des Implementers. F-1 und F-3 gehören in diesen Slice (Zustandsraum und
Satztabelle vor dem ersten Fall); F-4 ist vor der Closure aufzulösen; F-2 geht an den Architect.

**F-1 · MEDIUM · Nr. 5: Auflösen über die zuweisbaren Rollen ohne Fall**

- quelle: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (Zuordnung außerhalb der Positivliste);
  Skill „Tragende Stelle ohne Fall“
- pfad: Plan slice-440 §3, Nr. 5 · „ein Fall belegt, dass eine fremde Rolle in anderer Schreibweise weder als
  gehalten zählt noch entzogen wird“
- befund: `SPEC-220` Nr. 6 b) erklärt den genauen Vergleich auch „beim Auflösen einer Rolle aus den Zuordnungen und
  den zuweisbaren Rollen“, die Fälle-Spalte nennt allein den Lese- und Entzugsweg. Heute bildet `Grants.rolesWrite`
  die zuweisbaren Rollen mit `associateBy { … lowercase() }`; führt das Ziel `Viewer` und `viewer`, ordnet der
  Connector bei verlangtem `viewer` die zuletzt gelieferte zu, und der Connector prüft die Positivliste beim
  Zuordnen nicht selbst (KDoc `KeycloakTarget`: „Eine verlangte Zuordnung außerhalb der Positivliste ordnet er
  zu“). Ändert der Implementer nur `UserGrants.key`, wird kein geplanter Fall und auch die geplante Mutation
  „Vergleich ohne Unterscheidung“ nicht rot, und eine Rolle außerhalb der Positivliste bleibt zuordenbar.
- verifizierbar: ja — Mutation von `rolesWrite` auf Kleinschreibung im Wegwerfbaum, Fall mit zwei zuweisbaren
  Rollen gleichen Namens in anderer Schreibweise
- klasse: Sicherheitszweig einer Festlegung ohne Fall

**F-2 · MEDIUM · Standard-Rolle ohne Groß-/Kleinschreibung verdeckt eine fremde Rolle**

- quelle: [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Absatz „Sicht“
- pfad: `spec/specification.md` · „der Connector ohne Groß-/Kleinschreibung allein den Benutzernamen (Nr. 3), den
  Realm `master` (Nr. 1 a)), die Standard-Rolle (a))“
- befund: Keycloak 26.8.2 benennt die Standard-Rolle `"default-roles-" + realm.toLowerCase()` (`RealmManager`) und
  sucht Rollen mit `role.name = :name` (`RoleEntity`; die Testinstanz läuft mit `start-dev` auf H2, das die
  Schreibweise unterscheidet); eine eigene Realm-Rolle `Default-Roles-<realm>` ist damit eine andere Rolle. Der
  Vergleich ohne Schreibweise liefert sie weder in `readState` noch in `listAccounts` und meldet sie nicht, obwohl
  das Lastenheft allein die Standard-Rolle ausnimmt und Realm-Rollen außerhalb der Positivliste sichtbar zusagt.
  Nicht durch diesen Diff eingeführt (stand in 6 a)), aber in 6 b) neu als Ausnahme aufgezählt; blockiert
  slice-440 nicht.
- verifizierbar: ja — Fall mit Realm-Rolle `Default-Roles-<realm>` an einem verwalteten Benutzer, Erwartung in
  `assignments` von `readState`
- klasse: Ausnahme weiter als der Name, den das Ziel bildet

**F-3 · MEDIUM · Zweite Abwehr in 1 b) erkennt nur das fehlende Feld, nicht `NONE`**

- quelle: [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) („vor dem
  Schreiben abgewiesen“), `SPEC-365` Nr. 3 (Keycloak: keine benannte Ausnahme); Skill „Wächter-Rand“
- pfad: `spec/specification.md` · „Eine Abbildung ohne Feld `ownershipMarker` weist `checkMapping` ab“
- befund: Nach `SPEC-452` Nr. 2 c) ist `ownershipMarker` ein Feldname oder `NONE`; auch `NONE` ist eine Abbildung
  ohne Kennzeichen, für Keycloak `CONNECTOR_CONFIGURATION_INVALID`. 1 b) und `KeycloakTarget.markerField` erkennen
  nur `null`; mit `NONE` legt `apply` den Benutzer an und schreibt ein Attribut `NONE`. Da `checkMapping` im Code
  noch fehlt (Träger slice-247), ist der Connector heute die einzige Abwehr: Die Anlage geschieht, und erst das
  Lesen danach geht nach `SPEC-365` Nr. 3 c) in Quarantäne. Zustandsraum Nr. 3 kennt nur „vorhanden · fehlt“.
- verifizierbar: ja — Fall `apply` mit `ownershipMarker = "NONE"` und Anlage, Erwartung kein schreibender Aufruf
- klasse: Wächter erkennt nur eine Form des Gegenstands

**F-4 · MEDIUM · Träger genannt, Gegenstand dort nicht geführt (Nr. 3, 4, 6, 9)**

- quelle: Plan slice-440 §2 (DoD „benannte Grenze mit Träger“), `AGENTS.md` §3.7 Zustandsfelder; Skill
  „Vollständige Zuordnung“
- pfad: Plan slice-440 §3, Nr. 9 · „Träger: die Zeile `wave-006-adapter`, die `TGT-CT-12` Fall 1 mit Stammdatum
  trägt“
- befund: Die Zeile `wave-006-adapter` der Wellentabelle nennt allein `slice-006` und `slice-132` und kein
  `TGT-CT-12`; nur das Drift-Log 2026-12-03 sagt das. Ebenso stehen die Träger der Nr. 6 („`wave-005-iam` und
  `wave-006-adapter` tragen die Angleichung“) allein im Drift-Log. slice-247 nennt `checkMapping` und `TGT-CT-08`
  allgemein, aber weder Realm `master` noch fehlendes Kennzeichen (Nr. 3, 4); slice-510 nennt weder `listAccounts`
  noch `SPEC-220` (Nr. 4; slice-517 weist ihm `listAccounts` zu). „Der Planner zieht sie nach“ steht in keiner
  Zeile der Datei-Tabelle in §3: Roadmap, slice-247 und slice-510 ändert kein geplanter Schritt.
- verifizierbar: nein — kein Gate liest Träger gegen den Inhalt des Trägers; Review und Closure
- klasse: Träger genannt, Gegenstand dort nicht geführt

**F-5 · LOW · „Vertrag“ in `SPEC-104` gegen „Use-Case-Verträge“ in `SPEC-279` Nr. 1**

- quelle: Maintainability (Wortlaut ohne Wirkung auf das Verhalten)
- pfad: `spec/specification.md` · „Ein Vertrag ist dabei jedes öffentliche Interface von
  `open-iam-api`, das kein Port nach SPEC-279 Nr. 1 ist“
- befund: `SPEC-279` Nr. 1 zählt „die Use-Case-Verträge von `open-iam-api`, darunter `ProvisioningOrderPort`“ offen
  zu den Driving Ports; welche öffentlichen Interfaces von `open-iam-api` danach Port und welche Vertrag sind, lässt
  sich aus Nr. 1 nicht entscheiden. Ohne Wirkung auf den geplanten Fall, der jedes öffentliche Interface prüft.
- verifizierbar: nein
- klasse: Begriff an zwei Stellen mit verschiedener Reichweite

**F-6 · LOW · `SPEC-441` Nr. 10 c) nennt nicht die Stelle der Fälle von `SourcePort`**

- quelle: Maintainability; Skill „Vollständige Zuordnung“
- pfad: `spec/specification.md` · „Die Fälle des Ports (SPEC-078, Nr. 9,“
- befund: Nr. 9 sind die Fixtures der Persistenz-Ports in `blf-api`, `SPEC-102` die Szenarien weiterer
  Kompositionen; die Vertragsfälle der Ports in `open-iam-api` legt `SPEC-299` Nr. 2 fest, das c) nach der
  Erweiterung auf `SourcePort` nicht nennt.
- verifizierbar: nein
- klasse: Rangzeiger nach Erweiterung des Geltungsbereichs nicht nachgezogen

**F-7 · INFO · Nr. 5 hängt an der Sortierung der Keycloak-Datenbank (an den Architect)**

- quelle: `SPEC-220` Nr. 1 („vorausgesetztes Verhalten des Ziels“)
- pfad: `spec/specification.md` · „gelten genau, mit Groß-/Kleinschreibung“
- befund: Keycloak 26.8.2 vergleicht Rollennamen (`getRealmRoleByName`, `getClientRoleByName`), `clientId` und
  Gruppenpfade (`KeycloakModelUtils`, kein `equalsIgnoreCase`) mit `=` bzw. `equals`; die Schreibweise entscheidet
  damit die Datenbank. Bei einer Sortierung ohne Groß-/Kleinschreibung führt das Ziel nur eine Schreibweise, und der
  genaue Vergleich scheitert geschlossen (`TARGET_DEFINITION_MISSING`, gehaltene Rolle als Fremdbestand gemeldet,
  nicht entzogen); die Aussage „schlimmstenfalls `TARGET_DEFINITION_MISSING`“ hält. 6 b) nennt die Abhängigkeit
  nicht als vorausgesetztes Verhalten.
- verifizierbar: nein
- klasse: vorausgesetztes Verhalten des Ziels nicht benannt

## Negativbefunde

- **Nr. 1 gegen [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative und
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d):** geprüft, ohne Befund. `SPEC-450` Nr. 5 sagt
  „nie als `failure`“; `OrderProcessor` geht bei `matches.size > 1` schon heute nach `QUARANTINED` mit
  `MATCH_AMBIGUOUS`, also ohne Anlage und Änderung. Das vollständige Lesen jedes Treffers bleibt in der geschlossenen
  Menge von `SPEC-220` Nr. 2 ([LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
  l): keine weitere Operation).
- **Nr. 2 gegen `SPEC-137` Nr. 8 und `SPEC-450` Nr. 2 c):** geprüft, ohne Befund. Auftrag `PRIVILEGE_EXCEEDED` vor dem
  Aufruf, Connector `MAPPING_VIOLATION` in beiden Zweigen; `StandardRolleAusserhalbPositivlisteTest` liegt vor.
- **Nr. 3 und Nr. 4 gegen [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a) und
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i):** geprüft, ohne Befund außer
  F-3. Präzisierung, keine Erweiterung: Das Lastenheft nennt Vorlegen und Freigeben, die Laufzeitabweisung weist
  zusätzlich vor dem Schreiben ab. Mit `SPEC-220` Nr. 9 c) verträglich (keine Verbindung, kein Selbsttest).
- **Nr. 5 gegen Keycloak:** geprüft gegen das gepinnte Image, Ergebnis in F-1, F-2, F-7. `clientId` (`clientUuid`)
  und Gruppenpfad (`groupId`) vergleicht der Connector schon genau; Benutzername und Präfix `service-account-`
  schreibt Keycloak klein, dort ist der Vergleich ohne Schreibweise folgenlos. `SPEC-452` Nr. 2 e) verweist über
  `SPEC-138` Nr. 7 auf 6 b), kein Widerspruch.
- **Nr. 6 gegen [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität):** geprüft, ohne Befund außer
  F-4. Der Katalog bleibt `TGT-CT-01` bis `TGT-CT-15`, keine Verengung; die fehlenden Fälle sind benannt.
- **Nr. 7 und Nr. 8:** geprüft, ohne Befund außer F-5 und F-6. `SPEC-366` Nr. 10 nennt die drei Teile und verweist auf
  `SPEC-441` Nr. 10; `SPEC-279` Nr. 1 kennt Teile eines Ports.
- **Nr. 9 gegen `SPEC-450` Nr. 10 (`TGT-CT-12`):** geprüft, ohne Befund außer F-4. Die Tabelle sagt schon, dass
  `keycloak` mit `emailVerified` ein freischaltbares Feld führt.
- **Lesarten:** geprüft, ohne Befund. Keine Wahl liest einen Satz des Lastenhefts aus; jede legt ein technisches Wie
  fest, zu dem das Lastenheft schweigt, oder ordnet Stellen der Spezifikation einander zu. Eine Frage an den Operator
  entsteht nicht.
- **Decken-Regel und Historie (`spec/specification.md`):** geprüft, ohne Befund. Der Diff nennt weder ADR noch Slice,
  Welle oder Commit; die Historie-Zeile nennt jede geänderte Stelle (`SPEC-220` Nr. 1 a), b), 4, 6 a), 6 b),
  `SPEC-138` Nr. 7, `SPEC-441` Nr. 10, `SPEC-104`).
- **Neue Widersprüche in der Spezifikation:** geprüft, ohne Befund außer F-2, F-5, F-6. `SPEC-220` Nr. 4 gegen
  `SPEC-138` Nr. 3 und `SPEC-450` Nr. 5 und 7, Nr. 6 a) gegen Nr. 5 b) und Nr. 10 c) stimmen überein.
- **Liste der Änderungen für den Implementer (§3):** geprüft, ohne Befund außer F-1, F-3, F-4. `KeycloakTarget.find`
  (Nr. 1), `Grants` (Nr. 5), Tags der fünf Testdateien, `KeycloakIntegrationTest`, `ContractGateTest`,
  `JavaCallersTest`, Matrix und Stempel stehen in der Tabelle; das Risiko zu Nr. 8 nennt `make port-signaturen-check`.

## Summary

Verdikt: **freigegeben für den Implementer, keine blockierenden Befunde.** Keine Entscheidung verengt oder erweitert
das Lastenheft 0.105.1, die Decken-Regel ist eingehalten, jede neue Festlegung hat einen Fall oder einen benannten
Träger. Nr. 5 trifft das Verhalten von Keycloak 26.8.2 und schließt eine heute bestehende Lücke beim Zuordnen; deren
Zweig braucht einen eigenen Fall (F-1). F-3 erweitert den Zustandsraum der Nr. 3 um `NONE`. F-4 ist vor der Closure
aufzulösen, F-2 geht an den Architect (Entscheidung in diesem Slice oder Folge-Slice).

## Nachschau

**Gegenstand:** `git diff 863e8d4f3..HEAD`, Commits `c8a28a6a5` (Spezifikation) und `10ba719ce` (Plan, Roadmap,
slice-247, slice-510). Einzige Nachschau zu diesem Report; geprüft gegen dieselben Quellen wie oben und erneut gegen
die Klassen des gepinnten Images Keycloak 26.8.2 (`RealmManager`: `"default-roles-" + realm.toLowerCase()`).

**Ausgang je Finding:**

- **F-1: geschlossen.** Liste Punkt 8: zuweisbar `Viewer` und `viewer` in beiden Reihenfolgen, dazu allein
  `Viewer`. Die Mutation `rolesWrite` auf Kleinschreibung wird rot: In einer Reihenfolge behält `associateBy`
  `Viewer`, und allein `Viewer` wird zugeordnet statt `TARGET_DEFINITION_MISSING`.
- **F-2: geschlossen.** `SPEC-220` Nr. 6 a) nennt den genauen Namen in Kleinschreibung des Realms und
  `Default-Roles-kunden` als Fremdbestand; das entspricht
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) „Sicht“ (allein „die
  Standard-Rolle des Realms“ ausgenommen). Punkt 3 hält beide Hälften; die Mutation `equals(ignoreCase = true)`
  macht die erste rot, ein Weglassen von `lowercase()` die zweite (`Kunden`).
- **F-3: geschlossen.** `SPEC-220` Nr. 1 b) nennt `fehlt oder NONE`; Punkt 5 mit eigener Mutation; slice-247 nennt
  `NONE` für `checkMapping`. Mit
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) („vor dem Schreiben
  abgewiesen“) verträglich.
- **F-4: geschlossen.** Zeile `wave-006-adapter` der Wellentabelle nennt `TGT-CT-12` Fall 1 und 2 und die fehlenden
  Vertragsfälle; slice-247 (DoD und §3) nennt Realm `master`, fehlendes oder `NONE`-Kennzeichen und Standard-Rolle;
  slice-510 (§3) nennt `listAccounts` mit Realm `master`; die Datei-Tabelle von slice-440 führt alle drei.
- **F-5: geschlossen.** `SPEC-104` sagt, die Regel gilt für Port und Vertrag gleich; die offene Aufzählung in
  `SPEC-279` Nr. 1 wirkt nicht mehr.
- **F-6: geschlossen.** `SPEC-441` Nr. 10 c) nennt `SPEC-299` Nr. 2 für Ports in `open-iam-api`.
- **F-7: geschlossen.** `SPEC-220` Nr. 6 b) nennt den genauen Vergleich als vorausgesetztes Verhalten und den
  Ausgang bei einer Datenbank ohne Unterscheidung. Der Ausgang `TARGET_DEFINITION_MISSING` ist dauerhaft wie
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) („im Ziel nicht vorhandene Rolle“); das
  Melden ohne Entzug folgt „Boundary (Fremdbestand)“.

**Neue Befunde:**

**N-1 · LOW · Liste ohne Fall für die Schreibweise der `clientId`**

- quelle: Plan slice-440 §2 (Zustandsraum Nr. 5 „je Rolle, Client, Gruppenpfad“); Skill „Vollständige Zuordnung“
- pfad: Plan slice-440 §3, Liste Punkt 7 · „Der Fall „Rollennamen gelten ohne Groß-Kleinschreibung“ kehrt sich um“
- befund: Die zwölf Punkte nennen Fälle allein für Rollennamen. Für den Gruppenpfad besteht
  `der Gruppenpfad gilt genau, …` (`KeycloakTargetKindsTest`), dessen Tag auf `SPEC-220` Nr. 6 b) die Liste nicht
  nennt; für eine `clientId`, die sich allein in der Schreibweise unterscheidet, nennt sie keinen Fall. Der Code
  vergleicht beides schon genau, ohne Wirkung auf das Verhalten.
- verifizierbar: ja — `make spec-abdeckung` zeigt die Stelle `SPEC-220` Nr. 6 b) mit ihren Fällen
- klasse: Zustandsraum einer Festlegung nicht je Gegenstand belegt

**N-2 · INFO · Kleinschreibung des Realms hängt an der Sprachumgebung von Keycloak**

- quelle: `SPEC-220` Nr. 1 (vorausgesetztes Verhalten des Ziels)
- pfad: `spec/specification.md` · „`scope` in Kleinschreibung ist (Realm `Kunden`: `default-roles-kunden`)“
- befund: Keycloak bildet den Namen mit `String.toLowerCase()` ohne Angabe der Sprachumgebung, der Connector nach
  Plan mit `lowercase()` (sprachneutral). Unter einer Sprachumgebung wie Türkisch weichen beide bei `I` ab; dann
  liefert der Connector die Standard-Rolle als Fremdbestand. Kein Schutzverlust (sichtbar, nicht verdeckt).
- verifizierbar: nein
- klasse: vorausgesetztes Verhalten des Ziels nicht vollständig benannt

**Weitere Prüfungen, ohne Befund:**

- **Wortlaut gegen Lastenheft:** `SPEC-220` Nr. 6 a) und b) und Nr. 1 b) gegen
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) (Sicht, Positivliste darf die
  Standard-Rolle nicht nennen), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), e), k) und
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i): keine Verengung, keine
  Erweiterung.
- **Neue Widersprüche:** `SPEC-220` Nr. 10 c) („Ausgenommen ist die Standard-Rolle (Nr. 6 a))“), Nr. 9 c), `SPEC-365`
  Nr. 3 (Keycloak ohne Ausnahme) und `SPEC-452` Nr. 2 c) stimmen mit dem neuen Wortlaut überein.
- **Decken-Regel und Historie:** Der Spec-Diff nennt weder ADR noch Slice, Welle oder Commit; die neue Historie-Zeile
  nennt jede geänderte Stelle und die betroffenen Anforderungen.
- **Liste für den Implementer:** zwölf Punkte, je Entscheidung mindestens einer. Die Mutationen der Punkte 1 bis 8
  treffen genau die Stelle, die der Fall hält (Punkt 6: ohne Abweisung holt `readState` ein Token, der Fall erwartet
  keines; Punkt 9: `ContractGateTest` vergleicht den Katalog). Punkte 10 und 12 ändern allein Tags, Punkt 11 bringt
  eigene Gegenproben; dafür ist keine Mutation nötig.
- **Roadmap:** Die neue Zelle nennt Umfang, keine Chronik; die Drift-Log-Zeile ist eine Umplanung von Trägern.

**Verdikt der Nachschau:** F-1 bis F-7 geschlossen. Kein offener HIGH- oder MEDIUM-Befund, nichts blockiert. N-1 und
N-2 bleiben im Bericht; N-1 kann der Implementer mit den Tags in diesem Slice schließen. Nach dieser Nachschau wird
nichts mehr korrigiert.

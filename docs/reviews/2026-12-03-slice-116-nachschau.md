# Review-Report: slice-116, Nachschau — 2026-12-03

**Review-Art:** Code, Nachschau zum Bericht [`2026-12-03-slice-116.md`](2026-12-03-slice-116.md) und zur
[Verifikation](2026-12-03-slice-116-verifikation.md) — gegen Plan, Spezifikation, Entscheidungen und Hard Rules. Geprüft
ist allein die Behebung von F-1 bis F-5 und F-7 (dazu V-1 und V-2); die DoD ist nicht geprüft (Verifikation), und es ist
kein neuer voller Review.

**Vorbehalt:** Reviewer hat nicht gebaut. slice-116 hat der Bauer (open-iam-w3) gebaut; die Spec-Commits `a69221c`,
`ce03426`, `679af90`, `267ff9e`, `50d5ade`, `442485b`, `4a689c5` hat ein zweiter Leser gelesen und sind nicht
Gegenstand. Keine Einschätzung des Bauers ist ungeprüft übernommen: Von den Zeilen der Tabelle in §3 habe ich 13
nachgefahren; alle Zahlen stimmen; dazu 13 eigene Mutationen und vier Proben. `make gates` und die drei Durchstiche habe
ich nicht gefahren (kein Docker; sie hält die Verifikation,
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)).

**Gegenstand:** Commits `0337e17` (Fälle F-3/F-4/F-7), `129d5f6` (§1), `e9d2500` (Code F-1/F-2), `99e8b34` (Plan §3),
`0c804ac` (Stempel), `f440884` (Stand der Tabelle); Stand `f440884` auf `origin/main`, Arbeitsbaum `open-iam-rv116b`,
detached, geändert ist allein dieser Bericht.

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:** Slice-Plan slice-116 (§1 bis §6); beide Berichte oben;
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p); `SPEC-450` Nr. 2 h) und Nr. 5; `SPEC-137` Nr. 11 c)
(3); `SPEC-138` Nr. 7; `SPEC-139`; AGENTS.md §3 und §4.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 1 | 4 | 0 | 1 |

## Stand der behobenen Findings

| Finding | Urteil | Beleg |
|---|---|---|
| F-1 gleichnamige Zuordnungen | **behoben** | P-A bis P-D, Mutationen, Gleichheit an einer Stelle; Rest N-2 |
| F-2 vierte Art von Entzug | **zur Hälfte behoben**: `outstanding` ja, `pending` und `goal` nicht | N-4 |
| F-3 Client-Rolle, Schreibweise | **behoben** (Y-8, Y-9 rot); der Rest sitzt bei `ASSIGN` | N-2 |
| F-4 Erschöpfung | **Fall behoben**, Spec-Lücke bleibt offen und ohne Träger | N-3 |
| F-5, V-2 Plan §1 | **behoben** (`129d5f6`: `null` verhält sich wie bisher, die leere Liste schaltet die Wertung ein) | gelesen |
| F-7 drei Stellen ohne Fall | **behoben** (Y-10, Y-12a rot); Zahl M-1 stimmt jetzt (14) | Anlage |
| F-6, F-8 | INFO bleibt INFO; Typ von `old`/`new` siehe N-5 | — |

## Findings

### N-1. HIGH — Test-KDoc beschreibt die verworfene Alternative im Konjunktiv

- `kategorie`: HIGH (Kommentar trägt keine der Kommentar-Klassen; AGENTS.md §3.7, Skill „Kommentar trägt keine der
  Kommentar-Klassen“)
- `pfad`: `RejectedRevocationsTest.kt` Z. 117 f. · „`RECONCILING` im Fenster nach SPEC-138 Nr. 5 (`visibilityWait`):
  `RETRYABLE` riefe im nächsten Lauf sofort wieder `apply` und ginge über das Fenster hinweg.“
- `befund`: Der erste Halbsatz sagt, was da ist (Indikativ, Rang-Zeiger). Der zweite beschreibt, was bei der verworfenen
  Wahl `RETRYABLE` geschähe („riefe“, „ginge“) — die Abwägung des Bauers, die §3 des Plans trägt („Zustand im Fenster“,
  dort am richtigen Ort). Es ist die Form, die AGENTS.md §3.7 als *Falsch* nennt („Konjunktiv über die verworfene
  Alternative“); sie ist weder Zusage noch Kopplung noch Abgrenzung noch Grenze. Die übrigen neuen Kommentare der Diff
  habe ich auf „wäre/würde/bliebe/riefe/sonst/früher“ durchsucht: Der Satz „sonst bliebe ein abgewiesener Entzug
  ‚ausstehend‘“ in `KeycloakTargetRejectedTest` nennt die Folge beim Bruch einer Kopplung (Probe Mb: rot) und ist
  zulässig.
- `verifizierbar`: ja (Lesen)
- `klasse`: Abwägung im Kommentar

### N-2. MEDIUM — `ASSIGN` einer Client-Rolle verliert den Client ohne roten Fall

- `kategorie`: MEDIUM (Tragende Stelle ohne Fall)
- `quelle`: `SPEC-450` Nr. 5 („bei `ASSIGN` und `REVOKE` ist `grant` Pflicht“, bei einer Client-Rolle der `qualifier`
  der Client); Plan §3 G-5
- `pfad`: `Grants.kt` · `assigns.filter { blocked == null }.map { Difference(DifferenceKind.ASSIGN, it.name, it) }`
- `befund`: Mutation Mc (`it.copy(qualifier = null)`, die Client-Rolle verliert ihren Client in `ASSIGN`) bleibt grün
  (Exit 0, 90 Fälle). Der Fall `führt das Lesen bei ASSIGN und REVOKE den grant` prüft `ASSIGN` allein mit einer
  Realm-Rolle; G-5 entfernt `grant` ganz. Szenario: `ASSIGN ops` für `app` und für `other` sind nicht zu trennen; für
  die Wertung der Entzüge ohne Wirkung (`ASSIGN` ist kein Entzug), für den öffentlichen Vertrag der Port-Daten mit
  Wirkung.
- `verifizierbar`: ja (Mc)
- `klasse`: Weitergabe ohne Fall an der Randform

### N-3. MEDIUM — Erschöpfung und `VERIFICATION_MISMATCH` sind benannt, aber ohne Träger

- `kategorie`: MEDIUM (Spec-Lücke; Frage (6); bleibt MEDIUM wie F-4, nicht herabgestuft)
- `quelle`: `SPEC-137` Nr. 11 c) (1) und (3); `SPEC-138` Nr. 5; `SPEC-139`; Plan §3 („Lücke der Spezifikation (F-4)“),
  §6
- `pfad`: Plan §3 „Entscheidung beim Architect“; §6 führt sie nicht; kein Slice in `open/` nennt sie (gesucht in `open/`
  nach `RETRIES_EXHAUSTED`, `rejectedRevocations`: nur `slice-108`, dort ohne diesen Gegenstand)
- `befund`: Der Bauer hat die Lücke ehrlich in §3 benannt und der Fall hält den heutigen Wortlaut (`QUARANTINED`,
  `RETRIES_EXHAUSTED`, acht Versuche; der Grund der Abweisung geht verloren; mit Fenster nennt die Spezifikation
  `VERIFICATION_MISMATCH`, der Code `RETRIES_EXHAUSTED`). Die Entscheidung hat aber keinen Träger: §6 trägt die letzte
  Zeile der DoD („Jedes Risiko aus §6 trägt einen Ausgang“) nicht für Punkte aus §3; bei der Closure fiele sie weg. Die
  DoD sagt dazu nichts zu, was der Plan als „benannt“ führt (Abgleich aller DoD-Zeilen mit „Ausdrücklich NICHT“, §3 und
  §6: kein Treffer).
- `verifizierbar`: ja
- `klasse`: benannte Lücke ohne Ausgang
- Empfehlung an den Architect: Ein Satz in `SPEC-137` Nr. 11 c) (3) legt den `reasonCode` bei erschöpften Versuchen mit
  Abweisung in der Liste fest (auch mit Fenster); bis dahin trägt die Lücke ein Eintrag in §6 oder ein Slice in `open/`.

### N-4. MEDIUM — `pending` und `goal` zählen `ATTRIBUTE` nicht; `outstanding` schon (Spec-Urteil zu Frage 2)

- `kategorie`: MEDIUM (Wächter-Rand, latent: `TargetObject` trägt in `open-iam-api` kein Feld `attributes`, und kein
  Ziel liefert `ATTRIBUTE`)
- `quelle`: `SPEC-137` Nr. 11 („jede Stelle, die von einem Entzug in einem Ziel spricht, meint diese vier“), Nr. 11 a)
  (`attributes` nennt allein die Felder nach f)), Nr. 11 c) (3)
- `pfad`: `Revocations.kt` · `pending` (`it.kind == REVOKE || goal.state != …`), `goal` (ohne `attributes`);
  `OrderProcessor.kt` Z. 185 f., 205
- `befund`: **Urteil: keine zulässige Randform, sondern eine Lücke gegen Nr. 11, die heute nichts trifft.** Die
  Spezifikation kennt für „Entzug steht aus“ keine zwei Maße. `outstanding` und `pending` bilden jetzt zwei: Bekäme ein
  Ziel ein freigeschaltetes Feld, lehnte `pending` den Entzug eines Werts als „steht nicht aus“ ab. Folge: Ist zugleich
  ein anderer Teil abgewiesen, endet der Auftrag vor `apply` (Z. 186) ohne ihn zu senden, und endet er nach einem
  dauerhaften Fehler von `apply` ohne das Lesen (`revoking` falsch). `Revocations.goal` nennt `attributes` ohnehin
  nicht. Der Bauer führt die Grenze in §3 („bleibt unverändert“), aber ohne Träger; die KDoc von `goal` nennt „ein Feld,
  das `TargetObject` dazubekommt, fehlt in ihr“, die von `pending` nicht.
- `verifizierbar`: ja (Lesen; kein Fall, solange das Feld fehlt)
- `klasse`: Entzug allgemein zugesagt, an engerer Form erkannt
- Empfehlung: `pending` und `goal` tragen `ATTRIBUTE` mit derselben Regel wie `outstanding` (eine Funktion), sobald
  `TargetObject.attributes` kommt; bis dahin die Kopplung in der KDoc von `pending` und als Träger bei der Aufnahme von
  `attributes` in `open-iam-api` (Roadmap, `wave-006-adapter`) nennen.

### N-5. MEDIUM — Typ von `old` und `new` legt allein der Code fest (Spec-Urteil zu Frage 4)

- `kategorie`: MEDIUM (Handlung ohne Port-Signatur: Zwei Lesarten ohne Schutzwirkung)
- `quelle`: `SPEC-450` Nr. 2 Typen und h) (`old?`, `new?` ohne Typ); `SPEC-079`
- `pfad`: `Provisioning.kt` · `data class Difference(…, val old: List<TypedValue>? = null, val new: List<TypedValue>? =
  null)`
- `befund`: **Urteil: `List<TypedValue>?` ist die einzige Wahl, die „mehrwertig“ trägt** (`TypedValue` ist eine
  geschlossene Menge `Text`, `Bool`, `Integer` ohne Listenart; `ObservedObject.attributes` ist `Map<name, TypedValue>`),
  und die Auswertung dazu (`it !in new.orEmpty()`, `null` und leer gleich) ist eindeutig. Aber die Spezifikation sagt es
  nicht: Ein Connector könnte `new` als vollständigen Sollwert oder als Zugang lesen, `old` einwertig oder als Liste
  füllen. Zwölf Connectoren in `wave-006-adapter` bauen gegen den Typ. Binär ist die Änderung von `Difference`,
  `RejectedRevocation` und `ProvisioningResult` inkompatibel (Konstruktor, `copy`); `SPEC-079` sagt dazu: Erstversionen
  haben keine Referenzversion, ein Gate dafür führt dieses Repo nicht (`harness/README.md`, „Nicht behauptet“) — kein
  Befund.
- `verifizierbar`: nein
- `klasse`: Port-Typ ohne Spezifikation
- Empfehlung an den Architect: den Typ im Block „Typen“ von `SPEC-450` festlegen (Liste, `new` ist der vollständige
  Sollwert, `null` gleich leer); die Auswertung braucht danach keine Änderung.

### N-6. INFO — Rest der Probe zu Frage (1), sechs Hinweise

- **Gleichheit** steht an einer Stelle: `Revocations.outstanding`; der Connector vergleicht nichts. Doppelt ist allein
  das *Bilden* der `Difference` je Entzug (`GrantPlan.differences` Z. 47 und `revoked` Z. 103 in `Grants.kt`), je aus
  `Held.grant`; der Fall `nennen apply und das Lesen jeden Entzug unter demselben Namen` hält beide gleich (Mb, Y-9
  rot).
- **Rand von Mf:** Die Bedingung `it.grant == difference.grant` ist streng; ein abgewiesener `REVOKE` *ohne* `grant`
  (Vertragsbruch, `KeycloakTarget` liefert dann `null`) weist heute keinen ab. Als Wildcard (`it.grant == null ||`)
  bliebe er grün (Mf). Kein Fall hält die sichere Richtung; Wirkung nur bei einem Ziel, das die Spezifikation bricht.
- **Tote Bedingung:** `difference.new == null ||` in `revokes` ist überflüssig (`new.orEmpty()` ist bei `null` leer, und
  `it !in leer` gilt); G-13 („ohne `new`: nicht alle Werte“) ist deshalb keine Mutation dieser Zeile, die rot werden
  könnte. Das Verhalten ist durch den Fall `ohne new fallen alle Werte weg` gedeckt.
- **Groß-/Kleinschreibung:** `outstanding` vergleicht `TargetGrant` und `old`/`new` genau. Für Zuordnungen ist das
  stimmig (`apply` und `readState` ziehen Name und Schreibweise aus demselben Lesen, Probe `Ops`/`/Team/A` rot unter Mb
  und Mm). Für Werte aus `old`/`new` gilt `SPEC-138` Nr. 7 („soweit der Standard der Familie es vorsieht“) im Framework
  nicht: Ein Ziel mit `caseIgnoreMatch`, das `old=[A]`, `new=[a, c]` meldet, zählt als Entzug und hält den Auftrag
  offen. Der KDoc-Satz „in der Schreibweise des Ziels“ im Fall `nennen apply und das Lesen …` unterscheidet nicht:
  Positivliste und Ziel tragen dort dieselbe Schreibweise.
- **Zeitform:** „kein Ziel im Repo liefert heute `ATTRIBUTE`“ (KDoc `RejectedRevocationsTest`): ein Stand, kein Zustand;
  als Grenze zulässig, aber „heute“ altert.
- **Plan §3 trägt zwei Fassungen:** „Plan der Umsetzung“ (Vergleich nach `kind` und `name`, `RejectedRevocation` ohne
  `grant`) und „Fortschreibung“ (mit `grant`); die Fortschreibung ist beschriftet und gilt. Beim Schreiben der
  Closure-Notiz kürzen, sonst liest ein Lauf beide mit.
- **F-6 (Zustand im Fenster):** Der Code wählt `RECONCILING`, `CONNECTOR_RETRYABLE` als Klasse ohne gespeichertes Feld;
  die Spezifikation sagt „RETRYABLE als Versuch mit dem Code `CONNECTOR_RETRYABLE`, also als vorübergehender Fehler“.
  Die zwei Lesarten bleiben dem Architect.

## Antwort auf die Schwerpunkte

| Nr. | Punkt | Urteil |
|---|---|---|
| 1 | F-1, jede Weitergabe von `grant` | Hält: `readState` (`ASSIGN`, `REVOKE`), `Write.revokes`, `Collected.rejected` (nach `Difference.grant`), Ergebnis von `apply`, `settleFailed` → `readBeforeEnd` → `afterRead` → `Revocations.outstanding`; je eine rote Mutation (G-3 bis G-7, Ma, Mb, Md), außer `ASSIGN` einer Client-Rolle (N-2) |
| 1 | `REVOKE` ohne `grant` | Die ganze Liste ist `null` (G-8 rot), nicht allein der Eintrag |
| 1 | P-3 und eigene Proben | P-A bis P-D unten: Der Auftrag endet nie mit `INSUFFICIENT_RIGHTS`, solange ein nicht abgewiesener Entzug steht |
| 1 | Gruppe, anderer Client, Schreibweise | Gruppe nach Pfad (Mm rot), Client im `qualifier` (Me, Ma rot), Schreibweise des Ziels (Mb rot) |
| 2 | F-2, `outstanding` | Hält: Wert aus `old` fehlt in `new`, ohne `new` alle, Hinzufügen kein Entzug, Wegfall mit Zugang Entzug (G-9 bis G-12, Mi, Mi2 rot) |
| 2 | `pending`, `goal` | Lücke gegen Nr. 11, latent (N-4) |
| 3 | F-3, F-4, F-7, Zahlen | Alle nachgefahrenen Zahlen der Tabelle stimmen (Anlage) |
| 4 | Typ `List<TypedValue>?` | Zulässig, aber allein im Code festgelegt (N-5) |
| 5 | Hard Rules | Kein `@Suppress`/`noqa`/`nolint`; `make solid-check` 0 FAIL, keine neue Ausnahme (`ausnahmen.txt` unverändert); `stempel-check` grün, `make test` 28 von 30 übernommen, die Stichprobe (`blf-model-jdk25`, `connector-keycloak-jdk21`) PASS mit dem Hash des Stempels; Commit-Messages mit allein einer `LH-`-Kennung; Kommentare: N-1; DoD gegen „benannt statt gebaut“: kein Treffer |
| 6 | Offene Lücken | Alle sechs in §3 benannt; die DoD sagt keine davon zu; Träger fehlt für Erschöpfung und `VERIFICATION_MISMATCH` (N-3), für `ATTRIBUTE` in `pending` (N-4) |

**Frage 6 im Einzelnen:** Starvation und `VERIFICATION_MISMATCH` im Fenster: §3 („Lücke der Spezifikation (F-4)“), Fall
`läuft der Auftrag bis zur Erschöpfung der Versuche`, E-1/E-2 rot; ohne Träger (N-3). Lease-Verlust nach `apply`: §3
Zeile N-1 und §6 dritter Punkt, beides ehrlich. `DELETE` nur in `RevocationsTest`: §3 „Grenzen“, M-12 rot. P-1 mit
`null`: §1 und der Fall `nennt das Ziel bei einem REVOKE kein grant`; die Roadmap trägt es in `wave-006-adapter` („je
Connector, der Entzüge ausführt, die Angabe `rejectedRevocations`“) — der Träger liegt vor. `ATTRIBUTE` nur über das
Double: §3 „Grenzen“; für `pending` siehe N-4.

## Geprüft, ohne Befund

- `Revocations.outstanding`: Gleichheit nach `kind`, `name`, `grant`; `ATTRIBUTE` nach `old`/`new`; M-1 14 Fälle, M-12
  1.
- `Grants.kt`, `Rejections.kt`, `KeycloakTarget.kt`: Reihenfolge Deaktivieren, Realm-Rollen, Clients, Gruppen; je Aufruf
  die Entzüge, die er deckt; `null` bei fehlendem `reasonCode` oder fehlendem `grant`; die Pfade `ALREADY_PRESENT`,
  `STOPPED` und `FAILED` tragen die Liste (Y-12a, Mg rot).
- Plan §1: „null“ statt „leere Liste“ (F-5, V-2 geschlossen); der Bericht der Verifikation nennt V-1 (Review fehlt) —
  dieser und der erste Bericht liegen jetzt vor.
- `stempel/`: nur vom Lauf geschrieben (AGENTS.md §3.8); Hash der acht geänderten Stempel passt zum Stand (Übernahme,
  eine Stichprobe frisch gefahren).
- Plan §3 Zeile „Stand der Mutationstabelle nach dem Rebase“: `807364f` ändert allein `spec/specification.md` (`git show
  --stat`); der gemeldete Stand `e9d2500` liegt auf `main`.

## Anlage — Mutationen (selbst gefahren)

Wegwerfkopie von `f440884` (`git archive`, nie im Arbeitsbaum), Einstellungen von `tools/repo/gradle.sh` (zwei JDKs im
Gradle-Aufruf, offline, `--dependency-verification strict`, `--no-daemon`, Umgebung gelöscht, `--continue`), Tasks
`:open-iam-provisioning:test` bzw. `:open-iam-connector-keycloak:test` auf JDK 21. Ohne Mutation: Exit 0, 161 und 90
Fälle; dieselben Tasks als `testJdk25`: Exit 0. Rot heißt Exit 1 des Test-Tasks; die Zahl nennt die roten Fälle.

**Eigene Mutationen an Stellen ohne Zeile in §3 (13):**

| # | Mutation | Ergebnis |
|---|---|---|
| Me | `outstanding` ignoriert den `qualifier` (Art und Name des `grant` genügen) | rot, 1 Fall |
| Mf | abgewiesener Eintrag ohne `grant` weist jeden `REVOKE` des Namens ab | **grün** (N-6) |
| Mi | `ATTRIBUTE`: `all` statt `any` über `old` | rot, 2 Fälle |
| Mi2 | `ATTRIBUTE`: nur der erste Wert aus `old` | rot, 2 Fälle |
| Mn | `outstanding` ohne `kind` | rot, 1 Fall |
| Ma | `Collected.rejected` ohne `qualifier` im `grant` | rot, 1 Fall |
| Mb | `GrantPlan.differences`: Name des `grant` klein, `name` unverändert | rot, 1 Fall |
| Mc | `GrantPlan.differences`: `ASSIGN` ohne `qualifier` | **grün** (N-2) |
| Md | `Write.revokes` eines Clients nennt alle Entzüge des Aufrufs | rot, 1 Fall |
| Mh | Reihenfolge der Aufrufe: Gruppen vor Realm-Rollen | rot, 14 Fälle |
| Mj | Reihenfolge der Einträge innerhalb eines Aufrufs umgekehrt | rot, 1 Fall |
| Mg | Pfad `FAILED` liefert `null` statt der Liste | rot, 7 Fälle |
| Mm | Gruppenpfad im `grant` klein geschrieben | rot, 2 Fälle |

**Gegenprobe der Tabelle von §3 und der Behebung von F-3, F-4, F-7 (13):**

| # | Mutation | Ergebnis |
|---|---|---|
| M-1 | „abgewiesen“ gilt als „ausstehend“ | rot, 14 Fälle wie in §3 |
| M-12 | `DELETE` zählt nicht als Entzug | rot, 1 Fall wie in §3 |
| G-2 | Vergleich ohne `grant` | rot, 2 Fälle wie in §3 |
| G-3 | `grant` nicht in der Liste | rot, 6 Fälle wie in §3 |
| G-5 | `ASSIGN` ohne `grant` | rot, 1 Fall wie in §3 |
| G-8 | abgewiesener `REVOKE` ohne `grant` ergibt keine `null`-Liste | rot, 1 Fall wie in §3 |
| G-12 | `ATTRIBUTE`: Wegfall mit Zugang zählt nicht (eigene Fassung) | rot, 2 Fälle wie in §3 |
| K-3 | Reihenfolge der Liste vertauscht | rot, 2 Fälle wie in §3 |
| Y-8 | `Write.revokes` einer Client-Rolle leer (F-3) | rot, 1 Fall wie in §3 |
| Y-9 | Name in `Write.revokes` klein geschrieben (F-3) | rot, 1 Fall wie in §3 |
| Y-10 | `TRANSPORT_NOT_SECURED` gilt als Abweisung (F-7) | rot, 1 Fall wie in §3 |
| Y-12a | `ALREADY_PRESENT` ohne Liste (F-7) | rot, 1 Fall wie in §3 |
| E-1 | Erschöpfung: offener Entzug zählt als lesende Wiederholung (F-4) | rot, 3 Fälle wie in §3 |

Das sind 26 Läufe: 24 rot, 2 grün (Mc, Mf), 13 an Stellen ohne Zeile in §3. Eine Mutation (G-12) habe ich anders gefasst
als der Bauer; nicht nachgefahren sind G-1, G-4, G-6, G-7, G-9 bis G-11, G-13 (G-13 ist keine Zeilen-Mutation, siehe
N-6), K-1, K-2, K-4 bis K-10, M-2 bis M-11, M-13, Y-12b, Y-16, Y-20, E-2.

**Proben (Wegwerfkopie, nicht im Repo):**

- P-A: Client-Rollen `ops` der Clients `app` (abgewiesen) und `other` (angenommen, wieder gesetzt), Realm-Rolle `ops`
  gehalten: `RETRYABLE`, kein `reasonCode`.
- P-B: Realm-Rolle `ops` angenommen und wieder gesetzt, beide Client-Rollen abgewiesen: `RETRYABLE`.
- P-C: alle drei abgewiesen: `QUARANTINED` mit `INSUFFICIENT_RIGHTS`.
- P-D: `KeycloakTarget` mit Realm-Rolle `ops`, Client-Rollen `ops` von `app` und `other` und Gruppe `/ops`; Realm,
  `other`, Gruppe 403, `app` 204 ohne Wirkung: `rejectedRevocations` nennt Realm, `other` und Gruppe mit ihrem `grant`;
  die vier `REVOKE` aus `readState` ergeben als ausstehend allein `CLIENT_ROLE ops` von `app`.

**Grenzen:** `make gates` und die drei Durchstiche nicht gefahren; `make solid-check` (0 FAIL), `make test` und `make
stempel-check` in der Wegwerfkopie, `make docs-check-host` im Arbeitsbaum. Die Spec-Commits sind nicht gelesen.

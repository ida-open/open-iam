# Review-Report: slice-453 Nachreview Spec — 2026-12-17

**Review-Art:** Design (Spec-Commit des Architects vor dem Code, Nachreview nach `implement-slice` Schritt 21)

**Gegenstand:** Commit `87e03d197` auf Zweig `slice-453`, Vorgänger `e4e002443` auf `main`. Geprüft:
`spec/specification.md` (`SPEC-339` Nr. 2, `SPEC-346` Nr. 3 g), Szenario `IDN-E2E-012`, Historie-Zeile) und der Plan
von slice-453 (§1, §2, §3, §6).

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

- slice-453 (Plan am Stand `87e03d197`), `implement-slice` Schritt 18 und 21
- [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (alle Absätze, §Zeitzone, Kriterium
  „Boundary (Zeitzone)“), [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis i),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
- Nachbarstellen `SPEC-231`, `SPEC-340` Nr. 1 bis 3, `SPEC-346` Nr. 1 bis 4, `SPEC-348` Nr. 7, Fehlercode
  `LIFECYCLE_CONFIGURATION_INVALID`, `LC-E2E-012`
- Hauptcode `open-iam-identity` (`PrincipalRecords`, `PrincipalKeys`, `RecordDormancy`, `RecordPrincipalIdentity`,
  `RecordIdentityDirectory.zone`), Aufrufer in `referenzanwendung`, `open-iam-access`, `blf-policy`
- `AGENTS.md` (Hard Rules, §3.4 Decken-Regel), keine ADR (der Plan nennt keine für die Entscheidung)

---

## Findings

Form nach §Output-Schema des Skills, je Finding als Liste (die Tabelle der Vorlage hielte die Zeilengrenze nicht).

**F-1 · MEDIUM · Lesart im Spec-Satz nicht als Lesart benannt**

- quelle: `implement-slice` Schritt 18, Regel „Solange die Betreiberentscheidung aussteht …“ (seit wave-002-ports),
  zusammen mit der Regel seit slice-091
- pfad: `spec/specification.md` · „Brauchen sie weder Zeile noch Suchschlüssel, enden sie wie für jeden Principal“
- befund: Plan §3 Nr. 2 führt den Ausgang ohne Zeile und Suchschlüssel als „Lesart für den Menschen“ mit offener
  Frage an den Operator; der Satz in `SPEC-346` Nr. 3 g) steht als Festlegung, nennt die Lesart nicht als solche und
  verweist auf keinen Buchstaben des Lastenhefts. Folge: Wählt der Operator die Gegenlesart, zeigt nichts in der
  Spezifikation, dass dieser Satz offen war.
- verifizierbar: nein — kein Gate liest Lesart-Vermerke; Review und Verifikation
- klasse: Lesart im Spec-Satz ohne Vermerk

**F-2 · LOW · „ohne `mac` zu fragen“ beim Vergleich zweier Principals**

- quelle: Maintainability (Wortlaut ohne Wirkung auf das Verhalten)
- pfad: `spec/specification.md` · „mit `ACCESS_DENIED` ab, sobald sie für ihn eine Zeile suchen oder“
- befund: Beim Personenvergleich mit einem gewöhnlichen ersten und einem Principal ohne UTF-8-Form als zweitem
  Argument fragt `RecordPrincipalIdentity.samePerson` über `PrincipalRecords.detached` `mac` für den ersten, sobald der
  Mandant Zeilen ohne Aussteller und Kennung führt; der Satz lässt offen, dass „ohne `mac`“ nur den Schlüssel des
  abgewiesenen Principals meint. Plan F3 („in beiden Reihenfolgen … `mac` nicht gefragt“) hält nur ohne solche
  Zeilen.
- verifizierbar: ja — ein Fall mit Zeile ohne Aussteller und Kennung und Reihenfolge (gewöhnlich, ohne UTF-8-Form)
- klasse: Quantor eines Satzes über zwei Operanden offen

**F-3 · LOW · Aufzählung in g) ohne die Zuordnungssicht der Stellungen**

- quelle: Skill §Spec-Review „Vollständige Zuordnung“
- pfad: `spec/specification.md` · „Ebenso weisen ihn der Personenvergleich (SPEC-348 Nr. 7) und die“
- befund: Die neue Fassung zählt Auflösung, Personenvergleich und Ruhenssicht auf; `assignedIdentity` (Zuordnung für
  Stellungen, keine Auflösung nach Nr. 3) endet ebenfalls mit `ACCESS_DENIED`, Plan §3 führt es in der Menge der
  Operationen unter g), und der bestehende Fall `ein Principal ohne UTF-8-Form wird mit ACCESS_DENIED abgewiesen …`
  trägt dafür `@spec SPEC-346 Nr. 3 g)`. Ohne Wirkung im Hauptcode: `RoleOwnerPrincipal.read` weist eine solche
  Kennung vorher ab.
- verifizierbar: nein — `make spec-abdeckung` prüft Stellen, nicht ob der Satz den Rumpf deckt
- klasse: Aufzählung einer Festlegung unvollständig gegen die Operationsmenge

**F-4 · LOW · Liefer-Punkt der DoD vor der Closure abgehakt**

- quelle: `implement-slice` Schritt 18, „Der Implementer setzt die Kästchen der Liefer-Punkte nicht selbst; das tut
  die Closure nach bestätigter DoD“
- pfad: Plan slice-453 §2 · „- [x] Entscheidung: Der Architect legt je Nummer 1 und 2 eine Fassung fest“
- befund: Der Architect-Commit setzt das Kästchen des ersten Liefer-Punkts, bevor Review, Verifikation und Closure
  die DoD bestätigt haben; die übrigen Slices setzen ihre Kästchen erst im Closure-Commit.
- verifizierbar: nein — kein Gate liest Kästchen gegen den Lifecycle
- klasse: DoD-Kästchen vor der Closure gesetzt

**F-5 · INFO · Konfigurationsweg der Zeitzone ohne Träger (anderes Gebiet, Planner)**

- quelle: [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) §Zeitzone
- pfad: `spec/specification.md` · „Nennt die Konfiguration“
- befund: Der zweite Satz beschreibt ein Zielbild: Im Hauptcode liest niemand `LIFECYCLE_TIME_ZONE`, kein Weg wirft
  `LIFECYCLE_CONFIGURATION_INVALID` und keiner schreibt `iam_tenant_time_zone` bei der Initialisierung; kein Slice in
  `open/`, `next/` oder `in-progress/` außer slice-453 nennt `IDN-E2E-012` oder `LIFECYCLE_TIME_ZONE`. Der Commit
  ändert daran nichts und behauptet nichts anderes (Plan §3 Nr. 1 nennt allein `RecordIdentityDirectory.zone`).
- verifizierbar: ja — `grep` nach `LIFECYCLE_CONFIGURATION_INVALID` in `src/main`
- klasse: Zielbild ohne Träger-Slice

## Negativbefunde

- **Wortlaut [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) §Zeitzone und „Boundary
  (Zeitzone)“:** geprüft, ohne Befund. Beide nennen die Zeitzone der Installation und die Abweisung „bei der
  Konfiguration“; der Satz zur Konfiguration folgt dem, der Satz zur Zeile des Mandanten betrifft eine Ablage, die
  das Lastenheft nicht nennt, und gewährt nichts. Keine Verengung, keine Erweiterung; Änderung der Zeitzone im Audit
  und Geltung für nicht wirksame Daten unberührt.
- **Übrige Absätze von [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)** („Ruhende
  Beziehungen“, Stellungen an einem Principal): geprüft, ohne Befund. „Ruht nicht“ ohne Ruheeintrag widerspricht
  nicht, denn einen Ruheeintrag für einen Principal ohne UTF-8-Form kann `PrincipalKeys.key` nicht bilden.
- **[LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis i):** geprüft, ohne Befund.
  Keiner nennt die Kodierung; die Abweisung im Personenvergleich ist fail-closed wie „Negative (Vier-Augen ohne
  Identität)“; d) Restore, f) bis h) und i) bleiben unberührt. Die Abweisung bei der Auflösung stand schon vorher in g).
- **Code gegen Text, Zeitzone:** geprüft, ohne Befund. `RecordIdentityDirectory.zone` endet bei fehlender Zeile und
  bei `DateTimeException` mit `PERSISTENCE_UNAVAILABLE`; der Fall dazu trägt `@spec SPEC-339 Nr. 2`.
- **Code gegen Text, Principal ohne UTF-8-Form:** geprüft, ohne Befund außer F-2. `PrincipalRecords.find` prüft vor
  Speicher und Port; `samePerson` gibt bei gleichem Paar `true` vor jedem Lesen; `PrincipalMembership.people` ruft
  `link` vor allem anderen; `ActorMembershipView.link` legt die Änderung ohne `find` über beide Sichten;
  `RecordDormancy.isDormant` gibt ohne Eintrag zu Art und `ref` `false` ohne Port, sonst erst `readable`
  (`PRINCIPAL_KEY_UNAVAILABLE` nach Nr. 2 b)), dann `key` (`ACCESS_DENIED`, ohne `mac`). „Der Text beschreibt das
  heutige Verhalten“ trägt.
- **Aufrufer-Analyse, `isDormant = false`:** geprüft, ohne Befund. Einziger Aufrufer im Hauptcode ist
  `RoleOwnerSource` in `Basiskomposition`; davor stehen `RoleOwnerPrincipal.read` (weist nicht wohlgeformtes UTF-16
  ab, `RoleResponsibilities` endet mit `POLICY_UNAVAILABLE`) und `assignedIdentity` (`ACCESS_DENIED`). Ohne Zuordnung
  entsteht kein `Responsible`. `AssignmentPeople.linked` und `ModelRightsChangeGuard` rufen `belongsTo` bzw.
  `identitiesOfActors`, nicht `isDormant`; der Wächter bildet jede Ausnahme auf eine Abweisung ab. Nichts gewährt.
- **Operationsmenge in Plan §3:** geprüft, ohne Befund außer F-3. `PrincipalKeys.key` rufen allein
  `PrincipalRecords.detached` und `RecordDormancy.isDormant`; kein anderes Modul bildet `principal-link`-Schlüssel.
- **Mutationen M1, M2:** geprüft am Code, ohne Befund. Ohne die Prüfung in `find` wirft `PrincipalPair.records`
  `IllegalArgumentException` (F3, F5, F6 und der Fall zu `resolve` rot); ohne die Prüfung in `key` wird `mac` gefragt
  (F1 rot).
- **Decken-Regel und Historie:** geprüft, ohne Befund. Weder Sätze noch Historie-Zeile nennen ADR, Slice, Welle oder
  Commit; die Zeile trägt Datum und Änderung, Verweise nur auf Stellen derselben Datei.
- **Nachbarstellen `SPEC-340` Nr. 3 c), `SPEC-348` Nr. 7 und 7 a), `SPEC-346` Nr. 4 a), `SPEC-231`, Fehlercode
  `LIFECYCLE_CONFIGURATION_INVALID`, `LC-E2E-012`:** geprüft, ohne Widerspruch. Nr. 4 a) regelt die Eingabe eines
  solchen Principals nicht; der Plan führt das als akzeptiertes Negativ, und `PrincipalLinkPort` hat im Hauptcode
  keine Umsetzung.
- **Menge „unbekannte Zeitzone“ in `spec/`:** geprüft, ohne Befund; außer den genannten Stellen keine weitere.
- **Lesart in §3 benannt:** geprüft; der Plan benennt Lesart A in §1 und §3 und den Ausgang ohne Zeile und Schlüssel als
  „Lesart für den Menschen“ mit Gegenlesart und Folge. Im Spec-Satz fehlt der Vermerk (F-1).
- **Plan §1, §6:** geprüft, ohne Befund; §3 trägt jetzt seine Überschrift, §6 nennt die Bedingung des Risikos.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Lesart im Spec-Satz ohne Vermerk · Quantor eines Satzes über zwei Operanden offen ·
Aufzählung einer Festlegung unvollständig gegen die Operationsmenge · DoD-Kästchen vor der Closure gesetzt · Zielbild
ohne Träger-Slice

## Verdikt

**Merge-blockierend:** nein. Kein Widerspruch zu ADR oder Lastenheft, keine Verletzung der Decken-Regel, keine Zusage
ohne Prüfform (Plan §3 führt F1 bis F7 und M1, M2). F-1 bis F-4 gehen an den Verfasser (Architect) vor der
Verifikation; F-5 an den Planner.

**Übergabe:** Findings gehen an den Implementer bzw. Architect; die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report ist ein **Lauf-Beleg** für den geprüften Commit
`87e03d197`; er ersetzt keine Verifikation.

## Nachschau

**Gegenstand:** Commit `0c9aeeaac` auf Zweig `slice-453` (`SPEC-346` Nr. 3 g), Plan §2, §3 Nr. 2, §6). Einzige
Nachschau; geprüft sind allein F-1 bis F-4 und der neue Spec-Text.

**Ausgang je Finding:**

- **F-1 · geschlossen.** Der Satz nennt den Ausgang ohne Zeile und Suchschlüssel ausdrücklich „Lesart der
  Spezifikation“ und verweist auf [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a)
  und den Absatz „Ruhende Beziehungen“ von
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Beide tragen sie: a) bestimmt einen
  Principal allein durch Aussteller und Kennung, ohne Kodierung (Vergleich mit sich selbst, Ausgang wie für jeden
  Principal); der Absatz lässt Stellungen „über die ihr zugeordneten Principals“ ruhen, und ein Principal ohne
  UTF-8-Form war nie zugeordnet („ruht nicht“). Plan §3 Nr. 2 nennt den Vermerk ebenso.
- **F-2 · geschlossen.** „ohne für ihn `mac` zu fragen“ und „für einen anderen Principal desselben Vergleichs gilt
  Nr. 3 a) unverändert, auch über den Suchschlüssel“ entsprechen `samePerson` über `PrincipalRecords.detached`; F3
  im Plan ist angeglichen.
- **F-3 · geschlossen.** Die Aufzählung nennt „die heutige Zuordnung eines Principals für seine Stellungen“; das ist
  `assignedIdentity`, das über `PrincipalRecords.find` sucht und mit `ACCESS_DENIED` endet. Plan §3 führt sie ebenso.
- **F-4 · geschlossen.** Das Kästchen „Entscheidung“ ist wieder offen.
- F-5 (INFO) führt Plan §6 jetzt als offenen Punkt; nicht Gegenstand der Nachschau.

**Neue Befunde** (nicht blockierend, an den Architect; die Nachschau korrigiert nichts mehr):

- **N-1 · LOW** · quelle: [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Ruhende
  Beziehungen“ · pfad: `spec/specification.md` · „ruhen Stellungen nur über die einer Identität“ · befund: Die
  Paraphrase nennt keinen Zeitpunkt der Zuordnung; ohne ihn liest sie sich, als ruhe eine Stellung nur, solange der
  Principal zugeordnet ist, während `SPEC-340` Nr. 3 c) und der Absatz selbst das Ruhen auch nach `UNLINK` und dem
  Löschen der Identität zusagen. Kein Verhalten ändert sich; der Satz begründet nur die Lesart. · verifizierbar: nein
  · klasse: Paraphrase des Lastenhefts ohne Zeitbezug
- **N-2 · LOW** · quelle: Maintainability (Historie der Spezifikation) · pfad: `spec/specification.md` · „Principal
  ohne UTF-8-Form: `ACCESS_DENIED` auch in Personenvergleich und Ruhenssicht“ · befund: Die Historie-Zeile vom
  2026-12-17 nennt die Zuordnung für Stellungen und den Lesart-Vermerk nicht, die `0c9aeeaac` in g) aufnimmt; eine
  neue Zeile kam nicht hinzu. · verifizierbar: nein · klasse: Historie-Zeile hinter der Änderung

**Ohne Befund geprüft:** Decken-Regel (der Satz verweist allein auf das Lastenheft, keine ADR, kein Slice, kein
Commit); kein Widerspruch zu `SPEC-340` Nr. 3 c), `SPEC-348` Nr. 7 und 7 a) und `SPEC-346` Nr. 3 a) und 4 a).

**Verdikt der Nachschau:** F-1 bis F-4 geschlossen; nicht blockierend.

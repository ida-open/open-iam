# Review-Report: Schlussfassung von slice-037 (Korrektur N1 bis N3)

**Review-Art:** Review einer Schlussfassung, die ohne Review geschlossen wurde (`slice-103`, Teil 2), gegen
Lastenheft, Spezifikation, [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md), den Beleg
`docs/plan/adr/belege/0066/` und `.harness/skills/reviewer.md` (Fünf Prüffragen, §Spec-Review). Geprüft wird nicht
gegen die DoD von `slice-037`; das ist die Frage der Verifikation (`2026-12-02-slice-037-verifikation.md`, HIGH V-1).

**Gegenstand:** Die Änderungen des Closure-Commits `29b8246` gegenüber `edf460c` (Neufassung der Austrittsregel N1,
N2, N3 der Nachschau `2026-12-01-slice-037-nachschau.md`), geprüft auf dem Stand `c0775c8`. Seit `29b8246` hat kein
Commit diese Stellen berührt (Diff der Stellen in Lastenheft und Spezifikation geprüft). Stellen:
[`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) samt Kriterium „Austritt
nach beendeten Verhältnissen“;
[`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) und f) samt Kriterien;
`SPEC-506` Nr. 4 und Nr. 5; `SPEC-505` Nr. 8; `SPEC-507` Nr. 5; `SPEC-225` Nr. 8; `SPEC-358` Nr. 1; `SPEC-359` Nr. 7
a); `SF-E2E-002` und `SF-E2E-015`; `docs/user/ziele-und-quellen.md`. Eingang außerdem: Plan `slice-037` aus dem Archiv
von `wave-010-durchstich`, Verifikation HIGH-1/V-1, V-3, V-4, Ergebnisnotiz mit Nachtrag,
[`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) und h),
[`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt), `SPEC-339`, `SPEC-505`,
`SPEC-507`, `SPEC-508`.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** w2 war an slice-037 nicht beteiligt. Das Archiv von `wave-010-durchstich` und die Berichte der
Nachschau und der Verifikation sind gelesen, nicht übernommen; jede Aussage unten steht gegen den Text auf `c0775c8`.

**Nicht Gegenstand (Entscheidung des Menschen, E1):** Die Abschwächungen für SAP SuccessFactors in
[`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Konten hindern das Löschen nicht, Gründe und
Löschfrist des Lebenszyklus wirken dort nicht, kein erfasster Entzug) werden nur beschrieben. Sie sind hier nicht
bewertet. Wo ein Finding auf sie stößt, steht es als solches da, ohne die Abschwächung zu beurteilen.

---

## Antworten auf die Fragen

- **Folgt die Korrektur der Nachschau?** Im Kern ja. **N1:** Das Szenario der Nachschau (wiedereingestellt, altes
  Verhältnis ohne Wert, neues beendet mit Datum) hat jetzt Regel
  ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c), `SPEC-506` Nr. 5 a) bis
  c)), Akzeptanzkriterium und Fall (`SF-E2E-002`, Fall 12). Die Regel unterscheidet beendet und laufend, wie die
  Nachschau es als Klasse nannte. **N2:**
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) trägt jetzt die
  Grenze, die `SPEC-453` Nr. 2 und [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) schon nannten
  (Zielart vorbehalten, eine eigene Implementierung darunter erkennt das System nicht); Kriterium und `SF-E2E-014`
  sagen „eigene Zielart“. **N3:** Die unbedingte Zusage „jeder Auftrag im Fehler“ ist auf „findet keine
  Beschäftigungsverhältnisse“ zurückgenommen, und `SPEC-505` Nr. 8 führt die Erkennung des Mandanten ohne Employee
  Central als Annahme. Neue Lücken, die aus der Korrektur entstehen, stehen in F-1 bis F-7. „Fall n“ heißt hier der
  n-te Ablauf der Zeile `SF-E2E-002`.
- **Eindeutig und widerspruchsfrei?** Nicht ganz. Die Auswahlregel (`SPEC-506` Nr. 4 und Nr. 5) ist für die Fälle des
  Lastenhefts eindeutig und stimmt mit `SPEC-505` Nr. 6, `SPEC-507` Nr. 4 und
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) überein. Widersprüche und Mehrdeutigkeiten: F-1
  (`endDate` als letzter Tag gegen `SPEC-505` Nr. 8), F-4 (mehrere Werte je Verhältnis gegen
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b)), F-5 (Reichweite der
  Ausnahme), F-6 (Tag und Zone). Die Zeitzone ist benannt („Zeitzone der Installation“), aber ihre Quelle im Adapter
  nicht (F-2), und `SPEC-506` Nr. 4 nennt gar keine.
- **Hat jede Zusage einen Fall, der unter Mutation rot wird?** Nein; F-3 führt die Stellen einzeln auf. Rot würden:
  die Rückkehr zur Regel „jedes Verhältnis zählt“ (Fälle 12 und 16), „nur `endDate` statt Spalte“ (Fall 4), „früheste
  statt späteste“ im Fall aller beendet (Fälle 12, 16). Grün bliebe: `endDate` gleich Tag des Laufs, andere Zone als
  UTC, „späteste“ unter mehreren nicht beendeten, „nichts gelesen“ bei `DISABLED` und `DELETED`.
- **Neue Lücken?** Mehrere Verhältnisse: F-3, F-4. Zeitzone: F-2, F-6. Übergang zwischen Verhältnissen und Löschung:
  F-8 (INFO, keine neue Lücke der Korrektur). Rechte und fehlende Eigenschaft: F-7.
- **Voraussetzung „Mandant mit Employee Central“ und ihr Beleg:** Der Beleg trägt sie nicht, und die Spezifikation
  sagt das jetzt selbst: Die gelesenen Stellen zeigen den Betrieb von `User` und Personen-Entitäten ohne Employee
  Central und nicht, ob `EmpEmployment` dort fehlt oder leer ist (`belege/0066/README.md`); `SPEC-505` Nr. 8 führt die
  Erkennung als Annahme, und die Emulation nimmt genau diesen Fall an. Die Zusage hängt damit an dem, was der Adapter
  findet ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) d),
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f)), nicht an einem
  Verhalten von SAP SuccessFactors; das trägt, solange „nicht vorausgesetzt“ in Nr. 8 und die Zusage nicht
  gegeneinander stehen. Die Voraussetzung selbst bleibt eine Festlegung ohne Beleg; sie ist als solche genannt
  (Verifikation V-3, Trigger: Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md)) und
  nicht Gegenstand dieses Reports. Ein Fall mit gefüllter `EmpEmployment` an einem Mandanten ohne Employee Central ist
  mit einer Emulation nicht zu bauen; die Grenze steht in Nr. 8.

## Findings

F-1 MEDIUM | quelle: [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
`SPEC-506` Nr. 5 a) und c) gegen `SPEC-505` Nr. 8 | verifizierbar: nein
klasse: Zusage stützt sich auf ein Verhalten, das dieselbe Spezifikation als nicht angenommen führt

- Pfad: `spec/specification.md` · „ob `endDate` der letzte Tag der Beschäftigung ist“ (`SPEC-505` Nr. 8, dort „nicht
  angenommen“) gegen „geliefert wird der späteste“ (`SPEC-506` Nr. 5 c)); `spec/lastenheft.md` · „es gilt als letzter
  Tag“ und „liefert er immer eines“
  ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)).
- Befund: Der Rückfall auf `endDate` macht aus dem Enddatum den letzten Tag
  ([`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)): Zu Beginn des Folgetags
  wird die Identität `DISABLED`. `SPEC-505` Nr. 8 nimmt genau das nicht an. Auch „beendet“ („`endDate` liegt vor
  heute“, Nr. 5 a)) und „laufend“ („ab heute“, Nr. 4) rechnen `endDate` als letzten Tag. Der Beleg trägt es nicht:
  „Termination date“ (S. 744) steht bei einem Geschäftsschlüssel mit `endDate` (S. 743), der sich von dem mit
  `personIdExternal` und `userId` auf S. 736 unterscheidet; der Auszug ordnet beide Seiten keiner Entität zu. Von
  `EmpEmployment.endDate` belegt er allein, dass es `null` sein kann (S. 498). Die Anwenderdoku nennt es „das
  Beendigungsdatum“ und lässt prüfen, „was bei Ihnen darin steht“, und sagt zugleich, das Austrittsfeld „zählt als
  letzter Tag“.
- Szenario: Ein Mandant führt in `EmpEmployment.endDate` den ersten Tag nach der Beschäftigung. Die Abbildung wählt
  `lastDateWorked`, das bei einer Person leer ist. Alle ihre Verhältnisse sind beendet, der Adapter liefert das
  späteste `endDate` als „letzten Tag“, die Identität bleibt einen Tag länger aktiv und behält ihre Rechte, ohne dass
  ein Bericht es zeigt. Liegt die Grenze andersherum, wird ein Verhältnis am Tag seines `endDate` zu früh oder zu spät
  als beendet geführt.
- Einordnung: Die Wirkung ist ein Tag und beschränkt sich auf den Rückfall ohne Wert in der gewählten Spalte; das ist
  der Grund für MEDIUM statt HIGH. Aufgehoben ist der Widerspruch dadurch nicht: Nr. 8 sagt „nicht vorausgesetzt“, Nr.
  5 setzt es voraus, und die Emulation nimmt die Lesart an, die die Zusage braucht.
- Richtung: Entscheidung und Beleg zur Bedeutung von `EmpEmployment.endDate` (Architect; ein Test-Mandant belegt sie).
  Träger: `slice-102` führt `SPEC-505` Nr. 5 und Nr. 7, nicht Nr. 8; kein Slice in `open/` führt diese Stelle.

F-2 MEDIUM | quelle: `SPEC-506` Nr. 4 und Nr. 5 a), `SPEC-358` Nr. 1 (Port `IdentitySource`) | verifizierbar: nein
klasse: Handlung ohne Port (Tag und Zeitzone des Laufs)

- Pfad: `spec/specification.md` · „`endDate` liegt vor heute (Zeitzone der Installation)“ (`SPEC-506` Nr. 5 a));
  „Laufend ist eines ohne `endDate` oder mit `endDate` ab heute“ (Nr. 4); „`open(tenantId, binding, request):
  SourceSnapshot`“ (`SPEC-358` Nr. 1).
- Befund: Der Adapter entscheidet nach dem heutigen Tag in der Zeitzone der Installation, ob ein Verhältnis beendet
  ist. Der Port nennt weder Uhr noch Zeitzone, und `SourceRequest` trägt allein Spalten und `exitDateColumn`. Die Uhr
  des Frameworks ist der Port `Clock` (`SPEC-226` Nr. 4); dass der Adapter ihn bekommt, und woher er
  `LIFECYCLE_TIME_ZONE` kennt, steht nirgends. `SPEC-505` Nr. 6 setzt `fromDate` schon auf „heute in der Zeitzone der
  Installation“; dort ist es eine Abfrage, hier trägt es die Entscheidung über den Austritt.
- Szenario: Der Adapter nimmt die Systemzeit des Rechners und UTC, weil der Port nichts anderes nennt; die
  Installation läuft in `Europe/Berlin`. Zwischen 00:00 und 01:00 oder 02:00 Ortszeit gilt für das Lifecycle-Datum der
  Folgetag, für die Beendigung der Vortag; ein Verhältnis mit `endDate` gestern gilt noch als laufend, der Rückfall
  greift einen Lauf später (bis zu `everyHours`). Tests mit fixierter Uhr (`SPEC-084`) setzen den Port `Clock`, nicht
  die Systemzeit des Adapters.
- Richtung: Spec-Lücke, kein Code-Befund. Sie braucht eine Festlegung, woher der Adapter Tag und Zone erhält (Port mit
  Operation und Signatur oder Teil von `SourceRequest`). Architect; Träger fehlt.

F-3 MEDIUM | quelle: Reviewer-Skill „Tragende Stelle ohne Fall“;
[`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
[`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f), `SF-E2E-002`,
`SF-E2E-011` | verifizierbar: ja (Mutation)
klasse: Zusage der Korrektur ohne Fall unter ihrem Bruch

Mutation auf dem committeten Stand gedacht, je Stelle der Fall, der rot würde, oder dessen Fehlen:

- Beendet gilt ab `endDate` vor dem Tag des Laufs (`<` statt `<=`,
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c), Nr. 5 a)): kein Fall mit
  `endDate` gleich Tag des Laufs. Fälle 1, 12, 15 und 16 bleiben grün.
- Zeitzone der Installation statt UTC (Nr. 5 a), Nr. 4): kein Fall mit Zone ungleich UTC oder Uhr an der Tagesgrenze.
  Grün.
- „Gibt es ein nicht beendetes, zählen allein diese, und das späteste“ (Nr. 5 b)): Die Fälle 1, 13 und 15 prüfen
  allein „leer“. Kein Fall mit mehreren nicht beendeten Verhältnissen, die alle einen Wert tragen („früheste statt
  späteste“ bleibt grün), und keiner mit einem beendeten ohne Wert neben einem laufenden mit künftigem Wert (der Fall
  der Wiedereinstellung mit geplantem Austritt, der Mehrheitsfall von N1). Fall 12 hält allein den Fall „neues
  beendet“.
- Mehrere Werte eines Verhältnisses (Nr. 5 b) und d) gegen c), siehe F-4): kein Fall.
- Ausnahme für `defect` ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)
  Schluss, `SPEC-359` Nr. 7 a)): allein Fall 17, und der ist „alle beendet“. Ein Datensatz mit `defect` und einem
  Datum aus Nr. 5 b) (zwei laufende ohne vorrangiges, alle mit Datum) hat keinen Fall.
- „Für eine Identität in `DISABLED` oder `DELETED` wird nichts gelesen“
  ([`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f), `SPEC-507` Nr. 5,
  `SPEC-225` Nr. 8): `SF-E2E-011` fragt nach „kein schreibender Aufruf“. Ein Aufruf von `readState` für `DISABLED`
  bleibt grün. `SF-E2E-015` fährt „Metadaten ohne `EmpEmployment` und leere Grundmenge“ mit einem Auftrag, aber die
  Korrektur von N3 betrifft den Sperrauftrag an einem solchen Mandanten (`VERIFIED` ohne Lesen); der Fall fehlt.

Szenario: Die Umsetzung vergleicht mit `<=` oder liest für `DISABLED` doch; die Spezifikation führt beides als
zugesagt, jede Prüfung bleibt grün, und am Mandanten ohne Employee Central scheitert ein Sperrauftrag am Lesen statt
`VERIFIED` zu enden (die N3 der Nachschau, jetzt als Verhalten, nicht als Wortlaut).
Richtung: Pflichtfälle in `SPEC-508` (Spec-Lücke nach Prüffrage 4); Träger fehlt, `slice-102` berührt `SPEC-508`,
führt diese Fälle aber nicht.

F-4 MEDIUM | quelle: [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) gegen
`SPEC-506` Nr. 5 c) | verifizierbar: nein
klasse: Zwei Lesarten derselben Daten je nach Zustand der anderen Verhältnisse

- Pfad: `spec/specification.md` · „eines Verhältnisses zählen alle mit; `defect` entsteht daraus nicht“ (Nr. 5 c))
  gegen „b) ein Verhältnis mehrere verschiedene Werte, trägt der Datensatz `defect`“ (Nr. 5 d)); `spec/lastenheft.md`
  · „abgewiesen; geraten wird nicht“
  ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b)).
- Befund: Dieselbe Lage, ein Verhältnis mit mehreren verschiedenen Werten in der Austrittsspalte, ist mit einem nicht
  beendeten Verhältnis in der Person ein `defect` und ohne ein solches kein Befund.
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) kennt keine Ausnahme für
  die Austrittsspalte, [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)
  nennt den Fall nicht; die Spezifikation schreibt eine Ausnahme von b), die kein Satz des Lastenhefts trägt.
- Szenario: Eine Person mit einem Verhältnis, das zwei Zeitscheiben mit verschiedenem Datum in der Austrittsspalte
  hat, wird am Tag, an dem ihr letztes laufendes Verhältnis endet, von `INVALID` (mit Austritt allein) zu einem
  gültigen Datensatz, dessen übrige Änderungen nun angewandt werden. Das Datum ist in beiden Fällen das späteste; der
  Unterschied liegt in „abgewiesen“ und „geraten wird nicht“.
- Richtung: Lastenheft und Spezifikation sagen dasselbe, oder die Abweichung hat ihre Zusage (Planner). Träger fehlt.

F-5 MEDIUM | quelle: [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
c), [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) Schluss, `SPEC-359` Nr.
7 a), `SPEC-358` Nr. 1 | verifizierbar: nein
klasse: Ausnahme der Spezifikation reicht über die Zusage des Lastenhefts hinaus

- Pfad: `spec/specification.md` · „Ebenso, wenn der Datensatz `defect` trägt (SPEC-358 Nr. 1)“ (`SPEC-359` Nr. 7 a));
  `spec/specification.md` · „ein Wert in `exitDateColumn` gilt auch an“ (`SPEC-358` Nr. 1).
- Befund: [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) kennt
  die Ausnahme von der Abweisung allein für „eine Validierungsregel“.
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) erweitert sie für den
  Adapter von SAP SuccessFactors auf Datensätze, die nach b) abgewiesen sind. `SPEC-359` und `SPEC-358` formulieren
  sie für jeden Datensatz mit `defect` und damit für jeden Adapter, auch einen eigenen
  ([`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a)), den die
  Zusage nicht nennt. Zugleich ist ein Datensatz mit `defect` nach `SPEC-359` Nr. 5 b) `INVALID`; ob und mit welchem
  Wert seines Korrelationsmerkmals die Treffermenge nach Nr. 5 c) gebildet wird, und was `fields` an der Spalte trägt,
  die den `defect` auslöste, legt keine Stelle fest. Trägt die Korrelationsspalte selbst den `defect` (Nr. 4 und Nr. 6
  von `SPEC-506` erlauben es für jede Spalte), ist das Merkmal unbestimmt.
- Szenario: Die Abbildung wählt `User.username` als Korrelationsmerkmal; eine Person mit zwei laufenden Verhältnissen
  ohne vorrangiges hat verschiedene Benutzernamen. Welcher Wert in `fields` steht oder ob keiner, entscheidet der
  Adapter; ein Austrittsdatum aus dem Datensatz wird an die Identität angewandt, die dieser Wert trifft. Bei einem
  eigenen Adapter gilt dasselbe ohne Zusage im Lastenheft.
- Einordnung: Nicht HIGH, weil die Ausnahme das späteste Datum liefert, ein Treffer auf eine fremde Identität einen
  Wert aus Daten derselben Person voraussetzt und die Schutzschwellen sowie die Sperren nach
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und j) gelten.
- Richtung: Spec-Lücke zum Inhalt von `fields` bei `defect` und zur Reichweite der Ausnahme (Architect). Träger fehlt.

F-6 LOW | quelle: Maintainability; `SPEC-231`, `SPEC-339` Nr. 2, `SPEC-506` Nr. 4 und Nr. 5 | verifizierbar: nein
klasse: Tagesgrenze eines Laufs und Zone nicht festgelegt

- Pfad: `spec/specification.md` · „(Zeitzone der Installation)“ (`SPEC-506` Nr. 5 a)) gegen „Je Mandant steht die
  zuletzt erfasste Zeitzone in `iam_tenant_time_zone`“ (`SPEC-339` Nr. 2).
- Befund: (a) „Der Tag des Laufs“ ist nicht festgelegt: ein Lauf kann Mitternacht überschreiten (Seiten, Wiederholung
  nach Lease), und `SPEC-359` Nr. 8 liest die Quelle beim Anwenden erneut und bricht bei abweichendem `digest` ab. Ein
  Verhältnis mit `endDate` am Vortag der Mitternacht ändert dabei seine Einstufung. (b) Das Datum des Austritts
  rechnet in der Zone des Mandanten, die Beendigung in der Zone der Installation; sie weichen nach einer Änderung der
  Zone ab, bis jeder Mandant angepasst ist. (c) `SPEC-506` Nr. 4 („ab heute“) nennt keine Zone, Nr. 5 a) schon.
- Szenario: Ein Lauf wird um 23:59 geplant, bricht ab und wird nach 00:00 fortgesetzt: Das zweite Lesen liefert einen
  anderen `digest`, der Lauf endet in `FAILED` mit `SOURCE_APPLY_INCOMPLETE`; der nächste Lauf holt nach.
- Richtung: Folgt aus F-2; mit der Festlegung von Tag und Zone (Architect).

F-7 MEDIUM | quelle: [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e),
`SPEC-506` Nr. 8 und Nr. 9, [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)
| verifizierbar: ja
klasse: Feste Felder der Regel ohne Recht und ohne Fehler

- Pfad: `spec/specification.md` · „an den abgebildeten Entitäten und Feldern aller betroffenen Personen“ (`SPEC-506`
  Nr. 9); `docs/user/betrieb-rechte-im-ziel.md` · „Ansichtsrechte an den abgebildeten Objekten und Feldern“.
- Befund: Die Entscheidung „beendet“ liest `EmpEmployment.endDate`, auch wenn keine Spalte es abbildet (Nr. 5 a));
  ebenso `isECRecord`, `assignmentClass`, `User.isPrimaryAssignment` (Nr. 3 und 4). Die Pflichtkonfiguration nennt
  Rechte an den abgebildeten Feldern und das Recht auf `hiringNotCompleted`, nicht diese. Fehlt eine dieser
  Eigenschaften in den Metadaten, hat `SPEC-506` Nr. 8 nur für `hiringNotCompleted` und `EmpEmployment` einen Fehler;
  für `endDate` gilt „Eine Entität oder Eigenschaft, die die Metadaten nicht führen, ist `SOURCE_COLUMN_MISSING`“ (Nr.
  2) allein für Spalten der Abbildung. Ein verborgenes Feld erscheint als leer oder als Fehler: Nr. 8 führt es als
  nicht dokumentiert.
- Szenario: Ein Betreiber gibt der technischen Identität die Rechte an den abgebildeten Feldern und dem
  Bewerber-Kennzeichen und befolgt damit die Anleitung. `endDate` ist verborgen und erscheint leer: Jedes Verhältnis
  ist „laufend“, die Spalte `lastDateWorked` bleibt bei Ausgetretenen leer, der Rückfall greift nie, und für keine
  Person entsteht ein Austrittsdatum. Das ist das Verhalten, das N1 als HIGH meldete, ohne Fehler und ohne Bericht;
  die Schutzschwellen zählen Verluste, nicht ausbleibende Austritte
  ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e) nennt das verborgene
  Feld als Grenze).
- Richtung: Rechte-Liste und Fehler für fehlende feste Felder in Spezifikation und Anleitung (Planner); ein Fall in
  `SPEC-508`. Träger fehlt.

F-8 INFO | quelle: Maintainability | verifizierbar: nein
klasse: Übergang zwischen Verhältnissen und Löschung

- Wiedereinstellung im Onboarding: Ist das neue Verhältnis noch `hiringNotCompleted` gleich `true`, steht in der
  Grundmenge allein das alte, beendete: Die Regel liefert dessen Enddatum, und die Identität tritt aus
  ([`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)). Nach Abschluss des
  Onboardings liefert der Lauf kein Datum, reaktiviert aber nie
  ([`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) d),
  `STILL_DELIVERED`); das Wiedereintrittsdatum setzt ein Mensch
  ([`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) f)). Der Fall ist mit der
  Korrektur häufiger (vorher blieb der Austritt aus, wenn das alte Verhältnis keinen Wert trug), gehört aber zur
  Zusage und ist kein Fehler der Fassung. Keine Aktion erwartet; die Anwenderdoku nennt ihn nicht.
- Löschung: Entfällt ein Verhältnis aus SAP SuccessFactors, rechnet die Regel mit den übrigen; entfällt die Person,
  gilt das Verschwinden nach
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) d) und nicht die
  Austrittsregel. Kein neuer Befund.
- Eine Klasse außerhalb von `assignmentClasses` zählt nicht zur Grundmenge: Ist das einzige laufende Verhältnis einer
  Person von solcher Klasse, gelten die übrigen als „alle beendet“. Die Voreinstellung (`ST`, `GA`) und die Abweichung
  nennt die Anwenderdoku (Betrieb), Fall 6 prüft den Ausschluss, nicht diese Folge.

F-9 LOW | quelle: Konvention: `docs/user` folgt der Spezifikation; `SPEC-359` Nr. 7 a) | verifizierbar: nein
klasse: Anwenderdoku enger als die Zusage

- Pfad: `docs/user/ziele-und-quellen.md` · „Es wirkt auch, wenn der Datensatz sonst nicht eindeutig ist.“
- Befund: Der Satz steht unter „Sind alle beendet“.
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) und `SPEC-359` Nr. 7 a)
  gelten für jeden Datensatz mit `defect`, der ein Datum setzt oder vorzieht. Der Abschnitt „Austritt trotz
  Validierung“ nennt allein die Validierung. Der Hinweis zum Tag des Laufs und zur Zeitzone fehlt; die Doku nennt
  `endDate` „das Beendigungsdatum“ und rechnet es als letzten Tag (F-1).

F-10 LOW | quelle: Modul 3 (Historie ist Protokoll, nicht rückwirkend geändert) | verifizierbar: ja
klasse: Historie-Zeile nach ihrem Commit umgeschrieben

- Pfad: `spec/lastenheft.md` · Zeile `| 0.92.0 | 2026-12-01 |` („Austrittsdatum bei nicht beendeten Verhältnissen nur,
  wenn jedes eines trägt, bei allen beendeten immer“); `spec/specification.md` · Historie-Zeile `2026-12-01` zu
  Lastenheft 0.92.0.
- Befund: `29b8246` hat beide Zeilen geändert, ohne eine neue Version. Das Lastenheft ist `Draft`, und beide Zeilen
  standen seit `e16de13` auf demselben Tag; ein Fehler der Zusage ist es nicht. Wer `0.92.0` nach dem Closure-Commit
  liest, liest einen anderen Inhalt als bei `e16de13`.

F-11 INFO | quelle: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Status `Proposed`) |
verifizierbar: nein
klasse: ADR nennt die Fassung nicht

- Pfad: `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` · „**Schärft:**“.
- Befund: Die Korrektur ändert `SPEC-359` Nr. 7 a); der Abschnitt steht nicht im `Schärft:`-Feld (`SPEC-358` steht
  dort), und die Konsequenzen nennen die Regel „beendet“ und den Rückfall auf `endDate` nicht. Die ADR ist `Proposed`
  und darf bei der Annahme geschärft werden; Verifikation L2 führt die übrigen Stellen. Keine Aktion hier.

F-12 LOW | quelle: Maintainability | verifizierbar: nein
klasse: Sammelzeile mit Zuordnung nach Position

- Pfad: `spec/specification.md` · Zeile `SF-E2E-002`.
- Befund: Die Zeile hat 18 Abläufe und 17 Orakel, getrennt durch `; ` und nur nach Position zugeordnet; „Angehörige
  ohne Beschäftigungsverhältnis“ und „Klasse außerhalb von `assignmentClasses`“ teilen sich ein Orakel („keine
  Datensätze“). Die Zuordnung der Korrektur (Abläufe 12 bis 18) stimmt Position für Position; eine Einfügung vor
  Ablauf 5 verschiebt jede folgende. Ein Pflichtfall ist an dieser Stelle nicht einzeln anzeigbar, wenn er rot wird.

## Negativbefunde

- `spec/lastenheft.md` ([`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)): Decken-Regel
  eingehalten; weder `SPEC-*`, `ARC-*`, ADR, Slice noch Welle. geprüft, ohne Befund.
- `spec/specification.md` (`SPEC-506`, `SPEC-507`, `SPEC-225` Nr. 8): kein Verweis auf ADR, Slice oder Welle;
  `DISABLED` und `DELETED` stimmen in
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) f), `SPEC-507` Nr. 5,
  `SPEC-225` Nr. 8 und `SF-E2E-011` überein. geprüft, ohne Befund.
- [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) gegen `SPEC-453` Nr.
  2 und [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) Nr. 5: Zielart vorbehalten, keine Erkennung
  durch das System, in allen drei gleich. geprüft, ohne Befund (N2 geschlossen).
- `SPEC-506` Nr. 4 gegen `SPEC-507` Nr. 4 (`User` am vorrangigen Verhältnis) und
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b): „vorrangig“ in allen
  gleich. geprüft, ohne Befund.
- `spec/architecture.md`: von der Korrektur nicht berührt. geprüft, ohne Befund.
- `make docs-check` im Arbeitsbaum `slice-103` vor diesem Report: Exit 0, 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage stützt sich auf ein Verhalten, das dieselbe Spezifikation als nicht
angenommen führt · Handlung ohne Port · Zusage der Korrektur ohne Fall unter ihrem Bruch · Zwei Lesarten derselben
Daten je nach Zustand der anderen Verhältnisse · Ausnahme der Spezifikation reicht über die Zusage des Lastenhefts
hinaus · Tagesgrenze eines Laufs und Zone nicht festgelegt · Feste Felder der Regel ohne Recht und ohne Fehler ·
Anwenderdoku enger als die Zusage · Historie-Zeile nach ihrem Commit umgeschrieben · Sammelzeile mit Zuordnung nach
Position

**Zur Beobachtung `BEO-ALL/korrektur-erzeugt-neue-luecke`:** F-1, F-4, F-5 und F-7 sind Lücken, die die Neufassung von
N1 selbst erzeugt oder offenlässt; F-3 ist die Prüfung, die der Closure-Commit nicht hatte. Ob daraus eine weitere
Evidence-Datei wird, entscheidet der Slice; diesen Zähler setzt der Report nicht.

## Verdikt

**HIGH:** keines.

**Die Korrektur ist ohne HIGH annehmbar** in dem Sinn, dass N1 bis N3 der Nachschau geschlossen sind und keine Lücke
vom Rang der N1 (Austritt bleibt still aus, wo er zugesagt ist) aus der Fassung folgt, solange die Mandanten die
Rechte der Pflichtkonfiguration über ihren Wortlaut hinaus vergeben (F-7). Nicht annehmbar ist sie als **geprüfte
Schlussfassung ohne Folgearbeit**: F-1 bis F-5 und F-7 brauchen einen Träger, bevor `wave-006-adapter` auf `SPEC-506`
baut. Zu F-1 und F-2 entscheidet der Architect; die Auswahlregel selbst (`SPEC-506` Nr. 4 und Nr. 5 b), c)) ist in
sich stimmig.

**Annahme-blockierend:** nein für die Korrektur; die Annahme von
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) bleibt beim Architect und beim Operator
(Verifikation V-3, E1).

**Übergabe:** an den Planner (Träger für F-1 bis F-7; kein Slice in `open/` führt `SPEC-506` oder die Fälle von
`SF-E2E-002`, `slice-102` berührt `SPEC-505` Nr. 5 und Nr. 7 und `SPEC-508`) und an den Architect (F-1, F-2, F-5).
Dieser Report ersetzt keine Verifikation.

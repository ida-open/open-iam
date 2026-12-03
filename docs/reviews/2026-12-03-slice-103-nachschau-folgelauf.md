# Nachschau slice-103, Folgelauf: Ausgang der Befunde und Nacharbeit nach der Verifikation — 2026-12-03

**Rolle:** Verifier und Reviewer in einem Lauf (Baseline-Regelwerk `modul-08-agentenrollen.md`,
`modul-10-review-harness.md`, `modul-11-verification.md`), nur Lesearbeit: kein Spec-Edit, keine Korrektur. Der Bericht
setzt [die Nachschau](2026-12-03-slice-103-nachschau.md) fort; die Vorarbeit liegt in
`2026-12-02-slice-035-schlussfassung.md` und `2026-12-02-slice-037-schlussfassung.md`.

**Vorbehalt: gleiche Maschine, anderer Kontext.** Der Lauf ist ein Subagent der Maschine w2 in frischem Kontext; Bau,
Review und Verifikation von `slice-101` und `slice-102` und die erste Nachschau liefen auf derselben Maschine mit
demselben Modell. Ein blinder Fleck des gemeinsamen Modells kann allen Läufen entgehen (Modul 8). Kein Mensch hat
gelesen.

**Stand:** `a5b0c4f4` = `origin/main`, Arbeitsbaum `slice-103` auf diesem Stand. `slice-101` und `slice-102` liegen in
`done/`; der Start-Trigger des Plans (§4) ist erfüllt.

**Gegenstand:**

- (a) Der Ausgang der Befunde der Nachschau (Teil A: A-1 bis A-5, Teil B: B-1 bis B-7, B-13) an den Stellen, die
  `slice-101` und `slice-102` bauten.
- (b) Die Nacharbeit nach der Verifikation, die kein Lauf nachlas: bei `slice-101` die Commits für V-1 bis V-8 und V-10
  (`SPEC-239` Nr. 2 d) und e), `SPEC-119` Nr. 3, `SPEC-137` Nr. 11 c) (4), `SPEC-138` Nr. 5, `PSEUDO-E2E-019` und
  `-022`,
  `ARC-043`, `POL-E2E-034`); bei `slice-102` die sechs Commits nach der Verifikation (`c5ae454a`, `c651a447`,
  `e4dc68aa`, `4a594bcc`, `fdfc17a0`, `51a0fcdd`) mit `TargetRef.runDate`, `SPEC-231` „Wirkung“, `SPEC-506` Nr. 3,
  `SF-E2E-003` (3), Anwenderdoku, Nachzug von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md),
  `slice-131` und Roadmap.
- (c) `spec/architecture.md`, im Vorlauf nicht gelesen: die Stellen zu Provisionierungsauftrag (`ARC-005`, `ARC-043`),
  Bestandsaufnahme (`ARC-095`) und Quelle SAP SuccessFactors (`ARC-093`, `ARC-113`, `ARC-114`).

**Nicht Gegenstand:** Die Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und die
Abschwächungen für SAP SuccessFactors sind Entscheidungen des
Operators (Plan §1); der Bericht beschreibt sie, wo ein Befund an ihnen hängt.

**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Kein HIGH. Alle Befunde, die `slice-101` und `slice-102` bauen sollten, sind am Text behoben, angenommen
oder tragen einen benannten Träger (Tabelle unten); A-4 und B-5 stehen weiter offen beim Operator. Die Nacharbeit hat
zwei
neue MEDIUM erzeugt, beide am Port `TargetRef.runDate`: Der Tag wird je Aufruf gebildet, obwohl er den Versuch
bestimmen soll (F-1), und der Port-Vertrag sagt nicht, wer ihn bildet und woher das IAM-Modul der Provisionierung die
Zone erhält (F-2). Dazu kommen neun LOW und zwei INFO.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 2 | 9 | 2 |

Gezählt sind die Zeilen `F-n` unten (F-1 bis F-13); die Tabelle zu (a), die Negativbefunde und die Grenzen zählen nicht
(`grep -c '^\*\*F-[0-9]* '`: 13).

## (a) Ausgang der Befunde der Nachschau

Stelle am Stand `a5b0c4f4`; „Ausgang“ in den Wörtern des Plans (behoben, angenommen, weiter offen mit Träger).

| Befund | Stelle heute | Ausgang |
|---|---|---|
| A-1 einschränkendes Feld ohne Fall | `SPEC-239` Nr. 2 c) („auch ein einschränkendes Feld bleibt unverändert“), `PSEUDO-E2E-019` (h) und (i) mit Gegenprobe | behoben: (h) prüft Entzug neben Wert aus `restrictingFields`, kein Aufruf dafür, nie `VERIFIED`; die Mutation „Feld geändert oder geleert“ wird rot |
| A-2 `RECONCILING` und Übergänge ohne Vorbehalt | `SPEC-119` Nr. 3 (beide Übergänge nach `VERIFIED`, Versuche c), Wiederaufnahme ohne Schreiben), `SPEC-137` Nr. 11 c) (4), `SPEC-138` Nr. 5, `PSEUDO-E2E-019` (g) | behoben an der Zustandsmaschine und ihren Nachbarn; sieben Familienzeilen führen den Vorbehalt nicht (F-3) |
| A-3 Auslöser `lastVerified` und verschwundenes Konto | `PSEUDO-E2E-019` (j) (erster Auftrag ohne `lastVerified`), (k) (Deaktivieren und Entziehen bei verschwundenem Konto), (l) (`successfactors`) | behoben |
| A-4 Strenge ohne Satz im Lastenheft | `SPEC-239` Nr. 2 d); Lastenheft unverändert (Diff `8c08a1ce..a5b0c4f4` leer) | weiter offen, Träger der Operator ohne Kennung (F-11) |
| A-5 Policy verweigert, Eintrag fehlt, Teilausfall | `SPEC-239` Nr. 2 e) (1) bis (3), `PSEUDO-E2E-022` (a) bis (i), `POL-E2E-034` verweist | behoben; Lesehilfe zu e) (1) in F-12 |
| A-6 bis A-10 | — | nicht Gegenstand von `slice-101` (Closure), hier nicht neu gelesen |
| B-1 `endDate` als letzter Tag | `SPEC-505` Nr. 8 („angenommen, nicht belegt“), `SPEC-506` Nr. 5 a), Anleitung „einen Tag zu spät“, `SF-E2E-018` (1) | angenommen mit Träger [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Trigger „Test-Mandant“); der Widerspruch zwischen Nr. 8 und Nr. 5 ist aufgelöst |
| B-2 Uhr und Zone | Quelle: `SourceRequest.runDate`, `SourceRun.runDate`, `SPEC-359` Nr. 8; Connector: `TargetRef.runDate`, `SPEC-507` Nr. 4 | Quelle behoben; Connector mit zwei neuen Lücken (F-1, F-2) |
| B-3 Zusagen ohne Fall | `SF-E2E-018` (1), (3), (4), `-019` (1) bis (3), (6), (7), `-011`, `-015` | behoben: jede Mutation der Nachschau-Tabelle wird rot |
| B-4 mehrere Werte | `SPEC-506` Nr. 5 c) und d) („im Fall b) wie im Fall c)“), `SF-E2E-019` (2), (3) | behoben |
| B-5 Eintritt | `SPEC-506` Nr. 5 („auch `EmpEmployment.startDate` … vom vorrangigen“), `SF-E2E-019` (8) | Fassung nach [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b); die Lastenheft-Frage (O-1) steht in `slice-131`, weiter offen beim Operator |
| B-6 Reichweite der Ausnahme | `SPEC-358` Nr. 1, `SPEC-359` Nr. 7 a), `SF-E2E-019` (4), (5), (9) | behoben; der Name des Adapters ist vorbehalten (Voraussetzung ohne Satz im Lastenheft: F-8) |
| B-7 feste Eigenschaften | `SPEC-506` Nr. 3, Nr. 8, Nr. 9, `SPEC-505` Nr. 8, `THR-061`, Anleitung | behoben für `isECRecord`, `assignmentClass`, `endDate`; `User.isPrimaryAssignment` fehlt in der Fehlerregel (F-7); der Rest „verborgenes `endDate`“ ist akzeptiert, Träger `wave-008-release` |
| B-13 Wortlaut „erkennt nicht“ | `SPEC-453` Nr. 2 | akzeptiert (Lesehilfe), kein Träger nötig |

## Plan §2 und die Prüffragen

**Hält die Nacharbeit nach der Verifikation von `slice-101` gegen Text und Nachbarn?** Im Kern ja. Die Stellen der
sieben Commits `2e4ff6b4` bis `3015de32` sind
gegen `SPEC-137` Nr. 11, `SPEC-450` Nr. 2 g) und h), `SPEC-225` Nr. 8, `SPEC-210`, `SPEC-382` Nr. 7 und die Fälle
gelesen:

- `SPEC-239` Nr. 2 d) („Nötig ist die Auflösung jeder Form eines `TOKENIZED`-Attributs …“) und e) („Wo d) wiederholen
  lässt, geht (1) vor“) widersprechen sich nicht mehr (V-1 und V-8 sind behoben; `DETERMINISTIC` macht keine Auflösung
  nötig, Fall `PSEUDO-E2E-022` (g)).
- `SPEC-119` Nr. 3 („ein Auftrag, der allein Entzüge verlangt, aber eine Auflösung braucht, ist bei nicht auswertbarer
  Policy nie `VERIFIED` und wird wiederholt“) deckt sich mit `SPEC-239` Nr. 2 e) (2), `SPEC-382` Nr. 7 und
  `PSEUDO-E2E-018` (g) bis (i), `-022` (b); die Zählung (Entzug als Versuch, Policy-Fehler weder Versuch noch lesende
  Wiederholung) ist in allen Stellen dieselbe.
- Die Sicht folgt: Sequenz unter `ARC-005` und `ARC-043` führen „keine nötige Auflösung offen“ an beiden Kanten nach
  `VERIFIED` (V-7 behoben); der Prosa-Satz in `ARC-043` nennt nur c) und d) (F-4).
- Nicht gefolgt sind die Familienzeilen (F-3), obwohl die DoD „alle Stellen“ sagt.

**Hält die Nacharbeit von `slice-102` (`TargetRef`)?** Nicht ganz. Die Quelle ist stimmig: `runDate` steht in
`SourceRequest`, `SourceRun`, `SPEC-359` Nr. 8 und `SRC-CT-04` (kein eigener Takt). Der Connector hat zwei Lücken,
F-1 und F-2. Alle Stellen mit `TargetRef`, `readState`, `apply` und `listAccounts` in der Spezifikation sind gelesen:
`TargetRef` kommt in `ProvisioningTarget.readState`, `ProvisioningCommand.target` und `AccountListRequest.targetRef`
vor; `TargetReferences` (SPEC-501) nimmt `TargetAccess`, nicht `TargetRef`, und ist nicht berührt. Gegenprobe, dass kein
anderer Port `TargetRef` konstruiert: die Suche nach `TargetRef` und `runDate` in `spec/` und `docs/` findet keinen
weiteren Konstrukteur; welche Komponente `TargetRef` bildet, sagt keine Stelle (F-2).

**Zone des Mandanten gegen `SPEC-231`?** `SPEC-231` („für alle Mandanten gleich; die je Mandant zuletzt erfasste Zone …
weicht davon allein von einer Änderung bis zu ihrer Anpassung ab“) und `SPEC-339` Nr. 2 sind einander gleich;
`SPEC-358` Nr. 1 nennt `runDate` in der Zone des Mandanten und folgt ihnen. Anwenderdoku und Fall `SF-E2E-018` (2)
sagen es nicht gleich (F-5, F-6); die Zone des Mandanten liegt im IAM-Modul der Identität, die Provisionierung hat
keinen
Port dazu (F-2).

**`slice-131` bei drei Punkten?** Der Kopf ist nicht nachgezogen: „Beides“ und „die zwei Punkte“ stehen bei drei
Punkten, die Herkunft nennt O-1 und O-2 (F-9). DoD, §3 und §4 führen O-3.

## Befunde

Schema nach `.harness/skills/reviewer.md`. Träger: `slice-101` und `slice-102` sind geschlossen; als Träger kommen
allein eine Roadmap-Zeile mit Kennung und Trigger, ein bestehender Lastenheft-Slice (`slice-126` bis `slice-129`,
`slice-131`) oder ein neuer Slice (w1 vergibt) in Frage.

**F-1 MEDIUM** | quelle: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Nachzug „`TargetRef` den
Tag des Versuchs“), `SPEC-507` Nr. 4 | verifizierbar: nein |
klasse: Zusage „je Versuch“ mit Bildung „je Aufruf“

- pfad: `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` · „`TargetRef` den Tag des Versuchs (`runDate`)“;
  `spec/specification.md` · „mit dem Tag des Versuchs als `runDate`: `TargetRef.runDate` bildet das Framework je
  Aufruf“ (`SPEC-507` Nr. 4); „Tag des Versuchs“ (`SPEC-505` Nr. 6).
- befund: Ein Versuch ruft den Connector mehrfach (`readState` für den Vorab-Abgleich, `apply`, `readState` zur
  Verifikation), ein Reconciliation-Lauf liest erneut. Die Spezifikation nennt den Tag den des Versuchs, bildet ihn aber
  „je Aufruf“ aus `Clock`; für die Quelle ist der Tag dagegen im `SourceRun` festgehalten und wird beim erneuten Lesen
  wieder übergeben (`SPEC-358` Nr. 1, `SPEC-359` Nr. 8). Für den Connector steht nirgends, dass `runDate` über die
  Aufrufe
  eines Versuchs gleich bleibt. `SF-E2E-018` (7) prüft einen Aufruf um 00:30 Ortszeit.
- Wirkung: Ein Auftrag schreibt um 23:59 an den `User` des vorrangigen Verhältnisses (`apply`), die Verifikation liest
  um
  00:01 mit dem neuen Tag und wählt den `User` eines anderen Verhältnisses; das Lesen weicht ab, es folgt ein erneutes
  `apply` auf den anderen `User`, und die Werte stehen an zwei Benutzern. Kein Fall führt einen Versuch über
  Mitternacht.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Architect: Tag je Versuch festhalten oder die Aufrufe eines Versuchs mit
  demselben Tag bilden; ein Fall über Mitternacht in `SPEC-508`).

**F-2 MEDIUM** | quelle: `SPEC-450` Nr. 2 (Typen), `SPEC-231`, `SPEC-339` Nr. 2, `SPEC-110` | verifizierbar: ja
(Lektüre, Zählung `grep`) | klasse: Port-Änderung ohne Vertrag der Bildung

- pfad: `spec/specification.md` · „TargetRef    { tenantId, targetId, mappingVersion, mapping: TargetMapping, access:
  TargetAccess, runDate }“ (`SPEC-450` Nr. 2); „des `runDate` von Quelle und Connector (SPEC-358 Nr. 1, SPEC-450 Nr. 2)“
  (`SPEC-231`); „jede Transaktion liest sie dort“ (`SPEC-339` Nr. 2).
- befund: (a) `SPEC-450` Nr. 2 führt `runDate` als Feld, sagt aber nicht, was es ist und wer es bildet; `SPEC-231`
  verweist
  dorthin, und der Satz steht allein in `SPEC-507` Nr. 4, einer Stelle für einen Connector. Die Familien (Keycloak,
  SCIM,
  LDAP, Cloud, JDBC, Active Directory) nehmen dasselbe `TargetRef` entgegen, ohne dass der Vertrag ihnen sagt, dass sie
  `runDate` nicht auswerten; kein Fall von `TGT-CT-01` bis `-14` nennt es (die Suche nach `runDate` in den Zeilen
  `TGT-CT` ist leer; für die Quelle prüft `SRC-CT-04` den Takt). (b) „In der Zeitzone des Mandanten“ steht in
  `iam_tenant_time_zone` des Moduls `open-iam-identity` (`SPEC-339` Nr. 2); `open-iam-provisioning`, das `TargetRef`
  bildet, hängt von IAM-API, IAM-Domain und BLF-Ports ab (`SPEC-110`), und kein Port führt die Zone dorthin (die Suche
  nach `Zeitzone` in `spec/specification.md` findet die Zone des Mandanten nur in den Abschnitten der Identität):
  dieselbe
  Lücke wie V-1 der Verifikation von `slice-102`, an der Stelle des Frameworks statt des Connectors. (c) Für
  `listAccounts` (Bestandsaufnahme, `AccountListRequest.targetRef`) und die Drift-Prüfung gibt es keinen „Versuch“;
  welchen
  Tag `TargetRef` dort trägt, steht nicht da; der Befund I-3 der Closure von `slice-102` führt es als offen.
- Wirkung: Der Aufbau des Frameworks entscheidet die Zone und den Weg dahin selbst (Systemzone, `LIFECYCLE_TIME_ZONE`
  der
  Instanz oder ein eigener Zugriff auf die Tabelle); ein Connector, der `runDate` ignoriert, und einer, der es
  auswertet,
  sind beide vertragskonform.
- Träger-Vorschlag: neuer Slice, w1 vergibt (Architect: Typ in `SPEC-450` mit Bildung, ein Port für die Zone, ein
  Vertragsfall `TGT-CT`; `listAccounts`); gemeinsam mit F-1.

**F-3 LOW** | quelle: Plan `slice-101` §2 (Punkt 2: „Alle Stellen … führen den Vorbehalt … oder verweisen auf
`SPEC-239` Nr.
2 d)“) | verifizierbar: ja | klasse: DoD-Zeile „alle Stellen“ gegen Zählung

- pfad: `spec/specification.md` · „Lesen; entspricht der Istzustand dem Sollzustand, `VERIFIED`“ (`SPEC-145`, Zeile
  `attributeOrValueExists`, `noSuchAttribute`).
- befund: Sieben Zeilen der Fehlerklassen der Familien lassen `VERIFIED` aus „Zustand bereits erreicht“ und
  „entspricht der
  Istzustand dem Sollzustand“ folgen, ohne den Vorbehalt und ohne Verweis auf `SPEC-239` Nr. 2 d): `SPEC-135` (1),
  `SPEC-139` (1), `SPEC-143` (1), `SPEC-145` (2), `SPEC-147` (1), `SPEC-149` (1) (`grep` auf „Zustand bereits erreicht“
  mit `VERIFIED`: sieben Zeilen, keine nennt `SPEC-239`). Die Verifikation führte in ihrer Grenze, nicht jede Zeile in
  den Familienabschnitten sei neu gelesen, und zugleich unter „gesucht, nicht gefunden“ eine Stelle mit `VERIFIED` ohne
  Vorbehalt; beides zugleich trägt nicht, und die Closure hakte die DoD-Zeile auf diesen Stand.
- Wirkung: Die Zeilen sind Eingang der Zustandsmaschine nach `SPEC-119`, die den Vorbehalt führt; ein Aufbau, der die
  Zeile
  einer Familie wörtlich liest, endet `VERIFIED` bei offener Auflösung. Erreichbar ist es kaum (die Fälle „bereits
  erreicht“ sind Zuordnungen und Anlagen, die bei nicht verfügbarem Tresor nicht gesendet werden), deshalb LOW.
- Träger-Vorschlag: neuer Slice, w1 vergibt (je Familie ein Verweis auf `SPEC-119` Nr. 3); gemeinsam mit F-4.

**F-4 LOW** | quelle: `v7.0.0` · `regelwerk/modul-03-spec.md` (Sicht folgt der Technik) | verifizierbar: nein |
klasse: Sicht nennt weniger als die Technik

- pfad: `spec/architecture.md` · „Bei nicht verfügbarem Tresor gilt“ (`ARC-043`, Absatz nach dem Zustandsdiagramm).
- befund: Der Absatz nennt `SPEC-239` Nr. 2 c) und d) („`VERIFIED` nie, solange eine nötige Auflösung fehlt“);
  `SPEC-119`
  Nr. 3 sagt „weder wegen des Tresors noch wegen der Policy (SPEC-239 Nr. 2 d) und e))“, und beide Kanten des Diagramms
  tragen „keine nötige Auflösung offen“ allgemein. Die Quarantäne mit `MAPPING_VIOLATION` nach e) (1) und das
  Wiederholen bei nicht auswertbarer Policy nach e) (2) stehen in der Sicht nicht; die Kante „temporärer Fehler,
  Zielwirkung allein ausgeführter Entzüge“ trägt den Policy-Fall ohne Namen.
- Träger-Vorschlag: neuer Slice, w1 vergibt, mit F-3.

**F-5 LOW** | quelle: Konvention: `docs/user` folgt der Spezifikation; `SPEC-358` Nr. 1 | verifizierbar: ja |
klasse: Anwenderdoku nennt die andere Zone

- pfad: `docs/user/ziele-und-quellen.md` · „(vor dem Tag des Laufs in der Zeitzone der Installation)“.
- befund: Die Anleitung rechnet „beendet“ in der Zone der Installation, `SPEC-358` Nr. 1 und `SPEC-507` Nr. 4 in der
  Zone
  des Mandanten (`SPEC-231`: beide gleich, außer nach einer Änderung bis zu ihrer Anpassung). Der Satz der Doku ist die
  Lesart, die `slice-131` bei O-3 als Option 2 führt, und gilt damit ausgerechnet nach der Änderung der Zone nicht.
- Träger-Vorschlag: neuer Slice, w1 vergibt, mit F-2 (nach der Entscheidung zu O-3 in `slice-131` ohnehin zu lesen).

**F-6 LOW** | quelle: `SPEC-231`, `SPEC-339` Nr. 2 | verifizierbar: nein | klasse: Aufbau eines Falls gegen die
Lage, die die Spezifikation zulässt

- pfad: `spec/specification.md` · „in der Zeitzone des Mandanten `Europe/Berlin`, `LIFECYCLE_TIME_ZONE` noch `UTC`
  (Änderung nicht angepasst; in UTC noch der Vortag)“ (`SF-E2E-018` (2)).
- befund: Nach `SPEC-231` weicht die Zone des Mandanten von `LIFECYCLE_TIME_ZONE` allein ab, wenn die Konfiguration
  geändert und der Mandant noch nicht angepasst ist: Die Zone des Mandanten ist dann die alte, die Konfiguration die
  neue. „Mandant `Europe/Berlin`, Konfiguration noch `UTC`“ beschreibt die umgekehrte Richtung (Konfiguration vor der
  Zone des Mandanten); der Fall ist so nicht herzustellen, oder „noch“ meint eine Änderung von `Europe/Berlin` nach
  `UTC`, die der Satz nicht sagt. Das Orakel (2) („nach dem Ortstag des Mandanten“) trennt die beiden Lesarten von O-3
  nur,
  wenn die Abweichung herstellbar ist.
- Träger-Vorschlag: neuer Slice, w1 vergibt, mit F-2.

**F-7 LOW** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b),
`SPEC-506` Nr. 3, Nr. 4 und Nr. 9 | verifizierbar: ja | klasse: Regel für feste Eigenschaften unvollständig

- pfad: `spec/specification.md` · „Dasselbe gilt für die festen Eigenschaften `isECRecord`, `assignmentClass` und
  `endDate`
  von `EmpEmployment`“ (Nr. 3); „den festen Eigenschaften nach Nr. 3 bis 5 (`isECRecord`, `assignmentClass`, `endDate`,
  `User.isPrimaryAssignment`)“ (Nr. 9).
- befund: Nr. 9 führt vier feste Eigenschaften und verlangt das Ansichtsrecht auf alle; die Fehlerregel in Nr. 3
  („Fehlen
  sie in den Metadaten oder in einer Antwort … `SOURCE_UNAVAILABLE`“) nennt drei. Fehlt `User.isPrimaryAssignment`
  oder ist
  es ohne Ansichtsrecht verborgen, gilt für jede Person mit mehreren laufenden Verhältnissen „keines allein bestimmt“,
  und
  ihr Datensatz trägt `defect`: kein Fehler, kein Bericht, dauerhaft `INVALID` (kein Verlust, aber ein ausbleibender
  Abgleich); `SF-E2E-018` (5) nennt die drei.
- Träger-Vorschlag: bestehender Lastenheft-Slice `slice-131` (O-2 nennt `User.isPrimaryAssignment` unter den festen
  Eigenschaften; die Spec-Folge nach der Freigabe liest die Fehlerregel mit).

**F-8 LOW** | quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), `SPEC-358` Nr. 1 |
verifizierbar: nein | klasse: Ausnahme hängt an einer Voraussetzung, die nur das Ziel nennt

- pfad: `spec/lastenheft.md` · „Voraussetzung ist, dass keine eigene Implementierung unter dieser Zielart angebunden
  wird“ ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a));
  `spec/specification.md` · „die `adapterType` der ausgelieferten Adapter sind ihnen vorbehalten“
  (`SPEC-358` Nr. 1).
- befund: Die Ausnahme für `defect` (Austritt trotz abgewiesenem Datensatz) gilt „allein beim ausgelieferten Adapter
  `successfactors`“ und hängt damit am Namen. Für das Ziel sagt das Lastenheft ausdrücklich, ein eigener Connector unter
  der vorbehaltenen Zielart werde nicht erkannt (Voraussetzung); für die Quelle steht dieser Satz in
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) nicht, obwohl die Ausnahme an
  ihm
  hängt (Ausnahme „für den Adapter von SAP SuccessFactors“).
- Träger-Vorschlag: bestehender Lastenheft-Slice `slice-131` (als weiterer Punkt, oder die Frage an den Operator in der
  Closure) oder neuer Slice, w1 vergibt.

**F-9 LOW** | quelle: Modul 5 §Ziel-Form: Slice (Kopf nach Diff und DoD) | verifizierbar: ja | klasse: Kopf des Plans
hinter
Diff und DoD

- pfad:
  `docs/plan/planning/in-progress/slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md` ·
  „Beides ist eine Änderung des Lastenhefts“; ebenda · „über die zwei Punkte hinaus“; ebenda · „einen der zwei Punkte
  zurück“.
- befund: Ziel, „Ausdrücklich NICHT“ und Rückführung nennen zwei Punkte, DoD, §3 und §4 führen drei (O-1, O-2, O-3);
  „Herkunft“ nennt B-5, B-7, F-3 und F-4 und „die Fragen heißen … O-1 und O-2“, die Herkunft von O-3 (Verifikation V-3)
  fehlt.
- Träger-Vorschlag: bestehender Slice `slice-131` (Kopf nachführen; offen, wird nicht gearbeitet, bevor der Operator
  entscheidet).

**F-10 LOW** | quelle: Modul 5 §Offene Risiken werden bei Closure aufgelöst | verifizierbar: ja | klasse: Ausgang mit
Träger
ohne Zeile

- pfad: `docs/plan/planning/done/slice-102-successfactors-befunde-ohne-traeger.md` · „I-3 (Tag des Versuchs bei
  `listAccounts` und `readState`): **weiter offen**, Träger `wave-006-adapter` (im Bau)“.
- befund: Die Roadmap-Zeile `wave-006-adapter` führt `slice-037` V-5, L4, L5, `slice-102` O-1 bis O-3 und die Prüffälle
  `SF-E2E-001` bis `-019`, nicht I-3 und keinen Trigger dafür (Suche nach „Tag des Versuchs“ und „I-3“ in der Roadmap:
  leer). „Im Bau“ ist kein Trigger.
- Träger-Vorschlag: Roadmap-Zeile `wave-006-adapter` mit Kennung I-3 und Trigger „der Slice von
  `open-iam-source-successfactors` bzw. des Connectors geht nach `in-progress/`“, oder in den Slice zu F-2.

**F-11 LOW** | quelle: Modul 4 (Ausgang „offen“ braucht einen Träger), Plan `slice-101` §6 | verifizierbar: nein |
klasse:
Träger ohne Kennung

- pfad: `docs/plan/planning/done/slice-101-tresorausfall-zaehler-und-kriterium.md` · „Das ist ein Träger ohne Kennung,
  ausdrücklich so vom Operator vorgegeben“.
- befund: Die Lesart-Frage zu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (A-4) steht weiter offen;
  ihr Träger ist die Antwort des Operators, ohne Slice, ohne
  Roadmap-Zeile, ohne Eintrag im Register. Die Closure sagt, der Operator habe es so vorgegeben; ein Leser, der die
  Closure-Notiz nicht kennt, findet die Frage nicht, und sie endet mit dem Archiv der Welle.
- Träger-Vorschlag: bestehender Lastenheft-Slice `slice-126` (berührt
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)) oder Roadmap-Zeile mit Kennung und
  Trigger „Antwort des Operators“.

**F-12 INFO** | quelle: Maintainability | verifizierbar: nein | klasse: Lesehilfe an einer Ausnahme

- pfad: `spec/specification.md` · „steht nicht aus im Sinn von SPEC-137 Nr. 11 c) (1)“ (`SPEC-239` Nr. 2 e) (1)).
- befund: Die Ausnahme nennt c) (1); die operative Bestimmung von „ausstehend“ steht in c) (3) (das Lesen zeigt einen
  Entzug
  in `differences`, der nicht in `rejectedRevocations` steht). Ein unterbliebener Entzug (Fall `PSEUDO-E2E-022` (h))
  wäre
  nach (3) ausstehend; e) (1) geht vor, weil der Auftrag hier nicht `PERMANENT` vom Connector ist. Der Wortlaut sagt es
  nicht; gemeint ist erkennbar, dass e) (1) vorgeht.

**F-13 INFO** | quelle: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (Status `Proposed`) |
verifizierbar: ja | klasse: ADR nennt die Stellen nicht, die sie
schärft

- pfad: `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` · „**Schärft:**“.
- befund: Das Feld nennt `SPEC-505` bis `SPEC-509`, `SPEC-358`, `SPEC-225`, `SPEC-452`; die Konsequenz führt jetzt
  `TargetRef`
  (`SPEC-450` Nr. 2), die Zone (`SPEC-231`) und `SPEC-359` Nr. 7 a) und Nr. 8, ohne dass sie im Feld stehen. Träger ist
  `slice-120` (offen), dessen DoD sie nennen sollte; die Konsequenz zählt „Drei Stellen“, die Aufzählung nennt vier
  Typen
  (`IdentitySource`, `MappingCheck`, `TargetPair`, `TargetRef`), die zwei erste in einer Stelle des Ports.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: `spec/specification.md`, `spec/architecture.md`, Lastenheft | geprüft, ohne Befund (kein Verweis auf ADR, Slice, Welle, Hash in der Sicht; in der Spezifikation keine in den geänderten Zeilen) |
| Lastenheft | unverändert (Diff `8c08a1ce..a5b0c4f4` leer für [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) |
| `SPEC-239` Nr. 2 d) und e) gegeneinander und gegen `SPEC-137` Nr. 11 c) (1), (3), (4) | geprüft, ohne Befund (außer der Lesehilfe F-12) |
| `PSEUDO-E2E-018`, `-019`, `-022` gegen `SPEC-119` Nr. 3, `SPEC-210`, `SPEC-382` Nr. 7 | geprüft, ohne Befund (Zählung stimmt in allen) |
| `PSEUDO-E2E-001` bis `-022`, `SF-E2E-001` bis `-019`: Doppelungen | `uniq -d` leer, 22 bzw. 19 Zeilen |
| `SPEC-506` Nr. 4, Nr. 5 a) bis e) gegen [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) und c) | geprüft, ohne Befund (B-4 und B-5 behoben) |
| `SF-E2E-002`, `-003` (3), `-018`, `-019`: Zuordnung der Orakel | Ziffern ordnen je Ablauf zu; geprüft, ohne Befund |
| `SPEC-507` Nr. 5, `SPEC-225` Nr. 8 und `PSEUDO-E2E-019` (l) für `DISABLED` | geprüft, ohne Befund (kein `apply`, kein `readState`) |
| `TargetReferences` (`SPEC-501`) | nimmt `TargetAccess`, nicht `TargetRef`; von `runDate` nicht berührt |
| `docs/user/betrieb-rechte-im-ziel.md` (feste Eigenschaften) | nennt vier Eigenschaften und „scheitert der Lauf“ für jede; die Spezifikation nennt drei (F-7) |
| `docs/user/ziele-und-quellen.md`, Absätze zu Policy und Rückführung | geprüft, ohne Befund (decken sich mit `SPEC-119` und `SPEC-239` Nr. 2 e)) |
| `spec/architecture.md`: `ARC-095`, `ARC-113`, `ARC-114`, Abschnitt „Führende Quellen“ | geprüft, ohne Befund (Sicht führt `runDate` nicht; Komponenten und Grenzen stimmen mit `SPEC-358` und `SPEC-507`) |
| Zeitraum zwischen den Commits der Nacharbeit: `make docs-check-host` | grün auf `a5b0c4f4` (0 Befunde) |
| Zusagen der Closure-Notizen (`slice-101`, `slice-102`) zu Register und Paarungen | nicht neu geprüft (Verifikation und Closure) |

## Grenzen

- Nur Lesearbeit am Stand `a5b0c4f4`; `make gates` und die Durchstiche nicht gefahren (nur Markdown), Docker nicht
  gestartet. Gefahren ist `make docs-check-host`.
- Die Fälle `PSEUDO-E2E` und `SF-E2E` sind Szenarien ohne Code; Mutationen sind gelesen, nicht gefahren.
- `spec/architecture.md` ist nur an den Stellen gelesen, die Provisionierungsauftrag, Bestandsaufnahme und die Quelle
  SAP
  SuccessFactors nennen (Abschnitte zu `ARC-005`, `ARC-043`, `ARC-093`, `ARC-095`, `ARC-113`, `ARC-114`); der Rest
  (rund 3 900 Zeilen, nach dem Vorlauf stark gewachsen) ist nicht gelesen.
- Die Prüfung der Sieben Familienzeilen (F-3) liest die Zeilen, nicht jede Zielfamilie auf einen Pfad zum Vorbehalt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 9 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage „je Versuch“ mit Bildung „je Aufruf“ · Port-Änderung ohne Vertrag der Bildung ·
DoD-Zeile „alle Stellen“ gegen Zählung · Sicht nennt weniger als die Technik · Anwenderdoku nennt die andere Zone ·
Aufbau
eines Falls gegen die Lage, die die Spezifikation zulässt · Regel für feste Eigenschaften unvollständig · Ausnahme hängt
an einer Voraussetzung, die nur das Ziel nennt · Kopf des Plans hinter Diff und DoD · Ausgang mit Träger ohne Zeile ·
Träger ohne Kennung.

**Zur Beobachtung `BEO-ALL/korrektur-erzeugt-neue-luecke`:** F-1 und F-2 sind Lücken, die die Korrektur von V-1
(`TargetRef.runDate`, `c5ae454a`) selbst erzeugt; sie lösen die Lücke „Zone dem Connector nicht zugänglich“ in „Zone dem
Framework nicht zugänglich“ auf. `slice-102` steht in dieser Beobachtung schon mit V-1, V-4 bis V-6; ob daraus eine
weitere Datei wird, entscheidet der Slice, der diesen Befund schließt.

## Verdikt

**HIGH:** keines. Plan §4: Der Slice geht nicht nach `open/`.

**Annehmbar:** Die Befunde der Nachschau an den Stellen, die `slice-101` und `slice-102` bauten, sind behoben oder
angenommen, A-4 und B-5 (O-1) stehen weiter beim Operator. **Nicht annehmbar ohne Folgearbeit:** F-1 und F-2, bevor
`wave-006-adapter` `TargetRef.runDate` baut oder `open-iam-source-successfactors` und der Connector auf `runDate` gebaut
werden.

**Übergabe:** an den Planner (Träger je Befund, oben; zwei neue Slices: F-1 und F-2 zusammen, F-3 bis F-6 zusammen) und
an den Architect (F-1, F-2); an den Operator A-4 und O-1 bis O-3 (unverändert offen). Dieser Bericht ersetzt keine
Verifikation von `slice-103`.

# Review-Report: slice-558 — 2026-12-19 (gemeinsames Review ADR-0129 bis ADR-0132 mit ihren Spec-Sätzen)

**Review-Art:** Spec-Review (MR-005) und Design-Review, gemeinsam. Geprüft werden vier ADRs mit ihren Spec-Sätzen und
der Lastenheft-Patch zu [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md). Grundlage
ist die Regel, dass eine ADR erst nach dem Review mit ihrem Spec-Entwurf angenommen wird. Parallele ADRs werden dabei
gegeneinander gelesen. Unabhängiger Lauf in frischem Kontext, eine Runde. Blockierend ist allein, was fail-open, falsch
oder unprüfbar ist: ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne
Prüfform. Alles Übrige geht an den Verfasser oder einen Folge-Slice.

**Gegenstand** (Zweig `slice-558`, Arbeitsbaum `open-iam-558`, Stand `cc27da14d`; keiner der Commits liegt auf `main`):

1. `67e4185c9`: Spec-Sätze zur angenommenen
   [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md).
2. `7dc470431`: Korrekturen der Spec-Sätze zur angenommenen
   [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) nach dem Nachreview
   `2026-12-19-slice-558-nachreview-adr-0130-spec.md`. Dazu der Referenz-Nachzug in `d3fbdff9f`.
3. [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (`Proposed`) mit dem Spec-Entwurf
   `425425d27` (SPEC-994 u. a.). Dazu der nicht angewandte Lastenheft-Patch
   `scratchpad/lh/lastenheft-bestaetigung.patch` mit Ergebnisdatei und Begründung im Scratchpad des Auftraggebers. Die
   Vorrunden stehen in `2026-12-19-slice-558-review-adr-0131.md`.
4. [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (`Proposed`)
   mit dem Spec-Entwurf `d3ad7e6b9` und dem Zusatz `cc27da14d`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) · **Modell:** claude-opus-5-5 · **Datum:**
2026-12-19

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

- ADRs: [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) und
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), je
  vollständig. Dazu [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (Wachsen,
  Lesen, Ersatz) und [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
- Lastenheft: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis l),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis m),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Patch und Ergebnisdatei (Version
  0.110.0) zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m) gelesen, samt Kriterien
  und Glossar.
- Spezifikation am Stand `cc27da14d`:
  - SPEC-402 Nr. 1, 2, 5 bis 9;
  - SPEC-441 Nr. 4 g) und `PERS-CT-29`;
  - SPEC-125 e) bis g);
  - SPEC-423 Nr. 4 und 5, SPEC-424 Nr. 1 bis 6;
  - SPEC-356 Nr. 4 bis 7, SPEC-357 Nr. 2 und 4, SPEC-362 Nr. 4, SPEC-365 Nr. 4;
  - SPEC-403, SPEC-994, SPEC-348 Nr. 1 und 8, SPEC-383, SPEC-041 f) und g);
  - SPEC-446 Nr. 2, SPEC-082 (`ARCH-NEG-41`, `ARCH-NEG-42`), SPEC-057 (`SEC-53`).
- Bestand: Schemaressourcen `META-INF/open-iam/schema/` der Module `open-iam-access` und `open-iam-identity`.
- Vorherige Findings: Nachreview der Sätze zu
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (H-1 bis H-4, M-1 bis M-4, L-1
  bis L-3, I-1, I-2); Review und Nachschau der
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (T-1 bis T-10, P-1, P-2, N-1 bis
  N-3).

---

## Findings

Form je Finding nach dem §Output-Schema des Skills, als Liste statt Tabelle, damit keine Zeile 120 Zeichen
überschreitet. Die Kennung nennt den Gegenstand (G1 bis G4).

### Gegenstand 1 — Spec-Sätze zu ADR-0129 (`67e4185c9`)

#### G1-H1 — HIGH (Lücke der angenommenen ADR; Weg über den Architect; für den Commit nicht blockierend)

- **kategorie:** HIGH
- **quelle:** [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 7 (Grundsatz
  „jedes Modul gebunden, das Folgen trägt“ gegen Kriterium a));
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten);
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) über
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a)
- **pfad:** `spec/specification.md` · „führt sie eines vom Typ `account`, der von `open-iam-provisioning`“ (SPEC-125 g)
  (8))
- **befund:**
  - Die Bindung verlangt den Teilnehmer von `open-iam-provisioning` nur, wenn der Mandant ein Objekt `account` führt.
    Offene Provisionierungsaufträge und `AccountCreation` bestehen auch ohne jedes `account`, etwa vor dem ersten
    `VERIFIED` eines Ziels. Ihr Verwerfen ist eine Folge der Löschung (SPEC-125 e)).
  - Ablauf: P löscht im Verlustfenster eine Identität mit offenem Auftrag. Restore. Ein Prozess ohne
    `open-iam-provisioning` (SPEC-428 Nr. 8) wendet den Eintrag an; die Bindungsprüfung lässt ihn zu, weil kein
    `account` besteht. Das Objekt ist danach fort, der Auftrag bleibt mit den Attributwerten der gelöschten Identität
    offen. Ein späterer Prozess mit dem Modul findet keinen Eintrag mehr, denn das Objekt fehlt.
  - Folge 1: Die Werte der gelöschten Identität bleiben in Aufträgen. Der Payload-Scanner nach SPEC-125 d) findet sie.
  - Folge 2 mit [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md):
    Das Verwerfen ist ein Weg der Schutzlage. Endet der Auftrag später auf einem anderen Weg, vereinigt dieser Weg seine
    eigenen `causes` und nicht `unknown`. P ist danach nicht Urheber der Schutzlage.
- **verifizierbar:** ja — Fall: Mandant ohne `account` mit offenem Auftrag zu O; Löschprotokoll mit O; Initialisierung
  durch einen Prozess ohne `open-iam-provisioning`. Erwartet ist `PORT_NOT_CONFIGURED`.
- **klasse:** Urheber gehen verloren · Quantor (Bindungskriterium enger als sein Grundsatz). Verlangt ist die volle
  Abdeckung: Für jedes Modul ist die Pflicht an seine eigenen Datensätze zu knüpfen, nicht an einen Objekttyp (bei
  `open-iam-provisioning` Aufträge, `AccountCreation`, Freigaben zum Löschen). Der Spec-Satz gibt die ADR treu wieder.
  Die Korrektur gehört in eine Folge-Entscheidung;
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) ist `Proposed`
  und kann sie aufnehmen, weil sie den Weg der Schutzlage einführt.

#### G1-L1 — LOW

- **kategorie:** LOW
- **quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 (einziger
  Schreiber)
- **pfad:** `spec/specification.md` · „jeder nicht beendete Zugriffsdatensatz der Identität (`LIFECYCLE`) bzw. zum
  Zielobjekt (`TARGET_DELETED`) ebenso“ (SPEC-125 g) (2))
- **befund:** „ebenso“ lässt sich als „ebenso über die Zuweisungsschranke“ lesen. SPEC-424 Nr. 1 g) (4) und SPEC-125 g)
  (9) nennen den Schreiber der Zugriffsdatensätze. `ARCH-NEG-41` fängt den Bau nach der falschen Lesart.
- **verifizierbar:** ja — `make architecture-check` nach dem Bau
- **klasse:** Einzelschreiber-Wegeliste (zwei Lesarten ohne Schutzwirkung)

### Gegenstand 2 — Korrekturen zu ADR-0130 (`7dc470431`, Nachzug `d3fbdff9f`)

**Ausgang je Finding des Nachreviews:**

| Finding | Ausgang |
|---|---|
| H-2 | geschlossen: `SEC-53` (g) mit Angebot zu R und Vorschlag zu R2, Orakel `Offers` `unknown`, rote Mutation |
| H-3 | geschlossen: (h) mit vorgemerktem Zugriff von U (`max` an I_U) bzw. am Zielobjekt (`max` an T) |
| M-1 | geschlossen: (a) „entfallen lässt“, (b) bis (e) in SPEC-424 Nr. 1 g) und SPEC-362 Nr. 4 e) |
| M-2 | geschlossen: `causes` an `AccessGate`, `firstActivation`, `exit` und `replayDeletion` |
| M-3 | geschlossen für Zonen, Konstante, Java und Ressourcen; neuer Befund aus der Korrektur: G2-H1 |
| M-4 | geschlossen: Referenz-Nachzug SPEC-082 (`d3fbdff9f`); k), l) und ARC-004 im `Schärft:` von G4 |
| L-1 | geschlossen |
| L-2 | geschlossen: zwei Mandanten in `PERS-CT-29` |
| L-3 | geschlossen: „die eine Kantenmenge (Quelle, R)“ mit SPEC-253 Nr. 2 |

#### G2-H1 — HIGH (blockierend: falsch)

- **kategorie:** HIGH
- **quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 (erlaubte
  Orte: Paket des Schreibers und Schemadeklaration des Moduls);
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1
- **pfad:** `spec/specification.md` · „das Paket der Schemadeklaration `io.github.pt9912.openiam.iam.access.schema`, je
  als Pfadteil mit abschließendem Trennzeichen“ (`ARCH-NEG-41`, ebenso `ARCH-NEG-42`)
- **befund:** Die Korrektur nimmt Ressourcen in den Scan. Die Schemadeklaration eines Moduls ist nach SPEC-446 Nr. 2
  aber eine Ressource unter `META-INF/open-iam/schema/<Artefaktname>.yaml`, kein Kotlin-Paket. Im Bestand führt
  `open-iam-access.yaml` die Tabelle `iam_access_grant` samt Indexnamen, `open-iam-identity.yaml` `iam_source_link`. Ein
  Bau nach SPEC-446 meldet so an der erlaubten Schemadeklaration einen Befund. Wer das Gate grün halten will, muss von
  SPEC-446 abweichen. Das Beispiel „die Schemadeklaration bleibt ohne Befund“ ist mit der Zone nicht erfüllbar.
- **verifizierbar:** ja — `make architecture-fixtures` mit der Ressource `META-INF/open-iam/schema/open-iam-access.yaml`
  als Beispiel am erlaubten Ort
- **klasse:** Wächter-Rand (Wiederholung; Zone ohne Befund passt nicht zum Ort, den die Spezifikation festlegt)

### Gegenstand 3 — ADR-0131, Spec-Entwurf `425425d27` und Lastenheft-Patch

#### G3-H1 — HIGH (blockierend: fail-open unter Nebenläufigkeit, Aufrufer ohne Vertrag)

- **kategorie:** HIGH
- **quelle:** [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 6 und Fitness
  Function („`lock` auf einen Träger wartet auf einen offenen `unite`“)
- **pfad:** `spec/specification.md` · „zuletzt jeden Träger des Gegenstands exklusiv in `StandCauseStore`“ (SPEC-994 Nr.
  6) gegen `StandCauseStore { unite … read … recordSetup … confirm … eraseTenant }` (SPEC-441 Nr. 4 g))
- **befund:**
  - Der Port hat keine Sperroperation, und `read` kennt keinen Modus. Damit sagt kein Vertrag zu, dass die Freigabe die
    Träger exklusiv hält und ein `unite` darauf wartet. Auch `confirm` nimmt keinen erwarteten Stand.
  - Ablauf: `approve` bildet den Digest neu. Danach entfernt eine entziehende Instanz mit `unknown` eine Relation der
    Kantenmenge, gibt einen `max`-Platz frei und vereinigt `unknown`; das Flag war schon gesetzt. Dann ersetzt `confirm`
    `unknown` durch V und F. Die Änderung nach der Vorschau ist bestätigt, obwohl niemand sie gesehen hat (A2-Muster).
  - Ebenso verliert ein `confirm` als Lesen-Ändern-Schreiben einen gleichzeitig vereinigten Eintrag W.
  - Die Serialisierung, auf die Nr. 6 sich stützt, hat keinen Träger im Vertrag.
- **verifizierbar:** ja — Vertragsfall: offener `unite` auf einem Träger, gleichzeitig Sperre und `confirm`; erwartet
  Warten bzw. `CONFLICT`
- **klasse:** Nebenläufigkeit · Aufrufer ohne Vertrag (Wiederholung, T-4 der Vorrunde am ADR geschlossen, im Port nicht)

#### G3-H2 — HIGH (blockierend: Zusage ohne Prüfform)

- **kategorie:** HIGH
- **quelle:** [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Fitness Function; Skill
  §Spec-Review Prüffrage 4
- **pfad:** `spec/specification.md` · SPEC-994 Nr. 1 bis 10 ohne Nummer „Nachweis“; `PERS-CT-29` ohne `confirm`;
  „`CAU-E2E-22`“ (SPEC-402 Nr. 2)
- **befund:**
  - `confirm` ist der einzige Weg, der `unknown` entfernt. Kein Vertragsfall hält, dass er allein `unknown` ersetzt, W
    stehen lässt, `confirmedFrom` setzt und im Mandanten bleibt. `PERS-CT-29` nennt `confirm` nicht.
  - Ohne Kennung an einem definierten Ort sind die Fälle der Fitness Function: Ausschlüsse nach Nr. 5, Rechte der
    Vorschau, Nebenläufigkeit, bestätigt ab Version, Angebotslage, Mandant und Durchstich nach Restore.
  - `CAU-E2E-22` prüft nach SPEC-402 Nr. 6 allein, dass V bzw. F danach abgewiesen werden. Dass er nicht ausgeschrieben
    ist, ist bekannt.
  - Die Kriterien des Patches decken einen Teil der Ausschlüsse und den früheren Wert. Nebenläufigkeit, Mandant,
    `confirm` mit W und Angebotslage decken sie nicht.
  - Kritisch nach Prüffrage 4: Ein stiller Ausfall dieser Stellen ließe etwas Unerlaubtes zu.
- **verifizierbar:** ja — Abgleich der Fitness Function gegen die Kataloge nach SPEC-545 Anm. 12
- **klasse:** Tragende Stelle ohne Fall

#### G3-H3 — HIGH (blockierend: Widerspruch Lastenheft-Patch zu ADR-0132 und SPEC-994)

- **kategorie:** HIGH
- **quelle:** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (Ausnahmen abschließend) und m) nach
  dem Patch; [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr.
  2 d)
- **pfad:** Patch · „je Objekt alle zusammen, bei Zugriffsangeboten die einer Beziehungsart“ und die Klammer der Angaben
  in m); `spec/specification.md` · „c) **Mitglied:** die Schutzlage `Protection { typeId, memberId }`“ (SPEC-994 Nr. 1)
- **befund:**
  - m) zählt die bestätigbaren Angaben und die Einheiten auf: Objekt und Beziehungsart. Das Ende des Schutzes eines
    Merkmals nach [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) fehlt.
  - SPEC-994 Nr. 1 c) und
    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 d)
    machen die Schutzlage bestätigbar, ohne Ausschluss eigener Personen. Danach kann die nicht feststellbare Person, die
    den Schutz beendet hat, gewinnen. Diese Ausnahme sagt g) nach dem Patch nicht zu; die Spezifikation erweitert also
    das Lastenheft.
  - Ohne Bestätigung bleibt dagegen `unknown` in der Schutzlage dauerhaft. Jeder Prozessbefehl, der das Mitglied im
    Mandanten schreibt und nicht entzieht, endet dann `FAILED` mit `CAUSES_MISSING`.
  - Der Patch entstand vor
    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md). Erst die
    gegenseitige Lesung macht den Widerspruch sichtbar.
- **verifizierbar:** nein — Lesen von m) gegen SPEC-994 Nr. 1
- **klasse:** Ausnahme an der Regel · falscher LH-Punkt (Gegenstand der Bestätigung im Lastenheft enger als in der
  Spezifikation). Betrifft Gegenstand 3 und 4 gleich.

#### G3-M1 — MEDIUM (Kriterium nicht eindeutig erfüllbar)

- **kategorie:** MEDIUM
- **quelle:** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) nach dem Patch; SPEC-402 Nr.
  7 f) („`$id` von Objekt und Ziel“)
- **pfad:** Patch · „Dann: erhält X vor der Bestätigung keine Rolle und danach die Rolle“ („Boundary (nicht
  feststellbarer Auslöser)“)
- **befund:**
  - Das Kriterium legt nicht fest, ob Rolle und Gruppe nach der Inbetriebnahme entstanden. Es legt auch nicht fest, ob
    die Mitgliedschaft X als Quelle hat.
  - Besteht die Rolle seit vor der Inbetriebnahme, ist ihr Bestehen selbst eine Angabe mit nicht feststellbarem Auslöser
    (m)). Der Befehl liest `$id` der Rolle, und X erhält auch nach der Bestätigung der Angaben von X keine Rolle.
    Ebenso, wenn die Mitgliedschaft die Gruppe als Quelle hat, denn dann gehört sie nicht zu X.
  - Eine richtige Umsetzung kann das Kriterium so verfehlen.
  - Die Gegenprobe von „Negative (früherer Wert)“ schlägt unter derselben Lücke nicht fehl.
- **verifizierbar:** ja — Kriterium mit Rolle aus dem Bestand vor der Inbetriebnahme durchrechnen
- **klasse:** Kriterium mit unausgesprochener Voraussetzung (zwei Lesarten)

#### G3-M2 — MEDIUM (Schärft-Feld)

- **kategorie:** MEDIUM
- **quelle:** [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) `Schärft:`; `v7.0.0` ·
  `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation
- **pfad:** `docs/plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md` · „`SPEC-994` … (neu, trägt Nr. 1
  bis Nr. 11 dieser ADR)“
- **befund:** `425425d27` ändert auch SPEC-279 (Driving Ports), SPEC-129 (Transportabbildung der neuen Codes) und
  SPEC-399 (Lauf von `CAU-E2E-22`). Keine davon steht im Feld. Die Zeilen in SPEC-107 und SPEC-280 sind abgeleitete
  Zuordnungen. Umgekehrt nennt das Feld Stellen, die der Entwurf nicht ändert (SPEC-386 Nr. 6, SPEC-309 Nr. 3 a),
  SPEC-341 Nr. 9, SPEC-362, SPEC-423, SPEC-424 Nr. 1, SPEC-121 Nr. 1, SPEC-126).
- **verifizierbar:** nein — `git show 425425d27` gegen das Feld lesen
- **klasse:** Schärft-Feld deckt die bewegten Stellen nicht (Wiederholung; verlangt ist der Abgleich jeder Stelle)

#### G3-L1 — LOW

- **kategorie:** LOW
- **quelle:** [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) nach dem Patch
  (abschließend: „das Vorlegen und Freigeben“)
- **pfad:** `spec/specification.md` · „Bestätigung von Ständen mit unbekannten Urhebern vorlegen, freigeben und ablehnen
  | SPEC-994 Nr. 5“ (SPEC-348 Nr. 1)
- **befund:** SPEC-348 Nr. 1 macht auch das Ablehnen zur entscheidenden Handlung. SPEC-994 Nr. 5 und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) nennen allein Vorlegen und
  Freigeben. Das ist strenger, nicht offener.
- **verifizierbar:** nein
- **klasse:** zwei Lesarten ohne Schutzwirkung

### Gegenstand 4 — ADR-0132, Spec-Entwurf `d3ad7e6b9` und Zusatz `cc27da14d`

Zwei Befunde der Gegenstände 1 und 3 betreffen
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) unmittelbar:

- G3-H3: Die bestätigbare Schutzlage hat keinen Halt im Lastenheft-Patch.
- G1-H1: Das Verwerfen eines Auftrags beim Anwenden verliert `unknown`, wenn `open-iam-provisioning` nicht gebunden ist.

#### G4-M1 — MEDIUM (Quantor)

- **kategorie:** MEDIUM
- **quelle:** [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr.
  2 a) und Re-Evaluierungs-Trigger („ein Weg ändert einen Beitrag nach 2 a), ohne in dessen Liste zu stehen“)
- **pfad:** `spec/specification.md` · „Die Wege, abschließend: Freigabe einer Abbildung (SPEC-408)“ (SPEC-365 Nr. 4 g))
- **befund:**
  - Die Eingaben eines berechneten Abgleichs- oder Korrelationsmerkmals folgen dem `dependencyGraph` des Regelpakets
    (SPEC-365 Nr. 4 a), SPEC-027).
  - Die Aktivierung eines Regelpakets (SPEC-041 f)) ändert damit den Beitrag. Sie steht nicht in der abschließenden
    Liste; genannt ist allein eine Initialisierung, deren Schema die Eingaben ändert.
  - Der Obersatz („jede Transaktion, nach der ein Mitglied nicht mehr zum Beitrag gehört“) erfasst die Aktivierung, die
    Liste nicht. Ein Bau nach der Liste vergleicht bei der Aktivierung nicht.
  - Der Trigger der ADR liegt damit schon bei der Annahme vor.
  - Fail-open ist das nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nicht: Wer ein von zwei
    Personen unterschriebenes Paket unterschreibt oder aktiviert, gilt für dessen Wirkung nicht als auslösend. Die Liste
    muss die Aktivierung aber nennen, mit `onlyBy` `ACTIVATION` oder als Ausnahme mit diesem Grund.
- **verifizierbar:** ja — Einheitsfall „je Weg aus 2 a)“ mit einer Aktivierung, die eine Eingabe streicht
- **klasse:** Quantor (abschließende Aufzählung enger als ihr Obersatz; Wiederholung)

#### G4-M2 — MEDIUM (Schutzlage in der Bestätigung nicht durchgezogen)

- **kategorie:** MEDIUM
- **quelle:** [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr.
  2 d); [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1 („Kommt eine Art von
  Stand hinzu, ordnet die Änderung sie einem Gegenstand zu“)
- **pfad:** `spec/specification.md` · „`O` bzw. Relationsart“ (SPEC-383, Zeilen `causes.*`); „Kantenmengen,
  Zuweisungslagen, Verknüpfungs- und Angebotslagen liest jede Leseform allein im aktuellen Stand“ (SPEC-994 Nr. 7);
  „geordnet wie SPEC-403 Nr. 2 a)“ (SPEC-994 Nr. 2)
- **befund:**
  - Für den Gegenstand `{ typeId, memberId }` nennt SPEC-383 keinen Geltungsbereich der Aktionen. Eine Policy kann die
    Bestätigung einer Schutzlage daher nicht ausdrücklich erlauben. Das ist fail-closed, aber nicht prüfbar.
  - Nr. 7 nennt die Schutzlage nicht; was `confirmedFrom` dort ist, bleibt offen.
  - Ordnung und Cursor von `list` sind für drei Arten von Gegenständen nicht bestimmt; das gilt schon für die
    Angebotslage aus [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).
- **verifizierbar:** nein — Lesen von SPEC-383 und SPEC-994 gegen Nr. 1 c)
- **klasse:** Quantor · neue Stände in der Grundmenge der Bestätigung

#### G4-M3 — MEDIUM (Schärft-Feld)

- **kategorie:** MEDIUM
- **quelle:** [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  `Schärft:`
- **pfad:** `docs/plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md` · „`SPEC-365`
  Nr. 4 c) und e)“
- **befund:** Der Entwurf fügt SPEC-365 Nr. 4 g) hinzu und lässt c) und e) unverändert; g) fehlt im Feld. Das Feld nennt
  SPEC-082 (`ARCH-NEG-41`, `-42`), das `d3ad7e6b9` nicht berührt. Es nennt SPEC-366 Nr. 12, SPEC-356 Nr. 4 c) und 6,
  SPEC-357 Nr. 4 und SPEC-408, die der Entwurf nicht ändert. Wer die ADR zu g) sucht, findet sie nicht.
- **verifizierbar:** nein — `git show d3ad7e6b9` gegen das Feld lesen
- **klasse:** Schärft-Feld deckt die bewegten Stellen nicht (Wiederholung)

#### G4-L1 — LOW

- **kategorie:** LOW
- **quelle:** Maintainability (Referenz-Richtung zwischen parallelen ADRs)
- **pfad:** `docs/plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md` ·
  „**Bezug:**“
- **befund:** Nr. 2 d) baut auf [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) auf,
  der `Bezug:` nennt sie nicht. [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ist
  `Proposed` und wartet auf den Patch. Nimmt man
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) vor
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) an, sagt Nr. 2 d) einen Weg zu, der
  nicht gilt.
- **verifizierbar:** nein
- **klasse:** Reihenfolge paralleler ADRs

---

## Nachgerechnet am Wortlaut (fail-closed, LH-FA-50 g))

- **A1 (`source.unlink`):** SPEC-362 Nr. 4 e) vereinigt U in `Link { I }`. SPEC-356 Nr. 7 und SPEC-402 Nr. 7 f) lesen
  sie bei jedem Prozessbefehl auf ein Attribut von I. Ergebnis `OWN_ADVANTAGE_REJECTED`.
- **A2 (beide Richtungen):** `revoke` geht über den Schreiber in die Kantenmenge (Quelle, R) (SPEC-424 Nr. 1 g) (3)).
  Der Befehl liest dieselbe für Bestehen und `max`. Ergebnis `OWN_ADVANTAGE_REJECTED`. Unter Nebenläufigkeit mit einer
  Bestätigung siehe G3-H1.
- **A3 (`DELETE`, `approvalRequired = false`):** `APPLIED` vereinigt U und A in `Offers { R }` (SPEC-423 Nr. 4 b)). Nach
  einem Restore vereinigt das Anwenden `unknown` über `replayDeletion` von `open-iam-access`, gebunden nach SPEC-125 g)
  (8), weil `access_offer` besteht. Ergebnis `FAILED` mit `CAUSES_MISSING` (`SEC-53` (l)).
- **H-4 (`source.remove`):** `open-iam-identity` vergleicht seinen Beitrag nach SPEC-365 Nr. 4 e) und vereinigt U in
  `Protection`. Der Befehl liest die Schutzlage jedes geschriebenen Mitglieds und `Link`. Ergebnis
  `OWN_ADVANTAGE_REJECTED` (`SEC-53` (m)).
- **H-4 (Abschluss eines Auftrags):** „Abschluss und Verwerfen“ erfasst `VERIFIED` und `DISCARDED` mit jedem Grund, auch
  `SUPERSEDED` (SPEC-119). Die `causes` der Transaktion gehen ein. Lücke allein beim Anwenden ohne gebundenes Modul,
  siehe G1-H1.
- **Komplizen-Angriff:** Das Restrisiko ist für Objekt und Angebotslage entschieden. Bei der Schutzlage entfällt der
  Ausschluss eigener Personen; P gewinnt dort wie beim Objekt, ohne dass das Lastenheft es zusagt (G3-H3).
- **Frühere Version:** SPEC-994 Nr. 7 und SPEC-402 Nr. 7 d) vereinigen `unknown` bei einer Version vor `confirmedFrom`.
  Kantenmengen und Lagen werden allein aktuell gelesen. Das ist fail-closed; zur Schutzlage siehe G4-M2.
- **Aktive Suche nach einem neuen Weg:**
  - Gefunden: das Anwenden ohne gebundenes `open-iam-provisioning` (G1-H1).
  - Nicht fail-open:
    - Aktivierung eines Regelpakets (G4-M1).
    - Restore eines nach der Sicherung angelegten Angebots: Rückkehr in einen früheren, zulässigen Stand im
      Verlustfenster nach [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), kein Weg
      einer Person.
    - Entfernen einer Quellbindung: Die Quelle bleibt bestehen, der Schutz nach e) bleibt.

## Negativbefunde

- **Gegenseitige Lesung [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) bis
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md):** geprüft,
  ohne Befund außer G1-H1, G3-H3, G4-M1, G4-M2 und G4-L1.
  - Löschprotokoll und `Offers`: `replayDeletion` vereinigt in die Angebotslage, die Bindung von `open-iam-access` folgt
    `access_offer`.
  - Löschprotokoll und `Link`: Der Weg geht über den Schreiber mit `unknown` (SPEC-362 Nr. 4 e)).
  - Bestätigung und `Offers`: Der Gegenstand ist die Relationsart. Der Ausschluss betrifft Quelle oder Ziel jeder
    Beziehung der Art, also strenger als m) nach dem Patch.
  - Einzelschreiber: Die Wegelisten von Zugriffsdatensätzen und Verknüpfungen decken die Wege aus
    [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) (Anwenden),
    [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) und
    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
    (`source.remove`). `confirm` ersetzt allein `unknown` und ist kein vereinigender Weg.
- **Treue der Sätze zu [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md)
  (`67e4185c9`):** geprüft, ohne Befund außer G1-L1.
  - Operation, Ablauf mit Prüfung des Bestehens nach den Sperren, Wiederholung bei `CONFLICT`, Urheber mit einem
    `CAUSES_UNKNOWN` je Eintrag.
  - `bootstrap` mit den Ausnahmen an den Stellen, `ownAudit` für Zuweisung und Zugriff, Mandant.
  - Die Bindung entspricht der ADR, zu ihrer Lücke siehe G1-H1.
- **Lastenheft-Patch gegen [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) und die
  Buchstaben von [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell):** geprüft, ohne Befund außer G3-H3, G3-M1 und
  G3-L1.
  - g) nimmt die nicht feststellbare Person als Auslösende und Handelnde nach h) aus. m) nennt Ausschlüsse, Security
    Officer, Vorschau, Abweisung bei Änderung und früheren Wert.
    [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m) ergänzt.
  - a) bis f), h) bis l) bleiben verträglich: l) verlangt eine nicht auslösende Person, also erst nach der Bestätigung
    der Eingaben. h) betrifft Änderungen, die die Bestätigung nicht vornimmt.
  - [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) trägt „dieselbe Person“; l)
    bleibt, weil die Bestätigung keine dort genannte Angabe ändert.
  - Die Kriterien sind bis auf G3-M1 erfüllbar; die Negative-Fälle entsprechen SPEC-994 Nr. 5 und Nr. 6.
  - Versionssprung 0.109.1 auf 0.110.0, Historie mit der Änderung als Titel.
  - Dass SPEC-994 auf [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) verweist, das erst der Patch
    anlegt, ist kein Befund.
- **Decken-Regel:** geprüft, ohne Befund.
  - Die hinzugefügten Zeilen in `spec/specification.md` und `spec/architecture.md` aus `67e4185c9`, `7dc470431`,
    `425425d27` und `d3ad7e6b9` nennen keine ADR, keinen Slice, keine Welle und keinen Commit.
  - Der Patch nennt allein `LH-*`.
- **Kennungen der Fälle (SPEC-545 Anm. 12):** geprüft, ohne Befund außer G3-H2.
  - `SEC-53` (l), (m) sind Freitext nach der Katalogkennung, wie (a) bis (k).
  - `PERS-CT-29` führt `Protection` mit zwei Mandanten.
  - `CAU-E2E-22` steht in der Zeile `CAUSES_CONFIRMATION` und im Lauf nach SPEC-399; dass er nicht ausgeschrieben ist,
    ist bekannt.
- **Mandant:** geprüft, ohne Befund. `Offers`, `Link` und `Protection` sind je Mandant geführt, mit Fällen in
  `PERS-CT-29`. Vorlage und Träger der Bestätigung gelten im Mandantenkontext.
- **Formnachzug in [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
  (`d3fbdff9f`):** geprüft, ohne Befund. SPEC-081 wird auf SPEC-082 nachgezogen, die Entscheidung bleibt, und die
  Historienzeile ist ergänzt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 5 (G1-H1 über den Architect; G2-H1, G3-H1, G3-H2, G3-H3 blockierend) |
| MEDIUM | 5 (G3-M1, G3-M2, G4-M1, G4-M2, G4-M3) |
| LOW | 3 (G1-L1, G3-L1, G4-L1) |
| INFO | 0 |

**Verdikt je Gegenstand:**

| Gegenstand | blockiert | Annahme bzw. Freigabe |
|---|---|---|
| 1 — Spec-Sätze `67e4185c9` | nein; G1-H1 ist eine Lücke der angenommenen ADR, Weg über den Architect | — |
| 2 — Korrekturen `7dc470431` | ja, allein G2-H1 (Satzkorrektur der Zonen) | — |
| 3 — Entwurf `425425d27`, Patch | ja (G3-H1, G3-H2, G3-H3) | 0131 nicht annahmefähig; Patch nicht freigabefähig |
| 4 — Entwurf `d3ad7e6b9` | ja (G3-H3; G1-H1 in ihrem Weg) | 0132 nicht annahmefähig |

Der Text der [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) trägt keinen eigenen
blockierenden Befund. Ihre Annahme scheitert an ihrem Spec-Entwurf (G3-H1, G3-H2) und am Patch (G3-H3). Reihenfolge der
Annahme: Patch samt Schutzlage, dann [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
dann [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (G4-L1).

**Finding-Klassen:**

- Urheber gehen verloren (Wiederholung; volle Abdeckung: Bindung je Modul an seine Datensätze)
- Wächter-Rand (Wiederholung)
- Nebenläufigkeit · Aufrufer ohne Vertrag (Wiederholung)
- Tragende Stelle ohne Fall
- Ausnahme an der Regel · falscher LH-Punkt
- Quantor (Wiederholung; volle Abdeckung: jede abschließende Liste gegen ihren Obersatz)
- Schärft-Feld deckt die bewegten Stellen nicht (Wiederholung, zweimal)
- Kriterium mit unausgesprochener Voraussetzung

---

## Nachschau (eine Runde)

**Gegenstand:** `f26d46921`
([ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) und Entwurf),
`0feecaccd` und `e2c468208` ([ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) und
Entwurf), Lastenheft-Patch `scratchpad/lh/lastenheft-bestaetigung.patch` mit Stand 09:16 (Version 0.110.0). Gelesen mit
`git show` am Stand `e2c468208`. Derselbe Skill, dasselbe Modell, frischer Durchgang gegen die Befunde oben.

### Ausgang je Befund

- **G1-H1 — offen (HIGH, blockiert
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)):** siehe N-H1.
- **G1-L1 — geschlossen:** SPEC-125 g) (2) nennt für die Zugriffsdatensätze den einzigen Schreiber.
- **G2-H1 — geschlossen:** Die Zonen sind das Paket des Schreibers und genau die Ressource
  `META-INF/open-iam/schema/open-iam-access.yaml` bzw. `open-iam-identity.yaml`. Ränder geprüft: Im Hauptquellsatz
  nennen die Tabellennamen außer den beiden Ressourcen allein `RecordPlannedAccess.kt` und `RecordSourceAttributes.kt`;
  beide sind Bauarbeit, kein Widerspruch der Regel. Fixtures unter `src/integration` und Durchstiche liegen ausdrücklich
  außerhalb.
- **G3-H1 — geschlossen:** `lockForConfirm` sperrt exklusiv in der Ordnung der Schlüssel, legt einen fehlenden Träger
  mit der Ersatzmenge an und liefert die Mengen unter der Sperre. `unite`, `insert`, `update` und `delete` warten. Der
  Digest wird aus diesen Mengen gebildet, `confirm` schreibt nur bei unverändertem `expected`, sonst `CONFLICT`.
  - Fail-closed: Ein Schreiber vor der Sperre ändert die Menge, also folgt `CAUSES_CONFIRMATION_CHANGED`. Ein Schreiber
    nach der Sperre wartet und vereinigt nach dem Commit. `unknown` kann so nur nachher neu entstehen.
  - Verklemmung: Schreiber, die mehrere Träger in anderer Ordnung vereinigen, können gegen `approve` verklemmen. Der
    Abbruch ist `CONFLICT` mit Wiederholung, also kein Hängen und kein Schreiben ohne Prüfung. Das genügt.
  - Jeder Schreiber: Die Aufzählung in SPEC-441 Nr. 4 g) (1) nennt die Aufrufer, und jeder geht über die vier wartenden
    Operationen. `recordSetup` legt nur fehlende Träger an; trifft es auf ein Anlegen durch `lockForConfirm`, ist das
    `CONFLICT`.
- **G3-H2 — geschlossen:** `CNF-01` bis `CNF-07` stehen in der ersten Spalte einer Tabelle in SPEC-994 Nr. 11 und sind
  damit Katalog-Kennungen nach SPEC-545 Anm. 12 Nr. 1 a). `PERS-CT-29` nennt `confirm`, `lockForConfirm` und `expected`.
  `CAU-E2E-22` ist ausgeschrieben.
- **G3-H3 — geschlossen:** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) nennt im Patch das Ende
  des Schutzes eines Merkmals und die Einheit („beim Schutz den eines Merkmals“). Der Ausschluss („keine die Person
  einer Identität, die das Merkmal trägt“) deckt sich mit
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1 c) und Nr. 5 b),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 d) und
  SPEC-994 Nr. 5 b). Die drei Stellen widersprechen sich nicht mehr.
- **G3-M1 — geschlossen:** Gruppe und Rolle entstehen nach der Inbetriebnahme, die Mitgliedschaft geht von X aus.
  Nachgerechnet: Vor der Bestätigung trägt `$id` von X `unknown`, die Instanz endet `FAILED`, X erhält nichts. Danach
  tragen die Stände von X Q und S statt `unknown`. Gruppe, Rolle und Kante tragen R bzw. ihre Anleger. Keine dieser
  Personen gehört zu P, also erhält X die Rolle. Die Gegenproben trennen. Die Negative-Fälle mit T (Beziehung von X
  zeigt auf T) und Q2 entsprechen SPEC-994 Nr. 5.
- **G3-M2 — geschlossen:** Das `Schärft:`-Feld deckt die Stellen von `425425d27` und `e2c468208`.
- **G3-L1 — geschlossen:** SPEC-348 Nr. 1 nennt Vorlegen und Freigeben.
- **G4-M1 — geschlossen:** Die Aktivierung steht in der abschließenden Liste, mit `onlyBy` `ACTIVATION`, und hat einen
  Einheitsfall.
- **G4-M2 — geschlossen:** SPEC-383 hat einen Geltungsbereich für das Mitglied. SPEC-994 Nr. 7 nennt die Schutzlage.
  Ordnung und Cursor von `list` sind für alle drei Arten von Gegenständen bestimmt.
- **G4-M3 — geschlossen:** Das Feld nennt SPEC-365 Nr. 4 g), SPEC-125 g) (8) und SPEC-994.
- **G4-L1 — geschlossen:** Der `Bezug:` nennt
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) mit der Reihenfolge der Annahme.

### N-H1 — HIGH (blockierend: nicht umsetzbar, damit weiter fail-open)

- **kategorie:** HIGH
- **quelle:** [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr.
  3 und Fitness Function „Initialisierungsfall, Bindung“;
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- **pfad:** `spec/specification.md` · „Ob ein Datensatz besteht, liest das Framework je Tabelle der Schemadeklarationen
  im Snapshot; kann es das für eine Tabelle nicht lesen, ist das Modul Pflicht.“ (SPEC-125 g) (8))
- **befund:**
  - Der Fall, um den es geht, ist ein Prozess **ohne** `open-iam-provisioning`. Dieser Prozess kennt die Tabellen des
    Moduls nicht:
    - Der Schema-Snapshot führt allein Typen (SPEC-002) und entsteht aus der eigenen Komposition (SPEC-255 Nr. 4).
    - Die Schemadeklarationen liest der Adapter aus dem Classpath, und `RecordStore` bedient allein die dort
      deklarierten Tabellen (SPEC-446 Nr. 2).
    - Ein Verzeichnis der in der Datenhaltung angelegten Module oder Tabellen führt die Spezifikation nicht.
  - Die Prüfung findet deshalb den offenen Auftrag nicht, und auch „kann es das nicht lesen“ greift nicht, denn der
    Prozess weiß nicht, dass es die Tabelle gibt. Der Satz verlangt etwas, das der Prozess nicht weiß.
  - Eine wörtliche Umsetzung prüft allein die Tabellen der eigenen Module. Das sind gerade die, die ohnehin gebunden
    sind. Die Lücke aus G1-H1 bleibt fail-open: Werte bleiben im Auftrag, die Schutzlage verliert `unknown`.
  - Der Fitness-Fall der ADR ist mit dem festgelegten Mechanismus nicht erfüllbar, außer über eine Quelle, die die
    Spezifikation nicht nennt.
- **verifizierbar:** ja — der Initialisierungsfall der ADR gegen eine Komposition, deren Classpath
  `open-iam-provisioning` nicht enthält
- **klasse:** Urheber gehen verloren · Aufrufer ohne Vertrag (Quelle der Prüfung liegt außerhalb dessen, was der
  Prüfende kennt). Wiederholung von G1-H1; verlangt ist die Abdeckung jedes Moduls, das die prüfende Komposition nicht
  enthält.
- **Wege, die die Lücke schließen:**
  - Die Datenhaltung führt je Mandant oder Installation die Module, deren Tabellen angelegt sind. Sie werden etwa bei
    der Initialisierung eingetragen und nie still entfernt, und die Bindung liest dieses Verzeichnis.
  - Oder der Eintrag des Löschprotokolls nennt die Teilnehmer, die beim Löschen Folgen getragen haben. Das Anwenden
    verlangt diese.
  - Die Wahl ist Sache des Architects.

### Neue Befunde der Korrektur

Außer N-H1 keine. Geprüft wurde auch der Widerspruch zwischen den Fassungen der
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) aus `0feecaccd` („schließt b)
niemanden aus“) und `e2c468208`. Der Stand `e2c468208` schließt aus wie
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) und SPEC-994,
kein Befund. Decken-Regel: Die hinzugefügten Zeilen in `spec/` und im Patch nennen keine ADR, keinen Slice, keine Welle
und keinen Commit, kein Befund.

### Verdikt der Nachschau

- Korrekturen zu [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (G2-H1, G1-L1):
  geschlossen.
- [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) mit Entwurf: annahmefähig nach
  Freigabe und Anwendung des Patches.
- Lastenheft-Patch 0.110.0: freigabefähig.
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) mit Entwurf:
  nicht annahmefähig, allein wegen N-H1.

Die Reihenfolge bleibt: erst der Patch, dann
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), dann
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) nach Korrektur
von N-H1. Für N-H1 genügt eine gezielte Prüfung des neuen Satzes und seines Falls. Eine weitere volle Runde ist nicht
nötig.

---

## Gezielte Prüfung von N-H1 (`5eb373c27`)

**Gegenstand:** das Modulverzeichnis `blf_installation_module`. Geprüft sind SPEC-125 g) (8), SPEC-428 Nr. 8 a),
SPEC-446 Nr. 1 und Nr. 5, SPEC-301 Nr. 5 b) und
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 mit
ihren beiden Fitness-Fällen und dem akzeptierten Negativ.

**Ergebnis: N-H1 ist geschlossen.**

Nachgerechnet:

- **Mandant ohne `account` mit offenem Auftrag:** Der Prozess, der den Auftrag angelegt hat, hatte
  `open-iam-provisioning` in der Komposition. Seine Initialisierung hat das Modul vor dem ersten Schreiben eingetragen.
  Ein Prozess ohne das Modul liest das Verzeichnis, nicht die Tabellen, die er nicht kennt. Er scheitert mit
  `PORT_NOT_CONFIGURED`, ohne zu schreiben. Das gilt auch ohne jeden Datensatz des Moduls im Mandanten; das ist
  strenger, nicht offener.
- **Verzeichnis nicht lesbar:** Die Initialisierung scheitert, der Löschlauf schreibt nichts und meldet `WARN`.
  Fail-closed.
- **Restore setzt das Verzeichnis zurück:** Verzeichnis und Datensätze liegen in derselben Datenhaltung und kehren
  gemeinsam auf den Stand der Sicherung zurück. Fehlt das Modul im wiederhergestellten Verzeichnis, wurde es erst nach
  der Sicherung eingetragen. Dann hat es vor der Sicherung nicht geschrieben, und seine Daten sind mit dem Restore
  ebenfalls fort. Es bleibt kein Datensatz ohne Eintrag zurück.
- **Löschlauf des Mandanten:** Nur ein Prozess, der jedes Modul des Verzeichnisses bindet, führt den Lauf aus. Das
  gilt auch für die Fortsetzung nach einem Abbruch. `eraseTenant` erreicht damit jede Tabelle jedes Moduls, das Daten
  schreiben konnte. Richtig gesperrt.
- **Widersprüche:** keine. SPEC-428 Nr. 8 nimmt das Löschprotokoll schon aus dem Grundsatz „wartet nicht auf andere
  Prozesse“ aus; das Verzeichnis ändert nur, wer Pflicht ist. SPEC-301 Nr. 5 a) bis f) bleiben verträglich. Das
  Verzeichnis ist installationsweit und hat keinen Mandanten, `eraseTenant` entfernt es also nicht. Die Zeile in
  SPEC-446 Nr. 5 nennt `blf-engine` als Eigentümer.
- **Akzeptiertes Negativ:** Es betrifft eine Datenhaltung, die schon vor dem Verzeichnis Daten eines Moduls führte.
  Ohne produktive Installation vor dem ersten Release ist das tragbar.

Findings:

- **N-L1 — LOW (Signal):** Ein Prozess ohne jedes Modul des Verzeichnisses führt den Löschlauf nicht aus, schreibt
  dazu aber weder einen Logeintrag noch eine Metrik. Die Metrik nach SPEC-301 Nr. 5 f) setzt `erasureStartedAt`
  voraus. Laufen nur unvollständige Prozesse, bleibt der Mandant nach `deletionDueAt` still `DELETION_PENDING`. Das ist
  fail-closed, aber ohne Signal. Vorschlag: denselben `WARN` mit Ursache wie beim nicht lesbaren Verzeichnis.
  Satzarbeit, nicht blockierend.
- **N-L2 — LOW (Text):** Der Fitness-Fall „Initialisierungsfall, Bindung“ in
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) nennt
  „Löschprotokoll mit O, Löschprotokoll mit O“ doppelt.

**Verdikt:** N-H1 ist geschlossen, und kein Befund blockiert mehr.
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) ist
annahmefähig, nach dem Patch und nach
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).

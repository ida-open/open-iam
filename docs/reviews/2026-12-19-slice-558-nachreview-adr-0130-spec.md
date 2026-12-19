# Review-Report: slice-558 — 2026-12-19 (Nachreview der Spec-Sätze zu ADR-0130)

**Review-Art:** Spec-Review (MR-005) der Sätze, die
[ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) nach ihrer Annahme in
Spezifikation und Sicht trägt, samt Formnachzug der Annahme. Unabhängiger Lauf in frischem Kontext, eine Runde.
Blockierend sind nach dem Adaptions-Block der Rolle allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen
die Decken-Regel und eine Zusage ohne Prüfform; alles Übrige geht an den Verfasser oder einen Folge-Slice.

**Gegenstand:** Commits `af20e4b98` (`spec/specification.md`, `spec/architecture.md` mit ARC-004, §3 F01b von
slice-558) und `7f85ac2c2` ([ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
`Accepted`, [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) „teils abgelöst“,
ADR-Index, §6 von slice-558) auf dem
Zweig `slice-558` (beide liegen nicht auf `main`), gelesen mit `git show` und am Stand von `af20e4b98`. Die
ungesicherten Änderungen des parallelen Laufs zu
[ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) im Arbeitsbaum sind nicht
Gegenstand; gelesen wurde allein, ob sie die Angebotslage berühren (sie tun es nicht).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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

- [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (`Accepted`): Entscheidung
  Nr. 1 bis 8, Nachgerechnet, Konsequenzen, Fitness Function, `Schärft:`;
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) (am Stand des Zweigs
  `Accepted`), [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (`Proposed`),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- Spezifikation: SPEC-402 Nr. 1, 2, 7 a) bis l); SPEC-441 Nr. 4 g), Nr. 9 (`PERS-CT-29`); SPEC-423; SPEC-424;
  SPEC-425 Nr. 2; SPEC-401 Nr. 1; SPEC-356 Nr. 6, 7; SPEC-359; SPEC-361 Nr. 6; SPEC-362; SPEC-365 Nr. 4;
  SPEC-382 Nr. 5 f); SPEC-366 Nr. 1 a); SPEC-341 Nr. 1 c), Nr. 10 c), d); SPEC-309 Nr. 3 k); SPEC-253 Nr. 2;
  SPEC-082; SPEC-545 Anm. 12; SEC-53; Sicht ARC-004
- `AGENTS.md` §3; Sensor-Beschreibung von `make architecture-check` (§Grenzen); `.a-check.yml` (`constructs`)
- Vorherige Findings: Review der [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
  (S-1 bis S-9) und Nachreview der Sätze zu
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (R-1 bis R-7, N-1 bis
  N-4)

---

## Findings

Form je Finding nach dem §Output-Schema des Skills, als Liste statt Tabelle, damit keine Zeile 120 Zeichen
überschreitet.

### H-1 — HIGH (blockierend: Widerspruch zu ADR-0129, fail-open)

- **Befund:** Die Spezifikation sagt zu, dass allein `APPLIED` ein Angebot löscht und allein `APPLIED` die
  Angebotslage schreibt. Das Anwenden des Löschprotokolls löscht aber auch Angebote, ohne die Angebotslage zu
  schreiben. [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) bestimmt das im
  Kontext und in Nr. 3: Betroffen sind auch Rollen, Zielobjekte und Angebote.
  `unknown` setzt [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) nach Nr. 2 b)
  allein an Ständen verbleibender Objekte, die das Anwenden schreibt. Ablauf:
  U schlägt `DELETE` des Angebots zu R vor, A gibt frei, und Offers { R } enthält U. Danach Restore auf eine
  Sicherung vor der Freigabe. Angebot und Angebotslage kommen ohne U zurück. Die Initialisierung wendet das
  Löschprotokoll an und löscht das Angebot wieder; die Angebotslage bleibt ohne U und ohne `unknown`. Ein Prozess
  aus Vs Ereignis legt R für die Identität von U an: Die Zugriffsschranke greift nicht, und die Lesung von
  Offers { R } ergibt keinen Urheber U. Damit kommt A3 nach einem Restore durch.
- **Quelle:** [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Kontext und
  Nr. 2 b), Nr. 3; [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3
  (dort steht dieselbe Ausschließlichkeit: „der einzige Weg, der ein Angebot wirksam macht, ändert oder löscht“);
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- **Pfad:** `spec/specification.md` · „Kein anderer Weg macht ein Angebot wirksam, ändert oder löscht es (Nr. 5)“
  (SPEC-423 Nr. 4 b)); „die Angebotslage allein `APPLIED`“ (SPEC-402 Nr. 7 g)); „wenn `APPLIED` ein Angebot anlegt,
  ändert oder löscht“ (Nr. 7 b) (5)). Am selben Ort widerspricht Nr. 7 j) dem Wort „allein“ in g): Auch die
  Einrichtung schreibt die Angebotslage.
- **Verifizierbar:** ja — Fall: Restore mit Löschprotokoll, das ein Angebot löscht; danach legt ein Prozess für U
  eine Beziehung der Art an; erwartet Abweisung bzw. allein Entzug. `SEC-53` (j) führt den Fall nicht.
- **Klasse:** Urheber gelesener Stände gehen verloren · Quantor (Ausschließlichkeit gegen eine angenommene
  Nachbar-ADR). Verlangt ist die volle Abdeckung der Klasse. Für jeden der drei neuen Träger (Kantenmenge mit
  vorgemerkten Zugriffen, `Link`, `Offers`) ist zu sagen, was Restore und Anwenden des Löschprotokolls in ihn
  vereinigen. `Link` hat das über SPEC-362 Nr. 6, die Zugriffsdatensätze über
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md); `Offers` hat es nicht.
  Weg: Architect. Die [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) nennt
  dieselbe Ausschließlichkeit, und der parallele Lauf zu
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) berührt die
  Angebotslage nicht.

### H-2 — HIGH (blockierend: Zusage ohne Prüfform)

- **Befund:** Die Einrichtung vereinigt `unknown` in die Angebotslage jeder Art, die ein Angebot oder ein
  festgehaltener Änderungsvorschlag nennt. Fehlt dieser Schritt, wird die Ersatzmenge `OPERATION` gelesen. Dann
  zählt eine Lockerung oder Löschung durch U vor der Einrichtung nicht, und ein Prozess legt die Beziehung für U an
  (fail-open gegenüber [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3).
  Kein Fall prüft den Schritt. `PERS-CT-29` ist ein Vertragsfall des Speichers
  und sagt für „Mandant mit Einrichtung“ kein Orakel zu `Offers`. Das Orakel nennt nur „`Offers` ohne Träger
  `OPERATION`“. Den Schritt führt aber das Upgrade aus, nicht `recordSetup`. `SEC-53` (g) („Einrichtung mit zwei
  Mandanten und mehreren Objekten“) blieb unverändert, und keine rote Mutation sagt „Einrichtung vereinigt nicht in
  die Angebotslage“.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3 und
  Fitness Function (Zeile `PERS-CT-29`: „Ersatzmenge (mit und ohne Einrichtung)“)
- **Pfad:** `spec/specification.md` · „In derselben Transaktion vereinigt die Einrichtung `unknown` in die
  Angebotslage jeder Art“ (SPEC-402 Nr. 7 j)) gegen „`Offers` ohne Träger `OPERATION`“ (`PERS-CT-29`) und „(g)
  Einrichtung mit zwei Mandanten und mehreren Objekten“ (`SEC-53`)
- **Verifizierbar:** ja — Mutationsprobe „Einrichtung ohne Angebotslage“ auf dem Stand des Baus von slice-061
- **Klasse:** Tragende Stelle ohne Fall

### H-3 — HIGH (blockierend: falsches Orakel, Widerspruch zur Fitness Function der ADR)

- **Befund:** `SEC-53` (h) lässt U einen vorgemerkten Zugriff *einer anderen Identität* entziehen, „einmal mit der
  Identität als Quelle, einmal mit dem Zielobjekt als Quelle“. `max` gilt je Quelle (SPEC-253 Nr. 2). Ist die
  Identität Quelle, liegt der vorgemerkte Zugriff von X in der Kantenmenge (I_X, R). Die neue Beziehung für U liest
  (I_U, R), und dort steht U nicht. Eine richtige Umsetzung weist nicht ab, das Orakel `OWN_ADVANTAGE_REJECTED` ist
  also für diese Richtung unerfüllbar. Die ADR verlangt für diese Richtung „`max` an I“, also einen vorgemerkten
  Zugriff an der Identität von U, den U entzieht.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Fitness
  Function, Zeile `SEC-53` (h): „Identität als Quelle (`max` an I) und als Ziel (`max` an T)“
- **Pfad:** `spec/specification.md` · „ein vorgemerkter Zugriff einer anderen Identität, U entzieht ihn mit
  `revoke`, ein Prozess aus Vs Ereignis legt die Beziehung für U an, einmal mit der Identität als Quelle“ (`SEC-53`)
- **Verifizierbar:** ja — der Fall bleibt bei richtiger Umsetzung rot; nachrechenbar am Wortlaut
- **Klasse:** Quantor (Richtung der Beziehung). In der Prüfung der ADR (S-2) stand dieselbe Klasse schon an derselben
  Stelle. Verlangt ist die Prüfung jedes Falls von `SEC-53` (h) bis (k) mit „beide Richtungen“ gegen die Quelle der
  Kantenmenge.

### H-4 — HIGH (Lücke der ADR; der Spec-Satz gibt sie treu wieder; Weg über den Architect)

- **Befund:** Ausnahme (6) begründet den Schutz geschützter Attribute ohne Stand. Ein Attribut verliere den Schutz
  nur, wenn die aktuelle Abbildung eines Ziels es nicht mehr nennt, und jede Änderung gebe eine zweite Person frei.
  SPEC-365 Nr. 4 e) knüpft den Schutz des Korrelationsmerkmals aber an jede *nicht entfernte* Quelle und jeden nicht
  abgeschlossenen Lauf. `source.remove` handelt eine Person allein (SPEC-356 Nr. 6). Ablauf: Die Identität von U ist
  mit keiner Quelle verknüpft, Quelle S korreliert über `x_personalnummer`, und die Policy erlaubt dem Prozess das
  Ändern nicht ausdrücklich. U entfernt S. Ein Prozess aus Vs Ereignis schreibt `x_personalnummer` an der Identität
  von U. Daraus folgt eine Rolle. Die Prüfung, die vorher `ACCESS_DENIED` ergab, entfällt durch Us Handlung, ohne
  dass U Urheber eines gelesenen Stands ist. `Link { I_U }` hilft nicht: Die Entfernung berührt keine Verknüpfung
  von I_U. Nach SPEC-365 Nr. 4 b) endet der Schutz außerdem mit dem Abschluss eines Auftrags. Ob dort eine Person
  allein handelt (Verwerfen nach `ORDER_DECISION`), nennt die Ausnahme nicht.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 5 und
  Nr. 8 (vollständige Zuordnung); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- **Pfad:** `spec/specification.md` · „Ein Attribut verliert den Schutz nur, wenn die aktuelle Abbildung eines Ziels es
  nicht mehr nennt“ (SPEC-402 Nr. 7 f) (6)) gegen „Für das Korrelationsmerkmal jeder nicht entfernten Quelle“
  (SPEC-365 Nr. 4 e)) und „Abbildungen nicht abgeschlossener Aufträge“ (SPEC-365 Nr. 4 b))
- **Verifizierbar:** ja — Fall: `source.remove` durch U, danach Prozessschreibung des Korrelationsmerkmals an der
  Identität von U ohne ausdrückliche Erlaubnis; erwartet Abweisung bzw. allein Entzug
- **Klasse:** Ausnahme an der Regel mit einem Grund, den die Stelle nicht trägt. Das ist dieselbe Klasse wie S-1 im
  Review der ADR. Verlangt ist die Prüfung jedes Grunds der Ausnahmen (5) bis (7) gegen *jeden* Weg, der ihre
  Grundlage beendet, nicht nur gegen die Änderung der Abbildung. Nicht blockierend für diesen Commit, denn der Satz
  folgt der angenommenen ADR. Ab HIGH mit Wiederholung der Klasse läuft der Konflikt-Pfad über den Architect.

### M-1 — MEDIUM (Quantor; nicht blockierend)

- **Befund:** Die Wegelisten sind „abschließend“, nennen aber nicht jeden Schreibweg; außerdem ist die Bestimmung
  des Schreibens enger als der Schreiber.
  - (a) SPEC-402 Nr. 7 b) (2) schreibt die Kantenmenge, wenn die Transaktion einen Datensatz eines Zugriffs „anlegt
    oder ändert“. Beim Löschen der Identität *entfallen* ihre Datensätze (SPEC-424 Nr. 6 b)). Ist die Identität
    Ziel, wird so ein `max`-Platz an T frei. SPEC-424 Nr. 1 g) führt den Weg mit den Urhebern der Löschung; b) (2)
    nicht.
  - (b) SPEC-424 Nr. 1 g) nennt das Anwenden des Löschprotokolls nicht.
    [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 nennt es („gilt, was
    [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) dafür festlegt“).
  - (c) SPEC-424 Nr. 1 g) nennt nicht ausdrücklich die Ausführung einer Anfrage mit `ACTIVE` und die einer Anfrage
    `REVOKE` an einem vorgemerkten Zugriff.
  - (d) SPEC-362 Nr. 4 e) nennt nicht den Lauf, der `missingSince` setzt oder den Suchwert fortschreibt
    (SPEC-359, SPEC-362 Nr. 2).
  - (e) Keine der beiden Listen nennt das Löschen des Mandanten.
  Ein Bau, der der Liste folgt, findet für diese Wege weder Weg noch Urheber; ein Bau nach b) (2) vereinigt bei (a)
  nicht. Die Einheitsfälle „je Weg“ folgen den Listen und fangen beides nicht.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 und
  Nr. 4
- **Pfad:** `spec/specification.md` · „einen Datensatz eines Zugriffs anlegt oder ändert“ (SPEC-402 Nr. 7 b) (2));
  „Jeder Weg geht über ihn, abschließend“ (SPEC-424 Nr. 1 g)); „geht über ihn, abschließend: Anlage und Verknüpfung
  durch einen Lauf (SPEC-359), a) bis c) und das Anwenden nach Nr. 6“ (SPEC-362 Nr. 4 e))
- **Verifizierbar:** nein — Lesen der Listen gegen SPEC-424 Nr. 4 und 6, SPEC-425, SPEC-359, SPEC-362 Nr. 2 und 7
- **Klasse:** Quantor (abschließende Aufzählung enger als ihre Grundmenge). Die Klasse kehrt wieder; verlangt ist
  der Abgleich jeder Stelle, die `iam_access_grant` bzw. `iam_source_link` schreibt oder entfallen lässt, gegen
  beide Listen und gegen SPEC-402 Nr. 7 b) (2) und (4).

### M-2 — MEDIUM (Aufrufer ohne Vertrag; nicht blockierend)

- **Befund:** Der Schreiber der Zugriffsdatensätze nimmt das `CauseSet` als Pflichtangabe. Drei seiner Wege kommen
  über Verträge, die keines liefern: die erste Aktivierung (`firstActivation(tx, tenantId, identityId)`), der Austritt
  (`exit(tx, tenantId, identityId)`) und `AccessGate`. Für `AccessGate` (Ausführen von Anfragen, Entzug durch
  Kampagnen) nennt die Spezifikation keine Signatur. Ein Bau muss die Herkunft der Menge erfinden. Ablauf: U setzt die
  Identität X auf `LEFT`. Ihr Zugriff aus einer Anfrage an T endet mit `LIFECYCLE` und gibt den `max`-Platz frei.
  Ohne Us Menge in (T, R) legt ein Prozess die Beziehung für U an. Die Lücke teilt die Zuweisungsschranke
  (SPEC-309 Nr. 3 k): „ihre `causes`“); die ADR hat sie mit der Formel „die der Zuweisungsschranke für denselben
  Weg“ übernommen.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2; Skill
  „Handlung ohne Port“
- **Pfad:** `spec/specification.md` · „Er nimmt das `CauseSet` als Pflichtangabe“ (SPEC-424 Nr. 1 g)) gegen
  „`firstActivation(tx, tenantId, identityId)`“ und „`exit(tx, tenantId, identityId)`“ (SPEC-341 Nr. 10 c))
- **Verifizierbar:** ja — die Einheitsfälle je Weg aus `SEC-53` (h) machen die Lücke beim Bau sichtbar
- **Klasse:** Aufrufer ohne Vertrag. Wiederholung aus dem Review der ADR; verlangt ist für jeden Weg beider Schreiber
  der benannte Träger seiner Menge (Parameter, `WriteContext` oder Zeile nach SPEC-402 Nr. 2).

### M-3 — MEDIUM (Wächter-Rand; nicht blockierend)

- **Befund:** An `ARCH-NEG-41`/`-42` fehlen benannte Ränder.
  - Die Zone ohne Befund („Paket des Schreibers“, „Schemadeklaration des Moduls“) hat keinen Namen und keine Form.
    Andere Zeilen des Katalogs sagen sie: Pfadteil mit Segmentende, Spiegelung (`ARCH-NEG-34`/`-35`) oder ganzes
    Paket (`ARCH-NEG-40`).
  - Ein Bezug auf eine Konstante des Schreibers von außen (`AccessGrantWriter.TABLE` in `RecordStore.update`) nennt
    den Namen nicht. So entsteht ein zweiter Schreibweg ohne Befund, und die Grenze nennt allein den zur Laufzeit
    zusammengesetzten Namen.
  - Java-Quellen und Ressourcen (SQL-Text) liegen außerhalb von „Kotlin-Hauptquelle“, ohne Grenze.
  - „Satzart ihres `RecordStore`“ ist sonst nirgends definiert; der Port adressiert über `table`.
- **Quelle:** [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 und 3;
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 (Architekturregel)
- **Pfad:** `spec/specification.md` · „außerhalb des Pakets des Schreibers der Zugriffsdatensätze“ und „Grenze:
  Einen zur Laufzeit zusammengesetzten Namen sieht das Textmuster nicht“ (SPEC-082, `ARCH-NEG-41`/`-42`)
- **Verifizierbar:** ja — Beispiel mit Bezug auf die Konstante des Schreibers aus einer anderen Klasse; heute ohne
  Befund
- **Klasse:** Wächter-Rand (Wiederholung aus der Nachschau der ADR)

### M-4 — MEDIUM (Schärft-Feld; nicht blockierend)

- **Befund:** Das `Schärft:` der ADR nennt für die beiden Architekturregeln SPEC-081; die Zeilen stehen in SPEC-082.
  SPEC-402 Nr. 7 k) bekam einen Absatz zu `Link`, `Offers` und der eigenen Policy, l) die Fälle (h) bis (k) und die
  beiden Regeln; das `Schärft:` endet bei j) und Nr. 8. Die Sicht ARC-004 wurde um Verknüpfungs- und Angebotslage
  erweitert und steht nicht im `Schärft:`. Wer die ADR zu diesen Stellen in den `Schärft:`-Feldern sucht, findet sie
  nicht.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) `Schärft:`;
  `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation (die ADR deklariert ihre Wirkung aufwärts)
- **Pfad:** `docs/plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md` · „SPEC-081 (je eine
  neue Zeile `ARCH-NEG-*`“
- **Verifizierbar:** nein — Lesen von `git show af20e4b98 --stat` gegen das Feld
- **Klasse:** Schärft-Feld deckt die bewegten Stellen nicht. Die Klasse kehrt wieder (S-6 und Nachschau der ADR);
  verlangt ist der Abgleich jeder Stelle des Commits gegen das Feld. Der Nachzug von SPEC-081 auf SPEC-082 ist ein
  Referenz-Nachzug.

### L-1 — LOW

- **Befund:** „Nr.“ steht am Zeilenende, die Nummer auf der nächsten Zeile.
- **Quelle:** Maintainability (Umbruch der Stellenangabe)
- **Pfad:** `spec/specification.md` · „zählen beim Entstehen von `unknown` (Nr.“ (SPEC-402 Nr. 7 i))
- **Verifizierbar:** nein
- **Klasse:** Umbruch einer Stellenangabe

### L-2 — LOW

- **Befund:** Die Klausel zu `Link` und `Offers` in `PERS-CT-29` nennt zwei Mandanten nicht ausdrücklich, die
  Fitness Function der ADR schon. Bei `Offers { relationTypeId }` sind die Kennungen in jedem Mandanten gleich. Ein
  Träger ohne Mandant wäre fail-closed (fremde `unknown`), gäbe aber Handelnde über die Mandantengrenze weiter.
- **Quelle:** [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Fitness
  Function (`PERS-CT-29`: „zwei Mandanten“)
- **Pfad:** `spec/specification.md` · „in einem Mandanten mit und ohne Einrichtung“ (`PERS-CT-29`)
- **Verifizierbar:** ja — Vertragsfall mit derselben `relationTypeId` in zwei Mandanten
- **Klasse:** Mandant

### L-3 — LOW

- **Befund:** „als Kantenmenge der Quelle der Beziehung, der Identität oder des Zielobjekts“ lässt sich als drei
  Kantenmengen lesen. Die Lesart ist enger oder weiter, aber nicht fail-open. „`max` je Quelle“ stützt sich auf
  SPEC-424 Nr. 3, das „je Quelle“ nicht sagt (SPEC-253 Nr. 2).
- **Quelle:** Maintainability
- **Pfad:** `spec/specification.md` · „der Identität oder des Zielobjekts (`max` je Quelle, SPEC-424 Nr. 3)“
  (SPEC-402 Nr. 7 f))
- **Verifizierbar:** nein
- **Klasse:** zwei Lesarten ohne Schutzwirkung

### I-1 — INFO

- **Befund:** Die Grenzen von `ARCH-NEG-41`/`-42` hält „das Review“. Nach
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b) gehören sie dann als
  Zeile in den Reviewer-Skill und als Grenze in die Sensor-Beschreibung von `make architecture-check`. Beides fällt
  dem Bau zu (slice-061), nicht diesem Commit.
- **Quelle:** [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b)
- **Pfad:** `spec/specification.md` · „das hält das Review“ (SPEC-082, „Für beide Fälle“)
- **Verifizierbar:** nein
- **Klasse:** —

### I-2 — INFO

- **Befund:** [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 3 lässt
  `open-iam-access` Zugriffsdatensätze beim Anwenden „über die Zuweisungsschranke“
  beenden. SPEC-424 Nr. 1 g) und `ARCH-NEG-41` erlauben allein den Schreiber der Zugriffsdatensätze. Für den
  parallelen Lauf zu [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md): Der Weg
  muss über diesen Schreiber gehen und in seine Liste (siehe M-1 (b)).
- **Quelle:** [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 3
- **Pfad:** `spec/specification.md` · „`iam_access_grant` ändert allein der Schreiber der Zugriffsdatensätze“
  (SPEC-424 Nr. 1 g))
- **Verifizierbar:** ja — `make architecture-check` nach dem Bau
- **Klasse:** —

---

## Negativbefunde

- **Treue zu [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md):** geprüft, ohne
  Befund außer H-1 bis H-4, M-1 und M-4.
  - Verknüpfungslage `Link { identityId }` mit Ersatz `$id`; Angebotslage `Offers { relationTypeId }` mit Ersatz
    `OPERATION` und `unknown` aus der Einrichtung.
  - Kantenmenge der Quelle der Beziehung (Nr. 7 a), b) (2), SPEC-424 Nr. 1 g)).
  - Einzelschreiber beider Tabellen mit Pflichtangabe; `APPLIED` vereinigt Vorschlagende und Freigebende vor und
    nach der Änderung.
  - Policy-Mengen samt `target.path`; eigene Umsetzung `unknown`, gezählt je Befehl.
  - Ausnahmen (5) bis (7) und die Grundlagen der Prüfung auf eigene Vorteile.
  - Folgen in k). Nichts ist weiter als die ADR.
- **Fail-closed, nachgerechnet am Wortlaut:**
  - A1 (`source.unlink` der eigenen Identität): Nr. 7 b) (4) und SPEC-362 Nr. 4 e) vereinigen U in `Link { I }`.
    SPEC-356 Nr. 7 liest `Link { I }` bei jedem Prozessbefehl auf ein Attribut von I. Ergebnis:
    `OWN_ADVANTAGE_REJECTED`.
  - A2 (Identität als Ziel): `revoke` vereinigt U über den Schreiber in (T, R). Nr. 7 f) liest (T, R) für Bestehen
    und `max`. Ergebnis: `OWN_ADVANTAGE_REJECTED`. Die Richtung „Identität als Quelle“ siehe H-3.
  - A3 (`DELETE` bzw. `approvalRequired = false`): SPEC-423 Nr. 4 b) vereinigt U und A in `Offers { R }`. SPEC-424
    Nr. 2 liest die Angebotslage auch ohne Angebot. Ergebnis: `OWN_ADVANTAGE_REJECTED`. Ausnahme ist der Restore,
    siehe H-1.
- **Querverweise nachgelesen:** geprüft, ohne Befund außer L-3.
  - SPEC-424 Nr. 3: Vorgemerkte zählen für `max`.
  - SPEC-365 Nr. 4 b) und e) tragen den genannten Inhalt; zum Grund siehe H-4.
  - SPEC-359: Anlage und Verknüpfung durch einen Lauf.
  - SPEC-401 Nr. 1: Keine Befehlsart stellt eine Anfrage auf einen Zugriff nach SPEC-425; `REQUEST_ASSIGNMENT` ist
    eine Rollenanfrage nach SPEC-310, und SPEC-425 Nr. 2 sagt „Anfragen der Verarbeitung auf Zugriffe gibt es nicht“.
  - Ebenso SPEC-425 Nr. 2 a) (Verlängerung), SPEC-315 Nr. 3 und 7 sowie SPEC-424 Nr. 4 a) und 6 a) bis c).
- **`ARCH-NEG-41`/`-42` nach [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md):**
  geprüft, ohne Befund außer M-3.
  - Je Fall eine Zeile im Katalog und ein Beispiel in der Tabelle von SPEC-082.
  - Die Randformen aus [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2
    stehen in den Beispielen: Literal, Konstante, SQL-Text, andere Schreibweise
    und erlaubter Ort ohne Befund.
  - Textmuster ohne `strings: ignore` und Regex sind in `.a-check.yml` ausdrückbar.
- **Kennungen und Abdeckungsbericht (SPEC-545 Anm. 12):** geprüft, ohne Befund.
  - `SEC-53` ist Katalogkennung (erste Spalte). (h) bis (k) sind Freitext nach einer Katalogkennung und bleiben nach
    Anm. 12 Nr. 1 c) (4) unbewertet, wie (a) bis (g).
  - `PERS-CT-29` steht in der ersten Spalte der Tabelle der Vertragsfälle.
  - `ARCH-NEG-41`/`-42` sind über die erste Spalte der Beispieltabelle definiert, wie `ARCH-NEG-40`.
- **Decken-Regel (`spec/`, Sicht):** geprüft, ohne Befund. Die hinzugefügten Zeilen nennen keine ADR, keinen Slice,
  keine Welle und keinen Commit-Hash; die Historienzeile nennt allein `SPEC-*`- und Fallkennungen.
- **Widersprüche zu [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (soweit
  nicht abgelöst), [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md):** geprüft, ohne Befund.
  Wachsen, Fortpflanzung, Lesen und Ersatz von
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) bleiben.
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) und
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) berühren die neuen Stände
  nicht; zu [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) wurden die Urheber
  der Löschung bei Zugriffen gelesen, ohne Widerspruch.
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ist
  `Proposed`; k) sagt keinen Ausweg zu. Zu
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) siehe H-1 und I-2.
- **Formnachzug `7f85ac2c2`:** geprüft, ohne Befund.
  - [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) trägt „teils abgelöst“
    mit denselben Nummern wie das `Supersedes:` der
    [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) sowie eine
    Historienzeile; die Entscheidung bleibt unberührt.
  - [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) trägt `Accepted` mit der
    Annahme in der Geschichte.
  - Die Indexzeilen von 0125 und 0130 und §6 des Plans stimmen mit den ADRs überein.
- **LH-Punkt:** geprüft, ohne Befund. Die Bezüge stimmen mit dem `Bezug:` der ADR überein
  ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)); die Köpfe der berührten
  Abschnitte blieben unverändert.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 4 (H-1, H-2, H-3 blockierend; H-4 über den Architect) |
| MEDIUM | 4 (M-1 bis M-4) |
| LOW | 3 (L-1 bis L-3) |
| INFO | 2 (I-1, I-2) |

**Verdikt:** blockiert. Drei Befunde blockieren:

- H-1: Widerspruch zur angenommenen
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md), fail-open nach einem Restore.
- H-2: Zusage ohne Prüfform an einem fail-closed tragenden Schritt.
- H-3: falsches Orakel gegen die Fitness Function der ADR.

H-3 und H-2 sind Satzkorrekturen in slice-558. H-1 und H-4 brauchen eine Entscheidung des Architects, weil die
[ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) die Ausschließlichkeit von
`APPLIED` bzw. den Grund der Ausnahme selbst trägt. M-1 bis M-4 gehen an den
Verfasser; sie sind wiederkehrende Klassen und verlangen die volle Abdeckung der Klasse.

**Finding-Klassen:**

- Urheber gelesener Stände gehen verloren (Wiederholung)
- Tragende Stelle ohne Fall
- Quantor (Wiederholung, zweimal)
- Ausnahme an der Regel (Wiederholung)
- Aufrufer ohne Vertrag (Wiederholung)
- Wächter-Rand (Wiederholung)
- Schärft-Feld deckt die bewegten Stellen nicht (Wiederholung)
- Mandant
- zwei Lesarten ohne Schutzwirkung

# Slice slice-561: Einzelschreiber, Angebotslage und Verknüpfungslage bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 1, 2, 4, 7 und 8 sowie
Nr. 3, soweit [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
Nr. 1 a) und c) sie übernimmt · [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
Nr. 3 b).

**Berührte Spec-Stellen:** `SPEC-402` Nr. 7 a), b), f) bis j) und Nr. 8 · `SPEC-441` Nr. 4 g) und Nr. 9
(`PERS-CT-29`) · `SPEC-401` Nr. 1 und 2 · `SPEC-423` Nr. 4 · `SPEC-424` Nr. 1 bis 6 · `SPEC-425` Nr. 2 a) ·
`SPEC-315` Nr. 3 und 7 · `SPEC-312` · `SPEC-356` Nr. 7 · `SPEC-362` Nr. 4 und 6 · `SPEC-382` Nr. 5 f) · `SPEC-057`
(`SEC-53` (h), (i), Kern für die IAM-Nachweise (j)/(k)) · `SPEC-082` (`ARCH-NEG-41`, `ARCH-NEG-42`) · `ARC-004`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Konsequenzen: „danach der
Bau“), festgelegt in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md)
§3, Zeile F01b.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Ein Prozessbefehl prüft Bedingungen außerhalb der Stände, die
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) bauen: vorgemerkte
Zugriffe, das Angebot
einer Art, die Verknüpfung einer Identität mit einer Quelle und die Bedingungen der Policy. Ändert eine Person eine
dieser Grundlagen zu ihren Gunsten, prüft die Instanz ihre Wirkung ohne deren Urheber (Angriffe A1 bis A3 und (i) in
`SEC-53`).

**Ziel:** Die Bedingungen eines Prozessbefehls lesen Stände mit Urhebermenge.
Der Unterbau der beiden einzigen Fachschreiber, `Link` in den Persistenzadaptern und beide vollständigen
Einzelschreiber-Architekturprüfungen liegen aus
[slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) auf main. Hier werden dieselben
Schreiber
für die übrigen regulären Wege erweitert sowie die eigenständigen Prozess- und Offers-Lesungen gebaut:

- Zugriffsdatensätze `iam_access_grant` ändert allein ein Schreiber in `open-iam-access`, mit `CauseSet` als
  Pflichtangabe; er vereinigt in die Kantenmenge der Quelle der Beziehung
  ([ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 1 und 2), auf den Wegen
  dort, abschließend.
- Neue Stände `Offers { relationTypeId }` (Angebotslage, Schreiber nach
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 a) und c))
  und `Link { identityId }` (Verknüpfungslage, einziger Schreiber von `iam_source_link` in `open-iam-identity`); die
  Zugriffsschranke liest `Offers`, die Prüfung geführter Attribute liest `Link`.
- Die Policy-Bedingung eines Prozessbefehls bringt die Mengen ihrer Positionen und `target.path`-Kantenmengen mit; eine
  eigene Umsetzung des `PolicyPort` ergibt `unknown`, gezählt
  ([ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 7).
- Die Architekturregeln `ARCH-NEG-41` und `ARCH-NEG-42` halten die beiden Einzelschreiber.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die beiden einzigen Fachschreiber mit dem tatsächlichen W4-Archivaufruf, der `Link`-Stand in beiden
  Persistenzadaptern und die Architekturprüfung samt all ihren Sensorbeispielen und Grenzen — Gegenstand von
  [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Dieser Slice übernimmt den
  vorhandenen
  Schreiberbestand und ergänzt die weiteren eigenen Fachwege; vorhandene Fach- und Vertragsfälle gelten fort.
- Der Träger `StandCauseStore`, die Pflichtangabe `causes` an `ObjectStore` und `RelationStore` — Gegenstand von
  [slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); die Lesungen eines
  Schritts — Gegenstand
  von
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md). Dieser Slice setzt
  beide voraus (§4).
- Das Anwenden des Löschprotokolls an einem Angebot
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b)) —
  [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md), weil es `replayDeletion` aus
  [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) voraussetzt.
- Die Bestätigung von `unknown` in `Offers` und `Link` —
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zugriffsdatensätze: Der in 315 gebaute einzige Schreiber von `iam_access_grant` mit `CauseSet` als
      Pflichtangabe ist durchgängig für die weiteren Wege gebunden; je Weg aus
      [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 ein Einheitsfall, dass
      der Träger der Kantenmenge der Quelle die Urheber enthält, darunter `TARGET_DELETED` an einem vorgemerkten
      Zugriff, die Verlängerung, `DIRECT` und `REVOKED`, je rot unter „Weg vereinigt nicht“. `SEC-53` (h) im Durchstich:
      A2 mit der Identität als Quelle (`max` an I) und als Ziel (`max` an T), je `OWN_ADVANTAGE_REJECTED`, rot unter
      „vereinigt in die Kantenmenge der Identität statt der Quelle“. `ARCH-NEG-41` und `ARCH-NEG-42` (beide
      Einzelschreiber) mit je einem Beispiel je Randform (Literal, Konstante, SQL-Text, andere Schreibweise) mit Befund,
      dem Bezug auf die Konstante des Schreibers von außen mit Befund und je einem Beispiel am Paket des Schreibers und
      an der Schemaressource unter `META-INF/open-iam/schema/` ohne Befund; rot, wenn eine Randform keinen Befund
      ergibt. Im von 315 gebauten Schreiber beweist der vorhandene tatsächliche Archivfall auch
      `TARGET_DELETED`; die weiteren hier zugeordneten Fälle ergänzen dieselbe Lösung. Beide Architekturregeln
      und ihre vollständigen in 315 gebauten Beispiele werden am erweiterten Stand erneut beobachtet.
      Die in 315 eigenständig vollständig belegten besonderen Kausalpflichten der tatsächlich gelieferten
      W4-Access-/Link-Schreibwege werden am gemeinsamen erweiterten Produktstand durch ihre tatsächlichen
      Erhaltbelege bestätigt. 561 belegt seine übrigen eigenen Wege weiter mit allen vorhandenen Fällen.
- [ ] Angebots- und Verknüpfungslage: `Offers` neu und `Link` aus 315 in `StandCauseStore`; der gemeinsame
      `PERS-CT-29`-Vertragsbestand mit Vereinigen, Lesen,
      Ersatzmenge mit und ohne Einrichtung und zwei Mandanten. Der tatsächliche gemeinsame
      Port-Vertragsbericht nach SPEC-081 ergänzt die Offers-Fälle beider Adapter, hält die Link- und
      Basisfälle aus 315/061, und führt als offenen Teil-Vermerk die verbleibenden Protection- und
      Bestätigungsanteile bis zum tatsächlichen jeweiligen Nachweis. Die Einrichtung schreibt `Offers` mit `unknown` für
      jede genannte Art. Der in 315 gebaute einzige Schreiber von `iam_source_link` vereinigt die Urheber in
      `Link`; die Prüfung geführter Attribute liest den Stand. Einheitsfälle prüfen den Schreiber und
      die schon vorhandenen Aufrufer.
      Die Quellenwege mit ihrer Bindung und den Einheitsfällen samt roter Gegenprobe je Schreibweg trägt
      [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md)
      (Anlage und Verknüpfung im Lauf, Entknüpfen, Identitätslöschung, Vermerk nach Restore mit gezähltem
      `unknown`); die in W4 bereits angewendeten Archivlöschungs- und Vermerkwege samt ihren
      tatsächlichen Fach- und Herkunftsbelegen liegen in 315.
      [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
      trägt den Aufruf beim Entfernen einer Quelle und dessen eigenen Einheitsfall, rot unter „Weg vereinigt nicht“.
      Den produktiven Nachweis SEC-53 (j) an `AccessOffers` führt
      [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md),
      SEC-53 (k) am Entknüpfen führt 460. Die Orakel stehen bei den übernehmenden Aufrufern.
- [ ] Policy-Bedingung und Ausnahmen: `SEC-53` (i) im Durchstich, rot unter „Positionen der Bedingung nicht vereinigt“
      und „`target.path` ohne Kantenmengen“; mit eigener Umsetzung des `PolicyPort` `CAUSES_MISSING` und
      `blf.causes.unknown` um eins, rot unter „ohne `unknown`“ und „ohne Zählung“. Prüfung der Befehlsmenge (`SPEC-401`
      Nr. 1), rot, sobald ein Handler eine Anfrage auf Zugriffe anmeldet. Die bestehenden Fälle `SEC-43`, `SEC-77` und
      die zur Freigabe der Zielkonfiguration (`SPEC-408` Nr. 6) tragen den Grund der Ausnahmen nach
      [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 5, je rot, wenn eine
      Person allein freigibt.
- [ ] Grenze der Einzelschreiber (Pflicht, kein Liefer-Punkt): Die in 315 gebaute Grenze von `ARCH-NEG-41` und
      `ARCH-NEG-42` (zur Laufzeit zusammengesetzter Name) steht als Zeile in `.harness/skills/reviewer.md`
      und als Grenze in
      [`harness/sensors/architecture-check.md`](../../../../harness/sensors/architecture-check.md)
      ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b); INFO I-1 im
      Nachreview der Spec-Sätze zu [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
      aus slice-558).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) und [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 stehen |
| `blf/ports/blf-api` | update | Art `Offers` am StandCauseStore; Link aus 315. |
| `blf/adapters/driven/blf-persistence-postgresql`, In-Memory-Persistenz in `blf/testing/blf-testing` | update | Träger Offers; Link aus 315 bleibt im gemeinsamen PERS-CT-29-Vertrag |
| `iam/application/open-iam-access` | update | Schreiber von `iam_access_grant`, Zugriffsschranke liest `Offers`, Wege nach [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 |
| `iam/application/open-iam-identity` | update | Schreiber von `iam_source_link`, Prüfung geführter Attribute liest `Link` |
| `blf/core/blf-process`, `blf/core/blf-policy` | update | Mengen der Policy-Bedingung je Prozessbefehl, `unknown` bei eigener Umsetzung |
| Upgrade der Einrichtung | update | `Offers` mit `unknown` je genannter Art |
| `tools/repo/architecture/`, `tools/repo/architecture/beispiele/` | abgleichen | ARCH-NEG-41/42 und vollständige Beispiele aus 315 am erweiterten Hauptquelltext belegen. |
| `.harness/skills/reviewer.md`, `harness/sensors/architecture-check.md` | abgleichen | Fortgeltende in 315 gebundene Grenzen der Einzelschreiber. |
| Testquellen der genannten Module, Durchstich-Tests | neu | Fälle aus §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) sowie
[slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegen in `done/` ;
`StandCauseStore` , die
Pflichtangabe `causes`
und die Lesungen eines Schritts stehen damit auf `main`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Policy-Bedingung (dritter Liefer-Punkt) verlangt eine
  Änderung am Vertrag des `PolicyPort`; dann geht sie in einen eigenen Slice mit Festlegung vor dem Code (B7 in
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)).
- `in-progress` → `open` (blockiert): Ein Weg ändert `iam_access_grant` oder `iam_source_link`, der in
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 bzw. Nr. 4 nicht steht
  (Re-Evaluierungs-Trigger der ADR); dann folgt eine Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle `SEC-53` (h) und (i) sind im Durchstich grün und unter ihren Mutationen rot,
`make architecture-fixtures` belegt beide Regeln, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Bestand an Wegen auf `iam_access_grant` ist breit (Anfrage, Zeitsteuerung, Rezertifizierung, Lebenszyklus,
  Restore). Ein Weg, der heute direkt über `RecordStore` schreibt, fällt erst durch `ARCH-NEG-41` auf; der Bau zieht
  die Regel deshalb vor den Umbau der Wege. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` (offen) — jeder Weg des Schreibers bringt sein `CauseSet` aus einem
Vertrag, der es liefert; `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (verkörpert) — Randformen der beiden Regeln.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

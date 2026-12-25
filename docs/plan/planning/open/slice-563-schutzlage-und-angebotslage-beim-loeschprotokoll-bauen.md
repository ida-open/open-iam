# Slice slice-563: Schutzlage und Angebotslage beim Löschprotokoll bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) und
Nr. 2, in Teilen abgelöst durch [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
Nr. 2 und Nr. 3.

**Berührte Spec-Stellen:** `SPEC-402` Nr. 2, Nr. 5, Nr. 6 (`CAU-E2E-21` e)) und Nr. 7 a), b), f), g), h) und k) ·
`SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-423` Nr. 4 b) · `SPEC-365` Nr. 4 b), c), e) und g) · `SPEC-382` Nr.
5 f) · `SPEC-125` g) · `SPEC-057` (`SEC-53` (l), Kern für den IAM-Nachweis (m)) · `ARC-004`.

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
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) und
Nr. 2 (Konsequenzen, Bau), festgelegt in
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, Zeile F01c.

**Bedrohung, im Wortlaut**
([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Kontext, Nr. 1 und
2): Nach einem Restore löscht das Löschprotokoll ein Angebot, ohne in die Angebotslage zu vereinigen; ein Prozess legt
danach eine Beziehung der Art für die Person an, deren Löschung das Angebot beendete. Und eine Person beendet den Schutz
eines Merkmals allein (`source.remove`, Ende eines Laufs oder Auftrags, Entfernen eines Ziels); ein Prozess schreibt
danach das Merkmal an ihrer eigenen Identität.

**Ziel:**

- Neuer Stand `Protection { typeId, memberId }` mit Ersatzmenge `OPERATION`; jeder Weg nach
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a), nach
  dem ein Mitglied den Beitrag eines Moduls verlässt, vereinigt seine `causes`. `open-iam-provisioning` vergleicht den
  Beitrag zu `SPEC-365` Nr. 4 b), `open-iam-identity` den zu Nr. 4 e), je vorher und nachher und
  je einmal für den ganzen Beitrag und für seinen Konfigurationsteil
  ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 3).
- Eine Transaktion mit `OPERATION` ohne bekannten Principal führt `unknown`, wenn sie in einen Stand, die Outbox, einen
  Provisionierungs- oder einen Neuberechnungsauftrag schreibt, sonst eine leere Liste
  ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2).
- Ein Prozessbefehl, der ein Attribut oder eine Beziehung schreibt, liest `Protection` jedes Mitglieds, das er
  schreibt. Bei einem Attribut einer Identität steht die Lesung von `Link { I }` aus
  [slice-561](slice-561-angebotslage-und-staende-der-waechter-bauen.md), ebenso der Weg über `MutationGuard.stands` und
  die optionalen Spalten des Trägers ohne Objekt. Dieser Slice ergänzt `Link { I }` bei einem Relationsbefehl, dessen
  Quelle die Identität I ist; der Befehl hält dabei den Quellstand geteilt gesperrt, wie `UPDATE_OBJECT` an einer
  Identität.
- `replayDeletion` von `open-iam-access` vereinigt die `causes` des Eintrags (mit `unknown`) in die Angebotslage jeder
  Art, die ein gelöschtes Angebot nennt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `MutationParticipant.replayDeletion` selbst und das Anwenden des Löschprotokolls vor `READY` —
  [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md); dieser Slice ergänzt die
  Vereinigung im
  Teilnehmer von `open-iam-access` (§4).
- Modulverzeichnis, Bindung und Austragen
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7) —
  [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md);
  Wiederanwenden als `unknown` und
  Bindung beim Einschränkungsprotokoll (Nr. 5 und 6) —
  [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md).
- Bestätigung von `unknown` in der Schutzlage (Nr. 2 d)) —
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md), Fall `CNF-02`.
- Die Pflicht, beim Entfernen eines Ziels den Handelnden zu nennen —
  [slice-602](../in-progress/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md).
- Der Weg „Entfernen eines Ziels“ mit `CAU-E2E-21` a) bis d) —
  [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md): Die Komposition bindet dafür noch keinen
  `TargetRemovalParticipant` ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-45).
- `CAU-E2E-21` e) nach der Bestätigung —
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
- Ein Einschränkungsprotokoll, das den letzten schützenden Auftrag überholt —
  [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md):
  Das Protokoll gibt es vorher nicht.
- Direkte Commands einer Person an der eigenen Identität — sie folgen `SPEC-365` Nr. 4 c) und `SPEC-348` unverändert
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Konsequenzen,
  Grenze).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Schutzlage schreiben: `Protection` in `StandCauseStore`; `PERS-CT-29` mit Vereinigen, Lesen, Ersatzmenge
      `OPERATION`, wenn nie etwas geschrieben wurde, und zwei Mandanten mit derselben Kennung. Der tatsächliche
      gemeinsame Port-Vertragsbericht nach SPEC-081 ergänzt die Protection-Fälle beider Adapter, hält die
      Basis-/Link-/Offers-Fälle aus 061/315/561 und nennt die noch ausstehenden Bestätigungsanteile im Teil-Vermerk. Je
      Weg aus [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2
      a) außer dem Entfernen eines Ziels ein Einheitsfall beim zugeordneten Aufrufer, dass der Träger die `causes`
      enthält, wenn das Mitglied den Beitrag verlässt, und unverändert bleibt, wenn nicht, je rot unter „Weg vereinigt
      nicht“; darunter die Aktivierung eines Regelpakets, die eine Eingabe eines berechneten Abgleichsmerkmals streicht
      (`causes` mit `onlyBy`), rot unter „Aktivierung vergleicht nicht“. Je Beitrag ein Fall, in dem das Mitglied den
      Konfigurationsteil verlässt und ein Auftrag bzw. Lauf es noch schützt: Der Träger enthält die `causes` sofort, rot
      unter „Vergleich allein des ganzen Beitrags“
      ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 3). Abschluss, Verwerfen und
      Überholen eines Auftrags vereinigen die `causes` ihrer Transaktion nach `SPEC-365` Nr. 4 g), auch mit `unknown`,
      je ein Fall, rot, wenn die Entscheidenden bzw. die überholende Änderung fehlen. Den produktiven Quellenbeitrag bei
      Freigabe, Laufende und Entfernen der Quelle und dessen Einheitsfälle übernimmt
      [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Quellenverwaltung.
- [ ] Lesen und unbekannte Urheber: Beim Schreiben durch den Prozessbefehl wird `Protection` für jedes geschriebene
      Mitglied auch nach Ende seines Schutzes gelesen. Der Kernfall prüft den Stand der eigenen und einer anderen
      Person. Ein Relationsbefehl mit einer Identität als Quelle liest deren `Link`: Steht U allein dort, zählt U; rot
      unter „`Link` allein bei Attributen“. Ein gleichzeitiges Entknüpfen wartet auf den Befehl oder zählt mit; rot
      unter „ohne Sperre des Quellstands“. `CAU-E2E-21` e) läuft bis `CAUSES_MISSING` an U und X: Die Initialisierung
      mit geändertem Schema führt `OPERATION` mit `unknown`, es entsteht genau ein `CAUSES_UNKNOWN`, und
      `blf.causes.unknown` steigt um eins; rot unter „leere Liste ohne `unknown`“. Eine Transaktion mit `OPERATION`, die
      in keinen Stand, kein Ereignis und keinen Auftrag schreibt, behält die leere Liste; das Verwerfen eines Auftrags
      zählt nicht. Den durchgängigen Nachweis SEC-53 (m) mit dem produktiven Aufruf `SourcePort.remove` und beiden
      Ausgängen führt [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- [ ] Angebotslage beim Löschprotokoll: `SEC-53` (l) im Durchstich: Restore mit Löschprotokoll, das ein Angebot
      löscht; danach legt ein Prozess aus Vs Ereignis R für U an und endet `FAILED` mit `CAUSES_MISSING`; rot unter
      „Anwenden vereinigt nicht in die Angebotslage“.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] Doku-Update: Die Anwenderdokumentation nennt das Negativ aus
      [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (wer den
      Schutz eines Mitglieds beendet hat, bekommt es an der eigenen Identität durch keinen Prozess mehr geschrieben).
      `docs/user/regelpakete.md`, verlinkt aus `docs/user/ziele-und-quellen.md`, nennt die Reihenfolge vor einem
      Release, das ein berechnetes Abgleichsmerkmal streicht: erst ein Regelpaket ohne die Regel aktivieren,
      dann das Release, und den Ausweg über zwei Berechtigte ohne das Merkmal
      ([ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) §Konsequenzen).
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
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 und 2 stehen |
| `blf/ports/blf-api` | update | Art `Protection` am `StandCauseStore` |
| `blf/adapters/driven/blf-persistence-postgresql`, In-Memory-Persistenz in `blf/testing/blf-testing` | update | Träger `Protection`; Fälle in `PERS-CT-29` |
| `iam/application/open-iam-provisioning` | update | Beitrag zu `SPEC-365` Nr. 4 b) vorher und nachher an den Wegen nach Nr. 2 a) |
| `iam/application/open-iam-identity` | update | Beitrag zu `SPEC-365` Nr. 4 e) vorher und nachher; Wächter nennt `Link` auch beim Relationsbefehl, `lock` hält dabei den Quellstand geteilt; die produktiven Aufrufstellen der Quellenverwaltung übernimmt slice-510. |
| `iam/application/open-iam-access` | update | `replayDeletion` vereinigt in `Offers` |
| `blf/core/blf-process`, `blf/core/blf-engine` | update | Lesung von `Protection` je geschriebenem Mitglied; `MutationTargets` nennt beim Relationsbefehl den Objekttyp der Quelle; Aktivierung eines Regelpakets |
| Testquellen der genannten Module, Durchstich-Tests | neu | Fälle aus §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-561](slice-561-angebotslage-und-staende-der-waechter-bauen.md)
und [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegen in `done/` ; damit
stehen `Offers` ,
`Link` und `replayDeletion` auf `main`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vergleich vorher und nachher verlangt in
  `open-iam-provisioning` einen neuen Port; dann gehen Schreiben (erster Liefer-Punkt) und Lesen in zwei Slices.
- `in-progress` → `open` (blockiert): Ein Weg ändert einen Beitrag, ohne in Nr. 2 a) zu stehen (Re-Evaluierungs- Trigger
  von [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)); dann folgt
  eine Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`SEC-53` (l) und `CAU-E2E-21` e) bis `CAUSES_MISSING` sind im Durchstich grün und unter ihren Mutationen rot. Die
Kernlesung und die hier gebauten Schreibwege nach Nr. 2 a) haben ihre Einheitsfälle. §7 enthält den Lerneintrag. 510
belegt die Quellenaufrufe und (m).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Wege nach Nr. 2 a) liegen in drei Modulen und im Kern (Aktivierung, Initialisierung). Fehlt einer, bleibt der
  Schutz an ihm fail-open; die Satztabelle von slice-558 nennt die Wege, und das Review hält sie gegen die Fälle; den
  Weg „Entfernen eines Ziels“ trägt [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md), bis
  dahin endet dieses Entfernen in der Komposition ohne Wirkung. **Ausgang:** bei Closure.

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
`BEO-ALL/urheberregeln-oeffnen-ketten` (verkörpert) — jeder Weg nach Nr. 2 a) bekommt einen Fall, der ohne
Vereinigung rot wird; `BEO-ALL/abschliessende-liste-unvollstaendig` (verkörpert) — die Wegeliste ist abschließend.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

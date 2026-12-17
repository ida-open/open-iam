# Slice slice-537: Nachweisprofile X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-016-fachdomaenenunabhaengiges-blf` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)); die
Aufnahme entscheidet der Mensch.

**Bezug:** [LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) a)
bis c), f), h) und i), Happy, Boundary (Ablaufgrenze, Schlüssellänge), Negative ·
[LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c)
(Grenzen der Nachweise) · [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) und
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (keine Nachweisinhalte in Audit
und Telemetrie) · [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) (Modulgrenzen
der Profile) · [LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) · die ADR der
Nachweisprofile aus [slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md)

**Berührte Spec-Stellen:** `SPEC-091` (Vertrauensgrenze, auf das Profil OIDC eingegrenzt) · `SPEC-092` (Adapterangaben
allein für OIDC) · `SPEC-042` · neue Stellen der Profile, angelegt in Liefer-Punkt 1 durch den Architect.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Neben dem Profil OIDC nimmt das BLF Nachweise der Profile X.509 mit mTLS, SPIFFE X.509-SVID und SPIFFE
JWT-SVID mit getrennten Prüfregeln entgegen, weist unbekannte oder nicht prüfbare Pflichtmerkmale ab, prüft den Besitz
des Schlüssels am Ergebnis des Handshakes und bildet den Sicherheitskontext nach
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md); vorher legt der
Architect die Prüfregeln je Profil fest.

**Herkunft:** Lastenheft 0.103.0, angenommener Antrag [CR — Providerneutrale kryptografische
Identitätsnachweise](../../cr/CR-kryptografische-identitaetsnachweise.md); zweiter von drei Slices nach
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vertrauensanker, Widerruf (CRL, OCSP), Rotation, Uhrtoleranz und Notfallentzug
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf)) —
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md); dieser Slice prüft gegen eine fest
  konfigurierte Vertrauenskonfiguration, die [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md)
  verwaltbar macht.
- Terminierung von TLS-Verbindungen — Out-of-Scope von
  [LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung); das
  Framework prüft das gelieferte Ergebnis des Handshakes. Die TLS-Prüfung bei der Initialisierung bleibt bei
  [slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md).
- Das Profil OIDC — [slice-511](slice-511-providerneutrale-authentisierung-bauen.md).
- Messung von Latenz und Fehlerrate je Profil
  ([LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) d)) —
  [slice-542](slice-542-release-nachweise-der-identitaetsnachweise-und-der-dynamischen-policy.md).
- Zielwerte, Statusalter, Uhrtoleranzen und zulässige Algorithmen innerhalb der Profile — setzt nach
  [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) eine Änderung des Lastenhefts;
  bis dahin gelten die dokumentierten bzw. konfigurierten Werte.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festlegungen des Architects vor dem Code**, als eigener Commit mit Historie-Zeile: Prüfregeln je Profil nach
      [LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) (RFC 5280, RFC 8725, RFC 8446,
      SPIFFE), Identitätsableitung und Namensraum je Profil, Proxy- und Attestierungsbindung, Untergrenze der
      Schlüssellänge
      ([LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) i)),
      Grenzen nach
      [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c),
      Fehlercodes und Audit ohne Nachweisinhalte, reproduzierbare Testnachweise ohne externes Produkt, Fälle und Zeilen
      der Rückverfolgbarkeitstabelle.
- [ ] **Profil X.509 mit mTLS:** Pfadprüfung, Erweiterungen, Namens- und Nutzungsbeschränkungen, Besitznachweis am
      Handshake-Ergebnis, Abweisung eines Zertifikats allein im Header; positive und negative Testvektoren je Norm, je
      Grenze ein Nachweis genau auf und einer über der Grenze.
- [ ] **Profile SPIFFE X.509-SVID und JWT-SVID:** Vertrauensdomäne, SPIFFE-ID als Principal-Kennung im eigenen
      Namensraum, JWT-SVID getrennt von OIDC-Access-Tokens, Empfängerbindung; Testvektoren wie oben.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Festlegungen und vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Besitznachweis übersprungen, Zertifikat im Header
      angenommen, JWT-SVID als OIDC-Token geprüft, Namensraum beim Principal-Vergleich weggelassen, Schlüssellänge unter
      der Untergrenze angenommen; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen aus
      Liefer-Punkt 1 bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst die Festlegungen (Liefer-Punkt 1) mit Spec-Review, dann Matrix und Satztabelle hier, dann Code. Den
Ort der Adapter (eigene Module neben `blf-security-oidc` oder ein Modul je Profilfamilie) entscheidet die ADR aus
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md); die Tabelle nennt die
Kandidaten.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Prüfregeln je Profil, Historie-Zeile |
| `blf/adapters/driving/` (Module der Profile nach der ADR) | neu | Prüfung je Profil, Bildung des Kontexts |
| `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | update | neue Module; neue Bibliotheken mit Version, Repository und Signaturprüfung nach `AGENTS.md` §3.1 |
| `tools/repo/` (Erzeugung der Testnachweise) | neu | reproduzierbare Zertifikate und SVIDs ohne externes Produkt |
| `blf/testing/blf-testing/` | update | Vertragsfälle der Authentisierung je Profil |
| Testdateien der neuen Module | neu | Testvektoren je Norm nach [LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) |
| `harness/README.md` §Sensors und `harness/sensors/` | update, falls ein Target hinzukommt | Zeile und Beschreibung im selben Commit |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Profil | X.509 mit mTLS · X.509-SVID · JWT-SVID |
| Pfad und Anker | gültig · unbekannter Aussteller · abgelaufen · falscher Verwendungszweck · Namensbeschränkung verletzt |
| Besitz | am Handshake nachgewiesen · fehlt · nur im Header · über autorisierten Proxy |
| Größe und Pfadlänge | auf der Grenze · über der Grenze |
| Schlüssel | Länge auf der Untergrenze · darunter |
| Principal | eigener Namensraum · gleicher Name in anderem Profil oder anderer Vertrauensdomäne |

Paare mit Rangfolge: Besitz × gültiger Pfad (ohne Besitz Abweisung); Größe × Prüfung (Grenze vor der Pfadprüfung).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) liegt in `done/` (die
ADR der Nachweisprofile steht auf `Accepted`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen verlangen für eines der Profile eine eigene
  Bibliothek mit neuer Abhängigkeit, deren Herkunft der Mensch erst vorgelegt bekommt (`AGENTS.md` §3.1); dann trägt ein
  eigener Slice dieses Profil.
- `in-progress` → `open` (blockiert): Eine Norm aus
  [LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) verlangt einen Wert, den nach
  [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) erst eine Änderung des
  Lastenhefts setzt, und ohne ihn ist kein Testvektor eindeutig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Neue Kryptografie-Bibliotheken kommen in `verification-metadata.xml`; ihre Herkunft prüft beim ersten Laden kein Lauf
  (`AGENTS.md` §3.1). Der Plan nennt sie je Komponente, bevor die Prüfsumme committet wird.
- Die Testnachweise altern (Gültigkeit von Zertifikaten); ein Fall mit fester Wanduhr bricht `SOLID-ZEIT-01`. Die
  Erzeugung nutzt die steuerbare Uhr des Testkits ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md)).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, neue Driving Adapter, den Build und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/pruefsummen-ohne-herkunftspruefung` — Risiko in §6; `BEO-ALL/randwert-ohne-fall` — die
Grenzfälle nach [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) a) stehen in der
Matrix. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.

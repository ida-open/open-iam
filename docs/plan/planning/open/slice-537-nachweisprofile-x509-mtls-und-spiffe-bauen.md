# Slice slice-537: Nachweisprofile X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) a)
bis c), f), h) und i), Happy, Boundary (Ablaufgrenze, Schlüssellänge), Negative ·
[LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c)
(Grenzen der Nachweise) · [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) und
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (keine Nachweisinhalte in Audit
und Telemetrie) · [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) (Modulgrenzen
der Profile) · [LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ·
[ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md)

**Berührte Spec-Stellen:** `SPEC-549` (Eingang, `TrustStatePort`, Prüfreihenfolge, Algorithmen, Grenzen, Normen) ·
`SPEC-550` · `SPEC-551` · `SPEC-552` · `SPEC-553` (Proxy und Attestierung) · `SPEC-555` Nr. 1 (Statusprüfung mit CRL
und OCSP, Cache) · `SPEC-558` (Gründe) · `SPEC-559` bis `SPEC-572` (Konstanten) · `SPEC-573` (`PRV-SC-01` bis
`PRV-SC-29`, Testvektoren, Messlauf) · `SPEC-548` Nr. 1 und Nr. 4 (`PROOF_CONFLICT`) · `SPEC-107`, `SPEC-279`,
`ARCH-NEG-14` (Modul `blf-security-proof`) · `SEC-121`, `SEC-123`, `SEC-127`, `SEC-128` · `ARC-115`, `ARC-118`,
`ARC-119`; `SEC-122` über Instanzen und `SPEC-555` Nr. 6 brauchen die Umsetzung von `TrustStatePort` und gehören zu
slice-538. Die Spezifikation legt
alles fest,
was dieser Slice baut; er ändert sie nicht.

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
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md), nach `SPEC-549` bis
`SPEC-553` im Modul `blf-security-proof` nach
[ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md).

**Herkunft:** Lastenheft 0.103.0, angenommener Antrag [CR — Providerneutrale kryptografische
Identitätsnachweise](../../cr/CR-kryptografische-identitaetsnachweise.md); zweiter von drei Slices nach
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Verwaltung der Vertrauenskonfiguration, Sperren, Rotation, Notfallentzug und die Umsetzung von `TrustStatePort`
  (`SPEC-554` bis `SPEC-557`,
  [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf)) —
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md). Dieser Slice legt `TrustStatePort` in
  `blf-api` an und prüft gegen ein Double im Testkit. Die Statusabfrage mit CRL und OCSP (`SPEC-555` Nr. 1) baut er
  selbst: Sie ist Teil des Prüfwegs im Adapter (`SPEC-549` Nr. 2 e)), und ohne sie ist ein Eintrag `X509_MTLS` nicht
  zulässig (`SPEC-554` Nr. 1).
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
  bis dahin gelten die vorläufigen Werte `SPEC-563`, `SPEC-565`, `SPEC-569` und `SPEC-571`.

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

- [ ] **Modul und gemeinsamer Prüfweg:** `blf-security-proof` nach
      [ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) mit der a-check-Regel
      der Build-Form und `ARCH-NEG-14`; `ProofVerifier` mit der Reihenfolge nach `SPEC-549` Nr. 2, Algorithmen,
      Schlüssellängen und Grenzen (`SPEC-559` bis `SPEC-563`), `TrustStatePort` in `blf-api` mit Double im Testkit,
      Statusabfrage mit Cache und `STATUS_INVALID` nach `SPEC-555` Nr. 1 mit `SPEC-570` und `SPEC-571`, Aufruf von
      `recordAssertion` gegen das Double, `PROOF_CONFLICT` nach `SPEC-548` Nr. 4; Vertragsfälle `PRV-SC-01` bis
      `PRV-SC-29` (darunter die Attestierung), `SEC-123` und `SEC-128`, je Grenze ein Nachweis genau auf
      und einer über der Grenze.
- [ ] **Profil X.509 mit mTLS, Proxy und Attestierung:** `SPEC-550` und `SPEC-553`, Besitznachweis am
      Handshake-Ergebnis, Abweisung eines Zertifikats allein im Header; positive und negative Testvektoren je Norm
      (`SPEC-573`).
- [ ] **Profile SPIFFE X.509-SVID und JWT-SVID:** `SPEC-551` und `SPEC-552`, SPIFFE-ID im eigenen Namensraum
      (`SPEC-548` Nr. 1), JWT-SVID getrennt von OIDC-Access-Tokens, Empfängerbindung; Testvektoren wie oben.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und jeden Satz der zitierten Kriterien
      und der berührten Stellen der Spezifikation mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Besitznachweis übersprungen, Zertifikat im Header
      angenommen, JWT-SVID als OIDC-Token geprüft, Namensraum beim Principal-Vergleich weggelassen, Schlüssellänge unter
      der Untergrenze angenommen, Statusprüfung bei unbekanntem Status übersprungen, abgelaufene Antwort aus dem Cache
      angenommen, manipulierte Antwort bei `statusRequired = false` angenommen, `recordAssertion` übergangen,
      nicht gebundene Attestierung als Merkmal übernommen; je mit dem Fall, der rot wird, in §3.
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
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); `SPEC-549` bis `SPEC-553` und
      `SPEC-555` Nr. 1 haben vor dem Code ein Spec-Review nach
      [MR-005](../../../../harness/conventions/MR-005-spec-review.md); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: Spec-Review der berührten Festlegungen, dann Matrix und Satztabelle hier, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driving/blf-security-proof/` | neu | `ProofVerifier`, Profile, Statusabfrage, Bildung des Kontexts |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/` | update | `TrustStatePort`, `TrustEntry`, `TrustCheck` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `settings.gradle.kts` | update | neues Modul; keine neue Bibliothek, kein Eintrag in `gradle/verification-metadata.xml` |
| Konfiguration von a-check und Beispiele unter `make architecture-fixtures` | update | Build-Form von `blf-security-proof`, `ARCH-NEG-14` |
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
| Status | gültig · widerrufen · unbekannt · Quelle nicht erreichbar · abgelaufen · manipuliert; je mit `statusRequired` wahr und falsch |
| Attestierung | gebunden und frisch · abgelaufen · fremdes `sub` · Instanz ohne `role = ATTESTER` |
| Principal | eigener Namensraum · gleicher Name in anderem Profil oder anderer Vertrauensdomäne |

Paare mit Rangfolge: Besitz × gültiger Pfad (ohne Besitz Abweisung); Größe × Prüfung (Grenze vor der Pfadprüfung).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die [Welle](../wave-016-fachdomaenenunabhaengiges-blf.md) ist eröffnet,
[wave-004-kern](../wave-004-kern.md) liegt in `done/` (mit vollständigen Closure-Belegen), und
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) liegt in `done/`, und
[ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) steht auf `Accepted`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Re-Evaluierungs-Trigger von
  [ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) tritt ein, etwa weil die
  JDK-Prüfung übergebener OCSP-Antworten nicht trägt; dann entscheidet der Architect per Folge-ADR, und ein eigener
  Slice
  trägt die Statusabfrage.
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

- Eigener JWS- und JSON-Code ist sicherheitskritisch
  ([ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md), Konsequenzen); die
  Negativfälle nach `SEC-121` und die Testvektoren je Norm tragen ihn.
- Die Testnachweise altern (Gültigkeit von Zertifikaten); ein Fall mit fester Wanduhr bricht `SOLID-ZEIT-01`. Die
  Erzeugung nutzt die steuerbare Uhr des Testkits ([ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md)).

- Der Abgleich bei Wellen-Eröffnung bestätigt die bereits verkörperte Herkunftsprüfung neuer Abhängigkeiten
  (`BEO-ALL/pruefsummen-ohne-herkunftspruefung`) und die normierten Randfallbelege
  (`BEO-ALL/randwert-ohne-fall`). Die konkrete Herkunft und die Fälle der Profilgrenzen werden nach §2/§3 belegt.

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
Module `blf-security-proof` (neu) und `blf-api`, den Build, die a-check-Konfiguration und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/pruefsummen-ohne-herkunftspruefung` — Risiko in §6; `BEO-ALL/randwert-ohne-fall` — die
Grenzfälle nach [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) a) stehen in der
Matrix. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.

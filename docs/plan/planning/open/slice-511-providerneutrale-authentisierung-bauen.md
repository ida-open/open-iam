# Slice slice-511: Providerneutrale Authentisierung bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Happy, Boundary,
Negative ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative ·
[LH-QA-23](../../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion) ·
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-091` · `SPEC-092` · `SPEC-096` · `SPEC-134` · `SPEC-157` · `SPEC-158` · `SPEC-159` ·
`SPEC-171` — gelesen, nicht geändert; Träger dieser Stellen nach slice-491 (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine Änderung ist ein eigener
Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-533`
· `SPEC-534` · `SPEC-536` — gelesen, nicht geändert. Die dort ebenfalls zugeordneten Stellen tragen andere: `SPEC-353`
[slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md), `SPEC-347` und `SPEC-355`
[slice-749](slice-749-startzustand-durch-den-betreiber-wieder-oeffnen.md). Zeichen im Aussteller:
`SPEC-480` Nr. 1 b) · `SPEC-382` Nr. 4.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-security-oidc` validiert Tokens, bildet den Sicherheitskontext mit verifiziertem Mandanten und erfüllt
die Kriterien in **Bezug**.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Driving Adapter für Spring Boot und Micronaut — sie trägt slice-512.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).
- Nachweisprofile nach
  [LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) (Lastenheft
  0.103.0): Welche verifizierten Merkmale der Sicherheitskontext trägt (Nachweisprofil, Gültigkeitsgrenze,
  Bearer-Kennzeichnung), legt
  [slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) fest und baut
  sie in `blf-api`; dieser Slice schreibt sie für das Profil OIDC, wenn slice-536 vorher in `done/` liegt, sonst zieht
  slice-536 `blf-security-oidc` nach. Die übrigen Profile trägt
  [slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md), Vertrauensanker und Widerruf
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md). `SPEC-091` und `SPEC-092` gelten seit
  Lastenheft 0.105.1 allein für das Profil OIDC.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] `blf-security-oidc` hat Hauptcode nach dem Vertrag der Aussteller-Ports; Tokenvalidierung, Mandant des Ausstellers
      und Abweisung ohne fachliche Mutation sind mit Fällen belegt.
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] Verbindung `oidc-issuer`: Abruf von Discovery-Dokument und JWKS über die Umsetzung aus
      [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md); die auf den Aussteller
      anwendbaren Fälle aus `SEC-17` samt (u) sind belegt (`SPEC-267` Nr. 10).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Abweisungen am Aussteller: Der Adapter ruft `IssuerRejectionPort` aus
      [slice-745](../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md).
      `ISO-09`, `SEC-112` und `SEC-114` sind in der Basiskomposition belegt.
- [ ] **E2E-Szenarien:** `KC-E2E-001`, `KC-E2E-002` laufen vollständig in `make keycloak-e2e-embedded`. Jeder Teilfall
      des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine
      Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] **Security-Fälle:** `SEC-19`, `SEC-27`, `SEC-30`, `SEC-74`, `SEC-80`, `SEC-82`, `SEC-111` (`SPEC-057`) laufen
      vollständig in `make keycloak-e2e-embedded` oder, mit gestelltem Aussteller, in `make e2e-embedded`. Jeder
      Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall
      eine Zelle, bevor der Slice nach `in-progress/` geht. `SEC-74` läuft im Testaufbau der Harness (`ISO-08`).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driving/blf-security-oidc/src/` | neu | OIDC-Adapter |
| `referenzanwendung/src/` | update | Bindung |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Matrix zum Aussteller in der Konfiguration:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | Konfiguration mit `issuer` je mit Surrogat, U+FFFF, U+FDD0, U+0000, sonst gültig und mit `https` beginnend | `OIDC_CONFIGURATION_INVALID` bei der Initialisierung, kein Token wird angenommen | Unit | Prüfung entfällt; je Zeichenklasse entfällt |

**Übergabe aus**
[slice-805](../done/slice-805-weitere-beispiele-und-schaubilder-in-der-anleitung-zur-komposition.md)
§6: `Anmeldung.kt` unter `beispiele/` der Referenzanwendung beginnt nach der Prüfung des Tokens. Der Slice hält
Beispiel, Ausschnitt und Hinweis in `docs/user/komposition.md` gegen seinen Adapter und entscheidet, ob das Beispiel
bleibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-745](../in-progress/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 braucht im Lauf einen Driving Adapter
  eines Web-Frameworks.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Isolation externer Identitätsbereiche verlangt eine Testinstanz eines Ausstellers. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice baut einen Driving Adapter.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.

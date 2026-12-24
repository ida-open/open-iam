# Slice slice-748: Ungültige Principals am Driving Port abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a)

**Berührte Spec-Stellen:** `SPEC-382` Nr. 4 · `SPEC-042` a) · `SPEC-300` Nr. 3 a) und b) · `SPEC-346` Nr. 3 · `SPEC-442`
· `SPEC-123` e) · `SPEC-366` Nr. 3 · `SEC-01` · `SEC-47` · `SEC-52` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `DefaultAuthorizationStep.resolve` weist einen `SecurityContext` nach `SPEC-382` Nr. 4 ab, nach der Prüfung
des Mandanten. Verlangt die Operation ein Ereignis, trägt es `{ system, invalid-principal }`; sonst entsteht keines.

**Herkunft:** geteilt von [slice-063](slice-063-log-der-ablehnungen.md) am 2026-12-24. Dort entsteht allein der
Logeintrag je Ablehnung. Die Prüfung schützt eine Vertrauensgrenze und schreibt ein Ereignis; sie ist ohne das Log
lieferbar und das Log ohne sie. Festgelegt nach [Review](../../../reviews/2026-12-24-spec-382-aussteller-review.md).

**Ist, geprüft am Code von `main` am 2026-12-24:** `resolve` weist allein `issuer` `system` ab, und das vor dem
Mandanten. Ein Principal mit einem Zeichen, das ein Audit-Ereignis nicht führen kann, kommt durch. `checkSource` und
`checkExemptionActor` im Audit-Entwurf lassen `system` für diese Abweisung nicht zu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Logeintrag — [slice-063](slice-063-log-der-ablehnungen.md) schreibt ihn für jede Ablehnung ohne Ereignis; hier
  belegen die Fälle allein, dass Ereignis und Antwort die Werte nicht nennen.
- Keine Änderung an `RecordPrincipalIdentity` — der ungültige Kontext endet schon in `resolve`; die Prüfungen auf
  `system` und auf Surrogate dort bleiben.
- Kein Weg, auf dem ein Principal ein Konto ausnimmt — den Port baut
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Hier nimmt allein der
  Audit-Entwurf den Akteur an; der Fall über den Port steht dann dort.
- Keine übrigen Texte von außen in Audit-Ereignissen —
  [slice-747](slice-747-texte-von-aussen-im-audit-ereignis-je-vertrag-festlegen.md).
- Keine Prüfung im OIDC-Adapter — [slice-511](slice-511-providerneutrale-authentisierung-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Abweisung:** Jeder Driving Port, der `resolve` ruft, weist einen ungültigen Principal mit `ACCESS_DENIED` ab,
      nach dem Mandanten, vor der Zuordnung und ohne Wirkung.
- [ ] **Ereignis:** Verlangt die Operation ein Ereignis, entsteht genau eines mit `REJECTED` und
      `{ system, invalid-principal }`, ohne die Werte. Der Audit-Entwurf nimmt diesen Akteur allein bei `REJECTED` an.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep.kt`) | update | Zeichenprüfung; Aussteller nach dem Mandanten prüfen |
| `blf/core/blf-model/src/main/` | update | Zeichenprüfung für einen Principal, gemeinsam mit der aus [slice-602](../in-progress/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditSourceAndTargetChanges.kt` (`checkSource`, `checkExemptionActor`) | update | `{ system, invalid-principal }` allein bei `REJECTED` zulassen |
| `blf/core/blf-catalog/src/main/` (`RulePackageCatalog.kt`) | update | Ereignis der Abweisung bei den entscheidenden Handlungen am Berechtigungsmodell |
| `blf/core/blf-security/src/test/`, `blf/core/blf-catalog/src/test/`, `blf/core/blf-model/src/test/`, `blf/ports/blf-api/src/test/` | update | Einheitsfälle |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Zustandsraum:** Mandant (fehlt, unbekannt, gesperrt, aktiv) × Principal (gültig, `system`, je Feld und Zeichenklasse
ungültig, U+0000 je Feld) × Operation (lesend, schreibend ohne verlangtes Ereignis, mit verlangtem Ereignis) × Schreiben
des Ereignisses (gelingt, scheitert). Rangfolge: Mandant vor Principal vor Zuordnung.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | `issuer` je `system`, Surrogat, U+FFFF, U+FDD0, U+0000; `principalId` je Surrogat, U+FFFF, U+FDD0; lesend und schreibend, ohne verlangtes Ereignis | `ACCESS_DENIED` vor der Zuordnung, kein Ereignis, nichts geändert | Unit | Prüfung entfällt; je Zeichenklasse entfällt |
| G2 | dieselben Werte bei einer entscheidenden Handlung | `ACCESS_DENIED`, genau ein Ereignis `REJECTED` mit `{ system, invalid-principal }`, nichts geändert, Werte nicht im Ereignis | Unit | Ereignis entfällt; Ereignis nennt den übergebenen Principal |
| G3 | wie G2, das Schreiben des Ereignisses scheitert | `PERSISTENCE_UNAVAILABLE`, nichts geändert | Unit | Code der Abweisung statt des Fehlers |
| G4 | ungültiger Principal; Mandant fehlt, ist unbekannt, ist gesperrt | `TENANT_CONTEXT_MISSING`, `TENANT_UNKNOWN`, `TENANT_SUSPENDED`; je kein Ereignis | Unit | Principal vor dem Mandanten geprüft |
| G5 | Entwurf für das Ausnehmen eines Kontos und für eine Quelländerung mit `invalid-principal` und `REJECTED` | angenommen | Unit | Akteur nicht zugelassen |
| G6 | dieselben Entwürfe mit `EXECUTED` | `IllegalArgumentException` | Unit | Akteur auch bei `EXECUTED` zugelassen |
| G7 | `principalId` mit U+0000 | nicht deshalb abgewiesen | Unit | U+0000 auch in `principalId` abgewiesen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-382` Nr. 4, `SPEC-042` a): ungültiger Kontext, `ACCESS_DENIED` | G1; Gegenprobe G7 |
| `SPEC-382` Nr. 4: nach dem Mandanten, vor der Zuordnung; `SPEC-300` Nr. 3 | G1, G4 |
| `SPEC-382` Nr. 4: verlangtes Ereignis mit `invalid-principal`, sonst keines | G1, G2, G5, G6 |
| `SPEC-382` Nr. 4: weder Ereignis noch Log nennt die Werte | G2; Log: Ausnahme, [slice-063](slice-063-log-der-ablehnungen.md) |
| `SPEC-382` Nr. 4: Aussteller im Zähler ist `system` | Ausnahme: [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Mandantenverwaltung |
| `SPEC-382` Nr. 4: Konfiguration des OIDC-Adapters | Ausnahme: [slice-511](slice-511-providerneutrale-authentisierung-bauen.md) |
| `SPEC-442` Nr. 3: Ereignis nicht schreibbar | G3 |
| `SEC-01` (c), `SEC-47`, `SEC-52`: ungültiger Principal | G1, G2, G7; die übrigen Teilfälle: Bestand |
| DoD Abweisung / Ereignis | G1, G4, G7 / G2, G3, G5, G6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` und
[slice-602](../in-progress/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) liegen in `done/`; dessen
gemeinsame Prüfung in `blf-model` wird hier erweitert. `SPEC-366` Nr. 3 e) nennt die Ausnahme (§6). Das Planreview zu
diesem Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** [slice-063](slice-063-log-der-ablehnungen.md) beginnt danach; beide ändern
`DefaultAuthorizationStep.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Operation außerhalb von `blf-catalog` verlangt schon ein
  Ereignis, und ihr Weg dorthin braucht eine neue Signatur eines Ports.
- `in-progress` → `open` (blockiert): Für eine Operation sagt kein Abschnitt, ob ihre Abweisung ein Ereignis verlangt;
  der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Zwei Sätze zum Akteur:** `SPEC-366` Nr. 3 e) sagt, `EXEMPTED` und `LIFTED` trügen nie einen Akteur des Ausstellers
  `system`; `SPEC-382` Nr. 4 verlangt ihn bei der Abweisung eines ungültigen Principals, auch wo ein Abschnitt den
  Principal nennt. Der Plan folgt `SPEC-382`; der Architect gleicht `SPEC-366` vor dem Start an. — **Ausgang:** bei der
  Closure.
- Eine spätere Operation mit verlangtem Ereignis übergeht den Akteur `invalid-principal`. — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-model`,
`blf-security` und `blf-catalog`.

**Vorgelagert — offene Beobachtungen sichten:** beim Start gegen das [Register](../observations/README.md); vorgemerkt
ist `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.

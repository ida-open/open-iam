# Slice slice-073: Ausgelieferte Policy statt fester Zuteilung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` · `SPEC-384` · `SPEC-385` · `SPEC-386` · `SPEC-388` · `SPEC-126` — gelesen, nicht
geändert.

**Verantwortlich:** Codex (slice-073)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede `Basiskomposition` mit registriertem `role` entscheidet über die ausgelieferte Policy. Der Schalter
`tenantPolicyEnabled` entfällt; maßgeblich ist allein, ob die Registry `role` führt. Ohne aktives Modell verweigert
sie alles, worüber die Policy entscheidet, und `grants` haben dort keine Wirkung. Die Referenzanwendung führt ein
Berechtigungsmodell für ihren Weg.

**Schon gebaut:** Bindung, Rechtevergleich und Modellprüfung (hinter dem Schalter), Zuweisung und Abweisung im
Prozess unter aktivem Modell, Nachholen mit und ohne entfernte Outbox-Zeile. **Fehlt:** die Bindung als Regelfall, das
Modell als Datei, der `DENY`-Teil der Gegenprobe zum Ziel und der gemeinsame Weg vom Relationswechsel bis zum
Entscheid.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md)): `E2E-042` trägt
[slice-768](../in-progress/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md),
das Entfernen von `GrantPolicy` und
  den
Keycloak-Weg unter der Policy
[slice-769](../open/slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `GrantPolicy` in Kompositionen ohne registrierte Rolle und der Keycloak-Weg unter der Policy — sie brauchen `role`
  und `account` im Betrieb und `DerivedEffectGuard`
  ([slice-608](../open/slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md),
  [slice-609](../open/slice-609-konten-in-der-basiskomposition-registrieren.md),
  [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md))
  und das Ende des Aufbaus ohne
  Typregister ([slice-610](../open/slice-610-speicherung-ohne-typregister-in-der-basiskomposition-abloesen.md)). Träger:
  [slice-769](../open/slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md).
  [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-32 bleibt bis dahin offen und nennt ihn.
- `E2E-042` — Träger: [slice-768](../in-progress/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md).
- Kein Startweg mit Rechten: Der Start der Komposition übergibt, unterschreibt und aktiviert kein Modell, und das
  Repository führt keinen Freigabeschlüssel außerhalb der Tests.
- `CursorKeyProvider` samt Prüfung beim Start — er dient allein den Berechtigungsabfragen. Träger:
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md)
  mit `PolicyQueryPort`.
- Modell der Installation für die Mandantenverwaltung — `wave-005-iam`.
- Eingebaute Policy-Datensatzpfade bei Zuweisungen, Anträgen und Kampagnen — `wave-005-iam` mit ihren
  produktiven IAM-Datensatzlesern. Die Referenzkomposition belegt hier den Objekt- und Relationsweg.
- Vertragsfälle des Policy-Ports ([ADR-0044](../../adr/0044-vertrag-des-policy-ports.md)) — Contract-Fixtures von
  `wave-002-ports`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Bindung:** Eine Komposition mit registriertem `role` bindet die ausgelieferte Policy ohne Schalter. Ohne
      aktives Modell ist jede Entscheidung der Policy eine Verweigerung, auch mit übergebenen `grants`. Ein fehlender
      Pflichtvertrag aus `SPEC-388` Nr. 1 hält den Start an, außer `CursorKeyProvider` (§1).
- [x] **Modell:** Die Referenzanwendung führt ein Berechtigungsmodell mit Prüffällen als Datei. Es knüpft die ersten
      Rechte an `call.permissions` und nennt die Rolle des Wegs über `permission`. Ein Principal ohne zugeordnete
      Identität übergibt es mit zwei Unterschriften und aktiviert es über `RuleCatalogPort`, ohne Erlaubnis.
- [x] **Weg:** Ein Relationswechsel ändert in PostgreSQL den berechneten Wert. Der Prozess weist die Rolle zu und
      beendet sie nach dem nächsten Wechsel. Der Entscheid der Policy folgt beiden Übergängen. Dieselbe Frage nach
      einer Relation ergibt `ALLOW` bei passendem und `DENY` bei abweichendem Zielattribut.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Stufe und wird unter ihrer Mutation rot; die Satztabelle stimmt
      mit dem gebauten Stand überein.
- [x] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
  eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Policy nach registriertem `role`; `tenantPolicyEnabled` entfällt |
| `referenzanwendung/src/main/resources/regelpakete/` | neu | Berechtigungsmodell des Wegs mit Prüffällen |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu / update | Neue Klasse zu Z-1, Z-4 bis Z-6, Z-8 und Z-9; `TenantPolicyGraphDurchstichTest.kt` zu Z-7; Umbau von `BasiskompositionTest.kt` und `ProzessRechteFixture.kt` |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/` | update | Z-2, Z-3; `BasiskompositionTest.kt` und `GleichheitsformenStartTest.kt` ohne Schalter |
| `docs/user/autorisierung-einrichten.md` | update | Ein Satz zum Beispielmodell; Wortlaut im [Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md) |
| `tools/repo/process-proof/soll.tsv` | update, soweit betroffen | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Umbau der Fixtures:** `MutationRightsFixture` und `ProzessRechteFixture` säen heute mit abgeschalteter Policy. Sie
legen ihren Bestand künftig wie `TenantPolicyGraphFixture` über `insertFixture` samt Datensätzen des Lebenszyklus an,
nicht über Befehle. Seit slice-296 nutzt auch `ProzessEreignisVorteilDurchstichTest.kt` (`POL-E2E-033`, Teilfall
`EMIT_EVENT`) `MutationRightsFixture`; beide Fälle bleiben unter der ausgelieferten Policy grün. Kein Fall ändert dabei
seine Erwartung oder die Version seines Modells. `GleichheitsformenStartTest` und `BasiskompositionTest` wählen die
Policy über die Registry statt über den Schalter.

**Abgleich vor dem Bau nach 615 und 796:** Auch die Berechnung, die Rollenprofile im Starttest und die
Schemaabfrage des Regelgraphen wechseln zur Modellbindung. Der Prüfaufbau von 796 gibt `schema.read` über das Modell.
Die Berechnung prüft die beiden Registry-Profile. Die Versionen der vorhandenen Modelle bleiben gleich.

**Benannt statt gebaut:** Z-1 und Z-6 tragen die Verweigerung ohne Modell, Z-4 und Z-5 die Grenzen des ersten Stands,
Z-7 das nicht passende Ziel und Z-8 den Entzug. Die Eigenbegünstigung trägt Z-9. Die übrigen Grenzen des Policy-Ports
tragen die Vertragsfälle aus §1. Die Mandantentrennung im Graphen und die Abweisung bei Ausfall bleiben bei den
Policy-Fällen aus §3. Den Aufbau ohne Rolle und die Installation grenzt §1 ab.

**Matrix:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| Z-1 | Registry mit `role`, `grants` erlauben `object.create`, kein Modell; Principal mit `iam-admin` legt an | `ACCESS_DENIED`, kein Objekt, kein Ereignis | Bindung fällt auf `GrantPolicy` zurück | E2E |
| Z-2 | Registry ohne `role` | Start wie bisher mit `GrantPolicy` | Bedingung umgekehrt | Unit |
| Z-3 | Registry mit `role`, je ein Pflichtvertrag fehlt | `PORT_NOT_CONFIGURED` mit dem Namen des Ports, vor der ersten Verbindung | Prüfung für einen Port entfernt | Unit |
| Z-4 | Kein Modell; Principal ohne Identität übergibt und aktiviert das Modell der Referenzanwendung mit zwei Unterschriften | aktiv; danach gelingt die Anlage aus Z-1 | Aktivierung fragt die Policy | E2E |
| Z-5 | wie Z-4 mit einer Unterschrift; ferner mit zugeordneter, nicht aktiver Identität | abgewiesen und auditiert; es ist weiter kein Modell aktiv | Zahl der Unterschriften bzw. Zustand der Identität nicht geprüft | E2E, soweit nicht in `TenantModelPostgresTest` belegt |
| Z-6 | Start der Komposition mit leerem Katalog | kein aktives Modell, kein Ereignis der Aktivierung | Start aktiviert die Datei | E2E |
| Z-7 | `relation.create` bei gleicher Rolle, gleichem Zieltyp und Pfad; Zielattribut passt bzw. weicht ab; Quelle neutral | `ALLOW` bzw. `DENY` | `condition` des `target` nicht ausgewertet | E2E (`TenantPolicyGraphDurchstichTest`) |
| Z-8 | Relation der Identität wechselt auf eine Einheit mit passendem Wert, danach zurück; auslösend ist eine andere Person | Wert, Zuweisung und Entscheid `ALLOW`; danach Zuweisung beendet und `DENY` | Entzug nicht ausgeführt; Policy liest beendete Zuweisungen | E2E |
| Z-9 | wie Z-8, auslösend ist die begünstigte Person | keine Zuweisung, `OWN_ADVANTAGE_REJECTED` im Audit | Urheber der Relation fehlt im Vergleich | E2E, soweit nicht in `ProzessUrheberDurchstichTest` belegt |

**Satztabelle:**

| Satz | Zelle oder Ausnahme |
|---|---|
| `SPEC-384` Nr. 2 a) und f): Rolle, Ziel | Z-7, Z-8 |
| `SPEC-384` Nr. 5 und Nr. 6 a), c): Aktivierung ohne Erlaubnis, zwei Unterschriften, Identität | Z-4, Z-5 |
| `SPEC-384` Nr. 7: ohne Modell `DENY`, kein Startweg | Z-1, Z-6 |
| `SPEC-384` Nr. 8: Modell der Installation | Ausnahme: `wave-005-iam`, [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) |
| `SPEC-385` Nr. 2: Reihenfolge der Entscheidung | Ausnahme: belegt in `blf-policy` |
| `SPEC-386` Nr. 8: Urheber der gelesenen Kanten | Z-9 |
| `SPEC-388` Nr. 1: Pflichtverträge | Z-3; Ausnahme `CursorKeyProvider`: [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) |
| [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4: ausgelieferte Policy statt fester Zuteilung | Z-1, Z-2; Kompositionen ohne `role`: Ausnahme, [slice-769](../open/slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md) |
| DoD Bindung / Modell / Weg | Z-1 bis Z-3 / Z-4 bis Z-6 / Z-7 bis Z-9 |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

### Fall → Ziel

Der Vertrag zur expliziten Anwahl entfällt mit dem Schalter. Der Start ohne Rolle und die Abweisung einer Rolle
ohne Quelle werden getrennt geprüft.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `BasiskompositionTest` „Modellpolicy in Bestandsprofil und Identity-Profil ohne Rolle meldet EffectiveRoleSource“ | `GleichheitsformenStartTest` „eine Registry mit Rolle ohne Identität endet bereits vor dem Verbindungsaufbau“ | `BasiskompositionTest` „Identity ohne Rolle verwendet die feste Zuteilung“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt auf `main`, und kein Slice in `in-progress/` hat offene Änderungen an `Basiskomposition.kt` außerhalb seines
Zweigs. Das
[Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md) ist eingearbeitet, die Nachschau bestanden. Der
Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-296.

**Berührungen — wer als Zweiter auf `main` geht, zieht nach:**
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
[slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md),
[slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) und
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) in
`Basiskomposition.kt` und, soweit dort genannt, `tools/repo/process-proof/soll.tsv`;
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
außerdem bei
`PolicyQuellen.kt`. [slice-742](../done/slice-742-code-beispiele-in-der-anleitung-zur-komposition.md) berührt
dieser Slice nur in `harness/` und der Matrix, solange er `docs/user/komposition.md` nicht ändert.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-768](../in-progress/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Umbau der Fixtures verschiebt Modellversionen bestehender Fälle; er geht als
  eigener Slice voraus.
- `in-progress` → `open` (blockiert — Carveout?): Eine Folge-ADR zu
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) ändert den Startweg ohne Modell.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** entfallen. Z-5 prüft den Modellbezug bei beiden Abweisungen. §7 nennt den Beleg.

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

**2026-12-28** · Mit `role` folgt die Basiskomposition dem aktiven Berechtigungsmodell. Vor der ersten Aktivierung
verweigert sie fachliche Zugriffe. Für die erste Aktivierung sind zwei Signaturen nötig.
Der Rollenweg in PostgreSQL zeigt
Zuweisung und Entzug für dieselbe Person. Die [Validierung](../../../reviews/2026-12-28-slice-073-validierung.md)
bestätigt den Bedarf. Die persönliche Abnahme steht aus. Das Profil ohne Rollen folgt in slice-769 nach §1.

**Prüfung.** Der [Erstbericht](../../../reviews/2026-12-28-slice-073.md) benennt den fehlenden Modellbezug
bei gesperrter Identität. Die [Nachschau](../../../reviews/2026-12-28-slice-073-nachschau.md) und die
[Nachprüfung](../../../reviews/2026-12-28-slice-073-nachschau-2.md) bestätigen die Korrektur für Übergabe und
Aktivierung. Die [Verifikation](../../../reviews/2026-12-28-slice-073-verifikation.md) belegt Z-1 bis Z-9,
die gültigen Integrationsstempel und die Matrix ohne Formbefund.

**Standbezug.** Die Sicherung vor der Korrektur der lokalen Commitnachrichten und der Stand auf `main`
haben für alle 35 Commits bis zur Validierung paarweise identische Git-Bäume. Links steht der frühere Stand.

| Sicherung | Stand auf `main` | Beleg |
|---|---|---|
| `8f3a6cb47` | `3208664df` | Implementer-Lauf |
| `fc6ddeaa8` | `69b0286e3` | Hauptzweig |
| `571c69c02` | `bf45c45b0` | Gates und Nachschau |
| `0c26d5509` | `0afe28930` | Prüfstand |
| `b61eda71a` | `eb099c0f0` | Verifikation |
| `802a033ef` | `659f639a2` | Validierung |

**Läufe.** Der Implementer fuhr `make gates e2e-embedded` auf `3208664df` mit Exit 0.
Die Closure prüfte beide Targets getrennt und nacheinander. `make stempel-check` bestätigte die Stempel.
`make gates` auf `main` endete mit Exit 0.

| E2E-Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded` | `659f639a2` | 0 |
| `make keycloak-e2e-embedded` | `659f639a2` | 0 |

**Steering-Loop-Eintrag.** Beim Vergleich der Policy mit der festen Zuteilung braucht der Principal das Schreibrecht
für jedes gesetzte Attribut. Sonst kann schon die Attributprüfung die Anlage abweisen und der Test bleibt trotz
falscher Policy grün. Z-1 schaltet in der Gegenprobe die Bindung für beide Prüfungen aus.

**Register.** Der [Auditbeleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-073.md)
hält die ergänzte Prüfung von Z-5 fest.
Die nächste Wellen-Closure prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

# Slice slice-492: Positionen der Spezifikation ab SPEC-200 ohne Nachweis Trägern zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 · die Stellen ab
`SPEC-200` der [Spezifikation](../../../../spec/specification.md) unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis); die Liste ergibt der Messbefehl in §3.

**Berührte Spec-Stellen:** — (gelesen, nicht geändert).

**Verantwortlich:** Claude · Zweig `slice-492`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Stelle der Spezifikation ab `SPEC-200` unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) bekommt genau einen Träger; am Planstand `0fef4057d`
sind es 155. Die Klassen und ihre Trägerform legt
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 fest; Form und Regeln sind
dieselben wie
in [slice-490](../done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) und
[slice-491](../done/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md),
deren
Lerneinträge hier gelten. Als letzter der drei Slices gleicht er die ganze Liste „Ohne Nachweis“ seines
Closure-Stands mit allen drei Zuordnungstabellen ab und ordnet Positionen zu, die nach den Startmessungen der beiden
Vorgänger hinzukamen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Produktcode — die Träger bauen; dieser Slice ordnet nur zu (§6 der Welle).
- Keine Änderung der Spezifikation — eine Spec-Lücke bekommt einen Träger, der Wortlaut ändert sich erst dort.
- Keine Neuzuordnung von Positionen, die slice-490 oder slice-491 schon zugeordnet haben — deren Tabellen gelten;
  der Abgleich prüft nur, ob jede Position eine Zeile hat.
- Keine Änderung der Matrix von Hand — `make spec-abdeckung` erzeugt sie; eine Stelle verlässt „Ohne Nachweis“ erst
  mit einem getaggten Fall.
- Keine neue Welle — ein neuer Produkt-Slice bekommt eine offene Welle oder eine Zeile unter „Nächste Wellen“ der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Die Zuordnungstabelle in §3 führt je Stelle der Startmessung genau eine Zeile: Stelle, Klasse nach Nr. 4 der
      ADR, Träger als Link oder Kennung und Grund. Eine zurückgezogene Stelle (etwa `SPEC-297`) nennt den
      Status, nicht einen Träger für einen Fall.
- [x] Jeder Slice als Träger nimmt seine Stellen an: Ein bestehender Slice nennt sie in **Berührte Spec-Stellen**
      und in seiner
      DoD; ein neuer Slice liegt per `cp` aus der Vorlage in `open/`, mit `Welle:` auf eine offene Welle oder eine
      Zeile unter „Nächste Wellen“. Eine Stelle der Klasse Spec-Lücke nennt den fehlenden Satz. Ein Target (Gate)
      und eine vorschreibende Stelle (Verfahren) stehen mit Kennung in der Tabelle und bestehen.
- [x] Gesamtabgleich: Der Mengenvergleich der ganzen Liste „Ohne Nachweis“ am Closure-Stand mit der ersten Spalte
      der Tabellen aus slice-490, slice-491 und diesem Plan ist in beide Richtungen leer, nachdem neu hinzugekommene
      Positionen hier zugeordnet sind; §7 nennt Befehl und Ergebnis.

### Abnahme- und Closure-Pflichten

- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 (Zuordnungstabelle) | update | Stelle, Klasse, Träger und Grund je Stelle, dazu neu hinzugekommene Positionen |
| `docs/plan/planning/open/slice-*.md` (bestehende Träger: 078, 279, 280, 297, 303, 462, 502, 503, 505 bis 514) | update | Stelle in **Bezug** bzw. Berührten Spec-Stellen und in der DoD annehmen; slice-297, 508, 509 und 512 bekommen die Startbedingung, die sie zuletzt fertig macht |
| `docs/plan/planning/open/slice-521-*.md` bis `slice-525-*.md` (neue Träger, 5 von höchstens 15) | neu | Per `cp` aus der Vorlage: Test `SPEC-500` (slice-521), lesende Kern-Ports, Archivseiten und Herunterfahren (slice-522), `DerivedEffectGuard` (slice-523), Schlüssel-Provider der Referenzanwendung (slice-524), Prüfung der Rückverfolgbarkeitstabelle (slice-525) |
| [Roadmap](../in-progress/roadmap.md) „Nächste Wellen“ | update, bedingt | Ein neuer Produkt-Slice wird zu einem der wichtigsten Slices einer Zeile |

**Startmessung.** Auf dem Stand von `main` nach dem letzten Merge:

```bash
make test && make spec-abdeckung
awk '/^## Ohne Nachweis/{f=1;next} /^## /{f=0} f && /^\| \[/' docs/developer/spec-abdeckung.md \
  | grep -o '^| \[SPEC-[0-9]*' | awk -F- '$2 >= 200' > build/positionen-spec-ab-200.txt
wc -l < build/positionen-spec-ab-200.txt
```

Am Planstand `0fef4057d` zählt die eingecheckte Matrix 155 Stellen. Den Gesamtabgleich fährt derselbe `awk`-Aufruf
ohne Filter am Closure-Stand gegen die erste Spalte der drei Tabellen; der Lauf nennt den Vergleichsbefehl in §7.

**Zuordnungstabelle.** Eine Zeile je Stelle, sortiert wie die Matrix, gemessen am Stand `d7d9c0759`:

| Stelle | Klasse | Träger | Grund |
|---|---|---|---|
| [SPEC-200](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Versionierung nach SemVer mit Migrationshinweis gibt es nicht; die Veröffentlichung baut slice-513. |
| [SPEC-201](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Kein Modul wird unter der Group-ID veröffentlicht; die Maven-Publikation baut slice-513. |
| [SPEC-202](../../../../spec/specification.md#spec-202--rollen-und-freigaben) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Freigabe, Risikoakzeptanz und Release-Nachweis gibt es nicht; die übrigen Nummern nennen Rollen, deren Pfade die Träger von `SPEC-224`, `SPEC-236` und `SPEC-267` bauen. |
| [SPEC-203](../../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Leistungs-, Skalierungs- und Wiederherstellungsmessung nach dieser Stelle gibt es nicht; die Skalierungsmessung misst nur die Neuberechnung. |
| [SPEC-204](../../../../spec/specification.md#spec-204--usability-prüfung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Usability-Prüfung gibt es nicht. |
| [SPEC-205](../../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Kein Connector der Cloud- und Infrastruktur-Ziele hat Hauptcode, also auch keine Testumgebung. |
| [SPEC-206](../../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Einen AWS-Connector gibt es nicht. |
| [SPEC-209](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Testklasse „verzögert sichtbar oder mit Retry“ gibt es nur in E2E und Security-Runner, die slice-512 und slice-518 bauen. |
| [SPEC-211](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine WAL-Archivierung der Persistenz und ihre Messung (`SPEC-203`) gibt es nicht. |
| [SPEC-214](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) | Höchstversuche, Backoff, Timeout, Wartefristen und `FAILED` sind für `EVALUATE_RULE`, `APPLY_COMMAND`, `BRANCH` und die Warteschritte gebaut (`ProcessKernel`). `RulePackage` weist `EMIT_EVENT` und `INVOKE_ACTIVITY` ab (`NOT_SUPPORTED_STEPS`); die Regel zu `Retry-After` aus `PROVISIONING_BACKOFF` hat ohne Activity keinen Eingang. `EMIT_EVENT` baut slice-296, `INVOKE_ACTIVITY` slice-297, der nach slice-296 startet. |
| [SPEC-215](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Operation dahinter ist gebaut. |
| [SPEC-216](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Operation dahinter ist gebaut. |
| [SPEC-217](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Operation dahinter ist gebaut. |
| [SPEC-218](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; `ProvisioningOrderPort` hat keine Umsetzung in `src/main`, und kein anderer Slice baut sie; slice-512 baut sie mit. |
| [SPEC-219](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; `ProvisioningOrderPort` hat keine Umsetzung in `src/main`, und kein anderer Slice baut sie; slice-512 baut sie mit. |
| [SPEC-221](../../../../spec/specification.md#spec-221--scim-testinstanz-und-konformitätslauf-der-integrations-e2e) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Der Konformitätslauf läuft auch mit dem verteilten SCIM-Target in der weiteren Komposition, die zuletzt fertig wird. Connector und Testinstanz baut slice-501. |
| [SPEC-223](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Prüfpunkte werden nur geprüft (`StoredAuditVerifier`), nicht erzeugt; eine Wiederholung der Signatur gibt es nicht. |
| [SPEC-226](../../../../spec/specification.md#spec-226--zeitgesteuerte-übergänge-und-löschfrist) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; zeitgesteuerte Übergänge und Löschfrist fehlen. |
| [SPEC-228](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; den Lebenszyklus dahinter baut slice-510. |
| [SPEC-229](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-230](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-231](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-232](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-233](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `IdentityLifecyclePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-234](../../../../spec/specification.md#spec-234--lebenszyklus-e2e-szenarien-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch in jeder weiteren Komposition, die zuletzt fertig wird. Den Lebenszyklus baut slice-510. |
| [SPEC-242](../../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch in jeder weiteren Komposition, die zuletzt fertig wird. `PSEUDO-E2E-006`, `009` und `011` bestehen. Rückführung baut slice-279, Läufe slice-280, Schreiben slice-317, Kern-Fixtures slice-168; den Zuschnitt der Fälle legt slice-463 fest. |
| [SPEC-243](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-524](../open/slice-524-pseudonymisierungsschluessel-der-referenzanwendung-bereitstellen.md) | `PseudonymKeyProvider` setzt HMAC-SHA-256 nur in `testFixtures` um (`MemoryKeyProviders`); die Referenzanwendung bindet keinen Provider. Den Writer baut slice-317, die Läufe slice-280. |
| [SPEC-245](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-524](../open/slice-524-pseudonymisierungsschluessel-der-referenzanwendung-bereitstellen.md) | `randomBytes` des `PseudonymKeyProvider` gibt es nur in `testFixtures`; die Referenzanwendung bindet keinen Provider. Den Writer baut slice-317. |
| [SPEC-246](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-524](../open/slice-524-pseudonymisierungsschluessel-der-referenzanwendung-bereitstellen.md) | AES-256-GCM des Tresors setzt nur der Provider in `testFixtures` um; die Referenzanwendung bindet keinen Provider. Siegelung beim Schreiben: slice-317, beim Rekey: slice-280. |
| [SPEC-247](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-279](../open/slice-279-produktive-rueckfuehrung-anbinden.md) | `ReidentificationPort` hat keine Umsetzung in `src/main`; Freigabe und ihre Dauer fehlen. |
| [SPEC-248](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) | `PseudonymizationRunPort` hat keine Umsetzung in `src/main`; die Läufe fehlen. |
| [SPEC-250](../../../../spec/specification.md#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen) | Verfahren | [`spec/specification.md`](../../../../spec/specification.md#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen) `SPEC-250`, Absatz „Bestätigung der Einordnung“ | Die Bestätigung der Einordnung ist eine Inspektion ohne maschinellen Lauf; die Stelle schreibt sie dem Datenschutzbeauftragten vor der Abnahme vor. |
| [SPEC-251](../../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1) | Verfahren | [`spec/specification.md`](../../../../spec/specification.md#spec-202--rollen-und-freigaben) `SPEC-202` Nr. 10 | Der Abgleich ist eine Inspektion des Security Owners vor der Freigabe; die Stelle schreibt sie vor, den Eintrag in den Release-Nachweis baut slice-513. |
| [SPEC-252](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Rückführung dahinter baut slice-279. |
| [SPEC-261](../../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `tools/repo/durchstich-schema.sh` pinnt den Generator nur für das E2E; einen Migrationsschritt der Referenzanwendung gibt es nicht. |
| [SPEC-274](../../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Runner und Artefakte des Migrationsschritts gibt es nicht. |
| [SPEC-275](../../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Ein Basis-Image des Migrationsschritts gibt es nicht. |
| [SPEC-276](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Eine TLS-Prüfung mit Mindestlänge des RSA-Schlüssels gibt es nicht. |
| [SPEC-277](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | Eine TLS-Prüfung der PKCS#1-Zertifikate gibt es nicht. |
| [SPEC-279](../../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) | Produkt | [slice-078](../open/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md) | `make architecture-check` hält HEX-01 bis HEX-05, `make contract-test` ARCH-NEG-03 und ARCH-NEG-04, das Review ARCH-NEG-07; die Regel ARCH-NEG-20 fehlt in `.a-check.yml` und wird zuletzt fertig. |
| [SPEC-280](../../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) | Produkt | [slice-525](../open/slice-525-pruefung-der-rueckverfolgbarkeitstabelle-bauen.md) | Die Stelle sagt zu, dass jede Kennung des Lastenhefts genau einmal in der Tabelle steht und der Nachweis ein Gate, Szenario, Sicherheitsfall oder eine Inspektion nennt. Das ist prüfbar, aber kein Gate und keine Regel von `make docs-check` prüft die Tabelle. |
| [SPEC-282](../../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen Migrationsschritt der Referenzanwendung mit Exit 2 bei Abweichung gibt es nicht. |
| [SPEC-283](../../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `e2e-report` setzt Nr. 3 und 4 für die Basiskomposition um; weitere Komposition und Parität fehlen. |
| [SPEC-284](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Messung des 95. Perzentils gibt es nicht; die REST-Leseoperation baut slice-512. |
| [SPEC-285](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Messung des 95. Perzentils gibt es nicht; die REST-Mutation baut slice-512. |
| [SPEC-287](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht. |
| [SPEC-297](../../../../spec/specification.md#spec-297--zurückgezogen) | Zurückgezogen | [„SPEC-297 — zurückgezogen“](../../../../spec/specification.md#spec-297--zurückgezogen) | Die Überschrift trägt „zurückgezogen“; die Kennung bleibt vergeben. |
| [SPEC-298](../../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Bestückung weiterer Kompositionen gibt es nicht; die Basiskomposition ist die einzige. |
| [SPEC-303](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; `TenantAdministrationPort` baut slice-510. |
| [SPEC-305](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `TenantAdministrationPort` hat keine Umsetzung in `src/main`; der Löschlauf fehlt. |
| [SPEC-306](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `TenantAdministrationPort` hat keine Umsetzung in `src/main`; der Löschlauf fehlt. |
| [SPEC-307](../../../../spec/specification.md#spec-307--nachweis-je-baustein) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Testumgebung und E2E je Baustein gibt es nur für die Bausteine der Basiskomposition; die übrigen Adapter haben keinen Hauptcode. |
| [SPEC-310](../../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` hat keine Umsetzung in `src/main`; `open-iam-governance` hat keinen Hauptcode. |
| [SPEC-311](../../../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `SodExceptionPort` hat keine Umsetzung in `src/main`. |
| [SPEC-312](../../../../spec/specification.md#spec-312--rezertifizierung) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `RecertificationPort` hat keine Umsetzung in `src/main`. |
| [SPEC-313](../../../../spec/specification.md#spec-313--berechtigungsberichte) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `AccessReportPort` hat keine Umsetzung in `src/main`. |
| [SPEC-316](../../../../spec/specification.md#spec-316--persistenzschema-der-governance) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `open-iam-governance` hat keinen Hauptcode, also kein Schema; die Tabellen der Anfragen baut slice-508, die der Rollen slice-507. |
| [SPEC-317](../../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch in jeder weiteren Komposition, die zuletzt fertig wird. Die Governance-Pfade bauen slice-507 bis slice-509. |
| [SPEC-318](../../../../spec/specification.md#spec-318--fehlercodes-der-governance) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Kein Code der Governance setzt diese Fehlercodes; die Codes der Anfragen und Rollen liefern slice-508 und slice-507 mit. |
| [SPEC-319](../../../../spec/specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung) | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | Einen Active-Directory-Connector gibt es nicht. |
| [SPEC-320](../../../../spec/specification.md#spec-320--active-directory-fehlerklassen) | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | Einen Active-Directory-Connector gibt es nicht. |
| [SPEC-321](../../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e) | Produkt | [slice-505](../open/slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) | Einen Active-Directory-Connector gibt es nicht. |
| [SPEC-322](../../../../spec/specification.md#spec-322--active-directory-integrations-e2e-szenarien) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch mit dem verteilten AD-Target in der weiteren Komposition, die zuletzt fertig wird. Den Connector baut slice-505. |
| [SPEC-323](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-324](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | `SodExceptionPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-325](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Worker der Governance gibt es nicht; die Fälligkeiten der Anfragen baut slice-508. |
| [SPEC-326](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Worker der Governance gibt es nicht; die Fälligkeiten der Anfragen baut slice-508. |
| [SPEC-327](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Rollenänderung baut slice-507. |
| [SPEC-328](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Rollenzuweisung baut slice-507. |
| [SPEC-329](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Anfragen baut slice-508. |
| [SPEC-330](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Ausnahmen baut slice-509. |
| [SPEC-331](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Rezertifizierung baut slice-509. |
| [SPEC-332](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Berichte baut slice-509. |
| [SPEC-333](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) | Kein Code schreibt diese Ereignisse; die Ereignisse der Rollen und Anfragen liefern slice-507 und slice-508 mit. |
| [SPEC-334](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-335](../../../../spec/specification.md#spec-335--identity-provider-der-referenzanwendung) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Keycloak führt die Anmeldung in beiden Kompositionen; die weitere wird zuletzt fertig. `blf-security-oidc` hat keinen Hauptcode, ihn baut slice-511. |
| [SPEC-342](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; Anlage und Verantwortung baut slice-462. |
| [SPEC-343](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) | `IdentityPort` hat keine Umsetzung in `src/main`; kein Code schreibt das Ereignis. |
| [SPEC-344](../../../../spec/specification.md#spec-344--organisation-datierung-und-dienstidentitäten-e2e-szenarien-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch in jeder weiteren Komposition, die zuletzt fertig wird. Organisation und Identität bauen slice-461 und slice-462, Datierung slice-510. |
| [SPEC-347](../../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `PrincipalBootstrapPort` hat keine Umsetzung in `src/main`. |
| [SPEC-351](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; `PrincipalLinkPort` baut slice-511. |
| [SPEC-353](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `PrincipalLinkPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-355](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `PrincipalBootstrapPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-361](../../../../spec/specification.md#spec-361--beteiligte-und-zurückgehaltene-werte) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; `open-iam-source-csv` hat keinen Hauptcode. |
| [SPEC-363](../../../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `InventoryPort` hat keine Umsetzung in `src/main`. |
| [SPEC-364](../../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `InventoryPort` und `TargetAdoptionPort` haben keine Umsetzung in `src/main`. |
| [SPEC-367](../../../../spec/specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Szenarien laufen auch in jeder weiteren Komposition, die zuletzt fertig wird. Quellen und Bestandsaufnahme baut slice-510. |
| [SPEC-369](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-370](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-371](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-372](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-373](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-374](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode; die Konstante fehlt im Code. |
| [SPEC-375](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode; die Konstante fehlt im Code. |
| [SPEC-376](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode; die Konstante fehlt im Code. |
| [SPEC-377](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `open-iam-source-csv` hat keinen Hauptcode; die Konstante fehlt im Code. |
| [SPEC-378](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-379](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `InventoryPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-380](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-381](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `SourcePort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-394](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | `PolicyQueryPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-395](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | `PolicyQueryPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-396](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-397](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-398](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Berechtigungsabfragen baut slice-514. |
| [SPEC-399](../../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Messung wird zuletzt fertig (`wave-008-release` folgt auf die weitere Komposition). Die Szenarien brauchen `PolicyQueryPort` (slice-514), Kampagnen (slice-509), Lebenszyklus (slice-510) und die weitere Komposition (slice-512). |
| [SPEC-400](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Leistungsmessung der Policy nach `SPEC-203` gibt es nicht. |
| [SPEC-404](../../../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen) | Produkt | [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) | `DerivedEffectGuard` hat keine Umsetzung; die Basiskomposition weist ihn als `PORT_NOT_CONFIGURED` aus. Die Wege nach Nr. 2 bauen slice-507, slice-508 und slice-510; slice-523 startet nach ihnen. |
| [SPEC-405](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; `UndeterminedValuePort` hat keine Umsetzung in `src/main`, und kein anderer Slice baut sie; slice-512 baut sie mit. |
| [SPEC-406](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-407](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; Abbildung und Übernahme der Ziele baut slice-507. |
| [SPEC-409](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-507](../open/slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | `TargetMappingPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-410](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-412](../../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `DeputyPort` hat keine Umsetzung in `src/main`. |
| [SPEC-413](../../../../spec/specification.md#spec-413--auswahl-der-beantragbaren-rollen) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` und `RoleCatalogPort` haben keine Umsetzung in `src/main`. |
| [SPEC-414](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Vertretung baut slice-508. |
| [SPEC-415](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; den Katalog der Angebote baut slice-508. |
| [SPEC-422](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-423](../../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessOfferPort` hat keine Umsetzung in `src/main`. |
| [SPEC-424](../../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessGrantPort` hat keine Umsetzung in `src/main`. |
| [SPEC-425](../../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` hat keine Umsetzung in `src/main`. |
| [SPEC-426](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Angebote baut slice-508. |
| [SPEC-427](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Zugriffe baut slice-508. |
| [SPEC-430](../../../../spec/specification.md#spec-430--messaging-adapter-für-apache-kafka) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `blf-messaging-kafka` hat keinen Hauptcode. |
| [SPEC-431](../../../../spec/specification.md#spec-431--messaging-adapter-für-nats) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `blf-messaging-nats` hat keinen Hauptcode. |
| [SPEC-432](../../../../spec/specification.md#spec-432--integrationen-für-spring-boot-und-micronaut) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `blf-spring-boot-starter` und `blf-micronaut` haben keinen Hauptcode. |
| [SPEC-433](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `DeputyPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-434](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | `FrameworkLifecycle` ist nur in `testFixtures` umgesetzt; Frist und Konstante fehlen in `src/main`. |
| [SPEC-435](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | `PostgresArchive.list` nimmt die Seitengröße als Argument; die Konstante und ihre Prüfung mit `ARCHIVE_CONFIGURATION_INVALID` fehlen. |
| [SPEC-436](../../../../spec/specification.md#spec-436--sammelanfrage) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` hat keine Umsetzung in `src/main`. |
| [SPEC-437](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-508](../open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) | `AccessRequestPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-456](../../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | `BusinessLogicRuntime` hat keine Umsetzung in `src/main`; Eingaben, Ergebnisse und Decision Trace liefert slice-303. |
| [SPEC-466](../../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `REG-E2E-016` und `017` bestehen; die übrigen brauchen Pfade mit Broker und weiterer Komposition; den Zuschnitt der Fälle legt slice-463 fest. |
| [SPEC-467](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Operation dahinter ist gebaut. |
| [SPEC-481](../../../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse) | Produkt | [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | `AuditQueryPort` ist nur in `testFixtures` von `blf-testing` umgesetzt (`MemoryAuditQuery`); `src/main` hat keine Umsetzung. |
| [SPEC-485](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; die Freigabe der Konten baut slice-510. |
| [SPEC-488](../../../../spec/specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Weitere Kompositionen gibt es nicht; den Zuschnitt der Fälle legt slice-463 fest. |
| [SPEC-489](../../../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge) | Produkt | [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | `RecalculationJobPort` ist nur in `testFixtures` von `blf-testing` umgesetzt (`MemoryRecalculationJobs`); `src/main` hat keine Umsetzung. |
| [SPEC-490](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-495](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) | `RecordPseudonymKeyStore` hält den Bestand, aber einen Abgleich im Abstand und die Prüfung mit `PSEUDONYMIZATION_CONFIGURATION_INVALID` gibt es nicht. |
| [SPEC-496](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht. |
| [SPEC-498](../../../../spec/specification.md#spec-498--nachweis-von-genehmigungen) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Unterschriebene Records der Gates und ihre Prüfung gibt es nicht. |
| [SPEC-499](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Einen Vertrauensanker der Genehmigungen gibt es nicht. |
| [SPEC-500](../../../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) | Test | [slice-521](../open/slice-521-festlegungen-der-spezifikation-ab-spec-200-an-gebauten-pfaden-belegen.md) | Die Stelle legt die Vertragsfälle selbst fest; jede genannte Kennung steht im Testkit unter `src/main` (`blf-testing`, `SRC-CT-01` bis `05` in `open-iam-testing`) und läuft mit `make contract-test`; der Tag fehlt. |
| [SPEC-502](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Eine Betriebsart der Genehmigungen gibt es nicht. |
| [SPEC-503](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `TargetReferencePort` hat keine Umsetzung in `src/main`; der LDAP-Connector fehlt. |
| [SPEC-505](../../../../spec/specification.md#spec-505--sap-successfactors-zugang-feldadressen-abruf-und-grenzen) | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | `open-iam-source-successfactors` hat keinen Hauptcode. |
| [SPEC-507](../../../../spec/specification.md#spec-507--connector-für-sap-successfactors) | Produkt | [slice-506](../open/slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md) | Einen Connector für SAP SuccessFactors gibt es nicht. |
| [SPEC-508](../../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Die Pflichtfälle laufen auch mit dem verteilten SuccessFactors-Target in der weiteren Komposition, die zuletzt fertig wird. Den Connector baut slice-506. |
| [SPEC-533](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `IssuerRejectionPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-534](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `IssuerRejectionPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-535](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode; die Abweisungen baut slice-511. |
| [SPEC-536](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `IssuerRejectionPort` hat keine Umsetzung in `src/main`; die Konstante fehlt im Code. |
| [SPEC-538](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-350](../done/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) | `make coverage-check` hält das Ziel 80 für alle Module; das Ziel 75 für `blf-persistence-postgresql` (Zeile `ziele:`) baut slice-350. |
| [SPEC-539](../../../../spec/specification.md#3-defaults-und-konstanten) | Gate | `make coverage-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | Das Gate hält jede Untergrenze aus `tools/repo/coverage/untergrenzen.txt`, `testkit` als geschlossene Menge und nennt eine höhere Untergrenze als Hinweis; die Gleichheit mit dem Wert der Stelle hält der Pin `coverage-line-floor` von `make docs-check`. Dass Senken eine ADR braucht, hält das Review (`AGENTS.md` §3.6). |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-491](../done/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md) liegt
in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung braucht mehr als 15 neue Träger-Dateien —
  jeder trägt den vollen Prozess; der Planner teilt dann nach Abschnitten der Spezifikation. Die Zahl steht in der
  Datei-Tabelle in §3.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung von slice-485 legt keine Klasse fest, in die eine
  Stelle fällt; dann braucht sie eine Folge-Entscheidung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Gesamtabgleich aus §2 ist leer, jeder Slice als Träger nimmt seine Stellen an, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zwischen den Startmessungen der drei Slices wächst die Liste, weil die Spezifikation neue Stellen bekommt; der
  Gesamtabgleich findet sie, und dieser Slice ordnet sie mit zu. — **Ausgang:** entfallen, siehe §7.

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

**Startmessung.** `make test && make spec-abdeckung` lief auf `d7d9c0759` mit Exit 0 („2383 Faelle mit Kennung,
488 Festlegungen ohne Nachweis, 0 Befunde“); die eingecheckte Matrix blieb unverändert. Die Liste ab `SPEC-200` zählt
155 Stellen, wie am Planstand.

**Mengenvergleich.** Die Liste ab `SPEC-200` gegen die erste Spalte der Zuordnungstabelle:

```bash
sed 's/^| \[//' build/positionen-spec-ab-200.txt | sort > build/s492-soll.txt
awk '/^\*\*Zuordnungstabelle/{f=1} /^## 4/{f=0} f' docs/plan/planning/*/slice-492-*.md \
  | grep -o '^| \[SPEC-[0-9]*' | sed 's/^| \[//' | sort > build/s492-ist.txt
comm -3 build/s492-soll.txt build/s492-ist.txt | wc -l
uniq -d build/s492-ist.txt | wc -l
```

Ergebnis: 155 Tabellenzeilen; `comm -3` gibt 0 Zeilen aus (in beide Richtungen leer), `uniq -d` 0. Klassen: Test 1,
Produkt 150, Gate 1, Verfahren 2, Spec-Lücke 0, Zurückgezogen 1. Beide Vergleiche liefen nach der Umstufung erneut auf
derselben Matrix (im Diff unverändert); das Ergebnis blieb 155, 0 und 0 bzw. 488, 0 und 0.

**Gesamtabgleich.** Die ganze Liste „Ohne Nachweis“ (Kennung und, bei einer Position des Lastenhefts, Kriterium)
gegen die erste Spalte der Tabellen von slice-490, slice-491 und slice-492:

```bash
awk '/^## Ohne Nachweis/{f=1;next} /^## /{f=0} f && /^\| \[/' docs/developer/spec-abdeckung.md | cut -d'|' -f2 \
  | sed -E 's/\]\([^)]*\)//; s/\[//; s/ +$//; s/^ //' | sort > build/s492-gesamt-soll.txt
for s in 490 491 492; do awk '/^\*\*Zuordnungstabelle/{f=1} /^## 4/{f=0} f' docs/plan/planning/*/slice-$s-*.md \
  | grep '^| \['; done | cut -d'|' -f2 | sed -E 's/\]\([^)]*\)//; s/\[//; s/ +$//; s/^ //' \
  | sort > build/s492-gesamt-ist.txt
comm -3 build/s492-gesamt-soll.txt build/s492-gesamt-ist.txt | wc -l
uniq -d build/s492-gesamt-ist.txt | wc -l
```

Ergebnis: je 488 Zeilen (185 aus slice-490, 148 aus slice-491, 155 aus diesem Slice); `comm -3` 0, `uniq -d` 0.

**Umstufung nach Review.** Der Träger ist der Slice, der die Stelle zuletzt vollständig macht; geprüft ist die ganze
Klasse Produkt, die Gründe nennen die übrigen beteiligten Slices.
Die E2E-Stellen, die nach ihrem Wortlaut auch in jeder weiteren Komposition laufen, gehen an slice-512 (`wave-007`
folgt auf `wave-005` und `wave-006`): `SPEC-221`, `SPEC-234`, `SPEC-242`, `SPEC-317`, `SPEC-322`, `SPEC-335`,
`SPEC-344`, `SPEC-367` und `SPEC-508`, wie schon `SPEC-307`, `SPEC-466` und `SPEC-488`. `SPEC-399` geht an slice-513,
weil die Messung nach der weiteren Komposition fertig wird. `SPEC-404` geht an den neuen slice-523, der nach slice-507,
slice-508 und slice-510 startet. `SPEC-243`, `SPEC-245` und `SPEC-246` gehen an den neuen slice-524 (Provider), weil
slice-317 den Writer baut. `SPEC-214` wird Produkt bei slice-297: `EMIT_EVENT` und `INVOKE_ACTIVITY` sind nicht
gebaut, und die Regel zu `Retry-After` hat ohne Activity keinen Eingang; slice-297 startet nach slice-296. `SPEC-280`
wird Produkt beim neuen slice-525: Der Satz ist prüfbar, es fehlt der Prüfer. Startbedingungen machen die Reihenfolge
fest: slice-508 nach slice-507, slice-509 nach slice-507 und slice-508, slice-512 nach slice-514. Die REST-Stellen zu
`ProvisioningOrderPort` und `UndeterminedValuePort` trägt slice-512 mit der Umsetzung dieser Ports, weil kein anderer
Slice sie baut. Abgegeben haben ihre Stellen slice-168, slice-317, slice-501 und slice-516; ihre Pläne sind unverändert.
Der Plan von slice-350 bleibt unverändert, sein Zweig führt `SPEC-538` schon in Kopf und DoD.

**Träger.** Fünf neue Träger liegen per `cp` aus der Vorlage in `open/` (Grenze 15): slice-521 (Test, `SPEC-500`),
slice-522 (lesende Kern-Ports, Archivseiten und Herunterfahren), slice-523 (`DerivedEffectGuard`), slice-524
(Schlüssel-Provider der Referenzanwendung) und slice-525 (Prüfung der Rückverfolgbarkeitstabelle). 18 bestehende Träger
nehmen ihre Stellen in **Berührte Spec-Stellen** und in der DoD an: slice-078, slice-279, slice-280, slice-297,
slice-303, slice-462, slice-502, slice-503 und slice-505 bis slice-514; dazu slice-350, dessen Zweig die Stelle selbst
annimmt. Die Klasse Test steht nur bei `SPEC-500`, wo das Testkit unter `src/main` (`blf-testing` und
`open-iam-testing`) der Gegenstand ist, weil die Stelle die Vertragsfälle selbst festlegt. Kein neuer Träger ist einer
der wichtigsten Slices einer Zeile unter „Nächste Wellen“; die Roadmap bleibt unverändert.

**Risiko aus §6:** entfallen — die Messung am Stand `d7d9c0759` zählt 488 Positionen, und der Gesamtabgleich über die
drei Tabellen ist leer; keine Stelle kam zwischen den Startmessungen hinzu.

**Gesamtabgleich am Closure-Stand.** Nach dem Merge von `main` mit der Matrix aus slice-350 (`167ccedd4`) ergab der
Befehl oben 488 zu 488 Zeilen, `comm -3` 0, `uniq -d` 0; keine Position kam hinzu oder fiel weg.

**Belege:** [Review](../../../reviews/2026-12-17-slice-492-review.md) mit Nachschau auf `12f64cc7e` (nicht blockierend;
N-1 bis N-3 schloss die Closure in `30c3b6e5c`: keine unbekannten Targets in den Gründen, der Port-Punkt von slice-512
als Teil eines Liefer-Punkts, das Ziel von slice-525 auf die Formen der Stelle begrenzt; N-4 bleibt als Risiko bei
slice-168, das `SPEC-242` zwei Szenarien beisteuert und nicht trägt; N-5 entfällt, slice-350 liegt in `done/`) ·
[Verifikation](../../../reviews/2026-12-17-slice-492-verifikation.md) auf `94f3f3852`, ohne blockierenden Befund.
`make gates` grün auf `12f64cc7e` und auf dem Stand für `main`. Der Diff ändert nur Planungsdokumente, keinen
Auslöser nach `SPEC-542` Anm. 10 Nr. 7; E2E-Läufe entfallen.

**Steering-Loop:** Ein Träger ist der Slice, der die Stelle zuletzt vollständig macht; gleiche Gründe bekommen den
gleichen Träger. `BEO-ALL/zusage-als-spec-luecke-gefuehrt` erreicht mit diesem Slice drei Belege und geht mit
`BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` in die Steering-Loop-Einträge der Closure von
[wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Register:** neue Belege in `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (F-2),
`BEO-ALL/zusage-als-spec-luecke-gefuehrt` (F-3) und im neuen Eintrag
`BEO-ALL/traeger-macht-die-stelle-nicht-zuletzt-fertig` (F-1).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Planungsdokumente,
keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — Prüfpunkt der Klasse Spec-Lücke (§2); ein drittes
  Auftreten macht den Eintrag zur Lücke mit eigenem Slice.
- `BEO-ALL/abgleich-ohne-vollstaendigkeit` (offen, 2×) — die Vollständigkeit hält der Gesamtabgleich in §2, nicht
  die Durchsicht.
- `BEO-ALL/zuordnung-nach-position-statt-gegenstand` (offen, 1×) — der Träger folgt dem, was die Stelle festlegt,
  nicht dem Abschnitt, in dem sie steht.
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (verkörpert) — deshalb nimmt jeder Träger seine Stellen in der
  eigenen Datei an.

Alle berührten Sub-Areas GF.

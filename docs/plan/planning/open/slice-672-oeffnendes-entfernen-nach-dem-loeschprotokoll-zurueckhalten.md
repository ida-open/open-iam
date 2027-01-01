# Slice slice-672: Öffnendes Entfernen nach dem Löschprotokoll zurückhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) ·
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) ·
[ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md) (zweiter Grund zum Zurückhalten)

**Berührte Spec-Stellen:** `SPEC-676` Nr. 1 a) (3), e) (5) und g) Zeilen 3 und 10 · `SPEC-675` Nr. 2 c) · `SPEC-677`
Nr. 7 a) · `SPEC-679` Nr. 4 d) · `SPEC-253` Nr. 12 e) · `SPEC-085` (`E2E-065` (f) bis (q), (s), (w))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Löscht das Löschprotokoll nach einem Restore einen Nachbarn eines geschützten Objekts, öffnet das im Ziel
keinen Zugang: Ein Eintrag, dessen Entfernen erweitert, bleibt stehen und ist gemeldet, bis die Fachdomäne die Änderung
genehmigt.

**Herkunft:** [ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md), vom Operator am
2026-12-23 angenommen. Ein eigener Slice und kein Teil von
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md), weil jener schon drei Liefer-Punkte
trägt und dies vierzehn eigene E2E-Teilfälle hat.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schutz des Typs, Wächter und Genehmigung —
  [slice-670](slice-670-geschuetzte-typen-einer-externen-fachdomaene.md).
- Angaben zur Wirkung des Entfernens und Zurückhalten je Bindung —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Ablösen einer Bindung mit zurückgehaltenem Inhalt —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md): Berührt ein Fall zwei Teile, trägt ihn der spätere.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Zurückhalten:** Öffnendes Entfernen aus dem Löschprotokoll wird zurückgehalten und gemeldet, alles andere läuft;
      H-1 bis H-9 und H-16 sind grün, ihre Mutationen rot.
- [ ] **Ende und Tilgung:** Das Zurückhalten endet allein nach `SPEC-676` Nr. 1 e) (5), und danach bleibt keine Kennung
      des gelöschten Nachbarn; H-10 bis H-15 und H-17 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, woran die Fachdomäne das Zurückgehaltene erkennt und wie sie
      es auflöst.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-666, 658 und 670 bleiben grün. G-5 aus slice-657 entfällt mit diesem Slice samt
      Beispiel.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Zurückgehaltener Inhalt je Ressource und Quellobjekt, Ende, Tilgung, Meldung |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/GeschuetzterTypLoeschungTest.kt` <!-- d-check:ignore (geplante Datei) --> mit der Testfachdomäne aus slice-670 | neu | `E2E-065` |
| neutrales Schema und DDL für den E2E-Lauf | update | neue Angaben am Ressourcenbestand |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> und sein Lauf | update | H-16 und H-17 |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | G-5 entfällt |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | neue Fälle in `make e2e-embedded` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

H-1 bis H-15 laufen als E2E in `make e2e-embedded` (`E2E-065`), H-16 und H-17 (Träger B) im Vertragslauf der
Bibliothek in `make test`. „Eintrag“ ist die einzige Einschränkung des
fortbestehenden Objekts; er stammt vom gelöschten Nachbarn und trägt eine Zielkennung mit synthetischen Personendaten.

| Zelle | Teil | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| H-1 Initialisierung | (f) | Gelöschtes geschütztes Objekt bzw. gelöschter Nachbar: `READY`, Objekt und Relation fehlen, der Bedarf zum gelöschten Objekt ist entfallen | `applied` verlangt beim Löschprotokoll eine Genehmigung; Bedarf zum gelöschten Objekt bleibt; nach einer nicht geprüften Änderung wird ein weiterer Bedarf erfasst |
| H-2 Eintrag bleibt | (g) | Der Eintrag bleibt im Ziel, `removalWithheld` und Meldung stehen, kein Auftrag entfernt ihn; die Kennung steht allein im zurückgehaltenen Inhalt | Öffnender Eintrag ohne Genehmigung entfernt; Zurückhalten nicht gemeldet |
| H-3 Hinzufügen war offen | (h) | Der Eintrag erreicht das Ziel nicht | Auftrag des Sicherungsstands fügt den Nachbarn hinzu |
| H-4 Übrige Aufträge | (j) | Ein Mitglied, dessen Entfernen nicht öffnet, wird entzogen; ein Aufbau mit unverändertem Bedarf löst nichts aus | Zurückhalten sperrt jeden Auftrag der Ressource; auch ein einschränkender Entzug wird zurückgehalten; Aufbau mit unverändertem Bedarf beendet es |
| H-5 Anlage ohne die Einschränkung | (k) | Offene Anlage bzw. im Ziel fehlende Ressource mit `RESTORE`: Sie entsteht nicht, `REMOVAL_NOT_AUTHORIZED` ist gemeldet; nach der genehmigten Änderung entsteht sie mit deren Inhalt | Ressource ohne die zurückgehaltene Einschränkung angelegt |
| H-6 Neu erfasster Bedarf | (l) | Der Eintrag bleibt nach der neuen Erfassung und nach dem Kommen und Gehen eines zweiten Bedarfs; die übrige Änderung wirkt | Jede neue Erfassung beendet das Zurückhalten; ein zweiter Bedarf beendet es auf Dauer |
| H-7 Gemeinsame Ressource | (n) | Sperrendes Mitglied mit `memberRemovalGrants` `ALWAYS`: Es bleibt im Ziel | Ein weiterer Bedarf an der Ressource hebt das Zurückhalten auf |
| H-8 Zwei Nachbarn | (q) | Allein der Eintrag des gelöschten wird entzogen, weil das Entfernen nicht öffnet | Auch ein allein einschränkender Entzug wird zurückgehalten |
| H-9 Löschen der Ressource | (o) | Letzter Bedarf entfällt, Löschfreigabe aus dem Sicherungsstand: nicht gelöscht. Neue Freigabe mit denselben `demands`: gelöscht. In eigenem Lauf `KEEP`: bleibt stehen, nichts mehr zurückgehalten | Löschfreigabe des Sicherungsstands hebt es auf; neue Löschfreigabe beendet es nicht; `KEEP` beendet es nicht |
| H-10 Genehmigte Änderung | (m) | Nach der Verifikation findet der Scanner die Kennung nirgends mehr | Kennung bleibt nach dem Entzug in einem abgeschlossenen Auftrag |
| H-11 Eintrag nicht im Ziel | (i) | Er wird nicht wieder hinzugefügt, `DriftHandler` wird dazu nicht gefragt; nach dem vollständigen Lesen findet der Scanner die Kennung nirgends mehr | Kennung bleibt gespeichert, obwohl der Eintrag nicht im Ziel steht; als Abweichung vorgelegt |
| H-12 Bindung wartet | (p) | Die Angabe bleibt, bis ein Lesen nach dem Warten sie klärt | Angabe entfällt, während die Bindung nach dem Restore wartet |
| H-13 Quellobjekt gelöscht | (s) | Das Löschprotokoll löscht danach auch das geschützte Objekt: Der Eintrag wird entzogen, nichts ist zurückgehalten, nach der Verifikation keine Kennung mehr | Zurückhalten bleibt nach dem Löschen des Quellobjekts bestehen |
| H-14 Zwei Quellobjekte, eines gelöscht | (w) | Zwei geschützte Objekte verlangen denselben Eintrag, eines wird gelöscht: Der Eintrag bleibt im Ziel und gemeldet | Das Ende für ein Quellobjekt beendet das Zurückhalten des Inhalts |
| H-15 Danach das andere geändert | (w) | Nach der genehmigten Änderung des anderen wird der Eintrag entzogen | Zurückhalten endet erst mit dem Löschen beider |
| H-16 Deaktivieren | B, Zusatz nach `SPEC-676` Nr. 1 e) (5) | Folgt aus dem Löschprotokoll ein öffnendes `DISABLE`, wird es wie das Löschen zurückgehalten und gemeldet; eine Löschfreigabe von davor hebt es nicht auf | Allein `DELETE` zurückgehalten |
| H-17 Entfernen erweitert nicht mehr | B, Zusatz nach `SPEC-676` Nr. 1 e) (5) | Nach einer späteren Ableitung erweitert das Entfernen des Eintrags nicht mehr: Das Zurückhalten endet, der Eintrag wird entzogen | Zurückhalten endet allein mit einer genehmigten Änderung |

Eine öffnende Entfernung kann zugleich wegen einer Schutzmaßnahme zurückgehalten sein
([ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md)); jeder der beiden Gründe endet für sich.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Wirkung des Entfernens | öffnet als Ganzes · beim letzten Eintrag · bei jedem · öffnet nicht |
| Quellobjekte des Inhalts | eines · zwei; keines · eines · alle gelöscht; genehmigt geändert · neu erfasst |
| Eintrag im Ziel | vorhanden · fehlt · nicht gelesen, weil die Bindung wartet |
| Stand der Sicherung | verifiziert · Hinzufügen offen · Anlage offen · Löschfreigabe erteilt |
| Weiterer Bedarf | keiner · verlangt den Eintrag · verlangt anderes an derselben Ressource |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat H-1 bis H-17 gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) und
[slice-670](slice-670-geschuetzte-typen-einer-externen-fachdomaene.md) liegen in `done/`; Löschfreigabe und Löschumfang
aus slice-666 liegen damit vor. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den
Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) beginnt; kein
Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Zurückhalten und Tilgung gehen nicht
  zusammen in einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Vierzehn Teilfälle mit je einem Restore verlängern `make e2e-embedded`. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.

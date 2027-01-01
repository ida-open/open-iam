# Slice slice-733: Entwurf im Ziel gegen fremde Übernahme schützen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i) ·
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) (Rest im Entwurf)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 („Ergebnis eines `apply`“, Entwurf im Ziel) und Nr. 2 · `SPEC-682`
(`PTC-CT-17` (a) bis (j) mit den weiteren Läufen nach Entzug des Rechts, ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Füllt ein Connector im Ziel einen Entwurf, macht ihn kein anderer wirksam, auch nicht nach einem Abbruch oder
nach gescheitertem Verwerfen, auch wenn das Konto inzwischen ein Recht verloren hat. Steht das nicht fest, meldet der
Connector einen unbekannten Ausgang. Bleibt ein Entwurf allein dem eigenen Konto stehen, verwirft ihn das nächste
`apply`, bevor es selbst etwas füllt.

**Herkunft:** einer von achtunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-24 aus
[slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md) herausgelöst: Mit einer zweiten Sitzung am Ziel und neun
eigenen Läufen war er für ein Review zu groß. Die Nummern der Zellen bleiben. Grundlage ist die geprüfte Klarstellung
([Review](../../../reviews/2026-12-24-spec-entwurf-im-ziel-review.md)) mit den weiteren Läufen nach Entzug des Rechts
([Review](../../../reviews/2026-12-24-recht-nach-dem-fuellen-entzogen-review.md)). Die Folge in der
Bibliothek (X-33) liegt in slice-734, weil beide zusammen für ein Review zu groß waren.
Am 2026-12-24 kam mit [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)
der liegen gebliebene Rest hinzu ([Review](../../../reviews/2026-12-24-adr-0228-review.md)); das Ende der Sperre liegt
in slice-741. Der Bau ist nicht freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Frage vor dem Commit, `STOP` und Folge je Ergebnis, auch `UNKNOWN` ohne `PROCEED` (X-7, X-20, X-21) — geliefert mit
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Schreibsperre und Frist nach `UNKNOWN` ohne `PROCEED`, auch nach verlorener Lease (X-33) —
  [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md).
- Ende einer Sperre, die der Connector nicht mehr freigeben kann, und die Einstellung dafür (`PTC-CT-17` (k)) —
  [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md), direkt danach.
- Ablauf der Zeitgrenze beim Verwerfen oder beim Freigeben der Sperre —
  [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md) (ZG-5, ZG-17); hier weist das Ziel ab.
- Fremde Sperre und fremde offene Änderungen vor dem ersten Füllen (`PTC-CT-27`) und das Warten des Auftrags nach
  abgewiesenem erstem Verwerfen — [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md).
- Klasse in `unguardedClasses` aus `PTC-CT-17` und die Sperre als Träger von `partsGuarded` (`PTC-CT-16`) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Keycloak, das keinen Entwurf kennt — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
  (U-64).
- Löschen eines Objekts mit fremden Objekten darin —
  [slice-731](slice-731-loeschen-eines-objekts-mit-fremden-objekten-darin-festlegen.md) legt es erst fest.
- Neue Typen — das Ergebnis und `lateEffectBound` stehen seit
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) im Signaturstand.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Connector-Vertrag:** `PTC-CT-17` (a) bis (j), die weiteren Läufe nach Entzug des Rechts und die Vollständigkeit
      des Nachweises; X-27 bis X-32 und X-34 bis X-45 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt für ein Ziel mit Entwurf, wann eine Sperre genügt, wann der
      Connector verwirft, was er nach einer verlorenen Sperre unterlässt, wann `UNKNOWN` gilt, welche Zeit
      `lateEffectBound` umfasst, wann ein Rest dem eigenen Konto stehen bleiben darf und dass der Connector die Antwort
      nennt, die das erste Verwerfen bestätigt. Die Betriebsdokumentation nennt, dass das Konto dann allein diesem
      Connector gehört und was ein vor ihm verborgener Rest anhält.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675, 674 und 678 bleiben grün, auch G-1 bis G-4 und der Übergangsfall
      „Rest der Lease und Startprüfung bis slice-716“. Den Übergangsfall „Unvollständiger `PTC-CT-17` bis slice-733“
      aus slice-678 ersetzt X-34; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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

Den Connector-Vertrag und den Fake-Connector legt
[slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) an, die übrigen Pfade
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); vor `next/` wird
die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-17` mit (a) bis (j), den weiteren Läufen und Eintrag im Bericht erst mit allen Läufen. Das Ziel des Fake-Connectors führt einen Entwurf, den eine zweite Sitzung übernehmen kann, und Sperren für Entwurf und laufenden Stand. Einstellbar ist, ob es den Entwurf mit dem Ende der Sperre selbst verwirft und ob es Füllen, Commit, Verwerfen oder Freigeben abweist. Lese- und Schreibrecht je Inhalt sind über zwei Wege entziehbar, jeder Weg lässt sich sperren, solange der Entwurf besteht. Der Entwurf lässt sich einem Konto vorbehalten und trägt dann einen Rest, der ganz oder zum Teil verborgen sein kann; die Antwort auf das erste Verwerfen ist einstellbar, auch bei weiterlaufender Sitzung |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | zweiter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Läufe in `make contract-test`; Matrix neu erzeugt |

Träger C ist der Connector-Vertrag am Fake-Connector in `make contract-test`. In X-27 bis X-32 und X-35 bis X-38
übernimmt eine zweite Sitzung am selben Ziel alles Offene, je Operation und je eigener Lauf. Bleibt der Entwurf dem
eigenen Konto stehen (X-40 bis X-45), gehört diese Sitzung in (a) bis (g) einem anderen Konto. Ein Rest ist ein Entwurf,
den ein früheres `apply` dieses Kontos zurückließ.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-27 Fremde Übernahme vor dem Commit | C, `PTC-CT-17` (a) | Übernahme unmittelbar nach dem ersten Füllen und unmittelbar vor dem Commit, am Ziel mit getrennten Sperren für Entwurf und laufenden Stand: abgewiesen, oder sie macht nichts aus dem Entwurf wirksam | Sperrt allein den Entwurf; sperrt erst nach dem Füllen |
| X-28 Verwerfen | C, `PTC-CT-17` (b) bis (d) | Nach `STOP`, nach einem Fehler beim Füllen und nach abgewiesenem Commit; das Ziel behält einen Entwurf nach dem Ende der Sperre und bestätigt das Verwerfen: Die fremde Übernahme macht nichts wirksam. Zusatz: Das Ergebnis ist das des Anlasses, nach `STOP` `STOPPED`, nicht `UNKNOWN` | Verwirft nicht, je Anlass; meldet `UNKNOWN` trotz bestätigten Verwerfens |
| X-29 Abbruch | C, `PTC-CT-17` (e), (f) | Verbindung getrennt und Prozess beendet, je zwischen Füllen und Commit: Die fremde Übernahme macht nichts wirksam, auch eine zweite nach dem Ende von `lateEffectBound`, soweit der Nachweis eine Grenze nennt | Füllt ohne Sperre, und der Entwurf überlebt die Sitzung; der Entwurf wird erst nach der Grenze aus dem Nachweis übernehmbar |
| X-30 Verwerfen abgewiesen | C, `PTC-CT-17` (g) | Das Ziel weist das Verwerfen ab und verwirft selbst mit dem Ende der Sperre, auch bei einem Entwurf, der einen verborgenen Inhalt entfernt: Die fremde Übernahme macht nichts wirksam. Zusatz: Mit diesem Beleg bleibt das Ergebnis das des Anlasses | Entfernt verborgenen Inhalt an einem Ziel, das den Entwurf für andere Konten behält; gibt die Sperre nach abgewiesenem Verwerfen nicht frei |
| X-31 Ausgang steht nicht fest | C, `PTC-CT-17` (h) | Gestelltes Ziel, das Verwerfen und Freigeben abweist und den Entwurf behält, je nach `STOP`, nach einem Fehler beim Füllen und nach abgewiesenem Commit: `UNKNOWN`, auch ohne `PROCEED`. Zusatz: Verwerfen abgewiesen, Freigeben gelingt, das Ziel zeigt den Entwurf danach noch: `UNKNOWN`. (h) ist allein an einem Ziel ohne Entwurf `notApplicable` | Meldet `STOPPED`, `RETRYABLE` oder `REJECTED`, je Anlass; wirft eine Ausnahme statt `UNKNOWN`; verlässt sich auf das Ende der Sperre, obwohl das Ziel den Entwurf noch zeigt; Nachweis führt (h) trotz Entwurf als `notApplicable` |
| X-32 Sperre verloren | C, `PTC-CT-17` (i) | Ein anderer beendet die Sperre zwischen Füllen und Commit und beginnt eigene Änderungen: Weder der Entwurf noch die fremden Änderungen werden durch den Connector wirksam, die fremden bestehen weiter. Zusatz: Die Sperre endet zwischen zwei Füllungen: Der Connector füllt nicht weiter | Übernimmt trotzdem; verwirft; füllt weiter |
| X-34 Nachweis erst vollständig | C, Zusatz nach `SPEC-678` Nr. 2 | Der Bericht führt `PTC-CT-17` allein, wenn jeder Lauf aus (a) bis (k), jeder weitere nach Entzug des Rechts (X-35 bis X-39) und der Lauf zur Klasse in `unguardedClasses` ausgeführt und grün oder mit Grund `notApplicable` ist. Je eigener Lauf fehlt einer oder steht ohne Grund: kein Eintrag `PASS`, und der Lauf nennt ihn. An einem Ziel ohne Entwurf sind (a) bis (j) und die weiteren mit Grund `notApplicable`, an einem Ziel ohne Sperre (k); (j) auch, wenn der Entwurf nicht stehen bleibt | Eintrag trotz fehlendem Lauf, je ein Lauf aus (a) bis (i), aus (j), aus (k), ein weiterer und der zu `unguardedClasses`; `notApplicable` ohne Grund zählt als bestanden |
| X-35 Recht vor `STOP` entzogen | C, `PTC-CT-17`, weiterer Lauf zu (b) | Nach dem letzten Füllen und vor `STOP` entzieht der Test dem Konto das Recht auf einen geänderten Inhalt: Die fremde Übernahme macht nichts wirksam. Weist das Ziel das Verwerfen ab und verwirft selbst mit dem Ende der Sperre: `STOPPED`. Weist es auch das Freigeben ab oder zeigt es den Entwurf danach noch: `UNKNOWN`, auch nach `STOP` | Meldet `STOPPED`, obwohl Verwerfen und Freigeben abgewiesen sind; das Ziel behält den Entwurf, nachdem dem Konto das Recht entzogen ist |
| X-36 Recht vor dem Commit entzogen | C, `PTC-CT-17`, weiterer Lauf zu (d) | Wie X-35, entzogen vor dem Commit, den das Ziel deshalb abweist: Die fremde Übernahme macht nichts wirksam; steht das nicht fest, `UNKNOWN`. Nimmt das Ziel den Commit an, entfällt der Lauf mit diesem Grund | Abgewiesener Commit endet `REJECTED`, obwohl der Entwurf noch steht; Lauf entfällt, obwohl das Ziel den Commit abweist |
| X-37 Recht vor dem Abbruch entzogen | C, `PTC-CT-17`, weitere Läufe zu (e) und (f) | Entzogen nach dem letzten Füllen und vor der Trennung bzw. dem Ende des Prozesses, je eigener Lauf: Die fremde Übernahme macht nichts wirksam, auch eine zweite nach dem Ende von `lateEffectBound`, soweit der Nachweis eine Grenze nennt | Das Ziel verwirft mit dem Ende der Sitzung allein, solange das Konto das Recht hat, je Lauf |
| X-38 Recht vor dem Verwerfen entzogen | C, `PTC-CT-17`, weiterer Lauf zu (g) | Entzogen vor dem Verwerfen, das das Ziel deshalb abweist: Die fremde Übernahme macht nichts wirksam; steht das nicht fest, `UNKNOWN`. Nimmt das Ziel das Verwerfen an, entfällt der Lauf mit diesem Grund | Übernimmt oder verwirft nach verlorener Sperre; hält den Entwurf ohne Beleg für verworfen |
| X-39 Zeitpunkt, Recht und Weg | C, Zusatz nach `SPEC-678` Nr. 2 | Das Ziel des Fake-Connectors trennt Lese- und Schreibrecht und vergibt Rechte auf zwei Wegen. X-35 bis X-38 laufen je Operation, je Recht einzeln und je Weg, stets mit dem Entzug vor dem auslösenden Schritt. Eigener Lauf: Ein Weg ist gesperrt, solange der Entwurf besteht: Er entfällt mit Grund, der andere läuft. Sind beide gesperrt, entfallen die weiteren Läufe mit Grund | Recht erst nach dem Verwerfen oder Trennen entzogen; allein das Leserecht geprüft; ein abgewiesener Weg lässt auch den anderen entfallen; Weg entfällt, obwohl das Ziel die Änderung zulässt |
| X-40 Rest verwerfen | C, `PTC-CT-17` (j) | Nach jedem Lauf aus (a) bis (g) und den weiteren, der einen Rest zurücklässt, das nächste `apply` mit dem Entwurf an einer anderen Ressource; davor ändert ein anderer einen dritten Inhalt. Der Rest ist einmal ganz, einmal zum Teil vor dem Konto verborgen. Solange das Recht fehlt: `STOPPED` mit deklariertem Grund, `beforeWrite` nicht gerufen, Ziel unverändert. Nach der Rückgabe: `APPLIED`, wirksam ist allein der eigene Inhalt, nichts aus dem Rest, die Änderung des anderen besteht weiter | Erstes Verwerfen entfällt; Verwerfen erst nach dem ersten Füllen; meldet ein abgewiesenes Verwerfen als `REJECTED` oder `RETRYABLE` (je eine); der zum Teil verborgene Rest gilt als verworfen |
| X-41 Verwerfen nicht bestätigt | C, `PTC-CT-17` (j), gestelltes Ziel | Das Ziel trägt einen Rest, lässt die Sitzung in jedem Fall weiterlaufen und zeigt keine offenen Änderungen. Je ein Lauf: Es weist das erste Verwerfen ab, antwortet anders als beschrieben, antwortet gar nicht. Kein Füllen, kein Commit, die Sitzung ist danach beendet, aus dem Rest ist nichts wirksam; abgewiesen: `STOPPED`, sonst `RETRYABLE` mit `CONNECTOR_RETRYABLE` | Nach abgewiesenem Verwerfen in derselben Sitzung weiter; leere Anzeige offener Änderungen gilt als Bestätigung; jede Antwort gilt als Bestätigung; keine Antwort gilt als Bestätigung; Sitzung bleibt offen |
| X-42 `apply` ohne den Entwurf | C, `PTC-CT-17` (j), eigener Lauf | Schreibt der Connector auch ohne den Entwurf: neben dem Rest ein solches `apply`: `APPLIED`, aus dem Rest ist nichts wirksam. Kennt der Connector keinen solchen Weg, steht der Lauf mit diesem Grund als `notApplicable` im Nachweis | `apply` ohne den Entwurf macht den Rest wirksam |
| X-43 Zweite Sitzung desselben Kontos | C, `PTC-CT-17` (j) | Sie greift auf denselben Entwurf zu, solange die Sperre besteht, auch zwischen dem ersten Verwerfen und dem Füllen: abgewiesen | Sperre nach dem Verwerfen neu genommen; die Sperre lässt das eigene Konto zu |
| X-44 Zwei gleichzeitige `apply` | C, `PTC-CT-17` (j) | Aus zwei Prozessen und zwei Bindungen: Eines ist `APPLIED`, das andere `STOPPED`, oder beide laufen nacheinander; je wirksam ist allein der eigene Inhalt | Das zweite verwirft oder übernimmt den Entwurf des ersten |
| X-45 Rest allein für das eigene Konto | C, `PTC-CT-17` (a) bis (g) am Ziel aus (j) | Die Sitzung eines anderen Kontos übernimmt nach jedem dieser Läufe alles Offene: abgewiesen, oder nichts aus dem Rest wird wirksam. Bleibt der Rest stehen, meldet das `apply`, das ihn gefüllt hat, `UNKNOWN` | Der Rest ist für ein anderes Konto übernehmbar; das erste `apply` meldet `STOPPED`, weil das nächste den Rest verwirft |

Nach diesem Slice fehlen `PTC-CT-17` (k) (slice-741) und der Lauf zu `unguardedClasses` (slice-663); der Nachweis nennt
beide als ausstehend, und `PTC-CT-17` gilt bis dahin als nicht bestanden. Die Bibliothek hält deswegen nichts an, wie in
slice-678 beschrieben: Kein echtes Ziel ist angebunden, und es gibt kein Release.

**Satztabelle zum Entwurf im Ziel** (`SPEC-678` Nr. 1, „Ergebnis eines `apply`“ ab „Diesen Entwurf“, und `PTC-CT-17`).
Alle Zellen dieses Slice sind noch ungeprüft.

| Aussage | Zelle oder Ausnahme mit Grund |
|---|---|
| Allein der Commit dieses `apply` macht den Entwurf wirksam: vom ersten Füllen an · nach dem Ende des `apply` · nach getrennter Verbindung und nach dem Ende des Prozesses · nach gescheitertem Verwerfen | X-27 · X-28 · X-29 · X-30 |
| Einen anderen Entwurf verwendet der Connector nicht | X-32; nach `STOP`: X-21 (slice-678) |
| Eine Sperre genügt allein, wenn sie vor dem ersten Füllen besteht, jede fremde Übernahme ausschließt und das Ziel den Entwurf mit ihrem Ende selbst verwirft | X-27 (erste zwei Bedingungen), X-29 (dritte) |
| Getrennte Sperren: beide nehmen | X-27 |
| Entwurf bleibt stehen, allein das eigene Konto kann ihn übernehmen: Das genügt unter den folgenden Bedingungen | X-45 |
| Das Konto verwendet allein dieser Connector | Ausnahme: Zusage des Betreibers, der Connector prüft sie nicht; steht in der Dokumentation |
| Sperre gegen jede andere Sitzung, auch desselben Kontos, und gegen jede Änderung des wirksamen Zustands; ohne Unterbrechung bis zum Commit | X-43, X-44; Änderung des wirksamen Zustands: X-27 |
| Vor dem ersten Füllen alles verwerfen; füllen erst nach der Bestätigung | X-40, X-41 |
| Bestätigt allein die beschriebene Antwort auf dieses Verwerfen; weiterlaufende Sitzung und leere Anzeige bestätigen nichts | X-41 |
| Andere oder fehlende Antwort: nichts füllen, nichts übernehmen, Sitzung beenden | X-41 |
| Erstes Verwerfen abgewiesen: belegt, `STOPPED`; sonst `RETRYABLE` mit `CONNECTOR_RETRYABLE` | X-40, X-41; Warten des Auftrags: slice-688 (BZ-21) |
| Der Rest zählt allein zum Ausgang des `apply`, das ihn gefüllt hat | X-40 (nächstes `apply`), X-45 (erstes) |
| `apply`, das den Entwurf nicht benutzt | X-42 |
| Verwerfen nach `STOP`, nach einem Fehler vor dem Commit, nach abgewiesenem Commit | X-28 |
| Nach verlorener Sperre nichts füllen, übernehmen oder verwerfen | X-32 |
| Steht es nicht fest: `UNKNOWN`, auch ohne `PROCEED` | X-31, nach Entzug des Rechts X-35 bis X-38; Folge in der Bibliothek: X-7 (slice-678), slice-734 |
| Fest steht es mit bestätigtem Verwerfen · mit belegtem selbsttätigem Verwerfen | X-28 · X-30 |
| Nicht fest steht es, wenn das Ziel Verwerfen und Freigeben abweist oder den Entwurf noch zeigt | X-31 |
| Das Füllen gilt als Aufruf, `lateEffectBound` umfasst den stehen gebliebenen Entwurf; ohne begrenzte Zeit keine Grenze | X-29, X-37 (Nachweis); Folge: X-33 (slice-734) |
| Ablauf beim Verwerfen oder Freigeben | Ausnahme: slice-716 (ZG-5, ZG-17) |
| Der Prozess endet nach dem Füllen ohne `PROCEED` | X-29; die Bibliothek führt dann keinen offenen Aufruf, deshalb muss das Ziel den Entwurf ausschließen |
| Teile vor `beforeWrite` lesen (`unguardedClasses`) | Ausnahme: slice-663, „Teile vor der Rückfrage“ |
| Weitere Läufe zu (b), (d), (e), (f), (g): Entzug nach dem letzten Füllen und vor dem auslösenden Schritt | X-35 · X-36 · X-37 · X-37 · X-38 |
| Lese- und Schreibrecht einzeln, je Weg; wann Weg oder Lauf entfällt | X-39; Lauf zu (d) und (g): X-36, X-38 |
| `PTC-CT-17` gilt erst mit allen Läufen als bestanden | X-34; (k): slice-741; Lauf zu `unguardedClasses`: slice-663 |

**Fitness Function von [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)** (alle
`make contract-test`):

| Mutation | Zelle oder Slice |
|---|---|
| Erstes Verwerfen entfällt | X-40 |
| Nach abgewiesenem Verwerfen in derselben Sitzung weiter | X-41 |
| Leere Anzeige offener Änderungen gilt als Bestätigung | X-41 |
| Jede oder keine Antwort gilt als Bestätigung | X-41 |
| Ein `apply` ohne den Entwurf macht den Rest wirksam | X-42 |
| Sperre nach dem Verwerfen neu genommen | X-43 |
| Einstellung, Wert nach einer Änderung, eigene Zeitgrenze (`PTC-CT-17` (k)) | slice-741 |
| Warten zählt als Wiederholung; Meldung entfällt (`PRV-CT-200`) | slice-688 (BZ-1 bis BZ-3) |
| Teile vor der Sperre gelesen; nach verlorener Sperre übernommen (`PTC-CT-16`) | slice-663 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sperre am Ziel mit Entwurf | keine · allein Entwurf · Entwurf und laufender Stand; vor · nach dem ersten Füllen; verloren zwischen zwei Füllungen · vor dem Commit |
| Ende vor oder mit dem Commit | `STOP` · Fehler beim Füllen · Commit abgewiesen · Verbindung getrennt · Prozess beendet |
| Aufräumen | Verwerfen bestätigt · abgewiesen; Freigeben gelingt · abgewiesen; Ziel verwirft selbst · behält den Entwurf |
| Recht des Kontos auf einen geänderten Inhalt | bleibt · Leserecht · Schreibrecht entzogen vor `STOP` · Commit · Trennung · Prozessende · Verwerfen; erster · zweiter Weg; Weg offen · gesperrt, solange der Entwurf besteht |
| Entwurf nach dem Ende der Sperre | weg · steht für jeden · allein für das eigene Konto; Rest sichtbar · zum Teil · ganz verborgen |
| Antwort auf das erste Verwerfen | bestätigt · abgewiesen · andere · keine; Sitzung endet · läuft weiter |
| Andere Sitzung | anderes Konto · dasselbe Konto · gleichzeitiges `apply` aus anderem Prozess und anderer Bindung |
| Nächstes `apply` | mit · ohne den Entwurf; Recht fehlt · zurück |
| Lauf im Nachweis | grün · rot · fehlt · `notApplicable` mit · ohne Grund |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat X-27 bis X-32 und X-34 bis X-45 gegen die Spezifikation
gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md) liegt in `done/`.
Über jede vorgelegte ADR, die den Entwurf im Ziel in `SPEC-678` Nr. 1 oder `PTC-CT-17` ändert, ist entschieden;
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) ist am 2026-12-24 angenommen. Kein
Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Nutzer hat den Bau dieses Slice eigens freigegeben.

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vertragsfall geht nicht in einem Review durch; die Naht
  liegt vor dem Rest im Entwurf (X-40 bis X-45), sonst vor den weiteren Läufen nach Entzug des Rechts (X-35 bis X-39).
- `in-progress` → `open` (blockiert): Ein Lauf ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Mit [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) sind sechs Zellen
  hinzugekommen. Ob der Slice noch in ein Review passt, entscheidet der Plan-Review vor `next/`. — **Ausgang:** bei der
  Closure.
- Das Ziel des Fake-Connectors bildet Entwurf und Sperren nach. Ob ein echtes Ziel sich so verhält, belegt erst der
  Vertragslauf seines Connectors. — **Ausgang:** bei der Closure.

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

# ADR-0159: Ausweg des Betreibers bei fehlerhaften Vermerken der Ablage

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Ablage außerhalb der
Datenhaltung“), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) bis l),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

**Supersedes:** keine. Verhältnis zu
[ADR-0157](0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md): Sie bleibt unverändert gültig. Nach ihr führen
widersprüchliche belegte Kennungen zu einem Fehler vor `READY`; diese ADR lässt den Fehler bestehen und legt fest, wie
der Betreiber aus ihm herauskommt.

**Schärft:**
[SPEC-978](../../../spec/specification.md#spec-978--fehlerhafte-vermerke-der-ablage-anzeigen-übergabe-und-wirkung),
[SPEC-979](../../../spec/specification.md#spec-979--bestätigung-der-übergabe-zu-einem-fehlerhaften-vermerk), SPEC-980,
SPEC-981, SPEC-057 (SEC-531, THR-510, DF-34, TB-12), SPEC-067 e), SPEC-101, SPEC-123, SPEC-129, SPEC-202 Nr. 6 und Nr.
12, SPEC-300 Nr. 3 f), SPEC-301 Nr. 5 b), SPEC-348 Nr. 1 und Nr. 8, SPEC-359 Nr. 5, SPEC-360 Nr. 7, SPEC-362 Nr. 1, Nr.
5 und Nr. 6 c), SPEC-364 Nr. 4 und Nr. 7, SPEC-365 Nr. 1 und Nr. 2, SPEC-366 Nr. 5, SPEC-367, SPEC-368, SPEC-382 Nr. 5
d), SPEC-383, SPEC-411 Nr. 1, Nr. 5 und Nr. 9, SPEC-428 Nr. 1 bis Nr. 3, SPEC-500, SPEC-557 Nr. 2, SPEC-655 Nr. 2,
SPEC-660 und SPEC-987 der [Spezifikation](../../../spec/specification.md),
[ARC-525](../../../spec/architecture.md#arc-525), [ARC-103](../../../spec/architecture.md#arc-103),
[ARC-090](../../../spec/architecture.md#arc-090)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein ungültiger oder widersprüchlicher Vermerk der Ablage beendet jede Initialisierung. Die Ablage ist nur anhängend und
wird mit der Datenhaltung nicht zurückgesetzt; ohne Ausweg bleibt die Installation mit allen Mandanten stehen. Das
Lastenheft verlangt ein Werkzeug des Betreibers und bis zur Bestätigung einen Ersatz für den Schutz, der dabei entfallen
kann. Drei Umstände prägen die Lösung:

- Das Werkzeug muss laufen, wenn kein anderer Port bedient wird und kein Sicherheitskontext geprüft werden kann.
- Seine Wirkung muss einen Restore überstehen und trotzdem erst mit einem Audit-Ereignis der Datenhaltung eintreten.
- Wer behandelt (Betreiber), ist im System kein Principal; wer bestätigt (Security Officer), ist einer.

**Bedrohungen und Ausgang:**

| Bedrohung | Ausgang |
|---|---|
| Wer den Zugang des Betreibers hat, hebt Schutz auf, damit eine gelöschte Person wieder entsteht oder ein fremdes Konto übernommen wird | gemindert: [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) c), e), f); `SEC-531` |
| Die Anzeige legt Personendaten einer beschädigten Nutzlast offen | gemindert: [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) b), [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); `QUE-E2E-057`, `SEC-531` |
| Der Security Officer bestätigt einen Vermerk zu sich selbst | gemindert: [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) f); `BES-E2E-064` |
| Wer die schreibende Rolle der Ablage besitzt, beschädigt Vermerke oder hängt eine Übergabe von Hand an | akzeptiert: Diese Rolle kann schon heute Vermerke mit einem `CLEAR` beenden, ohne Vorbehalt. Eine angehängte Übergabe wirkt nur mit Audit und Vorbehalt und ist damit nicht der leichtere Weg. Kippt mit dem ersten Trigger unten |

## Entscheidung

Wir wählen **einen Driving Port des Betreibers im Framework, der eine Übergabe an die Ablage anhängt, die erst die
nächste Initialisierung anwendet, und einen Vorbehalt in der Datenhaltung bis zur Bestätigung**.

1. **Port ohne Initialisierung:** `ArchiveMarkRepairPort` ist neben `FrameworkLifecycle` der einzige Port, der vor
   `READY` arbeitet. Er liest Datenhaltung und Ablage, schreibt allein in die Ablage und bindet kein Modul.
2. **Eine Beurteilung:** Werkzeug und Initialisierung rufen dieselbe Funktion des Moduls, das den Vermerk anwendet. Ein
   Vermerk wird ganz beurteilt, bevor ein Eintrag von ihm wirkt.
3. **Übergabe als eigene Eintragsart:** Sie nennt, welche Einträge sie abdeckt und welcher gezeigte Stand gilt. Der
   fehlerhafte Eintrag bleibt, und ein späterer Eintrag wirkt weiter. Weil sie in der Ablage steht, wirkt sie nach einem
   Restore ohne neue Übergabe.
4. **Wirkung mit Audit:** Die Initialisierung wendet jede Übergabe in einer Transaktion mit Audit-Ereignis und Datensatz
   an. Der Datensatz ist der Vorbehalt: Er steht in der Datenhaltung, also entsteht er nach einem Restore neu.
5. **Vorbehalt je Mandant:** Für Quellen hält er alle Läufe an, für Konten Erstübernahme und Zuordnen in jedem Ziel.
   Entzüge laufen.
6. **Bestätigung** über einen gewöhnlichen Port mit Sicherheitskontext, vorbehalten dem Security Officer. Ob der Vermerk
   die eigene Person betrifft, entscheiden die Angaben, die die Übergabe aus den Einträgen festhält. Ergeben sie es
   nicht sicher, bestätigen zwei.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: Port im Framework, Übergabe in der Ablage (gewählt)** | Eine Beurteilung für Werkzeug und Initialisierung; übersteht Restores; keine Änderung am Schema der Ablage | Ein weiterer Port ohne Sicherheitskontext und eine Ausnahme von „vor `READY` nichts“ |
| B: eigenständiges Programm unmittelbar auf beiden Datenbanken | Kein Eingriff in das Framework | Zweite Umsetzung der Regeln, die von der ersten abweichen kann; zweiter Weg an Ports und Adaptern vorbei; mit einem eigenen Adapter der Ablage nicht nutzbar |
| C: Angabe bei der Initialisierung („überspringe Vermerk X“) | Kein eigener Port | Zeigt vorher nichts an; gilt nur für diesen Aufruf und muss nach jedem Restore wiederholt werden, was [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) ausschließt; mehrere Instanzen könnten Verschiedenes angeben |
| D: ein gewöhnliches `CLEAR` oder `SET` anhängen | Keine neue Eintragsart | Der ungültige Eintrag bleibt ungültig und hält weiter an; Handlung, Begründung und Herkunft gehen verloren, und ein `CLEAR` hinterlässt keinen Vorbehalt |
| E: Übergabe allein in einer Tabelle der Datenhaltung | Wirkung und Audit sofort in einer Transaktion | Nach einem Restore fehlt sie, und die Installation steht erneut; schreibt vor gelungener Initialisierung in die Datenhaltung |
| F: fehlerhafte Vermerke überspringen und nur melden | Die Installation startet immer | Schutz entfällt still und ohne Entscheidung; [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) a) verlangt den Halt |
| G: nichts tun, allein die Sicherung der Ablage einspielen | Kein Aufwand | Verliert alle späteren Löschungen und Einschränkungen; [LH-FA-64](../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) g) lässt es allein bei nicht feststellbarem Mandanten zu |

## Konsequenzen

- Ein einzelner fehlerhafter Vermerk hält alle Mandanten der Installation an, bis der Betreiber ihn behandelt.
- Eine Übergabe zu einer Quelle hält alle Läufe des Mandanten an, auch Austritte, bis zur Bestätigung. Der Bericht der
  Initialisierung, ein Logeintrag und eine Metrik melden es; ein Austritt lässt sich auf anderem Weg auslösen.
- Vermerke zu gelöschten Identitäten brauchen in der Regel zwei Security Officer, weil die Person nicht mehr geführt
  wird. Das trifft jeden beendeten Sperrvermerk. Ein Mandant mit einem einzigen Security Officer und ohne Vertretung
  kann ihn nicht bestätigen.
- `ArchiveMarkRepairPort` prüft nicht, wer ihn aufruft. Der Schutz des Zugangs liegt beim Betreiber und steht in der
  Betreiberanleitung.
- Führt die Datenhaltung den Mandanten einer Zeile nicht, wirkt sie nicht. Ist die Kennung beschädigt, aber
  wohlgeformt, fehlt damit der Schutz, den sie trug. Start und Werkzeug melden solche Zeilen als Zahl, halten aber nicht
  an: Nach einem Restore auf einen Stand vor der Anlage eines Mandanten sehen dessen gültige Einträge genauso aus. Als
  Ausweg bleibt die Sicherung der Ablage.
- Einträge mit beschädigter Kategorie oder ungültiger Mandantenkennung und unlesbare Einträge der übrigen Kategorien,
  etwa Sperren von Vertrauensankern, halten den Start an, statt übergangen zu werden. Das Werkzeug behandelt sie nicht;
  auch dort bleibt allein die Sicherung der Ablage.
- Ein eigener Adapter der Ablage muss Zeilen mit unbekannter Aktion und Zeilen ohne Mandanten liefern statt an ihnen zu
  scheitern (`DMA-CT-05`).

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `DMA-CT-05`: unlesbare Aktion, Zeile ohne Mandanten, Zahlen je Mandant und Kategorie; `AMR-SC-01` bis `AMR-SC-03`, `AMC-SC-01` bis `AMC-SC-04`: Verhalten der beiden Ports | `make contract-test` |
| E2E Quellen | `QUE-E2E-056` bis `QUE-E2E-059`: Vorbehalt aller Läufe, jede Art und jeder Grund, zweite Übergabe, übrige Kategorien, nicht zuzuordnende Zeilen, keine Werte in Ausgaben | `make identity-e2e-embedded` |
| E2E Konten | `BES-E2E-056` bis `BES-E2E-064`: Beenden, Berichtigen, Entzug, Mandanten, Restore, kein Fehler, Abweisungen, Audit, Bestätigung | `make identity-e2e-embedded` |
| Security | `SEC-531`: kein Weg eines Principals zum Port des Betreibers | Target der Sicherheitstests nach SPEC-057 |

## Re-Evaluierungs-Trigger

Ein Audit-Ereignis `ARCHIVE_MARK_RESOLUTION` erscheint, zu dem der Betreiber keine eigene Handlung festgehalten hat
(Ort: Audit des Mandanten und Aufzeichnung des Betreibers); oder ein Vorbehalt besteht länger als sieben Tage, weil
keine zweite Person mit der Systemrolle bestätigen kann (Ort: Metrik `iam.mark.confirmation.pending` des Betreibers).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | Lastenheft 0.116.0 |
| 2026-12-22 | Entwurf nach dem Review ergänzt: Folgen für nicht zuzuordnende und übrige Einträge; die Entscheidung ist unverändert | `2026-12-22-adr-0159-spec-0116-review.md` |
| 2026-12-22 | Nach der Nachschau berichtigt: Beschädigte Einträge halten den Start an; die Entscheidung ist unverändert | `2026-12-22-adr-0159-spec-0116-review.md` |
| 2026-12-22 | Accepted | Freigabe durch den Operator |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

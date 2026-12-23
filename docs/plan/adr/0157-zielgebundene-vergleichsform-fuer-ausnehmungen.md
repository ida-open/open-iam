# ADR-0157: Zielgebundene Vergleichsform für Ausnehmungen

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect), R3 bis R6 Claude (Architect)

**Supersedes:** [ADR-0155](0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md), allein in Nr. 2 der
Satz „Die Archivnutzlast wird nicht erweitert.“, und dort allein für die technische Vergleichskennung
`matchComparisonId` im `SET` einer Ausnehmung mit MATCH-Suchwert. Für jede andere Angabe, darunter der ursprüngliche
Handelnde, `externalId` und Begründung, gilt der Satz fort, ebenso alles Übrige der ADR-0155.

**Bezug:** [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0155](0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:**
[SPEC-137](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11 d),
[SPEC-138](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation)
Nr. 7,
[SPEC-139](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren)
(`OPERATION_UNSUPPORTED`, `MATCH_VALUE_UNDETERMINED`, `SCOPE_VIOLATION`),
[SPEC-450](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)
Nr. 1, 2, 5, 6 b), 7 und 10,
[SPEC-362](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)
Nr. 5 und 6,
[SPEC-363](../../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme) Nr. 1, 3, 6 und 7,
[SPEC-364](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) Nr. 1, 2, 5, 7 und 8,
[SPEC-365](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals) Nr. 2,
[SPEC-366](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 11,
[SPEC-367](../../../spec/specification.md#spec-367--quellen-und-bestandsaufnahme-e2e-szenarien-und-gates)
(`BES-E2E-007`),
[SPEC-368](../../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung)
(`EXEMPTION_INVALID`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine wiederangewandte Ausnehmung enthält die bereits gespeicherten Suchwerte `accountMac` und gegebenenfalls
`matchMac`. Die bisherige Ablage und wiederhergestellte Datenhaltung belegen die dabei verwendete Vergleichsregel
nicht; die derzeitige Bindung oder Abbildung trägt keinen Nachweis des ursprünglichen Vergleichsvertrags.
Ihr Schutz gilt im tatsächlichen Schreibpfad (SPEC-364 Nr. 5, SPEC-365 Nr. 2 und SPEC-450 Nr. 6 b)).
Das Framework benötigt für die Abgleichswert-Prüfung NFC und das wirkliche Vergleichsmaß des Ziels. Der öffentliche
Port führt mit `sameGrant` bereits das Vergleichsmaß der Zuordnungen; er liefert für den Abgleichswert aber keine
Vergleichsform. Die aktuelle Zielbindung und Abbildung enthalten das konkrete Abgleichsmerkmal, keine allgemein
gültige Wertvergleichsregel. Der gebaute Keycloak-Connector vergleicht den Benutzernamen ohne Beachtung der
Groß-/Kleinschreibung (SPEC-220 Nr. 3). Die Memory-Umsetzung verwendet die skalare Wertgleichheit. Die übrigen
Produktfamilien sind jeweils an ihre geltenden Zielverträge und die tatsächliche Konfiguration gebunden,
etwa SCIM `caseExact` und die Matching-Rule des LDAP-Attributs (SPEC-138 Nr. 7).

## Entscheidung

Wir wählen **eine schreibfreie Operation `matchKey(target, objectMapping, matchValue)` am bestehenden
`ProvisioningTarget`**, die den kanonischen skalaren Abgleichswert und die technische Kennung der tatsächlich
gebundenen Vergleichsform liefert. Die Kennung entsteht aus der tatsächlichen Feldbindung, Regel, unveränderlichen
Versionen der Regel und Repräsentation und ihren wirksamen Vergleichsparametern (SPEC-450 Nr. 1), ohne Zielwerte.
Gleichheit des Werts bei gleicher Kennung entspricht genau dem Zielvergleich nach NFC. Die Form und Kennung sind
bei unverändertem Vergleichsvertrag deterministisch; eine andere Form erhält eine andere Kennung. Der Connector
liefert bei nicht belegbarer Regel einen Fehler. Die bekannte Abwesenheit eines Werts trägt dieselbe Kennung ohne
Wert. Er bildet weder MACs noch entscheidet er über Ausnehmungen. Das Lesen belegt Wert oder wirkliche Abwesenheit;
eine nicht sicher bestimmbare Angabe weist `readState` am Treffer als solche aus, `listAccounts` scheitert daran.
`matchKey` führt keine zusätzlichen Ziel-/Zugangsaufrufe aus.

Das Fachmodul verwendet diesen Wert in der bestehenden MAC-Nutzlast nach SPEC-364 Nr. 5, mit den dortigen Mandanten-,
Ziel-, Schlüssel- und Zweckgrenzen. Bei jedem neu erzeugten MATCH-Suchwert speichert es atomar die technische
`matchComparisonId` aus demselben `matchKey`-Ergebnis als optionale zusätzliche Datensatz- und SET-Kennung.
MAC-Array und Suchwerte bleiben erhalten; die Archivnutzlast erhält allein diese Kennung (siehe `Supersedes`), sie trägt
keine Werte. Bei Wiederanlage und Wiederholung bleibt die ursprüngliche belegte Kennung erhalten. Bei einem früheren
MATCH-Suchwert ohne Kennung bleibt die Vergleichsherkunft unbekannt. Die aktuelle Regel ersetzt sie nicht. Nur dieselbe
Ausnehmung und übereinstimmende Suchwerte mit einer tatsächlich belegten Archivkennung erlauben das Ergänzen einer
fehlenden Angabe; widersprüchliche belegte Kennungen führen zu einem Fehler der Wiederanwendung vor READY.

**Ausgänge der Prüfung.** Die Ausnehmungsprüfung endet mit `trifft`, `trifft nicht` oder `ungeklärt` (SPEC-364 Nr. 5).
Ein Treffer über die Kennung des Kontos (`externalId`) sagt, dass dieses Konto das ausgenommene ist; er hält jede
Schreibart auf (`SCOPE_VIOLATION`). Ein Treffer allein über den Abgleichswert sagt das nicht, denn zwei Konten können
denselben Wert tragen: Er schützt jedes nicht verwaltete Konto, nimmt einem nachweislich verwalteten aber nicht die
Eigenschaft, verwaltet zu sein. Ein Vergleich des Abgleichswerts setzt dieselbe belegte historische und aktuelle
Vergleichskennung voraus; fehlt sie oder weicht sie ab, ist die Prüfung ungeklärt, nie verneint. Der Vergleich der
Kennung hängt nicht an der Vergleichsform und bleibt immer entscheidbar, außer der Suchschlüssel einer Ausnehmung fehlt,
die allein aus der Ablage stammt.

**Entzüge laufen, solange nicht feststeht, dass das Konto selbst ausgenommen ist.** An einem nachweislich verwalteten
Zielobjekt, dessen Kennung für jede geltende Ausnehmung verneint ist, führt das System Deaktivieren, Entziehen,
Entfernen eines Werts und Löschen aus, bei ungeklärter Prüfung und bei einem Treffer allein über den Abgleichswert
(SPEC-365 Nr. 2 f) bis h)). Änderung, Aktivieren und neue Zuordnung unterbleiben danach mit dem Fehler der Prüfung bzw.
`SCOPE_VIOLATION`; Anlage und Übernahme unterbleiben ganz. Grund:
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) zählt abschließend auf, was einen Entzug nicht
erfasst; die Ausnehmung eines anderen Kontos steht dort nicht. Die bisherige Regel, nach der jeder Treffer des
Abgleichswerts ein Konto ausnimmt, weicht dem Lastenheft. Verwendet wird die vorhandene Zielvorgabe allein der Entzüge
(SPEC-137 Nr. 11 a)), kein neuer Weg. Ein nicht bestimmbarer Abgleichswert am gelesenen Konto ist deshalb kein
Lesefehler, sondern eine Angabe am Treffer (`matchValueUndetermined`).

**Der Rest wartet bei ungeklärter Prüfung.** Der Operator hat am 2026-12-22 entschieden: Änderungen, Aktivieren und neue
Rechte an verwalteten Konten warten, solange ungeklärt ist, ob eine Ausnehmung greift; Entzüge laufen vorher (Option E).

**Treffer allein über den Abgleichswert am verwalteten Konto.** Eigene Entscheidung des Operators vom 2026-12-22,
getrennt von der oben: Trifft die Ausnehmung eines anderen Kontos ein nachweislich verwaltetes Konto allein über den
Abgleichswert, bleiben Änderungen, Aktivieren und neue Rechte gesperrt, bis die Ausnehmung aufgehoben ist; Entzüge
laufen (Option J). Hier ist nichts ungeklärt: Die Kennung des Kontos ist für jede geltende Ausnehmung verneint, die
Ausnehmung gehört nach ihrer Kennung einem anderen Konto. Die Sperre galt in der Spezifikation schon; das Lastenheft
verlangt den Entzug, aber weder die Sperre noch die Ausführung des Rests. Für die Sperre spricht der Restore: Trägt das
ausgenommene Konto inzwischen eine neue Kennung, ist der gleiche Abgleichswert der einzige Hinweis darauf. Bekannte
Folge: Nach dem Aufheben ist auch das andere Konto nicht mehr ausgenommen, und ein erneutes Ausnehmen stellt die Sperre
wieder her.

**Ursache und Ausweg des Betreibers.** Jede Ursache hat ihr eigenes Anzeichen und ihren Ausweg (SPEC-364 Nr. 8), ohne
Suchwert, Vergleichskennung oder Zielwert: `matchVerifiable` an der Ausnehmung, `exemptionUnresolved` und `exemptionId`
am Eintrag des Berichts, `matchFailure`, wenn der Connector keine Vergleichsform liefert, und der eigene Ursachencode
`MATCH_VALUE_UNDETERMINED`, wenn der Wert am Konto die Ursache ist. Liefert der Connector keine Vergleichsform, schützt
die bisherige Ausnehmung weiter, bis sie hergestellt ist. Eine nicht vergleichbare Ausnehmung wird erneuert: das Konto
neu ausnehmen, danach die bisherige aufheben; so ist es durchgehend geschützt. Ein Bericht bleibt bei ungeklärter
Ausnehmung brauchbar: Verwaiste Konten bleiben verwaist, allein ein sonst zuordenbares wird `AMBIGUOUS`.

**Ausnehmen hängt nicht an der Vergleichsform.**
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
b) knüpft das Ausnehmen an keine technische Bedingung. Fehlt die Vergleichsform, dauerhaft oder vorübergehend, oder ist
der Abgleichswert nicht bestimmbar, entsteht die Ausnehmung sofort allein über die Kennung (SPEC-364 Nr. 5 d)). Sie hält
jedes Schreiben an ihrem Konto auf und sperrt kein anderes. Der Betreiber sieht an `matchCovered`, dass sie den
Abgleichswert nicht umfasst, und vervollständigt sie nach Behebung durch neues Ausnehmen und Aufheben der bisherigen,
ohne Lücke (SPEC-364 Nr. 5 e)). In der Ablage genügt der `SET` ohne MATCH-Suchwert; ein neues Feld braucht sie nicht. Ob
der Ausnehmende sein eigenes Konto ausnimmt, entscheidet ohne Vergleichsform die Suche des Ziels selbst; ist auch sie
nicht möglich, entsteht keine Ausnehmung (SPEC-364 Nr. 5 f)).

Die Prüfung läuft vor der Übergabe der Zielvorgabe und bei jedem Fencing-Aufruf; der Grund eines gesperrten Aufrufs
bleibt erhalten. Lösch-, Wiederaufnahme-, Vorab-Abgleichs-, Audit- und Fencing-Semantik bleiben sonst unverändert. Die
Typen des Ports tragen keine Schlüssel und keine Suchwerte.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — bisherige Schnittstelle beibehalten, generische Wertnormalisierung im Fachmodul | Keine zusätzliche Signatur | Das wirkliche Vergleichsmaß des gebundenen Zielfelds ist dem Fachmodul nicht allgemein bekannt. |
| B — Vergleichsregeln als weitere unabhängige Konfiguration der Komposition | Explizite Angabe in der Bindung | Ein zweiter technischer Vertrag neben dem tatsächlich verwendeten Connector-Vergleich kann von ihm abweichen; Prüfung der Übereinstimmung wäre zusätzlich nötig. |
| **C — Vergleichsform und zugehörige dauerhafte technische Herkunft (gewählt)** | Dieselbe tatsächlich belegte Wertsemantik für Entstehung und Schutzprüfung auch über Restore hinweg; bestehendes MAC-Array bleibt | Der öffentliche Port, zwei vorhandene Umsetzungen, gemeinsamer Vertragstest und ein optionales Kennungsfeld in Ausnehmung und SET kommen hinzu. |

| Gegenstand | Option | Pro | Contra |
|---|---|---|---|
| Ungeklärte Prüfung | D — jedes Schreiben am Ziel gesperrt | Einfachste Regel | Austritt und Sperre bleiben an unbeteiligten Konten ohne Wirkung; widerspricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p). |
| Ungeklärte Prüfung | **E — allein Entzüge an nachweislich verwalteten, an ihrer Kennung nicht ausgenommenen Konten (gewählt)** | Erfüllt das Lastenheft; nichts Erlaubendes ohne Klärung; vorhandener Weg der Entzüge | Änderungen und neue Rechte am Ziel warten auf den Betreiber. |
| Ungeklärte Prüfung | F — jedes Schreiben an solchen Konten | Auch Änderungen laufen weiter | Eine nicht vergleichbare Ausnehmung hielte weniger auf als eine vergleichbare, die trifft. |
| Treffer allein über den Abgleichswert | I — wie ein Treffer der Kennung, auch Entzüge gesperrt | Eine Regel für jeden Treffer | Ein Austritt wirkt nicht am verwalteten Konto, wenn ein zweites mit demselben Wert ausgenommen ist; widerspricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p). |
| Treffer allein über den Abgleichswert | **J — Entzüge laufen, der Rest unterbleibt (gewählt)** | Erfüllt das Lastenheft; geltende Sperre bleibt; gleicher Weg wie E | Änderungen am verwalteten Konto warten, bis die Ausnehmung des anderen Kontos aufgehoben ist; dieses verliert dabei seinen Schutz. |
| Treffer allein über den Abgleichswert | K — am verwalteten Konto ohne Wirkung | Auch Änderungen laufen | Setzt die Lesart voraus, dass [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) j) allein die Übernahme meint. |
| Ausnehmen ohne Vergleichsform | L — abweisen, bis die Form hergestellt ist | Jede neue Ausnehmung umfasst den Abgleichswert | Das Konto bleibt ungeschützt, bei eingeschalteter Erstübernahme übernimmt es ein Auftrag; widerspricht [LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b). |
| Ausnehmen ohne Vergleichsform | M — allein über die Kennung, für andere Konten ungeklärt | Auch ein Konto mit gewechselter Kennung bliebe unberührt | Hält Änderungen am ganzen Ziel auf, obwohl die Kennung jedes gefundenen Kontos entschieden ist. |
| Ausnehmen ohne Vergleichsform | **N — allein über die Kennung, für andere Konten ohne Wirkung (gewählt)** | Schutz sofort; keine Sperre anderer Konten | Greift nach einem Wechsel der Kennung im Ziel nicht, bis sie vervollständigt ist. |
| Kennung nach einem Restore | G — nicht in der Ablage führen | ADR-0155 Nr. 2 bliebe ohne Ausnahme | Der Abgleichswert jeder allein aus der Ablage stammenden Ausnehmung wäre nie vergleichbar; Anlage und Übernahme am Ziel stünden nach jedem solchen Restore still. |
| Kennung nach einem Restore | **H — technische Kennung im `SET` (gewählt)** | Der Vergleich gilt über den Restore hinweg | Teilablösung eines Satzes der ADR-0155; ältere Einträge bleiben ohne Kennung. |

## Konsequenzen

- Der Re-Evaluierungs-Trigger der ADR-0155 zur Änderung der Archivnutzlast ist mit dieser ADR eingetreten und
  abgearbeitet: Die Lesesicht gibt die Kennung nicht aus, und die Wiederanwendung übernimmt sie nach SPEC-364 Nr. 7. Mit
  der Annahme führt der ADR-Index ADR-0155 als „Accepted, teils abgelöst durch 0157“.
- Ändert ein Release oder eine freigegebene Abbildung die Vergleichsform, sind alle älteren MATCH-Ausnehmungen des Ziels
  nicht vergleichbar. Entzüge laufen; alles andere an diesem Ziel wartet, bis der Betreiber sie neu ausnimmt oder
  aufhebt. Die Aufträge mit `OPERATION_UNSUPPORTED` nimmt er danach einzeln wieder auf; die gemeinsame Wiederaufnahme
  gilt allein für `RETRIES_EXHAUSTED` (SPEC-119 Nr. 3).
- **Akzeptierte Grenzen:** (1) Vom Operator am 2026-12-22 akzeptiert: Hat ein ausgenommenes Konto im Ziel eine neue
  `externalId` erhalten und führt eine ältere Sicherung es als verwaltet, wirkt ein Entzug darauf, auch bei gleichem
  Abgleichswert. Das braucht Restore und Umbenennung zugleich; Änderungen und neue Rechte unterbleiben auch dann,
  solange der Abgleichswert trifft oder ungeklärt ist. (2) Fehlt der Suchschlüssel einer allein aus der Ablage
  stammenden Ausnehmung, warten auch Entzüge an diesem Ziel, vorübergehend und mit Wiederholung: Ohne ihn steht nicht
  fest, ob gerade dieses Konto ausgenommen ist. Den Schlüssel hält der Betreiber vor (SPEC-202 Nr. 6). (3) Kann der
  Connector den Abgleichswert eines Kontos nicht lesen, kann die Suche nach SPEC-364 Nr. 5 f) ohne Fehler leer bleiben;
  der Selbstausschluss erkennt das eigene Konto dann nicht, und die Ausnehmung entsteht. Sichtbar bleibt das an
  `exemptedBy` und im Audit. Eine Abweisung träfe jedes Konto mit unlesbarem Wert und stünde gegen
  [LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b).
- **Folge für den Betreiber:** Eine Ausnehmung ohne Abgleichswert greift nicht mehr, wenn das Konto im Ziel eine neue
  Kennung erhält; nach Behebung der Ursache vervollständigt er sie.
- Die bestehende Schnittstelle zur Bestandsaufnahme nutzt denselben Vergleichsvertrag. Die reguläre Anlage,
  Liste und Beendigung einer Ausnehmung und die fachliche Bestandsaufnahme sind eigenständige vorhandene Baupflichten.
  In der Archivwiederanwendung entstehen allein die Wiederanlage und die wirkliche Prüfung des
  wiederangewandten Bestands im vorhandenen Produktpfad.
- Die eingebundenen Keycloak- und Memory-Umsetzungen liefern ihre tatsächlich belegte Vergleichsform samt Kennung.
  Ein vorhandener Suchwert ohne Kennung bleibt bei der Speicherfortschreibung unverändert und die Angabe fehlt.
  Die neutrale Schemadeklaration ergänzt das optionale Kennungsfeld; die öffentliche Ausnehmungs-Lesesicht
  gibt es wie die Suchwerte nicht aus. ID-only und CLEAR bleiben unverändert.
  Jede weitere Zielumsetzung führt den gemeinsamen Vertragsfall mit ihrer eigenen Vergleichsregel bei ihrem
  regulären Connector-Bau. Bei noch fehlender Umsetzung der Vergleichsoperation bleibt der Fehlerausgang wirksam.
- Der öffentliche Portsignaturstand und seine bisherige Freigabe- und Kompatibilitätsprüfung folgen
  [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases).
  Die bisherigen Vertragsfälle bleiben vollständig. Der Port ist weiterhin unter der Schnittstellengrenze
  (SPEC-181).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Gemeinsamer Ziel-Vertragstest | TGT-CT-16 prüft gebundene Wertgleichheit, Vergleichskennung bei gleicher und geänderter Form, Aufruffreiheit, tatsächliche readState-Fakten mit bekanntem Wert, belegter optionaler Abwesenheit bzw. fehlendem zwingendem Wert und nicht bestimmbaren Fakten (`matchValueUndetermined`). TGT-CT-17 prüft die gleiche Listengrundlage im regulären Bestandsaufnahmevertrag. | `make contract-test`, `make test` |
| Reale Produkt- und PostgreSQL-Fälle der Archivwiederanwendung | Wiederangelegte ID-/MATCH-Suchwerte, SET mit historischer Kennung aus tatsächlicher Vergleichsform; Restore erhält sie, unveränderte Form erlaubt belegte Gleichheits- und Ungleichheitsprüfung. Geänderte Form, Alt-SET oder Altdatensatz ohne Kennung und fehlende Vergleichs-/Schlüsselgrundlage erlauben weder Anlage noch Übernahme, Änderung oder neues Recht. Widerspruch belegter Kennungen bricht Wiederanwendung ab. Der wirkliche fachliche Schutzentscheid und Fencing beobachten den Mark-Bestand, READY nach Anwendung. | `make test`, `make integration-test` |
| `AusnehmungsschutzTest` in `open-iam-provisioning` | Entzüge an nachweislich verwalteten, nicht ausgenommenen Konten wirken bei ungeklärter Ausnehmung; ebenso bei einem Treffer allein über den Abgleichswert; ein Treffer der Kennung hält jedes Schreiben auf; Ausgang je Schreibart nach SPEC-365 Nr. 2 g). Je Zelle eine rote Mutation. | `make test` |
| Reguläre Bestandsaufnahme-Vertragsfälle | Normale Anlage und spätere Prüfung verwenden dieselbe Vergleichsform; vorhandene Schutz-, Autorisierungs-, Frist- und Auditregeln bleiben; Ausnehmen ohne Vergleichsform gelingt über die Kennung und lässt sich vervollständigen; eine ungeklärte Prüfung setzt `exemptionUnresolved` und lässt den Lauf nicht scheitern; Ursache und Ausweg nach SPEC-364 Nr. 8. | `make test`, `make contract-test` |
| Gemeinsame Gates und Signatur | Aktualisierte Portsignatur, gebundener neuer Vertragsfall und reguläre Abnahme | `make gates`, `make spec-abdeckung` |

## Re-Evaluierungs-Trigger

Wird die Gleichheitsregel eines eingebundenen Ziels für bereits bestehende MATCH-Suchwerte geändert oder können die
bisherigen und neuen Vergleichsformen nicht mehr als gleichwertig belegt werden, ist die Suchwertbindung erneut
gegen die gespeicherten Ausnehmungen zu prüfen. Das gilt auch bei Änderung der skalaren Wertrepräsentation.
Ein fehlender Beleg hebt den Schutz nicht auf.
Ebenso, wenn `exemptions` nach einem Release an einem Ziel so viele Ausnehmungen mit `matchVerifiable = false` ausweist,
dass der Betreiber das Neuausnehmen je Konto als nicht tragbar meldet; festgehalten wird das im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | slice-315, gemeinsame Spec-/Plan-Prüfung |
| 2026-12-22 | R3 des Entwurfs: Entzüge bei ungeklärter Prüfung, Teilablösung von ADR-0155 Nr. 2, Ausweg des Betreibers | slice-315, Nachschau zu R2 |
| 2026-12-22 | Operatorentscheidung zum Rest eines Auftrags bei ungeklärter Ausnehmung: Er wartet, Entzüge laufen vorher (Option E); die ADR als Ganzes bleibt Proposed | slice-315 |
| 2026-12-22 | R4 des Entwurfs: Entzüge auch bei einem Treffer allein über den Abgleichswert, Ursache und Ausweg je Anzeichen | slice-315, Nachschau zu R3 |
| 2026-12-22 | Operatorentscheidungen: Treffer allein über den Abgleichswert (Option J); Restore-Grenze (Akzeptierte Grenzen, 1) akzeptiert | slice-315 |
| 2026-12-22 | R5 des Entwurfs: Anzeichen und Ausweg für jeden Ausgang von `matchKey`, Fehler von `exempt`; Treffer allein über den Abgleichswert getrennt von der Operatorentscheidung geführt | slice-315, Nachschau zu R4 |
| 2026-12-22 | R6 des Entwurfs: Ausnehmen gelingt ohne Vergleichsform allein über die Kennung, mit Hinweis und Weg zum Vervollständigen | slice-315, Nachschau zu R5 |
| 2026-12-22 | Accepted. Operatorfreigabe mit den drei Operatorentscheidungen oben; Annahmefassung mit den Korrekturen zu R6-1 bis R6-3 | [Nachschau](../../reviews/2026-12-22-slice-315-adr-0157-spec-r6-nachschau.md) |

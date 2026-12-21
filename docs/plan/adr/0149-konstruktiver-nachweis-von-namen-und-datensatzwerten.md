# ADR-0149: Konstruktiver Nachweis von Namen und Datensatzwerten

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** OpenAI Codex (Architect)

**Bezug:** [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-14](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0003](0003-deklarative-ausdruckssprache.md).

**Schärft:** [SPEC-460](../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen) Nr. 12
(vollständiger konstruktiver Nachweis der in Nr. 3 d) und Nr. 5 festgelegten Form- und Domänenbindung
sowie der tatsächlichen Datensatzfeldwerte nach
[SPEC-383](../../../spec/specification.md#spec-383--aktionen) Nr. 2,
[SPEC-384](../../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung)
Nr. 3 und Nr. 4 und [SPEC-385](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy)).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Slice 308 §2 verpflichtet die tatsächlich gebundene Ausdrucks- und Modellprüfung zu sechs besonderen
Kausalbelegen. Zwei gelten der quellabhängigen Attributnamensform und dem Wirkungsziel. Vier gelten der
konkreten Datensatz-Enum-Domäne und der tatsächlichen Auswertung der drei Datensatzfelder `state`,
`offerId` und `relationTypeId`. Die grundsätzliche geschlossene Sprache und ihre Typ- und Fehlervorgaben
sind in [ADR-0003](0003-deklarative-ausdruckssprache.md) und SPEC-186/460 festgelegt.

Die unabhängige [Zwischenverifikation](../../reviews/2026-12-21-slice-308-konstruktive-verifikation-zwischenstand.md)
legt die sechs technischen Kausalaussagen einzeln fest. Der
[Deltaabgleich](../../reviews/2026-12-21-slice-308-konstruktive-verifikation-nachschau.md) bestätigt die tatsächlich
beobachteten regulären Namens-, vollständigen Enum-Domänen- und drei Feldwertorakel auf beiden gepinnten JDKs.
Die gewöhnliche Prüfung verwendet die tatsächlich gelesenen Namen, die vollständige konkrete Feldwerteliste,
passende, andere und fehlende Werte sowie das beobachtete Modellprüfergebnis. Die tatsächliche Auswertung
ist auch bei einer unzutreffenden Prüffallerwartung belegt.

Der unabhängige [Formvorlauf](../../reviews/2026-12-21-slice-308-konstruktive-verifikation-formvorlauf.md) auf
`d6240cb72b7a64f17e147729198cbb9abda86d93` hält die vollständigen lokalen Kausalketten in der isoliert integrierten
Fassung fest. Die unabhängig bestätigte additive Sollform wurde in die tatsächliche gemeinsame Prüfung übernommen.
Der unabhängige
[Gesamtbericht](../../reviews/2026-12-21-slice-308-konstruktive-verifikation-gesamt.md) auf
`3a871f01a48e0603c90a1105aebe19e8754a526b` bestätigt jede der sechs konstruktiven Kausalaussagen am tatsächlichen
integrierten Produktstand als mindestens gleichwertig. Die reale Formprüfung auf beiden gepinnten JDKs meldet jeweils
3521 Formen und null Befunde, davon 2625 frühere Prozessformen in identischer Form und 896 zusätzliche Formen.
Zwölf bisherige und vier neue neutrale Formbefunde sind wie erwartet beobachtet. Die tatsächliche Formprüfung und
ihre Berichte stimmen mit dem unabhängig gelesenen Formvorlauf überein.

Der gemeinsame Gate-, Integrations- und Matrixlauf endete mit Exit 0 auf `e41330cfd21685425cf7264607bdd944a62ae595`
mit dem ergänzten Sensor und den erzeugten Belegen. Die Gate-Markierung bezeichnet diesen Prüfstand. Die regulären
Unit-Matrizen auf JDK 21 und 25, 592 Vertragsfälle, 119 Fälle des PostgreSQL-Vertragsberichts und fünf tatsächlich
gefahrene Generator-/Integrationseinheiten sind grün. Die Abdeckungsmatrix führt 3011 Fälle mit Kennung ohne
Formbefund. Die geprüften Eingänge und erzeugten Prüfbelege liegen in `3a871f01a`. Der abschließende dokumentarische
Hauptzweigabgleich `0a687f4a2` und die nachfolgende Berichtsaufnahme `89efaf251` lassen die tatsächlichen Produkt-,
Test- und Durchstichquellen unverändert. Die reguläre PG-/Keycloak-E2E-Abnahme am endgültigen Lieferstand,
das exakte endgültige Gate und die unabhängige Lifecycle-Closure bleiben geschuldet. Die bisherige besondere
Kausalbelegform gilt bis zur expliziten Annahme der gemeinsamen technischen Entscheidung.

## Entscheidung

1. Für genau diese sechs technischen Kausalaussagen gilt in der ausgelieferten Ausdrucks- und Modellprüfung
   der vollständige konstruktive Nachweis nach SPEC-460 Nr. 12. Die sechs besonderen bisherigen Belegpflichten
   des ersten Lieferpunkts von Slice 308 §2 erhalten jeweils die nachfolgend vollständig bestimmte technische
   Nachweisform. Die bisherige besondere Form ist bis zur ausdrücklichen Annahme verbindlich.

   | Gegenstand | Konstruktive Zusicherung |
   | --- | --- |
   | N1: Namensform `attr.name` je Quelle | Tatsächliche Quelle, Kontext, gelesener Name und dafür geltende Formprüfung bestimmen denselben gebildeten und konsumierten Ausdrucksknoten. |
   | N2: Wirkungs-`attributeId` | Die geprüfte gelesene Attributkennung bestimmt die gebildete Wirkung und das in der Typprüfung gelesene registrierte Ziel. |
   | D: Datensatz-Enum-Domäne | Tatsächliche Datensatzart und konkretes Feld bestimmen den vollständigen Typ und seine Werteliste. Die echte Typprüfung konsumiert deren Domänenrelation. |
   | F1: `state` | Der konkrete reguläre `ACCESS_REQUEST`-Prüffalldatensatz bestimmt seinen tatsächlich gelesenen Feldwert und den beobachteten fachlichen Ausgang. |
   | F2: `offerId` | Derselbe tatsächliche Feldwertvertrag für die deklarierte UUID-Form des Felds. |
   | F3: `relationTypeId` | Derselbe tatsächliche Feldwertvertrag für die deklarierte TEXT-Form des Felds. |

2. Die fachlichen Zusicherungen folgen aus den tatsächlichen Quellen, geschlossenen Namens-, Domänen-,
   Zuordnungs- und Wertrelationen und deren vollständiger realer Erzeuger- und Empfängerbindung. Die erweiterte
   JDK-Formprüfung liest die tatsächlichen gebauten Hauptartefakte einschließlich der wirksamen Brücken und
   der Daten- und Ergebnisprojektion. Sie umfasst beide gepinnten JDKs und hält die vollständigen betreffenden
   Quell-, Typ-, Erzeugungs-, Lese- und Konsumformen an ihrer unabhängig bestätigten Sollform. Der bestehende
   Prozessformkreis und seine Ortsregeln gelten vollständig. Die neutralen technischen Beispiele belegen die
   konkret erwarteten Formbefunde für Empfänger, Deskriptor, Datenposition und Resultatverbrauch. Die fachliche
   Verifikation verbindet die tatsächlich geschlossene Form mit den vollständigen regulären lokalen Form-,
   Typ- und Wertorakeln und den wirklich beobachteten fachlichen Ausgängen. Jedes dieser Glieder ist verpflichtend.

3. Die regulären Namen- und Typprüffälle halten die zugelassenen und abgewiesenen Formen, die Quelle, den
   Kontext und den konkreten Ausdruckspfad fest. Die Werteliste jedes betroffenen Datensatzfelds wird vollständig
   gegen die aus seiner Deklaration folgende fachliche Domäne gehalten. Für jedes der drei Feldwertorakel ist der
   tatsächlich gebundene `ACCESS_REQUEST`-Datensatz mit seiner Art und Kennung, dem benannten deklarierten Feld,
   seinem tatsächlichen
   Wert und dem fachlichen Prüfergebnis maßgeblich. Passende, andere und fehlende Werte sind zu beobachten.
   Die Prüffallerwartung und der wirkliche fachliche Ausgang gehen als getrennte Werte in das Prüfergebnis ein.
   Ihre Übereinstimmung bestimmt das Bestehen des Falls. Die tatsächliche produktive Policy-Wertlesung bleibt an
   dieselbe deklarierte Feldquelle gebunden. Die übrigen Modell- und Ausdrucksfälle, Sammlungs- und Datumsauswertung,
   Handler-, PostgreSQL- und regulären Durchstichbelege bleiben vollständige Bestandteile der Abnahme.

4. Diese besondere technische Teilablösung gilt allein den sechs oben genannten Kausalaussagen. Die geschlossene
   Ausdruckssprache, die Formen und Typen, die gebundenen Quellen und Datensatzfelder, Modellfreigabe,
   Rollen-, Berechtigungs-, Rechte- und Integritätsprüfungen, Fehlerausgänge, Mandanten- und Speicherverträge behalten
   ihre vollständigen Zusagen. Das bisherige Modell der Prüfbindung und die übrigen Fitness-Zeilen von
   [ADR-0003](0003-deklarative-ausdruckssprache.md) gelten fort. Die regulären Wiederprüfungen der bestätigten
   Relationsauswertung, des wertgebundenen Objektbefehlspfads und der integrierten Katalog-/Prozessbindungen
   gemäß den jeweiligen Verträgen sind Bestandteil der tatsächlichen Abnahme. Insbesondere die frühere
   [historische Schutzwirkung](0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md), der komplette
   [Prozessnachweis](0148-vollstaendiger-konstruktiver-prozessnachweis.md) nach SPEC-005 Nr. 7 und dessen technische
   Formprüfung nach SPEC-082 behalten ihren Vertrag.
   Alle sonstigen Kausalbeleg-, Rotbeleg-, Sicherheits-, Datenschutz-, E2E- und Release-Nachweise nach dem
   Lastenheft, SPEC-054 bis SPEC-057 und SPEC-542 gelten fort. Baseline-Module 11 und 13 bleiben maßgeblich.

## Verglichene Alternativen

| Option | Pro | Contra |
| --- | --- | --- |
| Bisherige besondere Kausalbelegform fortführen | Gewohnte Belegform bleibt verbindlich. | Der tatsächlich gebaute konstruktive Form- und Wertnachweis bleibt ergänzend. |
| Reguläre Produktfälle als alleinige Belegform | Fachliche Einzelfälle sind direkt beobachtbar. | Der vollständige tatsächliche Quellen-, Typ- und Konsumkreis bliebe offen. |
| **Vollständiger konstruktiver Nachweis mit regulären fachlichen Orakeln** | Die sechs Kausalaussagen sind an vollständige wirkliche Quellen, Relationen, Empfänger und beobachtete fachliche Ergebnisse gebunden. | Änderungen der Formen oder Wertbindungen verlangen erneute unabhängige Prüfung der betroffenen Ketten. |

## Konsequenzen

- Die technische Teilablösung verlangt die vollständige unabhängig bestätigte tatsächliche Prüfkette auf dem
  integrierten Stand und die ausdrückliche Annahme der gemeinsamen Entscheidung und Spezifikation. Die
  bestätigten fachlichen Bedingungen und Auswertungsgrenzen bleiben unverändert.
- Fachliche Wertbeobachtung, die wirklichen Quell- und Konsumformen und ihre technische trennende Prüfung sind
  gemeinsam abnahmebindend. Eine Veränderung einer tatsächlichen Form bedarf eines nachvollziehbaren
  fachlichen Sollabgleichs. Die Wirkungsbelege stammen aus dem wirklichen Produktverbund.
- Die vorgeschriebenen vollständigen regulären Gate-, Integrations-, Matrix-, Stempel- und Abschlussdurchstichläufe
  gelten nach SPEC-542. Die vorherigen bestätigten Nachweisketten der Relationsauswertung, der historischen
  Schutzwirkung und des Prozesskontexts sind am gemeinsamen Lieferstand zu erhalten und zu prüfen.

## Fitness Function

| Gemeinsames Prüfglied | Regel | Make-Target |
| --- | --- | --- |
| Lokale geschlossene Namens- und Wertrelationen | Tatsächliche Reader-/Wirkungsform, vollständige Datensatzdomäne, drei echte Feldwertorakel und tatsächliche Modellprüfergebnisse. | `make test` |
| Tatsächliche Struktur und Konsum | Vollständige gebaute Form der realen Quellen, Reader, Typen, Modellfall- und Wertkonsumenten auf beiden JDKs, wirksame Brücken, trennende neutrale Formbelege. | `make process-proof-check` |
| Fachliche Vertrags- und Adapterbindung | Reguläre verortete Modell-, Paket-, Vertrags-, Sammlungs-, Datums- und Handlerfälle mit tatsächlichen Beobachtungen. | `make test`, `make contract-test`, `make integration-test` |
| Reguläre Produkt-/Durchstichfälle | Tatsächlicher Mehrfachpfad, Rückschreiben des Datumswerts, Policy-Zeitbedingung, erhaltene angekündigte Prüfglieder der integrierten Lieferstände. | `make e2e-embedded`, `make keycloak-e2e-embedded` |
| Vollständige unabhängige Kausalkette | Bestätigung aller sechs Aussagen aus tatsächlichen Quellen, vollständigen Relationen, realen Empfängern, trennenden Formbelegen und beobachteten regulären Ausgängen. | Verifier |

## Re-Evaluierungs-Trigger

Eine Änderung der Namensform oder Quellenbindung, einer deklarierten Datensatzart oder ihrer Feld-/Wertedomäne,
der Modellfallprojektion, einer tatsächlichen Form oder ihrer produktiven Auswertungskonsumenten löst die erneute
unabhängige vollständige Prüfung der betroffenen Kausalketten vor Abnahme aus.

## Geschichte

| Datum | Ereignis | Verweis |
| --- | --- | --- |
| 2026-12-21 | Proposed | slice-308 |
| 2026-12-21 | Accepted. Der Operator nimmt Entscheidung und Spezifikation R2 an. | [Gemeinsamer Review R2](../../reviews/2026-12-21-slice-308-adr-0149-spec-review-r2.md) |

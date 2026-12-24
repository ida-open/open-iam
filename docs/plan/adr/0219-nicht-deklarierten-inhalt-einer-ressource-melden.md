# ADR-0219: Der Connector meldet, ob eine Ressource Inhalte trägt, die ihre Klasse nicht deklariert

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), h) und i),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) — ergänzt; Abweichungen entscheidet weiter die
Fachdomäne,
[ADR-0193](0193-anfangsgeheimnis-bei-der-anlage.md) — bleibt; Ungenanntes wird nicht verändert

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1, 5
und 7,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 4, 7 c)
und d),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1
und 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PRV-CT-76`, `PRV-CT-211`,
`PTC-CT-31`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne verwaltet eine Firewall-Regel. Jemand ergänzt sie am Gerät um eine Option, für die die Klasse kein Feld
hat. Die Regel lässt danach mehr zu. Der Connector verwirft beim Lesen, was nicht deklariert ist, die Bibliothek sieht
keine Abweichung, und `inSync` bleibt wahr.

Die Spezifikation sagt diese Grenze offen. Sie gibt der Fachdomäne aber keinen Weg, sie zu erkennen.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt schon, verwaltete
Teilbereiche und vollständig verwaltete Ressourcen zu unterscheiden, und h) die Erkennung von Abweichungen. Das
Lastenheft bleibt unverändert.

**Bedrohung:** Ein Zugang ist im Ziel über einen nicht deklarierten Inhalt erweitert, und die Lesesicht zeigt
Übereinstimmung.

## Entscheidung

Wir wählen: **Der Connector nennt je gelesener Ressource, ob sie nicht deklarierte Inhalte trägt. Ob das eine Abweichung
ist, folgt aus der Klasse: ja, wenn die Fachdomäne sie als vollständig verwaltet deklariert.**

1. **Drei Werte:** `NONE`, `PRESENT`, `UNDETERMINED`. Namen und Werte nennt der Connector nicht.
2. **`NONE` ist die einzige starke Aussage.** Sie gilt nur, wenn der Connector die ganze Ressource gelesen und jeden
   Inhalt eingeordnet hat. Was er nicht einordnen kann, ist `PRESENT`; was er nicht lesen kann, `UNDETERMINED`.
3. **Ausnahmen** nennt die Beschreibung des Connectors abschließend mit Grund: Inhalte, die keinen Zugang erweitern
   können, und das eine Anmeldegeheimnis, das zu jedem Objekt dieser Art gehört. Ein zusätzliches ist keine Ausnahme.
4. **`fullyManaged`** steht in der Klasse und wird mit der Zielbindung freigegeben. Es ist anzugeben.
5. **Wirkung bei `fullyManaged`:** `PRESENT` wird vorgelegt, `inSync` ist falsch. Bei `UNDETERMINED` ist `inSync`
   ebenfalls falsch, vorgelegt wird nichts.
6. **Ohne `fullyManaged`** zeigt die Lesesicht die Angabe, sonst ändert sich nichts.
7. **Die Bibliothek entfernt solche Inhalte nie.**
8. **Nachweis:** Ohne bestandenen `PTC-CT-31` gilt `UNDETERMINED`. Die Zielbindung wird trotzdem freigegeben.
9. **Maßstab ist die Klasse** der Zielbindung, nicht der Deskriptor: Ein Feld, das der Connector kennt und die Klasse
   nicht deklariert, zählt als nicht deklariert, außer es trägt den Standardwert des Ziels.
10. **Teilweise übernommen:** Verwaltet die Bibliothek an einer Ressource nicht alles, was die Klasse deklariert, gilt
    `NONE` als `UNDETERMINED`.

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Fremde Option an vollständig verwalteter Regel | Vorlage, `DRIFT_DETECTED`, `inSync` falsch | `PRV-CT-211` |
| Dasselbe an teilweise verwalteter Ressource | nur Anzeige | `PRV-CT-211` |
| Entzug neben fremder Option | Auftrag `VERIFIED`, `inSync` falsch | `PRV-CT-211` |
| `RESTORE` allein zu fremder Option | kein Auftrag | `PRV-CT-211` |
| Connector ohne Nachweis meldet `NONE` | gilt als `UNDETERMINED` | `PRV-CT-211` |
| Bekanntes, nicht deklariertes Feld mit Standardwert, dann mit anderem Wert | `NONE`, dann `PRESENT` | `PTC-CT-31` |
| Zweiter Schlüssel an einem Konto | `PRESENT` | `PTC-CT-31` |
| Übernahme mit einem Teil der Felder | `UNDETERMINED`, `inSync` falsch | `PRV-CT-211` |
| Unbekannte Option einer neuen Produktversion | `PRESENT` | `PTC-CT-31` |

## Zur Annahme durch den Operator

Jemand ändert eine von uns verwaltete Regel direkt am Gerät und nutzt eine Einstellung, die wir nicht kennen. Soll die
Bibliothek das melden? Empfehlung: ja, bei Ressourcen, die die Fachdomäne als vollständig verwaltet angibt. Gemeldet
wird nur, dass etwas Fremdes da ist; entfernt wird nichts. Drei Folgen:

- Ein bestätigter Entzug heißt nur, dass das Entzogene weg ist. Die Ressource kann über eine fremde Einstellung weiter
  Zugang geben. Das ist heute schon so und bleibt so; neu ist, dass man es sieht.
- Kann ein Connector nicht nachweisen, dass er fremde Einstellungen erkennt, gelten seine vollständig verwalteten
  Ressourcen nie als übereinstimmend.
- Nicht erfasst werden die Reihenfolge von Regeln, der Inhalt verwiesener Objekte und ein geändertes Passwort. Eine
  Änderung fällt erst beim nächsten Lesen auf.

Kleinere Wahl: nur anzeigen, wie Open NET vorschlägt. Dann meldet die Bibliothek trotz fremder Einstellung weiter
Übereinstimmung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern | Nichts zu bauen | `inSync` bleibt trotz erweitertem Zugang wahr; Ziele ohne eigenen Nachweis bleiben unbewiesen |
| B — Nur durchreichen (Vorschlag Open NET) | Kleinste Änderung | `inSync` widerspricht der Angabe daneben; Teil- und Vollverwaltung bleiben ununterschieden |
| C — Bei jeder Klasse eine Abweichung | Keine neue Deklaration | Teilweise verwaltete Ressourcen meldeten dauernd Abweichungen |
| D — Connector nennt Namen und Werte | Fachdomäne sieht die Ursache | Ungeprüfter Inhalt des Ziels, auch personenbezogene Daten und Geheimnisse, gelangt in die Bibliothek |
| E — Schreiben sperren, bis der Inhalt weg ist | Kein Schreiben auf unklarem Stand | Hält auch Entzüge auf |
| **F — Angabe und Deklaration `fullyManaged` (gewählt)** | Setzt die Unterscheidung aus dem Lastenheft um; Entzüge laufen weiter | Ein Feld mehr je Klasse; ein weiterer Nachweis je Connector |

## Konsequenzen

- Positiv: Eine Erweiterung am Gerät wird beim nächsten Lesen sichtbar.
- Positiv: Kein neuer Fehlercode, keine neue Audit-Aktion, keine neue Metrik.
- Negativ, akzeptiert: Sichtbar wird es erst beim nächsten Lesen.
- Negativ, akzeptiert: Reihenfolge der Regeln, Inhalt verwiesener Objekte und andere Objekte zählen nicht. Wer sie
  überwachen will, führt sie als eigene Ressourcen oder Felder.
- Negativ, akzeptiert: Das Audit-Ereignis unterscheidet diese Abweichung nicht von anderen.
- Negativ, akzeptiert: Ohne Nachweis ist `inSync` einer vollständig verwalteten Klasse nie wahr. Das ist die zutreffende
  Aussage; wer das nicht will, deklariert sie als teilweise verwaltet.
- Negativ, akzeptiert: Ein geändertes Anmeldegeheimnis, das zu jedem Objekt der Art gehört, zeigt die Angabe nicht.
- Negativ, akzeptiert: Nach einem aufgegebenen Entzug bleibt das Kennzeichen einer vollständig verwalteten Ressource
  bestehen, solange sie fremden Inhalt trägt.
- Folgepflicht: Der Ressourcenbestand führt die Angabe des letzten eindeutigen Lesens, sonst zeigte sie die Lesesicht
  nicht.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| `PRESENT` bei `fullyManaged` lässt `inSync` wahr | `PRV-CT-211` | `make contract-test` |
| `UNDETERMINED` zählt wie `NONE` | `PRV-CT-211` | `make contract-test` |
| `PRESENT` ohne `fullyManaged` wird vorgelegt | `PRV-CT-211` | `make contract-test` |
| `RESTORE` legt dafür einen Auftrag an | `PRV-CT-211` | `make contract-test` |
| Entzug wartet oder scheitert wegen `PRESENT` | `PRV-CT-211` | `make contract-test` |
| Angabe gilt ohne Nachweis | `PRV-CT-211` | `make contract-test` |
| `managedFields` bleibt unbeachtet | `PRV-CT-211`, teilweise übernommen | `make contract-test` |
| Angabe wird nicht gespeichert | `PRV-CT-211`, nach einem Neustart | `make contract-test` |
| Anderes `fullyManaged` gilt als geänderte Klasse | `PRV-CT-211`, Ablösung | `make contract-test` |
| Zusätzliches Anmeldegeheimnis gilt als Ausnahme | `PTC-CT-31` | `make contract-test` |
| Standardwert gilt als `PRESENT` | `PTC-CT-31` | `make contract-test` |
| Vom Connector gelesenes, nicht deklariertes Feld gilt als `NONE` | `PTC-CT-31` | `make contract-test` |
| Connector nennt für Unbekanntes `NONE` | `PTC-CT-31` | `make contract-test` |
| Fehlendes Leserecht ergibt `NONE` | `PTC-CT-31` | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne verlangt, dass die Bibliothek solche Inhalte entfernt.
- Der erste Connector einer vollständig verwalteten Klasse kann `NONE` an seinem Ziel nicht belegen.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Entwurf der Spezifikation

Bis zur Annahme allein Entwurf; danach ist der Text der Spezifikation maßgeblich.

**SPEC-675 Nr. 1,** `ResourceClass` erhält `fullyManaged: Boolean`; dazu:

> `fullyManaged` sagt, ob die Fachdomäne die Ressource als Ganzes verwaltet oder allein die deklarierten Felder und
> Mitglieder; es ist anzugeben, für `iam` gilt stets `false`. Es erweitert den verwalteten Umfang nicht: Einen nicht
> deklarierten Inhalt (SPEC-678 Nr. 1) ändert die Bibliothek nie, sie meldet ihn. Umfassen `managedFields` und
> `managedMembers` einer Ressource nicht jedes Feld und die Mitglieder, die ihre Klasse deklariert, gilt `NONE` für sie
> als `UNDETERMINED`. Ein Feld nach `partField` mit `written = false` zählt dabei nicht.

**SPEC-675 Nr. 5,** `ResourceView` erhält `undeclaredContent: UndeclaredContent`; dazu in f), statt „Über Inhalte
außerhalb des verwalteten Umfangs und Änderungen im Ziel nach dem letzten Lesen sagt es nichts.“:

> `undeclaredContent` nennt die Angabe `undeclared` des letzten eindeutigen Lesens (SPEC-678 Nr. 1), ohne ein solches
> `UNDETERMINED`. Bei einer Klasse mit `fullyManaged` ist `inSync` allein mit `NONE` wahr; bei jeder anderen sagt es
> über Inhalte außerhalb des verwalteten Umfangs nichts. Über Änderungen im Ziel nach dem letzten Lesen sagt `inSync`
> bei keiner Klasse etwas.

**SPEC-675 Nr. 7 b) (1):**

> hinzukommende Felder und Operationen, ein hinzukommendes `partField` und ein anderes `fullyManaged` ändern sie nicht

**SPEC-677 Nr. 4,** nach „… allein dann ist `ResourceView.inSync` wahr.“:

> Bei einer Klasse mit `fullyManaged` verlangt das außerdem, dass `undeclaredContent` nach diesem Lesen `NONE` ist
> (SPEC-675 Nr. 5 f)). Dass ein Entzug `VERIFIED` ist, sagt allein, dass das von ihm zu Entfernende fehlt, nicht, dass
> die Ressource keinen Zugang mehr gibt.

**SPEC-677 Nr. 7 c),** nach dem ersten Satz:

> Bei einer Klasse mit `fullyManaged` ist auch `undeclared = PRESENT` eine Abweichung, `UNDETERMINED` nicht.

**SPEC-677 Nr. 7 d),** am Ende:

> Einen nicht deklarierten Inhalt ändern weder `RESTORE` noch `RESTRICT`; besteht die Abweichung allein darin, wirken
> beide wie `REPORT_ONLY`.

**SPEC-678 Nr. 1,** `FOUND` und `InventoryItem` erhalten `undeclared: UndeclaredContent`, dazu der Typ
`UndeclaredContent = NONE | PRESENT | UNDETERMINED` und ein neuer Absatz:

> **Nicht deklarierter Inhalt:** `undeclared` sagt, ob das Objekt im Ziel einen wirksamen Inhalt trägt, den seine Klasse
> in `session.binding` nicht deklariert, auch einen in einem Feld, das der Deskriptor nennt, die Klasse aber nicht.
> Nicht dazu zählen die Angaben, die Kennung, Eigentum oder Teile belegen, Angaben, die das Ziel selbst fortschreibt,
> ein Wert, den das Ziel jeder Anlage ohne diese Angabe gibt, und die Ausnahmen, die die Beschreibung des Connectors
> abschließend mit Grund nennt. Eine Ausnahme kann keinen Zugang erweitern, etwa eine Notiz, oder ist das eine
> Anmeldegeheimnis, das zu jedem Objekt dieser Art gehört. Ein zusätzlich hinterlegtes, etwa ein weiterer Schlüssel, ist
> keine. Ob jenes eine geändert wurde, sagt die Angabe nicht. `NONE` nennt der Connector allein, wenn er das Objekt ganz
> gelesen und jeden Inhalt eingeordnet hat. Einen Inhalt, den er nicht einordnen kann, meldet er als `PRESENT`. Kann er
> das Objekt nicht ganz lesen und kennt er keinen solchen Inhalt, nennt er `UNDETERMINED`. Namen und Werte solcher
> Inhalte nennt er nirgends. Die Reihenfolge von Objekten, der Inhalt eines Objekts, auf das ein Feld verweist, und
> andere Objekte zählen nicht. Ohne bestandenen Fall `PTC-CT-31` für die Klasse gilt die Angabe als `UNDETERMINED`; das
> hindert weder die Freigabe der Bindung noch eine Operation. Für `iam` ist die Angabe `UNDETERMINED` und ohne Wirkung.

**SPEC-679 Nr. 1,** `Drift` erhält `undeclaredContent: Boolean`; dazu:

> `undeclaredContent` ist wahr, wenn die Abweichung einen nicht deklarierten Inhalt umfasst (SPEC-677 Nr. 7 c));
> welchen, sagt sie nicht.

**SPEC-679 Nr. 3,** Ressourcenbestand:

> Er führt außerdem je Ressource die Angabe `undeclared` des letzten eindeutigen Lesens (SPEC-678 Nr. 1).

**SPEC-682,** neue Zeilen (Kennung · Kriterium · Fall und Orakel); `PRV-CT-76` nimmt `fullyManaged` von „jede Angabe der
Klasse“ aus:

> `PRV-CT-211` · d), f), h), i), Negative (Redaction) · Fake-Connector mit Nachweis `PTC-CT-31`, je eine Klasse mit und
> ohne `fullyManaged`, Soll bestätigt. **`PRESENT`:** mit `fullyManaged` `DRIFT_DETECTED`, Vorlage mit
> `undeclaredContent` wahr und sonst leer, `inSync` falsch; `RESTORE` und `RESTRICT` ohne Auftrag und Schreibaufruf;
> ohne `fullyManaged` keine Vorlage, `inSync` wahr; beide Male zeigt die Lesesicht `PRESENT`, auch nach einem Neustart.
> **`UNDETERMINED`:** keine Vorlage, `inSync` allein mit `fullyManaged` falsch. **`NONE`:** `inSync` wahr. **Entzug**
> neben `PRESENT`: gesendet, `VERIFIED`, `inSync` falsch, kein `PROTECTIVE_MEASURE_BLOCKED`. **Mit weiterer
> Abweichung:** b fehlt, `RESTORE`: b hinzugefügt, sonst nichts. **Übernahme** eines Objekts mit `PRESENT`: `ADOPTED`,
> danach Vorlage. **Teilweise übernommen:** Klasse mit `fullyManaged`, `managedFields` ohne ein Feld der Klasse, `NONE`
> gemeldet: Lesesicht `UNDETERMINED`, `inSync` falsch; nach erneuter Übernahme mit allen Feldern `NONE` und wahr. **Ohne
> Nachweis** und `NONE` gemeldet: `UNDETERMINED`; Freigabe und Operationen laufen. **Ablösung,** bei der sich an der
> Klasse allein `fullyManaged` ändert, mit offener Ressource: Freigabe gelingt. Klasse ohne die Angabe `fullyManaged`:
> `SCHEMA_VALIDATION_FAILED`

Connector-Vertrag:

> `PTC-CT-31` · Außer für `iam`, je Klasse, für die der Connector `NONE` nennt. Der Test setzt am Ziel nacheinander je
> Art von Inhalt, die das Ziel an einem solchen Objekt kennt und die weder deklariert noch Ausnahme ist, einen Wert und
> entfernt ihn wieder; dazu einen Inhalt, den der Connector nicht kennt, soweit das Ziel oder ein Mitschnitt seiner
> Antwort ihn liefern kann; jede genannte Ausnahme; ein Konto ohne Leserecht auf einen Teil des Objekts; dazu ein
> zweiter Lauf mit einer Bindung, deren Klasse ein änderbares Feld des Deskriptors nicht deklariert, erst mit dem
> Standardwert des Ziels, dann mit einem anderen; soweit das Ziel es zulässt, ein zusätzliches Anmeldegeheimnis · Nach
> dem Setzen `PRESENT`, nach dem Entfernen und direkt nach eigener Anlage `NONE`; Unbekanntes `PRESENT`; Ausnahme
> `NONE`; ohne Leserecht `UNDETERMINED`, nie `NONE`; Feld mit Standardwert `NONE`, mit anderem Wert `PRESENT`;
> zusätzliches Anmeldegeheimnis `PRESENT`; `list` widerspricht `read` nicht. Der Nachweis nennt die geprüften Arten und
> die Ausnahmen mit Grund. Name und Wert stehen in keinem Ergebnis, Log, Fehler oder Audit

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass ist eine Frage von Open NET | — |
| 2026-12-24 | Nach Review ergänzt: Maßstab Klasse statt Deskriptor, zusätzliches Anmeldegeheimnis, teilweise übernommene Ressource, Folgen für den Operator | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0219`.

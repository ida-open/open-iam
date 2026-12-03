# E1 — Die drei Ausnahmen für SAP SuccessFactors im Lastenheft, Regel und Ausnahme gegenübergestellt

**Datum:** 2026-12-03. **Autor:** Claude Code (Architect). **Zeitdokument, nicht fortgeschrieben.**
**Stand:** `spec/lastenheft.md` Draft 0.92.0.

**Anlass:** Der Operator fragte, welche Abschwächungen die Entscheidung E1 (Nacharbeits-Inventur Z-69,
[Inventur](2026-12-03-nacharbeit-inventur.md)) meint. Die drei Ausnahmen stehen im Lastenheft; die ausführende Session
trug sie in `slice-037` ein, der Nutzer entschied sie nicht (Plan §1: „Festlegungen der ausführenden Session im Lauf,
widerrufbar“). Entschieden hat der Nutzer am 2026-12-01 allein: SAP SuccessFactors als Quelle und Ziel, lesen und
zurückschreiben.

## Gegenüberstellung

| Anforderung | Regel für jedes andere Ziel | Ausnahme für SAP SuccessFactors (nur mit dem ausgelieferten Connector, [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) |
|---|---|---|
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Z. 201ff.) | Beim Löschen einer Identität in `DELETED` hindern die Beziehungen zu ihren verwalteten Konten nicht, wenn jedes Konto bestätigt deaktiviert oder gelöscht ist: Der jüngste Auftrag ist verifiziert, das Konto deaktiviert bzw. seine Zuordnungen sind entzogen. Ein offener, in Quarantäne stehender, dauerhaft fehlgeschlagener oder verworfener jüngster Auftrag hindert; ohne Nachweis genügt in zwei Fällen eine ausdrückliche Bestätigung. | „Ein verwaltetes Konto in SAP SuccessFactors … hindert das Löschen einer Identität im Zustand `DELETED` nicht, gleich wie sein jüngster Auftrag steht; das Löschen verwirft dessen offene Aufträge, auditiert, entfernt die Aufzeichnung des Kontos und ändert nichts im Ziel. Nicht zugesagt ist, dass dort geschriebene Angaben entfernt werden.“ (Z. 237ff.) |
| [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Z. 2493ff.) | Zustand und Grund (`LEFT`, `TEMPORARY_ABSENCE`, `SECURITY_HOLD`, Löschfrist) bestimmen den Sollzustand der verwalteten Konten in jedem Ziel. | „Im Ziel SAP SuccessFactors mit dem ausgelieferten Connector ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)), und in keinem anderen Ziel, wirken die Gründe und die Löschfrist nicht: Für eine Identität in `DISABLED` oder `DELETED` schreibt das System dort nichts, und die Person und ihr Benutzer bleiben, wie sie sind.“ (Z. 2532ff.) |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Z. 668ff.) | Entzug ist das Deaktivieren, das Löschen, das Entziehen einer Zuordnung und das Entfernen eines Werts aus einem freigeschalteten Feld; der Auftrag führt Entzüge aus, auch wenn ein anderer Teil scheitert, und vergibt neue Rechte erst nach ausgeführten Entzügen. | „Nicht erfasst ist das Entfernen eines Werts in SAP SuccessFactors durch den ausgelieferten Connector ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a)).“ (Z. 678) |

## Grund der Ausnahmen (Plan von `slice-037`,
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a))

Der Connector ändert allein Angaben an vorhandenen Personen (etwa dienstliche E-Mail-Adresse, Benutzername). Er legt
keine Person und keinen Benutzer an, aktiviert, deaktiviert und löscht keine, ordnet nichts zu, entzieht nichts, löscht
keinen Satz und entfernt keinen Wert
([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a)). Ein Konto im
üblichen Sinn mit Deaktivieren und Entzug gibt es dort
nicht; die allgemeinen Regeln greifen deshalb in diesen drei Punkten nicht.

## Zur Entscheidung (E1)

- (a) **Bestätigen:** Die drei Ausnahmen bleiben. Das Lastenheft ändert sich als eigene, reviewte Änderung mit
  Version-Bump (Draft, Änderung ohne Change Request, aber reviewt);
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md)
  kann angenommen werden.
- (b) **Widerrufen:** Die drei Zusagen gelten auch für SAP SuccessFactors; Spezifikation,
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) und Prüffälle werden
  angepasst. Folge: Der Connector müsste Deaktivieren und Entzug können oder die Zusagen für dieses Ziel nicht
  einlösen; wahrscheinlich Mehrarbeit am Adapter-Entwurf.
- (c) **Je Zusage entscheiden:** Die drei sind unabhängig.
- (d) **Vertagen:** Die Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) hält
  `wave-006-adapter` auf.

Außerdem ohne Beleg: die Voraussetzung „Mandant mit Employee Central“ (Grundmenge, Eintritt, Austritt und der Ausschluss
von Angehörigen und Bewerbern stützen sich auf dessen Objekte).

Meine Empfehlung als Architect: (a), weil der Nutzer „lesen und zurückschreiben“ entschieden hat und der Connector
Deaktivieren und Entzug nach
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) nie ausführt; ein
Widerruf verlangte Fähigkeiten, die das Ziel nach dieser
Entscheidung nicht bekommt. E2 (Tresorausfall) berührt dieselbe Klausel
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und wird am besten zugleich
entschieden.

## Entscheidung

Der Operator hat am 2026-12-03 über NATS entschieden: Alle drei Ausnahmen bleiben (Option a). Das Lastenheft bleibt in
diesen Stellen unverändert; ein Version-Bump entfällt, weil sich kein Wortlaut ändert.

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): bestätigt. Ohne die Ausnahme gäbe es
  nie einen verifizierten Deaktivierungsauftrag; eine Identität mit SuccessFactors-Paar wäre dauerhaft nicht löschbar.
  Die Folgen stehen im Text: Die Aufzeichnung des Kontos wird entfernt, offene Aufträge werden verworfen, im Ziel ändert
  sich nichts.
- [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität): bestätigt, mit größter sichtbarer Wirkung:
  `SECURITY_HOLD` und `LEFT` erreichen den SuccessFactors-Benutzer nicht. Der Wortlaut „schreibt nichts, die Person
  bleibt, wie sie ist“ wird nicht abgeschwächt.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): bestätigt; nur der Entzug eines Werts ist
  ausgenommen, nicht Deaktivieren oder Löschen. Ein Widerruf zwänge den Connector zu `purgeType` und widerspräche
  „lesen und zurückschreiben“.

Offen bleibt die Voraussetzung „Mandant mit Employee Central“ (ohne Beleg) und die Annahme von
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) durch den Operator.

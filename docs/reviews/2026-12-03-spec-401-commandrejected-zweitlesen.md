# Zweitlesen SPEC-401 Nr. 3 e) CommandRejected (Commit ae3dbc37)

**Rolle:** Zweitleser w3, gleiche Maschine, anderer Kontext. **Zählung:** 0 HIGH, 4 MEDIUM, 3 LOW, 2 INFO.

# Zweitlesen Commit ae3dbc37 (SPEC-401 Nr. 3 e), E2E-055)

Rolle: Reviewer. Gebiet: `spec/specification.md`, Diff von ae3dbc37 (25 Zeilen neu, 3 geändert).
Gelesen gegen: SPEC-401, -462, -457, -454, -124, -402, -382, -386, -442, -443, -123, -348,
Lastenheft [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n),
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) (Proposed).
Gezählt: HIGH 0, MEDIUM 4, LOW 3, INFO 2.

## MEDIUM

### M1 Wiederholung nach `retryPolicy` zählt auch Fälle, die nach SPEC-382 nicht zählen
- Fundstelle: `spec/specification.md:3082` (3) Folge, "Jede andere Abweisung ist ein gescheiterter Versuch".
- Gegenstelle: `spec/specification.md:3416` (SPEC-382 Nr. 7), `:2692` (SPEC-124),
  `:6054` (SPEC-454 Nr. 3 c)): `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` zählen nicht
  als Versuch und werden ohne Höchstzahl wiederholt.
- Begründung: SPEC-401 Nr. 2 nennt die Prüfung auf Vorteile (SPEC-386) als Bedingung. Deren
  Ausfallcodes sind damit "Abweisung nach Nr. 2". (3) lässt keine Ausnahme zu.
- Fehlerszenario: Umsetzung A liest (3) wörtlich. Zwei Ausfälle der Policy bei `maxAttempts` 2
  setzen die Instanz auf `FAILED`. Umsetzung B liest SPEC-124 und wiederholt ohne Versuch. Beide
  haben nach der Spezifikation recht. Eine Instanz geht bei einem Policy-Ausfall verloren, den
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) als Wiederanlauf zusagt.

### M2 Geltungsbereich "Abweisung nach Nr. 2" deckt den Fehlercode des Pflichtfalls nicht
- Fundstelle: `spec/specification.md:3070` "Eine Abweisung nach Nr. 2"; Pflichtfall `:8328`
  (`OBJECT_NOT_FOUND`).
- Begründung: `OBJECT_NOT_FOUND` steht in Nr. 1 a) (`:3018` ff.), nicht in Nr. 2. Nr. 2 nennt
  verwaltete Typen, `MutationGuard`, Zuweisungsschranke, Antrag, Mandant, Vorteile und
  Selbstausschluss. Für `RELATION_INVALID`, `OBJECT_REFERENCED`, Versions- und Schemafehler fehlt
  jede Aussage, ob sie `CommandRejected` sind. SPEC-123 e) (`:2210`) auditiert dagegen genau
  `OBJECT_NOT_FOUND` und unbekannte Kennungen über `APPLY_COMMAND`.
- Fehlerszenario: Ein Handler wirft bei unbekanntem Attribut eine andere Ausnahme. Das Framework
  schreibt weder Ereignis noch Folge, oder es behandelt sie wie eine fachliche Ausnahme der
  Activity. E2E-055 deckt das nicht auf, weil es nur Nr. 1 a) fährt.

### M3 Zweig "zu Gunsten" ohne Pflichtfall
- Fundstelle: `spec/specification.md:3081` (3), erster Satz ("ohne Wiederholung nach `FAILED`").
- Begründung: E2E-055 prüft allein `OBJECT_NOT_FOUND` mit Wiederholung. `POL-E2E-041` (`:8673`)
  nennt `OWN_ADVANTAGE_REJECTED` und "auditiert", aber weder `FAILED` noch `stepAttempts` 1. Ein
  stiller Ausfall wäre eine Wiederholung eines Vorteil-Befehls, der danach Ereignis und Versuch
  erneut erzeugt. Die Instanz endete dann erst nach `maxAttempts` und nicht sofort. Das ist eine
  kritische Festlegung im Sinn von Prüffrage 4 (Schutzwirkung).
- Fehlerszenario: Ein Aufbau wiederholt den Schritt zweimal statt keinmal. Kein Fall wird rot.
  Auch fehlt ein Fall, der zeigt, dass die Folge nach SPEC-442 Nr. 3 (Schreiben scheitert,
  `PERSISTENCE_UNAVAILABLE`) greift.

### M4 Orakel von E2E-055 in Teil (a) widerspricht sich und ist je Instanz nicht beobachtbar
- Fundstelle: `spec/specification.md:8328`, Orakel (a): "N und D unverändert" und danach "I3
  `COMPLETED`, `title` von D „x“".
- Begründung 1: D ändert I3, also ist D nicht unverändert.
- Begründung 2: "je ein Ereignis `OBJECT_UPDATE` ... für I1 und I2" und "kein Ereignis
  `REJECTED` für I3". Alle drei Instanzen tragen dieselbe `correlationId`, denn sie stammen vom
  selben auslösenden Ereignis (SPEC-462 Nr. 6). Das Audit-Ereignis trägt keine Instanzkennung.
  I1 und I2 treffen dasselbe Objekt N mit gleichem Code und sind nicht unterscheidbar.
  Beobachtbar ist nur die Anzahl (2, später 4).
- Fehlerszenario: Ein Aufbau lässt I1 zweimal und I2 gar nicht erfassen. Die Zählung bleibt
  grün. Ein Aufbau liest "D unverändert" und schlägt in (a) fehl.

## LOW

### L1 SPEC-401 und die Rückverfolgbarkeit nennen
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) nicht
- Fundstelle: `spec/specification.md:2991-2993` (Kopf: "Technische Ausführung von
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)"); Zeile `:7520`
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) führt SPEC-442, nicht SPEC-401.
- Begründung: Nr. 3 e) ist nach eigener Angabe eine Lesart zu
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n). `:7520` trägt aber
  nur E2E-055, nicht den Abschnitt. Der Betreff nennt
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), in `:7516` steht weder SPEC-401
  noch E2E-055, obwohl E2E-055 `UPDATE_OBJECT` und `CREATE_OBJECT` fährt.
- Fehlerszenario: Wer von [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) aus
  nach der Ausführung sucht, findet SPEC-442, nicht die
  Abweisung im Prozess.

### L2 SPEC-462 Nr. 5 d) trägt keinen Zeiger auf die Ausnahme
- Fundstelle: `spec/specification.md:5228` ("Die Rückkehr ist der Erfolg").
- Begründung: Der Satz gilt weiter ohne Einschränkung. Die Ausnahme steht nur an der anderen
  Stelle (`:3079`). Die Einschränkung ist eine Festlegung, die der Leser von SPEC-462 nicht sieht.
- Fehlerszenario: Ein Activity-Autor liest SPEC-462 und fängt `CommandRejected` ab, um den
  Schritt zu retten. Er erhält den Versuch als gescheitert, ohne dass die Stelle es ankündigt.

### L3 Lesart verbucht "weder Ausnahme noch Wiederholung" für
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n)
- Fundstelle: `spec/specification.md:3069-3070`.
- Begründung: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) nennt eine
  Wiederholung ("Eine Verarbeitung ohne Aufrufer wird
  wiederholt"), allerdings nur für den Ausfall der Erfassung. Der Halbsatz ist so zu eng, nicht
  falsch. Er verwischt, dass (3) letzter Satz diese Wiederholung über SPEC-442 Nr. 3 meint.

## INFO

### I1 Zeitpunkt der Ausnahme an der Activity gegen SPEC-442 Nr. 1 d)
- Fundstelle: `spec/specification.md:3068` ("reicht sie unverändert an die Activity") und `:1201`
  (SPEC-442 Nr. 1 d): "Der Code der Abweisung erreicht den Aufrufer erst nach diesem Commit").
- Beobachtung: Die Activity sieht die Ausnahme vor Rollback und Commit des Ereignisses. Sie ist
  Teil der offenen Transaktion, wie `MutationParticipant`. Das ist verträglich, wenn "Aufrufer"
  der Prozesskern ist. Der Text sagt es nicht. Mehrere abgewiesene Befehle in einer Activity (ein
  Ereignis je Befehl oder je Versuch) ordnet (3) "Jeder Versuch erfasst sein Ereignis" nicht ein.

### I2 [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) (Proposed) berührt (3) und
`commandId` aus Nr. 3 c)
- Beobachtung: [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) Nr. 4 und 5 schärfen
  SPEC-401: `commandId` aus Instanz, Schritt und
  Wegwechseln (Spec: Ordnungszahl im Schritt), und eine Abweisung zu Gunsten bei gewähltem N lässt
  O mit C0 wirken, statt die Instanz sofort scheitern zu lassen. Bei `Accepted` ist (3) erster
  Satz nachzuziehen. [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) verlangt ausdrücklich, dass
eine Abweisung nichts hinterlässt; das
  deckt (1) und (2).

## Beantwortung der fünf Punkte (ein Satz je Punkt)

1. Vollständigkeit: Typ, Weg, Ablage, Folge, eigene Transaktion und keine Aufzeichnung der
   `commandId` stehen und decken sich mit SPEC-442 Nr. 1 b), c) und SPEC-443 Nr. 5; offen bleiben
   M1 und M2.
2. Widersprüche: Zu SPEC-462 Nr. 5 d) ist die Ausnahme ausdrücklich erklärt (L2: nur einseitig),
   zu SPEC-382 Nr. 7, SPEC-124 und SPEC-454 Nr. 3 c) gibt es einen Widerspruch (M1); SPEC-457,
   SPEC-454 sonst, SPEC-402, SPEC-123 und SPEC-348 Nr. 11 stimmen überein,
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) stützt den
   Weg, [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) ist ein späterer Berührungspunkt
(I2).
3. E2E-055: Aufbau mit Testumgebung, Fixtures und Tabelle `blf_command` ist herstellbar (E2E-004
   und andere Zeilen kennen Activity und Tabellen), die Zeilenform mit vier Zellen und "beide"
   gleicht den Nachbarn; Orakel (a) widerspricht sich und ist je Instanz nicht beobachtbar (M4),
   der Zweig zu Gunsten fehlt (M3).
4. Lesarten zu [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n): Wiederholung nach
   `retryPolicy` mit einem Ereignis je
   Versuch verträgt sich mit dem Lastenheft
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) schreibt Ereignis und keine
Wirkung vor,
   [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Wiederanlauf); die Spezifikation
erweitert nichts, "Lastenheft sticht Spezifikation"
   wird nicht berührt.
5. Formale Prüfung: Keine ADR, kein Slice, keine Welle, kein Hash in den hinzugefügten Zeilen
   (Betreff nennt slice-052, Datei nicht); keine Nicht-Tabellenzeile über 120 Zeichen; Historie
   hat zwei Zellen; SPEC-Kennungen lösen auf; Rückverfolgbarkeit ist nur für
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) nachgezogen (L1).

## Geprüft, ohne Befund
- `spec/specification.md` Nr. 3 e) (1) und (2): Weg und Ablage gegen SPEC-442 und SPEC-443.
- Zeile `:7518`, `:7520`, `:8330`, `:19726`: Zellenzahl, Anker und Zählsatz "E2E-001 bis E2E-055".
- `docs/plan/adr/0060-*.md`: kein Widerspruch.


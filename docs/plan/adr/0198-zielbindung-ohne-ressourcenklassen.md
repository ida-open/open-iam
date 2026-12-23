# ADR-0198: Zielbindung ohne Ressourcenklassen für Bereiche, die eine Fachdomäne ohne die Bibliothek nutzt

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), j),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md),
[ADR-0184](0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md),
[ADR-0195](0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3,
Nr. 5 a), b), f) und Nr. 7 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 und
Nr. 3, [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Open PAM spricht manche Ziele selbst an, ohne die Bibliothek. Auch deren Bereiche sollen über Mandanten hinweg auf
Überschneidung geprüft werden, untereinander und gegen Bindungen der Bibliothek. Ein eigenes Verzeichnis kann ein
externes Modul dafür nicht führen: Seine Tabellen gehören je einem Mandanten
([ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md)).

Das Lastenheft deckt den Bedarf schon. Verwaltungsbereiche sind „auch über Zielbindungen, Mandanten und Fachdomänen
hinweg“ abzugrenzen ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c)), einen
Connector verlangt der Satz nicht. Keinem Mandanten allein gehört „die Aufzeichnung, welcher Mandant welchen
Verwaltungsbereich eines Ziels belegt und ob er sich mit dem eines anderen überschneidet“
([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b)).

## Entscheidung

Wir wählen **eine Zielbindung ohne Klassen im vorhandenen Verzeichnis,** weil so jede Überschneidung auffällt, ohne dass
ein Modul Daten über Mandanten hinweg liest.

1. Eine Fachdomäne außer `iam` legt für einen Bereich, den sie ohne die Bibliothek nutzt, eine **Zielbindung ohne
   Klassen** vor. Sie belegt ihre Teile und hat keine andere Wirkung.
2. **Kein Connector:** Sie braucht weder Umsetzung noch Nachweis. Es gibt für sie keine Sperre wegen der
   Connector-Version und keine verlangte Bestätigung der Umgebung (`confirmationMaxAge` ist leer). Vorlage, Freigabe
   durch eine zweite Person, Prüfung auf Überschneidung, Sperre, neue Fassung und Stilllegung sind die vorhandenen
   Vorgänge.
3. **Verzeichnis:** Sie steht neben jeder anderen Bindung. Damit fällt jede Überschneidung auf, über alle Mandanten und
   Fachdomänen: mit einer anderen Bindung ohne Klassen, mit einer Bindung der Bibliothek und mit einem Ziel von `iam`,
   in jeder Reihenfolge.
4. **Nutzung:** Die Fachdomäne nutzt den Bereich nur, solange ihre Bindung `ACTIVE` ist. Nach einem Restore mit Angabe
   richtet sie dort erst wieder Zugang ein, wenn sie die Bindung geprüft und die Restore-Sperre freigegeben hat. Die
   Bibliothek erzwingt beides nicht, denn sie ruft das Ziel nicht auf.
5. **Preisgabe:** Kein Mandant erfährt, wer den Bereich sonst belegt. Die Fachdomäne bekommt allein `BINDING_OVERLAP`.
6. **Frei** wird der ganze Bereich mit der Transaktion, die die Bindung stilllegt, und ein einzelner Teil mit der
   Freigabe einer neuen Fassung ohne ihn. Eine Nachfolge (`replaces`) gibt es nicht, auch nicht zwischen einer Bindung
   mit und einer ohne Klassen: Die Fachdomäne legt die alte still und gibt danach die neue frei.
7. **Koordinierte Bindungen:** Mehrere Bindungen dürfen denselben Bereich nennen, wenn alle dieselbe `coordinationRef`
   tragen und der Betreiber die Koordination geprüft hat. Das ist die vorhandene Ausnahme. Sie gilt für zwei Bindungen
   ohne Klassen ebenso wie für eine ohne und eine mit Klassen, gleich welcher Mandant und welche Fachdomäne.
   - **Nachweis:** Die Freigabe jeder Bindung nennt die `coordinationRef`; den Beleg prüft der Betreiber und hält ihn in
     der Komposition bereit. Die gleiche Angabe in zwei Vorlagen allein genügt nicht.
   - **Von Anfang an:** Eine neue Fassung und eine Ablösung ändern die `coordinationRef` nicht. Wer sie später braucht,
     legt die Bindung still und eine neue vor.
   - **Folge für die Bindung mit Klassen:** Der Bestandslauf nennt einzeln allein nachweislich eigene Objekte und zählt
     die übrigen, und aus dem Eigentumskennzeichen allein entsteht kein Befund, der ein Löschen erlaubt. Auch das gilt
     heute schon für jede Bindung mit `coordinationRef`.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Open PAM belegt p1 ohne Klassen, danach gibt ein anderer Mandant eine Bindung mit Klassen in p1 frei | `BINDING_OVERLAP` für die spätere, ohne Hinweis auf die frühere |
| Open PAM belegt p1, danach übergibt der Betreiber ein Ziel von `iam` in p1 | Allein die Bindung von `iam` wird `BLOCKED`; der Betreiber sieht beide im Bericht |
| Zwei Adapter nutzen denselben Bereich, beide ohne Bibliothek oder einer mit ihr | Zwei Bindungen mit derselben nachgewiesenen `coordinationRef`, beide `ACTIVE` |
| Eine der beiden hat keine oder eine andere `coordinationRef`, oder der Beleg des Betreibers fehlt | `BINDING_OVERLAP` für die spätere |
| Löschlauf eines Mandanten | Entfernt Bindung und Eintrag wie bei jeder anderen; Open PAM beendet vorher eigene Zugriffe |
| Restore auf eine Sicherung von vor der Freigabe der Bindung | Bindung und Eintrag fehlen, auch im Bestand von Open PAM. Es nutzt den Bereich erst nach neuer Freigabe |
| Restore auf eine Sicherung von vor einer Sperre, einer Stilllegung oder der Aufgabe eines Teils | Die Bindung ist wieder `ACTIVE`. Bis zur Freigabe der Restore-Sperre laufen allein Entzüge; vorher prüft Open PAM, ob sie noch gilt |

**Akzeptierte Grenzen:**

- Beendet eine Fachdomäne eine Bindung ohne Klassen, während ein eigener Zielaufruf noch offen ist, erkennt die
  Bibliothek das nicht.
- Beim Wechsel zwischen einer Bindung mit und einer ohne Klassen ist der Bereich kurz frei. Belegt ihn inzwischen ein
  anderer, scheitert die neue Freigabe mit `BINDING_OVERLAP`.
- Zwei Personen eines Mandanten können einen Bereich ohne Nachweis belegen und so eine andere Freigabe oder ein Ziel
  von `iam` aufhalten. Der Betreiber sieht das im Logeintrag und im Bericht der Initialisierung.

## Frage an den Operator

Darf eine Zielbindung ohne Ressourcenklassen, die allein einen Bereich belegt, in die Spezifikation? Empfehlung: ja. Das
Lastenheft bleibt unverändert. Der Preis: Zwei Personen eines Mandanten können damit einen Bereich belegen, ohne dass
ein Connector dafür besteht.

## Verglichene Alternativen

| Alternative | Pro | Contra |
|---|---|---|
| **Zielbindung ohne Klassen** (gewählt) | Vorhandene Vorgänge und vorhandenes Verzeichnis; Überschneidung fällt in jeder Reihenfolge auf | Zwei Felder der Bindung können leer sein |
| Eigene Tabelle der Fachdomäne für Bereiche | Kein Eingriff in die Bibliothek | Tabellen ohne Mandant schließt das Lastenheft für externe Module aus; Bindungen der Bibliothek fehlen darin; das Modul sähe fremde Mandanten |
| Bereiche über einen Connector ohne Operationen anmelden | Keine neue Regel | Ein Attrappen-Connector samt Nachweis, und jede neue Version sperrt die Bindung |
| Keine Prüfung, der Betreiber grenzt ab | Nichts zu tun | Solche Bindungen bleiben ungeprüft und deshalb bei Open PAM gesperrt |

## Konsequenzen

**Positiv:**

- Bindungen ohne BLF-Anteil werden freigebbar.
- Kein Modul liest Daten über Mandanten hinweg.

**Negativ:**

- `connectorId` und `connectorVersion` einer Zielbindung können leer sein; wer sie liest, muss das behandeln.

**Zeitpunkt:** `blf-api` ändert sich nicht. `TargetBinding` in `blf-provisioning-api` ändert sich; das gehört vor deren
ersten Signaturstand.

## Fitness Function

| Prüfung | Make-Target |
|---|---|
| `PRV-CT-180` | `make contract-test` |
| `PRV-CT-180` über Mandanten an PostgreSQL | `make e2e-embedded` |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Eigene Ergänzung: Auch die Beschreibung der Ports in der Sicht (`ARC-223`) nennt die Umsetzung allein für
  Zielbindungen mit Ressourcenklassen.
- Rückverfolgbarkeit: `PRV-CT-180` steht bei beiden Anforderungen des Bezugs.

**SPEC-675 Nr. 3,** Typ: `connectorId: Text?, connectorVersion: Text?`. Nach dem Absatz zu `unguardedClasses`:

> **Bindung ohne Klassen,** außer für `iam`: Sind `classes` und `scope.classes` leer, belegt die Bindung ihre Teile
> für eine Nutzung, die die Fachdomäne ohne die Bibliothek verantwortet. Ist nur eine der beiden Listen leer, ist das
> `SCHEMA_VALIDATION_FAILED`. `connectorId`, `connectorVersion`, `unguardedClasses`, `initialSecretClasses`,
> `unprovenOperations`, `configurationDigest`, `confirmationMaxAge` und `replaces` sind dann leer; eine Angabe des
> Aufrufers zu den letzten drei ist `SCHEMA_VALIDATION_FAILED`. Sie braucht weder eine Umsetzung noch einen Nachweis
> noch eine Zuordnung des Betreibers. b) gilt für sie nicht, auch nicht das Kennzeichen nach einem Restore. Für die
> Überschneidung zählt sie wie eine Bindung mit jeder Klasse; die Ausnahme nach a) für eine nachgewiesene Koordination
> mit derselben `coordinationRef` gilt auch für sie, gegenüber einer Bindung mit und einer ohne Klassen. Ein Bedarf und
> `adopt` zu ihr sind `SCHEMA_VALIDATION_FAILED`, und kein Bestandslauf beginnt. Die Fachdomäne nutzt den Bereich
> allein, solange `binding` sie in `ACTIVE` zeigt. Enthält `extensionHold.reasons` dabei `RESTORE` (SPEC-680), stellt
> sie dort keinen Zugang her und erweitert keinen; einen Entzug darf sie ausführen. Bevor sie die Restore-Sperre
> freigibt, prüft sie, ob die Bindung und jeder ihrer Teile noch gelten, und legt eine nicht mehr geltende still oder
> gibt den Teil mit einer neuen Fassung auf. Sie beendet ihre Zugriffe, bevor sie die Bindung stilllegt oder einen Teil
> aufgibt; die Bibliothek prüft das nicht. In jeder anderen Bindung sind `connectorId` und `connectorVersion` gesetzt.

**SPEC-675 Nr. 3 b),** „Ab dem ersten Schema sind beide Identitätsfelder Pflicht“: anfügen „, außer bei einer Bindung
ohne Klassen“.

**SPEC-675 Nr. 5 a),** „prüft die Bibliothek die eindeutige eingebundene Umsetzung“: davor „außer bei einer Bindung ohne
Klassen (Nr. 3)“. **Nr. 5 b),** nach dem ersten Satz:

> Bei einer Bindung ohne Klassen (Nr. 3) entfallen Umsetzung, technische Grundlage und Nachweise; die übrigen
> Bedingungen gelten.

**SPEC-675 Nr. 5 f),** nach dem Satz zu `BINDING_VIOLATION`: „Eine Bindung ohne Klassen zeigt weder den Befund zur
Umsetzung noch `BINDING_VIOLATION`.“

**SPEC-675 Nr. 7 a),** nach „die nicht `RETIRED` ist“: „und Klassen führt“. Dazu:

> Von einer Bindung ohne Klassen zu einer mit Klassen und umgekehrt führt keine Ablösung: Die Fachdomäne legt die eine
> still und danach die andere vor.

**SPEC-677 Nr. 2 a) 5.,** „je `ACTIVE`-Bindung des Mandanten ohne passende Zuordnung“: davor „mit Klassen“.

**SPEC-679 Nr. 1:** „Für eine Bindung ohne Klassen beginnt kein Lauf (`SCHEMA_VALIDATION_FAILED`).“ **Nr. 3:** Die
Spalten der Umsetzung in `blf_prov_binding` sind leer allein bei einer Bindung ohne Klassen.

Eine neue Kennung entsteht nicht: kein Fehlercode, keine Audit-Aktion, keine Tabelle.

## Fälle

| Fall | Bezug | Inhalt |
|---|---|---|
| `PRV-CT-180` | c), Negative (überlappende Bindungen) | **Bindung ohne Klassen,** zwei Teile, keine Umsetzung eingebunden und keine Zuordnung: Vorlage und Freigabe durch eine zweite Person gelingen, `ACTIVE`, je Teil ein Eintrag, `findings` leer, auch nach einer neuen Initialisierung und nach einem Restore mit Angabe; kein `WARN` zur Zuordnung. Gleiche Person: `FOUR_EYES_VIOLATION`. Danach in einem anderen Mandanten, je eigener Lauf, eine Bindung ohne und eine mit Klassen am selben Teil, dasselbe in umgekehrter Reihenfolge: die spätere `BINDING_OVERLAP`, Antwort und Audit ohne die frühere. Übergebenes Ziel von `iam` am selben Teil: allein dieses `BLOCKED`. Gleiche nachgewiesene `coordinationRef`, je eigener Lauf für zwei Bindungen ohne Klassen und für eine ohne und eine mit Klassen, im selben Mandanten: beide `ACTIVE`. Gleiche `coordinationRef` ohne Beleg des Betreibers und mit Beleg, aber nur an einer der beiden: die spätere `BINDING_OVERLAP`. Neue Fassung ohne den zweiten Teil: Er ist danach frei. Bedarf, `adopt` und Bestandslauf: `SCHEMA_VALIDATION_FAILED`, kein Auftrag. Nur eine der Listen leer, `replaces` zu oder von ihr: `SCHEMA_VALIDATION_FAILED`. Bindung einer anderen Fachdomäne am selben Teil, im selben und in einem anderen Mandanten: `BINDING_OVERLAP`. Stillgelegt und nach dem Löschlauf: frei. Sicherung von vor der Stilllegung, Restore mit Angabe: `binding` zeigt `ACTIVE` und `reasons` `RESTORE`; die Stilllegung gelingt unter der Restore-Sperre, und der Bereich ist danach frei. Ohne Stilllegung ist `reasons` nach der Freigabe der Restore-Sperre leer. Gegenprobe: Bindung mit Klassen ohne Umsetzung wird nicht freigegeben |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Eine Bindung ohne Klassen erhält keinen Eintrag im Verzeichnis | `PRV-CT-180` |
| Zwei Bindungen ohne gemeinsame Klasse gelten als getrennt | `PRV-CT-180` |
| Die Freigabe verlangt auch ohne Klassen eine Umsetzung | `PRV-CT-180` |
| Die Freigabe verlangt auch mit Klassen keine Umsetzung | `PRV-CT-180`, Gegenprobe |
| `checkBindings` sperrt eine Bindung ohne Klassen wegen der Version | `PRV-CT-180` |
| `applyRestore` kennzeichnet eine Bindung ohne Klassen | `PRV-CT-180` |
| Ein Bedarf zu einer Bindung ohne Klassen wird angenommen | `PRV-CT-180` |
| `reasons` nennt `RESTORE` an einer Bindung ohne Klassen nicht | `PRV-CT-180` |
| Eine Bindung einer anderen Fachdomäne zählt bei der Überschneidung nicht | `PRV-CT-180` |
| Die Ausnahme für koordinierte Bindungen gilt ohne Klassen nicht oder allein zwischen zwei ohne Klassen | `PRV-CT-180` |
| Gleiche `coordinationRef` genügt ohne Beleg des Betreibers | `PRV-CT-180` |

## Sicht

`spec/architecture.md`, Absatz zur Zielbindung im Ablauf der Provisionierung: „Eine Zielbindung ohne Ressourcenklassen
belegt allein ihren Umfang; die Bibliothek ruft ihr Ziel nicht auf.“

## Gesucht nach

`BINDING_OVERLAP`, `prov_area`, `eingebundene Umsetzung`, `connectorId`, `connectorVersion`, `confirmationMaxAge`,
`unprovenOperations`, `coordinationRef`, `BINDING_VIOLATION`, `PORT_NOT_CONFIGURED`, `findings`, `reasons`, `RESTORE`,
`RETIRED`. Gelesen:

| Stelle | Ausgang |
|---|---|
| `SPEC-357` Nr. 2 b) | unverändert; eine Zuordnung ist bei einer Bindung ohne Klassen nicht nötig |
| `SPEC-428` Nr. 1 bis 5 | unverändert; der Abgleich der Einträge gilt auch für Bindungen ohne Klassen |
| `SPEC-446` Nr. 2 und 7 | unverändert |
| `SPEC-674` Nr. 4 | unverändert; eine Überschneidung mit einer anderen Fachdomäne sperrt allein `iam` |
| `SPEC-675` Nr. 1, 3, 5 und 7 | Nr. 3, 5 und 7 ergänzt; Nr. 1 verlangt keine Mindestzahl an Klassen; `coordinationRef` in Nr. 3 a), 4 d), 5 a) und 7 a) unverändert |
| `SPEC-677` Nr. 2 a) und Nr. 6 | Nr. 2 a) 5. ergänzt; Nr. 6 unverändert, ohne `confirmationMaxAge` entsteht `CONFIRMATION_DUE` nicht |
| `SPEC-679` Nr. 1 und 3, `SPEC-682` | ergänzt |
| `SPEC-680` | unverändert; die Restore-Sperre gilt je Fachdomäne und Mandant, also auch hier |

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie den Bereich beim Wechsel zwischen einer Bindung mit und einer ohne Klassen nicht frei
  werden lassen darf, oder ein Betreiber meldet eine Belegung, die ein anderes Ziel aufhielt; festgehalten im
  Beobachtungs-Register `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`; gemeinsam mit einer Entscheidung zu Adaptersperren |
| 2026-12-23 | Nach dem Review auf die Zielbindung ohne Klassen begrenzt und umbenannt; Regel nach einem Restore ergänzt |
| 2026-12-23 | `Accepted` durch den Operator |

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

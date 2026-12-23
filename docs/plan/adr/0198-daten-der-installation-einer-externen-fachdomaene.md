# ADR-0198: Daten der Installation bleiben beim Betreiber, Bereiche ohne Bibliothek stehen im Verzeichnis

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i), j),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) bis c),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) — sein Trigger ist eingetreten, die Entscheidung bestätigt,
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0184](0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md),
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3,
Nr. 5 b), f) und Nr. 7 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 und
Nr. 3, [SPEC-120](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[SPEC-202](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 6,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) gibt einem externen Modul Tabellen je Mandant und nennt als
Trigger, dass eines eine Tabelle ohne Mandant braucht. Open PAM meldet diesen Bedarf:

- **Adapterfreigaben und Adaptersperren** gelten für die ganze Installation und sollen vor dem Einbinden der Connectoren
  lesbar sein. Heute übergibt sie der Betreiber beim Start; Sperren aus dem Betrieb stehen zusätzlich in jedem aktiven
  Mandanten. Steht eine Sperre allein in einem Mandanten, der nicht mehr aktiv ist, wirkt sie für die anderen nicht.
- **Zielinstanzen** gelten ebenso für die ganze Installation.
- **Zielbindungen ohne BLF-Anteil,** deren Ziel Open PAM selbst anspricht, sollen über Mandanten hinweg auf
  Überschneidung geprüft werden, auch gegen Bindungen der Bibliothek.

**Das Lastenheft schließt Tabellen ohne Mandant für ein externes Modul heute aus.** Drei Listen sind abschließend:

| Stelle | Wortlaut | Was fehlt |
|---|---|---|
| [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) | „Keinem Mandanten gehören allein …“ | Daten eines externen Moduls |
| [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | „Ausgenommen vom Mandantenkontext … sind: …“ | Ein Aufruf, der sie ohne Mandant schreibt |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | „Ausgenommen sind die Ereignisse der Installation: …“ | Das Audit ihrer Änderung |

Provisionierungsziele „mit ihrer Konfiguration gehören genau einem Mandanten“
([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b)); eine Zielinstanz als
gemeinsamer Datensatz widerspricht dem sogar ausdrücklich. Gedeckt ist dagegen „die Aufzeichnung, welcher Mandant
welchen Verwaltungsbereich eines Ziels belegt und ob er sich mit dem eines anderen überschneidet“.

**Technik oder Zusage:** Die folgende Entscheidung ist Technik und ändert das Lastenheft nicht. Die Alternative B
bräuchte seine Änderung und steht deshalb getrennt.

## Entscheidung

Wir wählen **die Quelle des Betreibers für Freigaben und Sperren und das vorhandene Verzeichnis für Bereiche,** weil
beides den Bedarf deckt, ohne dass ein externes Modul Daten ohne Mandant in der gemeinsamen Datenhaltung führt.

### Teil A: Sperre und Freigabe eines Adapters

1. **Quelle:** Freigaben und Sperren stehen in einer Quelle des Betreibers außerhalb der Datenhaltung der Installation.
   Die Komposition bindet sie über einen Port der Fachdomäne ein, wie die Ablage der Konfiguration des Connectors. Neu
   gegenüber heute: Sie wird nicht nur beim Start übergeben, sondern im Betrieb gelesen.
2. **Kein Lesen vor dem Start nötig:** Die Komposition bindet jeden ausgelieferten Connector ein. Die Initialisierung
   spricht kein Zielsystem an, und Aufträge laufen erst ab `READY`. Der Connector fragt die Quelle zu Beginn jedes
   `read`, `list` und `apply`, vor dem ersten Zugriff auf das Ziel. Nicht freigegeben, gesperrt und nicht lesbar
   wirken gleich: kein Zugriff, keine Zugangsdaten zum Ziel.
3. **Folge am Auftrag:** Der Connector meldet `CONNECTOR_CONFIGURATION_INVALID`. Dafür gilt schon, was gebraucht wird:
   kein verbrauchter Versuch, `RETRYABLE`, nie `QUARANTINED`, keine Sperre der Ressource, keine wiederholte Meldung.
   Nach dem Ende der Sperre laufen die Aufträge von selbst, spätestens nach der Höchstwartezeit.
4. **Auch Entzüge warten.** Eine Adaptersperre sagt, dass diesem Adapter nicht zu trauen ist. Er darf dann weder
   schreiben noch Zugangsdaten verwenden, auch nicht zum Lesen. Ein deshalb wartender Entzug bleibt geschuldet und wird
   gemeldet, eine Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`. Der Betreiber entzieht solange am Ziel. Sollen allein
   Erweiterungen ruhen, ist `holdExtensions` je Bindung der Weg, nicht die Adaptersperre.
5. **Reichweite:** Eine Sperre wirkt für jeden Mandanten und jede Instanz mit dem nächsten Aufruf, auch in einem später
   angelegten oder wieder aktivierten Mandanten. Ein Restore der Datenhaltung setzt sie nicht zurück.
6. **Adapter ohne BLF-Anteil** fragen dieselbe Quelle; das setzt Open PAM um.
7. **Zielinstanzen:** Je Mandant steht das Ziel in der Bindung und der Zugang in der Übergabe des Betreibers. Was für
   alle gilt, etwa bekannte Adressen und Aliasse, hält der Betreiber schon heute als Zuordnung der Komposition bereit.

### Teil B: Zielbindung ohne Ressourcenklassen

1. Eine Fachdomäne außer `iam` legt für einen Bereich, den sie ohne die Bibliothek nutzt, eine **Zielbindung ohne
   Klassen** vor. Sie belegt ihre Teile und hat keine andere Wirkung.
2. Sie braucht keinen Connector und keinen Nachweis. Vorlage, Freigabe durch eine zweite Person, Prüfung auf
   Überschneidung, Sperre, neue Fassung und Stilllegung sind die vorhandenen Vorgänge.
3. Sie steht im selben Verzeichnis wie jede andere. Damit fällt jede Überschneidung auf: mit einer anderen Bindung ohne
   Klassen, mit einer Bindung der Bibliothek und mit einem Ziel von `iam`, in jeder Reihenfolge.
4. Die Fachdomäne nutzt den Bereich nur, solange ihre Bindung `ACTIVE` ist. Die Bibliothek erzwingt das nicht, denn sie
   ruft das Ziel nicht auf.
5. Kein Mandant erfährt, wer den Bereich sonst belegt. Das prüft die Bibliothek und nicht das Modul; das Modul bekommt
   allein `BINDING_OVERLAP`.

### Bestätigt

[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) gilt unverändert: `ModuleWorkspace` kennt nur Tabellen je
Mandant und arbeitet erst ab `READY`.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Sperre im Betrieb, Mandant A aktiv, B gesperrt, C wird danach angelegt | A: ab dem nächsten Aufruf kein Zugriff. B nach der Reaktivierung und C ebenso, ohne dass etwas nachgetragen wird |
| Sperre während eines `apply` mit zwei schreibenden Zielaufrufen | Der zweite geht nicht hinaus. Ist der Ausgang des ersten bekannt, `STOPPED`, sonst `UNKNOWN` |
| Sperre unmittelbar nach dem Fragen | Dieser eine Zielaufruf kann noch hinausgehen und wirken |
| Restore auf eine Sicherung von vor der Sperre | Die Sperre gilt, weil sie nicht in der Datenhaltung steht |
| Entzug nach einem Restore, Adapter nicht gesperrt | Läuft sofort; Teil A ändert daran nichts |
| Quelle nicht lesbar | Wie gesperrt, für jeden Auftrag dieses Connectors |
| Open PAM belegt p1 ohne Klassen, danach gibt ein anderer Mandant eine Bindung mit Klassen in p1 frei | `BINDING_OVERLAP` für die spätere, ohne Hinweis auf die frühere |
| Open PAM belegt p1, danach übergibt der Betreiber ein Ziel von `iam` in p1 | Allein die Bindung von `iam` wird `BLOCKED`; der Betreiber sieht beide im Bericht |
| Open PAM nutzt denselben Bereich mit und ohne Bibliothek | Zwei Bindungen mit derselben nachgewiesenen `coordinationRef` |
| Löschlauf eines Mandanten | Entfernt Bindung und Eintrag wie bei jeder anderen; Open PAM beendet vorher eigene Zugriffe |
| Restore auf eine Sicherung von vor der Freigabe der Bindung | Bindung und Eintrag fehlen, auch im Bestand von Open PAM. Es nutzt den Bereich erst nach neuer Freigabe |

**Akzeptierte Grenzen:**

- Die Sperre eines Adapters steht nicht als eigenes Ereignis im Audit der Installation. Im Audit stehen ihre Folgen je
  Auftrag. Wer sie gesetzt hat, hält die Quelle des Betreibers fest; Open PAM kann sie zusätzlich je Mandant erfassen.
- Teil A schützt nicht vor bösartigem Code im selben Prozess. Welcher Adapter ausgeliefert wird, entscheidet der
  Betreiber vorher.
- Beendet eine Fachdomäne eine Bindung ohne Klassen, während ein eigener Zielaufruf noch offen ist, erkennt die
  Bibliothek das nicht.

## Fragen an den Operator

1. Darf diese ADR angenommen und in die Spezifikation übernommen werden? Das Lastenheft bleibt dabei unverändert.
2. Oder soll das Framework Freigaben und Sperren externer Module selbst speichern (Alternative B)? Das verlangt drei
   Änderungen am Lastenheft. Empfehlung: nein, solange der Betreiber eine im Betrieb lesbare Quelle führen kann.
   **Annahme:** Open PAM kann eine solche Quelle anbinden; bestätigt ist das nicht. Hält sie nicht, bleibt die
   Übergangslösung samt ihrer Lücke, bis B entschieden ist. Teil B gilt unabhängig davon.

## Verglichene Alternativen

| Alternative | Pro | Contra |
|---|---|---|
| **Quelle des Betreibers und Bindung ohne Klassen** (gewählt) | Keine Änderung am Lastenheft, keine neue Tabelle; Sperre wirkt überall und überdauert den Restore | Der Betreiber führt eine im Betrieb lesbare Quelle; kein eigenes Ereignis im Audit der Installation |
| B: Tabellen ohne Mandant für externe Module | Sperre und ihr Audit in einer Transaktion der Installation | Drei Änderungen am Lastenheft; ein Restore setzt Sperren zurück; siehe unten |
| Der Betreiber übergibt weiter nur beim Start | Nichts zu tun | Eine Sperre aus dem Betrieb erreicht andere Mandanten nicht sicher; Bindungen ohne BLF-Anteil bleiben ungeprüft |
| Sperre je Bindung mit `blockBinding` in jedem Mandanten | Vorhandene Operation mit Audit | In einem gesperrten Mandanten nicht aufrufbar; neue Mandanten fehlen; Aufheben je Bindung mit neuer Freigabe |
| Connectoren erst nach dem Lesen der Freigabe einbinden, mit Lesezugriff vor `READY` | Ein nicht freigegebener Adapter wird nicht einmal erzeugt | Wirkt nur beim Start; vor dem Anwenden eines Restores wäre der gelesene Stand unbestätigt |
| Eigene Tabelle von Open PAM für Bereiche | Kein Eingriff in die Bibliothek | Braucht B; Überschneidung mit Bindungen der Bibliothek fällt nicht auf; das Modul sähe fremde Mandanten |
| Bereiche über einen Connector ohne Operationen anmelden | Keine neue Regel | Ein Attrappen-Connector samt Nachweis, und jede neue Version sperrt die Bindung |

### Was Alternative B verlangte

Festgehalten, damit die Frage nach einem Ja des Operators nicht neu beginnt:

| Punkt | Festlegung, die nötig wäre |
|---|---|
| Schreiben | Allein in einer eigenen Transaktion ohne Mandant. Sie erreicht keine Tabelle eines Mandanten, kann also nichts daraus kopieren; über den Arbeitsspeicher des Moduls bleibt es möglich |
| Lesen | Aus jeder Transaktion, ohne Sperre; vor `READY` nicht |
| Inhalt | Kein Mandant, keine Person, kein Freitext, kein Geheimnis; Felder allein aus Kennung, Code, Prüfwert, Zeitpunkt und Zahl. So entfällt der Löschlauf; mit Mandantenbezug wäre `TenantErasureParticipant` Pflicht |
| Berechtigung | Allein der Betreiber, wie beim Notfallentzug für mehrere Mandanten |
| Audit | Neue Aktion in `blf_installation_audit_event`; Kettenkopf der Installation als letzte Sperre |
| Restore | Eine Sperre aus der Zeit nach der Sicherung fehlt danach. Der Betreiber müsste sie bei der Initialisierung erneut nennen, also doch eine Quelle führen |
| Austragen | `IN_USE`, solange Zeilen bestehen |
| Lastenheft | [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b): „… und die Daten, die ein externes Modul nach einer Festlegung des Betreibers für die ganze Installation führt; sie nennen weder einen Mandanten noch eine Person“. [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a): die Übergabe des Betreibers dazu. [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f): „die Änderung dieser Daten“ |

Entscheidend ist die Zeile Restore: B erspart die Quelle des Betreibers nicht.

## Konsequenzen

**Positiv:**

- Die Lücke der Übergangslösung schließt sich, und Bindungen ohne BLF-Anteil werden freigebbar.
- Kein Modul liest Daten über Mandanten hinweg.

**Negativ:**

- Fällt die Quelle aus, ruhen alle Aufträge der Connectoren, die sie fragen, auch Entzüge.
- `connectorId` und `connectorVersion` einer Zielbindung können leer sein; wer sie liest, muss das behandeln.

**Zeitpunkt:** `blf-api` ändert sich nicht. `TargetBinding` in `blf-provisioning-api` ändert sich; das gehört vor deren
ersten Signaturstand.

## Fitness Function

| Prüfung | Make-Target |
|---|---|
| `PRV-CT-180`, `PRV-CT-181`, `PTC-CT-25` | `make contract-test` |
| `PRV-CT-180` über Mandanten an PostgreSQL | `make e2e-embedded` |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

**SPEC-675 Nr. 3,** Typ: `connectorId: Text?, connectorVersion: Text?`. Nach dem Absatz zu `unguardedClasses`:

> **Bindung ohne Klassen,** außer für `iam`: Sind `classes` und `scope.classes` leer, belegt die Bindung ihre Teile
> für eine Nutzung, die die Fachdomäne ohne die Bibliothek verantwortet. Ist nur eine der beiden Listen leer, ist das
> `SCHEMA_VALIDATION_FAILED`. `connectorId`, `connectorVersion`, `configurationDigest`, `confirmationMaxAge` und
> `replaces` sind dann leer; eine Angabe des Aufrufers zu den letzten drei ist `SCHEMA_VALIDATION_FAILED`. Sie braucht
> weder eine Umsetzung noch einen Nachweis noch eine Zuordnung des Betreibers. b) gilt für sie nicht, auch nicht das
> Kennzeichen nach einem Restore. Für die Überschneidung zählt sie wie eine Bindung mit jeder Klasse. Ein Bedarf und
> `adopt` zu ihr sind `SCHEMA_VALIDATION_FAILED`, und kein Bestandslauf beginnt. Die Fachdomäne nutzt den Bereich
> allein, solange `binding` sie in `ACTIVE` zeigt, und beendet ihre Zugriffe, bevor sie die Bindung stilllegt oder
> einen Teil aufgibt; die Bibliothek prüft das nicht. In jeder anderen Bindung sind `connectorId` und
> `connectorVersion` gesetzt.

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

**SPEC-677 Nr. 2 a) 4.,** „wenn der Connector die Konfiguration nicht verwenden kann“: anfügen „oder seine Fachdomäne
ihn gesperrt hat“. **5.,** „je `ACTIVE`-Bindung des Mandanten ohne passende Zuordnung“: davor „mit Klassen“.

**SPEC-678 Nr. 1,** nach der Regel zur Konfiguration:

> **Sperre durch die Fachdomäne,** außer für `iam`: Führt die Fachdomäne für die Installation Freigaben oder Sperren
> ihrer Connectoren, stehen sie in einer Quelle des Betreibers außerhalb der Datenhaltung der Installation, die im
> Betrieb lesbar ist. Der Connector fragt sie zu Beginn jedes `read`, `list` und `apply`, vor jedem Zugriff auf Ziel
> oder Zugangsdaten, und in `apply` erneut vor jedem weiteren schreibenden Zielaufruf, vor `beforeWrite`. Er
> verwendet keine frühere Antwort. Ist er gesperrt oder nicht freigegeben oder ist die Quelle nicht lesbar, greift er
> nicht auf das Ziel zu; das Ergebnis ist das einer nicht verwendbaren Konfiguration. Nach einem gesendeten
> schreibenden Zielaufruf ist es `UNKNOWN`, wenn ein Ausgang unbekannt ist, sonst `STOPPED`. Das gilt für jeden Auftrag,
> auch einen Entzug, und für den Bestandslauf. Die Initialisierung fragt die Quelle nicht.

**SPEC-679 Nr. 1:** „Für eine Bindung ohne Klassen beginnt kein Lauf (`SCHEMA_VALIDATION_FAILED`).“ **Nr. 3:** Die
Spalten der Umsetzung in `blf_prov_binding` sind leer allein bei einer Bindung ohne Klassen.

**SPEC-120,** Bedeutung von `CONNECTOR_CONFIGURATION_INVALID`: ergänzen „oder die Fachdomäne hat den Connector gesperrt
oder nicht freigegeben“.

**SPEC-202 Nr. 6:** ergänzen „die Quelle der Freigaben und Sperren von Connectoren einer Fachdomäne, ihren Schutz gegen
unbefugte Änderung, das Festhalten des Handelnden und dass sie nicht zusammen mit der Datenhaltung zurückgesetzt wird
(SPEC-678 Nr. 1)“.

**SPEC-446 und SPEC-428** ändern sich nicht. Eine neue Kennung entsteht nicht: kein Fehlercode, keine Audit-Aktion,
keine Tabelle.

## Fälle

| Fall | Bezug | Inhalt |
|---|---|---|
| `PRV-CT-180` | c), Negative (überlappende Bindungen) | **Bindung ohne Klassen,** zwei Teile, keine Umsetzung eingebunden und keine Zuordnung: Vorlage und Freigabe durch eine zweite Person gelingen, `ACTIVE`, je Teil ein Eintrag, `findings` leer, auch nach einer neuen Initialisierung und nach einem Restore mit Angabe; kein `WARN` zur Zuordnung. Gleiche Person: `FOUR_EYES_VIOLATION`. Danach in einem anderen Mandanten, je eigener Lauf, eine Bindung ohne und eine mit Klassen am selben Teil, dasselbe in umgekehrter Reihenfolge: die spätere `BINDING_OVERLAP`, Antwort und Audit ohne die frühere. Übergebenes Ziel von `iam` am selben Teil: allein dieses `BLOCKED`. Gleiche nachgewiesene `coordinationRef`: beide `ACTIVE`. Neue Fassung ohne den zweiten Teil: Er ist danach frei. Bedarf, `adopt` und Bestandslauf: `SCHEMA_VALIDATION_FAILED`, kein Auftrag. Nur eine der Listen leer, `replaces` zu oder von ihr: `SCHEMA_VALIDATION_FAILED`. Stillgelegt und nach dem Löschlauf: frei. Gegenprobe: Bindung mit Klassen ohne Umsetzung wird nicht freigegeben |
| `PRV-CT-181` | e), i), j) | **Gesperrter Connector,** Bindungen in A (aktiv) und B (gesperrter Mandant), je ein offener Entzug, in A auch eine Schutzmaßnahme: In A meldet der Connector `CONNECTOR_CONFIGURATION_INVALID`; `RETRYABLE`, `attempts` gleich, über mehr als `PROVISIONING_MAX_READ_RETRIES` Übernahmen nie `QUARANTINED`, keine Sperre der Ressource, `PROTECTIVE_MEASURE_BLOCKED` einmal. B wird wieder aktiv: ebenso, ohne dass dort etwas eingetragen wurde. Restore mit Angabe auf eine Sicherung von vor der Sperre: ebenso. Eine Bindung mit einem anderen Connector läuft. Ende der Sperre: Die Entzüge werden `VERIFIED`, ohne Entscheidung einer Person |
| `PTC-CT-25` | i) | Connector einer Fachdomäne, die Freigaben oder Sperren führt; Journal des Ziels und des Abrufs von Zugangsdaten. Gesperrt, nicht genannt und Quelle nicht lesbar, je bei `read`, `list` und `apply`, auch mit `REMOVE_MEMBER`: `CONNECTOR_CONFIGURATION_INVALID`, beide Journale leer. Sperre zwischen zwei Aufrufen derselben Instanz ohne Neustart: Der zweite greift nicht zu. Sperre nach dem ersten von zwei schreibenden Zielaufrufen eines `apply`: kein zweiter; `STOPPED` bei bekanntem, `UNKNOWN` bei unbekanntem Ausgang. Gegenprobe: freigegeben, der Zugriff läuft |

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
| Der gesperrte Connector zählt einen Versuch oder eine lesende Wiederholung | `PRV-CT-181` |
| Die Sperre steht je Mandant | `PRV-CT-181` (B) |
| Die Sperre steht in der Datenhaltung | `PRV-CT-181` (Restore) |
| Der Connector liest die Quelle nur beim Start | `PTC-CT-25` |
| Eine nicht lesbare Quelle gilt als freigegeben | `PTC-CT-25` |
| Ein Entzug läuft trotz Sperre | `PTC-CT-25` |
| Die Zugangsdaten werden vor der Frage aufgelöst | `PTC-CT-25` |
| Nach dem ersten schreibenden Zielaufruf fragt der Connector nicht erneut | `PTC-CT-25` |

## Sicht

`spec/architecture.md`, Absatz zur Zielbindung im Ablauf der Provisionierung: „Eine Zielbindung ohne Ressourcenklassen
belegt allein ihren Umfang; die Bibliothek ruft ihr Ziel nicht auf.“ Bei den Ports der Bibliothek: „Freigaben und
Sperren seiner Connectoren liest eine Fachdomäne aus einer Quelle des Betreibers.“ Dort liegt eine Vertrauensgrenze: Wer
die Quelle ändert, kann einen gesperrten Adapter freigeben. Er erhält dadurch keine Zielbindung; diese braucht weiter
die Freigabe durch zwei Personen.

## Gesucht nach

`Keinem Mandanten gehören`, `Ereignisse der Installation`, `Ausgenommen vom Mandantenkontext`, `blf_installation_`,
`ModuleWorkspace`, `TenantErasureParticipant`, `InitializationHoldCheck`, `holdExtensions`, `blockBinding`,
`WriteGuard`, `STOPPED`, `CONNECTOR_CONFIGURATION_INVALID`, `PORT_NOT_CONFIGURED`, `BINDING_VIOLATION`, `eingebundene
Umsetzung`, `connectorId`, `BINDING_OVERLAP`, `prov_area`, `findings`, `TENANT_SUSPENDED`. Gelesen:

| Stelle | Ausgang |
|---|---|
| `SPEC-120` | Bedeutung des Codes ergänzt |
| `SPEC-202` Nr. 6 | Pflicht des Betreibers ergänzt |
| `SPEC-222` Nr. 5, `SPEC-386` Nr. 6, `SPEC-440` Nr. 6 | unverändert; keine neue Tabelle, Sperre oder Aktion |
| `SPEC-357` Nr. 2 b) | unverändert; eine Zuordnung ist bei einer Bindung ohne Klassen nicht nötig |
| `SPEC-428` Nr. 1 bis 5 | unverändert; der Abgleich der Einträge gilt auch für Bindungen ohne Klassen, Zielsysteme spricht die Initialisierung nicht an |
| `SPEC-446` Nr. 2 und 7 | unverändert, bestätigt |
| `SPEC-674` Nr. 3 und 4 | unverändert; eine Überschneidung mit einer anderen Fachdomäne sperrt allein `iam` |
| `SPEC-675` Nr. 1, 3, 5 und 7 | Nr. 3, 5 und 7 ergänzt; Nr. 1 verlangt keine Mindestzahl an Klassen |
| `SPEC-677` Nr. 2, 4 und 6 | Nr. 2 a) ergänzt; `STOPPED` ohne `STOP` und das Zurückhalten je Bindung unverändert |
| `SPEC-678` Nr. 1 und 2 | Nr. 1 ergänzt |
| `SPEC-679` Nr. 1 und 3, `SPEC-681`, `SPEC-682` | Nr. 1 und 3 und die Fälle ergänzt; `SPEC-681` nennt den Code schon |

## Trigger für Re-Evaluierung

- Ein externes Modul oder ein Betreiber meldet, dass er Freigaben und Sperren nicht in einer im Betrieb lesbaren Quelle
  führen kann, oder verlangt sie im Audit der Installation; festgehalten im Beobachtungs-Register
  `docs/plan/planning/observations/`. Dann ist Alternative B mit der Änderung des Lastenhefts vorzulegen.
- Das Lastenheft nimmt Daten externer Module in die Liste der Daten ohne Mandant auf.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`; das Review gemeinsam mit dem Entwurf der Spezifikation steht aus |

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

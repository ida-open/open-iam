# Review-Report: ADR-0199, Zulassung eines Connectors durch die Fachdomäne — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) in `922d6122f` und
`19d45a40c` auf dem Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft in `3ce88211f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j);
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), b);
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), f)
- SPEC-674 Nr. 1 bis 3; SPEC-677 Nr. 1, 2, 8 und 9; SPEC-678 Nr. 1 und 2; SPEC-679 Nr. 1 bis 4; SPEC-486; SPEC-546;
  SPEC-682
- [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md) in `695597fb1`, Entwurf der Spezifikation;
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) und
  [ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md);
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) und
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) allein nach Fundstellen
- Bericht zum früheren Teil A in `8cddc8709`, F-2 bis F-4
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Die Wartezeit auf `admit` begrenzt allein die Umsetzung, ohne Zahl und ohne Fall. Ablauf: Die Quelle nimmt Verbindungen an und antwortet nicht. Setzt die Umsetzung keine Grenze, kehrt `admit` nie zurück. Es entsteht kein `UNAVAILABLE`, die Frist greift nicht, und der Entzug steht ohne Meldung. Weil der Arbeitslauf jede Umsetzung fragt und dieselbe Arbeit die Aufträge aller Fachdomänen außer `iam` bearbeitet, kann eine hängende Quelle auch fremde Fachdomänen aufhalten | SPEC-486; Zusage ohne Prüfform | Entwurf zu SPEC-674 Nr. 3 g) | ja, am Text | Fremder Aufruf ohne Zeitgrenze |
| F-2 | MEDIUM, blockiert | Ein Auftrag, der wegen des Ausfalls nichts schreiben darf, holt trotzdem Klartext. SPEC-677 Nr. 8 e) lässt `prepareComplete` nur bei `HELD`, `unguardedClasses` und `unprovenOperations` aus. Ablauf: Ausfall innerhalb der Frist, Erweiterung einer Fachdomäne mit `AttemptValues`: Alle 300 s wird jeder Wert aufgelöst und die Auflösung auditiert, obwohl feststeht, dass kein Schreibaufruf folgt. Derselbe Befund bestand an [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) | SPEC-677 Nr. 8 e) | Entwurf zu SPEC-677 Nr. 2 a) 6. (3); „Gesucht nach“ | ja, am Text | Zurückhaltegrund fehlt in SPEC-677 Nr. 8 e) |
| F-3 | MEDIUM, blockiert | Frage 2 beschreibt die Folge zu harmlos: „lesen und entziehen“. Der Adapter erhält in der Frist seine Zugangsdaten. Die BLF kann bestimmen, was sie ihm aufträgt, nicht, was sein Code damit tut. Gerade der Verdacht gegen den Code ist der Anlass einer Sperre. Außerdem fehlt, dass nach einem Neustart im Ausfall auch mit Frist kein Entzug läuft, und was bei „nein“ entfällt | Akzeptierte Grenzen, erster Punkt; Entscheidung Nr. 5 | Fragen an den Operator, Nr. 2 | ja, am Text | Frage unvollständig |
| F-4 | LOW | „Letzte Antwort“ ist bei gleichzeitigen Fragen mehrdeutig. Trifft ein früher gefragtes `ADMITTED` nach einem später gefragten `DENIED` ein, ersetzt es die Sperre im Stand; fällt die Quelle dann aus, laufen Entzüge weiter | SPEC-677 | Entwurf zu Nr. 2 a) 6. (1) | ja, am Text | Reihenfolge gleichzeitiger Antworten |
| F-5 | LOW | „Eine zuletzt gelesene Sperre bleibt ohne Frist wirksam“ gilt je Instanz, nicht für die Installation. Wird die Quelle kurz nach dem Setzen unlesbar, kann eine Instanz die Sperre kennen und eine andere bis zum Ende der Frist weiter entziehen. Folge außerdem: Übernehmen beide abwechselnd denselben Auftrag, wechselt der Grund jedes Mal, und jede Übernahme erzeugt Audit-Ereignis und Meldung | Entscheidung Nr. 5; SPEC-677 Nr. 2 a) 6. (4) | Akzeptierte Grenzen | ja, am Text | Stand je Instanz |
| F-6 | LOW | Wann `lockId` am Auftrag wieder leer wird, steht nirgends. Ein später `VERIFIED` gewordener Auftrag könnte sie behalten | SPEC-674 Nr. 3 | Entwurf | ja, am Text | Feld ohne Ende |
| F-7 | LOW | Ob die beigelegte Beschreibung zu `descriptor()` passt, zeigt sich erst im Betrieb, und dann stehen alle Aufträge dieses Adapters, auch Entzüge. Kein Vertragsfall des Connectors prüft es vor der Auslieferung | SPEC-682 Nr. 2 | Fälle | ja, am Text | Prüfung erst im Betrieb |

## Wortlaut

**W-1 (F-1).** SPEC-674 Nr. 3 g), statt „begrenzt die Wartezeit auf sie und ruft“:

> und ruft

und nach dem Satz zu `UNAVAILABLE`:

> Die Bibliothek wartet je Frage höchstens `ADMISSION_TIMEOUT`; danach gilt `UNAVAILABLE`, und eine spätere Antwort
> bleibt ohne Wirkung. Solange die Umsetzung eine so abgelaufene Frage nicht beendet hat, stellt die Instanz dieser
> Umsetzung keine weitere; jede gilt sofort als `UNAVAILABLE`.

Neuer Wert neben `HOLD_TRIGGER_KEY_TIMEOUT` (SPEC-546): `ADMISSION_TIMEOUT`, 5 s, fest, Kennung bei der Übernahme.
`PRV-CT-182`: „`admit` kehrt nicht zurück: nach 5 s wie `UNAVAILABLE`; der Auftrag einer zweiten Fachdomäne läuft; die
späte Antwort `ADMITTED` ändert den Stand nicht.“ Mutationen: „`admit` ohne Zeitgrenze“, „späte Antwort zählt“.

**W-2 (F-2).** SPEC-677 Nr. 8 e), nach dem Satz zu `CAPABILITY_MISSING`:

> Darf er sie nach Nr. 2 a) 6. (3) nicht senden, geht er nach den Entzügen mit dessen Folge nach `RETRYABLE`, ebenso
> ohne `prepareComplete`, außer ein Aufruf des Auftrags in `calls` ist noch zu klären.

Im Satz danach „Beides geschieht“ zu „Das geschieht je“. `Schärft:` nennt zusätzlich SPEC-677 Nr. 8 e). `PRV-CT-182`:
„Fachdomäne mit `AttemptValues`, Erweiterung im Ausfall: kein `prepareComplete`.“ Mutation: „Ein durch den Ausfall
zurückgehaltener Auftrag löst Werte auf“.

**W-3 (F-3).** Frage 2, ab „Folge mit Frist“:

> Folge mit Frist: Ein inzwischen gesperrter Adapter erhält bis zu ihrem Ende weiter Zugangsdaten. Die BLF beauftragt
> ihn nur mit Lesen und Entziehen; ist sein Code bösartig, kann sie anderes nicht verhindern. Startet eine Instanz im
> Ausfall neu, entzieht auch sie nichts, bis die Quelle antwortet. Folge ohne Frist: Mit dem Ausfall ruhen sofort auch
> alle Entzüge dieser Fachdomäne. Bei „nein“ entfallen `outageLimit` und die Zeile „innerhalb der Frist“; alles andere
> bleibt. Empfehlung: ja. Der Höchstwert ist abgewogen, nicht gemessen.

**W-4 (F-4).** SPEC-677 Nr. 2 a) 6. (1), statt „die letzte Antwort außer `UNAVAILABLE`“:

> die Antwort auf die zuletzt begonnene Frage, die nicht mit `UNAVAILABLE` endete,

**W-5 (F-5).** Akzeptierte Grenzen, statt „Fristen laufen je Instanz …“:

> - Stand und Frist gelten je Instanz. Hat allein eine andere die Sperre noch gelesen, bevor die Quelle ausfiel, kann
>   diese bis zum Ende ihrer Frist weiter entziehen. Weil jede Instanz mindestens etwa jede Minute fragt, betrifft das
>   allein eine Sperre unmittelbar vor dem Ausfall.

SPEC-677 Nr. 2 a) 6. (4), nach dem Satz zur wiederholten Meldung:

> Dasselbe gilt, wenn der Grund `ADMISSION_UNAVAILABLE` wäre und der Auftrag schon `CONNECTOR_NOT_ADMITTED` trägt; Grund
> und `lockId` bleiben dann stehen.

**W-6 (F-6).** SPEC-674 Nr. 3, zum neuen Feld:

> `lockId` ist gesetzt, solange `reasonCode` `CONNECTOR_NOT_ADMITTED` ist und die Antwort eine Kennung nannte, sonst
> leer.

**W-7 (F-7).** `PTC-CT-06`, ergänzt: „liegt dem Artefakt eine Beschreibung bei (SPEC-678 Nr. 1), gleicht sie
`descriptor()` in allen Angaben“.

## Antworten

**1. Abwägung.** Richtig, und die Verluste stehen offen da. Ausschlaggebend ist die Richtung: Allein die Bibliothek
kennt sie, und ohne sie gibt es kein befristetes Entziehen. Nichts ist für den Bedarf zu viel. `DeferredConnector` folgt
aus dem Wunsch, vor der Freigabe keinen Code des Adapters auszuführen; ohne ihn liefen Konstruktor und `descriptor()`
schon beim Start. Die Frist ist der einzige verzichtbare Teil und deshalb zu Recht eine eigene Frage. Open PAM behält
den vorgeschalteten Connector als zulässigen Weg bis zur Umsetzung.

**2. Code und Zugangsdaten vor der Zulassung.** Hält. Versionssperre, Vorlage, Freigabe und Nachweise lesen Daten der
Komposition. Erzeugt wird erst nach `ADMITTED` und vor der ersten Session. Die Frage liegt vor der Bildung der Session,
Zugangsdaten werden je Versuch danach aufgelöst. Das Laden der Klassen durch eine andere Stelle ist als Grenze genannt.

**3. Sperre.** Der Entzug bleibt geschuldet, wird einmal gemeldet und läuft von selbst weiter, spätestens nach 300 s.
Ein unbekannter Ausgang behält die Schreibsperre und wird nach dem Ende gelesen. Eine Ausnahme ist richtig als Ausfall
behandelt, eine hängende Antwort nicht (F-1). Die Frage liegt außerhalb jeder Transaktion und vor der, die den Aufruf
festhält; verliert der Worker währenddessen die Lease, weist diese ihn ab.

**4. Frist.** Neustart ohne Stand heißt kein Aufruf; das ist die sichere Seite. Ein Restore berührt weder Quelle noch
Stand. Gemischter Auftrag, Übernahme und öffnendes Löschen sind richtig eingeordnet. `read` für jeden Auftrag und `list`
sind vertretbar, weil der Adapter für Entzüge ohnehin eine Session erhält. Offen waren die Reihenfolge der Antworten
(F-4) und der Stand je Instanz (F-5).

**5. `lockId`.** Eine UUID ist eine Kennung im Sinn von
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e). Dieselbe Kennung steht im Audit
mehrerer Mandanten; sie nennt weder Mandant noch Person. Das Ereignis gehört je Auftrag genau einem Mandanten, f) bleibt
unberührt. Für das Löschen ist sie wie `code` und `reasonCode` keine Angabe zum Quellobjekt.

**6. Zusammenspiel.**

| Nachbar | Ergebnis |
|---|---|
| [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md) | Kein Widerspruch. Beide ergänzen `ProvisioningOrder` und `blf_prov_order` an verschiedenen Stellen. Eine Sperre in `beforeWrite` ist `STOP` und damit nie „belegtes Ziel“. Endet eine Übernahme mit der Sperre, wird `waitingSince` leer; danach beginnt das Warten neu |
| [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) | Unabhängig. Die Zulassung steht vor der Prüfung der Operationen; Nr. 8 e) ist an beiden Stellen betroffen (F-2) |
| [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md), [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) | An den Fundstellen kein Widerspruch; „gleich welcher Vorgang ihn verlangt“ erfasst jedes Lesen |
| [ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md) | Ohne Klassen kein Connector und keine Frage |

**7. Fälle und Fragen.** Die Kennungen `PRV-CT-181` bis `-183` und `THR-516` sind frei. Die Fälle fahren Frist, Stand
und Folge in der Bibliothek; der frühere Befund zum Testdouble ist damit erledigt, ebenso die beiden anderen. Mit W-1
und W-2 kommen drei Mutationen hinzu. Frage 1 ist richtig und vollständig. Beide Fragen sind mit W-3 einzeln
entscheidbar. `iam` bleibt unverändert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel im Entwurf der Spezifikation | geprüft, ohne Befund |
| Accepted-ADRs | keine wird geändert |
| Lastenheft | geprüft, keine Änderung nötig |
| Alternativen | sieben neben der gewählten, mit tragfähigen Gründen |
| Schreiben trotz bekannter Sperre in derselben Instanz | kein Ablauf gefunden, außer dem genannten Aufruf unmittelbar nach der Frage |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 0 |

## Verdikt

**Vorlagereif: nein, noch nicht.** Die Entscheidung ist richtig. Mit W-1 bis W-3 im Wortlaut ist sie vorlagereif, ohne
weitere Nachschau; W-4 bis W-7 gehören in denselben Schritt.

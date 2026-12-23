# Review-Report: ADR-0181 (Erweiterungen schon bei der Initialisierung zurückhalten) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation und die Nachbar-ADRs.

**Gegenstand:** [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) in `492d433aa` auf dem Zweig
`plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j), l) und
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
- SPEC-386 Nr. 6, SPEC-428, SPEC-441 Nr. 2, SPEC-674 Nr. 3 und 4, SPEC-675 Nr. 3, SPEC-677 Nr. 2 und 6, SPEC-679 Nr. 2,
  SPEC-680
- [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md), Entwürfe von
  [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) und
  [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md)

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## A. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Hier blockiert keiner; der Verfasser kann sie mitnehmen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Schreibsperre liegt auf dem Datensatz, während Code der Fachdomäne läuft. Ablauf: Eine Instanz schreibt, eine zweite startet, ihr `causeFor` hängt oder braucht lange. Jeder Schreibaufruf der ersten Instanz an dieser Bindung liest denselben Datensatz mit `FOR SHARE`, auch der eines Entzugs, und wartet. Ein Fehler der Fachdomäne hält so doch Entzüge an, und zwar in einer gesunden Instanz. Entscheidung Nr. 4 will genau das vermeiden. Der Schaden bleibt auf diese Bindung begrenzt. | SPEC-677 Nr. 6 b); [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · „sperrt sie … zuerst den Datensatz zum Schreiben und fragt danach“ | ja, `PRV-CT-119` erweitert | Fremder Code unter Schreibsperre |
| F-2 | MEDIUM | „Zuerst den Datensatz“ widerspricht wörtlich der Sperrreihenfolge: Jede ändernde Transaktion eines Mandanten sperrt als erste Anweisung den Rechtezähler geteilt, dann den Mandantensatz. Ablauf bei wörtlichem Bau: Die Initialisierung hält den Datensatz und fordert für das Audit den Rechtezähler. `releaseExtensions` hält den Rechtezähler geteilt und wartet auf den Datensatz, eine wartende Erhöhung hat Vorrang vor der Initialisierung. Das ist ein Deadlock. Er endet als `CONFLICT` und wird wiederholt, ist aber vermeidbar. | SPEC-386 Nr. 6 | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · Entwurf zu SPEC-677 Nr. 6 f) | ja | Sperrreihenfolge |
| F-3 | MEDIUM | „Ein Fehler der Datenhaltung … beendet sie“ schließt nach dem Wortlaut auch `CONFLICT` ein. Den gibt es im Normalfall, wenn zwei Instanzen zugleich starten. Gemeint ist die Wiederholung nach SPEC-441 Nr. 2 e). Offen ist auch, was gilt, wenn `causeFor` einen `CONFLICT` abfängt und normal zurückkehrt. | SPEC-441 Nr. 2 a) und e) | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · Entwurf zu SPEC-677 Nr. 6 f) | ja, `PRV-CT-119` erweitert | Fehlerarten nicht getrennt |
| F-4 | MEDIUM | Der Bericht nennt die Ursache nicht, und ein Logeintrag entsteht nur, wenn die Abfrage scheitert. Nennt die Fachdomäne richtig einen Restore, erfährt der Betreiber, der die Angabe vergessen hat, beim Start nichts davon. | SPEC-428 Nr. 1 | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · Konsequenzen, „Sichtbar ist sie im Audit und in der Lesesicht“ | ja, `PRV-CT-118` erweitert | Meldung erreicht den Falschen |
| F-5 | MEDIUM | Dem empfohlenen Zähler fehlen zwei Bedingungen. (a) Der äußere Wert darf nie kleiner werden: Schreibt die zurückgesetzte Installation nach der ersten Änderung 91 über 100, sind beide Werte gleich, und der nächste Start erkennt nichts mehr. (b) Fehlt der äußere Wert, etwa weil sein Ort nicht erreichbar ist, muss die Fachdomäne eine Ursache nennen und nicht leer antworten. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · „Woran die Fachdomäne einen Restore erkennt“ | nein, Dokumentation | Empfohlener Weg lückenhaft |
| F-6 | MEDIUM | Eine Instanz, deren Komposition den Vertrag nicht bindet, fragt nicht. Startet sie nach dem Restore als erste, schreibt sie Erweiterungen, bis eine andere die Ursache setzt. Der Entwurf nennt diese Grenze nicht und sagt nur „Jede fragt selbst“. | SPEC-428 Nr. 6 und Nr. 8, SPEC-675 Nr. 3 c) | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · „Mehrere Instanzen nach einem Restore“ | nein, Grenze | Grenze der Zusage nicht genannt |
| F-7 | LOW | Kleinere Ergänzungen: Folge des alten Konfigurationswerts, Fehler einer neuen Fassung bei laufenden Instanzen, zwei Umsetzungen je Fachdomäne, Handgriff des Betreibers. Siehe Abschnitt B. | SPEC-674 Nr. 3 | [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md) · Durchdacht, Konsequenzen | nein | Unvollständige Folgestellen |

## B. Wortlaut zu den Befunden

**F-1, F-2 und F-3,** SPEC-677 Nr. 6 f), statt „Je Bindung sperrt sie … fragt danach“:

> Je Bindung sperrt sie in einer eigenen Transaktion nach dem Rechtezähler und dem Mandantensatz (SPEC-386 Nr. 6) den
> Datensatz geteilt und fragt danach. Nennt die Fachdomäne eine Ursache, die nicht gesetzt ist, nimmt sie die
> Schreibsperre und fügt die Ursache hinzu. `causeFor` liest ohne Sperre.

Die geteilte Sperre genügt für die Reihenfolge: `releaseExtensions` wartet auf das Ende der Abfrage, oder die Abfrage
wartet auf das Beenden und liest danach den angeglichenen Zähler. Laufende Worker warten nicht auf `causeFor`. Wollen
zwei startende Instanzen zugleich setzen, ist eine `CONFLICT`; ihre Wiederholung findet die Ursache schon vor.

Statt „Ein Fehler der Datenhaltung ist davon ausgenommen und beendet sie nach SPEC-428 Nr. 4“:

> Ein `CONFLICT` ist kein solcher Fehler; die Bibliothek beginnt die Transaktion samt Abfrage neu (SPEC-441 Nr. 2 e)),
> auch wenn `causeFor` ihn abgefangen hat. `UNAVAILABLE`, `OUTCOME_UNKNOWN` und erschöpfte Wiederholungen beenden die
> Initialisierung nach SPEC-428 Nr. 4.

`PRV-CT-119` zusätzlich: „Während `causeFor` der startenden Instanz angehalten ist, wird ein `REMOVE_MEMBER` der
laufenden an derselben Bindung `VERIFIED`. Ein einmaliger `CONFLICT` in `causeFor`: neue Abfrage, `READY`, keine Ursache
`INITIALIZATION_CHECK_FAILED`.“ Rote Mutationen: „Schreibsperre schon vor der Abfrage“ und „`CONFLICT` gilt als
gescheiterte Abfrage“. Die Mutation „erst gefragt, dann gesperrt“ bleibt.

**F-4,** SPEC-677 Nr. 6 f), nach dem Satz zum Hinzufügen der Ursache:

> Für eine neu gesetzte Ursache schreibt sie einen Logeintrag der Stufe `WARN` mit `tenant_id`, Fachdomäne, `bindingId`
> und dem Code.

`PRV-CT-118` prüft ihn, `PRV-CT-119` sein Ausbleiben bei schon gesetzter Ursache.

**F-5,** nach „schreibt ihn nach dem Commit auch an einen Ort außerhalb der Datenhaltung“:

> Außen wird der Wert nur erhöht, nie verkleinert. Kann die Komposition ihn nicht lesen, nennt die Fachdomäne eine
> Ursache. Beim Angleichen setzt sie den eigenen Zähler mindestens auf den äußeren Wert.

**F-6,** im Punkt „Mehrere Instanzen nach einem Restore“, am Ende:

> Das setzt voraus, dass jede Instanz den Vertrag bindet. Eine mit älterer Komposition fragt nicht und kann erweitern,
> bis eine andere die Ursache gesetzt hat. Nach einem Restore startet der Betreiber deshalb keine ältere Komposition;
> die Betriebsdokumentation nennt es.

**F-7:**

- „Durchdacht“, Konfigurationswert: Statt „ein Entzug kann mit dem alten Wert laufen“ die Folge nennen: „ein Entzug kann
  das Objekt unter dem alten Wert nicht finden und als erfüllt gelten, obwohl der Zugang besteht. Davor schützt allein
  `RestoreNotice`.“
- Konsequenzen: „Scheitert die Abfrage einer neuen Fassung beim Start, hält das die Erweiterungen auch der laufenden
  Instanzen an, bis eine berechtigte Person die Sperre beendet; ein gelungener späterer Start beendet sie nicht.“
- SPEC-674 Nr. 3 e): „Eine zweite Umsetzung für dieselbe Fachdomäne ist `PORT_NOT_CONFIGURED` mit
  `InitializationHoldCheck`.“
- `docs/user/betrieb-restore.md`: Meldet das Log eine solche Ursache nach einer vergessenen Angabe, entscheidet der
  Betreiber vor dem Beenden der Sperre, ob er mit `RestoreNotice` neu initialisiert.

## C. Antworten auf die gestellten Fragen

1. **[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j):** Die Herleitung trägt,
   der getrennte Satz ist nicht nötig. j) schließt „die Sperre“ aus, also die der Bibliothek nach j), und das Kriterium
   sagt „nach j)“. e) verlangt vor jedem Schreibaufruf eine gültige fachliche Freigabe, i) gibt sie der Fachdomäne.
   Dieselbe Lesart trägt schon [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md). Das
   Kriterium zur Restore-Angabe in
   [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
   betrifft das Zurückhalten für `iam` und bleibt erfüllt. Die Frage an den Operator ist richtig gestellt.
2. **Sperren:** Erst sperren, dann fragen ist nötig, sonst setzt ein wartender Start die beendete Sperre erneut. Es
   genügt eine geteilte Sperre (F-1), und sie steht nach Rechtezähler und Mandantensatz (F-2). Eine weitere Schleife
   entsteht nicht, weil `causeFor` nach dem Entwurf des Arbeitsbereichs ohne Sperre liest.
3. **Mehrere Instanzen:** Eine Instanz mit alter Komposition kann erweitern, bevor die Ursache gesetzt ist (F-6). Eine
   ohne das Modul der Fachdomäne kann es nicht, ihr fehlt deren `ReleaseCheck`. Die leere Antwort ändert auch nach
   `releaseExtensions` nichts. Eine erneut genannte, noch gesetzte Ursache lässt Zeitpunkt und `version` stehen; nach
   dem Beenden ohne Angleichen setzt sie der nächste Start neu. Beides ist richtig.
4. **Bericht:** Es genügt, wenn ein Logeintrag hinzukommt (F-4). `BindingFinding` müsste sonst eine `ACTIVE`-Bindung
   ohne `ErrorCode` führen.
5. **Nachbarn:** [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md) ist ergänzt, nichts davon
   abgelöst. Den Schutz aus F-8 im Bericht zu
   [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) gibt es ohne Angabe weiter nicht; das
   ist als Grenze genannt, die Folge aber zu mild (F-7). Nach
   [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) darf `records` die Transaktion der Verträge aus
   SPEC-674 Nr. 3 nehmen, also auch diese. `iam` wird nie gefragt und bleibt unverändert.
6. **Fälle:** `PRV-CT-118` und `PRV-CT-119` decken jeden Ablauf der Tabelle, das geänderte `PRV-CT-10` bleibt dem
   Lastenheft treu. Jede Mutation wird in dem genannten Fall rot. Zu ergänzen sind die Teilfälle aus F-1, F-3 und F-4.

## D. Negativbefunde

- Gesucht nach einem Entzug, den die Ursache selbst anhält: keiner. Allein das Warten während der Abfrage (F-1).
- Gesucht nach einer Lücke zwischen Abfrage und Arbeitsbeginn derselben Instanz: keine. `checkBindings` liegt nach der
  Restore-Sperre und vor `startWorkers`.
- Gesucht nach einer Freigabe, die ein weiterer Start stört: keine, die Version bleibt gleich.
- Gesucht nach einem Verstoß gegen die Decken-Regel und nach einer Zusage ohne Prüfform: keiner.

## E. Summary

| HIGH | MEDIUM | LOW | blockiert |
|---|---|---|---|
| 0 | 6 | 1 | 0 |

## Verdikt

**Vorlagereif, ja.** Der gewählte Weg trägt, und ein Satz im Lastenheft ist nicht nötig. F-1 bis F-4 ändern den Text der
Spezifikation und gehören deshalb vor der Übernahme hinein, am besten schon vor der Vorlage. Mit dem Wortlaut aus
Abschnitt B ist kein weiteres Gegenlesen nötig.

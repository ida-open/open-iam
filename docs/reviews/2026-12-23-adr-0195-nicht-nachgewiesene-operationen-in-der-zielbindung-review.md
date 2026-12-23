# Review-Report: ADR-0195, Operationen ohne Nachweis in der Zielbindung — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) in `59805e897` auf
dem Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), h), i) und „Negative
  (Capability)“
- SPEC-428 Nr. 1; SPEC-674 Nr. 4; SPEC-675 Nr. 1, 3, 5 und 7; SPEC-676 Nr. 3; SPEC-677 Nr. 1, 2, 5, 7 und 8; SPEC-678
  Nr. 1 und 2; SPEC-681; SPEC-682 Nr. 1 (`PRV-CT-105`, `-141`, `-160`)
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Eine Freigabe kann laufende Vorgänge anhalten. Ablauf: Die Fachdomäne legt eine neue Konfiguration vor, bevor deren Nachweise eingespielt sind; das ist zulässig, denn sie müssen erst vor der Freigabe vorliegen (SPEC-675 Nr. 3 c)). Die Liste nennt dann **jede** freigegebene Operation. Die Nachweise kommen, die zweite Person gibt frei, und die Freigabe gelingt. Ab da laufen allein noch Entzüge, obwohl alles nachgewiesen ist und unter der bisherigen Fassung lief. Ohne diese ADR läuft in diesem Ablauf alles, was nicht an `unguardedClasses` hängt | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | Entscheidung Nr. 2 und 4; Entwurf zu SPEC-675 Nr. 5 b) | ja, am Text | veraltete Liste freigegeben |
| F-2 | MEDIUM, blockiert | „Ein Entzug läuft, sobald sein Nachweis vorliegt“ und in der Frage „ein Entzug läuft sofort“ stimmen nicht. Sein Auftrag steht nach SPEC-677 Nr. 2 e) in `QUARANTINED`; heraus führt allein eine Entscheidung nach Nr. 5. Kommt der Nachweis, wartet der Entzug weiter, während alle glauben, er laufe. `PRV-CT-167` lässt offen, ob vorher `RESUME` nötig ist | SPEC-677 Nr. 2 e) und Nr. 5 | Entscheidung Nr. 4; Frage; `PRV-CT-167` | ja, am Text | Entzug wartet unbemerkt |
| F-3 | MEDIUM, blockiert | „Alles andere läuft“ stimmt nicht, wenn der Entzug die genannte Operation ist. Nach SPEC-677 Nr. 1 beginnt an einer Ressource kein erweiternder oder neutraler Auftrag, solange der einschränkende offen ist. Ablauf: `REMOVE_MEMBER` ist genannt, a soll gehen, b kommen: Auch `ADD_MEMBER` läuft nicht, obwohl es nachgewiesen ist und nicht in der Liste steht | SPEC-677 Nr. 1 | Entscheidung Nr. 2; Frage | ja, am Text | Frage unvollständig |
| F-4 | MEDIUM, blockiert | Drei Regeln kennen allein `unguardedClasses` als Grund der Abweisung. (a) SPEC-677 Nr. 7 a): Die Änderung eines geheimen Listenfelds kann einen Eintrag entziehen; ihre Abweisung wird deshalb als `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Steht `UPDATE` in der neuen Liste, unterbleibt die Meldung, und der Entzug bleibt still liegen. (b) Nr. 2 e): Beim gemischten Auftrag ist nicht gesagt, dass die einschränkenden Operationen zuerst laufen; „die erste Abweisung beendet den Versuch“. (c) Nr. 8 e): Der Klartext wird für eine Operation geholt, die feststehend nicht läuft | SPEC-677 Nr. 2 e), 7 a), 8 e) | Entwurf zu SPEC-677 | ja, am Text | Entzug wartet unbemerkt (wie F-2) |
| F-5 | MEDIUM, blockiert | Bei der Übernahme entsteht doch eine Falle. `adopt` antwortet nur dann sofort mit `CAPABILITY_MISSING`, wenn die stabile Kennung nicht nachgewiesen ist oder die Klasse in `unguardedClasses` steht. Ablauf: Freigegebene Übernahme mit einem zu entfernenden und einem hinzuzufügenden Mitglied, `ADD_MEMBER` genannt: `REMOVE_MEMBER` wird gesendet, dann endet der Auftrag in `QUARANTINED`. Das fremde Konto ist verändert, aber nicht übernommen. Für `unguardedClasses` ist genau das ausgeschlossen | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h); SPEC-677 Nr. 2 e) | „Nicht in der Liste“; Entwurf zu SPEC-677 Nr. 2 e) | ja, am Text | Teilwirkung an fremdem Objekt |

**Klasse „Entzug wartet unbemerkt“.** F-2 und F-4 gehören dazu. Vollständig durchgegangen:

| Lage | Entzug |
|---|---|
| Nachweis fehlt bei der Freigabe | genannt; Auftrag `QUARANTINED`, Schutzmaßnahme nach SPEC-676 Nr. 3 gemeldet |
| Nachweis kommt hinzu | mit W-2 durch `RESUME`, ohne neue Freigabe |
| Nachweis entfällt | `findings` und Bericht zeigen es, Auftrag `QUARANTINED` |
| Entzug in einer Änderung, die als erweiternd gilt | mit W-4 gemeldet |
| gemischter Auftrag | mit W-4 zuerst gesendet |
| Nachweis für die ganze Konfiguration fehlt | wie bisher `RETRYABLE`, läuft von selbst wieder an |

## Wortlaut

**W-1 (F-1).** SPEC-675 Nr. 5 b), der ganze neue Absatz lautet:

> Außer für `iam` ist die Freigabe auch `CAPABILITY_MISSING`, wenn `unprovenOperations` nicht mehr stimmt: Eine
> Operation mit `released` ist nicht nachgewiesen und nicht genannt, oder eine genannte ist inzwischen nachgewiesen. Sie
> verlangt dann eine neue Vorlage; eine geltende Fassung läuft weiter. Eine genannte Operation ohne Nachweis hindert die
> Freigabe nicht.

Entscheidung Nr. 3 lautet:

> **Die Liste stimmt bei der Freigabe nicht mehr,** weil ein Nachweis entfallen oder hinzugekommen ist: Die Freigabe
> wird abgewiesen, und es braucht eine neue Vorlage. Niemand gibt eine Liste frei, die zu wenig nennt oder etwas anhält,
> das laufen könnte.

In Nr. 4 entfällt „vor oder“. SPEC-681: „Freigabe einer Vorlage, deren `unprovenOperations` nicht mehr stimmt (SPEC-675
Nr. 5 b))“. `PRV-CT-167`, statt „Kommen sie zwischen Vorlage und Freigabe hinzu: Die Freigabe gelingt, `CREATE` läuft
nicht.“:

> Kommen sie zwischen Vorlage und Freigabe hinzu: `CAPABILITY_MISSING`, geltende Fassung unverändert; nach neuer Vorlage
> und Freigabe läuft `CREATE`. Dasselbe mit einer Konfiguration, für die bei der Vorlage jeder Nachweis fehlte: Die
> Liste nennt alle Operationen mit `released`, und bis zur Freigabe der neuen Vorlage läuft alles unter der geltenden.

Mutation: „Freigabe gelingt, obwohl eine genannte Operation inzwischen nachgewiesen ist“.

**W-2 (F-2).** Entscheidung Nr. 4, letzter Satz:

> Ein Entzug braucht keine neue Freigabe. Steht sein Auftrag schon in `QUARANTINED`, nimmt die Fachdomäne ihn wieder
> auf.

In den Konsequenzen, erster Punkt „Negativ, akzeptiert“, statt „laufen nach der neuen Freigabe nicht von selbst“:

> laufen nach der neuen Freigabe, ein Entzug nach dem Eintreffen seines Nachweises, nicht von selbst

`PRV-CT-167`: statt „`REMOVE_MEMBER` läuft“ „der Auftrag mit `REMOVE_MEMBER` läuft nach `RESUME` ohne neue Freigabe, ein
neuer sofort“.

**W-3 (F-3, F-2).** Entscheidung Nr. 2:

> **Freigabe bleibt möglich.** Eine genannte Operation hindert sie nicht. Alles andere läuft. Ist ein Entzug genannt und
> an einer Ressource fällig, warten dort auch Erweiterungen und neutrale Änderungen, bis er erledigt oder verworfen ist.

In der Frage unter „Ja“, statt „Alles andere läuft.“ bis „ein Entzug läuft sofort.“:

> Alles andere läuft. Nur wenn an einem Konto ein Entzug ansteht, der hier nicht läuft, warten dort auch neue Rechte.
> Kommt der Nachweis später hinzu, beginnt das Anlegen erst nach einer neuen Freigabe. Ein Entzug braucht keine; einen
> schon liegen gebliebenen nimmt die Fachdomäne wieder auf.

**W-4 (F-4).** SPEC-677 Nr. 2 e), nach dem neuen Satz:

> Bei einem gemischten Auftrag gilt das je Operation: Er sendet und verifiziert zuerst die einschränkenden, soweit sie
> nachgewiesen sind, und geht danach mit `CAPABILITY_MISSING` nach `QUARANTINED`.

SPEC-677 Nr. 7 a) und Nr. 8 e): „wegen `unguardedClasses`“ heißt „wegen `unguardedClasses` oder `unprovenOperations`“;
ebenso bei `PROTECTIVE_MEASURE_BLOCKED` in SPEC-681. `PRV-CT-167`, neuer Teil:

> Feld mit `UNION`, `secret` und `grants`, `UPDATE` genannt, ein Eintrag entfällt: `CAPABILITY_MISSING` ohne Aufruf und
> genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert. Gemischter Auftrag einer Fachdomäne mit `RestoreHold`,
> `ADD_MEMBER` genannt: Der Entzug ist gesendet und verifiziert, danach `QUARANTINED`.

Mutationen: „Abgewiesene Änderung eines geheimen Listenfelds bleibt ungemeldet“, „Gemischter Auftrag sendet den Entzug
nicht“.

**W-5 (F-5).** SPEC-677 Nr. 2 e), danach:

> Enthält der Auftrag einer Übernahme eine Operation, die danach oder mangels Nachweis `CAPABILITY_MISSING` ist, sendet
> er nichts, auch nichts Einschränkendes, und geht mit diesem Code nach `QUARANTINED`.

In der ADR, „Nicht in der Liste“, statt „`adopt` antwortet sofort …“ bis zum Ende des Absatzes:

> Ohne nachgewiesene stabile Kennung antwortet `adopt` sofort mit `CAPABILITY_MISSING`. Braucht eine Übernahme eine
> genannte Operation, etwa zum Ändern eines Felds, sendet ihr Auftrag nichts und steht mit diesem Code in `QUARANTINED`;
> das fremde Objekt bleibt unverändert.

`PRV-CT-167`: „Übernahme mit einem zu entfernenden und einem hinzuzufügenden Mitglied, `ADD_MEMBER` genannt: kein
Aufruf, `QUARANTINED`.“ Mutation: „Übernahme sendet den nachgewiesenen Teil“.

## Antworten

**1. Zeigt es heute keine Stelle?** Ja, das stimmt. `findings` und Bericht kennen außer für `iam` allein den fehlenden
Nachweis für die ganze Konfiguration und das Warten nach einem Restore; die Freigabe prüft einzelne Operationen nicht.

**2. Stille Falle, wartender Entzug, neue Vorlage?** Zwei Fallen: die veraltete Liste (F-1) und der liegen gebliebene
Entzug (F-2, F-4). Dass ein hinzugekommener Nachweis für Erweiterungen eine neue Vorlage braucht, ist vertretbar: Es
sind zwei Schritte ohne Ablösung, und sonst begänne etwas, das als „läuft nicht“ freigegeben ist. Ein nach der Freigabe
entfallener Nachweis ist sichtbar; kehrt er zurück, braucht es keine neue Vorlage. Das ist richtig.

**3. Nachbarn.**

| Nachbar | Ergebnis |
|---|---|
| `unguardedClasses` | nebeneinander richtig; drei Stellen fehlen (F-4). Dort hindert ein hinzugekommener Nachweis die Freigabe weiter nicht; W-1 fängt den Ablauf aus F-1 auch dafür ab, weil dann beide Listen veraltet sind |
| `initialSecretClasses` | unabhängig; ohne `PTC-CT-21` steht zusätzlich `CREATE` in der neuen Liste, `PRV-CT-160` bleibt richtig |
| `findings`, Bericht | richtig; genannte Operationen sind kein Befund |
| Ablösung | die Freigabe der Nachfolgerin prüft nach Nr. 5 b), also auch diese Liste |
| Versionssperre | die erneute Vorlage bestimmt die Liste neu; richtig |
| Restore | Eine ältere Fassung kann Operationen nennen, die inzwischen nachgewiesen sind. Das hält Erweiterungen auf, keine Entzüge, und eine neue Vorlage löst es. Das Kennzeichen endet unabhängig von der Liste |
| Gleiche Vorlage | bei gleicher Liste verworfen, bei anderer neue Fassung; die Wiederholung derselben `commandId` bleibt unberührt |

**4. `iam`, Lastenheft, Vertragsfall.** `iam` bleibt unverändert. Das Lastenheft trägt es ohne Änderung, und die
Ablehnung einer Freigabe trotz fehlenden Nachweises ist richtig hergeleitet. `PRV-CT-167` und die Mutationen treffen,
was der Entwurf sagt; die Teile aus W-1, W-2, W-4 und W-5 kommen hinzu.

**5. Frage an den Operator.** Verständlich, aber in zwei Aussagen falsch (F-2, F-3). Mit W-3 ist sie richtig und
vollständig.

## Negativbefunde

- **Decken-Regel:** Der Entwurf der Spezifikation nennt weder ADR noch Slice noch Welle.
- **Accepted-ADRs:** keine wird geändert.
- **Schreiben ohne Nachweis:** Kein Ablauf gefunden, in dem die Liste eine nicht nachgewiesene Operation erlaubt.
- **Kennung:** `PRV-CT-167` ist frei.
- **Alternativen:** fünf mit tragfähigen Gründen; Option B scheidet zu Recht aus.

## Verdikt

**Vorlagereif: nein, noch nicht.** Die Entscheidung ist richtig. Mit W-1 bis W-5 im Wortlaut ist sie vorlagereif, ohne
weitere Nachschau.

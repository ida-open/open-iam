# Review-Report: Lastenheft 0.116.0 (Entwurf), fehlerhafte Vermerke der Ablage, Nachschau — 2026-12-22

**Review-Art:** Nachschau eines Spec-Entwurfs. Der Operator hat den Text nicht freigegeben.

**Gegenstand:** `spec/lastenheft.md` im Stand `dc61b3543`
([LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) mit Folgeänderungen) gegen die
Kurzfassung aus dem ersten Review, dazu der Baustein „Austritte ja“ (`austritte-ja.patch`), angewandt auf eine Kopie
dieses Stands.

**Skill:** `.harness/skills/reviewer.md` Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Ablage),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis n),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) und d),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), g) und h),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- der Review-Report zu `cd1c7bdce` vom selben Tag mit V-1 bis V-5

## Ausgang der Findings

- V-1 (HIGH), geschlossen: Der Schutz nach e) gilt nach jeder Übergabe, auch nach dem Berichtigen; das Kriterium samt
  Gegenprobe belegt es.
- V-2 (MEDIUM), geschlossen: f) verlangt zwei Security Officer verschiedener Personen; „Negative (Bestätigung)“ prüft S1
  allein und über einen zweiten Principal.
- V-3 (MEDIUM), geschlossen: a) misst den Widerspruch an den Regeln für das Anwenden nach einem Restore.
- V-4 (LOW), im Kern geschlossen: Zurückgehaltener Wert und Ausfall haben ein Kriterium. Der neu zugesagte Rest steht in
  N-1.
- V-5 (LOW), geschlossen: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) nennt die
  Übergaben zu fehlerhaften Vermerken, [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  j) verweist auf f).

## Die sieben Abweichungen von der Kurzfassung

- b) Herkunft, Zeitpunkt und Wirkung der gültigen Stände: trägt. Ohne sie wählt der Betreiber beim Berichtigen blind;
  das Verbot von Personendaten und externen Kennungen gilt weiter.
- c) Abweisung im Protokoll: trägt. Eine abgewiesene Übergabe ändert nichts, und das Audit ist vor der Initialisierung
  nicht verfügbar. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) verlangt dafür kein
  Ereignis. Die Fehlerkennung an den Aufrufer bleibt durch „Negative (Übergabe)“ zugesagt.
- g) Anleitung beschreibt das Einspielen: trägt. Es ist der einzige Weg ohne feststellbaren Mandanten.
- a) und „kein Fehler“, Meldung von Ausfall und fehlendem Schlüssel: trägt in der Sache. Dem fehlenden Schlüssel fehlt
  das Kriterium (N-1).
- f) „Lässt sich nicht feststellen, ob der Vermerk eine solche betrifft“: trägt und ist genauer als die Kurzfassung.
  Folge für den Operator: siehe Frage 3.
- „Boundary (führende Quelle)“, Person an den Läufen danach nicht beteiligt: trägt und ist nötig. Sonst hielte
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l) den Wert auch nach
  der Bestätigung zurück.
- „Boundary (Berichtigen)“, Ausnehmung gilt bis zu ihrer Frist: trägt. Erst so belegt das Kriterium, dass das
  Berichtigen wirkt; das Ende mit der Frist folgt
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Vier Zusagen haben kein Kriterium: der fehlende Schlüssel, die Meldung nach e), die Anzeige vor der Bestätigung und der Eintrag ohne feststellbaren Mandanten. | [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) a), e), f), g) | `spec/lastenheft.md` §[LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage), Akzeptanzkriterien | ja, Lesen der Kriterien | Zusage ohne Kriterium (wie V-4) |
| N-2 | MEDIUM | Allein im Baustein „Austritte ja“: „frühere Austrittsdaten“ lässt ein erstmals gesetztes Austrittsdatum offen, und das Kriterium prüft nicht mehr, dass alles Übrige unterbleibt. | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) und e) | `austritte-ja.patch`, [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) e), „Boundary (führende Quelle)“, Historie | ja, Lesen des Bausteins | Unbestimmter Umfang |

### N-1: fertiger Wortlaut

Die Klasse kommt aus V-4 wieder; die vier Stellen decken sie nach Durchsicht von a) bis g) vollständig ab.

„Boundary (kein Fehler)“:

> **Boundary (kein Fehler):** Gegeben: Gültige Vermerke, die im Verlustfenster entstanden und endeten, und in drei
> weiteren Läufen eine nicht erreichbare Ablage, eine nicht erreichbare Schlüsselverwaltung bzw. ein endgültig fehlender
> Schlüssel. Wenn: nach einem Restore angezeigt und initialisiert wird. Dann: nennt das Werkzeug keinen fehlerhaften
> Vermerk, und in den weiteren Läufen meldet es den Ausfall bzw. den fehlenden Schlüssel.

„Happy Path“, letzter Satz:

> Dann: ist K zu keinem Zeitpunkt übernommen oder zugeordnet, es entsteht kein zweites Konto, bis zur Bestätigung meldet
> das Framework die Folgen nach e), vor ihr zeigt das System die Angaben nach f), der fehlerhafte Eintrag steht
> unverändert in der Ablage, und Übergabe und Bestätigung stehen im Audit.

„Negative (Übergabe)“, Anfang:

> Gegeben: Ein fehlerhafter und ein gültiger Vermerk und ein Eintrag, dessen Mandant sich nicht feststellen lässt. Wenn:
> der Betreiber den gültigen oder diesen Eintrag beendet, den fehlerhaften ohne Begründung, unter einem anderen
> Mandanten oder nach einer Änderung seines Stands behandelt oder eigenen Inhalt angibt.

### N-2: fertiger Wortlaut, nur bei „Austritte ja“

Szenario: Vor der Bestätigung liefert die Quelle zur verknüpften, aktiven Identität P erstmals ein Austrittsdatum. Der
Bestand führt keines, gegenüber dem es „früher“ wäre. Eine Umsetzung übernimmt es deshalb nicht, und P bleibt über den
letzten Tag hinaus aktiv, obwohl der Baustein genau das verhindern soll. Umgekehrt besteht eine Umsetzung das Kriterium,
die im ersten Lauf auch alle anderen Änderungen anwendet.

In e):

> Betrifft sie eine führende Quelle, übernimmt ein Lauf einer Quelle an verknüpften Identitäten allein Austritte und
> erstmals gesetzte oder vorgezogene Austrittsdaten; er legt nicht an, verknüpft nicht und weist alles Übrige als nicht
> angewandt aus.

In „Boundary (führende Quelle)“:

> Dann: wendet der erste ihn nicht an und nennt den Grund, und erst der zweite legt an, verknüpft bzw. übernimmt den
> Wert; liefert die Quelle zu einer anderen verknüpften Identität erstmals ein Austrittsdatum und einen geänderten
> Namen, übernimmt der erste allein das Austrittsdatum.

In der Historie: „allein Austritte und erstmals gesetzte oder vorgezogene Austrittsdaten“ statt „allein Austritte und
frühere Austrittsdaten“.

## Fragen an den Operator

- Austritte aus Quellenläufen vor der Bestätigung: Folgt nicht aus dem Lastenheft.
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) hält bei einem nicht
  prüfbaren Vermerk alles an, regelt aber nicht die Zeit nach einer Übergabe. Empfehlung nein trägt: gleiche Regel wie
  dort. Zur Entscheidung gehört die Folge: Bis zur Bestätigung vollzieht im Mandanten kein Lauf einen neu gelieferten
  Austritt; ein berechtigter Principal kann die Identität derweil selbst austreten lassen
  ([LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)), und schon übernommene Austrittsdaten
  wirken weiter.
- Wiederentstehen einer gelöschten Person: Folgt in der Sache schon aus
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i). Ein berechtigter
  Principal kann einen Sperrvermerk auditiert aufheben, danach kann ein Lauf die Identität wieder anlegen.
  [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) verlangt mit Übergabe und Bestätigung
  mehr. Eine Frage ist deshalb nicht nötig; ein Hinweis genügt.
- Zwei Security Officer: Folgt nicht zwingend.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) verbietet die Entscheidung über
  die eigene Person, sagt aber nichts für den nicht feststellbaren Fall;
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) löst ihn für die
  Sicherheitssperre mit zwei Personen. Empfehlung ja trägt. Zur Entscheidung gehört die Folge: Bei einem Konto, das
  keiner Identität zuzuordnen ist, sind regelmäßig zwei nötig, und ein Mandant mit nur einem bleibt bis dahin im Schutz
  nach e).

## Negativbefunde

- Decken-Regel: geprüft, [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) und die
  Folgeänderungen nennen allein `LH-*`.
- Widerspruch zu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) und
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h): geprüft, ohne Befund.
- Baustein: Er lässt sich auf `dc61b3543` anwenden und hält die Zeilenlänge ein.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (nur im Baustein) |
| LOW | 1 |
| INFO | 0 |

## Finding-Klassen

- Zusage ohne Kriterium: zweites Auftreten nach V-4, mit N-1 vollständig abgedeckt.
- Unbestimmter Umfang: N-2.

## Verdikt

Der Entwurf `dc61b3543` ist vorlagereif; N-1 blockiert nicht und lässt sich vorher einarbeiten. Der Baustein „Austritte
ja“ ist erst mit N-2 vorlagereif. Eine weitere Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.

## Übergabe

An den Verfasser: N-1 und N-2. An den Operator: Fragen 1 und 3 mit ihren Folgen, Frage 2 als Hinweis. Dieser Report ist
ein Lauf-Beleg und ersetzt keine Verifikation.

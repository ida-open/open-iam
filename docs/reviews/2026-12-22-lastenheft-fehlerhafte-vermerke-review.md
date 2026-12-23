# Review-Report: Lastenheft 0.116.0 (Entwurf), fehlerhafte Vermerke der Ablage — 2026-12-22

**Review-Art:** Spec-Review eines Entwurfs. Der Operator hat den Entwurf beauftragt, den Text nicht freigegeben.

**Gegenstand:** `spec/lastenheft.md` im Delta `a7b88b800..cd1c7bdce`:
[LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) (neu) mit Folgeänderungen.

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
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i), j) und l),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), g) und h),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- Zum Verständnis, nicht als Maßstab: `SPEC-362`

Die drei Fragen an den Operator lagen dem Review nicht vor, weder im Commit noch in den Arbeitsdateien des Entwurfs. Ob
sie stimmen, ist deshalb nicht geprüft; siehe „Fragen an den Operator“.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | „Berichtigen“ umgeht f). Verglichen wird nur mit anderen gültigen Ständen. War der ungültige Eintrag der stärkere oder neuere, fehlt der Vergleich, und der schwächere Stand gilt sofort, ohne Zurückhalten und ohne zweite Person. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) | `spec/lastenheft.md` · „Schützt dieser weniger als ein anderer“ | nein — Lesen | Schutz entfällt ohne Bestätigung |
| V-2 | MEDIUM | Lässt sich die betroffene Person nicht feststellen, darf ein Security Officer allein bestätigen, auch wenn er selbst betroffen ist. Bei einem ungültigen Eintrag ist das ein naheliegender Fall. Für eine nicht prüfbare Angabe verlangt [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) schon heute zwei Personen. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/lastenheft.md` · „der feststellbar eine Identität seiner Person“ | nein — Lesen | Selbstausschluss ohne Prüfbarkeit |
| V-3 | MEDIUM | „unvereinbar widerspricht“ ist nicht bestimmt. Nach jedem Restore weicht die Datenhaltung von der Ablage ab, und das ist kein Fehler. Eine zu weite Lesart lässt einen gewöhnlichen Restore scheitern. | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i), [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | `spec/lastenheft.md` · „unvereinbar widerspricht“ | nein — Lesen | Unbestimmter Begriff |
| V-4 | LOW | Kein Kriterium prüft einen zurückgehaltenen Wert und keines, dass ein Ausfall der Ablage oder der Schlüsselverwaltung keinen Vermerk fehlerhaft macht. | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l), [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) | `spec/lastenheft.md` · „machen keinen Vermerk fehlerhaft“ | nein — Lesen | Zusage ohne Prüfform |
| V-5 | LOW | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) zählt den Inhalt der Ablage auf und nennt die Übergaben nicht. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/lastenheft.md` · „die dauerhaften Vermerke ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i), [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten))“ | nein — Lesen | Unvollständige Aufzählung |

**Szenario zu V-1:** Ein Konto K war bis zum 31.12. ausgenommen, die Ausnehmung wurde später unbefristet. Nach einem
Restore führt die Datenhaltung die befristete, der spätere Eintrag der Ablage ist beschädigt. Der Betreiber berichtigt
auf den einzigen gültigen Stand. Am 1.1. übernimmt ein Auftrag bei eingeschalteter Erstübernahme K. Das Audit nennt die
Berichtigung, aber niemand hat den Verlust gesehen oder bestätigt. Das Kriterium „schwächerer Stand“ findet es nicht,
weil es zwei gültige Stände voraussetzt.

**Szenario zu V-2:** Ein Lauf hat für die Identität des Security Officers S eine neue Vorgesetzte zurückgehalten. Der
Eintrag ist beschädigt und nennt keine Person mehr. S bestätigt allein, und ein späterer Lauf ohne seine Beteiligung
übernimmt die Vorgesetzte.

## Antworten auf die Prüffragen

| Frage | Ergebnis |
|---|---|
| Geht Schutz ohne Audit verloren? | Nein. Jede Übergabe steht vor ihrer Wirkung im Audit des Mandanten, auch nach einem Restore. |
| Geht Schutz unbemerkt verloren? | Beim Beenden nein, beim Berichtigen ja (V-1). |
| Trägt f) bis zur Bestätigung, auch nach einem Restore? | Ja. Die Übergabe steht in der Ablage und wird erneut angewendet; geht die Bestätigung verloren, gilt f) wieder. |
| Widersprüche | V-2 zu [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k). Sonst keine: Die Übergabe folgt dem Muster aus [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h), das Audit bleibt vollständig ([LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)), und die Einschränkungen nach [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) sind ausgenommen. |
| Einfachere Regel für f) | Ja, ebenso sicher gegen Wiederanlage und Übernahme, siehe unten. |
| Technische Festlegung | keine gefunden |

## Vereinfachung

1. **f) gilt nach jeder Übergabe, auch nach dem Berichtigen.** Der Vergleich „schützt weniger“ entfällt. Das schließt
V-1, und jede Übergabe hat eine zweite Person.
2. **Für Quellen genügt eine Regel, die es schon gibt.** Nach
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) wendet ein Lauf nichts
an, wenn sich ein Vermerk nicht prüfen lässt. Dasselbe gilt dann bis zur Bestätigung. Der eigene Lauf „nur Austritte“
entfällt.
3. **Für Ausnehmungen ebenso.** Gilt die automatische Erstübernahme als ausgeschaltet, folgt aus
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) schon, dass kein Auftrag das Konto übernimmt und kein
zweites entsteht.

**Preis:** Bis zur Bestätigung kommen auch Austritte aus Läufen nicht an. Austritte von Hand und zum Datum,
Sicherheitssperren und Entzüge wirken weiter, und bestätigt werden kann sofort nach dem Start. Will der Operator
Austritte aus Läufen auch in dieser Zeit, bleibt der längere Satz des Entwurfs; er ist nicht falsch.

## Gekürzte Gesamtfassung

Sie schließt V-1 bis V-4. Vorgabe:

> **Beschreibung:** Verhindern fehlerhafte dauerhafte Vermerke der Ablage
> ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) die Initialisierung, macht ein
> Werkzeug des Betreibers das System wieder startfähig. Kein Schutz entfällt dabei ohne Audit und Bestätigung.

> a) Fehlerhafter Vermerk: Das ist ein Sperrvermerk, eine Sperre nach dem Entknüpfen, ein zurückgehaltener Wert, soweit
> die Ablage ihn führt ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
> i), j), l)), oder eine Ausnehmung
> ([LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b)), deren
> Eintrag in der Ablage ungültig ist oder einem anderen Eintrag oder der Datenhaltung so widerspricht, dass die Regeln
> für das Anwenden nach einem Restore nicht bestimmen, was gilt. Solange einer besteht, scheitert die Initialisierung.
> Ein Ausfall der Ablage oder der Schlüsselverwaltung und ein fehlender Schlüssel machen keinen Vermerk fehlerhaft.

> b) Anzeigen: Das Werkzeug läuft ohne gelungene Initialisierung. Es nennt jeden fehlerhaften Vermerk mit Mandant, Art,
> Kennung und Grund und, soweit feststellbar, Quelle bzw. Ziel und den gültigen Ständen, und ändert dabei nichts.
> Anzeige, Protokoll und Fehlermeldungen enthalten weder Personendaten noch externe Kennungen noch daraus gebildete
> Werte ([LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

> c) Übergabe: Je Aufruf behandelt der Betreiber einen angezeigten Vermerk. *Berichtigen* bestimmt einen der angezeigten
> gültigen Stände als geltend, *Beenden* hebt den Vermerk auf; eigenen Inhalt nimmt das Werkzeug nicht an. Er nennt den
> Mandanten und als Begründung einen Verweis auf seine Entscheidung, ohne Personendaten. Fehlt etwas davon, ist der
> Vermerk nicht fehlerhaft oder hat sich sein Stand seit der Anzeige geändert, wird der Aufruf ohne Änderung abgewiesen.

> d) Wirkung und Nachweis: Die Übergabe wird der Ablage angehängt, der fehlerhafte Eintrag bleibt unverändert. Sie wirkt
> mit der nächsten Initialisierung und erst, wenn das Audit des Mandanten sie mit dem Auslöser „Betreiber“, Art und
> Kennung des Vermerks, Handlung und Begründung erfasst hat, nach einem Restore ebenso. Kein Principal und keine
> Erlaubnis der Policy bewirkt sie
> ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)). Der Betreiber sichert
> den Zugang zum Werkzeug ab und hält fest, wer gehandelt hat; die Betreiberanleitung beschreibt beides.

> e) Schutz bis zur Bestätigung: Nach jeder Übergabe gilt im Mandanten bis zur Bestätigung nach f): Betrifft sie eine
> führende Quelle, wendet kein Lauf einer Quelle etwas an, wie bei einem nicht prüfbaren Vermerk
> ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i)). Betrifft sie eine
> Ausnehmung, gilt die automatische Erstübernahme in jedem Ziel als ausgeschaltet
> ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j)), und kein Konto wird zugeordnet
> ([LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b)). Entzüge
> laufen weiter. Solange das gilt, meldet das Framework es.

> f) Bestätigung: Ein Security Officer beendet die Folgen nach e) je Vermerk unter den Bedingungen nach
> [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h), nicht für einen Vermerk zu
> einer Identität seiner Person ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)).
> Lässt sich die betroffene Person nicht feststellen, bestätigen zwei Security Officer verschiedener Personen. Vorher
> zeigt das System die Angaben nach b) und welcher Schutz danach fehlt. Ein Konto lässt sich vorher neu ausnehmen und
> ein zurückgehaltener Wert setzen; nach einem beendeten Sperrvermerk oder einer beendeten Sperre kann ein späterer Lauf
> die Identität wieder anlegen oder verknüpfen. Bestätigung und Abweisung sind auditiert; geht die Bestätigung bei einem
> Restore verloren, ist sie neu nötig.

> g) Andere Wege: Einträge der Ablage von Hand anzuhängen, zu ändern oder zu entfernen, ist kein zulässiger Weg. Lässt
> sich der Mandant eines Eintrags nicht feststellen, bleibt allein das Einspielen einer Sicherung der Ablage; die
> Betreiberanleitung nennt, dass spätere Einträge, auch Löschungen und Einschränkungen, dabei verloren gehen.

Kriterien; jedes trifft einen eigenen Fehler:

> **Happy Path:** Gegeben: Eine ungültige Ausnehmung des Kontos K ohne gültigen Stand, eingeschaltete Erstübernahme und
> eine Identität, deren Abgleichsmerkmal K trifft. Wenn: der Betreiber sie beendet und initialisiert, ein Auftrag zu der
> Identität läuft, K neu ausgenommen und danach bestätigt wird. Dann: ist K zu keinem Zeitpunkt übernommen oder
> zugeordnet, es entsteht kein zweites Konto, der fehlerhafte Eintrag steht unverändert in der Ablage, und Übergabe und
> Bestätigung stehen im Audit.

> **Boundary (Berichtigen):** Gegeben: Zu einer Ausnehmung führt die Datenhaltung einen gültigen befristeten Stand und
> die Ablage einen späteren ungültigen Eintrag. Wenn: der Betreiber den befristeten als geltend bestimmt, initialisiert
> und die Frist vor der Bestätigung abläuft. Dann: wird das Konto bis zur Bestätigung weder übernommen noch zugeordnet.
> Gegenprobe: Eine Umsetzung, die nach dem Berichtigen nichts zurückhält, lässt den Nachweis fehlschlagen.

> **Boundary (führende Quelle):** Gegeben: Je in einem Lauf ein beendeter Sperrvermerk, eine beendete Sperre und ein
> beendeter zurückgehaltener Wert; die Quelle liefert den betroffenen Datensatz. Wenn: vor und nach der Bestätigung je
> ein Lauf der Quelle erfolgt. Dann: wendet der erste nichts an und nennt den Grund, und erst der zweite legt an,
> verknüpft bzw. übernimmt den Wert.

> **Boundary (Entzug):** Gegeben: Eine Übergabe vor der Bestätigung und ein verwaltetes Konto im selben Ziel. Wenn:
> dessen Identität gesperrt wird. Dann: wird das Konto deaktiviert.

> **Boundary (mehrere Mandanten):** Gegeben: Je ein fehlerhafter Vermerk in den Mandanten A und B. Wenn: der Betreiber
> anzeigen lässt, den in A beendet und initialisiert, danach den in B. Dann: nennt die Anzeige beide; die erste
> Initialisierung scheitert und nennt B, die zweite gelingt; jede Übergabe steht allein im Audit ihres Mandanten, und
> ihre Folgen gelten allein dort.

> **Boundary (Restore):** Gegeben: Eine Übergabe und ihre Bestätigung nach dem Stand einer Sicherung. Wenn: die
> Datenhaltung zurückgesetzt und initialisiert wird. Dann: gelingt das ohne neue Übergabe, und e) gilt bis zu einer
> neuen Bestätigung.

> **Boundary (kein Fehler):** Gegeben: Gültige Vermerke, die im Verlustfenster entstanden und endeten, und in einem
> zweiten Lauf eine nicht erreichbare Schlüsselverwaltung. Wenn: nach einem Restore angezeigt und initialisiert wird.
> Dann: nennt das Werkzeug keinen fehlerhaften Vermerk.

> **Negative (Übergabe):** Gegeben: Ein fehlerhafter und ein gültiger Vermerk. Wenn: der Betreiber den gültigen beendet,
> den fehlerhaften ohne Begründung, unter einem anderen Mandanten oder nach einer Änderung seines Stands behandelt oder
> eigenen Inhalt angibt. Dann: wird jeder Aufruf mit einer eindeutigen Fehlerkennung abgewiesen, und die Ablage ist
> unverändert.

> **Negative (Audit):** Gegeben: Eine Übergabe und eine Datenhaltung, die das Audit-Ereignis nicht annimmt. Wenn:
> initialisiert wird. Dann: scheitert die Initialisierung, und die Übergabe hat keine Wirkung.

> **Negative (Bestätigung):** Gegeben: Ein beendeter Vermerk zu einer Identität der Person von S1 und einer, dessen
> Person sich nicht feststellen lässt. Wenn: den ersten ein Principal ohne die Systemrolle, ein Security Officer ohne
> Erlaubnis der Policy, einer eines anderen Mandanten und S1 bestätigen und den zweiten S1 allein, auch über einen
> zweiten Principal. Dann: wird keiner bestätigt, jeder abgewiesene Versuch ist mit einer eindeutigen Fehlerkennung
> auditiert, und e) gilt weiter.

> **Negative (Offenlegung):** unverändert aus dem Entwurf.

**Out-of-Scope** kann bleiben. **[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)** (V-5):
„die dauerhaften Vermerke
([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)) samt den Übergaben
zu fehlerhaften ([LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage))“. Die übrigen
Folgeänderungen passen; ihr Verweis auf g) in
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) wird zu f). Die Historie-Zeile
nennt statt „Entzüge laufen weiter“ und „nach dem Beenden“ den Schutz nach jeder Übergabe.

## Fragen an den Operator

Die drei Fragen des Entwurfs sind nachzureichen, bevor der Operator entscheidet. Aus dem Text ergeben sich diese:

| Frage | Ergebnis |
|---|---|
| Braucht die Übergabe eine zweite Person beim Betreiber? | Folgt aus dem Lastenheft: nein. [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h) lässt den Betreiber ebenso allein handeln. Die zweite Person ist der Security Officer, mit der Kürzung nach jeder Übergabe. |
| Sollen Austritte aus Läufen bis zur Bestätigung ankommen? | Offen. Empfehlung: nein, wie bei einem nicht prüfbaren Vermerk nach [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i). |
| Darf nach dem Beenden eines Sperrvermerks und der Bestätigung eine gelöschte Person aus der Quelle wieder entstehen? | Offen, betrifft [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Empfehlung: ja, weil ein berechtigter Principal den Vermerk nach [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) schon heute aufheben darf; das System sagt es vor der Bestätigung. |
| Bestätigen zwei Security Officer, wenn die Person nicht feststellbar ist? | Offen. Empfehlung: ja, wie [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e). In einem Mandanten mit nur einem Security Officer bleibt der Schutz nach e) bestehen, bis die Anwendung einer zweiten Person die Systemrolle zuteilt. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten), §1 | geprüft, Folgeänderungen passen |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | geprüft, ohne Widerspruch |
| Ausschluss von Löschprotokoll und Einschränkungsprotokoll | geprüft, begründet und nötig |
| Decken-Regel, Version im Kopf | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report, mit 3 GB gedeckelt; sonst keine |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schutz entfällt ohne Bestätigung · Selbstausschluss ohne Prüfbarkeit · Unbestimmter
Begriff · Zusage ohne Prüfform · Unvollständige Aufzählung

## Verdikt

**Merge-blockierend:** ja, V-1 bis V-3. Die Anforderung ist nötig: Ohne sie bleibt nach einem fehlerhaften Vermerk nur
der Eingriff von Hand in die Ablage. Der Aufbau trägt.

**Übergabe:** Die Findings gehen an den Verfasser, die offenen Fragen mit der überarbeiteten Fassung an den Operator.
Dieser Report ist ein Lauf-Beleg und ersetzt keine Verifikation.

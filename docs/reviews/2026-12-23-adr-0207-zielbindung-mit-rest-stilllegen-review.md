# Review-Report: ADR-0207, Zielbindung mit unausführbarem Rest stilllegen — 2026-12-23

**Review-Art:** Design-Review einer vorgelegten ADR mit Spezifikationsentwurf und Lastenheft-Satz — gegen Lastenheft,
Spezifikation und angenommene ADRs.

**Gegenstand:** [ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) (`Proposed`) am Commit
`435ca6cb1` auf `plan-start`. Lastenheft und Spezifikation: gelesen an demselben Commit.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i), j),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Löschumfang)
- SPEC-119 Nr. 3, SPEC-674 Nr. 4 b), SPEC-675 Nr. 3, 5 und 7, SPEC-676 Nr. 1 e), SPEC-677 Nr. 2 und 3, SPEC-679 Nr. 2
  bis 4, SPEC-680
- Die Entscheidungen, die SPEC-675 bis SPEC-680 heute tragen, gelesen in ihrem eingearbeiteten Text

**Vorgehen:** gelesen und Abläufe am Text durchgespielt. Ausgeführt ist kein Fall.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | „Noch ausführbar“ trifft den Beschluss Nr. 3 nicht. **Zu eng:** Es verlangt einen Auftrag. Ein zurückgehaltener Entzug und ein Löschen ohne Freigabe haben keinen; sie sind mit gesundem Connector aufgebbar. Ebenso ein Entzug in `RECONCILING`, dessen Aufruf vor Sekunden ohne Antwort endete und in Kürze geklärt wäre. **Zu weit:** Wartet ein Entzug in `RETRYABLE` hinter einem Aufruf ohne Frist, gilt er für immer als ausführbar. Das ist der Fall „brauchbarer Connector ohne Nachweis“, den der Kontext zu lösen verspricht | SPEC-676 Nr. 1 e), SPEC-677 Nr. 3 c) | Entwurf zu SPEC-675 Nr. 7 f) (2) | ja, `PRV-CT-202` | Begriff passt nicht zum Beschluss |
| F-2 | MEDIUM, blockiert | „Brauchbar“ kippt durch eine kurze Störung. Vor der ersten Übergabe nach einem Neustart weist SPEC-677 Nr. 2 a) 5. jeden Auftrag ab; ein gesunder Connector gilt dort als unbrauchbar. Welche Antwort der Zulassung zählt, steht nur in den Konsequenzen. Außerdem sieht niemand den Grund: Nach `blockBinding` tragen die Aufträge `BINDING_NOT_ACTIVE`, und der Rest nennt keine Ursache. Wer den Connector absichtlich unbrauchbar macht, fällt den zwei Personen nicht auf | SPEC-677 Nr. 2 a) 2., 5. und 6. | Entwurf zu SPEC-675 Nr. 7 f) (1) und (2), `THR-517` | ja, `PRV-CT-202` | Störung öffnet das Aufgeben |
| F-3 | MEDIUM, blockiert | Der belegte Bereich lässt sich über `coordinationRef` umgehen. SPEC-675 Nr. 3 a) nimmt eine nachgewiesene Koordination von der Überschneidung aus, und (4) sagt nicht, ob das hier gilt. Eine neue Bindung mit derselben Angabe würde sofort freigegeben, während der alte Aufruf noch wirken kann | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), SPEC-675 Nr. 3 a) | Entwurf zu SPEC-675 Nr. 7 f) (4) | ja, `PRV-CT-203` | Ausnahme nicht mitgeregelt |
| F-4 | MEDIUM, blockiert | Mit dem Ende der Frist sollen die Angaben eines gelöschten Objekts entfallen, aber nichts löst das aus. Der Eintrag verschwindet erst, wenn eine andere Freigabe ihn liest, und die Bindung hat keinen Lauf mehr. Außerdem behält ein Auftrag mit ungeklärtem Aufruf `operations`, bis dieser geklärt ist; das geschieht nie mehr. Personenbezogene Angaben bleiben so unbegrenzt | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), SPEC-675 Nr. 3 d) (1), SPEC-679 Nr. 4 b) und f) | Entwurf zu SPEC-675 Nr. 7 f) (3), SPEC-679 Nr. 4 e) | ja, `PRV-CT-203` | Ende ohne Auslöser |
| F-5 | MEDIUM, blockiert | Die Fragen sind an drei Stellen falsch oder unvollständig: Die Stilllegung ist endgültig, das steht nicht da. „Einen noch nicht versuchten Entzug“ stimmt nicht, auch ein versuchter in `RETRYABLE` hindert. Dass vorher jeder Bedarf und jede Schutzmaßnahme enden muss, fehlt | Beschluss Nr. 1 bis 3, SPEC-675 Nr. 7 | Fragen an den Operator | nein, Review | Frage deckt den Beschluss nicht |
| F-6 | MEDIUM, blockiert den Satz | Der Lastenheft-Satz hat kein Akzeptanzkriterium. „Genügt dafür“ lässt offen, ob das Kriterium „Boundary (verspätete Wirkung)“ damit erfüllt ist, das ohne Nachweis jedes weitere Schreiben ausschließt | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und „Boundary (verspätete Wirkung)“ | Wortlaut der Anforderung | ja, Kriterium | Zusage ohne Prüfform |
| F-7 | MEDIUM, blockiert nicht | Bei verschiedenen Werten von `lateEffectsExcluded` steht der Vorgang fest: Die zweite Person erhält `OBJECT_VERSION_CONFLICT`, die erste `FOUR_EYES_VIOLATION`. Offen ist auch, ob die erste Bestätigung an einer stillgelegten Bindung sofort entfällt, weil dort die manuelle Sperre endet | SPEC-675 Nr. 7 | Entwurf zu SPEC-675 Nr. 7 f) (3) und (5) | ja, `PRV-CT-203` | Sackgasse |
| F-8 | MEDIUM, blockiert nicht | Ein neuer Bedarf im selben Augenblick ist nicht geregelt. Er liest die Bindung geteilt; dass `abandonBinding` sie vor der Prüfung ausschließlich sperrt, steht nirgends | SPEC-675 Nr. 7 d) | Entwurf zu SPEC-675 Nr. 7 f) (3) | ja, `PRV-CT-202` | Wettlauf |
| F-9 | LOW | „Heute gar nicht“ stimmt nicht ganz. Bindet der Betreiber eine andere Version ein, entsteht die Versionssperre, und die Aufträge gehen nach `QUARANTINED`. Dort genügt eine Person für `DISCARD`. Der Weg braucht irgendeine Umsetzung und löst keinen ungeklärten Aufruf. Er stützt die Entscheidung | SPEC-677 Nr. 2 a) 3. | Kontext, Tabelle | nein, Review | Weg nicht genannt |
| F-10 | LOW | Vier Folgestellen fehlen: Ende eines laufenden Bestandslaufs; Audit einer beendeten Übernahme (`ADOPTION_INCOMPLETE` oder `ADOPTION_ABANDONED`); ob die erste Bestätigung `version` erhöht; Datenfluss, Annahme und Schwere im Bedrohungsregister | SPEC-675 Nr. 5 a), SPEC-679 Nr. 2 | Entwurf | ja, Text | Folgestelle |
| F-11 | LOW | Die Tabelle „Berührte Entscheidungen“ nennt die Entscheidungen zum Zurückhalten und zur verlorenen Kennung nicht. Beide lassen einen Entzug ohne Aufruf warten | [ADR-0171](../plan/adr/0171-entfernen-das-einen-zugang-erweitert.md), [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) | Tabelle | nein, Review | Folgestelle |

## Korrekturen

**F-1,** SPEC-675 Nr. 7 f) (2), statt „**Noch ausführbar** ist ein Entzug, wenn ein Auftrag ihn trägt, … und der
Connector brauchbar ist.“:

> **Noch ausführbar** ist jeder ausstehende Entzug, auch ohne Auftrag, solange der Connector brauchbar ist.
> Ausgenommen ist einer, dessen Auftrag in `QUARANTINED` steht, und einer, dessen Auftrag allein wegen eines offenen
> Aufrufs wartet, für den kein Nachweis nach SPEC-677 Nr. 3 a) bis c) eine sichere Fortsetzung trägt.

Ein Löschen ohne Freigabe beendet die Fachdomäne dann wie heute mit `RELEASE` oder `KEEP`. In den Konsequenzen ergänzen:

> - Negativ, akzeptiert: Ein Entzug, der mit brauchbarem Connector auf ein belegtes Ziel wartet, hindert die
>   Stilllegung.

**F-2,** ebenda, statt „Brauchbar ist er, wenn … zählt nicht.“:

> Brauchbar ist er, wenn SPEC-677 Nr. 2 a) 3. bis 6. den Entzug ohne die manuelle Sperre nicht abwiese. Vor der ersten
> gelungenen Übergabe der Instanz im Mandanten (SPEC-357 Nr. 5) gilt er als brauchbar. Zu 6. fragt die Instanz vor der
> Transaktion erneut; allein die Antwort `DENIED` auf diese Frage macht ihn unbrauchbar.

`BindingRemainder` erhält `connectorCode: ErrorCode?` und `connectorReason: Text?`. In (1):

> `connectorCode` und `connectorReason` nennen, warum der Connector nach (2) nicht brauchbar ist, sonst sind sie leer.
> Beide gehen in `digest` ein und stehen am Audit-Ereignis der ersten und der zweiten Bestätigung.

Beide tragen allein vorhandene Codes, nie einen Text der Quelle. In den Konsequenzen statt des
Punkts zur Instanz:

> - Negativ, akzeptiert: Der Betreiber kann einen Connector absichtlich entfernen oder sperren und so das Aufgeben
>   ermöglichen. Beide Personen sehen den Grund, und das Audit hält ihn fest; verhindern kann die Bibliothek es nicht.

`THR-517`, Minderung: „Grund der Unbrauchbarkeit im Rest und im Audit“ ergänzen.

**F-3,** (4), nach „und zählen gegen jede andere Bindung bis `countsUntil`“:

> ; die Ausnahme für eine nachgewiesene Koordination (Nr. 3 a)) gilt ihnen gegenüber allein für eine Bindung, die bei
> der Stilllegung schon freigegeben war

SPEC-679 Nr. 3 führt dafür am Vermerk der stillgelegten Bindung die `bindingId` dieser Bindungen, bis der Bereich frei
ist.

**F-4,** (3), nach „`calls` bleiben aufgezeichnet.“:

> Die Transaktion leert `operations` jedes Auftrags der Bindung, abweichend von SPEC-679 Nr. 4 b) auch bei ungeklärtem
> Aufruf; vom Aufruf bleibt, was seine Frist bestimmt.

SPEC-679 Nr. 4 e), nach „solange deren Bereich belegt ist.“:

> Das Ende stellt der Arbeitslauf der Aufträge fest, spätestens eine Höchstwartezeit nach SPEC-166 nach `countsUntil`,
> auch ohne eingebundene Umsetzung und ohne Zugriff auf das Ziel. In derselben Transaktion entfallen die Einträge des
> Bereichs und nach f) jede Ressource, an der nichts mehr aussteht.

**F-5,** erste Frage, statt des Punkts „Ja“:

> - **Ja (Empfehlung):** Vorher beendet die Fachdomäne jeden Bedarf und jede Schutzmaßnahme und sperrt die Verbindung.
>   Beide Personen sehen, was offen ist und warum der Connector nicht arbeiten kann, und bestätigen es. Das ist
>   endgültig, auch wenn der Connector später zurückkommt. Rechte im Zielsystem können stehen bleiben; ein Mensch muss
>   sie dort entfernen. Jede betroffene Ressource wird gemeldet und auditiert. Solange der Connector einen Entzug noch
>   ausführen könnte, ist es nicht möglich.

Zweite Frage, „Ja“, am Anfang: „Der Bereich wird dann sofort frei.“ „Nein“, letzter Satz: „In allen anderen Fällen
genügt die erste Frage.“

**F-6,** Satz für das Lastenheft:

> Wird die Zielbindung stillgelegt und ist nicht nachgewiesen, wie lange ein solcher Aufruf noch wirken kann, gilt die
> sichere Fortsetzung auch dann als nachgewiesen, wenn zwei berechtigte Personen unabhängig vom Connector feststellen,
> dass er im Ziel nicht mehr wirken kann; die Feststellung wird auditiert.

Dazu nach „Boundary (verspätete Wirkung)“:

> - **Boundary (Feststellung bei Stilllegung):** Gegeben: Eine stillgelegte Zielbindung mit einem Aufruf ohne bekannten
>   Ausgang, für den nicht nachgewiesen ist, wie lange er noch wirken kann. Wenn: Eine berechtigte Person feststellt,
>   dass er nicht mehr wirken kann, und danach eine zweite. Dann: Bleibt der Bereich nach der ersten Feststellung für
>   andere Zielbindungen gesperrt und wird mit der zweiten frei; beide sind auditiert.

**F-7,** (5), statt „Die zweite Person gibt denselben Wert an wie die erste, sonst ist es `OBJECT_VERSION_CONFLICT`.“:

> Nennt ein Aufruf, auch der derselben Person, einen anderen Wert als die geltende erste Bestätigung, ersetzt er sie und
> liefert `false`.

In (3) nach „mit dem Ende der manuellen Sperre“: „, außer durch die Stilllegung,“ und „; eine erste Bestätigung nach (5)
an einer stillgelegten Bindung entfällt mit einem anderen `digest` oder dem Ende des belegten Bereichs“.

**F-8,** (3), statt „wirkt in einer Transaktion:“:

> wirkt in einer Transaktion, die die Bindung vor den Prüfungen nach (2) ausschließlich sperrt; ein Bedarf, der darauf
> wartet, scheitert danach mit `BINDING_NOT_ACTIVE` (d)):

**F-9,** Kontext, statt „**Heute gar nicht, wenn etwas offen ist.**“: „**Heute auf keinem vorgesehenen Weg, wenn etwas
offen ist.**“ und eine Zeile:

| Weg | Warum er nicht trägt |
|---|---|
| Andere Version einbinden | Die Versionssperre führt nach `QUARANTINED`, `DISCARD` gelingt dann. Das braucht eine Umsetzung, die niemand will, eine Person genügt, und ein ungeklärter Aufruf bleibt offen |

**F-10,** (3), am Ende: „Ein laufender Bestandslauf endet `INCOMPLETE`. Eine beendete Übernahme ist nach SPEC-679 Nr. 2
auditiert, ohne `orderId`. Die erste Bestätigung ändert `version` nicht.“

**Vertragsfälle und Mutationen zu F-1 bis F-4, F-7 und F-8:**

| Fall | Ergänzung | Mutation |
|---|---|---|
| `PRV-CT-202` | Brauchbarer Connector, je einzeln: zurückgehaltener Entzug ohne Auftrag, `REMOVE` ohne Freigabe, `RECONCILING` mit Frist: `BINDING_IN_USE`. `RETRYABLE` hinter einem Aufruf ohne Frist, ohne `PTC-CT-15`: zulässig | Ein Entzug ohne Auftrag hindert nicht; ein Entzug hinter einem Aufruf ohne Frist hindert auf Dauer |
| `PRV-CT-202` | Neu gestartete Instanz vor ihrer ersten Übergabe: `BINDING_IN_USE`. Der Rest nennt je Lauf den Grund; er ändert sich zwischen P1 und P2: `OBJECT_VERSION_CONFLICT` | Fehlende Übergabe gilt als unbrauchbar; Grund fehlt im Rest |
| `PRV-CT-202` | Ein Bedarf entsteht gleichzeitig, beide Reihenfolgen: `BINDING_IN_USE` oder `BINDING_NOT_ACTIVE` für den Bedarf | Bindung nicht gesperrt: Bedarf an einer stillgelegten Bindung |
| `PRV-CT-203` | Neue Bindung mit derselben nachgewiesenen `coordinationRef` vor dem Ende der Frist: `BINDING_OVERLAP`; eine schon freigegebene läuft weiter | Koordination hebt den belegten Bereich auf |
| `PRV-CT-203` | Ende der Frist ohne weitere Freigabe und ohne Umsetzung: Nach einem Arbeitslauf steht keine Angabe mehr, auch nicht in einem Auftrag | Angaben bleiben bis zur nächsten Freigabe; `operations` bleibt gefüllt |
| `PRV-CT-203` **[Satz]** | Verschiedene Werte: Der zweite Aufruf ersetzt den ersten und liefert `false` | Verschiedene Werte geben den Bereich frei |

## Antworten auf die Schwerpunkte

1. **Befund und eigene Operation:** Der Befund trägt, bis auf F-9. Eine kleinere Lösung reicht nicht: `DISCARD` für
   wartende Aufträge löst den ungeklärten Aufruf nicht, und `retireBinding` kennt weder den Rest noch zwei Personen.
2. **Sicherheit:** Still endet kein Entzug; Meldung und Audit bestehen. Leichtfertig ginge es mit F-1 und F-2. Die
   Umgehung über einen absichtlich entfernten Connector bleibt möglich, verlangt aber den Betreiber und zwei Personen.
   Sie muss sichtbar sein. Verglichen mit heute ist das nicht schwächer (F-9).
3. **Wettlauf:** Ein laufender Aufruf sperrt, ein geänderter Rest beginnt neu, ein wiedergekehrter Connector wird beim
   zweiten Aufruf erneut geprüft. Offen ist der neue Bedarf (F-8).
4. **Ungeklärter Aufruf:** Nach `lateEffectBound` ist der Bereich frei. Die Angabe nennt die Höchstdauer möglicher
   Wirkung, und für frühere Bereiche von `iam` gilt dieselbe Regel, auch ohne Lesen. Offen ist `coordinationRef` (F-3).
   Der Satz zur zweiten Frage trägt mit F-6.
5. **Restore, Löschpflicht, Angaben:** Der Restore ist richtig: Rest und Bindung kommen zurück, die erste Bestätigung
   nicht. Der Rest enthält nur Zahlen, einen Prüfwert über interne Kennungen und die Person. Die Löschpflicht hält der
   Entwurf erst mit F-4.
6. **Zusammenspiel:** Kein Widerspruch zu den genannten Entscheidungen; es fehlen zwei in der Tabelle (F-11). `iam` ist
   unverändert: eigene Abweisung, keine neue Ableitung, kein neuer Eintrag im Verzeichnis.
7. **Wortlaut:** Die Ankerstellen bestehen. `PRV-CT-202`, `PRV-CT-203`, `THR-517`, `SEC-538` und `BINDING_ABANDON` sind
   frei. Die vorhandenen Mutationen werden rot.
8. **Fragen:** Verständlich, und die Trennung ist sauber: Die erste ändert kein Lastenheft, weil das Aufgeben eines
   Entzugs durch eine berechtigte Entscheidung dort schon vorkommt. Die Korrekturen stehen unter F-5 und F-6. Der Satz
   nennt keine Technik.

## Negativbefunde

- Kein Spec-Text des Entwurfs nennt eine ADR oder einen Slice.
- Die Zustandsübergänge in SPEC-119 Nr. 3 sind vollständig; `IN_PROGRESS` fehlt zu Recht.
- `HELD` ist abgedeckt: Unter der Restore-Sperre weist der Aufruf ab.
- Eine Bindung ohne Klassen bleibt bei der gewöhnlichen Stilllegung.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 8, davon 6 blockierend |
| LOW | 3 |
| INFO | 0 |

## Verdikt

**Nicht vorlagereif, bis F-1 bis F-6 eingearbeitet sind.** Mit den Wortlauten oben ist sie es ohne zweite Runde. F-7 und
F-8 gehören in denselben Durchgang. Die Entscheidung selbst trägt: sperren, Rest zeigen, zwei Personen, Bereich bis zum
Ende möglicher Spätwirkung belegt.

## Nachtrag: Delta `435ca6cb1..094158d7f`

Gelesen ist allein die Änderung dieser Datei, dazu die Regeln, auf die sie sich stützt. Ausgeführt ist kein Fall.

**Befunde F-1 bis F-11:** erledigt. Die Abweichungen tragen:

| ID | Abweichung | Urteil |
|---|---|---|
| F-3 | Die Ausnahme gilt auch für die Nachfolgerin, auch über mehrere Ablösungen | Richtig: Sonst hielte die Stilllegung eine schon laufende koordinierte Bindung auf. Der Speicherort trägt nicht, siehe N-1 |
| F-7 | `FOUR_EYES_VIOLATION` allein bei demselben Wert; der Wert ist gespeichert | Richtig, schließt die Sackgasse für beide Personen |
| F-10 | Übernahme ohne `orderId` und `code`; Datenfluss und Annahme in der Zeile des Bedrohungsregisters | Richtig |
| F-11 | Bestätigung bei verlorener Kennung, außer in `QUARANTINED` | Richtig, folgt „noch ausführbar“ |

**Ergänzungen des Architect:**

- **Audit:** `connectorReason` an `ABANDONMENT_STATED` und `BINDING_ABANDONED` trägt. Dass auch die erste Feststellung
  `LATE_EFFECTS_EXCLUDED` auslöst, verlangt das neue Kriterium („beide sind auditiert“).
- **Sperrreihenfolge:** Sperrzeile vor Zielbindung passt zu SPEC-675 Nr. 3 d). Der Arbeitslauf entfernt allein und
  braucht die Sperrzeile nicht.
- **Auslöser des Endes:** trägt, auch wenn eine andere Freigabe die Einträge schon entfernt hat.
- **„Allein“ wegen eines offenen Aufrufs:** Die Lesart ohne die manuelle Sperre ist nötig, weil sie immer besteht.
- **Erste Feststellung:** Der Speicherort trägt, auch nach einem Neustart.
- **[Satz]:** Die Kennzeichnung ist vollständig.
- **Speicherort der Ausnahme:** trägt nicht, siehe N-1.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM, blockiert | Der Eintrag der stillgelegten Bindung nennt `holder` und `binding_id` koordinierter Bindungen, auch anderer Mandanten. Wird ein solcher Mandant gelöscht, bleiben beide stehen, ohne Frist auf Dauer. Verlangt ist, alle Daten des Mandanten zu entfernen; bestehen bleibt er allein als Mandantensatz und im Audit. Den vorhandenen Weg gibt es, er greift hier nicht: `releaseInstallationRecords` entfernt Zeilen mit dem Mandanten als `holder` und lässt die anderer Mandanten unberührt | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c), SPEC-301 Nr. 5 b), SPEC-440 Nr. 6 m) | Entwurf zu SPEC-679 Nr. 3, `blf_installation_prov_area` | ja, `PRV-CT-203` | Fremde Kennung überdauert ihren Mandanten |

**Preisgabe an einen anderen Mandanten:** keine. Die Tabelle verlässt die Bibliothek allein nach SPEC-675 Nr. 3 e), und
kein Port, Fehler oder Audit nennt die Angabe. Eine solche Aufzeichnung der Installation lässt
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) zu. N-1 betrifft allein das
Löschen.

**Korrektur zu N-1:** keine Kennung speichern, sondern die Reihenfolge der Freigaben. Dann ist nichts zu bereinigen, der
Löschlauf bleibt unverändert, und die Nachfolgerin ist ohne Suche über mehrere Ablösungen erkannt.

SPEC-679 Nr. 3, statt des Satzes zu `holder` und `binding_id`:

> `blf_installation_prov_area` führt an jedem Eintrag `approval_seq` und an einem Eintrag einer mit Rest stillgelegten
> Bindung zusätzlich `abandon_seq`, sonst leer. Beide sind Nummern aus `last_seq` der Zeile in
> `blf_installation_prov_lock`; wer eine vergibt, erhöht `last_seq` unter dieser Sperre um eins. Eine Bindung erhält
> `approval_seq` mit ihrer ersten Freigabe, für `iam` mit ihrer ersten Übergabe. Eine neue Fassung, eine Nachfolgerin
> (SPEC-675 Nr. 7 a)) und ein Ersatz (SPEC-357 Nr. 4) übernehmen sie. Kein Eintrag nennt eine andere Bindung oder deren
> Mandanten.

SPEC-675 Nr. 7 f) (4), nach „auch über mehrere Ablösungen“:

> ; sie war es, wenn `approval_seq` ihrer Einträge kleiner ist als `abandon_seq` des belegten (SPEC-679 Nr. 3)

Im Aufwand der Konsequenzen: „zwei Nummern am Eintrag des Bereichs und ein Zähler an der Sperrzeile“ statt „eine Angabe
am Eintrag des Bereichs“.

`PRV-CT-203`, unter „Koordination“ ergänzen:

> Der Mandant der koordinierten Bindung wird vor dem Ende der Frist gelöscht: Danach nennt keine Zeile der Tabellen
> `blf_installation_prov_` seine `tenantId` oder `bindingId`; der belegte Eintrag besteht unverändert, und die Freigabe
> einer dritten Bindung bleibt `BINDING_OVERLAP`.

| Mutation | Rot in |
|---|---|
| Der Eintrag nennt die koordinierte Bindung und ihren Mandanten | `PRV-CT-203` |
| Eine neue Fassung oder eine Nachfolgerin erhält eine neue `approval_seq` (je eine) | `PRV-CT-203` |

**Verdikt nach dem Delta:** Vorlagereif, sobald N-1 mit diesem Wortlaut eingearbeitet ist; eine weitere Runde braucht es
nicht. Am Stand `094158d7f` noch nicht. Für die beiden Fragen an den Operator ändert N-1 nichts.

**Nachschau zu N-1, Delta `094158d7f..d39501160`:** N-1 ist erledigt, beide Zusatzfälle sind geschlossen. Keine laufende
koordinierte Bindung wird zu Unrecht gesperrt: Ohne Eintrag schreibt eine Bindung schon heute nicht (`PRV-CT-137`), und
Einträge, Nummern und Zähler kommen aus derselben Sicherung zurück. Offen bleibt derselbe Fall über Klassen: Eine
Ablösung nimmt am selben Teil eine Klasse hinzu, die der belegte Bereich führt und die beide bisher trennte (SPEC-675
Nr. 3 a)); sie behielte die alte Nummer. „Bisherigen“ lässt außerdem frühere Bereiche von `iam` zu. Wortlaut in
SPEC-679 Nr. 3, statt des Satzes „Eine neue Nummer erhält dagegen …“:

> Eine neue Nummer erhält dagegen ein Eintrag, dessen Bereich in keinem geltenden der Bindung oder ihrer Vorgängerin
> liegt, ein früherer (`former`) zählt dafür nicht, der eine Klasse ohne Vorgängerklasse (SPEC-675 Nr. 7 a)) führt,
> dessen `coordination_ref` sich geändert hat oder den der Abgleich nach SPEC-428 Nr. 1 anlegt.

`PRV-CT-203`, bei „Je einzeln nach der Stilllegung“: „eine Ablösung nimmt am selben Teil die Klasse des belegten
Bereichs hinzu: `BINDING_OVERLAP`, die Vorgängerin läuft weiter; eine, die allein eine Klasse umbenennt, gelingt“.
Mutation: „Eine hinzugekommene Klasse behält die frühere `approval_seq`“. Damit ist die ADR vorlagereif.

## Nachtrag: Übernahme gegengelesen (`de8f87882`, `3fbbf5f40`, `12cde2d15`)

Die Zitate des Entwurfs sind maschinell gegen die Spezifikation verglichen, ohne Zeilenumbrüche und Auszeichnung; alle
übrigen Stellen sind gelesen. Ausgeführt ist kein Fall.

1. **Übernahme: vollständig und wortgleich.** Das gilt für das Lastenheft 0.128.0 mit Satz und Kriterium und für die
   Spezifikation samt `PRV-CT-202` und `PRV-CT-203`. Kein **[Satz]**, kein Verweis auf eine ADR oder einen Slice kam in
   die Spec-Straten. Der Wortvergleich zeigt keinen verlorenen Text. Die ADR ist gegenüber `5bf11358c` allein in Status,
   Übernahmevermerk mit den eigenen Ergänzungen und Geschichte geändert. Die Erwartung zu `SEC-538` trägt: Jede Aussage
   hat eine Prüfung in einem der beiden Fälle.
2. **`ResourceView`: richtig wiederhergestellt.** Die Zeile gleicht der am Vorgänger von `74394ec59`.
   [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) fügt dort allein zwei Felder ein und streicht
   keines. Der Wortvergleich von `74394ec59` zeigt keine weitere verlorene Zeile.
3. **`inSync` nach `abandonBinding`: folgt aus dem angenommenen Text, keine neue Entscheidung.** Die ADR gibt den Rest
   auf. Für einen aufgegebenen Entzug setzt SPEC-677 Nr. 7 a) das Kennzeichen, und mit ihm ist `inSync` falsch
   (SPEC-675 Nr. 5 f)). Es endet allein mit einem Lesen, und nach der Stilllegung liest niemand mehr. Ohne den Satz
   bliebe ein Fall unklar: Bei einem zurückgehaltenen Entzug oder einem Löschen ohne Freigabe kann das letzte Lesen dem
   Sollzustand entsprochen haben; sobald die Ressource nicht mehr offen ist, läse sich `inSync` als wahr.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-2 | LOW | SPEC-675 Nr. 7 f) sagt nicht ausdrücklich, dass die Stilllegung mit Rest das Kennzeichen setzt | SPEC-675 Nr. 5 f), SPEC-677 Nr. 7 a) | SPEC-675 Nr. 7 f) (3) | ja, `PRV-CT-202` | Folgestelle |

**Wortlaut zu N-2,** SPEC-675 Nr. 7 f) (3), nach „Kein Entzug und keine Behandlung steht mehr aus.“:

> Jede Ressource, die dabei offen war, trägt danach das Kennzeichen eines aufgegebenen Entzugs (SPEC-677 Nr. 7 a)). Weil
> niemand mehr liest, endet es allein mit der Ressource; `inSync` bleibt falsch.

`PRV-CT-202`, am Ende von „Mit Rest“:

> `inSync` ist danach an beiden falsch, auch nach einem Neustart. Eigener Lauf: verwaist mit `REMOVE` ohne Freigabe, das
> letzte Lesen entsprach dem Sollzustand: nach der Stilllegung `inSync` falsch.

Mutation: „Die Stilllegung mit Rest setzt das Kennzeichen nicht“, rot in `PRV-CT-202`.

Die Spezifikation ist fortschreibbar; die ADR bleibt unverändert. Der Satz gehört als Klarstellung in ihre Historie.

**Verdikt:** Die Übernahme ist in Ordnung. N-2 blockiert nicht.

**Klarstellung `8b46cedf9` (SPEC-675 Nr. 5 d) (4)), mitgelesen:**

- **Wieder hinzufügen: folgt aus dem angenommenen Text.** Bis `ADOPTED` bleibt hinzuzufügen, was die Freigabe ausweist.
  Ein ausgewiesenes, seither fehlendes Mitglied ist damit hinzuzufügen und nicht „bestätigt und fehlend“, also keine
  Abweichung nach SPEC-677 Nr. 7 c). Der Satz ist nötig: Als Abweichung mit der Antwort `REPORT_ONLY` würde es nie
  hinzugefügt, und der Abschluss nach (5) bliebe aus.
- **Nicht ausgewiesenes Mitglied im Ziel:** Es ist eine Abweichung und wird vorgelegt. Mit `REPORT_ONLY` endet die
  Übernahme mit `ADOPTED`: (5) verlangt die Wirkungen der Freigabe, und seine Abwesenheit ist keine davon. Sie hängt
  dann nicht. Der Text sagt das aber nicht, und bei `RESTORE` oder `RESTRICT` ist das Ende offen, siehe N-3.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-3 | MEDIUM, blockiert nicht | Drei Lücken in der Klarstellung. **Antwort:** `RESTORE` und `RESTRICT` machen das nicht ausgewiesene Mitglied nach SPEC-677 Nr. 7 d) zu entfernen und legen einen Auftrag an. Die Freigabe deckt ihn nicht; ob er die Übernahme anhält, ist offen. **Abschluss:** Weist die Freigabe die vollständige Zielmenge aus, lässt sich „alle Wirkungen“ als genau diese Menge lesen; dann schlösse die Übernahme nie ab. **Umfang:** Genannt sind allein Mitglieder; ein ausgewiesener Eintrag oder Feldwert, der seither fehlt, ließe sich im Umkehrschluss als Abweichung lesen | SPEC-675 Nr. 5 c) (3) und d) (5), SPEC-677 Nr. 7 d), SPEC-679 Nr. 1 | SPEC-675 Nr. 5 d) (4) | ja, `PRV-CT-177` | Ende nicht festgelegt |

**Wortlaut zu N-3,** statt der beiden ergänzten Sätze ab „Hinzuzufügen ist auch …“:

> Hinzuzufügen ist auch ein ausgewiesenes Mitglied, ein ausgewiesener Eintrag oder Feldwert, der bei der Freigabe schon
> vorhanden war und seither fehlt oder ersetzt ist; bis `ADOPTED` ist das keine Abweichung nach SPEC-677 Nr. 7 c). Ein
> nicht ausgewiesener, seither hinzugekommener Inhalt ist eine Abweichung und hindert `ADOPTED` nicht. Die Übernahme
> entfernt ihn nicht (c) (3)): Solange ihre Absicht offen ist, wirkt jede Antwort des `DriftHandler` wie `REPORT_ONLY`.
> Nach `ADOPTED` legt die nächste Bestandsaufnahme ihn erneut vor, und dann gilt SPEC-677 Nr. 7 d).

Auch das ist keine neue Entscheidung: c) (3) lässt ohne neue Freigabe keine weitere Wirkung zu, `RESTORE` autorisiert
keine Übernahme und keine unzulässige Änderung, und jede Bestandsaufnahme fragt erneut (SPEC-679 Nr. 1). Eine
Schutzmaßnahme gegen den Inhalt bleibt unberührt; sie beendet die Übernahme mit einer neuen Sollversion.

`PRV-CT-177`, statt des Satzes zu y:

> In eigenen Läufen fügt der Test y hinzu, das die Freigabe nicht ausweist, Antwort `REPORT_ONLY`, `RESTRICT` und
> `RESTORE`: Kein Aufruf und kein Auftrag entfernt y, `ADOPTED` folgt. Danach Bestandsaufnahme mit `RESTRICT`: ein
> Entzug von y. Ein ausgewiesener vorhandener Feldwert wird geändert: Die Übernahme setzt ihn wieder, ohne Vorlage.

Mutationen, rot in `PRV-CT-177`: „y hindert `ADOPTED`“, „`RESTRICT` legt während der Übernahme einen Auftrag an“, „Ein
geänderter ausgewiesener Feldwert gilt als Abweichung“.

**Verdikt dazu:** Der Satz zum Wiederhinzufügen stimmt. N-3 gehört in dieselbe Stelle, bevor die Antwort an Open PAM die
Abweichungen zusagt; die Frage selbst ist mit Ja zu beantworten.

**Berichtigung zu N-3, Schutzmaßnahme (Hinweis des Architect):** Der Widerspruch besteht. Lebt schon vor der Übernahme
eine Schutzmaßnahme gegen den hinzugekommenen Inhalt z, ist er nach SPEC-677 Nr. 7 f) nie eine Abweichung und wird nicht
vorgelegt; mein Wortlaut und der Satz „Eine Schutzmaßnahme gegen den Inhalt bleibt unberührt …“ übersahen das. Der
Vorschlag, den Auftrag für z abweisen zu lassen, trägt nur teilweise: Ein schon offener einschränkender Auftrag nähme z
nach SPEC-677 Nr. 7 b) ungedeckt mit, und ob die Übernahme anhält oder abschließt, hinge davon ab, welches Lesen z
zuerst zeigt. Empfohlen ist deshalb der Weg, den SPEC-675 Nr. 5 d) für den Bedarf mit `ABSENT` schon geht: z hält die
Übernahme nicht an, die Schutzmaßnahme ist bis dahin `PROTECTIVE_MEASURE_BLOCKED`, und mit `ADOPTED` entsteht der
Entzug ohne Vorlage und ohne neue Freigabe. SPEC-677 Nr. 7 f) und SPEC-679 Nr. 1 verweisen darauf, letztere außer für
`iam`. `PRV-CT-177` erhält eigene Läufe dazu. N-3 bleibt MEDIUM und blockiert nicht.

**Mitgelesen:** `4c16e183c` übernimmt N-2 wie vorgeschlagen. `0926afb46` (SPEC-402 Nr. 7 f)) folgt aus der allgemeinen
Regel derselben Stelle, ohne Befund; die offene Frage in §6 und Zelle D2 von `slice-696` sind damit beantwortet und dort
nachzuziehen.

# ADR-0195: Die Zielbindung nennt freigegebene Operationen, die mangels Nachweis nicht laufen

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i),
[ADR-0186](0186-schutz-der-teile-beim-schreiben.md),
[ADR-0192](0192-wirksame-freigabe-einer-zielbindung-erkennen.md),
[ADR-0193](0193-anfangsgeheimnis-bei-der-anlage.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und Nr. 5 a), b),
f), [SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 e),
Nr. 7 a) und Nr. 8 e),
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Jede Klasse einer Zielbindung sagt mit `released`, welche Operationen die Fachdomäne freigibt. Ob der Connector sie
nachweislich sicher ausführt, ist eine zweite Frage. Seit ADR-0193, Teil B, fällt die Antwort öfter negativ aus: Ohne
Nachweis legt die Bibliothek nichts an, und eine Änderung, die etwas Unbeteiligtes verlieren kann, läuft nicht.

**Wer die Bindung freigibt, sieht das nicht.** Er liest `released = true` für die Anlage und erfährt erst an einem
Auftrag in `QUARANTINED`, dass nichts angelegt wird. Geprüft:

| Stelle | Was sie zeigt |
|---|---|
| `classes` der Vorlage | `released`, nicht den Nachweis |
| `unguardedClasses` | Klassen mit `partField`, deren Umfang sich vor dem Schreiben ändern kann, nicht einzelne Operationen |
| `initialSecretClasses` | Klassen mit Anfangsgeheimnis, ausdrücklich auch ohne Nachweis |
| `findings` und Bericht der Initialisierung | `CAPABILITY_MISSING` allein, wenn für den ganzen `configurationDigest` jeder Nachweis fehlt oder die Bindung nach einem Restore wartet |
| `approveBinding` | Gelingt; allein ein nicht lesbares Feld und eine nicht genannte offene Klasse weist es ab |
| `openOrders` | Den Code am Auftrag, also zu spät |

Die externe Fachdomäne Open NET bittet um eine Angabe je Ressourcenklasse, die die freigebende Person sieht. Nach ihrer
Kenntnis der Dokumentation, ungetestet, kann OVN bedingt anlegen, SR Linux über gNMI nicht; über NETCONF ist es offen.

**Freigeben statt sperren ist keine Option dieser ADR.** Das
[Lastenheft](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) entscheidet es:

- i): „nicht unterstützte oder nicht sicher ausführbare Operationen werden vor dem Schreiben abgewiesen“; die einzige
  Ausnahme mit Freigabe gilt allein für Entzüge, „jede andere Änderung wird abgewiesen“;
- Kriterium „Negative (Capability)“: Bei einer nicht nachgewiesenen Zielfähigkeit „erfolgt kein Schreibaufruf, außer
  einem Entzug nach i)“;
- h): „Fremdbestand bleibt unverändert, solange keine zulässige Übernahme erfolgt ist“;
- f): Manuelle Entscheidungen „umgehen keine Schutzgrenzen“.

Eine Freigabe trotz fehlenden Nachweises bräuchte eine Änderung des Lastenhefts. Die Angabe selbst braucht keine: Sie
macht sichtbar, was schon gilt.

**Jetzt entscheiden:** `TargetBinding` ist ein öffentlicher Typ. Ein Feld gehört vor den ersten Signaturstand von
`blf-provisioning-api`.

## Entscheidung

Wir wählen: **Beim Vorlegen trägt die Bibliothek je Klasse die freigegebenen, aber nicht nachgewiesenen Operationen in
die Bindung ein. Die zweite Person gibt die Liste mit frei.**

1. **Liste.** `unprovenOperations` nennt je Klasse jede Operation mit `released = true`, die nicht nachgewiesen ist,
   auch eine, die der Connector gar nicht kennt. Der Aufrufer kann sie nicht vorgeben. `released` heißt damit: von der
   Fachdomäne gewollt; die Liste sagt, was davon nicht läuft.
2. **Freigabe bleibt möglich.** Eine genannte Operation hindert sie nicht. Alles andere läuft. Ist ein Entzug genannt
   und an einer Ressource fällig, warten dort auch Erweiterungen und neutrale Änderungen, bis er erledigt oder verworfen
   ist.
3. **Die Liste stimmt bei der Freigabe nicht mehr,** weil ein Nachweis entfallen oder hinzugekommen ist: Die Freigabe
   wird abgewiesen, und es braucht eine neue Vorlage. Niemand gibt eine Liste frei, die zu wenig nennt oder etwas
   anhält, das laufen könnte.
4. **Ein Nachweis kommt hinzu,** nach der Freigabe: Anlegen, Erweitern und neutrale Änderungen laufen erst nach einer
   neuen Vorlage und Freigabe. Was als „läuft nicht“ freigegeben ist, beginnt nicht von selbst. Ein Entzug braucht keine
   neue Freigabe. Steht sein Auftrag schon in `QUARANTINED`, nimmt die Fachdomäne ihn wieder auf.
5. **Ein Nachweis entfällt nach der Freigabe:** Die Operation läuft wie bisher nicht mehr. Neu ist, dass die Bindung es
   zeigt: `findings` und der Bericht der Initialisierung nennen `CAPABILITY_MISSING`. Die Bindung bleibt `ACTIVE`, die
   Liste ändert sich nicht.

**Nicht in der Liste** steht die Übernahme eines vorhandenen Objekts. Sie ist keine Operation mit `released`. Ohne
nachgewiesene stabile Kennung antwortet `adopt` sofort mit `CAPABILITY_MISSING`. Braucht eine Übernahme eine genannte
Operation, etwa zum Ändern eines Felds, sendet ihr Auftrag nichts und steht mit diesem Code in `QUARANTINED`; das fremde
Objekt bleibt unverändert.

**Verhältnis zu `unguardedClasses`:** Beide Listen gelten nebeneinander. Dort laufen allein Entzüge, auch wenn hier
nichts steht. Hier fehlt eine einzelne Operation, auch wenn sie ein Entzug ist. Wer freigibt, liest beide.

**`iam`** bleibt unverändert: Die Liste ist leer; dort gelten die Belege je Ziel.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist. Es verlangt schon, dass ohne Nachweis nicht angelegt wird,
auch nicht mit ausdrücklicher Freigabe.

**Technik:** Soll eine Zielbindung vor der Freigabe zeigen, welche freigegebenen Vorgänge an diesem Ziel nicht laufen,
weil der Connector ihre Sicherheit nicht nachgewiesen hat?

- **Ja (Empfehlung):** Wer die Bindung freigibt, sieht zum Beispiel „Anlegen läuft hier nicht“. Alles andere läuft.
  Nur wenn an einem Konto ein Entzug ansteht, der hier nicht läuft, warten dort auch neue Rechte. Kommt der Nachweis
  später hinzu, beginnt das Anlegen erst nach einer neuen Freigabe. Ein Entzug braucht keine; einen schon liegen
  gebliebenen nimmt die Fachdomäne wieder auf. Fällt ein Nachweis nachträglich weg, zeigt die Bindung das an.
- **Nein:** Die Bindung sieht aus, als liefe alles. Dass etwas nicht läuft, zeigt erst ein liegen gebliebener Auftrag.
  Eine spätere Ergänzung änderte die veröffentlichte Schnittstelle.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bleibt so; die Dokumentation des Connectors nennt es | Nichts zu bauen | Die freigebende Person sieht es nicht; `released` verspricht, was nicht läuft |
| B — Die Freigabe scheitert, solange eine freigegebene Operation nicht nachgewiesen ist; die Fachdomäne setzt `released` auf falsch | Kein neues Feld; `released` stimmt immer | Eine neue Fassung darf Klassen nicht ändern: Jeder spätere Nachweis bräuchte eine Ablösung der ganzen Bindung. Die Fachdomäne müsste die Nachweise der Umgebung kennen. Ein fehlender Nachweis hielte alles auf, auch Entzüge |
| C — Allein ein Code in `findings` und im Bericht | Kein Feld in `TargetBinding` | Sagt nicht, welche Klasse und Operation; ist nicht Teil dessen, was freigegeben wird |
| D — Liste allein als Anzeige; ein hinzukommender Nachweis wirkt sofort | Eine Prüfung weniger | Die freigegebene Liste stimmt dann nicht mehr, und das Anlegen beginnt, ohne dass jemand es so freigegeben hat |
| **E — Liste je Klasse und Operation in der Vorlage, Wirkung an die Freigabe gebunden (gewählt)** | Wer freigibt, sieht genau, was nicht läuft; gleiche Regel wie bei `unguardedClasses` | Ein Feld und ein kleiner Typ mehr; ein neuer Nachweis braucht eine neue Freigabe |

Anlegen ohne Nachweis nach ausdrücklicher Freigabe ist keine dieser Optionen, siehe Kontext.

## Konsequenzen

- Positiv: Kein Vorgang ist zugleich freigegeben und ohne sichtbaren Hinweis gesperrt.
- Negativ, akzeptiert: Aufträge, die wegen einer genannten Operation in `QUARANTINED` stehen, laufen nach der neuen
  Freigabe, ein Entzug nach dem Eintreffen seines Nachweises, nicht von selbst. Die Fachdomäne nimmt sie wieder auf oder
  leitet neu ab, wie bei `unguardedClasses`.
- Negativ, akzeptiert: Ein Bedarf, der eine genannte Operation braucht, wird weiter erfasst; er ist fachlich gültig. Die
  Fachdomäne liest die Liste vorher aus `binding`.
- Negativ, akzeptiert: Die Liste nennt nicht, welcher Vertragsfall fehlt. Das steht im Nachweis des Connectors.
- Negativ, akzeptiert: `CAPABILITY_MISSING` in `findings` sagt nicht, ob ein Nachweis für alles oder für eine einzelne
  Operation fehlt. Am Auftrag ist es zu unterscheiden: `RETRYABLE` im ersten Fall, `QUARANTINED` im zweiten.
- Aufwand: ein Feld in `TargetBinding`, ein kleiner Typ, eine Prüfung bei der Freigabe, eine vor dem Schreibaufruf, ein
  Befund und ein Vertragsfall. Connectoren ändern sich nicht.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Liste vollständig, Teil der Freigabe, Folgen bei hinzukommendem und entfallendem Nachweis | `PRV-CT-167` in `make contract-test` |
| Form der öffentlichen Typen | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Im Wortlaut weicht er nicht ab;
ergänzt sind Rückverfolgbarkeit und Historie.

Ein neuer Fehlercode oder ein neues Audit-Ereignis entsteht nicht.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `initialSecretClasses` das Feld
`unprovenOperations: List<ClassOperations>`, dazu der Typ und der Absatz:

```text
ClassOperations { class: Text, operations: Set<Operation> }
```

> `unprovenOperations` nennt aufsteigend nach `class` jede Klasse der Bindung mit mindestens einer Operation, die
> `released` trägt und für den vorgelegten `configurationDigest` nicht nachgewiesen ist (SPEC-678 Nr. 2), und diese
> Operationen, auch wenn der Deskriptor sie nicht nennt. Ob eine Klasse in `unguardedClasses` steht, ändert daran
> nichts. Die Bibliothek trägt die Liste beim Vorlegen ein; eine Angabe des Aufrufers bleibt ohne Wirkung.
> Für `iam` ist sie leer.

**SPEC-675 Nr. 5 a),** der Satz zu den Listen der Bibliothek beginnt:

> `unguardedClasses`, `initialSecretClasses` und `unprovenOperations` bestimmt die Bibliothek je Vorlage neu; eine
> andere Liste ist […]

**SPEC-675 Nr. 5 b),** nach „Eine genannte Klasse, deren Nachweis inzwischen vorliegt, hindert die Freigabe nicht.“:

> Außer für `iam` ist die Freigabe auch `CAPABILITY_MISSING`, wenn `unprovenOperations` nicht mehr stimmt: Eine
> Operation mit `released` ist nicht nachgewiesen und nicht genannt, oder eine genannte ist inzwischen nachgewiesen. Sie
> verlangt dann eine neue Vorlage; eine geltende Fassung läuft weiter. Eine genannte Operation ohne Nachweis hindert die
> Freigabe nicht.

**SPEC-675 Nr. 5 f),** in der Aufzählung der Befunde zur eingebundenen Umsetzung, nach „bei fehlendem Nachweis für den
freigegebenen `configurationDigest`“:

> oder für eine Operation mit `released`, die `unprovenOperations` der geltenden Fassung nicht nennt,

**SPEC-677 Nr. 2 e),** nach dem Satz „`adopt` zu einer Ressource dieser Klasse ist `CAPABILITY_MISSING`, […]“ und den
Folgesätzen zur offenen Übernahme:

> Nennt `unprovenOperations` der geltenden Fassung die Operation für die Klasse, ist ein erweiternder und ein neutraler
> Schreibaufruf damit `CAPABILITY_MISSING`, auch wenn der Nachweis inzwischen vorliegt; ein einschränkender ist es nur
> ohne Nachweis. Bei einem gemischten Auftrag gilt das je Operation: Er sendet und verifiziert zuerst die
> einschränkenden, soweit sie nachgewiesen sind, und geht danach mit `CAPABILITY_MISSING` nach `QUARANTINED`. Enthält
> der Auftrag einer Übernahme eine Operation, die danach oder mangels Nachweis `CAPABILITY_MISSING` ist, sendet er
> nichts, auch nichts Einschränkendes, und geht mit diesem Code nach `QUARANTINED`.

**SPEC-677 Nr. 7 a) und Nr. 8 e):** „wegen `unguardedClasses`“ heißt „wegen `unguardedClasses` oder
`unprovenOperations`“; ebenso bei `PROTECTIVE_MEASURE_BLOCKED` in SPEC-681.

**SPEC-428 Nr. 1,** `bindingFindings`, in der Aufzählung zu `CAPABILITY_MISSING` nach „ein fehlender Nachweis für den
`configurationDigest`“:

> , ein nach der Freigabe entfallener für eine einzelne Operation (SPEC-675 Nr. 5 f))

**SPEC-681,** `CAPABILITY_MISSING`, Auslöser ergänzt um: „Freigabe einer Vorlage, deren `unprovenOperations` nicht
mehr stimmt (SPEC-675 Nr. 5 b))“ und „erweiternder oder neutraler Aufruf mit einer Operation in
`unprovenOperations` (SPEC-677 Nr. 2 e))“.

**SPEC-682,** Vorspann, nach „Ebenso ist `inventory = COMPLETE` nachgewiesen.“:

> Ebenso ist jede Operation mit `released` nachgewiesen.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-167` | e), i), Negative (Capability) | Fake-Connector mit zwei Klassen, alle Operationen mit `released`. An k1 fehlt der Nachweis für `CREATE`, `ADD_MEMBER` und `REMOVE_MEMBER`, an k2 keiner; k1 nennt eine weitere Operation mit `released = false` ohne Nachweis. **Vorlage:** `unprovenOperations` nennt allein k1 mit genau den drei, auch wenn der Aufrufer anderes angibt; die zweite Person liest sie unter `proposed`. Dasselbe, wenn der Deskriptor `CREATE` nicht nennt und wenn k1 auch in `unguardedClasses` steht. **Freigabe** gelingt: `CREATE` und `REMOVE_MEMBER` an k1 ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, `UPDATE` an einer anderen Ressource von k1 und `CREATE` an k2 laufen; ein `UPDATE` an der Ressource mit dem offenen Entzug wartet. **Nachweise kommen hinzu,** gleiche Version und Konfiguration: der Auftrag mit `REMOVE_MEMBER` läuft nach `RESUME` ohne neue Freigabe, ein neuer sofort, `CREATE` und `ADD_MEMBER` weiter ohne Aufruf. Die sonst gleiche Vorlage ist eine neue Fassung mit leerer Liste; nach ihrer Freigabe läuft `CREATE` nach `RESUME`. Kommen sie zwischen Vorlage und Freigabe hinzu: `CAPABILITY_MISSING`, geltende Fassung unverändert; nach neuer Vorlage und Freigabe läuft `CREATE`. Dasselbe mit einer Konfiguration, für die bei der Vorlage jeder Nachweis fehlte: Die Liste nennt alle Operationen mit `released`, und bis zur Freigabe der neuen Vorlage läuft alles unter der geltenden. **Nachweis entfällt** zwischen Vorlage und Freigabe an k2: `CAPABILITY_MISSING`, geltende Fassung unverändert. Entfällt er nach der Freigabe: `ACTIVE`, Liste unverändert, `findings` und nach erneuter Initialisierung `bindingFindings` nennen `CAPABILITY_MISSING`, `CREATE` an k2 ohne Aufruf `QUARANTINED`, `UPDATE` läuft. Allein genannte Operationen ohne Nachweis: kein Befund. Feld mit `UNION`, `secret` und `grants`, `UPDATE` genannt, ein Eintrag entfällt: `CAPABILITY_MISSING` ohne Aufruf und genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert. Gemischter Auftrag einer Fachdomäne mit `RestoreHold`, `ADD_MEMBER` genannt: Der Entzug ist gesendet und verifiziert, danach `QUARANTINED`. Übernahme mit einem zu entfernenden und einem hinzuzufügenden Mitglied, `ADD_MEMBER` genannt: kein Aufruf, `QUARANTINED`. Fachdomäne `iam`: Liste leer |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Liste bleibt leer; nennt allein Operationen aus dem Deskriptor; übernimmt die Angabe des Aufrufers (je eine) | `PRV-CT-167` |
| Liste nennt auch Operationen mit `released = false`; lässt Klassen aus `unguardedClasses` weg (je eine) | `PRV-CT-167` |
| Genannte Operation hindert die Freigabe; sperrt die ganze Klasse (je eine) | `PRV-CT-167` |
| Freigabe prüft die Nachweise nicht erneut | `PRV-CT-167` |
| Freigabe gelingt, obwohl eine genannte Operation inzwischen nachgewiesen ist | `PRV-CT-167` |
| Hinzugekommener Nachweis lässt das Anlegen ohne neue Freigabe laufen; hält auch den Entzug auf (je eine) | `PRV-CT-167` |
| Geänderte Liste gilt als gleicher Inhalt und verwirft die Vorlage | `PRV-CT-167` |
| Entfallener Nachweis fehlt in `findings`; fehlt im Bericht; sperrt die Bindung (je eine) | `PRV-CT-167` |
| Abgewiesene Änderung eines geheimen Listenfelds bleibt ungemeldet | `PRV-CT-167` |
| Gemischter Auftrag sendet den Entzug nicht | `PRV-CT-167` |
| Übernahme sendet den nachgewiesenen Teil | `PRV-CT-167` |
| Genannte Operation steht dauernd als Befund in `findings` | `PRV-CT-167` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`released`, `OperationDecl`, `unguardedClasses`, `initialSecretClasses`, `CAPABILITY_MISSING`, `findings`,
`bindingFindings`, `BindingView`, `TargetBinding`, „nicht nachgewiesen“, „technische Grundlage“, „nicht sicher
ausführbar“, `PRV-CT-16` in Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-428` Nr. 1, `SPEC-675` Nr.
1, 3, 5 und 7, `SPEC-677` Nr. 1 und 2, `SPEC-678` Nr. 1 und 2, `SPEC-681`, `SPEC-682`, ADR-0186, ADR-0192 und ADR-0193.

Unverändert bleiben: die Bedingungen eines Nachweises (`SPEC-678` Nr. 2) und die Regeln der Ablösung (`SPEC-675` Nr. 7):
Die Nachfolgerin trägt die Liste ihrer eigenen Vorlage. Beim Ende des Kennzeichens nach einem Restore (`SPEC-675` Nr. 3
b)) zählt die Liste nicht zu den verglichenen Angaben, weil kein Aufrufer sie ändert.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass eine freigebende Person trotz der Liste von einer nicht laufenden Operation überrascht
  wurde.
- Eine Fachdomäne meldet ein Ziel, das den Nachweis für das Anlegen dauerhaft nicht erbringt und an dem angelegt werden
  muss. Das wäre eine Frage an das Lastenheft.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Rückmeldung der externen Fachdomäne Open NET. Das Review
  gemeinsam mit dem Entwurf der Spezifikation ist eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

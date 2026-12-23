# ADR-0192: An der Lesesicht erkennen, welche Vorlage einer Zielbindung zuletzt freigegeben wurde

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md),
[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5
(`BindingView`, a) und f)),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne ruft `approveBinding`, und die Antwort geht verloren. Eine Wiederholung mit derselben `commandId` klärt
den Ausgang (`SPEC-443` Nr. 5), gibt die Bindung aber frei, falls der erste Aufruf nicht gewirkt hat. Spricht inzwischen
etwas gegen die Freigabe, darf die Fachdomäne nicht wiederholen. Sie muss den Ausgang lesen können, auch nachdem eine
Sperre folgte. Die gültige Freigabe verantwortet sie selbst
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i)).

**Was `binding` heute zeigt:**

| Lage | Woran die Freigabe zu erkennen ist |
|---|---|
| Erste Freigabe, danach `blockBinding` oder Versionssperre | an `approvedBy`: `SPEC-675` Nr. 5 a) leert es allein beim Vorlegen. Dass eine Sperre es stehen lässt, folgt daraus, steht aber nirgends |
| danach erneut vorgelegt | nicht mehr: `approvedBy` ist leer |
| Neue Fassung neben einer `ACTIVE`-Bindung, danach gesperrt | nicht sicher: Mit der Sperre entfällt eine nicht freigegebene Fassung, und `approvedBy` nennt die frühere Freigabe, womöglich mit denselben Personen. Nach einem Restore darf auch der Inhalt gleich sein (`SPEC-675` Nr. 3 b)) |
| `version` | hilft nicht: Freigabe und Sperre erhöhen sie beide |

Das Lastenheft trägt die Ergänzung ohne Änderung: Sie macht eine schon festgeschriebene Tatsache lesbar. Rechte,
Freigaberegeln und Wirkung bleiben gleich.

## Entscheidung

Wir wählen: **`BindingView` nennt mit `approvedVersion` den Stand der Vorlage, deren Freigabe zuletzt gewirkt hat.**

1. **Wert.** `approvedVersion` ist gleich dem `expectedVersion` des wirksamen `approveBinding`. Stände einer Bindung
   werden nie doppelt vergeben (`SPEC-675` Nr. 5 a)); der Wert bezeichnet deshalb genau eine Vorlage.
2. **Bestand.** Allein eine wirksame Freigabe ändert ihn. Er übersteht Sperren, erneute Vorlagen, Ablösung und
   Stilllegung.
3. **Auswertung** für einen Aufruf mit `expectedVersion` v:

   | `approvedVersion` | vorgelegte Fassung mit Stand v | Ergebnis |
   |---|---|---|
   | gleich v | — | die Vorlage v ist freigegeben worden |
   | leer oder kleiner als v | vorhanden | nicht freigegeben; ein noch laufender Aufruf kann es noch tun |
   | leer oder kleiner als v | nicht vorhanden | nicht freigegeben, und es kann nicht mehr geschehen |
   | größer als v | — | eine spätere Vorlage ist freigegeben worden; über v sagt der Wert nichts |

   Will die Fachdomäne die zweite Zeile beenden, legt sie erneut vor. Bei einer `ACTIVE`-Bindung verwirft eine Vorlage
   mit dem Inhalt der geltenden Fassung die offene, ohne den Betrieb zu unterbrechen; während des Kennzeichens nach
   einem Restore ersetzt sie sie. In beiden Fällen ist v danach nicht mehr freigebbar.
4. **Ein Lesestand.** `binding`, `proposed` und `approvedVersion` stammen aus demselben festgeschriebenen Stand. Sonst
   zeigte eine Freigabe zwischen zwei Lesungen fälschlich die dritte Zeile.
5. **Freigabepersonen.** `proposedBy` und `approvedBy` der geltenden Fassung überstehen jede Sperre, die Ablösung und
   die Stilllegung. Das steht künftig ausdrücklich da.
6. **`iam`** kennt `approveBinding` nicht; der Wert ist leer.

**Geprüfte Abläufe:**

| Ablauf | Ergebnis |
|---|---|
| Vorlage 1 freigegeben, dann `blockBinding` oder Versionssperre | `approvedVersion` 1, `approvedBy` erhalten |
| danach erneute Vorlage | `approvedVersion` 1, `approvedBy` leer |
| `ACTIVE`, Fassung v daneben, Freigabe wirkt, dann Sperre | `approvedVersion` v |
| `ACTIVE`, Fassung v daneben, Freigabe wirkt nicht, dann Sperre | früherer Wert, `proposed` leer: nicht freigegeben, endgültig |
| Freigabe abgewiesen, etwa `CAPABILITY_MISSING` | früherer Wert, Fassung v besteht: noch möglich |
| Freigabe einer Ablösung | Nachfolgerin: Stand ihrer Vorlage; Vorgängerin in `RETIRED`: ihr eigener bleibt |
| `retireBinding` einer nie freigegebenen Bindung | leer |
| Restore auf den Stand vor der Freigabe | früherer Wert: Die Freigabe gilt nicht mehr, wie der übrige Bestand |

**Akzeptierte Grenzen:**

- Der Wert nennt die Vorlage, nicht den Aufruf. Geben zwei Personen v gleichzeitig frei, wirkt eine Freigabe; welche,
  zeigt `approvedBy` bis zur nächsten Vorlage, danach das Audit.
- Er nennt allein die letzte Freigabe. Eine Fachdomäne klärt einen offenen Ausgang deshalb, bevor sie eine weitere
  Vorlage freigibt.
- **Nach einem Restore kann `approvedVersion` fälschlich gleich v sein.** Er setzt auch den Zähler der Stände zurück:
  Liegt die Sicherung vor der Vorlage v, erhält eine andere Vorlage danach wieder v und kann freigegeben werden. Führt
  die Fachdomäne den offenen Aufruf in derselben Datenhaltung, geht er mit zurück, und der Fall tritt nicht ein. Führt
  sie ihn außerhalb, muss sie ihn nach jedem Restore verwerfen und neu lesen, auch nach einem, der der Bibliothek nicht
  angegeben wurde; die Bibliothek bemerkt ihn dann nicht.

**Dieselbe Frage bei anderen Operationen,** hier nur benannt:

| Operation | Ausgang am Bestand erkennbar? |
|---|---|
| `retireBinding` | ja: `RETIRED` ist endgültig; nach einer Ablösung nennt die Nachfolgerin die Bindung in `replaces` |
| `ProvisioningRestorePort.release` | ja: `releasedAt` und `releasedBy` zur `restoreId` |
| `blockBinding` | ja, bis zur Wiederfreigabe: `findings` nennt `BINDING_NOT_ACTIVE`; eine Wiederholung schränkt nur ein |
| `proposeBinding` | meist, an Inhalt und `proposedBy`; nicht, wenn die Fassung danach entfiel. Eine Vorlage erlaubt für sich nichts |
| `releaseExtensions` | solange die Ursache nicht erneut gesetzt wird; danach unterscheiden Zeitpunkt und `version` |
| `releaseRemoval` | allein, solange die Freigabe gilt. Ist sie beendet oder verbraucht, zeigt `removalRelease` nichts mehr |

Eine Operation `releaseHold` führt die Bibliothek nicht; gemeint sein können `releaseExtensions` oder die Freigabe der
Restore-Sperre. Die Regel dieser Entscheidung hängt am Stand einer Vorlage und trägt keine davon mit. Bei
`releaseRemoval` zeigt `removalRelease` jede geltende Freigabe. Ist es leer, gilt keine; ob eine frühere schon beendet
oder verbraucht ist oder ein noch laufender Aufruf sie erst erteilt, sagt es nicht. Ein laufender Aufruf wirkt nicht
mehr, sobald sich die lebenden Bedarfe geändert haben. Das bleibt ein akzeptiertes Negativ, bis eine Fachdomäne die
Angabe braucht.

## Verglichene Alternativen

| Alternative | Vorteil | Nachteil |
|---|---|---|
| `approvedVersion` in `BindingView` (gewählt) | ein Wert, eindeutig in jeder Lage; die Vorlage als Eingabe bleibt unverändert | ein Feld mehr in Sicht und Bestand |
| Dasselbe Feld in `TargetBinding` | auch in den Antworten der schreibenden Operationen | `TargetBinding` ist zugleich Eingabe von `proposeBinding`; der Aufrufer sähe ein Feld, das er nicht setzen darf, und `proposed` trüge es ohne eigene Bedeutung |
| Allein klarstellen, dass die Freigabepersonen Sperren überstehen | keine Änderung der Signatur | trägt nicht nach erneuter Vorlage und nicht bei einer neuen Fassung mit denselben Personen |
| Ergebnis über `commandId` nachschlagen | gälte für jede Operation | neue Operation am Framework mit eigener Berechtigung; sagt nicht, ob der Aufruf noch wirken kann |
| Freigegebene Stände lesen (`blf_prov_binding_version`) | ganze Geschichte | neue seitenweise Operation für eine Ja-Nein-Frage; der freigegebene Stand nennt heute nicht den der Vorlage |
| Wiederholen und danach sperren | vorhanden | gibt frei, was nicht mehr freigegeben werden soll |

## Konsequenzen

- `BindingView` in `blf-provisioning-api` bekommt ein Feld; `TargetBinding`, Ports, Fehlercodes und Audit bleiben. Eine
  Kennung für eine abschließende Liste kommt nicht hinzu.
- `blf_prov_binding` führt den Wert ab dem ersten veröffentlichten Schema. Die Bibliothek ist noch nicht gebaut; eine
  Übernahme alter Datensätze ist nicht nötig.

## Fitness Function

| Prüfung | Make-Target |
|---|---|
| `PRV-CT-159` | `make contract-test` |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Im Wortlaut weicht er nicht ab.

**SPEC-675 Nr. 5,** `BindingView`, nach `proposed: TargetBinding?`:

> `approvedVersion: Long?,`

**SPEC-675 Nr. 5 a),** nach dem Satz zu `blockBinding` („… und hebt keine Ressourcensperre auf.“):

> `blockBinding` und jede andere Sperre der Bindung lassen `proposedBy` und `approvedBy` der geltenden Fassung stehen,
> ebenso das Entfallen einer vorgelegten Fassung, die Ablösung und die Stilllegung.

**SPEC-675 Nr. 5 f),** nach „`proposed` die daneben vorgelegte nach a), sonst leer.“:

> `approvedVersion` nennt den Stand der Vorlage, deren Freigabe zuletzt gewirkt hat, also das `expectedVersion` dieses
> `approveBinding`; ohne eine solche und für `iam` ist es leer. Allein eine wirksame Freigabe ändert es, in ihrer
> Transaktion; bei einer Ablösung ändert es sich an der Nachfolgerin, nicht an der Vorgängerin. `binding`, `proposed`
> und `approvedVersion` stammen aus demselben festgeschriebenen Stand. Für einen Aufruf mit `expectedVersion` v und
> unbekannter Antwort gilt: Ist `approvedVersion` gleich v, ist die Vorlage v freigegeben worden. Ist es leer oder
> kleiner, ist sie es nicht; der Aufruf kann noch wirken, solange `proposed` oder, ohne diese, `binding` in `PROPOSED`
> den Stand v trägt, sonst nicht mehr. Ist es größer, hat eine spätere Freigabe gewirkt, und über v sagt es nichts. Ein
> Restore setzt auch die Stände zurück, mit und ohne `RestoreNotice`: Danach kann `approvedVersion` gleich v sein,
> obwohl eine andere Vorlage freigegeben wurde. Einen davor begonnenen Vergleich, den der Aufrufer außerhalb der
> zurückgesetzten Datenhaltung führt, setzt er deshalb nicht fort.

**SPEC-679 Nr. 3,** nach „`blf_prov_binding` hält dauerhaft fest, ob die Bindung je `ACTIVE` war,“:

> führt den Stand der zuletzt wirksam freigegebenen Vorlage (`approvedVersion`, SPEC-675 Nr. 5 f)),

**SPEC-682,** neu:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-159` | e), i), j) | Die Antwort von `approveBinding` verwirft der Test; geprüft wird allein über `binding`. **Erste Freigabe** der Vorlage v: vorher `approvedVersion` leer, danach v. Danach je eigener Lauf `blockBinding`, Versionssperre bei der Initialisierung und `retireBinding`: weiter v, `proposedBy` und `approvedBy` unverändert. Erneute Vorlage nach der Sperre: `approvedBy` leer, `approvedVersion` v; deren Freigabe: ihr Stand. **Neue Fassung** w neben einer `ACTIVE`-Bindung, danach `blockBinding`, je eigener Lauf. Vorgelegt und freigegeben von denselben Personen wie v, mit wirksamer Freigabe: w. Vorgelegt von einer dritten Person, ohne wirksame Freigabe: v, `proposed` leer, `proposedBy` und `approvedBy` die der Freigabe von v, und eine nachgeholte Freigabe von w ist `OBJECT_VERSION_CONFLICT`. Dasselbe unter dem Kennzeichen nach einem Restore mit einer Fassung gleichen Inhalts. **Abgewiesen:** `FOUR_EYES_VIOLATION` und `CAPABILITY_MISSING`: v, `proposed` mit Stand w; Vorlage mit dem Inhalt der geltenden: v, `proposed` leer, `proposedBy` und `approvedBy` unverändert. **Ablösung:** Nachfolgerin mit dem Stand ihrer Vorlage, Vorgängerin in `RETIRED` mit ihrem bisherigen, `proposedBy` und `approvedBy` unverändert. **Gleichzeitig:** Die Freigabe von w wird festgeschrieben, während `binding` liest: entweder v mit `proposed` w oder w mit leerem `proposed`. **Restore** auf den Stand vor der Freigabe von w: v |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| `blockBinding` leert `approvedVersion` oder `approvedBy` (je eine) | `PRV-CT-159` |
| Versionssperre leert `approvedBy` | `PRV-CT-159` |
| erneute Vorlage leert `approvedVersion` | `PRV-CT-159` |
| `approvedVersion` nennt die `version` nach der Freigabe statt der der Vorlage | `PRV-CT-159` |
| `approvedVersion` wird schon beim Vorlegen gesetzt | `PRV-CT-159` |
| abgewiesene Freigabe setzt `approvedVersion` | `PRV-CT-159` |
| Freigabe einer neuen Fassung lässt den früheren Wert stehen | `PRV-CT-159` |
| Ablösung setzt den Wert an der Vorgängerin | `PRV-CT-159` |
| Entfallen der vorgelegten Fassung leert oder ersetzt die Freigabepersonen der geltenden | `PRV-CT-159` |
| Ablösung leert `approvedBy` der Vorgängerin | `PRV-CT-159` |
| `proposed` und `approvedVersion` werden in zwei Lesungen bestimmt | `PRV-CT-159` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`approvedBy`, `proposedBy`, `approveBinding`, `proposeBinding`, `blockBinding`, `retireBinding`, `releaseRemoval`,
`releaseHold`, `BindingView`, `blf_prov_binding`, `blf_prov_binding_version`, `expectedVersion`, `commandId`. Gelesen:
SPEC-443, SPEC-674 Nr. 3 und Nr. 4, SPEC-675 Nr. 3, Nr. 5 und Nr. 7, SPEC-677 Nr. 5 und Nr. 6, SPEC-679 Nr. 2 und Nr. 3,
SPEC-680, in SPEC-682 `PRV-CT-76` bis `-82`, `-94` bis `-97` und `-109` bis `-111` sowie
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung). Keine Stelle widerspricht dem
Entwurf.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie den Ausgang einer anderen Operation dieser Bibliothek, etwa `releaseRemoval`, nicht
  am Bestand erkennen kann und nicht wiederholen darf; festgehalten im Beobachtungs-Register
  `docs/plan/planning/observations/`. Dann ist das Nachschlagen über `commandId` erneut zu prüfen.
- Die Spezifikation erlaubt mehr als eine vorgelegte Fassung je Bindung.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`; das Review gemeinsam mit dem Entwurf der Spezifikation steht aus |
| 2026-12-23 | Review gemeinsam mit dem Entwurf der Spezifikation: F-1 und F-2 eingearbeitet, Grenze nach einem Restore geschärft |
| 2026-12-23 | `Accepted` durch den Operator |

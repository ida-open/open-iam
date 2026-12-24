# Review-Report: slice-280 — Produktive Pseudonymisierungsläufe anbinden — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Lastenheft, Spezifikation, ADRs und den Code, auf dem er baut.

**Gegenstand:** Plan von `slice-280`, `main`, Commit `df4150482`. Der Auftrag nannte `cbbf1b95f`; seither kam allein
der Start von `slice-735` hinzu.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-280`; Pläne von `slice-168`, `slice-296`, `slice-304`, `slice-632`, `slice-636`, `slice-735`
- SPEC-004, SPEC-235 Nr. 7, SPEC-236 Nr. 4 bis 8, SPEC-238 Nr. 3, SPEC-240, SPEC-241, SPEC-242, SPEC-248, SPEC-441
  Nr. 4 d), SPEC-484, SPEC-486, SPEC-495
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- Code: `blf-security`, `Basiskomposition.kt`, `Persistence.kt`, `PseudonymVault.kt`, Szenarien der beiden Ports

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Mutationen sind am Code hergeleitet, nicht
durch einen Lauf belegt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **§3 führt nur M1 und M2 und keine Satztabelle; die eigene Startbedingung ist nicht erfüllt.** Der Plan verlangt je Teilfall eine Zelle vor `in-progress/`. Ohne Zelle sind `list`, `read` und `resume`, der Abgleich, die Anlage der Läufe, `PURGE_KEY_FORMS`, die Wiederherstellung, Lease und Fencing und alle Teilfälle von `PSEUDO-E2E-008`, `-014` und `-015`. **Fehlerszenario:** Der Implementer wählt die Fälle selbst; ein Lauf ohne Fencing oder ein Abgleich mit doppelten Läufen fällt nicht auf. | Plan §2, Punkt „E2E-Szenarien“ | Plan §3 | ja — Zählung am Plan | Zusage ohne Zelle |
| F-2 | HIGH | **Der Slice ist zu groß.** Zu bauen sind der Abgleich, eine Lauftabelle mit Migrationspaar, die Anlage der Läufe, der Lauf mit Lease und Quarantäne, ein Worker, zwei Laufarten, der Port, die Audit-Ereignisse, die Neuanlage nach einem Restore, die Verdrahtung und drei Szenarien. Die drei Liefer-Punkte bündeln das nur. **Fehlerszenario:** Ein Befund an `REKEY_VAULT` hält den Abgleich auf, den jede Mutation nach einem Schlüsselwechsel braucht. | Baseline v7.0.0, `modul-05-planning-harness.md` §Ziel-Form: Slice | Plan §2 | nein — Lesart am Plan | Schnitt zu groß |
| F-3 | HIGH | **Drei Zusagen brauchen Teile, die es nicht gibt.** `findByAttribute` hat keine Umsetzung im Produkt; sie kommt mit `slice-304`. M1 verlangt eine Gleichheitsabfrage auf Instanz B, `PSEUDO-E2E-015` die Auswahl nach K. `PSEUDO-E2E-015` verlangt auch die Regel `eq`; sie kommt mit `slice-615`. Anders als bei `PSEUDO-E2E-014` ist beides keinem Slice zugeteilt. **Fehlerszenario:** Die DoD ist nicht erfüllbar, oder ein Fall liest direkt am Speicher und gilt als Beleg für die Auswahl. | SPEC-238 Nr. 3, SPEC-242 | Plan §2, „vollständig“; §3, M1; §4 | ja — Suche nach `findByAttribute` in den Hauptquellen | Vorgänger fehlt |
| F-4 | HIGH | **Zwei Festlegungen fehlen vor dem Code.** (a) Der erste Datensatz mit Aktivierung und Marke, vom Plan selbst verlangt, steht nicht in SPEC-236 Nr. 4 b); auch der Wert von `activatedAt` ist nicht festgelegt. (b) SPEC-241 Nr. 2 a) lässt jeden Lauf Objekte nach Kennung mit `cursor` verarbeiten. `removeForms` nimmt dagegen keine Kennung und zählt Formen; was `processed` und `total` bei `PURGE_KEY_FORMS` heißen, steht nirgends. **Fehlerszenario:** Zwei Instanzen erfassen verschiedene Zeitpunkte und damit verschiedene aktive Schlüssel; der Betreiber liest einen Fortschritt, dessen Einheit er nicht kennt. | SPEC-236 Nr. 4 b), SPEC-241 Nr. 2, SPEC-441 Nr. 4 d) | Plan §2, zweiter Punkt; `Persistence.kt` · `removeForms` | ja — Lesung der genannten Stellen | Spec-Lücke vor dem Bau |
| F-5 | MEDIUM | **M1 mischt zwei Wege, die sich nicht gleich verhalten.** Fehlt allein der `VAULT`-Schlüssel der Zeile in `keys` von A und nennt A ihn auch nicht als aktiven, ist zu unterscheiden, ob er „als gebraucht erfasst“ ist; nur dann zählt der Versuch. Dafür muss der Abgleich ihn mit `activatedAt` erfasst haben; eine Zeile, die eine Mutation angelegt hat, genügt nicht. **Fehlerszenario:** Der Fall setzt nur die Zeile, der Lauf bleibt ohne Quarantäne in `PENDING`, und die Zelle endet nie. | SPEC-236 Nr. 5 und Nr. 7 b), SPEC-241 Nr. 2 b) | Plan §3, M1 | ja — `make e2e-embedded` | Vorbedingung der Zelle fehlt |
| F-6 | LOW | Die Dateitabelle nennt Module statt Dateien. Es fehlen das Migrationspaar unter `fixtures/ddl/`, `DdlFixtureQuellen.kt`, `soll.tsv`, `docs/referenzanwendung/registry-text-upgrade.md`, `harness/README.md`, `harness/sensors/` und `stempel/`. | `AGENTS.md` §4 | Plan §3, Dateitabelle | nein — Lesart am Plan | Dateitabelle unvollständig |
| F-7 | LOW | Veraltet: „Die Baufreigabe steht noch aus“ (§4); „Boundary“ steht in der Matrix nicht mehr unter „Ohne Nachweis“ (§2). | Plan §2 und §4, `docs/developer/spec-abdeckung.md` | dort | ja — Lesung | Stand überholt |

## Wortlaut für den Plan

**F-2, Zerlegung.** `slice-280` behält seine Kennung für den ersten Teil; die anderen erhalten neue Kennungen.

| Teil | Liefert | Trägt | Start |
|---|---|---|---|
| A, `slice-280` | Abgleich je Mandant, `PSEUDONYM_KEY_CHANGE`, Wechsel der Siegelzeile, Lauftabelle, Anlage beider Laufarten in derselben Transaktion, Worker für den Abgleich, `PSEUDONYM_KEY_CHECK_INTERVAL` | SPEC-236 Nr. 4, 6 und 7 d), SPEC-241 Nr. 2 a), SPEC-495; `PSEUDO-E2E-015` ohne Regel und Auswahl | nach F-1 und F-4 (a) |
| B | Lauf mit Lease, Fencing, Quarantäne; `PURGE_KEY_FORMS` für beide Formtabellen; `list`, `read`, `resume`; Neuanlage nach Restore | SPEC-240 Nr. 2 und 3, SPEC-248, SPEC-484, SPEC-486; `PSEUDO-E2E-008`; M2 (b) | nach A und F-4 (b) |
| C | `REKEY_VAULT`, Ereignis `MIGRATION` | SPEC-239 Nr. 7, SPEC-241 Nr. 2 b) und Nr. 3; M1, M2; `PSEUDO-E2E-014` ohne Regel und Auswahl | nach B |

Verweise auf `slice-280` als Vorgänger in `slice-168`, `slice-463`, `slice-524`, `slice-567`, `slice-636` und in der
Welle nennen danach den Teil, den sie brauchen: `slice-636` braucht B, `slice-168` und `slice-524` brauchen C.

**F-3, §2:** „Die Regel `eq` aus `PSEUDO-E2E-015` trägt `slice-636`; dessen Satztabelle erhält eine Zeile. Die
Gleichheitsauswahl aus `PSEUDO-E2E-014`, `-015` und M1 trägt `slice-304`, wenn er nach diesem Slice schließt, sonst
dieser.“ M1 prüft hier auf B die Anlage und das Pseudonym.

**F-4 (a), Vorschlag für SPEC-236 Nr. 4 b):** „`activatedAt` ist das `validFrom` des Schlüssels aus der Sicht, die ihn
als aktiven nennt. Trägt der Schlüssel in dieser Sicht `retiredAt`, `revokedAt`, `compromisedFrom` oder `destroyedAt`,
entsteht sein erster Datensatz mit der Marke und ohne `activatedAt`.“ Das passt zu Nr. 5: Ein Schlüssel mit Marke ist
nie der aktive.

**F-4 (b), Vorschlag für SPEC-241 Nr. 2 a):** „`PURGE_KEY_FORMS` entfernt je Gruppe höchstens
`PSEUDONYM_REKEY_BATCH_SIZE` Formen und führt keinen `cursor`; er endet, wenn beide Ablagen keine Form des Schlüssels
mehr tragen. `processed` zählt die entfernten Formen; `total` ist bis `COMPLETED` gleich `processed`.“ Beide Sätze
entscheidet der Architect; der Satz zu `total` ändert, was der Betreiber sieht, und geht deshalb auch an den Operator.

**F-5, M1, Klasse:** „Der Abgleich auf B hat den Schlüssel als aktiven erfasst (`activatedAt`), bei `VAULT` auch die
Zeile; danach fehlt er in `keys` von A.“

**F-1, Mindestbestand für Teil A.** Unit läuft in `make test`, Integration in der PostgreSQL-Einheit.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | erste Erfassung: nur aktive Schlüssel; mit abgelöstem, widerrufenem, vernichtetem | je Schlüssel ein Datensatz mit `version` 1, Marke ohne `activatedAt`; kein Lauf `REKEY_VAULT` außer bei Wechsel der Zeile; `PURGE_KEY_FORMS` bei `destroyedAt` | Unit | erste Erfassung legt immer Läufe an; `activatedAt` trotz Marke |
| A2 | je eine Änderung: eingeführt, abgelöst, widerrufen, kompromittiert, vernichtet, erste Aktivierung | je Änderung genau ein Ereignis mit ihrem Grund, bei der Aktivierung keines | Unit | Ereignis fehlt; Aktivierung erzeugt eines |
| A3 | Anlässe der Läufe: Wechsel der Zeile, neuer aktiver `MAC`, Marke am `VAULT`, `MAC` vernichtet | die Läufe nach SPEC-241 Nr. 2 a) je Attribut in `PENDING`; `sealKeyId` allein bei `REKEY_VAULT`, bei Wechsel der neue | Unit | ein Anlass fehlt; `sealKeyId` der alten Zeile |
| A4 | veraltete Sicht: nennt einen abgelösten Schlüssel als aktiv; ein erfasster fehlt | Stand, Zeile, Ereignisse und Läufe unverändert | Unit | Wechsel der Zeile ohne Vergleich von `validFrom` |
| A5 | zwei gleichzeitige Abgleiche; Abbruch nach dem Stand | je Änderung ein Datensatz, ein Ereignis, ein Satz Läufe; beim Abbruch nichts | E2E | Läufe in eigener Transaktion; ohne Compare-and-Set |
| A6 | Mandant `ACTIVE`, `SUSPENDED`, `DELETION_PENDING` vor und nach `erasureStartedAt`, `DELETED` | erfasst in den ersten drei; Läufe ruhen in den gesperrten | Unit | nur `ACTIVE`; auch nach `erasureStartedAt` |
| A7 | Intervall 1 s, 300 s, 0 s, 301 s | die letzten beiden `PSEUDONYMIZATION_CONFIGURATION_INVALID` | Unit | Grenze verschoben |
| A8 | Provider fällt aus | kein Datensatz; der nächste Abgleich erfasst | Unit | Ausfall gilt als leerer Bestand |
| A9 | `PSEUDO-E2E-015` ohne Regel und Auswahl, zwei Instanzen, Scanner | nach SPEC-242 | E2E | je Teilfall eine |

**Für Teil B mindestens:** Formen am geltenden Stand und je Wert, auch früherer Werte, mit einem zweiten Schlüssel
daneben; Ende erst bei 0; Wiederanlauf nach der ersten Gruppe; abgelaufene Lease mit altem Halter; Wiederherstellung;
die Szenarien `PSEUDO-E2E-009.*` und `BGW-SC-01` bis `-09` mit dem Abgleich gegen den Kern. Die Szenarien
des Laufports teilt sich der Teil mit `slice-168`; einer der beiden Pläne nennt sie. **Für Teil C:** M1, M2 (a) bis (e),
gebundene Lesung, Erhalt aller Suchschlüssel, Rückstellung des Versuchs bei bloß abweichendem aktivem Schlüssel.

## Stand des Codes

| Gegenstand | Stand |
|---|---|
| Schlüsselbestand und Siegelzeile (`RecordPseudonymKeyStore.kt`) | gebaut; im Produkt schreibt den Bestand niemand, den Abgleich gibt es nicht |
| `removeForms` für `pfm_` und `pfv_` | gebaut mit `slice-630`; ohne Aufrufer im Produkt |
| `getForUpdate`, `reseal` und die gemeinsame Bildung der Siegelung | gebaut mit `slice-638` und `slice-317` |
| Porttypen, Prüfung der Audit-Ereignisse, Szenarien beider Ports | gebaut; Umsetzung allein im Speicher der Tests |
| `PseudonymKeyProvider` in der Basiskomposition | gebaut mit `slice-634`: Pflicht bei jedem pseudonymisierten Attribut |
| Lauftabelle, Worker in `blf-security`, Umsetzung von `PseudonymizationRunPort` | fehlt |

## Überschneidungen

| Mit | Gemeinsam | Folge |
|---|---|---|
| `slice-735` | `Basiskomposition.kt`, `soll.tsv`, `durchstich.md`; `BackgroundWorkScenarios.kt`, falls Teil B sie ändert | `slice-735` zuerst auf `main` |
| `slice-296` | `Basiskomposition.kt`, `soll.tsv`, `durchstich.md` | `slice-296` nach `slice-735`, beide vor Teil A |
| `slice-632` | `DdlFixtureQuellen.kt` und abgeleitete DDL-Stände | der Zweite erzeugt neu; `slice-632` möglichst zuerst |
| `slice-615` | `Basiskomposition.kt`, `soll.tsv` | der Zweite gleicht ab |

`ProcessKernel.kt` berührt `slice-280` nicht. Teil A lässt sich nach der Planänderung neben `slice-296`, `slice-735` und
`slice-632` bauen: Der Kern liegt in `blf-security`, die Verdrahtung kommt zuletzt, nach den ersten beiden. Reihenfolge
auf `main`: `slice-735`, `slice-296`, dann Teil A; `slice-632` unabhängig davon.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Startbedingungen | geprüft: `slice-317`, `slice-318`, `slice-630`, `slice-638` liegen in `done/`; es fehlen die Vorgänger aus F-3 |
| M2 gegen SPEC-241 Nr. 2 c) | geprüft, ohne Befund: (a) bis (e) decken jeden Ausgang; Unit ist richtig; die Mutationen treffen. `AuditIdentityChanges.kt` lässt alle drei Codes zu |
| Abgrenzung zu `slice-279` | geprüft, ohne Befund |
| Formen je Wert bei `PURGE_KEY_FORMS` | geprüft, ohne Befund: Ende bei 0 aus beiden Ablagen entspricht `removeForms` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 4 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage ohne Zelle · Schnitt zu groß · Vorgänger fehlt · Spec-Lücke vor dem Bau ·
Vorbedingung der Zelle fehlt · Dateitabelle unvollständig · Stand überholt

## Verdikt

**Start blockiert:** ja, durch F-1 bis F-5. Der Slice wird zerlegt. Teil A kann beginnen, sobald sein Plan Zellen,
Satztabelle und Dateien nennt und der Satz zu F-4 (a) in der Spezifikation steht. F-6 und F-7 blockieren nicht.

**Übergabe:** Die Findings gehen an den Planner, F-4 an den Architect. Der Report ersetzt keine Verifikation.

---

## Nachschau — 2026-12-24

**Gegenstand:** Plan von `slice-280` (Teil A), Commit `0b37ca631`, Diff gegen `f1f59b81a`; dazu die angenommene
Spezifikation auf `main`, Commit `05424ecad`.
**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

**Nicht gefahren.** Aussagen über Mutationen sind am Code und an der Spezifikation hergeleitet.

### Stand der Befunde

| ID | Stand | Beleg |
|---|---|---|
| F-1 | weitgehend erledigt | Satztabelle und Zellen A1 bis A16 stehen in §3; fünf Teilfälle fehlen noch, siehe N-1 |
| F-2 | erledigt | A bleibt hier, B ist `slice-739`, C ist `slice-740`; M2 (b) liegt richtig bei C |
| F-3 | erledigt | Regel `eq` aus `PSEUDO-E2E-015` in `slice-636`, Zelle E11; Gleichheitsauswahl bei `slice-304` oder hier, wer später schließt, in beiden Plänen genannt |
| F-4 | erledigt | Die Sätze stehen auf `main`; A10 bis A12 folgen ihnen |
| F-5 | erledigt | M1 in `slice-740` nennt `activatedAt` und bei `VAULT` die Zeile |
| F-6 | erledigt | Dateitabelle vollständig |
| F-7 | erledigt | Freigabe und Vorgänger auf dem Stand |

### Geprüfte Punkte des Auftrags

| Punkt | Ergebnis |
|---|---|
| A13 | Siegelzeile: richtig nach SPEC-236 Nr. 7 d). Der Teil „anderer Zweck“ ist zu knapp, siehe N-5 |
| A14 | ohne Befund: Ein Abgleich ist eine Einheit (SPEC-486 Nr. 1). Dass Läufe bis B nicht als bearbeitbar zählen, verhindert das Leerdrehen |
| A15, A16 | ohne Befund; Teststufen und Mutationen passen |
| A und B getrennt auf `main` | vertretbar. Ein Lauf in `PENDING` ist gültig, die Auswertung nutzt Formen eines vernichteten Schlüssels schon ohne Lauf nicht mehr, und §1 schließt Vernichten und Release bis C aus |
| Hinweis in `docs/user/pseudonymisierung.md` | richtig geplant, in der DoD und der Dateitabelle. Die Wellendatei sagt es enger, siehe N-4 |
| `slice-304`, `slice-615` keine Startbedingung | richtig: Keine Zelle braucht Auswahl oder Regel |
| `slice-296` | ändert `Basiskomposition.kt`, `soll.tsv` und `durchstich.md`; zuerst auf `main`, wie §4 sagt |
| `slice-735` | im Zweig noch kein Diff; die Reihenfolge in §4 bleibt richtig |
| `slice-632` | teilt allein `DdlFixtureQuellen.kt` und die abgeleiteten Stände; kein Vorgänger |

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| N-1 | MEDIUM | **Dieselbe Klasse wie F-1, „Zusage ohne Zelle“.** Die Satztabelle führt SPEC-236 Nr. 4 a) bis c) und SPEC-241 Nr. 2 a) als gedeckt, fünf Teilfälle hat aber keine Zelle: (a) der erfasste aktive `MAC`-Schlüssel wechselt von keinem auf einen; (b) eine Fortschreibung mit mehreren Marken; (c) ein früheres `compromisedFrom` als das erfasste; (d) die Sicht nennt einen erfassten Schlüssel mit anderem Zweck oder späterem `compromisedFrom`; (e) die geteilte Sperre des Mandantensatzes. **Fehlerszenario** zu (d): `compareAndSetKey` weist beides mit einer Ausnahme ab. Reicht der Abgleich die Sicht ungeprüft durch, scheitert er bei jedem Durchgang, und keine andere Änderung des Mandanten wird mehr erfasst. Zu (a): Ohne Lauf fehlt bestehenden Tresoreinträgen der Suchschlüssel des neuen Schlüssels. | SPEC-236 Nr. 4, SPEC-241 Nr. 2 a); `RecordPseudonymKeyStore.kt` · `checkProgress` | Plan §3 |
| N-2 | MEDIUM | **Die offene Frage zu `total` trifft auch diesen Slice, nicht erst `slice-740`.** Steht `total` bei der Anlage fest, muss der Abgleich ihn in seiner Transaktion setzen; dann ändern sich A3 und die Arbeit unter der ausschließlichen Sperre der Zeile. **Fehlerszenario:** A legt Läufe ohne `total` an, die Antwort verlangt ihn ab der Anlage, und C findet Läufe, die ihn nicht tragen. | SPEC-241 Nr. 2 | Plan §4, Start |
| N-3 | LOW | „Angelegte Läufe ruhen“ kann hier nicht rot werden, weil noch niemand Läufe ausführt. A6 und der Teil aus `PSEUDO-E2E-015` belegen allein die Anlage; das Ruhen belegt B9 in `slice-739`. | SPEC-236 Nr. 4 a) | Plan §3, A6, A9, Satztabelle |
| N-4 | LOW | Die Wellendatei schreibt „kein Vernichten eines Tresorschlüssels“, §1 schließt jeden Schlüssel aus. Bis B entfernt auch niemand die Formen eines vernichteten `MAC`-Schlüssels. | Plan §1 | `wave-004-kern`, Absatz „Schlüsselwechsel“ |
| N-5 | LOW | A13 sagt nicht, was mit den übrigen Änderungen geschieht, wenn `keys` zur `keyId` der Zeile einen anderen Zweck nennt. Nach SPEC-236 Nr. 4 b) (3) erfasst der Abgleich sie. | SPEC-236 Nr. 4 b) (3) | Plan §3, A13 |

### Wortlaut

**Zu N-1**, Zellen ergänzen; damit ist die Klasse für SPEC-236 Nr. 4 und SPEC-241 Nr. 2 a) vollständig:

| Zelle | Ergänzung Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A2 | eine Fortschreibung mit zwei Marken; ein früheres `compromisedFrom` als das erfasste | je Marke ein Ereignis in der Reihenfolge der Aufzählung, `version` um eins höher; das frühere gilt, ein Ereignis `COMPROMISED` | Unit | nur das erste Ereignis; allein ein fehlendes `compromisedFrom` wird erfasst |
| A3 | erster Abgleich ohne bestimmbaren aktiven `MAC`-Schlüssel, der zweite nennt S2 als aktiven | nach dem ersten kein Lauf, nach dem zweiten je `TOKENIZED`-Attribut ein Lauf `REKEY_VAULT` | Unit | Wechsel verlangt einen früheren erfassten aktiven Schlüssel |
| A4 | die Sicht nennt einen erfassten Schlüssel mit anderem Zweck bzw. mit späterem `compromisedFrom`, daneben einen neuen Schlüssel | der erfasste Datensatz bleibt, der neue wird erfasst | Unit | die Sicht geht ungeprüft an den Bestand |
| A5 | eine zweite Transaktion setzt `erasureStartedAt`, während der Abgleich offen ist | sie wartet, bis der Abgleich festgeschrieben ist; der nächste erfasst nichts | E2E | Mandantensatz ohne Sperre gelesen |

**Zu N-2**, §4 Start, anfügen:

> Der Bau beginnt vor der Antwort zu `total` bei `REKEY_VAULT`; das Feld ist nullbar. Auf `main` geht der Slice erst mit
> ihr. Steht `total` bei der Anlage fest, setzt es der Abgleich, und A3 prüft den Wert; sonst entsteht der Lauf ohne
> `total`, und A3 prüft das.

**Zu N-3**, A6, Erwartung: „erfasst in den ersten drei, Läufe je Anlass in `PENDING` angelegt; in den übrigen nichts“.
Satztabelle, Zeile Nr. 4 a): „A6; angelegte Läufe ruhen: B9 in slice-739“. Zeile `PSEUDO-E2E-015`: „alles außer Regel,
Auswahl und dem Ruhen der Läufe“, das Ruhen mit Träger B9 in slice-739.

**Zu N-4**, Wellendatei: „kein Vernichten eines Schlüssels bis slice-739, danach keines eines Tresorschlüssels,
und eines `MAC`-Schlüssels allein in einem Mandanten ohne rückführbares Attribut; kein Release“.

**Zu N-5**, A13, Erwartung, anfügen: „jede andere Änderung derselben Sicht wird erfasst“.

### Verdikt der Nachschau

**Start blockiert:** nein. N-1 und N-2 übernimmt der Planner mit dem Beanspruchen in §3 und §4; der Wortlaut steht
oben. Auf `main` geht der Slice erst, wenn die Antwort zu `total` vorliegt. N-3 bis N-5 blockieren nicht. Eine weitere
Nachschau ist nicht nötig.

**Von den drei offenen Fragen** hängt hier allein `total` ab: A3, dazu das Feld in A15.

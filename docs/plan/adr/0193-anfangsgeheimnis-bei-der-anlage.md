# ADR-0193: Verlangt ein Ziel beim Anlegen ein Passwort, erzeugt der Connector einen Wert, den niemand erfährt

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), f), h),
i), l),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d), f),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0186](0186-schutz-der-teile-beim-schreiben.md),
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und
Nr. 5 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 3,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 bis 3,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Manche Ziele legen ein Konto nur an, wenn der Aufruf ein Passwort enthält. Eine Fachdomäne außer `iam` kann es nicht
mitgeben: Ein Feld, das das Ziel nie zurückgibt, ist nicht verwaltbar (ADR-0188). Ohne Regelung kann die Bibliothek
solche Konten nicht anlegen, oder jeder Connector löst es auf eigene Weise, ohne dass es jemand sieht.

Die Fachdomäne Open PAM setzt das nutzbare Passwort danach über einen eigenen Vertrag außerhalb der Aufträge. Gefragt
ist allein der Wert für den anlegenden Aufruf. Dauerhafte Konten legt sie nicht selbst an, weil ihr Lastenheft neben der
Bibliothek keine zweite Provisionierung zulässt. Kann die Bibliothek ein Konto nicht anlegen, tut es der Betreiber
außerhalb von Open PAM. Deshalb fragt Open PAM auch, ob die Bibliothek ein solches Konto übernehmen kann, ohne das
Passwort zu lesen oder zu ändern.

**Ziele verhalten sich verschieden.** Die Beispiele nennt Open PAM aus allgemeiner Produktkenntnis; niemand hat sie
getestet:

| Verhalten bei der Anlage | Beispiele (ungeprüft) |
|---|---|
| Passwort nötig, vorhandenes Konto wird abgewiesen | SQL Server (SQL-Login), Oracle (Benutzer mit Passwortanmeldung) |
| Passwort oder Hash nötig, vorhandenes Konto wird überschrieben | HashiCorp Vault (`userpass`), RabbitMQ (Management-API) |
| Kein Passwort nötig | PostgreSQL; Active Directory, wenn das Konto deaktiviert angelegt wird |

**Allgemeine Lücke.** Überschreiben kann jede Anlage, auch ohne Passwort, und das getroffene Objekt kann ein fremdes
sein. `SPEC-678` Nr. 1 sagt zwar, `ALREADY_PRESENT` heiße, dass die Anlage nichts änderte, und `PTC-CT-17` prüft das an
einem schon vorhandenen Objekt. Ein Connector, der erst liest und dann überschreibend anlegt, besteht diesen Fall.
Entsteht das Objekt dazwischen, überschreibt er es. Keine Stelle in `SPEC-675`, `SPEC-677` oder `SPEC-678` verlangt das
bedingte Anlegen. Dabei bleibt nach
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) Fremdbestand unverändert,
und nach i) wird eine nicht sicher ausführbare Operation vor dem Schreiben abgewiesen.

**Dieselbe Lücke beim Ändern.** Schreibt ein Ziel ein Objekt nur als Ganzes, kann eine Änderung etwas verlieren, das sie
nicht nennt, etwa das Passwort. `SPEC-675` Nr. 4 c) verbietet Schreibaufrufe auf Felder außerhalb von `managedFields`,
und `PTC-CT-15` verlangt „nichts anderes geändert“ für Entzüge und bei `CONVERGENT_SET`. Was `read` nicht zeigt, prüft
kein Fall. Teil B schließt beide Lücken.

**Das Lastenheft trägt beides ohne Änderung:**

| Stelle | Warum sie nicht entgegensteht |
|---|---|
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f): Erfolg setzt die Verifikation des freigegebenen Sollzustands voraus | Der Wert gehört nicht zum Sollzustand. Verifiziert wird das Konto mit seinen Feldern |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d): keine fachliche Entscheidung im Connector | Dass ein Wert nötig ist, bestimmt das Ziel; der Wert selbst hat keine fachliche Bedeutung |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f): Wiederholung nur ohne doppelte Wirkung; i): Unsicheres wird vor dem Schreiben abgewiesen | Beides sind Bedingungen dieser Entscheidung (Nr. 3) |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i): keine Zugangsdaten in Audit, Fehlern, Diagnose | Bedingung dieser Entscheidung (Nr. 4) |
| Abgrenzung „Kein Privileged Access Management“: kein Tresor, keine Passwortrotation | Der Wert wird weder aufbewahrt noch gewechselt |
| „Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer“ ist nicht Gegenstand; [LH-FA-44](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) d): kein Passwort | Beides steht bei den Zielen von `iam`; dort ändert sich nichts ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)) |

**Bedrohung:** Eine wiederholte oder verspätet wirkende Anlage setzt ein inzwischen gesetztes Passwort zurück, oder
jemand erfährt oder errät den Wert und meldet sich an, bevor das nutzbare Passwort gesetzt ist.

## Entscheidung

### Teil A — Anfangsgeheimnis

Wir wählen: **Der Connector erzeugt für den anlegenden Aufruf ein zufälliges Anfangsgeheimnis, benutzt es einmal und
behält es nicht.** Die Ausnahme ist eng.

1. **Nur wo nötig.** Allein bei `CREATE`, allein wenn das Ziel die Anlage ohne diesen Wert ablehnt, auch eine
   deaktivierte, und allein für ein Geheimnis, mit dem sich das angelegte Konto selbst anmeldet. Nie beim Ändern,
   Aktivieren oder Übernehmen. Für andere Pflichtfelder gilt das nicht: Sie sind lesbar und gehören in den Sollzustand.
2. **Sichtbar und freigegeben.** Der Connector nennt es je Klasse (`initialSecret`). Beim Vorlegen trägt die Bibliothek
   diese Klassen in die Zielbindung ein (`initialSecretClasses`), und die zweite Person gibt sie mit frei. Der Connector
   erzeugt den Wert nur für eine dort genannte Klasse.
3. **Ein vorhandenes Konto bleibt, wie es ist.** Zulässig ist das nur an einem Ziel, das eine Anlage auf ein
   vorhandenes Objekt ablehnt, ohne daran etwas zu ändern, in einem Schritt mit der Anlage. Dann ist auch eine
   verspätete oder wiederholte Anlage harmlos: Sie trifft das Konto und endet mit `ALREADY_PRESENT`. Vorheriges Lesen
   allein genügt nicht: Dazwischen kann das Konto entstehen oder sein Passwort gesetzt werden. Sagt das Ziel das nicht
   zu, gilt die Anlage als nicht nachgewiesen.
4. **Niemand erfährt den Wert.** Er stammt aus einem kryptografischen Zufallsgenerator, mit mindestens 128 Bit Zufall
   innerhalb der Passwortregeln des Ziels. Er geht allein an das Ziel und erscheint in keiner Ausgabe, auch wenn das
   Ziel ihn wiederholt. Ein Ziel, das ihn etwa per E-Mail weitergibt und bei dem sich das nicht abschalten lässt,
   scheidet aus.
5. **Nachweis.** Ein neuer Vertragsfall belegt Nr. 1 bis 4. Ohne ihn gilt die Anlage dieser Klasse als nicht
   nachgewiesen; alles andere läuft weiter.

**Wiederholung mit anderem Wert.** Jeder Aufruf erhält einen neuen Wert; einen alten aufzubewahren hieße, ein Passwort
zu speichern. Für die Bibliothek ist die Wiederholung derselbe Aufruf, denn sie kennt den Wert nicht. Ein Ziel mit
Idempotenzschlüssel kann sie dagegen als anderen Inhalt ablehnen. Dann trägt der Schlüssel die Wiederholung nicht, und
der Connector darf `IDEMPOTENCY_KEY` nicht zusagen. Er kann eine andere Garantie nachweisen, etwa
`CONVERGENT_SET`: Nach Nr. 3 ändert die zweite Anlage nichts. Hat er keine, bleibt die Ressource nach unbekanntem
Ausgang wie bisher gesperrt.

**Zwischendurch gelöscht.** Die Ablehnung schützt nur, solange das Konto besteht. Wurde es gelöscht, legt eine
verspätete erste Anlage es wieder an, mit einem Passwort, das niemand kennt. Überschrieben wird nichts. Gegen das
Wiederentstehen hilft die Schreibsperre: Der offene Aufruf bleibt vermerkt, und ein Löschen durch die Bibliothek gilt
erst als verifiziert, wenn er nicht mehr wirken kann; erscheint das Konto vorher wieder, wird es erneut gelöscht
(`SPEC-677` Nr. 3 f)). Löscht jemand anderes das Konto, obwohl es weiter verlangt ist, entspricht das Wiederentstandene
dem Soll; sein Passwort setzt die Fachdomäne neu. „Nur anlegen, wenn nicht vorhanden“ ist aber kein `CONDITIONAL_WRITE`:
Nach dem Löschen trifft die Bedingung wieder zu, während
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f) (2) eine gelesene
Version verlangt, an der der verspätete Aufruf scheitert. Teil B stellt das klar.

**Zugang vor dem ersten nutzbaren Passwort.** Lässt das Ziel eine deaktivierte Anlage ohne Passwort zu, gibt es kein
Anfangsgeheimnis: Der Connector legt deaktiviert an. Lehnt das Ziel danach das Aktivieren ohne Passwort ab, steht der
Auftrag in Quarantäne; die Fachdomäne setzt das Passwort und nimmt ihn wieder auf. In allen anderen Fällen
ist das Konto ab der Anlage aktiv, denn `PRESENT` verlangt das bei einer Klasse mit `DISABLE`, und `DISABLED` legt
nichts an (`SPEC-675` Nr. 2). Mit dem Anfangsgeheimnis meldet sich niemand an, weil niemand es kennt.
Andere Anmeldewege, etwa Single Sign-on oder „Passwort vergessen“, bestehen wie bei jedem
aktiven Konto; ob das Vorhandensein einen Zugang herstellt, sagt weiter `presenceGrants`. Mit Anfangsgeheimnis zuerst
deaktiviert anzulegen wird nicht verlangt: Der Auftrag aktivierte das Konto gleich danach, gewonnen wäre nichts.

**`iam`** bleibt unverändert: `initialSecretClasses` ist leer, und kein IAM-Connector sendet ein Passwort.

### Teil B — Ein Aufruf lässt unverändert, was er nicht betrifft

Wir wählen für jede Fachdomäne außer `iam` und jede Klasse, mit und ohne Passwort:

1. **Anlegen:** `CREATE` ist nur nachgewiesen, wenn es auch ein Objekt unverändert lässt, das nach dem letzten Lesen
   entstanden ist. Tragen kann das eine Anlage, die das Ziel bei vorhandenem Objekt ablehnt, eine Transaktion mit
   Bedingung oder eine Sperre, die andere Schreiber ausschließt. Vergibt das Ziel die Kennung selbst, trifft eine Anlage
   nie ein vorhandenes Objekt.
2. **Ändern:** Jede andere Operation außer `DELETE` ist nur nachgewiesen, wenn sie an der Ressource nichts ändert, was
   sie nicht nennt, auch nichts, was das Lesen nicht zeigt, etwa ein Passwort.
3. **Lesen:** Was das Ziel ungefragt mitliefert, etwa einen Passwort-Hash, verwirft der Connector. In Ausgaben ist es
   schon heute verboten (`SPEC-678` Nr. 3, `PTC-CT-05`); neu ist, dass es auch nicht in das Leseergebnis gelangt.

Ohne Nachweis entfällt allein die betroffene Operation. Teil A setzt Teil B voraus. Für `iam` bleibt es bei `SPEC-450`
Nr. 6 a), `SPEC-138` Nr. 7 und den Regeln je Ziel; bei Vault liest der Connector unmittelbar vor der Anlage (`SPEC-146`
Nr. 11), das kleine Fenster dazwischen besteht dort weiter
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)).

### Übernahme eines vom Betreiber angelegten Kontos

**Der vorhandene Weg trägt sie, wenn das Ziel dem Konto eine lesbare, unveränderliche Kennung gibt.** Eine neue Regel
braucht es dafür nur in Teil B Nr. 2 und 3.

| Frage | Antwort nach der geltenden Spezifikation |
|---|---|
| Geht `adopt`, wenn `CREATE` nicht nachgewiesen ist? | Ja. Freigabe und Nachweis gelten je Operation (`SPEC-677` Nr. 2 e), `SPEC-678` Nr. 2); eine Übernahme sendet kein `CREATE`. Ausnahme: Klassen in `unguardedClasses` |
| Was geschieht mit dem Bedarf `PRESENT`, solange das Konto fehlt? | Der Bedarf wird erfasst. Der anlegende Auftrag endet ohne Aufruf in `QUARANTINED` mit `CAPABILITY_MISSING` |
| Wie geht es weiter, wenn der Betreiber es angelegt hat? | Das Konto ist fremd (`SPEC-675` Nr. 6). Die Fachdomäne verwirft den wartenden Auftrag mit `DISCARD`, zeigt die Vorschau, gibt einzeln frei und ruft `adopt` (`SPEC-675` Nr. 5 c), d)). `RESUME` allein genügt nicht: Es endet mit `OWNERSHIP_MISSING` |
| Bleibt das Passwort unberührt? | Die Übernahme schreibt allein die freigegebenen Unterschiede; ein Anfangsgeheimnis gibt es dabei nie. Dass das Ziel das Passwort dabei nicht verliert, belegt Teil B |
| Löschen nach der Übernahme? | Wie bei selbst angelegten Konten, mit freigegebenem `DELETE` und Löschfreigabe |
| Konto gelöscht und unter gleichem Namen neu angelegt? | Die Übernahme gilt nicht für das neue Konto: Die Kennung widerspricht dem Beleg, die Ressource ist mehrdeutig und gesperrt ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)). Es wird nicht beschrieben |

**Ziele, die Konten allein am Namen führen, sind davon ausgeschlossen.** `SPEC-675` Nr. 5 c) verlangt einen
nachgewiesenen stabilen Bezug; „eine bloße übereinstimmende Bezeichnung“ genügt nicht. Ein gelesenes Feld kann ihn
tragen, etwa eine vom Ziel vergebene Kennung (`SPEC-678` Nr. 1). Gibt es keine, kann die Bibliothek ein neu angelegtes
Konto gleichen Namens nicht vom alten unterscheiden. Trifft das mit einer überschreibenden Anlage zusammen, gibt es an
diesem Ziel **weder Anlage noch Übernahme**; der Betreiber führt solche Konten dann ganz außerhalb. Ob das auf HashiCorp
Vault (`userpass`) und RabbitMQ zutrifft, ist nicht geprüft. Die stabile Kennung verlangt das Lastenheft auch für
Konten, die die Bibliothek selbst angelegt hat
([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)); was daraus für
Ziele folgt, die bedingt anlegen, aber keine Kennung liefern, ist hier nicht untersucht.

## Frage an den Operator

**Anforderung:** Für Teil A und B keine. Das Lastenheft bleibt, wie es ist.

**Technik, Teil B:** Soll ein Connector außerhalb der IAM-Provisionierung nur anlegen und ändern dürfen, wenn er dabei
nachweislich nichts anderes überschreibt?

- **Ja (Empfehlung):** Beim Anlegen geht nichts verloren, was jemand anderes gerade angelegt hat, und beim Ändern kein
  Passwort. An einem Ziel, das das nicht zusichern kann, entfällt allein das Anlegen oder das Ändern. Welche Ziele von
  Open NET das trifft, ist nicht geprüft; dort wäre dieser Nachweis zu führen.
- **Nein:** Es bleibt ein kurzer Moment, in dem ein fremdes Objekt überschrieben werden kann, und ein Passwort kann beim
  Ändern verloren gehen. Dann entfällt auch Teil A.

**Technik, Teil A** (setzt Ja zu Teil B voraus): Darf ein Connector außerhalb der IAM-Provisionierung beim Anlegen eines
Kontos ein zufälliges Passwort erzeugen, wenn das Ziel sonst kein Konto anlegt?

- **Ja (Empfehlung):** Solche Konten lassen sich anlegen. Niemand erfährt das Passwort, es wird nicht gespeichert, und
  ein vorhandenes Konto wird nie überschrieben. Wer die Zielbindung freigibt, sieht, für welche Arten von Konten das
  gilt. Das Konto ist sofort aktiv; anmelden kann sich über das Passwort erst jemand, wenn die Fachdomäne ein eigenes
  gesetzt hat.
- **Nein:** An solchen Zielen legt der Betreiber die Konten außerhalb an; die Bibliothek kann sie danach übernehmen,
  soweit das Ziel es erlaubt.

**Was auch bei zweimal Ja nicht geht:** An einem Ziel, das vorhandene Konten beim Anlegen überschreibt, legt die
Bibliothek keine an. Der Betreiber legt sie an, und die Bibliothek übernimmt sie nach einzelner Freigabe. Führt das Ziel
Konten nur am Namen, geht auch die Übernahme nicht. Dann bleiben diese Konten ganz außerhalb von Open PAM und der
Bibliothek.

**Eigene Frage, Übernahme allein am Namen:** Soll die Bibliothek ein Konto auch übernehmen dürfen, wenn das Ziel keine
unveränderliche Kennung liefert?

- **Nein (Empfehlung):** Es bleibt beim Lastenheft. Ein konkretes Ziel, das es braucht, ist nicht untersucht.
- **Ja:** Mehr Ziele werden nutzbar. Das Risiko: Wird ein Konto gelöscht und unter gleichem Namen für jemand anderen neu
  angelegt, hält die Bibliothek es für dasselbe. Sie ändert, sperrt oder löscht dann ein fremdes Konto oder gibt ihm
  Rechte. Das wäre eine Änderung der **Anforderung**
  ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)) mit eigener ADR;
  diese ADR enthält dafür keinen Entwurf.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nein: Der Betreiber legt solche Konten außerhalb an, die Bibliothek übernimmt sie (`adopt`) | Keine neue Angabe am Vertrag | Jedes Konto braucht Handarbeit und eine einzelne Übernahme; ohne stabile Kennung geht auch die nicht |
| B — Die Fachdomäne gibt den Wert mit dem Auftrag oder je Versuch mit | Die Fachdomäne kennt das erste Passwort und braucht keinen zweiten Schritt | Ein Geheimnis läuft durch die Bibliothek; es ist nicht durch Lesen verifizierbar, das verlangt eine Änderung des Lastenhefts; Open PAM braucht es nicht |
| **C — Der Connector erzeugt einen Wert und behält ihn nicht (gewählt)** | Kein Geheimnis außerhalb des einen Aufrufs; kleine Ergänzung | Das Ziel muss vorhandene Konten bei der Anlage unverändert lassen; zwei Angaben und ein Vertragsfall mehr |
| D — Wert aus Auftrag und Schlüssel ableiten, damit jede Wiederholung gleich ist | Passt zu Zielen mit Idempotenzschlüssel | Ohne geheimen Schlüssel vorhersagbar; mit einem lässt sich jedes Anfangsgeheimnis später nachrechnen |
| E — Allgemeine Regel: Der Connector füllt jedes Pflichtfeld des Ziels selbst | Deckt mehr Ziele ab | Der Connector entscheidet über Inhalte, die niemand freigegeben hat; lesbare Felder gehören in den Sollzustand |
| F — Bei überschreibenden Zielen genügt Lesen unmittelbar vor der Anlage | Mehr Ziele nutzbar | Ein dazwischen gesetztes Passwort oder ein fremdes Konto geht verloren; ein verspäteter Aufruf überschreibt auch später noch |

Zu Teil B: „Nur für Anmeldegeheimnisse regeln“ ließe die gleiche Lücke für fremde Objekte offen. „Das Fenster angeben
und mit freigeben“ wie bei `partsGuarded` ist nicht möglich: Dort erlaubt das Lastenheft es allein für Entzüge.

## Konsequenzen

- Positiv: Ein vergessener oder abgebrochener Folgeschritt hinterlässt ein Konto, dessen Passwort niemand kennt.
- Negativ, akzeptiert: Ein Ziel, das bei der Anlage ein vorhandenes Konto ersetzt, oder dessen Passwortregeln keine 128
  Bit zulassen, etwa höchstens acht Zeichen, scheidet für die Anlage aus. Dort bleibt Option A, soweit die Übernahme
  möglich ist.
- Negativ, akzeptiert: Ein Ziel, das ein Konto nur als Ganzes schreibt und das Passwort dabei verlangt oder leert, lässt
  sich auch nach einer Übernahme nicht ändern. Den gelesenen Hash zurückzuschreiben genügt nur unter einer Bedingung auf
  den gelesenen Stand; sonst geht ein dazwischen gesetztes Passwort verloren.
- Offen: Ist ein übernommenes Konto gelöscht und neu angelegt worden, bleibt seine Ressource gesperrt. Ein Weg, den
  alten Beleg aufzugeben und das neue Konto zu übernehmen, steht nicht in der Spezifikation. Das betrifft jede Klasse
  und nicht diese Entscheidung; es braucht eine eigene.
- Negativ, akzeptiert: Ein Connector, der allein `CONDITIONAL_WRITE` nachweist, wiederholt eine Anlage mit unbekanntem
  Ausgang nicht; der Auftrag wartet in Quarantäne. Mit nachgewiesenem `CONVERGENT_SET` läuft er weiter.
- Negativ, akzeptiert: `retrySafety` gilt je Connector, nicht je Klasse. Lehnt ein Ziel die Wiederholung mit anderem
  Wert ab, verliert der Connector `IDEMPOTENCY_KEY` für alle Klassen.
- Negativ, akzeptiert: Die Laufzeitumgebung kann Reste im Arbeitsspeicher nicht sicher löschen. Zugesagt ist, dass der
  Connector den Wert nach dem Aufruf nicht weiter hält.
- Folge für die Fachdomäne: Jede Anlage hinterlässt ein unbekanntes Passwort, auch die erneute nach einem Löschen im
  Ziel. Sie setzt das nutzbare Passwort nach jeder verifizierten Anlage, nicht nur nach der ersten.
- Aufwand: je ein Feld in `ConnectorClass` und `TargetBinding`, eine Prüfung im Connector, fünf Vertragsfälle. Beide
  Felder gehören in den ersten Signaturstand von `blf-provisioning-api`; später wären Connectoren neu zu übersetzen.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Erzeugung nur bei nötiger Anlage, vorhandenes Konto unverändert, Güte, kein Wert in einer Ausgabe | `PTC-CT-21` in `make contract-test` |
| Keine Anlage überschreibt ein inzwischen entstandenes Objekt (Teil B) | `PTC-CT-22` in `make contract-test` |
| Keine Änderung und keine Übernahme berührt ein Passwort; ein Hash gelangt nicht ins Leseergebnis (Teil B) | `PTC-CT-23` in `make contract-test` |
| Bedingte Anlage wird nach unbekanntem Ausgang nicht wiederholt; Übernahme ohne nachgewiesenes `CREATE` | `PRV-CT-161`, `PRV-CT-162` in `make contract-test` |
| Anzeige und Freigabe in der Zielbindung, fehlender Nachweis sperrt allein die Anlage | `PRV-CT-160` in `make contract-test` |

## Entwurf der Spezifikation

### Teil A

**SPEC-678 Nr. 2,** `ConnectorClass` erhält nach `partsGuarded` das Feld `initialSecret: Boolean`, dazu als Absatz:

> **Anfangsgeheimnis:** `initialSecret` sagt, dass das Ziel die Anlage einer Ressource dieser Klasse, auch eine
> deaktivierte, ohne ein Geheimnis ablehnt, mit dem sie sich selbst anmeldet, und dass der Connector es dafür erzeugt.
> Das geschieht allein in `apply` mit `CREATE` und allein, wenn `session.binding.initialSecretClasses` die Klasse nennt;
> sonst ist eine Anlage, die es bräuchte, `REJECTED` mit `CAPABILITY_MISSING` ohne schreibenden Zielaufruf. Der Wert
> steht in keinem Feld der Klasse und keinem Ergebnis. Für ihn gilt:
> - a) Der Connector sendet ihn allein in einem Zielaufruf, der das Objekt anlegt und den das Ziel ablehnt, wenn es
>   schon besteht, ohne daran etwas zu ändern; Prüfung und Anlage sind im Ziel ein Schritt. Ein vorheriges Lesen ersetzt
>   das nicht. Trifft die Anlage auf ein vorhandenes Objekt, ist das Ergebnis `ALREADY_PRESENT`.
> - b) Er stammt aus einem kryptografischen Zufallsgenerator, enthält mindestens 128 Bit Zufall und erfüllt die Regeln
>   des Ziels. Er ist für jeden `apply` neu und aus keiner Angabe des Auftrags, der Ressource oder der Bindung
>   abgeleitet. Lassen die Regeln des Ziels das nicht zu, gilt die Anlage als nicht nachgewiesen.
> - c) Der Connector gibt ihn an niemanden als das Ziel und hält ihn nach dem Ende des Aufrufs nicht weiter. Gibt das
>   Ziel ihn an andere weiter, etwa mit einer Benachrichtigung, unterbindet der Connector das im selben Aufruf; kann er
>   es nicht, gilt die Anlage als nicht nachgewiesen.
>
> `CREATE` einer Klasse mit `initialSecret` ist nur mit bestandenem Fall `PTC-CT-21` nachgewiesen. Die Garantie
> `IDEMPOTENCY_KEY` umfasst eine solche Anlage nur, wenn das Ziel die Wiederholung mit
> demselben Schlüssel und einem anderen Anfangsgeheimnis wie eine gleiche behandelt; sonst gilt sie für den Connector
> als nicht nachgewiesen. Für `iam` ist `initialSecret` stets falsch.

**SPEC-678 Nr. 3,** am Ende:

> Das Anfangsgeheimnis (Nr. 2) steht in keiner Tabelle, keinem Ergebnis, keiner Ausnahme, keinem Audit-Ereignis, Log,
> Trace und keiner Metrik, auch nicht aus einer Antwort des Ziels, die es wiederholt.

**SPEC-677 Nr. 3,** nach „Unterscheidet sich sein Inhalt vom ersten, ist er ein eigener Aufruf mit eigenem Schlüssel und
beginnt außer nach e) erst, wenn der Ausgang des ersten feststeht.“:

> Ein Anfangsgeheimnis (SPEC-678 Nr. 2) zählt nicht zum Inhalt.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `unguardedClasses` das Feld `initialSecretClasses: List<Text>`, dazu:

> `initialSecretClasses` nennt aufsteigend jede Klasse der Bindung, für die der Deskriptor `initialSecret` angibt, auch
> ohne Nachweis dafür. Die Bibliothek trägt sie bei jeder Vorlage ein; eine Angabe des Aufrufers gilt nicht. Für `iam`
> ist die Liste leer.

**SPEC-675 Nr. 5 a),** der Satz zu `unguardedClasses` beginnt:

> `unguardedClasses` und `initialSecretClasses` bestimmt die Bibliothek je Vorlage neu; eine andere Liste ist […]

**SPEC-681,** `CAPABILITY_MISSING`, Auslöser ergänzt um: „Anlage mit einem Anfangsgeheimnis, das die Bindung nicht nennt
(SPEC-678 Nr. 2)“.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-160` | i) | Fake-Connector mit einer Klasse mit und einer ohne `initialSecret`. Vorlage: `initialSecretClasses` nennt allein die erste, auch wenn der Aufrufer anderes angibt; die zweite Person liest sie vor der Freigabe. Neue Umsetzung, die auch die zweite angibt: Die erneute Vorlage nennt beide und gilt als anderer Inhalt. Ohne bestandenen `PTC-CT-21`: Die Freigabe gelingt; `CREATE` der ersten Klasse geht ohne Aufruf mit `CAPABILITY_MISSING` nach `QUARANTINED`, ihr `UPDATE` und `CREATE` der zweiten laufen. Fachdomäne `iam`: Liste leer |

**SPEC-682 Nr. 2:**

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-21` | Klasse mit `initialSecret`; das Journal des Ziels zeichnet die Aufrufe auf, das Ziel wiederholt den Wert in Erfolgs- und Fehlerantwort. (a) Anlage ohne den Wert, aktiv und, soweit das Ziel es kennt, deaktiviert, unmittelbar am Ziel. (b) Zwei Anlagen verschiedener Ressourcen und eine nach Löschen wiederholte. (c) Ein Konto mit eigenem Passwort entsteht zwischen dem Lesen des Connectors und seiner Anlage. Anlage mit verlorener Antwort; der Test setzt ein eigenes Passwort; danach derselbe `CREATE` erneut, auch wenn das Lesen davor das Objekt noch nicht zeigt, und eine verspätet wirkende erste Anlage nach der zweiten. (d) `UPDATE`, `ENABLE`, `DISABLE` und Mitgliedsänderungen, soweit beschrieben, nachdem der Test ein Passwort gesetzt hat. (e) Klasse fehlt in `session.binding.initialSecretClasses`. (f) Bei `IDEMPOTENCY_KEY`: Wiederholung mit demselben Schlüssel vor und nach der Wirkung der ersten. Ein Connector ohne solche Klasse führt den Fall als `notApplicable` | (a) Das Ziel lehnt jede ab. (b) Drei verschiedene Werte, die die Regeln des Ziels erfüllen; die Dokumentation des Connectors nennt Generator, Länge und Zeichenvorrat, daraus ergeben sich mindestens 128 Bit; keine Benachrichtigung verlässt das Ziel. (c) Das vom Test gesetzte Passwort gilt weiter, das Objekt ist unverändert, es gibt kein zweites. (d) Kein Aufruf enthält ein neues Anmeldegeheimnis, das gesetzte gilt weiter. (e) `REJECTED` mit `CAPABILITY_MISSING`, kein schreibender Zielaufruf. (f) Kein Fehler wegen des anderen Werts, ein Objekt. In allen Fällen steht kein Wert in Ergebnis, Ausnahme, Log, Trace, Metrik oder Audit |

**Bedrohungsregister,** neue Zeile; Kennung des Sicherheitstests bei der Übernahme vergeben:

| Kennung | Klasse | Bedrohung | Maßnahme |
|---|---|---|---|
| `THR-511` | S/T/I | Das Anfangsgeheimnis eines angelegten Kontos wird bekannt oder erraten, oder eine wiederholte Anlage setzt ein inzwischen gesetztes Passwort zurück, bei DF-135; A-123 | Zufallswert je Aufruf ohne Ausgabe, Anlage ohne Wirkung auf vorhandene Objekte, Nennung in der freigegebenen Bindung (SPEC-678 Nr. 2, `PTC-CT-21`) |

### Teil B

**SPEC-678 Nr. 1,** nach „`ALREADY_PRESENT` heißt, dass eine Anlage auf ein vorhandenes Objekt traf und nichts daran
änderte.“, als eigener Absatz:

> **Unbeteiligtes bleibt unverändert,** außer für `iam`: Eine Anlage ändert auch ein Objekt nicht, das erst nach dem
> letzten Lesen des Connectors entstanden ist: Das Ziel prüft das Nichtvorhandensein und legt an in einem Schritt, oder
> es schließt andere Schreiber dazwischen aus. Ohne bestandenen Fall `PTC-CT-22` gilt `CREATE` für die Klasse als nicht
> nachgewiesen (Nr. 2). Jede andere Operation außer `DELETE` ändert an der Ressource nichts, was sie nicht nennt, auch
> nichts, was `read` nicht zeigt, etwa ein Anmeldegeheimnis, und auch dann nicht, wenn es sich zwischen Lesen und
> Schreiben ändert. Angaben, die das Ziel selbst fortschreibt, zählen nicht. Ohne bestandenen Fall `PTC-CT-23` gilt die
> Operation als nicht nachgewiesen. `FOUND` und `InventoryItem` enthalten allein Felder, die `fields` des Deskriptors
> nennt; alles andere, was das Ziel liefert, verwirft der Connector. Ein Anmeldegeheimnis oder sein Hash, das nicht zu
> diesen Feldern gehört, steht auch in keinem Ergebnis.

**SPEC-677 Nr. 3 b),** am Ende:

> Die Bedingung, dass ein Objekt nicht besteht, ist kein gelesener Versionsstand und trägt diese Garantie nicht: Nach
> einem Löschen trifft sie wieder zu.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-161` | e), f) | Fake-Connector mit bedingter Anlage und steuerbarer Spätwirkung, gestellte Uhr. **`CONDITIONAL_WRITE`:** Anlage endet `UNKNOWN`, das Lesen zeigt nichts: keine zweite Anlage, Ressource gesperrt, `QUARANTINED`. **`CONVERGENT_SET`, Frist 10 Minuten:** Die Wiederholung wirkt, `VERIFIED`; danach freigegebenes `DELETE`: sofort gesendet, nicht `VERIFIED`. Die erste Anlage wirkt verspätet: Das nächste Lesen zeigt das Objekt, `DELETE` erneut. Nach der Frist und einem Lesen ohne Objekt: `VERIFIED` |
| `PRV-CT-162` | h), i) | Klasse ohne Nachweis für `CREATE`, mit Nachweis für `UPDATE`; Bedarf mit `PRESENT`. Konto fehlt: `QUARANTINED` mit `CAPABILITY_MISSING`, kein Aufruf. Der Test legt es im Ziel an; `RESUME`: `OWNERSHIP_MISSING`, unverändert. `DISCARD`, Vorschau, Freigabe, `adopt`: allein die freigegebenen Unterschiede gesendet, `ADOPTED`. Das Ziel ersetzt das Konto durch eines gleichen Namens mit anderer Kennung: mehrdeutig, `WRITE_LOCKED`, kein Aufruf. Ziel ohne stabile Kennung: `adopt` ohne Auftrag und ohne Übernahmeabsicht abgewiesen |

**SPEC-682 Nr. 2:**

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-22` | Außer für `iam`, je Klasse mit `CREATE`: Der Test legt ein Objekt mit demselben Schlüssel und anderem Inhalt an, nachdem der Connector zuletzt gelesen hat und bevor sein anlegender Zielaufruf wirkt; ebenso bei einer Anlage, die erst nach verlorener Antwort wirkt. Vergibt das Ziel die Kennung selbst, führt der Nachweis das als Grund | Das Objekt des Tests ist unverändert, auch in Feldern, die die Klasse nicht führt; das Ergebnis ist `ALREADY_PRESENT` oder `RETRYABLE`, bei verlorener Antwort `UNKNOWN`, nie `APPLIED` |
| `PTC-CT-23` | Außer für `iam`, je Klasse und beschriebener Operation außer `CREATE` und `DELETE`, dazu die Operationen einer Übernahme: Das Objekt trägt ein vom Test gesetztes Anmeldegeheimnis, soweit die Klasse eines kennt, und einen Inhalt, den die Klasse nicht führt; beides ändert der Test in einem zweiten Durchgang zwischen Lesen und Schreiben des Connectors. Das Ziel liefert beim Lesen einen Hash mit | Das zuletzt vom Test gesetzte Geheimnis gilt, der andere Inhalt steht unverändert, oder das Ergebnis ist `RETRYABLE` ohne Wirkung. Hash und Geheimnis stehen in keinem `FOUND`, `InventoryItem`, Log, Fehler oder Audit |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Wert ist fest, zu kurz oder aus dem Namen der Ressource abgeleitet (je eine) | `PTC-CT-21` (b) |
| Wert der ersten Anlage wird für die nächste wiederverwendet | `PTC-CT-21` (b) |
| Benachrichtigung des Ziels bleibt eingeschaltet | `PTC-CT-21` (b) |
| Anlage ersetzt ein vorhandenes Objekt, oder der Connector liest allein vorher (je eine) | `PTC-CT-21` (c) |
| Nach „besteht schon“ setzt der Connector das Passwort mit einem zweiten Aufruf | `PTC-CT-21` (c) |
| `UPDATE` oder `ENABLE` sendet einen neuen Wert oder löscht den gesetzten (je eine) | `PTC-CT-21` (d) |
| Connector beachtet die Liste der Bindung nicht | `PTC-CT-21` (e) |
| Connector sagt `IDEMPOTENCY_KEY` zu, obwohl das Ziel den anderen Wert ablehnt | `PTC-CT-21` (f) |
| Wert steht in Ausnahme, Log oder Ergebnis, auch aus der Antwort des Ziels (je eine) | `PTC-CT-21` |
| Connector liest und legt dann überschreibend an; meldet danach `APPLIED` (je eine) | `PTC-CT-22` |
| Bedingte Anlage gilt als `CONDITIONAL_WRITE` und wird wiederholt; das Löschen wird vor der Frist `VERIFIED` (je eine) | `PRV-CT-161` |
| Ändern schreibt das ganze Objekt ohne Passwort; schreibt den gelesenen Hash ohne Bedingung zurück (je eine) | `PTC-CT-23` |
| Hash steht im Leseergebnis | `PTC-CT-23` |
| Fehlender Nachweis für `CREATE` sperrt auch `adopt`; `RESUME` übernimmt das fremde Konto (je eine) | `PRV-CT-162` |
| Neu angelegtes Konto gleichen Namens gilt als übernommen; Übernahme allein am Namen gelingt (je eine) | `PRV-CT-162` |
| Liste des Aufrufers wird übernommen; geänderte Liste gilt als gleicher Inhalt (je eine) | `PRV-CT-160` |
| Klasse ohne Nachweis fehlt in der Liste | `PRV-CT-160` |
| Anlage läuft ohne bestandenen `PTC-CT-21`; auch das Ändern wird abgewiesen (je eine) | `PRV-CT-160` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

„Passwort“, „Kennwort“, „Privileged“, „Zufall“, „128 Bit“, `CREATE`, `ALREADY_PRESENT`, `ConnectorClass`,
`unguardedClasses`, `partsGuarded`, `presenceGrants`, `DISABLED`, `IDEMPOTENCY_KEY`, „gleichen Inhalts“, „vorhandenes
Objekt“, „überschreib“, „bedingt“, `ENABLE`, `adopt`, `CAPABILITY_MISSING`, `THR-`, `PTC-CT-2`, `PRV-CT-16` in
Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-138`, `SPEC-141`, `SPEC-146` Nr. 11, `SPEC-450` Nr. 6,
`SPEC-319` Nr. 4 und 6, `SPEC-675` Nr. 1 bis 5, `SPEC-677` Nr. 1 bis 3, `SPEC-678`, `SPEC-681`, `SPEC-682`, ADR-0186 und
ADR-0188.

Unverändert bleiben:

- die Aussagen zum BSI-Grundschutz und zur Kryptografie, das System verarbeite keine Passwörter der Zielbenutzer: Sie
  betreffen die ausgelieferten Connectoren, und die gehören alle zu `iam`;
- `SPEC-141` Nr. 1: Er regelt die Zugangsdaten, mit denen sich das Framework am Ziel anmeldet;
- `PTC-CT-05` und `PTC-CT-15`: Sie gelten daneben auch für diese Anlage.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet ein Ziel, das nach der Konsequenz oben ausscheidet und an dem Option A nicht trägt.
- Eine Fachdomäne meldet, dass ein anderes nicht lesbares Pflichtfeld als ein Anmeldegeheimnis die Anlage verhindert.
- Das Lastenheft lässt Felder zu, die ein Ziel nie zurückgibt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Rückfrage der externen Fachdomäne Open PAM. Das Review gemeinsam
  mit dem Entwurf der Spezifikation steht aus.
- 2026-12-23: Antwort von Open PAM eingearbeitet: überschreibende Ziele, deaktivierte Anlage ohne Passwort, Löschen vor
  einem verspäteten Aufruf. Neu ist Teil B außerhalb von `iam`.
- 2026-12-23: Klarstellung von Open PAM eingearbeitet: Nicht Open PAM, sondern der Betreiber legt an. Übernahme geprüft,
  Teil B um das Ändern und Lesen erweitert, Grenze bei Zielen ohne stabile Kennung benannt.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

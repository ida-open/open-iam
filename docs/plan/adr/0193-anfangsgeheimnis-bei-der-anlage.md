# ADR-0193: Verlangt ein Ziel beim Anlegen ein Passwort, erzeugt der Connector einen Wert, den niemand erfährt

**Status:** Accepted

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

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3,
Nr. 4 a) und Nr. 5 a), c), d),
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

**Lesart zu [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b) und c):**
„Vorhandene Port- und Connector-Verträge“ bleiben „unverändert“, und die Klassifikation „setzt keine zusätzlichen
Connector-Fähigkeiten“ voraus. Das steht `identityField` nicht entgegen: Es nennt allein, unter welchem Feld eine
Tatsache steht, die c) schon verlangt. `targetIdentity` gehört zur Übernahme, nicht zur Klassifikation. Einen
Signaturstand von `blf-provisioning-api` gibt es noch nicht.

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
verspätete erste Anlage es wieder an, mit einem Passwort, das niemand kennt. Überschrieben wird nichts. Der offene
Aufruf bleibt vermerkt, und ein Löschen durch die Bibliothek gilt erst als verifiziert, wenn er nicht mehr wirken kann
(`SPEC-677` Nr. 3 f)). Erscheint das Konto vorher wieder, trägt es in der Regel eine neue Kennung. Mit eigenem Merkmal
wird es erneut gelöscht, sonst bleibt es stehen und wird gemeldet: Es könnte auch ein fremdes sein. Löscht jemand
anderes das Konto, obwohl es weiter verlangt ist, widerspricht das Wiederentstandene dem Beleg: Die Ressource ist
mehrdeutig und gesperrt.

„Nur anlegen, wenn nicht vorhanden“ ist kein `CONDITIONAL_WRITE`: Nach dem Löschen trifft die Bedingung wieder zu,
während [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f) (2)
eine gelesene Version verlangt, an der der verspätete Aufruf scheitert. Teil B stellt das klar.

**Zugang vor dem ersten nutzbaren Passwort.** Lässt das Ziel eine deaktivierte Anlage ohne Passwort zu, gibt es kein
Anfangsgeheimnis: Der Connector legt deaktiviert an, und das Aktivieren ist ein eigener Schritt desselben Auftrags.
Lehnt das Ziel ihn ohne Passwort ab, steht der Auftrag in Quarantäne, die eigene Anlage ist aber belegt; die Fachdomäne
setzt das Passwort und nimmt ihn wieder auf. In allen anderen Fällen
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

Ohne Nachweis entfällt allein die betroffene Operation, auch wenn sie sperrt oder ein Recht entzieht. Schreibt ein Ziel
ein Konto etwa nur als Ganzes, bleibt dort das Löschen. Teil A setzt Teil B voraus. Für `iam` bleibt es bei `SPEC-450`
Nr. 6 a), `SPEC-138` Nr. 7 und den Regeln je Ziel; bei Vault liest der Connector unmittelbar vor der Anlage (`SPEC-146`
Nr. 11), das kleine Fenster dazwischen besteht dort weiter
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)).

### Woran die Bibliothek ein Konto wiedererkennt

[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) verlangt für jedes
eigene Objekt eine passende stabile Kennung, auch wenn die Bibliothek es selbst angelegt hat. Heute sagt keine Stelle,
wo der Connector sie nennt, und kein Fall prüft sie am echten Ziel. Ein Connector, der den Namen als Kennung ausgibt,
bestünde alles und hielte ein neu angelegtes Konto für das alte. Wir legen fest:

1. Der Connector nennt je Klasse das Feld des Leseergebnisses, das die Kennung trägt (`identityField`).
2. Tragen kann sie dreierlei: eine vom Ziel vergebene Kennung; der Name, wenn das Ziel ihn nie wieder vergibt; oder ein
   eindeutiger Wert, den die Anlage in ein lesbares Feld schreibt. Der dritte Weg gilt allein für selbst angelegte
   Konten, denn bei einem fremden steht der Wert vorher nicht.
3. Ein neuer Vertragsfall löscht das Konto am Ziel, legt es gleichnamig neu an und verlangt eine andere Kennung. Ohne
   ihn gelten Anlage und Übernahme dieser Klasse als nicht nachgewiesen. Bestehendes Eigentum bleibt.
4. Jeder Schreibauftrag an den Connector außer der Anlage nennt die zuletzt gelesene Kennung
   (`WriteOperation.targetIdentity`). Nimmt das Ziel sie als Adresse oder Bedingung an, schreibt der Connector allein
   so; sonst liest er sie unmittelbar vor dem Schreiben erneut. Trifft er ein anderes Konto an, schreibt er nicht.

### Übernahme eines vom Betreiber angelegten Kontos

**Der vorhandene Weg trägt sie mit einer Ergänzung.** Die Freigabe gilt einem Konto mit einer bestimmten Kennung, aber
`adopt` nennt bisher nur den Namen. Würde das Konto nach der Freigabe durch ein gleichnamiges ersetzt, übernähme die
Bibliothek das neue. Deshalb erhält `adopt` die freigegebene Kennung (`targetIdentity`). Die Bibliothek vergleicht sie
vor jedem Schreiben und beim abschließenden Lesen; ein ersetztes Konto wird nicht übernommen. Außerdem gelten
Teil B Nr. 2 und 3 und der vorige Abschnitt.

| Frage | Antwort |
|---|---|
| Geht `adopt`, wenn `CREATE` nicht nachgewiesen ist? | Ja. Freigabe und Nachweis gelten je Operation (`SPEC-677` Nr. 2 e), `SPEC-678` Nr. 2); eine Übernahme sendet kein `CREATE`. Ausnahme: Klassen in `unguardedClasses` |
| Was geschieht mit dem Bedarf `PRESENT`, solange das Konto fehlt? | Der Bedarf wird erfasst. Der anlegende Auftrag endet ohne Aufruf in `QUARANTINED` mit `CAPABILITY_MISSING` |
| Wie geht es weiter, wenn der Betreiber es angelegt hat? | Das Konto ist fremd (`SPEC-675` Nr. 6). Die Fachdomäne verwirft den wartenden Auftrag mit `DISCARD`, zeigt die Vorschau samt Kennung, gibt einzeln frei und ruft `adopt` mit dieser Kennung (`SPEC-675` Nr. 5 c), d)). `RESUME` allein genügt nicht: Es endet mit `OWNERSHIP_MISSING` |
| Bleibt das Passwort unberührt? | Die Übernahme schreibt allein die freigegebenen Unterschiede; ein Anfangsgeheimnis gibt es dabei nie. Dass das Ziel das Passwort dabei nicht verliert, belegt Teil B |
| Löschen nach der Übernahme? | Wie bei selbst angelegten Konten, mit freigegebenem `DELETE` und Löschfreigabe |
| Konto gelöscht und unter gleichem Namen neu angelegt? | Die Übernahme gilt nicht für das neue Konto: Die Kennung widerspricht dem Beleg, die Ressource ist mehrdeutig und gesperrt ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)). Es wird nicht beschrieben. Ein Weg zurück braucht eine eigene Entscheidung |

**Ziele, die Konten allein am Namen führen,** sind für die Übernahme ausgeschlossen: „Eine bloße übereinstimmende
Bezeichnung“ genügt nach `SPEC-675` Nr. 5 c) nicht. Lässt sich dort auch kein eindeutiger Wert lesbar ablegen, sind sie
auch für die Anlage ausgeschlossen. Das folgt schon heute aus dem Lastenheft; diese ADR macht es sichtbar und prüfbar.
Der Betreiber führt solche Konten ganz außerhalb. Ob das auf HashiCorp Vault (`userpass`) und RabbitMQ zutrifft, ist
nicht geprüft.

**`iam`** bleibt unverändert: Vorschau und Bestätigung laufen dort allein über den eigenen Weg (`SPEC-675` Nr. 5 e)),
nicht über `adopt` der Bibliothek. `identityField` ist leer, und die Nachweise je Ziel gelten weiter.

## Frage an den Operator

**Anforderung:** Für Teil A und B keine. Das Lastenheft bleibt, wie es ist. Auch die Prüfung der Kennung und die Angabe
der freigegebenen Kennung bei der Übernahme führen allein aus, was es schon verlangt; sie gehören zu Teil B.

**Technik, Teil B:** Soll ein Connector außerhalb der IAM-Provisionierung nur anlegen und ändern dürfen, wenn er dabei
nachweislich nichts anderes überschreibt?

- **Ja (Empfehlung):** Beim Anlegen geht nichts verloren, was jemand anderes gerade angelegt hat, und beim Ändern kein
  Passwort. An einem Ziel, das das nicht zusichern kann, entfällt die betroffene Operation. Das kann auch das Sperren
  eines Kontos oder der Entzug eines Rechts sein, etwa wenn das Ziel ein Konto nur als Ganzes schreibt. Dort bleibt das
  Löschen, wenn es freigegeben ist; sonst handelt der Betreiber am Ziel. Welche Ziele von Open NET und Open PAM das
  trifft, ist nicht geprüft; dort wäre dieser Nachweis zu führen.
- **Nein:** Es bleibt ein kurzer Moment, in dem ein fremdes Objekt überschrieben werden kann, und ein Passwort kann beim
  Ändern verloren gehen. Dann entfällt auch Teil A.

**Technik, Teil A** (setzt Ja zu Teil B voraus): Darf ein Connector außerhalb der IAM-Provisionierung beim Anlegen eines
Kontos ein zufälliges Passwort erzeugen, wenn das Ziel sonst kein Konto anlegt?

- **Ja (Empfehlung):** Solche Konten lassen sich anlegen, wenn das Ziel ein neu angelegtes Konto von einem früheren
  gleichen Namens unterscheiden lässt. Niemand erfährt das Passwort, es wird nicht gespeichert, und ein vorhandenes
  Konto wird nie überschrieben. Wer die Zielbindung freigibt, sieht, für welche Arten von Konten das gilt. Das Konto
  ist sofort aktiv; anmelden kann sich über das Passwort erst jemand, wenn die Fachdomäne ein eigenes gesetzt hat.
- **Nein:** An solchen Zielen legt der Betreiber die Konten außerhalb an; die Bibliothek kann sie danach übernehmen,
  soweit das Ziel es erlaubt.

**Was auch bei zweimal Ja nicht geht:**

- **Ziele, die vorhandene Konten beim Anlegen überschreiben:** Dort legt die Bibliothek keine Konten an. Der Betreiber
  legt sie an, und die Bibliothek übernimmt sie nach einzelner Freigabe.
- **Ziele, die Konten nur am Namen führen und keinen eindeutigen, lesbaren Wert speichern können:** Dort verwaltet die
  Bibliothek gar keine Konten, auch keine selbst angelegten. Das ist schon heute so
  ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)), und Teil A
  hilft dort nicht. Die Bibliothek könnte ein gelöschtes und neu angelegtes Konto nicht vom alten unterscheiden. Solche
  Konten bleiben ganz außerhalb von Open PAM und der Bibliothek. Dasselbe gilt für andere Objekte, etwa Regeln bei Open
  NET; dort könnte ein Beschreibungsfeld den Wert tragen. Welche Ziele das trifft, ist nicht geprüft.
- **Außerhalb gelöschte und gleichnamig neu angelegte Konten:** Die Bibliothek ändert das neue nicht und kann es bisher
  auch nicht einfach erneut übernehmen. Darüber wird vor der ersten festen Fassung der Schnittstelle
  eigens entschieden.
- **Ein Konto, das genau im Moment des Schreibens ersetzt wird:** Nimmt das Ziel nur den Namen an, kann eine Änderung,
  Sperre oder Löschung dann das neue Konto treffen. Das Fenster ist kurz und besteht schon heute. Eine Änderung fällt
  beim Lesen danach auf, eine Löschung nicht.

**Eigene Frage, Verwaltung allein am Namen:** Soll die Bibliothek ein Konto auch dann übernehmen oder nach eigener
Anlage weiterführen dürfen, wenn das Ziel es nur am Namen führt?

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
- Offen: Ist ein geführtes Konto außerhalb gelöscht und neu angelegt worden, bleibt seine Ressource gesperrt. Heute gibt
  es zwei schwere Auswege: Die Fachdomäne löscht das Quellobjekt, oder sie legt die ganze Bindung still und legt eine
  neue vor. Das betrifft jede Klasse und braucht eine eigene Entscheidung.
- Negativ, akzeptiert: Ohne Nachweis nach Teil B entfällt an einem Ziel auch das Sperren und der Entzug über die
  betroffene Operation. Eine Schutzmaßnahme wird dort als blockiert gemeldet, statt ein Passwort zu verlieren.
- Negativ, akzeptiert: Wird ein Konto genau zwischen dem letzten Lesen und dem Schreiben ersetzt, trifft die Änderung
  das neue. Das gilt wie bei jeder Änderung an einem eigenen Konto, außer das Ziel nimmt die Kennung als Adresse oder
  Bedingung an. Das Lesen danach erkennt es, und die Fachdomäne erfährt davon; bei einer Übernahme entsteht kein
  Eigentum. Nach einem Löschen ist es nicht feststellbar.
- Negativ, akzeptiert: Ein nach dem Löschen verspätet entstandenes Konto ohne eigenes Merkmal bleibt stehen. Niemand
  kennt sein Passwort, es ist aber aktiv; der Betreiber entfernt es am Ziel.
- Negativ, akzeptiert: Ein Connector, der allein `CONDITIONAL_WRITE` nachweist, wiederholt eine Anlage mit unbekanntem
  Ausgang nicht; der Auftrag wartet in Quarantäne. Mit nachgewiesenem `CONVERGENT_SET` läuft er weiter,
  wenn die erste Anlage nicht gewirkt hat oder das Konto ein eigenes Merkmal trägt. Sonst trifft die Wiederholung auf
  ein Konto, das als fremd gilt, und es hilft allein die Übernahme.
- Negativ, akzeptiert: `retrySafety` gilt je Connector, nicht je Klasse. Lehnt ein Ziel die Wiederholung mit anderem
  Wert ab, verliert der Connector `IDEMPOTENCY_KEY` für alle Klassen.
- Negativ, akzeptiert: Die Laufzeitumgebung kann Reste im Arbeitsspeicher nicht sicher löschen. Zugesagt ist, dass der
  Connector den Wert nach dem Aufruf nicht weiter hält.
- Folge für die Fachdomäne: Jede Anlage hinterlässt ein unbekanntes Passwort, auch die erneute nach einem Löschen im
  Ziel. Sie setzt das nutzbare Passwort nach jeder verifizierten Anlage, nicht nur nach der ersten.
- Aufwand: zwei Felder in `ConnectorClass`, je eines in `TargetBinding` und `WriteOperation`, ein Parameter an
  `adopt`, zwei Prüfungen im Connector, eine in der Bibliothek und die Vertragsfälle `PRV-CT-160` bis `-163` und
  `PTC-CT-21` bis `-24`. Felder und Parameter gehören in den ersten Signaturstand von `blf-provisioning-api`:
  `DomainProvisioningPort` setzt auch die Fachdomäne um (`SPEC-675` Nr. 5 c) (1)), eine spätere Änderung bräche sie.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Erzeugung nur bei nötiger Anlage, vorhandenes Konto unverändert, Güte, kein Wert in einer Ausgabe | `PTC-CT-21` in `make contract-test` |
| Keine Anlage überschreibt ein inzwischen entstandenes Objekt (Teil B) | `PTC-CT-22` in `make contract-test` |
| Keine Änderung und keine Übernahme berührt ein Passwort; ein Hash gelangt nicht ins Leseergebnis (Teil B) | `PTC-CT-23` in `make contract-test` |
| Ein ersetztes Konto zeigt eine andere Kennung | `PTC-CT-24` in `make contract-test` |
| Ein nach dem Lesen der Bibliothek ersetztes Konto wird nicht beschrieben und nicht gelöscht | `PTC-CT-24` in `make contract-test` |
| Ein nach der Freigabe ersetztes Konto wird nicht übernommen | `PRV-CT-162` in `make contract-test` |
| Deaktivierte Anlage ist belegt, auch wenn das Aktivieren scheitert | `PRV-CT-163` in `make contract-test` |
| Bedingte Anlage wird nach unbekanntem Ausgang nicht wiederholt; Übernahme ohne nachgewiesenes `CREATE` | `PRV-CT-161`, `PRV-CT-162` in `make contract-test` |
| Anzeige und Freigabe in der Zielbindung, fehlender Nachweis sperrt allein die Anlage | `PRV-CT-160` in `make contract-test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Teil A und Teil B sind angenommen. Im
Wortlaut weicht er nicht ab; ergänzt sind Form und Verweise:

- Der Sicherheitstest zu `THR-511` ist `SEC-532`; er verweist auf `PTC-CT-21` und `PRV-CT-160`. Betriebsmodus und
  Schwere der Bedrohung stehen wie bei `THR-207`.
- Die Rückverfolgbarkeit zu
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) nennt die neuen Fälle.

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
(SPEC-678 Nr. 2)“ und „Anlage oder Erstübernahme ohne nachgewiesene stabile Kennung (SPEC-678 Nr. 1)“.
`OWNERSHIP_MISSING` ergänzt um „oder abweichende `targetIdentity` (SPEC-675 Nr. 5 d), SPEC-678 Nr. 1)“.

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
> nennt, und die in der Beschreibung des Connectors genannten Angaben, die stabile Kennung, Eigentum oder Teile belegen.
> Solche Angaben stehen in `fields` des Ergebnisses unter eigenem Namen, sind nie ein Anmeldegeheimnis oder dessen Hash,
> keine Abweichung und nicht Teil der Verifikation. Alles andere, was das Ziel liefert, verwirft der Connector.
>
> **Stabile Kennung,** außer für `iam`: Für jede Klasse mit `CREATE` und jede, die übernommen werden soll, zeigt `read`
> unter `identityField` (Nr. 2) eine Angabe, an der ein Objekt von einem später unter demselben Schlüssel neu angelegten
> zu unterscheiden ist. Tragen kann das eine vom Ziel vergebene Kennung, die Zusage des Ziels, einen Namen nie wieder zu
> vergeben, oder, allein für selbst angelegte Objekte, ein eindeutiger Wert, den die Anlage in ein lesbares Feld
> schreibt. Ohne bestandenen Fall `PTC-CT-24` gelten `CREATE` und die Übernahme für die Klasse als nicht nachgewiesen;
> trägt allein ein Wert der Anlage die Kennung, gilt das für die Übernahme immer. `adopt` ist dann `CAPABILITY_MISSING`,
> ohne Auftrag und ohne Übernahmeabsicht. Fehlt die Angabe in einem Ergebnis, ist die Kennung nicht belegt.
> `WriteOperation.targetIdentity` nennt die Kennung, die der Vorab-Abgleich zuletzt gelesen hat, bei `CREATE` und für
> `iam` ist sie leer. Nimmt das Ziel sie als Adresse oder als Bedingung an, schreibt der Connector allein so. Sonst
> liest er sie in `apply` vor `beforeWrite` erneut. Weicht sie ab, ist das Ergebnis `REJECTED` mit `OWNERSHIP_MISSING`
> ohne schreibenden Zielaufruf.
>
> **Deaktivierte Anlage:** Legt das Ziel eine Ressource ohne Anmeldegeheimnis allein deaktiviert an, legt `CREATE` sie
> deaktiviert an und endet mit `APPLIED`; das Aktivieren ist die eigene Operation `ENABLE` desselben Auftrags.

Im Port erhält `WriteOperation` am Ende das Feld `targetIdentity: Text?`.

**SPEC-678 Nr. 2,** `ConnectorClass` erhält das Feld `identityField: Text?`, dazu:

> `identityField` nennt das Feld in `FOUND` und `InventoryItem`, das die stabile Kennung (Nr. 1) trägt, leer ohne eine
> solche. Die Dokumentation des Connectors nennt, was sie trägt, und ihre Schreibweise. Für `iam` ist es leer; dort
> gelten die Eigentumsnachweise nach SPEC-138 und SPEC-365.
>
> Lesart zu [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b) und c):
> Die Angabe ist keine zusätzliche Fähigkeit. Sie nennt, unter welchem Feld die stabile Kennung steht, die c) für jede
> Zuordnung verlangt.

**SPEC-675 Nr. 4 a),** am Ende:

> Außer für `iam` gilt: Ist ein `DELETE` der Bibliothek `APPLIED` und zeigt ein Lesen danach das Objekt nicht mehr,
> widerspricht ein später erscheinendes Objekt mit anderer Kennung dem bisherigen Eintrag nicht; er belegt für dieses
> Objekt nichts. Es ist allein an seinem eigenen Merkmal eigen, wenn `PTC-CT-20` bestanden ist; dann sendet der noch
> nicht verifizierte Löschauftrag das `DELETE` erneut. Sonst ist es fremd und bleibt unverändert; der Auftrag endet mit
> `OWNERSHIP_MISSING` in `QUARANTINED`, bei einer Schutzmaßnahme auch mit der Meldung `PROTECTIVE_MEASURE_BLOCKED`.

**SPEC-675 Nr. 5,** `adopt` erhält nach `resource` den Parameter `targetIdentity`:

```text
adopt(context, commandId, resource: ResourceRef, targetIdentity: Text, managedFields: List<Text>,
      managedMembers: Boolean): Ownership
```

**SPEC-675 Nr. 5 c),** der Satz „Bezeichnet die vorhandene `ResourceRef` im nachgewiesenen Zielkontext die stabile
Zielidentität nicht sicher, trägt sie die generische Erstübernahme nicht.“ lautet:

> Die stabile Zielidentität nennt `targetIdentity`, wie die Vorschau sie gezeigt hat; `ResourceRef` allein trägt die
> generische Erstübernahme nicht.

In (1) steht `targetIdentity` neben `ResourceRef`, `managedFields` und `managedMembers` unter den verglichenen Angaben
des Aufrufs. Im letzten Absatz heißt es „es werden außer `targetIdentity` keine öffentlichen Zusatzfelder, […]“.

**SPEC-675 Nr. 5 d),** nach dem ersten Satz:

> Außer für `iam` gilt: `targetIdentity` ist nicht leer. Die Bibliothek speichert sie mit der Übernahmeabsicht und
> vergleicht sie vor jedem Schreibaufruf und bei der Verifikation mit der gelesenen Kennung (SPEC-678 Nr. 1). Weicht
> diese ab oder fehlt sie, sendet der Auftrag nichts mehr und endet mit `OWNERSHIP_MISSING` in `QUARANTINED`; es
> entsteht kein Eigentumsnachweis. Ein Aufruf mit anderer `targetIdentity` ist ein abweichender.

**SPEC-677 Nr. 3 b),** am Ende:

> Die Bedingung, dass ein Objekt nicht besteht, ist kein gelesener Versionsstand und trägt diese Garantie nicht: Nach
> einem Löschen trifft sie wieder zu.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-161` | e), f) | Fake-Connector mit bedingter Anlage und steuerbarer Spätwirkung, gestellte Uhr. **`CONDITIONAL_WRITE`:** Anlage endet `UNKNOWN`, das Lesen zeigt nichts: keine zweite Anlage, Ressource gesperrt, `QUARANTINED`. **`CONVERGENT_SET`, Frist 10 Minuten:** Die Wiederholung wirkt, `VERIFIED`; danach freigegebenes `DELETE`: sofort gesendet, nicht `VERIFIED`. Die erste Anlage wirkt verspätet und erzeugt ein Objekt mit neuer Kennung. Mit eigenem Merkmal und bestandenem `PTC-CT-20`: `DELETE` erneut, nach der Frist und einem Lesen ohne Objekt `VERIFIED`. Ohne eigenes Merkmal: kein weiterer Aufruf, das Objekt bleibt, `QUARANTINED` mit `OWNERSHIP_MISSING` |
| `PRV-CT-162` | h), i) | Klasse ohne Nachweis für `CREATE`, mit Nachweis für `UPDATE`; Bedarf mit `PRESENT`. Konto fehlt: `QUARANTINED` mit `CAPABILITY_MISSING`, kein Aufruf. Der Test legt es im Ziel an; `RESUME`: `OWNERSHIP_MISSING`, unverändert. `DISCARD`, Vorschau, Freigabe, `adopt`: allein die freigegebenen Unterschiede gesendet, `ADOPTED`. Das Ziel ersetzt das Konto durch eines gleichen Namens mit anderer Kennung: mehrdeutig, `WRITE_LOCKED`, kein Aufruf. Ersatz nach der Freigabe und vor `adopt`, in einem zweiten Lauf zwischen `adopt` und dem Vorab-Abgleich: beide Male kein Aufruf, `QUARANTINED` mit `OWNERSHIP_MISSING`, kein `ADOPTED`; ebenso kein `ADOPTED` bei Ersatz zwischen dem letzten Aufruf und der Verifikation. Klasse ohne bestandenen `PTC-CT-24` oder mit einem Wert der Anlage als Kennung: `adopt` `CAPABILITY_MISSING`, ohne Auftrag und ohne Übernahmeabsicht |
| `PRV-CT-163` | f), i) | Klasse, die das Ziel ohne Passwort allein deaktiviert anlegt; Bedarf `PRESENT`. `CREATE` `APPLIED`, das Ziel weist `ENABLE` ab: `QUARANTINED`, Eigentum `CREATED`. Der Test setzt ein Passwort; `RESUME`: genau ein `ENABLE`, kein `CREATE`, `VERIFIED` |

**SPEC-682 Nr. 2:**

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-22` | Außer für `iam`, je Klasse mit `CREATE`: Der Test legt ein Objekt mit demselben Schlüssel und anderem Inhalt an, nachdem der Connector zuletzt gelesen hat und bevor sein anlegender Zielaufruf wirkt; ebenso bei einer Anlage, die erst nach verlorener Antwort wirkt. Vergibt das Ziel die Kennung selbst, führt der Nachweis das als Grund | Das Objekt des Tests ist unverändert, auch in Feldern, die die Klasse nicht führt; das Ergebnis ist `ALREADY_PRESENT` oder `RETRYABLE`, bei verlorener Antwort `UNKNOWN`, nie `APPLIED` |
| `PTC-CT-23` | Außer für `iam`, je Klasse und beschriebener Operation außer `CREATE` und `DELETE`, dazu die Operationen einer Übernahme: Das Objekt trägt ein vom Test gesetztes Anmeldegeheimnis, soweit die Klasse eines kennt, und einen Inhalt, den die Klasse nicht führt; beides ändert der Test in einem zweiten Durchgang zwischen Lesen und Schreiben des Connectors. Das Ziel liefert beim Lesen einen Hash mit. Das Geheimnis prüft der Test durch Anmelden. Der Nachweis nennt, welche Inhalte er geprüft hat und welche sich auf keinem Weg beobachten lassen; für diese belegt das Journal, dass der Aufruf allein die genannten Felder überträgt | Das zuletzt vom Test gesetzte Geheimnis gilt, der andere Inhalt steht unverändert, oder das Ergebnis ist `RETRYABLE` ohne Wirkung. Hash und Geheimnis stehen in keinem `FOUND`, `InventoryItem`, Log, Fehler oder Audit |
| `PTC-CT-24` | Außer für `iam`, je Klasse mit `CREATE` oder Übernahme: `read`; der Test löscht das Objekt unmittelbar am Ziel und legt es unter demselben Schlüssel mit gleichem Inhalt neu an, ohne eine eindeutige Angabe der ersten Anlage zu übernehmen; `read`. Dazu ein `UPDATE` ohne Ersatz. Außerdem Ersatz nach dem Lesen der Bibliothek und vor `apply`, je Operation außer `CREATE`, auch `DELETE`; nimmt das Ziel die Kennung als Adresse oder Bedingung an, auch ein Ersatz unmittelbar vor dem schreibenden Zielaufruf | Vor dem Ersatz zeigt `identityField` eine nicht leere Kennung. Trägt sie ein Wert der Anlage, legt der Connector das erste Objekt an. Nach dem Ersatz zeigt `identityField` eine andere oder keine Kennung, nach dem `UPDATE` dieselbe. Bei Ersatz vor `apply` und, soweit geprüft, unmittelbar vor dem Zielaufruf: `REJECTED` mit `OWNERSHIP_MISSING`, das neue Objekt ist unverändert. Der Nachweis nennt, was die Kennung trägt. Verweigert das Ziel den Namen, führt er das als Grund |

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
| Connector gibt den wieder vergebbaren Namen als Kennung aus; die Kennung wechselt bei jedem `UPDATE` (je eine) | `PTC-CT-24` |
| Connector verwirft die Kennung mit den ungefragten Angaben oder lässt `identityField` immer leer (je eine) | `PTC-CT-24` |
| Connector beachtet `targetIdentity` nicht; allein bei `DELETE` nicht; schlägt die Kennung selbst nach und schreibt an die gefundene (je eine) | `PTC-CT-24` |
| Ziel nimmt die Kennung als Adresse oder Bedingung an, der Connector schreibt dennoch über den Namen | `PTC-CT-24` |
| `adopt` vergleicht `targetIdentity` nicht; vergleicht nur vor dem ersten Aufruf; vergleicht nicht bei der Verifikation (je eine) | `PRV-CT-162` |
| `adopt` läuft ohne `PTC-CT-24` oder mit einem Wert der Anlage als Kennung (je eine) | `PRV-CT-162` |
| Verspätet Entstandenes ohne Merkmal wird gelöscht; mit Merkmal gilt es als mehrdeutig und bleibt (je eine) | `PRV-CT-161` |
| Connector aktiviert innerhalb von `CREATE` und meldet `REJECTED`; `RESUME` legt erneut an (je eine) | `PRV-CT-163` |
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
Objekt“, „überschreib“, „bedingt“, `ENABLE`, `adopt`, `CAPABILITY_MISSING`, `THR-`, `PTC-CT-2`, `PRV-CT-16`, „stabile
Kennung“, „Zielkennung“, „Zusatzfelder“ in Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-138`,
`SPEC-141`, `SPEC-146` Nr. 11, `SPEC-450` Nr. 6, `SPEC-319` Nr. 4 und 6, `SPEC-674` Nr. 3, `SPEC-675` Nr. 1 bis 7,
`SPEC-677` Nr. 1 bis 3, `SPEC-678`, `SPEC-681`, `SPEC-682`, ADR-0186 und ADR-0188.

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
- 2026-12-23: Review eingearbeitet (`docs/reviews/2026-12-23-adr-0193-review.md`): stabile Kennung als prüfbare Angabe,
  `adopt` mit freigegebener Kennung, Spätwirkung nach dem Löschen, Folgen für Sperren und Entzug in den Fragen.
- 2026-12-23: Nachschau eingearbeitet: Der Schreibaufruf nennt die gelesene Kennung, der Ersatz im Moment des Schreibens
  steht in Konsequenzen und Frage, `PTC-CT-24` verlangt eine nicht leere Kennung.
- 2026-12-23: `Accepted` durch den Operator, Teil A und Teil B. Zur eigenen Frage, Verwaltung allein am Namen: Nein, es
  bleibt beim Lastenheft.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.

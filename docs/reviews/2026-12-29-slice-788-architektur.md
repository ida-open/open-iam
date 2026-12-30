# Architekturentscheidung für den Befund zu Slice 788

**Entscheidung.** Der Auftrag behält jeden gezählten Schreibversuch. Hat eine Mandantensperre den letzten zulässigen
Schreibversuch unterbrochen, steht dem Auftrag genau ein weiterer zu. Das gilt für jede Fachdomäne und ebenso für einen
weiteren Versuch, den eine neue Mandantensperre unterbricht. Die reguläre Höchstzahl bleibt 8. Eine Entscheidung des
Betreibers, eine Änderung des Lastenhefts oder eine Folge-ADR ist dafür nicht erforderlich.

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

## Herleitung

[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und das Kriterium „Sperre während eines Auftrags“
verlangen das Ruhen des unveränderten Auftrags und danach
die Verarbeitung beider Entzüge. Die Unterbrechung zählt ausdrücklich nicht als gescheiterter Versuch.
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d)
und das Kriterium „Quarantäne“ knüpfen die Erschöpfung an das Scheitern des letzten zulässigen Versuchs.
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e),
f), j) und l) erhalten Abgleich, Kontrolle der Wiederholungen und die Grenze des Mandanten für die gemeinsame
Ausführung.

SPEC-301 Nr. 1 f) und Nr. 6 a) (1) legen die Sonderregel für eine während der Lease begonnene Sperre fest. Maßgeblich
ist ein Beginn ab `leaseUntil − ORDER_LEASE_DURATION` und vor `leaseUntil`. Die Regel gilt auch bei Rücknahme der
Löschvormerkung. Der Auftrag bleibt bis zur Übernahme nach Ablauf der Lease unverändert. Die Ausnahmen für einen Beleg
der Anlage und den offenen Aufruf folgen Nr. 6 a) (2) und (3). Bei der Übernahme läuft zuerst der Abgleich über
`RECONCILING`. Auch ein bereits wirksamer letzter Aufruf bleibt gezählt. Der Abgleich kann ihn bestätigen, ohne dass
ein weiterer Schreibaufruf nötig wird.

Nach SPEC-119 Nr. 3 und SPEC-677 Nr. 9 zählt die Übernahme beim ersten `PROCEED` einmal. Für `UNKNOWN` ohne
`PROCEED` gilt unverändert Nr. 9 a) und b). Weder die Übernahme noch ein Lesen verbraucht einen ausstehenden
Schreibversuch. Ein vorübergehender Lesefehler oder Ablauf einer neuen Lease ohne Schreiben vor diesem Versuch folgt
SPEC-210. Bei Erschöpfung der lesenden Wiederholungen gilt die Quarantäne auch mit ausstehendem Schreibversuch.
Eine neue Sperre während einer rein lesenden Übernahme verhindert nur die Anrechnung dieses Ablaufs nach SPEC-210.
Ein offener Aufruf aus einer älteren Übernahme belegt keinen Schreibaufruf der aktuellen Übernahme.

Die Ausnahme nach SPEC-677 Nr. 2 h) (2) gilt kraft der Einleitung h) und
[ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) §Entscheidung Nr. 3 ausschließlich
außerhalb von `iam`. Die unbeantwortete Fachrückfrage begründet bis zum Zurücksetzen des Zählers höchstens einen
weiteren Versuch. Eine erneute unbeantwortete Rückfrage nach dessen Verbrauch begründet keinen zweiten. Eine inzwischen
eingetretene Mandantensperre lässt den Verbrauch bestehen. Umgekehrt bleibt nach einer Unterbrechung durch den Mandanten
die noch ungenutzte Regel für eine später ausbleibende Fachantwort anwendbar. Jede Regel setzt ihren eigenen Anlass
im jeweils letzten zulässigen Versuch voraus.

## Befund am Stand edf85b517 und Korrektur

F-2 ist in der fehlenden Verknüpfung bestätigt. „Außer für iam mit höchstens einem weiteren“ in SPEC-119 und SPEC-165
ist missverständlich. Die Zuordnung der Rückfrage folgt bereits eindeutig aus SPEC-677 und
[ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md). Der sachliche
Widerspruch liegt darin, dass die beiden Beschreibungen der Höchstzahl die Ausnahme aus SPEC-301 übergehen.
F-1 widerspricht unabhängig davon der Zählung und der über SPEC-483 sichtbaren Anzahl.

Der Patch zu `97365b309` präzisiert SPEC-301, SPEC-165, SPEC-119 und SPEC-677 und führt
`retryAfterSuspension` am Auftrag in SPEC-451, SPEC-674 und SPEC-679 mit. Im IAM-Bestand gilt ein leerer Spaltenwert
als falsch. Die Auftragsübernahme hält das Kennzeichen im selben Compare-and-Set fest. Der Compare-and-Set, der den
weiteren Versuch zählt, verbraucht es bereits vor der Freigabe. Quarantäne, Ende des Auftrags und Zurücksetzen des
Zählers lassen es entfallen. Kein neuer Zustand, Code, öffentlicher Sichtwert oder Betriebsparameter. Das Feld ist mit
dem Implementer abgestimmt. Die Umsetzung der gemeinsamen Bibliothek bleibt im bestehenden Schnitt der Planung.

## Gegenproben

| Ausgangslage | Erwartung | Rote Mutation |
|---|---|---|
| Versuch 8 wirkt vollständig, Sperre vor Verifikationslesen oder vor dessen Commit | `VERIFIED`, `attempts = 8`, kein weiterer Schreibaufruf | Zähler auf 7 setzen oder beim Übernehmen auf 9 erhöhen |
| Versuch 8 bewirkt den ersten Entzug, danach Sperre, dann temporärer Lesefehler und in eigener Übernahme Absturz vor dem Schreiben | Kennzeichen über Speichern und Laden erhalten, je regulärer lesender Wiederholung nur `readRetries` erhöht. Die erste neue Freigabe zählt 9. Nur der fehlende Entzug wird gesendet | Kennzeichen nur im Speicher halten oder beim Lesen verbrauchen |
| Wie zuvor bis zur Erschöpfung der lesenden Wiederholungen | `QUARANTINED`, `RETRIES_EXHAUSTED`, kein weiterer Schreibversuch | Lesefehler ohne Grenze dulden |
| Mehrere Sperren derselben Lease, dann Sperre einer rein lesenden Übernahme | genau ein weiterer Versuch offen, kein Verbrauch durch die Sperren. Ohne vorherigen Anspruch entsteht keiner | je Sperre addieren oder den alten offenen Aufruf als neuen Versuch nehmen |
| Versuch 9 wird nach dem Schreiben erneut durch eine Mandantensperre unterbrochen | bei weiterem Bedarf Versuch 10. Bei gewöhnlichem temporärem Scheitern von 9 ohne neue Sperre Quarantäne | nur bei Gleichheit mit 8 fortsetzen oder immer ab 8 fortsetzen |
| Andere Fachdomäne, Versuch 8 ohne Fachantwort nach dem ersten Aufruf, nach Antwort Sperre im Schreibversuch 9, Versuch 10 wieder ohne Fachantwort nach dem Schreiben | keine elfte Ausführung. In umgekehrter Reihenfolge bleibt die einmalige Ausnahme wegen der fehlenden Antwort möglich. Für `iam` greift nur die Mandantensperre | erneuerte Fachausnahme nach Sperre oder beide Ausnahmen auf eine gemeinsame beschränken |

## Darstellungsgrenze und Abgleich

`attempts` ist `Int` im Auftrag der Bibliothek und in der IAM-Umsetzung. Die reguläre Grenze ergibt zusammen mit
den Sonderfällen seit dem letzten Zurücksetzen höchstens 8 plus die Zahl der jeweils zuletzt schreibenden, durch eine
Sperre unterbrochenen Versuche und außerhalb von `iam` höchstens 1 zusätzlich wegen der Fachrückfrage. Für neue
Sperrzeiträume bleiben die Einträge nach SPEC-301 Nr. 1 f) sämtlich erhalten. Im mitgelieferten PostgreSQL-Adapter
speichert `PostgresStores` sie als einen String mit `TenantLockText.encode`. Schon mit der groben Untergrenze von zwei
Zeichen je Eintrag (Beginn und Trennzeichen) passen weniger als 2³⁰ verschiedene Einträge in einen String mit
`Int`-Länge. Bei jeweils neuen Sperren bleibt die Summe daher unter `Int.MAX_VALUE`. Das ist keine universelle Schranke
für beliebige Adapter oder sich durch Zeitsprünge wiederholende Lease-Intervalle. Eine geprüfte Addition vor einer
Schreibfreigabe sichert die technische Grenze. Der Patch führt weder Sättigung noch eine neue fachliche Obergrenze ein.

Gesucht in der gesamten Spezifikation nach `SPEC-301`, `SPEC-119`, `SPEC-165`, `SPEC-210`, `SPEC-677`, `SEC-31`,
`PROVISIONING_MAX_ATTEMPTS`, `PROVISIONING_MAX_READ_RETRIES`, `attempts`, `readRetries`, `locks`, `RETRIES_EXHAUSTED`,
`Sperre des Mandanten`, `Versuchszähler`, `letzte zulässige`, `letzten zulässigen`, `weiterer Versuch`,
`iam_provisioning_order` und `blf_prov_order`. Neben den geänderten Stellen abgeglichen wurden SPEC-057 SEC-31 (c),
SPEC-164, SPEC-210, SPEC-138 Nr. 5, SPEC-139, SPEC-155 PROV-E2E-001 und -003 bis -005, SPEC-239 Nr. 2 c), SPEC-483,
SPEC-988 Nr. 5, SPEC-677 Nr. 1, 3, 4, 6, 8 und 9 sowie SPEC-682 PRV-CT-222. Die gewöhnlichen Grenzfälle ohne
Mandantensperre bleiben unverändert. Die Sicht ARC-043 verweist für die Versuche auf SPEC-119, ARC-005 und ARC-222
legen die gemeinsame Ausführung fest. [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) bleibt
unverändert.

Der Patch wurde auf einer Kopie von `git show edf85b517:spec/specification.md` mit `git apply --check` geprüft,
angewandt und per `cmp` gegen den Entwurf verglichen. Kein Lauf der Implementierungs-Gates in dieser Architekturprüfung.

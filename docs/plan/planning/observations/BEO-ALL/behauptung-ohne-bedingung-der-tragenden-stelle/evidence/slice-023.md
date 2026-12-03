**Vorgang:** slice-023
**Fund:** Die Seite zu Aufträgen und Warteschlangen sagte, ohne Messaging-Adapter stelle das Framework im Prozess zu;
`SPEC-486` und `SPEC-492` Nr. 7 b) binden das an eine Installation ohne Broker (Review F-1, MEDIUM, in `c7bacbfd`
behoben). Derselbe Satz stand unbedingt in `docs/user/betrieb-messaging.md` („Ohne Adapter arbeitet das Framework mit
einer persistenten lokalen Warteschlange“); die Verifikation fand ihn durch Suchen nach „ohne Adapter“ in den
Nachbarseiten (I-2), die Closure berichtigt ihn.

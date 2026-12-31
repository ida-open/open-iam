**Vorgang:** slice-821
**Fund:** Der Abbau suchte Archivprojekte nur über Container. Traf ein Abbruch das `docker compose down` nach dem
Entfernen des Containers, blieben Netz und Volume, und der Abbau übersah das Projekt. Er sucht jetzt auch über Netze
und Volumes. Offen bleibt der Rand der Bindung: Startet eine Hilfsklasse außerhalb des Quellsatzes `durchstich` einen
Dienst, sieht die Suche am Inhalt sie nicht.
**Quelle:** [Plan](../../../../in-progress/slice-821-freigabe-fuer-zwei-embedded-gruppen-an-startumgebung-binden.md)
§3 „Abbau nach Abbruch“ und §6.

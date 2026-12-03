**Vorgang:** slice-124
**Fund:** Der Kopfkommentar von `.viper.sh` sagte, die gemeldete Version prüfe „allein“ `make build-tools-verify`, und
  nannte den Vergleich vor dem Laden nicht, den das Skript weiter fährt; ohne ihn lüde jeder Lauf alles neu (Review
  F-1, MEDIUM). Die Klasse ist seit slice-113 verkörpert und stand im Kontext des Laufs; gehalten hat den Satz erst das
  Review. Im Kopfkommentar um den Vergleich vor dem Laden ergänzt.

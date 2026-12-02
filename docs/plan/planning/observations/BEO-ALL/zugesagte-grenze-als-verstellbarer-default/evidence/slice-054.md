**Vorgang:** slice-054
**Fund:** Der Connector nimmt keinen `SSLContext` mehr, Schreibbudget, Zeitgrenzen und Gruppengröße folgen einer Stelle
(je rot unter Mutation, Verifikation C1 bis C5, D1 bis D12). Geblieben ist die Kopplung: Das Pflichtfeld `timeouts` von
`ProvisioningTargetBinding` hält kein Fall, mit einer Voreinstellung bleibt `make test` grün (Verifikation V-1, D13;
Nachschau N-3), eine andere Bindung kann auf `TargetTimeouts()` fallen, während ihr Connector andere Grenzen trägt.

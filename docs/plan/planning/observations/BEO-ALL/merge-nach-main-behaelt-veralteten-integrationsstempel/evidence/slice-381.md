**Vorgang:** slice-381
**Fund:** Der Merge von slice-551 nach `main` (`b0470eeec`) behielt für
  `integration-open-iam-connector-keycloak-jdk21` den Stempel aus slice-543 (`9877dafee`); slice-551 hatte den
  Eingang der Einheit geändert und seinen Stempel in `c5da2edeb` geschrieben. Nach dem Merge von `main` in slice-381
  nannte `make stempel-check` die Einheit ohne gültigen Stempel; `make integration-test` fuhr sie (`PASS`).
**Quelle:** Plan slice-381 §7 (DoD); `git log main -- stempel/integration-open-iam-connector-keycloak-jdk21`.

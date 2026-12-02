# a-check.mk — Pin des Importpruefers a-check (ADR-0014, ADR-0063 Nr. 5) und die Pruefung des Pins.
# Eingebunden von repo.mk. Zusage: A_CHECK_REF ist die einzige Stelle, an der Version und Digest stehen;
# tools/repo/architecture-check.sh und die Fixtures lesen ihn ueber die Umgebung A_CHECK_REF, die repo.mk setzt.
# Die Pin-Hebung ist ein eigener Commit: Version und Digest stammen aus den Release-Notes von a-check.
A_CHECK_VERSION ?= v0.26.0
A_CHECK_DIGEST ?= sha256:dee4e097e106c1c2d2ab909ee8cec41e285b86a9a9ac19354d03b90b2cfa81db
A_CHECK_REF := ghcr.io/pt9912/a-check@$(A_CHECK_DIGEST)

.PHONY: a-check-verify a-check-fetch

# Ohne Netz: das Image liegt lokal unter genau diesem Digest. Ein Tag allein genuegt nicht.
a-check-verify: ## Das Image von a-check liegt lokal unter dem gepinnten Digest — in gates
	@docker image inspect --format '{{index .RepoDigests 0}}' "$(A_CHECK_REF)" >/dev/null 2>&1 \
	  || { echo "a-check-verify: $(A_CHECK_REF) ($(A_CHECK_VERSION)) liegt nicht vor — make a-check-fetch" >&2; exit 2; }

a-check-fetch: ## Das gepinnte Image von a-check holen (braucht Netz) — KEIN Gate
	@docker pull "$(A_CHECK_REF)"

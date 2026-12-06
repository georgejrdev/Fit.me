GRADLE := ./gradlew

.PHONY: lint format test coverage build verify ci-local release release-check release-notes package-release

lint:
	$(GRADLE) spotlessCheck lintDebug

format:
	$(GRADLE) spotlessApply

test:
	$(GRADLE) testDebugUnitTest

coverage:
	$(GRADLE) :app:verifyCoverage

build:
	$(GRADLE) :app:assembleDebug

verify:
	$(GRADLE) spotlessCheck lintDebug testDebugUnitTest :app:verifyCoverage :app:assembleDebug

ci-local:
	./scripts/ci-local.sh

# Release helpers (SPEC D64, AC-29). The workflow calls these targets; they are also usable
# locally against a checkout that already has the release tag.
release:
	$(GRADLE) :app:assembleRelease

release-check:
	@test -n "$(TAG)" || { echo "usage: make release-check TAG=v0.1.0" >&2; exit 2; }
	./scripts/check-version.sh "$(TAG)"

release-notes:
	@test -n "$(TAG)" || { echo "usage: make release-notes TAG=v0.1.0" >&2; exit 2; }
	./scripts/release-notes.sh "$(TAG)"

package-release:
	@test -n "$(TAG)" || { echo "usage: make package-release TAG=v0.1.0" >&2; exit 2; }
	./scripts/package-release.sh "$(TAG)"

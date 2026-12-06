GRADLE := ./gradlew

.PHONY: lint format test coverage build verify ci-local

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

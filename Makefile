GRADLE := ./gradlew

.PHONY: lint format test build verify

lint:
	$(GRADLE) spotlessCheck lintDebug

format:
	$(GRADLE) spotlessApply

test:
	$(GRADLE) testDebugUnitTest

build:
	$(GRADLE) :app:assembleDebug

verify:
	$(GRADLE) spotlessCheck lintDebug testDebugUnitTest :app:verifyCoverage :app:assembleDebug

FILE ?= examples/program.ps
VERSION ?= 1.0
LINT_CONFIG ?= examples/lint.json
FORMAT_CONFIG ?= examples/format.json
export FILE VERSION LINT_CONFIG FORMAT_CONFIG

.DEFAULT_GOAL := help
.PHONY: help cli lint format

help:
	@echo 'make lint                     Analyze examples/program.ps'
	@echo 'make format                   Format examples/program.ps in place'
	@echo 'make lint FILE=path/to/file.ps VERSION=1.1'
	@echo 'Override LINT_CONFIG or FORMAT_CONFIG to select another configuration.'

cli:
	@./gradlew -q :printscript-cli:installDist

lint: cli
	@printscript-cli/build/install/printscript-cli/bin/printscript-cli analyzing "$$FILE" --version "$$VERSION" --config "$$LINT_CONFIG"

format: cli
	@set -eu; \
	tmp=$$(mktemp "$${FILE}.XXXXXX"); \
	trap 'rm -f "$$tmp"' EXIT HUP INT TERM; \
	printscript-cli/build/install/printscript-cli/bin/printscript-cli formatting "$$FILE" --version "$$VERSION" --config "$$FORMAT_CONFIG" > "$$tmp"; \
	cat "$$tmp" > "$$FILE"; \
	echo "Formatted $$FILE"

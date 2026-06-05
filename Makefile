SHELL := /usr/bin/env bash

MVN     ?= mvn
# usa o plugin v2 (`docker compose`) se existir; senão cai pro standalone (`docker-compose`)
COMPOSE ?= $(shell docker compose version >/dev/null 2>&1 && echo docker compose || echo docker-compose)

.DEFAULT_GOAL := help

## help: show available targets
help:
	@grep -E '^## ' Makefile | sed 's/## //'

## up: start postgres in the background
up:
	$(COMPOSE) up -d
	@echo "Waiting for postgres healthcheck..."
	@until [ "$$($(COMPOSE) ps --format json postgres | grep -o '"Health":"healthy"')" = '"Health":"healthy"' ]; do sleep 1; done
	@echo "Postgres is healthy on localhost:5432"

## migration: apply flyway migrations without starting the app (requires `make up`)
migration:
	$(MVN) flyway:migrate

## migration-info: show migration status (applied/pending)
migration-info:
	$(MVN) flyway:info

## stop: stop postgres keeping data (volumes preserved)
stop:
	$(COMPOSE) stop

## down: stop postgres and remove volumes (destroys db data)
down:
	$(COMPOSE) down -v

## logs: tail postgres logs
logs:
	$(COMPOSE) logs -f postgres

## psql: open psql shell inside the container
psql:
	$(COMPOSE) exec postgres psql -U account_ledger -d account_ledger

## run: run the spring boot app on profile local (requires `make up`)
run:
	$(MVN) spring-boot:run -Dspring-boot.run.profiles=local

## build: compile and package the app (skips tests)
build:
	$(MVN) clean package -DskipTests

## test: run unit + integration tests (Testcontainers will spawn its own postgres)
test:
	$(MVN) clean test

## verify: run all checks (tests + packaging)
verify:
	$(MVN) clean verify

## install: format code then full build + tests (mvn fmt:format && mvn clean install)
install:
	$(MVN) fmt:format && $(MVN) clean install

## fmt: format code with fmt-maven-plugin (google-java-format)
fmt:
	$(MVN) fmt:format

## clean: maven clean + remove target folder
clean:
	$(MVN) clean

## reset: nuke db volume and start over
reset: down up

.PHONY: help up stop down logs psql run build test verify install fmt clean reset migration migration-info

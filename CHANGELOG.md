# Changelog

All notable changes to Mail Hawk are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow the add-on version in `config.yaml`.

Every version bump adds an entry here, under the new version heading, in the same change as the bump. CI fails when
`config.yaml` names a version that has no entry.

## [Unreleased]

## [2.8.0] - 2026-12-21

### Added
- match config rows by customer NIF

## [2.7.0] - 2026-12-11

### Added
- config local on invoices and recurrent bills

## [2.6.0] - 2026-12-11

### Added
- match duplicate-NIF configs by recipient email

### Fixed
- copy .mvn into the Docker build

### Other
- ci: merge passing Dependabot PRs with an admin token (#52)

### Dependencies
- 13 dependency update(s)

## [2.5.0] - 2026-11-27

### Added
- accept base64 PDF or image files on the invoice API (#51)
- improve docs

### Dependencies
- 1 dependency update(s)

## [2.4.1] - 2026-10-21

### Added
- update api

## [2.4.0] - 2026-10-21

### Added
- add api to submit invoice data

### Other
- docs: update

## [2.3.0] - 2026-10-20

### Added
- improvements
- improvements
- enable dependabot auto merge

### Fixed
- dependabot yaml file

### Dependencies
- 2 dependency update(s)

## [2.2.10] - 2026-10-08

### Added
- list all commits in release notes

### Fixed
- improve email processing

## [2.2.9] - 2026-05-13

### Added
- replace zbar fallback with pure Java contrast enhancement
- auto-merge non-major dependabot PRs on CI pass

### Dependencies
- 10 dependency update(s)

## [2.2.7] - 2026-05-13

### Fixed
- skip nested multipart when scanning for attachments

## [2.2.6] - 2026-05-04

### Added
- change expire cache to seconds instead of days

## [2.2.5] - 2026-04-21

### Added
- trim and lower case email addresses

## [2.2.4] - 2026-04-12

### Added
- fix dashbaord

## [2.2.3] - 2026-04-12

### Added
- update ha configs
- update ha configs

## [2.2.2] - 2026-04-12

### Added
- update ha configs

## [2.2.1] - 2026-04-12

### Added
- update ha configs

### Dependencies
- 7 dependency update(s)

## [2.2.0] - 2026-04-10

### Added
- add chart to dashboard

## [2.1.2] - 2026-04-10

### Added
- update ha configs

## [2.1.1] - 2026-04-09

### Added
- fix ha configs

## [2.1.0] - 2026-04-09

### Added
- add dashboard

### Fixed
- email parsing

## [2.0.9] - 2026-04-06

### Added
- add cache for processed emails

### Fixed
- email parsing

## [2.0.8] - 2026-03-26

### Other
- ci: fix version
- c: update dockerfile

## [2.0.7] - 2026-03-26

### Fixed
- qr code parsing and add checkstyle

### Other
- ci: update ci

## [2.0.6] - 2026-03-26

### Fixed
- qr code parsing
- improve imports

## [2.0.5] - 2026-03-23

### Added
- improve retrieve inline images invoice

## [2.0.4] - 2026-03-23

### Fixed
- pdf parser
- fix logs and icon

## [2.0.3] - 2026-03-23

### Fixed
- column of raw value

## [2.0.2] - 2026-03-23

### Fixed
- add url fallback in case api disabled

## [2.0.1] - 2026-03-23

### Fixed
- actualbudget configs

### Other
- ci: update build

## [2.0.0.11] - 2026-03-23

### Other
- ci: add repository.yaml

## [2.0.0.10] - 2026-03-23

### Fixed
- image version tag

### Other
- ci: update docker image version

## [2.0.0.9] - 2026-03-22

### Other
- ci: update docker image version

## [2.0.0.8] - 2026-03-22

### Fixed
- optional actual budget properties

## [2.0.0.7] - 2026-03-22

### Added
- improve healthcheck
- improve retrieve emails, adding search field to retrieve email by size
- add recurrent bills
- add actualbudget integration
- improvements
- initial commit

### Fixed
- bash problem
- imap folder close issue

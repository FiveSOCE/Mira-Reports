# MiraReports

Persistent player reports and staff triage queue for the Mira ecosystem.

The sections below cover version-specific downloads, dependencies, commands, permissions and plugin features for the Mira server ecosystem.

## Downloads and compatibility

| Server target | Java | Release artifact | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | No version-named release JAR verified | [Browse 1.18.2 GitHub Actions builds](https://github.com/FiveSOCE/Mira-Reports/actions) |
| **Paper 1.21.11–26.2** | 21 baseline; Paper 26.2 may require Java 25 | No modern release JAR verified | [Browse releases](https://github.com/FiveSOCE/Mira-Reports/releases) |

**Release status:** The direct 1.18.2 download is not currently verified as a published release asset. Check the CI artifact from a successful 1.18.2 run instead of installing a JAR intended for another version. Do not assume successful CI means gameplay support.

[Legacy source](https://github.com/FiveSOCE/Mira-Reports/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Mira-Reports) · [All releases](https://github.com/FiveSOCE/Mira-Reports/releases)

## Download

**Latest compatibility release: v0.1.2**

[**Download MiraReports-0.1.2.jar**](https://github.com/FiveSOCE/Mira-Reports/releases/download/v0.1.2/MiraReports-0.1.2.jar)

[View all releases](https://github.com/FiveSOCE/Mira-Reports/releases)

MiraReports is the player-reporting and staff triage-queue system for the Mira Paper server suite. It gives players a simple report flow while preserving report IDs, assignment, staff resolution details and historical records.

## Requirements / Dependencies

- Paper 1.21.11
- Java 21
- MiraCore 0.2.0 or newer
- MiraStaff optional integration
- MiraPunishments optional enforcement integration

## How MiraReports Works

A player report creates a persistent report record with a unique ID and `OPEN` state. Staff are notified immediately and can browse the unresolved queue. A staff member can claim a report, moving it to `CLAIMED` while retaining it in the unresolved queue, then close it with a resolution when handling is finished. Closed reports remain persistent rather than disappearing.

v0.1.1 adds configurable report cooldowns and duplicate-open-report prevention so one reporter cannot spam the same target while an unresolved case already exists. Report create, claim and close actions are recorded through MiraCore audit history and typed `ReportCreatedEvent` / `ReportStatusChangeEvent` lifecycle events are emitted for MiraStaff, MiraPunishments or future automation.

MiraReports does not issue punishments itself. MiraPunishments remains the enforcement authority.

## Commands

| Command | Permission | What it does |
| --- | --- | --- |
| `/report <player> <reason>` | `mirareports.report` | Creates a report against the selected player. |
| `/reports [page]` | `mirareports.staff` | Shows the unresolved report queue. |
| `/reports info <id>` | `mirareports.staff` | Shows complete details for one report ID. |
| `/reports mine [page]` | `mirareports.staff` | Shows reports currently assigned to the requesting staff member. |
| `/reportclaim <id>` | `mirareports.staff` | Claims an unresolved report for handling. |
| `/reportclose <id> [resolution]` | `mirareports.staff` | Closes a report and records the final resolution. |

## Permissions

| Permission | Default | What it does |
| --- | --- | --- |
| `mirareports.report` | Everyone | Allows players to submit reports. |
| `mirareports.staff` | OP | Allows queue access, assignment, detail viewing and closure. |

## Configuration

Important settings:

- `report-cooldown-seconds` - minimum delay between player report submissions.
- `block-duplicate-open-report` - prevents one reporter from opening multiple unresolved reports against the same target.
- `page-size` - report rows per queue page.

## API / Integration

`ReportsApi` is registered through Bukkit ServicesManager and MiraCore. It exposes unresolved reports, target history, staff assignments, ID lookup, duplicate checks, claiming and closure.

Typed lifecycle events:

- `ReportCreatedEvent`
- `ReportStatusChangeEvent`

## Persistence

Reports are stored in `plugins/MiraReports/reports.yml`. Assignment, closure and timestamps survive restart.


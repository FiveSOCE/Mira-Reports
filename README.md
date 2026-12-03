# ValkyriaReports

Persistent player reports and staff triage queue for the Mira ecosystem.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraReports_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-Reports/releases/download/dev-1.18.2/MiraReports_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaReports_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria-Reports/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaReports_1.21.11-26.3.jar) |

**Build status:** Modern build passed ([CI run 46871382714](https://github.com/FiveSOCE/Valkyria-Reports/actions/runs/46871382714)), source `61eb93cb485d8e58d262b9424081f58b56e4d653`. Published JAR SHA-256: `cac5141af025d8c11010336c5802b15ed35ae25d8722a3b3b2c27dc73886bd8b`. In-game testing remains outstanding.

**Installation:** Back up plugin data, remove older JAR copies and install only the build matching your server. Never install both builds together.

[Legacy source](https://github.com/FiveSOCE/Valkyria-Reports/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-Reports) · [All releases](https://github.com/FiveSOCE/Valkyria-Reports/releases)

## Dependencies and installation

- Paper 1.21.11
- Java 21
- MiraCore 0.2.0 or newer
- MiraStaff optional integration
- MiraPunishments optional enforcement integration

## How ValkyriaReports Works

A player report creates a persistent report record with a unique ID and `OPEN` state. Staff are notified immediately and can browse the unresolved queue. A staff member can claim a report, moving it to `CLAIMED` while retaining it in the unresolved queue, then close it with a resolution when handling is finished. Closed reports remain persistent rather than disappearing.

v0.1.1 adds configurable report cooldowns and duplicate-open-report prevention so one reporter cannot spam the same target while an unresolved case already exists. Report create, claim and close actions are recorded through MiraCore audit history and typed `ReportCreatedEvent` / `ReportStatusChangeEvent` lifecycle events are emitted for MiraStaff, MiraPunishments or future automation.

ValkyriaReports does not issue punishments itself. MiraPunishments remains the enforcement authority.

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

## Migration compatibility

Legacy Reports API and event classes, commands, permission nodes, report IDs, assignments and resolutions are retained. New permission aliases grant corresponding legacy nodes only when authorized. Existing files are copied without overwriting destination files. Conflicting initial report databases block migration. Back up both directories before upgrading; do not install both JARs. Verify report permissions and workflow on staging.

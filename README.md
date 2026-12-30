# Logs Toolbox

`logs-toolbox` renders parsed log records. It builds on the generic pipeline framework in `logs-processing`:
it adds pipeline steps that extract/annotate record fields and filter columns, plus printers that write the
collected records as CSV or as an aligned text table.

## Coordinates and version

| Item        | Value                                               |
|-------------|-----------------------------------------------------|
| Group       | `org.vib`                                           |
| Artifact    | `logs-toolbox`                                      |
| Version     | `1.0.0-SNAPSHOT`                                    |
| Root package| `org.vib.logs.render`                               |
| Publication | `maven` (Java component + sources and javadoc jars) |

```kotlin
repositories { mavenLocal(); mavenCentral() }
dependencies { implementation("org.vib:logs-toolbox:1.0.0-SNAPSHOT") }
```

Declared dependencies (all `implementation`): `org.vib:toolbox:1.4-SNAPSHOT`,
`org.vib:logs-processing:1.3.1-SNAPSHOT`, `org.slf4j:slf4j-api:2.0.13`.

## Requirements

- JDK toolchain 11 (`kotlin { jvmToolchain(11) }`).
- Kotlin Gradle plugin `2.3.20`.
- Gradle 8.14.5 (bundled wrapper `gradlew` / `gradlew.bat`).
- `toolbox` and `logs-processing` must be resolvable: via the composite build or from `mavenLocal()`
  (run `publishToMavenLocal` in those modules first).

## Place in the composite build

The root `parser/settings.gradle.kts` includes this module via `includeBuild`, so local sources of
`toolbox` and `logs-processing` are used during development.

`logs-toolbox` depends on `toolbox` and `logs-processing`; no other module in the composite depends on it
(per the module table in `parser/AGENTS.md`).

## Project structure

```
src/main/kotlin/org/vib/logs/render/
  LogRender.kt            entry point: reads records and joins/writes them
  RecordFields.kt         constants: NUMBER ("#"), SOURCE, MESSAGE
  Utils.kt                LogsReaderBuilder.annotate(IFieldExtractor) helper
  extractor/              pipeline steps that add fields/columns to a record
  filter/                 ColumnsFilter
  printer/                ARecordContextRenderer, CsvRecordPrinter, TextTableRecordPrinter
```

## Key APIs

### `LogRender<IN, OUT>`

Wraps either a `LogsRenderTool.LogReader<OUT>` (from `logs-processing`) or an already parsed
`List<RecordParseResult<OUT>>`, and renders the records:

- `readRecords()` returns the records; `readRecords { ... }` passes them to a consumer.
- `join(joiner)` / `join(joiner) { result -> ... }` apply any `IListJoiner<RecordParseResult<OUT>, RES>`.
- `updateRecords { records -> ... }` replaces the records (e.g. to filter or reorder).
- `toCsvFile(path, nullStr = "null", printHeader = true, delimiter = ";", append = false)` writes CSV.
- `toTable(path, printHeader = true)` writes a text table.

```kotlin
LogRender<String, MyRecord>(recordsList)          // List<RecordParseResult<MyRecord>>
    .toCsvFile("out/records.csv", delimiter = ";")
    .toTable("out/records.txt")
```

### Printers (`printer`)

`ARecordContextRenderer<IN, OUT>` builds a table (`header` + rows) from each record's
`recordContext[ColumnsExtractor.COLUMNS]` map, using the header stored in
`streamContext[ColumnsExtractor.COLUMN_HEADER]`. Concrete printers:

- `CsvRecordPrinter(nullString = "null", delimiter = ";", printHeader = true)` returns CSV text, or streams lines to a consumer via `join(entries) { line -> ... }`.
- `TextTableRecordPrinter(printHeader = true)` uses `TablePrinter` from `toolbox`.

```kotlin
val csv: String = CsvRecordPrinter<MyRecord>(delimiter = ",").join(records)
```

### Pipeline steps (`extractor`, `filter`)

All implement `IPipelineStep` from `logs-processing`.

| Class                         | Role |
|-------------------------------|------|
| `RecordAnnotator<IN>`         | Base class: `annotate(input, context)` returns a map merged into `recordContext.params` (null values dropped). |
| `RecordSingleFieldAnnotator`  | Annotator that writes a single named field via `annotateValue`. |
| `FieldExtractor<IN>`          | Applies a toolbox `IFieldExtractor<IN>` and stores non-null results in the record context. |
| `NumberAnnotator`             | Adds `RNo` (global record counter) and `SNo` (per-stream counter). |
| `RecordMessageAnnotator`      | Adds `MESSAGE` (default: `toString()` with newlines escaped) and `#` (record number). |
| `SourceNameExtractor`         | Shortens `sourceId` values that are file paths to paths relative to their common parent. |
| `ColumnsExtractor`            | Maps context keys to column names (`context2ColumDefinition`); the `ANY_COLUMN` placeholder expands to all unmapped fields except `ignoredFields`. |
| `ColumnsFilter`               | Includes/excludes columns by name or simple `*` wildcard pattern (`exclude = true` by default). |

`Utils.kt` adds `LogsReaderBuilder<IN, OUT>.annotate(fieldExtractor)`, which registers an `IFieldExtractor`
as an annotator and logs (instead of throwing) extraction errors.

## Build, test, publish

Run from the repository directory (use `./gradlew` on non-Windows):

```bat
gradlew.bat build                  REM compile + run tests
gradlew.bat test                   REM unit tests (JUnit Platform)
gradlew.bat publishToMavenLocal    REM publish org.vib:logs-toolbox:1.0.0-SNAPSHOT to ~/.m2
```

From the parent `parser` folder, `publishToMavenLocal.bat` and `buildJars.bat` run these steps for all modules
in dependency order.

## Testing notes

- The build is configured for JUnit Platform (`kotlin("test")`), but this module currently has no `src/test`
  sources, so `gradlew test` has nothing to run.

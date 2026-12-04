# PrintScript CLI

From the repository root, build the command-line distribution with Java 17
(run this again after changing the CLI):

```shell
./gradlew :printscript-cli:installDist
```

The executable is generated at:

```text
printscript-cli/build/install/printscript-cli/bin/printscript-cli
```

## Usage

```text
printscript-cli/build/install/printscript-cli/bin/printscript-cli <operation> <source> [options]
```

Run these commands from the repository root:

```shell
printscript-cli/build/install/printscript-cli/bin/printscript-cli validation examples/program.ps --version 1.0
printscript-cli/build/install/printscript-cli/bin/printscript-cli execution examples/program.ps -v 1.0
printscript-cli/build/install/printscript-cli/bin/printscript-cli analyzing examples/program.ps --config examples/lint.json
printscript-cli/build/install/printscript-cli/bin/printscript-cli formatting examples/program.ps -v 1.1 --config examples/format.json
```

The version defaults to `1.0`. Versions `1.0` and `1.1` can be selected from
the terminal. The lexer, parser, and interpreter support both versions. Version 1.1
execution supports booleans, constants, conditionals, `readInput`, and `readEnv`.

Analysis configuration is a JSON object containing string, boolean, or integer
rule values:

```json
{
  "identifier_format": "camel case",
  "mandatory-variable-or-literal-in-println": true
}
```

Parsing progress and diagnostics are written to standard error. Program output
is written to standard output. Exit codes are `0` for success, `1` when a
diagnostic is found, `2` for invalid arguments, `3` for filesystem errors,
and `70` for an unexpected I/O failure.

Formatting updates the input file after formatting succeeds and also prints the
formatted source to standard output. Syntax or configuration errors leave the
input file unchanged. An empty JSON object preserves the source formatting.

Example `format.json` for version 1.1:

```json
{
  "enforce-spacing-before-colon-in-declaration": false,
  "enforce-spacing-after-colon-in-declaration": true,
  "enforce-spacing-around-equals": true,
  "line-breaks-after-println": 1,
  "mandatory-line-break-after-statement": true,
  "if-brace-same-line": true,
  "indent-inside-if": 2
}
```

See the [formatter configuration](../printscript-formatter/README.md) for the
available rules and the meaning of blank lines around `println`.

## Linter rules

Put these settings in the JSON file selected with `--config` when running `analyzing`. Only configured
rules run. Boolean rules are enabled by `true` and disabled by `false`. The linter
reports diagnostics in the terminal and does not modify the source. The corrected
examples below are manual fixes, not automatic linter output.

### `identifier_format`

Values: string: `"camel case"` or `"snake case"`. Versions: 1.0, 1.1.

Checks names in declarations and references. For snake case, `itemCount` is flagged and `item_count` complies.

Configuration:
```json
{
  "identifier_format": "camel case"
}
```

Before running (produces a lint diagnostic):
```printscript
let item_count: number = 1;
```

Example that passes:
```printscript
let itemCount: number = 1;
```

### `enforce-spacing-around-equals`

Values: boolean. Versions: 1.0, 1.1.

Requires exactly one ASCII space on each side of assignment `=`, including declarations and reassignments. Missing spaces, multiple spaces, tabs, and newlines are flagged.

Configuration:
```json
{
  "enforce-spacing-around-equals": true
}
```

Before running (produces a lint diagnostic):
```printscript
let x: number=1;
```

Example that passes:
```printscript
let x: number = 1;
```

### `mandatory-variable-or-literal-in-println`

Values: boolean. Versions: 1.0, 1.1.

Requires a direct variable or literal argument to `println`.

Configuration:
```json
{
  "mandatory-variable-or-literal-in-println": true
}
```

Before running (produces a lint diagnostic):
```printscript
println(1 + 2);
```

Example that passes:
```printscript
let result: number = 1 + 2;
println(result);
```

### `mandatory-variable-or-literal-in-readInput`

Values: boolean. Versions: 1.1.

Requires a direct variable or literal prompt argument to `readInput`.

Configuration:
```json
{
  "mandatory-variable-or-literal-in-readInput": true
}
```

Before running (produces a lint diagnostic):
```printscript
let value: string = readInput("Enter " + "value");
```

Example that passes:
```printscript
let prompt: string = "Enter " + "value";
let value: string = readInput(prompt);
```

## Formatter rules

Put these settings in the JSON file selected with `--config` when running `formatting`. Each example
uses only the displayed rule. On success, the command updates the input file and
prints the result. Only configured rules run; `{}` preserves existing formatting.
Rules marked `true only` may be omitted, but cannot be set to `false`.

The equals-spacing rules are inverse forms; if both are supplied, their boolean
values must be opposite. Choose one brace-placement rule for a consistent style.
Rules run in a fixed order regardless of JSON property order, so combining rules
can change the results shown below. Unknown keys, unsupported versions, invalid
value types, and out-of-range values produce configuration diagnostics.

### `enforce-no-spacing-around-equals`

Values: boolean. Versions: 1.0, 1.1.

Removes spaces around assignment `=`. With `false`, inserts one space on each side.

Configuration:
```json
{
  "enforce-no-spacing-around-equals": true
}
```

Before running:
```printscript
let x: number = 1;
```

After running:
```printscript
let x: number=1;
```

### `enforce-spacing-around-equals`

Values: boolean. Versions: 1.0, 1.1.

Inserts one space on each side of assignment `=`. With `false`, removes those spaces.

Configuration:
```json
{
  "enforce-spacing-around-equals": true
}
```

Before running:
```printscript
let x: number=1;
```

After running:
```printscript
let x: number = 1;
```

### `enforce-spacing-before-colon-in-declaration`

Values: boolean. Versions: 1.0, 1.1.

With `true`, inserts a space before the declaration colon; with `false`, removes it.

Configuration:
```json
{
  "enforce-spacing-before-colon-in-declaration": true
}
```

Before running:
```printscript
let x:number = 1;
```

After running:
```printscript
let x :number = 1;
```

### `enforce-spacing-after-colon-in-declaration`

Values: boolean. Versions: 1.0, 1.1.

With `true`, inserts a space after the declaration colon; with `false`, removes it.

Configuration:
```json
{
  "enforce-spacing-after-colon-in-declaration": true
}
```

Before running:
```printscript
let x:number = 1;
```

After running:
```printscript
let x: number = 1;
```

### `mandatory-single-space-separation`

Values: `true` only. Versions: 1.0, 1.1.

Normalizes spacing between AST children, except before semicolons. This also adds spaces around punctuation.

Configuration:
```json
{
  "mandatory-single-space-separation": true
}
```

Before running:
```printscript
let   x:number=1;
```

After running:
```printscript
let x : number = 1;
```

### `mandatory-space-surrounding-operations`

Values: `true` only. Versions: 1.0, 1.1.

Adds spaces around arithmetic operators `+`, `-`, `*`, and `/`.

Configuration:
```json
{
  "mandatory-space-surrounding-operations": true
}
```

Before running:
```printscript
println(1+2*3);
```

After running:
```printscript
println(1 + 2 * 3);
```

### `mandatory-line-break-after-statement`

Values: `true` only. Versions: 1.0, 1.1.

Adds a newline after each statement.

Configuration:
```json
{
  "mandatory-line-break-after-statement": true
}
```

Before running:
```printscript
let x: number = 1;println(x);
```

After running:
```printscript
let x: number = 1;
println(x);
```

### `line-breaks-after-println`

Values: integer: `0`, `1`, `2`. Versions: 1.0, 1.1.

Sets the number of blank lines after each `println`. Zero means no extra blank lines.

Configuration:
```json
{
  "line-breaks-after-println": 1
}
```

Before running:
```printscript
println(1);println(2);
```

After running:
```printscript
println(1);

println(2);
```

### `line-breaks-before-println`

Values: integer: `0`, `1`, `2`. Versions: 1.0, 1.1.

Sets the number of blank lines before each `println`. Zero means no extra blank lines.

Configuration:
```json
{
  "line-breaks-before-println": 1
}
```

Before running:
```printscript
let x: number = 1;println(x);
```

After running:
```printscript
let x: number = 1;
println(x);
```

### `indent-inside-if`

Values: nonnegative integer. Versions: 1.1.

Sets spaces per indentation level inside `if` and `else` blocks.

Configuration:
```json
{
  "indent-inside-if": 2
}
```

Before running:
```printscript
let flag: boolean = true;
if(flag){
println(1);
}
```

After running:
```printscript
let flag: boolean = true;
if(flag){
  println(1);
}
```

### `if-brace-same-line`

Values: `true` only. Versions: 1.1.

Places opening braces on the same line as `if` or `else`.

Configuration:
```json
{
  "if-brace-same-line": true
}
```

Before running:
```printscript
let flag: boolean = true;
if(flag)
{println(1);}
```

After running:
```printscript
let flag: boolean = true;
if(flag) {println(1);}
```

### `if-brace-below-line`

Values: boolean. Versions: 1.1.

Places opening braces below `if` or `else`. With `false`, this rule makes no changes.

Configuration:
```json
{
  "if-brace-below-line": true
}
```

Before running:
```printscript
let flag: boolean = true;
if(flag){println(1);}
```

After running:
```printscript
let flag: boolean = true;
if(flag)
{println(1);}
```

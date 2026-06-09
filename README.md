# XPath Query Application

## Introduction

This application uses Saxon-HE to execute XPath 3.x queries against an XML file.

## Usage

Usage: `xpath-query [-hpV] [-c=<context-path>] -f=<filename> [-m=<serialization-method>] <xpath-expression>`

Evaluates an XPath expression against XML files.

| Argument                              | Description                                                              |
|---------------------------------------|--------------------------------------------------------------------------|
| `<xpath-expression>`                  | XPath expression to evaluate.                                            |
| `-c, --context=<context-path>`        | Optional XPath used to select the context node.                          |
| `-f, --file=<filename>`               | XML input file.                                                          |
| `-m, --method=<serialization-method>` | Serialization method. One of:<br/>xml, html, xhtml, text, json, adaptive |
| `-p, --pretty`                        | Pretty print xml.                                                        |
| `-V, --version`                       | Print version information and exit.                                      |
| `-h, --help`                          | Show this help message and exit.                                         |



## Building

* Clone the repository
* Ensure Java 17 or later is installed
* GraalVM 25.x will be downloaded if not present

```shell
./gradlew build
```

### Create Zip or Tar Distribution files

```shell
./gradlew assembleDist
```

### Install Distribution

```shell
./gradlew installDist
```
* Extracts distribution to `build/install/xpath-query` 
* Execute using `build/install/xpath-query/bin/xpath-query`

### Create Native Image

```shell
./gradlew clean nativeCompile -PpgoInstrument
./gradlew instrumentNative
./gradlew nativeCompile
```

### Install Native Image

```shell
./gradlew installNative
```
* Copies `xpath-query` to `~/.local/bin`
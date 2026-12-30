# Contributing

Thanks for wanting to contribute to Ultimate Chat Translator!

## Development

```bash
# JDK 25+ required to run Gradle (the mod itself targets Java 21)
./gradlew build   # or ./build.sh
```

The built jar is placed in `build/libs/`.

## Minecraft versions

Each supported version has its own branch, and each release is built from the branch that its tag names (`v1.3.1-mc1.21.4` for example):

| Minecraft | Branch |
|---|---|
| 1.21.1 | `main` |
| 1.20.1 | `mc-1.20.1` |
| 1.21.4 | `mc-1.21.4` |
| 1.21.8 | `mc-1.21.8` |

A fix merged into `main` has to be brought to the other branches before their next release.

## Before a PR

```bash
./gradlew test
```

The test suite covers the pure translation/config logic and runs automatically on every push and pull request.

## License

MIT.

# Contributing

Thanks for wanting to contribute to Ultimate Chat Translator!

## Development

```bash
# JDK 25+ required to run Gradle (the mod itself targets Java 21)
./gradlew build   # or ./build.sh
```

The built jar is placed in `build/libs/`.

## Before a PR

```bash
./gradlew test
```

The test suite covers the pure translation/config logic and runs automatically on every push and pull request.

## License

MIT.

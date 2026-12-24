# [Amthauer][Rudolf Amthauer] Test

The intelligence structure test has been developed in 1953 for tasks of occupational selection and vocational guidance. The test allows receiving complete representation about individual´s intelligence. The test is designed for an assessment not only the general level of intelligence development, but also its separate components: verbal, numerical and spatial thinking, logic abilities, attention, memory, amount of knowledge. The test consists of nine subtests focused on examination of the basic components of verbal and nonverbal intelligence: a lexical store, general awareness, abstraction ability, generalization ability, mathematical abilities, combinatory thinking, spatial imagination, ability to short-term storing of the information.
The results received with the help of the R. Amthauer test allow:
•	to predict success of educational activity.
•	to help with a choice of a trade, a choice of a level of training.
•	to predict success of professional occupation, including trades demanding special intellectual skills.



### Requirements

Java 17 or newer to start Gradle. The build itself uses JDK 25, which Gradle downloads if it is not installed. On Windows, use `gradlew.bat` instead of `./gradlew`.

### How to run locally:

```sh
./gradlew run
```

### How to run the tests:

```sh
./gradlew test
```

The tests open a real window for a few seconds, so they need a display (on a Linux server, use `xvfb-run`).

### How to build a distribution (Java 25 is required to run it):

```sh
./gradlew assemble
```

The archives are in `build/distributions`. Unpack one and run `bin/amthauer-test`. Like the native package below, it only
works on the kind of system it was built on (for example, macOS on Apple silicon).

### How to build a native package (no Java required to run it):

```sh
./gradlew jlink
```

Run `build/image/bin/Amthauer-test`.

### Results

Answers are saved to `<name>_<date>_<time>.csv` in the folder the app is started from. With `./gradlew run`, that is the
project folder. Answers are written when the time for a section runs out, so leaving in the middle of a section loses that
section's answers.

[demo]: https://github.com/MysterionRise/kagan-figures/blob/master/src/main/resources/compare/DemoFullImage.png?raw=true "Demo"
[Rudolf Amthauer]:  https://de.wikipedia.org/wiki/Rudolf_Amthauer


# Java Memory Model Formal vs Empirical

A collection of Java Memory Model (JMM) litmus tests implemented with [OpenJDK JCStress](https://github.com/openjdk/jcstress). This project explores how Java's concurrent access modes affect the outcomes of concurrent programs and compares empirically observed behavior with formal memory-model guarantees.

The experiments cover **Plain, Opaque, Release/Acquire, and Volatile** accesses, including Message Passing (MP), Store Buffering (SB), and selected examples inspired by research on the Java Memory Model.

## Repository Structure

```text
.
├── src/
│   └── main/
│       └── java/
│           └── org/
│               └── jmm/
│                   ├── LitmusTest.java
├── results/
│   └── ... JCStress HTML reports
├── pom.xml
└── README.md
```

## Prerequisites

Install the following tools before building or running the experiments:

- Java Development Kit (JDK)
- Apache Maven
- JCStress (included as a project dependency and built through Maven)

### 1. Install Java v27

Download and install JDK 27 for your operating system:

- [Oracle JDK 27 Downloads](https://www.oracle.com/java/technologies/javase/jdk27-archive-downloads.html)
- [JDK 27 Installation Guide](https://docs.oracle.com/en/java/javase/27/install/)

On macOS with Homebrew, you can also try:

```bash
brew install --cask temurin@27
```

Verify the installation:

```bash
java -version
javac -version
```

Both commands should report Java version 27.

### 2. Install Apache Maven

On macOS, install Maven using Homebrew:

```bash
brew install maven
```

On other operating systems, follow the [official Maven installation guide](https://maven.apache.org/install.html).

Verify the installation:

```bash
mvn -version
```

The output should show Maven's version 3.10.0 or later, and Java 27 as the Java runtime.

### 3. Install JCStress

JCStress is the OpenJDK concurrency stress-testing harness used to execute the litmus tests. It is configured as a Maven dependency in this project, so a separate global installation is not required.

Build the project:

```bash
mvn clean verify
```

This compiles the tests and packages the JCStress executable JAR. In this repository, the expected executable is:

```text
target/jcstress.jar
```

If the JAR is not generated at that location, check the packaging configuration in `pom.xml`.

For more information, see the [OpenJDK JCStress repository](https://github.com/openjdk/jcstress).

## Building and Running the Tests

Clone the repository:

```bash
git clone <REPOSITORY_URL>
cd <REPOSITORY_NAME>
```

Build the project:

```bash
mvn clean verify
```

Run a particular litmus test by specifying its test class name:

```bash
java -jar target/jcstress.jar -v -t <Class_Name>
```

For example, to run the Message Passing test using Release/Acquire accesses:

```bash
java -jar target/jcstress.jar -v -t "org.jmm.MPReleaseAcquire"
```

JCStress tests are stress experiments. Their runtime and the number of collected samples depend on the machine, JVM, and test configuration.

## Litmus Tests

The Java source files for all tests are located in `src/main/java/org/jmm/`.

### Message Passing (MP)

Message Passing tests examine whether a thread that observes a updated flag also observes the data written before that flag. They demonstrate how different access modes affect visibility and ordering.

| Test | Description | JCStress |
|---|---|---|
| **MPPlain** | Uses ordinary plain reads and writes for both the data and flag variables. It examines whether a thread can observe the flag as updated while still reading the old data value. This illustrates the effects of unsynchronized data races and the absence of a happens-before relationship.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.MPPlain.html)|
| **MPOpaque** | Uses an opaque write and read for the flag, while the data variable uses plain accesses. It explores the ordering and coherence guarantees of opaque accesses and whether observing the updated flag ensures visibility of the preceding data write.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.MPOpaque.html)|
| **MPReleaseAcquire** | Updates the data using a release write to the flag and reads the flag using an acquire access. When the acquire observes the corresponding release, the synchronization ordering should prevent the reader from observing the old data value.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.MPReleaseAcquire.html)|
| **MPVolatile** | Uses a volatile flag to modify the data. It examines the happens-before relationship established by volatile write/read synchronization and whether the reader can observe the updated flag without observing the preceding data write.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.MPVolatile.html)|

### Store Buffering (SB)

Store Buffering tests examine whether two threads can each read the old value of a variable written by the other thread. They are useful for understanding store-load ordering and the effects of synchronization.

| Test | Description | JCStress |
|---|---|---|
| **SBPlain** | Each thread writes to one plain variable and reads the variable written by the other thread. It tests whether both reads can observe the initial value, demonstrating the weak guarantees of unsynchronized plain accesses.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.SBPlain.html)|
| **SBOpaque** | Uses opaque accesses for the reads and writes in the Store Buffering pattern. It investigates whether opaque access ordering is sufficient to prevent both threads from observing the initial values.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.SBOpaque.html)|
| **SBReleaseAcquire** | Uses release writes and acquire reads in both threads. It examines whether both reads can still observe the initial values when neither acquire reads from the other thread's release write.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.SBReleaseAcquire.html)|
| **SBVolatile** | Uses volatile reads and writes in the Store Buffering pattern. The volatile synchronization and ordering rules should prevent both threads from observing the initial values simultaneously.| [Result](https://anand-sk.github.io/jmm-formal-vs-empirical/results/org.jmm.SBVolatile.html)|

## Experimental Results

JCStress produces reports containing the outcomes observed during each test execution. The generated HTML reports are stored in the `results/` directory.

The reports include:

- Observed outcomes and their sample counts.
- Outcome classifications, such as acceptable or forbidden.
- Test execution information and environment details.
- Additional diagnostic information provided by JCStress.

### Viewing the Results Locally

Open the generated HTML report in a browser. For example, if the report entry point is `results/index.html`:

```bash
open results/index.html
```

The exact report filename depends on the JCStress output generated by the run.

## Interpreting the Results

A key distinction in this project is the difference between **formally permitted outcomes** and **empirically observed outcomes**.

- **Allowed outcome:** The Java Memory Model permits the outcome, even if a particular execution does not produce it.
- **Forbidden outcome:** The Java Memory Model rules out the outcome under the assumptions of the test.
- **Observed outcome:** JCStress recorded the outcome during an experiment.
- **Not observed outcome:** JCStress did not record the outcome during that experiment. This does not prove that the outcome is forbidden.

The absence of an outcome in a finite stress test is not a formal proof that it cannot occur. Similarly, the frequency of an outcome is not a measure of the strength of a memory model guarantee. Results can vary with the JVM implementation, compiler optimizations, hardware architecture, and test configuration.

## References

1. M. Manson, W. Pugh, and S. V. Adve. *The Java Memory Model*. POPL, 2005.
2. *The Java Memory Model: Operationally, Denotationally, Axiomatically*.
3. *Cooking the Books: Formalizing JMM Implementation Recipes*. ECOOP, 2015.
4. *A Formalization of Java's Concurrent Access Modes*. OOPSLA, 2019.
5. *Java Memory Model Examples: Good, Bad and Ugly*. VAMP, 2007.
6. W. Pugh. *The Java Memory Model is Fatally Flawed*, 2000.
7. [Java Language Specification, Chapter 17: Threads and Locks](https://docs.oracle.com/javase/specs/jls/se27/html/jls-17.html).
8. [Java VarHandle API](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/lang/invoke/VarHandle.html).
9. [OpenJDK JCStress](https://github.com/openjdk/jcstress).
10. [Herd7 Documentation](https://github.com/herd/herdtools7).

## Disclaimer

This repository is an academic project exploring Java concurrency and memory-model behavior. The experiments are intended for research and educational purposes. Empirical observations should not be interpreted as proofs of formal memory-model properties.

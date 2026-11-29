package com.mikosik.stork.test.suites.program;

import static com.mikosik.stork.compute.err.Miscomputation.miscomputation;
import static com.mikosik.stork.test.ProgramTest.programTest;
import static com.mikosik.stork.test.build.SourceBuilder.mainWithBody;
import static java.util.stream.IntStream.range;
import static org.quackery.Suite.suite;

import java.math.BigInteger;

import org.quackery.Test;

public class TestStdio {
  public static Test testStdio() {
    return suite("stdin/stdout")
        .add(forwardsStdinToStdout())
        .add(prependsStdin())
        .add(appendsStdin())
        .add(processesStdinTwice())
        .add(suite("stdout")
            .add(stdoutCanBeEmpty())
            .add(stdoutAcceptsAllBytes())
            .add(stdoutRejectsIllegalValues()));
  }

  private static Test stdoutCanBeEmpty() {
    return programTest("stdout can be empty")
        .source("""
            main(stdin) { "" }
            """)
        .stdout("");
  }

  private static Test forwardsStdinToStdout() {
    return programTest("forwards stdin to stdout")
        .source("main(stdin) { stdin }")
        .stdin("ok")
        .stdout("ok");
  }

  private static Test prependsStdin() {
    return programTest("prepends stdin")
        .imports("lang/list/prepend")
        .source("""
            main(stdin) { prepend("!")(stdin) }
            """)
        .stdin("ok")
        .stdout("!ok");
  }

  private static Test appendsStdin() {
    return programTest("appends stdin")
        .imports("lang/list/append")
        .source("""
            main(stdin) { append("!")(stdin) }
            """)
        .stdin("ok")
        .stdout("ok!");
  }

  private static Test processesStdinTwice() {
    return programTest("processes stdin twice")
        .imports("""
            lang/list/append
            lang/list/reverse
            """)
        .source("""
            main(stdin) {
              reverse(append
                (reverse(stdin))
                (reverse(stdin)))
            }
            """)
        .stdin("ok")
        .stdout("okok");
  }

  private static Test stdoutAcceptsAllBytes() {
    return suite("stdout accepts all bytes")
        .addAll(range(0, 256)
            .mapToObj(TestStdio::stdoutAccepts)
            .toList());
  }

  private static Test stdoutAccepts(int value) {
    return programTest(String.valueOf(value))
        .imports("lang/list/single")
        .source(mainWithBody("single(%d)".formatted(value)))
        .stdout((byte) value);
  }

  private static Test stdoutRejectsIllegalValues() {
    return suite("stdout rejects illegal value")
        .add(stdoutRejects(-1))
        .add(stdoutRejects(256));
  }

  private static Test stdoutRejects(int value) {
    return programTest(String.valueOf(value))
        .imports("lang/list/single")
        .source(mainWithBody("single(%d)".formatted(value)))
        .expect(miscomputation("illegal value written to stdout")
            .set("value", BigInteger.valueOf(value)));
  }
}

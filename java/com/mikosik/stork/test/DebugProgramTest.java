package com.mikosik.stork.test;

import static com.mikosik.stork.compile.err.Miscompilation.miscompilation;
import static com.mikosik.stork.compute.err.Miscomputation.miscomputation;
import static com.mikosik.stork.model.exp.Reference.reference;
import static com.mikosik.stork.model.exp.Variable.variable;
import static com.mikosik.stork.test.ProgramTest.minimalProgramTest;

import org.quackery.Case;
import org.quackery.Test;

// TODO convert those into unit tests and include in RunTests
public class DebugProgramTest {
  public static void main(String... args) {
    var miscompilation = miscompilation("illegal character in code")
        .set("character", '?');
    var miscomputation = miscomputation("function missing")
        .set("reference", reference(variable("x")));
    var stdout = "output";

    var mainMiscompiled = "main(stdin){ / }";
    var mainMiscomputed = "main(stdin){ 2 }";
    var mainStdout = "main(stdin){ stdin }";

    report((Case) minimalProgramTest("miscompilation / miscompilation")
        .source(mainMiscompiled)
        .expect(miscompilation));
    report((Case) minimalProgramTest("miscompilation / miscomputation")
        .source(mainMiscomputed)
        .expect(miscompilation));
    report((Case) minimalProgramTest("miscompilation / stdout")
        .source(mainStdout)
        .expect(miscompilation));

    report((Case) minimalProgramTest("miscomputation / miscompilation")
        .source(mainMiscompiled)
        .expect(miscomputation));
    report((Case) minimalProgramTest("miscomputation / miscomputation")
        .source(mainMiscomputed)
        .expect(miscomputation));
    report((Case) minimalProgramTest("miscomputation / stdout")
        .source(mainStdout)
        .expect(miscomputation));

    report((Case) minimalProgramTest("stdout / miscompilation")
        .source(mainMiscompiled)
        .stdout(stdout));
    report((Case) minimalProgramTest("stdout / miscomputation")
        .source(mainMiscomputed)
        .stdout(stdout));
    report((Case) minimalProgramTest("stdout / stdout")
        .source("main(stdin){ \"" + stdout + "?\" }")
        .stdout(stdout));
  }

  private static void report(Case caz) {
    System.out.println("---------- test ------------");
    System.out.println(nameOf(caz));
    System.out.println("----------------------------");
    System.out.println(getThrowable(caz).getMessage());
  }

  private static String nameOf(Test test) {
    return test.visit(
        (name, body) -> name,
        (name, children) -> name);
  }

  private static Throwable getThrowable(Case caz) {
    return caz.visit((name, body) -> {
      try {
        body.run();
      } catch (Throwable throwable) {
        return throwable;
      }
      throw new RuntimeException("no throwable");
    }, null);
  }
}

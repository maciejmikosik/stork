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
    var functionMissing = miscomputation("function missing")
        .set("reference", reference(variable("x")));

    report((Case) minimalProgramTest("cannot compile / cannot compile")
        .source("main(stdin){ / }")
        .expect(miscompilation("illegal character in code")
            .set("character", (byte) '?')));
    report((Case) minimalProgramTest("cannot compile / cannot compute")
        .source("main(stdin){ 2 }")
        .expect(miscompilation("illegal character in code")
            .set("character", (byte) '?')));
    report((Case) minimalProgramTest("cannot compile / stdout")
        .source("main(stdin){ stdin }")
        .expect(miscompilation("illegal character in code")
            .set("character", (byte) '?')));
    report((Case) minimalProgramTest("cannot compute / cannot compile")
        .source("main(stdin){ ? }")
        .expect(functionMissing));
    report((Case) minimalProgramTest("cannot compute / cannot compute")
        .source("main(stdin){ 2 }")
        .expect(functionMissing));
    report((Case) minimalProgramTest("cannot compute / stdout")
        .source("main(stdin){ stdin }")
        .expect(functionMissing));

    report((Case) minimalProgramTest("stdout / cannot compile")
        .source("main(stdin){ ? }")
        .stdout(""));
    report((Case) minimalProgramTest("stdout / cannot compute")
        .source("main(stdin){ 2 }")
        .stdout(""));
    report((Case) minimalProgramTest("stdout / stdout")
        .source("""
            main(stdin){ "a" }
            """)
        .stdout("b"));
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

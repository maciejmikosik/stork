package com.mikosik.stork.test.suites.program;

import static com.mikosik.stork.compute.err.Miscomputation.miscomputation;
import static com.mikosik.stork.model.exp.Reference.reference;
import static com.mikosik.stork.model.exp.Variable.variable;
import static com.mikosik.stork.test.ProgramTest.programTest;
import static org.quackery.Suite.suite;

import org.quackery.Test;

public class TestMainFunction {
  public static Test testMainFunction() {
    var functionMissing = miscomputation("function missing")
        .set("function", reference(variable("main")));
    return suite("root file must have main function")
        .add(programTest("root file must exist")
            .expect(functionMissing))
        .add(programTest("root file cannot be empty")
            .source("")
            .expect(functionMissing))
        .add(programTest("root file must contain main")
            .source("notMain(stdin) { stdin }")
            .expect(functionMissing));
  }
}

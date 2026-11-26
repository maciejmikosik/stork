package com.mikosik.stork.test;

import static com.mikosik.stork.Core.core;
import static com.mikosik.stork.Core.Mode.DEVELOPMENT;
import static com.mikosik.stork.Core.Mode.TESTING;
import static com.mikosik.stork.common.Singleton.singleton;
import static com.mikosik.stork.common.col.ImmutableList.listFromVarargs;
import static com.mikosik.stork.common.io.Buffer.newBuffer;
import static com.mikosik.stork.common.io.Input.input;
import static com.mikosik.stork.common.text.block.Blocks.chapter;
import static com.mikosik.stork.common.text.block.Blocks.column;
import static com.mikosik.stork.compile.Codebase.codebase;
import static com.mikosik.stork.compile.Compiler.compile;
import static com.mikosik.stork.model.exp.Reference.reference;
import static com.mikosik.stork.model.exp.Variable.variable;
import static com.mikosik.stork.program.Program.program;
import static com.mikosik.stork.program.Runner.runner;
import static com.mikosik.stork.program.Task.task;
import static com.mikosik.stork.program.Terminal.terminal;
import static com.mikosik.stork.test.Outcome.Miscompiled.outcome;
import static com.mikosik.stork.test.Outcome.Miscomputed.outcome;
import static com.mikosik.stork.test.Outcome.Printed.outcome;
import static com.mikosik.stork.test.QuackeryHelper.assertException;
import static com.mikosik.stork.test.build.StorkDirectoryBuilder.path;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.deepEquals;
import static org.quackery.Case.newCase;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

import org.quackery.Test;

import com.mikosik.stork.compile.err.CompilerException;
import com.mikosik.stork.compile.err.Miscompilation;
import com.mikosik.stork.compile.err.Miscompilation.Builder;
import com.mikosik.stork.compute.err.ComputerException;
import com.mikosik.stork.compute.err.Miscomputation;
import com.mikosik.stork.compute.err.Miscomputation.MiscomputationBuilder;
import com.mikosik.stork.model.disk.StorkDirectory;
import com.mikosik.stork.model.exp.Definition;
import com.mikosik.stork.test.build.StorkDirectoryBuilder;

public class ProgramTest {
  private static final Supplier<List<Definition>> CORE = singleton(() -> core(DEVELOPMENT));
  private static final Supplier<List<Definition>> MINCORE = singleton(() -> core(TESTING));

  private final String name;
  private final List<Definition> core;
  private final StorkDirectoryBuilder rootDirectory = path();
  private final List<StorkDirectory> storkDirectories = new LinkedList<>();
  private byte[] stdin = new byte[0];

  private ProgramTest(String name, List<Definition> core) {
    this.name = name;
    this.core = core;
  }

  public static ProgramTest programTest(String name) {
    return new ProgramTest(name, CORE.get());
  }

  public static ProgramTest minimalProgramTest(String name) {
    return new ProgramTest(name, MINCORE.get());
  }

  public ProgramTest add(StorkDirectoryBuilder builder) {
    storkDirectories.add(builder.build());
    return this;
  }

  public ProgramTest imports(String content) {
    rootDirectory.imports(content);
    return this;
  }

  public ProgramTest source(byte[] content) {
    return add(rootDirectory.source(content));
  }

  public ProgramTest source(String content) {
    return add(rootDirectory.source(content));
  }

  public ProgramTest stdin(byte... stdin) {
    this.stdin = stdin;
    return this;
  }

  public ProgramTest stdin(String stdin) {
    return stdin(bytes(stdin));
  }

  public Test stdout(byte... stdout) {
    return newCaseExpecting(outcome(stdout));
  }

  public Test stdout(String stdout) {
    return stdout(bytes(stdout));
  }

  public Test expect(List<Miscompilation> miscompilations) {
    return newCaseExpecting(outcome(miscompilations));
  }

  public Test expect(Miscompilation miscompilation, Miscompilation... moreMiscompilations) {
    return expect(listFromVarargs(miscompilation, moreMiscompilations));
  }

  public Test expect(Builder miscompilation, Builder... moreMiscompilations) {
    return expect(listFromVarargs(miscompilation, moreMiscompilations).stream()
        .map(Builder::build)
        .toList());
  }

  public Test expect(Miscomputation miscomputation) {
    return newCaseExpecting(outcome(miscomputation));
  }

  public Test expect(MiscomputationBuilder miscomputation) {
    return expect(miscomputation.build());
  }

  private Test newCaseExpecting(Outcome expected) {
    return newCase(name, () -> compileRunAndAssert(expected));
  }

  private void compileRunAndAssert(Outcome expected) {
    var actual = compileAndRun();
    assertMatch(expected, actual);
  }

  private Outcome compileAndRun() {
    try {
      var library = compile(codebase()
          .directories(storkDirectories)
          .dependencies(core)
          .build());
      var buffer = newBuffer();
      runner().run(task(
          program(reference(variable("main")), library),
          terminal(input(stdin), buffer.asOutput())));
      return outcome(buffer.bytes());
    } catch (CompilerException exception) {
      return outcome(exception.miscompilations);
    } catch (ComputerException exception) {
      return outcome(exception.miscomputation);
    }
  }

  private static void assertMatch(Outcome expected, Outcome actual) {
    if (!deepEquals(expected, actual)) {
      var description = chapter("test failed because",
          column(
              chapter("expected", expected.describe()),
              chapter("actual", actual.describe())));
      throw assertException(description.toString());
    }
  }

  private byte[] bytes(String string) {
    return string.getBytes(UTF_8);
  }
}

package com.mikosik.stork.test.suites.language;

import static com.mikosik.stork.common.io.BytesBuilder.bytesBuilder;
import static com.mikosik.stork.compile.err.Miscompilation.miscompilation;
import static com.mikosik.stork.model.exp.Namespace.root;
import static com.mikosik.stork.model.exp.Variable.variable;
import static com.mikosik.stork.test.ProgramTest.programTest;
import static java.util.stream.IntStream.concat;
import static java.util.stream.IntStream.rangeClosed;
import static org.quackery.Suite.suite;

import java.util.stream.IntStream;

import org.quackery.Test;

public class TestCharacterLiteral {
  public static Test testCharacterLiteral() {
    return suite("character literal")
        .add(suite("allows printable characters")
            .addAll(rangeClosed(32, 126)
                .mapToObj(TestCharacterLiteral::allowsLegalCharacter)
                .toList()))
        .add(suite("rejects control codes")
            .addAll(concat(rangeClosed(0, 31), IntStream.of(127))
                .mapToObj(TestCharacterLiteral::rejectsIllegalCharacter)
                .toList()))
        .add(suite("rejects non-ascii bytes")
            .addAll(rangeClosed(128, 255)
                .mapToObj(TestCharacterLiteral::rejectsIllegalCharacter)
                .toList()))
        .add(programTest("rejects malformed literal")
            .source("main(stdin){ 'x? }")
            .expect(miscompilation("malformed character literal")
                .in(root)
                .in(variable("main"))));
  }

  private static Test allowsLegalCharacter(int character) {
    return programTest("[%c]".formatted(character))
        .source("""
            single(head)(vSome)(vNone) {
              vSome(head)("")
            }

            main(stdin) {
              single('%c')
            }
            """
            .formatted(character))
        .stdout(Character.toString(character));
  }

  private static Test rejectsIllegalCharacter(int character) {
    return programTest("[%c]".formatted(character))
        .source(bytesBuilder()
            .appendAscii("""
                single(head)(vSome)(vNone) {
                  vSome(head)("")
                }
                """)
            .appendAscii("main(stdin){single('")
            .append((byte) character)
            .appendAscii(")}")
            .build())
        .expect(miscompilation("illegal character in character literal")
            .set("character", (byte) character)
            .in(root)
            .in(variable("main")));
  }
}

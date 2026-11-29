package com.mikosik.stork.compile.err;

import static com.mikosik.stork.common.io.Ascii.isAscii;
import static com.mikosik.stork.common.io.Ascii.isPrintable;
import static com.mikosik.stork.common.text.block.Block.block;
import static com.mikosik.stork.common.text.block.Blocks.chapter;
import static com.mikosik.stork.common.text.block.Blocks.column;
import static com.mikosik.stork.common.text.block.Blocks.property;
import static com.mikosik.stork.compile.Decompiler.decompile;
import static java.lang.Byte.toUnsignedInt;

import java.util.List;

import com.mikosik.stork.common.text.block.Block;
import com.mikosik.stork.compute.err.Miscomputation;
import com.mikosik.stork.model.exp.Phrase;
import com.mikosik.stork.model.token.Identifier;
import com.mikosik.stork.model.token.IntegerLiteral;
import com.mikosik.stork.model.token.Punctuator;
import com.mikosik.stork.model.token.StringLiteral;

public class Describer {
  public static Block describe(List<Miscompilation> miscompilations) {
    return chapter("cannot compile",
        column(miscompilations.stream()
            .map(Describer::describe)
            .toList()));
  }

  private static Block describe(Miscompilation miscompilation) {
    return chapter(miscompilation.name,
        column(miscompilation.attributes.entrySet().stream()
            .map(entry -> describeEntry(
                entry.getKey(),
                entry.getValue()))
            .toList()));
  }

  // TODO split describer for compiler and computer problems
  public static Block describe(Miscomputation miscomputation) {
    return chapter("cannot compute",
        chapter(miscomputation.message,
            column(miscomputation.attributes.entrySet().stream()
                .map(entry -> describeEntry(
                    entry.getKey(),
                    entry.getValue()))
                .toList())));
  }

  private static Block describeEntry(String key, Object value) {
    return switch (value) {
      case Byte character -> property(key, formatCharacter(character));
      case List<?> list -> chapter(key + ":",
          column(list.stream()
              .map(Describer::formatValue)
              .map(Block::block)
              .toList()));
      default -> property(key, block(formatValue(value)));
    };
  }

  private static String formatValue(Object arg) {
    return switch (arg) {
      case Phrase phrase -> decompile(phrase);
      case Identifier identifier -> identifier.string;
      case Punctuator punctuator -> switch (punctuator) {
        case LEFT_ROUND_BRACKET -> "(";
        case RIGHT_ROUND_BRACKET -> ")";
        case LEFT_CURLY_BRACKET -> "{";
        case RIGHT_CURLY_BRACKET -> "}";
        case DOT -> ".";
      };
      case IntegerLiteral literal -> "" + literal.value;
      case StringLiteral literal -> literal.string;
      case String string -> string;
      default -> arg.toString();
    };
  }

  private static Block formatCharacter(byte character) {
    var dec = toUnsignedInt(character);
    return isAscii(character)
        ? isPrintable(character)
            ? chapter("ascii", block(
                "printed: [%c]".formatted(character),
                "decimal: %d".formatted(dec)))
            : chapter("non-printable ascii", block(
                "decimal: %d".formatted(dec)))
        : chapter("non-ascii", block(
            "decimal: %d".formatted(dec)));
  }
}

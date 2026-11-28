package com.mikosik.stork.common.text.block;

import static com.mikosik.stork.common.col.ImmutableList.toList;
import static com.mikosik.stork.common.err.Throwables.check;
import static com.mikosik.stork.common.text.Strings.padRight;
import static java.util.stream.Collectors.joining;

import java.util.List;

import com.mikosik.stork.common.text.Strings;

public class Block {
  public int width;
  public int height;
  public final List<String> lines;

  private Block(int width, int height, List<String> lines) {
    this.width = width;
    this.height = height;
    this.lines = lines;
  }

  public static Block block(String... lines) {
    return block(toList(lines));
  }

  public static Block block(List<String> lines) {
    check(lines.stream().allMatch(Strings::isSingleLine));
    int width = lines.stream()
        .mapToInt(String::length)
        .max()
        .orElse(0);
    var paddedLines = lines.stream()
        .map(line -> padRight(width, line))
        .toList();
    var height = lines.size();
    return new Block(width, height, paddedLines);
  }

  public String toString() {
    return lines.stream()
        .collect(joining("\n", "", "\n"));
  }
}

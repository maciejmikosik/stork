package com.mikosik.stork.common.text;

import static com.mikosik.stork.common.col.ImmutableList.toList;

import java.util.List;
import java.util.function.Predicate;

public class Strings {
  public static boolean isNotEmpty(String string) {
    return string.length() > 0;
  }

  public static boolean startsWith(Predicate<Character> predicate, String string) {
    return !string.isEmpty()
        && predicate.test(string.charAt(0));
  }

  public static boolean areAll(Predicate<Character> predicate, String string) {
    return string.chars()
        .mapToObj(i -> (char) i)
        .allMatch(predicate);
  }

  public static List<String> split(String regex, String string) {
    return toList(string.split(regex));
  }

  public static String reverse(String string) {
    return new StringBuilder(string)
        .reverse()
        .toString();
  }

  public static boolean isSingleLine(String line) {
    return !line.contains("\n");
  }

  public static String padRight(int length, String string) {
    return string.length() < length
        ? string + " ".repeat(length - string.length())
        : string;
  }
}

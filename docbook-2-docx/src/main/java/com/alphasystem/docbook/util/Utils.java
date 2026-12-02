package com.alphasystem.docbook.util;

import static com.alphasystem.xml.UnmarshallerConstants.*;

import com.alphasystem.commons.util.AppUtil;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.docbook.model.Emphasis;
import org.docbook.model.Literal;
import org.docbook.model.Phrase;
import org.docbook.model.Superscript;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Utils {

  private static final Logger LOGGER = LoggerFactory.getLogger("com.alphasystem.docbook");

  private Utils() {}

  public static String getId(Object source) {
    return (String) AppUtil.invokeMethod(source, "getId");
  }

  /**
   * Checks whether the given role token represents a paragraph justification (e.g. {@code
   * text-center}, {@code left}, {@code right}, {@code justify}).
   *
   * @param role the role token to check, may be null
   * @return true if the token maps to a {@code w:jc} value
   */
  public static boolean isJustificationRole(String role) {
    if (role == null) {
      return false;
    }
    return role.startsWith("text-")
        || switch (role) {
          case "left", "center", "right", "justify" -> true;
          default -> false;
        };
  }

  public static String getLinkText(List<Object> contents) {
    return getLinkText("", contents);
  }

  private static String getLinkText(String result, List<Object> contents) {
    if (Objects.isNull(contents) || contents.isEmpty()) {
      return result;
    }
    final var collectedText =
        contents.stream()
            .map(
                content -> {
                  if (isStringType(content)) {
                    return (String) content;
                  } else if (isEmphasisType(content)) {
                    return getLinkText(result, ((Emphasis) content).getContent());
                  } else if (isPhraseType(content)) {
                    return getLinkText(result, ((Phrase) content).getContent());
                  } else if (isSuperscriptType(content)) {
                    return getLinkText(result, ((Superscript) content).getContent());
                  } else if (isLiteralType(content)) {
                    return getLinkText(result, ((Literal) content).getContent());
                  } else {
                    LOGGER.warn("Not sure how to get text from: {}", content);
                    return "";
                  }
                })
            .collect(Collectors.joining(""));

    return result + collectedText;
  }
}

package com.alphasystem.asciidoc.test;

import static org.testng.Assert.assertEquals;

import java.math.BigInteger;
import org.docx4j.wml.P;
import org.testng.annotations.Test;

/**
 * @author sali
 */
public class OrderedListTest extends AbstractTest {

  public OrderedListTest() {
    super("Ordered List");
  }

  @Test
  public void testOrderedList() {
    addTestTitle("Ordered list with \"arabic\" numeration.");
    processAdoc("ordered-list");
    assertSize(5);
    final var content = mainDocumentPart.getContent();
    final var styledPara = (P) content.get(content.size() - 4);
    assertEquals(styledPara.getPPr().getPStyle().getVal(), "DefaultTitle");
    assertEquals(styledPara.getPPr().getInd().getLeft(), BigInteger.valueOf(720));
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testOrderedList")
  public void testOrderedListLowerAlpha() {
    addTestTitle("Ordered list with \"loweralpha\" numeration.");
    processAdoc("ordered-list-lower-alpha");
    assertSize(3);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testOrderedListLowerAlpha")
  public void testNestedOrderedList() {
    addTestTitle("Nested ordered list.");
    processAdoc("ordered-list-nested");
    assertSize(5);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testNestedOrderedList")
  public void testOrderedListMoreThenOnePara() {
    addTestTitle("Ordered list with multiple paragraphs in a list item.");
    processAdoc("ordered-list-multi-para");
    assertSize(3);
    addHorizontalLine();
  }
}

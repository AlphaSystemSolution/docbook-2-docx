package com.alphasystem.docbook.builder.test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

import com.alphasystem.docx4j.builder.wml.WmlAdapter;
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
    processContent(readXml("ordered-list"));
    assertSize(4);

    mainDocumentPart.addObject(
        WmlAdapter.getParagraph("Numbering in the following list will be restarted."));
    processContent(readXml("ordered-list"));
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testOrderedList")
  public void testOrderedListLowerAlpha() {
    addTestTitle("Ordered list with \"loweralpha\" numeration.");
    processContent(readXml("ordered-list-lower-alpha"));
    assertSize(3);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testOrderedListLowerAlpha")
  public void testNestedOrderedList() {
    addTestTitle("Nested ordered list.");
    processContent(readXml("ordered-list-nested"));
    assertSize(6);

    final var content = mainDocumentPart.getContent();
    final var nestedContinuation = (P) content.get(content.size() - 2);
    assertNull(nestedContinuation.getPPr().getNumPr());
    assertEquals(nestedContinuation.getPPr().getPStyle().getVal(), "DefaultTitle");
    assertEquals(nestedContinuation.getPPr().getInd().getLeft(), BigInteger.valueOf(1440));
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testNestedOrderedList")
  public void testOrderedListMoreThenOnePara() {
    addTestTitle("Nested ordered list.");
    processContent(readXml("ordered-list-multi-para"));
    assertSize(3);

    final var content = mainDocumentPart.getContent();
    final var numberedPara = (P) content.get(content.size() - 3);
    final var styledPara = (P) content.get(content.size() - 2);
    final var secondListPara = (P) content.getLast();
    assertNotNull(numberedPara.getPPr().getNumPr());
    assertNull(styledPara.getPPr().getNumPr());
    assertNotNull(secondListPara.getPPr().getNumPr());
    assertEquals(numberedPara.getPPr().getPStyle().getVal(), "ListParagraph");
    assertEquals(styledPara.getPPr().getPStyle().getVal(), "DefaultTitle");
    assertEquals(styledPara.getPPr().getInd().getLeft(), BigInteger.valueOf(720));
    assertEquals(secondListPara.getPPr().getPStyle().getVal(), "ListParagraph");
    addHorizontalLine();
  }
}

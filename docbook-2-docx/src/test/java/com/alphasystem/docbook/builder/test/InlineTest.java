package com.alphasystem.docbook.builder.test;

import static com.alphasystem.docbook.builder.test.DataFactory.*;
import static org.testng.Assert.*;

import com.alphasystem.commons.util.IdGenerator;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.docbook.model.Link;
import org.docbook.model.SimplePara;
import org.docx4j.XmlUtils;
import org.docx4j.wml.Br;
import org.docx4j.wml.P;
import org.docx4j.wml.R;
import org.docx4j.wml.Tbl;
import org.docx4j.wml.Text;
import org.testng.annotations.Test;

public class InlineTest extends AbstractTest {

  private final SimplePara paraWithXrefLabel =
      createSimplePara(
              "linked_section",
              "A paragraph with ",
              createLiteral(IdGenerator.nextId(), "xreflabel"),
              " (",
              createEmphasis(null, "Text to display"),
              ").")
          .withXreflabel("Text to display");

  public InlineTest() {
    super("Inline Elements");
  }

  @Test
  public void testBasicInline() {
    final var simplePara =
        createSimplePara(
            IdGenerator.nextId(),
            "This paragraph contains some ",
            createBold("bold text"),
            ", some ",
            createEmphasis(null, "italic text"),
            ", and ",
            createEmphasis("marked", "default highlighted text"),
            ", and few highlighted texts with custom colors: ",
            createPhrase("highlight-red", "Red"),
            ", ",
            createPhrase("highlight-cyan", "Cyan"),
            ", ",
            createPhrase("highlight-magenta", "Magenta"),
            ", ",
            createPhrase("highlight-green", "Green"),
            ".");

    addTestTitle("Basic inline test");
    processContent(createArticle(simplePara));
    final var content = mainDocumentPart.getContent();

    // validate
    assertSize(1);
    assertText(
        content.getLast(),
        "This paragraph contains some bold text, some italic text, "
            + "and default highlighted text, and few highlighted texts with custom colors: Red, Cyan, Magenta, Green.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testBasicInline")
  public void testLiteralAndSubscriptTest() {
    final var subscript = createSubscript(IdGenerator.nextId(), "2");
    final var literal = createLiteral(IdGenerator.nextId(), "H", subscript, "O");
    final var article =
        createArticle(
            createSimplePara(IdGenerator.nextId(), "Chemical formula for water is ", literal, "."));

    addTestTitle("Literal with subscript Test");
    processContent(article);
    final var content = mainDocumentPart.getContent();

    // validate
    assertSize(1);
    assertText(content.getLast(), "Chemical formula for water is H2O.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testLiteralAndSubscriptTest")
  public void testParaWithXrefLabel() {
    addTestTitle("Simple Paragraph with \"XREFLABEL\" Test");
    processContent(createArticle(paraWithXrefLabel));
    final var content = mainDocumentPart.getContent();

    // validate
    assertSize(1);
    assertText(content.getLast(), "A paragraph with xreflabel (Text to display).");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testParaWithXrefLabel")
  public void testSuperscriptTest() {
    final var superscript = createSuperscript(IdGenerator.nextId(), "2");
    final var phrase = createPhrase("strong", "E = mc", superscript);
    final var article =
        createArticle(
            createSimplePara(
                IdGenerator.nextId(), "Einstein's theory of relativity is ", phrase, "."));

    addTestTitle("Superscript Test");
    processContent(article);
    final var content = mainDocumentPart.getContent();

    // validate
    assertSize(1);
    assertText(content.getLast(), "Einstein's theory of relativity is E = mc2.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testSuperscriptTest")
  public void mixedContentTest() {
    final var article =
        createArticle(
            createSimplePara(
                IdGenerator.nextId(),
                "This paragraph contains mixed of English and Arabic text (",
                createPhrase("arabicNormal", "سلم"),
                ")."));

    addTestTitle("Mixed contents Test");
    processContent(article);
    final var content = mainDocumentPart.getContent();
    assertSize(1);
    assertText(
        content.getLast(), "This paragraph contains mixed of English and Arabic text (سلم).");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "mixedContentTest")
  public void multipleRolesTest() {
    final var article =
        createArticle(
            createSimplePara(
                IdGenerator.nextId(),
                createPhrase("literal line-through green", "This text has multiple roles."),
                " (literal, line-through, and green)."));

    addTestTitle("Multiple roles Test");
    processContent(article);
    final var content = mainDocumentPart.getContent();
    assertSize(1);
    assertText(
        content.getLast(), "This text has multiple roles. (literal, line-through, and green).");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "multipleRolesTest")
  public void customParaStyleTest() {
    addTestTitle("Custom para style Test");
    processContent(readXml("custom-para"));
    final var content = mainDocumentPart.getContent();
    assertSize(3);
    assertText(content.get(content.size() - 3), "Paragraph with custom style.");
    assertText(content.get(content.size() - 2), "نَصَرَ يَنْصُرُ نَصْرًا فهو نَاصِرٌ");
    assertText(content.getLast(), "نَصَرَ يَنْصُرُ نَصْرًا فهو نَاصِرٌ");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "customParaStyleTest")
  public void xrefWithXrefLabel() {
    final var article =
        createArticle(
            createSimplePara(
                IdGenerator.nextId(), "Link to ", createCrossReference(paraWithXrefLabel), "."));

    addTestTitle("XREF with \"reflabel\" test");
    processContent(article);
    final var content = mainDocumentPart.getContent();
    assertSize(1);
    assertText(content.getLast(), "Link to Text to display.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "xrefWithXrefLabel")
  public void linkWithLinkEndTest() {
    final var link = createLink(paraWithXrefLabel, null, null);
    final var article =
        createArticle(createSimplePara(IdGenerator.nextId(), "Link to ", link, "."));

    addTestTitle("Link with \"linkEnd\" Test");
    processContent(article);
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(content.getLast(), "Link to Text to display.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "linkWithLinkEndTest")
  public void externalLinkWithHrefWithNoLinkContentTest() {
    addTestTitle("External link with \"href\" Test");
    processContent(readXml("external-link-no-content"));
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(content.getLast(), "Link to https://tdg.docbook.org/.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "externalLinkWithHrefWithNoLinkContentTest")
  public void externalLinkWithHrefWithLinkContentTest() {
    addTestTitle("External link with \"href\" and link content Test");
    processContent(readXml("external-link-with-content"));
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(content.getLast(), "Link to TDG.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "externalLinkWithHrefWithLinkContentTest")
  public void internalLinkWithHrefWithNoLinkContentTest() {
    addTestTitle("Internal link with \"href\" Test");
    processContent(readXml("internal-link-no-content"));
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(content.getLast(), "Link to Text to display.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "internalLinkWithHrefWithNoLinkContentTest")
  public void internalLinkWithHrefWithLinkContentTest() {
    addTestTitle("Internal link with \"href\" and link content Test");
    processContent(readXml("internal-link-with-content"));
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(content.getLast(), "Link to internal section.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "internalLinkWithHrefWithLinkContentTest")
  public void customParaStyleUsingParaTest() {
    final var article =
        createArticle(
            createPara(IdGenerator.nextId(), "Paragraph with custom style.").withRole("Style1"));

    addTestTitle("Custom para style using Para Test");
    processContent(article);
    final var content = mainDocumentPart.getContent();
    assertSize(1);
    assertText(content.getLast(), "Paragraph with custom style.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "customParaStyleUsingParaTest")
  public void handleFormalWithDefaultTitleStylePara() {
    final var title = createTitle("Title with nested ", createEmphasis(null, "style"), ".");
    final var para =
        createPara(
            IdGenerator.nextId(),
            "This paragraph contains mixed of English and Arabic text (",
            createPhrase("arabicNormal", "سلم"),
            ").");
    final var article = createArticle(createFormalPara(IdGenerator.nextId(), null, title, para));

    addTestTitle("FormalPara test");
    processContent(article);
    assertSize(2);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "handleFormalWithDefaultTitleStylePara")
  public void lineBreakWithAsciidocBr() {
    addTestTitle("Line break test");
    final var start = mainDocumentPart.getContent().size();
    processContent(readXml("linebreak"));
    assertSize(3);
    final var content = mainDocumentPart.getContent();
    assertEquals(
        XmlUtils.marshaltoString(content.get(start)).split("<w:br[ />]", -1).length - 1, 1);
    assertEquals(
        XmlUtils.marshaltoString(content.get(start + 1)).split("<w:br[ />]", -1).length - 1, 1);
    assertText(content.get(start + 2), "After page break");
    assertPageBreak((P) content.get(start + 2));
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "lineBreakWithAsciidocBr")
  public void pageBreakFallback() {
    final var content = mainDocumentPart.getContent();
    final var savedContent = new ArrayList<>(content);
    try {
      for (boolean afterTable : new boolean[] {false, true}) {
        content.clear();
        final var tableXml =
            "<informaltable><tgroup cols='1'><colspec colname='col_1' colwidth='100*'/>"
                + "<tbody><row><entry>cell</entry></row></tbody></tgroup></informaltable>";
        processContent(
            "<article xmlns='http://docbook.org/ns/docbook'>"
                + (afterTable ? tableXml : "")
                + "<?asciidoc-pagebreak?></article>");
        assertEquals(content.size(), afterTable ? 2 : 1);
        if (afterTable) {
          assertTrue(content.getFirst() instanceof Tbl);
        }
        assertPageBreak((P) content.getLast());
      }
    } finally {
      content.clear();
      content.addAll(savedContent);
    }
  }

  @Test
  public void testInlineMediaObject() {
    final var imageUrl = getClass().getResource("/images/test.png");
    assertNotNull(imageUrl);
    final var media = new org.docbook.model.Inlinemediaobject();
    final var image = new org.docbook.model.Imageobject();
    final var imageData = new org.docbook.model.Imagedata();
    imageData.setFileref(imageUrl.toExternalForm());
    image.setImagedata(imageData);
    final var text = new org.docbook.model.TextObject();
    text.getContent().add(createPhrase(null, "Inline image description"));
    media.getVideoobjectOrAudioobjectOrImageobject().add(text);
    media.getVideoobjectOrAudioobjectOrImageobject().add(image);

    addTestTitle("Inline media object");
    processContent(
        createArticle(createSimplePara(IdGenerator.nextId(), "Before ", media, " after")));
    assertSize(1);
    final var paragraph = mainDocumentPart.getContent().getLast();
    assertText(paragraph, "Before org.docx4j.wml.Drawing  after");
    final var xml = XmlUtils.marshaltoString(paragraph);
    assertTrue(xml.contains("<w:drawing>"));
    assertTrue(xml.contains("descr=\"Inline image description\""), xml);
    addHorizontalLine();
  }

  private void assertPageBreak(P paragraph) {
    assertFalse(paragraph.getContent().stream().anyMatch(Br.class::isInstance));
    assertNotNull(paragraph.getPPr());
    assertNotNull(paragraph.getPPr().getPageBreakBefore());
    assertTrue(paragraph.getPPr().getPageBreakBefore().isVal());
    try {
      final var restored =
          (P) XmlUtils.unwrap(XmlUtils.unmarshalString(XmlUtils.marshaltoString(paragraph)));
      assertFalse(restored.getContent().stream().anyMatch(Br.class::isInstance));
      assertTrue(restored.getPPr().getPageBreakBefore().isVal());
    } catch (Exception ex) {
      fail("Page break must survive XML round trip", ex);
    }
  }

  @Test(dependsOnMethods = "pageBreakFallback")
  public void testSingleSpace() {
    addTestTitle("Space between two elements");
    processContent(readXml("space-between-two-elements"));
    assertSize(1);
    final var content = mainDocumentPart.getContent();
    assertText(
        content.getLast(), "Zayd ate chocolate at home yesterday happily because he was hungry.");
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testSingleSpace")
  public void testColorCode() {
    addTestTitle("Color code test");
    processContent(readXml("color-code"));
    assertSize(2);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testColorCode")
  public void testInlineTestDocument() {
    addTestTitle("InlineTest document");
    processContent(readXml("InlineTest"));
    assertSize(19);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testInlineTestDocument")
  public void testTextAlignment() {
    addTestTitle("Text alignment test");

    var contents = new ArrayList<Object>();

    var simplePara = createSimplePara(IdGenerator.nextId(), createBold("Default alignment"));
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), "Normal text");
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), createBold("Justified alignment"));
    contents.add(simplePara);

    simplePara =
        createSimplePara(
            IdGenerator.nextId(),
            createBold("Lorem Ipsum "),
            "is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever "
                + "since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. "
                + "It has survived not only five centuries, but also the leap into electronic typesetting, "
                + "remaining essentially unchanged. It was popularized in the 1960s with the release of Letraset sheets containing "
                + "Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions "
                + "of Lorem Ipsum.");
    simplePara.setRole("text-justify");
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), createBold("Right alignment"));
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), createPhrase("arabicNormal", "فعل"));
    simplePara.setRole("text-right");
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), "Center alignment");
    contents.add(simplePara);

    simplePara = createSimplePara(IdGenerator.nextId(), createBold("Centered text"));
    simplePara.setRole("text-center");
    contents.add(simplePara);

    processContent(createArticle(contents.toArray()));
    assertSize(8);
    addHorizontalLine();
  }

  @Test(dependsOnMethods = "testTextAlignment")
  public void linkWithArabicContentTest() {
    final var target =
        createFormalPara(
            "arabic_link_target",
            null,
            createTitle("Heading ", createPhrase("arabicNormal", "فعل")),
            createPara(IdGenerator.nextId(), "body"));
    final var externalLink =
        new Link()
            .withHref("https://example.org")
            .withContent("Link to ", createPhrase("arabicNormal", "سلم"));
    final var internalLink = new Link().withLinkend(target);
    final var article =
        createArticle(
            target,
            createSimplePara(IdGenerator.nextId(), "External ", externalLink, "."),
            createSimplePara(IdGenerator.nextId(), "Internal ", internalLink, "."));

    addTestTitle("Link with Arabic text test");
    processContent(article);
    final var content = mainDocumentPart.getContent();
    assertSize(4);
    assertText(content.get(content.size() - 2), "External Link to سلم.");
    assertText(content.getLast(), "Internal Heading فعل.");
    assertArabicLinkRun((P) content.get(content.size() - 2), "سلم");
    assertArabicLinkRun((P) content.getLast(), "فعل");
    addHorizontalLine();
  }

  private static void assertArabicLinkRun(P paragraph, String text) {
    final var run =
        paragraph.getContent().stream()
            .map(XmlUtils::unwrap)
            .flatMap(
                o ->
                    o instanceof P.Hyperlink hyperlink
                        ? hyperlink.getContent().stream()
                        : Stream.of(o))
            .map(XmlUtils::unwrap)
            .filter(R.class::isInstance)
            .map(R.class::cast)
            .filter(
                r ->
                    r.getContent().stream()
                        .map(XmlUtils::unwrap)
                        .anyMatch(o -> o instanceof Text t && text.equals(t.getValue())))
            .findFirst()
            .orElse(null);
    assertNotNull(run);
    final var rPr = run.getRPr();
    assertNotNull(rPr);
    assertNotNull(rPr.getRtl());
    assertTrue(rPr.getRtl().isVal());
    assertNotNull(rPr.getRFonts());
    assertNotNull(rPr.getRFonts().getCs());
  }
}

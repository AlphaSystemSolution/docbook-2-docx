package com.alphasystem.docbook.builder.impl.inline;

import static com.alphasystem.docbook.handler.InlineHandlerFactory.HYPERLINK;

import com.alphasystem.commons.util.AppUtil;
import com.alphasystem.docbook.ApplicationController;
import com.alphasystem.docbook.builder.Builder;
import com.alphasystem.docbook.builder.impl.InlineBuilder;
import com.alphasystem.docx4j.builder.wml.RPrBuilder;
import com.alphasystem.docx4j.builder.wml.WmlAdapter;
import com.alphasystem.docx4j.builder.wml.WmlBuilderFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.docbook.model.Title;
import org.docx4j.wml.R;

public abstract class LinkSupportBuilder<S> extends InlineBuilder<S> {

  protected boolean external = false;
  protected String href;

  protected LinkSupportBuilder(String childContentMethodName, S source, Builder<?> parent) {
    super(childContentMethodName, HYPERLINK, source, parent);
  }

  protected void initHref() {
    final var renderer = ApplicationController.getContext().getDocBookRenderer();
    final var linkend = AppUtil.invokeMethod(source, "getLinkend");
    href = renderer == null ? (String) linkend : renderer.attribute(source, "linkend", linkend);
    if (StringUtils.isBlank(href)) {
      href = (String) AppUtil.invokeMethod(source, "getHref");
      external = StringUtils.isNotBlank(href) && !href.startsWith("#");
      if (!external) {
        href = href.substring(1);
      }
    }
  }

  protected List<Object> getLabelContent(List<Object> childContent) {
    // Try to populate link display text
    // first get from child content
    // then from getEndterm
    // if link is external then use `href`
    // if link is internal then get text from the linked element
    // if all of the above fails the default to "here".
    if (childContent != null && !childContent.isEmpty()) {
      return childContent;
    }
    final var renderer = ApplicationController.getContext().getDocBookRenderer();
    final var endterm = AppUtil.invokeMethod(source, "getEndterm");
    var label =
        renderer == null ? (String) endterm : renderer.attribute(source, "endterm", endterm);
    if (StringUtils.isBlank(label)) {
      if (external) {
        label = href;
      } else {
        final var value = ApplicationController.getContext().getLabel(href);
        if (value instanceof Title title) {
          return title.getContent();
        }
        label = value instanceof CharSequence cs ? cs.toString() : null;
        if (StringUtils.isBlank(label) && StringUtils.isNotBlank(href)) {
          label = "#" + href;
        }
      }
    }
    if (StringUtils.isBlank(label)) {
      label = "here";
    }
    return Collections.singletonList(label);
  }

  @Override
  protected void preProcess() {
    super.preProcess();
    initHref();
  }

  @Override
  protected List<Object> processChildContent(List<Object> childContent) {
    final var renderer = ApplicationController.getContext().getDocBookRenderer();
    if (renderer != null) {
      renderer.consumeInstructions(source);
    }
    final var rPr = handleStyles();
    final var result = new ArrayList<>();
    for (Object content : getLabelContent(childContent)) {
      for (Object built : builderFactory.process(content, this)) {
        if (built instanceof R run) {
          run.setRPr(new RPrBuilder(rPr, run.getRPr()).getObject());
        }
        result.add(built);
      }
    }
    return result;
  }

  @Override
  protected List<Object> doProcess(List<Object> processedChildContent) {
    final var builder = WmlBuilderFactory.getPHyperlinkBuilder().withHistory(true);
    if (!processedChildContent.isEmpty()) {
      builder.addContent(processedChildContent.toArray());
    }
    if (external) {
      builder.withId(
          WmlAdapter.addExternalHyperlinkRelationship(
              href, ApplicationController.getContext().getMainDocumentPart()));
    } else {
      builder.withAnchor(href);
    }
    return Collections.singletonList(builder.getObject());
  }
}

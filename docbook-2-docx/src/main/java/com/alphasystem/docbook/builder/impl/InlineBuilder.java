package com.alphasystem.docbook.builder.impl;

import com.alphasystem.docbook.builder.Builder;
import com.alphasystem.docbook.handler.InlineHandlerFactory;
import com.alphasystem.docbook.handler.InlineStyleHandler;
import com.alphasystem.docbook.handler.impl.NullHandler;
import com.alphasystem.docx4j.builder.wml.RBuilder;
import com.alphasystem.docx4j.builder.wml.RPrBuilder;
import com.alphasystem.docx4j.builder.wml.WmlBuilderFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.docx4j.wml.P;
import org.docx4j.wml.R;
import org.docx4j.wml.RPr;

public abstract class InlineBuilder<S> extends AbstractBuilder<S> {

  protected String defaultStyle;
  protected RBuilder runBuilder;
  protected InlineHandlerFactory handlerFactory = InlineHandlerFactory.getInstance();

  protected InlineBuilder(String defaultStyle, S source, Builder<?> parent) {
    this("getContent", defaultStyle, source, parent);
  }

  protected InlineBuilder(
      String childContentMethodName, String defaultStyle, S source, Builder<?> parent) {
    super(childContentMethodName, source, parent);
    this.defaultStyle = defaultStyle;
  }

  protected RPr handleStyles() {
    final var styles = new ArrayList<String>();
    if (StringUtils.isNotBlank(defaultStyle)) {
      styles.add(defaultStyle);
    }
    if (Objects.nonNull(roles)) {
      styles.addAll(roles);
    }
    if (styles.isEmpty()) {
      return WmlBuilderFactory.getRPrBuilder().getObject();
    }
    RPrBuilder rPrBuilder;
    RPr rPr = null;
    for (String style : styles) {
      rPrBuilder = new RPrBuilder(handleStyle(style), rPr);
      rPr = rPrBuilder.getObject();
    }
    return rPr;
  }

  /**
   * Creates Run properties with given style.
   *
   * @param style name of style to apply
   * @return run properties with specified style applied
   */
  protected RPr handleStyle(String style) {
    if (style == null) {
      return null;
    }
    InlineStyleHandler handler = handlerFactory.getHandler(style);
    if (handler == null) {
      logger.warn(
          "Not sure how to handle style \"{}\" in builder \"{}\".",
          style,
          getClass().getSimpleName());
      handler = new NullHandler();
    }
    return handler.applyStyle(WmlBuilderFactory.getRPrBuilder()).getObject();
  }

  protected void createRunBuilder() {
    runBuilder = WmlBuilderFactory.getRBuilder().withRsidR(getId());
    final var rPr = new RPrBuilder(handleStyles(), runBuilder.getObject().getRPr()).getObject();
    runBuilder.withRPr(rPr);
  }

  @Override
  protected List<Object> doProcess(List<Object> processedChildContent) {
    createRunBuilder();
    final var r = runBuilder.getObject();
    final var result = new ArrayList<>();
    result.add(r);

    final var rPr = r.getRPr();
    processedChildContent.forEach(content -> applyRPr(content, rPr));

    result.addAll(processedChildContent);
    return result;
  }

  private void applyRPr(Object content, RPr rPr) {
    if (content instanceof R childR) {
      childR.setRPr(new RPrBuilder(rPr, childR.getRPr()).getObject());
    } else if (content instanceof P.Hyperlink hyperlink) {
      hyperlink.getContent().forEach(child -> applyRPr(child, rPr));
    }
  }
}

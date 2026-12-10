package com.alphasystem.docbook.builder.impl.block;

import com.alphasystem.commons.util.AppUtil;
import com.alphasystem.docbook.builder.Builder;
import com.alphasystem.docbook.builder.impl.BlockBuilder;
import com.alphasystem.docbook.model.VariableListType;
import com.alphasystem.docx4j.builder.wml.NumberingHelper;
import com.alphasystem.docx4j.builder.wml.WmlAdapter;
import com.alphasystem.docx4j.builder.wml.WmlBuilderFactory;
import io.vavr.Tuple;
import io.vavr.Tuple2;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.docx4j.wml.JcEnumeration;
import org.docx4j.wml.PPr;

public abstract class AbstractParaBuilder<S> extends BlockBuilder<S> {

  private static final String JUSTIFICATION_STYLE_PREFIX = "text-";
  protected PPr paraProperties;
  private final VariableListType variableListType = new VariableListType();

  protected AbstractParaBuilder(S source, Builder<?> parent) {
    this("getContent", source, parent);
  }

  protected AbstractParaBuilder(String childContentMethodName, S source, Builder<?> parent) {
    super(childContentMethodName, source, parent);
  }

  @Override
  protected void preProcess() {
    super.preProcess();

    final var tuple = getParaProperties();
    var role = tuple._1();
    final var jc = tuple._2();

    paraProperties = WmlBuilderFactory.getPPrBuilder().withPStyle(role).getObject();
    if (Objects.nonNull(jc)) {
      paraProperties.setJc(WmlBuilderFactory.getJcBuilder().withVal(jc).getObject());
    }

    if (AppUtil.isInstanceOf(TermBuilder.class, this)) {
      role = configurationUtils.getVarTermStyle();
      final var pPrBuilder = WmlBuilderFactory.getPPrBuilder().withPStyle(role);
      final var variableListBuilder = getParent(VariableListBuilder.class);
      if (Objects.nonNull(variableListBuilder)) {
        final var listInfo = variableListBuilder.getListInfo();
        final var level = (int) listInfo.getLevel();
        if (level > 0) {
          final var leftIndent = variableListType.getLeftIndent(level);
          final var indent =
              WmlBuilderFactory.getPPrBaseBuilder()
                  .getIndBuilder()
                  .withLeft(leftIndent)
                  .getObject();
          pPrBuilder.withInd(indent);
        }
      }
      paraProperties = pPrBuilder.getObject();
    } else if (AppUtil.isInstanceOf(ListItemBuilder.class, parent)) {
      // this para is within a list item
      final var listItemBuilder = (ListItemBuilder) parent;
      final var grandParent = listItemBuilder.getParent();

      var numberId = -1L;
      var level = -1L;
      var leftIndent = -1L;
      var applyNumbering = false;
      if (AppUtil.isInstanceOf(ListBuilder.class, grandParent)) {
        final var listBuilder = ((ListBuilder<?>) grandParent);
        final var listRoles = listBuilder.getRoles();
        if (Objects.isNull(roles) || roles.isEmpty()) {
          roles =
              Objects.nonNull(listRoles) && !listRoles.isEmpty()
                  ? listRoles
                  : List.of(configurationUtils.getDefaultListStyle());
        }
        final var listInfo = listBuilder.getListInfo();
        numberId = listInfo.getNumber();
        level = listInfo.getLevel();
        applyNumbering = id.equals(listItemBuilder.getFirstParaId()) && numberId > -1;
        final var listItem =
            NumberingHelper.getInstance().getListItem(listBuilder.getListStyleName());
        if (Objects.nonNull(listItem) && level >= 0) {
          leftIndent = listItem.getLeftIndent((int) level);
        }
      }
      final var listParaProperties = getParaProperties();
      role = listParaProperties._1();
      paraProperties = WmlAdapter.getListParagraphProperties(numberId, level, role, applyNumbering);
      if (!applyNumbering && leftIndent >= 0) {
        paraProperties.setInd(
            WmlBuilderFactory.getPPrBaseBuilder().getIndBuilder().withLeft(leftIndent).getObject());
      }
      if (Objects.nonNull(listParaProperties._2())) {
        paraProperties.setJc(
            WmlBuilderFactory.getJcBuilder().withVal(listParaProperties._2()).getObject());
      }
    }
  }

  protected List<Object> createPara(List<Object> processedChildContent) {
    final var id = getId();
    final var p =
        WmlBuilderFactory.getPBuilder()
            .withParaId(id)
            .withPPr(paraProperties)
            .addContent(processedChildContent.toArray())
            .getObject();
    WmlAdapter.addBookMark(p, id);
    return Collections.singletonList(p);
  }

  @Override
  protected List<Object> doProcess(List<Object> processedChildContent) {
    return createPara(processedChildContent);
  }

  private Tuple2<String, JcEnumeration> getParaProperties() {
    return getParaProperties(roles, Tuple.of(null, null));
  }

  private static Tuple2<String, JcEnumeration> getParaProperties(
      List<String> roles, Tuple2<String, JcEnumeration> result) {
    if (Objects.isNull(roles) || roles.isEmpty()) {
      return result;
    }
    final var role = roles.getFirst();
    final var jc = getJc(role);
    var _result = Tuple.of(result._1(), result._2());
    if (Objects.isNull(jc)) {
      _result = _result.update1(role);
    } else {
      _result = _result.update2(jc);
    }
    return getParaProperties(roles.subList(1, roles.size()), _result);
  }

  private static JcEnumeration getJc(String role) {
    if (role == null) {
      return null;
    }
    if (role.startsWith(JUSTIFICATION_STYLE_PREFIX)) {
      var justificationType = role.substring(JUSTIFICATION_STYLE_PREFIX.length());
      return switch (justificationType) {
        case "center" -> JcEnumeration.CENTER;
        case "right" -> JcEnumeration.RIGHT;
        case "justify" -> JcEnumeration.BOTH;
        default -> JcEnumeration.LEFT;
      };
    } else {
      return switch (role) {
        case "left" -> JcEnumeration.LEFT;
        case "center" -> JcEnumeration.CENTER;
        case "right" -> JcEnumeration.RIGHT;
        default -> null;
      };
    }
  }
}

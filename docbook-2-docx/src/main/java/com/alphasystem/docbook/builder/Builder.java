package com.alphasystem.docbook.builder;

import java.util.List;

public interface Builder<S> {

  S getSource();

  Builder<?> getParent();

  List<String> getRoles();

  List<Object> process();
}

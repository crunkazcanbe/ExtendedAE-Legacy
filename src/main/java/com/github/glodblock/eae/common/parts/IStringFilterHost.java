package com.github.glodblock.eae.common.parts;

/** A part with one or more text filters that its GUI edits (mod id list, ore-dict expressions...). */
public interface IStringFilterHost {

    String getFilter(int index);

    void setFilter(int index, String value);
}

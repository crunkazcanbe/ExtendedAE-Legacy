package com.github.glodblock.eae.common.me;

import appeng.api.storage.data.IAEItemStack;
import appeng.util.item.OreDictFilterMatcher;
import appeng.util.prioritylist.IPartitionList;
import appeng.util.prioritylist.OreDictPriorityList;

import java.util.Collections;

/**
 * 1.12 stand-in for ExtendedAE's tag filter: ore dictionary names play the part of item tags,
 * with AE2's own expression syntax (& | ^ ! () *). Whitelist AND NOT blacklist, like the original.
 */
public class TagPriorityList implements IPartitionList<IAEItemStack> {

    private final IPartitionList<IAEItemStack> white;
    private final IPartitionList<IAEItemStack> black;

    public TagPriorityList(String whitelist, String blacklist) {
        this.white = whitelist.trim().isEmpty() ? null : new OreDictPriorityList<>(OreDictFilterMatcher.parseExpression(whitelist));
        this.black = blacklist.trim().isEmpty() ? null : new OreDictPriorityList<>(OreDictFilterMatcher.parseExpression(blacklist));
    }

    @Override
    public boolean isListed(IAEItemStack input) {
        return this.white != null && this.white.isListed(input) && (this.black == null || !this.black.isListed(input));
    }

    @Override
    public boolean isEmpty() {
        return this.white == null || this.white.isEmpty();
    }

    @Override
    public Iterable<IAEItemStack> getItems() {
        return Collections.emptyList();
    }
}

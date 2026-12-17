package com.github.glodblock.eae.common.me;

import appeng.api.storage.data.IAEItemStack;
import appeng.util.prioritylist.IPartitionList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Matches stacks whose item comes from one of the listed mods (id or display name, any case). */
public class ModPriorityList implements IPartitionList<IAEItemStack> {

    private final Set<String> mods = new HashSet<>();

    public ModPriorityList(String exp) {
        for (String s : exp.split("[,;\\s]+")) {
            if (!s.isEmpty()) {
                this.mods.add(s.toLowerCase(Locale.ROOT));
            }
        }
    }

    @Override
    public boolean isListed(IAEItemStack input) {
        ResourceLocation id = input.getItem().getRegistryName();
        if (id == null) {
            return false;
        }
        String modid = id.getNamespace();
        if (this.mods.contains(modid)) {
            return true;
        }
        ModContainer mc = Loader.instance().getIndexedModList().get(modid);
        return mc != null && this.mods.contains(mc.getName().toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean isEmpty() {
        return this.mods.isEmpty();
    }

    @Override
    public Iterable<IAEItemStack> getItems() {
        return Collections.emptyList();
    }
}

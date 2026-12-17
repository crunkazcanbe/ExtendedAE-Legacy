package com.github.glodblock.eae.client.render;

import appeng.parts.automation.PlaneConnections;
import appeng.parts.automation.PlaneModel;
import com.github.glodblock.eae.EAETags;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Builds our plane part models with AE2's PlaneModel (AE2 only registers its own names). */
public class EAEPlaneModelLoader implements ICustomModelLoader {

    private static final Pattern NAME = Pattern.compile("models/part/(active_formation_plane|smart_annihilation_plane)(_on)?_([01]{4})");
    private static final ResourceLocation SIDES = new ResourceLocation("appliedenergistics2", "parts/plane_sides");
    private static final ResourceLocation BACK = new ResourceLocation("appliedenergistics2", "parts/transition_plane_back");

    @Override
    public boolean accepts(ResourceLocation rl) {
        return rl.getNamespace().equals(EAETags.MOD_ID) && NAME.matcher(rl.getPath()).matches();
    }

    @Override
    public IModel loadModel(ResourceLocation rl) {
        Matcher m = NAME.matcher(rl.getPath());
        m.matches();
        ResourceLocation front = new ResourceLocation(EAETags.MOD_ID, "part/" + m.group(1) + (m.group(2) != null ? "_on" : ""));
        return new PlaneModel(front, SIDES, BACK, PlaneConnections.PERMUTATIONS.get(Integer.parseInt(m.group(3), 2)));
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
    }
}

package com.github.glodblock.eae.common.parts;

import appeng.api.parts.IPartModel;
import appeng.parts.PartModel;
import appeng.parts.automation.PlaneConnections;
import appeng.parts.automation.PlaneModels;
import com.github.glodblock.eae.ExtendedAE;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/** Part models: our front-face base model + AE2's own status-light models. */
public final class EAEPartModels {

    /** Every model of ours; handed to AE2's part model registry in preInit. */
    public static final List<ResourceLocation> ALL = new ArrayList<>();

    public static final Set MOD_STORAGE_BUS = new Set("mod_storage_bus_base", "storage_bus");
    public static final Set PRECISE_STORAGE_BUS = new Set("precise_storage_bus_base", "storage_bus");
    public static final Set MOD_EXPORT_BUS = new Set("mod_export_bus_base", "export_bus");
    public static final Set TAG_EXPORT_BUS = new Set("tag_export_bus_base", "export_bus");
    public static final Set PRECISE_EXPORT_BUS = new Set("precise_export_bus_base", "export_bus");
    public static final Set ENTITY_SPEED_TICKER = new Set("entity_speed_ticker_base", "export_bus");
    public static final Set THRESHOLD_EXPORT_BUS = new Set("threshold_export_bus_base", "export_bus");

    public static final Planes ACTIVE_FORMATION_PLANE = new Planes("active_formation_plane");
    public static final Planes SMART_ANNIHILATION_PLANE = new Planes("smart_annihilation_plane");

    private static final ResourceLocation EMITTER_OFF = ours("threshold_level_emitter_base_off");
    private static final ResourceLocation EMITTER_ON = ours("threshold_level_emitter_base_on");

    private EAEPartModels() {
    }

    private static ResourceLocation ours(String name) {
        ResourceLocation rl = ExtendedAE.id("part/" + name);
        ALL.add(rl);
        return rl;
    }

    private static ResourceLocation ae2(String name) {
        return new ResourceLocation("appliedenergistics2", "part/" + name);
    }

    public static IPartModel thresholdEmitter(boolean on, boolean active, boolean powered) {
        String status = active && powered ? "has_channel" : powered ? "on" : "off";
        return new PartModel(on ? EMITTER_ON : EMITTER_OFF, ae2("level_emitter_status_" + status));
    }

    public static final class Set {
        private final IPartModel off;
        private final IPartModel on;
        private final IPartModel channel;

        Set(String base, String ae2Kind) {
            ResourceLocation b = ours(base);
            this.off = new PartModel(b, ae2(ae2Kind + "_off"));
            this.on = new PartModel(b, ae2(ae2Kind + "_on"));
            this.channel = new PartModel(b, ae2(ae2Kind + "_has_channel"));
        }

        public IPartModel get(boolean active, boolean powered) {
            return active && powered ? this.channel : powered ? this.on : this.off;
        }
    }

    /** Plane models per edge-connection permutation; the plane faces come from EAEPlaneModelLoader. */
    public static final class Planes {
        private final Map<PlaneConnections, IPartModel> off = new HashMap<>();
        private final Map<PlaneConnections, IPartModel> on = new HashMap<>();
        private final Map<PlaneConnections, IPartModel> channel = new HashMap<>();

        Planes(String name) {
            for (PlaneConnections c : PlaneConnections.PERMUTATIONS) {
                ResourceLocation a = ours(name + "_" + c.getFilenameSuffix());
                ResourceLocation b = ours(name + "_on_" + c.getFilenameSuffix());
                this.off.put(c, new PartModel(PlaneModels.MODEL_CHASSIS_OFF, a));
                this.on.put(c, new PartModel(PlaneModels.MODEL_CHASSIS_ON, a));
                this.channel.put(c, new PartModel(PlaneModels.MODEL_CHASSIS_HAS_CHANNEL, b));
            }
        }

        public IPartModel get(PlaneConnections c, boolean powered, boolean active) {
            return (powered && active ? this.channel : powered ? this.on : this.off).get(c);
        }
    }
}

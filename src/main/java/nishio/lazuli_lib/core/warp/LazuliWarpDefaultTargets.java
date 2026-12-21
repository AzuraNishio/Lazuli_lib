package nishio.lazuli_lib.core.warp;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;

public class LazuliWarpDefaultTargets {

    // All solid blocks, lava, fast-mode leaves, non-translucent falling blocks
    public static final Set<Identifier> WORLD_TERRAIN = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_solid"),
            Identifier.tryBuild("minecraft", "rendertype_cutout"),
            Identifier.tryBuild("minecraft", "rendertype_cutout_mipped"),
            Identifier.tryBuild("minecraft", "rendertype_translucent"),
            Identifier.tryBuild("minecraft", "rendertype_translucent_moving_block"),
            Identifier.tryBuild("minecraft", "rendertype_tripwire")
    ));

    // Entities, mobs, armor, block entities
    public static final Set<Identifier> ENTITIES = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_entity_solid"),
            Identifier.tryBuild("minecraft", "rendertype_entity_cutout"),
            Identifier.tryBuild("minecraft", "rendertype_entity_cutout_no_cull"),
            Identifier.tryBuild("minecraft", "rendertype_entity_cutout_no_cull_z_offset"),
            Identifier.tryBuild("minecraft", "rendertype_entity_translucent"),
            Identifier.tryBuild("minecraft", "rendertype_entity_translucent_cull"),
            Identifier.tryBuild("minecraft", "rendertype_entity_translucent_emissive"),
            Identifier.tryBuild("minecraft", "rendertype_entity_smooth_cutout"),
            Identifier.tryBuild("minecraft", "rendertype_entity_no_outline"),
            Identifier.tryBuild("minecraft", "rendertype_entity_shadow"),
            Identifier.tryBuild("minecraft", "rendertype_entity_alpha")
    ));

    // Items held, in world, in GUI
    public static final Set<Identifier> ITEMS = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_item_entity_translucent_cull"),
            Identifier.tryBuild("minecraft", "rendertype_entity_glint"),
            Identifier.tryBuild("minecraft", "rendertype_entity_glint_direct"),
            Identifier.tryBuild("minecraft", "rendertype_glint"),
            Identifier.tryBuild("minecraft", "rendertype_glint_direct"),
            Identifier.tryBuild("minecraft", "rendertype_glint_translucent"),
            Identifier.tryBuild("minecraft", "rendertype_armor_cutout_no_cull"),
            Identifier.tryBuild("minecraft", "rendertype_armor_entity_glint")
    ));

    // Sky, sun, moon, horizon
    public static final Set<Identifier> SKY = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "position"),
            Identifier.tryBuild("minecraft", "position_color"),
            Identifier.tryBuild("minecraft", "position_tex"),
            Identifier.tryBuild("minecraft", "position_tex_color"),
            Identifier.tryBuild("minecraft", "position_color_tex_lightmap")
    ));


    // Nether portal, end portal, end gateway
    public static final Set<Identifier> PORTALS = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_end_portal"),
            Identifier.tryBuild("minecraft", "rendertype_end_gateway"),
            Identifier.tryBuild("minecraft", "rendertype_portal")
    ));

    // Beacon beam
    public static final Set<Identifier> BEACON = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_beacon_beam")
    ));

    // Block outlines, hit-box debug
    public static final Set<Identifier> OUTLINES = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_lines"),
            Identifier.tryBuild("minecraft", "rendertype_crumbling"),
            Identifier.tryBuild("minecraft", "rendertype_outline")
    ));

    // Water overlay, spyglass vignette, etc.
    public static final Set<Identifier> OVERLAYS = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "rendertype_water_mask"),
            Identifier.tryBuild("minecraft", "rendertype_leash")
    ));

    // GUI / HUD elements
    public static final Set<Identifier> GUI = new HashSet<>(Set.of(
            Identifier.tryBuild("minecraft", "position_color_tex"),
            Identifier.tryBuild("minecraft", "rendertype_text"),
            Identifier.tryBuild("minecraft", "rendertype_text_background"),
            Identifier.tryBuild("minecraft", "rendertype_text_see_through"),
            Identifier.tryBuild("minecraft", "rendertype_gui"),
            Identifier.tryBuild("minecraft", "rendertype_gui_ghost_recipe_overlay"),
            Identifier.tryBuild("minecraft", "rendertype_gui_text_highlight")
    ));
}

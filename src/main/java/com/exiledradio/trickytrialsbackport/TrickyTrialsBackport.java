package com.exiledradio.trickytrialsbackport;

import com.exiledradio.backportcore.worldgen.BiomeWeights;
import com.exiledradio.trickytrialsbackport.network.NetworkHandler;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Tricky Trials Backport (working name): Minecraft 1.21 and every later 1.21 drop for 1.12.2.
 *
 * <h2>Layout</h2>
 * One package per stream of content (see {@code docs/PLAN.md}): each registers its own blocks, items,
 * entities and sounds from its own {@code @Mod.EventBusSubscriber} class, behind its own config
 * category's {@code enabled} switch. {@code common} holds what several streams share. This class only
 * calls each stream's lifecycle hooks, one line per stream.
 *
 * <h2>Behavior source</h2>
 * Current Java Edition as minecraft.wiki describes it; the 1.21.x client jars for assets and names.
 */
@Mod(
        modid = TrickyTrialsBackport.MOD_ID,
        name = TrickyTrialsBackport.MOD_NAME,
        version = TrickyTrialsBackport.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        // Newer releases, read by Forge's update check and Backport Core's settings screen.
        updateJSON = "https://raw.githubusercontent.com/ExiledRadio/BackportCore/main/updates/trickytrialsbackport.json",
        dependencies = "required-after:backportcore@[1.9.0,);before:quark"
)
public final class TrickyTrialsBackport {

    public static final String MOD_ID = "trickytrialsbackport";
    /** From gradle.properties' mod_name, the one place the (not yet final) display name is written. */
    public static final String MOD_NAME = "@MOD_NAME@";
    public static final String VERSION = "@VERSION@";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    /**
     * How often each of this mod's biomes generates: its lines in Backport Core's one {@code biomes.weights} list
     * (Core 1.6.0), set on Core's Biome Weights page. Core read this mod's own list, from before, across once.
     */
    public static final BiomeWeights BIOME_WEIGHTS = BiomeWeights.of(MOD_ID)
            .register("pale_garden", 1.0D, "trickytrialsbackport:pale_oak_sapling");

    @Mod.Instance(MOD_ID)
    public static TrickyTrialsBackport instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // This mod's spawn eggs in Miscellaneous where vanilla lists each mob's (Backport Core's creative
        // placement).
        com.exiledradio.backportcore.creative.CreativePlacement.placeSpawnEggs(MOD_ID);
        com.exiledradio.trickytrialsbackport.common.VanillaAdvancements.preInit();
        // Today's triggers pack advancements may use; Backport Core tests their conditions.
        com.exiledradio.backportcore.advancement.ModernTrigger.handles("minecraft:crafter_recipe_crafted", "minecraft:spear_mobs");
        com.exiledradio.trickytrialsbackport.common.VanillaIds.registerFixes();
        // The tweaks' sound events, made before the sound registry event (Forge loads event subscribers uninitialized).
        TrickyTrialsBackport.LOGGER.debug("Tweak sounds: {}", com.exiledradio.trickytrialsbackport.tweaks.Leads.SOUNDS.length);
        NetworkHandler.init();
        com.exiledradio.trickytrialsbackport.tweaks.VanillaSounds.preInit();
        com.exiledradio.trickytrialsbackport.common.WindBurst.FALL_AFTER_WIND_CHARGE.register();
        com.exiledradio.trickytrialsbackport.trial.ModernLoot.preInit();
        com.exiledradio.trickytrialsbackport.chambers.ChambersContent.preInit();
        com.exiledradio.trickytrialsbackport.palegarden.PaleGardenContent.preInit();
        // Boats are Backport Core's (boat/); ours saved before load as Core's.
        com.exiledradio.trickytrialsbackport.palegarden.boat.BoatContent.preInit();
        com.exiledradio.trickytrialsbackport.creaking.CreakingContent.preInit();
        com.exiledradio.trickytrialsbackport.resin.ResinContent.preInit();
        com.exiledradio.trickytrialsbackport.flora.FloraContent.preInit();
        com.exiledradio.trickytrialsbackport.tweaks.MoreTweaks.preInit();
        com.exiledradio.trickytrialsbackport.animals.AnimalsContent.preInit();
        com.exiledradio.trickytrialsbackport.ghast.GhastContent.preInit();
        com.exiledradio.trickytrialsbackport.shelf.ShelfContent.preInit();
        com.exiledradio.trickytrialsbackport.lookfeel.LookAndFeel.preInit();

        // Client-only setup lives in a class a dedicated server never loads. The call names no client
        // type, so this class verifies on a server - a guarded method here would not.
        if (event.getSide().isClient()) {
            com.exiledradio.trickytrialsbackport.client.ClientSetup.init();
            com.exiledradio.trickytrialsbackport.breeze.client.BreezeClient.init();
            com.exiledradio.trickytrialsbackport.bogged.client.BoggedClient.init();
            com.exiledradio.trickytrialsbackport.crafter.client.CrafterClient.init();
            com.exiledradio.trickytrialsbackport.trial.client.TrialFx.init();
            com.exiledradio.trickytrialsbackport.bundle.client.BundleClient.init();
            com.exiledradio.trickytrialsbackport.effects.client.EffectsClient.init();
            com.exiledradio.trickytrialsbackport.decor.client.DecorClient.init();
            com.exiledradio.trickytrialsbackport.palegarden.client.PaleGardenClient.init();
            com.exiledradio.trickytrialsbackport.creaking.client.CreakingClient.init();
            com.exiledradio.trickytrialsbackport.flora.client.FloraClient.init();
            com.exiledradio.trickytrialsbackport.animals.client.AnimalsClient.init();
            com.exiledradio.trickytrialsbackport.ghast.client.GhastClient.init();
            com.exiledradio.trickytrialsbackport.shelf.client.ShelfClient.init();
            com.exiledradio.trickytrialsbackport.tweaks.client.TweaksClient.init();
            com.exiledradio.trickytrialsbackport.locator.client.LocatorClient.init();
            com.exiledradio.trickytrialsbackport.coppergear.client.CopperGearClient.init();
            com.exiledradio.trickytrialsbackport.coppergolem.client.CopperGolemClient.init();
            com.exiledradio.trickytrialsbackport.spear.client.SpearClient.init();
            com.exiledradio.trickytrialsbackport.mace.client.MaceClient.init();
            com.exiledradio.trickytrialsbackport.resin.client.ResinClient.init();
            com.exiledradio.trickytrialsbackport.mounts.client.MountsClient.init();
            com.exiledradio.trickytrialsbackport.nautilus.client.NautilusClient.init();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        com.exiledradio.trickytrialsbackport.common.Guis.init();
        com.exiledradio.trickytrialsbackport.common.VanillaAdvancements.init();
        com.exiledradio.trickytrialsbackport.copper.CopperContent.init();
        com.exiledradio.trickytrialsbackport.effects.EffectsContent.init();
        com.exiledradio.trickytrialsbackport.chambers.ChambersContent.init();
        com.exiledradio.trickytrialsbackport.palegarden.PaleGardenContent.init();
        com.exiledradio.trickytrialsbackport.animals.AnimalsContent.init();
        com.exiledradio.trickytrialsbackport.lookfeel.LookAndFeel.init();
        com.exiledradio.trickytrialsbackport.tweaks.EnderPearlChunks.init();
        com.exiledradio.trickytrialsbackport.ghast.DriedGhastSources.init();
        com.exiledradio.trickytrialsbackport.tweaks.SmallChanges.init();
        com.exiledradio.trickytrialsbackport.tweaks.MoreTweaks.init();
        com.exiledradio.trickytrialsbackport.locator.LocatorBar.init();
        com.exiledradio.trickytrialsbackport.coppergolem.CopperGolemEvents.init();
        com.exiledradio.trickytrialsbackport.nautilus.NautilusContent.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        com.exiledradio.trickytrialsbackport.bogged.BoggedContent.postInit();
        com.exiledradio.trickytrialsbackport.decor.DecorContent.postInit();
        com.exiledradio.trickytrialsbackport.flora.FloraContent.postInit();
        com.exiledradio.trickytrialsbackport.tweaks.SpawnChunks.postInit();
        com.exiledradio.trickytrialsbackport.mounts.MountsContent.postInit();
        com.exiledradio.trickytrialsbackport.nautilus.NautilusContent.postInit();
        com.exiledradio.trickytrialsbackport.tweaks.Leads.postInit();
    }

    /** Other mods' own registries are filled by now (LittleMaidReengaged's mode triggers). */
    @Mod.EventHandler
    public void loadComplete(net.minecraftforge.fml.common.event.FMLLoadCompleteEvent event) {
        com.exiledradio.trickytrialsbackport.mace.LittleMaidMace.install();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
    }

    /** Reads a pack's trial files and chamber rules again and reports their problems (docs/TRIAL_CHAMBERS_MODPACKS.md). */
    @Mod.EventHandler
    public void serverAboutToStart(net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent event) {
        if (com.exiledradio.trickytrialsbackport.trial.TrialContent.enabled()) {
            com.exiledradio.trickytrialsbackport.trial.TrialDataCheck.run();
        }
    }

    /**
     * Starts the headless self-test when a test build asks for one ({@code -Pselftest=<stream>}).
     *
     * <p>Reached by name, so a release jar - which has no test classes - never links against them.
     */
    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        PatchCheck.runIfAsked();
        String selftest = System.getProperty(MOD_ID + ".selftest");
        if (selftest == null || selftest.isEmpty()) {
            return;
        }
        try {
            Class.forName("com.exiledradio.trickytrialsbackport.selftest.SelfTestRunner")
                    .getMethod("start", String.class).invoke(null, selftest);
        } catch (ReflectiveOperationException e) {
            LOGGER.error("SELFTEST DONE pass=0 fail=1: '{}' requested but the test classes are not in this build.", selftest, e);
            // A test run must always end, or it holds its port and its log files.
            net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
        }
    }
}

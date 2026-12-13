package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.common.Content;
import com.exiledradio.trickytrialsbackport.ModConfig;
import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.asm.DesertSoundsTransformer;
import com.exiledradio.trickytrialsbackport.bundle.BundleContent;
import com.exiledradio.trickytrialsbackport.bundle.BundleContents;
import com.exiledradio.trickytrialsbackport.bundle.BundleTooltipLines;
import com.exiledradio.trickytrialsbackport.common.Guis;
import com.exiledradio.trickytrialsbackport.coppergear.CopperGearContent;
import com.exiledradio.trickytrialsbackport.crafter.CrafterContent;
import com.exiledradio.trickytrialsbackport.crafter.client.GuiCrafter;
import com.exiledradio.trickytrialsbackport.creaking.EntityCreaking;
import com.exiledradio.trickytrialsbackport.creaking.client.ModelCreaking;
import com.exiledradio.trickytrialsbackport.ghast.EntityHappyGhast;
import com.exiledradio.trickytrialsbackport.flora.FloraHooks;
import com.exiledradio.trickytrialsbackport.flora.client.FloraClient;
import com.exiledradio.trickytrialsbackport.ghast.GhastContent;
import com.exiledradio.trickytrialsbackport.nautilus.EntityNautilus;
import com.exiledradio.trickytrialsbackport.nautilus.client.GuiNautilus;
import com.exiledradio.trickytrialsbackport.palegarden.PaleGardenContent;
import com.exiledradio.trickytrialsbackport.shelf.BlockShelf;
import com.exiledradio.trickytrialsbackport.shelf.ShelfContent;
import com.exiledradio.trickytrialsbackport.shelf.ShelfWood;
import com.exiledradio.trickytrialsbackport.shelf.TileEntityShelf;
import com.exiledradio.trickytrialsbackport.shelf.client.RenderShelf;
import com.exiledradio.trickytrialsbackport.spear.ItemSpear;
import com.exiledradio.trickytrialsbackport.spear.SpearContent;
import com.exiledradio.trickytrialsbackport.spear.SpearPoseMath;
import com.exiledradio.trickytrialsbackport.spear.SpearTier;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import com.exiledradio.trickytrialsbackport.locator.WaypointMessage;
import com.exiledradio.trickytrialsbackport.locator.Waypoints;
import com.exiledradio.trickytrialsbackport.locator.client.ClientWaypoints;
import com.exiledradio.trickytrialsbackport.locator.client.LocatorBarHud;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.ITooltipFlag;
import com.exiledradio.trickytrialsbackport.decor.PaintingItems;
import com.exiledradio.trickytrialsbackport.decor.PaintingNames;
import com.exiledradio.trickytrialsbackport.common.Owners;
import com.exiledradio.trickytrialsbackport.decor.client.PaintingNameplate;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import com.exiledradio.trickytrialsbackport.animals.FarmAnimals;
import com.exiledradio.trickytrialsbackport.animals.FarmVariant;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.MovementInput;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/**
 * {@link ClientSelfTest}'s scenes, each built on the integrated server in code and checked on the client's own copies
 * of the entities, models and screens, with photos and no input:
 * <ul>
 *   <li>the spear: its held model by perspective, 1.21.11's mob arm pose through patch P21 on the real client model,
 *       a player's plain pose until a charge and the charge's pose;</li>
 *   <li>steering: a harnessed happy ghast and a saddled nautilus (under water), each ridden by the client player with
 *       forward held as its own keys give it, moving on the client and taken by the server; the nautilus's
 *       inventory screen;</li>
 *   <li>the creaking: frozen while looked at, its walk animation (limbSwing) over a chase, frozen again mid-chase;</li>
 *   <li>a shelf's three items on the client and its renderer;</li>
 *   <li>the glowing creaking heart: its throbbing sprite, and the light the client relights itself when the heart
 *       wakes at dusk and sleeps at dawn;</li>
 *   <li>screens: the crafter, the bundle's tooltip, the Lunge book's name and this mod's settings screen.</li>
 * </ul>
 */
final class ClientScenes {

    private static final float EPS = 1.0E-3F;

    private final Minecraft mc;
    private final File shots;
    private final BiConsumer<Boolean, String> ok;
    private final List<Step> steps = new ArrayList<Step>();
    private int step;
    private int wait;
    private BlockPos base;

    /** One scene step: runs once, then the given number of ticks pass before the next. */
    private interface Step {
        int run() throws Exception;
    }

    ClientScenes(Minecraft mc, File shots, BiConsumer<Boolean, String> ok) {
        this.mc = mc;
        this.shots = shots;
        this.ok = ok;
        this.steps.add(this::platform);
        // -Pscenes=animals (runClient system property): only the farm animal photos.
        if ("animals".equals(System.getProperty("trickytrialsbackport.scenes"))) {
            farmAnimals();
            return;
        }
        // -Pscenes=mobs: the family's other animals and the vanilla ones Better Animal Models replaces, one photo each.
        if ("mobs".equals(System.getProperty("trickytrialsbackport.scenes"))) {
            otherMobs();
            return;
        }
        // -Pscenes=zombiehorses: natural zombie horses (adult and baby riders) beside a spawn-egg one.
        if ("zombiehorses".equals(System.getProperty("trickytrialsbackport.scenes"))) {
            zombieHorses();
            return;
        }
        // -Pscenes=camelhusk (with -PwithTrails=true): a camel husk with its riders, one saddled, and one the player rides.
        if ("camelhusk".equals(System.getProperty("trickytrialsbackport.scenes"))) {
            camelHusks();
            return;
        }
        // -Pscenes=chains: a trial chamber laid out here, its chains checked and photographed, and open-air chains.
        if ("chains".equals(System.getProperty("trickytrialsbackport.scenes"))) {
            chains();
            return;
        }
        copperTorch();
        heartGlow();
        fallingLeaves();
        spear();
        ghast();
        nautilus();
        creaking();
        shelf();
        paintings();
        screens();
        locatorHeads();
    }

    /** @return true when done */
    boolean tick() throws Exception {
        if (this.mc.isGamePaused() && this.mc.currentScreen == null) {
            return false;
        }
        if (this.wait > 0) {
            this.wait--;
            return false;
        }
        if (this.step >= this.steps.size()) {
            return true;
        }
        this.wait = this.steps.get(this.step++).run();
        return false;
    }

    private void ok(boolean condition, String what) {
        this.ok.accept(condition, what);
    }

    private void shot(String name) {
        ScreenShotHelper.saveScreenshot(this.shots, name, this.mc.displayWidth, this.mc.displayHeight, this.mc.getFramebuffer());
        File f = new File(new File(this.shots, "screenshots"), name);
        ok(f.isFile() && f.length() > 1000, "saved " + name);
    }

    // ---- the server side ---------------------------------------------------------------------------------------

    private IntegratedServer server() {
        return this.mc.getIntegratedServer();
    }

    private WorldServer serverWorld() {
        return server().getWorld(0);
    }

    private EntityPlayerMP serverPlayer() {
        return server().getPlayerList().getPlayerByUUID(this.mc.player.getUniqueID());
    }

    /** Runs on the server thread and waits for it. */
    private <T> T onServer(Callable<T> task) throws Exception {
        return server().callFromMainThread(task).get(30, TimeUnit.SECONDS);
    }

    private Entity serverEntity(int id) {
        return serverWorld().getEntityByID(id);
    }

    private int look(BlockPos feet, float yaw, float pitch) throws Exception {
        onServer(() -> {
            EntityPlayerMP p = serverPlayer();
            p.dismountRidingEntity();
            p.connection.setPlayerLocation(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D, yaw, pitch);
            return null;
        });
        return 15;
    }

    private void kill(int id) throws Exception {
        onServer(() -> {
            Entity e = serverEntity(id);
            if (e != null) {
                e.setDead();
            }
            return null;
        });
    }

    private int platform() throws Exception {
        this.mc.gameSettings.thirdPersonView = 0;
        this.mc.gameSettings.pauseOnLostFocus = false;
        onServer(() -> {
            WorldServer w = serverWorld();
            BlockPos spawn = w.getSpawnPoint();
            this.base = new BlockPos(spawn.getX(), w.getHeight(spawn).getY(), spawn.getZ());
            w.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
            w.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
            w.getGameRules().setOrCreateGameRule("doWeatherCycle", "false");
            w.setWorldTime(6000L);
            w.getWorldInfo().setRaining(false);
            w.getWorldInfo().setThundering(false);
            server().setDifficultyForAllWorlds(EnumDifficulty.NORMAL);
            serverPlayer().capabilities.isFlying = false;
            serverPlayer().sendPlayerAbilities();
            return null;
        });
        ok(this.base.getY() > 0, "the superflat ground is at y " + this.base.getY());
        look(this.base, 0.0F, 10.0F);
        return 60;
    }

    // ---- riding: forward held, as a player's own keys give it ----------------------------------------------------

    static final class Forward extends MovementInput {
        @Override
        public void updatePlayerMoveState() {
            this.moveStrafe = 0.0F;
            this.moveForward = 1.0F;
            this.forwardKeyDown = true;
            this.backKeyDown = false;
            this.leftKeyDown = false;
            this.rightKeyDown = false;
            this.jump = false;
            this.sneak = false;
        }
    }

    private MovementInput keys;
    private Entity mount;
    private double startX;
    private double startZ;
    private double serverStartZ;

    private void steer(String name, int id) throws Exception {
        this.mount = this.mc.world.getEntityByID(id);
        ok(this.mount != null && this.mc.player.getRidingEntity() == this.mount, name + ": the client player rides it (" + this.mc.player.getRidingEntity() + ")");
        if (this.mount != null) {
            ok(this.mount.getControllingPassenger() == this.mc.player, name + ": the rider steers (" + this.mount.getControllingPassenger() + ")");
            ok(this.mount.canPassengerSteer(), name + ": the rider's client moves it");
            this.startX = this.mount.posX;
            this.startZ = this.mount.posZ;
        }
        this.serverStartZ = onServer(() -> serverEntity(id).posZ);
        this.mc.player.rotationYaw = 0.0F;
        this.mc.player.rotationPitch = 0.0F;
        this.keys = this.mc.player.movementInput;
        this.mc.player.movementInput = new Forward();
        this.mc.gameSettings.thirdPersonView = 1;
    }

    private void steered(String name, int id, double minDistance) throws Exception {
        this.mc.player.movementInput = this.keys;
        this.mc.gameSettings.thirdPersonView = 0;
        if (this.mount == null) {
            return;
        }
        double moved = this.mount.posZ - this.startZ;
        double serverMoved = onServer(() -> {
            Entity e = serverEntity(id);
            return e == null ? Double.NaN : e.posZ;
        }) - this.serverStartZ;
        ok(moved >= minDistance, name + ": forward moves it on the client: " + String.format("%.2f", moved) + " blocks in 2 s");
        ok(serverMoved >= minDistance, name + ": and the server takes the move: " + String.format("%.2f", serverMoved));
        double side = Math.abs(this.mount.posX - this.startX);
        ok(side < 0.5D + 0.1D * Math.abs(moved), name + ": it went the rider's way: " + String.format("%.2f", side) + " sideways");
    }

    // ---- the spear ---------------------------------------------------------------------------------------------

    private int zombie;
    private float idleArm;

    private ModelBase model(Entity e) {
        Render<Entity> r = this.mc.getRenderManager().getEntityRenderObject(e);
        return r instanceof RenderLivingBase ? ((RenderLivingBase<?>) r).getMainModel() : null;
    }

    /**
     * The 1.21.5 farm animal variants, temperate, warm and cold side by side for each of pig, cow and chicken, with
     * whatever renderer is installed (Better Animal Models' too). Each is checked on the client: its variant arrived
     * and its renderer draws it with a model.
     */
    private void farmAnimals() {
        final String[] kinds = {"pig", "cow", "chicken"};
        final FarmVariant[] order = {FarmVariant.TEMPERATE, FarmVariant.WARM, FarmVariant.COLD};
        for (int k = 0; k < kinds.length; k++) {
            final int kind = k;
            final int[][] ids = new int[1][];
            this.steps.add(() -> {
                BlockPos origin = this.base.add(60 + kind * 20, 0, 0);
                ids[0] = onServer(() -> {
                    WorldServer w = serverWorld();
                    int[] out = new int[order.length];
                    for (int i = 0; i < order.length; i++) {
                        EntityLiving e = kind == 0 ? new EntityPig(w) : kind == 1 ? new EntityCow(w) : new EntityChicken(w);
                        e.setLocationAndAngles(origin.getX() + 0.5D + (i - 1) * 2.5D, origin.getY(), origin.getZ() + 6.0D,
                                90.0F, 0.0F);
                        e.rotationYawHead = 90.0F;
                        e.renderYawOffset = 90.0F;
                        e.setNoAI(true);
                        FarmAnimals.setVariant(e, order[i]);
                        w.spawnEntity(e);
                        out[i] = e.getEntityId();
                    }
                    return out;
                });
                look(origin.add(0, 1, 0), 0.0F, 20.0F);
                return 60;
            });
            this.steps.add(() -> {
                for (int i = 0; i < order.length; i++) {
                    Entity e = this.mc.world.getEntityByID(ids[0][i]);
                    ok(e != null && FarmAnimals.variant(e) == order[i], kinds[kind] + " " + order[i].name + ": the client has its variant");
                    Render<Entity> r = e == null ? null : this.mc.getRenderManager().getEntityRenderObject(e);
                    TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST {} {} renderer {} model {}", kinds[kind], order[i].name,
                            r == null ? null : r.getClass().getName(), e == null ? null : model(e));
                    ok(r != null, kinds[kind] + " " + order[i].name + ": has a renderer");
                }
                shot("animals_" + kinds[kind] + ".png");
                return 5;
            });
        }
    }

    /**
     * The family's fox, cat, dolphin and bee (when their mods are installed) and vanilla's ocelot and squid, each alone
     * in a photo with its renderer logged, to check they draw beside a model replacer.
     */
    private void otherMobs() {
        final String[] names = {"villagerbackport:fox", "villagerbackport:cat", "minecraft:ocelot", "updateaquaticbackport:dolphin",
            "buzzybeesbackport:bee", "minecraft:squid"};
        for (int n = 0; n < names.length; n++) {
            final String name = names[n];
            final int slot = n;
            final int[] id = new int[1];
            this.steps.add(() -> {
                BlockPos origin = this.base.add(60 + slot * 12, 0, 0);
                id[0] = onServer(() -> {
                    WorldServer w = serverWorld();
                    Entity e = net.minecraft.entity.EntityList.createEntityByIDFromName(new ResourceLocation(name), w);
                    if (!(e instanceof EntityLiving)) {
                        return -1;
                    }
                    e.setLocationAndAngles(origin.getX() + 0.5D, origin.getY() + 0.2D, origin.getZ() + 3.5D, 90.0F, 0.0F);
                    ((EntityLiving) e).rotationYawHead = 90.0F;
                    ((EntityLiving) e).renderYawOffset = 90.0F;
                    ((EntityLiving) e).setNoAI(true);
                    e.setNoGravity(true);
                    w.spawnEntity(e);
                    return e.getEntityId();
                });
                look(origin, 0.0F, 15.0F);
                return 60;
            });
            this.steps.add(() -> {
                if (id[0] < 0) {
                    TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST mob {} not installed", name);
                    return 1;
                }
                Entity e = this.mc.world.getEntityByID(id[0]);
                Render<Entity> r = e == null ? null : this.mc.getRenderManager().getEntityRenderObject(e);
                TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST mob {} renderer {} model {}", name,
                        r == null ? null : r.getClass().getName(), e == null ? null : model(e));
                ok(e != null && r != null, name + ": on the client with a renderer");
                shot("mob_" + name.replace(':', '_') + ".png");
                return 5;
            });
        }
    }

    /**
     * Left to right: a natural zombie horse with its adult rider, one whose rider rolled a baby (re-rolled until one
     * did), and a spawn-egg zombie horse, alone and adult. At dusk, so none burns.
     */
    private void zombieHorses() {
        final int[] ids = new int[5];
        this.steps.add(() -> {
            BlockPos origin = this.base.add(40, 0, 0);
            onServer(() -> {
                WorldServer w = serverWorld();
                w.setWorldTime(13600L);
                double[] xs = {-2.6D, 0.0D, 2.6D};
                for (int i = 0; i < 3; i++) {
                    double x = origin.getX() + 0.5D + xs[i];
                    double z = origin.getZ() + 6.5D;
                    net.minecraft.entity.passive.EntityZombieHorse h;
                    if (i < 2) {
                        h = new net.minecraft.entity.passive.EntityZombieHorse(w);
                        h.setLocationAndAngles(x, origin.getY(), z, 90.0F, 0.0F);
                        com.exiledradio.trickytrialsbackport.mounts.MountsTestAccess.markChecked(h);
                        net.minecraftforge.event.entity.living.LivingSpawnEvent.SpecialSpawn special =
                                new net.minecraftforge.event.entity.living.LivingSpawnEvent.SpecialSpawn(h, w, (float) x, origin.getY(), (float) z, null);
                        if (!MinecraftForge.EVENT_BUS.post(special)) {
                            h.onInitialSpawn(w.getDifficultyForLocation(origin), null);
                        }
                        h.getEntityData().removeTag(com.exiledradio.trickytrialsbackport.mounts.MountsTestAccess.RIDER);
                        w.spawnEntity(h);
                        EntityZombie rider = com.exiledradio.trickytrialsbackport.mounts.MountsTestAccess.spawnRider(h);
                        for (int tries = 0; tries < 400 && rider.isChild() != (i == 1); tries++) {
                            rider.dismountRidingEntity();
                            rider.setDead();
                            rider = com.exiledradio.trickytrialsbackport.mounts.MountsTestAccess.spawnRider(h);
                        }
                        rider.setNoAI(true);
                        rider.rotationYawHead = 90.0F;
                        rider.renderYawOffset = 90.0F;
                        ids[3 + i] = rider.getEntityId();
                    } else {
                        Entity e = net.minecraft.item.ItemMonsterPlacer.spawnCreature(w, new ResourceLocation("zombie_horse"), x, origin.getY(), z);
                        h = (net.minecraft.entity.passive.EntityZombieHorse) e;
                    }
                    h.setLocationAndAngles(x, origin.getY(), z, 90.0F, 0.0F);
                    h.rotationYawHead = 90.0F;
                    h.renderYawOffset = 90.0F;
                    h.setNoAI(true);
                    ids[i] = h.getEntityId();
                }
                return null;
            });
            look(origin.add(0, 0, 0), 0.0F, 12.0F);
            return 80;
        });
        this.steps.add(() -> {
            Entity a = this.mc.world.getEntityByID(ids[0]);
            Entity b = this.mc.world.getEntityByID(ids[1]);
            Entity c = this.mc.world.getEntityByID(ids[2]);
            Entity ra = this.mc.world.getEntityByID(ids[3]);
            Entity rb = this.mc.world.getEntityByID(ids[4]);
            ok(a != null && ra != null && ra.getRidingEntity() == a && !((EntityZombie) ra).isChild(), "zombie horses: an adult rider on the first");
            ok(b != null && rb != null && rb.getRidingEntity() == b && ((EntityZombie) rb).isChild(), "zombie horses: a baby rider on the second");
            ok(c != null && !c.isBeingRidden(), "zombie horses: the spawn-egg one comes alone");
            for (Entity h : new Entity[] {a, b, c}) {
                ok(h instanceof net.minecraft.entity.passive.AbstractHorse && !((net.minecraft.entity.passive.AbstractHorse) h).isChild(),
                        "zombie horses: adult horse " + (h == null ? null : h.getEntityId()));
            }
            shot("zombie_horses.png");
            return 5;
        });
    }

    /** The natural group from the side and from the front, a saddled one alone, then the player riding the saddled one. */
    private void camelHusks() {
        final int[] ids = new int[3];
        final BlockPos[] at = new BlockPos[1];
        this.steps.add(() -> {
            BlockPos origin = at[0] = this.base.add(40, 0, 0);
            onServer(() -> {
                WorldServer w = serverWorld();
                w.setWorldTime(12600L);
                net.minecraft.entity.monster.EntityHusk husk = new net.minecraft.entity.monster.EntityHusk(w);
                husk.setLocationAndAngles(origin.getX() - 1.5D, origin.getY(), origin.getZ() + 6.5D, 90.0F, 0.0F);
                w.spawnEntity(husk);
                EntityLiving camel = com.exiledradio.trickytrialsbackport.mounts.CamelHuskTestAccess.mount(husk);
                freeze(camel, 90.0F);
                for (Entity rider : camel.getPassengers()) {
                    freeze((EntityLiving) rider, 90.0F);
                }
                ids[0] = camel.getEntityId();
                ids[1] = husk.getEntityId();
                Entity e = net.minecraft.item.ItemMonsterPlacer.spawnCreature(w, Content.id("camel_husk"), origin.getX() + 3.5D, origin.getY(),
                        origin.getZ() + 6.5D);
                e.replaceItemInInventory(400, new ItemStack(net.minecraft.init.Items.SADDLE));
                freeze((EntityLiving) e, 150.0F);
                ids[2] = e.getEntityId();
                return null;
            });
            look(origin, 0.0F, 5.0F);
            return 80;
        });
        this.steps.add(() -> {
            Entity camel = this.mc.world.getEntityByID(ids[0]);
            Entity husk = this.mc.world.getEntityByID(ids[1]);
            Entity saddled = this.mc.world.getEntityByID(ids[2]);
            ok(camel != null && camel.getPassengers().size() == 2, "camel husk: two riders on the client");
            ok(husk != null && husk.getRidingEntity() == camel && camel.getControllingPassenger() == husk, "camel husk: the husk in front");
            ok(husk instanceof EntityLiving && ((EntityLiving) husk).getHeldItemMainhand().getItem() instanceof ItemSpear, "camel husk: its spear");
            ok(saddled instanceof net.minecraft.entity.passive.AbstractHorse
                    && ((net.minecraft.entity.passive.AbstractHorse) saddled).isHorseSaddled(), "camel husk: saddled on the client");
            ok(model(camel) != null && model(camel).getClass().getSimpleName().equals("ModelCamel"), "camel husk: drawn with the camel's model");
            ok("Camel Husk".equals(camel.getName()), "camel husk: named " + camel.getName());
            shot("camel_husk_side.png");
            look(at[0].add(-8, 0, 3), -70.0F, 5.0F);
            return 20;
        });
        this.steps.add(() -> {
            shot("camel_husk_front.png");
            onServer(() -> {
                EntityLiving saddled = (EntityLiving) serverEntity(ids[2]);
                saddled.setNoAI(false);
                saddled.setLocationAndAngles(saddled.posX, saddled.posY, saddled.posZ, 0.0F, 0.0F);
                serverPlayer().startRiding(saddled, true);
                return null;
            });
            return 20;
        });
        this.steps.add(() -> {
            steer("camel husk", ids[2]);
            return 40;
        });
        this.steps.add(() -> {
            shot("camel_husk_ridden.png");
            steered("camel husk", ids[2], 1.5D);
            return 5;
        });
    }

    private static void freeze(EntityLiving mob, float yaw) {
        mob.setNoAI(true);
        mob.setLocationAndAngles(mob.posX, mob.posY, mob.posZ, yaw, 0.0F);
        mob.rotationYawHead = yaw;
        mob.renderYawOffset = yaw;
    }

    private void spear() {
        this.steps.add(() -> {
            BlockPos at = this.base.add(0, 0, 3);
            this.zombie = onServer(() -> {
                WorldServer w = serverWorld();
                EntityZombie z = new EntityZombie(w);
                z.setLocationAndAngles(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, 180.0F, 0.0F);
                z.setNoAI(true);
                z.setChild(false);
                z.setLeftHanded(false);
                z.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(SpearContent.spear(SpearTier.IRON)));
                w.spawnEntity(z);
                serverPlayer().setHeldItem(EnumHand.MAIN_HAND, new ItemStack(SpearContent.spear(SpearTier.IRON)));
                return z.getEntityId();
            });
            look(this.base, 0.0F, 10.0F);
            return 30;
        });
        this.steps.add(() -> {
            ItemStack held = this.mc.player.getHeldItemMainhand();
            ok(held.getItem() instanceof ItemSpear, "spear: the client player holds an iron spear: " + held);
            IBakedModel item = this.mc.getRenderItem().getItemModelWithOverrides(held, this.mc.world, this.mc.player);
            IBakedModel gui = item.handlePerspective(ItemCameraTransforms.TransformType.GUI).getLeft();
            IBakedModel hand = item.handlePerspective(ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND).getLeft();
            IBakedModel third = item.handlePerspective(ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND).getLeft();
            IBakedModel ground = item.handlePerspective(ItemCameraTransforms.TransformType.GROUND).getLeft();
            ok(gui != hand, "spear: the GUI shows the flat icon, the hand the long model (" + gui.getClass().getSimpleName() + ", "
                    + hand.getClass().getSimpleName() + ")");
            ok(hand.getClass() == third.getClass() && ground.getClass() != hand.getClass(), "spear: third person holds the long model too ("
                    + third.getClass().getSimpleName() + "); the ground shows the icon (" + ground.getClass().getSimpleName() + ")");
            ok(!gui.getQuads(null, null, 0L).isEmpty() && !hand.getQuads(null, null, 0L).isEmpty(), "spear: both models have quads");
            ok(hand.getParticleTexture() != this.mc.getTextureMapBlocks().getMissingSprite(), "spear: the held model's texture is found: "
                    + hand.getParticleTexture().getIconName());

            // 1.21.11's mob pose through P21, on the client's own zombie and its real (patched) model.
            Entity z = this.mc.world.getEntityByID(this.zombie);
            ok(z instanceof EntityZombie && ((EntityZombie) z).getHeldItemMainhand().getItem() instanceof ItemSpear,
                    "spear: the client's zombie holds it");
            ModelBase m = z == null ? null : model(z);
            ok(m instanceof ModelBiped, "spear: the zombie's model is a biped: " + m);
            if (m instanceof ModelBiped) {
                ModelBiped b = (ModelBiped) m;
                b.swingProgress = 0.0F;
                b.setRotationAngles(0.0F, 0.0F, z.ticksExisted, 0.0F, 0.0F, 0.0625F, z);
                float want = SpearPoseMath.handUse(0.0F, 0.0F, 0.0F, true, SpearTier.IRON, 0.0F, false)[0];
                ok(Math.abs(b.bipedRightArm.rotateAngleX - want) < EPS, "spear: an idle zombie holds the spear upright, arm at "
                        + b.bipedRightArm.rotateAngleX + " (1.21.11: " + want + ")");
                ok(Math.abs(b.bipedLeftArm.rotateAngleX - want) < EPS, "spear: and its other arm takes the pose too: " + b.bipedLeftArm.rotateAngleX);
                ok(Math.abs(b.bipedRightArm.rotateAngleX + (float) Math.PI / 2.0F) > 0.5F, "spear: not 1.12.2's zombie arms out");
            }
            ModelBase pm = model(this.mc.player);
            if (pm instanceof ModelBiped) {
                ModelBiped b = (ModelBiped) pm;
                b.swingProgress = 0.0F;
                b.setRotationAngles(0.0F, 0.0F, this.mc.player.ticksExisted, 0.0F, 0.0F, 0.0625F, this.mc.player);
                this.idleArm = b.bipedRightArm.rotateAngleX;
                float want = SpearPoseMath.handUse(b.bipedHead.rotateAngleX, b.bipedHead.rotateAngleY, 0.0F, true, SpearTier.IRON, 0.0F, false)[0];
                ok(Math.abs(this.idleArm - want) < EPS, "spear: an idle player holds it upright in the spear pose too: " + this.idleArm
                        + " (1.21.11: " + want + ")");
                ok(com.exiledradio.trickytrialsbackport.asm.SpearTransformer.heldItem,
                        "spear: P21 patched LayerHeldItem (the held spear lowers in third person while charging)");
            } else {
                ok(false, "spear: the player's model is a biped: " + pm);
            }
            return 1;
        });
        this.steps.add(() -> {
            shot("spear-first-person.png");
            this.mc.gameSettings.thirdPersonView = 2;
            return 10;
        });
        this.steps.add(() -> {
            shot("spear-third-person.png");
            this.mc.gameSettings.thirdPersonView = 0;
            // A charge, as the use key starts it (the server is told too). 1.12.2 ends a use once the use key is up,
            // so the game's own key binding is held down meanwhile (its state only: no key is pressed).
            KeyBinding.setKeyBindState(this.mc.gameSettings.keyBindUseItem.getKeyCode(), true);
            this.mc.playerController.processRightClick(this.mc.player, this.mc.world, EnumHand.MAIN_HAND);
            return 12;
        });
        this.steps.add(() -> {
            ok(this.mc.player.isHandActive() && this.mc.player.getActiveItemStack().getItem() instanceof ItemSpear,
                    "spear: the use key charges it");
            ModelBase pm = model(this.mc.player);
            if (pm instanceof ModelBiped) {
                ModelBiped b = (ModelBiped) pm;
                b.swingProgress = 0.0F;
                b.setRotationAngles(0.0F, 0.0F, this.mc.player.ticksExisted, 0.0F, 0.0F, 0.0625F, this.mc.player);
                float want = SpearPoseMath.handUse(b.bipedHead.rotateAngleX, b.bipedHead.rotateAngleY, 0.0F, true, SpearTier.IRON,
                        this.mc.player.getItemInUseMaxCount(), false)[0];
                ok(Math.abs(b.bipedRightArm.rotateAngleX - want) < EPS, "spear: charging, the player's arm takes 1.21.11's spear pose: "
                        + b.bipedRightArm.rotateAngleX + " (" + want + ")");
                ok(Math.abs(b.bipedRightArm.rotateAngleX - this.idleArm) > 0.2F, "spear: unlike the idle pose");
            }
            shot("spear-charging.png");
            this.mc.gameSettings.thirdPersonView = 2;
            return 5;
        });
        this.steps.add(() -> {
            shot("spear-charging-third-person.png");
            this.mc.gameSettings.thirdPersonView = 0;
            KeyBinding.setKeyBindState(this.mc.gameSettings.keyBindUseItem.getKeyCode(), false);
            this.mc.playerController.onStoppedUsingItem(this.mc.player);
            kill(this.zombie);
            onServer(() -> {
                serverPlayer().setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
                return null;
            });
            return 10;
        });
    }

    // ---- the happy ghast ---------------------------------------------------------------------------------------

    private int ghastId;

    private void ghast() {
        this.steps.add(() -> {
            BlockPos at = this.base.add(-30, 3, 0);
            this.ghastId = onServer(() -> {
                WorldServer w = serverWorld();
                EntityHappyGhast g = new EntityHappyGhast(w);
                g.setLocationAndAngles(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, 0.0F, 0.0F);
                w.spawnEntity(g);
                g.setHarness(new ItemStack(GhastContent.HARNESSES.get("red")));
                EntityPlayerMP p = serverPlayer();
                p.connection.setPlayerLocation(at.getX() + 0.5D, at.getY() + 5.0D, at.getZ() + 0.5D, 0.0F, 0.0F);
                p.startRiding(g, true);
                return g.getEntityId();
            });
            return 40;
        });
        this.steps.add(() -> {
            Entity g = this.mc.world.getEntityByID(this.ghastId);
            ok(g instanceof EntityHappyGhast && ((EntityHappyGhast) g).isWearingHarness(), "happy ghast: the client sees the harness");
            steer("happy ghast", this.ghastId);
            return 40;
        });
        this.steps.add(() -> {
            shot("happy-ghast-ride.png");
            steered("happy ghast", this.ghastId, 1.0D);
            look(this.base, 0.0F, 10.0F);
            kill(this.ghastId);
            return 10;
        });
    }

    // ---- the nautilus ------------------------------------------------------------------------------------------

    private int nautilusId;

    private void nautilus() {
        this.steps.add(() -> {
            BlockPos pool = this.base.add(40, 0, 0);
            this.nautilusId = onServer(() -> {
                WorldServer w = serverWorld();
                for (int x = -5; x <= 5; x++) {
                    for (int z = -5; z <= 25; z++) {
                        for (int y = 0; y <= 6; y++) {
                            boolean wall = x == -5 || x == 5 || z == -5 || z == 25;
                            w.setBlockState(pool.add(x, y, z), (wall ? Blocks.GLASS : y == 6 ? Blocks.AIR : Blocks.WATER).getDefaultState(), 2);
                        }
                    }
                }
                EntityNautilus n = new EntityNautilus(w);
                n.setLocationAndAngles(pool.getX() + 0.5D, pool.getY() + 2.0D, pool.getZ() + 0.5D, 0.0F, 0.0F);
                w.spawnEntity(n);
                EntityPlayerMP p = serverPlayer();
                n.setTamedBy(p);
                n.setSaddle(new ItemStack(Items.SADDLE));
                p.connection.setPlayerLocation(pool.getX() + 0.5D, pool.getY() + 2.0D, pool.getZ() + 0.5D, 0.0F, 0.0F);
                p.startRiding(n, true);
                return n.getEntityId();
            });
            return 40;
        });
        this.steps.add(() -> {
            Entity n = this.mc.world.getEntityByID(this.nautilusId);
            ok(n instanceof EntityNautilus && ((EntityNautilus) n).isSaddled() && n.isInWater(), "nautilus: saddled, in the water, on the client");
            steer("nautilus", this.nautilusId);
            return 40;
        });
        this.steps.add(() -> {
            shot("nautilus-ride.png");
            steered("nautilus", this.nautilusId, 1.5D);
            onServer(() -> {
                Entity n = serverEntity(this.nautilusId);
                if (n instanceof EntityNautilus) {
                    ((EntityNautilus) n).openInventory(serverPlayer());
                }
                return null;
            });
            return 15;
        });
        this.steps.add(() -> {
            ok(this.mc.currentScreen instanceof GuiNautilus, "nautilus: its inventory screen opens: " + this.mc.currentScreen);
            shot("nautilus-inventory.png");
            onServer(() -> {
                serverPlayer().closeScreen();
                return null;
            });
            look(this.base, 0.0F, 10.0F);
            kill(this.nautilusId);
            return 10;
        });
    }

    // ---- the creaking ------------------------------------------------------------------------------------------

    private int creakingId;
    private EntityCreaking creaking;
    private ModelRenderer leg;
    private float restLeg;
    private double z0;
    private float maxAmount;
    private float maxLegTurn;
    private boolean movedSometime;

    private float legAngle() {
        ModelCreaking m = (ModelCreaking) model(this.creaking);
        EntityCreaking c = this.creaking;
        m.setRotationAngles(c.limbSwing, c.limbSwingAmount, c.ticksExisted, 0.0F, 0.0F, 0.0625F, c);
        return this.leg.rotateAngleX;
    }

    private void creaking() {
        BlockPos[] at = new BlockPos[1];
        this.steps.add(() -> {
            at[0] = this.base.add(-60, 0, 0);
            this.creakingId = onServer(() -> {
                WorldServer w = serverWorld();
                EntityPlayerMP p = serverPlayer();
                p.setGameType(GameType.SURVIVAL);
                p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 2400, 4, false, false));
                EntityCreaking c = new EntityCreaking(w);
                c.setLocationAndAngles(at[0].getX() + 0.5D, at[0].getY(), at[0].getZ() + 10.5D, 180.0F, 0.0F);
                w.spawnEntity(c);
                return c.getEntityId();
            });
            // Looking at it: it wakes and freezes.
            look(at[0], 0.0F, 0.0F);
            return 40;
        });
        this.steps.add(() -> {
            Entity e = this.mc.world.getEntityByID(this.creakingId);
            ok(e instanceof EntityCreaking, "creaking: on the client: " + e);
            if (!(e instanceof EntityCreaking)) {
                return 1;
            }
            this.creaking = (EntityCreaking) e;
            ModelBase m = model(this.creaking);
            ok(m instanceof ModelCreaking, "creaking: drawn with its 1.21.11 model: " + m);
            Field f = ModelCreaking.class.getDeclaredField("leftLeg");
            f.setAccessible(true);
            this.leg = (ModelRenderer) f.get(m);
            ok(!this.creaking.canMove(), "creaking: frozen while looked at (client)");
            ok(onServer(() -> ((EntityCreaking) serverEntity(this.creakingId)).isActive()), "creaking: awake on the server");
            this.z0 = this.creaking.posZ;
            return 20;
        });
        this.steps.add(() -> {
            if (this.creaking == null) {
                return 1;
            }
            ok(Math.abs(this.creaking.posZ - this.z0) < 0.05D, "creaking: frozen, it stays: " + (this.creaking.posZ - this.z0));
            ok(this.creaking.limbSwingAmount < 0.05F, "creaking: frozen, its legs rest: limbSwingAmount " + this.creaking.limbSwingAmount);
            this.restLeg = legAngle();
            shot("creaking-frozen.png");
            // Turning away: it chases.
            look(at[0], 180.0F, 0.0F);
            this.mc.gameSettings.thirdPersonView = 2;
            this.z0 = this.creaking.posZ;
            this.maxAmount = 0.0F;
            this.maxLegTurn = 0.0F;
            this.movedSometime = false;
            return 1;
        });
        for (int i = 0; i < 30; i++) {
            this.steps.add(() -> {
                if (this.creaking != null) {
                    this.movedSometime |= this.creaking.canMove();
                    this.maxAmount = Math.max(this.maxAmount, this.creaking.limbSwingAmount);
                    this.maxLegTurn = Math.max(this.maxLegTurn, Math.abs(legAngle() - this.restLeg));
                }
                return 0;
            });
        }
        this.steps.add(() -> {
            if (this.creaking == null) {
                return 1;
            }
            shot("creaking-chase.png");
            ok(this.movedSometime, "creaking: free to move once no one looks");
            ok(this.z0 - this.creaking.posZ > 1.5D, "creaking: it chased: " + String.format("%.2f", this.z0 - this.creaking.posZ) + " blocks");
            ok(this.maxAmount > 0.5F, "creaking: its walk swings its limbs on the client: limbSwingAmount up to " + this.maxAmount);
            ok(this.maxLegTurn > 0.1F, "creaking: the walk animation moves its legs: up to " + this.maxLegTurn + " rad");
            // Looking back: it freezes mid-chase.
            this.mc.gameSettings.thirdPersonView = 0;
            BlockPos here = new BlockPos(this.mc.player);
            look(here, 0.0F, 0.0F);
            return 25;
        });
        this.steps.add(() -> {
            if (this.creaking != null) {
                this.z0 = this.creaking.posZ;
            }
            return 10;
        });
        this.steps.add(() -> {
            if (this.creaking != null) {
                ok(!this.creaking.canMove(), "creaking: looked at again, it freezes");
                ok(Math.abs(this.creaking.posZ - this.z0) < 0.05D, "creaking: and stays: " + (this.creaking.posZ - this.z0));
                ok(this.creaking.limbSwingAmount < 0.05F, "creaking: its limbs stop: " + this.creaking.limbSwingAmount);
                ok(Math.abs(legAngle() - this.restLeg) < 1.0E-4F, "creaking: no walk animation while frozen");
                shot("creaking-frozen-again.png");
            }
            kill(this.creakingId);
            onServer(() -> {
                EntityPlayerMP p = serverPlayer();
                p.clearActivePotions();
                p.setGameType(GameType.CREATIVE);
                return null;
            });
            look(this.base, 0.0F, 10.0F);
            return 10;
        });
    }

    // ---- copper torch ------------------------------------------------------------------------------------------

    private BlockPos torchPillar;
    private int torchParticles;

    /** Every facing of the copper torch spawns its green flame (2026-11-21: the flame's layer override crashed). */
    // ---- chains: a laid-out trial chamber's and open-air ones --------------------------------------------------

    private List<com.exiledradio.trickytrialsbackport.chambers.ChamberPiece> chamber;

    private void chains() {
        this.steps.add(() -> {
            onServer(() -> {
                WorldServer w = serverWorld();
                for (int r = 0; r < 64 && this.chamber == null; r++) {
                    for (int cx = -r; cx <= r && this.chamber == null; cx++) {
                        for (int cz = -r; cz <= r && this.chamber == null; cz++) {
                            if (Math.max(Math.abs(cx), Math.abs(cz)) != r) {
                                continue;
                            }
                            Random random = com.exiledradio.backportcore.structure.StructureRandoms.start(w.getSeed(), cx, cz);
                            com.exiledradio.trickytrialsbackport.chambers.ChamberLayout.Stub stub =
                                    com.exiledradio.trickytrialsbackport.chambers.ChamberLayout.stub(w.getSeed(), cx, cz, random);
                            if (stub != null) {
                                this.chamber = com.exiledradio.trickytrialsbackport.chambers.ChamberLayout.assemble(stub, random);
                            }
                        }
                    }
                }
                net.minecraft.world.gen.structure.StructureBoundingBox all =
                        new net.minecraft.world.gen.structure.StructureBoundingBox(this.chamber.get(0).getBoundingBox());
                for (com.exiledradio.trickytrialsbackport.chambers.ChamberPiece p : this.chamber) {
                    all.expandTo(p.getBoundingBox());
                }
                // Moved to stand on the superflat ground beside the spawn, its middle 40 blocks east.
                int dx = this.base.getX() + 40 - (all.minX + all.maxX) / 2, dy = this.base.getY() + 1 - all.minY,
                        dz = this.base.getZ() - (all.minZ + all.maxZ) / 2;
                for (com.exiledradio.trickytrialsbackport.chambers.ChamberPiece p : this.chamber) {
                    p.offset(dx, dy, dz);
                }
                TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST chains: a chamber of {} pieces moved by {} {} {}", this.chamber.size(), dx, dy, dz);
                return null;
            });
            return 1;
        });
        for (int from = 0; from < 400; from += 8) {
            final int start = from;
            this.steps.add(() -> {
                onServer(() -> {
                    WorldServer w = serverWorld();
                    for (int i = start; i < Math.min(start + 8, this.chamber.size()); i++) {
                        com.exiledradio.trickytrialsbackport.chambers.ChamberPiece p = this.chamber.get(i);
                        p.addComponentParts(w, new Random(i), p.getBoundingBox());
                    }
                    return null;
                });
                return start + 8 >= this.chamber.size() ? 1 : 0;
            });
        }
        this.steps.add(() -> {
            ChamberChains r = onServer(() -> ChamberChains.check(serverWorld(), this.chamber));
            TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST chains: {}", r);
            ok(r.expected == r.vertical && r.broken == 0, "chains: every chamber chain is in place, along y, unbroken: " + r);
            BlockPos top = r.longTop;
            if (top == null) {
                ok(false, "chains: a whole run of chains to photograph");
                return 1;
            }
            this.chainTop = top;
            this.chainLength = r.longLength;
            onServer(() -> {
                serverPlayer().addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 1000000, 0, false, false));
                serverPlayer().capabilities.isFlying = true;
                serverPlayer().sendPlayerAbilities();
                return null;
            });
            this.mc.gameSettings.hideGUI = true;
            return 1;
        });
        // Three views of the chamber's longest chain: near, middle, far, each from the first clear side.
        for (int d : new int[]{3, 6, 10}) {
            this.steps.add(() -> chainView(this.chainTop, this.chainLength, d));
            this.steps.add(() -> {
                shot("chains_chamber_" + d + ".png");
                return 1;
            });
        }
        // Open air: iron and copper chains, six long, under a stone bar, seen from three distances.
        this.steps.add(() -> {
            BlockPos bar = this.base.add(-20, 8, 20);
            onServer(() -> {
                WorldServer w = serverWorld();
                String[] names = {"netherupdatebackport:chain", "backportcore:iron_chain", "trickytrialsbackport:copper_chain",
                        "trickytrialsbackport:waxed_copper_chain", "backportcore:copper_chain"};
                int x = 0;
                for (String n : names) {
                    net.minecraft.block.Block b = net.minecraft.block.Block.getBlockFromName(n);
                    if (b == null || b == Blocks.AIR) {
                        continue;
                    }
                    w.setBlockState(bar.add(x, 0, 0), Blocks.STONE.getDefaultState(), 2);
                    for (int y = 1; y <= 6; y++) {
                        w.setBlockState(bar.add(x, -y, 0), b.getDefaultState(), 2);
                    }
                    TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST chains: open-air column {} at x+{}: {}", n, x, b.getDefaultState());
                    x += 2;
                }
                return null;
            });
            this.openBar = bar;
            return 10;
        });
        for (int d : new int[]{3, 8, 16}) {
            this.steps.add(() -> look(this.openBar.add(2, -6, -d), 0.0F, d == 3 ? -30.0F : -12.0F) + 20);
            this.steps.add(() -> {
                shot("chains_open_" + d + ".png");
                return 1;
            });
        }
        // The TT page's hall lanterns as tr1_breeze hangs them (grate, four chains, a hanging lantern), once as
        // rv_chamber's light grid used to leave them (the lowest link replaced by a hidden light block: drawn as nothing,
        // so air here) and once as the fixed script does.
        this.steps.add(() -> {
            BlockPos grate = this.base.add(20, 12, 20);
            onServer(() -> {
                WorldServer w = serverWorld();
                net.minecraft.block.Block grateBlock = net.minecraft.block.Block.getBlockFromName("trickytrialsbackport:waxed_copper_grate");
                net.minecraft.block.Block chain = net.minecraft.block.Block.getBlockFromName("trickytrialsbackport:waxed_copper_chain");
                net.minecraft.block.Block lantern = net.minecraft.block.Block.getBlockFromName("trickytrialsbackport:waxed_copper_lantern");
                for (int x = -2; x <= 6; x++) {
                    for (int z = -2; z <= 2; z++) {
                        w.setBlockState(grate.add(x, 0, z), grateBlock.getDefaultState(), 2);
                    }
                }
                for (int i = 0; i < 2; i++) {
                    BlockPos top = grate.add(i * 4, -1, 0);
                    for (int y = 0; y < 4; y++) {
                        w.setBlockState(top.down(y), chain.getDefaultState(), 2);
                    }
                    w.setBlockState(top.down(4), lantern.getStateFromMeta(1), 2);
                    if (i == 1) { // x+4: on the left, seen facing south
                        w.setBlockState(top.down(3), Blocks.AIR.getDefaultState(), 2);
                    }
                }
                return null;
            });
            this.hallGrate = grate;
            return 10;
        });
        this.steps.add(() -> look(this.hallGrate.add(2, -8, -6), 0.0F, -25.0F) + 20);
        this.steps.add(() -> {
            shot("chains_hall_old_left_fixed_right.png");
            for (int i = 0; i < 2; i++) {
                StringBuilder col = new StringBuilder();
                for (int y = 0; y <= 5; y++) {
                    col.append(this.mc.world.getBlockState(this.hallGrate.add(i * 4, -y, 0))).append("; ");
                }
                TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST chains: hall column {} from the grate down: {}", i, col);
            }
            return 1;
        });
        this.steps.add(() -> {
            this.mc.gameSettings.hideGUI = false;
            return 1;
        });
    }

    private BlockPos hallGrate;
    private BlockPos chainTop;
    private int chainLength;
    private BlockPos openBar;

    /** Stands the player d blocks from a hanging chain on its first side with room and a clear view, facing it. */
    private int chainView(BlockPos top, int length, int d) throws Exception {
        int mid = top.getY() - length / 2;
        EnumFacing[] sides = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};
        for (int dist = d; dist >= 2; dist--) {
            for (EnumFacing f : sides) {
                BlockPos feet = new BlockPos(top.getX(), mid - 1, top.getZ()).offset(f, dist);
                boolean clear = true;
                for (int k = 1; k <= dist && clear; k++) {
                    BlockPos eye = new BlockPos(top.getX(), mid, top.getZ()).offset(f, k);
                    clear = this.mc.world.isAirBlock(eye) && (k < dist || this.mc.world.isAirBlock(eye.down()));
                }
                if (clear) {
                    float yaw = f == EnumFacing.NORTH ? 0.0F : f == EnumFacing.SOUTH ? 180.0F : f == EnumFacing.EAST ? 90.0F : -90.0F;
                    TrickyTrialsBackport.LOGGER.info("CLIENT SELFTEST chains: view of the chain at {} ({} long) from {} {} away", top, length, f, dist);
                    return look(feet, yaw, 0.0F) + 25;
                }
            }
        }
        ok(false, "chains: no clear view of the chain at " + top);
        return 1;
    }

    private void copperTorch() {
        EnumFacing[] facings = {EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.WEST, EnumFacing.SOUTH};
        this.steps.add(() -> {
            BlockPos feet = this.base.add(-15, 0, 0);
            this.torchPillar = feet.add(0, 1, 2);
            onServer(() -> {
                WorldServer w = serverWorld();
                w.setBlockState(this.torchPillar.down(), Blocks.STONE.getDefaultState(), 2);
                w.setBlockState(this.torchPillar, Blocks.STONE.getDefaultState(), 2);
                for (EnumFacing f : facings) {
                    w.setBlockState(this.torchPillar.offset(f), CopperGearContent.torch.getDefaultState().withProperty(BlockTorch.FACING, f), 3);
                }
                return null;
            });
            look(feet, 0.0F, 10.0F);
            return 30;
        });
        this.steps.add(() -> {
            int before = particles();
            for (EnumFacing f : facings) {
                BlockPos at = this.torchPillar.offset(f);
                IBlockState state = this.mc.world.getBlockState(at);
                ok(state.getBlock() == CopperGearContent.torch && state.getValue(BlockTorch.FACING) == f,
                        "copper torch: the client has the " + f + " torch: " + state);
                for (int i = 0; i < 4; i++) {
                    state.getBlock().randomDisplayTick(state, this.mc.world, at, this.mc.world.rand);
                }
            }
            this.torchParticles = before;
            return 2;
        });
        this.steps.add(() -> {
            // A smoke and a flame per call, for every facing: the flame is built (no setMiscTex throw) and added. The
            // particle manager takes new particles in on its next tick, so they are counted now.
            int after = particles();
            ok(after - this.torchParticles >= facings.length * 4 * 2,
                    "copper torch: flames and smoke spawned: " + this.torchParticles + " -> " + after);
            return 40;
        });
        this.steps.add(() -> {
            shot("copper_torch.png");
            return 1;
        });
    }

    // ---- the glowing creaking heart (not vanilla, paleGarden.creakingHeartGlow) -----------------------------------

    private BlockPos heart;

    private com.exiledradio.trickytrialsbackport.palegarden.BlockCreakingHeart.State clientHeart() {
        IBlockState s = this.mc.world.getBlockState(this.heart);
        return s.getBlock() == PaleGardenContent.creakingHeart
                ? s.getValue(com.exiledradio.trickytrialsbackport.palegarden.BlockCreakingHeart.STATE) : null;
    }

    private int clientLight() {
        return this.mc.world.getLightFor(net.minecraft.world.EnumSkyBlock.BLOCK, this.heart.north());
    }

    private void heartGlow() {
        final int light = com.exiledradio.trickytrialsbackport.palegarden.BlockCreakingHeart.GLOW_LIGHT;
        this.steps.add(() -> {
            net.minecraft.client.renderer.texture.TextureAtlasSprite side =
                    this.mc.getTextureMapBlocks().getAtlasSprite("trickytrialsbackport:block/creaking_heart_awake");
            net.minecraft.client.renderer.texture.TextureAtlasSprite top =
                    this.mc.getTextureMapBlocks().getAtlasSprite("trickytrialsbackport:block/creaking_heart_top_awake");
            ok(ModConfig.paleGarden.creakingHeartGlow, "heart glow: the setting is on by default");
            ok(side.hasAnimationMetadata() && side.getFrameCount() == 40, "heart glow: the awake side throbs: "
                    + side.getFrameCount() + " frames");
            ok(top.hasAnimationMetadata() && top.getFrameCount() == 40, "heart glow: the awake top throbs: "
                    + top.getFrameCount() + " frames");
            ok(!this.mc.getTextureMapBlocks().getAtlasSprite("trickytrialsbackport:block/creaking_heart_dormant").hasAnimationMetadata(),
                    "heart glow: the dormant heart is still");
            BlockPos feet = this.base.add(0, 0, 40);
            this.heart = feet.add(0, 2, 3);
            onServer(() -> {
                WorldServer w = serverWorld();
                IBlockState log = PaleGardenContent.set.log.getDefaultState();
                w.setBlockState(this.heart.down(), log, 3);
                w.setBlockState(this.heart.up(), log, 3);
                w.setBlockState(this.heart, PaleGardenContent.creakingHeart.getDefaultState(), 3);
                w.setWorldTime(13000L);
                PaleGardenContent.creakingHeart.updateTick(w, this.heart, w.getBlockState(this.heart), w.rand);
                return null;
            });
            look(feet, 0.0F, 0.0F);
            return 60;
        });
        this.steps.add(() -> {
            ok(clientHeart() == com.exiledradio.trickytrialsbackport.palegarden.BlockCreakingHeart.State.AWAKE,
                    "heart glow: awake at night on the client: " + clientHeart());
            ok(clientLight() == light - 1, "heart glow: the client lit the block next to it: " + clientLight());
            ok(this.mc.world.getBlockState(this.heart).getLightValue(this.mc.world, this.heart) == light,
                    "heart glow: an awake heart gives light " + light);
            shot("creaking_heart_glow.png");
            onServer(() -> {
                serverWorld().setWorldTime(1000L);
                return null;
            });
            // The tile rechecks every 20-24 ticks.
            return 60;
        });
        this.steps.add(() -> {
            ok(clientHeart() == com.exiledradio.trickytrialsbackport.palegarden.BlockCreakingHeart.State.DORMANT,
                    "heart glow: dormant at dawn on the client: " + clientHeart());
            ok(clientLight() == 0, "heart glow: the client's light went out at dawn: " + clientLight());
            onServer(() -> {
                serverWorld().setWorldTime(13000L);
                return null;
            });
            return 60;
        });
        this.steps.add(() -> {
            ok(clientLight() == light - 1, "heart glow: lit again at the next dusk: " + clientLight());
            onServer(() -> {
                WorldServer w = serverWorld();
                w.setBlockToAir(this.heart);
                w.setBlockToAir(this.heart.up());
                w.setBlockToAir(this.heart.down());
                w.setWorldTime(6000L);
                return null;
            });
            return 20;
        });
        this.steps.add(() -> {
            ok(clientLight() == 0, "heart glow: no light once the heart is gone: " + clientLight());
            return 1;
        });
    }

    // ---- falling leaves (1.21.5's TintedParticleLeavesBlock, through P3) -----------------------------------------

    private BlockPos leafFeet;
    private int leavesBefore;

    private BlockPos leafAt(int dx, int dz) {
        return this.leafFeet.add(dx, 4, dz);
    }

    private static IBlockState oldLeaf(BlockPlanks.EnumType t) {
        return Blocks.LEAVES.getDefaultState().withProperty(BlockOldLeaf.VARIANT, t).withProperty(BlockLeaves.DECAYABLE, false);
    }

    /** {@code n} display ticks of the block at {@code at} through P3's hook; @return the tinted leaves it made */
    private int displayTicks(BlockPos at, int n, Random r) {
        IBlockState state = this.mc.world.getBlockState(at);
        int before = FloraClient.spawned;
        for (int i = 0; i < n; i++) {
            FloraHooks.displayTick(state.getBlock(), state, this.mc.world, at, r);
        }
        return FloraClient.spawned - before;
    }

    private void fallingLeaves() {
        this.steps.add(() -> {
            this.leafFeet = this.base.add(0, 0, -40);
            onServer(() -> {
                WorldServer w = serverWorld();
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = 1; dz <= 9; dz++) {
                        w.setBlockState(leafAt(dx, dz), oldLeaf(BlockPlanks.EnumType.OAK), 2);
                    }
                }
                w.setBlockState(leafAt(-7, 5), oldLeaf(BlockPlanks.EnumType.BIRCH), 2);
                w.setBlockState(leafAt(7, 5), oldLeaf(BlockPlanks.EnumType.SPRUCE), 2);
                w.setBlockState(leafAt(-9, 5), oldLeaf(BlockPlanks.EnumType.OAK), 2);
                w.setBlockState(leafAt(-9, 5).down(), Blocks.STONE.getDefaultState(), 2);
                if (PaleGardenContent.leaves != null) {
                    w.setBlockState(leafAt(9, 5), PaleGardenContent.leaves.getDefaultState()
                            .withProperty(BlockLeaves.DECAYABLE, false), 2);
                }
                return null;
            });
            look(this.leafFeet, 0.0F, -45.0F);
            return 40;
        });
        this.steps.add(() -> {
            ok(DesertSoundsTransformer.applied, "falling leaves: P3 is applied to WorldClient");
            Random r = new Random(0x1EAFL);
            int n = 20000;
            BlockPos oak = leafAt(0, 5);
            int oakLeaves = displayTicks(oak, n, r);
            ok(oakLeaves >= 140 && oakLeaves <= 260, "falling leaves: oak, about one display tick in a hundred: "
                    + oakLeaves + " in " + n);
            int oakColor = this.mc.getBlockColors().colorMultiplier(this.mc.world.getBlockState(oak), this.mc.world, oak, 0);
            ok(FloraClient.lastColor == oakColor && oakColor != -1, "falling leaves: oak's in its foliage color: "
                    + Integer.toHexString(FloraClient.lastColor) + " (block " + Integer.toHexString(oakColor) + ")");
            int birch = displayTicks(leafAt(-7, 5), n, r);
            ok(birch >= 140 && birch <= 260, "falling leaves: birch too: " + birch);
            ok(FloraClient.lastColor == ColorizerFoliage.getFoliageColorBirch(), "falling leaves: birch's in birch's color: "
                    + Integer.toHexString(FloraClient.lastColor));
            ok(displayTicks(leafAt(7, 5), n, r) == 0, "falling leaves: none from spruce");
            ok(displayTicks(leafAt(-9, 5), n, r) == 0, "falling leaves: none over a full top face");
            ModConfig.flora.fallingLeaves = false;
            try {
                ok(displayTicks(oak, n, r) == 0, "falling leaves: none with flora.fallingLeaves off");
            } finally {
                ModConfig.flora.fallingLeaves = true;
            }
            return 2;
        });
        this.steps.add(() -> {
            // The particle manager takes new particles in on its next tick: count, then tick pale oak alone.
            this.leavesBefore = particles();
            if (PaleGardenContent.leaves != null) {
                ok(displayTicks(leafAt(9, 5), 20000, new Random(0x9A1EL)) == 0, "falling leaves: pale oak makes no tinted leaves");
            }
            return 2;
        });
        this.steps.add(() -> {
            if (PaleGardenContent.leaves != null) {
                // Its own 2%: about 400 pale leaves from 20000 display ticks.
                ok(particles() - this.leavesBefore >= 250, "falling leaves: pale oak still drops its own: "
                        + this.leavesBefore + " -> " + particles());
            }
            this.leavesBefore = FloraClient.spawned;
            return 300;
        });
        this.steps.add(() -> {
            ok(FloraClient.spawned > this.leavesBefore, "falling leaves: the game's own ambient loop drops them: "
                    + (FloraClient.spawned - this.leavesBefore) + " in 15 s");
            shot("falling_leaves.png");
            return 1;
        });
    }

    private int particles() {
        return Integer.parseInt(this.mc.effectRenderer.getStatistics().trim());
    }

    // ---- shelves -----------------------------------------------------------------------------------------------

    private BlockPos shelfPos;

    private void shelf() {
        ItemStack[] items = {new ItemStack(Items.DIAMOND), new ItemStack(Items.APPLE), new ItemStack(SpearContent.spear(SpearTier.IRON))};
        this.steps.add(() -> {
            BlockPos feet = this.base.add(15, 0, 0);
            this.shelfPos = feet.add(0, 1, 2);
            onServer(() -> {
                WorldServer w = serverWorld();
                BlockShelf shelf = ShelfContent.shelves().get(ShelfWood.OAK);
                w.setBlockState(this.shelfPos.down(), Blocks.STONE.getDefaultState(), 2);
                w.setBlockState(this.shelfPos, shelf.getDefaultState().withProperty(BlockShelf.FACING, EnumFacing.NORTH), 3);
                TileEntity te = w.getTileEntity(this.shelfPos);
                if (te instanceof TileEntityShelf) {
                    for (int i = 0; i < items.length; i++) {
                        ((TileEntityShelf) te).setInventorySlotContents(i, items[i].copy());
                    }
                    te.markDirty();
                }
                return null;
            });
            look(feet, 0.0F, 15.0F);
            return 30;
        });
        this.steps.add(() -> {
            TileEntity te = this.mc.world.getTileEntity(this.shelfPos);
            ok(te instanceof TileEntityShelf, "shelf: the client has its tile entity: " + te);
            if (te instanceof TileEntityShelf) {
                boolean same = true;
                for (int i = 0; i < items.length; i++) {
                    same &= ((TileEntityShelf) te).items().get(i).getItem() == items[i].getItem();
                }
                ok(same, "shelf: the client shows its three items: " + ((TileEntityShelf) te).items());
                Object r = TileEntityRendererDispatcher.instance.getRenderer(te);
                ok(r instanceof RenderShelf, "shelf: drawn by its renderer: " + r);
            }
            shot("shelf.png");
            return 1;
        });
    }

    // ---- screens -----------------------------------------------------------------------------------------------

    private BlockPos crafterPos;
    private GuiScreen settings;

    /** Draws a bundle's tooltip over the open screen, as hovering it does. */
    public static final class BundleTip {
        private final Minecraft mc = Minecraft.getMinecraft();
        ItemStack stack;
        boolean drawn;

        @SubscribeEvent
        public void draw(GuiScreenEvent.DrawScreenEvent.Post event) {
            if (this.stack != null) {
                GuiScreen s = event.getGui();
                List<String> lines = this.stack.getTooltip(this.mc.player, ITooltipFlag.TooltipFlags.NORMAL);
                GuiUtils.drawHoveringText(this.stack, lines, s.width / 2 - 40, s.height / 2 - 30, s.width, s.height, -1,
                        this.mc.fontRenderer);
            }
        }

        @SubscribeEvent
        public void post(RenderTooltipEvent.PostText event) {
            if (this.stack != null && event.getStack() == this.stack) {
                this.drawn = true;
            }
        }
    }

    private int namedPaintingDrawn;
    private boolean namedPaintingWas;

    /** Painting items with their variant: the tooltip, two hung paintings, pick-block on one, and its name (26.3). */
    private void paintings() {
        this.steps.add(() -> {
            List<String> kebab = PaintingItems.byName("kebab").stack().getTooltip(this.mc.player, ITooltipFlag.TooltipFlags.NORMAL);
            ok(kebab.size() >= 4 && (TextFormatting.YELLOW + "Kebab med tre pepperoni").equals(kebab.get(1))
                    && (TextFormatting.GRAY + "Kristoffer Zetterstrand").equals(kebab.get(2)) && "1x1".equals(kebab.get(3)),
                    "painting: Kebab's tooltip gives title, author and size: " + kebab);
            List<String> random = new ItemStack(Items.PAINTING).getTooltip(this.mc.player, ITooltipFlag.TooltipFlags.NORMAL);
            ok(random.size() >= 2 && (TextFormatting.GRAY + "Random variant").equals(random.get(1)),
                    "painting: the random one says so in creative: " + random);
            BlockPos feet = this.base.add(40, 0, 0);
            BlockPos wall = feet.add(-5, 0, 3);
            onServer(() -> {
                WorldServer w = serverWorld();
                for (int dx = 0; dx < 10; dx++) {
                    for (int dy = 0; dy < 4; dy++) {
                        w.setBlockState(wall.add(dx, dy, 0), Blocks.STONE.getDefaultState(), 2);
                    }
                }
                // Facing north, toward the player: Skull and Roses straight ahead, Baroque to its side.
                w.spawnEntity(PaintingItems.byName("skull_and_roses").create(w, feet.add(0, 1, 2), EnumFacing.NORTH));
                w.spawnEntity(PaintingItems.byName("baroque").create(w, feet.add(-3, 1, 2), EnumFacing.NORTH));
                w.spawnEntity(PaintingItems.byName("kebab").create(w, feet.add(3, 1, 2), EnumFacing.NORTH));
                return null;
            });
            look(feet, 0.0F, 0.0F);
            return 40;
        });
        this.steps.add(() -> {
            shot("paintings.png");
            RayTraceResult hit = this.mc.objectMouseOver;
            ok(hit != null && hit.entityHit instanceof EntityPainting, "painting: the crosshair is on Skull and Roses: " + hit);
            if (hit != null && hit.entityHit != null) {
                this.mc.player.inventory.currentItem = 0;
                this.mc.player.inventory.setInventorySlotContents(0, ItemStack.EMPTY);
                net.minecraftforge.common.ForgeHooks.onPickBlock(hit, this.mc.player, this.mc.world);
                PaintingItems.Entry picked = PaintingItems.of(this.mc.player.getHeldItemMainhand());
                ok(picked != null && "skull_and_roses".equals(picked.name), "painting: pick-block gives Skull and Roses: "
                        + this.mc.player.getHeldItemMainhand() + " " + this.mc.player.getHeldItemMainhand().getTagCompound());
            }
            // 26.3's named paintings: name the painting under the crosshair on the server.
            this.namedPaintingDrawn = PaintingNameplate.drawnCount;
            onServer(() -> {
                for (EntityPainting p : serverWorld().getEntities(EntityPainting.class, e -> e != null && !e.isDead)) {
                    p.setCustomNameTag("Skull Sam");
                }
                return null;
            });
            return 10;
        });
        this.steps.add(() -> {
            RayTraceResult hit = this.mc.objectMouseOver;
            Entity under = hit == null ? null : hit.entityHit;
            ok(under instanceof EntityPainting && "Skull Sam".equals(under.getCustomNameTag()),
                    "painting: the name reached the client: " + under);
            boolean was = PaintingNames.forceSince263;
            PaintingNames.forceSince263 = false;
            ok(PaintingNames.since263() == Owners.present(Owners.GAME_DROPS) && (PaintingNames.since263() || PaintingNameplate.shown(this.mc) == null),
                    "painting: without 26.3 the name is not shown");
            PaintingNames.forceSince263 = true;
            ok(under != null && PaintingNameplate.shown(this.mc) == under, "painting: 26.3 shows the name of the painting under the crosshair");
            this.namedPaintingWas = was;
            this.namedPaintingDrawn = PaintingNameplate.drawnCount;
            return 5;
        });
        this.steps.add(() -> {
            shot("paintings_named.png");
            ok(PaintingNameplate.drawnCount > this.namedPaintingDrawn && "Skull Sam".equals(TextFormatting.getTextWithoutFormattingCodes(PaintingNameplate.lastDrawn)),
                    "painting: the nameplate was drawn (" + (PaintingNameplate.drawnCount - this.namedPaintingDrawn) + " frames): "
                            + PaintingNameplate.lastDrawn);
            // Looking away: no nameplate.
            look(this.base.add(40, 0, 0), 180.0F, 0.0F);
            return 5;
        });
        this.steps.add(() -> {
            ok(PaintingNameplate.shown(this.mc) == null, "painting: looking away, no name: " + this.mc.objectMouseOver);
            PaintingNames.forceSince263 = this.namedPaintingWas;
            return 1;
        });
    }

    private void screens() {
        BundleTip tip = new BundleTip();
        this.steps.add(() -> {
            BlockPos feet = this.base.add(25, 0, 0);
            this.crafterPos = feet.add(0, 0, 2);
            onServer(() -> {
                WorldServer w = serverWorld();
                w.setBlockState(this.crafterPos, CrafterContent.crafter.getDefaultState(), 3);
                return null;
            });
            look(feet, 0.0F, 20.0F);
            return 20;
        });
        this.steps.add(() -> {
            onServer(() -> {
                Guis.open(CrafterContent.GUI, serverPlayer(), serverWorld(), this.crafterPos);
                return null;
            });
            return 15;
        });
        this.steps.add(() -> {
            ok(this.mc.currentScreen instanceof GuiCrafter, "crafter: its screen opens: " + this.mc.currentScreen);
            shot("crafter.png");
            onServer(() -> {
                serverPlayer().closeScreen();
                return null;
            });
            return 10;
        });
        // The bundle: its tooltip lines and its drawn tooltip.
        this.steps.add(() -> {
            ItemStack bundle = new ItemStack(BundleContent.BUNDLES.get("bundle"));
            BundleContents.Mutable m = new BundleContents.Mutable(bundle);
            m.tryInsert(new ItemStack(Items.DIAMOND, 3));
            m.tryInsert(new ItemStack(Items.APPLE, 5));
            m.tryInsert(new ItemStack(Items.ARROW, 16));
            m.save(bundle);
            List<String> lines = bundle.getTooltip(this.mc.player, ITooltipFlag.TooltipFlags.NORMAL);
            ok(BundleTooltipLines.firstPlaceholder(lines) >= 0, "bundle: its tooltip makes room for the contents: " + lines);
            ok(BundleContents.items(bundle).size() == 3, "bundle: holds three stacks");
            tip.stack = bundle;
            MinecraftForge.EVENT_BUS.register(tip);
            this.mc.displayGuiScreen(new GuiInventory(this.mc.player));
            return 10;
        });
        this.steps.add(() -> {
            ok(tip.drawn, "bundle: its tooltip is drawn over a screen");
            shot("bundle-tooltip.png");
            MinecraftForge.EVENT_BUS.unregister(tip);
            tip.stack = null;
            this.mc.displayGuiScreen(null);
            return 5;
        });
        // The Lunge book.
        this.steps.add(() -> {
            ItemStack book = ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(SpearContent.lunge, 2));
            List<String> lines = book.getTooltip(this.mc.player, ITooltipFlag.TooltipFlags.NORMAL);
            boolean named = false;
            for (String l : lines) {
                named |= "Lunge II".equals(TextFormatting.getTextWithoutFormattingCodes(l));
            }
            ok(named, "Lunge book: its tooltip names Lunge II: " + lines);
            return 1;
        });
        // This mod's settings screen.
        this.steps.add(() -> {
            IModGuiFactory factory = FMLClientHandler.instance().getGuiFactoryFor(
                    Loader.instance().getIndexedModList().get(TrickyTrialsBackport.MOD_ID));
            ok(factory != null && factory.hasConfigGui(), "settings: the mod has a settings screen");
            this.settings = factory == null ? null : factory.createConfigGui(null);
            ok(this.settings != null, "settings: it opens: " + this.settings);
            if (this.settings != null) {
                this.mc.displayGuiScreen(this.settings);
            }
            return 20;
        });
        this.steps.add(() -> {
            if (this.settings != null) {
                ok(this.mc.currentScreen == this.settings, "settings: it stays open and draws: " + this.mc.currentScreen);
                shot("settings.png");
                searchSettings("mace");
            }
            return 10;
        });
        // The LittleMaidMob compat is edited in the .cfg file only: searching finds the mace's settings but none of it.
        this.steps.add(() -> {
            if (this.settings != null) {
                shot("settings-search-mace.png");
                searchSettings("littlemaid");
            }
            return 10;
        });
        this.steps.add(() -> {
            if (this.settings != null) {
                shot("settings-search-littlemaid.png");
                ok(!settingsMention("littlemaid") && !settingsMention("smash"), "settings: no LittleMaidMob entry on the screen");
            }
            this.mc.displayGuiScreen(null);
            return 5;
        });
    }
    /** Types a query into Backport Core's settings search box, as the player would. */
    private void searchSettings(String query) {
        try {
            java.lang.reflect.Field f = this.settings.getClass().getDeclaredField("search");
            f.setAccessible(true);
            net.minecraft.client.gui.GuiTextField box = (net.minecraft.client.gui.GuiTextField) f.get(this.settings);
            box.setText("");
            box.setFocused(true);
            java.lang.reflect.Method key = GuiScreen.class.getDeclaredMethod("keyTyped", char.class, int.class);
            key.setAccessible(true);
            key.invoke(this.settings, '\b', org.lwjgl.input.Keyboard.KEY_BACK);
            for (char ch : query.toCharArray()) {
                key.invoke(this.settings, ch, 0);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            ok(false, "settings: search for " + query + ": " + e);
        }
    }

    /** @return whether any setting or group on this mod's settings page has {@code word} in its path, name or key */
    private static boolean settingsMention(String word) {
        com.exiledradio.backportcore.settings.SettingsModel.Page page =
                com.exiledradio.backportcore.settings.BackportSettings.page(TrickyTrialsBackport.MOD_ID);
        if (page == null) {
            return true;
        }
        for (com.exiledradio.backportcore.settings.SettingsModel.Group g : page.groups) {
            if (g.path.toLowerCase().contains(word) || String.valueOf(g.langKey).toLowerCase().contains(word)) {
                return true;
            }
        }
        for (com.exiledradio.backportcore.settings.SettingsModel.Entry e : page.entries) {
            if (e.id.toLowerCase().contains(word) || e.name.toLowerCase().contains(word)) {
                return true;
            }
        }
        return false;
    }

    // ---- the locator bar's player heads (locatorBar.playerHeads, off by default) ---------------------------------

    private static final UUID NEAR_HEAD = UUID.fromString("0f6e1a2b-0000-4000-8000-00000000a001");
    private static final UUID FAR_HEAD = UUID.fromString("0f6e1a2b-0000-4000-8000-00000000a002");
    /** No player info, as a player whose skin has not loaded (or a waypoint that is no player): stays a dot. */
    private static final UUID NO_SKIN = UUID.fromString("0f6e1a2b-0000-4000-8000-00000000a003");
    private int headFrames;

    /** A tab-list entry for a made-up player, with its skin as if downloaded. */
    @SuppressWarnings("unchecked")
    private void fakePlayerInfo(UUID id, String name, String skin) throws Exception {
        NetHandlerPlayClient connection = this.mc.getConnection();
        Map<UUID, NetworkPlayerInfo> infos = (Map<UUID, NetworkPlayerInfo>) ReflectionHelper
                .findField(NetHandlerPlayClient.class, "playerInfoMap", "field_147310_i").get(connection);
        NetworkPlayerInfo info = new NetworkPlayerInfo(new GameProfile(id, name));
        ReflectionHelper.findField(NetworkPlayerInfo.class, "playerTexturesLoaded", "field_178864_d").setBoolean(info, true);
        Map<MinecraftProfileTexture.Type, ResourceLocation> textures = (Map<MinecraftProfileTexture.Type, ResourceLocation>) ReflectionHelper
                .findField(NetworkPlayerInfo.class, "playerTextures", "field_187107_a").get(info);
        textures.put(MinecraftProfileTexture.Type.SKIN, new ResourceLocation(skin));
        infos.put(id, info);
    }

    @SuppressWarnings("unchecked")
    private void removePlayerInfo(UUID id) throws Exception {
        Map<UUID, NetworkPlayerInfo> infos = (Map<UUID, NetworkPlayerInfo>) ReflectionHelper
                .findField(NetHandlerPlayClient.class, "playerInfoMap", "field_147310_i").get(this.mc.getConnection());
        infos.remove(id);
    }

    private void locatorHeads() {
        this.steps.add(() -> {
            this.mc.displayGuiScreen(null);
            this.mc.gameSettings.hideGUI = false;
            ModConfig.locatorBar.playerHeads = false;
            fakePlayerInfo(NEAR_HEAD, "NearHead", "textures/entity/steve.png");
            fakePlayerInfo(FAR_HEAD, "FarHead", "textures/entity/alex.png");
            int x = this.base.getX();
            int y = this.base.getY() + 1;
            int z = this.base.getZ();
            // Facing +z (yaw 0): one near and to the left, one far and ahead, one with no skin to the right.
            ClientWaypoints.receive(WaypointMessage.TRACK, NEAR_HEAD, 0xFF5555, Waypoints.BLOCK, x + 10, y, z + 24, 0.0F);
            ClientWaypoints.receive(WaypointMessage.TRACK, FAR_HEAD, 0x55FFFF, Waypoints.BLOCK, x - 40, y, z + 250, 0.0F);
            ClientWaypoints.receive(WaypointMessage.TRACK, NO_SKIN, 0xFFFF55, Waypoints.BLOCK, x - 12, y, z + 30, 0.0F);
            return look(this.base, 0.0F, 10.0F) + 20;
        });
        this.steps.add(() -> {
            this.headFrames = LocatorBarHud.frames;
            return 10;
        });
        this.steps.add(() -> {
            ok(LocatorBarHud.frames > this.headFrames, "locator bar: drawn with three waypoints (" + (LocatorBarHud.frames - this.headFrames) + " frames)");
            ok(LocatorBarHud.lastHeads == 0, "locator bar: heads off by default, every waypoint a dot (" + LocatorBarHud.lastHeads + " heads)");
            shot("locator_dots.png");
            ModConfig.locatorBar.playerHeads = true;
            return 10;
        });
        this.steps.add(() -> {
            ok(LocatorBarHud.lastHeads == 2, "locator bar: with playerHeads on, the two players with skins are heads and the third a dot ("
                    + LocatorBarHud.lastHeads + " heads)");
            shot("locator_heads.png");
            ModConfig.locatorBar.playerHeads = false;
            return 10;
        });
        this.steps.add(() -> {
            ok(LocatorBarHud.lastHeads == 0, "locator bar: dots again with playerHeads off (" + LocatorBarHud.lastHeads + " heads)");
            for (UUID id : new UUID[] {NEAR_HEAD, FAR_HEAD, NO_SKIN}) {
                ClientWaypoints.receive(WaypointMessage.UNTRACK, id, -1, Waypoints.EMPTY, 0, 0, 0, 0.0F);
            }
            removePlayerInfo(NEAR_HEAD);
            removePlayerInfo(FAR_HEAD);
            return 5;
        });
    }
}

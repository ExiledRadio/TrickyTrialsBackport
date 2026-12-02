package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.mace.LittleMaidMace;
import com.exiledradio.trickytrialsbackport.mace.MaceContent;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code -Pselftest=littlemaid}: LittleMaidReengaged's maids with the mace. Skipped without it installed.
 *
 * <p>A real maid, contracted to a player, gets a mace in her hand slot as a player gives one: she turns fencer and
 * holds it. Then 400 hits at full strength count her chance smashes (25%, from 3 blocks: +12), a real 5-block fall
 * smashes every time (+16), and her master and another maid stand by the target untouched by the knockback. Last, a
 * live fight: she and three zombies tick for 30 seconds, every hit of hers logged.
 */
public final class LittleMaidSelfTest implements SelfTest {

    private static final String MAID = "lmreengaged:littlemaid";

    @Override
    public String name() {
        return "littlemaid";
    }

    @Override
    public void run(Check c) throws Exception {
        cfgOnly(c);
        if (!Loader.isModLoaded(LittleMaidMace.MOD_ID)) {
            c.ok(true, "LittleMaidReengaged not installed: maid tests skipped");
            return;
        }
        BlockPos area = c.area();
        EntityPlayerMP master = Players.real(c.world, "maidmaster");
        master.setPosition(area.getX() + 8.5, area.getY(), area.getZ() + 8.5);
        c.world.spawnEntity(master);
        int chance = LittleMaidMace.smashChance;
        double height = LittleMaidMace.smashHeight;
        try {
            EntityLivingBase maid = maid(c, master, area.getX() + 6.5, area.getZ() + 6.5);
            EntityLivingBase control = maid(c, master, area.getX() + 4.5, area.getZ() + 6.5);
            inventory(control).setInventorySlotContents(handSlot(control), new ItemStack(net.minecraft.init.Items.DIAMOND_SWORD));
            inventory(control).markDirty();
            for (int i = 0; i < 40; i++) {
                control.onUpdate();
            }
            diagnose(c, control, "sword");
            c.eq("Fencer", mode(control), "control: a diamond sword in her hand slot makes her a fencer");
            control.setDead();
            fencer(c, maid);
            LittleMaidMace.smashChance = 25;
            LittleMaidMace.smashHeight = 3.0;
            hits(c, maid, master, area);
            live(c, maid, master, area);
        } finally {
            LittleMaidMace.smashChance = chance;
            LittleMaidMace.smashHeight = height;
            c.world.removeEntityDangerously(master);
        }
    }

    /** The settings are in trickytrialsbackport.cfg, with or without the maid mod, and never on the settings screen. */
    private void cfgOnly(Check c) throws Exception {
        java.io.File file = new java.io.File(net.minecraftforge.fml.common.Loader.instance().getConfigDir(), TrickyTrialsBackport.MOD_ID + ".cfg");
        String text = new String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        int at = text.indexOf("littlemaid {");
        c.ok(at >= 0 && text.indexOf("I:smashChance=25", at) > 0 && text.indexOf("D:smashHeight=3.0", at) > 0
                && text.indexOf("B:enabled=true", at) > 0, "trickytrialsbackport.cfg has mace.littlemaid with its three settings");
        c.ok(text.indexOf("Maids do not jump", at) > 0, "with their comments");
        com.exiledradio.backportcore.settings.SettingsModel.Page page =
                com.exiledradio.backportcore.settings.BackportSettings.page(TrickyTrialsBackport.MOD_ID);
        c.ok(page != null && !page.entries.isEmpty(), "Backport Core built this mod's settings page");
        boolean shown = false;
        boolean mace = false;
        if (page != null) {
            for (com.exiledradio.backportcore.settings.SettingsModel.Group g : page.groups) {
                shown |= g.path.toLowerCase().contains("littlemaid");
                mace |= g.path.equals("mace") || g.path.endsWith(".mace");
            }
            for (com.exiledradio.backportcore.settings.SettingsModel.Entry e : page.entries) {
                shown |= e.id.toLowerCase().contains("littlemaid") || e.id.toLowerCase().contains("smash");
            }
        }
        c.ok(mace, "the Mace group is on the settings page");
        c.ok(!shown, "and no LittleMaidMob group or setting is");
    }

    private EntityLivingBase maid(Check c, EntityPlayer master, double x, double z) throws Exception {
        Entity e = EntityList.createEntityByIDFromName(new ResourceLocation(MAID), c.world);
        EntityLivingBase maid = (EntityLivingBase) e;
        maid.setPosition(x, 100, z);
        c.world.spawnEntity(maid);
        try {
            // FirisPatch 9.x: what cake does.
            maid.getClass().getMethod("setFirstContract", EntityPlayer.class).invoke(maid, master);
        } catch (NoSuchMethodException old) {
            // 8.0.1
            maid.getClass().getMethod("setContract", boolean.class).invoke(maid, true);
            ((net.minecraft.entity.passive.EntityTameable) maid).setOwnerId(master.getUniqueID());
        }
        return maid;
    }

    private static IInventory inventory(EntityLivingBase maid) throws Exception {
        return (IInventory) maid.getClass().getField("maidInventory").get(maid);
    }

    private static int handSlot(EntityLivingBase maid) throws Exception {
        return inventory(maid).getClass().getField("handInventoryOffset").getInt(null);
    }

    private static String mode(EntityLivingBase maid) throws Exception {
        return (String) maid.getClass().getMethod("getMaidModeString").invoke(maid);
    }

    private void fencer(Check c, EntityLivingBase maid) throws Exception {
        // As her inventory screen does: the slot, then markDirty.
        inventory(maid).setInventorySlotContents(handSlot(maid), new ItemStack(MaceContent.mace));
        inventory(maid).markDirty();
        for (int i = 0; i < 40; i++) {
            maid.onUpdate();
        }
        if (!"Fencer".equals(mode(maid))) {
            // 8.0.1 reads the hand slot when her master clicks her.
            java.lang.reflect.Method auto = maid.getClass().getDeclaredMethod("setMaidModeAuto", EntityPlayer.class);
            auto.setAccessible(true);
            auto.invoke(maid, (EntityPlayer) c.world.getPlayerEntityByUUID(((net.minecraft.entity.passive.EntityTameable) maid).getOwnerId()));
            for (int i = 0; i < 5; i++) {
                maid.onUpdate();
            }
        }
        diagnose(c, maid, "mace");
        c.eq("Fencer", mode(maid), "a mace in her hand slot makes her a fencer");
        c.ok(maid.getHeldItemMainhand().getItem() == MaceContent.mace, "she holds the mace");
    }

    private void diagnose(Check c, EntityLivingBase maid, String what) {
        try {
            Object trigger = maid.getClass().getMethod("getModeTrigger").invoke(maid);
            Object yes = trigger.getClass().getMethod("isTriggerable", String.class, ItemStack.class, Class.class)
                    .invoke(trigger, "Fencer:Sword", inventory(maid).getStackInSlot(handSlot(maid)), net.minecraft.item.ItemSword.class);
            Object job = maid.getClass().getField("jobController").get(maid);
            Object active = job.getClass().getMethod("getActiveModeClass").invoke(job);
            TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid diag {}: ticks {} dead {} mode {} active {} hand {} triggerable {} held {} changed {}",
                    what, maid.ticksExisted, maid.isDead, mode(maid), active, inventory(maid).getStackInSlot(handSlot(maid)), yes,
                    maid.getHeldItemMainhand(), inventory(maid).getClass().getField("inventoryChanged").get(inventory(maid)));
        } catch (Exception e) {
            TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid diag failed", e);
        }
    }

    private static EntityZombie dummy(Check c, double x, double z) {
        EntityZombie zombie = new EntityZombie(c.world);
        zombie.setPosition(x, 100, z);
        zombie.setNoAI(true);
        zombie.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1000.0);
        zombie.setHealth(1000.0F);
        zombie.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(0.0);
        c.world.spawnEntity(zombie);
        zombie.onGround = true;
        return zombie;
    }

    /** One full-strength hit; @return the damage it dealt */
    private static float hit(EntityLivingBase maid, EntityZombie zombie) throws Exception {
        Entity avatar = (Entity) maid.getClass().getField("maidAvatar").get(maid);
        Field swing = ReflectionHelper.findField(EntityLivingBase.class, "ticksSinceLastSwing", "field_184617_aD");
        swing.setInt(avatar, 1000);
        zombie.hurtResistantTime = 0;
        zombie.setHealth(1000.0F);
        zombie.motionX = zombie.motionY = zombie.motionZ = 0.0;
        float before = zombie.getHealth();
        maid.attackEntityAsMob(zombie);
        return before - zombie.getHealth();
    }

    private void hits(Check c, EntityLivingBase maid, EntityPlayerMP master, BlockPos area) throws Exception {
        double x = area.getX() + 16.5, z = area.getZ() + 16.5;
        EntityZombie target = dummy(c, x, z);
        EntityZombie bystander = dummy(c, x + 1.5, z);
        EntityLivingBase other = maid(c, master, x, z + 1.5);
        master.setPosition(x - 1.5, 100, z);
        maid.setPosition(x, 100, z - 1.2);
        maid.fallDistance = 0.0F;
        maid.onGround = true;

        int smashes = 0, normal = 0, odd = 0;
        boolean friendsStill = true, bystanderPushed = false;
        for (int i = 0; i < 400; i++) {
            master.motionX = master.motionY = master.motionZ = 0.0;
            other.motionX = other.motionY = other.motionZ = 0.0;
            bystander.motionX = bystander.motionY = bystander.motionZ = 0.0;
            float dealt = hit(maid, target);
            if (Math.abs(dealt - 6.0F) < 0.01F) {
                normal++;
            } else if (Math.abs(dealt - 18.0F) < 0.01F) {
                smashes++;
                bystanderPushed |= bystander.motionY > 0.5;
                friendsStill &= master.motionY == 0.0 && other.motionY == 0.0;
            } else {
                odd++;
                TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid odd hit {}", dealt);
            }
            c.ok(maid.fallDistance == 0.0F, "the made-up fall is gone after the hit");
        }
        TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid 400 hits: {} smash (18), {} normal (6), {} other", smashes, normal, odd);
        c.ok(smashes >= 70 && smashes <= 130, "about a quarter of her hits smash at 25% (" + smashes + " of 400)");
        c.eq(0, odd, "every hit is 6 or 18 (6 + 3 blocks' 12)");
        c.ok(bystanderPushed, "a smash knocks back the zombie beside the target");
        c.ok(friendsStill, "and never her master or the other maid");

        LittleMaidMace.smashChance = 0;
        int zero = 0;
        for (int i = 0; i < 50; i++) {
            zero += hit(maid, target) > 6.01F ? 1 : 0;
        }
        c.eq(0, zero, "at 0% she never smashes");

        maid.fallDistance = 5.0F;
        float fell = hit(maid, target);
        c.ok(Math.abs(fell - 22.0F) < 0.01F, "a real 5-block fall smashes for 6 + 16 (" + fell + ")");
        c.ok(maid.fallDistance == 0.0F, "and ends her fall");

        LittleMaidMace.smashHeight = 8.0;
        LittleMaidMace.smashChance = 100;
        float eight = hit(maid, target);
        c.ok(Math.abs(eight - 28.0F) < 0.01F, "100% from 8 blocks: 6 + 22 (" + eight + ")");
        LittleMaidMace.smashHeight = 3.0;
        LittleMaidMace.smashChance = 25;

        target.setDead();
        bystander.setDead();
        other.setDead();
    }

    /** Logs every hit a maid deals while the live fight runs. */
    public static final class Log {
        final List<Float> hits = new ArrayList<Float>();
        final EntityLivingBase maid;

        Log(EntityLivingBase maid) {
            this.maid = maid;
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onDamage(LivingDamageEvent event) {
            if (event.getSource().getTrueSource() == this.maid) {
                this.hits.add(event.getAmount());
                TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid live hit {} on {} ({} left)", event.getAmount(),
                        event.getEntityLiving().getName(), event.getEntityLiving().getHealth() - event.getAmount());
            }
        }
    }

    private void live(Check c, EntityLivingBase maid, EntityPlayerMP master, BlockPos area) throws Exception {
        double x = area.getX() + 8.5, z = area.getZ() + 8.5;
        master.setPosition(x, 100, z);
        maid.setPosition(x + 1, 100, z);
        maid.fallDistance = 0.0F;
        List<EntityZombie> zombies = new ArrayList<EntityZombie>();
        for (int i = 0; i < 3; i++) {
            EntityZombie zombie = new EntityZombie(c.world);
            zombie.setPosition(x + 6 + i, 100, z + 4 - 3 * i);
            zombie.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(60.0);
            zombie.setHealth(60.0F);
            c.world.spawnEntity(zombie);
            zombies.add(zombie);
        }
        Log log = new Log(maid);
        MinecraftForge.EVENT_BUS.register(log);
        int dead = 0;
        try {
            for (int t = 0; t < 600 && dead < zombies.size(); t++) {
                maid.onUpdate();
                dead = 0;
                for (EntityZombie zombie : zombies) {
                    if (zombie.isDead || zombie.getHealth() <= 0.0F) {
                        dead++;
                    } else {
                        zombie.setAttackTarget(maid);
                        zombie.onUpdate();
                    }
                }
                master.setHealth(master.getMaxHealth());
                maid.setHealth(maid.getMaxHealth()); // the test is her mace, not her survival
            }
        } finally {
            MinecraftForge.EVENT_BUS.unregister(log);
        }
        int smashes = 0;
        for (float h : log.hits) {
            smashes += h > 10.0F ? 1 : 0;
        }
        TrickyTrialsBackport.LOGGER.info("SELFTEST littlemaid live fight: {} hits, {} smashes, {} of 3 zombies dead, maid health {}",
                log.hits.size(), smashes, dead, maid.getHealth());
        c.ok(log.hits.size() > 0, "in a live fight she hits zombies with the mace (" + log.hits.size() + " hits)");
        c.ok(dead > 0, "and kills some (" + dead + " of 3)");
        c.ok(maid.getHeldItemMainhand().getItem() == MaceContent.mace, "still holding the mace");
        for (EntityZombie zombie : zombies) {
            zombie.setDead();
        }
        maid.setDead();
    }
}

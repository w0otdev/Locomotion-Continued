package com.trainguy9512.locomotion.sound;

import com.trainguy9512.locomotion.LocomotionMain;
import com.trainguy9512.locomotion.util.LocomotionMultiVersionWrappers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class LocomotionSounds {

    public static final Identifier USE_BOW_CHARGE = LocomotionMain.makeIdentifier("use.bow.charge");
    public static final Identifier USE_TRIDENT_CHARGE = LocomotionMain.makeIdentifier("use.trident.charge");
    public static final Identifier VANILLA_ARROW_HIT = LocomotionMain.makeIdentifier("vanilla.entity.arrow.hit");
    public static final Identifier VANILLA_ARROW_SHOOT = LocomotionMain.makeIdentifier("vanilla.entity.arrow.shoot");
    public static final Identifier VANILLA_XP_PICKUP = LocomotionMain.makeIdentifier("vanilla.entity.experience_orb.pickup");
    public static final Identifier VANILLA_PLAYER_LEVELUP = LocomotionMain.makeIdentifier("vanilla.entity.player.levelup");
    public static final Identifier VANILLA_TRIDENT_THROW = LocomotionMain.makeIdentifier("vanilla.item.trident.throw");

    private static final RandomSource RANDOM = SoundInstance.createUnseededRandom();
    private static long lastSwingTimeMs = 0L;
    private static int lastSelectedSlot = -1;

    // Clangor's default SoundCategory values for select sounds.
    private static final float SELECT_VOLUME = 1.0f;
    private static final float SELECT_PITCH = 1.0f;
    private static final float SELECT_PITCH_VARIANCE = 0.2f;

    private LocomotionSounds() {
    }

    public enum HitType {
        CRIT("crit"),
        KNOCKBACK("knockback"),
        STRONG("strong"),
        SWEEP("sweep"),
        WEAK("weak");

        private final String suffix;

        HitType(String suffix) {
            this.suffix = suffix;
        }

        public String suffix() {
            return this.suffix;
        }
    }

    public enum MaterialTier {
        WOODEN("wooden"),
        STONE("stone"),
        COPPER("copper"),
        IRON("iron"),
        GOLD("gold"),
        DIAMOND("diamond"),
        NETHERITE("netherite"),
        GENERAL("general");

        private final String id;

        MaterialTier(String id) {
            this.id = id;
        }

        public String id() {
            return this.id;
        }
    }

    public enum WeaponCategory {
        EMPTY_HAND,
        SWORD,
        AXE,
        PICKAXE,
        SHOVEL,
        HOE,
        MACE,
        TRIDENT,
        SPEAR,
        BOW,
        CROSSBOW,
        KATANA,
        DAGGER,
        GLAIVE,
        SCYTHE,
        SICKLE,
        CLUB,
        STAFF,
        WHIP,
        GAUNTLET,
        RODS,
        OTHER
    }

    public static boolean isEnabled() {
        return LocomotionMain.CONFIG.data().firstPersonPlayer.enableSounds;
    }

    public static boolean wasSwingPlayedRecently() {
        return System.currentTimeMillis() - lastSwingTimeMs < 150L;
    }

    /**
     * Mirrors Clangor: plays the select sound on the tick the main hand hotbar slot changes, if the new slot holds an item.
     */
    public static void tickSelectSound(LocalPlayer player) {
        //? if >= 1.21.5 {
        int slot = player.getInventory().getSelectedSlot();
        //?} else {
        /*int slot = player.getInventory().selected;*/
        //?}
        if (slot == lastSelectedSlot) {
            return;
        }
        lastSelectedSlot = slot;
        playSelectSound(player.getInventory().getItem(slot));
    }

    public static void playSelectSound(@Nullable ItemStack stack) {
        if (!isEnabled() || stack == null || stack.isEmpty()) {
            return;
        }
        Identifier soundId = getSelectSoundId(stack);
        if (soundId == null) {
            return;
        }
        playPlayerRelativeSound(soundId, SELECT_VOLUME, SELECT_PITCH - SELECT_PITCH_VARIANCE + RANDOM.nextFloat() * SELECT_PITCH_VARIANCE * 2f);
    }

    /**
     * Plays the grip/catch sound when the sword spin settles into the hand at the end of its equip animation.
     */
    public static void playSwordCatchSound() {
        if (!isEnabled()) {
            return;
        }
        playPlayerRelativeSound(LocomotionMain.makeIdentifier("select.sword.wooden"), 0.85f, 0.95f + RANDOM.nextFloat() * 0.1f);
    }

    public static void playSwingSound(@Nullable ItemStack stack) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        // Long enough to merge the attack swing with the first mining swing that follows it,
        // short enough to never drop a real swing (fastest mining loop is ~150ms at 2x mining speed).
        if (now - lastSwingTimeMs < 120L) {
            return;
        }
        Identifier soundId = getSwingSoundId(stack != null ? stack : ItemStack.EMPTY);
        lastSwingTimeMs = now;
        playPlayerRelativeSound(soundId, 0.9f, 0.94f + RANDOM.nextFloat() * 0.12f);
    }

    /**
     * Swing from an attack animation. Swords always make a sound; everything else only when the swing does not hit a block.
     */
    public static void playAttackSwingSound(@Nullable ItemStack stack) {
        if (classifyWeapon(stack) != WeaponCategory.SWORD && isLookingAtBlock()) {
            return;
        }
        playSwingSound(stack);
    }

    /**
     * Swing from a mining loop (always hits a block), so only swords make a sound.
     */
    public static void playMiningSwingSound(@Nullable ItemStack stack) {
        if (classifyWeapon(stack) != WeaponCategory.SWORD) {
            return;
        }
        playSwingSound(stack);
    }

    private static boolean isLookingAtBlock() {
        HitResult hitResult = Minecraft.getInstance().hitResult;
        return hitResult != null && hitResult.getType() == HitResult.Type.BLOCK;
    }

    public static void playBowChargeSound() {
        if (!isEnabled()) {
            return;
        }
        playPlayerRelativeSound(USE_BOW_CHARGE, 0.9f, 0.96f + RANDOM.nextFloat() * 0.08f);
    }

    public static void playTridentChargeSound() {
        if (!isEnabled()) {
            return;
        }
        playPlayerRelativeSound(USE_TRIDENT_CHARGE, 0.9f, 0.96f + RANDOM.nextFloat() * 0.08f);
    }

    public static void playPlayerRelativeSound(Identifier soundId, float volume, float pitch) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        SimpleSoundInstance soundInstance = new SimpleSoundInstance(
                soundId,
                SoundSource.PLAYERS,
                volume,
                pitch,
                RANDOM,
                false,
                0,
                SoundInstance.Attenuation.NONE,
                0.0,
                0.0,
                0.0,
                true
        );
        minecraft.getSoundManager().play(soundInstance);
    }

    public static Identifier getCurrentPlayerSwingSoundId() {
        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack stack = player != null ? player.getMainHandItem() : ItemStack.EMPTY;
        return getSwingSoundId(stack);
    }

    public static Identifier getCurrentPlayerHitSoundId(HitType hitType) {
        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack stack = player != null ? player.getMainHandItem() : ItemStack.EMPTY;
        return getHitSoundId(stack, hitType);
    }

    @Nullable
    public static Identifier getSelectSoundId(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        WeaponCategory category = classifyWeapon(stack);
        MaterialTier tier = classifyMaterial(stack);
        return switch (category) {
            case SWORD -> getMaterialSelectSoundId("sword", tier);
            case PICKAXE -> getMaterialSelectSoundId("pickaxe", tier);
            case AXE -> getMaterialSelectSoundId("axe", tier);
            case SHOVEL -> getMaterialSelectSoundId("shovel", tier);
            case HOE -> getMaterialSelectSoundId("hoe", tier);
            case SCYTHE, SICKLE -> LocomotionMain.makeIdentifier("select.hoe.general");
            case BOW -> LocomotionMain.makeIdentifier("select.bow");
            case CROSSBOW -> LocomotionMain.makeIdentifier("select.crossbow");
            case TRIDENT -> LocomotionMain.makeIdentifier("select.trident");
            case MACE -> LocomotionMain.makeIdentifier("select.mace");
            case SPEAR -> LocomotionMain.makeIdentifier("select.spear");
            case KATANA -> LocomotionMain.makeIdentifier("select.katana");
            case DAGGER -> LocomotionMain.makeIdentifier("select.sword.general");
            case GLAIVE -> LocomotionMain.makeIdentifier("select.glaive");
            case CLUB -> LocomotionMain.makeIdentifier("select.club");
            case STAFF -> LocomotionMain.makeIdentifier("select.staff");
            case WHIP -> LocomotionMain.makeIdentifier("select.whip");
            case EMPTY_HAND, GAUNTLET, RODS, OTHER -> null;
        };
    }

    /**
     * Uses the material specific select sound when the sound pack has it, otherwise the general one (same fallback as Clangor).
     */
    private static Identifier getMaterialSelectSoundId(String category, MaterialTier tier) {
        Identifier materialId = LocomotionMain.makeIdentifier("select." + category + "." + tier.id());
        if (tier != MaterialTier.GENERAL && Minecraft.getInstance().getSoundManager().getSoundEvent(materialId) != null) {
            return materialId;
        }
        return LocomotionMain.makeIdentifier("select." + category + ".general");
    }

    public static Identifier getSwingSoundId(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return LocomotionMain.makeIdentifier("swing.empty_hand");
        }
        WeaponCategory category = classifyWeapon(stack);
        MaterialTier tier = classifyMaterial(stack);
        return switch (category) {
            case EMPTY_HAND, OTHER -> LocomotionMain.makeIdentifier("swing.empty_hand");
            case SWORD -> LocomotionMain.makeIdentifier("swing.sword." + tier.id());
            // Axe and mace use each other's swing and hit sounds (equip sounds stay with their own item).
            case AXE -> LocomotionMain.makeIdentifier("swing.mace");
            case PICKAXE, SHOVEL, HOE -> LocomotionMain.makeIdentifier("swing.pickaxe.general");
            case MACE -> LocomotionMain.makeIdentifier("swing.axe.general");
            case TRIDENT -> LocomotionMain.makeIdentifier("swing.trident");
            case SPEAR -> LocomotionMain.makeIdentifier("swing.spear");
            case KATANA -> LocomotionMain.makeIdentifier("swing.katana");
            case DAGGER -> LocomotionMain.makeIdentifier("swing.dagger");
            case GLAIVE -> LocomotionMain.makeIdentifier("swing.glaive");
            case SCYTHE -> LocomotionMain.makeIdentifier("swing.scythe");
            case SICKLE -> LocomotionMain.makeIdentifier("swing.sickle");
            case CLUB -> LocomotionMain.makeIdentifier("swing.club");
            case STAFF -> LocomotionMain.makeIdentifier("swing.staff");
            case WHIP -> LocomotionMain.makeIdentifier("swing.whip");
            case GAUNTLET -> LocomotionMain.makeIdentifier("swing.gauntlet");
            case RODS, BOW, CROSSBOW -> LocomotionMain.makeIdentifier("swing.rods");
        };
    }

    public static Identifier getHitSoundId(@Nullable ItemStack stack, HitType hitType) {
        WeaponCategory category = classifyWeapon(stack);
        String suffix = hitType.suffix();
        return switch (category) {
            case CLUB -> LocomotionMain.makeIdentifier("hit.club." + suffix);
            case DAGGER -> LocomotionMain.makeIdentifier("hit.dagger." + suffix);
            case GAUNTLET, EMPTY_HAND, OTHER -> LocomotionMain.makeIdentifier("hit.gauntlet." + suffix);
            case GLAIVE -> hitType == HitType.CRIT
                    ? LocomotionMain.makeIdentifier("hit.glaive.crit")
                    : LocomotionMain.makeIdentifier("hit.spear." + suffix);
            case KATANA -> LocomotionMain.makeIdentifier("hit.katana." + suffix);
            case AXE -> LocomotionMain.makeIdentifier("hit.mace." + suffix);
            case SCYTHE -> LocomotionMain.makeIdentifier("hit.scythe." + suffix);
            case SICKLE -> LocomotionMain.makeIdentifier("hit.sickle." + suffix);
            case SPEAR, TRIDENT -> LocomotionMain.makeIdentifier("hit.spear." + suffix);
            case STAFF, RODS, BOW, CROSSBOW -> LocomotionMain.makeIdentifier("hit.staff." + suffix);
            case WHIP -> hitType == HitType.CRIT
                    ? LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.crit")
                    : LocomotionMain.makeIdentifier("hit.whip." + suffix);
            case SWORD -> switch (hitType) {
                case CRIT -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.crit");
                case KNOCKBACK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.knockback");
                case STRONG -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.strong");
                case SWEEP -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.sweep");
                case WEAK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.weak");
            };
            case MACE -> switch (hitType) {
                case CRIT -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.crit");
                case KNOCKBACK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.knockback");
                case STRONG -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.axe.strong");
                case SWEEP -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.sweep");
                case WEAK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.axe.weak");
            };
            case PICKAXE, SHOVEL, HOE -> switch (hitType) {
                case CRIT -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.crit");
                case KNOCKBACK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.knockback");
                case STRONG -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.strong");
                case SWEEP -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.sword.sweep");
                case WEAK -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.weak");
            };
        };
    }

    @Nullable
    public static Identifier remapVanillaSound(Identifier location) {
        if (!isEnabled() || !"minecraft".equals(location.getNamespace())) {
            return null;
        }
        return switch (location.getPath()) {
            case "entity.player.attack.crit" -> getCurrentPlayerHitSoundId(HitType.CRIT);
            case "entity.player.attack.knockback" -> getCurrentPlayerHitSoundId(HitType.KNOCKBACK);
            case "entity.player.attack.strong" -> getCurrentPlayerHitSoundId(HitType.STRONG);
            case "entity.player.attack.sweep" -> getCurrentPlayerHitSoundId(HitType.SWEEP);
            case "entity.player.attack.weak" -> getCurrentPlayerHitSoundId(HitType.WEAK);
            case "entity.player.attack.nodamage" -> getCurrentPlayerSwingSoundId();
            case "item.trident.throw" -> VANILLA_TRIDENT_THROW;
            case "item.trident.hit" -> LocomotionMain.makeIdentifier("hit.spear.strong");
            case "entity.experience_orb.pickup" -> VANILLA_XP_PICKUP;
            case "entity.player.levelup" -> VANILLA_PLAYER_LEVELUP;
            case "entity.arrow.hit" -> VANILLA_ARROW_HIT;
            case "entity.arrow.shoot" -> VANILLA_ARROW_SHOOT;
            case "item.spear.attack", "item.spear_wood.attack" -> LocomotionMain.makeIdentifier("swing.spear");
            case "item.spear.hit", "item.spear_wood.hit" -> LocomotionMain.makeIdentifier("hit.spear.strong");
            case "item.spear.use", "item.spear_wood.use" -> LocomotionMain.makeIdentifier("select.spear");
            case "item.mace.smash_air", "item.mace.smash_ground" -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.axe.strong");
            case "item.mace.smash_ground_heavy" -> LocomotionMain.makeIdentifier("hit.weapon_n_tool.general.crit");
            default -> null;
        };
    }

    public static WeaponCategory classifyWeapon(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return WeaponCategory.EMPTY_HAND;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = itemId != null ? itemId.getPath().toLowerCase(Locale.ROOT) : "";

        if (containsAny(path, "katana", "tachi", "odachi", "wakizashi", "nodachi")) {
            return WeaponCategory.KATANA;
        }
        if (containsAny(path, "dagger", "knife", "dirk", "stiletto", "sai", "kris", "kunai")) {
            return WeaponCategory.DAGGER;
        }
        if (containsAny(path, "glaive", "guandao", "naginata", "halberd", "partisan")) {
            return WeaponCategory.GLAIVE;
        }
        if (containsAny(path, "scythe", "reaper")) {
            return WeaponCategory.SCYTHE;
        }
        if (containsAny(path, "sickle", "kama", "kukri")) {
            return WeaponCategory.SICKLE;
        }
        if (containsAny(path, "club", "cudgel", "kanabo", "bat")) {
            return WeaponCategory.CLUB;
        }
        if (containsAny(path, "staff", "quarterstaff", "wand", "scepter")) {
            return WeaponCategory.STAFF;
        }
        if (containsAny(path, "whip", "lasso", "flail")) {
            return WeaponCategory.WHIP;
        }
        if (containsAny(path, "gauntlet", "knuckle", "claw", "cestus", "fist")) {
            return WeaponCategory.GAUNTLET;
        }

        if (stack.is(ItemTags.MACE_ENCHANTABLE) || containsAny(path, "mace", "hammer", "maul")) {
            return WeaponCategory.MACE;
        }
        ItemUseAnimation useAnim = stack.getUseAnimation();
        if (useAnim == LocomotionMultiVersionWrappers.getTridentUseAnimation() || path.contains("trident")) {
            return WeaponCategory.TRIDENT;
        }
        //? if >= 1.21.11 {
        if (useAnim == LocomotionMultiVersionWrappers.getSpearUseAnimation() || containsAny(path, "spear", "lance", "pike", "javelin")) {
            return WeaponCategory.SPEAR;
        }
        //? }
        if (useAnim == ItemUseAnimation.CROSSBOW || path.contains("crossbow")) {
            return WeaponCategory.CROSSBOW;
        }
        if (useAnim == ItemUseAnimation.BOW || (path.contains("bow") && !path.contains("bowl"))) {
            return WeaponCategory.BOW;
        }
        if (stack.is(ItemTags.SWORDS) || containsAny(path, "sword", "rapier", "claymore", "cutlass", "saber", "blade")) {
            return WeaponCategory.SWORD;
        }
        if (stack.is(ItemTags.PICKAXES) || containsAny(path, "pickaxe", "paxel", "drill")) {
            return WeaponCategory.PICKAXE;
        }
        if (stack.is(ItemTags.AXES) || containsAny(path, "axe", "hatchet")) {
            return WeaponCategory.AXE;
        }
        if (stack.is(ItemTags.SHOVELS) || containsAny(path, "shovel", "spade")) {
            return WeaponCategory.SHOVEL;
        }
        if (stack.is(ItemTags.HOES) || path.contains("hoe")) {
            return WeaponCategory.HOE;
        }
        if (containsAny(path, "rod", "stick", "bamboo", "bone", "torch")) {
            return WeaponCategory.RODS;
        }
        return WeaponCategory.OTHER;
    }

    public static MaterialTier classifyMaterial(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return MaterialTier.GENERAL;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = itemId != null ? itemId.getPath().toLowerCase(Locale.ROOT) : "";

        if (path.contains("netherite")) {
            return MaterialTier.NETHERITE;
        }
        if (containsAny(path, "diamond", "emerald", "amethyst")) {
            return MaterialTier.DIAMOND;
        }
        if (containsAny(path, "gold", "brass")) {
            return MaterialTier.GOLD;
        }
        if (containsAny(path, "iron", "steel", "silver", "tin")) {
            return MaterialTier.IRON;
        }
        if (containsAny(path, "copper", "bronze")) {
            return MaterialTier.COPPER;
        }
        if (containsAny(path, "stone", "cobble", "blackstone", "flint")) {
            return MaterialTier.STONE;
        }
        if (containsAny(path, "wood", "bamboo")) {
            return MaterialTier.WOODEN;
        }
        return MaterialTier.GENERAL;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}

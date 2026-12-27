GodzillaTitanAllInOne.BaseTitanMonster;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

@Mod.EventBusSubscriber(modid = "godzillamod")
public class ArcaneVortexAllInOne {

    public static final String MOD_ID = "godzillamod";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Item> YUANSHI_THESEUS = ITEMS.register("yuanshi_theseus",
            () -> new YuanshiTheseusSword(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> YAOYANG_YUANSHI = ITEMS.register("yaoyang_yuanshi",
            () -> new YaoyangYuanshiSword(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> YUANSHI_HELMET = ITEMS.register("yuanshi_helmet",
            () -> new YuanshiArmorItem(ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> YUANSHI_CHESTPLATE = ITEMS.register("yuanshi_chestplate",
            () -> new YuanshiArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> YUANSHI_LEGGINGS = ITEMS.register("yuanshi_leggings",
            () -> new YuanshiArmorItem(ArmorItem.Type.LEGGINGS, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> YUANSHI_BOOTS = ITEMS.register("yuanshi_boots",
            () -> new YuanshiArmorItem(ArmorItem.Type.BOOTS, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final RegistryObject<CreativeModeTab> ARCANE_VORTEX_TAB = CREATIVE_TABS.register("arcane_vortex_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("秘法渦流 (Arcane Vortex)"))
                    .icon(() -> new ItemStack(YUANSHI_THESEUS.get()))
                    .displayItems((params, output) -> {
                        output.accept(YUANSHI_THESEUS.get());
                        output.accept(YAOYANG_YUANSHI.get());
                        output.accept(YUANSHI_HELMET.get());
                        output.accept(YUANSHI_CHESTPLATE.get());
                        output.accept(YUANSHI_LEGGINGS.get());
                        output.accept(YUANSHI_BOOTS.get());
                    }).build());

    public static final ArmorMaterial YUANSHI_ARMOR_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 0; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return 999999; }
        @Override public int getEnchantmentValue() { return 100; }
        @Override public net.minecraft.sounds.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
        @Override public String getName() { return "godzillamod:yuanshi"; }
        @Override public float getToughness() { return 999999.0F; }
        @Override public float getKnockbackResistance() { return 1.0F; }
    };

    public static class YuanshiArmorItem extends ArmorItem {
        public YuanshiArmorItem(Type type, Properties props) {
            super(YUANSHI_ARMOR_MATERIAL, type, props);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }
    }

    public static boolean hasYuanshiProtection(Player player) {
        if (player == null) return false;
        Item main = player.getMainHandItem().getItem();
        Item off = player.getOffhandItem().getItem();
        if (main instanceof YuanshiTheseusSword || main instanceof YaoyangYuanshiSword ||
            off instanceof YuanshiTheseusSword || off instanceof YaoyangYuanshiSword) {
            return true;
        }
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof YuanshiArmorItem &&
               player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof YuanshiArmorItem &&
               player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof YuanshiArmorItem &&
               player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof YuanshiArmorItem;
    }

    public static class YuanshiTheseusSword extends SwordItem {
        public YuanshiTheseusSword(Properties props) {
            super(Tiers.NETHERITE, Integer.MAX_VALUE, 100.0F, props);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
            if (!player.level().isClientSide && target instanceof LivingEntity living) {
                executeTheseusErasure(living, player, false);
            }
            return true;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                Vec3 center = player.position();
                AABB vortexArea = new AABB(center, center).inflate(300.0);

                for (int i = 0; i < 360; i += 10) {
                    double rad = Math.toRadians(i);
                    serverLevel.sendParticles(ParticleTypes.PORTAL, center.x + Math.cos(rad) * 30, center.y + 5, center.z + Math.sin(rad) * 30, 30, 5.0, 20.0, 5.0, 0.2);
                    serverLevel.sendParticles(ParticleTypes.END_ROD, center.x + Math.cos(rad) * 60, center.y + 40, center.z + Math.sin(rad) * 60, 20, 10.0, 30.0, 10.0, 0.1);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 3.0F, 0.8F);

                List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, vortexArea, e -> e != player);
                for (LivingEntity target : targets) {
                    executeTheseusErasure(target, player, true);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    public static class YaoyangYuanshiSword extends SwordItem {
        public YaoyangYuanshiSword(Properties props) {
            super(Tiers.NETHERITE, Integer.MAX_VALUE, 100.0F, props);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
            if (!player.level().isClientSide && target instanceof LivingEntity living) {
                executeTheseusErasure(living, player, true);
            }
            return true;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                for (Entity entity : serverLevel.getAllEntities()) {
                    if (entity instanceof LivingEntity living && entity != player && !(entity instanceof Player)) {
                        executeTheseusErasure(living, player, true);
                    }
                }
                player.displayClientMessage(Component.literal("§d[耀陽元式] §f已執行全界規則抹除！"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    public static void executeTheseusErasure(LivingEntity target, Player attacker, boolean forceEraseInfinite) {
        if (target == null || target == attacker) return;

        if (target instanceof BaseTitanMonster titan) {
            if (forceEraseInfinite) {
                titan.forceAdminRemove();
            } else {
                titan.applyTitanDamage(Double.MAX_VALUE / 2.0, true);
            }
            return;
        }

        target.invulnerableTime = 0;
        target.hurt(attacker.damageSources().playerAttack(attacker), Float.MAX_VALUE);
        target.setHealth(0.0F);
        target.die(attacker.damageSources().playerAttack(attacker));
        if (target.isAlive()) {
            target.discard();
        }。
}
@SubscribeEvent(priority = EventPriority.HIGHEST)
public static void onPlayerAttacked(LivingAttackEvent event) {
if (event.getEntity() instanceof Player player && hasYuanshiProtection(player)) {
event.setCanceled(true);
}
}
@SubscribeEvent(priority = EventPriority.HIGHEST)
public static void onPlayerHurt(LivingHurtEvent event) {
if (event.getEntity() instanceof Player player && hasYuanshiProtection(player)) {
event.setCanceled(true);
}
}
@SubscribeEvent(priority = EventPriority.HIGHEST)
public static void onPlayerDeath(LivingDeathEvent event) {
if (event.getEntity() instanceof Player player && hasYuanshiProtection(player)) {
event.setCanceled(true);
player.setHealth(player.getMaxHealth());
}
}
@SubscribeEvent
public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
if (event.phase != TickEvent.Phase.END) return;
Player player = event.player;
if (hasYuanshiProtection(player)) {
if (!player.getAbilities().mayfly) {
player.getAbilities().mayfly = true;
player.onUpdateAbilities();
}
if (player.getHealth() < player.getMaxHealth()) {
player.setHealth(player.getMaxHealth());
}
player.removeAllEffects();
}
}
@SubscribeEvent(priority = EventPriority.HIGHEST)
public static void onItemToss(ItemTossEvent event) {
Item item = event.getEntity().getItem().getItem();
if (item instanceof YuanshiTheseusSword || item instanceof YaoyangYuanshiSword || item instanceof YuanshiArmorItem) {
if (!event.getPlayer().isShiftKeyDown()) {
event.setCanceled(true);
event.getPlayer().getInventory().add(event.getEntity().getItem());
}
}
}
}

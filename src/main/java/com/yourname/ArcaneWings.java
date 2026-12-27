package com.yourname.godzillamod;

import com.yourname.godzillamod.GodzillaTitanAllInOne.BaseTitanMonster;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = "godzillamod")
public class ArcaneWings {

    public static final DeferredRegister<Item> WING_ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "godzillamod");

    public static final RegistryObject<Item> STARLIGHT_WINGS = WING_ITEMS.register("starlight_wings",
            () -> new ArcaneWingItem(1, 0.15F, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> YUANSHI_VOID_WINGS = WING_ITEMS.register("yuanshi_void_wings",
            () -> new ArcaneWingItem(2, 0.35F, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> YAOYANG_CREATION_WINGS = WING_ITEMS.register("yaoyang_creation_wings",
            () -> new ArcaneWingItem(3, 0.60F, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static class ArcaneWingItem extends ArmorItem {
        public final int tier;
        public final float flySpeed;

        public ArcaneWingItem(int tier, float flySpeed, Properties props) {
            super(ArcaneVortexAllInOne.YUANSHI_ARMOR_MATERIAL, Type.CHESTPLATE, props);
            this.tier = tier;
            this.flySpeed = flySpeed;
        }

        @Override
        public boolean isFoil(ItemStack stack) { return true; }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.scale(this.tier * 5.0));
                player.hurtMarked = true;
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    @SubscribeEvent
    public static void onWingTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        Item chest = player.getItemBySlot(EquipmentSlot.CHEST).getItem();

        if (chest instanceof ArcaneWingItem wing) {
            if (!player.getAbilities().mayfly) player.getAbilities().mayfly = true;
            player.getAbilities().setFlyingSpeed(wing.flySpeed);
            player.onUpdateAbilities();

            if (player.level() instanceof ServerLevel sl) {
                Vec3 look = player.getLookAngle();
                Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
                for (double side = -2.5; side <= 2.5; side += 0.5) {
                    if (Math.abs(side) < 0.4) continue;
                    Vec3 wingPos = player.position().add(0, 1.4, 0).subtract(look.scale(0.5)).add(right.scale(side));
                    sl.sendParticles(wing.tier == 3 ? ParticleTypes.END_ROD : ParticleTypes.PORTAL,
                            wingPos.x, wingPos.y, wingPos.z, 1, 0.05, 0.2, 0.05, 0.01);
                }

                if (wing.tier == 3) {
                    AABB aura = player.getBoundingBox().inflate(80.0);
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, aura, target -> target != player)) {
                        if (e instanceof BaseTitanMonster) {
                            Vec3 pushDir = e.position().subtract(player.position()).normalize();
                            e.setDeltaMovement(pushDir.scale(3.5));
                            e.hurtMarked = true;
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onWingProtect(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player) {
            Item chest = player.getItemBySlot(EquipmentSlot.CHEST).getItem();
            if (chest instanceof ArcaneWingItem wing && wing.tier >= 2) {
                event.setCanceled(true);
            }
        }
    }
}

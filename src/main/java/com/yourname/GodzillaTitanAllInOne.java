com.yourname.godzillamod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "godzillamod", bus = Mod.EventBusSubscriber.Bus.MOD)
public class GodzillaTitanAllInOne {

    public static final String MOD_ID = "godzillamod";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<AmericanGodzillaEntity>> AMERICAN_GODZILLA =
            ENTITIES.register("american_godzilla", () -> EntityType.Builder.of(AmericanGodzillaEntity::new, MobCategory.MONSTER)
                    .sized(40.0F, 108.0F).fireImmune().build("american_godzilla"));

    public static final RegistryObject<EntityType<BurningGodzillaEntity>> BURNING_GODZILLA =
            ENTITIES.register("burning_godzilla", () -> EntityType.Builder.of(BurningGodzillaEntity::new, MobCategory.MONSTER)
                    .sized(80.0F, 235.0F).fireImmune().build("burning_godzilla"));

    public static final RegistryObject<EntityType<JapaneseGodzillaEntity>> JAPANESE_GODZILLA =
            ENTITIES.register("japanese_godzilla", () -> EntityType.Builder.of(JapaneseGodzillaEntity::new, MobCategory.MONSTER)
                    .sized(40.0F, 108.0F).fireImmune().build("japanese_godzilla"));

    public static final RegistryObject<EntityType<SpaceGodzillaEntity>> SPACE_GODZILLA =
            ENTITIES.register("space_godzilla", () -> EntityType.Builder.of(SpaceGodzillaEntity::new, MobCategory.MONSTER)
                    .sized(200.0F, 10000.0F).fireImmune().build("space_godzilla"));

    public static final RegistryObject<EntityType<KingGhidorahEntity>> KING_GHIDORAH =
            ENTITIES.register("king_ghidorah", () -> EntityType.Builder.of(KingGhidorahEntity::new, MobCategory.MONSTER)
                    .sized(120.0F, 300.0F).fireImmune().build("king_ghidorah"));

    public static final RegistryObject<EntityType<MechagodzillaEntity>> MECHAGODZILLA =
            ENTITIES.register("mechagodzilla", () -> EntityType.Builder.of(MechagodzillaEntity::new, MobCategory.MONSTER)
                    .sized(50.0F, 132.0F).fireImmune().build("mechagodzilla"));

    public static final RegistryObject<EntityType<MothraEntity>> MOTHRA =
            ENTITIES.register("mothra", () -> EntityType.Builder.of(MothraEntity::new, MobCategory.MONSTER)
                    .sized(60.0F, 72.0F).fireImmune().build("mothra"));

    public static final RegistryObject<EntityType<RodanEntity>> RODAN =
            ENTITIES.register("rodan", () -> EntityType.Builder.of(RodanEntity::new, MobCategory.MONSTER)
                    .sized(50.0F, 55.0F).fireImmune().build("rodan"));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(AMERICAN_GODZILLA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(BURNING_GODZILLA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(JAPANESE_GODZILLA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(SPACE_GODZILLA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(KING_GHIDORAH.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(MECHAGODZILLA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(MOTHRA.get(), BaseTitanMonster.createTitanAttributes().build());
        event.put(RODAN.get(), BaseTitanMonster.createTitanAttributes().build());
    }

    public static abstract class BaseTitanMonster extends PathfinderMob {

        private static final EntityDataAccessor<String> TITAN_HEALTH =
                SynchedEntityData.defineId(BaseTitanMonster.class, EntityDataSerializers.STRING);
        private static final EntityDataAccessor<String> TITAN_MAX_HEALTH =
                SynchedEntityData.defineId(BaseTitanMonster.class, EntityDataSerializers.STRING);

        protected double customHealth;
        protected double customMaxHealth;
        protected boolean isInfiniteHealth = false;
        protected double damageReduction = 0.0;
        protected boolean adminForcedRemove = false;
        protected final ServerBossEvent bossEvent;

        protected BaseTitanMonster(EntityType<? extends PathfinderMob> type, Level level, double maxHealth, String bossName, BossEvent.BossBarColor barColor) {
            super(type, level);
            this.customMaxHealth = maxHealth;
            this.customHealth = maxHealth;
            this.bossEvent = new ServerBossEvent(Component.literal(bossName), barColor, BossEvent.BossBarOverlay.NOTCHED_10);
            this.noCulling = true;
        }

        public static AttributeSupplier.Builder createTitanAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 1024.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.35D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                    .add(Attributes.FOLLOW_RANGE, 512.0D);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(TITAN_HEALTH, "100000000");
            this.entityData.define(TITAN_MAX_HEALTH, "100000000");
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(source.getEntity() instanceof BaseTitanMonster)) {
                return false;
            }
            if (this.isInfiniteHealth) {
                return false;
            }
            return this.applyTitanDamage(amount, false);
        }

        public boolean applyTitanDamage(double rawDamage, boolean bypassArmor) {
            if (this.isInfiniteHealth || rawDamage <= 0) return false;
            double finalDamage = bypassArmor ? rawDamage : rawDamage * (1.0 - this.damageReduction);
            if (finalDamage <= 0) return false;

            this.customHealth = Math.max(0.0, this.customHealth - finalDamage);
            this.entityData.set(TITAN_HEALTH, String.valueOf(this.customHealth));
            this.updateBossBar();

            if (this.customHealth <= 0.0) {
                this.onTitanDeath();
            }
            return true;
        }

        @Override
        public void kill() {}

        @Override
        public void die(DamageSource source) {
            if (!this.isInfiniteHealth && this.customHealth <= 0.0) {
                super.die(source);
            }
        }

        @Override
        public void remove(RemovalReason reason) {
            if (this.adminForcedRemove || reason == RemovalReason.UNLOADED_TO_CHUNK || reason == RemovalReason.UNLOADED_WITH_PLAYER) {
                super.remove(reason);
            }
        }

        public void forceAdminRemove() {
            this.adminForcedRemove = true;
            this.discard();
        }

        @Override
        public boolean addEffect(MobEffectInstance effect, Entity source) {
            return false;
        }

        @Override
        public boolean isOnFire() {
            return false;
        }

        @Override
        public boolean canChangeDimensions() {
            return false;
        }

        @Override
        public void push(double x, double y, double z) {}

        public void dealTitanRuleDamage(LivingEntity target, double damage, boolean bypassTitanArmor) {
            if (target == null || target == this) return;
            target.invulnerableTime = 0;

            if (target instanceof BaseTitanMonster otherTitan) {
                otherTitan.applyTitanDamage(damage, bypassTitanArmor);
            } else {
                target.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE);
                if (target.isAlive()) {
                    target.setHealth(0.0F);
                    target.die(this.damageSources().mobAttack(this));
                }
            }
        }

        protected void destroyCylinderToBedrock(BlockPos center, int radius) {
            if (!(this.level() instanceof ServerLevel serverLevel)) return;
            int minY = serverLevel.getMinBuildHeight() + 1;
            int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, center.getY() + 30);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();for (int x = -radius; x <= radius; x++) {
for (int z = -radius; z <= radius; z++) {
if (x * x + z * z <= radius * radius) {
for (int y = maxY; y >= minY; y--) {
pos.set(center.getX() + x, y, center.getZ() + z);
if (!serverLevel.isEmptyBlock(pos) && !serverLevel.getBlockState(pos).is(Blocks.BEDROCK)) {
serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
}
}
}
}
}
}
@Override
public boolean shouldRenderAtSqrDistance(double distance) {
return distance < 30000.0 * 30000.0;
}
@Override
public AABB getBoundingBoxForCulling() {
return this.getBoundingBox().inflate(2000.0);
}
protected void updateBossBar() {
if (this.isInfiniteHealth) {
this.bossEvent.setProgress(1.0F);
} else {
this.bossEvent.setProgress((float) Math.max(0.0, Math.min(1.0, this.customHealth / this.customMaxHealth)));
}
}
@Override
public void startSeenByPlayer(ServerPlayer player) {
super.startSeenByPlayer(player);
this.bossEvent.addPlayer(player);
}
@Override
public void stopSeenByPlayer(ServerPlayer player) {
super.stopSeenByPlayer(player);
this.bossEvent.removePlayer(player);
}
protected abstract void onTitanDeath();
@Override
public void addAdditionalSaveData(CompoundTag tag) {
super.addAdditionalSaveData(tag);
tag.putDouble("TitanHealth", this.customHealth);
tag.putDouble("TitanMaxHealth", this.customMaxHealth);
tag.putBoolean("IsInfiniteHealth", this.isInfiniteHealth);
}
@Override
public void readAdditionalSaveData(CompoundTag tag) {
super.readAdditionalSaveData(tag);
if (tag.contains("TitanHealth")) {
this.customHealth = tag.getDouble("TitanHealth");
this.customMaxHealth = tag.getDouble("TitanMaxHealth");
this.isInfiniteHealth = tag.getBoolean("IsInfiniteHealth");
this.updateBossBar();
}
}
}
public static class AmericanGodzillaEntity extends BaseTitanMonster {
public static final float HEIGHT = 108.0F;
public static final float TAIL_LENGTH = 132.0F;
private boolean isChargingBurning = false;
private int chargeTicks = 0;
private int atomicBreathTicks = 0;
private int skillCooldown = 0;
public AmericanGodzillaEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 700_000_000.0, "美國哥吉拉 (MonsterVerse Godzilla)", BossEvent.BossBarColor.BLUE);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.isChargingBurning) {
this.setDeltaMovement(Vec3.ZERO);
this.chargeTicks++;
if (this.chargeTicks >= 400) {
BurningGodzillaEntity burning = new BurningGodzillaEntity(BURNING_GODZILLA.get(), this.level());
burning.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
this.level().addFreshEntity(burning);
this.forceAdminRemove();
}
return;
}
if (this.atomicBreathTicks > 0) {
this.atomicBreathTicks--;
if (this.atomicBreathTicks % 12 == 0) {
Vec3 look = this.getLookAngle();
AABB beamArea = this.getBoundingBox().expandTowards(look.scale(350.0)).inflate(25.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, beamArea)) {
if (e != this) this.dealTitanRuleDamage(e, 65_000_000.0, false);
}
}
return;
}
if (this.skillCooldown > 0) this.skillCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive() && this.skillCooldown <= 0) {
double dist = this.distanceTo(target);
if (dist <= 60.0) {
if (this.random.nextBoolean()) {
this.dealTitanRuleDamage(target, 35_000_000.0, false);
} else {
AABB tailArea = this.getBoundingBox().inflate(TAIL_LENGTH);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, tailArea)) {
if (e != this) {
this.dealTitanRuleDamage(e, 20_000_000.0, false);
double dx = e.getX() - this.getX();
double dz = e.getZ() - this.getZ();
double d = Math.max(0.1, Math.hypot(dx, dz));
e.setDeltaMovement((dx / d) * 55.0, 4.0, (dz / d) * 55.0);
e.hurtMarked = true;
}
}
}
this.skillCooldown = 40;
} else if (dist <= 300.0) {
this.atomicBreathTicks = 140;
this.skillCooldown = 180;
}
}
}
@Override
public boolean applyTitanDamage(double rawDamage, boolean bypassArmor) {
boolean res = super.applyTitanDamage(rawDamage, bypassArmor);
if (!this.isChargingBurning && this.customHealth > 0 && this.customHealth <= this.customMaxHealth * 0.05) {
this.isChargingBurning = true;
this.chargeTicks = 0;
}
return res;
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class BurningGodzillaEntity extends BaseTitanMonster {
public static final float HEIGHT = 235.0F;
public static final float TAIL_LENGTH = 356.0F;
private int shieldTimer = 0;
private int fireBreathTimer = 0;
private int skillCooldown = 0;
public BurningGodzillaEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, Double.MAX_VALUE, "紅蓮哥吉拉 (Burning Godzilla) [∞]", BossEvent.BossBarColor.RED);
this.isInfiniteHealth = true;
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.shieldTimer > 0) {
this.shieldTimer--;
this.damageReduction = 0.30;
if (this.shieldTimer == 200 || this.shieldTimer == 1) {
AABB pulseBox = this.getBoundingBox().inflate(300.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, pulseBox)) {
if (e != this) this.dealTitanRuleDamage(e, 40_000_000_000_000.0, true);
}
this.destroyCylinderToBedrock(this.blockPosition(), 300);
}
} else {
this.damageReduction = 0.0;
}
if (this.fireBreathTimer > 0) {
this.fireBreathTimer--;
if (this.fireBreathTimer % 8 == 0) {
Vec3 look = this.getLookAngle();
Vec3 center = this.position().add(look.scale(220.0));
AABB breathBox = new AABB(center, center).inflate(200.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, breathBox)) {
if (e != this) this.dealTitanRuleDamage(e, 30_000_000_000_000.0, true);
}
this.destroyCylinderToBedrock(BlockPos.containing(center), 200);
}
}
if (this.skillCooldown > 0) this.skillCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive() && this.skillCooldown <= 0) {
switch (this.random.nextInt(4)) {
case 0 -> this.dealTitanRuleDamage(target, 5_000_000_000_000.0, true);
case 1 -> {
AABB tailArea = this.getBoundingBox().inflate(TAIL_LENGTH);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, tailArea)) {
if (e != this) {
this.dealTitanRuleDamage(e, 7_000_000_000_000.0, true);
double dx = e.getX() - this.getX();
double dz = e.getZ() - this.getZ();
double d = Math.max(0.1, Math.hypot(dx, dz));
e.setDeltaMovement((dx / d) * 55.0, 4.0, (dz / d) * 55.0);
e.hurtMarked = true;
}
}
}
case 2 -> this.shieldTimer = 400;
case 3 -> this.fireBreathTimer = 160;
}
this.skillCooldown = 100;
}
}
@Override
protected void onTitanDeath() {}
}
public static class JapaneseGodzillaEntity extends BaseTitanMonster {
public static final float HEIGHT = 108.0F;
public static final float TAIL_LENGTH = 132.0F;
private boolean isChargingBeam = false;
private int chargeTicks = 0;
private int firingTicks = 0;
public JapaneseGodzillaEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 100_000_000.0, "日本哥吉拉 (Japanese Godzilla)", BossEvent.BossBarColor.PURPLE);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.isChargingBeam) {
this.damageReduction = 0.85;
this.setDeltaMovement(Vec3.ZERO);
this.chargeTicks++;
if (this.chargeTicks >= 240) {
this.isChargingBeam = false;
this.damageReduction = 0.0;
this.firingTicks = 20;
}
return;
}
if (this.firingTicks > 0) {
if (this.firingTicks == 10 || this.firingTicks == 1) {
Vec3 look = this.getLookAngle();
AABB laserArea = this.getBoundingBox().expandTowards(look.scale(500.0)).inflate(20.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, laserArea)) {
if (e != this) this.dealTitanRuleDamage(e, 10_000_000_000.0, false);
}
}
this.firingTicks--;
return;
}
LivingEntity target = this.getTarget();
if (target != null && target.isAlive()) {
double dist = this.distanceTo(target);
if (dist <= 50.0) {
this.dealTitanRuleDamage(target, 5_000_000.0, false);
} else if (dist <= 400.0) {
this.isChargingBeam = true;
this.chargeTicks = 0;
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class SpaceGodzillaEntity extends BaseTitanMonster {
public static final float HEIGHT = 10000.0F;
public static final float TAIL_LENGTH = 16500.0F;
private int spaceBreathTicks = 0;
private int skillCooldown = 0;
public SpaceGodzillaEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 999_000_000_000_000.0, "太空哥吉拉 (SpaceGodzilla)", BossEvent.BossBarColor.PINK);
this.damageReduction = 0.99;
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.spaceBreathTicks > 0) {
this.spaceBreathTicks--;
if (this.spaceBreathTicks % 20 == 0) {
LivingEntity target = this.getTarget();
if (target != null) {
AABB orbitalBeam = target.getBoundingBox().inflate(80.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, orbitalBeam)) {
if (e != this) this.dealTitanRuleDamage(e, 300_000_000.0, false);
}
}
}
return;
}
if (this.skillCooldown > 0) this.skillCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive() && this.skillCooldown <= 0) {
if (this.distanceTo(target) <= 300.0) {
this.dealTitanRuleDamage(target, 50_000_000.0, false);
this.skillCooldown = 30;
} else {
this.spaceBreathTicks = 240;
this.skillCooldown = 300;
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class KingGhidorahEntity extends BaseTitanMonster {
public static final float HEIGHT = 300.0F;
public static final float WINGSPAN = 700.0F;
public static final float TAIL_LENGTH = 250.0F;
private int lightningBeamTicks = 0;
private int skillCooldown = 0;
public KingGhidorahEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 4_000_000_000.0, "王者基多拉 (King Ghidorah)", BossEvent.BossBarColor.YELLOW);
this.setNoGravity(true);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive()) {
Vec3 flyDir = target.position().add(0, 80.0, 0).subtract(this.position()).normalize();
this.setDeltaMovement(flyDir.scale(1.8));
}
if (this.lightningBeamTicks > 0) {
this.lightningBeamTicks--;
if (target != null) {
double targetHp = (target instanceof BaseTitanMonster t) ? t.customHealth : target.getHealth();
double singleHeadTickDmg = 90_000_000.0 * 2.5;
if (targetHp > 2_000_000_000.0) {
this.dealTitanRuleDamage(target, singleHeadTickDmg * 3.0, false);
} else {
this.dealTitanRuleDamage(target, singleHeadTickDmg, false);
List nearby = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(300.0), e -> e != this && e != target);
for (int i = 0; i < Math.min(2, nearby.size()); i++) {
this.dealTitanRuleDamage(nearby.get(i), singleHeadTickDmg, false);
}
}
}
return;
}
if (this.skillCooldown > 0) this.skillCooldown--;
if (target != null && target.isAlive() && this.skillCooldown <= 0) {
double dist = this.distanceTo(target);
if (dist <= 90.0) {
this.dealTitanRuleDamage(target, 20_000_000.0, false);
this.skillCooldown = 25;
} else if (dist <= 500.0) {
this.lightningBeamTicks = 600;
this.skillCooldown = 700;
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class MechagodzillaEntity extends BaseTitanMonster {
public static final float HEIGHT = 132.0F;
public static final float TAIL_LENGTH = 200.0F;
private int protonScreamTicks = 0;
private int skillCooldown = 0;
public MechagodzillaEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 10_000_000_000.0, "機械哥吉拉 (Mechagodzilla)", BossEvent.BossBarColor.WHITE);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.protonScreamTicks > 0) {
this.protonScreamTicks--;
if (this.protonScreamTicks % 5 == 0) {
Vec3 look = this.getLookAngle();
AABB beamBox = this.getBoundingBox().expandTowards(look.scale(400.0)).inflate(22.0);
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, beamBox)) {
if (e != this) this.dealTitanRuleDamage(e, 750_000_000.0, false);
}
}
return;
}
if (this.skillCooldown > 0) this.skillCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive() && this.skillCooldown <= 0) {
double dist = this.distanceTo(target);
if (dist <= 70.0) {
this.dealTitanRuleDamage(target, 500_000_000.0, false);
this.skillCooldown = 25;
} else if (dist <= 350.0) {
if (this.random.nextBoolean()) {
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(40.0))) {
if (e != this) this.dealTitanRuleDamage(e, 400_000_000.0, false);
}
this.destroyCylinderToBedrock(target.blockPosition(), 35);
this.skillCooldown = 80;
} else {
this.protonScreamTicks = 100;
this.skillCooldown = 140;
}
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class MothraEntity extends BaseTitanMonster {
public static final float HEIGHT = 72.0F;
public static final float WINGSPAN = 244.0F;
public static final double BLOCKS_PER_TICK = 2300.0;
private static class ScytheAfterimage {
Vec3 pos;
int lifeTicks;
ScytheAfterimage(Vec3 pos, int lifeTicks) { this.pos = pos; this.lifeTicks = lifeTicks; }
}
private final List afterimages = new ArrayList<>();
private int webCooldown = 0;
public MothraEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 1_000_000_000.0, "摩斯拉 (Mothra - 聖光女王)", BossEvent.BossBarColor.PINK);
this.setNoGravity(true);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
Iterator it = this.afterimages.iterator();
while (it.hasNext()) {
ScytheAfterimage img = it.next();
img.lifeTicks--;
if (img.lifeTicks % 4 == 0) {
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(img.pos, img.pos).inflate(85.0))) {
if (e != this) this.dealTitanRuleDamage(e, 13_000_000.0, false);
}
}
if (img.lifeTicks <= 0) it.remove();
}
if (this.webCooldown > 0) this.webCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive()) {
if (this.webCooldown <= 0) {
double radius = 150.0;
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(radius))) {
if (e != this && e.distanceToSqr(target) <= radius * radius) {
this.dealTitanRuleDamage(e, 300_000.0, false);
e.setDeltaMovement(0.0, -2.0, 0.0);
e.hurtMarked = true;
}
}
this.webCooldown = 160;
}
if (this.tickCount % 4 == 0) {
Vec3 start = this.position();
Vec3 offset = new Vec3((this.random.nextDouble() - 0.5) * 400, 30 + this.random.nextDouble() * 80, (this.random.nextDouble() - 0.5) * 400);
Vec3 dest = target.position().add(offset);
Vec3 dir = dest.subtract(start).normalize();
Vec3 end = start.add(dir.scale(Math.min(BLOCKS_PER_TICK, start.distanceTo(dest) + 300)));
double dist = start.distanceTo(end);
for (double d = 0; d <= dist; d += 120.0) {
Vec3 shadow = start.add(dir.scale(d));
this.afterimages.add(new ScytheAfterimage(shadow, 30));
if (this.level() instanceof ServerLevel sl) {
sl.sendParticles(ParticleTypes.END_ROD, shadow.x, shadow.y + 30, shadow.z, 20, 35.0, 15.0, 35.0, 0.05);
}
}
this.teleportTo(end.x, Math.max(80.0, end.y), end.z);
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
public static class RodanEntity extends BaseTitanMonster {
public static final float HEIGHT = 55.0F;
public static final float WINGSPAN = 265.0F;
private int biteCooldown = 0;
public RodanEntity(EntityType<? extends PathfinderMob> type, Level level) {
super(type, level, 86_000_000.0, "拉頓 (Rodan - 火之惡魔)", BossEvent.BossBarColor.GOLD);
this.setNoGravity(true);
}
@Override
public void tick() {
super.tick();
if (this.level().isClientSide) return;
if (this.tickCount % 20 == 0) {
for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(180.0))) {
if (e != this) {
this.dealTitanRuleDamage(e, 2_500_000.0, false);
double dx = e.getX() - this.getX();
double dz = e.getZ() - this.getZ();
double d = Math.max(0.1, Math.hypot(dx, dz));
e.setDeltaMovement((dx / d) * 4.5, 1.8, (dz / d) * 4.5);
e.hurtMarked = true;
}
}
}
if (this.biteCooldown > 0) this.biteCooldown--;
LivingEntity target = this.getTarget();
if (target != null && target.isAlive()) {
Vec3 flyDir = target.position().add(0, 25.0, 0).subtract(this.position()).normalize();
this.setDeltaMovement(flyDir.scale(2.8));
if (this.distanceTo(target) <= 65.0 && this.biteCooldown <= 0) {
this.dealTitanRuleDamage(target, 1_000_000.0, false);
this.biteCooldown = 20;
}
}
}
@Override
protected void onTitanDeath() {
this.forceAdminRemove();
}
}
}

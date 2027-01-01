package com.timofey.supernatural;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class HunterEntity extends TamableAnimal implements RangedAttackMob {

    public HunterEntity(EntityType<? extends HunterEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    private boolean isSam() {
        return getType() == SupernaturalMod.SAM.get();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        // getType() уже известен в момент вызова registerGoals
        if (isSam()) {
            goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 25, 15.0F));
        } else {
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        }
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.15, 6.0F, 2.0F, false));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, this::isPrey));
    }

    // На кого охотятся сами. Нейтральных не трогают, крипера берёт только Сэм из лука.
    private boolean isPrey(LivingEntity target) {
        if (!(target instanceof Enemy)) return false;
        if (target instanceof EnderMan || target instanceof ZombifiedPiglin) return false;
        return isSam() || !(target instanceof Creeper);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        Arrow arrow = new Arrow(level(), this);
        double dx = target.getX() - getX();
        double dy = target.getY(0.33) - arrow.getY();
        double dz = target.getZ() - getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + flat * 0.2, dz, 1.6F, 2.0F);
        arrow.setBaseDamage(3.5);
        level().addFreshEntity(arrow);
    }

    // ПКМ: первый раз - позвать с собой, дальше - "жди здесь" / "за мной"
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (isTame() && !isOwnedBy(player)) return InteractionResult.PASS;
        if (!level().isClientSide) {
            String key;
            if (!isTame()) {
                tame(player);
                key = "join";
            } else {
                boolean wait = !isOrderedToSit();
                setOrderedToSit(wait);
                setTarget(null);
                getNavigation().stop();
                key = wait ? "wait" : "follow";
            }
            player.sendSystemMessage(Component.translatable("message.supernatural." + key, getDisplayName()));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player) return false;
        return super.hurt(source, amount);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!level().isClientSide && tickCount % 40 == 0) heal(1.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(isSam() ? Items.BOW : Items.IRON_SWORD));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public boolean shouldShowName() {
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }
}

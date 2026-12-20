package com.example.rpar;

import java.util.EnumSet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * recruit ที่ตกลงมาเกิน deployFallDistance บล็อก (ค่าเริ่มต้น 10) กางร่ม createclothes:parachute ที่อยู่ในช่องใดก็ได้ของตัวเอง
 * เบา: canUse เช็กแค่ onGround กับ fallDistance (อ่านฟิลด์ 2 ตัว) ก่อน ค้นกระเป๋าเฉพาะตอนตกเกินระยะเท่านั้น
 * และลองใหม่ไม่ถี่ (ไม่มีร่ม = ลองใหม่ทุก 20 tick) ไม่ล็อกแฟล็กใด จึงไม่ขัดกับ goal อื่น
 */
public class ParachuteGoal extends Goal {

    private final PathfinderMob mob;
    private long nextTry;

    public ParachuteGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        if (mob.onGround() || mob.fallDistance < Config.deployDistance()) return false;
        if (mob.isInWater() || mob.isPassenger() || mob.isFallFlying()) return false;
        return mob.level().getGameTime() >= nextTry;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (!(mob.level() instanceof ServerLevel level)) return;
        boolean ok = Parachutes.deploy(mob, level);
        nextTry = level.getGameTime() + (ok ? 100 : 20);
    }
}

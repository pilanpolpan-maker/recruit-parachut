package com.example.rpar;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * ตัวช่วยใช้ร่ม createclothes:parachute กับ recruit
 * ร่มเดิมผูกกับผู้เล่น: ParachuteItem.use() รับ Player, ParachuteEntity ตรวจ inventory ของผู้เล่นเท่านั้น
 * ที่นี่เลียนแบบ use() ให้ recruit และให้ ParachuteEntity มองเห็นร่มที่เปิดอยู่ในตัว recruit (ช่องใดก็ได้)
 */
public final class Parachutes {

    private static final String RECRUIT_CLASS = "com.talhanation.recruits.entities.AbstractRecruitEntity";
    private static final Map<Class<?>, Boolean> RECRUIT_CACHE = new ConcurrentHashMap<>();

    private static final int OPEN = 0;    // ร่มที่เปิดอยู่ (is_open = true)
    private static final int UNUSED = 1;  // ร่มใหม่ที่ยังไม่เคยใช้ (is_used = false และ is_open = false)

    private static boolean resolved;
    private static Item parachuteItem;
    private static EntityType<?> parachuteEntity;
    private static DataComponentType<Boolean> isOpen;
    private static DataComponentType<Boolean> isUsed;

    private Parachutes() {}

    public static boolean isRecruit(Entity e) {
        if (e == null) return false;
        return RECRUIT_CACHE.computeIfAbsent(e.getClass(), c -> {
            for (Class<?> k = c; k != null; k = k.getSuperclass()) {
                if (RECRUIT_CLASS.equals(k.getName())) return true;
            }
            return false;
        });
    }

    @SuppressWarnings("unchecked")
    private static boolean resolve() {
        if (resolved) return parachuteItem != null && parachuteEntity != null && isOpen != null && isUsed != null;
        resolved = true;
        try {
            parachuteItem = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("createclothes:parachute")).orElse(null);
            parachuteEntity = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("createclothes:parachute")).orElse(null);
            isOpen = (DataComponentType<Boolean>) BuiltInRegistries.DATA_COMPONENT_TYPE
                    .getOptional(ResourceLocation.parse("createclothes:is_open")).orElse(null);
            isUsed = (DataComponentType<Boolean>) BuiltInRegistries.DATA_COMPONENT_TYPE
                    .getOptional(ResourceLocation.parse("createclothes:is_used")).orElse(null);
        } catch (Throwable t) {
            Reflect.log("resolve createclothes registry entries", t);
        }
        return parachuteItem != null && parachuteEntity != null && isOpen != null && isUsed != null;
    }

    private static boolean matches(ItemStack s, int mode) {
        if (s.isEmpty() || s.getItem() != parachuteItem) return false;
        boolean open = s.getOrDefault(isOpen, Boolean.FALSE);
        if (mode == OPEN) return open;
        return !open && !s.getOrDefault(isUsed, Boolean.FALSE);
    }

    /** ค้นทุกช่องของ recruit (กระเป๋า + ช่องสวมใส่/ถือทุกช่อง) คืนสแตกแรกที่ตรงเงื่อนไข */
    private static ItemStack scan(Entity e, int mode) {
        if (!(e instanceof LivingEntity living)) return null;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack s = living.getItemBySlot(slot);
            if (matches(s, mode)) return s;
        }
        if (Reflect.call(e, "getInventory") instanceof Container c) {
            int n = c.getContainerSize();
            for (int i = 0; i < n; i++) {
                ItemStack s = c.getItem(i);
                if (matches(s, mode)) return s;
            }
        }
        return null;
    }

    /** ParachuteEntity.hasOpenParachuteInInventory สำหรับ recruit */
    public static boolean hasOpen(Entity recruit) {
        return resolve() && scan(recruit, OPEN) != null;
    }

    /**
     * ParachuteEntity.detach สำหรับ recruit (เลียนแบบของผู้เล่น)
     * ลงถึงพื้น/น้ำ (landed = true): ใช้ร่มที่เปิดอยู่ไป 1 อัน | ถูกตัดกลางทาง (false): ปิดสถานะเปิด
     */
    public static void onDetach(Entity recruit, boolean landed) {
        if (!resolve()) return;
        if (landed) {
            ItemStack s = scan(recruit, OPEN);
            if (s != null) s.shrink(1);
        } else {
            ItemStack s;
            while ((s = scan(recruit, OPEN)) != null) {
                s.set(isOpen, Boolean.FALSE);
            }
        }
    }

    /** กางร่มให้ recruit (เลียนแบบ ParachuteItem.use) คืน true ถ้ากางสำเร็จ */
    public static boolean deploy(Mob recruit, ServerLevel level) {
        if (!resolve()) return false;
        ItemStack stack = scan(recruit, UNUSED);
        if (stack == null) return false;
        if (scan(recruit, OPEN) != null) return false; // มีร่มเปิดอยู่แล้ว

        Entity chute = parachuteEntity.create(level);
        if (chute == null) return false;
        Reflect.call(chute, "setAttached", recruit);
        chute.setPos(recruit.getX(), recruit.getY(), recruit.getZ());

        stack.set(isOpen, Boolean.TRUE);
        stack.set(isUsed, Boolean.TRUE);
        level.addFreshEntity(chute);
        level.playSound(null, recruit.getX(), recruit.getY(), recruit.getZ(),
                SoundEvents.ARMOR_EQUIP_ELYTRA, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }
}

package com.example.rpar.mixin;

import com.example.rpar.Parachutes;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ParachuteEntity (createclothes) ผูกกับผู้เล่น: ทุก tick เช็กว่า "ตัวที่ผูกอยู่" มีร่มที่เปิดอยู่ใน inventory ของผู้เล่นหรือไม่
 * ถ้าไม่ใช่ผู้เล่นจะคืน false แล้วถอดร่มทิ้งทันที และตอนถอด (detach) ก็แคสต์เป็น Player เพื่อเคลียร์/ใช้ร่มจาก inventory
 * ที่นี่ให้ recruit ใช้กลไกเดียวกันได้ โดยตัวอื่นใช้พฤติกรรมเดิมทุกอย่าง
 */
@Mixin(targets = "net.ceoofgoogle.createclothes.entity.ParachuteEntity", remap = false)
public abstract class ParachuteEntityMixin {

    @Shadow
    public abstract Entity getAttached();

    @Shadow
    public abstract void setAttached(Entity entity);

    @Inject(method = "hasOpenParachuteInInventory(Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void rpar$hasOpen(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Parachutes.isRecruit(entity)) {
            cir.setReturnValue(Parachutes.hasOpen(entity));
        }
    }

    @Inject(method = "detach(Z)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void rpar$detach(boolean landed, CallbackInfo ci) {
        Entity attached = getAttached();
        if (attached != null && Parachutes.isRecruit(attached)) {
            Parachutes.onDetach(attached, landed);
            setAttached(null);
            ci.cancel();
        }
    }
}

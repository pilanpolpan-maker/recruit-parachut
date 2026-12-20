package com.example.rpar;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/rpar-common.toml (แก้ได้โดยไม่ต้อง build ใหม่ รีสตาร์ตเกม/เซิร์ฟเวอร์เพื่อให้มีผล) */
public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DEPLOY_FALL_DISTANCE = B
            .comment("recruit กางร่มเมื่อระยะที่ตกลงมา (fallDistance) เกินกี่บล็อก")
            .defineInRange("deployFallDistance", 10.0, 3.0, 100.0);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {}

    public static double deployDistance() {
        try { return DEPLOY_FALL_DISTANCE.get(); } catch (Throwable t) { return 10.0; }
    }
}

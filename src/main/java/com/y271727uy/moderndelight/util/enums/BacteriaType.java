package com.y271727uy.moderndelight.util.enums;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public enum BacteriaType {
    LACTOBACILLUS("lactobacillus", 35, 15, 5000, 20000, 7, 0),
    ACETOBACTER("acetobacter", 32, 10, 3000, 100000, 13, 1),
    YEAST("yeast", 28, 12, 2000, 30000, 7, 2),
    MUCOR("mucor", 25, 5, 4000, 10000, 4, 3),
    ESCHERICHIA("escherichia", 37, 3, 8000, 10000, 4, 4);

    final String name;
    final int optimalTemp;
    final int tolerance;
    final int maxLight;
    final int rawID;
    final int optimalMinCFU;
    final int optimalMaxCFU;

    BacteriaType(String name, int optimalTemp, int tolerance, int optimalMinCFU, int optimalMaxCFU, int maxLight, int rawID) {
        this.name = name;
        this.optimalTemp = optimalTemp;
        this.tolerance = tolerance;
        this.maxLight = maxLight;
        this.rawID = rawID;
        this.optimalMinCFU = optimalMinCFU;
        this.optimalMaxCFU = optimalMaxCFU;
    }

    public String getTranslationKey() {
        return ModernDelightMain.MOD_ID + ".bacteria." + this.name;
    }

    public static boolean checkLight(Level level, BlockPos pos, BacteriaType type) {
        return level.getMaxLocalRawBrightness(pos) <= type.getMaxLight();
    }

    public static BacteriaType getBacteriaFromName(String name) {
        for (BacteriaType b : BacteriaType.values()) {
            if (b.name.equals(name)) return b;
        }
        return null;
    }

    public static BacteriaType getBacteriaFromRawID(int rawID) {
        for (BacteriaType b : BacteriaType.values()) {
            if (b.rawID == rawID) return b;
        }
        return null;
    }

    public boolean isInBestCFU(int cfu) {
        return cfu >= optimalMinCFU && cfu <= optimalMaxCFU;
    }

    public String getName() {
        return name;
    }

    public int getOptimalTemp() {
        return optimalTemp;
    }

    public int getTolerance() {
        return tolerance;
    }

    public int getMaxLight() {
        return maxLight;
    }

    public int getRawID() {
        return rawID;
    }
}

package com.shioh.sengoku.worldgen;

import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class AdjustableBeardBox {
   public final BoundingBox box;
   public final int radius;
   public final float beardStrength;
   public final float carveStrength;
   private final double netStrength;
   private final double radiusSq;
   private final double invRadiusSq;
   private final double invRadius;

   public AdjustableBeardBox(BoundingBox box, int radius, float beardStrength, float carveStrength) {
      this.box = box;
      this.radius = Math.max(1, radius);
      this.beardStrength = beardStrength;
      this.carveStrength = carveStrength;
      this.netStrength = (double)beardStrength - (double)carveStrength;
      this.radiusSq = (double)this.radius * this.radius;
      this.invRadiusSq = 1.0 / this.radiusSq;
      this.invRadius = 1.0 / this.radius;
   }

   public double computeContribution(int x, int y, int z) {
      if (this.netStrength == 0.0) {
         return 0.0;
      }
      int dx = x < this.box.minX() ? this.box.minX() - x : (x > this.box.maxX() ? x - this.box.maxX() : 0);
      int dz = z < this.box.minZ() ? this.box.minZ() - z : (z > this.box.maxZ() ? z - this.box.maxZ() : 0);
      double horizontalFactor;
      if (dx > 0 || dz > 0) {
         if (dx > this.radius || dz > this.radius) {
            return 0.0;
         }

         double outsideDistanceSq = (double)dx * dx + (double)dz * dz;
         if (outsideDistanceSq >= this.radiusSq) {
            return 0.0;
         }

         horizontalFactor = Math.exp(-outsideDistanceSq * this.invRadiusSq * 4.0);
      } else {
         int distanceToEdge = Math.min(Math.min(x - this.box.minX(), this.box.maxX() - x), Math.min(z - this.box.minZ(), this.box.maxZ() - z));
         double interiorT = Math.min(1.0, (double)distanceToEdge * this.invRadius);
         horizontalFactor = Math.exp(-interiorT * interiorT * 2.0);
      }

      int verticalDelta = Math.abs(y - this.box.maxY());
      double verticalFalloff = Math.exp(-verticalDelta * 0.2);
      return this.netStrength * horizontalFactor * verticalFalloff;
   }
}

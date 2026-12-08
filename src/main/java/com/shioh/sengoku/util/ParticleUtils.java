package com.shioh.sengoku.util;

import com.shioh.sengoku.registry.ParticleRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ParticleUtils {
   public static void spawnBlockParticle(Player player) {
      if (player.level().isClientSide()) {
         Vec3 camPos = Minecraft.getInstance().gameRenderer.mainCamera().position();
         Vec3 look = player.getLookAngle();
         Vec3 up = new Vec3(0.0, 1.0, 0.0);
         Vec3 right = look.cross(up).normalize();
         boolean leftHand = player.getMainArm() == HumanoidArm.LEFT;
         double sideOffset = leftHand ? -0.4 : 0.4;
         double forwardDist = 1.8;
         double x = camPos.x + look.x * forwardDist + right.x * sideOffset;
         double y = camPos.y + look.y * forwardDist;
         double z = camPos.z + look.z * forwardDist + right.z * sideOffset;
         player.level().addParticle(ParticleRegistry.BLOCK_PARTICLE, x, y, z, 0.0, 0.0, 0.0);
      }
   }
}

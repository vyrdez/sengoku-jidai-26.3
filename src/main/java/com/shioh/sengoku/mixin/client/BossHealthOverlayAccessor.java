package com.shioh.sengoku.mixin.client;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(BossHealthOverlay.class)
public interface BossHealthOverlayAccessor {
   @Accessor("events")
   Map<UUID, LerpingBossEvent> sengoku$getEvents();
}

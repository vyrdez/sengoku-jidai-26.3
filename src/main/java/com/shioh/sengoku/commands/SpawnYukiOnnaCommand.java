package com.shioh.sengoku.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class SpawnYukiOnnaCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spawnyukionna").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
            .executes(SpawnYukiOnnaCommand::execute)
      );
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      if (source.getEntity() instanceof ServerPlayer player) {
         ServerLevel var8 = source.getLevel();
         BlockPos executorPos = player.blockPosition();
         int surfaceY = var8.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, executorPos.getX(), executorPos.getZ());
         BlockPos spawnPos = new BlockPos(executorPos.getX(), surfaceY, executorPos.getZ());
         int spawned = YukiOnnaPatrolSpawner.INSTANCE.forceSpawnPatrol(var8, spawnPos, var8.random);
         if (spawned > 0) {
            source.sendSuccess(() -> Component.literal("§bYuki Onna spawn triggered successfully. Look around for her..."), true);
            return 1;
         } else {
            source.sendFailure(Component.literal("§cFailed to spawn Yuki Onna. Make sure you're on the surface."));
            return 0;
         }
      } else {
         source.sendFailure(Component.literal("This command can only be used by players"));
         return 0;
      }
   }
}

package com.shioh.sengoku.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.shioh.sengoku.entity.ai.KuchisakaOnnaPatrolSpawner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class SpawnKuchisakeOnnaCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spawnkuchisakeonna").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
            .executes(SpawnKuchisakeOnnaCommand::execute)
      );
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      if (source.getLevel() instanceof ServerLevel level) {
         BlockPos executorPos = BlockPos.containing(source.getPosition());
         BlockPos spawnPos = executorPos.offset(10, 0, 0);
         int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ());
         spawnPos = new BlockPos(spawnPos.getX(), surfaceY, spawnPos.getZ());
         int spawned = KuchisakaOnnaPatrolSpawner.INSTANCE.forceSpawnPatrol(level, spawnPos, level.random);
         if (spawned > 0) {
            source.sendSuccess(() -> Component.literal("Spawned a kuchisake-onna patrol with " + spawned + " members!"), true);
            return 1;
         } else {
            source.sendFailure(Component.literal("Failed to spawn kuchisake-onna patrol - invalid location"));
            return 0;
         }
      } else {
         source.sendFailure(Component.literal("This command can only be used in a server world"));
         return 0;
      }
   }
}

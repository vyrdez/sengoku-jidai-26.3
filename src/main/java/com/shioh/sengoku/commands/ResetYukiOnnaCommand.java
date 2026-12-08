package com.shioh.sengoku.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class ResetYukiOnnaCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("resetyuki").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
            .executes(ResetYukiOnnaCommand::execute)
      );
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      if (source.getEntity() instanceof ServerPlayer player) {
         ServerLevel var4 = source.getLevel();
         YukiOnnaPatrolSpawner.INSTANCE.resetNextAttempt(var4);
         source.sendSuccess(() -> Component.literal("Yuki Onna spawn timer reset; next attempt allowed immediately."), true);
         return 1;
      } else {
         source.sendFailure(Component.literal("This command must be run by a player"));
         return 0;
      }
   }
}

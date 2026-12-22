package com.echohunter.command;

import com.echohunter.EchoHunterMod;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class EchoHuntCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess access,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("echohunt")
                .then(CommandManager.literal("start")
                        .then(CommandManager.argument("hunter", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity hunter = EntityArgumentType.getPlayer(ctx, "hunter");
                                    EchoHunterMod.setHunter(ctx.getSource().getServer(), hunter);
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("§b[Эхо-Охотник] §fОхотником назначен §e" + hunter.getName().getString()
                                                    + "§f! Мир для него чёрный с белой обводкой, шум возвращает цвет."), true);
                                    return 1;
                                })))
                .then(CommandManager.literal("test")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            EchoHunterMod.setHunter(ctx.getSource().getServer(), player);
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("§b[Эхо-Охотник] §fРежим охотника включён на тебе! Нажми §eG§f для хлопка-волны."), false);
                            return 1;
                        }))
                .then(CommandManager.literal("stop")
                        .executes(ctx -> {
                            EchoHunterMod.stopGame(ctx.getSource().getServer());
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("§b[Эхо-Охотник] §fИгра остановлена. Всем возвращён обычный цветной обзор."), true);
                            return 1;
                        }))
                .then(CommandManager.literal("pulse")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            EchoHunterMod.sendWaveToHunter(
                                    ctx.getSource().getServer(),
                                    player.getX(), player.getY() + 1.0, player.getZ(),
                                    1.0f, 0.22f, 0.75f, 0.98f
                            );
                            return 1;
                        }))
        );
    }
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.EntityArgument
 *  net.minecraft.commands.arguments.ResourceLocationArgument
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 */
package com.libromx.server;

import com.libromx.data.Entry;
import com.libromx.server.Actions;
import com.libromx.server.QuestLogic;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class BookCommands {
    private BookCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"libromx").requires(src -> src.hasPermission(2))).then(Commands.literal((String)"aviso").then(Commands.argument((String)"texto", (ArgumentType)StringArgumentType.greedyString()).executes(c -> {
            Entry e = new Entry();
            e.title = StringArgumentType.getString(c, (String)"texto");
            return Actions.add(((CommandSourceStack)c.getSource()).getServer(), 1, e) ? 1 : 0;
        })))).then(Commands.literal((String)"craft").then(Commands.argument((String)"item", (ArgumentType)ResourceLocationArgument.id()).executes(c -> {
            String err = Actions.addCraft(((CommandSourceStack)c.getSource()).getServer(), ResourceLocationArgument.getId(c, (String)"item").toString());
            if (err != null) {
                ((CommandSourceStack)c.getSource()).sendFailure((Component)Component.literal((String)err));
                return 0;
            }
            ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal((String)"Receta agregada al libro."), true);
            return 1;
        })))).then(((LiteralArgumentBuilder)Commands.literal((String)"dificultad").then(Commands.literal((String)"nueva").then(Commands.argument((String)"base", (ArgumentType)StringArgumentType.word()).then(Commands.argument((String)"titulo", (ArgumentType)StringArgumentType.greedyString()).executes(c -> {
            Entry e = new Entry();
            e.base = StringArgumentType.getString(c, (String)"base");
            e.title = StringArgumentType.getString(c, (String)"titulo");
            return Actions.add(((CommandSourceStack)c.getSource()).getServer(), 2, e) ? 1 : 0;
        }))))).then(Commands.literal((String)"aplicar").then(Commands.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1)).executes(c -> Actions.applyDifficulty(((CommandSourceStack)c.getSource()).getServer(), IntegerArgumentType.getInteger(c, (String)"n") - 1) ? 1 : 0))))).then(Commands.literal((String)"quitar").then(Commands.argument((String)"libro", (ArgumentType)StringArgumentType.word()).then(Commands.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1)).executes(c -> {
            String b = StringArgumentType.getString(c, (String)"libro");
            int n = IntegerArgumentType.getInteger(c, (String)"n") - 1;
            switch (b) {
                case "crafteos": {
                    return Actions.remove(((CommandSourceStack)c.getSource()).getServer(), 0, n) ? 1 : 0;
                }
                case "avisos": {
                    return Actions.remove(((CommandSourceStack)c.getSource()).getServer(), 1, n) ? 1 : 0;
                }
                case "dificultades": {
                    return Actions.remove(((CommandSourceStack)c.getSource()).getServer(), 2, n) ? 1 : 0;
                }
            }
            ((CommandSourceStack)c.getSource()).sendFailure((Component)Component.literal((String)"Libro: crafteos, avisos o dificultades."));
            return 0;
        }))))).then(((LiteralArgumentBuilder)Commands.literal((String)"mision").then(Commands.literal((String)"reiniciar").then(Commands.argument((String)"jugadores", (ArgumentType)EntityArgument.players()).executes(c -> {
            int n = 0;
            for (ServerPlayer p : EntityArgument.getPlayers(c, (String)"jugadores")) {
                QuestLogic.reset(p);
                ++n;
            }
            int count = n;
            ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal((String)("Progreso de misiones reiniciado para " + count + " jugador(es).")), true);
            return n;
        })))).then(Commands.literal((String)"completar").then(Commands.argument((String)"jugador", (ArgumentType)EntityArgument.player()).then(Commands.argument((String)"id", (ArgumentType)StringArgumentType.word()).executes(c -> {
            ServerPlayer p = EntityArgument.getPlayer(c, (String)"jugador");
            boolean ok = QuestLogic.forceComplete(p, StringArgumentType.getString(c, (String)"id"));
            if (!ok) {
                ((CommandSourceStack)c.getSource()).sendFailure((Component)Component.literal((String)"No existe esa misi\u00f3n (usa el id que aparece en libromx.json)."));
            }
            return ok ? 1 : 0;
        }))))));
    }
}


/*
 * Copyright 2026 廖浩龙
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aliaohaolong.slotschecker.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.aliaohaolong.slotschecker.AccessMode;
import io.github.aliaohaolong.slotschecker.SlotType;
import io.github.aliaohaolong.slotschecker.SlotsChecker;
import io.github.aliaohaolong.slotschecker.inventory.MappedInventory;
import io.github.aliaohaolong.slotschecker.screen.SlotsCheckerScreenHandler;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.permission.Permission;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * <h3>SlotsCheckerCommand</h3>
 *
 * <p>构造命令</p>
 */
public class SlotsCheckerCommand {

    private static final Permission PERMISSION_VIEW = DefaultPermissions.GAMEMASTERS;
    private static final Permission PERMISSION_EDIT = DefaultPermissions.OWNERS;

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal(SlotsChecker.MOD_ID)
                        .requires(source -> source.getPermissions().hasPermission(PERMISSION_VIEW))
                        .then(buildSubCommand(SlotType.ARMOR))
                        .then(buildSubCommand(SlotType.ENDER))
                        .then(buildSubCommand(SlotType.HOTBAR))
                        .then(buildSubCommand(SlotType.INVENTORY))
                        .then(buildSubCommand(SlotType.OFFHAND))
        );
    }

    private static ArgumentBuilder<ServerCommandSource, ?> buildSubCommand(SlotType slotType) {
        return CommandManager.literal(slotType.name)
                .then(CommandManager.argument("player", EntityArgumentType.player())
                        .executes(context -> execute(context, slotType, AccessMode.VIEW))
                        .then(CommandManager.literal("view")
                                .executes(context -> execute(context, slotType, AccessMode.VIEW))
                        )
                        .then(CommandManager.literal("edit")
                                .requires(source -> source.getPermissions().hasPermission(PERMISSION_EDIT))
                                .executes(context -> execute(context, slotType, AccessMode.EDIT))
                        )
                );
    }

    private static int execute(CommandContext<ServerCommandSource> context, SlotType slotType, AccessMode accessMode) throws CommandSyntaxException {
        ServerPlayerEntity source = context.getSource().getPlayerOrThrow();
        ServerPlayerEntity target = context.getArgument("player", EntitySelector.class).getPlayer(context.getSource());

        switch (slotType) {
            case ARMOR, HOTBAR, INVENTORY, OFFHAND -> source.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inv, player) -> new SlotsCheckerScreenHandler(slotType, syncId, inv, new MappedInventory(target.getInventory(), slotType), target.getUuid(), accessMode),
                    Text.translatable("container.slots-checker." + slotType.name + "." + accessMode.name, target.getName())
            ));
            case ENDER -> source.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inv, player) -> new SlotsCheckerScreenHandler(slotType, syncId, inv, new MappedInventory(target.getEnderChestInventory(), slotType), target.getUuid(), accessMode),
                    Text.translatable("container.slots-checker." + slotType.name + "." + accessMode.name, target.getName())
            ));
        }

        return 1;
    }

}

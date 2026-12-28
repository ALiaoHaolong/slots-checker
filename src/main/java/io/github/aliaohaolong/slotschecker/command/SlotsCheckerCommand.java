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
import io.github.aliaohaolong.slotschecker.container.MappedContainer;
import io.github.aliaohaolong.slotschecker.screen.SlotsCheckerMenu;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.world.SimpleMenuProvider;

/**
 * <h3>SlotsCheckerCommand</h3>
 *
 * <p>构造命令</p>
 */
public class SlotsCheckerCommand {

    private static final PermissionCheck PERMISSION_VIEW = CommandPermissionLevels.LEVEL_GAMEMASTERS;
    private static final PermissionCheck PERMISSION_EDIT = CommandPermissionLevels.LEVEL_OWNERS;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(SlotsChecker.MOD_ID)
                        .requires(Commands.hasPermission(PERMISSION_VIEW))
                        .then(buildSubCommand(SlotType.ARMOR))
                        .then(buildSubCommand(SlotType.ENDER))
                        .then(buildSubCommand(SlotType.HOTBAR))
                        .then(buildSubCommand(SlotType.INVENTORY))
                        .then(buildSubCommand(SlotType.OFFHAND))
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> buildSubCommand(SlotType slotType) {
        return Commands.literal(slotType.name)
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> execute(context, slotType, AccessMode.VIEW))
                        .then(Commands.literal("view")
                                .executes(context -> execute(context, slotType, AccessMode.VIEW))
                        )
                        .then(Commands.literal("edit")
                                .requires(Commands.hasPermission(PERMISSION_EDIT))
                                .executes(context -> execute(context, slotType, AccessMode.EDIT))
                        )
                );
    }

    private static int execute(CommandContext<CommandSourceStack> context, SlotType slotType, AccessMode accessMode) throws CommandSyntaxException {
        ServerPlayer source = context.getSource().getPlayerOrException();
        ServerPlayer target = context.getArgument("player", EntitySelector.class).findSinglePlayer(context.getSource());

        switch (slotType) {
            case ARMOR, HOTBAR, INVENTORY, OFFHAND -> source.openMenu(new SimpleMenuProvider(
                    (syncId, inv, _) -> new SlotsCheckerMenu(slotType, syncId, inv, new MappedContainer(target.getInventory(), slotType), target.getUUID(), accessMode),
                    Component.translatable("container.slots-checker." + slotType.name + "." + accessMode.name, target.getName())
            ));
            case ENDER -> source.openMenu(new SimpleMenuProvider(
                    (syncId, inv, _) -> new SlotsCheckerMenu(slotType, syncId, inv, new MappedContainer(target.getEnderChestInventory(), slotType), target.getUUID(), accessMode),
                    Component.translatable("container.slots-checker." + slotType.name + "." + accessMode.name, target.getName())
            ));
        }

        return 1;
    }

}

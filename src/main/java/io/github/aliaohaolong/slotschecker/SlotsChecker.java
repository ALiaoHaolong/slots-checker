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

package io.github.aliaohaolong.slotschecker;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.aliaohaolong.slotschecker.container.MappedContainer;
import io.github.aliaohaolong.slotschecker.screen.SlotsCheckerMenu;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.world.SimpleMenuProvider;

/**
 * <h3>SlotsChecker</h3>
 *
 * <p>注册命令，注册事件监听。</p>
 */
@SuppressWarnings("unused")
public class SlotsChecker implements ModInitializer {

    public static final String MOD_ID = "slots-checker";

    private static final PermissionCheck PERMISSION_VIEW = CommandPermissionLevels.LEVEL_GAMEMASTERS;
    private static final PermissionCheck PERMISSION_EDIT = CommandPermissionLevels.LEVEL_OWNERS;

    public static MinecraftServer server;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> SlotsChecker.server = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SlotsChecker.server = null);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                Commands.literal(MOD_ID)
                        .requires(Commands.hasPermission(PERMISSION_VIEW))
                        .then(buildSubCommand(SlotType.ARMOR))
                        .then(buildSubCommand(SlotType.ENDER))
                        .then(buildSubCommand(SlotType.HOTBAR))
                        .then(buildSubCommand(SlotType.INVENTORY))
                        .then(buildSubCommand(SlotType.OFFHAND))
        ));

        ServerPlayerEvents.AFTER_RESPAWN.register(((oldPlayer, newPlayer, alive) -> {
            // 遍历玩家
            for (ServerPlayer serverPlayer : server.getPlayerList().getPlayers())
                // 如果 serverPlayer 是观察者
                if (serverPlayer.containerMenu instanceof SlotsCheckerMenu slotsCheckerMenu)
                    // 如果 serverPlayer 观察的对象是当前重生的玩家
                    if (slotsCheckerMenu.getTargetUUID().equals(newPlayer.getUUID()))
                        // 如果正在观察的是非 ender 槽位
                        if (slotsCheckerMenu.getContainer() instanceof MappedContainer mappedContainer && mappedContainer.getSlotType() != SlotType.ENDER)
                            // 更新 inventory 绑定（重生时，旧玩家实体被丢弃，需要换绑至新玩家实体）
                            mappedContainer.setContainer(newPlayer.getInventory());
        }));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> buildSubCommand(SlotType slotType) {
        return Commands.literal(slotType.commandName)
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
                    (syncId, inv, player) -> new SlotsCheckerMenu(slotType, syncId, inv, new MappedContainer(target.getInventory(), slotType), target.getUUID(), accessMode),
                    Component.translatable("container.slots-checker." + slotType.commandName + "." + accessMode.suffix, target.getName())
            ));
            case ENDER -> source.openMenu(new SimpleMenuProvider(
                    (syncId, inv, player) -> new SlotsCheckerMenu(slotType, syncId, inv, new MappedContainer(target.getEnderChestInventory(), slotType), target.getUUID(), accessMode),
                    Component.translatable("container.slots-checker." + slotType.commandName + "." + accessMode.suffix, target.getName())
            ));
        }

        return 1;
    }

}

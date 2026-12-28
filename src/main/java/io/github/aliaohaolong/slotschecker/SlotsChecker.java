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
import io.github.aliaohaolong.slotschecker.inventory.MappedInventory;
import io.github.aliaohaolong.slotschecker.screen.SlotsCheckerScreenHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.permission.Permission;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * <h3>SlotsChecker</h3>
 *
 * <p>注册命令，注册事件监听。</p>
 */
public class SlotsChecker implements ModInitializer {

    public static final String MOD_ID = "slots-checker";

    private static final Permission PERMISSION_VIEW = DefaultPermissions.GAMEMASTERS;
    private static final Permission PERMISSION_EDIT = DefaultPermissions.OWNERS;

    public static MinecraftServer server;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> SlotsChecker.server = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SlotsChecker.server = null);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal(MOD_ID)
                        .requires(source -> source.getPermissions().hasPermission(PERMISSION_VIEW))
                        .then(buildSubCommand(SlotType.ARMOR))
                        .then(buildSubCommand(SlotType.ENDER))
                        .then(buildSubCommand(SlotType.HOTBAR))
                        .then(buildSubCommand(SlotType.INVENTORY))
                        .then(buildSubCommand(SlotType.OFFHAND))
        ));

        ServerPlayerEvents.AFTER_RESPAWN.register(((oldPlayer, newPlayer, alive) -> {
            // 遍历玩家
            for (ServerPlayerEntity serverPlayerEntity : server.getPlayerManager().getPlayerList())
                // 如果 serverPlayerEntity 是观察者
                if (serverPlayerEntity.currentScreenHandler instanceof SlotsCheckerScreenHandler slotsCheckerScreenHandler)
                    // 如果 serverPlayerEntity 观察的对象是当前重生的玩家
                    if (slotsCheckerScreenHandler.getTargetUUID().equals(newPlayer.getUuid()))
                        // 如果正在观察的是非 ender 槽位
                        if (slotsCheckerScreenHandler.getInventory() instanceof MappedInventory mappedInventory && mappedInventory.getSlotType() != SlotType.ENDER)
                            // 更新 inventory 绑定（重生时，旧玩家实体被丢弃，需要换绑至新玩家实体）
                            mappedInventory.setInventory(newPlayer.getInventory());
        }));
    }

    private static ArgumentBuilder<ServerCommandSource, ?> buildSubCommand(SlotType slotType) {
        return CommandManager.literal(slotType.commandName)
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
                    Text.translatable("container.slots-checker." + slotType.commandName + "." + accessMode.suffix, target.getName())
            ));
            case ENDER -> source.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inv, player) -> new SlotsCheckerScreenHandler(slotType, syncId, inv, new MappedInventory(target.getEnderChestInventory(), slotType), target.getUuid(), accessMode),
                    Text.translatable("container.slots-checker." + slotType.commandName + "." + accessMode.suffix, target.getName())
            ));
        }

        return 1;
    }

}

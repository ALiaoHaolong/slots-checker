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

import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

public enum SlotType {

    ARMOR(MenuType.GENERIC_9x1, 40, 36, "armor"),
    ENDER(MenuType.GENERIC_9x3, 0, 27, "ender"),
    HOTBAR(MenuType.GENERIC_9x1, 0, 9, "hotbar"),
    INVENTORY(MenuType.GENERIC_9x3, 9, 36, "inventory"),
    OFFHAND(MenuType.GENERIC_9x1, 40, 41, "offhand");

    public final MenuType<ChestMenu> type;
    public final int maxSize;
    public final int start;
    public final int end;
    public final int rows;
    public final String commandName;

    SlotType(MenuType<ChestMenu> type, int start, int end, String commandName) {
        this.type = type;
        this.maxSize = calculateMaxSize(type);
        this.start = start;
        this.end = end;
        this.rows = calculateRows(type);
        this.commandName = commandName;
    }

    private static int calculateMaxSize(MenuType<ChestMenu> menuType) {
        return 9 * calculateRows(menuType);
    }

    private static int calculateRows(MenuType<ChestMenu> menuType) {
        if (menuType == MenuType.GENERIC_9x1) return 1;
        if (menuType == MenuType.GENERIC_9x2) return 2;
        if (menuType == MenuType.GENERIC_9x3) return 3;
        if (menuType == MenuType.GENERIC_9x4) return 4;
        if (menuType == MenuType.GENERIC_9x5) return 5;
        if (menuType == MenuType.GENERIC_9x6) return 6;
        throw new IllegalArgumentException("Unknown screen handler type: " + menuType);
    }

}

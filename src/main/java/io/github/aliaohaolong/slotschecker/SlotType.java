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

import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;

public enum SlotType {

    ARMOR(ScreenHandlerType.GENERIC_9X1, 40, 36, "armor"),
    ENDER(ScreenHandlerType.GENERIC_9X3, 0, 27, "ender"),
    HOTBAR(ScreenHandlerType.GENERIC_9X1, 0, 9, "hotbar"),
    INVENTORY(ScreenHandlerType.GENERIC_9X3, 9, 36, "inventory"),
    OFFHAND(ScreenHandlerType.GENERIC_9X1, 40, 41, "offhand");

    public final ScreenHandlerType<GenericContainerScreenHandler> type;
    public final int maxSize;
    public final int start;
    public final int end;
    public final int rows;
    public final String commandName;

    SlotType(ScreenHandlerType<GenericContainerScreenHandler> type, int start, int end, String commandName) {
        this.type = type;
        this.maxSize = calculateMaxSize(type);
        this.start = start;
        this.end = end;
        this.rows = calculateRows(type);
        this.commandName = commandName;
    }

    private static int calculateMaxSize(ScreenHandlerType<GenericContainerScreenHandler> screenHandlerType) {
        return 9 * calculateRows(screenHandlerType);
    }

    private static int calculateRows(ScreenHandlerType<GenericContainerScreenHandler> screenHandlerType) {
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X1) return 1;
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X2) return 2;
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X3) return 3;
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X4) return 4;
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X5) return 5;
        if (screenHandlerType == ScreenHandlerType.GENERIC_9X6) return 6;
        throw new IllegalArgumentException("Unknown screen handler type: " + screenHandlerType);
    }

}

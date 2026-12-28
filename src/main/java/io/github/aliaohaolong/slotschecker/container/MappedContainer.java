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

package io.github.aliaohaolong.slotschecker.container;

import io.github.aliaohaolong.slotschecker.SlotType;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.stream.IntStream;

/**
 * <h3>MappedContainer</h3>
 *
 * <p>将 Container 的指定范围的槽位映射到 MappedContainer 的槽位。</p>
 */
@SuppressWarnings("unused")
public class MappedContainer implements Container {

    /**
     * 被映射的 Container
     */
    private Container container;

    /**
     * 槽位类型
     */
    private final SlotType slotType;

    /**
     * 此界面的最大槽位数（实际使用时，受 ChestMenu 影响，该值总为 9 的倍数）
     */
    private final int maxSize;

    /**
     * 实际可以使用的槽位数（从左到右，从上到下）
     */
    private final int size;

    /**
     * 是正序映射
     */
    private final boolean isPositiveSequence;

    /**
     * 被映射的 Container 的起始槽位索引
     */
    private final int start;

    /**
     * 被映射的 Container 的结束槽位索引
     */
    private final int end;

    /**
     * <p>映射时，除了可以使用正序映射参数（start > end），还可以使用逆序映射参数（start < end）。</p>
     * <ul>
     *     <li>使用正序参映射数时，被映射区间为 [start, end)</li>
     *     <li>使用逆序映射参数时，被映射区间为 [end, start)</li>
     * </ul>
     *
     * <p>示例：</p>
     * <ul>
     *     <li>当 maxSize = 27, start = 9, end = 36 时，this 的 [0,27) 对应 container 的 [9,36)</li>
     *     <li>当 maxSize = 9, start = 40, end = 36 时，this 的 [0,4) 对应 container 的 [36,40)</li>
     * </ul>
     *
     * @param container {@link #container}
     * @param slotType {@link SlotType}
     */
    public MappedContainer(Container container, SlotType slotType) {
        this.container = container;
        this.slotType = slotType;
        this.maxSize = slotType.maxSize;
        this.size = Math.abs(slotType.end - slotType.start);
        this.isPositiveSequence = slotType.start < slotType.end;
        this.start = slotType.start;
        this.end = slotType.end;

        if (size <= 0)
            throw new IllegalArgumentException("Size must be greater than 0.");
        if (this.maxSize < size)
            throw new IllegalArgumentException("Max size must be greater than or equal to size.");
    }

    /**
     * 此界面的槽位数量
     * @return {@link #maxSize}
     */
    @Override
    public int getContainerSize() {
        return maxSize;
    }

    /**
     * 判断背包是否为空
     * @return 库存是否为空。所有槽位都没有物品时返回 true
     */
    @Override
    public boolean isEmpty() {
        return getForeachStream().allMatch(i -> container.getItem(i).isEmpty());
    }

    /**
     * 获取指定槽位的物品（需要偏移）
     * @param slot 槽位索引
     * @return 指定槽位的 ItemStack
     */
    @Override
    public @NonNull ItemStack getItem(int slot) {
        if (slot >= size)
            return new ItemStack(Items.BARRIER);
        return container.getItem(getOffsetSlotIndex(slot));
    }

    /**
     * 移除指定槽位的指定数量的物品（需要偏移）
     * @param slot 槽位索引
     * @param count 移除的数量
     * @return 被移除的 ItemStack，原槽位物品数量减少
     */
    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        if (slot >= size)
            return ItemStack.EMPTY;
        return container.removeItem(getOffsetSlotIndex(slot), count);
    }

    /**
     * 移除指定槽位的完整 ItemStack（需要偏移）
     * @param slot 槽位索引
     * @return 被移除的 ItemStack，原槽位被清空
     */
    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        if (slot >= size)
            return ItemStack.EMPTY;
        return container.removeItemNoUpdate(getOffsetSlotIndex(slot));
    }

    /**
     * 设置指定槽位的物品（需要偏移）
     * @param slot 槽位索引
     * @param itemStack 设置的物品
     */
    @Override
    public void setItem(int slot, @NonNull ItemStack itemStack) {
        if (slot >= size)
            return;
        container.setItem(getOffsetSlotIndex(slot), itemStack);
    }

    @Override
    public void setChanged() {
        container.setChanged();
    }

    /**
     * 判断玩家是否可以访问这个 Container
     * @param player 玩家
     * @return 玩家是否可以访问这个 Container
     */
    @Override
    public boolean stillValid(@NonNull Player player) {
        return container.stillValid(player);
    }

    /**
     * 清空受此界面影响的槽位
     */
    @Override
    public void clearContent() {
        getForeachStream().forEach(i -> container.setItem(i, ItemStack.EMPTY));
    }

    public void setContainer(Container container) {
        this.container = container;
    }

    public SlotType getSlotType() {
        return slotType;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public int getSize() {
        return size;
    }

    /**
     * 获取一个 IntStream，包含所有受此界面影响的 Container 的原始槽位索引
     * @return 受此界面影响的 Container 的原始槽位索引的 IntStream
     */
    private IntStream getForeachStream() {
        return IntStream.range(isPositiveSequence ? start : end, isPositiveSequence ? end : start);
    }

    /**
     * 根据界面槽位索引获取 Container 的原始槽位索引
     * @param slot 界面槽位索引
     * @return Container 的原始槽位索引
     */
    private int getOffsetSlotIndex(int slot) {
        return isPositiveSequence ? slot + start : start - slot - 1;
    }

}

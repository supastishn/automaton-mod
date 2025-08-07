package com.supastishn.ancientautomatons.screen

import com.supastishn.ancientautomatons.AncientAutomatons
import com.supastishn.ancientautomatons.block.ExcavatorCoreBlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.entity.player.PlayerInventory
import net.minecraft.inventory.Inventory
import net.minecraft.item.ItemStack
import net.minecraft.network.PacketByteBuf
import net.minecraft.screen.ScreenHandler
import net.minecraft.screen.slot.Slot

class ExcavatorCoreScreenHandler(
    syncId: Int,
    playerInventory: PlayerInventory,
    private val inventory: Inventory
) : ScreenHandler(AncientAutomatons.EXCAVATOR_CORE_SCREEN_HANDLER, syncId) {

    constructor(syncId: Int, playerInventory: PlayerInventory, packetByteBuf: PacketByteBuf) : this(
        syncId,
        playerInventory,
        listOfNotNull(playerInventory.player.world.getBlockEntity(packetByteBuf.readBlockPos()) as? ExcavatorCoreBlockEntity).first()
    )

    init {
        // Excavator inventory (9 slots)
        for (y in 0 until 3) {
            for (x in 0 until 3) {
                addSlot(Slot(inventory, x + y * 3, 62 + x * 18, 17 + y * 18))
            }
        }

        // Player inventory
        for (y in 0 until 3) {
            for (x in 0 until 9) {
                addSlot(Slot(playerInventory, x + y * 9 + 9, 8 + x * 18, 84 + y * 18))
            }
        }

        // Player hotbar
        for (i in 0 until 9) {
            addSlot(Slot(playerInventory, i, 8 + i * 18, 142))
        }
    }

    override fun canUse(player: PlayerEntity): Boolean {
        return inventory.canPlayerUse(player)
    }

    override fun transferSlot(player: PlayerEntity, index: Int): ItemStack {
        val slot = slots[index]
        if (!slot.hasStack()) return ItemStack.EMPTY

        val originalStack = slot.stack
        val copyStack = originalStack.copy()

        if (index < 9) {
            // Transfer from block inventory to player inventory
            if (!insertItem(originalStack, 9, 45, true)) {
                return ItemStack.EMPTY
            }
        } else {
            // Transfer from player inventory to block inventory (not allowed for excavator)
            return ItemStack.EMPTY
        }

        if (originalStack.isEmpty) {
            slot.stack = ItemStack.EMPTY
        } else {
            slot.markDirty()
        }

        if (originalStack.count == copyStack.count) {
            return ItemStack.EMPTY
        }

        slot.onTakeItem(player, originalStack)
        return copyStack
    }
}

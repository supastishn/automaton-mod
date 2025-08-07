package com.supastishn.ancientautomatons.screen

import com.supastishn.ancientautomatons.AncientAutomatons
import com.supastishn.ancientautomatons.block.AssemblyCoreBlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.entity.player.PlayerInventory
import net.minecraft.inventory.Inventory
import net.minecraft.item.ItemStack
import net.minecraft.network.PacketByteBuf
import net.minecraft.screen.ScreenHandler
import net.minecraft.screen.slot.Slot

class AssemblyCoreScreenHandler(
    syncId: Int,
    playerInventory: PlayerInventory,
    private val inventory: Inventory
) : ScreenHandler(AncientAutomatons.ASSEMBLY_CORE_SCREEN_HANDLER, syncId) {
    
    constructor(syncId: Int, playerInventory: PlayerInventory, packetByteBuf: PacketByteBuf) : this(
        syncId,
        playerInventory,
        listOfNotNull(playerInventory.player.world.getBlockEntity(packetByteBuf.readBlockPos()) as? AssemblyCoreBlockEntity).first()
    )
    
    init {
        // Input slots (6 slots)
        for (i in 0 until 6) {
            addSlot(Slot(inventory, i, 30 + i * 18, 35))
        }
        
        // Output slot
        addSlot(Slot(inventory, 6, 124, 35) {
            false // Output slot is not insertable
        })
        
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
        
        if (index < 7) {
            // Transfer from block inventory to player inventory
            if (!insertItem(originalStack, 7, 43, true)) {
                return ItemStack.EMPTY
            }
        } else {
            // Transfer from player inventory to block inventory
            if (!insertItem(originalStack, 0, 6, false)) {
                return ItemStack.EMPTY
            }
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

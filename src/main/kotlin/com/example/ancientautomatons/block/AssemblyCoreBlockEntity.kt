package com.example.ancientautomatons.block

import com.example.ancientautomatons.AncientAutomatons
import com.example.ancientautomatons.screen.AssemblyCoreScreenHandler
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.entity.player.PlayerInventory
import net.minecraft.inventory.Inventories
import net.minecraft.inventory.Inventory
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NbtCompound
import net.minecraft.screen.NamedScreenHandlerFactory
import net.minecraft.screen.ScreenHandler
import net.minecraft.text.Text
import net.minecraft.util.collection.DefaultedList
import net.minecraft.util.math.BlockPos

class AssemblyCoreBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
    AssemblyCoreBlock.ASSEMBLY_CORE_BLOCK_ENTITY, pos, state
), Inventory, NamedScreenHandlerFactory {
    
    private val inventory = DefaultedList.ofSize(7, ItemStack.EMPTY) // 6 input slots + 1 output slot
    
    companion object {
        private const val INPUT_SLOTS = 6
        private const val OUTPUT_SLOT = 6
    }
    
    override fun createMenu(syncId: Int, playerInventory: PlayerInventory, player: PlayerEntity): ScreenHandler {
        return AssemblyCoreScreenHandler(syncId, playerInventory, this)
    }
    
    override fun getDisplayName(): Text {
        return Text.literal("Assembly Core")
    }
    
    override fun size(): Int = inventory.size()
    
    override fun isEmpty(): Boolean = inventory.all { it.isEmpty }
    
    override fun getStack(slot: Int): ItemStack = inventory[slot]
    
    override fun removeStack(slot: Int, amount: Int): ItemStack {
        return Inventories.splitStack(inventory, slot, amount)
    }
    
    override fun removeStack(slot: Int): ItemStack {
        return Inventories.removeStack(inventory, slot)
    }
    
    override fun setStack(slot: Int, stack: ItemStack) {
        inventory[slot] = stack
        if (slot != OUTPUT_SLOT && stack.count > maxCountPerStack) {
            stack.count = maxCountPerStack
        }
    }
    
    override fun canPlayerUse(player: PlayerEntity): Boolean {
        return if (world?.getBlockEntity(pos) !== this) false
        else player.squaredDistanceTo(pos.x.toDouble() + 0.5, pos.y.toDouble() + 0.5, pos.z.toDouble() + 0.5) <= 64.0
    }
    
    override fun clear() {
        inventory.clear()
    }
    
    override fun readNbt(nbt: NbtCompound) {
        super.readNbt(nbt)
        Inventories.readNbt(nbt, inventory)
    }
    
    override fun writeNbt(nbt: NbtCompound) {
        super.writeNbt(nbt)
        Inventories.writeNbt(nbt, inventory)
    }
    
    fun tick() {
        // Assembly logic would go here
        if (world?.isClient == false) {
            tryAssembleItem()
        }
    }
    
    private fun tryAssembleItem() {
        // Check if we can assemble a golem part
        val result = getAssemblyResult()
        if (result.isEmpty) return
        
        // Check if output slot is empty or can accept the result
        val outputStack = getStack(OUTPUT_SLOT)
        if (outputStack.isEmpty) {
            setStack(OUTPUT_SLOT, result.copy())
            consumeInputs()
        } else if (ItemStack.areItemsEqual(outputStack, result) && outputStack.count + result.count <= outputStack.maxCount) {
            outputStack.count += result.count
            consumeInputs()
        }
    }
    
    private fun getAssemblyResult(): ItemStack {
        // Check for golem arm recipe
        if (getStack(0).item == AncientAutomatons.GOLEM_CORE_ITEM && 
            getStack(1).item == AncientAutomatons.GOLEM_ARM_ITEM && 
            getStack(2).isEmpty && 
            getStack(3).isEmpty && 
            getStack(4).isEmpty && 
            getStack(5).isEmpty) {
            return ItemStack(AncientAutomatons.GOLEM_ARM_ITEM, 1)
        }
        
        // Check for golem leg recipe
        if (getStack(0).item == AncientAutomatons.GOLEM_CORE_ITEM && 
            getStack(1).item == AncientAutomatons.GOLEM_LEG_ITEM && 
            getStack(2).isEmpty && 
            getStack(3).isEmpty && 
            getStack(4).isEmpty && 
            getStack(5).isEmpty) {
            return ItemStack(AncientAutomatons.GOLEM_LEG_ITEM, 1)
        }
        
        // Check for basic golem recipe
        if (getStack(0).item == AncientAutomatons.GOLEM_CORE_ITEM && 
            getStack(1).item == AncientAutomatons.GOLEM_ARM_ITEM && 
            getStack(2).item == AncientAutomatons.GOLEM_LEG_ITEM && 
            getStack(3).isEmpty && 
            getStack(4).isEmpty && 
            getStack(5).isEmpty) {
            return ItemStack(AncientAutomatons.GOLEM_CORE_ITEM, 1)
        }
        
        return ItemStack.EMPTY
    }
    
    private fun consumeInputs() {
        // Consume items from input slots (slots 0-5)
        for (i in 0 until INPUT_SLOTS) {
            val stack = getStack(i)
            if (!stack.isEmpty) {
                stack.decrement(1)
                if (stack.isEmpty) {
                    setStack(i, ItemStack.EMPTY)
                }
            }
        }
    }
}

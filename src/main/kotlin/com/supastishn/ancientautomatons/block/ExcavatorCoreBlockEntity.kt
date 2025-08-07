package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.screen.ExcavatorCoreScreenHandler
import net.minecraft.block.Block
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
import net.minecraft.server.world.ServerWorld
import net.minecraft.text.Text
import net.minecraft.util.collection.DefaultedList
import net.minecraft.util.math.BlockPos

class ExcavatorCoreBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
    ExcavatorCoreBlock.EXCAVATOR_CORE_BLOCK_ENTITY, pos, state
), Inventory, NamedScreenHandlerFactory {

    private val inventory = DefaultedList.ofSize(9, ItemStack.EMPTY)
    internal var miningCooldown = 0

    companion object {
        private const val MINING_COOLDOWN = 40 // ticks
    }

    fun tick() {
        if (world?.isClient == true) return

        if (miningCooldown > 0) {
            miningCooldown--
            return
        }

        miningCooldown = MINING_COOLDOWN
        mineBlock()
    }

    internal fun mineBlock() {
        val facing = cachedState.get(ExcavatorCoreBlock.FACING)
        val targetPos = pos.offset(facing)
        val targetState = world!!.getBlockState(targetPos)

        if (targetState.isAir || targetState.getHardness(world, targetPos) < 0) {
            // Don't mine air or unbreakable blocks
            return
        }

        val drops = Block.getDroppedStacks(targetState, world as ServerWorld, targetPos, world!!.getBlockEntity(targetPos))
        world!!.breakBlock(targetPos, false)

        for (drop in drops) {
            insertStack(drop)
        }
    }

    internal fun insertStack(stack: ItemStack) {
        if (stack.isEmpty) return

        for (i in 0 until size()) {
            val slotStack = getStack(i)
            if (slotStack.isEmpty) {
                setStack(i, stack)
                return
            } else if (ItemStack.canCombine(slotStack, stack) && slotStack.count < slotStack.maxCount) {
                val transferAmount = (slotStack.maxCount - slotStack.count).coerceAtMost(stack.count)
                slotStack.increment(transferAmount)
                stack.decrement(transferAmount)
                if (stack.isEmpty) {
                    return
                }
            }
        }
    }

    // Inventory overrides
    override fun size(): Int = inventory.size()
    override fun isEmpty(): Boolean = inventory.all { it.isEmpty }
    override fun getStack(slot: Int): ItemStack = inventory[slot]
    override fun removeStack(slot: Int, amount: Int): ItemStack = Inventories.splitStack(inventory, slot, amount)
    override fun removeStack(slot: Int): ItemStack = Inventories.removeStack(inventory, slot)
    override fun setStack(slot: Int, stack: ItemStack) { inventory[slot] = stack }
    override fun canPlayerUse(player: PlayerEntity): Boolean {
        return if (world?.getBlockEntity(pos) !== this) false
        else player.squaredDistanceTo(pos.x.toDouble() + 0.5, pos.y.toDouble() + 0.5, pos.z.toDouble() + 0.5) <= 64.0
    }
    override fun clear() { inventory.clear() }

    override fun readNbt(nbt: NbtCompound) {
        super.readNbt(nbt)
        Inventories.readNbt(nbt, inventory)
    }

    override fun writeNbt(nbt: NbtCompound) {
        super.writeNbt(nbt)
        Inventories.writeNbt(nbt, inventory)
    }

    override fun createMenu(syncId: Int, playerInventory: PlayerInventory, player: PlayerEntity): ScreenHandler {
        return ExcavatorCoreScreenHandler(syncId, playerInventory, this)
    }

    override fun getDisplayName(): Text {
        return Text.translatable("container.ancientautomatons.excavator_core")
    }
}

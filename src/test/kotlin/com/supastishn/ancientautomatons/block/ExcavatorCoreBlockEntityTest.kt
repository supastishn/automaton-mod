package com.supastishn.ancientautomatons.block

import io.mockk.*
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.server.world.ServerWorld
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExcavatorCoreBlockEntityTest {
    private lateinit var excavator: ExcavatorCoreBlockEntity
    private lateinit var world: ServerWorld
    private val pos = BlockPos.ORIGIN
    private val targetPos = pos.north()

    @BeforeEach
    fun setUp() {
        world = mockk(relaxed = true)

        // Mock BlockEntityType
        val blockEntityType = mockk<BlockEntityType<ExcavatorCoreBlockEntity>>(relaxed = true)
        val companion = ExcavatorCoreBlock.Companion
        val field = companion::class.java.getDeclaredField("EXCAVATOR_CORE_BLOCK_ENTITY")
        field.isAccessible = true
        field.set(companion, blockEntityType)

        // Mock block state and FACING property
        val blockState = mockk<BlockState>()
        every { blockState.get(ExcavatorCoreBlock.FACING) } returns Direction.NORTH

        excavator = ExcavatorCoreBlockEntity(pos, blockState)
        excavator.world = world
    }

    @Test
    fun `insertStack adds stack to empty slot`() {
        val stack = ItemStack(Items.DIRT, 1)
        excavator.insertStack(stack)
        assertEquals(stack, excavator.getStack(0))
    }

    @Test
    fun `insertStack merges with existing stack`() {
        excavator.setStack(0, ItemStack(Items.DIRT, 10))
        val stackToInsert = ItemStack(Items.DIRT, 5)

        excavator.insertStack(stackToInsert)

        assertEquals(15, excavator.getStack(0).count)
        assertTrue(stackToInsert.isEmpty)
    }

    @Test
    fun `insertStack fills partially and moves to next slot`() {
        val item = mockk<Item>()
        val existingStack = spyk(ItemStack(item, 60))
        every { item.maxCount } returns 64
        every { existingStack.maxCount } returns 64

        excavator.setStack(0, existingStack)

        val stackToInsert = spyk(ItemStack(item, 10))

        mockkStatic(ItemStack::class)
        every { ItemStack.canCombine(any(), any()) } returns true

        excavator.insertStack(stackToInsert)

        assertEquals(64, excavator.getStack(0).count)
        assertEquals(6, excavator.getStack(1).count)
        assertTrue(stackToInsert.isEmpty)

        unmockkStatic(ItemStack::class)
    }

    @Test
    fun `mineBlock breaks block and inserts drops`() {
        val targetBlockState = mockk<BlockState>()
        every { world.getBlockState(targetPos) } returns targetBlockState
        every { targetBlockState.isAir } returns false
        every { targetBlockState.getHardness(any(), any()) } returns 1.0f

        val drop = ItemStack(Items.STONE, 1)
        mockkStatic(Block::class)
        every { Block.getDroppedStacks(targetBlockState, world, targetPos, any()) } returns listOf(drop)

        excavator.mineBlock()

        verify { world.breakBlock(targetPos, false) }
        assertEquals(drop, excavator.getStack(0))
        unmockkStatic(Block::class)
    }

    @Test
    fun `mineBlock does not mine air`() {
        val targetBlockState = mockk<BlockState>()
        every { world.getBlockState(targetPos) } returns targetBlockState
        every { targetBlockState.isAir } returns true

        excavator.mineBlock()

        verify(exactly = 0) { world.breakBlock(any(), any()) }
    }

    @Test
    fun `mineBlock does not mine unbreakable blocks`() {
        val targetBlockState = mockk<BlockState>()
        every { world.getBlockState(targetPos) } returns targetBlockState
        every { targetBlockState.isAir } returns false
        every { targetBlockState.getHardness(world, targetPos) } returns -1.0f

        excavator.mineBlock()

        verify(exactly = 0) { world.breakBlock(any(), any()) }
    }

    @Test
    fun `tick decrements cooldown`() {
        every { world.isClient } returns false
        excavator.miningCooldown = 10
        excavator.tick()
        assertEquals(9, excavator.miningCooldown)
    }

    @Test
    fun `tick mines block when cooldown is zero`() {
        every { world.isClient } returns false
        excavator.miningCooldown = 0

        val targetBlockState = mockk<BlockState>()
        every { world.getBlockState(targetPos) } returns targetBlockState
        every { targetBlockState.isAir } returns false
        every { targetBlockState.getHardness(any(), any()) } returns 1.0f

        mockkStatic(Block::class)
        every { Block.getDroppedStacks(any(), any(), any(), any()) } returns emptyList()

        excavator.tick()

        assertEquals(40, excavator.miningCooldown)
        verify { world.breakBlock(targetPos, false) }
        unmockkStatic(Block::class)
    }
}

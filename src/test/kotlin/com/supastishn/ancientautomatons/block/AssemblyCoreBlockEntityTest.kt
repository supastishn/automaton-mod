package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.AncientAutomatons
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.util.math.BlockPos
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AssemblyCoreBlockEntityTest {
    private lateinit var assemblyCore: AssemblyCoreBlockEntity
    private val golemCoreItem = mockk<Item>()
    private val golemArmItem = mockk<Item>()
    private val golemLegItem = mockk<Item>()
    private val golemItem = mockk<Item>()

    @BeforeEach
    fun setUp() {
        // Mock static item fields from the main mod class
        mockkObject(AncientAutomatons)
        every { AncientAutomatons.GOLEM_CORE_ITEM } returns golemCoreItem
        every { AncientAutomatons.GOLEM_ARM_ITEM } returns golemArmItem
        every { AncientAutomatons.GOLEM_LEG_ITEM } returns golemLegItem
        every { AncientAutomatons.GOLEM_ITEM } returns golemItem

        // Mock the BlockEntityType, which is required by the BlockEntity constructor.
        // It's a lateinit var in a companion object, so we use reflection to set it.
        val blockEntityType = mockk<BlockEntityType<AssemblyCoreBlockEntity>>(relaxed = true)
        val companion = AssemblyCoreBlock.Companion
        val field = companion::class.java.getDeclaredField("ASSEMBLY_CORE_BLOCK_ENTITY")
        field.isAccessible = true
        field.set(companion, blockEntityType)

        // Create an instance of the block entity to test
        assemblyCore = AssemblyCoreBlockEntity(BlockPos.ORIGIN, mockk(relaxed = true))
    }

    @Test
    fun `getAssemblyResult returns empty when recipe is not matched`() {
        // Given inventory does not have the correct items for a golem
        val result = assemblyCore.getAssemblyResult()
        assertTrue(result.isEmpty, "Result should be empty for incorrect recipe")
    }

    @Test
    fun `getAssemblyResult returns golem when recipe is matched`() {
        // Given inventory has correct items
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))
        assemblyCore.setStack(1, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(2, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(3, ItemStack(golemLegItem, 1))
        assemblyCore.setStack(4, ItemStack(golemLegItem, 1))

        // When we check for assembly result
        val result = assemblyCore.getAssemblyResult()

        // Then we should get a golem item stack
        assertFalse(result.isEmpty, "Result should not be empty")
        assertEquals(golemItem, result.item, "Result item should be a golem")
        assertEquals(1, result.count, "Result count should be 1")
    }

    @Test
    fun `consumeInputs decrements stacks correctly`() {
        // Given inventory with items
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))
        assemblyCore.setStack(1, ItemStack(golemArmItem, 2)) // more than 1 to see it decrement

        // When
        assemblyCore.consumeInputs()

        // Then
        assertTrue(assemblyCore.getStack(0).isEmpty, "Stack 0 should be empty")
        assertEquals(1, assemblyCore.getStack(1).count, "Stack 1 should have 1 item left")
    }

    @Test
    fun `tryAssembleItem crafts item and consumes inputs when output is empty`() {
        // Given inventory has correct items for a golem
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))
        assemblyCore.setStack(1, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(2, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(3, ItemStack(golemLegItem, 1))
        assemblyCore.setStack(4, ItemStack(golemLegItem, 1))

        // When
        assemblyCore.tryAssembleItem()

        // Then output slot should have a golem
        val outputStack = assemblyCore.getStack(AssemblyCoreBlockEntity.OUTPUT_SLOT)
        assertEquals(golemItem, outputStack.item, "Output item should be a golem")
        assertEquals(1, outputStack.count, "Output count should be 1")

        // And inputs should be consumed
        for (i in 0 until AssemblyCoreBlockEntity.INPUT_SLOTS) {
            assertTrue(assemblyCore.getStack(i).isEmpty, "Input slot $i should be empty")
        }
    }

    @Test
    fun `tryAssembleItem does nothing if recipe is not matched`() {
        // Given inventory does not have correct recipe
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))

        // When
        assemblyCore.tryAssembleItem()

        // Then
        val outputStack = assemblyCore.getStack(AssemblyCoreBlockEntity.OUTPUT_SLOT)
        assertTrue(outputStack.isEmpty, "Output should be empty")
        assertEquals(1, assemblyCore.getStack(0).count, "Input should not be consumed")
    }

    @Test
    fun `tryAssembleItem crafts and stacks item when output is not empty but compatible`() {
        // Given inventory has correct items for a golem
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))
        assemblyCore.setStack(1, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(2, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(3, ItemStack(golemLegItem, 1))
        assemblyCore.setStack(4, ItemStack(golemLegItem, 1))

        // And output slot already has one golem
        val golemStack = ItemStack(golemItem, 1)
        every { golemStack.maxCount } returns 64
        assemblyCore.setStack(AssemblyCoreBlockEntity.OUTPUT_SLOT, golemStack)

        mockkStatic(ItemStack::class)
        every { ItemStack.areItemsEqual(any(), any()) } returns true

        // When
        assemblyCore.tryAssembleItem()

        // Then output slot should have two golems
        val outputStack = assemblyCore.getStack(AssemblyCoreBlockEntity.OUTPUT_SLOT)
        assertEquals(2, outputStack.count)

        // And inputs should be consumed
        for (i in 0 until AssemblyCoreBlockEntity.INPUT_SLOTS) {
            assertTrue(assemblyCore.getStack(i).isEmpty, "Input slot $i should be empty")
        }

        unmockkStatic(ItemStack::class)
    }

    @Test
    fun `tryAssembleItem does nothing when output is full`() {
        // Given inventory has correct items for a golem
        assemblyCore.setStack(0, ItemStack(golemCoreItem, 1))
        assemblyCore.setStack(1, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(2, ItemStack(golemArmItem, 1))
        assemblyCore.setStack(3, ItemStack(golemLegItem, 1))
        assemblyCore.setStack(4, ItemStack(golemLegItem, 1))

        // And output slot already has a full stack of golems
        val golemStack = ItemStack(golemItem, 64)
        every { golemStack.maxCount } returns 64
        assemblyCore.setStack(AssemblyCoreBlockEntity.OUTPUT_SLOT, golemStack)

        mockkStatic(ItemStack::class)
        every { ItemStack.areItemsEqual(any(), any()) } returns true

        // When
        assemblyCore.tryAssembleItem()

        // Then output slot should still have 64 golems
        val outputStack = assemblyCore.getStack(AssemblyCoreBlockEntity.OUTPUT_SLOT)
        assertEquals(64, outputStack.count)

        // And inputs should NOT be consumed
        assertFalse(assemblyCore.getStack(0).isEmpty, "Input slot 0 should not be empty")

        unmockkStatic(ItemStack::class)
    }
}

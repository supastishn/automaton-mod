package com.supastishn.ancientautomatons.block

import io.mockk.*
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.damage.DamageSources
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3d
import net.minecraft.world.World
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.*

class DefenseTurretBlockEntityTest {
    private lateinit var turret: DefenseTurretBlockEntity
    private lateinit var world: World
    private val pos = BlockPos.ORIGIN

    @BeforeEach
    fun setUp() {
        world = mockk(relaxed = true)

        val blockEntityType = mockk<BlockEntityType<DefenseTurretBlockEntity>>(relaxed = true)
        val companion = DefenseTurretBlock.Companion
        val field = companion::class.java.getDeclaredField("DEFENSE_TURRET_BLOCK_ENTITY")
        field.isAccessible = true
        field.set(companion, blockEntityType)

        turret = DefenseTurretBlockEntity(pos, mockk(relaxed = true))
        turret.world = world

        // Mock damage sources
        val damageSources = mockk<DamageSources>(relaxed = true)
        every { world.damageSources } returns damageSources
    }

    @Test
    fun `isValidTarget returns true for valid living entity`() {
        val target = mockk<LivingEntity>()
        every { target.isRemoved } returns false
        every { target.isAlive } returns true
        every { target.squaredDistanceTo(any<Vec3d>()) } returns 10.0

        assertTrue(turret.isValidTarget(target))
    }

    @Test
    fun `findTarget returns closest valid entity`() {
        val closeTarget = mockk<LivingEntity>()
        val farTarget = mockk<LivingEntity>()
        val player = mockk<PlayerEntity>()

        every { closeTarget.isRemoved } returns false
        every { closeTarget.isAlive } returns true
        every { closeTarget.squaredDistanceTo(Vec3d.of(pos)) } returns 10.0
        every { closeTarget.pos } returns Vec3d(1.0, 0.0, 0.0)

        every { farTarget.isRemoved } returns false
        every { farTarget.isAlive } returns true
        every { farTarget.squaredDistanceTo(Vec3d.of(pos)) } returns 20.0
        every { farTarget.pos } returns Vec3d(2.0, 0.0, 0.0)

        every { world.getEntitiesByClass(LivingEntity::class.java, any(), any()) } answers {
            val predicate = arg<((LivingEntity) -> Boolean)>(2)
            listOf(closeTarget, farTarget, player).filter(predicate)
        }

        val found = turret.findTarget()
        assertEquals(closeTarget, found)
    }

    @Test
    fun `findTarget ignores players`() {
        val player = mockk<PlayerEntity>()
        every { player.isRemoved } returns false
        every { player.isAlive } returns true
        every { player.squaredDistanceTo(any<Vec3d>()) } returns 10.0
        every { player.pos } returns Vec3d(1.0, 0.0, 0.0)

        every { world.getEntitiesByClass(LivingEntity::class.java, any(), any()) } answers {
            val predicate = arg<((LivingEntity) -> Boolean)>(2)
            listOf(player).filter(predicate)
        }

        val found = turret.findTarget()
        assertNull(found)
    }

    @Test
    fun `shootAtTarget damages target`() {
        val targetEntity = mockk<LivingEntity>(relaxed = true)
        every { targetEntity.isAlive } returns true
        turret.target = targetEntity

        turret.shootAtTarget()

        verify { targetEntity.damage(any(), 4.0f) }
    }

    @Test
    fun `tick does nothing when on client`() {
        every { world.isClient } returns true
        turret.tick()
        verify(exactly = 0) { world.isReceivingRedstonePower(any()) }
    }

    @Test
    fun `tick decrements cooldown`() {
        every { world.isClient } returns false
        turret.cooldown = 10
        turret.tick()
        assertEquals(9, turret.cooldown)
    }

    @Test
    fun `tick does not shoot when not powered by redstone`() {
        every { world.isClient } returns false
        every { world.isReceivingRedstonePower(pos) } returns false
        turret.target = mockk()
        turret.tick()
        assertNull(turret.target)
        verify(exactly = 0) { world.getEntitiesByClass(any(), any(), any()) } // No search for new target
    }

    @Test
    fun `tick finds target and shoots when powered and cooldown is zero`() {
        every { world.isClient } returns false
        every { world.isReceivingRedstonePower(pos) } returns true
        turret.cooldown = 0
        turret.target = null

        val targetEntity = mockk<LivingEntity>(relaxed = true)
        every { targetEntity.isRemoved } returns false
        every { targetEntity.isAlive } returns true
        every { targetEntity.squaredDistanceTo(any<Vec3d>()) } returns 10.0
        every { targetEntity.pos } returns Vec3d.ZERO

        every { world.getEntitiesByClass(LivingEntity::class.java, any(), any()) } answers {
            listOf(targetEntity).filter(arg(2))
        }

        turret.tick()

        assertNotNull(turret.target)
        assertEquals(targetEntity, turret.target)
        verify { targetEntity.damage(any(), 4.0f) }
        assertEquals(20, turret.cooldown)
    }
}

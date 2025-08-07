package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.AncientAutomatons
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Box
import net.minecraft.util.math.Vec3d
import net.minecraft.world.World

class DefenseTurretBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
    DefenseTurretBlock.DEFENSE_TURRET_BLOCK_ENTITY, pos, state
) {
    
    companion object {
        private const val SEARCH_RADIUS = 16.0
        private const val SHOOT_COOLDOWN = 20 // ticks
    }
    
    internal var cooldown = 0
    internal var target: LivingEntity? = null
    
    fun tick() {
        if (world?.isClient == true) return

        if (cooldown > 0) {
            cooldown--
        }

        if (world?.isReceivingRedstonePower(pos) != true) {
            target = null
            return
        }

        // Find target if we don't have one or current target is invalid
        if (target == null || !isValidTarget(target!!)) {
            target = findTarget()
        }

        // Shoot at target if available and cooldown is ready
        if (target != null && cooldown <= 0) {
            shootAtTarget()
            cooldown = SHOOT_COOLDOWN
        }
    }
    
    internal fun findTarget(): LivingEntity? {
        val box = Box(
            pos.x - SEARCH_RADIUS, pos.y - SEARCH_RADIUS, pos.z - SEARCH_RADIUS,
            pos.x + SEARCH_RADIUS, pos.y + SEARCH_RADIUS, pos.z + SEARCH_RADIUS
        )
        
        val entities = world?.getEntitiesByClass(LivingEntity::class.java, box) { entity ->
            entity !is PlayerEntity && isValidTarget(entity)
        } ?: return null
        
        // Find closest entity
        var closest: LivingEntity? = null
        var closestDistance = Double.MAX_VALUE
        
        for (entity in entities) {
            val distance = Vec3d.of(pos).distanceTo(entity.pos)
            if (distance < closestDistance) {
                closest = entity
                closestDistance = distance
            }
        }
        
        return closest
    }
    
    internal fun isValidTarget(entity: LivingEntity): Boolean {
        return !entity.isRemoved && 
               entity.isAlive && 
               entity.squaredDistanceTo(Vec3d.of(pos)) <= SEARCH_RADIUS * SEARCH_RADIUS
    }
    
    internal fun shootAtTarget() {
        target?.let { targetEntity ->
            // For now, just deal damage directly
            // In a more advanced implementation, we would spawn an actual projectile
            if (targetEntity.isAlive) {
                targetEntity.damage(world!!.damageSources.magic(), 4.0f)
            }
        }
    }
}

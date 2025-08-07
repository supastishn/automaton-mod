package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.AncientAutomatons
import net.fabricmc.fabric.api.`object`.builder.v1.block.FabricBlockSettings
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.Material
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityTicker
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.util.Identifier
import net.minecraft.util.math.BlockPos
import net.minecraft.util.registry.Registry
import net.minecraft.world.World

class DefenseTurretBlock : Block(FabricBlockSettings.of(Material.METAL).strength(5.0f)) {
    companion object {
        lateinit var DEFENSE_TURRET_BLOCK_ENTITY: BlockEntityType<DefenseTurretBlockEntity>
        
        fun register() {
            // Register the block entity
            DEFENSE_TURRET_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                Identifier(AncientAutomatons.MOD_ID, "defense_turret_entity"),
                BlockEntityType.Builder.create(::DefenseTurretBlockEntity, AncientAutomatons.DEFENSE_TURRET_BLOCK).build(null)
            )
        }
    }
    
    override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return DefenseTurretBlockEntity(pos, state)
    }
    
    override fun <T : BlockEntity?> getTicker(
        world: World,
        state: BlockState,
        type: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        return checkType(type, DEFENSE_TURRET_BLOCK_ENTITY) { world, pos, state, blockEntity ->
            (blockEntity as DefenseTurretBlockEntity).tick()
        }
    }
}

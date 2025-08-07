package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.AncientAutomatons
import net.fabricmc.fabric.api.`object`.builder.v1.block.FabricBlockSettings
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.Material
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityTicker
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.screen.NamedScreenHandlerFactory
import net.minecraft.util.ActionResult
import net.minecraft.util.Hand
import net.minecraft.util.Identifier
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.registry.Registry
import net.minecraft.world.World

class AssemblyCoreBlock : Block(FabricBlockSettings.of(Material.METAL).strength(5.0f)) {
    companion object {
        lateinit var ASSEMBLY_CORE_BLOCK_ENTITY: BlockEntityType<AssemblyCoreBlockEntity>
        
        fun register() {
            // Register the block entity
            ASSEMBLY_CORE_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                Identifier(AncientAutomatons.MOD_ID, "assembly_core_entity"),
                BlockEntityType.Builder.create(::AssemblyCoreBlockEntity, AncientAutomatons.ASSEMBLY_CORE_BLOCK).build(null)
            )
        }
    }
    
    override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return AssemblyCoreBlockEntity(pos, state)
    }
    
    override fun <T : BlockEntity?> getTicker(
        world: World,
        state: BlockState,
        type: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        return checkType(type, ASSEMBLY_CORE_BLOCK_ENTITY) { world, pos, state, blockEntity ->
            (blockEntity as AssemblyCoreBlockEntity).tick()
        }
    }
    
    override fun onUse(
        state: BlockState,
        world: World,
        pos: BlockPos,
        player: PlayerEntity,
        hand: Hand,
        hit: BlockHitResult
    ): ActionResult {
        if (!world.isClient) {
            val blockEntity = world.getBlockEntity(pos)
            if (blockEntity is AssemblyCoreBlockEntity) {
                player.openHandledScreen(blockEntity as NamedScreenHandlerFactory)
            }
        }
        return ActionResult.SUCCESS
    }
}

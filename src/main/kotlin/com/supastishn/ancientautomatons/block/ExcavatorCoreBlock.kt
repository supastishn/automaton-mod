package com.supastishn.ancientautomatons.block

import com.supastishn.ancientautomatons.AncientAutomatons
import net.fabricmc.fabric.api.`object`.builder.v1.block.FabricBlockSettings
import net.minecraft.block.*
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityTicker
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemPlacementContext
import net.minecraft.screen.NamedScreenHandlerFactory
import net.minecraft.state.StateManager
import net.minecraft.state.property.Properties
import net.minecraft.util.ActionResult
import net.minecraft.util.Hand
import net.minecraft.util.Identifier
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.registry.Registry
import net.minecraft.world.World

class ExcavatorCoreBlock : Block(FabricBlockSettings.of(Material.METAL).strength(5.0f)) {
    companion object {
        val FACING = Properties.HORIZONTAL_FACING
        lateinit var EXCAVATOR_CORE_BLOCK_ENTITY: BlockEntityType<ExcavatorCoreBlockEntity>

        fun register() {
            EXCAVATOR_CORE_BLOCK_ENTITY = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                Identifier(AncientAutomatons.MOD_ID, "excavator_core_entity"),
                BlockEntityType.Builder.create(::ExcavatorCoreBlockEntity, AncientAutomatons.EXCAVATOR_CORE_BLOCK).build(null)
            )
        }
    }

    init {
        defaultState = this.stateManager.defaultState.with(FACING, Direction.NORTH)
    }

    override fun appendProperties(builder: StateManager.Builder<Block, BlockState>) {
        builder.add(FACING)
    }

    override fun getStateForPlacement(ctx: ItemPlacementContext): BlockState? {
        return this.defaultState.with(FACING, ctx.playerFacing.opposite)
    }

    override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return ExcavatorCoreBlockEntity(pos, state)
    }

    override fun <T : BlockEntity?> getTicker(
        world: World,
        state: BlockState,
        type: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        return checkType(type, EXCAVATOR_CORE_BLOCK_ENTITY) { world, pos, state, blockEntity ->
            (blockEntity as ExcavatorCoreBlockEntity).tick()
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
            val screenHandlerFactory = world.getBlockEntity(pos) as? NamedScreenHandlerFactory
            if (screenHandlerFactory != null) {
                player.openHandledScreen(screenHandlerFactory)
            }
        }
        return ActionResult.SUCCESS
    }
}

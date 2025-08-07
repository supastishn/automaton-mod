package com.supastishn.ancientautomatons

import com.supastishn.ancientautomatons.block.AssemblyCoreBlock
import com.supastishn.ancientautomatons.block.DefenseTurretBlock
import com.supastishn.ancientautomatons.block.ExcavatorCoreBlock
import com.supastishn.ancientautomatons.screen.AssemblyCoreScreenHandler
import com.supastishn.ancientautomatons.screen.ExcavatorCoreScreenHandler
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.`object`.builder.v1.block.FabricBlockSettings
import net.fabricmc.fabric.api.item.v1.FabricItemSettings
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry
import net.minecraft.block.Block
import net.minecraft.block.Material
import net.minecraft.item.BlockItem
import net.minecraft.item.Item
import net.minecraft.screen.ScreenHandlerType
import net.minecraft.util.Identifier
import net.minecraft.util.registry.Registry
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class AncientAutomatons : ModInitializer {
    companion object {
        const val MOD_ID = "ancientautomatons"
        val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)
        
        // Blocks
        lateinit var EXCAVATOR_CORE_BLOCK: ExcavatorCoreBlock
        lateinit var DEFENSE_TURRET_BLOCK: DefenseTurretBlock
        lateinit var ASSEMBLY_CORE_BLOCK: AssemblyCoreBlock
        
        // Items
        lateinit var EXCAVATOR_CORE_ITEM: BlockItem
        lateinit var DEFENSE_TURRET_ITEM: BlockItem
        lateinit var ASSEMBLY_CORE_ITEM: BlockItem
        
        // Modular parts
        lateinit var GOLEM_ARM_ITEM: Item
        lateinit var GOLEM_CORE_ITEM: Item
        lateinit var GOLEM_LEG_ITEM: Item
        lateinit var GOLEM_ITEM: Item
        
        // Screen handlers
        lateinit var ASSEMBLY_CORE_SCREEN_HANDLER: ScreenHandlerType<*>
        lateinit var EXCAVATOR_CORE_SCREEN_HANDLER: ScreenHandlerType<*>
    }
    
    override fun onInitialize() {
        LOGGER.info("Initializing Ancient Automatons mod")
        
        // Register screen handlers
        ASSEMBLY_CORE_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(
            Identifier(MOD_ID, "assembly_core_screen_handler")
        ) { syncId, inventory, buf ->
            AssemblyCoreScreenHandler(syncId, inventory, buf)
        }

        EXCAVATOR_CORE_SCREEN_HANDLER = ScreenHandlerRegistry.registerSimple(
            Identifier(MOD_ID, "excavator_core_screen_handler")
        ) { syncId, inventory, buf ->
            ExcavatorCoreScreenHandler(syncId, inventory, buf)
        }
        
        // Register blocks
        EXCAVATOR_CORE_BLOCK = Registry.register(
            Registry.BLOCK,
            Identifier(MOD_ID, "excavator_core"),
            ExcavatorCoreBlock()
        )
        
        DEFENSE_TURRET_BLOCK = Registry.register(
            Registry.BLOCK,
            Identifier(MOD_ID, "defense_turret"),
            DefenseTurretBlock()
        )
        
        ASSEMBLY_CORE_BLOCK = Registry.register(
            Registry.BLOCK,
            Identifier(MOD_ID, "assembly_core"),
            AssemblyCoreBlock()
        )
        
        // Register block entities
        AssemblyCoreBlock.register()
        DefenseTurretBlock.register()
        ExcavatorCoreBlock.register()
        
        // Register block items
        EXCAVATOR_CORE_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "excavator_core"),
            BlockItem(EXCAVATOR_CORE_BLOCK, FabricItemSettings())
        )
        
        DEFENSE_TURRET_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "defense_turret"),
            BlockItem(DEFENSE_TURRET_BLOCK, FabricItemSettings())
        )
        
        ASSEMBLY_CORE_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "assembly_core"),
            BlockItem(ASSEMBLY_CORE_BLOCK, FabricItemSettings())
        )
        
        // Register modular parts
        GOLEM_ARM_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "golem_arm"),
            Item(FabricItemSettings())
        )
        
        GOLEM_CORE_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "golem_core"),
            Item(FabricItemSettings())
        )
        
        GOLEM_LEG_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "golem_leg"),
            Item(FabricItemSettings())
        )

        GOLEM_ITEM = Registry.register(
            Registry.ITEM,
            Identifier(MOD_ID, "golem"),
            Item(FabricItemSettings())
        )
        
        LOGGER.info("Ancient Automatons mod initialized")
    }
}

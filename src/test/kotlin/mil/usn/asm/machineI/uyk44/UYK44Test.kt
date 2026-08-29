package mil.usn.asm.machineI.uyk44

import mil.usn.asm.weapon.TileNavalGun
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.MasterPort
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import net.minecraft.nbt.NBTTagCompound

class UYK44Test {

    private class FakeNavalGun(override var fcsType: TileNavalGun.FCSType) : TileNavalGun() {
        val master = MasterPort<FakeNavalGun, TileUYK44GunFCS>(this, listOf(TileUYK44GunFCS::class.java), mil.usn.asm.cable.SignalKind.White)
        override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())
    }

    @Test
    fun `TileUYK44GunFCS dynamic fcsType logic adjusts accept states`() {
        val fcs = TileUYK44GunFCS()
        val gun = FakeNavalGun(TileNavalGun.FCSType.Type1)

        // Connect the FakeNavalGun's master to the FCS's gunPort (slave)
        assertTrue(gun.master.tryConnectTo(sequenceOf(fcs to (fcs.gunPort as SlavePort<TileUYK44GunFCS, FakeNavalGun>))), "Should connect successfully")

        // 1. Initial State for Type1: fcs=true, spq=false
        fcs.doSomethingPhase()
        assertTrue(fcs.fcsPort.accept, "fcsPort should be accepted for Type1")
        assertFalse(fcs.spqPort.accept, "spqPort should be rejected for Type1")

        // 2. State for Type2: fcs=false, spq=true
        gun.fcsType = TileNavalGun.FCSType.Type2
        fcs.doSomethingPhase()
        assertFalse(fcs.fcsPort.accept, "fcsPort should be rejected for Type2")
        assertTrue(fcs.spqPort.accept, "spqPort should be accepted for Type2")
    }

    @Test
    fun `TileUYK44 mode switching sets correct type`() {
        val uyk44 = TileSimpleUYK44(UYK44Type.None)
        assertEquals(UYK44Type.None, uyk44.mode)

        // Simulating the NBT serialize/deserialize
        val nbt = NBTTagCompound()
        // We can't actually do uyk44.mode = UYK44Type.CIWS without a Mocked World since it calls worldObj.setTileEntity, so we bypass it by testing readFromNBT directly!
        nbt.setInteger("mode", UYK44Type.CIWS.ordinal)
        
        val newUyk44 = TileSimpleUYK44(UYK44Type.None)
        newUyk44.readFromNBT(nbt)
        assertEquals(UYK44Type.CIWS, newUyk44.mode, "Mode should be restored from NBT correctly")
    }

    @Test
    fun `legacy simple tile NBT materializes the selected concrete subtype`() {
        val encoded = NBTTagCompound().apply {
            setInteger("x", -8)
            setInteger("y", 72)
            setInteger("z", 31)
            setInteger("mode", UYK44Type.CIWS.ordinal)
        }
        val legacyBase = TileSimpleUYK44(UYK44Type.None)

        legacyBase.readFromNBT(encoded)
        val restored = legacyBase.createPendingModeReplacement()

        assertInstanceOf(TileUYK44CIWS::class.java, restored)
        assertEquals(UYK44Type.CIWS, restored?.mode)
        assertEquals(-8, restored?.xCoord)
        assertEquals(72, restored?.yCoord)
        assertEquals(31, restored?.zCoord)
    }

    @Test
    fun `BlockUYK44 metadata rotation calculation`() {
        // Just verify basic static properties
        val block = BlockUYK44
        assertFalse(block.renderAsNormalBlock(), "Should not render as normal block")
        assertFalse(block.isOpaqueCube(), "Should not be opaque")
        assertEquals(0, block.getRenderType(), "Textured fallback must remain visible until the custom model is restored")
    }
}

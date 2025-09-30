package freechips.rocketchip.devices.tilelink

import chisel3._
import chisel3.util._

import org.chipsalliance.cde.config._
import org.chipsalliance.diplomacy.bundlebridge._
import org.chipsalliance.diplomacy.lazymodule._

import freechips.rocketchip.diplomacy.{AddressSet, RegionType, TransferSizes}
import freechips.rocketchip.resources.{Resource, SimpleDevice}
import freechips.rocketchip.subsystem._
import freechips.rocketchip.tilelink.{TLFragmenter, TLManagerNode, TLSlaveParameters, TLSlavePortParameters}
import freechips.rocketchip.util.{FileName, SystemFileName, ResourceFileName}



// case class BootROMParams(
//   address: BigInt = 0x10000,
//   size: Int = 0x10000,
//   hang: BigInt = 0x10040, // The hang parameter is used as the power-on reset vector
//   driveResetVector: Boolean = true,
//   appendDTB: Boolean = true,
//   name: String = "bootrom",
//   contentFileName: FileName = SystemFileName("./bootrom/bootrom.img")
// )

case object ExternalResetVecKey extends Field[Option[BigInt]](None)
object ExternalResetVec{
    def attach (addr: BigInt, subsystem: BaseSubsystem with HasHierarchicalElements with HasTileInputConstants)
            (implicit p: Parameters): Unit = {
        val ResetVecSrc = BundleBridgeSource[UInt]()
        // Drive the `subsystem` reset vector to the `hang` address of this Boot ROM.
        subsystem.tileResetVectorNexusNode := ResetVecSrc
        InModuleBody {
            val reset_vector_source = ResetVecSrc.bundle
            require(reset_vector_source.getWidth >= addr.bitLength,
            s"BootROM defined with a reset vector (${addr})too large for physical address space (${reset_vector_source.getWidth})")
            ResetVecSrc.bundle := addr.U
        }
        }
}


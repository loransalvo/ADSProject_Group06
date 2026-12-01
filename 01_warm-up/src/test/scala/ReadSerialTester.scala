// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  def sendByte(dut: ReadSerial, value: Int): Unit = {

    // Transmit start bit
    dut.io.rxd.poke(false.B)
    dut.clock.step()
    dut.io.valid.expect(false.B)

    for (i <- 7 to 0 by -1) {

      val bit = (value >> i) & 1

      dut.io.rxd.poke(bit.B)
      dut.clock.step()

      dut.io.valid.expect((i == 0).B)
    }

    dut.io.data.expect(value.U)
  }

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.io.rxd.poke(true.B) // Set rxd to 1, no transfer
      dut.reset.poke(true.B)  // Reset
      dut.clock.step()
      dut.reset.poke(false.B)

      // Idle
      dut.clock.step(3)
      dut.io.valid.expect(false.B)

      // Receive first byte
      sendByte(dut, 0xB2)

      // Immediately receive second byte
      sendByte(dut, 0xC5)

      // Test extreme values
      sendByte(dut, 0x00)
      sendByte(dut, 0xFF)

      // Return to idle
      dut.io.rxd.poke(true.B)
      dut.clock.step()
      dut.io.valid.expect(false.B)

      // Data remains available
      dut.io.data.expect(0xFF.U)

      dut.clock.step(5)
      dut.io.valid.expect(false.B)

      dut.io.rxd.poke(true.B)
      dut.reset.poke(true.B)
      dut.clock.step()
      dut.reset.poke(false.B)

      // Start bit
      dut.io.rxd.poke(false.B)
      dut.clock.step()

      // Receive three data bits
      dut.io.rxd.poke(true.B)
      dut.clock.step(3)

      // Abort transmission
      dut.reset.poke(true.B)
      dut.clock.step()

      dut.io.valid.expect(false.B)
      dut.io.data.expect(0.U)

      // Release reset with idle line
      dut.io.rxd.poke(true.B)
      dut.reset.poke(false.B)
      dut.clock.step()

      // Check that reception works again
      sendByte(dut, 0xA5)
    }
  }
}

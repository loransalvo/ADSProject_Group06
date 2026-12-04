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

      // Back-to-back bytes and extreme values
      sendByte(dut, 0xB2)
      sendByte(dut, 0xC5)
      sendByte(dut, 0x00)
      sendByte(dut, 0xFF)

      // Return to idle: valid must be a single-cycle pulse
      dut.io.rxd.poke(true.B)
      dut.clock.step()
      dut.io.valid.expect(false.B)
      dut.clock.step(5)
      dut.io.valid.expect(false.B)

      // Abort in the middle of a transmission
      dut.io.rxd.poke(false.B) // start bit
      dut.clock.step()
      dut.io.rxd.poke(true.B) // 3 data bits
      dut.clock.step(3)

      dut.reset.poke(true.B)
      dut.clock.step()
      dut.io.valid.expect(false.B)

      // Release reset with idle line
      dut.io.rxd.poke(true.B)
      dut.reset.poke(false.B)
      dut.clock.step()

      // Check that reception works again
      sendByte(dut, 0xA5)
    }
  }
}

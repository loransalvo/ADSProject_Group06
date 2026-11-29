// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package adder

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  * Full adder tester
  * Use the truth table from the exercise sheet to test all possible input combinations and the corresponding results exhaustively
  */
class FullAdderTester extends AnyFlatSpec with ChiselScalatestTester {

  "FullAdder" should "work" in {
    test(new FullAdder).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
          for(a <- 0 to 1){
            for(b <- 0 to 1){
              for(ci <- 0 to 1) {
                val result = a + b + ci

                val sum = result & 1
                val carry = result >> 1

                dut.io.a.poke(a.U)
                dut.io.b.poke(b.U)
                dut.io.ci.poke(ci.U)

                dut.io.s.expect(sum.U)
                dut.io.co.expect(carry.U)

                dut.clock.step(1) // move one clock cycle ahead
              }
            }
          }
        }
    } 
}


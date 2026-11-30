// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package adder

import chisel3._
import chisel3.util._


/** 
  * Half Adder Class 
  * 
  * Your task is to implement a basic half adder as presented in the lecture.
  * Each signal should only be one bit wide (inputs and outputs).
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class HalfAdder extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a half adder as presented in the lecture
     */

    /* Defining 2 inputs A and B as well as outputs Sum and Carryout*/
    val a = Input(UInt(1.W))
    val b = Input(UInt(1.W))
    val co = Output(UInt(1.W))
    val s = Output(UInt(1.W))
    })

  /* 
   * TODO: Describe output behaviour based on the input values
   */
  io.co := io.a & io.b
  io.s := io.a ^ io.b

}

/** 
  * Full Adder Class 
  * 
  * Your task is to implement a basic full adder. The component's behaviour should 
  * match the characteristics presented in the lecture. In addition, you are only allowed 
  * to use two half adders (use the class that you already implemented) and basic logic 
  * operators (AND, OR, ...).
  * Each signal should only be one bit wide (inputs and outputs).
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class FullAdder extends Module{

  val io = IO(new Bundle {
    val a = Input(UInt(1.W))
    val b = Input(UInt(1.W))
    val ci = Input(UInt(1.W))

    val co = Output(UInt(1.W))
    val s = Output(UInt(1.W))
    })

  val ha1 = Module(new HalfAdder)
  val ha2 = Module(new HalfAdder)

  ha1.io.a := io.a
  ha1.io.b := io.b

  ha2.io.a := ha1.io.s
  ha2.io.b := io.ci

  io.s := ha2.io.s
  io.co := ha1.io.co | ha2.io.co
}

/** 
  * 4-bit Adder class 
  * 
  * Your task is to implement a 4-bit ripple-carry-adder. The component's behaviour should 
  * match the characteristics presented in the lecture.  Remember: An n-bit adder can be 
  * build using one half adder and n-1 full adders.
  * The inputs and the result should all be 4-bit wide, the carry-out only needs one bit.
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class FourBitAdder extends Module{

  val io = IO(new Bundle {
    /* 
     * Define IO ports of a 4-bit ripple-carry-adder as presented in the lecture
     */
    val aFour = Input(UInt(4.W))
    val bFour = Input(UInt(4.W))
    val sFour = Input(UInt(4.W))
    val coFour = Input(UInt(1.W))

    
    
    })

  /* 
   * Instanciate the full adders and one half adderbased on the previously defined classes
   */
  val ha = Module(new HalfAdder)
  val fa1 = Module(new FullAdder)
  val fa2 = Module(new FullAdder)
  val fa3 = Module(new FullAdder)


  /* 
   * TODO: Describe output behaviour based on the input values and the internal 
   */
  ha.io.a := io.aFour(0) // inputs of the half adder are LSBs of aFour and bFour
  ha.io.b := io.bFour(0)
  io.sFour(0) := ha.io.s // the LSB of sFour is the s from the half adder

  /*inputs of the first full adder are bit 1 of aFour and bFour and co from the half adder*/
  fa1.io.a := io.aFour(1) 
  fa1.io.b := io.bFour(1)
  fa1.io.ci := ha.io.co
  io.sFour(1) := fa1.io.s // bit 1 of sFour is the s from the 1st full adder

  /*inputs of the 2nd full adder are bit 2 of aFour and bFour and co from the 1st full adder*/
  fa2.io.a := io.aFour(2)
  fa2.io.b := io.bFour(2)
  fa2.io.ci := fa1.io.co
  io.sFour(2) := fa2.io.s // bit 2 of sFour is the s from the 2nd full adder

  /*inputs of the 3rd full adder are bit 3 of aFour and bFour and co from the 2nd full adder*/
  fa3.io.a := io.aFour(3)
  fa3.io.b := io.bFour(3)
  fa3.io.ci := fa2.io.co
  io.sFour(3) := fa3.io.s // bit 3 of sFour is the s from the 3rd full adder
  io.coFour := fa3.io.co // the carry out of the 4 bit adder is the co of the final full adder
}

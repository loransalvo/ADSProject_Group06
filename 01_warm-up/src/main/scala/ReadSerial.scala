// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{
  val io = IO(new Bundle {
    val rxd      = Input(Bool())
    val cnt_s    = Input(Bool())

    val cnt_en   = Output(Bool())
    val shift_en = Output(Bool())
    val valid    = Output(Bool())
  })

  // FSM states
  val idle :: receive :: Nil = Enum(2)

  // State register
  val state = RegInit(idle)

  // Registered valid signal
  val validReg = RegInit(false.B)

  // Default assignments
  io.cnt_en   := false.B
  io.shift_en := false.B
  validReg    := false.B

  switch(state) {

    is(idle) {
      when(!io.rxd) {
        state := receive
      }
    }

    is(receive) {
      io.cnt_en   := true.B
      io.shift_en := true.B

      when(io.cnt_s) {
        state    := idle
        validReg := true.B
      }
    }
  }

  io.valid := validReg
}


/** counter class */
class Counter extends Module{
  val io = IO(new Bundle {
    val cnt_en = Input(Bool())
    val cnt_s  = Output(Bool())
  })

  val count = RegInit(0.U(3.W))

  when(io.cnt_en) {
    count := count + 1.U
  }.otherwise {
    count := 0.U
  }

  io.cnt_s := count === 7.U
}

/** shift register class */
class ShiftRegister extends Module{
  val io = IO(new Bundle {
    val rxd      = Input(Bool())
    val shift_en = Input(Bool())
    val data     = Output(UInt(8.W))
  })

  val shiftReg = RegInit(0.U(8.W))

  when(io.shift_en) {
    shiftReg := Cat(shiftReg(6, 0), io.rxd)
  }

  io.data := shiftReg
}

/** 
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rxd for serial transmissions of data bytes. A transmission 
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first. 
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission 
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line 
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next 
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal. 
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted, 
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{

  val io = IO(new Bundle {
    val rxd   = Input(Bool())
    val data  = Output(UInt(8.W))
    val valid = Output(Bool())
  })

  val controller = Module(new Controller)
  val counter    = Module(new Counter)
  val shiftReg   = Module(new ShiftRegister)

  controller.io.rxd := io.rxd
  shiftReg.io.rxd   := io.rxd

  counter.io.cnt_en   := controller.io.cnt_en
  controller.io.cnt_s := counter.io.cnt_s

  shiftReg.io.shift_en := controller.io.shift_en

  // Outputs
  io.data  := shiftReg.io.data
  io.valid := controller.io.valid
}

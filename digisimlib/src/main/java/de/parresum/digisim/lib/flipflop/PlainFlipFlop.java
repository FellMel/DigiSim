/*
 *     Copyright 2026 Parresum Soft @ http://parresum.de
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package de.parresum.digisim.lib.flipflop;

import de.parresum.digisim.api.AbstractComponent;
import de.parresum.digisim.api.State;
import de.parresum.digisim.api.wire.Wire;
import de.parresum.digisim.lib.Out;

/**
 * Plain flipflop without clk
 *
 * @author Kai Uwe Bachmann
 */
public class PlainFlipFlop extends AbstractComponent implements Out {
   /** normal output */
   private Wire output;

   /** inverted output */
   private Wire outputn;

   /** preset input */
   private Wire set;

   /** clear input */
   private Wire reset;

   /** actual state */
   private State state = State.LOW;

   // ----------------------------------- o -----------------------------------
   public PlainFlipFlop(final String name) {
      super(name);
   }

   // ----------------------------------- o -----------------------------------
   public void setSet(final Wire prn) {
      if (this.set != null) {
         // TODO: disconnect old wire
      }
      this.set = prn;
      this.set.addStateListener((_, _, n) -> prClr(n));
   }

   public void setReset(final Wire clrn) {
      if (this.reset != null) {
         // TODO: disconnect old wire
      }
      this.reset = clrn;
      this.reset.addStateListener((_, _, n) -> prClr(n));
   }

   /**
    * connect the output
    *
    * @param output wire to connect
    */
   public void setOutput(final Wire output) {
      if (this.output != null) {
         throw new IllegalStateException("Double output on wire");
      }
      this.output = output;
   }

   /**
    * connect the inverted output
    *
    * @param outputn wire to connect
    */
   public void setOutputn(final Wire outputn) {
      if (this.outputn != null) {
         throw new IllegalStateException("Double outputn on wire");
      }
      this.outputn = outputn;
   }

   /**
    * gets the wire connected to the output pin
    *
    * @return the connected wire or null if not connected
    */
   @Override
   public Wire getOutput() {
      if (output == null) {
         setOutput(new Wire("Q"));
      }
      return output;
   }

   public Wire getOutputN() {
      if (outputn == null) {
         setOutputn(new Wire("QN"));
      }
      return outputn;
   }

   // ----------------------------------- o -----------------------------------
   /**
    * do the preset
    *
    * @param state state on the preset pin
    */
   private void prClr(final State state) {
      if (set != null && set.get() == State.LOW && (reset == null || reset.get() == State.HIGH)) {
         this.state = (State.HIGH);
         outputState();
      }
      if (reset != null && reset.get() == State.LOW && (set == null || set.get() == State.HIGH)) {
         this.state = (State.LOW);
         outputState();
      }
      log.debug("Preset {}: Output now {}", state, this.state);
   }

   // ----------------------------------- o -----------------------------------
   /**
    * propagates the state to output pins
    */
   protected void outputState() {
      if (output != null) {
         output.set(state);
      }

      if (outputn != null) {
         outputn.set(state.not());
      }
   }

   // ----------------------------------- o -----------------------------------
   @Override
   public void connected() {
      // nothing to do, yet
   }

   // ----------------------------------- o -----------------------------------
}

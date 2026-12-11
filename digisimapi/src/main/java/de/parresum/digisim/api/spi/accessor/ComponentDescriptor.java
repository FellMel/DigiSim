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

package de.parresum.digisim.api.spi.accessor;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.ArrayUtils;

import de.parresum.digisim.api.CircuitComponent;
import de.parresum.digisim.api.annotations.Pin;
import de.parresum.digisim.api.annotations.Pins;
import de.parresum.digisim.api.annotations.Value;
import de.parresum.digisim.api.wire.Wire;

/**
 * Descriptor holding informations to create the part and access its elements
 *
 * @author Kai Uwe Bachmann
 */
public class ComponentDescriptor {

   private final String libName;
   /** Creator to create new instances */
   private final ComponentCreator creator;

   /** known pins of the part and their accessors */
   private final Map<String, PinAccessor> pins = new HashMap<>();

   /** additional values of the part */
   private final Map<String, ValueAccessor> values = new HashMap<>();

   /**
    * Creates the descriptor
    *
    * @param clazz class to create the descriptor for
    * @throws IntrospectionException when an error occurs
    */
   public ComponentDescriptor(Class<? extends CircuitComponent> clazz, String libName) throws IntrospectionException {

      this.libName = libName;
      creator = new ComponentCreator(clazz);

      BeanInfo bean = Introspector.getBeanInfo(clazz);

      for (PropertyDescriptor prop : bean.getPropertyDescriptors()) {
         if (prop.getWriteMethod() != null) {
            Pins pins = prop.getWriteMethod().getAnnotation(Pins.class);
            Pin pin = null;
            if (pins != null) {
               // search specialited pin definition
               for (Pin p : pins.value()) {
                  if (p.components() != null && ArrayUtils.contains(p.components(), libName)) {
                     // if special pin version is found, take this
                     pin = p;
                     // don't need to search further definitions
                     break;
                  } else if (p.components() == null || p.components().length == 0) {
                     // if general definition is found, take this and check further pins
                     pin = p;
                  }
               }
            } else {
               pin = prop.getWriteMethod().getAnnotation(Pin.class);
            }

            if (pin != null) {
               if (prop.getWriteMethod().getParameterCount() != 1
                     || !Wire.class.isAssignableFrom(prop.getWriteMethod().getParameters()[0].getType())) {
                  System.err.println("Illegal Wire setter. Need one argument of typ Wire");
               } else {
                  this.pins.put(pin.value(), new PinAccessor(pin.value(), clazz, prop));
               }
            }
            Value value = prop.getWriteMethod().getAnnotation(Value.class);
            if (value != null) {
               if (prop.getWriteMethod().getParameterCount() != 1
                     || !prop.getWriteMethod().getParameters()[0].getType().isAssignableFrom(String.class)) {
                  System.err.println("Illegal Value setter. Need one argument of typ String");
               } else {
                  values.put(value.value(), new ValueAccessor(value.value(), clazz, prop));
               }
            }
         }
      }
   }

   /**
    * Gets the creator to create a new Part
    *
    * @return
    */
   public ComponentCreator getCreator() {
      return creator;
   }

   /**
    * Gets the known pins
    *
    * @return the pin accessors
    */
   public Map<String, PinAccessor> getPins() {
      return pins;
   }

   /**
    * Gets the accessor of a given pin
    *
    * @param pinName name of the pin
    * @return the accessor or null, if unknown
    */
   public PinAccessor getPin(String pinName) {
      return pins.get(pinName);
   }

   /**
    * Gets the known values
    *
    * @return the value accessors
    */
   public Map<String, ValueAccessor> getValues() {
      return values;
   }

}

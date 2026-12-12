// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.apache.tapestry5.beanmodel.internal.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class MethodSelectionTest
{
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void declared_method_wins_over_bridge(boolean reversed)
    {
        // ARRANGE
        Method[] methods = inOrder(LongProducer.class.getMethods(), reversed);

        // ACT
        Method method = PropertyConduitSourceImpl.selectMethod(methods, "produce", 0);

        // ASSERT
        assertFalse(method.isBridge());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void among_bridges_the_most_specific_return_type_wins(boolean reversed)
    {
        // ARRANGE
        // Every candidate is a bridge: Sub gets one returning String to make Base.name() reachable,
        // and Base declares one returning Object for Named.name().

        Method[] methods = inOrder(Sub.class.getMethods(), reversed);

        // ACT
        Method method = PropertyConduitSourceImpl.selectMethod(methods, "name", 0);

        // ASSERT
        assertSame(String.class, method.getReturnType());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void no_match_selects_nothing(boolean reversed)
    {
        // ARRANGE
        Method[] methods = inOrder(Sub.class.getMethods(), reversed);

        // ACT
        Method method = PropertyConduitSourceImpl.selectMethod(methods, "name", 1);

        // ASSERT
        assertNull(method);
    }

    private static Method[] inOrder(Method[] methods, boolean reversed)
    {
        List<Method> list = Arrays.asList(methods.clone());

        if (reversed)
        {
            Collections.reverse(list);
        }

        return list.toArray(new Method[0]);
    }

    public interface Producer<T>
    {
        T produce();
    }

    public static class LongProducer implements Producer<Long>
    {
        @Override
        public Long produce()
        {
            return 42L;
        }
    }

    interface Named
    {
        Object name();
    }

    static class Base implements Named
    {
        @Override
        public String name()
        {
            return "base";
        }
    }

    public static class Sub extends Base
    {
    }
}

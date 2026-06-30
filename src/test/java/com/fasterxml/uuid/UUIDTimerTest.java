/* JUG Java Uuid Generator
 * UUIDTimerTest.java
 * Created on July 28, 2003, 10:09 PM
 *
 * Copyright (c) 2003 Eric Bie
 *
 * Licensed under the License specified in the file LICENSE which is
 * included with the source code.
 * You may not use this file except in compliance with the License.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.fasterxml.uuid;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit Test class for the com.fasterxml.uuid.UUIDTimer class.
 *
 * @author Eric Bie
 */
class UUIDTimerTest
{
    private static final int UUID_TIMER_ARRAY_LENGTH = 10;
    private static final int SIZE_OF_TEST_ARRAY = 10000;

    @Test
    void testSecureRandomUUIDTimerConstructor() throws IOException
    {
        assertThrows(NullPointerException.class, () -> {
            new UUIDTimer((SecureRandom)null, null);
        });

        SecureRandom secure_random = new SecureRandom();
        UUIDTimer uuid_timer = new UUIDTimer(secure_random, null);

        byte[] test_array = new byte[UUID_TIMER_ARRAY_LENGTH];
        uuid_timer.getAndSetTimestamp(test_array);
        assertArrayNotEqual(test_array,
                            new byte[UUID_TIMER_ARRAY_LENGTH],
                            UUID_TIMER_ARRAY_LENGTH);
    }

    @Test
    void testGetTimestamp() throws IOException
    {
        final int EXTRA_DATA_LENGTH = 9;

        SecureRandom secure_random = new SecureRandom();
        UUIDTimer uuid_timer = new UUIDTimer(secure_random, null);

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
            byte[] test_array = new byte[UUID_TIMER_ARRAY_LENGTH - 1];
            uuid_timer.getAndSetTimestamp(test_array);
        });

        byte[] test_array = new byte[UUID_TIMER_ARRAY_LENGTH];
        uuid_timer.getAndSetTimestamp(test_array);
        assertArrayNotEqual(test_array,
                            new byte[UUID_TIMER_ARRAY_LENGTH],
                            UUID_TIMER_ARRAY_LENGTH);

        test_array = new byte[UUID_TIMER_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        uuid_timer.getAndSetTimestamp(test_array);
        for (int i = 0; i < EXTRA_DATA_LENGTH; ++i)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + UUID_TIMER_ARRAY_LENGTH],
                        "test_array element was corrupted");
        }
        assertArrayNotEqual(test_array,
                            new byte[UUID_TIMER_ARRAY_LENGTH],
                            UUID_TIMER_ARRAY_LENGTH);

        byte[][] array_of_uuid_timer_byte_arrays =
            new byte[SIZE_OF_TEST_ARRAY][UUID_TIMER_ARRAY_LENGTH];

        long start_time = System.currentTimeMillis();

        for (int i = 0; i < array_of_uuid_timer_byte_arrays.length; i++)
        {
            uuid_timer.getAndSetTimestamp(array_of_uuid_timer_byte_arrays[i]);
        }

        long end_time = System.currentTimeMillis();

        Long[] uuid_timer_array_of_longs =
            convertArrayOfByteArraysToArrayOfLongs(
                array_of_uuid_timer_byte_arrays);

        checkUUIDTimerLongArrayForNonNullTimes(uuid_timer_array_of_longs);
        checkUUIDTimerLongArrayForCorrectOrdering(uuid_timer_array_of_longs);
        checkUUIDTimerLongArrayForUniqueness(uuid_timer_array_of_longs);
        checkUUIDTimerLongArrayForCorrectCreationTime(
            uuid_timer_array_of_longs, start_time, end_time);
    }

    @Test
    void testGetTimestampReproducible() throws IOException
    {
        final long seed = new Random().nextLong();
        final long time = new Random().nextLong();

        final UUIDTimer timer1 = new UUIDTimer(new Random(seed), null, new UUIDClock() {
            @Override
            public long currentTimeMillis() {
                return time;
            }
        });
        final UUIDTimer timer2 = new UUIDTimer(new Random(seed), null, new UUIDClock() {
            @Override
            public long currentTimeMillis() {
                return time;
            }
        });

        assertEquals(timer1.getTimestamp(), timer2.getTimestamp());
    }

    private Long[] convertArrayOfByteArraysToArrayOfLongs(
        byte[][] uuidTimerArrayOfByteArrays)
    {
        Long[] array_of_longs = new Long[uuidTimerArrayOfByteArrays.length];
        for (int i = 0; i < uuidTimerArrayOfByteArrays.length; i++)
        {
            long uuid_timer = 0L;
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][3] & 0xFFL) <<  0);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][2] & 0xFFL) <<  8);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][1] & 0xFFL) << 16);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][0] & 0xFFL) << 24);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][5] & 0xFFL) << 32);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][4] & 0xFFL) << 40);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][7] & 0xFFL) << 48);
            uuid_timer |= ((uuidTimerArrayOfByteArrays[i][6] & 0xFFL) << 56);

            array_of_longs[i] = Long.valueOf(uuid_timer);
        }

        return array_of_longs;
    }

    class ReverseOrderUUIDTimerLongComparator implements Comparator<Long>
    {
        @Override
        public int compare(Long uuid_timer_long1, Long uuid_timer_long2) {
            return -uuid_timer_long1.compareTo(uuid_timer_long2);
        }

        @Override
        public boolean equals(Object o)
        {
            return super.equals(o);
        }
    }

    private void checkUUIDTimerLongArrayForCorrectOrdering(
        Long[] uuidTimerLongArray)
    {
        Long[] uuid_timer_sorted_arrays = (Long[])uuidTimerLongArray.clone();
        assertEquals(
                    uuidTimerLongArray.length,
                    uuid_timer_sorted_arrays.length,
                    "Cloned array length did not match");

        ReverseOrderUUIDTimerLongComparator rev_order_uuid_timer_comp =
            new ReverseOrderUUIDTimerLongComparator();
        Arrays.sort(uuid_timer_sorted_arrays, rev_order_uuid_timer_comp);

        int sorted_arrays_length = uuid_timer_sorted_arrays.length;
        for (int i = 0; i < sorted_arrays_length; i++)
        {
            assertTrue(
                uuidTimerLongArray[i].equals(
                    uuid_timer_sorted_arrays[sorted_arrays_length - (1 + i)]),
                "Reverse order check on uuid timer arrays failed" +
                    " on element " + i + ": " +
                    uuidTimerLongArray[i].longValue() + " does not equal " +
                    uuid_timer_sorted_arrays[
                        sorted_arrays_length - (1 + i)].longValue());
        }

        Arrays.sort(uuid_timer_sorted_arrays);
        for (int i = 0; i < sorted_arrays_length; i++)
        {
            assertTrue(
                uuidTimerLongArray[i].equals(uuid_timer_sorted_arrays[i]),
                "Same order check on uuid timer arrays failed on element " +
                    i + ": " + uuidTimerLongArray[i].longValue() +
                    " does not equal " +
                    uuid_timer_sorted_arrays[i].longValue());
        }
    }

    private void checkUUIDTimerLongArrayForUniqueness(Long[] uuidTimerLongArray)
    {
        Set<Long> set = new HashSet<Long>();
        for (int i = 0; i < uuidTimerLongArray.length; i++)
        {
            assertTrue(set.add(uuidTimerLongArray[i]),
                "Uniqueness test failed on insert into HashSet");
            assertFalse(
                set.add(uuidTimerLongArray[i]),
                "Paranoia Uniqueness test failed (second insert into HashSet)");
        }
    }

    private void checkUUIDTimerLongArrayForCorrectCreationTime(
        Long[] uuidTimerLongArray,
        long startTime,
        long endTime)
    {
        final long MILLI_CONVERSION_FACTOR = 10000L;
        final long GREGORIAN_CALENDAR_START_TO_UTC_START_OFFSET =
            122192928000000000L;

        assertTrue(startTime < endTime,
                "Start time was not before the end time");

        for (int i = 0; i < uuidTimerLongArray.length; i++)
        {
            long uuid_time = uuidTimerLongArray[i].longValue();

            uuid_time -= GREGORIAN_CALENDAR_START_TO_UTC_START_OFFSET;
            uuid_time /= MILLI_CONVERSION_FACTOR;

            assertTrue(
                startTime  <= uuid_time,
                "Start time: " + startTime +
                    " was not before UUID timestamp: " + uuid_time);
            assertTrue(
                uuid_time <= endTime,
                "UUID timestamp: " + uuid_time +
                    " was not before the end time: " + endTime);
        }
    }

    private void checkUUIDTimerLongArrayForNonNullTimes(
        Long[] uuidTimerLongArray)
    {
        for (int i = 0; i < uuidTimerLongArray.length; i++)
        {
            assertFalse(
                0 == uuidTimerLongArray[i].longValue(),
                "Timer Long was null");
        }
    }

    private void assertArrayNotEqual(byte[] array1, byte[] array2, int length)
    {
        assertTrue(array1.length >= length,
                    "array1 was not equal or longer then length");
        assertTrue(array2.length >= length,
                    "array2 was not equal or longer then length");

        for (int i = 0; i < length; ++i)
        {
            if (array1[i] != array2[i])
            {
                return;
            }
        }
        fail("All elements of Array1 were equal to all elements of Array2");
    }
}

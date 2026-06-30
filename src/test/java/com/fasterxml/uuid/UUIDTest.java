/* JUG Java Uuid Generator
 * UUIDTest.java
 * Created on July 16, 2003, 11:17 PM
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

import java.util.Arrays;
import java.util.UUID;

import com.fasterxml.uuid.impl.UUIDUtil;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class tests UUID for correct functionality.
 *
 * @author Eric Bie
 */
class UUIDTest
{
    final static UUID nullUUID = UUIDUtil.nilUUID();

    @Test
    void testDefaultUUIDConstructor()
    {
        UUID uuid = nullUUID;
        assertEquals(
                    NULL_UUID_STRING,
                    uuid.toString(),
                    "Default constructor did not create expected null UUID");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
    }

    @Test
    void testByteArrayUUIDConstructor()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            UUIDUtil.uuid(new byte[UUID_BYTE_ARRAY_LENGTH - 1]);
        });

        UUID uuid = UUIDUtil.uuid(new byte[UUID_BYTE_ARRAY_LENGTH]);
        assertEquals(
                    NULL_UUID_STRING,
                    uuid.toString(),
                    "constructor did not create expected null UUID");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertEquals(
                    MIXED_CASE_VALID_UUID_STRING.toLowerCase(),
                    uuid.toString().toLowerCase(),
                    "constructor did not create expected UUID");

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY_WITH_EXTRA_END);
        assertEquals(
                    MIXED_CASE_VALID_UUID_STRING.toLowerCase(),
                    uuid.toString().toLowerCase(),
                    "constructor did not create expected UUID");
    }

    @Test
    void testStringUUIDConstructor()
    {
        assertThrows(NullPointerException.class, () -> {
            UUIDUtil.uuid((String)null);
        });

        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_1);
        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_2);
        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_3);
        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_4);
        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_5);
        badStringUUIDConstructorHelper(IMPROPER_NUM_DASHES_UUID_STRING_6);
        badStringUUIDConstructorHelper(NON_HEX_UUID_STRING);
        badStringUUIDConstructorHelper(RANDOM_PROPER_LENGTH_STRING);

        goodStringUUIDConstructorHelper(NULL_UUID_STRING);
        goodStringUUIDConstructorHelper(UPPER_CASE_VALID_UUID_STRING);
        goodStringUUIDConstructorHelper(LOWER_CASE_VALID_UUID_STRING);
        goodStringUUIDConstructorHelper(MIXED_CASE_VALID_UUID_STRING);
    }

    @Test
    void testAsByteArray()
    {
        UUID uuid = nullUUID;
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        byte[] test_byte_array = UUIDUtil.asByteArray(uuid);
        Arrays.sort(test_byte_array);
        assertFalse(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, test_byte_array),
            "Expected array was equal other array");
        assertFalse(
            Arrays.equals(UUIDUtil.asByteArray(uuid), test_byte_array),
            "Expected array was equal other array");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
    }

    @Test
    void testCompareTo()
    {
        assertThrows(NullPointerException.class, () -> {
            NULL_UUID.compareTo(null);
        });

        assertUUIDEqualOrderHelper(NULL_UUID, nullUUID);
        assertUUIDEqualOrderHelper(TIME3_MAC1_UUID, UUIDUtil.uuid(TIME3_MAC1_UUID.toString()));
        assertUUIDGreaterOrderHelper(TIME3_MAC1_UUID, NULL_UUID);
        assertUUIDGreaterOrderHelper(TIME3_MAC1_UUID, TIME1_MAC1_UUID);
        assertUUIDGreaterOrderHelper(TIME3_MAC1_UUID, TIME1_MAC2_UUID);
        assertUUIDGreaterOrderHelper(TIME1_MAC2_UUID, TIME1_MAC1_UUID);

        UUID test_uuid_array[] = new UUID[10];
        test_uuid_array[0] = TIME3_MAC1_UUID;
        test_uuid_array[1] = TIME4_MAC1_UUID;
        test_uuid_array[2] = TIME1_MAC1_UUID;
        test_uuid_array[3] = NULL_UUID;
        test_uuid_array[4] = TIME3_MAC1_UUID;
        test_uuid_array[5] = TIME5_MAC1_UUID;
        test_uuid_array[6] = TIME2_MAC1_UUID;
        test_uuid_array[7] = TIME1_MAC1_UUID;
        test_uuid_array[8] = NULL_UUID;
        test_uuid_array[9] = TIME4_MAC1_UUID;

        Arrays.sort(test_uuid_array, new UUIDComparator());
        assertUUIDsMatchHelper(NULL_UUID, test_uuid_array[0]);
        assertUUIDsMatchHelper(NULL_UUID, test_uuid_array[1]);
        assertUUIDsMatchHelper(TIME1_MAC1_UUID, test_uuid_array[2]);
        assertUUIDsMatchHelper(TIME1_MAC1_UUID, test_uuid_array[3]);
        assertUUIDsMatchHelper(TIME2_MAC1_UUID, test_uuid_array[4]);
        assertUUIDsMatchHelper(TIME3_MAC1_UUID, test_uuid_array[5]);
        assertUUIDsMatchHelper(TIME3_MAC1_UUID, test_uuid_array[6]);
        assertUUIDsMatchHelper(TIME4_MAC1_UUID, test_uuid_array[7]);
        assertUUIDsMatchHelper(TIME4_MAC1_UUID, test_uuid_array[8]);
        assertUUIDsMatchHelper(TIME5_MAC1_UUID, test_uuid_array[9]);

        test_uuid_array = null;

        test_uuid_array = new UUID[15];
        test_uuid_array[0] = TIME3_MAC1_UUID;
        test_uuid_array[1] = TIME4_MAC1_UUID;
        test_uuid_array[2] = TIME1_MAC1_UUID;
        test_uuid_array[3] = TIME3_MAC2_UUID;
        test_uuid_array[4] = TIME2_MAC2_UUID;
        test_uuid_array[5] = TIME3_MAC2_UUID;
        test_uuid_array[6] = TIME1_MAC1_UUID;
        test_uuid_array[7] = NULL_UUID;
        test_uuid_array[8] = TIME5_MAC1_UUID;
        test_uuid_array[9] = TIME2_MAC2_UUID;
        test_uuid_array[10] = TIME3_MAC1_UUID;
        test_uuid_array[11] = TIME4_MAC2_UUID;
        test_uuid_array[12] = TIME1_MAC2_UUID;
        test_uuid_array[13] = TIME5_MAC2_UUID;
        test_uuid_array[14] = TIME2_MAC1_UUID;

        Arrays.sort(test_uuid_array, new UUIDComparator());
        assertUUIDsMatchHelper(NULL_UUID, test_uuid_array[0]);
        assertUUIDsMatchHelper(TIME1_MAC1_UUID, test_uuid_array[1]);
        assertUUIDsMatchHelper(TIME1_MAC1_UUID, test_uuid_array[2]);
        assertUUIDsMatchHelper(TIME1_MAC2_UUID, test_uuid_array[3]);
        assertUUIDsMatchHelper(TIME2_MAC1_UUID, test_uuid_array[4]);
        assertUUIDsMatchHelper(TIME2_MAC2_UUID, test_uuid_array[5]);
        assertUUIDsMatchHelper(TIME2_MAC2_UUID, test_uuid_array[6]);
        assertUUIDsMatchHelper(TIME3_MAC1_UUID, test_uuid_array[7]);
        assertUUIDsMatchHelper(TIME3_MAC1_UUID, test_uuid_array[8]);
        assertUUIDsMatchHelper(TIME3_MAC2_UUID, test_uuid_array[9]);
        assertUUIDsMatchHelper(TIME3_MAC2_UUID, test_uuid_array[10]);
        assertUUIDsMatchHelper(TIME4_MAC1_UUID, test_uuid_array[11]);
        assertUUIDsMatchHelper(TIME4_MAC2_UUID, test_uuid_array[12]);
        assertUUIDsMatchHelper(TIME5_MAC1_UUID, test_uuid_array[13]);
        assertUUIDsMatchHelper(TIME5_MAC2_UUID, test_uuid_array[14]);
    }

    @Test
    void testEquals()
    {
        UUID x = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertFalse(x.equals((Object)null),
                "equals(null) didn't return false");
        assertFalse(x.equals(new Object()),
                "x.equals(non_UUID_object) didn't return false");

        UUID w = UUIDUtil.uuid(ANOTHER_VALID_UUID_BYTE_ARRAY);
        assertFalse(x.equals(w),
                "x.equals(w) didn't return false");

        assertTrue(x.equals(x),
                "x.equals(x) didn't return true");

        UUID y = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertTrue(y.equals(x),
                "y.equals(x) didn't return true");
        assertTrue(x.equals(y),
                "x.equals(y) didn't return true");

        UUID z = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertTrue(x.equals(y),
                "x.equals(y) didn't return true");
        assertTrue(y.equals(z),
                "y.equals(z) didn't return true");
        assertTrue(x.equals(z),
                "x.equals(z) didn't return true");

        assertTrue(x.equals(y),
                "x.equals(y) didn't return true");
        assertTrue(x.equals(y),
                "x.equals(y) didn't return true");
        assertTrue(x.equals(y),
                "x.equals(y) didn't return true");
    }

    @Test
    void testGetNullUUID()
    {
        UUID uuid = nullUUID;
        assertEquals(
                    NULL_UUID_STRING,
                    uuid.toString(),
                    "getNullUUID did not create expected null UUID");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        UUID uuid2 = nullUUID;
        assertEquals(
                    NULL_UUID_STRING,
                    uuid2.toString(),
                    "getNullUUID did not create expected null UUID");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid2)),
            "Expected array did not equal actual array");
        assertTrue(uuid == uuid2,
                    "two returned null UUIDs were not the sam object instance");
    }

    @Test
    void testGetType()
    {
        UUID uuid = nullUUID;
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
        assertEquals(
                    UUIDUtil.typeOf(nullUUID),
            		UUIDUtil.typeOf(uuid),
                    "Expected type was not returned");

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
        assertEquals(
        		UUIDType.RANDOM_BASED,
        		UUIDUtil.typeOf(uuid),
                "Expected type was not returned");

        uuid = UUIDUtil.uuid(UUIDUtil.asByteArray(TIME1_MAC1_UUID));
        assertEquals(
                    TIME1_MAC1_UUID.toString().toLowerCase(),
                    uuid.toString().toLowerCase(),
                    "constructor did not create expected UUID");
        assertEquals(
        		UUIDType.TIME_BASED,
            		UUIDUtil.typeOf(uuid),
                "Expected type was not returned");

        uuid = UUIDUtil.uuid(NAME_BASED_UUID_STRING);
        assertTrue(
            Arrays.equals(NAME_BASED_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
        assertEquals(
        		UUIDType.NAME_BASED_MD5,
            		UUIDUtil.typeOf(uuid),
                "Expected type was not returned");

        uuid = UUIDUtil.uuid(DCE_BASED_UUID_BYTE_ARRAY);
        assertTrue(
            Arrays.equals(DCE_BASED_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
        assertEquals(
        		UUIDType.DCE,
            		UUIDUtil.typeOf(uuid),
                "Expected type was not returned");
    }

    @Test
    void testHashCode()
    {
        UUID x = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertTrue(x.equals(x),
                    "x.equals(x) didn't return true");
        assertEquals(
                    x.hashCode(),
                    x.hashCode(),
                    "x.hashCode() didn't equal x.hashCode()");
        assertEquals(
                    x.hashCode(),
                    x.hashCode(),
                    "x.hashCode() didn't equal x.hashCode()");

        UUID y = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertFalse(x == y,
                    "x == y didn't return false");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");
        assertEquals(
                    x.hashCode(),
                    y.hashCode(),
                    "x.hashCode() didn't equal y.hashCode()");
    }

    @Test
    void testIsNullUUID()
    {
        UUID uuid = nullUUID;
        assertIsNullUUID(uuid);

        uuid = UUIDUtil.uuid(NULL_UUID_STRING);
        assertIsNullUUID(uuid);

        uuid = UUIDUtil.uuid(NULL_UUID_BYTE_ARRAY);
        assertIsNullUUID(uuid);

        byte[] null_uuid_array = new byte[20];
        Arrays.fill(null_uuid_array, 0, 3, (byte)'x');
        uuid = UUIDUtil.uuid(null_uuid_array, 4);
        assertIsNullUUID(uuid);

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertFalse(0L == uuid.getMostSignificantBits());
        assertFalse(0L == uuid.getLeastSignificantBits());
    }

    private void assertIsNullUUID(UUID uuid) {
    	assertEquals(0L, uuid.getMostSignificantBits());
    	assertEquals(0L, uuid.getLeastSignificantBits());
    }

    @Test
    void testToByteArray()
    {
        UUID uuid = nullUUID;
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");

        uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        assertEquals(
                    UUID_BYTE_ARRAY_LENGTH,
                    UUIDUtil.asByteArray(uuid).length,
                    "Expected length of returned array wrong");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
        byte[] test_byte_array = UUIDUtil.asByteArray(uuid);
        Arrays.sort(test_byte_array);
        assertFalse(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, test_byte_array),
            "Expected array was equal other array");
        assertFalse(
            Arrays.equals(UUIDUtil.asByteArray(uuid), test_byte_array),
            "Expected array was equal other array");
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, UUIDUtil.asByteArray(uuid)),
            "Expected array did not equal actual array");
    }

    @Test
    void testToByteArrayDest()
    {
        final int EXTRA_DATA_LENGTH = 9;

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            UUIDUtil.toByteArray(test_uuid, (byte[])null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            byte[] uuid_array = new byte[UUID_BYTE_ARRAY_LENGTH - 1];
            UUIDUtil.toByteArray(test_uuid, uuid_array);
        });

        UUID test_uuid = nullUUID;
        byte[] test_array = new byte[UUID_BYTE_ARRAY_LENGTH];
        UUIDUtil.toByteArray(test_uuid, test_array);
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, test_array),
            "Expected array did not equal actual array");

        test_uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        UUIDUtil.toByteArray(test_uuid, test_array);
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, test_array),
            "Expected array did not equal actual array");

        test_uuid = nullUUID;
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i)
        {
            assertEquals(
                NULL_UUID_BYTE_ARRAY[i],
                test_array[i],
                "Expected array values did not match");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + UUID_BYTE_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        test_uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i)
        {
            assertEquals(
                VALID_UUID_BYTE_ARRAY[i],
                test_array[i],
                "Expected array values did not match");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + UUID_BYTE_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }
    }

    @Test
    void testToByteArrayDestOffset()
    {
        final int EXTRA_DATA_LENGTH = 9;

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            byte[] uuid_array = new byte[UUID_BYTE_ARRAY_LENGTH - 1];
            UUIDUtil.toByteArray(test_uuid, uuid_array, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            byte[] uuid_array = new byte[UUID_BYTE_ARRAY_LENGTH];
            UUIDUtil.toByteArray(test_uuid, uuid_array, -1);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            byte[] uuid_array = new byte[UUID_BYTE_ARRAY_LENGTH];
            UUIDUtil.toByteArray(test_uuid, uuid_array, UUID_BYTE_ARRAY_LENGTH);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            UUID test_uuid = nullUUID;
            byte[] uuid_array = new byte[UUID_BYTE_ARRAY_LENGTH];
            UUIDUtil.toByteArray(test_uuid, uuid_array, 1);
        });

        UUID test_uuid = nullUUID;
        byte[] test_array = new byte[UUID_BYTE_ARRAY_LENGTH];
        UUIDUtil.toByteArray(test_uuid, test_array, 0);
        assertTrue(
            Arrays.equals(NULL_UUID_BYTE_ARRAY, test_array),
            "Expected array did not equal actual array");

        test_uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        UUIDUtil.toByteArray(test_uuid, test_array);
        assertTrue(
            Arrays.equals(VALID_UUID_BYTE_ARRAY, test_array),
            "Expected array did not equal actual array");

        test_uuid = nullUUID;
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array, 0);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i) {
            assertEquals(
                NULL_UUID_BYTE_ARRAY[i],
                test_array[i],
                "Expected array values did not match");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++) {
            assertEquals(
                        (byte)'x',
                        test_array[i + UUID_BYTE_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        test_uuid = nullUUID;
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array, EXTRA_DATA_LENGTH/2);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i) {
            assertEquals(
                NULL_UUID_BYTE_ARRAY[i],
                test_array[i + EXTRA_DATA_LENGTH/2],
                "Expected array values did not match (offset "+i+")");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH/2; ++i) {
            assertEquals(
                (byte)'x',
                test_array[i],
                "Expected array fill value changed");
            assertEquals(
                (byte)'x',
                test_array[i + UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH/2],
                "Expected array fill value changed");
        }

        test_uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array, 0);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i) {
            assertEquals(
                VALID_UUID_BYTE_ARRAY[i],
                test_array[i],
                "Expected array values did not match");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++) {
            assertEquals(
                        (byte)'x',
                        test_array[i + UUID_BYTE_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        test_uuid = UUIDUtil.uuid(MIXED_CASE_VALID_UUID_STRING);
        test_array = new byte[UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        UUIDUtil.toByteArray(test_uuid, test_array, EXTRA_DATA_LENGTH/2);
        for (int i = 0; i < UUID_BYTE_ARRAY_LENGTH; ++i) {
            assertEquals(
                VALID_UUID_BYTE_ARRAY[i],
                test_array[i + EXTRA_DATA_LENGTH/2],
                "Expected array values did not match");
        }
        for (int i = 0; i < EXTRA_DATA_LENGTH/2; ++i) {
            assertEquals(
                (byte)'x',
                test_array[i],
                "Expected array fill value changed");
            assertEquals(
                (byte)'x',
                test_array[i + UUID_BYTE_ARRAY_LENGTH + EXTRA_DATA_LENGTH/2],
                "Expected array fill value changed");
        }
    }

    @Test
    void testToString()
    {
        UUID uuid = nullUUID;
        assertEquals(
                    NULL_UUID_STRING.toLowerCase(),
                    uuid.toString().toLowerCase(),
                    "null uuid string and toString did not match");

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertEquals(
                    MIXED_CASE_VALID_UUID_STRING.toLowerCase(),
                    uuid.toString().toLowerCase(),
                    "uuid string and toString results did not match");

        uuid = UUIDUtil.uuid(VALID_UUID_BYTE_ARRAY);
        assertFalse(
            MIXED_CASE_VALID_UUID_STRING.equals(uuid.toString()),
            "mixed case uuid string and toString " +
                "matched (expected toString to be all lower case)");
        assertEquals(
            MIXED_CASE_VALID_UUID_STRING.toLowerCase(),
            uuid.toString(),
            "mixed case string toLowerCase and " +
                "toString results did not match (expected toString to " +
                "be all lower case)");
    }

    @Test
    void testValueOfString()
    {
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_1);
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_2);
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_3);
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_4);
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_5);
        badStringValueOfHelper(IMPROPER_NUM_DASHES_UUID_STRING_6);
        badStringValueOfHelper(NON_HEX_UUID_STRING);
        badStringValueOfHelper(RANDOM_PROPER_LENGTH_STRING);

        goodStringValueOfHelper(NULL_UUID_STRING);
        goodStringValueOfHelper(UPPER_CASE_VALID_UUID_STRING);
        goodStringValueOfHelper(LOWER_CASE_VALID_UUID_STRING);
        goodStringValueOfHelper(MIXED_CASE_VALID_UUID_STRING);
    }

    /**************************************************************************
     * Begin private helper functions for use in tests
     *************************************************************************/
    private void badStringUUIDConstructorHelper(String uuidString)
    {
        assertThrows(NumberFormatException.class, () -> {
            UUIDUtil.uuid(uuidString);
        });
    }

    private void goodStringUUIDConstructorHelper(String uuidString)
    {
        UUID temp_uuid = null;
        try
        {
            temp_uuid = UUIDUtil.uuid(uuidString);
        }
        catch (Exception ex)
        {
            fail("Caught unexpected exception: " + ex);
        }

        assertEquals(
                    uuidString.toLowerCase(),
                    temp_uuid.toString().toLowerCase(),
                    "uuid strings were not equal");
    }

    private void badStringValueOfHelper(String uuidString)
    {
        assertThrows(NumberFormatException.class, () -> {
            UUIDUtil.uuid(uuidString);
        });
    }

    private void goodStringValueOfHelper(String uuidString)
    {
        UUID temp_uuid = null;
        try
        {
            temp_uuid = UUIDUtil.uuid(uuidString);
        }
        catch (Exception ex)
        {
            fail("Caught unexpected exception: " + ex);
        }

        assertEquals(
                    uuidString.toLowerCase(),
                    temp_uuid.toString().toLowerCase(),
                    "UUID strings were not equal");
    }

    private void assertUUIDsMatchHelper(UUID expected, UUID actual)
    {
        assertEquals(
                    expected.toString().toLowerCase(),
                    actual.toString().toLowerCase(),
                    "UUID strings did not match");

        assertEquals(
                    expected,
                    actual,
                    "UUID equals did not match");
    }

    private void assertUUIDEqualOrderHelper(UUID uuid1, UUID uuid2)
    {
        assertTrue(0 == UUIDComparator.staticCompare(uuid1, uuid2),
                    uuid1 + " did not test as equal to " + uuid2);
        assertTrue(0 == UUIDComparator.staticCompare(uuid2, uuid1),
                    uuid2 + " did not test as equal to " + uuid1);
    }

    private void assertUUIDGreaterOrderHelper(UUID uuid1, UUID uuid2)
    {
        int diff = UUIDComparator.staticCompare(uuid1, uuid2);
        assertTrue(diff > 0, uuid1 + " did not test as larger than " + uuid2+", diff: "+diff);
        diff = UUIDComparator.staticCompare(uuid2, uuid1);
        assertTrue(diff < 0, uuid2 + " did not test as smaller than " + uuid1+", diff: "+diff);
    }
    /**************************************************************************
     * End private helper functions for use in tests
     *************************************************************************/

    /**************************************************************************
     * Begin private constants for use in tests above
     *************************************************************************/
    private static final int UUID_BYTE_ARRAY_LENGTH = 16;

    private static final String IMPROPER_NUM_DASHES_UUID_STRING_1 =
        "01234567089AB-CDEF-0123-456789ABCDEF";
    private static final String IMPROPER_NUM_DASHES_UUID_STRING_2 =
        "01234567-89AB0CDEF-0123-456789ABCDEF";
    private static final String IMPROPER_NUM_DASHES_UUID_STRING_3 =
        "01234567-89AB-CDEF00123-456789ABCDEF";
    private static final String IMPROPER_NUM_DASHES_UUID_STRING_4 =
        "01234567-89AB-CDEF-01230456789ABCDEF";
    private static final String IMPROPER_NUM_DASHES_UUID_STRING_5 =
        "01234567089AB0CDEF001230456789ABCDEF";
    private static final String IMPROPER_NUM_DASHES_UUID_STRING_6 =
        "0123-4567-89AB-CDEF-0123-456789ABCDE";
    private static final String NON_HEX_UUID_STRING =
        "01THISIS-ANON-HEX0-UUID-FORSURE01234";
    private static final String RANDOM_PROPER_LENGTH_STRING =
        "String Of The Same Length as a UUID!";

    private static final String NULL_UUID_STRING =
        "00000000-0000-0000-0000-000000000000";
    private static final byte[] NULL_UUID_BYTE_ARRAY =
        new byte[UUID_BYTE_ARRAY_LENGTH];

    private static final String UPPER_CASE_VALID_UUID_STRING =
        "4D687664-3A1E-4F30-ACC1-87F59306D30C";
    private static final String MIXED_CASE_VALID_UUID_STRING =
        "4d687664-3A1e-4F30-aCc1-87F59306d30C";
    private static final String LOWER_CASE_VALID_UUID_STRING =
        "4d687664-3a1e-4f30-acc1-87f59306d30c";
    private static final byte[] VALID_UUID_BYTE_ARRAY =
    {
        (byte)0x4d, (byte)0x68, (byte)0x76, (byte)0x64,
        (byte)0x3a, (byte)0x1e, (byte)0x4f, (byte)0x30,
        (byte)0xac, (byte)0xc1, (byte)0x87, (byte)0xf5,
        (byte)0x93, (byte)0x06, (byte)0xd3, (byte)0x0c
    };
    private static final byte[] VALID_UUID_BYTE_ARRAY_WITH_EXTRA_END =
    {
        (byte)0x4d, (byte)0x68, (byte)0x76, (byte)0x64,
        (byte)0x3a, (byte)0x1e, (byte)0x4f, (byte)0x30,
        (byte)0xac, (byte)0xc1, (byte)0x87, (byte)0xf5,
        (byte)0x93, (byte)0x06, (byte)0xd3, (byte)0x0c,
        'o', 'n', ' ', 't', 'h', 'e', ' ', 'e', 'n', 'd',
        ' ', 'a', 's', ' ', 'w', 'e', 'l', 'l'
    };
    private static final byte[] ANOTHER_VALID_UUID_BYTE_ARRAY =
    {
        (byte)0x4a, (byte)0xba, (byte)0x2d, (byte)0x17,
        (byte)0x08, (byte)0xc9, (byte)0x43, (byte)0x76,
        (byte)0x92, (byte)0xfe, (byte)0x4c, (byte)0xde,
        (byte)0xfb, (byte)0xba, (byte)0x5a, (byte)0x1c
    };

    private static final String NAME_BASED_UUID_STRING =
        "71ee9b64-39d3-386c-bce3-c70549ca8829";
    private static final byte[] NAME_BASED_UUID_BYTE_ARRAY =
    {
        (byte)0x71, (byte)0xee, (byte)0x9b, (byte)0x64,
        (byte)0x39, (byte)0xd3, (byte)0x38, (byte)0x6c,
        (byte)0xbc, (byte)0xe3, (byte)0xc7, (byte)0x05,
        (byte)0x49, (byte)0xca, (byte)0x88, (byte)0x29
    };

    private static final byte[] DCE_BASED_UUID_BYTE_ARRAY =
    {
        (byte)0x01, (byte)0x23, (byte)0x45, (byte)0x67,
        (byte)0x01, (byte)0x23, (byte)0x20, (byte)0x00,
        (byte)0x80, (byte)0x00, (byte)0x01, (byte)0x23,
        (byte)0x45, (byte)0x67, (byte)0x89, (byte)0xab
    };

    private static final UUID NULL_UUID = nullUUID;
    private static final UUID TIME1_MAC1_UUID =
        UUIDUtil.uuid("ebb8e8fe-b1b1-11d7-8adb-00b0d078fa18");
    private static final UUID TIME1_MAC2_UUID =
        UUIDUtil.uuid("ebb8e8fe-b1b1-11d7-8adb-baa07db6d227");
    private static final UUID TIME2_MAC1_UUID =
        UUIDUtil.uuid("ec3ffdda-b1b1-11d7-8adb-00b0d078fa18");
    private static final UUID TIME2_MAC2_UUID =
        UUIDUtil.uuid("ec3ffdda-b1b1-11d7-8adb-baa07db6d227");
    private static final UUID TIME3_MAC1_UUID =
        UUIDUtil.uuid("eca4c616-b1b1-11d7-8adb-00b0d078fa18");
    private static final UUID TIME3_MAC2_UUID =
        UUIDUtil.uuid("eca4c616-b1b1-11d7-8adb-baa07db6d227");
    private static final UUID TIME4_MAC1_UUID =
        UUIDUtil.uuid("ed17de08-b1b1-11d7-8adb-00b0d078fa18");
    private static final UUID TIME4_MAC2_UUID =
        UUIDUtil.uuid("ed17de08-b1b1-11d7-8adb-baa07db6d227");
    private static final UUID TIME5_MAC1_UUID =
        UUIDUtil.uuid("ed94244a-b1b1-11d7-8adb-00b0d078fa18");
    private static final UUID TIME5_MAC2_UUID =
        UUIDUtil.uuid("ed94244a-b1b1-11d7-8adb-baa07db6d227");
    /**************************************************************************
     * End private constants for use in tests above
     *************************************************************************/
}

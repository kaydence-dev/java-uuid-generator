/* JUG Java Uuid Generator
 * EthernetAddressTest.java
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

import com.fasterxml.uuid.impl.TimeBasedGenerator;
import java.net.InetSocketAddress;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit Test class for the com.fasterxml.uuid.EthernetAddress class.
 *
 * @author Eric Bie
 * @author Tatu Saloranta (changes for version 3.0)
 */
class EthernetAddressTest
{
    // constant defining the length of a valid ethernet address byte array
    private static final int ETHERNET_ADDRESS_ARRAY_LENGTH = 6;

    // some strings for failure case tests
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_1 =
        "01f23:45:67:89:ab";
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_2 =
        "01:23f45:67:89:ab";
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_3 =
        "01:23:45f67:89:ab";
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_4 =
        "01:23:45:67f89:ab";
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_5 =
        "01:23:45:67:89fab";
    private static final String IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_6 =
        "01f23f45f67f89fab";
    private static final String NON_HEX_ETHERNET_ADDRESS_STRING =
        "NON-HEX0-FORSURE0";
    private static final String RANDOM_PROPER_LENGTH_STRING =
        "Same LengthString";

    // some valid strings for the various dropped digit cases
    private static final String FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "00:23:45:67:89:ab";
    private static final String FIRST_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "0:23:45:67:89:ab";
    private static final String FIRST_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        ":23:45:67:89:ab";
    private static final String SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:00:45:67:89:ab";
    private static final String SECOND_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "01:0:45:67:89:ab";
    private static final String SECOND_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "01::45:67:89:ab";
    private static final String THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:00:67:89:ab";
    private static final String THIRD_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:0:67:89:ab";
    private static final String THIRD_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "01:23::67:89:ab";
    private static final String FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:00:89:ab";
    private static final String FOURTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:0:89:ab";
    private static final String FOURTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45::89:ab";
    private static final String FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67:00:ab";
    private static final String FIFTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67:0:ab";
    private static final String FIFTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67::ab";
    private static final String SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67:89:00";
    private static final String SIXTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67:89:0";
    private static final String SIXTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "01:23:45:67:89:";
    private static final String MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING =
        "01:03:00:07:00:00";
    private static final String MIXED_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING =
        "1:3:0:7:0:0";
    private static final String MIXED_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING =
        "1:3::7::";

    // here are some sets of good ethernet addresses in various forms
    private static final String NULL_ETHERNET_ADDRESS_STRING =
        "00:00:00:00:00:00";
    private static final long NULL_ETHERNET_ADDRESS_LONG = 0x0000000000000000L;
    private static final byte[] NULL_ETHERNET_ADDRESS_BYTE_ARRAY =
        new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
    //private static final int[] NULL_ETHERNET_ADDRESS_INT_ARRAY = new int[ETHERNET_ADDRESS_ARRAY_LENGTH];
    private static final EthernetAddress NULL_ETHERNET_ADDRESS =
        new EthernetAddress(0L);

    private static final String VALID_ETHERNET_ADDRESS_STRING =
        "87:f5:93:06:d3:0c";
    private static final String MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING =
        "87:f5:93:06:D3:0c";
    private static final String UPPER_CASE_VALID_ETHERNET_ADDRESS_STRING =
        "87:F5:93:06:D3:0C";
    private static final String LOWER_CASE_VALID_ETHERNET_ADDRESS_STRING =
        VALID_ETHERNET_ADDRESS_STRING;
    private static final long VALID_ETHERNET_ADDRESS_LONG =
        0x000087f59306d30cL;
    private static final byte[] VALID_ETHERNET_ADDRESS_BYTE_ARRAY =
    {
        (byte)0x87, (byte)0xf5, (byte)0x93, (byte)0x06, (byte)0xd3, (byte)0x0c
    };
    private static final int[] VALID_ETHERNET_ADDRESS_INT_ARRAY =
    {
        0x87, 0xf5, 0x93, 0x06, 0xd3, 0x0c
    };

    private static final byte[] ANOTHER_VALID_ETHERNET_ADDRESS_BYTE_ARRAY =
    {
        (byte)0x4c, (byte)0xde, (byte)0xfb, (byte)0xba, (byte)0x5a, (byte)0x1c
    };

    // some ethernet addresses for the ordering tests
    private static final EthernetAddress MAC0_ETHERNET_ADDRESS =
        new EthernetAddress(0x0000015ae2e61893L);
    private static final EthernetAddress MAC1_ETHERNET_ADDRESS =
        new EthernetAddress(0x00001f0f1b0e8e6eL);
    private static final EthernetAddress MAC2_ETHERNET_ADDRESS =
        new EthernetAddress(0x000022d8afb0b888L);
    private static final EthernetAddress MAC3_ETHERNET_ADDRESS =
        new EthernetAddress(0x00004cfdc9a5e86aL);
    private static final EthernetAddress MAC4_ETHERNET_ADDRESS =
        new EthernetAddress(0x000091038ffa38eeL);
    private static final EthernetAddress MAC5_ETHERNET_ADDRESS =
        new EthernetAddress(0x00009857e4f202a3L);
    private static final EthernetAddress MAC6_ETHERNET_ADDRESS =
        new EthernetAddress(0x0000a8c0600ccc69L);
    private static final EthernetAddress MAC7_ETHERNET_ADDRESS =
        new EthernetAddress(0x0000a9a18860d8fcL);
    private static final EthernetAddress MAC8_ETHERNET_ADDRESS =
        new EthernetAddress(0x0000c8b30f0b395aL);
    private static final EthernetAddress MAC9_ETHERNET_ADDRESS =
        new EthernetAddress(0x0000cf74d8ef49b8L);

    /**************************************************************************
     * Begin Constructor tests
     *************************************************************************/
    @Test
    void testByteArrayEthernetAddressConstructor()
    {
        assertThrows(NullPointerException.class, () -> {
            new EthernetAddress((byte[])null);
        });

        assertThrows(NumberFormatException.class, () -> {
            new EthernetAddress(
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH - 1]);
        });

        assertThrows(NumberFormatException.class, () -> {
            new EthernetAddress(
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + 1]);
        });

        EthernetAddress ethernet_address =
            new EthernetAddress(new byte[ETHERNET_ADDRESS_ARRAY_LENGTH]);
        assertEquals(
            NULL_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress(byte[]) did not create expected EthernetAddress");

        ethernet_address =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertEquals(
            VALID_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress(byte[]) did not create expected EthernetAddress");
    }

    @Test
    void testLongEthernetAddressConstructor()
    {
        EthernetAddress ethernet_address =
            new EthernetAddress(0x0000000000000000L);
        assertEquals(
            NULL_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress(long) did not create expected EthernetAddress");

        ethernet_address = new EthernetAddress(VALID_ETHERNET_ADDRESS_LONG);
        assertEquals(
            VALID_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress(long) did not create expected EthernetAddress");
    }

    @Test
    void testStringEthernetAddressConstructor()
    {
        assertThrows(NullPointerException.class, () -> {
            new EthernetAddress((String)null);
        });

        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_1);
        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_2);
        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_3);
        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_4);
        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_5);
        badStringEthernetAddressConstructorHelper(
            IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_6);
        badStringEthernetAddressConstructorHelper(
            NON_HEX_ETHERNET_ADDRESS_STRING);
        badStringEthernetAddressConstructorHelper(
            RANDOM_PROPER_LENGTH_STRING);

        goodStringEthernetAddressConstructorHelper(
            FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FIRST_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FIRST_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SECOND_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SECOND_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            THIRD_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            THIRD_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FOURTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FOURTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FIFTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            FIFTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SIXTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            SIXTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
            MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            MIXED_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
            MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            MIXED_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
            MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);

        goodStringEthernetAddressConstructorHelper(
            NULL_ETHERNET_ADDRESS_STRING,
            NULL_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            UPPER_CASE_VALID_ETHERNET_ADDRESS_STRING,
            UPPER_CASE_VALID_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            LOWER_CASE_VALID_ETHERNET_ADDRESS_STRING,
            LOWER_CASE_VALID_ETHERNET_ADDRESS_STRING);
        goodStringEthernetAddressConstructorHelper(
            MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING,
            MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
    }

    @Test
    void testAsByteArray()
    {
        EthernetAddress ethernet_address = new EthernetAddress(0L);
        assertEquals(
            ETHERNET_ADDRESS_ARRAY_LENGTH,
            ethernet_address.asByteArray().length,
            "Expected length of returned array wrong");
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.asByteArray(), 0);

        ethernet_address = new EthernetAddress(VALID_ETHERNET_ADDRESS_LONG);
        assertEquals(
            ETHERNET_ADDRESS_ARRAY_LENGTH,
            ethernet_address.asByteArray().length,
            "Expected length of returned array wrong");
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.asByteArray(), 0);

        byte[] ethernet_address_byte_array = ethernet_address.asByteArray();
        Arrays.sort(ethernet_address_byte_array);
        assertEthernetAddressArraysAreNotEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address_byte_array, 0);
        assertEthernetAddressArraysAreNotEqual(
            ethernet_address.asByteArray(), 0,
            ethernet_address_byte_array, 0);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.asByteArray(), 0);
    }

    @Test
    void testClone()
    {
        EthernetAddress x = new EthernetAddress(VALID_ETHERNET_ADDRESS_STRING);
        assertTrue(x.clone() != x,
                    "x.clone() != x did not return true");
        assertTrue(x.clone().getClass() == x.getClass(),
                    "x.clone().getClass() == x.getClass() did not return true");
        assertTrue(x.clone().equals(x),
                    "x.clone().equals(x) did not return true");
    }

    @Test
    void testCompareTo()
    {
        assertThrows(NullPointerException.class, () -> {
            NULL_ETHERNET_ADDRESS.compareTo(null);
        });

        assertEthernetAddressEqualOrderHelper(NULL_ETHERNET_ADDRESS,
            new EthernetAddress(0L));

        assertEthernetAddressEqualOrderHelper(MAC0_ETHERNET_ADDRESS,
            new EthernetAddress(MAC0_ETHERNET_ADDRESS.toLong()));

        assertEthernetAddressGreaterOrderHelper(MAC0_ETHERNET_ADDRESS,
            NULL_ETHERNET_ADDRESS);

        assertEthernetAddressGreaterOrderHelper(MAC4_ETHERNET_ADDRESS,
                                                MAC0_ETHERNET_ADDRESS);
        assertEthernetAddressGreaterOrderHelper(MAC9_ETHERNET_ADDRESS,
                                                MAC4_ETHERNET_ADDRESS);
        assertEthernetAddressGreaterOrderHelper(MAC9_ETHERNET_ADDRESS,
                                                MAC0_ETHERNET_ADDRESS);

        EthernetAddress ethernet_address_array[] = new EthernetAddress[15];
        ethernet_address_array[0] = MAC4_ETHERNET_ADDRESS;
        ethernet_address_array[1] = MAC6_ETHERNET_ADDRESS;
        ethernet_address_array[2] = MAC0_ETHERNET_ADDRESS;
        ethernet_address_array[3] = MAC5_ETHERNET_ADDRESS;
        ethernet_address_array[4] = MAC3_ETHERNET_ADDRESS;
        ethernet_address_array[5] = MAC5_ETHERNET_ADDRESS;
        ethernet_address_array[6] = MAC0_ETHERNET_ADDRESS;
        ethernet_address_array[7] = NULL_ETHERNET_ADDRESS;
        ethernet_address_array[8] = MAC8_ETHERNET_ADDRESS;
        ethernet_address_array[9] = MAC3_ETHERNET_ADDRESS;
        ethernet_address_array[10] = MAC4_ETHERNET_ADDRESS;
        ethernet_address_array[11] = MAC7_ETHERNET_ADDRESS;
        ethernet_address_array[12] = MAC1_ETHERNET_ADDRESS;
        ethernet_address_array[13] = MAC9_ETHERNET_ADDRESS;
        ethernet_address_array[14] = MAC2_ETHERNET_ADDRESS;

        Arrays.sort(ethernet_address_array);
        assertEthernetAddressesMatchHelper(
            NULL_ETHERNET_ADDRESS, ethernet_address_array[0]);
        assertEthernetAddressesMatchHelper(
            MAC0_ETHERNET_ADDRESS, ethernet_address_array[1]);
        assertEthernetAddressesMatchHelper(
            MAC0_ETHERNET_ADDRESS, ethernet_address_array[2]);
        assertEthernetAddressesMatchHelper(
            MAC1_ETHERNET_ADDRESS, ethernet_address_array[3]);
        assertEthernetAddressesMatchHelper(
            MAC2_ETHERNET_ADDRESS, ethernet_address_array[4]);
        assertEthernetAddressesMatchHelper(
            MAC3_ETHERNET_ADDRESS, ethernet_address_array[5]);
        assertEthernetAddressesMatchHelper(
            MAC3_ETHERNET_ADDRESS, ethernet_address_array[6]);
        assertEthernetAddressesMatchHelper(
            MAC4_ETHERNET_ADDRESS, ethernet_address_array[7]);
        assertEthernetAddressesMatchHelper(
            MAC4_ETHERNET_ADDRESS, ethernet_address_array[8]);
        assertEthernetAddressesMatchHelper(
            MAC5_ETHERNET_ADDRESS, ethernet_address_array[9]);
        assertEthernetAddressesMatchHelper(
            MAC5_ETHERNET_ADDRESS, ethernet_address_array[10]);
        assertEthernetAddressesMatchHelper(
            MAC6_ETHERNET_ADDRESS, ethernet_address_array[11]);
        assertEthernetAddressesMatchHelper(
            MAC7_ETHERNET_ADDRESS, ethernet_address_array[12]);
        assertEthernetAddressesMatchHelper(
            MAC8_ETHERNET_ADDRESS, ethernet_address_array[13]);
        assertEthernetAddressesMatchHelper(
            MAC9_ETHERNET_ADDRESS, ethernet_address_array[14]);
    }

    @Test
    void testEquals()
    {
        EthernetAddress x =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertFalse(x.equals((Object)null),
                "equals(null) didn't return false");

        assertFalse(x.equals(new Object()),
                    "x.equals(non_EthernetAddress_object) didn't return false");

        EthernetAddress w =
            new EthernetAddress(ANOTHER_VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertFalse(x == w,
                    "x == w didn't return false");
        assertFalse(x.equals(w),
                    "x.equals(w) didn't return false");

        assertTrue(x.equals(x),
                    "x.equals(x) didn't return true");

        EthernetAddress y =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertFalse(x == y,
                    "x == y didn't return false");
        assertTrue(y.equals(x),
                    "y.equals(x) didn't return true");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");

        EthernetAddress z =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertFalse(x == y,
                    "x == y didn't return false");
        assertFalse(y == z,
                    "x == y didn't return false");
        assertFalse(x == z,
                    "x == y didn't return false");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");
        assertTrue(y.equals(z),
                    "y.equals(z) didn't return true");
        assertTrue(x.equals(z),
                    "x.equals(z) didn't return true");

        assertFalse(x == y,
                    "x == y didn't return false");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");
        assertTrue(x.equals(y),
                    "x.equals(y) didn't return true");
    }

    @Test
    void testToByteArray()
    {
        EthernetAddress ethernet_address = new EthernetAddress(0L);
        assertEquals(
            ETHERNET_ADDRESS_ARRAY_LENGTH,
            ethernet_address.toByteArray().length,
            "Expected length of returned array wrong");
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.toByteArray(), 0);

        ethernet_address = new EthernetAddress(VALID_ETHERNET_ADDRESS_LONG);
        assertEquals(
            ETHERNET_ADDRESS_ARRAY_LENGTH,
            ethernet_address.toByteArray().length,
            "Expected length of returned array wrong");
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.toByteArray(), 0);

        byte[] ethernet_address_byte_array = ethernet_address.toByteArray();
        Arrays.sort(ethernet_address_byte_array);
        assertEthernetAddressArraysAreNotEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address_byte_array, 0);
        assertEthernetAddressArraysAreNotEqual(
            ethernet_address.toByteArray(), 0,
            ethernet_address_byte_array, 0);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            ethernet_address.toByteArray(), 0);
    }

    @Test
    void testToByteArrayDest()
    {
        final int EXTRA_DATA_LENGTH = 9;

        assertThrows(NullPointerException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            ethernet_address.toByteArray((byte[])null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            byte[] ethernet_address_byte_array =
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH - 1];
            ethernet_address.toByteArray(ethernet_address_byte_array);
        });

        EthernetAddress ethernet_address = new EthernetAddress(0L);
        byte[] test_array = new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array);
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);

        ethernet_address = new EthernetAddress(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);

        ethernet_address = new EthernetAddress(0L);
        test_array = new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array);
        assertEthernetAddressArraysAreEqual(NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        ethernet_address =
            new EthernetAddress(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
        test_array =
            new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }
    }

    @Test
    void testToByteArrayDestOffset()
    {
        final int EXTRA_DATA_LENGTH = 9;

        assertThrows(NullPointerException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            ethernet_address.toByteArray((byte[])null, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            byte[] ethernet_address_byte_array =
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH - 1];
            ethernet_address.toByteArray(ethernet_address_byte_array, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            byte[] ethernet_address_byte_array =
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
            ethernet_address.toByteArray(ethernet_address_byte_array, -1);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            byte[] ethernet_address_byte_array =
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
            ethernet_address.toByteArray(
                ethernet_address_byte_array, ETHERNET_ADDRESS_ARRAY_LENGTH);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            EthernetAddress ethernet_address = new EthernetAddress(0L);
            byte[] ethernet_address_byte_array =
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
            ethernet_address.toByteArray(ethernet_address_byte_array, 1);
        });

        EthernetAddress ethernet_address = new EthernetAddress(0L);
        byte[] test_array = new byte[ETHERNET_ADDRESS_ARRAY_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array, 0);
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);

        ethernet_address =
            new EthernetAddress(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);

        ethernet_address = new EthernetAddress(0L);
        test_array =
            new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array, 0);
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++) {
            assertEquals(
                        (byte)'x',
                        test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        ethernet_address = new EthernetAddress(0L);
        test_array = new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array, EXTRA_DATA_LENGTH/2);
        assertEthernetAddressArraysAreEqual(
            NULL_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            test_array, EXTRA_DATA_LENGTH/2);
        for (int i = 0; i < EXTRA_DATA_LENGTH/2; i++)
        {
            assertEquals(
                (byte)'x',
                test_array[i],
                "Expected array fill value changed");
            assertEquals(
                (byte)'x',
                test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH +
                    EXTRA_DATA_LENGTH/2],
                "Expected array fill value changed");
        }

        ethernet_address =
            new EthernetAddress(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
        test_array =
            new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array, 0);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0, test_array, 0);
        for (int i = 0; i < EXTRA_DATA_LENGTH; i++)
        {
            assertEquals(
                        (byte)'x',
                        test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH],
                        "Expected array fill value changed");
        }

        ethernet_address =
            new EthernetAddress(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
        test_array =
            new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + EXTRA_DATA_LENGTH];
        Arrays.fill(test_array, (byte)'x');
        ethernet_address.toByteArray(test_array, EXTRA_DATA_LENGTH/2);
        assertEthernetAddressArraysAreEqual(
            VALID_ETHERNET_ADDRESS_BYTE_ARRAY, 0,
            test_array, EXTRA_DATA_LENGTH/2);
        for (int i = 0; i < EXTRA_DATA_LENGTH/2; i++)
        {
            assertEquals(
                (byte)'x',
                test_array[i],
                "Expected array fill value changed");
            assertEquals(
                (byte)'x',
                test_array[i + ETHERNET_ADDRESS_ARRAY_LENGTH +
                    EXTRA_DATA_LENGTH/2],
                "Expected array fill value changed");
        }
    }

    @Test
    void testToLong()
    {
        EthernetAddress ethernet_address = new EthernetAddress(0L);
        assertEquals(
                    NULL_ETHERNET_ADDRESS_LONG,
                    ethernet_address.toLong(),
                    "null EthernetAddress long and toLong did not match");

        ethernet_address =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertEquals(
                    VALID_ETHERNET_ADDRESS_LONG,
                    ethernet_address.toLong(),
                    "EthernetAddress long and toLong results did not match");
    }

    @Test
    void testToString()
    {
        EthernetAddress ethernet_address = new EthernetAddress(0L);
        assertEquals(
                    NULL_ETHERNET_ADDRESS_STRING.toLowerCase(),
                    ethernet_address.toString().toLowerCase(),
                    "null EthernetAddress string and toString did not match");

        ethernet_address =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertEquals(
            MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING.toLowerCase(),
            ethernet_address.toString().toLowerCase(),
            "EthernetAddress string and toString results did not match");

        ethernet_address =
            new EthernetAddress(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertFalse(
            MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING.equals(
                ethernet_address.toString()),
            "mixed case EthernetAddress string and toString " +
                "matched (expected toString to be all lower case)");
        assertEquals(
            MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING.toLowerCase(),
                ethernet_address.toString(),
            "mixed case string toLowerCase and " +
                "toString results did not match (expected toString to " +
                "be all lower case)");
    }

    @Test
    void testValueOfByteArray()
    {
        assertThrows(NullPointerException.class, () -> {
            EthernetAddress.valueOf((byte[])null);
        });

        assertThrows(NumberFormatException.class, () -> {
            EthernetAddress.valueOf(
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH - 1]);
        });

        assertThrows(NumberFormatException.class, () -> {
            EthernetAddress.valueOf(
                new byte[ETHERNET_ADDRESS_ARRAY_LENGTH + 1]);
        });

        EthernetAddress ethernet_address =
            EthernetAddress.valueOf(new byte[ETHERNET_ADDRESS_ARRAY_LENGTH]);
        assertEquals(
            NULL_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");

        ethernet_address =
            EthernetAddress.valueOf(VALID_ETHERNET_ADDRESS_BYTE_ARRAY);
        assertEquals(
            VALID_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");
    }

    @Test
    void testValueOfIntArray()
    {
        assertThrows(NullPointerException.class, () -> {
            EthernetAddress.valueOf((int[])null);
        });

        assertThrows(NumberFormatException.class, () -> {
            EthernetAddress.valueOf(
                new int[ETHERNET_ADDRESS_ARRAY_LENGTH - 1]);
        });

        assertThrows(NumberFormatException.class, () -> {
            EthernetAddress.valueOf(
                new int[ETHERNET_ADDRESS_ARRAY_LENGTH + 1]);
        });

        EthernetAddress ethernet_address =
            EthernetAddress.valueOf(new int[ETHERNET_ADDRESS_ARRAY_LENGTH]);
        assertEquals(
            NULL_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");

        ethernet_address =
            EthernetAddress.valueOf(VALID_ETHERNET_ADDRESS_INT_ARRAY);
        assertEquals(
            VALID_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");
    }

    @Test
    void testValueOfLong()
    {
        EthernetAddress ethernet_address =
            EthernetAddress.valueOf(0x0000000000000000L);
        assertEquals(
            NULL_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");

        ethernet_address =
            EthernetAddress.valueOf(VALID_ETHERNET_ADDRESS_LONG);
        assertEquals(
            VALID_ETHERNET_ADDRESS_LONG,
            ethernet_address.toLong(),
            "EthernetAddress.valueOf did not create expected EthernetAddress");
    }

    @Test
    void testValueOfString()
    {
        assertThrows(NullPointerException.class, () -> {
            EthernetAddress.valueOf((String)null);
        });

        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_1);
        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_2);
        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_3);
        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_4);
        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_5);
        badStringValueOfHelper(IMPROPER_NUM_COLONS_ETHERNET_ADDRESS_STRING_6);
        badStringValueOfHelper(NON_HEX_ETHERNET_ADDRESS_STRING);
        badStringValueOfHelper(RANDOM_PROPER_LENGTH_STRING);

        goodStringValueOfHelper(FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FIRST_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FIRST_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        FIRST_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SECOND_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SECOND_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        SECOND_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(THIRD_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(THIRD_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        THIRD_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FOURTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FOURTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        FOURTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FIFTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(FIFTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        FIFTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SIXTH_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(SIXTH_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        SIXTH_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING,
                        MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(MIXED_GROUP_ONE_NUM_ETHERNET_ADDRESS_STRING,
                        MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(MIXED_GROUP_NO_NUM_ETHERNET_ADDRESS_STRING,
                        MIXED_GROUP_ALL_NUM_ETHERNET_ADDRESS_STRING);

        goodStringValueOfHelper(NULL_ETHERNET_ADDRESS_STRING,
                        NULL_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(UPPER_CASE_VALID_ETHERNET_ADDRESS_STRING,
                        UPPER_CASE_VALID_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(LOWER_CASE_VALID_ETHERNET_ADDRESS_STRING,
                        LOWER_CASE_VALID_ETHERNET_ADDRESS_STRING);
        goodStringValueOfHelper(MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING,
                        MIXED_CASE_VALID_ETHERNET_ADDRESS_STRING);
    }

    @Test
    void testFromInterface() throws Exception
    {
        EthernetAddress addr = EthernetAddress.fromInterface();
        assertNotNull(addr);
        assertNotNull(addr.toString());
    }

    @Test
    void testFromEgressInterface() {
        EthernetAddress ifAddr = EthernetAddress.fromEgressInterface();
        assertNotNull(ifAddr);
        assertNotNull(ifAddr.toString());
    }

    @Test
    void testDefaultTimeBasedGenerator()
    {
        TimeBasedGenerator generator = Generators.defaultTimeBasedGenerator();
        assertNotNull(generator);
        EthernetAddress ifAddr = generator.getEthernetAddress();
        assertNotNull(ifAddr);
        assertNotNull(ifAddr.toString());
    }

    @Test
    void testBogus() throws Exception
    {
        Random r = new Random(123);
        EthernetAddress a1 = EthernetAddress.constructMulticastAddress(r);
        assertNotNull(a1);
        assertEquals(a1, a1);
        assertTrue(a1.isMulticastAddress());
        EthernetAddress a2 = EthernetAddress.constructMulticastAddress(r);
        assertNotNull(a2);
        assertTrue(a2.isMulticastAddress());
        assertEquals(a2, a2);
        assertFalse(a1.equals(a2));

        EthernetAddress a3 = EthernetAddress.constructMulticastAddress();
        assertNotNull(a3);
        assertNotNull(a3.toString());
    }

    /**************************************************************************
     * Begin private helper functions for use in tests
     *************************************************************************/
    private void badStringEthernetAddressConstructorHelper(
        String ethernetAddressString)
    {
        assertThrows(NumberFormatException.class, () -> {
            new EthernetAddress(ethernetAddressString);
        });
    }

    private void goodStringEthernetAddressConstructorHelper(
        String ethernetAddressString,
        String expectedEthernetAddressString)
    {
        EthernetAddress ethernet_address = null;
        try
        {
            ethernet_address = new EthernetAddress(ethernetAddressString);
        }
        catch (Exception ex)
        {
            fail("Caught unexpected exception: " + ex);
        }

        assertEquals(
                    expectedEthernetAddressString.toLowerCase(),
                    ethernet_address.toString().toLowerCase(),
                    "EthernetAddresses were not equal");
    }

    private void badStringValueOfHelper(String ethernetAddressString)
    {
        assertThrows(NumberFormatException.class, () -> {
            EthernetAddress.valueOf(ethernetAddressString);
        });
    }

    private void goodStringValueOfHelper(String ethernetAddressString,
                                         String expectedEthernetAddressString)
    {
        EthernetAddress ethernet_address = null;
        try
        {
            ethernet_address = EthernetAddress.valueOf(ethernetAddressString);
        }
        catch (Exception ex)
        {
            fail("Caught unexpected exception: " + ex);
        }

        assertEquals(
                    expectedEthernetAddressString.toLowerCase(),
                    ethernet_address.toString().toLowerCase(),
                    "EthernetAddresses were not equal");
    }

    private void assertEthernetAddressesMatchHelper(EthernetAddress expected,
                                                    EthernetAddress actual)
    {
        assertEquals(
                    expected.toLong(),
                    actual.toLong(),
                    "EthernetAddresses in long form did not match");
        assertEquals(
                    expected,
                    actual,
                    "EthernetAddress equals did not match");
    }

    private void assertEthernetAddressEqualOrderHelper(
        EthernetAddress ethernetAddress1,
        EthernetAddress ethernetAddress2)
    {
        assertTrue(0 == ethernetAddress1.compareTo(ethernetAddress2),
            ethernetAddress1 + " did not test as equal to " +
                ethernetAddress2);
        assertTrue(0 == ethernetAddress2.compareTo(ethernetAddress1),
            ethernetAddress2 + " did not test as equal to " +
                ethernetAddress1);
    }

    private void assertEthernetAddressGreaterOrderHelper(
        EthernetAddress ethernetAddress1,
        EthernetAddress ethernetAddress2)
    {
        assertTrue(0 < ethernetAddress1.compareTo(ethernetAddress2),
            ethernetAddress1 + " did not test as larger then " +
                ethernetAddress2);
        assertTrue(0 > ethernetAddress2.compareTo(ethernetAddress1),
            ethernetAddress2 + " did not test as smaller then " +
                ethernetAddress1);
    }

    private void assertEthernetAddressArraysAreEqual(byte[] array1,
                                                    int array1_start,
                                                    byte[] array2,
                                                    int array2_start)
    {
        assertTrue(0 <= array1_start,
                   "Array1 start offset is invalid");
        assertTrue(0 <= array2_start,
                   "Array2 start offset is invalid");
        assertTrue(array1.length >= ETHERNET_ADDRESS_ARRAY_LENGTH + array1_start,
            "Array1 is not long enough for the given start offset");
        assertTrue(array2.length >= ETHERNET_ADDRESS_ARRAY_LENGTH + array2_start,
            "Array2 is not long enough for the given start offset");
        for (int i = 0; i < ETHERNET_ADDRESS_ARRAY_LENGTH; i++)
        {
            assertEquals(
                    array1[i + array1_start],
                    array2[i + array2_start],
                    "Array1 and Array2 did not match (index #"+i+")");
        }
    }

    private void assertEthernetAddressArraysAreNotEqual(byte[] array1,
                                                        int array1_start,
                                                        byte[] array2,
                                                        int array2_start)
    {
        assertTrue(0 <= array1_start,
                   "Array1 start offset is invalid");
        assertTrue(0 <= array2_start,
                   "Array2 start offset is invalid");
        assertTrue(array1.length >= ETHERNET_ADDRESS_ARRAY_LENGTH + array1_start,
            "Array1 is not long enough for the given start offset");
        assertTrue(array2.length >= ETHERNET_ADDRESS_ARRAY_LENGTH + array2_start,
            "Array2 is not long enough for the given start offset");
        for (int i = 0; i < ETHERNET_ADDRESS_ARRAY_LENGTH; i++)
        {
            if (array1[i + array1_start] != array2[i + array2_start])
            {
                return;
            }
        }
        fail("Array1 and Array2 matched");
    }
}

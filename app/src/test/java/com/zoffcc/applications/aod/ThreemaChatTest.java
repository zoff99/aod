package com.zoffcc.applications.aod;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** ./gradlew :app:testDebugUnitTest */
public class ThreemaChatTest
{
    private static final String APP = "ch.threema.app";

    @Test
    public void allNumbersOfAChatGiveTheSameName()
    {
        assertEquals(APP + "/123450", ThreemaChat.nameOf(APP, 123450));
        assertEquals(APP + "/123450", ThreemaChat.nameOf(APP, 123452));
        assertEquals(APP + "/123460", ThreemaChat.nameOf(APP, 123460));
        assertEquals(APP + "/2147483640", ThreemaChat.nameOf(APP, Integer.MAX_VALUE));
        assertEquals(APP + ".work/123450", ThreemaChat.nameOf(APP + ".work", 123450));
    }

    @Test
    public void otherNotificationsAreNoChat()
    {
        assertNull(ThreemaChat.nameOf(APP, -25));
        assertNull(ThreemaChat.nameOf(APP, 0));
        assertNull(ThreemaChat.nameOf("org.example.messenger", 123450));
        assertNull(ThreemaChat.nameOf("ch.threema.apple", 123450));
        assertNull(ThreemaChat.nameOf(null, 123450));
    }

    @Test
    public void onlyRealNamesHaveANumber()
    {
        assertEquals("123450", ThreemaChat.numberIn(APP + "/123450"));
        assertNull(ThreemaChat.numberIn(APP + "/123452"));
        assertNull(ThreemaChat.numberIn(APP + "/99999999999999"));
        assertNull(ThreemaChat.numberIn(APP + "/+123450"));
        assertNull(ThreemaChat.numberIn(APP + "/"));
        assertNull(ThreemaChat.numberIn(APP));
        assertNull(ThreemaChat.numberIn("org.example/123450"));
    }
}

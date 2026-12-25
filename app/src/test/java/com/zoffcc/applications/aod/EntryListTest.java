package com.zoffcc.applications.aod;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** ./gradlew :app:testDebugUnitTest */
public class EntryListTest
{
    @Test
    public void brokenTextIsIgnored()
    {
        assertTrue(EntryList.parse(null, 5).isEmpty());
        assertTrue(EntryList.parse("", 5).isEmpty());
        assertTrue(EntryList.parse(";;=x;rubbish;", 5).isEmpty());
        assertEquals("{a=1, b=}", EntryList.parse("a=1;rubbish;b=", 5).toString());
    }

    @Test
    public void aNewValueReplacesTheOldOneAndComesFirst()
    {
        assertEquals("b=3;a=1;", EntryList.putFirst("a=1;b=2;", "b", "3", 5));
        assertEquals("a=1;", EntryList.putFirst("a=1;b=2;", "b", null, 5));
        assertEquals("", EntryList.putFirst(null, "b", null, 5));
    }

    @Test
    public void aListNeverGetsTooLong()
    {
        assertEquals("c=3;a=1;", EntryList.putFirst("a=1;b=2;", "c", "3", 2));
        assertEquals("c=30;b=20;", EntryList.putTime("b=20;a=10;", "c", 30L, 2));
        assertEquals("b=20;a=10;", EntryList.putTime("b=20;a=10;", "c", 5L, 2));
    }

    @Test
    public void timesAreSortedNewestFirst()
    {
        assertEquals("a=30;b=20;", EntryList.putTime("b=20;a=10;", "a", 30L, 5));
        assertEquals("an older time changes nothing",
                "b=20;a=10;", EntryList.putTime("b=20;a=10;", "a", 5L, 5));
        assertEquals("a=7;", EntryList.putTime("a=rubbish;", "a", 7L, 5));
    }
}

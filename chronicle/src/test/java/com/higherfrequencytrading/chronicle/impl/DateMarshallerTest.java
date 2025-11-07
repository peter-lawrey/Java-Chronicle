/*
 * Copyright 2013 Peter Lawrey
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.higherfrequencytrading.chronicle.impl;

import com.higherfrequencytrading.chronicle.Excerpt;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Unit tests for DateMarshaller
 */
public class DateMarshallerTest {
    static final String TMP = System.getProperty("java.io.tmpdir");
    private IndexedChronicle chronicle;
    private Excerpt excerpt;
    private DateMarshaller marshaller;

    @Before
    public void setUp() throws IOException {
        String basePath = TMP + File.separator + "date-marshaller-test";
        chronicle = ChronicleBuilder.newIndexedChronicleBuilder(basePath)
                .dataBitSizeHint(IndexedChronicle.DEFAULT_DATA_BITS_SIZE32)
                .build();
        chronicle.clear();
        excerpt = chronicle.createExcerpt();
        marshaller = new DateMarshaller(1024);

        deleteOnExit(basePath);
    }

    @After
    public void tearDown() {
        if (chronicle != null) {
            chronicle.close();
        }
    }

    private static void deleteOnExit(String basePath) {
        new File(basePath + ".data").deleteOnExit();
        new File(basePath + ".index").deleteOnExit();
    }

    @Test
    public void testClassMarshaled() {
        assertEquals(Date.class, marshaller.classMarshaled());
    }

    @Test
    public void testWriteAndReadDate() throws IOException {
        Date testDate = new Date();

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
    }

    @Test
    public void testWriteAndReadEpoch() throws IOException {
        Date testDate = new Date(0);

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
    }

    @Test
    public void testWriteAndReadSpecificDate() throws IOException {
        Date testDate = new Date(1234567890123L);

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
        assertEquals(testDate.getTime(), result.getTime());
    }

    @Test
    public void testWriteAndReadMultipleDates() throws IOException {
        Date[] testDates = {
                new Date(0),
                new Date(1000000000000L),
                new Date(System.currentTimeMillis()),
                new Date(1234567890123L)
        };

        for (Date date : testDates) {
            excerpt.startExcerpt(100);
            marshaller.write(excerpt, date);
            excerpt.finish();
        }

        for (int i = 0; i < testDates.length; i++) {
            excerpt.index(i);
            Date result = marshaller.read(excerpt);
            excerpt.finish();
            assertEquals(testDates[i], result);
        }
    }

    @Test
    public void testDateInterning() throws IOException {
        Date testDate = new Date(1234567890123L);

        // Write the same date twice
        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        // Read both
        excerpt.index(0);
        Date result1 = marshaller.read(excerpt);
        excerpt.finish();

        excerpt.index(1);
        Date result2 = marshaller.read(excerpt);
        excerpt.finish();

        // Both should equal the test date
        assertEquals(testDate, result1);
        assertEquals(testDate, result2);

        // Due to interning, they should be the same object
        assertSame(result1, result2);
    }

    @Test
    public void testDifferentDatesNotInterned() throws IOException {
        Date testDate1 = new Date(1234567890123L);
        Date testDate2 = new Date(9876543210123L);

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate1);
        excerpt.finish();

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate2);
        excerpt.finish();

        excerpt.index(0);
        Date result1 = marshaller.read(excerpt);
        excerpt.finish();

        excerpt.index(1);
        Date result2 = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate1, result1);
        assertEquals(testDate2, result2);
        assertNotSame(result1, result2);
    }

    @Test
    public void testNegativeTimestamp() throws IOException {
        Date testDate = new Date(-1234567890123L);

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
        assertEquals(testDate.getTime(), result.getTime());
    }

    @Test
    public void testDifferentSizes() throws IOException {
        // Test with different marshaller sizes
        DateMarshaller smallMarshaller = new DateMarshaller(64);
        DateMarshaller largeMarshaller = new DateMarshaller(2048);

        Date testDate = new Date(System.currentTimeMillis());

        // Test small marshaller
        excerpt.startExcerpt(100);
        smallMarshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = smallMarshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);

        // Test large marshaller
        excerpt.startExcerpt(100);
        largeMarshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(1);
        result = largeMarshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
    }

    @Test
    public void testMaxLongValue() throws IOException {
        Date testDate = new Date(Long.MAX_VALUE);

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testDate);
        excerpt.finish();

        excerpt.index(0);
        Date result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testDate, result);
    }
}

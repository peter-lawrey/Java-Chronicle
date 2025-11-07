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

import static org.junit.Assert.*;

/**
 * Unit tests for StringMarshaller
 */
public class StringMarshallerTest {
    static final String TMP = System.getProperty("java.io.tmpdir");
    private IndexedChronicle chronicle;
    private Excerpt excerpt;
    private StringMarshaller marshaller;

    @Before
    public void setUp() throws IOException {
        String basePath = TMP + File.separator + "string-marshaller-test";
        chronicle = ChronicleBuilder.newIndexedChronicleBuilder(basePath)
                .dataBitSizeHint(IndexedChronicle.DEFAULT_DATA_BITS_SIZE32)
                .build();
        chronicle.clear();
        excerpt = chronicle.createExcerpt();
        marshaller = new StringMarshaller(1024);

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
        assertEquals(CharSequence.class, marshaller.classMarshaled());
    }

    @Test
    public void testWriteAndReadSimpleString() throws IOException {
        String testString = "Hello, World!";

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);
    }

    @Test
    public void testWriteAndReadEmptyString() throws IOException {
        String testString = "";

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);
    }

    @Test
    public void testWriteAndReadMultipleStrings() throws IOException {
        String[] testStrings = {"First", "Second", "Third", "Fourth"};

        for (String str : testStrings) {
            excerpt.startExcerpt(100);
            marshaller.write(excerpt, str);
            excerpt.finish();
        }

        for (int i = 0; i < testStrings.length; i++) {
            excerpt.index(i);
            String result = marshaller.read(excerpt);
            excerpt.finish();
            assertEquals(testStrings[i], result);
        }
    }

    @Test
    public void testWriteAndReadUnicodeString() throws IOException {
        String testString = "Hello 世界! Привет мир! مرحبا العالم";

        excerpt.startExcerpt(200);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);
    }

    @Test
    public void testStringInterning() throws IOException {
        String testString = "Interned String";

        // Write the same string twice
        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        // Read both
        excerpt.index(0);
        String result1 = marshaller.read(excerpt);
        excerpt.finish();

        excerpt.index(1);
        String result2 = marshaller.read(excerpt);
        excerpt.finish();

        // Both should equal the test string
        assertEquals(testString, result1);
        assertEquals(testString, result2);

        // Due to interning, they should be the same object
        assertSame(result1, result2);
    }

    @Test
    public void testWriteAndReadLongString() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("Long string content ");
        }
        String testString = sb.toString();

        excerpt.startExcerpt(25000);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);
    }

    @Test
    public void testWriteAndReadStringBuilder() throws IOException {
        StringBuilder testString = new StringBuilder("StringBuilder content");

        excerpt.startExcerpt(100);
        marshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = marshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString.toString(), result);
    }

    @Test
    public void testDifferentSizes() throws IOException {
        // Test with different marshaller sizes
        StringMarshaller smallMarshaller = new StringMarshaller(64);
        StringMarshaller largeMarshaller = new StringMarshaller(2048);

        String testString = "Test String";

        // Test small marshaller
        excerpt.startExcerpt(100);
        smallMarshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(0);
        String result = smallMarshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);

        // Test large marshaller
        excerpt.startExcerpt(100);
        largeMarshaller.write(excerpt, testString);
        excerpt.finish();

        excerpt.index(1);
        result = largeMarshaller.read(excerpt);
        excerpt.finish();

        assertEquals(testString, result);
    }
}

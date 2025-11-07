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

package com.higherfrequencytrading.chronicle.tools;

import org.junit.Test;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Unit tests for IOTools utility class
 */
public class IOToolsTest {

    @Test
    public void testNormalisePathWithRegularPath() {
        String path = "/some/regular/path";
        String result = IOTools.normalisePath(path);
        assertEquals(path, result);
    }

    @Test
    public void testNormalisePathWithDateFormat() {
        String pattern = "'directory/'yyyyMMdd";
        String result = IOTools.normalisePath(pattern);
        String expected = new SimpleDateFormat(pattern).format(new Date());
        assertEquals(expected, result);
    }

    @Test
    public void testNormalisePathWithDateFormatEndingQuote() {
        String pattern = "yyyyMMdd'/'HHmmss";
        String result = IOTools.normalisePath(pattern);
        String expected = new SimpleDateFormat(pattern).format(new Date());
        assertEquals(expected, result);
    }

    @Test
    public void testAsStreamWithInlineContent() throws IOException {
        String content = "test content here";
        InputStream stream = IOTools.asStream("=" + content);
        assertNotNull(stream);

        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, IOTools.UTF_8));
        String result = reader.readLine();
        reader.close();

        assertEquals(content, result);
    }

    @Test
    public void testAsStreamWithInlineMultilineContent() throws IOException {
        String content = "line1\nline2\nline3";
        InputStream stream = IOTools.asStream("=" + content);
        assertNotNull(stream);

        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, IOTools.UTF_8));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (result.length() > 0) result.append("\n");
            result.append(line);
        }
        reader.close();

        assertEquals(content, result.toString());
    }

    @Test
    public void testAsReaderWithInlineContent() throws IOException {
        String content = "test content for reader";
        BufferedReader reader = IOTools.asReader("=" + content);
        assertNotNull(reader);

        String result = reader.readLine();
        reader.close();

        assertEquals(content, result);
    }

    @Test(expected = FileNotFoundException.class)
    public void testAsStreamWithNonExistentFile() throws IOException {
        IOTools.asStream("/non/existent/file/path/12345.txt");
    }

    @Test
    public void testUTF8Charset() {
        assertNotNull(IOTools.UTF_8);
        assertEquals("UTF-8", IOTools.UTF_8.name());
    }
}

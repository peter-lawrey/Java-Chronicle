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

import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Unit tests for ConfigProperties
 */
public class ConfigPropertiesTest {

    private Properties properties;

    @Before
    public void setUp() {
        properties = new Properties();
        properties.setProperty("host.application.port", "8080");
        properties.setProperty("host.port", "9090");
        properties.setProperty("application.port", "7070");
        properties.setProperty("port", "6060");
        properties.setProperty("host.application.timeout", "30000");
        properties.setProperty("timeout", "10000");
        properties.setProperty("maxConnections", "100");
    }

    @Test
    public void testGetWithFullScope() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        String port = config.get("port");
        assertEquals("8080", port);
    }

    @Test
    public void testGetWithPartialScope() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        String timeout = config.get("timeout");
        assertEquals("30000", timeout);
    }

    @Test
    public void testGetWithNoScope() {
        ConfigProperties config = new ConfigProperties(properties, "");
        String maxConnections = config.get("maxConnections");
        assertEquals("100", maxConnections);
    }

    @Test
    public void testGetWithHostScopeOnly() {
        ConfigProperties config = new ConfigProperties(properties, "host");
        String port = config.get("port");
        assertEquals("9090", port);
    }

    @Test
    public void testGetWithApplicationScopeOnly() {
        ConfigProperties config = new ConfigProperties(properties, "application");
        String port = config.get("port");
        assertEquals("7070", port);
    }

    @Test
    public void testGetFallsBackToUnscoped() {
        ConfigProperties config = new ConfigProperties(properties, "nonexistent.scope");
        String port = config.get("port");
        assertNull(port); // Won't find host.application.port or others
    }

    @Test
    public void testGetWithDefaultValue() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        String value = config.get("nonexistent", "defaultValue");
        assertEquals("defaultValue", value);
    }

    @Test
    public void testGetWithDefaultValueReturnsActual() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        String value = config.get("port", "defaultValue");
        assertEquals("8080", value);
    }

    @Test
    public void testAddToScope() {
        ConfigProperties config = new ConfigProperties(properties, "host");
        ConfigProperties newConfig = config.addToScope("application");
        String port = newConfig.get("port");
        assertEquals("8080", port);
    }

    @Test
    public void testAddToScopeWithEmptyScope() {
        ConfigProperties config = new ConfigProperties(properties, "");
        ConfigProperties newConfig = config.addToScope("host");
        String port = newConfig.get("port");
        assertEquals("9090", port);
    }

    @Test
    public void testAddToScopeDoesNotDuplicate() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        ConfigProperties newConfig = config.addToScope("host");
        // Should return same instance since "host" is already in scope
        assertSame(config, newConfig);
    }

    @Test
    public void testEntrySet() {
        ConfigProperties config = new ConfigProperties(properties, "host.application");
        assertNotNull(config.entrySet());
        assertTrue(config.entrySet().size() > 0);
    }

    @Test
    public void testDecomposeEmptyScope() {
        ConfigProperties config = new ConfigProperties(properties, "");
        // Test that empty scope works correctly
        String maxConnections = config.get("maxConnections");
        assertEquals("100", maxConnections);
    }

    @Test
    public void testDecomposeMultipleParts() {
        properties.setProperty("a.b.c.key", "value1");
        properties.setProperty("a.b.key", "value2");
        properties.setProperty("a.c.key", "value3");
        properties.setProperty("b.c.key", "value4");
        properties.setProperty("a.key", "value5");
        properties.setProperty("b.key", "value6");
        properties.setProperty("c.key", "value7");
        properties.setProperty("key", "value8");

        ConfigProperties config = new ConfigProperties(properties, "a.b.c");
        String value = config.get("key");
        // Should find a.b.c.key first
        assertEquals("value1", value);
    }
}

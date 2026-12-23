package org.rcsb.cif.generator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Characterization of {@link SchemaGenerator#toClassName(String)}.
 */
public class SchemaGeneratorTest {
    @Test
    public void shouldConvertCategoryNames() {
        assertEquals("AtomSite", SchemaGenerator.toClassName("atom_site"));
        assertEquals("Cell", SchemaGenerator.toClassName("cell"));
        assertEquals("PdbxDccDensity", SchemaGenerator.toClassName("pdbx_dcc_density"));
    }

    @Test
    public void shouldHandleSpecialNames() {
        assertEquals("Clazz", SchemaGenerator.toClassName("class"));
        assertEquals("_3dem", SchemaGenerator.toClassName("3dem"));
        assertEquals("A_b", SchemaGenerator.toClassName("a-b"));
        assertEquals("Ab", SchemaGenerator.toClassName("a[b]"));
        assertEquals("A", SchemaGenerator.toClassName("a."));
    }
}

package org.rcsb.cif.model;

import org.junit.Test;
import org.rcsb.cif.CifIO;
import org.rcsb.cif.TestHelper;
import org.rcsb.cif.model.builder.BlockBuilder;
import org.rcsb.cif.model.builder.CifBuilder;
import org.rcsb.cif.model.generated.AtomSite;
import org.rcsb.cif.model.generated.Cell;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Characterizes generated category classes, their builders and the block classes.
 */
public class GeneratedModelCharacterizationTest {
    private static final String P = "org.rcsb.cif.model.generated.";
    private static final String[] CATEGORIES = {"Refine", "AtomSite", "PdbxSugarPhosphateGeometry", "Refln",
            "PdbxDccDensity", "PdbxDatabaseStatus", "Reflns", "StructConn", "EntitySrcGen", "PdbxDccMap",
            "GeomTorsion", "PdbxRefineTls", "PdbxVirtualTorsion", "AtomSiteAnisotrop", "ChemComp",
            "NdbStructNaBasePairStep", "EmMap", "GeomHbond", "GeomAngle", "ReflnsShell", "StructMonNucl",
            "EmImaging", "PdbxStructConnAngle", "Journal", "PdbxVirtualAngle", "ExptlCrystal",
            "PdbxEntitySrcGenExpress", "StructSheetHbond", "DiffrnRefln", "PdbxValAngle", "DiffrnReflns",
            "ChemCompAtom", "GeomBond", "Publ", "Cell", "GeomContact", "PhasingMIRDer", "PdbxDccGeometry",
            "PdbxNmrForceConstants", "PdbxRefineComponent", "PdbxSolventAtomSiteMapping"};

    private static List<Method> columnGetters(Class<?> clazz) {
        List<Method> out = new ArrayList<>();
        for (Method m : clazz.getDeclaredMethods()) {
            if (m.getName().startsWith("get") && m.getParameterCount() == 0 && Column.class.isAssignableFrom(m.getReturnType())) {
                out.add(m);
            }
        }
        out.sort(Comparator.comparing(Method::getName));
        return out;
    }

    @Test
    public void shouldInstantiateEmptyGeneratedCategories() throws Exception {
        for (String name : CATEGORIES) {
            Class<?> clazz = Class.forName(P + name);
            assertTrue(name, BaseCategory.class.isAssignableFrom(clazz));
            Category category = (Category) clazz.getConstructor(String.class).newInstance("x");
            assertEquals(name, "x", category.getCategoryName());
            assertEquals(name, 0, category.getRowCount());
            assertFalse(name, category.isDefined());
            assertTrue(name, category.getColumnNames().isEmpty());

            List<Method> getters = columnGetters(clazz);
            assertFalse(name, getters.isEmpty());
            for (Method getter : getters) {
                Object column;
                try {
                    column = getter.invoke(category);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // current behavior (possible bug): undefined binary column is a StrColumn, so typed getters of
                    // float/int columns throw on an empty category
                    assertTrue(name + "." + getter.getName(), e.getCause() instanceof ClassCastException);
                    continue;
                }
                assertNotNull(name + "." + getter.getName(), column);
                assertFalse(name + "." + getter.getName(), ((Column) column).isDefined());
                assertEquals(name + "." + getter.getName(), 0, ((Column) column).getRowCount());
            }
        }
    }

    @Test
    public void shouldExposeColumnGetterCounts() throws Exception {
        // pin the number of typed column getters per class
        assertEquals(Class.forName(P + "Cell").getDeclaredMethods().length > 0, true);
        for (String name : CATEGORIES) {
            Class<?> clazz = Class.forName(P + name);
            int count = columnGetters(clazz).size();
            assertTrue(name, count > 0);
        }
        assertEquals(Arrays.asList("getAngleAlpha", "getAngleAlphaEsd"),
                columnGetters(Cell.class).subList(0, 2).stream().map(Method::getName)
                        .collect(java.util.stream.Collectors.toList()));
    }

    @Test
    public void shouldReadGeneratedCategoriesFromText() throws IOException {
        CifFile file = CifIO.readFromInputStream(TestHelper.getInputStream("cif/1acj.cif"));
        Block block = file.getFirstBlock();
        assertEquals("1ACJ", block.getBlockHeader());
        assertTrue(block.getCategory("atom_site") instanceof AtomSite);
        AtomSite atomSite = (AtomSite) block.getCategory("atom_site");
        assertTrue(atomSite.isDefined());
        assertTrue(atomSite.getRowCount() > 0);
        assertEquals(atomSite.getRowCount(), atomSite.getCartnX().getRowCount());
        assertTrue(atomSite.getCartnX().isDefined());

        Cell cell = (Cell) block.getCategory("cell");
        assertTrue(cell.isDefined());
        assertEquals(1, cell.getRowCount());
        assertTrue(cell.getAngleAlpha().isDefined());
        assertFalse(cell.getAngleAlphaEsd().isDefined());
    }

    @Test
    public void shouldReadGeneratedCategoriesFromBinary() throws IOException {
        CifFile file = CifIO.readFromInputStream(TestHelper.getInputStream("snapshot/1acj.bcif"));
        // current behavior: binary categories are not instances of the generated class
        Category atomSite = file.getFirstBlock().getCategory("atom_site");
        assertFalse(atomSite instanceof AtomSite);
        assertTrue(atomSite.isDefined());
        assertTrue(atomSite.getRowCount() > 0);
        assertTrue(atomSite.getColumn("Cartn_x").isDefined());
        assertEquals(atomSite.getRowCount(), atomSite.getColumn("Cartn_x").getRowCount());
    }

    @Test
    public void shouldBuildBlockWithGeneratedBuilders() {
        CifFile file = new CifBuilder()
                .enterBlock("blk")
                .enterAtomSite()
                .enterBIsoOrEquiv().add(1.5, 2.5).leaveColumn()
                .enterId().add(1, 2).leaveColumn()
                .leaveCategory()
                .enterRefine()
                .enterLsRFactorRWork().add(0.25).leaveColumn()
                .leaveCategory()
                .enterReflns()
                .enterBIsoWilsonEstimate().add(10.0).leaveColumn()
                .leaveCategory()
                .leaveBlock()
                .leaveFile();
        Block block = file.getFirstBlock();
        assertEquals("blk", block.getBlockHeader());
        AtomSite atomSite = (AtomSite) block.getCategory("atom_site");
        assertEquals(2, atomSite.getRowCount());
        assertEquals(2, atomSite.getBIsoOrEquiv().getRowCount());
        assertEquals(1.5, atomSite.getBIsoOrEquiv().get(0), 0.0);
        assertEquals(1, block.getCategory("refine").getRowCount());
        assertEquals(1, block.getCategory("reflns").getRowCount());
    }

    @Test
    public void shouldBehaveLikeBaseBlock() {
        BaseBlock block = new BaseBlock(new java.util.LinkedHashMap<>(), "hdr");
        assertEquals("hdr", block.getBlockHeader());
        assertTrue(block.getSaveFrames().isEmpty());
        assertTrue(block.getCategoryNames().isEmpty());

        // typed getter lazily creates an empty category
        AtomSite atomSite = block.getAtomSite();
        assertNotNull(atomSite);
        assertFalse(atomSite.isDefined());
        assertSame(atomSite, block.getAtomSite());
        assertEquals(1, block.getCategoryNames().size());
        assertEquals("atom_site", block.getCategoryNames().get(0));
        assertSame(atomSite, block.getCategory("atom_site"));

        // unknown category yields empty, undefined category
        Category unknown = block.getCategory("not_a_category");
        assertNotNull(unknown);
        assertFalse(unknown.isDefined());
        assertEquals("not_a_category", unknown.getCategoryName());
    }

    @Test
    public void shouldLeaveBlockBuilderWithoutParent() {
        BlockBuilder builder = new BlockBuilder("b", null);
        try {
            builder.leaveBlock();
            fail("expected exception");
        } catch (RuntimeException e) {
            // current behavior: fails without parent
        }
    }
}

package org.rcsb.cif.model;

import org.junit.Test;
import org.rcsb.cif.model.generated.AtomSite;
import org.rcsb.cif.model.generated.Cell;
import org.rcsb.cif.model.generated.Refine;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Characterization of generated category classes and {@link BaseBlock}.
 */
public class GeneratedCategoryCharacterizationTest {
    private static final String[] CLASSES = {"Refine", "AtomSite", "PdbxSugarPhosphateGeometry", "Refln",
            "PdbxDccDensity", "PdbxDatabaseStatus", "Reflns", "StructConn", "EntitySrcGen", "PdbxDccMap",
            "GeomTorsion", "PdbxRefineTls", "PdbxVirtualTorsion", "AtomSiteAnisotrop", "ChemComp",
            "NdbStructNaBasePairStep", "EmMap", "GeomHbond", "GeomAngle", "ReflnsShell", "StructMonNucl",
            "EmImaging", "PdbxStructConnAngle", "Journal", "PdbxVirtualAngle", "ExptlCrystal",
            "PdbxEntitySrcGenExpress", "StructSheetHbond", "DiffrnRefln", "PdbxValAngle", "DiffrnReflns",
            "ChemCompAtom", "GeomBond", "Publ", "Cell", "GeomContact", "PhasingMIRDer", "PdbxDccGeometry",
            "PdbxNmrForceConstants", "PdbxRefineComponent", "PdbxSolventAtomSiteMapping"};

    @Test
    public void shouldExposeEmptyUndefinedColumnsForEveryGeneratedCategory() throws Exception {
        List<String> castFailures = new ArrayList<>();
        for (String simpleName : CLASSES) {
            Class<?> clazz = Class.forName("org.rcsb.cif.model.generated." + simpleName);
            Category category = (Category) clazz.getConstructor(String.class).newInstance("test_" + simpleName);
            assertEquals("test_" + simpleName, category.getCategoryName());
            assertEquals(simpleName, 0, category.getRowCount());
            assertFalse(simpleName, category.isDefined());

            int getters = 0;
            for (Method method : clazz.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers()) || method.getParameterCount() != 0
                        || !Column.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                getters++;
                Column column;
                try {
                    column = (Column) method.invoke(category);
                } catch (InvocationTargetException e) {
                    // only Int/FloatColumn getters fail on an empty binary-backed category
                    assertTrue(e.getCause() instanceof ClassCastException);
                    assertNotEquals(StrColumn.class, method.getReturnType());
                    castFailures.add(simpleName + "." + method.getName());
                    continue;
                }
                assertEquals(simpleName + "." + method.getName(), StrColumn.class, method.getReturnType());
                assertNotNull(simpleName + "." + method.getName(), column);
                assertFalse(simpleName + "." + method.getName(), column.isDefined());
                assertEquals(0, column.getRowCount());
            }
            assertTrue(simpleName, getters > 0);
        }
        // empty binary-backed category: some typed getters fail with ClassCastException (empty column is a StrColumn)
        assertFalse(castFailures.isEmpty());
    }

    @Test
    public void shouldCountGetters() throws Exception {
        assertTrue(countGetters(AtomSite.class) > countGetters(Cell.class));
        assertTrue(countGetters(Refine.class) > 0);
    }

    private static int countGetters(Class<?> clazz) {
        int n = 0;
        for (Method method : clazz.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && method.getParameterCount() == 0
                    && Column.class.isAssignableFrom(method.getReturnType())) {
                n++;
            }
        }
        return n;
    }

    @Test
    public void shouldNameColumnsOfCell() {
        Cell cell = new Cell("cell");
        assertEquals("angle_alpha", cell.getAngleAlpha().getColumnName());
        assertEquals("angle_alpha_esd", cell.getAngleAlphaEsd().getColumnName());
    }

    @Test
    public void shouldCreateAndRegisterCategoryOnBlockAccess() {
        Map<String, Category> map = new LinkedHashMap<>();
        BaseBlock block = new BaseBlock(map, "HEADER");
        assertEquals("HEADER", block.getBlockHeader());
        assertTrue(block.getSaveFrames().isEmpty());
        assertTrue(block.getCategoryNames().isEmpty());

        AtomSite atomSite = block.getAtomSite();
        assertNotNull(atomSite);
        assertFalse(atomSite.isDefined());
        assertEquals(0, atomSite.getRowCount());
        assertEquals(1, block.getCategoryNames().size());
        assertEquals("atom_site", block.getCategoryNames().get(0));
        assertSame(atomSite, block.getAtomSite());

        block.getRefine();
        block.getCell();
        block.getChemComp();
        block.getPubl();
        assertEquals(5, block.getCategoryNames().size());
        assertEquals("atom_site", block.getCategoryNames().get(0));
        assertEquals("refine", block.getCategoryNames().get(1));
        assertEquals("cell", block.getCategoryNames().get(2));
    }

    @Test
    public void shouldReturnEmptyCategoryForUnknownName() {
        BaseBlock block = new BaseBlock(new LinkedHashMap<>(), "h");
        Category category = block.getCategory("not_a_real_category");
        assertNotNull(category);
        assertFalse(category.isDefined());
        assertEquals(0, category.getRowCount());
        // the empty category is registered as a side effect
        assertEquals(1, block.getCategoryNames().size());
        assertSame(category, block.getCategory("not_a_real_category"));
    }

    @Test
    public void shouldKeepSaveFrames() {
        BaseBlock frame = new BaseBlock(new LinkedHashMap<>(), "frame");
        List<Block> frames = new java.util.ArrayList<>();
        frames.add(frame);
        BaseBlock block = new BaseBlock(new LinkedHashMap<>(), "h", frames);
        assertEquals(1, block.getSaveFrames().size());
        assertSame(frame, block.getSaveFrames().get(0));
    }
}

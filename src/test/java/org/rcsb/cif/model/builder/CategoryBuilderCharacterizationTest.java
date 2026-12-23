package org.rcsb.cif.model.builder;

import org.junit.Test;
import org.rcsb.cif.model.Category;
import org.rcsb.cif.model.CifFile;
import org.rcsb.cif.model.generated.AtomSite;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Characterization of {@link BlockBuilder} and the generated {@link CategoryBuilder} subclasses.
 */
public class CategoryBuilderCharacterizationTest {
    @Test
    public void shouldBuildAtomSite() {
        CifFile file = new CifBuilder()
                .enterBlock("b")
                .enterAtomSite()
                .enterId().add(1, 2).leaveColumn()
                .enterCartnX().add(1.5, 2.25).leaveColumn()
                .leaveCategory()
                .leaveBlock()
                .leaveFile();
        AtomSite atomSite = file.getFirstBlock().getAtomSite();
        assertEquals(2, atomSite.getRowCount());
        assertEquals(1, atomSite.getId().get(0));
        assertEquals(2, atomSite.getId().get(1));
        assertEquals(1.5, atomSite.getCartnX().get(0), 0.0);
        assertEquals(2.25, atomSite.getCartnX().get(1), 0.0);
        assertEquals("Cartn_x", atomSite.getCartnX().getColumnName());
    }

    @Test
    public void shouldEnterAllColumnsOfEachBuilder() throws Exception {
        Class<?>[] builders = {CategoryBuilder.RefineBuilder.class, CategoryBuilder.AtomSiteBuilder.class,
                CategoryBuilder.PdbxSugarPhosphateGeometryBuilder.class, CategoryBuilder.ReflnBuilder.class,
                CategoryBuilder.PdbxDccDensityBuilder.class, CategoryBuilder.PdbxDatabaseStatusBuilder.class};
        for (Class<?> builderClass : builders) {
            Object builder = builderClass.getConstructor(BlockBuilder.class).newInstance(new BlockBuilder("b", null));
            int entered = 0;
            for (Method method : builderClass.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers()) || method.getParameterCount() != 0
                        || !method.getName().startsWith("enter")) {
                    continue;
                }
                assertNotNull(builderClass.getSimpleName() + "." + method.getName(), method.invoke(builder));
                entered++;
            }
            assertTrue(builderClass.getSimpleName(), entered > 0);
        }
    }

    @Test
    public void shouldBuildGenericCategoryWithoutParent() {
        Category category = new CategoryBuilder("custom", null)
                .enterIntColumn("a").add(1, 2, 3).leaveColumn()
                .build();
        assertEquals("custom", category.getCategoryName());
        assertEquals(3, category.getRowCount());
    }

    @Test
    public void shouldRejectLeavingWithoutParent() {
        try {
            new BlockBuilder("b", null).leaveBlock();
            fail();
        } catch (IllegalStateException e) {
            assertEquals("cannot leave block with undefined parent file", e.getMessage());
        }
        try {
            new CategoryBuilder("c", null).leaveCategory();
            fail();
        } catch (IllegalStateException e) {
            assertEquals("cannot leave category with undefined parent block", e.getMessage());
        }
    }
}

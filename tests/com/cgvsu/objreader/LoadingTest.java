package com.cgvsu.objreader;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LoadingTest {
    private static final String POINTS = "  v 0 0 0\nv 1 0 0\nv 0 1 0\n";

    @Test
    void readsRelativeIndicesAndComments() {
        var model = ObjReader.read(POINTS + "f -3 -2 -1 # triangle");
        assertEquals(List.of(0, 1, 2), model.polygons.get(0).getVertexIndices());
    }

    @Test
    void rejectsBrokenFacesAtCorrectLine() {
        for (String face : List.of("1 2", "0 2 3", "1 2 4", "-4 2 3", "1/1 2/1 3/1",
                "1//1 2//1 3//1", "1/1 2 3", "1/ 2 3")) {
            var error = assertThrows(ObjReaderException.class,
                    () -> ObjReader.read(POINTS + "  \nf " + face));
            assertTrue(error.getMessage().contains("line: 5."));
        }
    }

    @Test
    void rejectsEmptyFile() {
        assertThrows(ObjReaderException.class, () -> ObjReader.read("# empty"));
    }
}

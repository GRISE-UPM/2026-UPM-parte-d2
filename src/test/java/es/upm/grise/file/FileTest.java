package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

    @Test
    public void smokeTest() {
        File file = new File(FileType.PROPERTY, null);

        assertNotNull(file);
        assertEquals(FileType.PROPERTY, file.getType());
        assertTrue(file.getContent().isEmpty());
        assertEquals(0, file.getCRC32());
    }

    @Test
    public void addPropertyTest() throws Exception {
        File file = new File(FileType.PROPERTY, null);

        file.addProperty("NAME=John".toCharArray());

        assertEquals("NAME=John", toString(file));
    }

    @Test
    public void addPropertyInvalidContentTest() {
        File file = new File(FileType.PROPERTY, null);

        assertThrows(InvalidContentException.class,
                () -> file.addProperty(null));

        assertThrows(InvalidContentException.class,
                () -> file.addProperty("NAME".toCharArray()));

        assertThrows(InvalidContentException.class,
                () -> file.addProperty("NAME=John=Smith".toCharArray()));

        assertThrows(InvalidContentException.class,
                () -> file.addProperty("=John".toCharArray()));

        assertThrows(InvalidContentException.class,
                () -> file.addProperty("NAME=".toCharArray()));

        assertThrows(InvalidContentException.class,
                () -> file.addProperty(new char[0]));
    }

    @Test
    public void addPropertyWrongFileTypeTest() {
        File file = new File(FileType.IMAGE, null);

        assertThrows(WrongFileTypeException.class,
                () -> file.addProperty("NAME=John".toCharArray()));
    }

    @Test
    public void addImageBytesTest() throws Exception {
        File file = new File(FileType.IMAGE, null);

        file.addImageBytes(new char[]{1, 2});
        file.addImageBytes(new char[]{3, 4});

        assertEquals(4, file.getContent().size());
        assertEquals(Character.valueOf((char) 1), file.getContent().get(0));
        assertEquals(Character.valueOf((char) 4), file.getContent().get(3));
    }

    @Test
    public void addImageBytesInvalidContentTest() {
        File file = new File(FileType.IMAGE, null);

        assertThrows(InvalidContentException.class,
                () -> file.addImageBytes(null));
    }

    @Test
    public void addImageBytesWrongFileTypeTest() {
        File file = new File(FileType.PROPERTY, null);

        assertThrows(WrongFileTypeException.class,
                () -> file.addImageBytes(new char[]{1, 2}));
    }

    @Test
    public void addImageBytesWrongEncodingTest() {
        File file = new File(FileType.IMAGE, null);

        assertThrows(WrongEncodingException.class,
                () -> file.addImageBytes(new char[]{0, 255, 256}));
    }

    @Test
    public void getCRC32PropertyTest() throws Exception {
        File file = new File(FileType.PROPERTY, null);

        file.addProperty("AB".toCharArray());

        assertEquals(3368949847L, file.getCRC32());
    }

    @Test
    public void getCRC32ImageTest() throws Exception {
        File file = new File(FileType.IMAGE, null);

        file.addImageBytes(new char[]{255, 0, 1});

        assertEquals(920575337L, file.getCRC32());
    }

    private String toString(File file) {
        StringBuilder result = new StringBuilder();

        for (Character c : file.getContent()) {
            result.append(c);
        }

        return result.toString();
    }
}
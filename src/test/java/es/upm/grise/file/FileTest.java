package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

    private Location location;
    private File propertyFile;
    private File imageFile;

    @BeforeEach
    void setUp() {
        location = mock(Location.class);
        propertyFile = new File(FileType.PROPERTY, location);
        imageFile = new File(FileType.IMAGE, location);
    }

    private List<Character> toCharacterList(char[] chars) {
        List<Character> list = new ArrayList<>(chars.length);
        for (char c : chars) {
            list.add(c);
        }
        return list;
    }

    /*
     * Constructor and initialization tests
     */

    @Test
    void testConstructorPropertyFileInitializesFieldsCorrectly() {
        assertNotNull(propertyFile.getContent());
        assertTrue(propertyFile.getContent().isEmpty());
        assertEquals(FileType.PROPERTY, propertyFile.getType());
        assertSame(location, propertyFile.getLocation());
    }

    @Test
    void testConstructorImageFileInitializesFieldsCorrectly() {
        assertNotNull(imageFile.getContent());
        assertTrue(imageFile.getContent().isEmpty());
        assertEquals(FileType.IMAGE, imageFile.getType());
        assertSame(location, imageFile.getLocation());
    }

    /*
     * addProperty tests
     */

    @Test
    void testAddPropertyAddsValidKeyValuePair() throws InvalidContentException, WrongFileTypeException {
        char[] property = "DATE=20250919".toCharArray();

        propertyFile.addProperty(property);

        assertEquals(toCharacterList(property), propertyFile.getContent());
    }

    @Test
    void testAddPropertyAppendsToExistingContent() throws InvalidContentException, WrongFileTypeException {
        char[] first = "KEY1=VAL1".toCharArray();
        char[] second = "KEY2=VAL2".toCharArray();

        propertyFile.addProperty(first);
        propertyFile.addProperty(second);

        assertEquals(toCharacterList("KEY1=VAL1KEY2=VAL2".toCharArray()), propertyFile.getContent());
    }

    @Test
    void testAddPropertyMinimalKeyValuePair() throws InvalidContentException, WrongFileTypeException {
        char[] property = "a=b".toCharArray();

        propertyFile.addProperty(property);

        assertEquals(toCharacterList(property), propertyFile.getContent());
    }

    @Test
    void testAddPropertySupportsUnicodeCharacters() throws InvalidContentException, WrongFileTypeException {
        char[] property = "NOMBRE=José€中".toCharArray();

        propertyFile.addProperty(property);

        assertEquals(toCharacterList(property), propertyFile.getContent());
    }

    @Test
    void testAddPropertyNullContentThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyOnImageFileThrowsWrongFileTypeException() {
        assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("DATE=20250919".toCharArray()));
        assertTrue(imageFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyEmptyContentThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyWithoutEqualsSignThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE20250919".toCharArray()));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyWithMultipleEqualsSignsThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=B=C".toCharArray()));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyWithoutKeyThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=VALUE".toCharArray()));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyWithoutValueThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("KEY=".toCharArray()));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyOnlyEqualsSignThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddPropertyInvalidContentPreservesExistingContent() throws InvalidContentException, WrongFileTypeException {
        char[] valid = "KEY=VALUE".toCharArray();
        propertyFile.addProperty(valid);

        assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("INVALID".toCharArray()));
        assertEquals(toCharacterList(valid), propertyFile.getContent());
    }

    /*
     * addImageBytes tests
     */

    @Test
    void testAddImageBytesAddsValidBytesIncludingBoundaries()
            throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
        char[] bytes = new char[] { 0, 0x89, 'P', 'N', 'G', 255 };

        imageFile.addImageBytes(bytes);

        assertEquals(toCharacterList(bytes), imageFile.getContent());
    }

    @Test
    void testAddImageBytesAppendsToExistingContent()
            throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
        char[] part1 = new char[] { 0x89, 'P' };
        char[] part2 = new char[] { 'N', 'G' };

        imageFile.addImageBytes(part1);
        imageFile.addImageBytes(part2);

        assertEquals(toCharacterList(new char[] { 0x89, 'P', 'N', 'G' }), imageFile.getContent());
    }

    @Test
    void testAddImageBytesEmptyArrayDoesNotThrowAndKeepsContent() {
        assertDoesNotThrow(() -> imageFile.addImageBytes(new char[0]));
        assertTrue(imageFile.getContent().isEmpty());
    }

    @Test
    void testAddImageBytesNullContentThrowsInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
        assertTrue(imageFile.getContent().isEmpty());
    }

    @Test
    void testAddImageBytesOnPropertyFileThrowsWrongFileTypeException() {
        assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 1, 2, 3 }));
        assertTrue(propertyFile.getContent().isEmpty());
    }

    @Test
    void testAddImageBytesCharacterGreaterThan255ThrowsWrongEncodingException() {
        assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 256 }));
        assertTrue(imageFile.getContent().isEmpty());
    }

    @Test
    void testAddImageBytesInvalidCharacterDoesNotPartiallyModifyContent()
            throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
        char[] initial = new char[] { 10, 20 };
        imageFile.addImageBytes(initial);

        char[] invalidChunk = new char[] { 30, 255, 256 };
        assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(invalidChunk));

        assertEquals(toCharacterList(initial), imageFile.getContent());
    }

    /*
     * getCRC32 tests
     */

    @Test
    void testGetCRC32EmptyPropertyFileReturnsZeroWithoutCallingFileUtils() {
        try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
            assertEquals(0L, propertyFile.getCRC32());
            fileUtilsMock.verifyNoInteractions();
        }
    }

    @Test
    void testGetCRC32EmptyImageFileReturnsZeroWithoutCallingFileUtils() {
        try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
            assertEquals(0L, imageFile.getCRC32());
            fileUtilsMock.verifyNoInteractions();
        }
    }

    @Test
    void testGetCRC32PropertyFilePassesTwoBytesPerCharToFileUtils()
            throws InvalidContentException, WrongFileTypeException {
        // 'A' = 0x0041, '=' = 0x003D, '€' = 0x20AC
        propertyFile.addProperty(new char[] { 'A', '=', '\u20AC' });
        byte[] expectedBytes = new byte[] {
                0x00, 0x41,
                0x00, 0x3D,
                0x20, (byte) 0xAC
        };

        try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
            fileUtilsMock.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(123456789L);

            long result = propertyFile.getCRC32();

            assertEquals(123456789L, result);
            ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
            fileUtilsMock.verify(() -> FileUtils.calculateCRC32(captor.capture()), times(1));
            assertArrayEquals(expectedBytes, captor.getValue());
        }
    }

    @Test
    void testGetCRC32PropertyFileComputesExpectedCRC32Value()
            throws InvalidContentException, WrongFileTypeException {
        char[] content = "DATE=20250919".toCharArray();
        propertyFile.addProperty(content);

        byte[] expectedBytes = new byte[content.length * 2];
        for (int i = 0; i < content.length; i++) {
            expectedBytes[2 * i] = (byte) (content[i] >> 8);
            expectedBytes[2 * i + 1] = (byte) content[i];
        }
        CRC32 crc32 = new CRC32();
        crc32.update(expectedBytes);

        assertEquals(crc32.getValue(), propertyFile.getCRC32());
    }

    @Test
    void testGetCRC32ImageFilePassesOnlyLeastSignificantByteToFileUtils()
            throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
        imageFile.addImageBytes(new char[] { 0x00, 0x89, 'P', 0xFF });
        byte[] expectedBytes = new byte[] {
                (byte) 0x00,
                (byte) 0x89,
                (byte) 'P',
                (byte) 0xFF
        };

        try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
            fileUtilsMock.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(987654321L);

            long result = imageFile.getCRC32();

            assertEquals(987654321L, result);
            ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
            fileUtilsMock.verify(() -> FileUtils.calculateCRC32(captor.capture()), times(1));
            assertArrayEquals(expectedBytes, captor.getValue());
        }
    }

    @Test
    void testGetCRC32ImageFileComputesExpectedCRC32Value()
            throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
        char[] pngHeader = new char[] { 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };
        imageFile.addImageBytes(pngHeader);

        byte[] expectedBytes = new byte[] {
                (byte) 0x89, (byte) 'P', (byte) 'N', (byte) 'G',
                (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A
        };
        CRC32 crc32 = new CRC32();
        crc32.update(expectedBytes);

        assertEquals(crc32.getValue(), imageFile.getCRC32());
    }
}

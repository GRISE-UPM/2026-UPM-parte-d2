package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.util.Arrays;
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

	@Test
	void testConstructorInitializesPropertyFile() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, propertyFile.getType());
		assertSame(location, propertyFile.getLocation());
	}

	@Test
	void testConstructorInitializesImageFile() {
		assertNotNull(imageFile.getContent());
		assertTrue(imageFile.getContent().isEmpty());
		assertEquals(FileType.IMAGE, imageFile.getType());
		assertSame(location, imageFile.getLocation());
	}

	@Test
	void testAddPropertyAddsKeyValuePairToContent() throws Exception {
		char[] prop = "DATE=20250919".toCharArray();

		propertyFile.addProperty(prop);

		List<Character> expected = Arrays.asList('D', 'A', 'T', 'E', '=', '2', '0', '2', '5', '0', '9', '1', '9');
		assertEquals(expected, propertyFile.getContent());
	}

	@Test
	void testAddPropertyAppendsToExistingContent() throws Exception {
		propertyFile.addProperty("A=1".toCharArray());
		propertyFile.addProperty("B=2".toCharArray());

		List<Character> expected = Arrays.asList('A', '=', '1', 'B', '=', '2');
		assertEquals(expected, propertyFile.getContent());
	}

	@Test
	void testAddPropertyAllowsUnicodeCharacters() throws Exception {
		char[] prop = "MONEDA=€".toCharArray();

		propertyFile.addProperty(prop);

		List<Character> expected = Arrays.asList('M', 'O', 'N', 'E', 'D', 'A', '=', '€');
		assertEquals(expected, propertyFile.getContent());
	}

	@Test
	void testAddPropertyWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void testAddPropertyOnImageFileThrowsWrongFileTypeException() {
		char[] prop = "DATE=20250919".toCharArray();

		assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty(prop));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void testAddPropertyWithEmptyArrayThrowsInvalidContentException() {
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
	void testAddPropertyWithMissingKeyThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=value".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void testAddPropertyWithMissingValueThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("key=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void testAddPropertyWithOnlyEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void testAddPropertyInvalidContentDoesNotModifyExistingContent() throws Exception {
		propertyFile.addProperty("K=V".toCharArray());

		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("INVALID".toCharArray()));
		assertEquals(Arrays.asList('K', '=', 'V'), propertyFile.getContent());
	}

	@Test
	void testAddImageBytesAddsValidBoundaryBytes() throws Exception {
		char[] bytes = new char[] { 0, 127, 255 };

		imageFile.addImageBytes(bytes);

		List<Character> expected = Arrays.asList((char) 0, (char) 127, (char) 255);
		assertEquals(expected, imageFile.getContent());
	}

	@Test
	void testAddImageBytesAppendsToExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 0x89, 0x50 });
		imageFile.addImageBytes(new char[] { 0x4E, 0x47 });

		List<Character> expected = Arrays.asList((char) 0x89, (char) 0x50, (char) 0x4E, (char) 0x47);
		assertEquals(expected, imageFile.getContent());
	}

	@Test
	void testAddImageBytesWithEmptyArrayKeepsContentUnchanged() throws Exception {
		imageFile.addImageBytes(new char[0]);

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void testAddImageBytesWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void testAddImageBytesOnPropertyFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 10, 20 }));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void testAddImageBytesWithCharGreaterThan255ThrowsWrongEncodingException() {
		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 256 }));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void testAddImageBytesWithInvalidCharInArrayDoesNotPartiallyAddContent() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2 });

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 10, 255, 256, 20 }));
		assertEquals(Arrays.asList((char) 1, (char) 2), imageFile.getContent());
	}

	@Test
	void testGetCRC32OnEmptyPropertyFileReturnsZeroWithoutCallingFileUtils() {
		try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
			long crc = propertyFile.getCRC32();

			assertEquals(0L, crc);
			fileUtilsMock.verifyNoInteractions();
		}
	}

	@Test
	void testGetCRC32OnEmptyImageFileReturnsZeroWithoutCallingFileUtils() {
		try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
			long crc = imageFile.getCRC32();

			assertEquals(0L, crc);
			fileUtilsMock.verifyNoInteractions();
		}
	}

	@Test
	void testGetCRC32ForImageFileUsesLeastSignificantByteOnly() throws Exception {
		imageFile.addImageBytes(new char[] { 0x00, 0x41, 0x89, 0xFF });

		try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
			fileUtilsMock.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(123456L);

			long crc = imageFile.getCRC32();

			assertEquals(123456L, crc);
			ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
			fileUtilsMock.verify(() -> FileUtils.calculateCRC32(captor.capture()));
			assertArrayEquals(new byte[] { 0x00, 0x41, (byte) 0x89, (byte) 0xFF }, captor.getValue());
		}
	}

	@Test
	void testGetCRC32ForPropertyFileUsesTwoBytesPerCharacter() throws Exception {
		// 'A' = 0x0041, '=' = 0x003D, '€' = 0x20AC
		propertyFile.addProperty("A=€".toCharArray());

		try (MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class)) {
			fileUtilsMock.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(987654L);

			long crc = propertyFile.getCRC32();

			assertEquals(987654L, crc);
			ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
			fileUtilsMock.verify(() -> FileUtils.calculateCRC32(captor.capture()));
			assertArrayEquals(new byte[] { 0x00, 0x41, 0x00, 0x3D, 0x20, (byte) 0xAC }, captor.getValue());
		}
	}

	@Test
	void testGetCRC32ForImageFileMatchesRealCRC32() throws Exception {
		char[] imageBytes = new char[] { 0x89, 0x50, 0x4E, 0x47, 0xFF };
		imageFile.addImageBytes(imageBytes);

		CRC32 expectedCrc = new CRC32();
		expectedCrc.update(new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, (byte) 0xFF });

		assertEquals(expectedCrc.getValue(), imageFile.getCRC32());
	}

	@Test
	void testGetCRC32ForPropertyFileMatchesRealCRC32() throws Exception {
		propertyFile.addProperty("K=€".toCharArray());

		CRC32 expectedCrc = new CRC32();
		expectedCrc.update(new byte[] { 0x00, 'K', 0x00, '=', 0x20, (byte) 0xAC });

		assertEquals(expectedCrc.getValue(), propertyFile.getCRC32());
	}

}

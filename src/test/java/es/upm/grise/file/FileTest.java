package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

	/*
	 * Helpers
	 */

	private static List<Character> toList(char[] chars) {
		List<Character> list = new ArrayList<>();
		for (char c : chars) {
			list.add(c);
		}
		return list;
	}

	// Independent CRC32 computation, used as the expected value
	private static long crc32Of(byte[] bytes) {
		CRC32 crc = new CRC32();
		crc.update(bytes);
		return crc.getValue();
	}

	/*
	 * Initialization
	 */

	@Test
	void newPropertyFileHasEmptyNonNullContentAndGivenTypeAndLocation() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, propertyFile.getType());
		assertSame(location, propertyFile.getLocation());
	}

	@Test
	void newImageFileHasEmptyNonNullContentAndGivenTypeAndLocation() {
		assertNotNull(imageFile.getContent());
		assertTrue(imageFile.getContent().isEmpty());
		assertEquals(FileType.IMAGE, imageFile.getType());
		assertSame(location, imageFile.getLocation());
	}

	/*
	 * addProperty
	 */

	@Test
	void addPropertyAddsValidKeyValueToContent() throws Exception {
		char[] property = "DATE=20250919".toCharArray();

		propertyFile.addProperty(property);

		assertEquals(toList(property), propertyFile.getContent());
	}

	@Test
	void addPropertyAcceptsMinimalKeyValue() throws Exception {
		propertyFile.addProperty("A=B".toCharArray());

		assertEquals(toList("A=B".toCharArray()), propertyFile.getContent());
	}

	@Test
	void addPropertyAcceptsNonAsciiCharacters() throws Exception {
		char[] property = "precio=€ñ".toCharArray(); // includes characters above 255

		propertyFile.addProperty(property);

		assertEquals(toList(property), propertyFile.getContent());
	}

	@Test
	void addPropertyAppendsToExistingContent() throws Exception {
		propertyFile.addProperty("A=1".toCharArray());
		propertyFile.addProperty("B=2".toCharArray());

		assertEquals(toList("A=1B=2".toCharArray()), propertyFile.getContent());
	}

	@Test
	void addPropertyWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyWithNullContentToImageFileThrowsInvalidContentException() {
		// The null check takes precedence over the file type check
		assertThrows(InvalidContentException.class, () -> imageFile.addProperty(null));
	}

	@Test
	void addPropertyToImageFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("A=1".toCharArray()));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void addPropertyWithEmptyContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyWithoutEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE20250919".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyWithMoreThanOneEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=B=C".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyStartingWithEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=VALUE".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyEndingWithEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("KEY=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addPropertyWithOnlyEqualsSignThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addInvalidPropertyDoesNotModifyExistingContent() throws Exception {
		propertyFile.addProperty("A=1".toCharArray());

		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("INVALID".toCharArray()));

		assertEquals(toList("A=1".toCharArray()), propertyFile.getContent());
	}

	/*
	 * addImageBytes
	 */

	@Test
	void addImageBytesAddsContent() throws Exception {
		char[] bytes = { 0x89, 'P', 'N', 'G' };

		imageFile.addImageBytes(bytes);

		assertEquals(toList(bytes), imageFile.getContent());
	}

	@Test
	void addImageBytesAcceptsBoundaryValues0And255() throws Exception {
		char[] bytes = { 0, 255 };

		imageFile.addImageBytes(bytes);

		assertEquals(toList(bytes), imageFile.getContent());
	}

	@Test
	void addImageBytesAppendsToExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2 });
		imageFile.addImageBytes(new char[] { 3, 4 });

		assertEquals(toList(new char[] { 1, 2, 3, 4 }), imageFile.getContent());
	}

	@Test
	void addImageBytesWithEmptyArrayLeavesContentUnchanged() throws Exception {
		imageFile.addImageBytes(new char[0]);

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void addImageBytesWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void addImageBytesWithNullContentToPropertyFileThrowsInvalidContentException() {
		// The null check takes precedence over the file type check
		assertThrows(InvalidContentException.class, () -> propertyFile.addImageBytes(null));
	}

	@Test
	void addImageBytesToPropertyFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 1, 2 }));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	void addImageBytesWithCharacterAbove255ThrowsWrongEncodingException() {
		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 1, 256 }));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	void addImageBytesWithInvalidCharacterDoesNotAddAnyCharacter() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2 });

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 3, 300, 4 }));

		assertEquals(toList(new char[] { 1, 2 }), imageFile.getContent());
	}

	/*
	 * getCRC32
	 */

	@Test
	void getCRC32OfEmptyPropertyFileIsZero() {
		assertEquals(0L, propertyFile.getCRC32());
	}

	@Test
	void getCRC32OfEmptyImageFileIsZero() {
		assertEquals(0L, imageFile.getCRC32());
	}

	@Test
	void getCRC32OfImageFileUsesOnlyLeastSignificantByte() throws Exception {
		// 0xCBF43926 is the well-known CRC32 check value of "123456789"
		imageFile.addImageBytes("123456789".toCharArray());

		assertEquals(0xCBF43926L, imageFile.getCRC32());
	}

	@Test
	void getCRC32OfImageFileWithHighValuesMatchesExpected() throws Exception {
		imageFile.addImageBytes(new char[] { 0x00, 0x7F, 0x80, 0xFF });

		byte[] expectedBytes = { 0x00, 0x7F, (byte) 0x80, (byte) 0xFF };
		assertEquals(crc32Of(expectedBytes), imageFile.getCRC32());
	}

	@Test
	void getCRC32OfPropertyFileUsesTwoBytesPerCharacter() throws Exception {
		propertyFile.addProperty("A=1".toCharArray());

		byte[] expectedBytes = { 0x00, 0x41, 0x00, 0x3D, 0x00, 0x31 };
		assertEquals(crc32Of(expectedBytes), propertyFile.getCRC32());
	}

	@Test
	void getCRC32OfPropertyFileKeepsHighByteOfNonAsciiCharacters() throws Exception {
		propertyFile.addProperty("A=€".toCharArray()); // euro sign, U+20AC

		byte[] expectedBytes = { 0x00, 0x41, 0x00, 0x3D, 0x20, (byte) 0xAC };
		assertEquals(crc32Of(expectedBytes), propertyFile.getCRC32());
	}

	@Test
	void getCRC32CoversAllContentAddedInSeveralCalls() throws Exception {
		imageFile.addImageBytes("1234".toCharArray());
		imageFile.addImageBytes("56789".toCharArray());

		assertEquals(0xCBF43926L, imageFile.getCRC32());
	}

	@Test
	void getCRC32ChangesWhenContentChanges() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2, 3 });
		long before = imageFile.getCRC32();

		imageFile.addImageBytes(new char[] { 4 });

		assertTrue(before != imageFile.getCRC32());
		assertEquals(crc32Of(new byte[] { 1, 2, 3, 4 }), imageFile.getCRC32());
	}

	@Test
	void sameContentGivesDifferentCRC32InImageAndPropertyFiles() throws Exception {
		// Same characters, but the property file hashes two bytes per character
		char[] chars = "A=1".toCharArray();
		File image = new File(FileType.IMAGE, location);
		image.addImageBytes(chars);
		propertyFile.addProperty(chars);

		assertTrue(image.getCRC32() != propertyFile.getCRC32());
		assertEquals(crc32Of(new byte[] { 0x41, 0x3D, 0x31 }), image.getCRC32());
	}

}

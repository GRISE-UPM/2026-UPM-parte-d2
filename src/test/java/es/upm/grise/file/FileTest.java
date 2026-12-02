package es.upm.grise.file;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;
	private File propertyFile;
	private File imageFile;

	@BeforeEach
	public void setUp() {
		location = mock(Location.class);
		propertyFile = new File(FileType.PROPERTY, location);
		imageFile = new File(FileType.IMAGE, location);
	}

	/*
	 * Helper: list of characters of a string, as stored in File.content
	 */
	private static ArrayList<Character> chars(String text) {
		ArrayList<Character> list = new ArrayList<>();
		for (char c : text.toCharArray()) {
			list.add(c);
		}
		return list;
	}

	/*
	 * Initialization
	 */

	@Test
	public void newFileHasEmptyContentThatIsNotNull() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
		assertNotNull(imageFile.getContent());
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void newFileAssignsTheTypeReceivedInTheConstructor() {
		assertEquals(FileType.PROPERTY, propertyFile.getType());
		assertEquals(FileType.IMAGE, imageFile.getType());
	}

	@Test
	public void newFileAssignsTheLocationReceivedInTheConstructor() {
		assertSame(location, propertyFile.getLocation());
		assertSame(location, imageFile.getLocation());
	}

	/*
	 * addProperty: normal behaviour
	 */

	@Test
	public void addPropertyAddsTheContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		assertEquals(chars("DATE=20250919"), propertyFile.getContent());
	}

	@Test
	public void addPropertyAppendsToTheExistingContent() throws Exception {
		propertyFile.addProperty("A=B".toCharArray());
		propertyFile.addProperty("C=D".toCharArray());

		assertEquals(chars("A=BC=D"), propertyFile.getContent());
	}

	@Test
	public void addPropertyAcceptsUnicodeCharactersAbove255() throws Exception {
		propertyFile.addProperty("\u0141=\u20AC".toCharArray());

		assertEquals(chars("\u0141=\u20AC"), propertyFile.getContent());
	}

	/*
	 * addProperty: errors
	 */

	@Test
	public void addPropertyWithNullContentThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null)));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyToImageFileThrowsWrongFileTypeException() {
		assertNotNull(assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("A=B".toCharArray())));

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithNullContentIsCheckedBeforeFileType() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> imageFile.addProperty(null)));
	}

	@Test
	public void addPropertyWithoutEqualsSignThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("AB".toCharArray())));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyStartingWithEqualsSignThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=B".toCharArray())));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyEndingWithEqualsSignThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=".toCharArray())));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithMoreThanOneEqualsSignThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=B=C".toCharArray())));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithEmptyContentThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0])));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	/*
	 * addImageBytes: normal behaviour
	 */

	@Test
	public void addImageBytesAddsTheContentIncludingLimitValues() throws Exception {
		imageFile.addImageBytes(new char[] { 0, 1, 255 });

		assertEquals(3, imageFile.getContent().size());
		assertEquals(Character.valueOf((char) 0), imageFile.getContent().get(0));
		assertEquals(Character.valueOf((char) 1), imageFile.getContent().get(1));
		assertEquals(Character.valueOf((char) 255), imageFile.getContent().get(2));
	}

	@Test
	public void addImageBytesAppendsToTheExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 10, 20 });
		imageFile.addImageBytes(new char[] { 30 });

		assertEquals(3, imageFile.getContent().size());
		assertEquals(Character.valueOf((char) 10), imageFile.getContent().get(0));
		assertEquals(Character.valueOf((char) 20), imageFile.getContent().get(1));
		assertEquals(Character.valueOf((char) 30), imageFile.getContent().get(2));
	}

	@Test
	public void addImageBytesWithEmptyArrayLeavesContentUnchanged() throws Exception {
		imageFile.addImageBytes(new char[0]);

		assertTrue(imageFile.getContent().isEmpty());
	}

	/*
	 * addImageBytes: errors
	 */

	@Test
	public void addImageBytesWithNullContentThrowsInvalidContentException() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null)));

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesToPropertyFileThrowsWrongFileTypeException() {
		assertNotNull(assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 1, 2 })));

		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesWithNullContentIsCheckedBeforeFileType() {
		assertNotNull(assertThrows(InvalidContentException.class, () -> propertyFile.addImageBytes(null)));
	}

	@Test
	public void addImageBytesWithCharacterAbove255ThrowsWrongEncodingException() {
		assertNotNull(assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { '\u0100' })));

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesWithInvalidCharacterDoesNotAddAnyCharacter() {
		assertNotNull(assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 10, 20, '\u0100' })));

		assertTrue(imageFile.getContent().isEmpty());
	}

	/*
	 * getCRC32
	 */

	@Test
	public void crc32OfEmptyPropertyFileIsZero() {
		assertEquals(0L, propertyFile.getCRC32());
	}

	@Test
	public void crc32OfEmptyImageFileIsZero() {
		assertEquals(0L, imageFile.getCRC32());
	}

	@Test
	public void crc32OfImageFileUsesOnlyOneByteForEachCharacter() throws Exception {
		// CRC32 of the ASCII bytes "123456789" (standard check value 0xCBF43926)
		imageFile.addImageBytes("123456789".toCharArray());

		assertEquals(3421780262L, imageFile.getCRC32());
	}

	@Test
	public void crc32OfImageFileIncludesLimitByteValues() throws Exception {
		// CRC32 of the bytes 0x00 0xFF 0x80
		imageFile.addImageBytes(new char[] { 0, 255, 128 });

		assertEquals(2178787136L, imageFile.getCRC32());
	}

	@Test
	public void crc32OfPropertyFileUsesTwoBytesForEachCharacter() throws Exception {
		// CRC32 of the bytes 0x00 0x41 0x00 0x3D 0x00 0x42 ("A=B" in UTF-16, high byte first)
		propertyFile.addProperty("A=B".toCharArray());

		assertEquals(1613792805L, propertyFile.getCRC32());
	}

	@Test
	public void crc32OfPropertyFileKeepsTheHighByteOfUnicodeCharacters() throws Exception {
		// CRC32 of the bytes 0x01 0x41 0x00 0x3D 0x00 0x42 ("\u0141=B" in UTF-16, high byte first)
		propertyFile.addProperty("\u0141=B".toCharArray());

		assertEquals(2876003712L, propertyFile.getCRC32());
	}

}
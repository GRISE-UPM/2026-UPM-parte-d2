package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;

	@BeforeEach
	void setUp() {
		location = mock(Location.class);
		when(location.getLocation()).thenReturn(Path.of("data", "resource"));
	}

	@Test
	void constructorInitializesAnEmptyPropertyFileAndRetainsLocation() {
		File file = new File(FileType.PROPERTY, location);

		assertTrue(file.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, file.getType());
		assertEquals(location, file.getLocation());
		assertEquals(Path.of("data", "resource"), file.getLocation().getLocation());
	}

	@Test
	void constructorRetainsImageType() {
		File file = new File(FileType.IMAGE, location);

		assertTrue(file.getContent().isEmpty());
		assertEquals(FileType.IMAGE, file.getType());
		assertEquals(location, file.getLocation());
	}

	@Test
	void addPropertyRejectsNullContent() {
		File file = new File(FileType.PROPERTY, location);

		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addPropertyRejectsImageFiles() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(WrongFileTypeException.class, () -> file.addProperty("KEY=value".toCharArray()));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addPropertyRejectsInvalidKeyValueFormats() {
		File file = new File(FileType.PROPERTY, location);

		assertThrows(InvalidContentException.class, () -> file.addProperty(new char[0]));
		assertThrows(InvalidContentException.class, () -> file.addProperty("KEY".toCharArray()));
		assertThrows(InvalidContentException.class, () -> file.addProperty("KEY=value=extra".toCharArray()));
		assertThrows(InvalidContentException.class, () -> file.addProperty("=value".toCharArray()));
		assertThrows(InvalidContentException.class, () -> file.addProperty("KEY=".toCharArray()));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addPropertyAppendsValidContentToExistingContent() throws Exception {
		File file = new File(FileType.PROPERTY, location);

		file.addProperty("DATE=20250919".toCharArray());
		file.addProperty("VERSION=1".toCharArray());

		assertEquals(
			Arrays.asList(
				'D', 'A', 'T', 'E', '=', '2', '0', '2', '5', '0', '9', '1', '9',
				'V', 'E', 'R', 'S', 'I', 'O', 'N', '=', '1'
			),
			file.getContent()
		);
	}

	@Test
	void addImageBytesRejectsNullContent() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addImageBytesRejectsPropertyFiles() {
		File file = new File(FileType.PROPERTY, location);

		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[] { 0, 255 }));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addImageBytesRejectsCharactersAbove255() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(WrongEncodingException.class, () -> file.addImageBytes(new char[] { 65, 256 }));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addImageBytesAppendsValidBytesToExistingContent() throws Exception {
		File file = new File(FileType.IMAGE, location);

		file.addImageBytes(new char[] { 137, 80 });
		file.addImageBytes(new char[] { 78, 71 });

		assertEquals(
			Arrays.asList((char) 137, (char) 80, (char) 78, (char) 71),
			file.getContent()
		);
	}

	@Test
	void addImageBytesAcceptsTheBoundaryValues() throws Exception {
		File file = new File(FileType.IMAGE, location);

		file.addImageBytes(new char[] { 0, 255 });

		assertEquals(Arrays.asList((char) 0, (char) 255), file.getContent());
	}

	@Test
	void getCRC32ReturnsZeroForEmptyContent() {
		assertEquals(0L, new File(FileType.PROPERTY, location).getCRC32());
		assertEquals(0L, new File(FileType.IMAGE, location).getCRC32());
	}

	@Test
	void getCRC32UsesTwoBytesPerPropertyCharacter() throws Exception {
		File file = new File(FileType.PROPERTY, location);
		file.addProperty("A=\u0102".toCharArray());

		assertEquals(calculateCRC32(new byte[] {
			0, 65, 0, 61, 1, 2
		}), file.getCRC32());
	}

	@Test
	void getCRC32UsesOnlyLowByteForImageCharacters() {
		File file = new File(FileType.IMAGE, location);
		file.getContent().add((char) 0x0123);
		file.getContent().add((char) 0x00FF);

		assertEquals(calculateCRC32(new byte[] { 0x23, (byte) 0xFF }), file.getCRC32());
	}

	private long calculateCRC32(byte[] bytes) {
		CRC32 crc32 = new CRC32();
		crc32.update(bytes);
		return crc32.getValue();
	}

}

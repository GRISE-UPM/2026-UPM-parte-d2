package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockedStatic;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private final Location location = mock(Location.class);

	@Test
	void constructorCreatesEmptyContentAndKeepsTypeAndLocation() {
		for (FileType type : FileType.values()) {
			File file = new File(type, location);

			assertTrue(file.getContent().isEmpty());
			assertEquals(type, file.getType());
			assertSame(location, file.getLocation());
		}
	}

	@Test
	void addPropertyAppendsUnicodePairsInOrder() throws Exception {
		File file = new File(FileType.PROPERTY, location);

		file.addProperty("a=\u00E9".toCharArray());
		file.addProperty("b=\u20AC".toCharArray());

		assertEquals(List.of('a', '=', '\u00E9', 'b', '=', '\u20AC'), file.getContent());
	}

	@Test
	void addPropertyRejectsNullContent() {
		File file = new File(FileType.PROPERTY, location);

		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addPropertyRejectsImageFiles() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes(new char[] {'x'});

		assertThrows(WrongFileTypeException.class, () -> file.addProperty("a=b".toCharArray()));
		assertEquals(List.of('x'), file.getContent());
	}

	@TestFactory
	Stream<DynamicTest> addPropertyRejectsMalformedPairs() {
		return Stream.of("", "key", "=value", "key=", "a=b=c")
				.map(text -> dynamicTest("rejects malformed property \"" + text + "\"", () -> {
					File file = new File(FileType.PROPERTY, location);
					file.addProperty("a=b".toCharArray());

					assertThrows(InvalidContentException.class, () -> file.addProperty(text.toCharArray()));
					assertEquals(List.of('a', '=', 'b'), file.getContent());
				}));
	}

	@Test
	void addImageBytesAppendsChunksIncludingBothByteBoundaries() throws Exception {
		File file = new File(FileType.IMAGE, location);

		file.addImageBytes(new char[] {0, 127});
		file.addImageBytes(new char[] {128, 255});

		assertEquals(List.of((char) 0, (char) 127, (char) 128, (char) 255), file.getContent());
	}

	@Test
	void addImageBytesRejectsNullContent() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addImageBytesRejectsPropertyFiles() throws Exception {
		File file = new File(FileType.PROPERTY, location);
		file.addProperty("a=b".toCharArray());

		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[] {0}));
		assertEquals(List.of('a', '=', 'b'), file.getContent());
	}

	@Test
	void addImageBytesRejectsAnOutOfRangeCharacterWithoutAppendingTheChunk() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes(new char[] {'x'});

		assertThrows(WrongEncodingException.class, () -> file.addImageBytes(new char[] {255, 256}));
		assertEquals(List.of('x'), file.getContent());
	}

	@Test
	void crc32IsZeroForEmptyFilesOfEitherType() {
		for (FileType type : FileType.values()) {
			assertEquals(0L, new File(type, location).getCRC32());
		}
	}

	@Test
	void propertyCrc32UsesBothBytesOfEachCharacter() throws Exception {
		File file = new File(FileType.PROPERTY, location);
		file.addProperty("k=\u20AC".toCharArray());
		byte[] expectedBytes = {0x00, 0x6B, 0x00, 0x3D, 0x20, (byte) 0xAC};
		long expectedCrc = 0xFEDCBA98L;

		try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
			utils.when(() -> FileUtils.calculateCRC32(aryEq(expectedBytes))).thenReturn(expectedCrc);

			assertEquals(expectedCrc, file.getCRC32());
			utils.verify(() -> FileUtils.calculateCRC32(aryEq(expectedBytes)));
		}
	}

	@Test
	void imageCrc32UsesOnlyOneBytePerCharacter() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes(new char[] {0, 128, 255});
		byte[] expectedBytes = {0x00, (byte) 0x80, (byte) 0xFF};
		long expectedCrc = 0x89ABCDEFL;

		try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
			utils.when(() -> FileUtils.calculateCRC32(aryEq(expectedBytes))).thenReturn(expectedCrc);

			assertEquals(expectedCrc, file.getCRC32());
			utils.verify(() -> FileUtils.calculateCRC32(aryEq(expectedBytes)));
		}
	}

	@Test
	void crc32ReturnsTheKnownChecksumForStandardTestBytes() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes("123456789".toCharArray());

		assertEquals(0xCBF43926L, file.getCRC32());
	}
}

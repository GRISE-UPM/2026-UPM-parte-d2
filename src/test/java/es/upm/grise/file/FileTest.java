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

import java.util.ArrayList;
import java.util.List;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

/**
 * Pruebas de unidad de la clase File, derivadas de ESP-FileSpecification.pdf.
 *
 * Location se simula con Mockito (mock) y FileUtils.calculateCRC32() con
 * Mockito (mockStatic), de modo que se prueba File de forma aislada.
 */
class FileTest {

    private static final long CRC_SIMULADO = 123456789L;

    private Location location;
    private File property;
    private File image;

    @BeforeEach
    void setUp() {
        location = mock(Location.class);
        property = new File(FileType.PROPERTY, location);
        image = new File(FileType.IMAGE, location);
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private static List<Character> listOf(char... chars) {
        List<Character> list = new ArrayList<>();
        for (char c : chars) {
            list.add(c);
        }
        return list;
    }

    // ------------------------------------------------------------------
    // Constructor / inicialización
    // ------------------------------------------------------------------

    @Test
    void constructor_contentEmpiezaVacioYNoNulo() {
        assertNotNull(property.getContent());
        assertTrue(property.getContent().isEmpty());
        assertNotNull(image.getContent());
        assertTrue(image.getContent().isEmpty());
    }

    @Test
    void constructor_asignaTypeProperty() {
        assertEquals(FileType.PROPERTY, property.getType());
    }

    @Test
    void constructor_asignaTypeImage() {
        assertEquals(FileType.IMAGE, image.getType());
    }

    @Test
    void constructor_asignaLocation() {
        assertSame(location, property.getLocation());
        assertSame(location, image.getLocation());
    }

    // ------------------------------------------------------------------
    // addProperty
    // ------------------------------------------------------------------

    @Test
    void addProperty_parClaveValorValido_seAnadeAlContent() throws Exception {
        property.addProperty("DATE=20250919".toCharArray());

        assertEquals(listOf("DATE=20250919".toCharArray()), property.getContent());
    }

    @Test
    void addProperty_variasLlamadas_seAnadenAlContenidoExistente() throws Exception {
        property.addProperty("DATE=20250919".toCharArray());
        property.addProperty("AUTHOR=Ana".toCharArray());

        assertEquals(listOf("DATE=20250919AUTHOR=Ana".toCharArray()), property.getContent());
    }

    @Test
    void addProperty_caracteresUnicodeFueraDeLatin1_seAnaden() throws Exception {
        char[] contenido = "PRECIO=5\u20AC".toCharArray(); // '€' = U+20AC > 255

        property.addProperty(contenido);

        assertEquals(listOf(contenido), property.getContent());
    }

    @Test
    void addProperty_contentNulo_lanzaInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> property.addProperty(null));
    }

    @Test
    void addProperty_contentNulo_noModificaElContent() {
        assertThrows(InvalidContentException.class, () -> property.addProperty(null));

        assertTrue(property.getContent().isEmpty());
    }

    @Test
    void addProperty_fileTipoImage_lanzaWrongFileTypeException() {
        assertThrows(WrongFileTypeException.class,
                () -> image.addProperty("DATE=20250919".toCharArray()));
    }

    @Test
    void addProperty_fileTipoImage_noModificaElContent() {
        assertThrows(WrongFileTypeException.class,
                () -> image.addProperty("DATE=20250919".toCharArray()));

        assertTrue(image.getContent().isEmpty());
    }

    @Test
    void addProperty_sinSignoIgual_lanzaInvalidContentException() {
        assertThrows(InvalidContentException.class,
                () -> property.addProperty("DATE20250919".toCharArray()));
    }

    @Test
    void addProperty_arrayVacio_lanzaInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> property.addProperty(new char[0]));
    }

    @Test
    void addProperty_formatoInvalido_noModificaElContent() throws Exception {
        property.addProperty("DATE=20250919".toCharArray());

        assertThrows(InvalidContentException.class,
                () -> property.addProperty("SINIGUAL".toCharArray()));

        assertEquals(listOf("DATE=20250919".toCharArray()), property.getContent());
    }

    // ------------------------------------------------------------------
    // addImageBytes
    // ------------------------------------------------------------------

    @Test
    void addImageBytes_contentValido_seAnadeAlContent() throws Exception {
        char[] bytes = { 0x89, 'P', 'N', 'G', 0x0D, 0x0A };

        image.addImageBytes(bytes);

        assertEquals(listOf(bytes), image.getContent());
    }

    @Test
    void addImageBytes_variasLlamadas_seAnadenAlContenidoExistente() throws Exception {
        image.addImageBytes(new char[] { 0x89, 'P', 'N', 'G' });
        image.addImageBytes(new char[] { 0x0D, 0x0A, 0x1A, 0x0A });

        assertEquals(listOf(new char[] { 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A }),
                image.getContent());
    }

    @Test
    void addImageBytes_valorLimiteInferiorCero_seAcepta() throws Exception {
        image.addImageBytes(new char[] { 0 });

        assertEquals(listOf((char) 0), image.getContent());
    }

    @Test
    void addImageBytes_valorLimiteSuperior255_seAcepta() throws Exception {
        image.addImageBytes(new char[] { 255 });

        assertEquals(listOf((char) 255), image.getContent());
    }

    @Test
    void addImageBytes_contentNulo_lanzaInvalidContentException() {
        assertThrows(InvalidContentException.class, () -> image.addImageBytes(null));
    }

    @Test
    void addImageBytes_fileTipoProperty_lanzaWrongFileTypeException() {
        assertThrows(WrongFileTypeException.class,
                () -> property.addImageBytes(new char[] { 0x89, 'P' }));
    }

    @Test
    void addImageBytes_fileTipoProperty_noModificaElContent() {
        assertThrows(WrongFileTypeException.class,
                () -> property.addImageBytes(new char[] { 0x89, 'P' }));

        assertTrue(property.getContent().isEmpty());
    }

    @Test
    void addImageBytes_caracterMayorQue255_lanzaWrongEncodingException() {
        assertThrows(WrongEncodingException.class,
                () -> image.addImageBytes(new char[] { 256 }));
    }

    @Test
    void addImageBytes_caracterMayorQue255EnMitadDelArray_lanzaWrongEncodingException() {
        assertThrows(WrongEncodingException.class,
                () -> image.addImageBytes(new char[] { 'A', 'B', 0x20AC, 'C' }));
    }

    @Test
    void addImageBytes_caracterMayorQue255_noAnadeNingunCaracter() throws Exception {
        image.addImageBytes(new char[] { 1, 2, 3 });

        assertThrows(WrongEncodingException.class,
                () -> image.addImageBytes(new char[] { 'A', 'B', 0x20AC, 'C' }));

        assertEquals(listOf(new char[] { 1, 2, 3 }), image.getContent());
    }

    // ------------------------------------------------------------------
    // getCRC32
    // ------------------------------------------------------------------

    @Test
    void getCRC32_propertyVacio_devuelveCeroSinCalcular() {
        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            assertEquals(0L, property.getCRC32());
        }
    }

    @Test
    void getCRC32_imageVacio_devuelveCeroSinCalcular() {
        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            assertEquals(0L, image.getCRC32());
        }
    }

    @Test
    void getCRC32_property_devuelveElValorCalculadoPorFileUtils() throws Exception {
        property.addProperty("DATE=20250919".toCharArray());

        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            assertEquals(CRC_SIMULADO, property.getCRC32());
        }
    }

    @Test
    void getCRC32_property_usaLosDosBytesDeCadaCaracter() throws Exception {
        char[] contenido = "K=\u20AC\u00F1".toCharArray(); // incluye caracteres con byte alto != 0
        property.addProperty(contenido);

        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            property.getCRC32();

            ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
            utils.verify(() -> FileUtils.calculateCRC32(captor.capture()));
            byte[] bytes = captor.getValue();

            assertEquals(contenido.length * 2, bytes.length);
            // Cada carácter aporta sus dos bytes (el orden no lo fija la especificación)
            for (int i = 0; i < contenido.length; i++) {
                byte alto = (byte) (contenido[i] >> 8);
                byte bajo = (byte) (contenido[i] & 0xFF);
                byte b1 = bytes[2 * i];
                byte b2 = bytes[2 * i + 1];
                boolean ok = (b1 == alto && b2 == bajo) || (b1 == bajo && b2 == alto);
                assertTrue(ok, "El carácter en la posición " + i + " no se convirtió en sus dos bytes");
            }
        }
    }

    @Test
    void getCRC32_image_devuelveElValorCalculadoPorFileUtils() throws Exception {
        image.addImageBytes(new char[] { 0x89, 'P', 'N', 'G' });

        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            assertEquals(CRC_SIMULADO, image.getCRC32());
        }
    }

    @Test
    void getCRC32_image_soloUsaElByteMenosSignificativo() throws Exception {
        char[] contenido = { 0x89, 'P', 'N', 'G', 0x00, 0xFF };
        image.addImageBytes(contenido);

        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            image.getCRC32();

            ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
            utils.verify(() -> FileUtils.calculateCRC32(captor.capture()));

            byte[] esperado = { (byte) 0x89, 'P', 'N', 'G', 0x00, (byte) 0xFF };
            assertArrayEquals(esperado, captor.getValue());
        }
    }

    @Test
    void getCRC32_llamadasConsecutivas_reflejanElContentActual() throws Exception {
        image.addImageBytes(new char[] { 1, 2 });

        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.calculateCRC32(any(byte[].class))).thenReturn(CRC_SIMULADO);

            image.getCRC32();
            image.addImageBytes(new char[] { 3 });
            image.getCRC32();

            ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
            utils.verify(() -> FileUtils.calculateCRC32(captor.capture()), org.mockito.Mockito.times(2));

            assertArrayEquals(new byte[] { 1, 2 }, captor.getAllValues().get(0));
            assertArrayEquals(new byte[] { 1, 2, 3 }, captor.getAllValues().get(1));
        }
    }
}
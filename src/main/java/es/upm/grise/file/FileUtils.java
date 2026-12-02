package es.upm.grise.file;

import java.util.zip.CRC32;

public interface FileUtils {

	public static long calculateCRC32(byte[] bytes) {

	    CRC32 crc = new CRC32();
	    crc.update(bytes);
	    return crc.getValue();
	}
}

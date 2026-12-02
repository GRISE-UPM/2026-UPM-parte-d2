package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

public class File {

    private ArrayList<Character> content;
    private FileType type;
    private Location location;

    public File(FileType type, Location location) {

    	content = new ArrayList<Character>();

    	this.type = type;

    	this.location = location;
    }

    public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {

    	if(content == null) {

    		throw new InvalidContentException();
    	}

    	if(type == FileType.IMAGE) {

    		throw new WrongFileTypeException();
    	}

    	int numEquals = 0;
    	for(char c : content) {

    		if(c == '=') {

    			numEquals++;
    		}
    	}

    	if (content.length == 0 || numEquals != 1 || content[0] == '=' || content[content.length - 1] == '=') {

    	    throw new InvalidContentException();
    	}

    	for(char c : content) {

        	this.content.add(c);
    	}
    }

    public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {

    	if(content == null) {

    		throw new InvalidContentException();
    	}

    	if(type == FileType.PROPERTY) {

    		throw new WrongFileTypeException();
    	}

    	for(char c : content) {

    		if(c > 255) {

    			throw new WrongEncodingException();
    		}
    	}

    	for(char c : content) {

        	this.content.add(c);
    	}
    }

    public long getCRC32() {

        if (content.isEmpty()) {

            return 0;
        }

        byte[] bytes;

        if (type == FileType.IMAGE) {

            bytes = new byte[content.size()];

            for (int i = 0; i < content.size(); i++) {

                bytes[i] = (byte) (content.get(i) & 0xFF);
            }
        } else {

            bytes = new byte[content.size() * 2];

            for (int i = 0; i < content.size(); i++) {

                char c = content.get(i);
                bytes[2 * i] = (byte) (c >> 8);
                bytes[2 * i + 1] = (byte) c;
            }
        }

        return FileUtils.calculateCRC32(bytes);
    }

    /*
     * getters
     */

    public ArrayList<Character> getContent() {
        return content;
    }

    public FileType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }
}

package com.nexabank.portal.util;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.util.Base64;

public class SerializationUtil {
    public Object restoreSessionPayload(String base64Data) throws Exception {
        byte[] raw = Base64.getDecoder().decode(base64Data);
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(raw))) {
            return ois.readObject();
        }
    }
}

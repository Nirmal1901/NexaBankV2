package com.nexabank.portal.util;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.util.Base64;

public class SerializationUtil {
    private static final int MAX_PAYLOAD_BYTES = 65536;
    private static final ObjectInputFilter ALLOW_LIST_FILTER = ObjectInputFilter.Config.createFilter(
            "com.nexabank.portal.model.User;java.lang.String;java.lang.Number;java.math.BigDecimal;!*");

    public Object restoreSessionPayload(String base64Data) throws Exception {
        byte[] raw = Base64.getDecoder().decode(base64Data);
        if (raw.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("Serialized payload exceeds maximum allowed size");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(raw))) {
            ois.setObjectInputFilter(ALLOW_LIST_FILTER);
            return ois.readObject();
        }
    }
}

package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nexabank.portal.model.User;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;
import java.util.HashMap;
import org.junit.jupiter.api.Test;

class SerializationUtilTest {

    private final SerializationUtil serializationUtil = new SerializationUtil();

    private static String serialize(Object value) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(value);
        }
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    @Test
    void roundTripsAnAllowListedUser() throws Exception {
        User original = new User("alice", "pbkdf2$120000$salt$hash", "USER", "alice@nexabank.local");
        Object restored = serializationUtil.restoreSessionPayload(serialize(original));
        User user = assertInstanceOf(User.class, restored);
        assertEquals("alice", user.getUsername());
        assertEquals("USER", user.getRole());
        assertEquals("alice@nexabank.local", user.getEmail());
    }

    @Test
    void rejectsSerializedHashMapOutsideTheAllowList() throws Exception {
        HashMap<String, String> map = new HashMap<>();
        map.put("k", "v");
        String payload = serialize(map);
        assertThrows(Exception.class, () -> serializationUtil.restoreSessionPayload(payload));
    }

    @Test
    void rejectsSerializedJdkCollectionOutsideTheAllowList() throws Exception {
        String payload = serialize(new java.util.ArrayList<>(java.util.List.of("a", "b")));
        assertThrows(Exception.class, () -> serializationUtil.restoreSessionPayload(payload));
    }

    @Test
    void rejectsOversizedPayload() {
        String oversized = Base64.getEncoder().encodeToString(new byte[70000]);
        assertThrows(IllegalArgumentException.class, () -> serializationUtil.restoreSessionPayload(oversized));
    }
}

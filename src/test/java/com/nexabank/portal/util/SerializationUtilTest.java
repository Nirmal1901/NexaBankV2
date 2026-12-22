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
    void roundTripsAnAllowListedUserWithAllFieldsIntact() throws Exception {
        User original = new User("admin", "pbkdf2$120000$c2FsdA$U0VFRC1BRE1JTg", "ADMIN", "admin@nexabank.local");
        User restored = assertInstanceOf(User.class,
                serializationUtil.restoreSessionPayload(serialize(original)));
        assertEquals("admin", restored.getUsername());
        assertEquals("pbkdf2$120000$c2FsdA$U0VFRC1BRE1JTg", restored.getPasswordHash());
        assertEquals("ADMIN", restored.getRole());
        assertEquals("admin@nexabank.local", restored.getEmail());
    }

    @Test
    void roundTripsAnAllowListedUserWithNullFields() throws Exception {
        User original = new User("bob", null, "USER", null);
        User restored = assertInstanceOf(User.class,
                serializationUtil.restoreSessionPayload(serialize(original)));
        assertEquals("bob", restored.getUsername());
        assertEquals("USER", restored.getRole());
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

    @Test
    void rejectsMalformedBase64Payload() {
        assertThrows(IllegalArgumentException.class,
                () -> serializationUtil.restoreSessionPayload("not-valid-base64!!!"));
    }

    @Test
    void rejectsEmptyPayload() {
        assertThrows(Exception.class, () -> serializationUtil.restoreSessionPayload(""));
    }
}

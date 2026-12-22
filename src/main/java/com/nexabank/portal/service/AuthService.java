package com.nexabank.portal.service;

import com.nexabank.portal.model.User;
import com.nexabank.portal.repository.UserRepository;
import com.nexabank.portal.util.CryptoUtil;
import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;
    private final CryptoUtil cryptoUtil;

    public AuthService(UserRepository userRepository, CryptoUtil cryptoUtil) {
        this.userRepository = userRepository;
        this.cryptoUtil = cryptoUtil;
    }

    public Optional<User> authenticate(String username, String rawPassword) throws Exception {
        String hashed = cryptoUtil.hashPassword(rawPassword);
        return userRepository.findByCredentials(username, hashed);
    }
}

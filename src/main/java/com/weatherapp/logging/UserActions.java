package com.weatherapp.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UserActions {

    private static final Logger LOG = LoggerFactory.getLogger("USER_ACTIONS");

    private UserActions() {
    }

    public static void log(String message, Object... args) {
        LOG.info(message, args);
    }
}
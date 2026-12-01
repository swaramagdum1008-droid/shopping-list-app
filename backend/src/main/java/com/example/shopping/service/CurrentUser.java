package com.example.shopping.service;

import org.springframework.stereotype.Component;

/**
 * Tells the app WHO is using it.
 *
 * Right now there is no login, so it always returns the automatic "default" user.
 * When login (story 10) is added, this is the only class that needs to change:
 * it will return the user stored in the session instead.
 */
@Component
public class CurrentUser {

    public static final String DEFAULT_USERNAME = "default";

    public String username() {
        return DEFAULT_USERNAME;
    }
}

package com.example.shopping.config;

import com.example.shopping.model.User;
import com.example.shopping.repository.UserRepository;
import com.example.shopping.service.CurrentUser;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the automatic "default" user the first time the app starts. */
@Component
public class DefaultUserInitializer implements CommandLineRunner {

    private final UserRepository users;

    public DefaultUserInitializer(UserRepository users) {
        this.users = users;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername(CurrentUser.DEFAULT_USERNAME)) {
            users.save(new User(CurrentUser.DEFAULT_USERNAME, null));
        }
    }
}

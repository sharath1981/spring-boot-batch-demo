package com.neoage.processor;

import com.neoage.model.User;
import org.springframework.batch.item.ItemProcessor;

import java.time.Duration;

public class UserItemProcessor implements ItemProcessor<User, User> {

    @Override
    public User process(User user) {
        try {
            Thread.sleep(Duration.ofMillis(2));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return User.builder()
                .id(user.id())
                .name(user.name().toUpperCase())
                .email(user.email().toUpperCase())
                .build();
    }
}

package com.neoage.writer;

import com.neoage.model.User;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.time.Duration;

public class UserItemWriter implements ItemWriter<User> {

    @Override
    public void write(Chunk<? extends User> users) {
        try {
            Thread.sleep(Duration.ofMillis(2));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        users.forEach(System.out::println);
    }
}

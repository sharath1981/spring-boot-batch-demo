package com.neoage.config;

import com.neoage.model.User;
import com.neoage.processor.UserItemProcessor;
import com.neoage.writer.UserItemWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class FileJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public FlatFileItemReader<User> userReader() {
        final var itemReaderBuilder = new FlatFileItemReaderBuilder<User>();
        return itemReaderBuilder
                .name("userItemReader")
                // .resource(new ClassPathResource("users.csv"))
                .resource(new FileSystemResource("D:/WORKOUT/INTELLIJ_IDEA/2025/spring-boot-batch-demo/users.csv"))
                .delimited()
                .names("id", "name", "email")
                .targetType(User.class)
                .linesToSkip(1)
                .build();
    }

    @Bean
    public Job importUserJob() {
        final var jobBuilder = new JobBuilder("importUserJob", jobRepository);
        return jobBuilder.incrementer(new RunIdIncrementer())
                .start(step())
                .build();
    }

    @Bean
    public Step step() {
        final var stepBuilder = new StepBuilder("step", jobRepository);
        return stepBuilder.<User, User>chunk(6000, transactionManager)
                // .taskExecutor(new VirtualThreadTaskExecutor())
                .taskExecutor(taskExecutor())  // performing better than VirtualThreadTaskExecutor
                .reader(userReader())
                .processor(new UserItemProcessor())
                .writer(new UserItemWriter())
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        final var asyncTaskExecutor = new SimpleAsyncTaskExecutor();
        asyncTaskExecutor.setConcurrencyLimit(6);
        return asyncTaskExecutor;
    }

}

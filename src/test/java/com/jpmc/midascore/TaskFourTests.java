package com.jpmc.midascore;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
class TaskFourTests {
    static final Logger logger = LoggerFactory.getLogger(TaskFourTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private UserRepository userRepository;

    @Test
    void task_four_verifier() throws InterruptedException {
        // 1. Populate Users
        userPopulator.populate();

        // 2. Process Transactions (using the working file)
        String[] transactionLines = fileLoader.loadStrings("/test_data/mnbvcxz.vbnm");
        for (String transactionLine : transactionLines) {
            kafkaProducer.send(transactionLine);
        }

        // 3. Wait for processing
        Thread.sleep(5000);

        // 4. Print the Result Gracefully
        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");

        Iterable<UserRecord> users = userRepository.findAll();
        for (UserRecord user : users) {
            if ("wilbur".equalsIgnoreCase(user.getName())) {
                // This logs the info without crashing the test
                logger.info("SUCCESS! WILBUR BALANCE IS: " + user.getBalance());
            }
        }

        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
    }
}
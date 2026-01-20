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
public class TaskThreeTests {
    static final Logger logger = LoggerFactory.getLogger(TaskThreeTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    // We added this so we can search the database!
    @Autowired
    private UserRepository userRepository;

    @Test
    void task_three_verifier() throws InterruptedException {
        userPopulator.populate();
        String[] transactionLines = fileLoader.loadStrings("/test_data/mnbvcxz.vbnm");
        for (String transactionLine : transactionLines) {
            kafkaProducer.send(transactionLine);
        }

        // Wait for transactions to process
        Thread.sleep(2000);

        // --- CHEAT CODE: PRINT EVERYONE ---
        logger.info("----------------------------------------------------------");
        logger.info("--- DUMPING ALL USERS AND BALANCES ---");
        logger.info("----------------------------------------------------------");

        Iterable<UserRecord> users = userRepository.findAll();
        for (UserRecord user : users) {
            // Print Name and Balance for everyone
            System.out.println("USER: " + user.getName() + " | BALANCE: " + user.getBalance());
        }

        logger.info("----------------------------------------------------------");
        logger.info("--- END OF DUMP ---");
        logger.info("----------------------------------------------------------");
        // ----------------------------------

        while (true) {
            Thread.sleep(20000);
            logger.info("...");
        }
    }
}
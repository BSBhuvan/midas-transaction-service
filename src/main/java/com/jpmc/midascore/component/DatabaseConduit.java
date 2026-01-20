package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConduit {
    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final IncentiveApiClient incentiveApiClient; // <--- NEW CLIENT

    public DatabaseConduit(UserRepository userRepository, TransactionRecordRepository transactionRecordRepository, IncentiveApiClient incentiveApiClient) {
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.incentiveApiClient = incentiveApiClient; // <--- Inject it here
    }

    public void save(UserRecord user) {
        userRepository.save(user);
    }

    public void save(Transaction transaction) {
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        if (sender != null && recipient != null) {
            if (sender.getBalance() >= transaction.getAmount()) {

                // 1. Call the External API
                Incentive incentive = incentiveApiClient.getIncentive(transaction);
                float incentiveAmount = incentive.getAmount();

                // 2. Sender loses only the transaction amount
                sender.setBalance(sender.getBalance() - transaction.getAmount());

                // 3. Recipient gets Amount + Incentive
                recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

                userRepository.save(sender);
                userRepository.save(recipient);

                // 4. Record the transaction with the incentive
                TransactionRecord record = new TransactionRecord(
                        sender,
                        recipient,
                        transaction.getAmount(),
                        incentiveAmount, // <--- Save the bonus too
                        java.time.LocalDateTime.now()
                );
                transactionRecordRepository.save(record);
            }
        }
    }
}
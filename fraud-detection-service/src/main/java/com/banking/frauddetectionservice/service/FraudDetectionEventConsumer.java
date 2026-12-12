package com.banking.frauddetectionservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudDetectionEventConsumer {

    private final FraudDetectionService fraudDetectionService;

    /*
    * Listens to transaction.initiated topic
    * Every transaction goes Through fraud check before completing
    * @param payload
    * */

    @KafkaListener(topics = "transaction.initiated", groupId = "fraud-detection-group")
    public void consumeTransactionIntiated(
            @Payload Map<String, Object> payload
    ){
            log.info("Received transaction for fraud Check:{}", payload.get("transactionId"));

        try{

            fraudDetectionService.checkTransaction(payload);

        }catch(Exception e){
            log.error("Error processing fraud check for transaction {}: {}", payload.get("transactionId"), e.getMessage(), e);
        }
    }
}

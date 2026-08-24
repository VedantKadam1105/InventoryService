package com.neosoft.inventory_service.listener;


import com.neosoft.inventory_service.dto.OrderCreatedEvent;
import com.neosoft.inventory_service.dto.SnsEnvelope;
import com.neosoft.inventory_service.service.InventoryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryQueueListener {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final InventoryService inventoryService;

    @Value("${aws.sqs.inventory-queue-url}")
    private String queueUrl;

    @Scheduled(fixedDelay = 5000)
    public void pollQueue() {
        ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(5)
                .waitTimeSeconds(2)
                .build();

        List<Message> messages = sqsClient.receiveMessage(request).messages();

        for (Message message : messages) {
            try {
                handleMessage(message);
                deleteMessage(message);
            } catch (Exception e) {
                log.error("Failed to process SQS message id={}. Leaving it in queue for retry.",
                        message.messageId(), e);
            }
        }
    }

    private void handleMessage(Message message) throws Exception {
        SnsEnvelope envelope = objectMapper.readValue(message.body(), SnsEnvelope.class);
        OrderCreatedEvent event = objectMapper.readValue(envelope.getMessage(), OrderCreatedEvent.class);

        log.info("Received OrderCreatedEvent: orderId={}, product='{}', quantity={}",
                event.getOrderId(), event.getProductName(), event.getQuantity());

        inventoryService.processOrderEvent(event.getOrderId(), event.getProductName(), event.getQuantity());
    }

    private void deleteMessage(Message message) {
        sqsClient.deleteMessage(DeleteMessageRequest.builder()
                .queueUrl(queueUrl)
                .receiptHandle(message.receiptHandle())
                .build());
    }
}
package com.seti.btg.funds.infrastructure.adapters;

import com.seti.btg.funds.domain.port.out.NotificationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.*;

@Service
@RequiredArgsConstructor
public class SnsNotificationAdapter implements NotificationPort {

    private final SnsClient snsClient;

    @Value("${aws.sns.topic-arn}")
    private String topicArn;

    @Override
    public void notifySubscription(String preference, String contact, String fundName, long amount) {
        String message = String.format(
                "Te has suscrito exitosamente al fondo %s por un monto de $%s COP",
                fundName, amount
        );
        send(preference, contact, "Suscripción BTG Pactual", message);
    }

    @Override
    public void notifyCancellation(String preference, String contact, String fundName, long amount) {
        String message = String.format(
                "Has cancelado tu suscripción al fondo %s. Se reintegraron $%s COP a tu cuenta.",
                fundName, amount
        );
        send(preference, contact, "Cancelación BTG Pactual", message);
    }

    private void send(String preference, String contact, String subject, String message) {
        if (preference == null || contact == null) return;
        preference = preference.trim().toUpperCase();
        SubscribeRequest subscribeRequest = SubscribeRequest.builder()
                .topicArn(topicArn)
                .protocol("EMAIL".equalsIgnoreCase(preference) ?"email" : "sms")
                .endpoint(contact)
                .returnSubscriptionArn(true)
                .build();
        snsClient.subscribe(subscribeRequest);

        PublishRequest publishRequest = PublishRequest.builder()
                .topicArn(topicArn)
                .subject(subject)
                .message(message)
                .build();
        snsClient.publish(publishRequest);
    }
}
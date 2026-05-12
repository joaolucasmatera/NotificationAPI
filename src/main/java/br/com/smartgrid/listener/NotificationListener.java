package br.com.smartgrid.listener;

import br.com.smartgrid.event.InvoiceStatusChangedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Listener que reage a mudanças de status de faturas.
 * Simula o envio de notificações para um serviço externo.
 * // [ABSTRAÇÃO] - encapsula a lógica de tratamento de eventos
 */
@Component
public class NotificationListener {

    private static final Logger log = Logger.getLogger(NotificationListener.class.getName());

    /**
     * Escuta eventos de mudança de status e dispara notificações.
     * // [ABSTRAÇÃO] - desacoplado do serviço principal via eventos
     *
     * @param event evento de mudança de status
     */
    @EventListener
    public void onInvoiceStatusChanged(InvoiceStatusChangedEvent event) {
        log.info("Evento de mudança de status recebido para fatura " + event.getInvoiceId());

        // Simula o envio para notification-service externo
        sendNotification(
            event.getConsumerId(),
            event.getNewStatus().toString(),
            event.getTotalAmount()
        );
    }

    /**
     * Envia notificação para o serviço de notificações externo.
     * Em produção, usaria RestTemplate ou WebClient.
     *
     * @param consumerId ID do consumidor
     * @param event tipo de evento
     * @param totalAmount valor da fatura
     */
    private void sendNotification(String consumerId, String event, java.math.BigDecimal totalAmount) {
        // Simula payload que seria enviado
        Map<String, Object> payload = new HashMap<>();
        payload.put("consumerId", consumerId);
        payload.put("event", event);
        payload.put("totalAmount", totalAmount);

        log.info("Notificação enviada para notification-service: " + payload);

        // Em produção:
        // RestTemplate ou WebClient faria POST para http://notification-service/notify
        // com este payload em JSON
    }
}



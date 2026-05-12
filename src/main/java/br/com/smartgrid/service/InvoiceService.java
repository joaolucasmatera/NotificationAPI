package br.com.smartgrid.service;

import br.com.smartgrid.domain.customer.Customer;
import br.com.smartgrid.domain.invoice.Invoice;
import br.com.smartgrid.domain.status.InvoiceStatus;
import br.com.smartgrid.dto.InvoiceDTO;
import br.com.smartgrid.event.InvoiceStatusChangedEvent;
import br.com.smartgrid.exception.CustomerNotFoundException;
import br.com.smartgrid.exception.InvoiceNotFoundException;
import br.com.smartgrid.factory.InvoiceFactory;
import br.com.smartgrid.policy.*;
import br.com.smartgrid.repository.CustomerRepository;
import br.com.smartgrid.repository.InvoiceRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de orquestração para gerenciamento de faturas.
 * // [ENCAPSULAMENTO] - lógica de negócio encapsulada no service
 * // [POLIMORFISMO] - trabalha com a interface CollectionPolicy
 */
@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Construtor
    public InvoiceService(InvoiceRepository invoiceRepository,
                          CustomerRepository customerRepository,
                          ApplicationEventPublisher eventPublisher) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Recebe um payload do Elixir e cria uma fatura persistida.
     * // [ABSTRAÇÃO] - cliente delega a criação correta da fatura à factory
     *
     * @param dto dados da fatura recebidos do Elixir
     * @return fatura criada e persistida
     * @throws CustomerNotFoundException se o cliente não existe
     * @throws IllegalArgumentException se o profile é desconhecido
     */
    public Invoice createInvoice(InvoiceDTO dto) {
        // Busca o cliente para obter a política de cobrança
        Customer customer = customerRepository.findByConsumerId(dto.getConsumerId())
            .orElseThrow(() -> new CustomerNotFoundException(
                String.format("Cliente %s não encontrado", dto.getConsumerId())
            ));

        // Resolve a política baseada no nome armazenado
        CollectionPolicy policy = resolvePolicyByName(customer.getPolicyName());

        // Usa a factory para criar a fatura correta
        // // [POLIMORFISMO] - factory retorna o tipo correto
        Invoice invoice = InvoiceFactory.create(dto, policy);

        // Persiste a fatura
        return invoiceRepository.save(invoice);
    }

    /**
     * Busca uma fatura pelo ID.
     *
     * @param id ID da fatura
     * @return fatura encontrada
     * @throws InvoiceNotFoundException se não encontrada
     */
    @Transactional(readOnly = true)
    public Invoice getInvoice(Long id) {
        return invoiceRepository.findById(id)
            .orElseThrow(() -> new InvoiceNotFoundException(
                String.format("Fatura %d não encontrada", id)
            ));
    }

    /**
     * Força uma transição de estado (para testes).
     * Publica um evento ao transicionar.
     *
     * @param id ID da fatura
     * @param newStatus novo estado desejado
     * @return fatura com novo estado
     */
    public Invoice transitionStatus(Long id, InvoiceStatus newStatus) {
        Invoice invoice = getInvoice(id);

        InvoiceStatus oldStatus = invoice.getStatus();

        // Realiza a transição (pode lançar InvalidStatusTransitionException)
        invoice.transitionTo(newStatus);

        // Persiste
        invoice = invoiceRepository.save(invoice);

        // Publica o evento
        publishStatusChangeEvent(invoice, oldStatus, newStatus);

        return invoice;
    }

    /**
     * Processa o status de uma fatura aplicando a política.
     * Se a fatura deve ser bloqueada, transiciona para OVERDUE.
     *
     * @param invoice fatura a processar
     */
    public void processStatus(Invoice invoice) {
        // Aplica a política
        boolean shouldBlock = invoice.applyPolicy();

        // Se deve bloquear e não está já em OVERDUE ou terminal, transiciona
        if (shouldBlock && invoice.getStatus() == InvoiceStatus.PENDING) {
            InvoiceStatus oldStatus = invoice.getStatus();
            invoice.transitionTo(InvoiceStatus.OVERDUE);

            invoiceRepository.save(invoice);

            // Publica o evento
            publishStatusChangeEvent(invoice, oldStatus, InvoiceStatus.OVERDUE);
        }
    }

    /**
     * Resolve a política de cobrança pelo nome.
     * // [POLIMORFISMO] - retorna implementação concreta baseada no nome
     *
     * @param policyName nome da política ("AGGRESSIVE", "GRACEFUL", "VIP")
     * @return implementação de CollectionPolicy
     * @throws IllegalArgumentException se o nome é desconhecido
     */
    private CollectionPolicy resolvePolicyByName(String policyName) {
        if (policyName == null) {
            throw new IllegalArgumentException("Nome da política não pode ser nulo");
        }

        return switch (policyName.toUpperCase()) {
            case "AGGRESSIVE" -> new AggressivePolicy();
            case "GRACEFUL" -> new GracefulPolicy();
            case "VIP" -> new VIPPolicy();
            default -> throw new IllegalArgumentException(
                String.format("Política desconhecida: %s", policyName)
            );
        };
    }

    /**
     * Publica um evento de mudança de estado.
     * // [ABSTRAÇÃO] - encapsula o detalhe de publicação de eventos
     *
     * @param invoice fatura que mudou
     * @param oldStatus estado anterior
     * @param newStatus novo estado
     */
    private void publishStatusChangeEvent(Invoice invoice, InvoiceStatus oldStatus, InvoiceStatus newStatus) {
        InvoiceStatusChangedEvent event = new InvoiceStatusChangedEvent(
            this,
            invoice.getId(),
            invoice.getConsumerId(),
            oldStatus,
            newStatus,
            invoice.getTotalAmount()
        );

        eventPublisher.publishEvent(event);
    }
}



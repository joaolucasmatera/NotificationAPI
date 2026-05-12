package br.com.smartgrid.controller;

import br.com.smartgrid.domain.invoice.*;
import br.com.smartgrid.domain.status.InvoiceStatus;
import br.com.smartgrid.dto.InvoiceDTO;
import br.com.smartgrid.dto.InvoiceResponseDTO;
import br.com.smartgrid.dto.StatusTransitionDTO;
import br.com.smartgrid.service.InvoiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller para endpoints REST de faturas.
 * // [ENCAPSULAMENTO] - valida entrada e delega ao service
 */
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    // Construtor
    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Recebe o payload do Elixir e cria uma fatura.
     * POST /api/invoices
     *
     * @param dto dados da fatura
     * @return fatura criada
     */
    @PostMapping
    public ResponseEntity<InvoiceResponseDTO> createInvoice(@RequestBody InvoiceDTO dto) {
        Invoice invoice = invoiceService.createInvoice(dto);
        InvoiceResponseDTO response = toResponseDTO(invoice);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retorna uma fatura pelo ID.
     * GET /api/invoices/{id}
     *
     * @param id ID da fatura
     * @return dados da fatura
     */
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> getInvoice(@PathVariable Long id) {
        Invoice invoice = invoiceService.getInvoice(id);
        InvoiceResponseDTO response = toResponseDTO(invoice);

        return ResponseEntity.ok(response);
    }

    /**
     * Força uma transição de estado (para testes).
     * PATCH /api/invoices/{id}/status
     *
     * @param id ID da fatura
     * @param dto novo estado desejado
     * @return fatura com novo estado
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvoiceResponseDTO> transitionStatus(
            @PathVariable Long id,
            @RequestBody StatusTransitionDTO dto) {

        Invoice invoice = invoiceService.transitionStatus(id, dto.getNewStatus());
        InvoiceResponseDTO response = toResponseDTO(invoice);

        return ResponseEntity.ok(response);
    }

    /**
     * Converte uma entidade Invoice para InvoiceResponseDTO.
     *
     * @param invoice entidade de invoice
     * @return DTO com dados da fatura
     */
    private InvoiceResponseDTO toResponseDTO(Invoice invoice) {
        String invoiceType = determineInvoiceType(invoice);
        String policyDetails = buildPolicyDetails(invoice);

        return InvoiceResponseDTO.builder()
            .id(invoice.getId())
            .consumerId(invoice.getConsumerId())
            .invoiceType(invoiceType)
            .totalAmount(invoice.getTotalAmount())
            .finalAmount(invoice.calculateFinalAmount())
            .consumptionKwh(invoice.getConsumptionKwh())
            .profile(invoice.getProfile())
            .bandeira(invoice.getBandeira())
            .outliers(invoice.getOutliers())
            .generatedAt(invoice.getGeneratedAt())
            .status(invoice.getStatus())
            .policyName(invoice.getCollectionPolicy() != null ?
                invoice.getCollectionPolicy().getPolicyName() : "N/A")
            .policyDetails(policyDetails)
            .build();
    }

    /**
     * Determina o tipo de fatura.
     *
     * @param invoice fatura
     * @return tipo (RecurringInvoice, InstallmentInvoice, OneTimeInvoice)
     */
    private String determineInvoiceType(Invoice invoice) {
        if (invoice instanceof RecurringInvoice) {
            return "RecurringInvoice";
        } else if (invoice instanceof InstallmentInvoice) {
            return "InstallmentInvoice";
        } else if (invoice instanceof OneTimeInvoice) {
            return "OneTimeInvoice";
        }
        return "Unknown";
    }

    /**
     * Constrói detalhes específicos da política.
     *
     * @param invoice fatura
     * @return string com detalhes
     */
    private String buildPolicyDetails(Invoice invoice) {
        if (invoice.getCollectionPolicy() == null) {
            return "Sem política";
        }

        int graceDays = invoice.getCollectionPolicy().getGraceDays();
        if (graceDays == Integer.MAX_VALUE) {
            return "Dias de graça: infinito";
        }

        return String.format("Dias de graça: %d", graceDays);
    }
}



package br.com.smartgrid.repository;

import br.com.smartgrid.domain.invoice.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository para operações de persistência de faturas.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}



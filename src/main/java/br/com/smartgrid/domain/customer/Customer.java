package br.com.smartgrid.domain.customer;

import jakarta.persistence.*;

/**
 * Entidade que representa um cliente.
 * // [ENCAPSULAMENTO] - dados protegidos com getters
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String consumerId;

    private String name;

    private String email;

    // [ENCAPSULAMENTO] - armazena o nome da política (será resolvida em tempo de execução)
    @Column(name = "policy_name", nullable = false)
    private String policyName;

    private String profile;

    // Construtores
    public Customer() {
    }

    public Customer(Long id, String consumerId, String name, String email, String policyName, String profile) {
        this.id = id;
        this.consumerId = consumerId;
        this.name = name;
        this.email = email;
        this.policyName = policyName;
        this.profile = profile;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }

    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }
}



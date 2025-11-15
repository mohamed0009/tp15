
package com.example.banque_service.controllers;

import com.example.banque_service.entities.Compte;
import com.example.banque_service.repositories.CompteRepository;
import com.example.banque_service.repositories.TransactionRepository;
import com.example.banque_service.entities.Transaction;
import com.example.banque_service.entities.TypeTransaction;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQl {
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        Compte compte = compteRepository.findById(id).orElse(null);
        if (compte == null)
            throw new RuntimeException(String.format("Compte %s not found", id));
        else
            return compte;
    }

    @MutationMapping
    public Compte saveCompte(@Argument Compte compte) {
        return compteRepository.save(compte);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;

        return Map.of(
                "count", count,
                "sum", sum,
                "average", average);
    }

    // Ajout d'une transaction
    @MutationMapping
    public Transaction addTransaction(@Argument TransactionRequest transaction) {
        var compte = compteRepository.findById(transaction.getCompteId())
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        Transaction t = new Transaction();
        t.setMontant(transaction.getMontant());
        t.setDate(transaction.getDate());
        t.setType(transaction.getType());
        t.setCompte(compte);
        return transactionRepository.save(t);
    }

    // Liste des transactions d'un compte
    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        var compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        return transactionRepository.findByCompte(compte);
    }

    // Liste de toutes les transactions
    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    // Statistiques globales sur les transactions
    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of(
                "count", count,
                "sumDepots", sumDepots,
                "sumRetraits", sumRetraits);
    }

    // Classe interne pour TransactionRequest (input GraphQL)
    public static class TransactionRequest {
        private Long compteId;
        private double montant;
        private java.util.Date date;
        private TypeTransaction type;

        public Long getCompteId() {
            return compteId;
        }

        public void setCompteId(Long compteId) {
            this.compteId = compteId;
        }

        public double getMontant() {
            return montant;
        }

        public void setMontant(double montant) {
            this.montant = montant;
        }

        public java.util.Date getDate() {
            return date;
        }

        public void setDate(java.util.Date date) {
            this.date = date;
        }

        public TypeTransaction getType() {
            return type;
        }

        public void setType(TypeTransaction type) {
            this.type = type;
        }
    }
}

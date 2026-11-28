package com.minibank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;


public class BankService {

    private static final String URL = "jdbc:postgresql://localhost:5432/minibank";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("minibank");

    public Client registerClient(String name, String email) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Client client = new Client(name, email);
        em.persist(client);
        em.getTransaction().commit();
        em.close();
        return client;
    }

    public Account openAccount(Long clientId, String accountNumber) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Client client = em.find(Client.class, clientId);
        if (client == null) {
            throw new IllegalArgumentException("Client not found: " + clientId);
        }

        Account account = new Account(accountNumber, BigDecimal.ZERO);
        account.setClient(client);
        client.getAccounts().add(account);

        em.persist(account);
        em.getTransaction().commit();
        em.close();
        return account;
    }

    public Account getAccount(Long accountId) {
        EntityManager em = emf.createEntityManager();
        Account account = em.find(Account.class, accountId);
        em.close();
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return account;
    }

    public Client getClient(Long clientId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Client c LEFT JOIN FETCH c.accounts WHERE c.id = :id", Client.class)
                    .setParameter("id", clientId)
                    .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            throw new IllegalArgumentException("Client not found: " + clientId);
        }
    }

    //БАГ СОХРАНЕН!
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Account from = em.find(Account.class, fromAccountId);
            if (from.getBalance().compareTo(amount) < 0) {
                throw new IllegalStateException("Insufficient funds on account " + fromAccountId);
            }
            from.setBalance(from.getBalance().subtract(amount));

            em.getTransaction().commit();
            em.close();

            em = emf.createEntityManager();
            em.getTransaction().begin();

            Account to = em.find(Account.class, toAccountId);
            to.setBalance(to.getBalance().add(amount));

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    public java.util.List<Transaction> getTransactionsByAccountId(Long accountId) {
        getAccount(accountId);
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT t FROM Transaction t WHERE t.account.id = :accountId ORDER BY t.transactionDate DESC",
                            Transaction.class)
                    .setParameter("accountId", accountId)
                    .getResultList();
        }
    }

    public void deposit(Long accountId, BigDecimal amount) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Account account = em.find(Account.class, accountId);
            if (account == null) {
                throw new IllegalArgumentException("Account not found: " + accountId);
            }
            account.setBalance(account.getBalance().add(amount));

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}

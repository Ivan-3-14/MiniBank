package com.minibank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DemoOrphanRemoval {
    public static void main(String[] args) {
        BankService bank = new BankService();

        Client client = bank.registerClient("Orphan Test", "orphan@test.com");
        Account acc1 = bank.openAccount(client.getId(), "ORPHAN-1");
        Account acc2 = bank.openAccount(client.getId(), "ORPHAN-2");

        System.out.println("Счета созданы. ID acc1: " + acc1.getId() + ", ID acc2: " + acc2.getId());
        System.out.println("acc1 в БД: " + bank.getAccount(acc1.getId()).getAccountNumber());
        System.out.println("acc2 в БД: " + bank.getAccount(acc2.getId()).getAccountNumber());

        System.out.println("\n--- Удаляем acc1 из списка клиента и сохраняем ---");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("minibank");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Client managedClient = em.createQuery(
                            "SELECT c FROM Client c JOIN FETCH c.accounts WHERE c.id = :id", Client.class)
                    .setParameter("id", client.getId())
                    .getSingleResult();

            managedClient.getAccounts().removeIf(a -> a.getId().equals(acc1.getId()));

            em.getTransaction().commit();
            System.out.println("Удаление закоммичено.");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
            emf.close();
        }

        System.out.println("\n--- Проверка после удаления ---");
        try {
            bank.getAccount(acc1.getId());
            System.out.println("ОШИБКА: acc1 всё ещё существует в БД!");
        } catch (IllegalArgumentException e) {
            System.out.println("УСПЕХ: acc1 удален из БД! (" + e.getMessage() + ")");
        }

        try {
            Account remaining = bank.getAccount(acc2.getId());
            System.out.println("УСПЕХ: acc2 остался в БД (" + remaining.getAccountNumber() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("ОШИБКА: acc2 тоже удален!");
        }
    }
}

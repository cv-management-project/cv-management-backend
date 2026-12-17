package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.entity.Person;
import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordChangeConcurrencyTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Long personId;

    @AfterEach
    void cleanUp() {
        executor.shutdownNow();
        personRepository.deleteById(personId);
    }

    @Test
    void replaceProvisionalPassword_onlyTheFirstOfTwoConcurrentTransactionsSucceeds() throws Exception {
        personId = personRepository.save(createProvisionalPerson()).getId();

        Future<Integer> secondUpdate = transactionTemplate.execute(status -> {
            assertEquals(1, personRepository.replaceProvisionalPassword(personId, "first-hash"));
            Future<Integer> pending = executor.submit(() -> transactionTemplate.execute(
                    secondStatus -> personRepository.replaceProvisionalPassword(personId, "second-hash")));
            waitWhileBlocked(pending);
            return pending;
        });

        assertEquals(0, secondUpdate.get(10, TimeUnit.SECONDS));
        Person person = personRepository.findById(personId).orElseThrow();
        assertEquals("first-hash", person.getPassword());
        assertFalse(person.isMustChangePassword());
    }

    private void waitWhileBlocked(Future<Integer> pending) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertFalse(pending.isDone());
    }

    private Person createProvisionalPerson() {
        Person person = new Person();
        person.setLastName("Concurrent");
        person.setFirstName("Test");
        person.setEmail("concurrent.test@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("provisional-hash");
        person.setMustChangePassword(true);
        return person;
    }
}

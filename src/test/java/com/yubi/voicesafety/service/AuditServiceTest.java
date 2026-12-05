
package com.yubi.voicesafety.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.yubi.voicesafety.entity.AuditResult;
import com.yubi.voicesafety.repository.AuditResultRepository;
import com.yubi.voicesafety.repository.ConversationRepository;

@SpringBootTest
class AuditServiceTest {

    @Autowired
    private AuditService auditService;

    @Autowired
    private ConversationRepository conversationRepository;

    @MockitoSpyBean
    private AuditResultRepository auditResultRepository;

    @Test
    void shouldSaveConversationAndAuditResultTogether() {
        long conversationsBefore = conversationRepository.count();
        long resultsBefore = auditResultRepository.count();

        auditService.auditConversation(
                "agent-test",
                "customer-test",
                "Hello, how can I help you?"
        );

        assertEquals(conversationsBefore + 1,
                conversationRepository.count());

        assertEquals(resultsBefore + 1,
                auditResultRepository.count());
    }

    @Test
    void shouldRollbackConversationWhenAuditResultSavingFails() {
        long conversationsBefore = conversationRepository.count();

        Mockito.doThrow(new RuntimeException("Database error"))
                .when(auditResultRepository)
                .save(Mockito.any(AuditResult.class));

        assertThrows(RuntimeException.class, () ->
                auditService.auditConversation(
                        "agent-test",
                        "customer-test",
                        "Hello"
                ));

        assertEquals(conversationsBefore,
                conversationRepository.count());
    }
    @Test
    void shouldHandleConcurrentAuditRequests() throws Exception {

        long conversationsBefore = conversationRepository.count();
        long resultsBefore = auditResultRepository.count();

        ExecutorService executor = Executors.newFixedThreadPool(5);

        List<Future<?>> tasks = new ArrayList<>();

        try {
            for (int i = 0; i < 20; i++) {
                int id = i;

                Future<?> task = executor.submit(() ->
                        auditService.auditConversation(
                                "agent-" + id,
                                "customer-" + id,
                                "Hello, how can I help you?"
                        ));

                tasks.add(task);
            }

            for (Future<?> task : tasks) {
                task.get();
            }

        } finally {
            executor.shutdown();
        }

        assertEquals(conversationsBefore + 20,
                conversationRepository.count());

        assertEquals(resultsBefore + 20,
                auditResultRepository.count());
    }
}

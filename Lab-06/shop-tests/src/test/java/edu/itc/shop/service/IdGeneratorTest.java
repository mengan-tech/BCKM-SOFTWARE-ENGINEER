package edu.itc.shop.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGeneratorTest {

    private static final Set<String> GENERATED_IDS = ConcurrentHashMap.newKeySet();
    private final IdGenerator generator = new IdGenerator();

    @RepeatedTest(value = 200, name = "id {currentRepetition}/{totalRepetitions}")
    void generatedIdsMatchFormatAndDoNotCollide(RepetitionInfo repetitionInfo) {
        String id = generator.nextOrderId();
        String repetition = repetitionInfo.getCurrentRepetition() + "/"
                + repetitionInfo.getTotalRepetitions();

        assertTrue(id.matches("ORD-[0-9A-Z]{8}"),
                () -> "Invalid id at repetition " + repetition + ": " + id);
        assertTrue(GENERATED_IDS.add(id),
                () -> "Duplicate id at repetition " + repetition + ": " + id);
    }
}

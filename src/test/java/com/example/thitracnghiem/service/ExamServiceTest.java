package com.example.thitracnghiem.service;

import com.example.thitracnghiem.dto.ExamQuestion;
import com.example.thitracnghiem.dto.ExamSession;
import com.example.thitracnghiem.repository.GiaoVienDangKyRepository;
import com.example.thitracnghiem.repository.SinhVienRepository;
import com.example.thitracnghiem.support.SqlAuditContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ExamServiceTest {

    private JdbcTemplate jdbc;
    private ExamService service;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        service = new ExamService(jdbc, mock(SinhVienRepository.class),
                mock(GiaoVienDangKyRepository.class), new SqlAuditContext());
    }

    @Test
    void anotherStudentsAttemptIsNeitherReadNorSubmitted() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any(Object[].class))).thenReturn(0);

        assertThrows(IllegalArgumentException.class, () -> service.loadAttemptForStudent(7L, "SV001"));
        assertThrows(IllegalArgumentException.class, () -> service.submitForStudent(7L, "SV001", Map.of(1, "A")));
        assertThrows(IllegalArgumentException.class, () -> service.saveAnswerForStudent(7L, "SV001", 1, "A"));

        verify(jdbc, org.mockito.Mockito.times(3))
                .queryForObject(anyString(), eq(Integer.class), any(Object[].class));
        verifyNoMoreInteractions(jdbc);
    }

    @Test
    void onlyValidAnswersAreTakenFromTheForm() {
        Map<Integer, String> expected = new HashMap<>();
        expected.put(1, "B");
        expected.put(2, null);

        assertEquals(expected, service.extractAnswers(Map.of(
                "answers[1]", " b ", "answers[2]", "E", "answers[x]", "A", "maBt", "7")));
    }

    @Test
    void unansweredQuestionsAreReportedByPosition() {
        ExamQuestion first = new ExamQuestion();
        first.setCauHoi(40);
        ExamQuestion second = new ExamQuestion();
        second.setCauHoi(12);
        ExamSession session = new ExamSession();
        session.setQuestions(List.of(first, second));

        assertEquals(List.of("2"), service.unansweredQuestionNumbers(session, Map.of(40, "A")));
    }
}

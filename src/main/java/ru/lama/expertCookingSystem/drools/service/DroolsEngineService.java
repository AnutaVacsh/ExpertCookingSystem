package ru.lama.expertCookingSystem.drools.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.ObjectFilter;
import org.springframework.stereotype.Service;
import ru.lama.expertCookingSystem.drools.facts.*;
import ru.lama.expertCookingSystem.dto.QuestionDto;

import java.util.Collection;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DroolsEngineService {

  private final KieContainer kieContainer;

  /**
   * Получить первый вопрос
   */
  public QuestionDto getFirstQuestion() {
    KieSession kieSession = kieContainer.newKieSession();
    try {
      SessionFact sessionFact = new SessionFact();
      sessionFact.setCurrentState("INITIAL");

      kieSession.insert(sessionFact);
      kieSession.fireAllRules();

      Optional<QuestionFact> question = findQuestionInSession(kieSession);
      return question.map(this::convertToQuestionDto)
          .orElseThrow(() -> new RuntimeException("Не удалось создать первый вопрос"));

    } finally {
      kieSession.dispose();
    }
  }

  /**
   * Получить следующий вопрос по ответу
   */
  public Object getNextQuestion(String previousQuestionId, java.util.List<String> answers) {
    KieSession kieSession = kieContainer.newKieSession();
    try {
      SessionFact sessionFact = new SessionFact();
      sessionFact.setCurrentState(previousQuestionId);

      AnswerFact answerFact = new AnswerFact();
      answerFact.setQuestionId(previousQuestionId);
      answerFact.setSelectedAnswers(answers);

      kieSession.insert(sessionFact);
      kieSession.insert(answerFact);
      kieSession.fireAllRules();

      if (sessionFact.isSessionCompleted()) {
        // Возвращаем ID рекомендованного рецепта
        return sessionFact.getRecommendedRecipeId();
      } else {
        // Возвращаем следующий вопрос
        Optional<QuestionFact> nextQuestion = findQuestionInSession(kieSession);
        return nextQuestion.map(this::convertToQuestionDto)
            .orElseThrow(() -> new RuntimeException("Не удалось получить следующий вопрос"));
      }

    } finally {
      kieSession.dispose();
    }
  }

  // Вспомогательные методы остаются теми же
  private Optional<QuestionFact> findQuestionInSession(KieSession kieSession) {
    Collection<?> questions = kieSession.getObjects(new QuestionFactFilter());
    return questions.stream()
        .map(obj -> (QuestionFact) obj)
        .findFirst();
  }

  private QuestionDto convertToQuestionDto(QuestionFact question) {
    java.util.List<ru.lama.expertCookingSystem.dto.AnswerOptionDto> answerDtos = question.getAnswers().stream()
        .map(answer -> new ru.lama.expertCookingSystem.dto.AnswerOptionDto(
            answer.getAnswerId(),
            answer.getAnswerText()
        ))
        .toList();

    return new QuestionDto(
        question.getQuestionId(),
        question.getQuestionText(),
        question.getQuestionType(),
        answerDtos
    );
  }

  private static class QuestionFactFilter implements ObjectFilter {
    @Override
    public boolean accept(Object object) {
      return object instanceof QuestionFact;
    }
  }
}
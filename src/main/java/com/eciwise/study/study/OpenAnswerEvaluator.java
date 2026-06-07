package com.eciwise.study.study;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Evalua si la respuesta abierta de un usuario es correcta comparandola
 * con la respuesta esperada usando similitud de Jaccard sobre tokens.
 *
 * Similitud de Jaccard = |interseccion| / |union|
 *
 * Umbral: >= 60% se considera correcto.
 *
 * Ejemplo:
 *   correctAnswer: "proceso por el cual las plantas convierten luz en energia"
 *   userAnswer:    "las plantas usan la luz para producir energia"
 *   tokens correcta: {proceso, cual, plantas, convierten, luz, energia}
 *   tokens usuario:  {plantas, usan, luz, producir, energia}
 *   interseccion:    {plantas, luz, energia} -> 3
 *   union:           {proceso, cual, plantas, convierten, luz, energia, usan, producir} -> 8
 *   jaccard:         3/8 = 0.375 -> INCORRECTO (menor a 0.60)
 */
@Component
public class OpenAnswerEvaluator {

    private static final double SIMILARITY_THRESHOLD = 0.60;

    public boolean evaluate(String userAnswer, String correctAnswer) {
        if (userAnswer == null || correctAnswer == null) return false;

        Set<String> userTokens    = tokenize(userAnswer);
        Set<String> correctTokens = tokenize(correctAnswer);

        if (correctTokens.isEmpty()) return false;

        Set<String> intersection = new HashSet<>(userTokens);
        intersection.retainAll(correctTokens);

        Set<String> union = new HashSet<>(userTokens);
        union.addAll(correctTokens);

        if (union.isEmpty()) return false;

        double jaccard = (double) intersection.size() / union.size();
        return jaccard >= SIMILARITY_THRESHOLD;
    }

    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        Arrays.stream(text.toLowerCase().split("[\\s,;.!?¿¡]+"))
                .filter(t -> !t.isBlank())
                .forEach(tokens::add);
        return tokens;
    }
}

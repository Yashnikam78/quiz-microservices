package com.qService.questionService.service;


import com.qService.questionService.dao.Dao;
import com.qService.questionService.model.Question;
import com.qService.questionService.model.QuestionWrapper;
import com.qService.questionService.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    @Autowired
    private Dao dao;

    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(dao.findAll(), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        try {
            return new ResponseEntity<>(dao.findByCategory(category), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<Question> addQuestion(Question question) {
        try {
            return new ResponseEntity<>(dao.save(question), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    public ResponseEntity<List<Integer>> getAllQuestionsForQuiz(String categoryName, Integer numQuestions) {

        List<Integer> questions = dao.findRandomQuestionsByCategory(categoryName, numQuestions);

        return new ResponseEntity<>(questions, HttpStatus.OK);
    }


    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<Integer> questionIds) {
        List<QuestionWrapper> wrappers = new ArrayList<>();
        List<Question> questions = new ArrayList<>();

        for(Integer id : questionIds){
            questions.add(dao.findById(id).get());
        }

        for(Question question : questions){
            QuestionWrapper wrapper = new QuestionWrapper();
            wrapper.setId(question.getId());
            wrapper.setQuestiontitle(question.getQuestiontitle());
            wrapper.setOption1(question.getOption1());
            wrapper.setOption2(question.getOption2());
            wrapper.setOption3(question.getOption3());
            wrapper.setOption4(question.getOption4());

            wrappers.add(wrapper);
        }


        return new ResponseEntity<>(wrappers, HttpStatus.CREATED);

    }

    public ResponseEntity<Integer> getScore(List<Response> responses) {

        int right = 0;

        for (Response response : responses) {


            Question question = dao.findById(response.getId()).get();

                if (response.getId().equals(question.getId())) {

                    System.out.println("Response ID      : " + response.getId());
                    System.out.println("Response Answer  : " + response.getResponse());

                    System.out.println("Question ID      : " + question.getId());
                    System.out.println("Correct Answer   : " + question.getRightanswer());

                    if (response.getResponse().trim()
                            .equalsIgnoreCase(question.getRightanswer().trim())) {

                        right++;
                    }

                    break;
                }
            }


        return new ResponseEntity<>(right, HttpStatus.OK);

    }
}
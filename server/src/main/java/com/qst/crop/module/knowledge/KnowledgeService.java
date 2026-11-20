package com.qst.crop.module.knowledge;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.Knowledge;
import com.qst.crop.entity.Question;
import com.qst.crop.mapper.KnowledgeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final KnowledgeMapper mapper;

    public List<Knowledge> list() {
        return mapper.list();
    }

    public Knowledge detail(Integer id) {
        Knowledge knowledge = mapper.byId(id);
        if (knowledge == null) {
            throw new BusinessException("文章不存在");
        }
        return knowledge;
    }

    public Integer publish(Knowledge knowledge, String userName) {
        knowledge.setOwnName(userName);
        if (knowledge.getContentType() == null) {
            knowledge.setContentType(1);
        }
        mapper.insert(knowledge);
        return knowledge.getKnowledgeId();
    }

    public List<Question> questions(Integer status) {
        return mapper.questions(status);
    }

    public List<Question> myQuestions(String userName) {
        return mapper.myQuestions(userName);
    }

    public Integer ask(Question question, String userName) {
        question.setQuestioner(userName);
        if (question.getExpertName() == null || question.getExpertName().isBlank()) {
            question.setExpertName("expert01");
        }
        // phone 非必填，入库前兜底，避免 NOT NULL 报错
        if (question.getPhone() == null || question.getPhone().isBlank()) {
            question.setPhone("");
        }
        mapper.insertQuestion(question);
        return question.getId();
    }

    public void answer(Integer id, String answer) {
        if (answer == null || answer.isBlank()) {
            throw new BusinessException("回答不能为空");
        }
        mapper.answer(id, answer);
    }
}

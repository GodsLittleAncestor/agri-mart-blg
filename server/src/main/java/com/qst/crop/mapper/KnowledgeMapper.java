package com.qst.crop.mapper;

import com.qst.crop.entity.Knowledge;
import com.qst.crop.entity.Question;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface KnowledgeMapper {

    @Select("SELECT * FROM tb_knowledge ORDER BY create_time DESC")
    List<Knowledge> list();

    @Select("SELECT * FROM tb_knowledge WHERE knowledge_id = #{id}")
    Knowledge byId(@Param("id") Integer id);

    @Insert("INSERT INTO tb_knowledge(title, content, pic_path, content_type, own_name, create_time, update_time) " +
            "VALUES(#{title}, #{content}, #{picPath}, #{contentType}, #{ownName}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "knowledgeId")
    int insert(Knowledge knowledge);

    @Select("SELECT * FROM tb_question WHERE (#{status} IS NULL OR status = #{status}) ORDER BY id DESC")
    List<Question> questions(@Param("status") Integer status);

    @Select("SELECT * FROM tb_question WHERE questioner = #{userName} ORDER BY id DESC")
    List<Question> myQuestions(@Param("userName") String userName);

    @Insert("INSERT INTO tb_question(expert_name, questioner, phone, plant_name, title, question, status) " +
            "VALUES(#{expertName}, #{questioner}, #{phone}, #{plantName}, #{title}, #{question}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertQuestion(Question question);

    @Update("UPDATE tb_question SET answer = #{answer}, status = 1 WHERE id = #{id}")
    int answer(@Param("id") Integer id, @Param("answer") String answer);
}

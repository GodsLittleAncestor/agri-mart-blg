package com.qst.crop.mapper;

import com.qst.crop.entity.AiChatLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * AI 膳食对话记录
 */
@Mapper
public interface AiChatLogMapper {

    @Insert("INSERT INTO tb_ai_chat_log(user_name, question, answer, branch, create_time) " +
            "VALUES(#{userName}, #{question}, #{answer}, #{branch}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "logId")
    int insert(AiChatLog log);

    @Select("SELECT * FROM tb_ai_chat_log WHERE user_name = #{userName} ORDER BY log_id DESC LIMIT 50")
    List<AiChatLog> recentByUser(@Param("userName") String userName);
}

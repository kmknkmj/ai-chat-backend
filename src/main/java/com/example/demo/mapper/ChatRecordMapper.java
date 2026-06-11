package com.example.demo.mapper;

import com.example.demo.entity.ChatRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface ChatRecordMapper {

    @Insert("INSERT INTO chat_record (user_message, ai_reply, create_time) VALUES (#{userMessage}, #{aiReply}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatRecord chatRecord);
}

package com.mana.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mana.club.entity.Message;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}

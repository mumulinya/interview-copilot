package com.interview.copilot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.interview.copilot.entity.InterviewMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterviewMessageMapper extends BaseMapper<InterviewMessage> {
}

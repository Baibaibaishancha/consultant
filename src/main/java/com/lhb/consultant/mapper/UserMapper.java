package com.lhb.consultant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lhb.consultant.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
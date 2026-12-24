package com.quyuanhub.mapper;

import com.quyuanhub.entity.TbUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
* @author wei
* @description 针对表【tb_user(用户表)】的数据库操作Mapper
* @createDate 2026-04-23 03:45:10
* @Entity com.quyuanhub.entity.TbUser
*/
public interface TbUserMapper extends BaseMapper<TbUser> {
    // 查询用户信息以及账号情况
    @Select("SELECT * FROM tb_user WHERE username = #{username} AND status = 1")
    TbUser findByUsername(@Param("username") String username);
}





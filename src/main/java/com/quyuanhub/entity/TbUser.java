package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@TableName(value ="tb_user")
@Data
public class TbUser {

    @TableId(value = "id", type = IdType.AUTO)  // ✅ 改为 AUTO
    private Long id;

    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private String signature;
    private String role;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
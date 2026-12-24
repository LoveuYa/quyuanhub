package com.quyuanhub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quyuanhub.entity.TbPost;
import com.quyuanhub.service.TbPostService;
import com.quyuanhub.mapper.TbPostMapper;
import org.springframework.stereotype.Service;

/**
* @author wei
* @description 针对表【tb_post(帖子表)】的数据库操作Service实现
* @createDate 2026-04-23 03:45:10
*/
@Service
public class TbPostServiceImpl extends ServiceImpl<TbPostMapper, TbPost>
    implements TbPostService{

}





package com.quyuanhub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quyuanhub.entity.TbUser;
import org.springframework.web.multipart.MultipartFile;

public interface TbUserService extends IService<TbUser> {

    TbUser findByUsername(String username);

    TbUser findByEmail(String email);

    TbUser findById(Long id);

    TbUser login(String username, String password);

    boolean register(TbUser user);

    void updateAvatar(Long userId, String avatarUrl);

    String uploadAvatar(Long userId, MultipartFile file);

    boolean updateProfile(Long userId, String nickname, String email, String phone, String signature);

    boolean changePassword(Long userId, String oldPassword, String newPassword);
}
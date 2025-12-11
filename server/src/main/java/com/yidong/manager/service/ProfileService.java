package com.yidong.manager.service;

import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.dto.profile.UpdateProfileRequest;
import com.yidong.manager.entity.User;
import com.yidong.manager.exception.BadRequestException;
import com.yidong.manager.exception.ResourceNotFoundException;
import com.yidong.manager.mapper.UserMapper;
import com.yidong.manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Value("${app.media.root:uploads}")
    private String mediaRoot;

    @Value("${app.media.public-prefix:/uploads}")
    private String publicPrefix;

    @Transactional(readOnly = true)
    public ProfileResponse current(Integer userId) {
        return userMapper.toProfile(findUser(userId));
    }

    @Transactional
    public ProfileResponse update(Integer userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        if (StringUtils.hasText(request.fullName())) {
            user.setFullName(request.fullName());
        }
        if (StringUtils.hasText(request.phone())) {
            user.setPhone(request.phone());
        }
        if (StringUtils.hasText(request.password())) {
            user.setPassword(request.password());
        }
        return userMapper.toProfile(userRepository.save(user));
    }

    @Transactional
    public ProfileResponse updateAvatar(Integer userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("文件不能为空");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("仅支持图片文件");
        }
        try {
            Path root = Paths.get(mediaRoot).toAbsolutePath().normalize();
            Path avatarDir = root.resolve("avatars");
            Files.createDirectories(avatarDir);
            String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
            if (!StringUtils.hasText(ext) && StringUtils.hasText(contentType)) {
                ext = contentType.substring(contentType.lastIndexOf('/') + 1);
            }
            if (!StringUtils.hasText(ext)) {
                ext = "png";
            }
            String filename = userId + "-" + System.currentTimeMillis() + "." + ext;
            Path target = avatarDir.resolve(filename);
            file.transferTo(target.toFile());
            User user = findUser(userId);
            String normalizedPrefix = publicPrefix.endsWith("/") ? publicPrefix.substring(0, publicPrefix.length() - 1) : publicPrefix;
            String publicUrl = String.format("%s/avatars/%s", normalizedPrefix, filename);
            user.setAvatarUrl(publicUrl);
            return userMapper.toProfile(userRepository.save(user));
        } catch (IOException ex) {
            throw new BadRequestException("上传失败，请稍后重试");
        }
    }

    private User findUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
    }
}

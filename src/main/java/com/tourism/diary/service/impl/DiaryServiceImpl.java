package com.tourism.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.diary.dto.DiaryCreateRequest;
import com.tourism.diary.dto.DiaryUpdateRequest;
import com.tourism.diary.dto.DiaryVO;
import com.tourism.diary.entity.Diary;
import com.tourism.diary.mapper.DiaryMapper;
import com.tourism.diary.service.DiaryService;
import com.tourism.user.entity.User;
import com.tourism.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiaryServiceImpl implements DiaryService {

    private final DiaryMapper diaryMapper;
    private final UserMapper userMapper;

    public DiaryServiceImpl(DiaryMapper diaryMapper, UserMapper userMapper) {
        this.diaryMapper = diaryMapper;
        this.userMapper = userMapper;
    }

    @Override
    public DiaryVO create(Long userId, DiaryCreateRequest req) {
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(req.getTitle());
        diary.setContent(req.getContent());
        diary.setCoverImage(req.getCoverImage());
        diary.setLocation(req.getLocation());
        diary.setIsPublic(req.getIsPublic() != null ? req.getIsPublic() : 1);
        diary.setViewCount(0);
        diary.setLikeCount(0);
        diaryMapper.insert(diary);
        return toVO(diary);
    }

    @Override
    public DiaryVO update(Long userId, Long diaryId, DiaryUpdateRequest req) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) throw new IllegalArgumentException("日记不存在");
        if (!diary.getUserId().equals(userId)) throw new IllegalArgumentException("无权修改");

        if (req.getTitle() != null) diary.setTitle(req.getTitle());
        if (req.getContent() != null) diary.setContent(req.getContent());
        if (req.getCoverImage() != null) diary.setCoverImage(req.getCoverImage());
        if (req.getLocation() != null) diary.setLocation(req.getLocation());
        if (req.getIsPublic() != null) diary.setIsPublic(req.getIsPublic());

        diaryMapper.updateById(diary);
        return toVO(diaryMapper.selectById(diaryId));
    }

    @Override
    public void delete(Long userId, Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) throw new IllegalArgumentException("日记不存在");
        if (!diary.getUserId().equals(userId)) throw new IllegalArgumentException("无权删除");
        diaryMapper.deleteById(diaryId);
    }

    @Override
    public DiaryVO getById(Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) throw new IllegalArgumentException("日记不存在");
        // 增加浏览量
        diary.setViewCount(diary.getViewCount() + 1);
        diaryMapper.updateById(diary);
        return toVO(diary);
    }

    @Override
    public List<DiaryVO> listMyDiaries(Long userId) {
        List<Diary> diaries = diaryMapper.selectList(
                new LambdaQueryWrapper<Diary>()
                        .eq(Diary::getUserId, userId)
                        .orderByDesc(Diary::getCreateTime));
        return diaries.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<DiaryVO> listPublicDiaries(String keyword) {
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<Diary>()
                .eq(Diary::getIsPublic, 1)
                .orderByDesc(Diary::getCreateTime);

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Diary::getTitle, keyword)
                    .or().like(Diary::getContent, keyword));
        }

        return diaryMapper.selectList(wrapper).stream()
                .map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public DiaryVO like(Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) throw new IllegalArgumentException("日记不存在");
        diary.setLikeCount(diary.getLikeCount() + 1);
        diaryMapper.updateById(diary);
        return toVO(diary);
    }

    private DiaryVO toVO(Diary diary) {
        DiaryVO vo = new DiaryVO();
        vo.setId(diary.getId());
        vo.setUserId(diary.getUserId());
        vo.setTitle(diary.getTitle());
        vo.setContent(diary.getContent());
        vo.setCoverImage(diary.getCoverImage());
        vo.setLocation(diary.getLocation());
        vo.setIsPublic(diary.getIsPublic());
        vo.setViewCount(diary.getViewCount());
        vo.setLikeCount(diary.getLikeCount());
        vo.setCreateTime(diary.getCreateTime());
        vo.setUpdateTime(diary.getUpdateTime());

        // 填充作者信息
        User user = userMapper.selectById(diary.getUserId());
        if (user != null) {
            vo.setAuthorName(user.getNickname());
            vo.setAuthorAvatar(user.getAvatar());
        }

        return vo;
    }
}

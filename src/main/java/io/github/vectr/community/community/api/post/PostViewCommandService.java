package io.github.vectr.community.community.api.post;

public interface PostViewCommandService {

    // 조회수 증가
    boolean countView(Long postId, String uuid);
}
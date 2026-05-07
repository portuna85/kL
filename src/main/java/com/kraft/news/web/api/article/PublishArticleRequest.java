package com.kraft.news.web.api.article;

import jakarta.validation.constraints.Size;

/**
 * 발행 요청. 외부 발행 API 결과 URL을 함께 저장한다.
 * <p>현 단계에서는 수동 입력 또는 발행 어댑터에서 채워진 값을 받는 형태.
 */
public record PublishArticleRequest(
        @Size(max = 500) String tistoryUrl,
        @Size(max = 500) String naverUrl
) {
}

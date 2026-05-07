package com.kraft.news.service.article;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugGeneratorTest {

    private final SlugGenerator generator = new SlugGenerator();

    @Test
    void 영문_제목_슬러그() {
        assertThat(generator.generate("Hello World!")).isEqualTo("hello-world");
    }

    @Test
    void 한글_제목_슬러그() {
        assertThat(generator.generate("OpenAI 신규 모델 출시")).isEqualTo("openai-신규-모델-출시");
    }

    @Test
    void 특수문자_제거() {
        assertThat(generator.generate("AI: 빅테크의 새로운 전쟁?!"))
                .isEqualTo("ai-빅테크의-새로운-전쟁");
    }

    @Test
    void 공백만_있는_제목은_untitled() {
        assertThat(generator.generate("!!! ???")).isEqualTo("untitled");
    }
}

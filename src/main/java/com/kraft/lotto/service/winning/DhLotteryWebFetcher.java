package com.kraft.lotto.service.winning;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * 동행복권 공식 JSON 엔드포인트로 회차별 당첨번호를 수집한다.
 * <p>예: {@code https://www.dhlottery.co.kr/common.do?method=getLottoNumber&drwNo=1100}
 */
@Component
public class DhLotteryWebFetcher implements WinningNumberFetcher {

    private final RestClient restClient;
    private final WinningFetchProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DhLotteryWebFetcher(RestClient.Builder builder, WinningFetchProperties properties) {
        this.restClient = builder.build();
        this.properties = properties;
    }

    @Override
    public WinningNumberSnapshot fetchByRound(int roundNo) {
        try {
            String body = restClient.get()
                    .uri(properties.baseUrl() + "?method=getLottoNumber&drwNo=" + roundNo)
                    .retrieve()
                    .body(String.class);
            if (body == null || body.isBlank()) {
                throw new WinningNumberFetchException("응답 본문이 비어 있습니다. round=" + roundNo);
            }
            JsonNode json = objectMapper.readTree(body);
            String returnValue = json.path("returnValue").asText("");
            if (!"success".equalsIgnoreCase(returnValue)) {
                throw new WinningNumberFetchException("당첨번호 조회 실패. round=" + roundNo + ", returnValue=" + returnValue);
            }
            List<Integer> numbers = List.of(
                    json.path("drwtNo1").asInt(),
                    json.path("drwtNo2").asInt(),
                    json.path("drwtNo3").asInt(),
                    json.path("drwtNo4").asInt(),
                    json.path("drwtNo5").asInt(),
                    json.path("drwtNo6").asInt()
            );
            int bonus = json.path("bnusNo").asInt();
            LocalDate drawnAt = LocalDate.parse(json.path("drwNoDate").asText());
            return new WinningNumberSnapshot(roundNo, numbers, bonus, drawnAt, Instant.now());
        } catch (RestClientException e) {
            throw new WinningNumberFetchException("외부 API 호출 실패. round=" + roundNo, e);
        } catch (Exception e) {
            throw new WinningNumberFetchException("당첨번호 파싱 실패. round=" + roundNo, e);
        }
    }
}

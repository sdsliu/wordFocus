package com.word_focus.demo.client;


import com.word_focus.demo.configuration.FeignClientConfiguration;
import com.word_focus.demo.dto.WordMeaningDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "skyEngDictionaryMeaningsClient", url = "https://dictionary.skyeng.ru"
        , configuration = FeignClientConfiguration.class)
public interface SkyEngDictionaryMeaningsIdFeignClient {
    @GetMapping("/api/public/v1/meanings")
    List<WordMeaningDto> getMeaningsByIds(@RequestParam("ids") int ids);
}

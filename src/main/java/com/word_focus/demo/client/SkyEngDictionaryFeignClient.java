package com.word_focus.demo.client;


import com.word_focus.demo.models.Word;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "dictionaryClient", url = "https://dictionary.skyeng.ru/api/public/v1")
public interface SkyEngDictionaryFeignClient {

    @GetMapping("/words/search")
    List<Word> getWordTranslation(@RequestParam("search") String searchWord);
}
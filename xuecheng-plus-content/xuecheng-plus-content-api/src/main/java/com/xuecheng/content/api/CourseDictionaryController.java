package com.xuecheng.content.api;

import com.xuecheng.content.entity.CourseDictionary;
import com.xuecheng.content.service.CourseDictionaryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CourseDictionaryController {

    private final CourseDictionaryService dictionaries;

    public CourseDictionaryController(CourseDictionaryService dictionaries) {
        this.dictionaries = dictionaries;
    }

    @GetMapping("/system/dictionary/all")
    public List<CourseDictionary> list() {
        return dictionaries.list();
    }
}

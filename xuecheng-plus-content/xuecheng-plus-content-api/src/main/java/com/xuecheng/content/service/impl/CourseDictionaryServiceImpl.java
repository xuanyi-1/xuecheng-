package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.content.entity.CourseDictionary;
import com.xuecheng.content.mapper.CourseDictionaryMapper;
import com.xuecheng.content.service.CourseDictionaryService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CourseDictionaryServiceImpl implements CourseDictionaryService {

    private final CourseDictionaryMapper dictionaries;

    public CourseDictionaryServiceImpl(CourseDictionaryMapper dictionaries) {
        this.dictionaries = dictionaries;
    }

    @Override
    public List<CourseDictionary> list() {
        return dictionaries.selectList(Wrappers.<CourseDictionary>lambdaQuery().orderByAsc(CourseDictionary::getCode));
    }
}

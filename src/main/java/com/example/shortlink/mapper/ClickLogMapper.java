package com.example.shortlink.mapper;

import com.example.shortlink.entity.ClickLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ClickLogMapper {

    @Insert("INSERT INTO click_log(short_link_id, code, ip, user_agent, referer) " +
            "VALUES(#{shortLinkId}, #{code}, #{ip}, #{userAgent}, #{referer})")
    int insert(ClickLog clickLog);
}
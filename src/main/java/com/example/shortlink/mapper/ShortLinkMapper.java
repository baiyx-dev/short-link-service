package com.example.shortlink.mapper;

import com.example.shortlink.entity.ShortLink;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShortLinkMapper {

    @Select("SELECT * FROM short_link WHERE code = #{code}")
    ShortLink findByCode(String code);

    @Select("SELECT * FROM short_link WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<ShortLink> findByUserId(Long userId);

    @Insert("INSERT INTO short_link(code, original_url, user_id, title, expire_time) VALUES(#{code}, #{originalUrl}, #{userId}, #{title}, #{expireTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ShortLink shortLink);

    @Update("UPDATE short_link SET click_count = click_count + 1 WHERE id = #{id}")
    int incrementClickCount(Long id);

    @Update("UPDATE short_link SET original_url = #{originalUrl}, title = #{title}, update_time = NOW() WHERE id = #{id}")
    int update(ShortLink shortLink);

    @Delete("DELETE FROM short_link WHERE id = #{id}")
    int deleteById(Long id);
}
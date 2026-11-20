package com.qst.crop.mapper;

import com.qst.crop.entity.AiFoodKb;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * AI 膳食食材知识库
 */
@Mapper
public interface AiFoodKbMapper {

    @Select("SELECT * FROM tb_ai_food_kb ORDER BY kb_id")
    List<AiFoodKb> all();

    @Select("SELECT * FROM tb_ai_food_kb WHERE food_name = #{name} LIMIT 1")
    AiFoodKb byName(@Param("name") String name);

    @Insert("INSERT INTO tb_ai_food_kb(food_name, alias, origin, season, energy, protein, carb, fat, " +
            "scenes, taboo, storage, planting, on_sale, source) " +
            "VALUES(#{foodName}, #{alias}, #{origin}, #{season}, #{energy}, #{protein}, #{carb}, #{fat}, " +
            "#{scenes}, #{taboo}, #{storage}, #{planting}, #{onSale}, #{source}) " +
            "ON DUPLICATE KEY UPDATE alias = VALUES(alias), origin = VALUES(origin), season = VALUES(season), " +
            "energy = VALUES(energy), protein = VALUES(protein), carb = VALUES(carb), fat = VALUES(fat), " +
            "scenes = VALUES(scenes), taboo = VALUES(taboo), storage = VALUES(storage), " +
            "planting = VALUES(planting), source = VALUES(source)")
    int upsert(AiFoodKb kb);

    @Select("SELECT COUNT(*) FROM tb_order WHERE type = '1' AND title LIKE CONCAT('%', #{name}, '%') LIMIT 1")
    int countOnSale(@Param("name") String name);
}

package com.qst.crop.mapper;

import com.qst.crop.entity.FoodNutrition;
import com.qst.crop.entity.NutritionAdvice;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NutritionMapper {

    @Select("SELECT * FROM tb_food_nutrition")
    List<FoodNutrition> allFoods();

    @Select("SELECT * FROM tb_food_nutrition WHERE food_name = #{name} LIMIT 1")
    FoodNutrition byName(@Param("name") String name);

    @Insert("INSERT INTO tb_nutrition_advice(user_name, purchase_id, energy, protein, fiber, veg_gram, " +
            "variety_count, advice_text, create_time) VALUES(#{userName}, #{purchaseId}, #{energy}, #{protein}, " +
            "#{fiber}, #{vegGram}, #{varietyCount}, #{adviceText}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "adviceId")
    int insertAdvice(NutritionAdvice advice);

    @Select("SELECT * FROM tb_nutrition_advice WHERE purchase_id = #{purchaseId} ORDER BY advice_id DESC LIMIT 1")
    NutritionAdvice byPurchase(@Param("purchaseId") Integer purchaseId);

    @Select("SELECT * FROM tb_nutrition_advice WHERE user_name = #{userName} ORDER BY create_time DESC")
    List<NutritionAdvice> byUser(@Param("userName") String userName);
}

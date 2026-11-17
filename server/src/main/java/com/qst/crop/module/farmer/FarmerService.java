package com.qst.crop.module.farmer;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.FarmerProfile;
import com.qst.crop.entity.Order;
import com.qst.crop.mapper.BankMapper;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.ProductMapper;
import com.qst.crop.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 农户资质：档案、评级、贷款产品推荐
 */
@Service
@RequiredArgsConstructor
public class FarmerService {

    private final FarmerProfileMapper profileMapper;
    private final UserMapper userMapper;
    private final BankMapper bankMapper;
    private final ProductMapper productMapper;

    /** 评级规则，页面可直接展示 */
    public List<Map<String, Object>> rules() {
        List<Map<String, Object>> rules = new ArrayList<>();
        rules.add(rule("土地面积", "≥20 亩 +30，10-20 亩 +20，5-10 亩 +10，<5 亩 +5"));
        rules.add(rule("经营年限", "≥10 年 +20，5-10 年 +15，<5 年 +10"));
        rules.add(rule("是否投保", "有农业保险 +20"));
        rules.add(rule("年产值", "≥20 万 +20，10-20 万 +12，<10 万 +5"));
        rules.add(rule("负债", "负债率 <30% +10，30%-60% +5，>60% 0"));
        rules.add(rule("等级划分", "A ≥85 分，B ≥70 分，C ≥55 分，其余 D"));
        return rules;
    }

    private Map<String, Object> rule(String name, String desc) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("desc", desc);
        return map;
    }

    /** 保存（或更新）档案并重新评级 */
    @Transactional(rollbackFor = Exception.class)
    public FarmerProfile save(FarmerProfile profile, String farmerName) {
        profile.setFarmerName(farmerName);
        int score = 0;
        StringBuilder reason = new StringBuilder();
        if (profile.getLandArea() != null) {
            double area = profile.getLandArea().doubleValue();
            int s = area >= 20 ? 30 : area >= 10 ? 20 : area >= 5 ? 10 : 5;
            score += s;
            reason.append("面积 ").append(area).append(" 亩 +").append(s).append("；");
        }
        if (profile.getYears() != null) {
            int s = profile.getYears() >= 10 ? 20 : profile.getYears() >= 5 ? 15 : 10;
            score += s;
            reason.append("经营 ").append(profile.getYears()).append(" 年 +").append(s).append("；");
        }
        if (profile.getInsurance() != null && profile.getInsurance() == 1) {
            score += 20;
            reason.append("有农业保险 +20；");
        }
        if (profile.getAnnualOutput() != null) {
            double output = profile.getAnnualOutput().doubleValue();
            int s = output >= 200000 ? 20 : output >= 100000 ? 12 : 5;
            score += s;
            reason.append("年产值 ").append(output / 10000).append(" 万 +").append(s).append("；");
        }
        if (profile.getAnnualOutput() != null && profile.getDebt() != null
                && profile.getAnnualOutput().compareTo(BigDecimal.ZERO) > 0) {
            double ratio = profile.getDebt().doubleValue() / profile.getAnnualOutput().doubleValue();
            int s = ratio < 0.3 ? 10 : ratio < 0.6 ? 5 : 0;
            score += s;
            reason.append("负债率 ").append(String.format("%.0f%%", ratio * 100)).append(" +").append(s);
        }
        String level = score >= 85 ? "A" : score >= 70 ? "B" : score >= 55 ? "C" : "D";
        profile.setLevelScore(Math.min(score, 100));
        profile.setLevel(level);
        profile.setLevelReason(reason.toString());
        profile.setCertStatus(1);

        FarmerProfile exist = profileMapper.selectByFarmerName(farmerName);
        if (exist == null) {
            profileMapper.insert(profile);
        } else {
            profileMapper.update(profile);
        }
        userMapper.updateFarmerLevel(farmerName, level);
        return profileMapper.selectByFarmerName(farmerName);
    }

    public FarmerProfile get(String farmerName) {
        FarmerProfile profile = profileMapper.selectByFarmerName(farmerName);
        if (profile == null) {
            throw new BusinessException("该农户还没有填写经营档案");
        }
        return profile;
    }

    /** 按等级推荐贷款产品：A 全量，B 中低额度，C 低额度 */
    public List<Bank> recommend(String farmerName) {
        FarmerProfile profile = profileMapper.selectByFarmerName(farmerName);
        String level = profile == null ? "D" : profile.getLevel();
        List<Bank> banks = bankMapper.selectAll();
        List<Bank> result = new ArrayList<>();
        for (Bank bank : banks) {
            double money = bank.getMoney().doubleValue();
            boolean ok = switch (level) {
                case "A" -> true;
                case "B" -> money <= 300000;
                case "C" -> money <= 100000;
                default -> money <= 50000;
            };
            if (ok) {
                result.add(bank);
            }
        }
        result.sort((a, b) -> a.getRate().compareTo(b.getRate()));
        return result;
    }

    /** 管理员：认证审核 */
    public void audit(String farmerName, boolean pass, String remark) {
        if (!pass && (remark == null || remark.isBlank())) {
            throw new BusinessException("驳回必须填写原因");
        }
        profileMapper.updateCert(farmerName, pass ? 2 : 3, remark);
    }

    public List<FarmerProfile> pending() {
        return profileMapper.selectList(1, null);
    }

    /** 农户主页：档案 + 商品 + 作品数 */
    public Map<String, Object> home(String farmerName) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("profile", profileMapper.selectByFarmerName(farmerName));
        result.put("user", userMapper.selectByUserName(farmerName));
        List<Order> products = productMapper.selectByFarmer(farmerName);
        result.put("products", products);
        result.put("productCount", products.size());
        return result;
    }
}

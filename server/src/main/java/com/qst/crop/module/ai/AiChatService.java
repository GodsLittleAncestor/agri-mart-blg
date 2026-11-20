package com.qst.crop.module.ai;

import com.qst.crop.entity.AiChatLog;
import com.qst.crop.entity.AiFoodKb;
import com.qst.crop.mapper.AiChatLogMapper;
import com.qst.crop.mapper.AiFoodKbMapper;
import com.qst.crop.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI 膳食助手核心逻辑
 *
 * 执行优先级：
 * 1. 优先用自建食材知识库（tb_ai_food_kb）回答；
 * 2. 知识库没有该食材/信息残缺时，调用 DeepSeek 兜底；
 * 3. DeepSeek 返回的有效信息自动整理成标准结构入库，同类问题后续直接走自建库。
 *
 * 对用户完全透明：回答中不出现"知识库/数据库/API"等内部字眼。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final AiFoodKbMapper kbMapper;
    private final AiChatLogMapper chatLogMapper;
    private final TradeMapper tradeMapper;
    private final DeepSeekClient deepSeek;

    /** 意图关键词 */
    private static final String[] ORDER_KEYS = {"我的订单", "已购", "我买的", "买的东西", "订单食材", "购买的", "我采购",
            "分析订单", "订单分析", "刚买的", "上次的订单", "最近订单", "订单"};
    private static final String[] AGRI_KEYS = {"几月", "上市", "时令", "种植", "怎么种", "播种", "育苗", "采收",
            "田间", "施肥", "浇水", "病虫害", "产地", "生长周期", "什么时候成熟", "栽培",
            "种地", "种什么", "种啥", "栽什么", "种粮", "养殖"};
    /** 贷款/金融类：交给金融引导分支 */
    private static final String[] FINANCE_KEYS = {"贷款", "借款", "利息", "额度", "放款", "授信", "还款", "助农金融"};
    private static final String[] PLAN_KEYS = {"搭配", "食谱", "增肌", "减脂", "减重", "健身", "学生餐", "营养",
            "怎么吃", "膳食", "增重", "减肥", "马拉松", "半马", "耐力", "糖尿病", "高血压", "孕妇", "老人",
            "养胃", "一日三餐", "一周", "吃什么", "按季节", "当季", "应季"};
    /** 特殊人群/复杂定制：自建库支撑不足，需要 DeepSeek 定制 */
    private static final String[] SPECIAL_KEYS = {"糖尿病", "高血压", "慢病", "孕妇", "运动员", "马拉松", "半马",
            "备赛", "增重困难", "乳糖", "肾", "痛风", "血脂"};
    /** 膳食相关的宽松提示词：完全不相干的问题不硬套配餐模板 */
    private static final String[] PLAN_HINTS = {"吃", "喝", "餐", "营养", "搭配", "食谱", "减", "增", "膳食", "健身",
            "菜", "肉", "奶", "蛋", "果", "米", "面", "汤", "茶", "补", "季节", "时令", "当季", "应季"};

    /** 通用系统人设：所有 DeepSeek 请求共用 */
    private static final String PERSONA = "你是「融销通助农商城」的AI膳食助手，面向健身人群、学生、普通家庭和农户，"
            + "话术朴实接地气。所有膳食内容仅作参考、不做医疗诊断，涉及孕妇、慢性病、过敏人群时提醒遵医嘱。"
            + "食谱优先家常简单做法。禁止向用户提及知识库、数据库、API、系统等内部字眼。回答用中文、短段落，可用【】小标题分节。\n";

    // ------------------------------------------------------------------
    // 对外入口
    // ------------------------------------------------------------------

    public AiChatLog chat(String question, String userName) {
        String branch = detectBranch(question);
        String answer;
        switch (branch) {
            case "order" -> answer = answerOrderBranch(question, userName);
            case "finance" -> answer = answerFinanceBranch(question);
            case "agri" -> answer = answerAgriBranch(question);
            default -> answer = answerPlanBranch(question);
        }
        AiChatLog chatLog = new AiChatLog();
        chatLog.setUserName(userName);
        chatLog.setQuestion(question);
        chatLog.setAnswer(answer);
        chatLog.setBranch(branch);
        try {
            chatLogMapper.insert(chatLog);
        } catch (Exception e) {
            log.warn("对话记录保存失败: {}", e.getMessage());
        }
        return chatLog;
    }

    public List<AiChatLog> history(String userName) {
        if (userName == null) {
            return List.of();
        }
        List<AiChatLog> logs = chatLogMapper.recentByUser(userName);
        Collections.reverse(logs);
        return logs;
    }

    // ------------------------------------------------------------------
    // 意图识别
    // ------------------------------------------------------------------

    private String detectBranch(String q) {
        if (containsAny(q, ORDER_KEYS)) {
            return "order";
        }
        if (containsAny(q, FINANCE_KEYS)) {
            return "finance";
        }
        if (containsAny(q, AGRI_KEYS)) {
            return "agri";
        }
        return "plan";
    }

    private boolean containsAny(String text, String[] keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** 从文本里识别知识库中已有的食材（名称或别名包含匹配） */
    private List<AiFoodKb> matchKbFoods(String text) {
        List<AiFoodKb> matched = new ArrayList<>();
        for (AiFoodKb kb : kbMapper.all()) {
            if (text.contains(kb.getFoodName())) {
                matched.add(kb);
                continue;
            }
            if (kb.getAlias() != null && !kb.getAlias().isBlank()) {
                for (String alias : kb.getAlias().split(",")) {
                    if (!alias.isBlank() && text.contains(alias.trim())) {
                        matched.add(kb);
                        break;
                    }
                }
            }
        }
        return matched;
    }

    /** 组装一份食材的核实档案文本（注入大模型的事实数据） */
    private String kbFacts(AiFoodKb kb) {
        if (kb == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(kb.getFoodName()).append("：");
        if (kb.getEnergy() != null) {
            sb.append("每100g热量").append(trim(kb.getEnergy())).append("千卡、蛋白")
                    .append(trim(kb.getProtein())).append("克、碳水")
                    .append(trim(kb.getCarb())).append("克、脂肪")
                    .append(trim(kb.getFat())).append("克；");
        }
        if (kb.getSeason() != null && !kb.getSeason().isBlank()) {
            sb.append("时令").append(kb.getSeason()).append("；");
        }
        if (kb.getOrigin() != null && !kb.getOrigin().isBlank()) {
            sb.append("产地").append(kb.getOrigin()).append("；");
        }
        if (kb.getScenes() != null && !kb.getScenes().isBlank()) {
            sb.append("适合").append(kb.getScenes()).append("；");
        }
        if (kb.getTaboo() != null && !kb.getTaboo().isBlank()) {
            sb.append("禁忌").append(kb.getTaboo()).append("；");
        }
        if (kb.getStorage() != null && !kb.getStorage().isBlank()) {
            sb.append("储存").append(kb.getStorage()).append("；");
        }
        return sb.toString();
    }

    /** plan 分支检索：问题提到的食材 + 当季池按场景各挑代表，组装成事实上下文 */
    private String planContext(String question) {
        List<AiFoodKb> all = kbMapper.all();
        LinkedHashSet<AiFoodKb> picked = new LinkedHashSet<>();
        picked.addAll(matchKbFoods(question));
        int month = seasonMonth(question);
        List<AiFoodKb> pool = inSeason(all, month);
        for (String scene : List.of("增肌", "减脂", "养胃", "日常")) {
            int added = 0;
            for (AiFoodKb kb : pool) {
                if (kb.getScenes() != null && kb.getScenes().contains(scene) && kb.getEnergy() != null) {
                    picked.add(kb);
                    if (++added >= 3) {
                        break;
                    }
                }
            }
        }
        List<AiFoodKb> list = new ArrayList<>(picked);
        int limit = Math.min(14, list.size());
        StringBuilder sb = new StringBuilder("已核实的食材数据（每100g）：\n");
        for (int i = 0; i < limit; i++) {
            sb.append("· ").append(kbFacts(list.get(i))).append("\n");
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // 分支一：膳食搭配
    // ------------------------------------------------------------------

    private String answerPlanBranch(String question) {
        // 与膳食完全不沾边的闲聊/跑题问题：不烧接口，直接澄清引导
        if (!containsAny(question, PLAN_KEYS) && !containsAny(question, PLAN_HINTS)) {
            return "这个问题我不敢乱答，怕说外行话。我是融融，管三件事：\n"
                    + "· 帮你配餐：减脂、增肌、学生餐、家常搭配都行\n"
                    + "· 分析你买的食材：说一句「分析一下我订单里的食材」\n"
                    + "· 聊地里的事：时令、种植、采收，比如「菠菜怎么种」\n"
                    + "贷款的事去「助农金融」专区，那边专业。换个问法咱们接着聊。";
        }

        // RAG：检索知识库事实数据注入大模型，由大模型思考生成个性化搭配
        if (deepSeek.enabled()) {
            StringBuilder prompt = new StringBuilder(PERSONA);
            prompt.append(planContext(question))
                    .append("\n以上是平台核实过的食材数据，配餐必须优先从中选材，营养数值直接引用不要改；"
                            + "没提到的可以少量补充其他常见家常食材。当前是 ")
                    .append(seasonMonth(question))
                    .append(" 月，选材尽量贴当季。\n")
                    .append("按【营养原理】【一日搭配（三餐+加餐，食材+建议重量+营养作用）】【做法建议】【禁忌与储存】的结构回答，"
                            + "结合用户的目标、人群和季节给有针对性的建议，别千篇一律。");
            if (containsAny(question, SPECIAL_KEYS)) {
                prompt.append("用户属于特殊关注人群，相关建议要谨慎并提醒遵医嘱。");
            }
            prompt.append("结尾用一句话温和提到食材可以在本助农商城选购，不要硬广。");
            String answer = deepSeek.chat(prompt.toString(), question);
            if (answer != null) {
                return answer;
            }
        }

        // 未配置 API 或调用失败：降级用自建库模板回答
        return buildPlanAnswer(question);
    }

    /** 常规配餐模板：数据全部来自自建库，不编造；按当季月份选材，三餐轮换不重样 */
    private String buildPlanAnswer(String question) {
        boolean cut = question.contains("减脂") || question.contains("减重") || question.contains("减肥");
        boolean muscle = question.contains("增肌") || question.contains("增重");
        boolean student = question.contains("学生");

        // 用户提到季节就按该季代表月份，否则按当前月份挑当季食材
        int month = seasonMonth(question);
        List<AiFoodKb> all = kbMapper.all();
        List<AiFoodKb> pool = inSeason(all, month);

        String scene = cut ? "减脂" : (muscle ? "增肌" : "日常");
        List<AiFoodKb> proteins = pickRoleCandidates(pool, all, PROTEIN_PREFS, scene, 2);
        List<AiFoodKb> vegs = pickRoleCandidates(pool, all, VEG_PREFS, cut ? "减脂" : "日常", 2);
        List<AiFoodKb> staples = pickRoleCandidates(pool, all, STAPLE_PREFS, cut ? "减脂" : "日常", 2);
        List<AiFoodKb> fruits = pickRoleCandidates(pool, all, FRUIT_PREFS, "日常", 1);

        AiFoodKb pA = at(proteins, 0), pB = at(proteins, 1, pA);
        AiFoodKb vA = at(vegs, 0), vB = at(vegs, 1, vA);
        AiFoodKb sA = at(staples, 0), sB = at(staples, 1, sA);
        AiFoodKb fruit = at(fruits, 0);

        StringBuilder sb = new StringBuilder();

        // 当季提示：本次搭配里有哪些正好当季
        List<String> inSeasonNames = new ArrayList<>();
        for (AiFoodKb kb : Arrays.asList(pA, pB, vA, vB, sA, sB, fruit)) {
            if (kb != null && !inSeasonNames.contains(kb.getFoodName())
                    && coversMonth(kb.getSeason(), month)) {
                inSeasonNames.add(kb.getFoodName());
            }
        }
        if (!inSeasonNames.isEmpty()) {
            sb.append("【当季提示】\n").append(month).append(" 月正当时的：")
                    .append(String.join("、", inSeasonNames.subList(0, Math.min(4, inSeasonNames.size()))))
                    .append("，按季节吃新鲜又实惠，这次搭配就按当季来。\n\n");
        }

        if (cut) {
            sb.append("【营养原理】\n减脂的核心是热量缺口：摄入比消耗少 300-500 千卡/天，同时保住肌肉——"
                    + "蛋白质要吃够（每公斤体重 1.2-1.6 克），主食减量但不断碳水，大量蔬菜垫底增加饱腹感。\n\n");
        } else if (muscle) {
            sb.append("【营养原理】\n增肌的关键是热量盈余+足量蛋白：每公斤体重 1.6-2 克蛋白质分 3-4 次摄入，"
                    + "碳水围绕训练前后补，保证训练强度和恢复。\n\n");
        } else {
            sb.append("【营养原理】\n日常餐讲究均衡：一餐里主食、蛋白质、蔬菜三类齐全，"
                    + "深色蔬菜占一半，少油少盐，规律进餐。\n\n");
        }

        sb.append("【一日搭配参考】\n");
        sb.append("早餐：").append(name(pA)).append(" 100g + ")
                .append(name(sA)).append(" 150g + ").append(name(vA)).append(" 150g\n");
        sb.append("午餐：").append(name(pB)).append(" 120g + ")
                .append(name(sA)).append(" 200g + ").append(name(vB)).append(" 200g")
                .append(student ? "（学生党量要足，别饿着上课）\n" : "\n");
        sb.append("晚餐：").append(name(pA)).append(" 80g + ")
                .append(name(vB)).append(" 200g + ").append(name(sB)).append(" 100g\n");
        sb.append("加餐：").append(name(fruit)).append(" 1 份（约 200g）\n\n");

        sb.append("【营养作用】\n");
        sb.append("· ").append(name(pA)).append("：蛋白主力（")
                .append(nutritionLine(pA)).append("），负责肌肉修复与饱腹\n");
        if (pB != null && pB != pA) {
            sb.append("· ").append(name(pB)).append("：和 ").append(name(pA))
                    .append(" 换着吃，蛋白质来源不单调\n");
        }
        sb.append("· ").append(name(sA)).append("：稳定供能碳水，纤维比精米白面更友好\n");
        sb.append("· ").append(name(vA)).append("：维生素、矿物质与膳食纤维，热量低体积大\n");
        if (vB != null && vB != vA) {
            sb.append("· ").append(name(vB)).append("：和 ").append(name(vA))
                    .append(" 轮换，营养更立体\n");
        }
        sb.append("· ").append(name(fruit)).append("：补维生素与钾，训练后或下午加餐合适\n\n");

        sb.append("【做法建议】\n");
        sb.append("· ").append(name(pA)).append("：少油快炒或水煮，避免油炸裹粉\n");
        sb.append("· ").append(name(vA)).append("：急火快炒或蒸，减少营养流失\n");
        sb.append("· ").append(name(sA)).append("：蒸煮为主，别熬太烂\n\n");

        sb.append("【禁忌与储存】\n");
        appendTabooStorage(sb, pA);
        if (pB != null && pB != pA) {
            appendTabooStorage(sb, pB);
        }
        appendTabooStorage(sb, vA);
        if (vB != null && vB != vA) {
            appendTabooStorage(sb, vB);
        }
        sb.append("\n以上为膳食参考，不构成医疗建议。食材在本助农商城都能下单，新鲜直达，省心省事。");
        if (containsAny(question, new String[]{"季节", "时令", "当季", "应季"})) {
            sb.append("\n\n要是你还想知道这个季节地里种什么、收什么，直接问我，比如「菠菜怎么种」。");
        }
        return sb.toString();
    }

    /** 各角色候选顺序：优先常见家常搭配，库里没有则按场景标签兜底 */
    private static final List<String> PROTEIN_PREFS = List.of("鸡胸肉", "鸡蛋", "瘦肉", "猪瘦肉", "豆腐", "鲫鱼", "虾", "牛奶", "黄豆");
    private static final List<String> VEG_PREFS = List.of("菠菜", "西兰花", "番茄", "胡萝卜", "香菇");
    private static final List<String> STAPLE_PREFS = List.of("糙米", "燕麦", "玉米", "红薯", "山药");
    private static final List<String> FRUIT_PREFS = List.of("苹果", "香蕉", "猕猴桃", "脐橙", "柚子");

    /** 问题里提到季节就用该季代表月份，否则用当前月份 */
    private int seasonMonth(String question) {
        if (question.contains("春")) {
            return 4;
        }
        if (question.contains("夏")) {
            return 7;
        }
        if (question.contains("秋")) {
            return 10;
        }
        if (question.contains("冬")) {
            return 12;
        }
        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }

    /** season 字段区间模式，如「9月到12月」「10月到次年4月」 */
    private static final Pattern SEASON_RANGE =
            Pattern.compile("(\\d{1,2})月到(?:次年)?(\\d{1,2})月");

    /** 知识库 season 字段（如「9月到12月」「10月到次年4月」「全年」）是否覆盖某月 */
    private boolean coversMonth(String season, int month) {
        if (season == null || season.isBlank()) {
            return false;
        }
        String main = season.split("（")[0].trim();
        if (main.contains("全年")) {
            return true;
        }
        Matcher m = SEASON_RANGE.matcher(main);
        if (m.find()) {
            int a = Integer.parseInt(m.group(1));
            int b = Integer.parseInt(m.group(2));
            return a <= b ? (month >= a && month <= b) : (month >= a || month <= b);
        }
        return false;
    }

    /** 当季食材池 */
    private List<AiFoodKb> inSeason(List<AiFoodKb> all, int month) {
        List<AiFoodKb> list = new ArrayList<>();
        for (AiFoodKb kb : all) {
            if (coversMonth(kb.getSeason(), month)) {
                list.add(kb);
            }
        }
        return list;
    }

    /**
     * 按角色挑最多 count 个候选：当季池里先按偏好顺序、再按场景标签、再按有营养数据挑；
     * 当季凑不齐时回退全库，最后用场景兜底，保证有得选。
     */
    private List<AiFoodKb> pickRoleCandidates(List<AiFoodKb> pool, List<AiFoodKb> all,
                                              List<String> prefs, String scene, int count) {
        List<AiFoodKb> result = new ArrayList<>();
        for (String pref : prefs) {
            addUntil(result, pool, kb -> pref.equals(kb.getFoodName()), count);
        }
        addUntil(result, pool, kb -> kb.getScenes() != null && kb.getScenes().contains(scene), count);
        addUntil(result, pool, kb -> kb.getEnergy() != null, count);
        if (result.size() < count) {
            for (String pref : prefs) {
                addUntil(result, all, kb -> pref.equals(kb.getFoodName()), count);
            }
            addUntil(result, all, kb -> kb.getScenes() != null && kb.getScenes().contains(scene), count);
        }
        if (result.size() < count) {
            AiFoodKb fallback = pickByScene(all, scene, "日常");
            addUntil(result, all, kb -> kb == fallback, count);
        }
        if (result.isEmpty() && !all.isEmpty()) {
            result.add(all.get(0));
        }
        return result;
    }

    private void addUntil(List<AiFoodKb> result, List<AiFoodKb> source,
                          Predicate<AiFoodKb> cond, int limit) {
        if (result.size() >= limit) {
            return;
        }
        for (AiFoodKb kb : source) {
            if (cond.test(kb) && !result.contains(kb)) {
                result.add(kb);
                if (result.size() >= limit) {
                    return;
                }
            }
        }
    }

    private AiFoodKb at(List<AiFoodKb> list, int i) {
        return at(list, i, null);
    }

    private AiFoodKb at(List<AiFoodKb> list, int i, AiFoodKb dft) {
        return list.size() > i ? list.get(i) : dft;
    }

    /** 按场景标签优先级挑食材 */
    private AiFoodKb pickByScene(List<AiFoodKb> all, String... scenes) {
        for (String scene : scenes) {
            for (AiFoodKb kb : all) {
                if (kb.getScenes() != null && kb.getScenes().contains(scene)) {
                    return kb;
                }
            }
        }
        return all.isEmpty() ? null : all.get(0);
    }

    private String name(AiFoodKb kb) {
        return kb == null ? "鸡蛋" : kb.getFoodName();
    }

    private String nutritionLine(AiFoodKb kb) {
        if (kb == null || kb.getEnergy() == null) {
            return "每100g 约 100 千卡";
        }
        return String.format("每100g %s 千卡、蛋白 %s 克", trim(kb.getEnergy()), trim(kb.getProtein()));
    }

    private String trim(BigDecimal v) {
        return v == null ? "0" : v.stripTrailingZeros().toPlainString();
    }

    private void appendTabooStorage(StringBuilder sb, AiFoodKb kb) {
        if (kb == null) {
            return;
        }
        if (kb.getTaboo() != null && !kb.getTaboo().isBlank()) {
            sb.append("· ").append(kb.getFoodName()).append("：").append(kb.getTaboo()).append("\n");
        }
        if (kb.getStorage() != null && !kb.getStorage().isBlank()) {
            sb.append("· ").append(kb.getFoodName()).append("储存：").append(kb.getStorage()).append("\n");
        }
    }

    // ------------------------------------------------------------------
    // 分支二：订单食材分析
    // ------------------------------------------------------------------

    private String answerOrderBranch(String question, String userName) {
        if (userName == null) {
            return "分析订单食材需要先登录哦，登录后我就能读取你买过的食材，帮你把这批食材的营养搭配讲明白。";
        }

        // 读取用户最近采购单的商品标题
        List<String> titles = new ArrayList<>();
        try {
            for (var purchase : tradeMapper.listPurchase(userName)) {
                for (Map<String, Object> detail : tradeMapper.listDetail(purchase.getPurchaseId())) {
                    String title = String.valueOf(detail.get("title"));
                    if (!titles.contains(title)) {
                        titles.add(title);
                    }
                }
                if (titles.size() >= 20) {
                    break;
                }
            }
        } catch (Exception e) {
            log.warn("读取订单失败: {}", e.getMessage());
        }
        if (titles.isEmpty()) {
            return "目前还没查到你的订单记录。先在商城挑几样食材，买完回来我再帮你分析这批食材的营养搭配。";
        }

        // 匹配知识库；没匹配上的走 DeepSeek 查询并入库
        List<AiFoodKb> known = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        for (String title : titles) {
            AiFoodKb kb = null;
            for (AiFoodKb food : kbMapper.all()) {
                if (title.contains(food.getFoodName())) {
                    kb = food;
                    break;
                }
            }
            if (kb != null) {
                if (!known.contains(kb)) {
                    known.add(kb);
                }
            } else {
                unknown.add(title);
            }
        }
        fetchAndSaveFoods(unknown);

        // 入库后再补一轮匹配
        for (String title : unknown) {
            for (AiFoodKb food : kbMapper.all()) {
                if (title.contains(food.getFoodName()) && !known.contains(food)) {
                    known.add(food);
                    break;
                }
            }
        }

        // RAG：已购食材的核实数据注入大模型，生成有针对性的营养评定
        if (deepSeek.enabled() && !known.isEmpty()) {
            StringBuilder facts = new StringBuilder("用户已购食材的核实数据（每100g）：\n");
            for (AiFoodKb f : known) {
                facts.append("· ").append(kbFacts(f)).append("\n");
            }
            String answer = deepSeek.chat(PERSONA
                    + facts
                    + "\n按【你买的食材】【营养评定】【注意事项】【这批食材怎么吃】的结构回答："
                    + "营养评定基于上面的数据做合计和优劣势分析，数值直接引用不要改；"
                    + "注意事项讲禁忌和保鲜储存；搭配建议给具体的一餐组合，别写空话。",
                    "用户问题：" + question + "\n订单里的商品标题：" + String.join("、", titles));
            if (answer != null) {
                return answer;
            }
        }

        return buildOrderAnswer(known, titles);
    }

    private String buildOrderAnswer(List<AiFoodKb> foods, List<String> titles) {
        StringBuilder sb = new StringBuilder();
        sb.append("【你买的食材】\n");
        for (String t : titles) {
            sb.append("· ").append(t).append("\n");
        }
        sb.append("\n【营养盘点】\n");
        if (foods.isEmpty()) {
            sb.append("这批食材里我暂时还没认出标准食材类目，如果需要精准分析，"
                    + "可以直接告诉我食材名字，我帮你逐个讲讲营养和吃法。\n");
        } else {
            BigDecimal energy = BigDecimal.ZERO, protein = BigDecimal.ZERO, carb = BigDecimal.ZERO, fat = BigDecimal.ZERO;
            int count = 0;
            for (AiFoodKb f : foods) {
                if (f.getEnergy() != null) {
                    energy = energy.add(f.getEnergy());
                    protein = protein.add(f.getProtein() == null ? BigDecimal.ZERO : f.getProtein());
                    carb = carb.add(f.getCarb() == null ? BigDecimal.ZERO : f.getCarb());
                    fat = fat.add(f.getFat() == null ? BigDecimal.ZERO : f.getFat());
                    count++;
                }
            }
            if (count > 0) {
                sb.append(String.format("按每样 100 克算：合计约 %s 千卡、蛋白质 %s 克、碳水 %s 克、脂肪 %s 克。\n",
                        trim(energy), trim(protein), trim(carb), trim(fat)));
            }
            // 优势与短板
            boolean proteinOk = protein.doubleValue() >= 20;
            boolean hasVeg = foods.stream().anyMatch(f -> f.getScenes() != null && (f.getScenes().contains("减脂") || f.getScenes().contains("养胃")));
            sb.append(proteinOk ? "优势：蛋白质来源充足，增肌减脂都够用。\n" : "短板：蛋白质偏少，建议补一份鸡蛋、豆制品或瘦肉。\n");
            sb.append(hasVeg ? "优势：有新鲜果蔬，维生素和膳食纤维有保障。\n" : "短板：果蔬偏少，下回可以捎一份绿叶菜或时令水果。\n");
        }

        sb.append("\n【这批食材怎么吃】\n");
        if (!foods.isEmpty()) {
            for (int i = 0; i < Math.min(3, foods.size()); i++) {
                AiFoodKb f = foods.get(i);
                sb.append("· ").append(f.getFoodName()).append("：适合")
                        .append(f.getScenes() == null ? "日常" : f.getScenes())
                        .append("，家常清炒、清蒸或炖汤即可");
                if (f.getTaboo() != null && !f.getTaboo().isBlank()) {
                    sb.append("；注意").append(firstSentence(f.getTaboo()));
                }
                sb.append("\n");
            }
        } else {
            sb.append("· 优先家常做法：清炒、清蒸、水煮，少油少盐。\n");
        }

        sb.append("\n【保鲜提醒】\n");
        boolean hasStorage = false;
        for (int i = 0; i < Math.min(4, foods.size()); i++) {
            AiFoodKb f = foods.get(i);
            if (f.getStorage() != null && !f.getStorage().isBlank()) {
                sb.append("· ").append(f.getFoodName()).append("：").append(f.getStorage()).append("\n");
                hasStorage = true;
            }
        }
        if (!hasStorage) {
            sb.append("· 叶菜类建议 3 天内吃完，根茎类阴凉通风存放。\n");
        }

        sb.append("\n【可以再补点啥】\n");
        sb.append("商城里的鸡蛋、豆腐、时令绿叶菜都能和这批食材互补，凑齐一餐的蛋白+蔬菜+主食结构。\n");
        sb.append("以上为膳食参考，不构成医疗建议。");
        return sb.toString();
    }

    private String firstSentence(String text) {
        int idx = text.indexOf('；');
        return idx > 0 ? text.substring(0, idx) : text;
    }

    // ------------------------------------------------------------------
    // 分支三：农产品时令/种植科普
    // ------------------------------------------------------------------

    private String answerAgriBranch(String question) {
        List<AiFoodKb> matched = matchKbFoods(question);
        AiFoodKb kb = matched.isEmpty() ? null : matched.get(0);

        if (kb != null && isAgriComplete(kb)) {
            // 知识库数据完整：事实注入大模型生成科普回答（无 API 时降级模板）
            if (deepSeek.enabled()) {
                String answer = deepSeek.chat(PERSONA
                        + "你以农业科普专家身份回答，口吻朴实。以下是平台核实的该食材数据，直接引用不要改：\n"
                        + kbFacts(kb) + "种植要点：" + kb.getPlanting() + "\n"
                        + "回答涵盖：产地与时令、营养特点、种植要点（气候/播种/采收）、储存建议，"
                        + "结合用户的具体问题有针对性地讲，结尾自然带一句：该食材为本平台助农农产品。",
                        question);
                if (answer != null) {
                    return answer;
                }
            }
            // 降级：直接用入库数据组一份回答
            StringBuilder sb = new StringBuilder();
            sb.append("【").append(kb.getFoodName()).append("·基本档案】\n");
            sb.append("产地参考：").append(kb.getOrigin()).append("\n");
            sb.append("上市时令：").append(kb.getSeason()).append("\n");
            sb.append("营养（每100g）：热量 ").append(trim(kb.getEnergy())).append(" 千卡、蛋白质 ")
                    .append(trim(kb.getProtein())).append(" 克、碳水 ").append(trim(kb.getCarb()))
                    .append(" 克、脂肪 ").append(trim(kb.getFat())).append(" 克\n\n");
            sb.append("【种植要点】\n").append(kb.getPlanting()).append("\n\n");
            if (kb.getStorage() != null && !kb.getStorage().isBlank()) {
                sb.append("【采收储存】\n").append(kb.getStorage()).append("\n\n");
            }
            if (kb.getOnSale() != null && kb.getOnSale() == 1) {
                sb.append("该食材正是本平台的助农农产品，商城在售，感兴趣可以直接下单。");
            } else {
                sb.append("该食材为本平台主打的助农产品品类，可以留意商城的上新。");
            }
            return sb.toString();
        }

        // 知识库没有/信息残缺 → DeepSeek 兜底，拿到后入库
        if (kb == null && deepSeek.enabled()) {
            List<Map<String, Object>> entries = deepSeek.chatForJson(
                    "你是农产品数据库管理员。根据用户提到的农产品，输出严格的 JSON 数组（不要任何多余文字），"
                            + "每个元素字段固定为：name(名称), alias(别名,逗号分隔), origin(产地参考), season(上市时令几月到几月), "
                            + "energy(每100g热量kcal数字), protein(蛋白质g数字), carb(碳水g数字), fat(脂肪g数字), "
                            + "scenes(适合膳食场景如 增肌/减脂/日常/养胃), taboo(禁忌与过敏提醒), storage(保鲜储存方法), "
                            + "planting(基础种植要点：气候、播种时间、采收周期)。"
                            + "只收录农产品、生鲜食材；如果是零食或加工预制食品返回 []。数据要可靠，不确定就填 null。",
                    "用户问题：" + question);
            List<AiFoodKb> saved = saveKbEntries(entries);
            if (!saved.isEmpty()) {
                kb = saved.get(0);
            }
        }

        if (kb != null) {
            // 兜底信息已入库（或原有条目信息残缺），再走 DeepSeek 生成科普回答
            String answer = deepSeek.chat(PERSONA
                    + "你以农业科普专家身份回答，口吻朴实。以下是平台核实的该食材数据，直接引用不要改：\n"
                    + kbFacts(kb)
                    + (kb.getPlanting() == null || kb.getPlanting().isBlank() ? "" : "种植要点：" + kb.getPlanting())
                    + "\n回答涵盖：产地与时令、营养特点、种植要点（气候/播种/采收）、储存建议，"
                    + "结尾自然带一句：该食材为本平台助农农产品。",
                    question);
            if (answer != null) {
                return answer;
            }
            // DeepSeek 拿到数据但生成失败：直接用入库数据组一份回答
            return answerAgriBranchFromKb(kb);
        }

        // 问题里没提到具体食材（如「宜宾适合种什么」这类地区种植规划）：
        // 让 DeepSeek 以农业科普专家身份直接回答，讲当地气候、品种和农时
        if (deepSeek.enabled()) {
            String answer = deepSeek.chat(PERSONA
                    + "你以农业科普专家身份回答农产品时令、种植、采收类问题，口吻朴实。"
                    + "结合当地的气候、地形和物候来讲，给具体的品种、时间节点和注意事项；"
                    + "数据要可靠，不确定的不编。回答用【】小标题分节。",
                    question);
            if (answer != null) {
                return answer;
            }
        }

        // 没有任何数据源：诚实说明，不编造
        return "这个问题我手头的资料还不够扎实，不敢瞎说误导你。"
                + "可以换个问法，比如问我常见蔬菜水果的时令、营养或家常吃法，"
                + "比如「菠菜几月上市」「红薯怎么储存」，这些我门儿清。";
    }

    private String answerAgriBranchFromKb(AiFoodKb kb) {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(kb.getFoodName()).append("·基本档案】\n");
        if (kb.getOrigin() != null) sb.append("产地参考：").append(kb.getOrigin()).append("\n");
        if (kb.getSeason() != null) sb.append("上市时令：").append(kb.getSeason()).append("\n");
        if (kb.getEnergy() != null) {
            sb.append("营养（每100g）：热量 ").append(trim(kb.getEnergy())).append(" 千卡、蛋白质 ")
                    .append(trim(kb.getProtein())).append(" 克\n");
        }
        if (kb.getPlanting() != null) sb.append("\n【种植要点】\n").append(kb.getPlanting()).append("\n");
        if (kb.getStorage() != null) sb.append("\n【采收储存】\n").append(kb.getStorage()).append("\n");
        sb.append("\n该食材为本平台的助农农产品。");
        return sb.toString();
    }

    /** 时令与种植信息是否完整 */
    private boolean isAgriComplete(AiFoodKb kb) {
        return kb.getSeason() != null && !kb.getSeason().isBlank()
                && kb.getPlanting() != null && !kb.getPlanting().isBlank()
                && kb.getOrigin() != null && !kb.getOrigin().isBlank()
                && kb.getEnergy() != null;
    }

    // ------------------------------------------------------------------
    // 分支四：贷款/金融咨询（不办贷款，讲清门槛流程并引导至助农金融）
    // ------------------------------------------------------------------

    private String answerFinanceBranch(String question) {
        StringBuilder sb = new StringBuilder();
        sb.append("【贷款的事帮你理一理】\n");
        sb.append("我是膳食助手，贷款本身得去平台的「助农金融」专区办，但流程和门槛我给你交个底，免得白跑：\n\n");
        sb.append("【先看能贷多少】\n想贷 30 万，前提是先在「农户资质中心」把种养信息填齐、评上信用等级——这是硬杠杠：\n");
        sb.append("· A级：最高可贷 30 万，利率还能下浮 10%\n");
        sb.append("· B级：最高可贷 20 万，利率按基准\n");
        sb.append("· C级：最高可贷 10 万，利率上浮 10%\n");
        sb.append("· 未评级或D级：暂时申请不了\n");
        sb.append("所以第一步是把资质做到 A 级。\n\n");
        sb.append("【流程怎么走】\n评级之后进「助农金融」，挑一家银行的助农贷产品，按五步向导把申请提上去，");
        sb.append("后面就是银行审批、签约、放款。放款后系统会按还款方式自动生成分期还款计划，按期还、也能一键结清。");
        sb.append("审批的事全在银行那边，急不得。\n\n");
        if (containsAny(question, new String[]{"种地", "种什么", "种啥", "养殖", "种粮"})) {
            sb.append("【种植的事】\n你问地里种什么，这块我拿手——单独问我一句，比如「宜宾适合种什么」，");
            sb.append("我从时令、品种到采收给你好好讲讲。\n\n");
        }
        sb.append("最后提醒一句：30 万不是小数，种地有风险，建议头一年小规模试水，跑通了再扩，稳当些。");
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // DeepSeek 结果入库（标准化，增量覆盖）
    // ------------------------------------------------------------------

    /** 对知识库没有的食材名，调用 DeepSeek 查询并入库 */
    private void fetchAndSaveFoods(List<String> unknownTitles) {
        if (unknownTitles.isEmpty() || !deepSeek.enabled()) {
            return;
        }
        List<Map<String, Object>> entries = deepSeek.chatForJson(
                "你是农产品数据库管理员。根据商品标题识别其中的生鲜农产品/食材，输出严格的 JSON 数组（不要任何多余文字），"
                        + "每个元素字段固定为：name(食材标准名), alias(别名,逗号分隔), origin(产地参考), season(上市时令几月到几月), "
                        + "energy(每100g热量kcal数字), protein(蛋白质g数字), carb(碳水g数字), fat(脂肪g数字), "
                        + "scenes(适合膳食场景如 增肌/减脂/日常/养胃), taboo(禁忌与过敏提醒), storage(保鲜储存方法), "
                        + "planting(基础种植要点：气候、播种时间、采收周期)。"
                        + "只收录农产品、生鲜食材，不收零食和加工预制食品；没有可识别的食材返回 []。数据要可靠，不确定就填 null。",
                "商品标题列表：" + String.join("、", unknownTitles));
        saveKbEntries(entries);
    }

    /** 标准化入库：字段缺失的跳过，不覆盖已有完整数据；入库后同步商城上架标记 */
    private List<AiFoodKb> saveKbEntries(List<Map<String, Object>> entries) {
        List<AiFoodKb> saved = new ArrayList<>();
        if (entries == null) {
            return saved;
        }
        for (Map<String, Object> entry : entries) {
            try {
                String name = str(entry.get("name"));
                if (name == null || name.isBlank()) {
                    continue;
                }
                AiFoodKb kb = new AiFoodKb();
                kb.setFoodName(name.trim());
                kb.setAlias(str(entry.get("alias")));
                kb.setOrigin(str(entry.get("origin")));
                kb.setSeason(str(entry.get("season")));
                kb.setEnergy(dec(entry.get("energy")));
                kb.setProtein(dec(entry.get("protein")));
                kb.setCarb(dec(entry.get("carb")));
                kb.setFat(dec(entry.get("fat")));
                kb.setScenes(str(entry.get("scenes")));
                kb.setTaboo(str(entry.get("taboo")));
                kb.setStorage(str(entry.get("storage")));
                kb.setPlanting(str(entry.get("planting")));
                kb.setSource("deepseek");
                kb.setOnSale(kbMapper.countOnSale(kb.getFoodName()) > 0 ? 1 : 0);
                kbMapper.upsert(kb);
                saved.add(kb);
                log.info("食材知识入库: {}", kb.getFoodName());
            } catch (Exception e) {
                log.warn("食材入库失败: {}", e.getMessage());
            }
        }
        return saved;
    }

    private String str(Object v) {
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() || "null".equalsIgnoreCase(s) ? null : s;
    }

    private BigDecimal dec(Object v) {
        if (v == null) {
            return null;
        }
        try {
            String s = String.valueOf(v).trim();
            if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
                return null;
            }
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

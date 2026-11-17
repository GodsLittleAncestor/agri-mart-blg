<template>
  <div class="page about">
    <div class="card hero">
      <h1>融销通 · 农产品融销一体平台</h1>
      <p class="muted">宜宾学院 计算机学院 2024 级秋季实训项目 · 仅用于教学演示</p>
    </div>

    <div class="grid">
      <div class="card">
        <div class="t">我们解决的三个问题</div>
        <ul>
          <li><b>不敢买</b>：产地溯源记录 8 类生产节点，附地图与气候信息，农户录入、平台审核。</li>
          <li><b>不会卖</b>：时令档期按季放量，开订收定金、上市补尾款，农户先有订单再组织生产。</li>
          <li><b>缺资金</b>：经营资质分 A/B/C/D 四档，按等级推荐贷款产品，银行端按行隔离审批。</li>
        </ul>
      </div>
      <div class="card">
        <div class="t">技术构成</div>
        <ul>
          <li>后端：Spring Boot 3.2.3 + JDK 17 + MyBatis + MySQL 8</li>
          <li>前端：Vue 3 + Vite + Element Plus（PC 端）</li>
          <li>银行端：独立 Vue 应用（5174）+ 独立账号体系</li>
          <li>数据：26 张表，行情库 16 万条历史价格</li>
        </ul>
      </div>
    </div>

    <div class="card note">
      <div class="t">说明</div>
      <p>本系统的支付、放款均为模拟；溯源内容由农户提供、平台审核，平台保证记录与审核过程，不宣称信息绝对真实。</p>
      <p>营养建议基于食材营养库的数值计算与规则生成，不构成医疗或营养诊断建议。</p>
    </div>
  </div>
</template>

<style scoped>
.about {
  width: 960px;
}

.hero {
  text-align: center;
  padding: 40px;
  margin-bottom: 18px;
}

.hero h1 {
  margin: 0 0 10px;
  font-size: 28px;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-bottom: 18px;
}

.t {
  font-weight: 700;
  margin-bottom: 12px;
}

ul {
  margin: 0;
  padding-left: 18px;
  line-height: 2;
  color: #343a40;
}

.note p {
  color: #495057;
  line-height: 1.9;
  margin: 6px 0;
}
</style>

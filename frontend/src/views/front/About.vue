<template>
  <div class="about-container">
    <div class="about-card">
      <h3>📍 线下救助基地指引</h3>
      <div class="about-item">
        <p><b>开放时间：</b>每周六、周日 10:00 - 16:30（法定节假日另行通知）</p>
        <p><b>基地地址：</b>北京市朝阳区流浪动物阳光爱心救助基地中心大院</p>
        <p style="color: #909399; font-size: 13px;">💡 提示：为了小动物的安全，前来基地的爱心人士请穿着便于活动的运动服饰，避免穿着裙装或高跟鞋。</p>
      </div>

      <el-divider style="margin: 25px 0;" />

      <h3>🥫 紧缺爱心物资募集</h3>
      <div class="about-item">
        <p>救助站常年顶着巨大的运营压力，目前以下物资消耗速度极快，万分渴求社会各界爱心人士的定点援助：</p>
        <ul class="support-list">
          <li>🍼 <b>宠物食品类：</b>全价幼猫粮、流浪狗成犬粮、犬猫通用宠物肉罐头/妙鲜包。</li>
          <li>🧼 <b>医疗消毒类：</b>宠物专用消毒液、一次性医用手套、宠物除蚤驱虫滴剂。</li>
          <li>🧣 <b>保暖起居类：</b>废旧干净棉被、保暖宠物垫、猫砂、多功能不锈钢双耳宠物碗。</li>
        </ul>
        <div class="contact-box">
          <p><b>📦 物资寄送联系人：</b>李站长 (志愿者服务中心)</p>
          <p><b>📞 联系及物资核实电话：</b>139-1111-2222</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.about-container { max-width: 900px; margin: 0 auto; text-align: left; padding-bottom: 40px; }
.about-card { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0; }
.about-card h3 { margin: 0 0 15px 0; font-size: 18px; color: #303133; font-weight: bold; }
.about-item p { font-size: 14px; color: #606266; line-height: 1.6; margin: 0 0 8px 0; }
.support-list { padding-left: 20px; margin: 12px 0; }
.support-list li { font-size: 14px; color: #606266; margin-bottom: 8px; line-height: 1.5; }
.contact-box { background-color: #f7f9fc; padding: 15px; border-radius: 6px; margin-top: 20px; border-left: 4px solid #409eff; }
.contact-box p { margin: 0 0 6px 0; color: #303133; }
.contact-box p:last-child { margin: 0; }
</style>

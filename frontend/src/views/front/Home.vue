<template>
  <div class="front-home">
    <el-carousel height="460px" motion-blur class="home-carousel">
      <el-carousel-item v-for="banner in bannerList" :key="banner.bannerId">
        <div class="carousel-item-content">
          <img :src="banner.imgUrl" class="banner-img" />
          <div class="banner-title-box">
            <h2>{{ banner.title }}</h2>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="data-screen">
      <div class="data-item">
        <span class="number">1,240+</span>
        <span class="label">累计安全救助</span>
      </div>
      <div class="data-item">
        <span class="number">850+</span>
        <span class="label">成功寻家毛孩子</span>
      </div>
      <div class="data-item">
        <span class="number">300+</span>
        <span class="label">在册爱心志愿者</span>
      </div>
    </div>

    <div class="intro-section">
      <h3>🐾 我们的使命</h3>
      <p>每一个生命都值得被温柔以待。我们致力于为流浪动物提供临时的安全避难所、医疗救助，并为它们寻找能够相伴一生的温馨家庭。在这里，你可以用领养代替购买，开启一段双向奔赴的爱心旅程。</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const bannerList = ref([
  // 完全复刻你 7.3 接口返回的字段样例！并找了好看的猫狗大图路径
  {
    bannerId: "11223344",
    title: "流浪动物温暖回家路公益宣导季",
    imgUrl: "https://images.unsplash.com/photo-1543466835-00a7907e9de1?q=80&w=1200&auto=format&fit=crop",
    sortOrder: 1
  },
  {
    bannerId: "11223345",
    title: "给它一个家，它会用一生的陪伴来感谢你",
    imgUrl: "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=1200&auto=format&fit=crop",
    sortOrder: 2
  }
])
</script>

<style scoped>
.front-home { max-width: 1200px; margin: 0 auto; padding-bottom: 40px; }
.home-carousel { border-radius: 12px; overflow: hidden; margin-bottom: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.carousel-item-content { position: relative; width: 100%; height: 100%; }
.banner-img { width: 100%; height: 100%; object-fit: cover; }
.banner-title-box { position: absolute; bottom: 0; left: 0; right: 0; background: linear-gradient(to top, rgba(0,0,0,0.6), rgba(0,0,0,0)); padding: 30px 20px 20px 20px; text-align: left; }
.banner-title-box h2 { color: #fff; margin: 0; font-size: 24px; letter-spacing: 1px; }

.data-screen { display: flex; justify-content: space-around; background: #fff; padding: 30px 20px; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.03); margin-bottom: 30px; }
.data-item { display: flex; flex-direction: column; align-items: center; }
.data-item .number { font-size: 32px; font-weight: bold; color: #ff9800; margin-bottom: 5px; }
.data-item .label { font-size: 14px; color: #909399; }

.intro-section { background-color: #fff7e6; border-radius: 12px; padding: 30px; text-align: left; border-left: 6px solid #ff9800; }
.intro-section h3 { margin: 0 0 10px 0; color: #d84315; font-size: 18px; }
.intro-section p { margin: 0; color: #bf360c; font-size: 15px; line-height: 1.6; }
</style>

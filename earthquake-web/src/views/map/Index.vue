<!--<template>-->
<!--  <div id="index_container">-->
<!--    <div id="map_wrap">-->
<!--      <mapper-container ref="mapperContainer"></mapper-container>-->
<!--    </div>-->
<!--  </div>-->
<!--</template>-->

<!--<script>-->
<!--import MapperContainer from "@/components/mapperContainer/MapperContainer";-->
<!--export default {-->
<!--  name: "Index",-->
<!--  components: {MapperContainer},-->
<!--}-->
<!--</script>-->

<!--<style less="lang" scoped>-->
<!--#index_container {-->
<!--  height: 80vh;-->
<!--  width: 80vw;-->
<!--  position: relative;-->
<!--}-->
<!--#map_wrap {-->
<!--    height: 60%;-->
<!--    width: 60%;-->
<!--  }-->
<!--</style>-->



<template>
  <div id="index_container">

    <div class="search-wrap" style="margin-bottom: 5px">
      <el-input v-model="searchForm.location" size="small" placeholder="请输入地震位置" style="width:200px;" suffix-icon="el-icon-search" @keyup.enter.native="handleSearch"></el-input>

      <el-select size="small" v-model="searchForm.magnitude" filterable placeholder="请选择震级" style="margin-left: 10px; width: 120px;">
        <el-option label="全部震级" value=""></el-option> <el-option
          v-for="item in magnitudes"
          :key="item.value"
          :label="item.label"
          :value="item.value">
      </el-option>
      </el-select>

      <el-date-picker
          style="margin-left: 10px;"
          v-model="searchForm.dateRange"
          value-format="yyyy-MM-dd"
          size="small"
          type="daterange"
          align="right"
          unlink-panels
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :picker-options="pickerOptions">
      </el-date-picker>

      <el-button size="small" type="primary" style="margin-left: 10px;" @click="handleSearch">查询</el-button>
      <el-button size="small" type="success" @click="handleReset">重置</el-button>
    </div>

    <div id="map_wrap">
      <mapper-container ref="mapperContainer"></mapper-container>
    </div>
  </div>
</template>

<!-- eslint-disable vue/multi-word-component-names -->
<script>
import MapperContainer from "@/components/mapperContainer/MapperContainer";

export default {
  name: "Index",
  components: { MapperContainer },
  data() {
    return {
      // 搜索表单数据
      searchForm: {
        location: '',
        magnitude: '',
        dateRange: [], // 用于绑定日期选择器 v-model
      },
      // 震级选项 (同 EqList)
      magnitudes: [
        { value: '1', label: '1级' },
        { value: '2', label: '2级' },
        { value: '3', label: '3级' },
        { value: '4', label: '4级' },
        { value: '5', label: '5级' },
        { value: '6', label: '6级' },
        { value: '7', label: '7级' } // 可以根据需要调整
      ],
      // 日期选择器快捷选项 (同 EqList)
      pickerOptions: {
        shortcuts: [{
          text: '最近一周',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近一个月',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近三个月',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
            picker.$emit('pick', [start, end]);
          }
        }]
      },
    };
  },
  methods: {
    // 处理查询按钮点击
    handleSearch() {
      console.log("Index.vue: 触发查询, 参数:", this.searchForm);
      let startTime = '';
      let endTime = '';
      // 处理日期范围
      if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
        startTime = this.searchForm.dateRange[0]; // 开始日期
        endTime = this.searchForm.dateRange[1];   // 结束日期
      }

      // 准备传递给子组件的参数
      const paramsToChild = {
        location: this.searchForm.location,
        magnitude: this.searchForm.magnitude,
        startTime: startTime,
        endTime: endTime,
      };

      // 通过 $refs 调用子组件的方法
      if (this.$refs.mapperContainer) {
        this.$refs.mapperContainer.triggerReload(paramsToChild);
      } else {
        console.error("无法找到 mapperContainer 引用!");
      }
    },

    // 处理重置按钮点击
    handleReset() {
      console.log("Index.vue: 触发重置");
      // 清空表单
      this.searchForm.location = '';
      this.searchForm.magnitude = '';
      this.searchForm.dateRange = []; // 重置日期范围

      // 准备空参数，让子组件加载所有数据
      const paramsToChild = {
        location: '',
        magnitude: '',
        startTime: '',
        endTime: '',
      };

      // 通过 $refs 调用子组件的方法
      if (this.$refs.mapperContainer) {
        this.$refs.mapperContainer.triggerReload(paramsToChild);
      } else {
        console.error("无法找到 mapperContainer 引用!");
      }
    }
  },
  // mounted() {
  // 页面加载时可以触发一次初始查询（如果需要的话）
  // this.handleSearch();
  // }
}
</script>

<style scoped> /* 使用 scoped 防止样式污染 */
#index_container {
  /* 调整整体布局 */
  display: flex;
  flex-direction: column; /* 让搜索栏在地图上方 */
  height: 90vh; /* 调整高度 */
  width: 90vw; /* 调整宽度 */
  margin: 5px auto; /* 居中显示 */
  border: 1px solid #ccc;
  box-shadow: 2px 2px 5px rgba(0,0,0,0.1);
}

.search-bar {
  padding: 15px;
  background-color: #f8f8f8;
  border-bottom: 1px solid #eee;
  flex-shrink: 0; /* 防止搜索栏被压缩 */
  display: flex; /* 让内部元素横向排列 */
  align-items: center; /* 垂直居中 */
  flex-wrap: wrap; /* 允许换行 */
  gap: 10px; /* 元素间距 */

}

#map_wrap {
  flex-grow: 1; /* 地图区域占据剩余空间 */
  height:100%;
  width: 94%;  /* 地图宽度占满 */
  position: relative; /* 用于内部绝对定位（如果需要的话） */
  /* 移除这里的固定宽高，让 flex 生效 */
  /* height: 60%; */
  /* width: 60%; */
}
#search-wrap {

  flex-grow: 1; /* 地图区域占据剩余空间 */

  width: 10vh;  /* 地图宽度占满 */
  height:10vw;
  position: relative; /* 用于内部绝对定位（如果需要的话） */
  /* 移除这里的固定宽高，让 flex 生效 */
  /* height: 60%; */
  /* width: 60%; */
}

</style>
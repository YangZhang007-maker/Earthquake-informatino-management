
<!--<template>-->

<!--  <div id="map-container" style="width: 100%; height: 100%;"></div>-->

<!--</template>-->

<!--<script>-->
<!--import AMapLoader from '@amap/amap-jsapi-loader';-->
<!--// 假设你已经在项目中配置了 axios，并且可以通过 this.$axios 访问-->
<!--// 如果没有，需要先 import axios from 'axios';-->

<!--window._AMapSecurityConfig = {-->
<!--  // 替换为你的安全密钥-->
<!--  securityJsCode: 'ce03d27b6357ae191a448cc50509a932',-->
<!--};-->

<!--export default {-->
<!--  name: "MapperContainer",-->
<!--  data() {-->
<!--    return {-->
<!--      map: null,          // 地图实例-->
<!--      AMap: null,         // AMap 对象 (由 AMapLoader 加载)-->
<!--      circles: [],        // 存储地图上的圆形标记-->
<!--      earthquakeData: [], // 从后端获取的原始地震数据-->
<!--      // 查询参数，可以根据需要从父组件传入或在此定义-->
<!--      searchParams: {-->
<!--        location: '',-->
<!--        magnitude: ''-->
<!--      },-->
<!--      // 分页信息 (如果需要加载大量数据，可以考虑分页加载，但地图上通常一次性加载较多数据)-->
<!--      pagination: {-->
<!--        pageNum: 1,-->
<!--        // 设置一个较大的值，以便一次性获取足够多的数据在地图上展示-->
<!--        // 如果数据量非常大，可能需要后端提供不分页或按需加载可视区域数据的接口-->
<!--        pageSize: 2000,-->
<!--        total: 0,-->
<!--      }-->
<!--    }-->
<!--  },-->
<!--  methods: {-->
<!--    // 1. 初始化地图-->
<!--    async initMap() {-->
<!--      try {-->
<!--        this.AMap = await AMapLoader.load({-->
<!--          // 替换为你的 Key-->
<!--          key: '26e42009c4d0727aa127d5f57f39c2f5',-->
<!--          version: '2.0',-->
<!--          // 按需加载插件-->
<!--          plugins: [-->
<!--            'AMap.Scale',     // 比例尺-->
<!--            'AMap.ToolBar',   // 工具条-->
<!--            'AMap.Geolocation', // 定位-->
<!--            'AMap.MapType',   // 地图类型切换-->
<!--            'AMap.HawkEye',   // 鹰眼-->
<!--            'AMap.InfoWindow' // 信息窗体 (Circle 点击需要)-->
<!--          ]-->
<!--        });-->

<!--        // 创建地图实例-->
<!--        this.map = new this.AMap.Map("map-container", { // 确保 ID 与 template 中的 div ID 一致-->
<!--          viewMode: "3D",    // 3D 视图-->
<!--          zoom: 5,           // 初始缩放级别 (加载数据后会调整)-->
<!--          center:[101.602725,29.076636], // 中国大致中心-->
<!--          resizeEnable: true-->
<!--        });-->

<!--        // 添加地图控件-->
<!--        this.map.addControl(new this.AMap.Scale());-->
<!--        this.map.addControl(new this.AMap.ToolBar());-->
<!--        this.map.addControl(new this.AMap.MapType());-->
<!--        this.map.addControl(new this.AMap.Geolocation());-->
<!--        this.map.addControl(new this.AMap.HawkEye({ isOpen: false })); // 默认关闭鹰眼-->

<!--        // 地图初始化完成后，加载地震数据-->
<!--        await this.loadEarthquakeData();-->

<!--      } catch (error) {-->
<!--        console.error('高德地图初始化失败:', error);-->
<!--        // 可以在这里给用户提示-->
<!--      }-->
<!--    },-->

<!--    // 2. 加载地震数据 (类似 EqList 中的 loadPost)-->
<!--    async loadEarthquakeData() {-->
<!--      if (!this.map || !this.AMap) {-->
<!--        console.warn("地图尚未初始化，无法加载数据");-->
<!--        return;-->
<!--      }-->
<!--      console.log("开始加载地震数据，查询参数:", this.searchParams);-->
<!--      try {-->
<!--        // 调用后端分页查询接口-->
<!--        const response = await this.$axios.post(this.$httpUrl + '/eq-data/listPage', {-->
<!--          pageNum: this.pagination.pageNum,-->
<!--          pageSize: this.pagination.pageSize, // 使用较大的 pageSize 获取更多数据-->
<!--          param: { // 将搜索条件放入 param 对象-->
<!--            location: this.searchParams.location,-->
<!--            magnitude: this.searchParams.magnitude-->
<!--          }-->
<!--        });-->

<!--        // console.log("后端返回数据:", response); // 调试用-->

<!--        // 检查返回结果 (根据你的 Result 结构调整)-->
<!--        if (response.data && response.data.code === 200) {-->
<!--          this.earthquakeData = response.data.data; // 存储获取到的数据-->
<!--          this.pagination.total = response.data.total; // 更新总数-->
<!--          console.log(`成功获取 ${this.earthquakeData.length} 条地震数据`);-->
<!--          // 数据获取成功后，渲染到地图上-->
<!--          this.renderEarthquakeMarkers();-->
<!--        } else {-->
<!--          console.error('获取地震数据失败:', response.data ? response.data.msg : '未知错误');-->
<!--          this.earthquakeData = []; // 清空数据-->
<!--          this.pagination.total = 0;-->
<!--          this.renderEarthquakeMarkers(); // 清空地图上的标记-->
<!--          // 可以在这里给用户提示加载失败-->
<!--          this.$message({ message: '获取地震数据失败', type: 'error' });-->
<!--        }-->
<!--      } catch (error) {-->
<!--        console.error('请求地震数据接口时出错:', error);-->
<!--        this.earthquakeData = []; // 清空数据-->
<!--        this.pagination.total = 0;-->
<!--        this.renderEarthquakeMarkers(); // 清空地图上的标记-->
<!--        this.$message({ message: '请求地震数据接口异常', type: 'error' });-->
<!--      }-->
<!--    },-->

<!--    // 3. 将地震数据渲染为地图上的圆形标记-->
<!--    renderEarthquakeMarkers() {-->
<!--      if (!this.map || !this.AMap) return;-->

<!--      // 先清除地图上已有的圆形标记-->
<!--      this.clearCircles();-->

<!--      if (!this.earthquakeData || this.earthquakeData.length === 0) {-->
<!--        console.log("没有地震数据需要渲染");-->
<!--        return;-->
<!--      }-->

<!--      console.log(`开始渲染 ${this.earthquakeData.length} 个地震标记...`);-->
<!--      this.earthquakeData.forEach(item => {-->
<!--        // 检查经纬度数据是否有效-->
<!--        if (item.longitude == null || item.latitude == null) {-->
<!--          console.warn("数据项缺少经纬度信息，跳过渲染:", item);-->
<!--          return; // 跳过无效数据-->
<!--        }-->

<!--        // 计算半径 (震级越大，半径越大)-->
<!--        const radius = this.calculateRadius(item.magnitude);-->
<!--        // 根据震级获取填充色-->
<!--        const fillColor = this.getColorByMagnitude(item.magnitude);-->
<!--        // 根据深度获取描边色-->
<!--        const strokeColor = this.getColorByDepth(item.depth);-->

<!--        // 创建 Circle 对象-->
<!--        const circle = new this.AMap.Circle({-->
<!--          // 中心点：后端提供的经纬度-->
<!--          center: new this.AMap.LngLat(item.longitude, item.latitude),-->
<!--          radius: radius * 1000, // 半径，单位：米 (乘以1000转换为米)-->
<!--          strokeColor: strokeColor, // 描边颜色-->
<!--          strokeWeight: 1,       // 描边宽度-->
<!--          strokeOpacity: 0.8,    // 描边透明度-->
<!--          fillColor: fillColor,    // 填充颜色-->
<!--          fillOpacity: 0.5,      // 填充透明度-->
<!--          zIndex: 10,            // 图层叠加顺序-->
<!--          bubble: true           // 点击时是否冒泡（允许地图捕获点击）-->
<!--        });-->

<!--        // 将原始地震数据附加到 Circle 对象上，方便后续使用-->
<!--        circle.setExtData(item);-->

<!--        // 为 Circle 添加点击事件监听器-->
<!--        circle.on('click', (e) => {-->
<!--          this.showInfoWindow(e.target); // e.target 就是被点击的 Circle 对象-->
<!--        });-->

<!--        // 将 Circle 添加到地图上-->
<!--        this.map.add(circle);-->
<!--        // 将创建的 Circle 存入数组，方便管理（如清除）-->
<!--        this.circles.push(circle);-->
<!--      });-->

<!--      console.log("地震标记渲染完成");-->

<!--      // 让地图自动缩放以适应所有添加的 Circle 标记-->
<!--      // if (this.circles.length > 0) {-->
<!--      //   this.map.setFitView(-->
<!--      //       this.circles, // 要适应的覆盖物数组-->
<!--      //       false,        // 是否阻止内部缓动动画-->
<!--      //       [150, 60, 150, 60], // 四周的预留边距，上、下、左、右（像素）-->
<!--      //       10            // 最大的缩放级别，防止过度放大-->
<!--      //   );-->
<!--      // }-->
<!--    },-->

<!--    // 4. 计算圆圈半径 (可以根据实际效果调整)-->
<!--    calculateRadius(magnitude) {-->
<!--      if (magnitude == null) return 5; // 默认半径-->
<!--      // 示例：基于震级的指数增长，可以调整基数和偏移量-->
<!--      // 例如： magnitude 3 -> 1.8^0=1; mag 4 -> 1.8^1=1.8; mag 5 -> 1.8^2=3.24 ...-->
<!--      return Math.pow(1.8, Math.max(0, magnitude - 3)) * 5; // 乘以一个基数半径-->
<!--    },-->

<!--    // 5. 根据震级返回填充颜色-->
<!--    getColorByMagnitude(magnitude) {-->
<!--      if (magnitude == null) return '#CCCCCC'; // 灰色默认-->
<!--      if (magnitude >= 7) return '#FF0000'; // 大地震 - 红色-->
<!--      if (magnitude >= 6) return '#FF4500'; // 强震 - 橙红色-->
<!--      if (magnitude >= 5) return '#FFA500'; // 中强震 - 橙色-->
<!--      if (magnitude >= 4) return '#FFD700'; // 中震 - 金色-->
<!--      return '#FFFF00'; // 弱震 - 黄色-->
<!--    },-->

<!--    // 6. 根据深度返回描边颜色 (可选)-->
<!--    getColorByDepth(depth) {-->
<!--      if (depth == null) return '#FFFFFF'; // 白色默认-->
<!--      if (depth >= 300) return '#8B008B'; // 深源 - 深紫色-->
<!--      if (depth >= 100) return '#4682B4'; // 中源 - 钢蓝色-->
<!--      return '#008000'; // 浅源 - 绿色-->
<!--    },-->

<!--    // 7. 显示信息窗口-->
<!--    showInfoWindow(circle) {-->
<!--      if (!this.map || !this.AMap) return;-->

<!--      const data = circle.getExtData(); // 获取附加在 Circle 上的数据-->
<!--      if (!data) return;-->

<!--      // 创建信息窗口的内容-->
<!--      const content = this.getInfoContent(data);-->

<!--      // 创建 InfoWindow 实例-->
<!--      const infoWindow = new this.AMap.InfoWindow({-->
<!--        content: content,            // 信息窗体内容-->
<!--        offset: new this.AMap.Pixel(0, -25), // 相对于基点的偏移量-->
<!--        closeWhenClickMap: true      // 点击地图其他区域时关闭信息窗体-->
<!--      });-->

<!--      // 获取 Circle 的中心点作为 InfoWindow 的打开位置-->
<!--      const position = circle.getCenter();-->
<!--      // 打开信息窗口-->
<!--      infoWindow.open(this.map, position);-->
<!--    },-->

<!--    // 8. 生成信息窗口的内容 (HTML 字符串)-->
<!--    getInfoContent(data) {-->
<!--      // 格式化时间 (假设后端返回的是 'HH:mm:ss' 格式的字符串)-->
<!--      const timeStr = data.time || '未知';-->
<!--      // 根据需要格式化其他字段-->
<!--      const depthStr = data.depth != null ? `${data.depth} 公里` : '未知';-->
<!--      const magnitudeStr = data.magnitude != null ? `${data.magnitude} 级` : '未知';-->
<!--      const typeStr = data.eventType || '未知类型';-->

<!--      return `-->
<!--        <div style="padding: 10px; font-size: 13px; min-width: 220px; max-width: 300px; line-height: 1.6;">-->
<!--          <h4 style="margin: 0 0 8px 0; font-size: 15px; font-weight: bold;">${data.location || '未知地点'}</h4>-->
<!--          <p style="margin: 3px 0;"><strong>时间:</strong> ${timeStr}</p>-->
<!--          <p style="margin: 3px 0;"><strong>震级:</strong> ${magnitudeStr}</p>-->
<!--          <p style="margin: 3px 0;"><strong>深度:</strong> ${depthStr}</p>-->
<!--          <p style="margin: 3px 0;"><strong>类型:</strong> ${typeStr}</p>-->
<!--        </div>-->
<!--      `;-->
<!--    },-->

<!--    // 9. 清除地图上的所有 Circle 标记-->
<!--    clearCircles() {-->
<!--      if (this.map && this.circles.length > 0) {-->
<!--        this.map.remove(this.circles); // 从地图上移除-->
<!--      }-->
<!--      this.circles = []; // 清空数组-->
<!--    },-->

<!--    // (可选) 重置搜索条件并重新加载数据-->
<!--    resetSearch() {-->
<!--      this.searchParams.location = '';-->
<!--      this.searchParams.magnitude = '';-->
<!--      // 可能需要重置分页到第一页-->
<!--      // this.pagination.pageNum = 1;-->
<!--      this.loadEarthquakeData(); // 重新加载所有数据-->
<!--    }-->
<!--  },-->
<!--  mounted() {-->
<!--    // DOM 渲染完成后开始初始化地图-->
<!--    this.initMap();-->
<!--  },-->
<!--  beforeDestroy() {-->
<!--    // 组件销毁前清理地图资源-->
<!--    this.clearCircles(); // 清除标记-->
<!--    if (this.map) {-->
<!--      this.map.destroy(); // 销毁地图实例-->
<!--      this.map = null;-->
<!--    }-->
<!--    this.AMap = null;-->
<!--  }-->
<!--}-->
<!--</script>-->

<!--<style scoped>-->
<!--/* 确保地图容器有高度和宽度 */-->
<!--#map-container {-->
<!--  height: 100vh; /* 或者设置为父容器允许的高度 */-->
<!--  width: 100%;-->
<!--  margin: 0;-->
<!--  padding: 0;-->
<!--  position: relative; /* 如果需要在地图上叠加控件，可以设置为 relative */-->
<!--}-->

<!--/* 可以为信息窗口设置一些基础样式 */-->
<!--.amap-info-content {-->
<!--  padding: 0 !important; /* 覆盖默认内边距 */-->
<!--  border: none !important; /* 覆盖默认边框 */-->
<!--  background-color: rgba(255, 255, 255, 0.9) !important; /* 半透明背景 */-->
<!--  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);-->
<!--  border-radius: 4px;-->
<!--}-->

<!--.amap-info-close {-->
<!--  top: 8px !important;-->
<!--  right: 8px !important;-->
<!--  color: #333 !important;-->
<!--}-->
<!--</style>-->


<!--================================================================================-->

<template>
  <div id="map-container" style="width: 100%; height: 100%;"></div>
</template>

<script>
import AMapLoader from '@amap/amap-jsapi-loader';
// axios...

window._AMapSecurityConfig = {
  securityJsCode: 'ce03d27b6357ae191a448cc50509a932',
};

export default {
  name: "MapperContainer",
  data() {
    return {
      map: null,
      AMap: null,
      circles: [],
      earthquakeData: [],
      // 存储当前生效的查询参数
      currentSearchParams: {
        location: '',
        magnitude: '',
        startTime: '', // 添加 startTime
        endTime: ''    // 添加 endTime
      },
      pagination: {
        pageNum: 1,
        pageSize: 3000,
        total: 0,

      }
    }
  },
  methods: {
    // 1. 初始化地图 (基本不变, 确保调用 loadEarthquakeData 时使用初始的 currentSearchParams)
    async initMap() {
      try {
        this.AMap = await AMapLoader.load({
          key: '26e42009c4d0727aa127d5f57f39c2f5',
          version: '2.0',
          plugins: [
            'AMap.Scale', 'AMap.ToolBar', 'AMap.Geolocation',
            'AMap.MapType', 'AMap.HawkEye', 'AMap.InfoWindow'
          ]
        });

        this.map = new this.AMap.Map("map-container", {
          viewMode: "3D",
          zoom: 5, // 初始 Zoom
          center: [101.602725, 29.076636], // 初始 Center
          resizeEnable: true
        });

        this.map.addControl(new this.AMap.Scale());
        this.map.addControl(new this.AMap.ToolBar());
        this.map.addControl(new this.AMap.MapType());
        this.map.addControl(new this.AMap.Geolocation());
        this.map.addControl(new this.AMap.HawkEye({ isOpen: false }));

        // 地图初始化完成后，使用默认/空参数加载初始数据
        await this.loadEarthquakeData();

      } catch (error) {
        console.error('高德地图初始化失败:', error);
      }
    },

    // 新增方法：由父组件调用，用于触发数据重新加载
    triggerReload(newSearchParams) {
      console.log("MapperContainer.vue: 收到新的查询参数:", newSearchParams);
      // 更新内部存储的当前查询参数
      this.currentSearchParams.location = newSearchParams.location || '';
      this.currentSearchParams.magnitude = newSearchParams.magnitude || '';
      this.currentSearchParams.startTime = newSearchParams.startTime || '';
      this.currentSearchParams.endTime = newSearchParams.endTime || '';

      // !!! 重要：新的查询总是从第一页开始
      this.pagination.pageNum = 1;

      // 调用加载数据的方法
      this.loadEarthquakeData();
    },

    // 2. 加载地震数据 (修改为使用 currentSearchParams)
    async loadEarthquakeData() {
      if (!this.map || !this.AMap) {
        console.warn("地图尚未初始化，无法加载数据");
        return;
      }
      // 使用 currentSearchParams 进行查询
      console.log("MapperContainer.vue: 开始加载地震数据，使用参数:", this.currentSearchParams);
      try {
        const response = await this.$axios.post(this.$httpUrl + '/eq-data/listPage', {
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize,
          // 使用 currentSearchParams 作为 param
          param: {
            location: this.currentSearchParams.location,
            magnitude: this.currentSearchParams.magnitude,
            startTime: this.currentSearchParams.startTime, // 传递 startTime
            endTime: this.currentSearchParams.endTime     // 传递 endTime
          }
        });

        if (response.data && response.data.code === 200) {
          this.earthquakeData = response.data.data;
          this.pagination.total = response.data.total;
          console.log(`成功获取 ${this.earthquakeData.length} 条地震数据`);
          this.renderEarthquakeMarkers(); // 渲染标记
        } else {
          console.error('获取地震数据失败:', response.data ? response.data.msg : '未知错误');
          this.earthquakeData = [];
          this.pagination.total = 0;
          this.renderEarthquakeMarkers(); // 清空标记
          // 考虑使用 this.$message 或其他方式提示用户
        }
      } catch (error) {
        console.error('请求地震数据接口时出错:', error);
        this.earthquakeData = [];
        this.pagination.total = 0;
        this.renderEarthquakeMarkers(); // 清空标记
        // 考虑使用 this.$message 或其他方式提示用户
      }
    },

    // 3. 渲染标记 (基本不变, 确保 setFitView 仍然被注释掉或移除)
    renderEarthquakeMarkers() {
      if (!this.map || !this.AMap) return;
      this.clearCircles();
      if (!this.earthquakeData || this.earthquakeData.length === 0) {
        console.log("没有地震数据需要渲染");
        return;
      }
      console.log(`开始渲染 ${this.earthquakeData.length} 个地震标记...`);
      this.earthquakeData.forEach(item => {
        // ... (创建 Circle 的逻辑不变) ...
        if (item.longitude == null || item.latitude == null) return;
        const radius = this.calculateRadius(item.magnitude);
        const fillColor = this.getColorByMagnitude(item.magnitude);
        const strokeColor = this.getColorByDepth(item.depth);
        const circle = new this.AMap.Circle({
          center: new this.AMap.LngLat(item.longitude, item.latitude),
          radius: radius * 1000,
          strokeColor: strokeColor,
          strokeWeight: 1,
          strokeOpacity: 0.8,
          fillColor: fillColor,
          fillOpacity: 0.5,
          zIndex: 10,
          bubble: true
        });
        circle.setExtData(item);
        circle.on('click', (e) => { this.showInfoWindow(e.target); });
        this.map.add(circle);
        this.circles.push(circle);
      });
      console.log("地震标记渲染完成");
      // setFitView 保持注释或移除状态，以防止自动缩放
      /*
      if (this.circles.length > 0) {
        this.map.setFitView(this.circles, false, [150, 60, 150, 60], 18);
      }
      */
    },

    // 4. calculateRadius (不变)
    calculateRadius(magnitude) {
      if (magnitude == null) return 5;
      return Math.pow(1.8, Math.max(0, magnitude - 3)) * 5;
    },
    // 5. getColorByMagnitude (不变)
    getColorByMagnitude(magnitude) {
      if (magnitude == null) return '#CCCCCC';
      if (magnitude >= 7) return '#FF0000';
      if (magnitude >= 6) return '#FF4500';
      if (magnitude >= 5) return '#FFA500';
      if (magnitude >= 4) return '#FFD700';
      return '#FFFF00';
    },
    // 6. getColorByDepth (不变)
    getColorByDepth(depth) {
      if (depth == null) return '#FFFFFF';
      if (depth >= 300) return '#8B008B';
      if (depth >= 100) return '#4682B4';
      return '#008000';
    },
    // 7. showInfoWindow (不变)
    showInfoWindow(circle) {
      // ... (逻辑不变) ...
      if (!this.map || !this.AMap) return;
      const data = circle.getExtData();
      if (!data) return;
      const content = this.getInfoContent(data);
      const infoWindow = new this.AMap.InfoWindow({
        content: content,
        offset: new this.AMap.Pixel(0, -25),
        closeWhenClickMap: true
      });
      const position = circle.getCenter();
      infoWindow.open(this.map, position);
    },
    // 8. getInfoContent (不变)
    getInfoContent(data) {
      // ... (逻辑不变) ...
      const timeStr = data.time || '未知';
      const depthStr = data.depth != null ? `${data.depth} 公里` : '未知';
      const magnitudeStr = data.magnitude != null ? `${data.magnitude} 级` : '未知';
      const typeStr = data.eventType || '未知类型';
      return `
        <div style="padding: 10px; font-size: 13px; min-width: 220px; max-width: 300px; line-height: 1.6;">
          <h4 style="margin: 0 0 8px 0; font-size: 15px; font-weight: bold;">${data.location || '未知地点'}</h4>
          <p style="margin: 3px 0;"><strong>时间:</strong> ${timeStr}</p>
          <p style="margin: 3px 0;"><strong>震级:</strong> ${magnitudeStr}</p>
          <p style="margin: 3px 0;"><strong>深度:</strong> ${depthStr}</p>
          <p style="margin: 3px 0;"><strong>类型:</strong> ${typeStr}</p>
        </div>
      `;
    },
    // 9. clearCircles (不变)
    clearCircles() {
      if (this.map && this.circles.length > 0) {
        this.map.remove(this.circles);
      }
      this.circles = [];
    },
  },
  mounted() {
    this.initMap();
  },
  beforeDestroy() {
    this.clearCircles();
    if (this.map) {
      this.map.destroy();
      this.map = null;
    }
    this.AMap = null;
  }
}
</script>

<style scoped>
#map-container {
  height: 100%; /* 继承父容器高度 */
  width: 100%;
  margin: 0;
  padding: 0;
  position: relative;
}
/* InfoWindow 样式 (不变) */
.amap-info-content { /* ... */ }
.amap-info-close { /* ... */ }
</style>
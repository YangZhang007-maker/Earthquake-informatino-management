
<template>
  <div class="dashboard-container">
    <div class="query-section card-box">
      <el-input v-model="filters.location" size="small" placeholder="请输入地震位置" style="width: 200px;" suffix-icon="el-icon-search" @keyup.enter.native="fetchData"></el-input>
      <el-select size="small" v-model="filters.magnitude" filterable clearable placeholder="请选择震级" style="margin-left: 10px;">
        <el-option
            v-for="item in magnitudes"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-date-picker
          size="small"
          v-model="filters.dateRange"
          value-format="yyyy-MM-dd"
          type="daterange"
          align="right"
          unlink-panels
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :picker-options="pickerOptions"
          style="margin-left: 10px; width: 250px;">
      </el-date-picker>
      <el-button size="small" type="primary" style="margin-left: 10px;" @click="fetchData" icon="el-icon-search">查询</el-button>
      <el-button size="small" type="info" @click="resetFilters" icon="el-icon-refresh">重置</el-button>
    </div>

    <div class="stats-section">
      <div class="chart-area left-charts">
        <div class="chart-container card-box">
          <h3>震级分布</h3>
          <div ref="magnitudePieChart" class="chart"></div>
        </div>
        <div class="chart-container card-box">
          <h3>月度地震次数</h3>
          <div ref="monthlyLineChart" class="chart"></div>
        </div>
      </div>

      <div class="overview-area right-overview card-box">
        <h3>数据总览</h3>
        <div class="total-count">
          <div class="count-title">当前查询总地震数</div>
          <div class="count-number">{{ totalEarthquakes }}</div>
        </div>

        <div class="recent-earthquakes">
          <h4>最近地震信息 </h4>
          <div class="scroll-list-wrap">
            <vue-seamless-scroll :data="recentEarthquakes" :class-option="scrollOptions" class="seamless-scroll">
              <ul class="item-list">
                <li v-for="eq in recentEarthquakes" :key="eq.id">
                  <span class="time">{{ formatDisplayTime(eq.time) }}</span>
                  <span class="location" :title="eq.location">{{ eq.location }}</span>
                  <span class="magnitude">M: {{ eq.magnitude }}</span>
                </li>
              </ul>
            </vue-seamless-scroll>
            <div v-if="!recentEarthquakes || recentEarthquakes.length === 0" class="no-data-msg">
              暂无近期地震数据
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-loading
        :visible.sync="loading"
        text="数据加载中..."
        spinner="el-icon-loading"
        background="rgba(0, 0, 0, 0.7)">
    </el-loading>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import axios from 'axios';
import vueSeamlessScroll from 'vue-seamless-scroll'; // 1. Import vue-seamless-scroll

export default {
  name: 'EarthquakeDashboard',
  components: { // 2. Register component
    vueSeamlessScroll,
  },
  data() {
    return {
      loading: false,
      filters: {
        location: '',
        magnitude: '',
        dateRange: [],
      },
      // Note: Changed labels back to just "X级" as per your code
      magnitudes: [
        { value: '1', label: '1级' }, { value: '2', label: '2级' },
        { value: '3', label: '3级' }, { value: '4', label: '4级' },
        { value: '5', label: '5级' }, { value: '6', label: '6级' },
        { value: '7', label: '7级' },
      ],
      pickerOptions: { /* ... shortcuts ... */
        shortcuts: [{
          text: '最近一周', onClick(picker) { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); picker.$emit('pick', [start, end]); }
        }, {
          text: '最近一个月', onClick(picker) { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); picker.$emit('pick', [start, end]); }
        }, {
          text: '最近三个月', onClick(picker) { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 90); picker.$emit('pick', [start, end]); }
        }]
      },
      earthquakeData: [],
      totalEarthquakes: 0,
      // latestEarthquake: null, // Removed as scrolling list replaces it
      magnitudePieChartInstance: null,
      monthlyLineChartInstance: null,

      // 3. Add data properties for scrolling list
      recentEarthquakes: [],
      scrollOptions: {
        step: 0.5,
        limitMoveNum: 5,
        hoverStop: true,
        direction: 1,
        singleHeight: 0,
        waitTime: 1000,
      },
    };
  },
  mounted() {
    this.fetchData();
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    if (this.magnitudePieChartInstance) this.magnitudePieChartInstance.dispose();
    if (this.monthlyLineChartInstance) this.monthlyLineChartInstance.dispose();
    window.removeEventListener('resize', this.handleResize);
  },
  methods: {
    fetchData() {
      this.loading = true;
      // Using your existing endpoint and params structure
      axios.post(this.$httpUrl + '/eq-data/listPage', {
        pageNum: 1,
        pageSize: 3000, // Still fetching large page size
        param:{
          location: this.filters.location,
          magnitude: this.filters.magnitude, // Assumes backend handles '5' as >=5 and <6 based on previous discussion
          startTime: this.filters.dateRange && this.filters.dateRange.length > 0 ? this.filters.dateRange[0] : '',
          endTime: this.filters.dateRange && this.filters.dateRange.length > 1 ? this.filters.dateRange[1] : '',
        }
      })
          .then(res => {
            if (res.data && res.data.code === 200) {
              this.earthquakeData = res.data.data || [];
              // Use total from response if available and accurate, otherwise use length
              this.totalEarthquakes = res.data.total !== undefined ? res.data.total : this.earthquakeData.length;
              this.processDataForCharts();
              // this.findLatestEarthquake(); // Removed call
              this.updateRecentEarthquakes(); // 4. Update scrolling list data
            } else {
              this.$message.error('获取地震数据失败！' + (res.data.msg || ''));
              this.earthquakeData = [];
              this.totalEarthquakes = 0;
              this.recentEarthquakes = []; // Clear list on error
              this.clearCharts();
            }
          })
          .catch(error => {
            this.$message.error('请求错误：' + error.message);
            this.earthquakeData = [];
            this.totalEarthquakes = 0;
            this.recentEarthquakes = []; // Clear list on error
            this.clearCharts();
          })
          .finally(() => {
            this.loading = false;
          });
    },

    // 5. Add method to update recent earthquakes list
    updateRecentEarthquakes() {
      if (!this.earthquakeData || this.earthquakeData.length === 0) {
        this.recentEarthquakes = [];
        return;
      }
      const sortedData = [...this.earthquakeData].sort((a, b) => {
        try {
          // Sort descending (newest first)
          return new Date(b.time) - new Date(a.time);
        } catch (e) { return 0; }
      });
      this.recentEarthquakes = sortedData.slice(0, 20); // Take top 20
    },

    // 6. Add helper method to format time (optional)
    formatDisplayTime(timeStr) {
      try {
        const date = new Date(timeStr);
        if (isNaN(date)) return timeStr;
        const year = date.getFullYear();
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const day = date.getDate().toString().padStart(2, '0');
        const hours = date.getHours().toString().padStart(2, '0');
        const minutes = date.getMinutes().toString().padStart(2, '0');
        return `${year}-${month}-${day} ${hours}:${minutes}`;
      } catch(e) { return timeStr; }
    },

    // processDataForCharts (Using your existing logic)
    processDataForCharts() {
      if (!this.earthquakeData || this.earthquakeData.length === 0) {
        this.clearCharts();
        return;
      }
      // 1. Pie Chart Data (Grouping by integer part)
      const magnitudeCounts = {};
      this.earthquakeData.forEach(eq => {
        let magKey = '未知震级';
        try{
          const magNum = parseFloat(eq.magnitude);
          if(!isNaN(magNum)){
            // Labeling as "X.0-X.9级" for clarity
            magKey = `${Math.floor(magNum)}.0-${Math.floor(magNum)+0.9}级`;
          }
        }catch(e){ console.error("Error parsing magnitude:", eq.magnitude); }
        magnitudeCounts[magKey] = (magnitudeCounts[magKey] || 0) + 1;
      });
      const pieData = Object.keys(magnitudeCounts).map(key => ({
        name: key,
        value: magnitudeCounts[key],
      })).sort((a,b)=> a.name.localeCompare(b.name)); // Sort legend/tooltip items

      this.initMagnitudePieChart(pieData);

      // 2. Line Chart Data
      const monthlyCounts = {};
      this.earthquakeData.forEach(eq => {
        try {
          const date = new Date(eq.time);
          if (!isNaN(date)) {
            const yearMonth = `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}`;
            monthlyCounts[yearMonth] = (monthlyCounts[yearMonth] || 0) + 1;
          }
        } catch(e) { console.error("Error parsing date:", eq.time, e); }
      });
      const sortedMonths = Object.keys(monthlyCounts).sort();
      const lineLabels = sortedMonths;
      const lineData = sortedMonths.map(month => monthlyCounts[month]);
      this.initMonthlyLineChart(lineLabels, lineData);
    },

    // initMagnitudePieChart (Using your existing options)
    initMagnitudePieChart(data) {
      const chartDom = this.$refs.magnitudePieChart;
      if (!chartDom) return;
      this.magnitudePieChartInstance = echarts.init(chartDom, 'dark');
      const option = {
        tooltip: { trigger: 'item', formatter: '{a} <br/>{b} : {c} ({d}%)' },
        // Adjusted legend slightly for potentially more items due to clearer labels
        legend: { type: 'scroll', orient: 'vertical', left: 10, top: 'center', textStyle: { color: '#ccc' }, pageTextStyle: { color: '#ccc' } },
        series: [ {
          name: '震级分布', type: 'pie', radius: ['40%', '70%'], center: ['65%', '50%'], // Adjusted center for legend
          avoidLabelOverlap: true, itemStyle: { borderRadius: 5, borderColor: '#1a2433', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: { label: { show: true, fontSize: '18', fontWeight: 'bold', color: '#fff' } }, // Emphasis label
          labelLine: { show: false }, data: data
        } ]
      };
      this.magnitudePieChartInstance.setOption(option, true); // Use true to clear previous options if any
    },

    // initMonthlyLineChart (Using your existing options)
    initMonthlyLineChart(labels, data) {
      const chartDom = this.$refs.monthlyLineChart;
      if (!chartDom) return;
      this.monthlyLineChartInstance = echarts.init(chartDom, 'dark');
      const option = {
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', boundaryGap: false, data: labels, axisLine: { lineStyle: { color: '#ccc' } }, axisLabel: { color: '#ccc' } },
        yAxis: { type: 'value', axisLine: { lineStyle: { color: '#ccc' } }, splitLine: { lineStyle: { color: '#333' } }, axisLabel: { color: '#ccc' } },
        series: [ {
          name: '地震次数', type: 'line', smooth: true, data: data, itemStyle: { color: '#409EFF' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.5)' }, { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }]) }
        } ]
      };
      this.monthlyLineChartInstance.setOption(option, true);
    },

    // clearCharts (Removed latestEarthquake part)
    clearCharts() {
      if (this.magnitudePieChartInstance) {
        this.magnitudePieChartInstance.setOption({ legend:{data:[]}, series: [] });
      }
      if (this.monthlyLineChartInstance) {
        this.monthlyLineChartInstance.setOption({ xAxis: { data: [] }, series: [] });
      }
      // this.latestEarthquake = null; // Removed
    },

    // findLatestEarthquake() Method Removed
    // findLatestEarthquake() { ... },

    resetFilters() {
      this.filters.location = '';
      this.filters.magnitude = '';
      this.filters.dateRange = [];
      this.fetchData();
    },

    handleResize() {
      if (this.magnitudePieChartInstance) this.magnitudePieChartInstance.resize();
      if (this.monthlyLineChartInstance) this.monthlyLineChartInstance.resize();
    }
  }
}
</script>

<style scoped>
/* Existing styles (No changes) */
.dashboard-container { padding: 20px; background-color: #0f1421; color: #ccc; min-height: 100vh; display: flex; flex-direction: column; }
.card-box { background-color: #1a2433; border-radius: 8px; padding: 15px; margin-bottom: 20px; box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3); border: 1px solid #2a3a50; }
.query-section { display: flex; align-items: center; flex-wrap: wrap; }
.query-section .el-input input, .query-section .el-select .el-input__inner, .query-section .el-date-editor .el-range-input { background-color: #2a3a50; border-color: #4a5a70; color: #ccc; }
.query-section .el-date-editor .el-range-separator { color: #ccc; }
.query-section .el-button--primary { background-color: #409EFF; border-color: #409EFF; }
.query-section .el-button--info { background-color: #5a6a80; border-color: #5a6a80; color: #fff; }
.stats-section { display: flex; flex: 1; gap: 20px; min-height: 0; }
.left-charts { flex: 3; display: flex; flex-direction: column; gap: 20px; }
.right-overview { flex: 1; display: flex; flex-direction: column; }
.chart-container { flex: 1; display: flex; flex-direction: column; min-height: 300px; }
.chart-container h3 { margin-bottom: 15px; color: #409EFF; border-bottom: 1px solid #2a3a50; padding-bottom: 10px; }
.chart { width: 100%; height: 100%; flex-grow: 1; }
.overview-area h3 { margin-bottom: 20px; color: #409EFF; border-bottom: 1px solid #2a3a50; padding-bottom: 10px; }
.total-count { text-align: center; margin-bottom: 20px; /* Adjusted margin slightly */ }
.count-title { font-size: 16px; color: #aaa; margin-bottom: 10px; }
.count-number { font-size: 48px; font-weight: bold; color: #67C23A; line-height: 1; }
/* Removed .latest-info styles */

/* START: Added styles for scrolling list */
.recent-earthquakes {
  /* margin-top: 15px; */ /* No margin needed if it directly follows total-count */
  border-top: 1px solid #2a3a50;
  padding-top: 15px;
  flex-grow: 1; /* Occupy remaining space */
  display: flex;
  flex-direction: column;
  min-height: 0; /* Important for flex-grow in flex column */
}

.recent-earthquakes h4 {
  color: #E6A23C;
  margin-bottom: 10px;
  text-align: center;
  font-size: 15px; /* Slightly smaller title */
}

.scroll-list-wrap {
  height: 250px; /* Adjust height as needed */
  overflow: hidden;
  flex-grow: 1; /* Fill available space */
  position: relative;
}

.seamless-scroll {
  height: 100%;
  width: 100%;
  overflow: hidden;
}

.item-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.item-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 5px;
  border-bottom: 1px dashed #2a3a50;
  font-size: 13px;
  color: #bbb;
  cursor: default;
}
.item-list li:hover {
  background-color: rgba(255, 255, 255, 0.05);
}

.item-list .time {
  flex-basis: 110px;
  white-space: nowrap;
  color: #999; /* Slightly dimmer time */
}

.item-list .location {
  flex-grow: 1;
  margin: 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-list .magnitude {
  flex-basis: 60px;
  text-align: right;
  font-weight: bold;
  color: #F56C6C;
}
.no-data-msg {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #666;
  font-size: 14px;
}
/* END: Added styles for scrolling list */

/* Loading styles (No changes) */
::v-deep .el-loading-spinner .el-loading-text { color: #ccc; }
::v-deep .el-loading-spinner .path { stroke: #ccc; }
</style>
<template>
  <div>
    <div style="margin-bottom: 5px;" >
      <el-input v-model="location" size="small" placeholder="请输入地震位置：" style="width:200px; " suffix-icon="el-icon-search"
                @keyup.enter.native="loadPost"></el-input>
      <el-select size="small" v-model="magnitude" filterable placeholder="请选择震级：" style="margin-left: 5px">
        <el-option
            v-for="item in magnitudes"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>

      <el-button size="small" type="primary" style="margin-left: 5px;" @click="loadPost">查询</el-button>
      <el-button size="small" type="success" @click="resetParam">重置</el-button>
      <el-button size="small" type="primary"  @click="add">新增</el-button>
      <div size="small" class="block" style="margin-top: 5px" >
        <span class="demonstration"></span>
        <el-date-picker
            v-model="value2" value-format="yyyy-MM-dd"
            type="daterange"
            align="right"
            unlink-panels
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :picker-options="pickerOptions">
        </el-date-picker>
      </div>

    </div>
    <el-table :data="tableData"
              :header-cell-style="{background:'#f3f6fd', color:'#555'}"
              border
    >
      <el-table-column prop="id" label="ID" width="140">
      </el-table-column>
      <el-table-column prop="location" label="震中位置" width="140">
      </el-table-column>
      <el-table-column prop="longitude" label="经度" width="120">
      </el-table-column>
      <el-table-column prop="latitude" label="纬度" width="100">
      </el-table-column>
      <el-table-column prop="magnitude" label="震级" width="100">
      </el-table-column>
      <el-table-column prop="depth" label="地震深度" width="100">
      </el-table-column>
      <el-table-column prop="eventType" label="事件类型" width="100">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.eventType === '天然地震' ? 'primary' : 'success'"
              disable-transitions>{{scope.row.eventType === '天然地震' ?'天然地震':'塌陷'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="time" label="发震时间" width="120">
      </el-table-column>
      <el-table-column prop="operate" label="操作" width="150">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="update(scope.row)">编辑</el-button>

          <el-popconfirm
              title="这是一段内容确定删除吗？"
              @confirm="del(scope.row.id)"
          >
            <el-button slot="reference" style="margin-left: 5px;" size="small" type="danger" >删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[2, 5, 10, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
    </el-pagination>


    <el-dialog
        title="提示"
        :visible.sync="centerDialogVisible"
        width="30%"
        center>
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="震中位置" style="width: 80%">
          <el-input v-model="form.location"></el-input>
        </el-form-item>
        <el-form-item label="经度" style="width: 80%">
          <el-input v-model="form.longitude"></el-input>
        </el-form-item>
        <el-form-item label="纬度" style="width: 80%">
          <el-input v-model="form.latitude"></el-input>
        </el-form-item>
        <el-form-item label="震级" style="width: 80%">
          <el-input v-model="form.magnitude"></el-input>
        </el-form-item>
        <el-form-item label="地震深度" style="width: 80%">
          <el-input v-model="form.depth"></el-input>
        </el-form-item>
        <el-form-item label="事件类型">
          <el-radio-group v-model="form.eventType">
            <el-radio label="天然地震">天然地震</el-radio>
            <el-radio label="塌陷">塌陷</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="发震时间" style="width: 80%">
          <el-input v-model="form.time"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save ">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>


<!-- eslint-disable vue/multi-word-component-names -->
<script>
export default {
  name: "EqList",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total :0,
      location:'',
      magnitude:'',
      magnitudes:[{
        value: '1',
        label: '1'
      }, {
        value: '2',
        label: '2'
      },{
        value: '3',
        label: '3'
      },{
        value: '4',
        label: '4'
      },{
        value: '5',
        label: '5'
      },{
        value: '6',
        label: '6'
      },{
        value: '7',
        label: '7'
      },],
      centerDialogVisible:false,
      form:{
        id:'',
        location:'',
        longitude:'',
        latitude:'',
        magnitude:'',
        depth:'',
        time:'',
        eventType:'',
      },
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
      value1: '',
      value2: ''
    }
  },

  methods:{
    resetForm(){
      this.$refs.form.resetFields();
      this.form = {
        id:'',
        location:'',
        longitude:'',
        latitude:'',
        magnitude:'',
        depth:'',
        time:'',
        eventType:'',
      };
    },
    // loadGet(){ //所有查询数据
    //   this.$axios.get(this.$httpUrl + '/user/list').then(res=>res.data).then(res=>{
    //     console.log(res)
    //     if(res.code == 200){
    //       this.tableData = res.data
    //     }else{
    //       alert("获取数据失败！")
    //     }
    //   })
    // },
    loadPost(){  //分页查询
      let startTime = '';
      let endTime = '';
      if (this.value2 && this.value2.length === 2) {
        startTime = this.value2[0]; // 格式化开始日期
        endTime = this.value2[1];   // 格式化结束日期
      }
      this.$axios.post(this.$httpUrl + '/eq-data/listPage',{
        pageSize:this.pageSize,
        pageNum:this.pageNum,
        param:{
          location:this.location,
          magnitude:this.magnitude,
          startTime:startTime,
          endTime:endTime,
        }
      }).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.tableData = res.data
          this.total = res.total
        }else{
          alert("获取数据失败！")
        }
      })
    },

    handleSizeChange(val) {
      console.log(`每页 ${val} 条`);
      this.pageSize = val;
      this.loadPost();
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`);
      this.pageNum = val;
      this.loadPost();
    },
    resetParam(){
      this.location=''
      this.magnitude=''
      this.value2 = ''
      this.loadPost()
    },
    add(){ //新增、打开表单
      this.centerDialogVisible = true
      this.$nextTick(()=>{
        this.resetForm();
      })
    },
    doAdd(){  //添加信息
      this.$axios.post(this.$httpUrl + '/eq-data/add',this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '新增成功',
            type: 'success'
          });
          this.centerDialogVisible=false;
          this.loadPost()
        }else{
          this.$message({
            message: '新增失败',
            type: 'error'
          });
          this.centerDialogVisible=false;
        }
      })
    },
    save(){//保存新增数据到后端
      if(this.form.id){
        this.doUpdate()
      }else{
        this.doAdd()
      }

    },
    doUpdate(){  //更新表单信息
      this.$axios.post(this.$httpUrl + '/eq-data/update',this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '修改成功',
            type: 'success'
          });
          this.centerDialogVisible=false;
          this.loadPost()
        }else{
          this.$message({
            message: '修改失败',
            type: 'error'
          });
          this.centerDialogVisible=false;
        }
      })
    },
    update(row){  //打开编辑按钮，出现form表单
      this.centerDialogVisible=true;
      this.$nextTick(()=>{
        this.form.id = row.id;
        this.form.location = row.location;
        this.form.longitude = row.longitude;
        this.form.latitude = row.latitude;
        this.form.magnitude = row.magnitude;
        this.form.time = row.time;
        this.form.depth = row.depth+'';
        this.form.eventType = row.eventType+'';
      })
    },
    del(id){
      this.$axios.get(this.$httpUrl + '/eq-data/delete?id='+id,this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '删除成功',
            type: 'success'
          });
          this.loadPost()
        }else{
          this.$message({
            message: '删除失败',
            type: 'error'
          });
        }
      })
    }
  },
  beforeMount() {
    //this.loadGet();
    this.loadPost();
  }
}
</script>

<style scoped>

</style>
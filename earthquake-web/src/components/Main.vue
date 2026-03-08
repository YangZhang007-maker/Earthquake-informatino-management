<template>
  <div>
    <div style="margin-bottom: 5px;" >
      <el-input v-model="name" size="small" placeholder="请输入名字：" style="width:200px; " suffix-icon="el-icon-search"
      @keyup.enter.native="loadPost1"></el-input>
      <el-select size="small" v-model="sex" filterable placeholder="请选择性别：" style="margin-left: 5px">
        <el-option
            v-for="item in sexes"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-button size="small" type="primary" style="margin-left: 5px;" @click="loadPost1">查询</el-button>
      <el-button size="small" type="success" @click="resetParam">重置</el-button>
      <el-button size="small" type="primary"  @click="add">新增</el-button>

    </div>
    <el-table :data="tableData"
              :header-cell-style="{background:'#f3f6fd', color:'#555'}"
               border
      >
      <el-table-column prop="id" label="ID" width="140">
      </el-table-column>
      <el-table-column prop="no" label="账号" width="140">
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="120">
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="100">
      </el-table-column>
      <el-table-column prop="sex" label="性别" width="100">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.sex === 1 ? 'primary' : 'success'"
              disable-transitions>{{scope.row.sex === 1 ?'男':'女'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="roleId" label="用户类型" width="140">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.roleId === 0 ? 'danger' : (scope.row.roleId === 1 ? 'primary' : 'success')"
              disable-transitions>{{scope.row.roleId === 0 ?'超级管理员':(scope.row.roleId === 1 ?'管理员':'普通用户')}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="电话" width="140">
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
        <el-form-item label="账号" style="width: 80%">
          <el-input v-model="form.no"></el-input>
        </el-form-item>
        <el-form-item label="密码" style="width: 80%">
          <el-input v-model="form.password"></el-input>
        </el-form-item>
        <el-form-item label="姓名" style="width: 80%">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="年龄" style="width: 80%">
          <el-input v-model="form.age"></el-input>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio label="1">男</el-radio>
            <el-radio label="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话" style="width: 80%">
          <el-input v-model="form.phone"></el-input>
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
  name: "Main",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total :0,
      name:'',
      sex:'',
      sexes:[{
        value: '1',
        label: '男'
      }, {
        value: '0',
        label: '女'
      }],
      centerDialogVisible:false,
      form:{
        id:'',
        name:'',
        no:'',
        password:'',
        phone:'',
        age:'',
        sex:'0',
        roleId:'2'
      }
    }
  },
  methods:{
    resetForm(){
      this.$refs.form.resetFields();
      this.form = {
        id: '',
        name: '',
        no: '',
        password: '',
        phone: '',
        age: '',
        sex: '0',
        roleId: '2'
      };
    },
    loadGet(){ //所有查询数据
      this.$axios.get(this.$httpUrl + '/user/list').then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.tableData = res.data
        }else{
          alert("获取数据失败！")
        }
      })
    },
    loadPost1(){  //分页查询
      this.$axios.post(this.$httpUrl + '/user/listPage1',{
        pageSize:this.pageSize,
        pageNum:this.pageNum,
        param:{
          name:this.name,
          sex:this.sex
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
    loadPost(){
      this.$axios.post(this.$httpUrl + '/user/listP').then(res=>res.data).then(res=>{
        console.log(res)
      })
    },
    handleSizeChange(val) {
      console.log(`每页 ${val} 条`);
      this.pageSize = val;
      this.loadPost1();
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`);
      this.pageNum = val;
      this.loadPost1();
    },
    resetParam(){
      this.name=''
      this.sex=''
      this.loadPost1()
    },
    add(){ //新增、打开表单
      this.centerDialogVisible = true
      this.$nextTick(()=>{
        this.resetForm();
      })
    },
    doAdd(){  //添加信息
      this.$axios.post(this.$httpUrl + '/user/add',this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '新增成功',
            type: 'success'
          });
          this.centerDialogVisible=false;
          this.loadPost1()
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
      this.$axios.post(this.$httpUrl + '/user/update',this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '修改成功',
            type: 'success'
          });
          this.centerDialogVisible=false;
          this.loadPost1()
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
        this.form.name = row.name;
        this.form.no = row.no;
        this.form.password = '';
        this.form.phone = row.phone;
        this.form.age = row.age+'';
        this.form.sex = row.sex+'';
        this.form.roleId = row.roleId;
      })
    },
    del(id){
      this.$axios.get(this.$httpUrl + '/user/delete?id='+id,this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code == 200){
          this.$message({
            message: '删除成功',
            type: 'success'
          });
          this.loadPost1()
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
    this.loadPost1();
  }
}
</script>

<style scoped>

</style>
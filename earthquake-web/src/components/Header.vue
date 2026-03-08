<template>
  <div style="display:flex; align-items: center; margin-left: -1px; border:0px">
    <div>
      <i class="el-icon-s-fold" style="font-size: 20px; vertical-align: middle" ></i>
    </div>

    <div style="flex:1; font-size: 25px">
      欢迎来到地震信息管理系统
    </div>

    <div style="flex:1; font-size: 20px">
      <i class="el-icon-user-solid" ></i>
      <span></span>
      <el-dropdown>
        <i class="el-icon-arrow-down" style="margin-left: 15px"></i>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item @click.native="toUser">个人中心</el-dropdown-item>
          <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>



  </div>
</template>

<!-- eslint-disable vue/multi-word-component-names -->
<script>
export default {
  name: "Header",
  methods:{
    toUser(){
      console.log('to_user')
    },
    logout(){
      console.log("logout")
    }
  }
}
</script>

<style scoped>

</style>
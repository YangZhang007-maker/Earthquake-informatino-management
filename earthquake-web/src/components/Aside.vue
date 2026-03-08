<template>
  <el-menu router :default-openeds="['1','2' ]" default-active="$route.path" style="height: 100%"
           background-color="#545c64"
           text-color="#fff"
           active-text-color="#ffd04b" >
    <el-menu-item>
      <span slot="title">地震信息管理系统</span>
    </el-menu-item>
    <el-menu-item index="/ListPage/Home">
      <i class="el-icon-s-help"></i>
      <span slot="title">仪表盘</span>
    </el-menu-item>

    <el-submenu index="1">
      <template slot="title"><i class="el-icon-user"></i>用户信息</template>
      <el-menu-item index="/ListPage/userList">用户信息查询</el-menu-item>
    </el-submenu>

    <el-submenu index="2">
      <template slot="title"><i class="el-icon-place"></i>地震信息</template>
      <el-menu-item index="/ListPage/eqList">历史地震查询</el-menu-item>
      <el-menu-item index="/ListPage/map">地图显示</el-menu-item>
    </el-submenu>

    <el-menu-item index="/ListPage/analyse">
      <i class="el-icon-service"></i>
      <span slot="title">AI智能问答</span>
    </el-menu-item>
<!--    <el-submenu index="3">-->
<!--      <template slot="title"><i class="el-icon-setting"></i>AI智能问答</template>-->
<!--      <el-menu-item index="3-1">选项1</el-menu-item>-->
<!--      <el-menu-item index="3-2">选项2</el-menu-item>-->
<!--    </el-submenu>-->
  </el-menu>
</template>

<!-- eslint-disable vue/multi-word-component-names -->
<script>
export default {
  name: "Aside"
}
</script>

<style scoped>

</style>


<!--<template>-->
<!--  <el-menu :default-openeds="['1', '3']">-->
<!--    <el-submenu index="1">-->
<!--      <template slot="title"><i class="el-icon-message"></i>导航一</template>-->
<!--      <el-menu-item-group>-->
<!--        <template slot="title">分组一</template>-->
<!--        <el-menu-item index="1-1">选项1</el-menu-item>-->
<!--        <el-menu-item index="1-2">选项2</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-menu-item-group title="分组2">-->
<!--        <el-menu-item index="1-3">选项3</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-submenu index="1-4">-->
<!--        <template slot="title">选项4</template>-->
<!--        <el-menu-item index="1-4-1">选项4-1</el-menu-item>-->
<!--      </el-submenu>-->
<!--    </el-submenu>-->
<!--    <el-submenu index="2">-->
<!--      <template slot="title"><i class="el-icon-menu"></i>导航二</template>-->
<!--      <el-menu-item-group>-->
<!--        <template slot="title">分组一</template>-->
<!--        <el-menu-item index="2-1">选项1</el-menu-item>-->
<!--        <el-menu-item index="2-2">选项2</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-menu-item-group title="分组2">-->
<!--        <el-menu-item index="2-3">选项3</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-submenu index="2-4">-->
<!--        <template slot="title">选项4</template>-->
<!--        <el-menu-item index="2-4-1">选项4-1</el-menu-item>-->
<!--      </el-submenu>-->
<!--    </el-submenu>-->
<!--    <el-submenu index="3">-->
<!--      <template slot="title"><i class="el-icon-setting"></i>导航三</template>-->
<!--      <el-menu-item-group>-->
<!--        <template slot="title">分组一</template>-->
<!--        <el-menu-item index="3-1">选项1</el-menu-item>-->
<!--        <el-menu-item index="3-2">选项2</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-menu-item-group title="分组2">-->
<!--        <el-menu-item index="3-3">选项3</el-menu-item>-->
<!--      </el-menu-item-group>-->
<!--      <el-submenu index="3-4">-->
<!--        <template slot="title">选项4</template>-->
<!--        <el-menu-item index="3-4-1">选项4-1</el-menu-item>-->
<!--      </el-submenu>-->
<!--    </el-submenu>-->
<!--  </el-menu>-->
<!--</template>-->

<!--&lt;!&ndash; eslint-disable vue/multi-word-component-names &ndash;&gt;-->
<!--<script>-->
<!--export default {-->
<!--  name: "Aside"-->
<!--}-->
<!--</script>-->

<!--<style scoped>-->

<!--</style>-->
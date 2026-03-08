import VueRouter from 'vue-router';

const routes=[
    {
        path:'/',
        name:'login',
        component:()=>import('../views/login/Login')
    },
    {
        path:'/ListPage',
        name:'listPage',
        component:()=>import('../components/ListPage'),
        children:[
            {
                path:'eqList',
                name:'eqList',
                component:()=>import('../views/eq_data/EqList')
            },{
                path:'userList',
                name:'userList',
                component:()=>import('../components/Main')
            },
            {
                path:'Home',
                name:'Home',
                component:()=>import('../views/dashboard/EarthquakeDashboard')
            },
            {
                path:'map',
                name:'map',
                component:()=>import('../views/map/Index')
            },
            {
                path:'analyse',
                name:'DeepSeek',
                component:()=>import('../views/analyse/DeepSeekDialog')
            },
        ]
    },
    // {
    //     path:'/eqList',
    //     name:'eqList',
    //     component:()=>import('../views/eq_data/EqList')
    // },

]

const router = new VueRouter({
    mode:'history',
    routes
})

export default router;
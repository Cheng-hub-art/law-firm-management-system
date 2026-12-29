import { defineStore } from 'pinia'
import { getMenuListApi } from '@/api/menu/index.ts'
import { type RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/Index.vue'
import Center from "@/layout/center/center.vue";
//获取views下面的所有.vue文件
const modules = import.meta.glob('../../views/**/*.vue')
//定义一个store
export const menuStore = defineStore('menuStore', {
  state: () => {
    return {
      collapse: false,
      //菜单数据
      menuList: [
              {
                path: "/dashboard",
                component: "/dashboard/Index",
                name: "dashboard",
                meta: {
                  title: "首页",
                  icon: "House",
                  roles: ["sys:dashboard"],
                }
              },
              // {
              //   path: "/system",
              //   component: "Layout",
              //   name: "system",
              //   meta: {
              //     title: "系统管理",
              //     icon: "Setting",
              //     roles: [
              //       "sys:manage"
              //     ]
              //   },
              //   children: [{
              //     path: "/userList",
              //     component: "@/views/system/User/UserList.vue",
              //     name: "userList",
              //     meta: {
              //       title: "用户管理",
              //       icon: "UserFilled",
              //       roles: [
              //         "sys:user"
              //       ]
              //     }
              //   },
              //     {
              //       path: "/roleList",
              //       component: "@/views/system/Role/RoleList.vue",
              //       name: "roleList",
              //       meta: {
              //         title: "角色管理",
              //         icon: "Wallet",
              //         roles: [
              //           "sys:role"
              //         ]
              //       }
              //     },
              //     {
              //       path: "/menuList",
              //       component: "@/views/system/Menu/MenuList.vue",
              //       name: "menuList",
              //       meta: {
              //         title: "权限管理",
              //         icon: "Menu",
              //         roles: [
              //           "sys:menu"
              //         ]
              //       }
              //     }
              //   ]
              // },
              // {
              //   path: "/goods",
              //   component: "Layout",
              //   name: "goods",
              //   meta: {
              //     title: "商品管理",
              //     icon: "Tickets",
              //     roles: [
              //       "sys:goods"
              //     ]
              //   },
              //   children: [{
              //     path: "/goodCategory",
              //     component: "@/views/goods/goodsCategory/goodsCategoryList",
              //     name: "goodCategory",
              //     meta: {
              //       title: "分类管理",
              //       icon: "ShoppingBag",
              //       roles: [
              //         "sys:goodsCategory"
              //       ]
              //     }
              //   },
              //     {
              //       path: "/goodsBrand",
              //       component: "@/views/goods/goodsBrand/goodsBrandList",
              //       name: "goodsBrand",
              //       meta: {
              //         title: "品牌管理",
              //         icon: "Management",
              //         roles: [
              //           "sys:goodsBrand"
              //         ]
              //       }
              //     }
              //   ]
              // }
      ]
    }
  },
  getters: {
    getCollapse(state) {
      return state.collapse
    },
    getMenu(state){
      return state.menuList;
    }
  },
  actions: {
    setCollapse(collapse: boolean) {
      this.collapse = collapse;
    },
    //获取菜单数据
    getMenuList(router:any,userId:string){
      return new Promise((resolve,reject)=>{
        //调用api里面的menu中的getMenuListApi方法
        getMenuListApi(userId).then((res)=>{
          let accessRoute;
          if(res && res.code == 200){
            console.log("响应回来："+res.data)
            //生成路由
            accessRoute = generateRoute(res.data,router) as any
            this.menuList = this.menuList.concat(accessRoute)
            console.log("菜单："+this.menuList)
          }
          resolve(this.menuList)
        }).catch((error)=>{
          reject(error)
        })
      })
    }
  }
})
//动态生成路由
export function generateRoute(routes:RouteRecordRaw[],router:any){
  //路由数据
  const res:Array<RouteRecordRaw> = [];
  routes.forEach((route:any)=>{
    const tmp = {...route}
    const component = tmp.component;
    //生成路由的component
    if(route.component){
      if(component == 'Layout'){
        tmp.component = Layout;
      }else{
        tmp.component = modules[`../../${component}`]
      }
    }
    //有下级:
    if(tmp.children && tmp.children.length > 0){
      if(route.component != 'Layout'){
        tmp.children = Center;
      }
      //递归：生成下级
      tmp.children = generateRoute(tmp.children,router);
    }
    res.push(tmp)
    //加入路由
    router.addRoute(tmp)
  })
  return res;
}

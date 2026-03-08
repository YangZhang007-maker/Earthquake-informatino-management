package com.example.earthquake.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.earthquake.common.QueryPageParam;
import com.example.earthquake.common.Result;
import com.example.earthquake.entity.User;
import com.example.earthquake.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author GGBond
 * @since 2025-04-02
 */
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private IUserService userService;

    //查询
    @GetMapping("/list")
    public Result list(){
        return Result.suc(userService.list());
    }

    //查询（模糊查询）
    @PostMapping("/listP")
    public List<User> listP(@RequestBody User user){
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper();
        if(StringUtils.isNotBlank(user.getName())){
            lambdaQueryWrapper.like(User::getName,user.getName());
        }
        return userService.list(lambdaQueryWrapper);
    }
    //分页查询（模糊查询）
    @PostMapping("/listPage")
    public List<User> listPage(@RequestBody QueryPageParam query){
        System.out.println("pageNum == "+query.getPageNum());
        System.out.println("pageSize=="+query.getPageSize());

        HashMap param = query.getParam();
        System.out.println("name=="+param.get("name"));
        System.out.println("no=="+param.get("no"));

        Page<User> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        String name = (String)param.get("name");
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.like(User::getName, name);

        IPage result = userService.page(page,lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return result.getRecords();
    }

    @PostMapping("/listPage1") //分页查询（姓名查询）
    public Result listPage1(@RequestBody QueryPageParam query){
        System.out.println("pageNum == "+query.getPageNum());
        System.out.println("pageSize=="+query.getPageSize());

        HashMap param = query.getParam();
        System.out.println("name=="+(String)param.get("name"));
        System.out.println("no=="+(String)param.get("no"));


        Page<User> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        String name = (String)param.get("name");
        String sex = (String)param.get("sex");
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(name)&&!"null".equals(name)){
            lambdaQueryWrapper.like(User::getName, name);
        }
        if(StringUtils.isNotBlank(sex)){
            lambdaQueryWrapper.eq(User::getSex, sex);
        }

        IPage result = userService.page(page,lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return Result.suc(result.getRecords(), result.getTotal());
    }
    @PostMapping("/listPage2")  //分页无条件查询
    public Result listPage2(@RequestBody QueryPageParam query) {
        // 仅打印分页参数（调试用）
        System.out.println("pageNum == " + query.getPageNum());
        System.out.println("pageSize == " + query.getPageSize());

        // 直接创建分页对象
        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());  // 当前页
        page.setSize(query.getPageSize());    // 每页条数

        // 执行分页查询（无条件）
        IPage<User> result = userService.page(page);
        System.out.println("total == " + result.getTotal());

        // 返回分页数据（记录列表 + 总条数）
        return Result.suc(result.getRecords(), result.getTotal());
    }
    //新增
    @PostMapping ("/add")
    public Result add(@RequestBody User user){
        return userService.save(user)?Result.suc():Result.fail();
    }

    //修改
    @PostMapping ("/update")
    public Result update(@RequestBody User user){
        return userService.updateById(user)?Result.suc():Result.fail();
    }

    //新增或修改
    @PostMapping ("/addOrUpdate")
    public Boolean addOrUpdate(@RequestBody User user){
        return userService.saveOrUpdate(user);
    }

    //删除
    @GetMapping ("/delete")
    public Result delete(@RequestParam String id){
        return userService.removeById(id)?Result.suc():Result.fail();
    }
}




//package com.example.earthquake.controller;
//
//
//        import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//        import com.baomidou.mybatisplus.core.metadata.IPage;
//        import com.baomidou.mybatisplus.core.toolkit.StringUtils;
//        import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//        import com.example.earthquake.common.QueryPageParam;
//        import com.example.earthquake.common.Result;
//        import com.example.earthquake.entity.EqData;
//        import com.example.earthquake.entity.User;
//        import com.example.earthquake.service.IEqDataService;
//        import org.springframework.beans.factory.annotation.Autowired;
//        import org.springframework.web.bind.annotation.*;
//
//        import java.util.HashMap;
//
///**
// * <p>
// *  前端控制器
// * </p>
// *
// * @author GGBond
// * @since 2025-04-11
// */
//@RestController
//@RequestMapping("/eq-data")
//public class EqDataController {
//
//    @Autowired
//    private IEqDataService eqDataService;
//
//    @PostMapping("/listPage") //分页查询（姓名查询）
//    public Result listPage(@RequestBody QueryPageParam query){
//        System.out.println("pageNum == "+query.getPageNum());
//        System.out.println("pageSize=="+query.getPageSize());
//
//        HashMap param = query.getParam();
//        System.out.println("location=="+(String)param.get("location"));
//
//
//
//        Page<EqData> page = new Page();
//        page.setCurrent(query.getPageNum());
//        page.setSize(query.getPageSize());
//
//        String location = (String)param.get("location");
//        String magnitude = (String)param.get("magnitude");
//
//        //String sex = (String)param.get("sex");
//        LambdaQueryWrapper<EqData> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//        if(StringUtils.isNotBlank(location)&&!"null".equals(location)){
//            lambdaQueryWrapper.like(EqData::getLocation, location);
//        }
//        if(StringUtils.isNotBlank(magnitude)&&!"null".equals(magnitude)){
//            lambdaQueryWrapper.like(EqData::getMagnitude, magnitude);
//        }
////        if(StringUtils.isNotBlank(sex)){
////            lambdaQueryWrapper.eq(EqData::getSex, sex);
////        }
//
//        IPage result = eqDataService.page(page,lambdaQueryWrapper);
//        System.out.println("total=="+result.getTotal());
//
//        return Result.suc(result.getRecords(), result.getTotal());
//    }
//
//    //新增
//    @PostMapping ("/add")
//    public Result add(@RequestBody EqData eqData){
//        return eqDataService.save(eqData)?Result.suc():Result.fail();
//    }
//
//    //修改
//    @PostMapping ("/update")
//    public Result update(@RequestBody EqData eqData){
//        return eqDataService.updateById(eqData)?Result.suc():Result.fail();
//    }
//
//    //删除
//    @GetMapping ("/delete")
//    public Result delete(@RequestParam String id){
//        return eqDataService.removeById(id)?Result.suc():Result.fail();
//    }
//
//
//}

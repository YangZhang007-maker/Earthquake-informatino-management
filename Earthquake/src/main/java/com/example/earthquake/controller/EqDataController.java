

package com.example.earthquake.controller;


        import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
        import com.baomidou.mybatisplus.core.metadata.IPage;
        import com.baomidou.mybatisplus.core.toolkit.StringUtils;
        import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
        import com.example.earthquake.common.QueryPageParam;
        import com.example.earthquake.common.Result;
        import com.example.earthquake.entity.EqData;
        import com.example.earthquake.entity.User;
        import com.example.earthquake.service.IEqDataService;
        import org.springframework.beans.factory.annotation.Autowired;
        import org.springframework.web.bind.annotation.*;

        import java.math.BigDecimal;
        import java.util.HashMap;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author GGBond
 * @since 2025-04-11
 */
@RestController
@RequestMapping("/eq-data")
public class EqDataController {

    @Autowired
    private IEqDataService eqDataService;

    @PostMapping("/listPage") //分页查询（姓名查询）
    public Result listPage(@RequestBody QueryPageParam query){
        System.out.println("pageNum == "+query.getPageNum());
        System.out.println("pageSize=="+query.getPageSize());

        HashMap param = query.getParam();
        System.out.println("location=="+(String)param.get("location"));



        Page<EqData> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        String location = (String)param.get("location");
        String magnitude = (String)param.get("magnitude");
        String startTimeStr = (String) param.get("startTime");
        String endTimeStr = (String) param.get("endTime");

        //String sex = (String)param.get("sex");
        LambdaQueryWrapper<EqData> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(location)&&!"null".equals(location)){
            lambdaQueryWrapper.like(EqData::getLocation, location);
        }
//        if(StringUtils.isNotBlank(magnitude)&&!"null".equals(magnitude)){
//            lambdaQueryWrapper.like(EqData::getMagnitude, magnitude);
//        }
        if (StringUtils.isNotBlank(magnitude) && !"null".equals(magnitude)) {
            try {
                // 将前端传来的 '5' 转换为数字基准值
                int level = Integer.parseInt(magnitude);

                // 定义范围：>= level AND < (level + 1)
                // 例如，level=5 时，查询 >= 5 AND < 6，即 [5.0, 6.0)
                BigDecimal startMagnitude = new BigDecimal(level);
                BigDecimal endMagnitudeExclusive = new BigDecimal(level + 1);

                // 使用 ge (>= greater than or equal) 和 lt (< less than)
                lambdaQueryWrapper.ge(EqData::getMagnitude, startMagnitude);
                lambdaQueryWrapper.lt(EqData::getMagnitude, endMagnitudeExclusive);

            } catch (NumberFormatException e) {
                // 处理 magnitude 不是有效整数的情况，例如记录日志或抛出异常
                System.err.println("Invalid magnitude format received: " + magnitude);
                // 根据业务需要，可能需要清空查询条件或返回错误
            }
        }
        // 添加时间段查询条件
        if (StringUtils.isNotBlank(startTimeStr) && !"null".equals(startTimeStr) &&
                StringUtils.isNotBlank(endTimeStr) && !"null".equals(endTimeStr)) {
            try {
                // 假设前端传递的日期格式是 yyyy-MM-dd，您可能需要根据实际情况调整
                java.sql.Date startTime = java.sql.Date.valueOf(startTimeStr);
                java.sql.Date endTime = java.sql.Date.valueOf(endTimeStr);
                lambdaQueryWrapper.ge(EqData::getTime, startTime)
                        .le(EqData::getTime, endTime);
            } catch (IllegalArgumentException e) {
                System.err.println("日期格式转换失败: " + e.getMessage());
                // 可以返回错误信息或者忽略时间段查询条件
            }
        }
//        if(StringUtils.isNotBlank(sex)){
//            lambdaQueryWrapper.eq(EqData::getSex, sex);
//        }

        IPage result = eqDataService.page(page,lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return Result.suc(result.getRecords(), result.getTotal());
    }

    //新增
    @PostMapping ("/add")
    public Result add(@RequestBody EqData eqData){
        return eqDataService.save(eqData)?Result.suc():Result.fail();
    }

    //修改
    @PostMapping ("/update")
    public Result update(@RequestBody EqData eqData){
        return eqDataService.updateById(eqData)?Result.suc():Result.fail();
    }

    //删除
    @GetMapping ("/delete")
    public Result delete(@RequestParam String id){
        return eqDataService.removeById(id)?Result.suc():Result.fail();
    }


}

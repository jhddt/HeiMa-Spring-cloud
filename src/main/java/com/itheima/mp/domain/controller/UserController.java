package com.itheima.mp.domain.controller;

import cn.hutool.core.bean.BeanUtil;
import com.itheima.mp.domain.dto.UserFormDTO;
import com.itheima.mp.domain.po.User;
import com.itheima.mp.domain.query.UserQuery;
import com.itheima.mp.domain.service.IUserService;
import com.itheima.mp.domain.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "用户管理接口")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController{


    private final IUserService userService;

    @ApiOperation("新增用户接口")
    @PostMapping
    public void saveUser(@RequestBody UserFormDTO userFormDTO){
        //1.把DTO拷贝到TO
        User user = BeanUtil.copyProperties(userFormDTO, User.class);
        //2.新增
        userService.save(user);
    }
    @ApiOperation("删除用户接口")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable("id") Long id){
        userService.removeById(id);
    }
    @ApiOperation("根据id查询用户接口")
    @GetMapping("/{id}")
    public UserVO queryUserById(@ApiParam("用户id") @PathVariable("id") Long id){
        User user = userService.getById(id);
        //把PO数据拷贝到VO
        return BeanUtil.copyProperties(user, UserVO.class);

    }
    @ApiOperation("根据id批量查询接口")
    @GetMapping
    public List<UserVO> queryUserByIds(@ApiParam("用户id集合") @RequestParam("id") List<Long> ids){
        List<User> users = userService.listByIds(ids);
        //把PO数据拷贝到VO
        return BeanUtil.copyToList(users, UserVO.class);
    }

    @ApiOperation("根据id扣减余额接口")
    @PutMapping("/{id}/deduction/{money}")
    public void deductBalanceById(@ApiParam("用户id") @PathVariable("id") Long id,
                                @ApiParam("扣减的余额") @PathVariable("money") Integer money){
        userService.deductBalanceById(id, money);
    }

    @ApiOperation("复杂的条件批量查询接口")
    @GetMapping("/list")
    public List<UserVO> queryUsers(UserQuery userQuery){
        List<User> users = userService.queryUsers(userQuery.getName(),userQuery.getStatus(),userQuery.getMinBalance(),userQuery.getMaxBalance());
        //把PO数据拷贝到VO
        return BeanUtil.copyToList(users, UserVO.class);
    }
}

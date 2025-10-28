package com.itheima.mp.domain.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mp.domain.po.User;
import com.itheima.mp.domain.service.IUserService;
import com.itheima.mp.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper,User> implements IUserService{
    @Override
    public void deductBalanceById(Long id, Integer money) {
        //1.查询用户
        User user = getById(id);
//        //2.校验用户状态
//        if(user == null || user.getStatus() == 2){
//            throw new RuntimeException("用户状态异常！");
//        }
//        //3.校验余额是否充足
//        if(user.getBalance() < money){
//            throw new RuntimeException("用户余额不足！！！");
//        }
//        //4.扣减余额update tb_user set balance = balance - #{money} where id = #{id};
//        baseMapper.deductBalanceById(id,money);
        int remainBalance = user.getBalance() - money;
        lambdaUpdate()
                .eq(User::getId,id)
                .eq(User::getBalance,user.getBalance())//乐观锁查询余额是否和刚才查询的余额一致
                .eq(user.getStatus() != 2, User::getStatus, user.getStatus())
                .ge(User::getBalance, money)
                .set(User::getBalance,remainBalance)
                .set(remainBalance == 0 , User::getStatus,2)
                .update();
    }

    @Override
    public List<User> queryUsers(String name, Integer status, Integer minBalance, Integer maxBalance) {
        List<User> userList = lambdaQuery()
                .like(name != null, User::getUsername, name)
                .eq(status != null, User::getStatus, status)
                .gt(minBalance != null, User::getBalance, minBalance)
                .lt(maxBalance != null, User::getBalance, maxBalance)
                .list();
        return userList;
    }

}

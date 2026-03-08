package com.example.earthquake.service.impl;

import com.example.earthquake.entity.User;
import com.example.earthquake.mapper.UserMapper;
import com.example.earthquake.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author GGBond
 * @since 2025-04-02
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}

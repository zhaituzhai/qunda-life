package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.entity.DailyExpense;
import com.rubber.factory.mapper.DailyExpenseMapper;
import com.rubber.factory.service.DailyExpenseService;
import org.springframework.stereotype.Service;

@Service
public class DailyExpenseServiceImpl extends ServiceImpl<DailyExpenseMapper, DailyExpense> implements DailyExpenseService {
}

package com.lottery.admin.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.lottery.admin.entity.Prize
import org.apache.ibatis.annotations.Mapper

@Mapper
interface PrizeMapper : BaseMapper<Prize>

package com.lottery.admin.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.lottery.admin.entity.Activity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface ActivityMapper : BaseMapper<Activity>

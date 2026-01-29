package com.lottery.admin

import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
@MapperScan("com.lottery.admin.mapper")
class LotteryAdminApplication

fun main(args: Array<String>) {
    runApplication<LotteryAdminApplication>(*args)
}

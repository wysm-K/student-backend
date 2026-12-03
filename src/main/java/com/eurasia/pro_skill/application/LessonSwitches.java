package com.eurasia.pro_skill.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// 课堂开关。值写在 application.yaml 的 app.lesson 下，也可以在启动参数里写 --app.lesson.optimistic-lock=off。
@Component // 注册成 Bean，Service 构造时注入
public class LessonSwitches {
    private final boolean optimisticLock;//on:更新库存时带上读到的version;off:只按id改.演示两次同时出库
    private final long outboundReadPauseMs;//大于0:出库读到数量后停这么多毫秒,让两次请求读到同一个旧数
    private final boolean inboundCompleteOnce;//on:同一张入库单只能完成一次;off:保留原写法用于复现问题
    private final long inboundReadPauseMs;//大于0:入库读到单据后停这么多毫秒,放大两个请求同时完成的竞态窗口

    public LessonSwitches(
            @Value("${app.lesson.optimistic-lock:on}") String optimisticLock,
            @Value("${app.lesson.outbound-read-pause-ms:0}") long outboundReadPauseMs,
            @Value("${app.lesson.inbound-complete-once:on}") String inboundCompleteOnce,
            @Value("${app.lesson.inbound-read-pause-ms:0}") long inboundReadPauseMs) {
        this.optimisticLock = "on".equalsIgnoreCase(optimisticLock) || "true".equalsIgnoreCase(optimisticLock);
        this.outboundReadPauseMs = outboundReadPauseMs;
        this.inboundCompleteOnce = "on".equalsIgnoreCase(inboundCompleteOnce) || "true".equalsIgnoreCase(inboundCompleteOnce);
        this.inboundReadPauseMs = inboundReadPauseMs;
    }

    public boolean optimisticLock() { return optimisticLock; }

    public long outboundReadPauseMs(){ return outboundReadPauseMs; }

    public boolean inboundCompleteOnce(){ return inboundCompleteOnce;}

    public long inboundReadPauseMs(){ return inboundReadPauseMs; }
}

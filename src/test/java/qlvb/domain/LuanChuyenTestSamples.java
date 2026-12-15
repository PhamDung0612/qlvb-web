package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LuanChuyenTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static LuanChuyen getLuanChuyenSample1() {
        return new LuanChuyen().id(1L).yKien("yKien1");
    }

    public static LuanChuyen getLuanChuyenSample2() {
        return new LuanChuyen().id(2L).yKien("yKien2");
    }

    public static LuanChuyen getLuanChuyenRandomSampleGenerator() {
        return new LuanChuyen().id(longCount.incrementAndGet()).yKien(UUID.randomUUID().toString());
    }
}

package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TepVanBanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static TepVanBan getTepVanBanSample1() {
        return new TepVanBan().id(1L).tenTep("tenTep1").duongDan("duongDan1").kichThuoc(1L).maBam("maBam1");
    }

    public static TepVanBan getTepVanBanSample2() {
        return new TepVanBan().id(2L).tenTep("tenTep2").duongDan("duongDan2").kichThuoc(2L).maBam("maBam2");
    }

    public static TepVanBan getTepVanBanRandomSampleGenerator() {
        return new TepVanBan()
            .id(longCount.incrementAndGet())
            .tenTep(UUID.randomUUID().toString())
            .duongDan(UUID.randomUUID().toString())
            .kichThuoc(longCount.incrementAndGet())
            .maBam(UUID.randomUUID().toString());
    }
}
